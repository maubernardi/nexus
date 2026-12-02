package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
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
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.AppUser;
import it.nexus.domain.AuditEvent;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.Project;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Tutoring;
import it.nexus.domain.UserProject;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.domain.enumeration.TutoringOutcome;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.TicketRepository;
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

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired AppUserRepository users;
    @Autowired ProjectRepository projects;
    @Autowired UserProjectRepository userProjects;
    @Autowired BeneficiaryRepository beneficiaries;
    @Autowired TicketRepository tickets;
    @Autowired TutoringRepository tutorings;
    @Autowired AuditEventRepository audit;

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
        return tutorings.saveAndFlush(new Tutoring(beneficiary, gol, tutor, Instant.now()));
    }

    private ResultActions close(String user, Tutoring tutoring, String body) throws Exception {
        return mockMvc.perform(post("/api/v1/tutorings/" + TsidMapper.toExternal(tutoring.getId()) + "/close")
                .header(USER, user).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions close(String user, Tutoring tutoring, TutoringOutcome outcome) throws Exception {
        return close(user, tutoring, "{\"outcome\": \"%s\"}".formatted(outcome));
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
    void ilTutorChiude_conLEsito_ePoiLaSchedaTornaAlProprietario_eSiRiavvia() throws Exception {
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
        // la scheda torna al proprietario (Q14) e il beneficiario si può riavviare, anche da un altro Tutor
        detail("tutor2", tutoring).andExpect(jsonPath("$.tutoring.open").doesNotExist())
                .andExpect(jsonPath("$.tutoring.closable").value(false))
                .andExpect(jsonPath("$.tutoring.startable").value(true))
                .andExpect(jsonPath("$.editable").value(true));
        mockMvc.perform(post("/api/v1/tutorings").header(USER, "tutor2").contentType(MediaType.APPLICATION_JSON)
                .content("{\"fiscalCode\": \"%s\", \"projectId\": \"%s\"}".formatted(
                        tutoring.getBeneficiary().getFiscalCode(), TsidMapper.toExternal(gol.getId()))))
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

        close("tutor1", tutoring, "{}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("outcome"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("Scegli l'esito"));
        close("tutor1", tutoring, "{\"outcome\": \"RINUNCIA\"}").andExpect(status().isBadRequest());
        close("tutor1", tutoring, TutoringOutcome.CONCLUDED).andExpect(status().isNoContent());
        close("tutor1", tutoring, TutoringOutcome.EMPLOYED).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Il tutoraggio è già chiuso"));
    }

    @Test
    void conUnaSegnalazioneAperta_siChiude_eLaSegnalazioneProsegue() throws Exception {
        Tutoring tutoring = tutoring(actors.tutor1(), actors.tutor1());
        tickets.saveAndFlush(TestEntities.ticket(actors.tutor1(), gol, tutoring.getBeneficiary(), place.category()));

        close("tutor1", tutoring, TutoringOutcome.CONCLUDED).andExpect(status().isNoContent());

        assertThat(tickets.findFirstByBeneficiaryIdAndStatusNot(tutoring.getBeneficiary().getId(),
                TicketStatus.CLOSED)).isPresent();
    }
}
