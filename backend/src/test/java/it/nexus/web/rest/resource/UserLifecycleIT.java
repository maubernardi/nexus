package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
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
import it.nexus.domain.UserProject;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.services.identity.IdentityProviderException;
import it.nexus.services.identity.IdentityProviderException.Conflict;
import it.nexus.services.identity.IdentityProviderUsers;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.WorkflowScenarios.Actors;
import it.nexus.support.WorkflowScenarios.Place;

/** Disattivazione, riattivazione e cambio dei ruoli da parte dell'ADMIN (US-105, US-117), con Keycloak simulato. */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class UserLifecycleIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired AppUserRepository users;
    @Autowired TicketRepository tickets;
    @Autowired AuditEventRepository audit;
    @Autowired UserProjectRepository userProjects;

    @MockitoBean IdentityProviderUsers identityProvider;

    private Actors actors;
    private Place place;
    private Project gol;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
        place = scenarios.place();
        gol = scenarios.project("GOL", actors.tutor1(), actors.tutor2());
    }

    private static String id(AppUser user) {
        return TsidMapper.toExternal(user.getId());
    }

    private Ticket inChargeOfOperator(AppUser tutor, String title) {
        return scenarios.appointmentTicket(tutor, gol, scenarios.freeSlot(place, title), actors.operator());
    }

    private ResultActions setActive(String user, AppUser target, boolean active) throws Exception {
        return mockMvc.perform(put("/api/v1/users/" + id(target) + "/active").header(USER, user)
                .contentType(MediaType.APPLICATION_JSON).content("{\"active\": " + active + "}"));
    }

    private ResultActions changeRoles(String user, AppUser target, Role... roles) throws Exception {
        String json = Arrays.stream(roles).map(r -> "\"" + r + "\"").collect(Collectors.joining(", "));
        return mockMvc.perform(put("/api/v1/users/" + id(target) + "/roles").header(USER, user)
                .contentType(MediaType.APPLICATION_JSON).content("{\"roles\": [" + json + "]}"));
    }

    private List<String> actions(AuditEntityType type, Long id) {
        return audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(type, id).stream()
                .map(AuditEvent::getAction).toList();
    }

    @Test
    void operatoreDisattivato_ticketInCoda_nonAccedePiu_poiRiattivato() throws Exception {
        // tutor2 non ha segnalazioni aperte: il ticket acquisito dall'operatore è di tutor1
        Ticket ticket = inChargeOfOperator(actors.tutor1(), "Magazziniere");
        mockMvc.perform(get("/api/v1/users/" + id(actors.operator()) + "/impact").header(USER, "admin"))
                .andExpect(jsonPath("$.ticketsInCharge").value(1))
                .andExpect(jsonPath("$.openTickets").value(0))
                .andExpect(jsonPath("$.self").value(false));

        setActive("admin", actors.operator(), false)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        verify(identityProvider).setEnabled(actors.operator().getExternalId(), false);
        verify(identityProvider).logout(actors.operator().getExternalId());
        assertThat(tickets.findById(ticket.getId()).orElseThrow().getAssignedCcOperator()).isNull();
        assertThat(actions(AuditEntityType.TICKET, ticket.getId())).contains("RELEASE");
        assertThat(actions(AuditEntityType.APP_USER, actors.operator().getId())).containsExactly("DEACTIVATE");
        // non accede più a NEXUS
        mockMvc.perform(get("/api/v1/me").header(USER, "operatore.cc")).andExpect(status().isForbidden());

        // il ticket, ad appuntamento fissato, è tornato in coda: un collega lo riprende senza cambiare stato (un
        // operatore: l'ADMIN non lavora la coda, US-118)
        AppUser colleague = TestEntities.user("tutor.operatore", Set.of(Role.TUTOR, Role.CALL_CENTER));
        colleague.setExternalId("00000000-0000-4000-8000-000000000005");
        users.save(colleague);
        String ticketId = TsidMapper.toExternal(ticket.getId());
        mockMvc.perform(get("/api/v1/tickets").param("view", "TO_TAKE").header(USER, "tutor.operatore"))
                .andExpect(jsonPath("$[*].id", hasItem(ticketId)));
        mockMvc.perform(post("/api/v1/tickets/" + ticketId + "/take-charge").header(USER, "tutor.operatore")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"version\": " + tickets.findById(ticket.getId()).orElseThrow().getVersion() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(TicketStatus.APPUNTAMENTO.name()));
        mockMvc.perform(get("/api/v1/tickets/" + ticketId + "/history").header(USER, "admin"))
                .andExpect(jsonPath("$[?(@.action == 'RELEASE')].detail",
                        hasItem(containsString("non è più disponibile"))));

        setActive("admin", actors.operator(), true).andExpect(jsonPath("$.active").value(true));
        verify(identityProvider).setEnabled(actors.operator().getExternalId(), true);
        mockMvc.perform(get("/api/v1/me").header(USER, "operatore.cc")).andExpect(status().isOk());
    }

    @Test
    void tutorConSegnalazioniAperte_bloccato_finchéNonLeSposta() throws Exception {
        Ticket ticket = inChargeOfOperator(actors.tutor1(), "Magazziniere");

        setActive("admin", actors.tutor1(), false)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Ha 1 segnalazione aperta")));
        changeRoles("admin", actors.tutor1(), Role.CALL_CENTER)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("togliergli il ruolo Tutor")));
        verify(identityProvider, never()).setEnabled(anyString(), anyBoolean());
        verify(identityProvider, never()).setRoles(anyString(), any());
        // aggiungere un ruolo si può anche con le segnalazioni aperte: il ruolo Tutor resta (US-117)
        changeRoles("admin", actors.tutor1(), Role.TUTOR, Role.CALL_CENTER).andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/tickets/transfer").header(USER, "admin").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticketIds\": [\"%s\"], \"tutorId\": \"%s\"}".formatted(
                                TsidMapper.toExternal(ticket.getId()), id(actors.tutor2()))))
                .andExpect(status().isOk());
        setActive("admin", actors.tutor1(), false).andExpect(status().isOk());
    }

    @Test
    void cambioDeiRuoli_inKeycloakEInNexus_eChiNonLavoraPiùLaCodaLasciaITicket() throws Exception {
        Ticket ticket = inChargeOfOperator(actors.tutor2(), "Magazziniere");
        AppUser operator = actors.operator();

        changeRoles("admin", operator, Role.TUTOR)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles", contains("TUTOR")));
        verify(identityProvider).setRoles(operator.getExternalId(), Set.of(Role.TUTOR));
        verify(identityProvider).logout(operator.getExternalId());
        assertThat(users.findById(operator.getId()).orElseThrow().getRoles()).containsExactly(Role.TUTOR);
        assertThat(tickets.findById(ticket.getId()).orElseThrow().getAssignedCcOperator()).isNull();
        assertThat(actions(AuditEntityType.APP_USER, operator.getId())).containsExactly("ROLE_CHANGE");
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.APP_USER,
                operator.getId()).getLast().getChanges().get("roles"))
                .isEqualTo(Map.of("before", List.of("CALL_CENTER"), "after", List.of("TUTOR")));

        // con l'ADMIN in più i ticket acquisiti restano: è ancora Operatore; da solo ADMIN no, non lavora la coda
        // (US-118)
        AppUser other = users.save(TestEntities.user("operatore.due", Role.CALL_CENTER));
        Ticket second = scenarios.appointmentTicket(actors.tutor2(), gol, scenarios.freeSlot(place, "Cuoco"), other);
        changeRoles("admin", other, Role.CALL_CENTER, Role.ADMIN)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles", contains("CALL_CENTER", "ADMIN")));
        assertThat(tickets.findById(second.getId()).orElseThrow().getAssignedCcOperator()).isEqualTo(other);
        changeRoles("admin", other, Role.ADMIN).andExpect(status().isOk());
        assertThat(tickets.findById(second.getId()).orElseThrow().getAssignedCcOperator()).isNull();
    }

    @Test
    void chiNonEPiuTutor_nonCoordinaPiu() throws Exception {
        UserProject assignment = userProjects.findById(new UserProject.Id(actors.tutor2().getId(), gol.getId()))
                .orElseThrow();
        assignment.setCoordinator(true);
        userProjects.saveAndFlush(assignment);

        // con un ruolo in più il coordinamento resta
        changeRoles("admin", actors.tutor2(), Role.TUTOR, Role.CALL_CENTER)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coordinatedProjects", hasSize(1)));
        changeRoles("admin", actors.tutor2(), Role.CALL_CENTER)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coordinatedProjects", hasSize(0)));
        assertThat(userProjects.findCoordinatedBy(actors.tutor2().getId())).isEmpty();
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.APP_USER,
                actors.tutor2().getId()).getLast().getChanges()).containsKey("coordinated");
    }

    @Test
    void lAdminNonToccaSeStesso() throws Exception {
        setActive("admin", actors.admin(), false)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("tuo utente")));
        changeRoles("admin", actors.admin(), Role.TUTOR)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("toglierti il ruolo ADMIN")));
        verify(identityProvider, never()).setRoles(anyString(), any());
        mockMvc.perform(get("/api/v1/users/" + id(actors.admin()) + "/impact").header(USER, "admin"))
                .andExpect(jsonPath("$.self").value(true));
    }

    @Test
    void lAdminSiAggiungeIlRuoloTutor_senzaChiudereLaPropriaSessione() throws Exception {
        changeRoles("admin", actors.admin(), Role.TUTOR, Role.ADMIN)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles", contains("TUTOR", "ADMIN")));
        verify(identityProvider).setRoles(actors.admin().getExternalId(), Set.of(Role.TUTOR, Role.ADMIN));
        verify(identityProvider, never()).logout(anyString());
    }

    @Test
    void unAltroAdmin_siTogliePerchéNeRestaUno() throws Exception {
        AppUser other = users.save(TestEntities.user("admin.due", Role.ADMIN));
        changeRoles("admin", other, Role.CALL_CENTER).andExpect(status().isOk());
        AppUser third = users.save(TestEntities.user("admin.tre", Role.ADMIN));
        setActive("admin", third, false).andExpect(status().isOk());
    }

    @Test
    void nessunRuolo_400() throws Exception {
        changeRoles("admin", actors.tutor2())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("roles"));
    }

    @Test
    void keycloakNonRisponde_503() throws Exception {
        doThrow(new IdentityProviderException("giù", Conflict.NONE, null))
                .when(identityProvider).setEnabled(anyString(), anyBoolean());
        doThrow(new IdentityProviderException("giù", Conflict.NONE, null))
                .when(identityProvider).setRoles(anyString(), any());
        setActive("admin", actors.tutor2(), false).andExpect(status().isServiceUnavailable());
        changeRoles("admin", actors.operator(), Role.ADMIN).andExpect(status().isServiceUnavailable());
    }

    @Test
    void stessoStatoOStessoRuolo_nullaDaFare() throws Exception {
        setActive("admin", actors.tutor2(), true).andExpect(status().isOk());
        changeRoles("admin", actors.tutor2(), Role.TUTOR).andExpect(status().isOk());
        verify(identityProvider, never()).setEnabled(anyString(), anyBoolean());
        verify(identityProvider, never()).setRoles(anyString(), any());
        assertThat(actions(AuditEntityType.APP_USER, actors.tutor2().getId())).isEmpty();
    }

    @Test
    void soloLAdmin() throws Exception {
        setActive("operatore.cc", actors.tutor2(), false).andExpect(status().isForbidden());
        changeRoles("tutor1", actors.tutor2(), Role.ADMIN).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/users/" + id(actors.tutor2()) + "/impact").header(USER, "tutor1"))
                .andExpect(status().isForbidden());
    }
}
