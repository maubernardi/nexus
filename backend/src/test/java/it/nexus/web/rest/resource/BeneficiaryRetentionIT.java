package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.TestcontainersConfiguration;
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.AuditEvent;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.Internship;
import it.nexus.domain.Project;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Ticket;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.RetentionStatus;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.InternshipRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.services.BeneficiaryRetentionService;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.TestFiscalCodes;
import it.nexus.support.WorkflowScenarios.Actors;
import it.nexus.support.WorkflowScenarios.Place;

/**
 * Conservazione dei dati dei beneficiari (US-1303): segno notturno, anonimizzazione confermata o dati tenuti. 10 anni
 * dall'ultima attività delle segnalazioni o dalla registrazione; la modifica della scheda non conta (US-1314).
 */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class BeneficiaryRetentionIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired BeneficiaryRetentionService retention;
    @Autowired BeneficiaryRepository beneficiaries;
    @Autowired TicketRepository tickets;
    @Autowired InternshipRepository internships;
    @Autowired AuditEventRepository audit;
    @Autowired JdbcTemplate jdbc;

    private Actors actors;
    private Place place;
    private Project gol;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
        place = scenarios.place();
        gol = scenarios.project("GOL", actors.tutor1(), actors.tutor2());
    }

    /** Più di 10 anni fa (US-1314). */
    private static final Instant OLD = Instant.now().minus(10 * 366L + 30, ChronoUnit.DAYS);

    private void age(String table, Long id, Instant when) {
        java.sql.Timestamp at = java.sql.Timestamp.from(when);
        jdbc.update("UPDATE " + table + " SET created_at = ?, updated_at = ? WHERE id = ?", at, at, id);
    }

    /** Beneficiario di tutor1 con una segnalazione chiusa e la scheda del tirocinio, fermo da più di 10 anni. */
    private Beneficiary inactive() {
        Beneficiary beneficiary = scenarios.beneficiary(actors.tutor1(), place);
        beneficiary.setConstraints("Solo mattina");
        beneficiary.setFiscalCode(TestFiscalCodes.next());
        // nascita e residenza nella scheda del beneficiario (US-208)
        beneficiary.setBirthDate(LocalDate.of(1995, 1, 1));
        beneficiary.setBirthPlace("Firenze");
        beneficiary.setResidenceMunicipality(scenarios.municipality("Firenze", "FI"));
        beneficiary.setResidenceStreet("Via Roma");
        beneficiary.setResidenceStreetNumber("1");
        beneficiaries.saveAndFlush(beneficiary);
        Ticket ticket = TestEntities.ticket(actors.tutor1(), gol, beneficiary, place.category());
        ticket.setStatus(TicketStatus.CLOSED);
        tickets.saveAndFlush(ticket);
        Internship internship = new Internship(ticket);
        internship.setNotes("Note del Tutor");
        internships.saveAndFlush(internship);
        age("beneficiary", beneficiary.getId(), OLD);
        age("ticket", ticket.getId(), OLD);
        age("internship", internship.getId(), OLD);
        return beneficiary;
    }

    private static String id(Beneficiary b) {
        return TsidMapper.toExternal(b.getId());
    }

    private Beneficiary reload(Beneficiary b) {
        return beneficiaries.findById(b.getId()).orElseThrow();
    }

    private List<String> actions(Beneficiary b) {
        return audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY, b.getId()).stream()
                .map(AuditEvent::getAction).toList();
    }

    /** Scheda valida del beneficiario, per provare la modifica. */
    private String form() {
        return """
                {"firstName": "Mario", "lastName": "Rossi", "fiscalCode": "%s", "birthYear": 1995, "gender": "M",
                 "nationality": "IT", "citizenship": "IT", "residenceZoneId": "%s",
                 "licenseTypes": [], "hasVehicle": false, "hasLaw68": false, "languages": [],
                 "careAgencyId": "%s"}
                """.formatted(TestFiscalCodes.next(), TsidMapper.toExternal(place.zone().getId()),
                TsidMapper.toExternal(scenarios.careAgency().getId()));
    }

    @Test
    void modificaDellaScheda_nonContaComeAttivita() throws Exception {
        Beneficiary old = inactive();
        Beneficiary edited = inactive();
        // la scheda la modifica chi l'ha in carico (US-1414): presa in carico registrata più di 10 anni fa
        java.sql.Timestamp longAgo = java.sql.Timestamp.from(OLD);
        long tutoringId = 915606978083600400L;
        for (Beneficiary b : List.of(old, edited)) {
            jdbc.update("INSERT INTO tutoring (id, beneficiary_id, project_id, tutor_id, with_diary, started_at, "
                    + "created_at, created_by, updated_at, updated_by) VALUES (?, ?, ?, ?, false, ?, ?, 'test', ?, "
                    + "'test')", tutoringId++, b.getId(), gol.getId(), actors.tutor1().getId(), longAgo, longAgo,
                    longAgo);
        }
        retention.review(Instant.now());

        // segnato: la modifica non toglie il segno, né la notte dopo
        mockMvc.perform(put("/api/v1/beneficiaries/" + id(old)).header(USER, "tutor1")
                        .contentType(MediaType.APPLICATION_JSON).content(form()))
                .andExpect(status().isOk());
        assertThat(reload(old).getRetention()).isEqualTo(RetentionStatus.TO_ANONYMIZE);
        // non ancora segnato: modificato oggi, la notte lo segna lo stesso
        jdbc.update("UPDATE beneficiary SET anonymization_due_since = NULL WHERE id = ?", edited.getId());
        mockMvc.perform(put("/api/v1/beneficiaries/" + id(edited)).header(USER, "tutor1")
                        .contentType(MediaType.APPLICATION_JSON).content(form()))
                .andExpect(status().isOk());
        assertThat(retention.review(Instant.now())).isEqualTo(1);
        assertThat(reload(old).getRetention()).isEqualTo(RetentionStatus.TO_ANONYMIZE);
        assertThat(reload(edited).getRetention()).isEqualTo(RetentionStatus.TO_ANONYMIZE);
        assertThat(actions(old)).doesNotContain("ANONYMIZATION_CANCELLED");
    }

    @Test
    void senzaSegnalazioni_siContaDallaRegistrazione() {
        Beneficiary registered11YearsAgo = scenarios.beneficiary(actors.tutor1(), place);
        Beneficiary registered3YearsAgo = scenarios.beneficiary(actors.tutor1(), place);
        beneficiaries.flush();
        age("beneficiary", registered11YearsAgo.getId(), OLD);
        age("beneficiary", registered3YearsAgo.getId(), Instant.now().minus(3 * 366L, ChronoUnit.DAYS));

        assertThat(retention.review(Instant.now())).isEqualTo(1);

        assertThat(reload(registered11YearsAgo).getRetention()).isEqualTo(RetentionStatus.TO_ANONYMIZE);
        assertThat(reload(registered3YearsAgo).getRetention()).isNull();
    }

    @Test
    void lAvvioDelTutoraggio_contaComeAttivita() {
        // registrato 11 anni fa e mai segnalato, ma con un tutoraggio avviato un anno fa (US-1403)
        Beneficiary followed = scenarios.beneficiary(actors.tutor1(), place);
        beneficiaries.flush();
        age("beneficiary", followed.getId(), OLD);
        Instant oneYearAgo = Instant.now().minus(366, ChronoUnit.DAYS);
        jdbc.update("INSERT INTO tutoring (id, beneficiary_id, project_id, tutor_id, with_diary, started_at, created_at,"
                + " created_by, updated_at, updated_by) VALUES (915606978083600201, ?, ?, ?, true, ?, ?, 'test', ?, 'test')",
                followed.getId(), gol.getId(), actors.tutor1().getId(), java.sql.Timestamp.from(oneYearAgo),
                java.sql.Timestamp.from(oneYearAgo), java.sql.Timestamp.from(oneYearAgo));

        assertThat(retention.review(Instant.now())).isZero();

        assertThat(reload(followed).getRetention()).isNull();
    }

    @Test
    void unIncontroDelDiario_contaComeAttivita() {
        // registrato e in tutoraggio da più di 10 anni, ma con un incontro registrato un anno fa (US-1404)
        Beneficiary followed = scenarios.beneficiary(actors.tutor1(), place);
        beneficiaries.flush();
        age("beneficiary", followed.getId(), OLD);
        java.sql.Timestamp old = java.sql.Timestamp.from(OLD);
        java.sql.Timestamp oneYearAgo = java.sql.Timestamp.from(Instant.now().minus(366, ChronoUnit.DAYS));
        jdbc.update("INSERT INTO tutoring (id, beneficiary_id, project_id, tutor_id, with_diary, started_at, created_at,"
                + " created_by, updated_at, updated_by) VALUES (915606978083600301, ?, ?, ?, true, ?, ?, 'test', ?, 'test')",
                followed.getId(), gol.getId(), actors.tutor1().getId(), old, old, old);
        jdbc.update("INSERT INTO tutoring_meeting (id, tutoring_id, meeting_date, meeting_type_id, notes, created_at,"
                + " created_by, updated_at, updated_by) VALUES (915606978083600302, 915606978083600301, current_date"
                + " - 366, 893700000000000541, 'Colloquio', ?, 'test', ?, 'test')", oneYearAgo, oneYearAgo);

        assertThat(retention.review(Instant.now())).isZero();

        assertThat(reload(followed).getRetention()).isNull();
    }

    @Test
    void periodoAllungato_ilSegnoSiToglie() {
        // segnato con i 2 anni di prima, l'ultima segnalazione si è mossa 3 anni fa
        Beneficiary old = inactive();
        Instant threeYearsAgo = Instant.now().minus(3 * 366L, ChronoUnit.DAYS);
        jdbc.update("UPDATE ticket SET updated_at = ? WHERE beneficiary_id = ?", java.sql.Timestamp.from(threeYearsAgo),
                old.getId());
        jdbc.update("UPDATE beneficiary SET anonymization_due_since = ? WHERE id = ?",
                java.sql.Timestamp.from(Instant.now().minus(30, ChronoUnit.DAYS)), old.getId());

        assertThat(retention.review(Instant.now())).isZero();

        assertThat(reload(old).getRetention()).isNull();
        assertThat(actions(old)).containsExactly("ANONYMIZATION_CANCELLED");
    }

    private ResultActions keep(String user, Beneficiary b, String reason) throws Exception {
        return mockMvc.perform(post("/api/v1/beneficiaries/" + id(b) + "/keep").header(USER, user)
                .contentType(MediaType.APPLICATION_JSON).content("{\"reason\": \"" + reason + "\"}"));
    }

    @Test
    void ilJobSegnaSoloChiNonHaAttivitaDa10Anni_eNonTocca_updatedAt() {
        Beneficiary old = inactive();
        Beneficiary recent = scenarios.beneficiary(actors.tutor1(), place);
        Instant before = jdbc.queryForObject("SELECT updated_at FROM beneficiary WHERE id = ?", java.sql.Timestamp.class,
                old.getId()).toInstant();

        assertThat(retention.review(Instant.now())).isEqualTo(1);

        assertThat(reload(old).getRetention()).isEqualTo(RetentionStatus.TO_ANONYMIZE);
        assertThat(reload(recent).getRetention()).isNull();
        // il segno non è un'attività: la notte dopo il beneficiario resta da anonimizzare
        assertThat(jdbc.queryForObject("SELECT updated_at FROM beneficiary WHERE id = ?", java.sql.Timestamp.class,
                old.getId()).toInstant()).isEqualTo(before);
        assertThat(retention.review(Instant.now())).isZero();
        assertThat(reload(old).getRetention()).isEqualTo(RetentionStatus.TO_ANONYMIZE);
        assertThat(actions(old)).containsExactly("ANONYMIZATION_DUE");
    }

    @Test
    void nuovaAttivita_ilSegnoSiToglie() throws Exception {
        Beneficiary old = inactive();
        retention.review(Instant.now());

        // la sua segnalazione si muove: alla notte dopo il segno si toglie
        // clock_timestamp(): nel test now() è l'inizio della transazione, prima del segno
        jdbc.update("UPDATE ticket SET updated_at = clock_timestamp() WHERE beneficiary_id = ?", old.getId());
        retention.review(Instant.now());

        assertThat(reload(old).getRetention()).isNull();
        assertThat(actions(old)).containsExactly("ANONYMIZATION_DUE", "ANONYMIZATION_CANCELLED");
    }

    @Test
    void ilTutorAnonimizza_restanoLeIniziali_eLaSchedaDelTirocinioSiSvuota() throws Exception {
        Beneficiary old = inactive();
        retention.review(Instant.now());
        // un tutoraggio di più di 10 anni fa con un incontro del diario (US-1404)
        java.sql.Timestamp longAgo = java.sql.Timestamp.from(OLD);
        jdbc.update("INSERT INTO tutoring (id, beneficiary_id, project_id, tutor_id, with_diary, started_at, closed_at,"
                + " outcome, created_at, created_by, updated_at, updated_by)"
                + " VALUES (915606978083600311, ?, ?, ?, true, ?, ?, 'CONCLUDED', ?, 'test', ?, 'test')",
                old.getId(), gol.getId(), actors.tutor1().getId(), longAgo, longAgo, longAgo, longAgo);
        jdbc.update("INSERT INTO tutoring_meeting (id, tutoring_id, meeting_date, meeting_type_id, notes, created_at,"
                + " created_by, updated_at, updated_by) VALUES (915606978083600312, 915606978083600311, current_date"
                + " - 4000, 893700000000000541, 'Disponibile la mattina', ?, 'test', ?, 'test')", longAgo, longAgo);

        mockMvc.perform(get("/api/v1/beneficiaries").header(USER, "tutor1"))
                .andExpect(jsonPath("$[?(@.id == '" + id(old) + "')].retention", contains("TO_ANONYMIZE")));
        mockMvc.perform(post("/api/v1/beneficiaries/" + id(old) + "/anonymize").header(USER, "tutor1"))
                .andExpect(status().isNoContent());

        Beneficiary anonymized = reload(old);
        assertThat(anonymized.getFirstName()).isEqualTo("M");
        assertThat(anonymized.getLastName()).isEqualTo("R");
        assertThat(anonymized.getConstraints()).isNull();
        // il codice fiscale si cancella (US-207)
        assertThat(anonymized.getFiscalCode()).isNull();
        // nascita e residenza si cancellano, l'anno resta (US-208)
        assertThat(anonymized.getBirthDate()).isNull();
        assertThat(anonymized.getBirthPlace()).isNull();
        assertThat(anonymized.getResidenceMunicipality()).isNull();
        assertThat(anonymized.getResidenceStreet()).isNull();
        assertThat(anonymized.getResidenceStreetNumber()).isNull();
        assertThat(anonymized.getBirthYear()).isEqualTo(1995);
        assertThat(anonymized.getRetention()).isEqualTo(RetentionStatus.ANONYMIZED);
        Internship internship = internships.findByBeneficiaryId(old.getId()).getFirst();
        assertThat(internship.getNotes()).isNull();
        // le note degli incontri si cancellano; data e tipologia restano
        assertThat(jdbc.queryForObject("SELECT notes FROM tutoring_meeting WHERE id = 915606978083600312",
                String.class)).isEqualTo("Note cancellate con l'anonimizzazione.");
        assertThat(actions(old)).containsExactly("ANONYMIZATION_DUE", "ANONYMIZE");
        // nell'audit nessun valore personale
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY, old.getId())
                .getLast().getChanges().toString()).doesNotContain("Mario", "Rossi", "mattina");

        // anonimizzato: non si modifica, non si segnala, non si anonimizza due volte
        mockMvc.perform(put("/api/v1/beneficiaries/" + id(old)).header(USER, "tutor1")
                        .contentType(MediaType.APPLICATION_JSON).content(form()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Il beneficiario è anonimizzato: i suoi dati non si modificano più"));
        mockMvc.perform(post("/api/v1/beneficiaries/" + id(old) + "/anonymize").header(USER, "admin"))
                .andExpect(status().isBadRequest());
        assertThat(retention.review(Instant.now())).isZero();
    }

    @Test
    void lAdminTieneIDati_conIlMotivo_eNonVieneSegnatoPiu() throws Exception {
        Beneficiary old = inactive();
        retention.review(Instant.now());

        mockMvc.perform(get("/api/v1/beneficiaries/all").param("toAnonymize", "true").header(USER, "admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(id(old))))
                .andExpect(jsonPath("$[0].ownerTutorName").value("Nome Cognome"));
        keep("admin", old, " ").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("reason"));
        keep("admin", old, "Contenzioso in corso").andExpect(status().isNoContent());

        assertThat(reload(old).getRetention()).isEqualTo(RetentionStatus.KEPT);
        assertThat(reload(old).getKeptReason()).isEqualTo("Contenzioso in corso");
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY, old.getId())
                .getLast().getReason()).isEqualTo("Contenzioso in corso");
        mockMvc.perform(get("/api/v1/beneficiaries/all").header(USER, "admin"))
                .andExpect(jsonPath("$[*].retention", hasItem("KEPT")));
        // tenuto per sempre: la notte non lo segna più
        jdbc.update("UPDATE beneficiary SET updated_at = now() - interval '3 years' WHERE id = ?", old.getId());
        assertThat(retention.review(Instant.now())).isZero();
    }

    @Test
    void numeroDaAnonimizzare_perLaHomeDellAdmin() throws Exception {
        String count = "/api/v1/beneficiaries/to-anonymize-count";
        Beneficiary first = inactive();
        inactive();
        mockMvc.perform(get(count).header(USER, "admin")).andExpect(status().isOk()).andExpect(jsonPath("$").value(0));
        retention.review(Instant.now());
        mockMvc.perform(get(count).header(USER, "admin")).andExpect(jsonPath("$").value(2));

        // tenuto per sempre: non conta più (US-1315)
        keep("admin", first, "Contenzioso in corso").andExpect(status().isNoContent());
        mockMvc.perform(get(count).header(USER, "admin")).andExpect(jsonPath("$").value(1));
        mockMvc.perform(get(count).header(USER, "tutor1")).andExpect(status().isForbidden());
        mockMvc.perform(get(count).header(USER, "operatore.cc")).andExpect(status().isForbidden());
    }

    @Test
    void decideSoloLAdminOIlSuoTutor_eSoloSeEDaAnonimizzare() throws Exception {
        Beneficiary old = inactive();
        Beneficiary recent = scenarios.beneficiary(actors.tutor1(), place);
        retention.review(Instant.now());

        mockMvc.perform(post("/api/v1/beneficiaries/" + id(old) + "/anonymize").header(USER, "tutor2"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/beneficiaries/" + id(old) + "/anonymize").header(USER, "operatore.cc"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/beneficiaries/all").header(USER, "tutor1")).andExpect(status().isForbidden());
        keep("tutor1", recent, "Motivo").andExpect(status().isBadRequest());
        assertThat(reload(old).getRetention()).isEqualTo(RetentionStatus.TO_ANONYMIZE);
    }
}
