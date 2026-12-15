package it.nexus.web.rest.resource;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.TestcontainersConfiguration;
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.TestEntities;
import it.nexus.domain.enumeration.Role;
import it.nexus.repository.AppUserRepository;
import it.nexus.services.identity.IdentityProviderUsers;
import it.nexus.support.WorkflowScenarios;

/**
 * Il Supervisore non vede le persone (US-1410, PO 09/12): le API di segnalazioni, beneficiari, prese in carico,
 * aziende, bacheca, richieste di contatto, cataloghi e utenti gli rispondono 403; restano le sue (utente, profilo,
 * notifiche, accessi, progetti dei report).
 */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class SupervisorAccessIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired AppUserRepository users;
    @MockitoBean IdentityProviderUsers identityProvider;

    @BeforeEach
    void setUp() {
        scenarios.actors();
        users.save(TestEntities.user("supervisore", Role.SUPERVISOR, "00000000-0000-4000-8000-000000000006"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "/api/v1/tickets",
        "/api/v1/tickets/0000000000000",
        "/api/v1/beneficiaries",
        "/api/v1/beneficiaries/0000000000000",
        "/api/v1/tutorings",
        "/api/v1/companies",
        "/api/v1/board-posts",
        "/api/v1/contact-requests/mine",
        "/api/v1/reference/zones",
        "/api/v1/reference/projects",
        "/api/v1/catalogs/projects",
        "/api/v1/me/projects",
        "/api/v1/users",
    })
    void nienteDatiDellePersone(String path) throws Exception {
        mockMvc.perform(get(path).header(USER, "supervisore")).andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "/api/v1/me",
        "/api/v1/me/email",
        "/api/v1/me/access-log",
        "/api/v1/me/report-projects",
        "/api/v1/notifications",
        "/api/v1/notifications/unread-count",
    })
    void ilSuoUtente(String path) throws Exception {
        mockMvc.perform(get(path).header(USER, "supervisore")).andExpect(status().isOk());
    }

    @Test
    void ruoloNelProfilo() throws Exception {
        mockMvc.perform(get("/api/v1/me").header(USER, "supervisore"))
                .andExpect(jsonPath("$.roles", contains("SUPERVISOR")))
                .andExpect(jsonPath("$.coordinator").value(false))
                .andExpect(jsonPath("$.tutoring").value(false));
    }

    @ParameterizedTest
    @ValueSource(strings = {"tutor1", "operatore.cc", "admin"})
    void progettiDeiReport_soloAlSupervisore(String user) throws Exception {
        mockMvc.perform(get("/api/v1/me/report-projects").header(USER, user)).andExpect(status().isForbidden());
    }
}
