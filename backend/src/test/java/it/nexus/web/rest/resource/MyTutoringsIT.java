package it.nexus.web.rest.resource;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.TestcontainersConfiguration;
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.AppUser;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.Project;
import it.nexus.domain.Tutoring;
import it.nexus.domain.UserProject;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.WorkflowScenarios.Actors;
import it.nexus.support.WorkflowScenarios.Place;

/**
 * «I miei tutoraggi» (US-1408): i tutoraggi aperti del Tutor, per cognome e nome; il Coordinatore anche quelli dei
 * Tutor del suo progetto; ricerca per nome e cognome, filtro per progetto, a pagine come le aziende (US-513). In «/me»
 * se il Tutor vede la pagina.
 */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class MyTutoringsIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;
    private static final Instant NOW = Instant.now().truncatedTo(ChronoUnit.SECONDS);

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired AppUserRepository users;
    @Autowired ProjectRepository projects;
    @Autowired UserProjectRepository userProjects;
    @Autowired BeneficiaryRepository beneficiaries;
    @Autowired TutoringRepository tutorings;
    @Autowired JdbcTemplate jdbc;

    private Actors actors;
    private Place place;
    /** GOL con il tutoraggio: tutor1 e tutor2. */
    private Project gol;
    /** POLIS con il tutoraggio: solo tutor2. */
    private Project polis;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
        rename(actors.tutor1(), "Mario", "Rossi");
        rename(actors.tutor2(), "Lucia", "Verdi");
        place = scenarios.place();
        gol = withTutoring(scenarios.project("GOL", actors.tutor1(), actors.tutor2()), true);
        polis = withTutoring(scenarios.project("POLIS", actors.tutor2()), true);
    }

    private void rename(AppUser user, String firstName, String lastName) {
        user.setFirstName(firstName);
        user.setLastName(lastName);
        users.saveAndFlush(user);
    }

    private Project withTutoring(Project project, boolean enabled) {
        project.setTutoringEnabled(enabled);
        return projects.saveAndFlush(project);
    }

    /** Tutoraggio aperto di un beneficiario nuovo, con quel nome. */
    private Tutoring tutoring(AppUser tutor, Project project, String firstName, String lastName) {
        Beneficiary beneficiary = scenarios.beneficiary(tutor, place);
        beneficiary.setFirstName(firstName);
        beneficiary.setLastName(lastName);
        beneficiaries.saveAndFlush(beneficiary);
        return tutorings.saveAndFlush(new Tutoring(beneficiary, project, tutor, NOW));
    }

    /** «I miei tutoraggi» con i parametri a coppie: nome, valore. */
    private ResultActions mine(String user, String... params) throws Exception {
        MockHttpServletRequestBuilder request = get("/api/v1/tutorings").header(USER, user);
        for (int i = 0; i < params.length; i += 2) {
            request.param(params[i], params[i + 1]);
        }
        return mockMvc.perform(request);
    }

    private static String id(Project project) {
        return TsidMapper.toExternal(project.getId());
    }

    @Test
    void ilTutorVedeISuoiTutoraggiAperti_perCognomeENome() throws Exception {
        Tutoring bianchi = tutoring(actors.tutor1(), gol, "Anna", "Bianchi");
        tutoring(actors.tutor1(), gol, "Carlo", "Abate");
        tutoring(actors.tutor2(), gol, "Elena", "Conti");
        Tutoring closed = tutoring(actors.tutor1(), gol, "Paolo", "Chiuso");
        jdbc.update("UPDATE tutoring SET closed_at = started_at, outcome = 'CONCLUDED' WHERE id = ?", closed.getId());

        mine("tutor1").andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(25))
                .andExpect(jsonPath("$.tutorings[*].lastName", contains("Abate", "Bianchi")))
                .andExpect(jsonPath("$.tutorings[1].id").value(TsidMapper.toExternal(bianchi.getId())))
                .andExpect(jsonPath("$.tutorings[1].beneficiaryId")
                        .value(TsidMapper.toExternal(bianchi.getBeneficiary().getId())))
                .andExpect(jsonPath("$.tutorings[1].firstName").value("Anna"))
                .andExpect(jsonPath("$.tutorings[1].projectName").value(gol.getName()))
                .andExpect(jsonPath("$.tutorings[1].tutorName").value("Mario Rossi"))
                .andExpect(jsonPath("$.tutorings[1].startedAt").value(NOW.toString()))
                .andExpect(jsonPath("$.tutorings[1].mine").value(true))
                .andExpect(jsonPath("$.projects[*].name", contains(gol.getName())));
    }

    @Test
    void ilCoordinatoreVedeAncheQuelliDeiTutorDelSuoProgetto() throws Exception {
        tutoring(actors.tutor1(), gol, "Anna", "Bianchi");
        Tutoring colleague = tutoring(actors.tutor2(), gol, "Elena", "Conti");
        tutoring(actors.tutor2(), polis, "Franco", "Esposito");
        UserProject assignment = userProjects.findById(new UserProject.Id(actors.tutor1().getId(), gol.getId()))
                .orElseThrow();
        assignment.setCoordinator(true);
        userProjects.saveAndFlush(assignment);

        mine("tutor1").andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.tutorings[*].lastName", contains("Bianchi", "Conti")))
                .andExpect(jsonPath("$.tutorings[1].tutorName").value("Lucia Verdi"))
                .andExpect(jsonPath("$.tutorings[1].mine").value(false));
        // dal nome si apre la scheda: nel progetto le informazioni sono condivise (Q11)
        mockMvc.perform(get("/api/v1/beneficiaries/" + TsidMapper.toExternal(colleague.getBeneficiary().getId()))
                .header(USER, "tutor1")).andExpect(status().isOk());
        // senza coordinare, solo i suoi
        mine("tutor2").andExpect(jsonPath("$.tutorings[*].lastName", contains("Conti", "Esposito")));
    }

    @Test
    void ricercaPerNomeECognome_eFiltroPerProgetto() throws Exception {
        tutoring(actors.tutor2(), gol, "Nicolò", "De Santis");
        tutoring(actors.tutor2(), polis, "Anna", "Santi");
        tutoring(actors.tutor2(), polis, "Luca", "Neri");

        // parole in qualsiasi ordine, senza maiuscole e accenti
        mine("tutor2", "search", "santis NICOLO").andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.tutorings[0].firstName").value("Nicolò"));
        mine("tutor2", "search", "sant").andExpect(jsonPath("$.tutorings[*].lastName", contains("De Santis", "Santi")));
        mine("tutor2", "projectId", id(polis)).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.tutorings[*].lastName", contains("Neri", "Santi")))
                // i progetti del filtro non dipendono dal filtro
                .andExpect(jsonPath("$.projects[*].name", hasSize(2)));
        mine("tutor2", "search", "sant", "projectId", id(polis)).andExpect(jsonPath("$.total").value(1));
        mine("tutor2", "projectId", "non-valido").andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void aPagine() throws Exception {
        for (int i = 0; i < 11; i++) {
            tutoring(actors.tutor1(), gol, "Nome", "Cognome%02d".formatted(i));
        }

        mine("tutor1", "size", "10").andExpect(jsonPath("$.total").value(11))
                .andExpect(jsonPath("$.tutorings", hasSize(10)));
        mine("tutor1", "size", "10", "page", "1").andExpect(jsonPath("$.tutorings[*].lastName", contains("Cognome10")));
        mine("tutor1", "size", "7").andExpect(status().isBadRequest());
        mine("tutor1", "page", "-1").andExpect(status().isBadRequest());
    }

    @Test
    void soloIlTutor() throws Exception {
        mine("operatore.cc").andExpect(status().isForbidden());
        mine("admin").andExpect(status().isForbidden());
    }

    @Test
    void me_diceSeIlTutorVedeIMieiTutoraggi() throws Exception {
        mockMvc.perform(get("/api/v1/me").header(USER, "tutor1")).andExpect(jsonPath("$.tutoring").value(true));
        mockMvc.perform(get("/api/v1/me").header(USER, "operatore.cc")).andExpect(jsonPath("$.tutoring").value(false));

        // tutoraggio spento nel progetto: niente pagina, finché non ha tutoraggi aperti
        withTutoring(gol, false);
        mockMvc.perform(get("/api/v1/me").header(USER, "tutor1")).andExpect(jsonPath("$.tutoring").value(false));
        tutoring(actors.tutor1(), gol, "Anna", "Bianchi");
        mockMvc.perform(get("/api/v1/me").header(USER, "tutor1")).andExpect(jsonPath("$.tutoring").value(true));
    }
}
