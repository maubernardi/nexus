package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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

import com.jayway.jsonpath.JsonPath;

import it.nexus.TestcontainersConfiguration;
import it.nexus.config.TimeConfig;
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.AppUser;
import it.nexus.domain.AuditEvent;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.Project;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Ticket;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.support.TestFiscalCodes;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.WorkflowScenarios.Actors;
import it.nexus.support.WorkflowScenarios.Place;
import jakarta.persistence.EntityManager;

/**
 * Avvio del tutoraggio (US-1403): dalla scheda o con il codice fiscale esatto, un solo tutoraggio aperto, nessun avvio
 * con la segnalazione aperta di un altro Tutor (Q15) ma sì con la propria (PO, 02/12), il nome del Tutor solo a chi è
 * dello stesso progetto, la scheda al Tutor del tutoraggio (Q14).
 */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class TutoringIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired AppUserRepository users;
    @Autowired ProjectRepository projects;
    @Autowired BeneficiaryRepository beneficiaries;
    @Autowired TicketRepository tickets;
    @Autowired TutoringRepository tutorings;
    @Autowired AuditEventRepository audit;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager entityManager;

    private Actors actors;
    private Place place;
    /** GOL con il tutoraggio: tutor1 e tutor2. */
    private Project gol;
    /** POLIS con il tutoraggio: solo tutor2. */
    private Project polis;

    /** Ente scelto con la presa in carico, obbligatorio se la scheda non ce l'ha (PO, 10/12). */
    private String agencyId;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
        rename(actors.tutor1(), "Mario", "Rossi");
        rename(actors.tutor2(), "Lucia", "Verdi");
        place = scenarios.place();
        gol = withTutoring(scenarios.project("GOL", actors.tutor1(), actors.tutor2()));
        polis = withTutoring(scenarios.project("POLIS", actors.tutor2()));
        agencyId = TsidMapper.toExternal(scenarios.careAgency().getId());
    }

    private void rename(AppUser user, String firstName, String lastName) {
        user.setFirstName(firstName);
        user.setLastName(lastName);
        users.saveAndFlush(user);
    }

    private Project withTutoring(Project project) {
        project.setTutoringEnabled(true);
        return projects.saveAndFlush(project);
    }

    /** Beneficiario del Tutor con il codice fiscale, senza segnalazioni. */
    private Beneficiary beneficiaryOf(AppUser tutor) {
        Beneficiary beneficiary = scenarios.beneficiary(tutor, place);
        beneficiary.setFiscalCode(TestFiscalCodes.next());
        return beneficiaries.saveAndFlush(beneficiary);
    }

    private Ticket openTicket(AppUser tutor, Project project, Beneficiary beneficiary) {
        return tickets.saveAndFlush(TestEntities.ticket(tutor, project, beneficiary, place.category()));
    }

    private ResultActions start(String user, Beneficiary beneficiary, Project project) throws Exception {
        return start(user, beneficiary.getFiscalCode(), TsidMapper.toExternal(project.getId()));
    }

    private ResultActions start(String user, String fiscalCode, String projectId) throws Exception {
        return mockMvc.perform(post("/api/v1/tutorings").header(USER, user).contentType(MediaType.APPLICATION_JSON)
                .content(("{\"fiscalCode\": \"%s\", \"projectId\": \"%s\", \"startDate\": \"%s\", "
                        + "\"careAgencyId\": \"%s\"}")
                        .formatted(fiscalCode, projectId, LocalDate.now(TimeConfig.ZONE), agencyId)));
    }

    private ResultActions lookup(String user, String fiscalCode) throws Exception {
        return mockMvc.perform(post("/api/v1/beneficiaries/lookup").header(USER, user)
                .contentType(MediaType.APPLICATION_JSON).content("{\"fiscalCode\": \"%s\"}".formatted(fiscalCode)));
    }

    private ResultActions detail(String user, Beneficiary beneficiary) throws Exception {
        return mockMvc.perform(get("/api/v1/beneficiaries/" + id(beneficiary)).header(USER, user));
    }

    private static String id(Beneficiary beneficiary) {
        return TsidMapper.toExternal(beneficiary.getId());
    }

    private List<AuditEvent> events(Beneficiary beneficiary) {
        return audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY,
                beneficiary.getId());
    }

    @Test
    void avvioDallaScheda_tutoraggioApertoEAudit() throws Exception {
        Beneficiary mine = beneficiaryOf(actors.tutor1());
        detail("tutor1", mine).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.startable").value(true))
                .andExpect(jsonPath("$.tutoring.startProjects[0].code").value(gol.getCode()))
                .andExpect(jsonPath("$.tutoring.open").doesNotExist());

        String body = start("tutor1", mine, gol).andExpect(status().isCreated())
                .andExpect(jsonPath("$.beneficiaryId").value(id(mine)))
                .andReturn().getResponse().getContentAsString();

        String tutoringId = JsonPath.read(body, "$.id");
        assertThat(tutorings.findByBeneficiaryIdAndClosedAtIsNull(mine.getId())).hasValueSatisfying(t -> {
            assertThat(TsidMapper.toExternal(t.getId())).isEqualTo(tutoringId);
            assertThat(t.getProject().getId()).isEqualTo(gol.getId());
            assertThat(t.getTutor().getId()).isEqualTo(actors.tutor1().getId());
        });
        assertThat(events(mine)).last().satisfies(e -> {
            assertThat(e.getAction()).isEqualTo("TUTORING_STARTED");
            assertThat(e.getChanges()).containsKeys("project", "tutoring");
        });
        detail("tutor1", mine).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.open.mine").value(true))
                .andExpect(jsonPath("$.tutoring.open.tutorName").value("Mario Rossi"))
                .andExpect(jsonPath("$.tutoring.open.projectName").value(gol.getName()))
                .andExpect(jsonPath("$.tutoring.open.startedAt").exists())
                .andExpect(jsonPath("$.tutoring.startable").value(false))
                .andExpect(jsonPath("$.editable").value(true));
    }

    @Test
    void progettoNonSuo_rifiutato() throws Exception {
        Beneficiary mine = beneficiaryOf(actors.tutor1());

        start("tutor1", mine, polis).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("projectId"));
        assertThat(tutorings.findByBeneficiaryIdAndClosedAtIsNull(mine.getId())).isEmpty();
    }

    @Test
    void progettoSenzaTutoraggio_presaInCaricoSenzaDiario() throws Exception {
        Beneficiary mine = beneficiaryOf(actors.tutor1());
        Project off = scenarios.project("OFF", actors.tutor1());
        detail("tutor1", mine).andExpect(jsonPath("$.tutoring.startProjects[*].code", hasItem(off.getCode())));

        start("tutor1", mine, off).andExpect(status().isCreated());

        String tutoringId = tutorings.findByBeneficiaryIdAndClosedAtIsNull(mine.getId())
                .map(t -> {
                    assertThat(t.isWithDiary()).isFalse();
                    return TsidMapper.toExternal(t.getId());
                })
                .orElseThrow();
        detail("tutor1", mine).andExpect(jsonPath("$.tutoring.open.diary").value(false))
                .andExpect(jsonPath("$.tutoring.closable").value(true));
        mockMvc.perform(get("/api/v1/tutorings/" + tutoringId + "/meetings").header(USER, "tutor1"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/tutorings/" + tutoringId + "/meetings").header(USER, "tutor1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\": \"%s\", \"meetingTypeId\": \"%s\", \"notes\": \"Primo colloquio\"}"
                                .formatted(LocalDate.now(TimeConfig.ZONE), tutoringId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("non ha il diario")));
    }

    @Test
    void tutoraggioAccesoDopo_valeAnchePerLePreseInCaricoAperte_spentoResta() throws Exception {
        Beneficiary mine = beneficiaryOf(actors.tutor1());
        Project off = scenarios.project("OFF", actors.tutor1());
        start("tutor1", mine, off).andExpect(status().isCreated());
        detail("tutor1", mine).andExpect(jsonPath("$.tutoring.open.diary").value(false));

        // le funzionalità aggiunte valgono anche per il pregresso (PO, 10/12)
        features(off, true).andExpect(status().isOk());
        detail("tutor1", mine).andExpect(jsonPath("$.tutoring.open.diary").value(true));
        String id = TsidMapper.toExternal(tutorings.findByBeneficiaryIdAndClosedAtIsNull(mine.getId()).orElseThrow()
                .getId());
        mockMvc.perform(get("/api/v1/tutorings/" + id + "/meetings").header(USER, "tutor1"))
                .andExpect(status().isOk());

        // spegnendolo, la presa in carico aperta tiene il suo diario (US-1401)
        features(off, false).andExpect(status().isOk());
        detail("tutor1", mine).andExpect(jsonPath("$.tutoring.open.diary").value(true));
    }

    /** Funzionalità del progetto (US-1401); poi il contesto si pulisce come tra due richieste vere. */
    private ResultActions features(Project project, boolean tutoring) throws Exception {
        ResultActions result = mockMvc.perform(put("/api/v1/document-catalogs/projects/"
                + TsidMapper.toExternal(project.getId()) + "/features").header(USER, "admin")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"referrals\": true, \"tutoring\": %s}".formatted(tutoring)));
        entityManager.flush();
        entityManager.clear();
        return result;
    }

    @Test
    void conIlTutoraggioAcceso_laPresaInCaricoHaIlDiario() throws Exception {
        Beneficiary mine = beneficiaryOf(actors.tutor1());

        start("tutor1", mine, gol).andExpect(status().isCreated());

        assertThat(tutorings.findByBeneficiaryIdAndClosedAtIsNull(mine.getId()))
                .hasValueSatisfying(t -> assertThat(t.isWithDiary()).isTrue());
        detail("tutor1", mine).andExpect(jsonPath("$.tutoring.open.diary").value(true));
    }

    @Test
    void enteObbligatorio_loScegliChiPrendeInCarico() throws Exception {
        Beneficiary mine = beneficiaryOf(actors.tutor1());
        detail("tutor1", mine).andExpect(jsonPath("$.tutoring.careAgencyMissing").value(true));

        mockMvc.perform(post("/api/v1/tutorings").header(USER, "tutor1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fiscalCode\": \"%s\", \"projectId\": \"%s\", \"startDate\": \"%s\"}".formatted(
                                mine.getFiscalCode(), TsidMapper.toExternal(gol.getId()),
                                LocalDate.now(TimeConfig.ZONE))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("careAgencyId"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("Scegli l'ente che lo ha in carico"));
        assertThat(tutorings.findByBeneficiaryIdAndClosedAtIsNull(mine.getId())).isEmpty();

        start("tutor1", mine, gol).andExpect(status().isCreated());

        entityManager.flush();
        entityManager.clear();
        assertThat(beneficiaries.findById(mine.getId()).orElseThrow().getCareAgency().getId())
                .isEqualTo(TsidMapper.toInternal(agencyId));
        assertThat(events(mine)).last().satisfies(e -> {
            assertThat(e.getAction()).isEqualTo("TUTORING_STARTED");
            // l'ente è un dato della persona: nell'audit solo che è cambiato (GDPR)
            assertThat(e.getChanges()).containsKey("careAgency");
            assertThat(e.getChanges().toString()).doesNotContain(agencyId);
        });
        detail("tutor1", mine).andExpect(jsonPath("$.tutoring.careAgencyMissing").value(false));
    }

    @Test
    void conLEnteGiaNellaScheda_nonSiChiedeENonCambia() throws Exception {
        Beneficiary mine = beneficiaryOf(actors.tutor1());
        mine.setCareAgency(scenarios.careAgency());
        Long agency = beneficiaries.saveAndFlush(mine).getCareAgency().getId();

        mockMvc.perform(post("/api/v1/tutorings").header(USER, "tutor1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fiscalCode\": \"%s\", \"projectId\": \"%s\", \"startDate\": \"%s\"}".formatted(
                                mine.getFiscalCode(), TsidMapper.toExternal(gol.getId()),
                                LocalDate.now(TimeConfig.ZONE))))
                .andExpect(status().isCreated());

        entityManager.flush();
        entityManager.clear();
        assertThat(beneficiaries.findById(mine.getId()).orElseThrow().getCareAgency().getId()).isEqualTo(agency);
        assertThat(events(mine)).last().satisfies(e -> assertThat(e.getChanges()).doesNotContainKey("careAgency"));
    }

    /** Senza codice fiscale si prende in carico dalla scheda: il codice si scrive nella finestra (US-208). */
    @Test
    void senzaCodiceFiscale_siScriveNellaFinestraEdEntraNellaScheda() throws Exception {
        Beneficiary missing = scenarios.beneficiary(actors.tutor1(), place);
        String golId = TsidMapper.toExternal(gol.getId());
        detail("tutor1", missing).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.startable").value(true))
                .andExpect(jsonPath("$.tutoring.startProjects[0].code").value(gol.getCode()));

        // senza codice, o con quello di un altro beneficiario: errore sul campo, nessuna presa in carico
        startFromProfile("tutor1", missing, "", golId).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("fiscalCode"));
        Beneficiary other = beneficiaryOf(actors.tutor2());
        startFromProfile("tutor1", missing, other.getFiscalCode(), golId).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("fiscalCode"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value(containsString("già registrato")));
        assertThat(tutorings.findByBeneficiaryIdAndClosedAtIsNull(missing.getId())).isEmpty();

        String code = TestFiscalCodes.next();
        startFromProfile("tutor1", missing, code.toLowerCase(), golId).andExpect(status().isCreated());
        entityManager.flush();
        entityManager.clear();
        assertThat(beneficiaries.findById(missing.getId()).orElseThrow().getFiscalCode()).isEqualTo(code);
        // nell'audit solo «cambiato», mai il valore
        assertThat(events(missing).getLast().getChanges()).containsEntry("fiscalCode", Map.of("redacted", true));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_event WHERE changes::text LIKE ?", Long.class,
                "%" + code + "%")).isZero();
    }

    @Test
    void conIlCodiceNellaScheda_ilCodiceScrittoDeveEssereQuello() throws Exception {
        Beneficiary mine = beneficiaryOf(actors.tutor1());
        String golId = TsidMapper.toExternal(gol.getId());

        startFromProfile("tutor1", mine, TestFiscalCodes.next(), golId).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("fiscalCode"));
        startFromProfile("tutor1", mine, mine.getFiscalCode(), golId).andExpect(status().isCreated());
        assertThat(events(mine).getLast().getChanges()).doesNotContainKey("fiscalCode");
    }

    @Test
    void senzaCodice_soloChiNeVedeLaScheda() throws Exception {
        Beneficiary missing = scenarios.beneficiary(actors.tutor1(), place);

        startFromProfile("tutor2", missing, TestFiscalCodes.next(), TsidMapper.toExternal(polis.getId()))
                .andExpect(status().isNotFound());
        assertThat(tutorings.findByBeneficiaryIdAndClosedAtIsNull(missing.getId())).isEmpty();
    }

    /** «Prendi in carico» dalla scheda del beneficiario: con il suo id (US-208). */
    private ResultActions startFromProfile(String user, Beneficiary beneficiary, String fiscalCode, String projectId)
            throws Exception {
        return mockMvc.perform(post("/api/v1/tutorings").header(USER, user).contentType(MediaType.APPLICATION_JSON)
                .content(("{\"beneficiaryId\": \"%s\", \"fiscalCode\": \"%s\", \"projectId\": \"%s\", "
                        + "\"startDate\": \"%s\", \"careAgencyId\": \"%s\"}")
                        .formatted(id(beneficiary), fiscalCode, projectId, LocalDate.now(TimeConfig.ZONE), agencyId)));
    }

    @Test
    void anonimizzato_nonSiTrovaENonSiAvvia() throws Exception {
        Beneficiary anonymized = beneficiaryOf(actors.tutor1());
        String code = anonymized.getFiscalCode();
        anonymized.anonymize(Instant.now());
        beneficiaries.saveAndFlush(anonymized);

        lookup("tutor1", code).andExpect(status().isNotFound());
        start("tutor1", code, TsidMapper.toExternal(gol.getId())).andExpect(status().isNotFound());
    }

    @Test
    void soloIlTutor() throws Exception {
        Beneficiary mine = beneficiaryOf(actors.tutor1());
        for (String user : List.of("operatore.cc", "admin")) {
            start(user, mine, gol).andExpect(status().isForbidden());
            lookup(user, mine.getFiscalCode()).andExpect(status().isForbidden());
        }
        detail("operatore.cc", mine).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.startProjects").isEmpty())
                .andExpect(jsonPath("$.tutoring.startable").value(false));
    }

    @Test
    void ricercaConIlCodiceEsatto_eAvvioDiUnBeneficiarioDiAltri() throws Exception {
        // di tutor2, mai segnalato: tutor1 non lo vede e non lo trova nell'elenco
        Beneficiary others = beneficiaryOf(actors.tutor2());
        detail("tutor1", others).andExpect(status().isNotFound());

        // minuscole e spazi non contano
        lookup("tutor1", " " + others.getFiscalCode().toLowerCase(Locale.ROOT) + " ").andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id(others)))
                .andExpect(jsonPath("$.firstName").value("Mario"))
                .andExpect(jsonPath("$.birthYear").value(1995))
                .andExpect(jsonPath("$.visible").value(false))
                .andExpect(jsonPath("$.tutoring.startable").value(true));

        start("tutor1", others, gol).andExpect(status().isCreated());

        // Q14: ora lo vede, è nel suo elenco e ne modifica la scheda; il proprietario no
        mockMvc.perform(get("/api/v1/beneficiaries").header(USER, "tutor1")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '%s')]".formatted(id(others))).exists());
        detail("tutor1", others).andExpect(status().isOk()).andExpect(jsonPath("$.editable").value(true));
        detail("tutor2", others).andExpect(status().isOk()).andExpect(jsonPath("$.editable").value(false))
                .andExpect(jsonPath("$.tutoring.open.tutorName").value("Mario Rossi"));
        update("tutor2", others).andExpect(status().isForbidden());
        update("tutor1", others).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/beneficiaries").header(USER, "tutor2")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '%s')]".formatted(id(others))).exists());
    }

    @Test
    void codiceNonRegistratoOParziale() throws Exception {
        lookup("tutor1", TestFiscalCodes.next()).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Nessun beneficiario ha questo codice fiscale"));
        lookup("tutor1", "RSSMRA").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("fiscalCode"));
    }

    @Test
    void inTutoraggioNelloStessoProgetto_avvisoConIlTutor() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor2());
        start("tutor2", b, gol).andExpect(status().isCreated());

        start("tutor1", b, gol).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("In carico a Lucia Verdi"));
        start("tutor2", b, gol).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Lo hai già in carico tu"));
        assertThat(tutorings.findAll()).hasSize(1);
    }

    @Test
    void inTutoraggioInUnAltroProgetto_soloIlProgetto() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor2());
        start("tutor2", b, polis).andExpect(status().isCreated());

        start("tutor1", b, gol).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("In carico nel progetto " + polis.getName()))
                .andExpect(jsonPath("$.message", not(containsString("Verdi"))));
        lookup("tutor1", b.getFiscalCode()).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.open.projectName").value(polis.getName()))
                .andExpect(jsonPath("$.tutoring.open.tutorName").doesNotExist())
                .andExpect(jsonPath("$.tutoring.open.startedAt").doesNotExist())
                .andExpect(jsonPath("$.tutoring.startable").value(false));
    }

    @Test
    void segnalazioneApertaDiUnAltroTutor_avvioBloccato() throws Exception {
        Beneficiary sameProject = beneficiaryOf(actors.tutor2());
        openTicket(actors.tutor2(), gol, sameProject);
        Beneficiary otherProject = beneficiaryOf(actors.tutor2());
        openTicket(actors.tutor2(), polis, otherProject);

        start("tutor1", sameProject, gol).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ha una segnalazione aperta con Lucia Verdi"));
        start("tutor1", otherProject, gol).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ha una segnalazione aperta nel progetto " + polis.getName()));
        lookup("tutor1", sameProject.getFiscalCode()).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.openTicket.tutorName").value("Lucia Verdi"))
                .andExpect(jsonPath("$.tutoring.openTicket.mine").value(false))
                .andExpect(jsonPath("$.tutoring.startable").value(false));

        // chiusa la segnalazione, il tutoraggio si avvia
        Ticket closed = tickets.findFirstByBeneficiaryIdAndStatusNot(sameProject.getId(), TicketStatus.CLOSED)
                .orElseThrow();
        closed.setStatus(TicketStatus.CLOSED);
        tickets.saveAndFlush(closed);
        start("tutor1", sameProject, gol).andExpect(status().isCreated());
    }

    @Test
    void segnalazioneApertaPropria_ilTutoraggioSiAvviaELaSegnalazioneProsegue() throws Exception {
        Beneficiary own = beneficiaryOf(actors.tutor1());
        openTicket(actors.tutor1(), gol, own);
        Beneficiary ownElsewhere = beneficiaryOf(actors.tutor2());
        openTicket(actors.tutor2(), polis, ownElsewhere);

        detail("tutor1", own).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.openTicket").doesNotExist())
                .andExpect(jsonPath("$.tutoring.startable").value(true));
        start("tutor1", own, gol).andExpect(status().isCreated());
        // anche con la propria segnalazione in un altro progetto
        start("tutor2", ownElsewhere, gol).andExpect(status().isCreated());

        assertThat(tickets.findFirstByBeneficiaryIdAndStatusNot(own.getId(), TicketStatus.CLOSED)).isPresent();
        assertThat(tickets.findFirstByBeneficiaryIdAndStatusNot(ownElsewhere.getId(), TicketStatus.CLOSED)).isPresent();
        // per il collega dello stesso progetto ora blocca il tutoraggio
        start("tutor2", own, gol).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("In carico a Mario Rossi"));
    }

    @Test
    void unTutoraggioChiusoNonSiRiapre_ogniAvvioENuovo() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor1());
        String first = JsonPath.read(start("tutor1", b, gol).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");
        jdbc.update("UPDATE tutoring SET closed_at = started_at, outcome = 'CONCLUDED' WHERE beneficiary_id = ?",
                b.getId());

        String second = JsonPath.read(start("tutor1", b, gol).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");

        assertThat(second).isNotEqualTo(first);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM tutoring WHERE beneficiary_id = ?", Long.class, b.getId()))
                .isEqualTo(2L);
    }

    @Test
    void lAvvioContaComeAttivita_eTogliIlSegno() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor1());
        jdbc.update("UPDATE beneficiary SET anonymization_due_since = now() WHERE id = ?", b.getId());
        // il segno scritto con SQL deve arrivare al servizio: niente entità già in memoria
        entityManager.clear();

        start("tutor1", b, gol).andExpect(status().isCreated());

        entityManager.flush();
        assertThat(jdbc.queryForObject("SELECT anonymization_due_since IS NULL FROM beneficiary WHERE id = ?",
                Boolean.class, b.getId())).isTrue();
    }

    @Test
    void registrazioneConUnCodiceGiaPresente_diceDoveCercarlo() throws Exception {
        Beneficiary others = beneficiaryOf(actors.tutor2());
        mockMvc.perform(post("/api/v1/beneficiaries").header(USER, "tutor1").contentType(MediaType.APPLICATION_JSON)
                .content(form(others.getFiscalCode()))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value(containsString("Trova con il codice fiscale")));
    }

    @Test
    void laDataDiAvvio_laSceglieChiAvvia_nonFutura_nonPrimaDellaChiusuraPrecedente() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor1());
        LocalDate today = LocalDate.now(TimeConfig.ZONE);
        String gol = TsidMapper.toExternal(this.gol.getId());

        startOn("tutor1", b, gol, "").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("startDate"));
        startOn("tutor1", b, gol, today.plusDays(1).toString()).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value("La data di avvio non può essere futura"));
        // un tutoraggio passato, anche di mesi fa
        startOn("tutor1", b, gol, today.minusMonths(2).toString()).andExpect(status().isCreated());
        detail("tutor1", b).andExpect(jsonPath("$.tutoring.open.startedAt").value(today.minusMonths(2).toString()));
        assertThat(events(b).getLast().getChanges()).containsKey("startDate");

        // chiuso dieci giorni fa: il nuovo non parte prima
        jdbc.update("UPDATE tutoring SET closed_at = ?, outcome = 'CONCLUDED' WHERE beneficiary_id = ?",
                java.sql.Date.valueOf(today.minusDays(10)), b.getId());
        entityManager.clear();
        startOn("tutor1", b, gol, today.minusDays(11).toString()).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value(
                        ("La data di avvio non può essere prima della chiusura della presa in carico precedente "
                                + "(%s)").formatted(
                                today.minusDays(10)
                                        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")))));
        startOn("tutor1", b, gol, today.minusDays(10).toString()).andExpect(status().isCreated());
    }

    private ResultActions startOn(String user, Beneficiary beneficiary, String projectId, String date)
            throws Exception {
        String startDate = date.isEmpty() ? "" : ", \"startDate\": \"%s\"".formatted(date);
        return mockMvc.perform(post("/api/v1/tutorings").header(USER, user).contentType(MediaType.APPLICATION_JSON)
                .content("{\"fiscalCode\": \"%s\", \"projectId\": \"%s\", \"careAgencyId\": \"%s\"%s}".formatted(
                        beneficiary.getFiscalCode(), projectId, agencyId, startDate)));
    }

    /** Modifica della scheda con l'ente scelto alla presa in carico, che non si toglie (PO, 10/12). */
    private ResultActions update(String user, Beneficiary beneficiary) throws Exception {
        String form = form(beneficiary.getFiscalCode());
        return mockMvc.perform(put("/api/v1/beneficiaries/" + id(beneficiary)).header(USER, user)
                .contentType(MediaType.APPLICATION_JSON)
                .content(form.substring(0, form.lastIndexOf('}')) + ", \"careAgencyId\": \"" + agencyId + "\"}"));
    }

    /** Scheda valida del beneficiario. */
    private String form(String fiscalCode) {
        return """
                {"firstName": "Mario", "lastName": "Rossi", "fiscalCode": "%s", "birthYear": 1995, "gender": "M",
                 "nationality": "IT", "citizenship": "IT", "residenceZoneId": "%s",
                 "licenseTypes": [], "hasVehicle": false, "hasLaw68": false, "languages": []}
                """.formatted(fiscalCode, TsidMapper.toExternal(place.zone().getId()));
    }
}
