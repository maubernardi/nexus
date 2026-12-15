package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.TestcontainersConfiguration;
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.AppUser;
import it.nexus.domain.AuditEvent;
import it.nexus.domain.Project;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Ticket;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.Role;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.WorkflowScenarios.Actors;
import it.nexus.support.WorkflowScenarios.Place;

/** Progetti assegnati ai Tutor (US-104) e ai Supervisori (US-1410) dall'ADMIN. */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class UserProjectsIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired ProjectRepository projects;
    @Autowired AuditEventRepository audit;
    @Autowired AppUserRepository users;

    private Actors actors;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
    }

    private static String id(AppUser user) {
        return TsidMapper.toExternal(user.getId());
    }

    private static String id(Project project) {
        return TsidMapper.toExternal(project.getId());
    }

    private ResultActions assign(String user, AppUser target, Project... chosen) throws Exception {
        String ids = Stream.of(chosen).map(p -> "\"" + id(p) + "\"").collect(Collectors.joining(","));
        return mockMvc.perform(put("/api/v1/users/" + id(target) + "/projects").header(USER, user)
                .contentType(MediaType.APPLICATION_JSON).content("{\"projectIds\": [" + ids + "]}"));
    }

    private ResultActions assign(String user, AppUser target, List<Project> chosen, List<Project> coordinated)
            throws Exception {
        String ids = chosen.stream().map(p -> "\"" + id(p) + "\"").collect(Collectors.joining(","));
        String coord = coordinated.stream().map(p -> "\"" + id(p) + "\"").collect(Collectors.joining(","));
        return mockMvc.perform(put("/api/v1/users/" + id(target) + "/projects").header(USER, user)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"projectIds\": [%s], \"coordinatedProjectIds\": [%s]}".formatted(ids, coord)));
    }

    private ResultActions saveProjects(AppUser target, String body) throws Exception {
        return mockMvc.perform(put("/api/v1/users/" + id(target) + "/projects").header(USER, "admin")
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String ids(Project... chosen) {
        return Stream.of(chosen).map(p -> "\"" + id(p) + "\"").collect(Collectors.joining(",", "[", "]"));
    }

    /** Il Supervisore dei dati finti (US-1410): lo stesso identificativo dell'utente mock {@code supervisore}. */
    private AppUser supervisor() {
        return users.save(TestEntities.user("supervisore", Role.SUPERVISOR, "00000000-0000-4000-8000-000000000006"));
    }

    private ResultActions ticketAs(String user, Ticket ticket) throws Exception {
        return mockMvc.perform(get("/api/v1/tickets/" + TsidMapper.toExternal(ticket.getId())).header(USER, user));
    }

    private List<AuditEvent> events(AppUser user) {
        return audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.APP_USER, user.getId());
    }

    @Test
    @SuppressWarnings("unchecked")
    void assegnatoUnProgetto_ilTutorNeVedeITicket_eLoTogliePoi() throws Exception {
        Project gol = scenarios.project("GOL", actors.tutor1(), actors.tutor2());
        Project polis = scenarios.project("POLIS", actors.tutor2());
        Place place = scenarios.place();
        Ticket ofTutor2 = scenarios.appointmentTicket(actors.tutor2(), polis,
                scenarios.freeSlot(place, "Magazziniere"), actors.operator());
        ticketAs("tutor1", ofTutor2).andExpect(status().isNotFound());

        assign("admin", actors.tutor1(), gol, polis)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projects[*].code", contains(gol.getCode(), polis.getCode())));

        // effetto immediato: ticket di POLIS in sola lettura e POLIS tra i progetti per segnalare
        ticketAs("tutor1", ofTutor2).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/me/projects").header(USER, "tutor1"))
                .andExpect(jsonPath("$[*].code", contains(gol.getCode(), polis.getCode())));
        mockMvc.perform(get("/api/v1/users/" + id(actors.tutor1())).header(USER, "admin"))
                .andExpect(jsonPath("$.projects[*].name", contains(gol.getName(), polis.getName())));
        Map<String, Object> change = (Map<String, Object>) events(actors.tutor1()).getLast().getChanges().get("projects");
        assertThat(events(actors.tutor1())).extracting(AuditEvent::getAction).containsExactly("PROJECTS_CHANGED");
        assertThat(change).containsEntry("before", List.of(gol.getCode()))
                .containsEntry("after", List.of(gol.getCode(), polis.getCode()));

        assign("admin", actors.tutor1(), gol).andExpect(status().isOk());
        ticketAs("tutor1", ofTutor2).andExpect(status().isNotFound());
        // il Tutor che ha segnalato continua a vedere il suo ticket anche senza il progetto
        assign("admin", actors.tutor2()).andExpect(jsonPath("$.projects", empty()));
        ticketAs("tutor2", ofTutor2).andExpect(status().isOk());
    }

    @Test
    void stessiProgetti_nessunaRigaDiAudit() throws Exception {
        Project gol = scenarios.project("GOL", actors.tutor1());
        assign("admin", actors.tutor1(), gol, gol).andExpect(status().isOk());
        assertThat(events(actors.tutor1())).isEmpty();
    }

    @Test
    void progettoDisattivato_nonSiAssegna_maSiToglie() throws Exception {
        Project gol = scenarios.project("GOL", actors.tutor1());
        Project old = scenarios.project("OLD", actors.tutor1());
        Project closed = scenarios.project("CLOSED");
        old.setActive(false);
        closed.setActive(false);
        projects.saveAllAndFlush(List.of(old, closed));

        assign("admin", actors.tutor1(), gol, old, closed)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("projectIds"));
        // il disattivato già assegnato può restare
        assign("admin", actors.tutor1(), gol, old).andExpect(status().isOk());
        assign("admin", actors.tutor1(), gol)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projects[*].code", contains(gol.getCode())));
    }

    @Test
    void soloPerITutor_eConProgettiEsistenti() throws Exception {
        Project gol = scenarios.project("GOL");
        assign("admin", actors.operator(), gol).andExpect(status().isBadRequest());
        assign("admin", actors.admin(), gol).andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/v1/users/" + id(actors.tutor1()) + "/projects").header(USER, "admin")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"projectIds\": [\"0000000000000\"]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("projectIds"));
        mockMvc.perform(put("/api/v1/users/" + id(actors.tutor1()) + "/projects").header(USER, "admin")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/v1/users/0000000000000/projects").header(USER, "admin")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"projectIds\": []}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void elencoDegliUtenti_conIProgetti() throws Exception {
        Project gol = scenarios.project("GOL", actors.tutor2());
        mockMvc.perform(get("/api/v1/users").header(USER, "admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.username == 'tutor2')].projects[*].code", contains(gol.getCode())));
    }

    @Test
    void soloLAdmin() throws Exception {
        Project gol = scenarios.project("GOL");
        assign("tutor1", actors.tutor1(), gol).andExpect(status().isForbidden());
        assign("operatore.cc", actors.tutor1(), gol).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/users/" + id(actors.tutor1())).header(USER, "tutor1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @SuppressWarnings("unchecked")
    void coordinatore_perProgetto_conAudit_eSoloTraIProgettiAssegnati() throws Exception {
        Project gol = scenarios.project("GOL", actors.tutor1());
        Project polis = scenarios.project("POLIS", actors.tutor1());

        // Coordinatore di GOL e solo Tutor di POLIS (decisione del PO, 06/11)
        assign("admin", actors.tutor1(), List.of(gol, polis), List.of(gol))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projects[*].code", contains(gol.getCode(), polis.getCode())))
                .andExpect(jsonPath("$.coordinatedProjects[*].code", contains(gol.getCode())));
        Map<String, Object> change = (Map<String, Object>) events(actors.tutor1()).getLast().getChanges()
                .get("coordinated");
        assertThat(change).containsEntry("before", List.of()).containsEntry("after", List.of(gol.getCode()));
        mockMvc.perform(get("/api/v1/me").header(USER, "tutor1")).andExpect(jsonPath("$.coordinator").value(true));
        mockMvc.perform(get("/api/v1/users").header(USER, "admin"))
                .andExpect(jsonPath("$[?(@.username == 'tutor1')].coordinatedProjects[*].code",
                        contains(gol.getCode())));

        // un progetto non assegnato non si coordina: nulla cambia
        assign("admin", actors.tutor1(), List.of(polis), List.of(gol))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("coordinatedProjectIds"));

        // tolto il coordinamento, resta Tutor del progetto; senza il campo nessun progetto è coordinato
        assign("admin", actors.tutor1(), gol, polis)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projects", hasSize(2)))
                .andExpect(jsonPath("$.coordinatedProjects", empty()));
        assertThat(events(actors.tutor1())).extracting(AuditEvent::getAction)
                .containsExactly("PROJECTS_CHANGED", "PROJECTS_CHANGED");
        mockMvc.perform(get("/api/v1/me").header(USER, "tutor1")).andExpect(jsonPath("$.coordinator").value(false));
    }

    @Test
    @SuppressWarnings("unchecked")
    void progettiDelSupervisore_conAudit_eNellaPaginaReport() throws Exception {
        AppUser supervisor = supervisor();
        Project gol = scenarios.project("GOL");
        Project polis = scenarios.project("POLIS");

        saveProjects(supervisor, "{\"supervisedProjectIds\": " + ids(gol, polis) + "}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supervisedProjects[*].code", contains(gol.getCode(), polis.getCode())))
                .andExpect(jsonPath("$.projects", empty()));
        Map<String, Object> change = (Map<String, Object>) events(supervisor).getLast().getChanges().get("supervised");
        assertThat(change).containsEntry("before", List.of())
                .containsEntry("after", List.of(gol.getCode(), polis.getCode()));
        assertThat(events(supervisor).getLast().getChanges()).doesNotContainKeys("projects", "coordinated");
        mockMvc.perform(get("/api/v1/me/report-projects").header(USER, "supervisore"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", contains(gol.getCode(), polis.getCode())))
                .andExpect(jsonPath("$[0].active").value(true));
        mockMvc.perform(get("/api/v1/users").header(USER, "admin"))
                .andExpect(jsonPath("$[?(@.username == 'supervisore')].supervisedProjects[*].code",
                        contains(gol.getCode(), polis.getCode())));

        // stessi progetti: nessuna riga di audit; tolto POLIS, resta GOL
        saveProjects(supervisor, "{\"supervisedProjectIds\": " + ids(polis, gol) + "}").andExpect(status().isOk());
        assertThat(events(supervisor)).hasSize(1);
        saveProjects(supervisor, "{\"supervisedProjectIds\": " + ids(gol) + "}")
                .andExpect(jsonPath("$.supervisedProjects[*].code", contains(gol.getCode())));
        mockMvc.perform(get("/api/v1/me/report-projects").header(USER, "supervisore"))
                .andExpect(jsonPath("$[*].code", contains(gol.getCode())));
    }

    @Test
    void progettoDisattivato_nonSiAssegnaAlSupervisore_maSiToglie() throws Exception {
        AppUser supervisor = supervisor();
        Project gol = scenarios.project("GOL");
        Project old = scenarios.project("OLD");
        saveProjects(supervisor, "{\"supervisedProjectIds\": " + ids(gol, old) + "}").andExpect(status().isOk());
        Project closed = scenarios.project("CLOSED");
        old.setActive(false);
        closed.setActive(false);
        projects.saveAllAndFlush(List.of(old, closed));

        saveProjects(supervisor, "{\"supervisedProjectIds\": " + ids(gol, old, closed) + "}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("supervisedProjectIds"));
        // il disattivato già assegnato resta nei report, segnato come disattivato, finché l'ADMIN non lo toglie
        mockMvc.perform(get("/api/v1/me/report-projects").header(USER, "supervisore"))
                .andExpect(jsonPath("$[?(@.code == '%s')].active".formatted(old.getCode()), contains(false)));
        saveProjects(supervisor, "{\"supervisedProjectIds\": " + ids(gol) + "}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supervisedProjects[*].code", contains(gol.getCode())));
    }

    @Test
    void ogniElencoSoloASuoRuolo() throws Exception {
        AppUser supervisor = supervisor();
        Project gol = scenarios.project("GOL");
        saveProjects(actors.tutor1(), "{\"supervisedProjectIds\": " + ids(gol) + "}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("supervisedProjectIds"));
        saveProjects(supervisor, "{\"projectIds\": " + ids(gol) + "}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("projectIds"));
        saveProjects(supervisor, "{\"coordinatedProjectIds\": " + ids(gol) + ", \"supervisedProjectIds\": []}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("coordinatedProjectIds"));
        saveProjects(actors.operator(), "{\"supervisedProjectIds\": " + ids(gol) + "}")
                .andExpect(status().isBadRequest());
        saveProjects(supervisor, "{\"supervisedProjectIds\": [\"0000000000000\"]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("supervisedProjectIds"));
        assertThat(events(supervisor)).isEmpty();
        assertThat(events(actors.tutor1())).isEmpty();
    }

    @Test
    void tutorESupervisore_dueElenchiIndipendenti() throws Exception {
        Project gol = scenarios.project("GOL");
        Project polis = scenarios.project("POLIS", actors.tutor2());
        Ticket ofPolis = scenarios.appointmentTicket(actors.tutor2(), polis,
                scenarios.freeSlot(scenarios.place(), "Magazziniere"), actors.operator());
        AppUser both = actors.tutor1();
        both.setRoles(Set.of(Role.TUTOR, Role.SUPERVISOR));
        users.saveAndFlush(both);

        assign("admin", both, List.of(gol), List.of(gol)).andExpect(status().isOk());
        // solo i progetti del Supervisore: quelli del Tutor e il coordinamento restano
        saveProjects(both, "{\"supervisedProjectIds\": " + ids(polis) + "}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projects[*].code", contains(gol.getCode())))
                .andExpect(jsonPath("$.coordinatedProjects[*].code", contains(gol.getCode())))
                .andExpect(jsonPath("$.supervisedProjects[*].code", contains(polis.getCode())));
        // e il contrario
        saveProjects(both, "{\"projectIds\": []}")
                .andExpect(jsonPath("$.projects", empty()))
                .andExpect(jsonPath("$.supervisedProjects[*].code", contains(polis.getCode())));
        // essere Supervisore di POLIS non fa vedere le segnalazioni di POLIS
        ticketAs("tutor1", ofPolis).andExpect(status().isNotFound());
    }
}
