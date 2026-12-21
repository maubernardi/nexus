package it.nexus.web.rest.resource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.TestcontainersConfiguration;
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.TestEntities;
import it.nexus.domain.enumeration.Role;
import it.nexus.repository.AppUserRepository;

/** US-1311: l'indirizzo di stato è pubblico e dice una parola sola, con il database vero del test. */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class StatusResourceIT {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    AppUserRepository appUserRepository;

    @Test
    void status_isPublicAndSaysOnlyActive() throws Exception {
        mockMvc.perform(get("/api/v1/status"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/plain"))
                .andExpect(content().string("attivo"))
                .andExpect(header().string("Cache-Control", "no-store"));
    }

    @Test
    void status_answersInPlainText_whateverTheAcceptHeader() throws Exception {
        mockMvc.perform(get("/api/v1/status").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/plain"))
                .andExpect(content().string("attivo"));
    }

    @Test
    void status_isTheSame_forALoggedUser() throws Exception {
        appUserRepository.save(TestEntities.user("tutor1", Role.TUTOR, "00000000-0000-4000-8000-000000000001"));

        mockMvc.perform(get("/api/v1/status").header(MockHeaderAuthenticationFilter.HEADER, "tutor1"))
                .andExpect(status().isOk())
                .andExpect(content().string("attivo"));
    }
}
