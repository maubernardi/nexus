package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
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

import com.jayway.jsonpath.JsonPath;

import it.nexus.TestcontainersConfiguration;
import it.nexus.config.TimeConfig;
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.AppUser;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.JobCategory;
import it.nexus.domain.Project;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Tutoring;
import it.nexus.domain.UserProject;
import it.nexus.domain.Zone;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.JobCategoryRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TicketStatusHistoryRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.repository.ZoneRepository;
import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class TicketResourceIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;

    @Autowired MockMvc mockMvc;
    @Autowired AppUserRepository users;
    @Autowired ProjectRepository projects;
    @Autowired UserProjectRepository userProjects;
    @Autowired ZoneRepository zones;
    @Autowired JobCategoryRepository categories;
    @Autowired BeneficiaryRepository beneficiaries;
    @Autowired TicketRepository tickets;
    @Autowired TicketStatusHistoryRepository history;
    @Autowired EntityManager em;
    @Autowired AuditEventRepository audit;
    @Autowired TutoringRepository tutorings;

    private String beneficiaryId;
    private String secondBeneficiaryId;
    private String otherTutorBeneficiaryId;
    /** Registrato da tutor1, che non lo ha in carico. */
    private String notInChargeBeneficiaryId;
    /** Progetto di tutor1 diverso da quello della presa in carico. */
    private String polisProjectId;
    private String projectId;
    private String inactiveProjectId;
    private String unassignedProjectId;
    private String categoryId;
    private String inactiveCategoryId;

    @BeforeEach
    void setUp() {
        AppUser tutor1 = users.save(TestEntities.user("tutor1", Role.TUTOR, "00000000-0000-4000-8000-000000000001"));
        AppUser tutor2 = users.save(TestEntities.user("tutor2", Role.TUTOR, "00000000-0000-4000-8000-000000000002"));
        users.save(TestEntities.user("operatore.cc", Role.CALL_CENTER, "00000000-0000-4000-8000-000000000003"));
        users.save(TestEntities.user("admin", Role.ADMIN, "00000000-0000-4000-8000-000000000004"));
        Zone zone = zones.save(TestEntities.zone("ZNORD"));

        Project gol = projects.save(TestEntities.project("TGOL"));
        Project polis = projects.save(TestEntities.project("TPOLIS"));
        Project closed = TestEntities.project("TCHIUSO");
        closed.setActive(false);
        closed = projects.save(closed);
        Project unassigned = projects.save(TestEntities.project("TALTRO"));
        userProjects.save(new UserProject(tutor1, polis));
        userProjects.save(new UserProject(tutor1, gol));
        userProjects.save(new UserProject(tutor1, closed));
        userProjects.save(new UserProject(tutor2, unassigned));

        JobCategory category = categories.save(TestEntities.jobCategory("TMAG"));
        JobCategory inactiveCategory = TestEntities.jobCategory("TOLD");
        inactiveCategory.setActive(false);
        inactiveCategory = categories.save(inactiveCategory);

        // la segnalazione nasce dalla presa in carico, nel suo progetto (US-1414)
        LocalDate today = LocalDate.now(TimeConfig.ZONE);
        Beneficiary first = beneficiaries.save(TestEntities.beneficiary(tutor1, zone));
        Beneficiary second = beneficiaries.save(TestEntities.beneficiary(tutor1, zone));
        Beneficiary others = beneficiaries.save(TestEntities.beneficiary(tutor2, zone));
        tutorings.save(new Tutoring(first, gol, tutor1, today));
        tutorings.save(new Tutoring(second, gol, tutor1, today));
        tutorings.save(new Tutoring(others, unassigned, tutor2, today));
        notInChargeBeneficiaryId = TsidMapper.toExternal(
                beneficiaries.save(TestEntities.beneficiary(tutor1, zone)).getId());
        beneficiaryId = TsidMapper.toExternal(first.getId());
        secondBeneficiaryId = TsidMapper.toExternal(second.getId());
        otherTutorBeneficiaryId = TsidMapper.toExternal(others.getId());
        polisProjectId = TsidMapper.toExternal(polis.getId());
        projectId = TsidMapper.toExternal(gol.getId());
        inactiveProjectId = TsidMapper.toExternal(closed.getId());
        unassignedProjectId = TsidMapper.toExternal(unassigned.getId());
        categoryId = TsidMapper.toExternal(category.getId());
        inactiveCategoryId = TsidMapper.toExternal(inactiveCategory.getId());
        userProjects.flush();
    }

    private ResultActions submit(String user, String beneficiary, String project, String category) throws Exception {
        String json = """
                {"beneficiaryId": "%s", "projectId": "%s", "jobCategoryId": "%s", "internshipTypeId": "0RSRFD8XW8G36"}
                """.formatted(beneficiary, project, category);
        return mockMvc.perform(post("/api/v1/tickets").header(USER, user).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void segnalazioneRiuscita_nuovaConNumeroECronologia() throws Exception {
        String response = submit("tutor1", beneficiaryId, projectId, categoryId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NUOVA"))
                .andExpect(jsonPath("$.type").value("NORMAL"))
                .andExpect(jsonPath("$.fastTrack").value(false))
                .andExpect(jsonPath("$.number").isNumber())
                .andExpect(jsonPath("$.beneficiary.id").value(beneficiaryId))
                .andExpect(jsonPath("$.project.code").value("TGOL"))
                .andExpect(jsonPath("$.requestedJobCategory.code").value("TMAG"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        Long id = TsidMapper.toInternal(JsonPath.read(response, "$.id"));
        var ticket = tickets.findById(id).orElseThrow();
        assertThat(ticket.getTutor().getUsername()).isEqualTo("tutor1");
        assertThat(history.findByTicketIdOrderByCreatedAtAsc(id))
                .singleElement()
                .satisfies(row -> {
                    assertThat(row.getFromStatus()).isNull();
                    assertThat(row.getToStatus()).isEqualTo(TicketStatus.NUOVA);
                    assertThat(row.getCreatedBy()).isEqualTo("tutor1");
                });
    }

    @Test
    void numeriProgressivi() throws Exception {
        Number first = JsonPath.read(submit("tutor1", beneficiaryId, projectId, categoryId)
                .andReturn().getResponse().getContentAsString(), "$.number");
        Number second = JsonPath.read(submit("tutor1", secondBeneficiaryId, projectId, categoryId)
                .andReturn().getResponse().getContentAsString(), "$.number");
        assertThat(second.longValue()).isGreaterThan(first.longValue());
    }

    @Test
    void beneficiarioConSegnalazioneAperta_400ConNumero() throws Exception {
        Number first = JsonPath.read(submit("tutor1", beneficiaryId, projectId, categoryId)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.number");

        submit("tutor1", beneficiaryId, projectId, categoryId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("beneficiaryId"))
                .andExpect(jsonPath("$.fieldErrors[0].message")
                        .value("Il beneficiario ha già una segnalazione aperta (n. %d)".formatted(first.longValue())));
        assertThat(tickets.count()).isEqualTo(1);
    }

    @Test
    void segnalazioneConclusa_neConsenteUnaNuova() throws Exception {
        Long id = TsidMapper.toInternal(JsonPath.read(submit("tutor1", beneficiaryId, projectId, categoryId)
                .andReturn().getResponse().getContentAsString(), "$.id"));
        em.createNativeQuery("UPDATE ticket SET status = 'FORM_RESTITUZIONE' WHERE id = :id").setParameter("id", id)
                .executeUpdate();
        em.clear();

        submit("tutor1", beneficiaryId, projectId, categoryId).andExpect(status().isCreated());
    }

    /**
     * La zona serve per inserire la segnalazione (US-209), ma si può togliere dopo dalla scheda (US-208): la segnalazione
     * resta negli elenchi, senza zona.
     */
    @Test
    void beneficiarioSenzaZona_segnalazioneNegliElenchiESenzaZonaNelDettaglio() throws Exception {
        String id = JsonPath.read(submit("tutor1", beneficiaryId, projectId, categoryId).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");
        Beneficiary first = beneficiaries.findById(TsidMapper.toInternal(beneficiaryId)).orElseThrow();
        first.setResidenceZone(null);
        beneficiaries.saveAndFlush(first);
        em.flush();
        em.clear();

        mockMvc.perform(get("/api/v1/tickets").header(USER, "operatore.cc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$..id", hasItem(id)));
        mockMvc.perform(get("/api/v1/tickets/" + id).header(USER, "operatore.cc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.beneficiaryZone").doesNotExist());
    }

    @Test
    void senzaZonaEMezzoDiTrasporto_400ConIDatiMancanti_nessunaSegnalazione() throws Exception {
        Beneficiary first = beneficiaries.findById(TsidMapper.toInternal(beneficiaryId)).orElseThrow();
        first.setResidenceZone(null);
        first.setTransportMode(null);
        beneficiaries.saveAndFlush(first);

        submit("tutor1", beneficiaryId, projectId, categoryId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("beneficiaryId"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("Per inserire la segnalazione completa nella "
                        + "scheda del beneficiario: la zona di residenza, il mezzo di trasporto abituale"));
        assertThat(tickets.count()).isZero();
    }

    /** Patente, veicolo proprio e L. 68/99 restano facoltativi (PO, 13/12). */
    @Test
    void patenteVeicoloEL68NonIndicati_laSegnalazioneSiInserisce() throws Exception {
        Beneficiary first = beneficiaries.findById(TsidMapper.toInternal(beneficiaryId)).orElseThrow();
        first.clearDrivingLicense();
        first.setHasVehicle(null);
        first.setHasLaw68(null);
        beneficiaries.saveAndFlush(first);

        submit("tutor1", beneficiaryId, projectId, categoryId).andExpect(status().isCreated());
    }

    @Test
    void elencoBeneficiari_iDatiCheMancanoPerLaSegnalazione() throws Exception {
        Beneficiary second = beneficiaries.findById(TsidMapper.toInternal(secondBeneficiaryId)).orElseThrow();
        second.setTransportMode(null);
        beneficiaries.saveAndFlush(second);

        mockMvc.perform(get("/api/v1/beneficiaries").header(USER, "tutor1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '%s')].referralMissing[*]".formatted(secondBeneficiaryId))
                        .value(org.hamcrest.Matchers.contains("transportMode")))
                .andExpect(jsonPath("$[?(@.id == '%s')].referralMissing".formatted(beneficiaryId)).isEmpty());
    }

    @Test
    void elencoBeneficiari_riportaLaSegnalazioneAperta() throws Exception {
        Number number = JsonPath.read(submit("tutor1", beneficiaryId, projectId, categoryId)
                .andReturn().getResponse().getContentAsString(), "$.number");

        mockMvc.perform(get("/api/v1/beneficiaries").header(USER, "tutor1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '%s')].openTicketNumber".formatted(beneficiaryId)).value(number.intValue()))
                .andExpect(jsonPath("$[?(@.id == '%s')].openTicketNumber".formatted(secondBeneficiaryId)).isEmpty());
    }

    @Test
    void beneficiarioNonInCarico_400_primaLaPresaInCarico() throws Exception {
        submit("tutor1", notInChargeBeneficiaryId, projectId, categoryId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("beneficiaryId"))
                .andExpect(jsonPath("$.fieldErrors[0].message")
                        .value("Prima prendilo in carico, poi inserisci la segnalazione"));
        assertThat(tickets.count()).isZero();
    }

    @Test
    void progettoDiversoDaQuelloDellaPresaInCarico_400SulCampo() throws Exception {
        submit("tutor1", beneficiaryId, polisProjectId, categoryId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("projectId"))
                .andExpect(jsonPath("$.fieldErrors[0].message")
                        .value(org.hamcrest.Matchers.startsWith(
                                "La segnalazione è nel progetto della presa in carico")));
        assertThat(tickets.count()).isZero();
    }

    @Test
    void laSegnalazioneNasceCollegataAllaPresaInCarico() throws Exception {
        Long id = TsidMapper.toInternal(JsonPath.read(submit("tutor1", beneficiaryId, projectId, categoryId)
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id"));
        assertThat(tickets.findById(id).orElseThrow().getTutoring()).isNotNull();
    }

    @Test
    void progettoNonAssegnato_400SulCampo() throws Exception {
        submit("tutor1", beneficiaryId, unassignedProjectId, categoryId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("projectId"));
        assertThat(tickets.count()).isZero();
    }

    @Test
    void progettoDisattivato_400SulCampo() throws Exception {
        submit("tutor1", beneficiaryId, inactiveProjectId, categoryId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("projectId"));
    }

    @Test
    void progettoSenzaSegnalazioni_400SulCampo_eIMieiProgettiLoDicono() throws Exception {
        Project gol = projects.findById(TsidMapper.toInternal(projectId)).orElseThrow();
        gol.setReferralsEnabled(false);
        gol.setTutoringEnabled(true);
        projects.flush();
        submit("tutor1", beneficiaryId, projectId, categoryId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("projectId"))
                .andExpect(jsonPath("$.fieldErrors[0].message")
                        .value("Nel progetto %s le segnalazioni non sono attive".formatted(gol.getName())));
        assertThat(tickets.count()).isZero();
        // US-1401: i progetti del Tutor dicono quali funzionalità hanno accese
        mockMvc.perform(get("/api/v1/me/projects").header(USER, "tutor1"))
                .andExpect(jsonPath("$[0].code").value("TGOL"))
                .andExpect(jsonPath("$[0].referrals").value(false))
                .andExpect(jsonPath("$[0].tutoring").value(true))
                .andExpect(jsonPath("$[1].code").value("TPOLIS"))
                .andExpect(jsonPath("$[1].referrals").value(true))
                .andExpect(jsonPath("$[1].tutoring").value(false));
    }

    @Test
    void beneficiarioDiUnAltroTutor_400SulCampoComeSeNonEsistesse() throws Exception {
        String altrui = submit("tutor1", otherTutorBeneficiaryId, projectId, categoryId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("beneficiaryId"))
                .andReturn().getResponse().getContentAsString();
        String inesistente = submit("tutor1", "0000000000000", projectId, categoryId)
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString();
        assertThat(JsonPath.<String>read(altrui, "$.fieldErrors[0].message"))
                .isEqualTo(JsonPath.<String>read(inesistente, "$.fieldErrors[0].message"));
    }

    @Test
    void mansioneDisattivata_400SulCampo() throws Exception {
        submit("tutor1", beneficiaryId, projectId, inactiveCategoryId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("jobCategoryId"));
    }

    @Test
    void campiMancanti_400ConTuttiGliErrori() throws Exception {
        mockMvc.perform(post("/api/v1/tickets").header(USER, "tutor1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                // beneficiario, progetto, mansione richiesta e tipo di tirocinio (US-605)
                .andExpect(jsonPath("$.fieldErrors", hasSize(4)));
    }

    @Test
    void callCenterEAdmin_403() throws Exception {
        submit("operatore.cc", beneficiaryId, projectId, categoryId).andExpect(status().isForbidden());
        submit("admin", beneficiaryId, projectId, categoryId).andExpect(status().isForbidden());
        assertThat(tickets.count()).isZero();
    }

    @Test
    void mieiProgetti_soloAttiviAssegnatiOrdinatiPerNome() throws Exception {
        mockMvc.perform(get("/api/v1/me/projects").header(USER, "tutor1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", contains("TGOL", "TPOLIS")));
        mockMvc.perform(get("/api/v1/me/projects").header(USER, "operatore.cc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void invio_registraNellAuditLeSceltePerAutore() throws Exception {
        Long id = TsidMapper.toInternal(JsonPath.read(submit("tutor1", beneficiaryId, projectId, categoryId)
                .andReturn().getResponse().getContentAsString(), "$.id"));

        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.TICKET, id))
                .singleElement()
                .satisfies(event -> {
                    assertThat(event.getAction()).isEqualTo("SUBMIT");
                    assertThat(event.getCreatedBy()).isEqualTo("tutor1");
                    assertThat(event.getChanges())
                            .containsKeys("status", "beneficiaryId", "projectId", "requestedJobCategoryId", "type");
                    @SuppressWarnings("unchecked")
                    java.util.Map<String, Object> statusChange = (java.util.Map<String, Object>) event.getChanges().get("status");
                    assertThat(statusChange).containsEntry("before", null).containsEntry("after", "NUOVA");
                    assertThat(event.getChanges().get("beneficiaryId").toString()).contains(beneficiaryId);
                });
    }

    @Test
    void invioRifiutato_nessunEventoDiAudit() throws Exception {
        long before = audit.count();
        submit("tutor1", beneficiaryId, unassignedProjectId, categoryId).andExpect(status().isBadRequest());
        assertThat(audit.count()).isEqualTo(before);
    }
}
