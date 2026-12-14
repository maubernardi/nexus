package it.nexus.registry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import it.nexus.config.security.AuthenticatedUser;
import it.nexus.domain.Company;
import it.nexus.domain.CompanyPlaceholders;
import it.nexus.domain.RegistrySociety;
import it.nexus.domain.audit.AuditChanges;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.RegistryOutcome;
import it.nexus.registry.RegistryMatcher.Candidate;
import it.nexus.registry.RegistryMatcher.Exact;
import it.nexus.registry.RegistryMatcher.Match;
import it.nexus.registry.RegistryMatcher.None;
import it.nexus.registry.RegistryMatcher.Proposal;
import it.nexus.repository.CompanyRepository;
import it.nexus.services.AuditService;

/**
 * Importazione dal Registro Imprese (US-516): legge tutti i file della cartella, abbina le aziende ancora senza partita
 * IVA ({@link RegistryMatcher}) e in una sola transazione trascrive le partite IVA sicure e aggiorna le proposte. Le
 * scritture passano dalle entità, con l'autore {@link RegistryIds#AUTHOR}: la versione dell'azienda cambia e l'audit
 * registra ogni cambio. Un'importazione con gli stessi file non scrive nulla. Nel log solo conteggi.
 */
@Service
public class RegistryImportService {

    private static final AuthenticatedUser AUTHOR =
            new AuthenticatedUser(RegistryIds.AUTHOR, RegistryIds.AUTHOR, "Registro", "Imprese", null, Set.of());

    private final CompanyRepository companies;
    private final AuditService auditService;
    private final TransactionTemplate transaction;

    public RegistryImportService(CompanyRepository companies, AuditService auditService,
            PlatformTransactionManager transactionManager) {
        this.companies = companies;
        this.auditService = auditService;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    /**
     * Legge la cartella (in sola lettura) e importa con l'autore {@link RegistryIds#AUTHOR}.
     *
     * @throws RegistryImportException se la cartella manca o non ha file CSV: nessuna scrittura
     */
    public RegistryImportReport importDir(Path dir) throws IOException {
        if (dir == null || !Files.isDirectory(dir)) {
            throw new RegistryImportException(
                    "Indica la cartella leggibile con i file del Registro Imprese in nexus.registry-import.dir");
        }
        RegistryCsvReader.Result read = RegistryCsvReader.read(dir);
        if (read.files() == 0) {
            throw new RegistryImportException("La cartella non ha file CSV del Registro Imprese: nessuna scrittura");
        }
        RegistryImportReport report = new RegistryImportReport(Instant.now());
        report.files = read.files();
        report.rows = read.rows();
        report.unreadable = read.unreadable();
        // a parità di partita IVA vale l'ultima riga letta (i file sono in ordine di nome)
        Map<String, RegistrySociety> societies = new LinkedHashMap<>();
        read.societies().forEach(s -> societies.put(s.vatCode(), s));
        report.societies = societies.size();

        SecurityContext previous = SecurityContextHolder.getContext();
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(AUTHOR, null, List.of()));
        SecurityContextHolder.setContext(context);
        try {
            transaction.executeWithoutResult(status -> write(societies.values().stream().toList(), report));
        } finally {
            SecurityContextHolder.setContext(previous);
        }
        return report;
    }

    private void write(List<RegistrySociety> societies, RegistryImportReport report) {
        Set<String> taken = new HashSet<>(companies.findVatCodesOtherThan(CompanyPlaceholders.VAT_CODE));
        List<Company> examined = new ArrayList<>();
        List<Candidate> candidates = new ArrayList<>();
        for (Company company : companies.findByVatCodeOrderById(CompanyPlaceholders.VAT_CODE)) {
            report.examined++;
            if (CompanyPlaceholders.isName(company.getName())) {
                report.unnamed++;
                continue;
            }
            String town = company.getLegalMunicipality() == null ? null : company.getLegalMunicipality().getName();
            if (town == null) {
                report.withoutTown++;
            }
            examined.add(company);
            candidates.add(new Candidate(company.getId(), company.getName(), town));
        }
        RegistryMatcher.Result result = new RegistryMatcher(societies, taken).match(candidates);
        report.exactWithTakenVat = result.exactWithTakenVat();
        for (Company company : examined) {
            apply(company, result.matches().get(company.getId()), report);
        }
        companies.flush();
    }

    private void apply(Company company, Match match, RegistryImportReport report) {
        RegistrySociety before = company.registrySociety();
        RegistryOutcome outcome = company.getRegistryOutcome();
        RegistrySociety found = switch (match) {
            case Exact exact -> exact.society();
            case Proposal proposal -> proposal.society();
            case None none -> null;
        };
        if (outcome == RegistryOutcome.REJECTED && (found == null || found.vatCode().equals(before.vatCode()))) {
            // «Non è lei»: la stessa società non torna
            report.withoutProposal++;
            report.stillRejected++;
            return;
        }
        switch (match) {
            case Exact exact -> {
                report.applied++;
                report.appliedCancelled += exact.society().cancelled() ? 1 : 0;
                company.applyRegistry(exact.society());
                record(company, "REGISTRY_APPLY", before, outcome, AuditChanges.of()
                        .value("vatCode", CompanyPlaceholders.VAT_CODE, company.getVatCode()), report);
            }
            case Proposal proposal -> {
                report.toEvaluate++;
                report.toEvaluateCancelled += proposal.society().cancelled() ? 1 : 0;
                report.toEvaluateElsewhere += proposal.sameTown() ? 0 : 1;
                if (outcome != RegistryOutcome.PROPOSED || !proposal.society().equals(before)) {
                    company.proposeRegistry(proposal.society());
                    record(company, "REGISTRY_PROPOSE", before, outcome, AuditChanges.of(), report);
                }
            }
            case None none -> {
                report.withoutProposal++;
                if (outcome == RegistryOutcome.PROPOSED) {
                    report.cleared++;
                    company.clearRegistry();
                    record(company, "REGISTRY_CLEAR", before, outcome, AuditChanges.of(), report);
                }
            }
        }
    }

    /** Audit del cambio con i dati del Registro prima e dopo; l'autore è quello dell'importazione. */
    private void record(Company company, String action, RegistrySociety before, RegistryOutcome outcomeBefore,
            AuditChanges changes, RegistryImportReport report) {
        report.changed++;
        auditService.record(AuditEntityType.COMPANY, company.getId(), action,
                changes.merge(registryChanges(before, outcomeBefore, company)), null);
    }

    /** I dati del Registro prima e dopo, per l'audit (US-516): dati pubblici, non personali. */
    static AuditChanges registryChanges(RegistrySociety before, RegistryOutcome outcomeBefore, Company after) {
        RegistrySociety now = after.registrySociety();
        return AuditChanges.of()
                .value("registryVatCode", before == null ? null : before.vatCode(), now == null ? null : now.vatCode())
                .value("registryName", before == null ? null : before.name(), now == null ? null : now.name())
                .value("registryTown", before == null ? null : before.town(), now == null ? null : now.town())
                .value("registryCancelled", before == null ? null : before.cancelled(),
                        now == null ? null : now.cancelled())
                .value("registryOutcome", Objects.toString(outcomeBefore, null),
                        Objects.toString(after.getRegistryOutcome(), null));
    }
}
