package it.nexus.registry;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.TestcontainersConfiguration;
import it.nexus.domain.Company;
import it.nexus.domain.CompanyPlaceholders;
import it.nexus.domain.Municipality;
import it.nexus.domain.RegistrySociety;
import it.nexus.domain.enumeration.RegistryOutcome;
import it.nexus.repository.CompanyRepository;
import it.nexus.services.CompanyService;
import it.nexus.mapper.TsidMapper;
import it.nexus.services.UserDisplayNameService;
import it.nexus.support.WorkflowScenarios;
import jakarta.persistence.EntityManager;

/** Importazione dal Registro Imprese (US-516) da file CSV scritti nel test, con società inventate. */
@SpringBootTest
@Transactional
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class RegistryImportIT {

    private static final String HEADER = "Ragione sociale,Forma Giuridica,Codice Fiscale,Stato attivita',"
            + "Data di registrazione,Indirizzo della sede legale,Codice NACE,Data Aggiornamento,Data Erogazione";
    private static final String EXACT_VAT = "87000000001";
    private static final String CANCELLED_VAT = "87000000002";
    private static final String SIMILAR_VAT = "87000000003";
    private static final String SHARED_VAT = "87000000004";

    @TempDir Path root;
    @Autowired RegistryImportService service;
    @Autowired CompanyRepository companies;
    @Autowired CompanyService companyService;
    @Autowired UserDisplayNameService displayNames;
    @Autowired WorkflowScenarios scenarios;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager em;
    @Autowired ConfigurableApplicationContext context;

    private Path dir;
    private Municipality florence;
    private Municipality prato;

    @BeforeEach
    void setUp() throws Exception {
        dir = Files.createDirectory(root.resolve("registro-imprese"));
        florence = scenarios.municipality("Firenze", "FI");
        prato = scenarios.municipality("Prato", "PO");
        files(row("ZETA COSTRUZIONI SOCIETA' A RESPONSABILITA' LIMITATA", EXACT_VAT, "Registrata", "FIRENZE"),
                row("OMEGA FORNI S.N.C.", CANCELLED_VAT, "Cancellata", "FIRENZE"),
                row("BAR ZETA SPORT 2 S.N.C.", SIMILAR_VAT, "Registrata", "PRATO"),
                row("GEMELLI ZETA SRL", SHARED_VAT, "Registrata", "FIRENZE"));
    }

    private static String row(String name, String vat, String status, String town) {
        return String.join(",", name, "FORMA", vat, status, "2010-01-01", "VIA ROMA_1_XX_" + town + "_50100",
                "56.10.11", "2026-12-01", "2026-12-10");
    }

    private void files(String... rows) throws Exception {
        Files.writeString(dir.resolve("500-srl.csv"), HEADER + "\n" + String.join("\n", rows) + "\n",
                StandardCharsets.UTF_8);
    }

    private Company company(String name, Municipality town) {
        Company company = new Company(name, CompanyPlaceholders.VAT_CODE);
        company.setLegalMunicipality(town);
        return companies.saveAndFlush(company);
    }

    private Company reload(Company company) {
        em.flush();
        em.clear();
        return companies.findById(company.getId()).orElseThrow();
    }

    private List<String> actions(Company company) {
        return jdbc.queryForList("SELECT action || ':' || created_by FROM audit_event WHERE entity_type = 'COMPANY' "
                + "AND entity_id = ? ORDER BY created_at, id", String.class, company.getId());
    }

    @Test
    void trascriveLaPartitaIvaSenzaCambiareIlNome() throws Exception {
        Company zeta = company("Zeta Costruzioni S.r.l.", florence);
        long version = zeta.getVersion();

        RegistryImportReport report = service.importDir(dir);

        Company after = reload(zeta);
        assertThat(after.getVatCode()).isEqualTo(EXACT_VAT);
        assertThat(after.getName()).isEqualTo("Zeta Costruzioni S.r.l.");
        assertThat(after.registrySociety()).isEqualTo(new RegistrySociety(EXACT_VAT,
                "ZETA COSTRUZIONI SOCIETA' A RESPONSABILITA' LIMITATA", "FIRENZE", false));
        assertThat(after.getRegistryOutcome()).isEqualTo(RegistryOutcome.APPLIED);
        assertThat(after.isRegistryVatCode()).isTrue();
        assertThat(after.getVersion()).isGreaterThan(version);
        assertThat(after.getUpdatedBy()).isEqualTo(RegistryIds.AUTHOR);
        assertThat(actions(zeta)).containsExactly("REGISTRY_APPLY:" + RegistryIds.AUTHOR);
        assertThat(report.applied()).isPositive();
        assertThat(displayNames.displayNames(List.of(RegistryIds.AUTHOR)))
                .containsEntry(RegistryIds.AUTHOR, "Registro Imprese");
    }

    @Test
    void societaCancellataTrascritta() throws Exception {
        Company omega = company("Omega Forni snc", florence);

        service.importDir(dir);

        Company after = reload(omega);
        assertThat(after.getVatCode()).isEqualTo(CANCELLED_VAT);
        assertThat(after.registrySociety().cancelled()).isTrue();
    }

    @Test
    void propostaDaValutare() throws Exception {
        Company bar = company("Bar Zeta Sport", prato);

        service.importDir(dir);

        Company after = reload(bar);
        assertThat(after.getVatCode()).isEqualTo(CompanyPlaceholders.VAT_CODE);
        assertThat(after.getRegistryOutcome()).isEqualTo(RegistryOutcome.PROPOSED);
        assertThat(after.registrySociety().vatCode()).isEqualTo(SIMILAR_VAT);
        assertThat(after.isRegistryToEvaluate()).isTrue();
        assertThat(actions(bar)).containsExactly("REGISTRY_PROPOSE:" + RegistryIds.AUTHOR);
    }

    @Test
    void dueAziendePerLaStessaSocieta() throws Exception {
        Company first = company("Gemelli Zeta", florence);
        Company second = company("GEMELLI ZETA S.R.L.", florence);

        service.importDir(dir);

        for (Company company : List.of(reload(first), reload(second))) {
            assertThat(company.getVatCode()).isEqualTo(CompanyPlaceholders.VAT_CODE);
            assertThat(company.getRegistryOutcome()).isEqualTo(RegistryOutcome.PROPOSED);
            assertThat(company.getRegistryVatCode()).isEqualTo(SHARED_VAT);
        }
    }

    @Test
    void secondaEsecuzioneSenzaCambi() throws Exception {
        Company zeta = company("Zeta Costruzioni S.r.l.", florence);
        Company bar = company("Bar Zeta Sport", prato);
        service.importDir(dir);
        long zetaVersion = reload(zeta).getVersion();
        long barVersion = reload(bar).getVersion();

        RegistryImportReport again = service.importDir(dir);

        assertThat(reload(zeta).getVersion()).isEqualTo(zetaVersion);
        assertThat(reload(bar).getVersion()).isEqualTo(barVersion);
        assertThat(actions(zeta)).hasSize(1);
        assertThat(actions(bar)).hasSize(1);
        assertThat(again.changed()).isZero();
    }

    @Test
    void partitaIvaInseritaAManoIntatta() throws Exception {
        Company manual = companies.saveAndFlush(new Company("Zeta Costruzioni S.r.l.", "87000000099"));
        manual.setLegalMunicipality(florence);

        service.importDir(dir);

        assertThat(reload(manual).getVatCode()).isEqualTo("87000000099");
        assertThat(reload(manual).getRegistryOutcome()).isNull();
    }

    @Test
    void societaScartataNonTorna() throws Exception {
        Company bar = company("Bar Zeta Sport", prato);
        service.importDir(dir);
        Company proposed = reload(bar);
        companyService.rejectRegistry(TsidMapper.toExternal(proposed.getId()), proposed.getVersion());
        long version = reload(bar).getVersion();

        service.importDir(dir);

        Company after = reload(bar);
        assertThat(after.getRegistryOutcome()).isEqualTo(RegistryOutcome.REJECTED);
        assertThat(after.getVersion()).isEqualTo(version);
        assertThat(actions(bar)).hasSize(2).last().asString().startsWith("REGISTRY_REJECT:");
    }

    @Test
    void propostaToltaConIFileNuovi() throws Exception {
        Company bar = company("Bar Zeta Sport", prato);
        service.importDir(dir);
        files(row("ZETA COSTRUZIONI SRL", EXACT_VAT, "Registrata", "FIRENZE"));

        RegistryImportReport report = service.importDir(dir);

        Company after = reload(bar);
        assertThat(after.registrySociety()).isNull();
        assertThat(actions(bar)).last().asString().isEqualTo("REGISTRY_CLEAR:" + RegistryIds.AUTHOR);
        assertThat(report.changed()).isPositive();
    }

    @Test
    void cartellaVuota_nessunaScrittura() throws Exception {
        Path empty = Files.createDirectory(root.resolve("vuota"));
        Company zeta = company("Zeta Costruzioni S.r.l.", florence);

        assertThatThrownBy(() -> service.importDir(empty)).isInstanceOf(RegistryImportException.class)
                .hasMessageContaining("non ha file CSV");
        assertThatThrownBy(() -> service.importDir(root.resolve("manca"))).isInstanceOf(RegistryImportException.class);
        assertThat(reload(zeta).getVatCode()).isEqualTo(CompanyPlaceholders.VAT_CODE);
    }

    @Test
    void runnerConIlResocontoSenzaDati() throws Exception {
        company("Zeta Costruzioni S.r.l.", florence);
        Path out = root.resolve("resoconto.txt");

        int exit = new RegistryImportRunner(service, new RegistryImportProperties(dir, out), context).importDir();

        assertThat(exit).isZero();
        String text = Files.readString(out);
        assertThat(text).contains("Partite IVA trascritte (abbinamento esatto)", "Fonte: Registro Imprese")
                .doesNotContain(EXACT_VAT, "ZETA", "Zeta", "FIRENZE", "VIA ROMA");
        assertThat(new RegistryImportRunner(service, new RegistryImportProperties(root.resolve("manca"), out),
                context).importDir()).isEqualTo(1);
    }
}
