package it.nexus.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/**
 * Azzeramento della pre-produzione (US-1313, {@code infra/deploy/azzeramento-preproduzione.sql}), sullo schema vero
 * con i dati dimostrativi e quattro aziende del database attuale cambiate a mano con le voci dell'audit che scrivono le
 * schermate: via i dati di prova; le aziende del database attuale tornano a dopo l'importazione; restano utenti,
 * configurazione e cataloghi; i contatori ripartono da 1. Prima, la prova a vuoto e gli errori non cambiano nulla.
 */
@Testcontainers
class PreprodResetIT {

    private static final String SCRIPT = "/tmp/azzeramento-preproduzione.sql";
    private static final String PLACEHOLDER = "00000000000";
    private static final long LEGACY = 893700000010000000L;
    /** Dal seed: partita IVA trascritta dal Registro, poi cambiata a mano in tutto, disattivata, con una nota. */
    private static final long OFFICINA = LEGACY + 99001;
    /** Dal seed: proposta del Registro usata a mano («Usa questa partita IVA»). */
    private static final long LAVANDERIA = LEGACY + 99002;
    /** Proposta del Registro scartata a mano («Non è lei»). */
    private static final long SCARTATA = LEGACY + 99003;
    /** Senza proposta, con la partita IVA inserita a mano. */
    private static final long A_MANO = LEGACY + 99004;
    private static final long FIRENZE = 811;
    private static final long PRATO = 813;
    private static final long OFFICINE_AUTO_MOTO = 893700000000000450L;
    private static final long LAVANDERIE = 893700000000000423L;

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(DockerImageName.parse("postgres:19.0-alpine"))
            .withCopyFileToContainer(
                    MountableFile.forHostPath(Path.of("..", "infra", "deploy", "azzeramento-preproduzione.sql")),
                    SCRIPT);

    /** Tabelle dei dati di prova, che l'azzeramento svuota. */
    private static final List<String> REMOVED = List.of("ticket", "ticket_status_history", "ticket_company_blacklist",
            "removed_company_exclusion", "board_post", "beneficiary", "beneficiary_language", "tutoring",
            "tutoring_meeting", "internship", "closure_report", "job_slot", "contact_request",
            "contact_request_attempt", "notification", "company_audit_event", "company_legal_representative",
            "company_ateco_code");

    /** Utenti, configurazione e cataloghi, che restano come sono. */
    private static final List<String> KEPT = List.of("app_user", "user_project", "supervisor_project", "project",
            "job_category", "zone", "competence_site", "competence_site_project", "project_internship_type",
            "care_agency", "internship_type", "closure_reason", "hiring_formula", "no_hire_reason", "business_category",
            "contact_role", "work_calendar", "meeting_type", "project_meeting_type", "document_template",
            "municipality", "province", "legacy_call");

    private static String initial;
    private static ExecResult withoutConfirmation;
    private static String afterWithoutConfirmation;
    private static ExecResult dryRun;
    private static String afterDryRun;
    private static final List<ExecResult> UNKNOWN = new ArrayList<>();
    private static final List<Boolean> UNKNOWN_UNCHANGED = new ArrayList<>();
    /** Tutte le colonne delle aziende del database attuale, tranne quelle che l'azzeramento cambia o lascia. */
    private static final String LEGACY_ROWS = """
            SELECT jsonb_object_agg(id, to_jsonb(c) - 'version' - 'updated_at' - 'updated_by' - 'phone')::text
            FROM nexus.company c WHERE id BETWEEN %d AND %d""".formatted(LEGACY, LEGACY + 9_999_999);

    private static String legacyAfterImport;
    private static Map<String, Long> keptBefore;
    private static Map<String, Long> removedBefore;
    private static long legacyContactsBefore;
    private static ExecResult reset;

    @BeforeAll
    static void demoDatabaseChangedByHand() throws SQLException {
        Properties seed = config();
        Flyway flyway = Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .schemas(seed.getProperty("spring.flyway.schemas"))
                .defaultSchema(seed.getProperty("spring.flyway.default-schema"))
                .cleanDisabled(false)
                .locations(Arrays.asList(seed.getProperty("spring.flyway.locations").split(",\\s*"))
                        .toArray(String[]::new))
                .load();
        flyway.clean();
        flyway.migrate();
        try (Connection c = connection(); Statement s = c.createStatement()) {
            s.execute(MUNICIPALITIES_AND_FILES);
            s.execute(LEGACY_COMPANIES);
            legacyAfterImport = strings(c, LEGACY_ROWS).getFirst();
            s.execute(CHANGED_BY_HAND);
            assertThat(strings(c, LEGACY_ROWS).getFirst()).isNotEqualTo(legacyAfterImport);
            assertThat(count(c, "ticket")).as("la demo ha le segnalazioni").isPositive();
            assertThat(count(c, "company_ateco_code")).isOne();
            initial = snapshot(c);
            keptBefore = counts(c, KEPT);
            removedBefore = counts(c, REMOVED);
            legacyContactsBefore = count(c, "company_contact WHERE company_id BETWEEN " + LEGACY + " AND " + (LEGACY
                    + 9_999_999));
        }

        withoutConfirmation = runScript(null);
        afterWithoutConfirmation = snapshot();
        dryRun = runScript("0");
        afterDryRun = snapshot();
        // un'azione o un dato a mano che l'azzeramento non sa annullare: si ferma e non cambia nulla
        for (String unknown : List.of("""
                INSERT INTO nexus.audit_event (id, entity_type, entity_id, action, changes, created_at, created_by)
                VALUES (9900, 'COMPANY', %d, 'MERGE', '{}', now(), 'operatore.cc')""".formatted(A_MANO), """
                INSERT INTO nexus.audit_event (id, entity_type, entity_id, action, changes, created_at, created_by)
                VALUES (9900, 'COMPANY', %d, 'UPDATE', '{"website": {"before": null, "after": "x"}}', now(),
                        'operatore.cc')""".formatted(A_MANO))) {
            try (Connection c = connection(); Statement s = c.createStatement()) {
                s.execute(unknown);
                String before = snapshot(c);
                UNKNOWN.add(runScript("1"));
                UNKNOWN_UNCHANGED.add(snapshot(c).equals(before));
                s.execute("""
                        ALTER TABLE nexus.audit_event DISABLE TRIGGER USER;
                        DELETE FROM nexus.audit_event WHERE id = 9900;
                        ALTER TABLE nexus.audit_event ENABLE TRIGGER USER;
                        """);
            }
        }
        assertThat(snapshot()).isEqualTo(initial);

        reset = runScript("1");
        assertThat(reset.getExitCode()).as(reset.getStderr()).isZero();
    }

    @Test
    void senzaLaScelta_nonParteENonCambiaNulla() {
        assertThat(withoutConfirmation.getExitCode()).isNotZero();
        assertThat(withoutConfirmation.getStdout()).contains("Manca -v conferma=0");
        assertThat(afterWithoutConfirmation).isEqualTo(initial);
    }

    @Test
    void provaAVuoto_conteggiEDatabaseComePrima() {
        assertThat(dryRun.getExitCode()).as(dryRun.getStderr()).isZero();
        assertThat(dryRun.getStdout()).contains("Prova a vuoto: transazione annullata");
        assertThat(afterDryRun).isEqualTo(initial);
        Map<Integer, Long> report = report(dryRun);
        assertThat(report).containsEntry(10, 4L).containsEntry(11, 1L).containsEntry(12, 2L).containsEntry(13, 1L)
                .containsEntry(20, removedBefore.get("ticket")).containsEntry(21, removedBefore.get("beneficiary"))
                .containsEntry(32, 1L).containsEntry(33, 1L).containsEntry(34, 1L)
                .containsEntry(50, keptBefore.get("app_user")).containsEntry(51, 4L).containsEntry(53, 2L);
        // nessun dato personale: solo conteggi
        assertThat(dryRun.getStdout()).doesNotContain("Officina", "Bianchi", "99000000");
    }

    @Test
    void azioneODatoANonPrevisti_siFermaENonCambiaNulla() {
        assertThat(UNKNOWN).hasSize(2);
        assertThat(UNKNOWN.getFirst().getExitCode()).isNotZero();
        assertThat(UNKNOWN.getFirst().getStderr()).contains("azienda n. 99004: azione a mano MERGE non prevista");
        assertThat(UNKNOWN.getLast().getExitCode()).isNotZero();
        assertThat(UNKNOWN.getLast().getStderr()).contains("azienda n. 99004: il dato website non si sa riportare");
        assertThat(UNKNOWN_UNCHANGED).containsExactly(true, true);
    }

    @Test
    void azzeramento_resoconto() {
        assertThat(reset.getStdout()).contains("Azzeramento fatto.");
        assertThat(report(reset)).containsEntry(10, 4L).containsEntry(40, 3L).containsEntry(51, 4L)
                .containsEntry(52, 1L).containsEntry(53, 2L).containsEntry(55, 2L);
    }

    @Test
    void aziendaCambiataAMano_tornaComeDopoLImportazione() throws SQLException {
        try (Connection c = connection()) {
            assertThat(row(c, """
                    SELECT name, vat_code, legal_address, legal_municipality_id, operating_address,
                           operating_municipality_id, business_category_id, zone_id, reliability, project_interest,
                           training_ship, activity, active, registry_outcome, updated_by
                    FROM nexus.company WHERE id = """ + OFFICINA)).containsExactly("Demo Officina Bianchi",
                    "99000000091", "Via dei Motori 12", String.valueOf(FIRENZE), null, null,
                    String.valueOf(OFFICINE_AUTO_MOTO), null, "3", "2", "f", "Riparazione di auto e moto", "t",
                    "APPLIED", "azzeramento");
        }
    }

    @Test
    void aziendeDelDatabaseAttuale_tutteLeColonneComeDopoLImportazione() throws SQLException {
        try (Connection c = connection()) {
            assertThat(strings(c, LEGACY_ROWS).getFirst()).isEqualTo(legacyAfterImport);
        }
    }

    @Test
    void recapitiEReferentiCambiatiAMano_restano() throws SQLException {
        try (Connection c = connection()) {
            assertThat(row(c, "SELECT phone FROM nexus.company WHERE id = " + OFFICINA))
                    .containsExactly("+39 000 9999999");
            assertThat(count(c, "company_contact")).isEqualTo(legacyContactsBefore);
        }
    }

    @Test
    void propostaDelRegistroUsataOScartata_diNuovoDaValutare() throws SQLException {
        try (Connection c = connection()) {
            assertThat(row(c, "SELECT vat_code, registry_vat_code, registry_outcome FROM nexus.company WHERE id = "
                    + LAVANDERIA)).containsExactly(PLACEHOLDER, "99000000098", "PROPOSED");
            assertThat(row(c, "SELECT vat_code, registry_vat_code, registry_outcome FROM nexus.company WHERE id = "
                    + SCARTATA)).containsExactly(PLACEHOLDER, "99000000097", "PROPOSED");
        }
    }

    @Test
    void partitaIvaInseritaAMano_diNuovoDaCompletare() throws SQLException {
        try (Connection c = connection()) {
            assertThat(row(c, "SELECT vat_code, registry_outcome FROM nexus.company WHERE id = " + A_MANO))
                    .containsExactly(PLACEHOLDER, null);
        }
    }

    @Test
    void datiDiProvaVia() throws SQLException {
        try (Connection c = connection()) {
            for (String table : REMOVED) {
                assertThat(count(c, table)).as(table).isZero();
            }
            assertThat(longs(c, "SELECT id FROM nexus.company ORDER BY id"))
                    .containsExactly(OFFICINA, LAVANDERIA, SCARTATA, A_MANO);
            assertThat(longs(c, "SELECT count(*) FROM nexus.company_note WHERE created_by <> 'database-attuale'"))
                    .containsExactly(0L);
            assertThat(longs(c, "SELECT id FROM nexus.stored_file ORDER BY id")).containsExactly(902L);
        }
    }

    @Test
    void utentiConfigurazioneECataloghiRestano() throws SQLException {
        try (Connection c = connection()) {
            assertThat(counts(c, KEPT)).isEqualTo(keptBefore);
        }
    }

    @Test
    void audit_soloLeImportazioniDelleAziendeRestano() throws SQLException {
        try (Connection c = connection(); Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("""
                        SELECT entity_id - %d || ' ' || action || ' ' || created_by FROM nexus.audit_event
                        WHERE entity_type = 'COMPANY' ORDER BY 1""".formatted(LEGACY))) {
            List<String> entries = new ArrayList<>();
            while (rs.next()) {
                entries.add(rs.getString(1));
            }
            assertThat(entries).containsExactly("99001 IMPORT database-attuale",
                    "99001 REGISTRY_APPLY registro-imprese", "99002 IMPORT database-attuale",
                    "99002 REGISTRY_PROPOSE registro-imprese", "99003 IMPORT database-attuale",
                    "99003 REGISTRY_PROPOSE registro-imprese", "99004 IMPORT database-attuale");
            assertThat(longs(c, """
                    SELECT count(*) FROM nexus.audit_event
                    WHERE entity_type IN ('TICKET', 'BENEFICIARY', 'JOB_SLOT', 'BOARD_POST', 'CONTACT_REQUEST')"""))
                    .containsExactly(0L);
        }
    }

    @Test
    void contatori_ilProssimoNumeroE1() throws SQLException {
        try (Connection c = connection()) {
            List<String> sequences = strings(c, "SELECT sequencename FROM pg_sequences WHERE schemaname = 'nexus'");
            assertThat(sequences).contains("ticket_number_seq", "board_post_number_seq", "contact_request_number_seq");
            for (String sequence : sequences) {
                assertThat(longs(c, "SELECT nextval('nexus." + sequence + "')")).as(sequence).containsExactly(1L);
            }
        }
    }

    @Test
    void regoleDiSolaAggiuntaDiNuovoAttive() throws SQLException {
        try (Connection c = connection(); Statement s = c.createStatement()) {
            assertThatThrownBy(() -> s.execute("DELETE FROM nexus.audit_event")).hasMessageContaining("sola aggiunta");
            assertThatThrownBy(() -> s.execute("TRUNCATE nexus.company_note")).hasMessageContaining("sola aggiunta");
        }
    }

    @Test
    void siPuoRilanciare_nonCambiaPiuNulla() throws SQLException {
        String companies;
        try (Connection c = connection()) {
            companies = String.join("\n", strings(c, "SELECT c::text FROM nexus.company c ORDER BY id"));
        }
        ExecResult again = runScript("1");
        assertThat(again.getExitCode()).as(again.getStderr()).isZero();
        assertThat(report(again)).containsEntry(10, 0L).containsEntry(20, 0L).containsEntry(30, 0L)
                .containsEntry(35, 0L);
        try (Connection c = connection()) {
            assertThat(String.join("\n", strings(c, "SELECT c::text FROM nexus.company c ORDER BY id")))
                    .isEqualTo(companies);
        }
    }

    /** Comuni come li carica il seed all'avvio (MunicipalitySeed), con un Firenze non più in vigore; due file. */
    private static final String MUNICIPALITIES_AND_FILES = """
            INSERT INTO nexus.province (id, code, name, abbreviation, valid_from, created_at, created_by, updated_at,
                                        updated_by)
            VALUES (801, '048', 'Firenze', 'FI', '2026-01-01', now(), 'prova', now(), 'prova'),
                   (802, '100', 'Prato', 'PO', '2026-01-01', now(), 'prova', now(), 'prova');
            INSERT INTO nexus.municipality (id, cadastral_code, istat_code, name, province_id, valid_from, valid_to,
                                            created_at, created_by, updated_at, updated_by)
            VALUES (811, 'D612', '048017', 'Firenze', 801, '2026-01-01', NULL, now(), 'prova', now(), 'prova'),
                   (812, 'Z612', '048917', 'Firenze', 801, '2020-01-01', '2025-12-31', now(), 'prova', now(), 'prova'),
                   (813, 'G999', '100005', 'Prato', 802, '2026-01-01', NULL, now(), 'prova', now(), 'prova');
            -- un curriculum di un beneficiario e il file di un modello dei documenti
            INSERT INTO nexus.stored_file VALUES
              (901, 'cv.pdf', 'application/pdf', 3, repeat('a', 64), 'cv-901', now(), 'prova', now(), 'prova'),
              (902, 'modello.docx', 'application/octet-stream', 3, repeat('b', 64), 'modello-902', now(), 'prova',
               now(), 'prova');
            INSERT INTO nexus.stored_file_content VALUES (901, 'abc'), (902, 'def');
            UPDATE nexus.beneficiary SET cv_file_id = 901 WHERE id = (SELECT min(id) FROM nexus.beneficiary);
            INSERT INTO nexus.document_template (id, document_kind, project_id, internship_type_id, name, file_id,
                                                 created_at, created_by, updated_at, updated_by)
            SELECT 903, 'CONVENZIONE', p.id, t.id, 'Convenzione di prova', 902, now(), 'prova', now(), 'prova'
            FROM nexus.project p, nexus.internship_type t WHERE p.code = 'GOL' LIMIT 1;
            """;

    /** Le due aziende del seed con il comune (seed/demo-addresses.sql) e altre due come le lascia l'importazione. */
    private static final String LEGACY_COMPANIES = """
            UPDATE nexus.company SET legal_municipality_id = %1$d WHERE id IN (%2$d, %3$d);
            INSERT INTO nexus.company (id, name, vat_code, legal_address, legal_municipality_id, active, version,
                                       registry_vat_code, registry_name, registry_town, registry_cancelled,
                                       registry_outcome, created_at, created_by, updated_at, updated_by)
            VALUES (%4$d, 'Demo Scartata', '00000000000', 'Via Uno 1', %1$d, true, 1, '99000000097',
                    'DEMO ALTRA SOCIETA S.R.L.', 'FIRENZE', false, 'PROPOSED', now(), 'database-attuale', now(),
                    'registro-imprese'),
                   (%5$d, 'Demo Da Completare', '00000000000', 'Via Due 2', %1$d, true, 0, NULL, NULL, NULL, NULL,
                    NULL, now(), 'database-attuale', now(), 'database-attuale');
            INSERT INTO nexus.audit_event (id, entity_type, entity_id, action, changes, created_at, created_by)
            VALUES (893700000040099003, 'COMPANY', %4$d, 'IMPORT', '{"legacyNumber": 99003}', now() - interval '2 days',
                    'database-attuale'),
                   (893700000040099004, 'COMPANY', %5$d, 'IMPORT', '{"legacyNumber": 99004}', now() - interval '2 days',
                    'database-attuale'),
                   (9001, 'COMPANY', %4$d, 'REGISTRY_PROPOSE', '{"registryVatCode": {"before": null,
                    "after": "99000000097"}, "registryOutcome": {"before": null, "after": "PROPOSED"}}',
                    now() - interval '1 day', 'registro-imprese');
            """.formatted(FIRENZE, OFFICINA, LAVANDERIA, SCARTATA, A_MANO);

    /** Le modifiche a mano: i dati nell'azienda e le voci dell'audit come le scrive CompanyServiceImpl. */
    private static final String CHANGED_BY_HAND = """
            UPDATE nexus.company SET name = 'Officina cambiata due volte', vat_code = '99000000094',
                   legal_address = 'Via Cambiata 1', legal_municipality_id = %2$d, operating_address = 'Via Sede 5',
                   operating_municipality_id = %2$d, business_category_id = %3$d,
                   zone_id = (SELECT min(id) FROM nexus.zone WHERE active), reliability = 1, project_interest = 1,
                   training_ship = true, activity = NULL, active = false, phone = '+39 000 9999999',
                   version = version + 3, updated_by = 'operatore.cc'
            WHERE id = %1$d;
            INSERT INTO nexus.audit_event (id, entity_type, entity_id, action, changes, created_at, created_by)
            SELECT 9101, 'COMPANY', %1$d, 'UPDATE', '{
                     "name": {"before": "Demo Officina Bianchi", "after": "Officina cambiata"},
                     "vatCode": {"before": "99000000091", "after": "99000000094"},
                     "legalAddress": {"before": "Via dei Motori 12", "after": "Via Cambiata 1"},
                     "legalMunicipality": {"before": "Firenze (FI)", "after": "Prato (PO)"},
                     "operatingAddress": {"before": null, "after": "Via Sede 5"},
                     "operatingMunicipality": {"before": null, "after": "Prato (PO)"},
                     "businessCategory": {"before": "Officine Auto-Moto", "after": "Lavanderia"},
                     "reliability": {"before": 3, "after": 1},
                     "projectInterest": {"before": 2, "after": 1},
                     "trainingShip": {"before": false, "after": true},
                     "phone": {"redacted": true}}'::jsonb
                   || jsonb_build_object('zone', jsonb_build_object('before', NULL::text, 'after', z.name)),
                   now() - interval '3 hours', 'operatore.cc'
            FROM nexus.zone z WHERE z.id = (SELECT min(id) FROM nexus.zone WHERE active);
            INSERT INTO nexus.audit_event (id, entity_type, entity_id, action, changes, created_at, created_by)
            VALUES (9102, 'COMPANY', %1$d, 'UPDATE', '{
                      "name": {"before": "Officina cambiata", "after": "Officina cambiata due volte"},
                      "activity": {"before": "Riparazione di auto e moto", "after": null}}',
                    now() - interval '2 hours', 'operatore.cc'),
                   (9103, 'COMPANY', %1$d, 'DEACTIVATE', '{"active": {"before": true, "after": false}}',
                    now() - interval '1 hour', 'operatore.cc'),
                   (9104, 'COMPANY', %1$d, 'NOTE_ADD', '{}', now(), 'operatore.cc'),
                   (9105, 'COMPANY', %1$d, 'ATECO_ADD', '{}', now(), 'operatore.cc'),
                   (9106, 'COMPANY', %1$d, 'LEGAL_REPRESENTATIVE', '{}', now(), 'operatore.cc');
            INSERT INTO nexus.company_note (id, company_id, text, created_at, created_by)
            VALUES (9201, %1$d, 'Nota aggiunta a mano.', now(), 'operatore.cc');
            INSERT INTO nexus.company_ateco_code (id, company_id, code, description, created_at, created_by)
            VALUES (9301, %1$d, '45.20.10', 'Riparazioni', now(), 'operatore.cc');
            INSERT INTO nexus.company_legal_representative (id, company_id, first_name, last_name, version, created_at,
                                                            created_by, updated_at, updated_by)
            VALUES (9401, %1$d, 'Nome', 'Cognome', 0, now(), 'operatore.cc', now(), 'operatore.cc');

            UPDATE nexus.company SET vat_code = '99000000098', registry_outcome = 'APPLIED', version = version + 1
            WHERE id = %4$d;
            INSERT INTO nexus.audit_event (id, entity_type, entity_id, action, changes, created_at, created_by)
            VALUES (9111, 'COMPANY', %4$d, 'REGISTRY_ACCEPT', '{
                      "vatCode": {"before": "00000000000", "after": "99000000098"},
                      "registryVatCode": {"before": null, "after": "99000000098"},
                      "registryOutcome": {"before": "PROPOSED", "after": "APPLIED"}}', now(), 'operatore.cc');

            UPDATE nexus.company SET registry_outcome = 'REJECTED', version = version + 1 WHERE id = %5$d;
            INSERT INTO nexus.audit_event (id, entity_type, entity_id, action, changes, created_at, created_by)
            VALUES (9121, 'COMPANY', %5$d, 'REGISTRY_REJECT', '{
                      "registryVatCode": {"before": null, "after": "99000000097"},
                      "registryOutcome": {"before": "PROPOSED", "after": "REJECTED"}}', now(), 'operatore.cc');

            UPDATE nexus.company SET vat_code = '12345678903', version = version + 1 WHERE id = %6$d;
            INSERT INTO nexus.audit_event (id, entity_type, entity_id, action, changes, created_at, created_by)
            VALUES (9131, 'COMPANY', %6$d, 'UPDATE', '{"vatCode": {"before": "00000000000", "after": "12345678903"}}',
                    now(), 'operatore.cc');
            """.formatted(OFFICINA, PRATO, LAVANDERIE, LAVANDERIA, SCARTATA, A_MANO);

    /** Righe di ogni tabella, aziende, audit e contatori: quello che la prova a vuoto e gli errori non toccano. */
    private static String snapshot() throws SQLException {
        try (Connection c = connection()) {
            return snapshot(c);
        }
    }

    private static String snapshot(Connection c) throws SQLException {
        List<String> parts = new ArrayList<>();
        for (String table : strings(c, "SELECT tablename FROM pg_tables WHERE schemaname = 'nexus' ORDER BY 1")) {
            parts.add(table + "=" + count(c, table));
        }
        parts.addAll(strings(c, "SELECT c::text FROM nexus.company c ORDER BY id"));
        parts.addAll(strings(c, "SELECT a::text FROM nexus.audit_event a ORDER BY id"));
        parts.addAll(strings(c, """
                SELECT sequencename || '=' || coalesce(last_value::text, '-') FROM pg_sequences
                WHERE schemaname = 'nexus' ORDER BY 1"""));
        return String.join("\n", parts);
    }

    /** Il resoconto: numero della voce e righe, dalle righe come «10 | aziende … | 4». */
    private static Map<Integer, Long> report(ExecResult result) {
        Map<Integer, Long> lines = new LinkedHashMap<>();
        Matcher m = Pattern.compile("(?m)^\\s*(\\d+)\\s*\\|[^|]*\\|\\s*(\\d+)\\s*$").matcher(result.getStdout());
        while (m.find()) {
            lines.put(Integer.valueOf(m.group(1)), Long.valueOf(m.group(2)));
        }
        return lines;
    }

    private static ExecResult runScript(String confirmation) {
        List<String> command = new ArrayList<>(List.of("psql", "-X", "-v", "ON_ERROR_STOP=1"));
        if (confirmation != null) {
            command.addAll(List.of("-v", "conferma=" + confirmation));
        }
        command.addAll(List.of("-U", POSTGRES.getUsername(), "-d", POSTGRES.getDatabaseName(), "-f", SCRIPT));
        try {
            return POSTGRES.execInContainer(command.toArray(String[]::new));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
    }

    private static long count(Connection c, String tableAndFilter) throws SQLException {
        return longs(c, "SELECT count(*) FROM nexus." + tableAndFilter).getFirst();
    }

    private static Map<String, Long> counts(Connection c, List<String> tables) throws SQLException {
        Map<String, Long> result = new LinkedHashMap<>();
        for (String table : tables) {
            result.put(table, count(c, table));
        }
        return result;
    }

    private static List<Long> longs(Connection c, String sql) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            List<Long> values = new ArrayList<>();
            while (rs.next()) {
                values.add(rs.getLong(1));
            }
            return values;
        }
    }

    private static List<String> strings(Connection c, String sql) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            List<String> values = new ArrayList<>();
            while (rs.next()) {
                values.add(rs.getString(1));
            }
            return values;
        }
    }

    private static List<String> row(Connection c, String sql) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            assertThat(rs.next()).as(sql).isTrue();
            List<String> values = new ArrayList<>();
            for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                values.add(rs.getString(i));
            }
            return values;
        }
    }

    /** application.yml più application-seed.yml: come Spring Boot all'avvio con il profilo seed. */
    private static Properties config() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yml"), new ClassPathResource("application-seed.yml"));
        return yaml.getObject();
    }
}
