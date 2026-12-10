package it.nexus.web.rest.resource;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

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
import it.nexus.domain.Beneficiary;
import it.nexus.domain.MeetingType;
import it.nexus.domain.Project;
import it.nexus.domain.Tutoring;
import it.nexus.domain.TutoringMeeting;
import it.nexus.domain.enumeration.TutoringOutcome;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.MeetingTypeRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.TutoringMeetingRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.support.TestFiscalCodes;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.WorkflowScenarios.Actors;
import it.nexus.support.WorkflowScenarios.Place;

/**
 * Storico dei tutoraggi nella scheda (US-1406): i tutoraggi chiusi, dal più recente, con progetto, Tutor, date ed esito
 * anche di altri progetti; date e tipologie degli incontri a ogni Tutor che vede la scheda, le note solo al Tutor del
 * tutoraggio e al Coordinatore; Call Center e ADMIN vedono l'elenco, non gli incontri.
 */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class TutoringHistoryIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;
    private static final LocalDate TODAY = LocalDate.now(TimeConfig.ZONE);

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired AppUserRepository users;
    @Autowired ProjectRepository projects;
    @Autowired BeneficiaryRepository beneficiaries;
    @Autowired TutoringRepository tutorings;
    @Autowired TutoringMeetingRepository meetings;
    @Autowired MeetingTypeRepository meetingTypes;

    private Actors actors;
    private Place place;
    /** GOL con il tutoraggio: tutor1 e tutor2. */
    private Project gol;
    /** POLIS con il tutoraggio: solo tutor2. */
    private Project polis;
    private MeetingType prior;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
        rename(actors.tutor1(), "Mario", "Rossi");
        rename(actors.tutor2(), "Lucia", "Verdi");
        place = scenarios.place();
        gol = withTutoring(scenarios.project("GOL", actors.tutor1(), actors.tutor2()));
        polis = withTutoring(scenarios.project("POLIS", actors.tutor2()));
        prior = meetingTypes.findByCode(MeetingType.PRIOR).orElseThrow();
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

    /** Tutoraggio chiuso {@code daysAgo} giorni fa, durato dieci giorni, con un incontro. */
    private Tutoring closed(Beneficiary beneficiary, Project project, AppUser tutor, int daysAgo,
            TutoringOutcome outcome) {
        Tutoring tutoring = new Tutoring(beneficiary, project, tutor, TODAY.minusDays(daysAgo + 10L));
        tutoring.close(TODAY.minusDays(daysAgo), outcome);
        tutorings.saveAndFlush(tutoring);
        meetings.saveAndFlush(new TutoringMeeting(tutoring, LocalDate.now(TimeConfig.ZONE).minusDays(daysAgo + 5L),
                prior, "Note riservate del colloquio"));
        return tutoring;
    }

    private ResultActions detail(String user, Beneficiary beneficiary) throws Exception {
        return mockMvc.perform(get("/api/v1/beneficiaries/" + TsidMapper.toExternal(beneficiary.getId()))
                .header(USER, user));
    }

    private ResultActions diary(String user, Tutoring tutoring) throws Exception {
        return mockMvc.perform(get("/api/v1/tutorings/" + TsidMapper.toExternal(tutoring.getId()) + "/meetings")
                .header(USER, user));
    }

    @Test
    void ilNuovoTutor_vedeITutoraggiPrecedenti_ancheDiAltriProgetti_conIncontriSenzaNote() throws Exception {
        // beneficiario di tutor2, seguito prima in POLIS e poi in GOL da tutor2; ora tutor1 ne avvia un tutoraggio
        Beneficiary b = beneficiaryOf(actors.tutor2());
        Tutoring older = closed(b, polis, actors.tutor2(), 40, TutoringOutcome.DROPPED_OUT);
        Tutoring newer = closed(b, gol, actors.tutor2(), 5, TutoringOutcome.CONCLUDED);
        mockMvc.perform(post("/api/v1/tutorings").header(USER, "tutor1").contentType(MediaType.APPLICATION_JSON)
                .content(("{\"fiscalCode\": \"%s\", \"projectId\": \"%s\", \"startDate\": \"%s\", "
                        + "\"careAgencyId\": \"%s\"}")
                        .formatted(b.getFiscalCode(), TsidMapper.toExternal(gol.getId()), TODAY,
                                TsidMapper.toExternal(scenarios.careAgency().getId()))))
                .andExpect(status().isCreated());

        detail("tutor1", b).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.open.mine").value(true))
                // dal più recente
                .andExpect(jsonPath("$.tutoring.history[*].projectName", contains(gol.getName(), polis.getName())))
                .andExpect(jsonPath("$.tutoring.history[1].id").value(TsidMapper.toExternal(older.getId())))
                .andExpect(jsonPath("$.tutoring.history[1].tutorName").value("Lucia Verdi"))
                .andExpect(jsonPath("$.tutoring.history[1].outcome").value("DROPPED_OUT"))
                .andExpect(jsonPath("$.tutoring.history[1].startedAt").exists())
                .andExpect(jsonPath("$.tutoring.history[1].closedAt").exists());
        // il diario di POLIS, un progetto non suo: date e tipologie, senza note e senza scrivere
        diary("tutor1", older).andExpect(status().isOk())
                .andExpect(jsonPath("$.tutorName").value("Lucia Verdi"))
                .andExpect(jsonPath("$.notesVisible").value(false))
                .andExpect(jsonPath("$.editable").value(false))
                .andExpect(jsonPath("$.meetings[0].type.name").value("Pregresso"))
                .andExpect(jsonPath("$.meetings[0].notes").doesNotExist());
        // il Tutor di quel tutoraggio ha ancora le note, senza scrivere: è chiuso
        diary("tutor2", newer).andExpect(jsonPath("$.notesVisible").value(true))
                .andExpect(jsonPath("$.editable").value(false))
                .andExpect(jsonPath("$.meetings[0].notes").value("Note riservate del colloquio"));
    }

    @Test
    void callCenterEAdmin_lElencoSenzaIncontri() throws Exception {
        Beneficiary b = beneficiaryOf(actors.tutor2());
        Tutoring tutoring = closed(b, polis, actors.tutor2(), 5, TutoringOutcome.EMPLOYED);

        for (String user : new String[] {"operatore.cc", "admin"}) {
            detail(user, b).andExpect(jsonPath("$.tutoring.history[0].tutorName").value("Lucia Verdi"))
                    .andExpect(jsonPath("$.tutoring.history[0].outcome").value("EMPLOYED"))
                    .andExpect(jsonPath("$.tutoring.history[0].id").doesNotExist());
            diary(user, tutoring).andExpect(status().isForbidden());
        }
    }

    @Test
    void chiNonVedeLaScheda_nonVedeIlDiario_eLaRicercaNonHaLoStorico() throws Exception {
        // beneficiario di tutor2 seguito solo in POLIS: tutor1 non ne vede la scheda
        Beneficiary b = beneficiaryOf(actors.tutor2());
        Tutoring tutoring = closed(b, polis, actors.tutor2(), 5, TutoringOutcome.CONCLUDED);

        detail("tutor1", b).andExpect(status().isNotFound());
        diary("tutor1", tutoring).andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/beneficiaries/lookup").header(USER, "tutor1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fiscalCode\": \"%s\"}".formatted(b.getFiscalCode())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tutoring.history").isEmpty());
    }

    @Test
    void unTutoraggioApertoDiUnAltroProgetto_restaSenzaDiario() throws Exception {
        // beneficiario di tutor1 in tutoraggio aperto con tutor2 in POLIS: tutor1 lo vede da proprietario
        Beneficiary b = beneficiaryOf(actors.tutor1());
        Tutoring open = tutorings.saveAndFlush(new Tutoring(b, polis, actors.tutor2(), TODAY));

        detail("tutor1", b).andExpect(jsonPath("$.tutoring.open.projectName").value(polis.getName()))
                .andExpect(jsonPath("$.tutoring.open.id").doesNotExist())
                .andExpect(jsonPath("$.tutoring.history").isEmpty());
        diary("tutor1", open).andExpect(status().isNotFound());
    }
}
