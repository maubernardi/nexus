package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.TestcontainersConfiguration;
import it.nexus.config.TimeConfig;
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.AppUser;
import it.nexus.domain.AuditEvent;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.MeetingType;
import it.nexus.domain.Notification;
import it.nexus.domain.Project;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Ticket;
import it.nexus.domain.Tutoring;
import it.nexus.domain.TutoringMeeting;
import it.nexus.domain.UserProject;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.NotificationType;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.domain.enumeration.TutoringOutcome;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.MeetingTypeRepository;
import it.nexus.repository.NotificationRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringMeetingRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.support.TestFiscalCodes;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.WorkflowScenarios.Actors;
import it.nexus.support.WorkflowScenarios.Place;

/**
 * Spostamento della presa in carico tra Tutor (US-1409; PO, 09/12 e 17/12): dalla scheda, per l'ADMIN e il Coordinatore;
 * la presa in carico si chiude sempre con «Spostato a un altro Tutor» e ne parte una nuova dalla stessa data, con le
 * segnalazioni aperte; il nuovo Tutor legge le note di prima e riceve l'avviso.
 */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class TutoringTransferIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;
    private static final LocalDate TODAY = LocalDate.now(TimeConfig.ZONE);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String NOTES = "Colloquio sul curriculum: dato delicato di prova";

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired AppUserRepository users;
    @Autowired ProjectRepository projects;
    @Autowired UserProjectRepository userProjects;
    @Autowired BeneficiaryRepository beneficiaries;
    @Autowired TicketRepository tickets;
    @Autowired TutoringRepository tutorings;
    @Autowired TutoringMeetingRepository meetings;
    @Autowired MeetingTypeRepository meetingTypes;
    @Autowired NotificationRepository notifications;
    @Autowired AuditEventRepository audit;

    private Actors actors;
    private Place place;
    /** Paolo Bianchi, Tutor di GOL che non entra mai in NEXUS nelle prove: riceve le prese in carico. */
    private AppUser paolo;
    /** GOL con il tutoraggio: tutor1 (Mario Rossi), tutor2 (Lucia Verdi) e Paolo Bianchi. */
    private Project gol;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
        rename(actors.tutor1(), "Mario", "Rossi");
        rename(actors.tutor2(), "Lucia", "Verdi");
        paolo = users.save(TestEntities.user("tutor3", Role.TUTOR));
        rename(paolo, "Paolo", "Bianchi");
        place = scenarios.place();
        Project project = scenarios.project("GOL", actors.tutor1(), actors.tutor2(), paolo);
        project.setTutoringEnabled(true);
        gol = projects.saveAndFlush(project);
    }

    private void rename(AppUser user, String firstName, String lastName) {
        user.setFirstName(firstName);
        user.setLastName(lastName);
        users.saveAndFlush(user);
    }

    private void coordinate(AppUser tutor, Project project) {
        UserProject assignment = userProjects.findById(new UserProject.Id(tutor.getId(), project.getId()))
                .orElseThrow();
        assignment.setCoordinator(true);
        userProjects.saveAndFlush(assignment);
    }

    /** Un beneficiario in carico a {@code tutor} nel progetto da 30 giorni. */
    private Tutoring tutoring(AppUser tutor, Project project) {
        Beneficiary beneficiary = scenarios.beneficiary(tutor, place);
        beneficiary.setFiscalCode(TestFiscalCodes.next());
        beneficiaries.saveAndFlush(beneficiary);
        return tutorings.saveAndFlush(new Tutoring(beneficiary, project, tutor, TODAY.minusDays(30)));
    }

    private Ticket ticket(Tutoring tutoring, TicketStatus status) {
        Ticket ticket = TestEntities.ticket(tutoring.getTutor(), tutoring.getProject(), tutoring.getBeneficiary(),
                place.category());
        ticket.setTutoring(tutoring);
        ticket.setStatus(status);
        return tickets.saveAndFlush(ticket);
    }

    private static String id(Tutoring tutoring) {
        return TsidMapper.toExternal(tutoring.getId());
    }

    private ResultActions transfer(String user, Tutoring tutoring, String body) throws Exception {
        return mockMvc.perform(post("/api/v1/tutorings/" + id(tutoring) + "/transfer").header(USER, user)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions transfer(String user, Tutoring tutoring, AppUser target, LocalDate date) throws Exception {
        return transfer(user, tutoring, "{\"tutorId\": \"%s\", \"transferDate\": \"%s\"}"
                .formatted(TsidMapper.toExternal(target.getId()), date));
    }

    private ResultActions targets(String user, Tutoring tutoring) throws Exception {
        return mockMvc.perform(get("/api/v1/tutorings/" + id(tutoring) + "/transfer-targets").header(USER, user));
    }

    private ResultActions detail(String user, Tutoring tutoring) throws Exception {
        return mockMvc.perform(get("/api/v1/beneficiaries/"
                + TsidMapper.toExternal(tutoring.getBeneficiary().getId())).header(USER, user));
    }

    private Tutoring openOf(Tutoring tutoring) {
        return tutorings.findByBeneficiaryIdAndClosedAtIsNull(tutoring.getBeneficiary().getId()).orElseThrow();
    }

    private List<Notification> received(AppUser user) {
        return notifications.findByRecipientIdOrderByCreatedAtDescIdDesc(user.getId(), Pageable.unpaged());
    }

    @Test
    void ilCoordinatoreSposta_conLaData_eLaSegnalazioneApertaPassaConLei() throws Exception {
        coordinate(actors.tutor2(), gol);
        Tutoring tutoring = tutoring(actors.tutor1(), gol);
        Ticket open = ticket(tutoring, TicketStatus.NUOVA);
        Ticket closedTicket = ticket(tutoring, TicketStatus.CLOSED);
        detail("tutor2", tutoring).andExpect(jsonPath("$.tutoring.transferableId").value(id(tutoring)));

        transfer("tutor2", tutoring, paolo, TODAY.minusDays(1)).andExpect(status().isNoContent());

        Tutoring closed = tutorings.findById(tutoring.getId()).orElseThrow();
        assertThat(closed.getOutcome()).isEqualTo(TutoringOutcome.TRANSFERRED);
        assertThat(closed.getClosedAt()).isEqualTo(TODAY.minusDays(1));
        assertThat(closed.getTutor().getId()).isEqualTo(actors.tutor1().getId());
        Tutoring next = openOf(tutoring);
        assertThat(next.getTutor().getId()).isEqualTo(paolo.getId());
        assertThat(next.getProject().getId()).isEqualTo(gol.getId());
        assertThat(next.getStartedAt()).isEqualTo(TODAY.minusDays(1));
        assertThat(next.getTransferredFrom().getId()).isEqualTo(tutoring.getId());
        assertThat(next.isWithDiary()).isTrue();
        // la segnalazione aperta passa con lei; la chiusa resta nella storia di prima
        Ticket moved = tickets.findById(open.getId()).orElseThrow();
        assertThat(moved.getTutor().getId()).isEqualTo(paolo.getId());
        assertThat(moved.getTutoring().getId()).isEqualTo(next.getId());
        Ticket old = tickets.findById(closedTicket.getId()).orElseThrow();
        assertThat(old.getTutor().getId()).isEqualTo(actors.tutor1().getId());
        assertThat(old.getTutoring().getId()).isEqualTo(tutoring.getId());
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.TICKET, open.getId()))
                .extracting(AuditEvent::getAction).contains("TRANSFER");
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY,
                tutoring.getBeneficiary().getId()))
                .anySatisfy(e -> {
                    assertThat(e.getAction()).isEqualTo("TUTORING_TRANSFERRED");
                    assertThat(e.getChanges()).containsKeys("tutoring", "tutoringTutorId", "transferDate");
                });
        // l'avviso al nuovo Tutor porta alla scheda, con progetto e data
        assertThat(received(paolo)).singleElement().satisfies(n -> {
            assertThat(n.getType()).isEqualTo(NotificationType.TUTORING_TRANSFERRED);
            assertThat(n.getTutoring().getId()).isEqualTo(next.getId());
        });
        // nella scheda lo storico ha la presa in carico di prima, con l'esito dello spostamento
        detail("tutor2", tutoring)
                .andExpect(jsonPath("$.tutoring.history[0].outcome").value("TRANSFERRED"))
                .andExpect(jsonPath("$.tutoring.history[0].tutorName").value("Mario Rossi"));
    }

    @Test
    void iTutorPossibili_attiviDelProgetto_tranneQuelloAttuale() throws Exception {
        AppUser inactive = users.save(TestEntities.user("tutor4", Role.TUTOR));
        inactive.setActive(false);
        users.saveAndFlush(inactive);
        userProjects.saveAndFlush(new UserProject(inactive, gol));
        Tutoring tutoring = tutoring(actors.tutor1(), gol);

        targets("admin", tutoring).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", contains("Paolo Bianchi", "Lucia Verdi")));
    }

    @Test
    void lAdminSposta_ancheSenzaDiario() throws Exception {
        Project polis = scenarios.project("POLIS", actors.tutor1(), paolo);
        Tutoring tutoring = tutoring(actors.tutor1(), polis);
        assertThat(tutoring.isWithDiary()).isFalse();

        transfer("admin", tutoring, paolo, TODAY).andExpect(status().isNoContent());

        assertThat(tutorings.findById(tutoring.getId()).orElseThrow().getOutcome())
                .isEqualTo(TutoringOutcome.TRANSFERRED);
        Tutoring next = openOf(tutoring);
        assertThat(next.getTutor().getId()).isEqualTo(paolo.getId());
        assertThat(next.getStartedAt()).isEqualTo(TODAY);
        assertThat(next.isWithDiary()).isFalse();
    }

    @Test
    void laData_nonFutura_nonPrimaDellAvvioNeDellUltimoIncontro() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), gol);
        meetings.saveAndFlush(new TutoringMeeting(tutoring, TODAY.minusDays(3),
                meetingTypes.findByCode(MeetingType.PRIOR).orElseThrow(), NOTES));

        transfer("admin", tutoring, paolo, TODAY.plusDays(1)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("transferDate"))
                .andExpect(jsonPath("$.fieldErrors[0].message")
                        .value("La data dello spostamento non può essere futura"));
        transfer("admin", tutoring, paolo, TODAY.minusDays(31)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value(
                        "La data dello spostamento non può essere prima dell'avvio (%s)"
                                .formatted(DATE.format(TODAY.minusDays(30)))));
        transfer("admin", tutoring, paolo, TODAY.minusDays(4)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value(
                        "La data dello spostamento non può essere prima dell'ultimo incontro (%s)"
                                .formatted(DATE.format(TODAY.minusDays(3)))));
        transfer("admin", tutoring, "{\"tutorId\": \"%s\"}".formatted(TsidMapper.toExternal(paolo.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value("Scrivi la data dello spostamento"));

        assertThat(tutorings.findById(tutoring.getId()).orElseThrow().isOpen()).isTrue();
        transfer("admin", tutoring, paolo, TODAY.minusDays(3)).andExpect(status().isNoContent());
    }

    @Test
    void ilTutor_loStesso_nonDelProgetto_oDisattivato_nullaCambia() throws Exception {
        AppUser outside = users.save(TestEntities.user("tutor4", Role.TUTOR));
        AppUser inactive = users.save(TestEntities.user("tutor5", Role.TUTOR));
        inactive.setActive(false);
        users.saveAndFlush(inactive);
        userProjects.saveAndFlush(new UserProject(inactive, gol));
        Tutoring tutoring = tutoring(actors.tutor1(), gol);

        transfer("admin", tutoring, actors.tutor1(), TODAY).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("tutorId"))
                .andExpect(jsonPath("$.fieldErrors[0].message")
                        .value("È già il Tutor della presa in carico: scegline un altro"));
        transfer("admin", tutoring, outside, TODAY).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message", containsString("non è assegnato al progetto")));
        transfer("admin", tutoring, inactive, TODAY).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value("Scegli un Tutor attivo"));
        assertThat(tutorings.findById(tutoring.getId()).orElseThrow().isOpen()).isTrue();
    }

    @Test
    void ilSuoTutor_unCollega_unAltroCoordinatore_eIlCallCenter_nonSpostano() throws Exception {
        Project polis = scenarios.project("POLIS", actors.tutor2());
        coordinate(actors.tutor2(), polis);
        Tutoring tutoring = tutoring(actors.tutor1(), gol);

        detail("tutor1", tutoring).andExpect(jsonPath("$.tutoring.transferableId").doesNotExist());
        detail("tutor2", tutoring).andExpect(jsonPath("$.tutoring.transferableId").doesNotExist());
        transfer("tutor1", tutoring, paolo, TODAY).andExpect(status().isForbidden());
        transfer("tutor2", tutoring, paolo, TODAY).andExpect(status().isForbidden());
        transfer("operatore.cc", tutoring, paolo, TODAY).andExpect(status().isForbidden());
        targets("tutor2", tutoring).andExpect(status().isForbidden());
        assertThat(tutorings.findById(tutoring.getId()).orElseThrow().isOpen()).isTrue();
        // l'ADMIN non vede il diario: l'id per spostarla arriva a parte
        detail("admin", tutoring).andExpect(jsonPath("$.tutoring.open.id").doesNotExist())
                .andExpect(jsonPath("$.tutoring.transferableId").value(id(tutoring)));
    }

    @Test
    void unaPresaInCaricoChiusaNonSiSposta() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), gol);
        tutoring.close(TODAY, TutoringOutcome.CONCLUDED);
        tutorings.saveAndFlush(tutoring);

        transfer("admin", tutoring, paolo, TODAY).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("La presa in carico è già chiusa"));
    }

    @Test
    void ilNuovoTutorLeggeLeNote_ancheACatena_senzaCorreggerle() throws Exception {
        Tutoring first = tutoring(actors.tutor1(), gol);
        meetings.saveAndFlush(new TutoringMeeting(first, TODAY.minusDays(3),
                meetingTypes.findByCode(MeetingType.PRIOR).orElseThrow(), NOTES));
        // prima a Paolo Bianchi, poi a Lucia Verdi, che non coordina
        transfer("admin", first, paolo, TODAY.minusDays(2)).andExpect(status().isNoContent());
        transfer("admin", openOf(first), actors.tutor2(), TODAY).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/tutorings/" + id(first) + "/meetings").header(USER, "tutor2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notesVisible").value(true))
                .andExpect(jsonPath("$.meetings[0].notes").value(NOTES));
        mockMvc.perform(post("/api/v1/tutorings/" + id(first) + "/meetings").header(USER, "tutor2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"date\": \"%s\", \"meetingTypeId\": \"%s\", \"notes\": \"Altro\"}".formatted(TODAY,
                        TsidMapper.toExternal(meetingTypes.findByCode(MeetingType.PRIOR).orElseThrow().getId()))))
                .andExpect(status().is4xxClientError());
        // chi l'aveva prima continua a leggere le sue
        mockMvc.perform(get("/api/v1/tutorings/" + id(first) + "/meetings").header(USER, "tutor1"))
                .andExpect(jsonPath("$.meetings[0].notes").value(NOTES));
    }

    @Test
    void ilCoordinatoreASe_nessunAvviso() throws Exception {
        coordinate(actors.tutor2(), gol);
        Tutoring tutoring = tutoring(actors.tutor1(), gol);

        targets("tutor2", tutoring).andExpect(jsonPath("$[*].name", contains("Paolo Bianchi", "Lucia Verdi")));
        transfer("tutor2", tutoring, actors.tutor2(), TODAY).andExpect(status().isNoContent());

        assertThat(openOf(tutoring).getTutor().getId()).isEqualTo(actors.tutor2().getId());
        assertThat(received(actors.tutor2())).isEmpty();
    }

    @Test
    void lAvvisoNellApp_conProgettoEData_apreLaScheda() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), gol);

        transfer("admin", tutoring, actors.tutor2(), TODAY).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/notifications").header(USER, "tutor2"))
                .andExpect(jsonPath("$.items[0].type").value("TUTORING_TRANSFERRED"))
                .andExpect(jsonPath("$.items[0].beneficiaryId")
                        .value(TsidMapper.toExternal(tutoring.getBeneficiary().getId())))
                .andExpect(jsonPath("$.items[0].text", containsString(gol.getName())))
                .andExpect(jsonPath("$.items[0].text", containsString(DATE.format(TODAY))));
    }
}
