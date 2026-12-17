package it.nexus.services.impl;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.config.TimeConfig;
import it.nexus.domain.dto.ReportProjectDTO;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.InternshipRepository;
import it.nexus.repository.InternshipRepository.ActiveInternships;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.services.CurrentUserService;
import it.nexus.services.ProjectReportService;
import it.nexus.services.reports.ProjectReportWorkbook;
import it.nexus.services.reports.ReportSheet;
import it.nexus.services.reports.ReportSheet.Line;
import it.nexus.web.errors.FieldValidationException;
import it.nexus.web.errors.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProjectReportServiceImpl implements ProjectReportService {

    /** Gli stati nell'ordine del percorso, con i nomi delle schermate (gli stessi di {@code it.ts}). */
    private static final Map<TicketStatus, String> STATUS_LABELS = statusLabels();

    private final CurrentUserService currentUserService;
    private final TutoringRepository tutoringRepository;
    private final InternshipRepository internshipRepository;
    private final TicketRepository ticketRepository;
    private final Clock clock;

    @Override
    public ReportFile generate(String projectId, LocalDate date, LocalDate from) {
        ReportProjectDTO project = currentUserService.reportProjects().stream()
                .filter(p -> p.id().equals(projectId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Progetto non trovato"));
        checkPeriod(date, from);
        Long id = TsidMapper.toInternal(project.id());
        byte[] content = new ProjectReportWorkbook(project.name(), date, from)
                .write(List.of(beneficiaries(id, date), internships(id, date), tickets(id, date, from)));
        // il codice è scelto dall'ADMIN: nel nome del file restano lettere, cifre, trattini e trattini bassi
        String code = project.code().replaceAll("[^A-Za-z0-9_-]", "-");
        return new ReportFile("report-%s-%s.xlsx".formatted(code, date), content);
    }

    private void checkPeriod(LocalDate date, LocalDate from) {
        if (date == null) {
            throw new FieldValidationException("date", "Scegli la data");
        }
        if (date.isAfter(LocalDate.now(clock))) {
            throw new FieldValidationException("date", "La data non può essere futura");
        }
        if (from != null && from.isAfter(date)) {
            throw new FieldValidationException("from", "«Dal» non può essere dopo la data del report");
        }
    }

    private ReportSheet beneficiaries(Long projectId, LocalDate date) {
        return new ReportSheet("Beneficiari attivi", false,
                "Le persone in carico a un Tutor del progetto alla data, compreso il giorno della chiusura della presa in "
                        + "carico. Ogni persona conta una volta.",
                List.of(Line.main("Beneficiari attivi", tutoringRepository.countBeneficiariesInCharge(projectId, date))));
    }

    private ReportSheet internships(Long projectId, LocalDate date) {
        ActiveInternships count = internshipRepository.countActiveOn(projectId, date);
        return new ReportSheet("Tirocini attivi", false,
                "I tirocini già iniziati e non ancora conclusi alla data, compreso l’ultimo giorno. Vale la fine effettiva "
                        + "del report di restituzione, non la fine prevista. I tirocini sospesi quel giorno sono compresi.",
                List.of(Line.main("Tirocini attivi", count.getActive()),
                        Line.detail("di cui sospesi", count.getSuspended())));
    }

    private ReportSheet tickets(Long projectId, LocalDate date, LocalDate from) {
        Instant since = from == null ? Instant.EPOCH : from.atStartOfDay(TimeConfig.ZONE).toInstant();
        Instant until = date.plusDays(1).atStartOfDay(TimeConfig.ZONE).toInstant();
        Map<TicketStatus, Long> byStatus = new EnumMap<>(TicketStatus.class);
        ticketRepository.countInsertedByStatus(projectId, since, until)
                .forEach(c -> byStatus.merge(TicketStatus.fromStored(c.getStatus()), c.getTotal(), Long::sum));
        List<Line> lines = new ArrayList<>();
        lines.add(Line.main("Segnalazioni inserite", byStatus.values().stream().mapToLong(Long::longValue).sum()));
        // tutti gli stati, anche con zero: i file di date diverse si confrontano riga per riga
        STATUS_LABELS.forEach((status, label) -> lines.add(Line.detail(label, byStatus.getOrDefault(status, 0L))));
        return new ReportSheet("Segnalazioni inserite", true,
                "Le segnalazioni del progetto inserite nel periodo, estremi compresi, per lo stato che avevano alla fine "
                        + "dell’ultimo giorno, non quello di oggi.",
                List.copyOf(lines));
    }

    private static Map<TicketStatus, String> statusLabels() {
        Map<TicketStatus, String> labels = new EnumMap<>(TicketStatus.class);
        labels.put(TicketStatus.NUOVA, "Nuova");
        labels.put(TicketStatus.IN_ATTESA_APPROVAZIONE, "In attesa di approvazione");
        labels.put(TicketStatus.IN_LAVORAZIONE, "In lavorazione");
        labels.put(TicketStatus.PROPOSTA_AZIENDA, "Proposta all’azienda");
        labels.put(TicketStatus.PROPOSTA_ACCOLTA, "Proposta accolta");
        labels.put(TicketStatus.APPUNTAMENTO, "Appuntamento");
        labels.put(TicketStatus.IN_TIROCINIO, "In tirocinio");
        labels.put(TicketStatus.FORM_RESTITUZIONE, "Report di restituzione");
        labels.put(TicketStatus.RIAPERTO, "Riaperto");
        return labels;
    }
}
