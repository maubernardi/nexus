package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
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
import it.nexus.domain.Project;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Tutoring;
import it.nexus.domain.TutoringMeeting;
import it.nexus.domain.UserProject;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.domain.enumeration.TutoringOutcome;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.MeetingTypeRepository;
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
 * Chiusura del tutoraggio (US-1405): con l'esito obbligatorio, dal suo Tutor o dal Coordinatore del progetto; dopo, il
 * diario è di sola lettura, la scheda torna al proprietario (Q14) e il beneficiario si riavvia; anche con una
 * segnalazione aperta (Q16).
 */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class TutoringCloseIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;
    private static final LocalDate TODAY = LocalDate.now(TimeConfig.ZONE);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired AppUserRepository users;
    @Autowired ProjectRepository projects;
    @Autowired UserProjectRepository userProjects;
    @Autowired BeneficiaryRepository beneficiaries;
    @Autowired TicketRepository tickets;
    @Autowired TutoringRepository tutorings;
    @Autowired AuditEventRepository audit;
    @Autowired TutoringMeetingRepository meetings;
    @Autowired MeetingTypeRepository meetingTypes;

    private Actors actors;
    private Place place;
    /** GOL con il tutoraggio: tutor1 e tutor2. */
    private Project gol;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
        rename(actors.tutor1(), "Mario", "Rossi");
        rename(actors.tutor2(), "Lucia", "Verdi");
        place = scenarios.place();
        Project project = scenarios.project("GOL", actors.tutor1(), actors.tutor2());
        project.setTutoringEnabled(true);
        gol = projects.saveAndFlush(project);
    }

    private void rename(AppUser user, String firstName, String lastName) {
        user.setFirstName(firstName);
        user.setLastName(lastName);
        users.saveAndFlush(user);
    }

    /** Beneficiario di {@code owner} in tutoraggio con {@code tutor} in GOL. */
    private Tutoring tutoring(AppUser owner, AppUser tutor) {
        Beneficiary beneficiary = scenarios.beneficiary(owner, place);
        beneficiary.setFiscalCode(TestFiscalCodes.next());
        beneficiaries.saveAndFlush(beneficiary);
        return tutorings.saveAndFlush(new Tutoring(beneficiary, gol, tutor, TODAY.minusDays(30)));
    }

    private ResultActions close(String user, Tutoring tutoring, String body) throws Exception {
        return mockMvc.perform(post("/api/v1/tutorings/" + TsidMapper.toExternal(tutoring.getId()) + "/close")
                .header(USER, user).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions close(String user, Tutoring tutoring, TutoringOutcome outcome) throws Exception {
        return close(user, tutoring, outcome, TODAY);
    }

    private ResultActions close(String user, Tutoring tutoring, TutoringOutcome outcome, LocalDate date)
            throws Exception {
        return close(user, tutoring, "{\"outcome\": \"%s\", \"closeDate\": \"%s\"}".formatted(outcome, date));
    }

    private ResultActions detail(String user, Tutoring tutoring) throws Exception {
        return mockMvc.perform(get("/api/v1/beneficiaries/"
                + TsidMapper.toExternal(tutoring.getBeneficiary().getId())).header(USER, user));
    }

    private List<AuditEvent> events(Tutoring tutoring) {
        return audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY,
                tutoring.getBeneficiary().getId());
    }

    @Test
    void ilTutorChiude_conLEsito_ePoiNessunoModificaLaScheda_eSiRiavvia() throws Exception {
        // beneficiario di tutor2, in tutoraggio con tutor1
        Tutoring tutoring = tutoring(actors.tutor2(), actors.tutor1());
        detail("tutor1", tutoring).andExpect(jsonPath("$.tutoring.closable").value(true))
                .andExpect(jsonPath("$.editable").value(true));

        close("tutor1", tutoring, TutoringOutcome.EMPLOYED).andExpect(status().isNoContent());

        Tutoring closed = tutorings.findById(tutoring.getId()).orElseThrow();
        assertThat(closed.isOpen()).isFalse();
        assertThat(closed.getOutcome()).isEqualTo(TutoringOutcome.EMPLOYED);
        assertThat(events(tutoring)).last().satisfies(e -> {
            assertThat(e.getAction()).isEqualTo("TUTORING_CLOSED");
            assertThat(e.getChanges()).containsKeys("tutoring", "outcome");
        });
        mockMvc.perform(get("/api/v1/tutorings").header(USER, "tutor1")).andExpect(jsonPath("$.total").value(0));
        // senza presa in carico nessuno modifica la scheda (US-1414); il beneficiario si riprende in carico, anche da
        // un altro Tutor
        detail("tutor2", tutoring).andExpect(jsonPath("$.tutoring.open").doesNotExist())
                .andExpect(jsonPath("$.tutoring.closable").value(false))
                .andExpect(jsonPath("$.tutoring.startable").value(true))
                .andExpect(jsonPath("$.editable").value(false));
        mockMvc.perform(post("/api/v1/tutorings").header(USER, "tutor2").contentType(MediaType.APPLICATION_JSON)
                .content(("{\"fiscalCode\": \"%s\", \"projectId\": \"%s\", \"startDate\": \"%s\", "
                        + "\"careAgencyId\": \"%s\"}")
                        .formatted(tutoring.getBeneficiary().getFiscalCode(), TsidMapper.toExternal(gol.getId()), TODAY,
                                TsidMapper.toExternal(scenarios.careAgency().getId()))))
                .andExpect(status().isCreated());
    }

    @Test
    void ilCoordinatoreDelProgettoChiude() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), actors.tutor1());
        UserProject assignment = userProjects.findById(new UserProject.Id(actors.tutor2().getId(), gol.getId()))
                .orElseThrow();
        assignment.setCoordinator(true);
        userProjects.saveAndFlush(assignment);

        detail("tutor2", tutoring).andExpect(jsonPath("$.tutoring.closable").value(true));
        close("tutor2", tutoring, TutoringOutcome.DROPPED_OUT).andExpect(status().isNoContent());
        assertThat(tutorings.findById(tutoring.getId()).orElseThrow().getOutcome())
                .isEqualTo(TutoringOutcome.DROPPED_OUT);
    }

    @Test
    void unCollegaNonCoordinatore_ilCallCenterELAdmin_nonChiudono() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), actors.tutor1());

        detail("tutor2", tutoring).andExpect(jsonPath("$.tutoring.closable").value(false));
        close("tutor2", tutoring, TutoringOutcome.CONCLUDED).andExpect(status().isForbidden());
        close("operatore.cc", tutoring, TutoringOutcome.CONCLUDED).andExpect(status().isForbidden());
        close("admin", tutoring, TutoringOutcome.CONCLUDED).andExpect(status().isForbidden());
        assertThat(tutorings.findById(tutoring.getId()).orElseThrow().isOpen()).isTrue();
    }

    @Test
    void esitoObbligatorio_eUnTutoraggioChiusoNonSiRichiude() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), actors.tutor1());

        close("tutor1", tutoring, "{\"closeDate\": \"%s\"}".formatted(TODAY)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("outcome"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("Scegli l'esito"));
        close("tutor1", tutoring, "{\"outcome\": \"CONCLUDED\"}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value("Scrivi la data di chiusura"));
        close("tutor1", tutoring, "{\"outcome\": \"RINUNCIA\"}").andExpect(status().isBadRequest());
        // «Spostato a un altro Tutor» lo mette solo lo spostamento (US-1409)
        close("tutor1", tutoring, TutoringOutcome.TRANSFERRED).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("outcome"));
        close("tutor1", tutoring, TutoringOutcome.CONCLUDED).andExpect(status().isNoContent());
        close("tutor1", tutoring, TutoringOutcome.EMPLOYED).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("La presa in carico è già chiusa"));
    }

    @Test
    void conUnaSegnalazioneAperta_siChiude_eLaSegnalazioneProsegue() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), actors.tutor1());
        tickets.saveAndFlush(TestEntities.ticket(actors.tutor1(), gol, tutoring.getBeneficiary(), place.category()));

        close("tutor1", tutoring, TutoringOutcome.CONCLUDED).andExpect(status().isNoContent());

        assertThat(tickets.findFirstByBeneficiaryIdAndStatusNot(tutoring.getBeneficiary().getId(),
                TicketStatus.CLOSED)).isPresent();
    }

    @Test
    void laDataDiChiusura_laSceglieChiChiude_nonFutura_nonPrimaDellAvvioNeDellUltimoIncontro() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), actors.tutor1());
        meetings.saveAndFlush(new TutoringMeeting(tutoring, TODAY.minusDays(3),
                meetingTypes.findByCode(MeetingType.PRIOR).orElseThrow(), "Colloquio"));

        close("tutor1", tutoring, TutoringOutcome.CONCLUDED, TODAY.plusDays(1)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("closeDate"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("La data di chiusura non può essere futura"));
        close("tutor1", tutoring, TutoringOutcome.CONCLUDED, TODAY.minusDays(31)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value(
                        "La data di chiusura non può essere prima dell'avvio (%s)"
                                .formatted(DATE.format(TODAY.minusDays(30)))));
        close("tutor1", tutoring, TutoringOutcome.CONCLUDED, TODAY.minusDays(4)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].message").value(
                        "La data di chiusura non può essere prima dell'ultimo incontro (%s)"
                                .formatted(DATE.format(TODAY.minusDays(3)))));

        close("tutor1", tutoring, TutoringOutcome.CONCLUDED, TODAY.minusDays(3)).andExpect(status().isNoContent());
        assertThat(tutorings.findById(tutoring.getId()).orElseThrow().getClosedAt()).isEqualTo(TODAY.minusDays(3));
        assertThat(events(tutoring).getLast().getChanges()).containsKey("closeDate");
    }
}
