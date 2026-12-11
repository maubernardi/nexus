package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.Map;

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

import com.jayway.jsonpath.JsonPath;

import it.nexus.TestcontainersConfiguration;
import it.nexus.config.TimeConfig;
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.AppUser;
import it.nexus.domain.AuditEvent;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.Project;
import it.nexus.domain.Ticket;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.support.TestFiscalCodes;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.WorkflowScenarios.Actors;
import it.nexus.support.WorkflowScenarios.Place;

/**
 * Segnalazione collegata al tutoraggio (US-1407): dal tutoraggio aperto il suo Tutor invia la segnalazione, che nasce
 * collegata; la sua segnalazione aperta nello stesso progetto si collega all'avvio (PO, 02/12); il beneficiario in
 * tutoraggio con un altro Tutor non si segnala (Q21); il tutoraggio si chiude con la segnalazione aperta, che resta
 * collegata (Q16). Il Call Center vede la segnalazione e il collegamento, non il diario.
 */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class TutoringTicketIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;
    private static final LocalDate TODAY = LocalDate.now(TimeConfig.ZONE);
    /** Tipo di tirocinio del seed, ammesso ovunque. */
    private static final String INTERNSHIP_TYPE = "0RSRFD8XW8G36";

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired AppUserRepository users;
    @Autowired ProjectRepository projects;
    @Autowired BeneficiaryRepository beneficiaries;
    @Autowired TicketRepository tickets;
    @Autowired AuditEventRepository audit;

    private Actors actors;
    private Place place;
    /** GOL con segnalazioni e tutoraggio: tutor1 e tutor2. */
    private Project gol;
    /** POLIS con segnalazioni e tutoraggio: solo tutor2. */
    private Project polis;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
        rename(actors.tutor1(), "Mario", "Rossi");
        rename(actors.tutor2(), "Lucia", "Verdi");
        place = scenarios.place();
        gol = withTutoring(scenarios.project("GOL", actors.tutor1(), actors.tutor2()));
        polis = withTutoring(scenarios.project("POLIS", actors.tutor2()));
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

    private Beneficiary beneficiaryOf(AppUser owner) {
        Beneficiary beneficiary = scenarios.beneficiary(owner, place);
        beneficiary.setFiscalCode(TestFiscalCodes.next());
        return beneficiaries.saveAndFlush(beneficiary);
    }

    private static String id(Long internal) {
        return TsidMapper.toExternal(internal);
    }

    /** Avvia il tutoraggio oggi e ne restituisce l'id. */
    private String start(String user, Beneficiary beneficiary, Project project) throws Exception {
        String body = mockMvc.perform(post("/api/v1/tutorings").header(USER, user)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("{\"fiscalCode\": \"%s\", \"projectId\": \"%s\", \"startDate\": \"%s\", "
                                + "\"careAgencyId\": \"%s\"}").formatted(beneficiary.getFiscalCode(),
                                        id(project.getId()), TODAY, id(scenarios.careAgency().getId()))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions submit(String user, Beneficiary beneficiary, Project project) throws Exception {
        return mockMvc.perform(post("/api/v1/tickets").header(USER, user).contentType(MediaType.APPLICATION_JSON)
                .content("{\"beneficiaryId\": \"%s\", \"projectId\": \"%s\", \"jobCategoryId\": \"%s\", "
                        .formatted(id(beneficiary.getId()), id(project.getId()), id(place.category().getId()))
                        + "\"internshipTypeId\": \"%s\"}".formatted(INTERNSHIP_TYPE)));
    }

    /** Invia la segnalazione e ne restituisce l'id. */
    private String submitted(String user, Beneficiary beneficiary, Project project) throws Exception {
        String body = submit(user, beneficiary, project).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions scheda(String user, Beneficiary beneficiary) throws Exception {
        return mockMvc.perform(get("/api/v1/beneficiaries/" + id(beneficiary.getId())).header(USER, user));
    }

    private ResultActions ticketDetail(String user, String ticketId) throws Exception {
        return mockMvc.perform(get("/api/v1/tickets/" + ticketId).header(USER, user));
    }

    private Ticket ticket(String ticketId) {
        return tickets.findById(TsidMapper.toInternal(ticketId)).orElseThrow();
    }

    @Test
    void dalTutoraggioAperto_laSegnalazioneNasceCollegata_ancheSeIlBeneficiarioEDiUnAltroTutor() throws Exception {
        // beneficiario di tutor2, in tutoraggio con tutor1 (Q14)
        Beneficiary b = beneficiaryOf(actors.tutor2());
        String tutoringId = start("tutor1", b, gol);
        scheda("tutor1", b).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.ticketProjectId").value(id(gol.getId())))
                .andExpect(jsonPath("$.tutoring.open.tickets", hasSize(0)));

        String ticketId = submitted("tutor1", b, gol);
        Ticket ticket = ticket(ticketId);
        assertThat(ticket.getTutoring().getId()).isEqualTo(TsidMapper.toInternal(tutoringId));
        assertThat(ticket.getTutor().getId()).isEqualTo(actors.tutor1().getId());

        // dalla scheda la segnalazione; con la segnalazione aperta non se ne invia un'altra
        scheda("tutor1", b).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.open.tickets[0].id").value(ticketId))
                .andExpect(jsonPath("$.tutoring.open.tickets[0].number").value(ticket.getNumber()))
                .andExpect(jsonPath("$.tutoring.open.tickets[0].status").value("NUOVA"))
                .andExpect(jsonPath("$.tutoring.ticketProjectId").doesNotExist());
        // dalla segnalazione il tutoraggio
        ticketDetail("tutor1", ticketId).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.tutorName").value("Mario Rossi"))
                .andExpect(jsonPath("$.tutoring.startedAt").value(TODAY.toString()))
                .andExpect(jsonPath("$.tutoring.closedAt").doesNotExist());
        // l'audit della segnalazione registra il collegamento
        AuditEvent submit = audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.TICKET,
                ticket.getId()).getFirst();
        assertThat(after(submit, "tutoringId")).isEqualTo(tutoringId);
    }

    @Test
    void ilCallCenter_vedeLaSegnalazioneEIlCollegamento_nonIlDiario() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor1());
        start("tutor1", b, gol);
        String ticketId = submitted("tutor1", b, gol);

        ticketDetail("operatore.cc", ticketId).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.tutorName").value("Mario Rossi"));
        scheda("operatore.cc", b).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.open.tickets[0].id").value(ticketId))
                // niente diario degli incontri e niente invio
                .andExpect(jsonPath("$.tutoring.open.id").doesNotExist())
                .andExpect(jsonPath("$.tutoring.ticketProjectId").doesNotExist());
    }

    @Test
    void inTutoraggioConUnAltroTutor_ilProprietarioNonLoSegnala_conIlTutorSeEDelloStessoProgetto() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor2());
        start("tutor1", b, gol);

        // tutor2 è anche in GOL: l'avviso dice il Tutor (Q21), anche per una segnalazione in un altro progetto
        submit("tutor2", b, polis).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("beneficiaryId"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("In carico a Mario Rossi"));
        assertThat(tickets.findFirstByBeneficiaryIdAndStatusNot(b.getId(), TicketStatus.CLOSED)).isEmpty();
        // nell'elenco del proprietario il beneficiario risulta in tutoraggio con un altro Tutor
        mockMvc.perform(get("/api/v1/beneficiaries").header(USER, "tutor2")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '%s')].blockingTutoring.tutorName".formatted(id(b.getId())))
                        .value("Mario Rossi"))
                .andExpect(jsonPath("$[?(@.id == '%s')].blockingTutoring.projectName".formatted(id(b.getId())))
                        .value(gol.getName()));
    }

    @Test
    void inTutoraggioInUnAltroProgetto_lAvvisoDiceSoloIlProgetto() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor1());
        start("tutor2", b, polis);

        // tutor1 non è in POLIS: solo il progetto (Q21)
        submit("tutor1", b, gol).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value("In carico nel progetto " + polis.getName()));
        mockMvc.perform(get("/api/v1/beneficiaries").header(USER, "tutor1")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '%s')].blockingTutoring.projectName".formatted(id(b.getId())))
                        .value(polis.getName()))
                .andExpect(jsonPath("$[?(@.id == '%s')].blockingTutoring.tutorName".formatted(id(b.getId())))
                        .isEmpty());
    }

    /** Chiude oggi la presa in carico con l'esito «Concluso». */
    private void close(String user, String tutoringId) throws Exception {
        mockMvc.perform(post("/api/v1/tutorings/" + tutoringId + "/close").header(USER, user)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"outcome\": \"CONCLUDED\", \"closeDate\": \"%s\"}".formatted(TODAY)))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    void allaRipresaInCarico_laSuaSegnalazioneApertaNelloStessoProgetto_siCollegaDaSola() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor1());
        String first = start("tutor1", b, gol);
        String ticketId = submitted("tutor1", b, gol);
        assertThat(ticket(ticketId).getTutoring().getId()).isEqualTo(TsidMapper.toInternal(first));
        close("tutor1", first);

        String tutoringId = start("tutor1", b, gol);

        assertThat(ticket(ticketId).getTutoring().getId()).isEqualTo(TsidMapper.toInternal(tutoringId));
        AuditEvent started = audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY,
                b.getId()).getLast();
        assertThat(started.getAction()).isEqualTo("TUTORING_STARTED");
        assertThat(after(started, "ticketNumber")).isEqualTo(String.valueOf(ticket(ticketId).getNumber()));
        scheda("tutor1", b).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.open.tickets[0].id").value(ticketId));
    }

    @Test
    void allaRipresaInCarico_unaSegnalazioneInUnAltroProgetto_nonSiCollega() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor2());
        String first = start("tutor2", b, polis);
        String ticketId = submitted("tutor2", b, polis);
        close("tutor2", first);

        start("tutor2", b, gol);

        assertThat(ticket(ticketId).getTutoring().getId()).isEqualTo(TsidMapper.toInternal(first));
        scheda("tutor2", b).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.open.tickets", hasSize(0)))
                // c'è già una segnalazione aperta: niente invio dalla presa in carico
                .andExpect(jsonPath("$.tutoring.ticketProjectId").doesNotExist());
    }

    @Test
    void ilTutoraggioSiChiudeConLaSegnalazioneAperta_cheProsegueERestaCollegata() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor1());
        String tutoringId = start("tutor1", b, gol);
        String ticketId = submitted("tutor1", b, gol);

        close("tutor1", tutoringId);

        assertThat(ticket(ticketId).getTutoring().getId()).isEqualTo(TsidMapper.toInternal(tutoringId));
        scheda("tutor1", b).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.open").doesNotExist())
                .andExpect(jsonPath("$.tutoring.history[0].tickets[0].id").value(ticketId))
                .andExpect(jsonPath("$.tutoring.history[0].tickets[0].status").value("NUOVA"));
        ticketDetail("tutor1", ticketId).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NUOVA"))
                .andExpect(jsonPath("$.tutoring.closedAt").value(TODAY.toString()));
    }

    @Test
    void ilProgettoNonSiCorregge_ilCollegamentoResta() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor2());
        String tutoringId = start("tutor2", b, gol);
        String ticketId = submitted("tutor2", b, gol);

        String body = ticketDetail("tutor2", ticketId).andReturn().getResponse().getContentAsString();
        long version = ((Number) JsonPath.read(body, "$.version")).longValue();
        mockMvc.perform(put("/api/v1/tickets/" + ticketId + "/request").header(USER, "tutor2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"version\": %d, \"projectId\": \"%s\", \"jobCategoryId\": \"%s\", "
                                .formatted(version, id(polis.getId()), id(place.category().getId()))
                                + "\"internshipTypeId\": \"%s\"}".formatted(INTERNSHIP_TYPE)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("projectId"));
        assertThat(ticket(ticketId).getTutoring().getId()).isEqualTo(TsidMapper.toInternal(tutoringId));
    }

    /** Il valore dopo di un campo dell'evento, come testo. */
    private static String after(AuditEvent event, String field) {
        return event.getChanges().get(field) instanceof Map<?, ?> change
                ? String.valueOf(change.get("after"))
                : null;
    }
}
