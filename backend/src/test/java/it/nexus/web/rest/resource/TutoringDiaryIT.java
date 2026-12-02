package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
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
import it.nexus.domain.MeetingType;
import it.nexus.domain.Project;
import it.nexus.domain.Tutoring;
import it.nexus.domain.UserProject;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.MeetingTypeRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.WorkflowScenarios.Actors;
import it.nexus.support.WorkflowScenarios.Place;
import jakarta.persistence.EntityManager;

/**
 * Diario degli incontri (US-1404): lo scrive e lo corregge il Tutor del tutoraggio finché è aperto (Q17), con data non
 * futura, tipologia del progetto o «Pregresso» e note; le note le leggono lui e il Coordinatore, gli altri Tutor del
 * progetto date e tipologie (Q20); chi non è del progetto, il Call Center e l'ADMIN no. Le note mai nell'audit.
 */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class TutoringDiaryIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;
    private static final String NOTES = "Colloquio sul curriculum: dato delicato di prova";

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired AppUserRepository users;
    @Autowired ProjectRepository projects;
    @Autowired UserProjectRepository userProjects;
    @Autowired TutoringRepository tutorings;
    @Autowired MeetingTypeRepository meetingTypes;
    @Autowired AuditEventRepository audit;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager entityManager;

    private Actors actors;
    private Place place;
    /** GOL con il tutoraggio e le tipologie A3 e B3: tutor1 e tutor2. */
    private Project gol;
    /** POLIS con il tutoraggio e la tipologia Orientamento: solo tutor2. */
    private Project polis;
    private MeetingType a3;
    private MeetingType b3;
    private MeetingType orientation;
    private MeetingType prior;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
        rename(actors.tutor1(), "Mario", "Rossi");
        rename(actors.tutor2(), "Lucia", "Verdi");
        place = scenarios.place();
        a3 = meetingTypes.saveAndFlush(new MeetingType("A3_TEST", "A3"));
        b3 = meetingTypes.saveAndFlush(new MeetingType("B3_TEST", "B3"));
        orientation = meetingTypes.saveAndFlush(new MeetingType("ORIENTAMENTO_TEST", "Orientamento"));
        prior = meetingTypes.findByCode(MeetingType.PRIOR).orElseThrow();
        gol = withTutoring(scenarios.project("GOL", actors.tutor1(), actors.tutor2()), a3, b3);
        polis = withTutoring(scenarios.project("POLIS", actors.tutor2()), orientation);
        today = LocalDate.now(TimeConfig.ZONE);
    }

    private void rename(AppUser user, String firstName, String lastName) {
        user.setFirstName(firstName);
        user.setLastName(lastName);
        users.saveAndFlush(user);
    }

    private Project withTutoring(Project project, MeetingType... types) {
        project.setTutoringEnabled(true);
        project.getMeetingTypes().addAll(List.of(types));
        return projects.saveAndFlush(project);
    }

    private Tutoring tutoring(AppUser tutor, Project project) {
        Beneficiary beneficiary = scenarios.beneficiary(tutor, place);
        return tutorings.saveAndFlush(new Tutoring(beneficiary, project, tutor, Instant.now()));
    }

    private static String id(Tutoring tutoring) {
        return TsidMapper.toExternal(tutoring.getId());
    }

    private static String id(MeetingType type) {
        return TsidMapper.toExternal(type.getId());
    }

    private static String form(LocalDate date, String typeId, String notes) {
        return """
                {"date": "%s", "meetingTypeId": "%s", "notes": "%s"}
                """.formatted(date, typeId, notes);
    }

    private ResultActions add(String user, Tutoring tutoring, String body) throws Exception {
        return mockMvc.perform(post("/api/v1/tutorings/" + id(tutoring) + "/meetings").header(USER, user)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions correct(String user, Tutoring tutoring, String meetingId, String body) throws Exception {
        return mockMvc.perform(put("/api/v1/tutorings/" + id(tutoring) + "/meetings/" + meetingId).header(USER, user)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions diary(String user, Tutoring tutoring) throws Exception {
        return mockMvc.perform(get("/api/v1/tutorings/" + id(tutoring) + "/meetings").header(USER, user));
    }

    private String added(Tutoring tutoring, LocalDate date, MeetingType type) throws Exception {
        return JsonPath.read(add("tutor1", tutoring, form(date, id(type), NOTES)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");
    }

    private List<AuditEvent> events(Tutoring tutoring) {
        return audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY,
                tutoring.getBeneficiary().getId());
    }

    @Test
    void ilTutorRegistraUnIncontro_eLoVedeConLeNote() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), gol);

        add("tutor1", tutoring, form(today.minusDays(1), id(a3), NOTES)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.date").value(today.minusDays(1).toString()))
                .andExpect(jsonPath("$.type.name").value("A3"))
                .andExpect(jsonPath("$.notes").value(NOTES));
        added(tutoring, today, prior);

        diary("tutor1", tutoring).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoringId").value(id(tutoring)))
                .andExpect(jsonPath("$.tutorName").value("Mario Rossi"))
                .andExpect(jsonPath("$.editable").value(true))
                .andExpect(jsonPath("$.notesVisible").value(true))
                // dal più recente
                .andExpect(jsonPath("$.meetings[*].type.name", contains("Pregresso", "A3")))
                .andExpect(jsonPath("$.meetings[1].notes").value(NOTES))
                // le tipologie attive del progetto per nome, «Pregresso» in fondo; non quelle di POLIS
                .andExpect(jsonPath("$.types[*].name", contains("A3", "B3", "Pregresso")));

        assertThat(events(tutoring)).last().satisfies(e -> {
            assertThat(e.getAction()).isEqualTo("MEETING_ADDED");
            assertThat(e.getChanges()).containsKeys("tutoring", "meeting", "date", "type", "notes");
            assertThat(e.getChanges().toString()).doesNotContain("delicato");
        });
    }

    @Test
    void iColleghiDelProgetto_dateETipologieSenzaNote_eNonScrivono() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), gol);
        added(tutoring, today, a3);

        diary("tutor2", tutoring).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutorName").value("Mario Rossi"))
                .andExpect(jsonPath("$.notesVisible").value(false))
                .andExpect(jsonPath("$.editable").value(false))
                .andExpect(jsonPath("$.meetings[0].type.name").value("A3"))
                .andExpect(jsonPath("$.meetings[0].date").value(today.toString()))
                .andExpect(jsonPath("$.meetings[0].notes").doesNotExist())
                .andExpect(jsonPath("$.types").isEmpty());
        add("tutor2", tutoring, form(today, id(a3), NOTES)).andExpect(status().isForbidden());
    }

    @Test
    void ilCoordinatoreLeggeLeNote() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), gol);
        added(tutoring, today, a3);
        UserProject assignment = userProjects.findById(new UserProject.Id(actors.tutor2().getId(), gol.getId()))
                .orElseThrow();
        assignment.setCoordinator(true);
        userProjects.saveAndFlush(assignment);

        diary("tutor2", tutoring).andExpect(jsonPath("$.notesVisible").value(true))
                .andExpect(jsonPath("$.editable").value(false))
                .andExpect(jsonPath("$.meetings[0].notes").value(NOTES));
    }

    @Test
    void chiNonEDelProgetto_ilCallCenterELAdmin_nonLoVedono() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor2(), polis);

        diary("tutor1", tutoring).andExpect(status().isNotFound());
        diary("operatore.cc", tutoring).andExpect(status().isForbidden());
        diary("admin", tutoring).andExpect(status().isForbidden());
        // nella scheda l'id del tutoraggio solo a chi vede il diario
        String beneficiary = "/api/v1/beneficiaries/" + TsidMapper.toExternal(tutoring.getBeneficiary().getId());
        mockMvc.perform(get(beneficiary).header(USER, "tutor2"))
                .andExpect(jsonPath("$.tutoring.open.id").value(id(tutoring)));
        mockMvc.perform(get(beneficiary).header(USER, "admin")).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.open.tutorName").value("Lucia Verdi"))
                .andExpect(jsonPath("$.tutoring.open.id").doesNotExist());
    }

    @Test
    void dataFutura_tipologiaDiUnAltroProgetto_noteVuoteOTroppoLunghe() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), gol);

        add("tutor1", tutoring, form(today.plusDays(1), id(a3), NOTES)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("date"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("La data dell'incontro non può essere futura"));
        add("tutor1", tutoring, form(today, id(orientation), NOTES)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("meetingTypeId"));
        add("tutor1", tutoring, form(today, id(a3), "  ")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("notes"));
        add("tutor1", tutoring, form(today, id(a3), "x".repeat(4001))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value("Massimo 4000 caratteri"));
        // gli incontri fatti prima di NEXUS, anche anni prima dell'avvio
        add("tutor1", tutoring, form(today.minusYears(3), id(prior), NOTES)).andExpect(status().isCreated());
    }

    @Test
    void correzione_nellAuditPrimaEDopo_delleNoteSoloCheSonoCambiate() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), gol);
        String meeting = added(tutoring, today.minusDays(2), a3);

        correct("tutor1", tutoring, meeting, form(today.minusDays(1), id(b3), "Note corrette e riservate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type.name").value("B3"))
                .andExpect(jsonPath("$.notes").value("Note corrette e riservate"));
        diary("tutor1", tutoring).andExpect(jsonPath("$.meetings[0].date").value(today.minusDays(1).toString()))
                .andExpect(jsonPath("$.meetings.length()").value(1));

        AuditEvent corrected = events(tutoring).getLast();
        assertThat(corrected.getAction()).isEqualTo("MEETING_CORRECTED");
        assertThat(corrected.getChanges()).containsKeys("date", "type", "notes");
        assertThat(corrected.getChanges().get("date")).isEqualTo(
                Map.of("before", today.minusDays(2).toString(), "after", today.minusDays(1).toString()));
        assertThat(corrected.getChanges().toString()).doesNotContain("riservate", "delicato");

        // una tipologia disattivata dopo resta all'incontro che la usa, ma non si sceglie più
        b3.setActive(false);
        meetingTypes.saveAndFlush(b3);
        correct("tutor1", tutoring, meeting, form(today, id(b3), NOTES)).andExpect(status().isOk());
        String other = added(tutoring, today, a3);
        correct("tutor1", tutoring, other, form(today, id(b3), NOTES)).andExpect(status().isBadRequest());
        // un incontro di un altro tutoraggio no
        Tutoring another = tutoring(actors.tutor1(), gol);
        correct("tutor1", another, meeting, form(today, id(a3), NOTES)).andExpect(status().isNotFound());
    }

    @Test
    void tutoraggioChiuso_ilDiarioNonSiModifica() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), gol);
        String meeting = added(tutoring, today, a3);
        jdbc.update("UPDATE tutoring SET closed_at = started_at, outcome = 'CONCLUDED' WHERE id = ?", tutoring.getId());
        entityManager.clear();

        add("tutor1", tutoring, form(today, id(a3), NOTES)).andExpect(status().isForbidden());
        correct("tutor1", tutoring, meeting, form(today, id(a3), NOTES)).andExpect(status().isForbidden());
        diary("tutor1", tutoring).andExpect(jsonPath("$.editable").value(false))
                .andExpect(jsonPath("$.meetings[0].notes").value(NOTES));
    }

    @Test
    void iMieiTutoraggi_ultimoIncontroENumero_eConservazione() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), gol);
        Long beneficiary = tutoring.getBeneficiary().getId();
        jdbc.update("UPDATE beneficiary SET anonymization_due_since = now() WHERE id = ?", beneficiary);
        // il segno scritto con SQL deve arrivare al servizio: niente entità già in memoria
        entityManager.clear();
        added(tutoring, today.minusDays(5), a3);
        added(tutoring, today.minusDays(1), prior);

        mockMvc.perform(get("/api/v1/tutorings").header(USER, "tutor1"))
                .andExpect(jsonPath("$.tutorings[0].lastMeetingDate").value(today.minusDays(1).toString()))
                .andExpect(jsonPath("$.tutorings[0].meetingCount").value(2));
        // un incontro è attività: non è più da anonimizzare (US-1314)
        entityManager.flush();
        assertThat(jdbc.queryForObject("SELECT anonymization_due_since IS NULL FROM beneficiary WHERE id = ?",
                Boolean.class, beneficiary)).isTrue();
    }
}
