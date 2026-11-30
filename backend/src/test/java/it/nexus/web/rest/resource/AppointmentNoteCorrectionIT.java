package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.Project;
import it.nexus.domain.Ticket;
import it.nexus.domain.TicketStatusHistory;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TicketStatusHistoryRepository;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.WorkflowScenarios.Actors;
import jakarta.persistence.EntityManager;

/**
 * Correzione della nota dell'appuntamento (US-804): solo il Tutor della segnalazione, in «Appuntamento»; nota
 * obbligatoria (PO, 30/11), quella iniziale resta in cronologia, nell'audit solo «cambiata».
 */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class AppointmentNoteCorrectionIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired TicketRepository tickets;
    @Autowired TicketStatusHistoryRepository histories;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager em;

    private Actors actors;
    private Project gol;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
        gol = scenarios.project("NGOL", actors.tutor1(), actors.tutor2());
    }

    /** Segnalazione del tutor1 con la proposta accettata, poi l'appuntamento fissato con la nota, come da US-801. */
    private String withAppointment(String note) throws Exception {
        Ticket ticket = scenarios.appointmentTicket(actors.tutor1(), gol,
                scenarios.freeSlot(scenarios.place(), "Magazziniere"), actors.operator());
        ticket.setStatus(TicketStatus.PROPOSTA_ACCOLTA);
        tickets.saveAndFlush(ticket);
        String id = TsidMapper.toExternal(ticket.getId());
        mockMvc.perform(post("/api/v1/tickets/" + id + "/appointment-set").header(USER, "tutor1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"version\": %d, \"note\": \"%s\"}".formatted(ticket.getVersion(), note)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPUNTAMENTO"));
        return id;
    }

    private long version(String ticketId) throws Exception {
        return ((Number) JsonPath.read(mockMvc.perform(get("/api/v1/tickets/" + ticketId).header(USER, "tutor1"))
                .andReturn().getResponse().getContentAsString(), "$.version")).longValue();
    }

    /** Ogni richiesta parte da un contesto di persistenza nuovo, come nell'applicazione (vedi CompanyResourceIT). */
    private void newRequest() {
        em.flush();
        em.clear();
    }

    private ResultActions correct(String user, String ticketId, long version, String note) throws Exception {
        newRequest();
        String body = note == null ? "{\"version\": %d}".formatted(version)
                : "{\"version\": %d, \"note\": \"%s\"}".formatted(version, note);
        return mockMvc.perform(put("/api/v1/tickets/" + ticketId + "/appointment-note").header(USER, user)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private long corrections(String ticketId) {
        em.flush();
        return jdbc.queryForObject("SELECT count(*) FROM audit_event WHERE entity_type = 'TICKET' AND entity_id = ? "
                + "AND action = 'APPOINTMENT_NOTE_CORRECTED'", Long.class, TsidMapper.toInternal(ticketId));
    }

    @Test
    void ilTutorLaCorregge_laNotaInizialeRestaInCronologia() throws Exception {
        String ticketId = withAppointment("Giovedì alle 10");
        long version = version(ticketId);
        mockMvc.perform(get("/api/v1/tickets/" + ticketId).header(USER, "tutor1"))
                .andExpect(jsonPath("$.appointmentNote").value("Giovedì alle 10"))
                .andExpect(jsonPath("$.canCorrectAppointmentNote").value(true));

        correct("tutor1", ticketId, version, "  Venerdì alle 11, chiedere di Paola ").andExpect(status().isOk())
                .andExpect(jsonPath("$.appointmentNote").value("Venerdì alle 11, chiedere di Paola"))
                .andExpect(jsonPath("$.status").value("APPUNTAMENTO"))
                // la versione cresce anche se la segnalazione non cambia
                .andExpect(jsonPath("$.version").value(version + 1));

        mockMvc.perform(get("/api/v1/tickets/" + ticketId + "/history").header(USER, "operatore.cc"))
                .andExpect(jsonPath("$[?(@.action == 'APPOINTMENT_SET')].note").value("Giovedì alle 10"))
                .andExpect(jsonPath("$[?(@.action == 'APPOINTMENT_NOTE_CORRECTED')].note")
                        .value("Venerdì alle 11, chiedere di Paola"))
                .andExpect(jsonPath("$[?(@.action == 'APPOINTMENT_NOTE_CORRECTED')].authorName").exists());
        // l'operatore vede la nota in vigore nei dati
        mockMvc.perform(get("/api/v1/tickets/" + ticketId).header(USER, "operatore.cc"))
                .andExpect(jsonPath("$.appointmentNote").value("Venerdì alle 11, chiedere di Paola"))
                .andExpect(jsonPath("$.canCorrectAppointmentNote").value(false));

        // nelle modifiche dell'audit solo «cambiata», senza i testi
        em.flush();
        assertThat(jdbc.queryForObject("SELECT changes::text FROM audit_event WHERE entity_type = 'TICKET' AND "
                + "entity_id = ? AND action = 'APPOINTMENT_NOTE_CORRECTED'", String.class,
                TsidMapper.toInternal(ticketId)))
                .contains("appointmentNote").doesNotContain("Giovedì").doesNotContain("Venerdì");

        // una seconda correzione vale sulla prima
        correct("tutor1", ticketId, version + 1, "Lunedì alle 9").andExpect(status().isOk())
                .andExpect(jsonPath("$.appointmentNote").value("Lunedì alle 9"));
        assertThat(corrections(ticketId)).isEqualTo(2);
    }

    @Test
    void notaObbligatoria_stessaNotaNessunEvento() throws Exception {
        String ticketId = withAppointment("Giovedì alle 10");
        long version = version(ticketId);
        correct("tutor1", ticketId, version, "   ").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("note"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("Scrivi la nota dell'appuntamento"));
        correct("tutor1", ticketId, version, null).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("note"));
        correct("tutor1", ticketId, version, "x".repeat(1001)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value("Massimo 1000 caratteri"));

        correct("tutor1", ticketId, version, "Giovedì alle 10").andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(version));
        assertThat(corrections(ticketId)).isZero();
    }

    @Test
    void appuntamentoSenzaNota_laSiScrive() throws Exception {
        Ticket ticket = scenarios.appointmentTicket(actors.tutor1(), gol,
                scenarios.freeSlot(scenarios.place(), "Cameriere"), actors.operator());
        String ticketId = TsidMapper.toExternal(ticket.getId());
        mockMvc.perform(get("/api/v1/tickets/" + ticketId).header(USER, "tutor1"))
                .andExpect(jsonPath("$.appointmentNote").doesNotExist())
                .andExpect(jsonPath("$.canCorrectAppointmentNote").value(true));
        correct("tutor1", ticketId, ticket.getVersion(), "Mercoledì alle 15").andExpect(status().isOk())
                .andExpect(jsonPath("$.appointmentNote").value("Mercoledì alle 15"));
    }

    @Test
    void segnalazioneNataPrimaDellAudit_notaDalloStorico() throws Exception {
        Ticket ticket = scenarios.appointmentTicket(actors.tutor1(), gol,
                scenarios.freeSlot(scenarios.place(), "Giardiniere"), actors.operator());
        histories.saveAndFlush(new TicketStatusHistory(ticket, TicketStatus.PROPOSTA_ACCOLTA,
                TicketStatus.APPUNTAMENTO, "Martedì alle 9"));
        mockMvc.perform(get("/api/v1/tickets/" + TsidMapper.toExternal(ticket.getId())).header(USER, "tutor1"))
                .andExpect(jsonPath("$.appointmentNote").value("Martedì alle 9"));
    }

    @Test
    void altriStati_nonSiCorregge() throws Exception {
        String ticketId = withAppointment("Giovedì alle 10");
        for (TicketStatus other : new TicketStatus[] {TicketStatus.IN_TIROCINIO, TicketStatus.RIAPERTO}) {
            Ticket t = tickets.findById(TsidMapper.toInternal(ticketId)).orElseThrow();
            t.setStatus(other);
            tickets.saveAndFlush(t);
            mockMvc.perform(get("/api/v1/tickets/" + ticketId).header(USER, "tutor1"))
                    .andExpect(jsonPath("$.appointmentNote").doesNotExist())
                    .andExpect(jsonPath("$.canCorrectAppointmentNote").value(false));
            correct("tutor1", ticketId, t.getVersion(), "Venerdì alle 11").andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("La nota dell'appuntamento si corregge solo con "
                            + "l'appuntamento fissato, prima dell'avvio del tirocinio"));
        }
        assertThat(corrections(ticketId)).isZero();
    }

    @Test
    void soloIlTutorDellaSegnalazione() throws Exception {
        String ticketId = withAppointment("Giovedì alle 10");
        long version = version(ticketId);
        correct("operatore.cc", ticketId, version, "Venerdì alle 11").andExpect(status().isForbidden());
        correct("admin", ticketId, version, "Venerdì alle 11").andExpect(status().isForbidden());
        // il collega di progetto la vede ma non la corregge
        mockMvc.perform(get("/api/v1/tickets/" + ticketId).header(USER, "tutor2"))
                .andExpect(jsonPath("$.appointmentNote").value("Giovedì alle 10"))
                .andExpect(jsonPath("$.canCorrectAppointmentNote").value(false));
        correct("tutor2", ticketId, version, "Venerdì alle 11").andExpect(status().isForbidden());
        assertThat(corrections(ticketId)).isZero();
    }

    @Test
    void versioneSuperata_conflitto() throws Exception {
        String ticketId = withAppointment("Giovedì alle 10");
        long version = version(ticketId);
        correct("tutor1", ticketId, version, "Venerdì alle 11").andExpect(status().isOk());
        // la seconda scheda aveva la versione di prima
        correct("tutor1", ticketId, version, "Sabato alle 8").andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("ricarica la pagina")));
        mockMvc.perform(get("/api/v1/tickets/" + ticketId).header(USER, "tutor1"))
                .andExpect(jsonPath("$.appointmentNote").value("Venerdì alle 11"));
    }

}
