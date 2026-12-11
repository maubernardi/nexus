package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import com.jayway.jsonpath.JsonPath;

import it.nexus.TestcontainersConfiguration;
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.BusinessCategory;
import it.nexus.domain.ContactRole;
import it.nexus.domain.Project;
import it.nexus.domain.Ticket;
import it.nexus.domain.UserProject;
import it.nexus.domain.Zone;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.WorkflowScenarios.Actors;
import it.nexus.support.WorkflowScenarios.Place;
import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
/** Cataloghi di zone e tipologie per l'ADMIN (US-106): aggiunta, nome, disattivazione, audit. */
class CatalogResourceIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;
    private static final String ZONES = "/api/v1/catalogs/zones";
    private static final String CATEGORIES = "/api/v1/catalogs/job-categories";
    private static final String PROJECTS = "/api/v1/catalogs/projects";

    @Autowired MockMvc mockMvc;
    @Autowired EntityManager em;
    @Autowired WorkflowScenarios scenarios;
    @Autowired AuditEventRepository audit;
    @Autowired ProjectRepository projects;
    @Autowired UserProjectRepository userProjects;

    private Actors actors;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
        em.flush();
    }

    private ResultActions create(String path, String name) throws Exception {
        return mockMvc.perform(post(path).header(USER, "admin").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"" + name + "\"}"));
    }

    private String createdId(String path, String name) throws Exception {
        return JsonPath.read(create(path, name).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");
    }

    private ResultActions action(String path, String id, String action) throws Exception {
        return mockMvc.perform(post(path + "/" + id + "/" + action).header(USER, "admin"));
    }

    @Test
    void nuovaZona_codiceDalNome_attivaEPerTutti_conAudit() throws Exception {
        String id = JsonPath.read(create(ZONES, "Sesto Fiorentino Nord")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("SESTO_FIORENTINO_NORD"))
                .andExpect(jsonPath("$.active").value(true))
                .andReturn().getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/reference/zones").header(USER, "tutor1"))
                .andExpect(jsonPath("$[*].name", hasItem("Sesto Fiorentino Nord")));
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.ZONE,
                TsidMapper.toInternal(id)))
                .singleElement()
                .satisfies(e -> {
                    assertThat(e.getAction()).isEqualTo("CREATE");
                    assertThat(e.getChanges()).containsKeys("code", "name");
                });
    }

    @Test
    void nomeGiaAttivo_400SulCampo_ancheConMaiuscoleDiverse() throws Exception {
        createdId(CATEGORIES, "Fonico per eventi");
        create(CATEGORIES, "fonico PER eventi")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("name"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("«Fonico per eventi» è già nel catalogo"));
        create(CATEGORIES, "   ").andExpect(status().isBadRequest());
    }

    @Test
    void rinomina_ilCodiceNonCambia_conAudit() throws Exception {
        String id = createdId(CATEGORIES, "Aiuto cuoko");
        mockMvc.perform(put(CATEGORIES + "/" + id).header(USER, "admin").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Aiuto cuoco\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Aiuto cuoco"))
                .andExpect(jsonPath("$.code").value("AIUTO_CUOKO"));
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.JOB_CATEGORY,
                TsidMapper.toInternal(id)))
                .extracting(e -> e.getAction()).containsExactly("CREATE", "UPDATE");
    }

    @Test
    void disattivata_nonSelezionabileMaRestaSuiDati_poiRiattivata() throws Exception {
        String id = createdId(ZONES, "Zona di collaudo");
        Place place = scenarios.place();
        Beneficiary beneficiary = scenarios.beneficiary(actors.tutor1(), place);
        beneficiary.setResidenceZone(em.find(Zone.class, TsidMapper.toInternal(id)));
        em.flush();

        action(ZONES, id, "deactivate").andExpect(status().isOk()).andExpect(jsonPath("$.active").value(false));
        mockMvc.perform(get("/api/v1/reference/zones").header(USER, "tutor1"))
                .andExpect(jsonPath("$[*].name", not(hasItem("Zona di collaudo"))));
        // resta sui dati esistenti: il beneficiario la mantiene
        mockMvc.perform(get("/api/v1/beneficiaries/" + TsidMapper.toExternal(beneficiary.getId())).header(USER, "tutor1"))
                .andExpect(jsonPath("$.residenceZone.name").value("Zona di collaudo"));
        // l'elenco dell'ADMIN la mostra, dopo le attive
        String list = mockMvc.perform(get(ZONES).header(USER, "admin")).andReturn().getResponse().getContentAsString();
        List<Boolean> actives = JsonPath.read(list, "$[*].active");
        assertThat(actives.indexOf(false)).isGreaterThan(actives.lastIndexOf(true));

        // con un'altra zona attiva dello stesso nome non si riattiva
        String twin = createdId(ZONES, "Zona di collaudo");
        action(ZONES, id, "activate")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("«Zona di collaudo» è già attiva: rinomina questa voce prima di riattivarla"));
        action(ZONES, twin, "deactivate").andExpect(status().isOk());
        action(ZONES, id, "activate").andExpect(status().isOk()).andExpect(jsonPath("$.active").value(true));
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.ZONE,
                TsidMapper.toInternal(id)))
                .extracting(e -> e.getAction()).containsExactly("CREATE", "DEACTIVATE", "ACTIVATE");
    }

    @Test
    void soloLAdmin_ecatalogoSconosciuto404() throws Exception {
        mockMvc.perform(get(ZONES).header(USER, "operatore.cc")).andExpect(status().isForbidden());
        mockMvc.perform(post(CATEGORIES).header(USER, "operatore.cc").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Prova\"}")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/catalogs/non-esiste").header(USER, "admin")).andExpect(status().isNotFound());
    }

    @Test
    void tipiDiTirocinio_vociIniziali_gestiteComeGliAltriCataloghi() throws Exception {
        mockMvc.perform(get("/api/v1/catalogs/internship-types").header(USER, "admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItems("CURRICULARE", "EXTRACURRICULARE",
                        "INCLUSIONE", "SOCIO_TERAPEUTICO")));
        String id = JsonPath.read(create("/api/v1/catalogs/internship-types", "Estivo")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("ESTIVO"))
                .andReturn().getResponse().getContentAsString(), "$.id");
        // il Tutor li sceglie nella scheda del tirocinio: solo i tipi attivi
        action("/api/v1/catalogs/internship-types", id, "deactivate").andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/reference/internship-types").header(USER, "tutor1"))
                .andExpect(jsonPath("$[*].name", hasItem("Di inclusione")))
                .andExpect(jsonPath("$[*].name", not(hasItem("Estivo"))));
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.INTERNSHIP_TYPE,
                TsidMapper.toInternal(id)))
                .extracting(e -> e.getAction()).containsExactly("CREATE", "DEACTIVATE");
    }

    @Test
    void cataloghiDelReport_vociInizialiDiQ6_eSoloLeAttivePerIlReport() throws Exception {
        mockMvc.perform(get("/api/v1/catalogs/hiring-formulas").header(USER, "admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItems("Tempo determinato 3 mesi", "Tempo determinato 6 mesi",
                        "Tempo determinato 12 mesi", "Tempo indeterminato", "Contratto a chiamata",
                        "Prestazione occasionale")));
        mockMvc.perform(get("/api/v1/catalogs/no-hire-reasons").header(USER, "admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItems("AZIENDA_SENZA_RISORSE", "TIROCINANTE_NON_IDONEO",
                        "NESSUNA_INTENZIONE")));

        String formula = JsonPath.read(create("/api/v1/catalogs/hiring-formulas", "Apprendistato")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("APPRENDISTATO"))
                .andReturn().getResponse().getContentAsString(), "$.id");
        String reason = JsonPath.read(create("/api/v1/catalogs/no-hire-reasons", "Il tirocinante ha rinunciato")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");
        action("/api/v1/catalogs/no-hire-reasons", reason, "deactivate").andExpect(status().isOk());

        // il Tutor li sceglie nel report di restituzione (US-1101): solo le voci attive
        mockMvc.perform(get("/api/v1/reference/hiring-formulas").header(USER, "tutor1"))
                .andExpect(jsonPath("$[*].name", hasItem("Apprendistato")));
        mockMvc.perform(get("/api/v1/reference/no-hire-reasons").header(USER, "tutor1"))
                .andExpect(jsonPath("$[*].name", hasItem("L'azienda non ha risorse")))
                .andExpect(jsonPath("$[*].name", not(hasItem("Il tirocinante ha rinunciato"))));
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.HIRING_FORMULA,
                TsidMapper.toInternal(formula))).extracting(e -> e.getAction()).containsExactly("CREATE");
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.NO_HIRE_REASON,
                TsidMapper.toInternal(reason))).extracting(e -> e.getAction()).containsExactly("CREATE", "DEACTIVATE");
        // gestiti solo dall'ADMIN
        mockMvc.perform(get("/api/v1/catalogs/hiring-formulas").header(USER, "operatore.cc"))
                .andExpect(status().isForbidden());
    }

    @Test
    void motiviDiChiusura_vociIniziali_chiusuraRegolareNonSiDisattiva() throws Exception {
        String path = "/api/v1/catalogs/closure-reasons";
        mockMvc.perform(get(path).header(USER, "admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItems("CHIUSURA_REGOLARE", "INTERRUZIONE_AZIENDA",
                        "INTERRUZIONE_DESTINATARIO")));
        String regular = TsidMapper.toExternal(893700000000000361L);
        action(path, regular, "deactivate")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("«Chiusura regolare» non si disattiva: è il motivo automatico "
                        + "dei tirocini chiusi alla data prevista"));
        String other = createdId(path, "Interruzione anticipata per assunzione altrove");
        action(path, TsidMapper.toExternal(893700000000000363L), "deactivate").andExpect(status().isOk());

        // il Tutor sceglie solo le interruzioni attive, senza la chiusura regolare (US-1103)
        mockMvc.perform(get("/api/v1/reference/interruption-reasons").header(USER, "tutor1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", containsInAnyOrder("Interruzione anticipata per volontà dell'azienda",
                        "Interruzione anticipata per assunzione altrove")));
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.CLOSURE_REASON,
                TsidMapper.toInternal(other))).extracting(e -> e.getAction()).containsExactly("CREATE");
    }

    @Test
    void tipologieDiIncontro_pregressoFinDallInizioENonSiDisattiva() throws Exception {
        String path = "/api/v1/catalogs/meeting-types";
        String prior = TsidMapper.toExternal(893700000000000541L);
        mockMvc.perform(get(path).header(USER, "admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.code == 'PREGRESSO')].id").value(contains(prior)))
                .andExpect(jsonPath("$[?(@.code == 'PREGRESSO')].name").value(contains("Pregresso")))
                .andExpect(jsonPath("$[?(@.code == 'PREGRESSO')].active").value(contains(true)));
        action(path, prior, "deactivate")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "«Pregresso» non si disattiva: c'è sempre nei progetti con il tutoraggio"));

        // le altre si aggiungono, si rinominano e si disattivano come in ogni catalogo (US-106)
        String added = JsonPath.read(create(path, "Orientamento")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("ORIENTAMENTO"))
                .andReturn().getResponse().getContentAsString(), "$.id");
        create(path, "orientamento")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("name"));
        action(path, added, "deactivate").andExpect(status().isOk()).andExpect(jsonPath("$.active").value(false));
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.MEETING_TYPE,
                TsidMapper.toInternal(added))).extracting(e -> e.getAction()).containsExactly("CREATE", "DEACTIVATE");

        // solo l'ADMIN
        mockMvc.perform(get(path).header(USER, "tutor1")).andExpect(status().isForbidden());
        mockMvc.perform(post(path).header(USER, "operatore.cc").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Verifica\"}")).andExpect(status().isForbidden());
    }

    @Test
    void categorieMerceologiche_vociDelDatabaseAttuale_soloCallCenterEAdmin() throws Exception {
        String path = "/api/v1/catalogs/business-categories";
        mockMvc.perform(get(path).header(USER, "admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(53))
                // id fisso = base + numero della categoria in Access, per l'importazione (US-1309)
                .andExpect(jsonPath("$[?(@.code == 'RISTORANTE_TRATTORIA_BISTR')].id")
                        .value(TsidMapper.toExternal(BusinessCategory.LEGACY_ID_BASE + 11)))
                .andExpect(jsonPath("$[*].name", hasItems("Albergo", "Pulizie e facchinaggio",
                        "Lavori edili / Restauri / Prodotti per l'edilizia",
                        "Telecomunicazioni, informatica, cinema e TV")));
        String added = createdId(path, "Agenzia immobiliare");
        action(path, TsidMapper.toExternal(BusinessCategory.LEGACY_ID_BASE + 5), "deactivate").andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/reference/business-categories").header(USER, "operatore.cc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(53))
                .andExpect(jsonPath("$[*].name", hasItem("Agenzia immobiliare")))
                .andExpect(jsonPath("$[*].name", not(hasItem("Pensione"))));
        // anche il Tutor, per il filtro della sua lista delle aziende (US-511)
        mockMvc.perform(get("/api/v1/reference/business-categories").header(USER, "tutor1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(53));
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BUSINESS_CATEGORY,
                TsidMapper.toInternal(added))).extracting(e -> e.getAction()).containsExactly("CREATE");
    }

    @Test
    void ruoliDeiReferenti_vociDelDatabaseAttuale_soloCallCenterEAdmin() throws Exception {
        String path = "/api/v1/catalogs/contact-roles";
        mockMvc.perform(get(path).header(USER, "admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12))
                // id fisso = base + numero del ruolo in Access, per l'importazione (US-1309)
                .andExpect(jsonPath("$[?(@.code == 'RESPONSABILE_DEL_PERSONALE')].id")
                        .value(TsidMapper.toExternal(ContactRole.LEGACY_ID_BASE + 3)))
                .andExpect(jsonPath("$[?(@.code == 'LEGALE_RAPPRESENTANTE')].id")
                        .value(TsidMapper.toExternal(ContactRole.LEGACY_ID_BASE + 27)))
                .andExpect(jsonPath("$[*].name", hasItems("Titolare", "Referente", "Capo area",
                        "Legale rappresentante", "Amministratore delegato")))
                .andExpect(jsonPath("$[*].name", not(hasItem("pelle"))));
        String added = createdId(path, "Responsabile di cucina");
        action(path, TsidMapper.toExternal(ContactRole.LEGACY_ID_BASE + 26), "deactivate").andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/reference/contact-roles").header(USER, "operatore.cc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12))
                .andExpect(jsonPath("$[*].name", hasItem("Responsabile di cucina")))
                .andExpect(jsonPath("$[*].name", not(hasItem("Centralino"))));
        mockMvc.perform(get("/api/v1/reference/contact-roles").header(USER, "tutor1"))
                .andExpect(status().isForbidden());
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.CONTACT_ROLE,
                TsidMapper.toInternal(added))).extracting(e -> e.getAction()).containsExactly("CREATE");
    }

    @Test
    void progetto_nuovoEDisattivato_nonSiSceglieInUnaNuovaSegnalazioneMaLoStoricoResta() throws Exception {
        String name = "FSE+ Inclusione 2027";
        String id = JsonPath.read(create(PROJECTS, name)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("FSE_INCLUSIONE_2027"))
                .andExpect(jsonPath("$.active").value(true))
                .andReturn().getResponse().getContentAsString(), "$.id");
        // nome già usato da un progetto attivo, anche con maiuscole diverse
        create(PROJECTS, "fse+ inclusione 2027").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("name"));

        Project project = projects.findById(TsidMapper.toInternal(id)).orElseThrow();
        userProjects.saveAndFlush(new UserProject(actors.tutor1(), project));
        Place place = scenarios.place();
        Ticket ticket = scenarios.appointmentTicket(actors.tutor1(), project, scenarios.freeSlot(place, "Aiuto cuoco"),
                actors.operator());
        mockMvc.perform(get("/api/v1/me/projects").header(USER, "tutor1"))
                .andExpect(jsonPath("$[*].name", hasItem(name)));

        action(PROJECTS, id, "deactivate").andExpect(status().isOk()).andExpect(jsonPath("$.active").value(false));

        // non si sceglie più per una nuova segnalazione
        mockMvc.perform(get("/api/v1/me/projects").header(USER, "tutor1"))
                .andExpect(jsonPath("$[*].name", not(hasItem(name))));
        mockMvc.perform(get("/api/v1/reference/projects").header(USER, "operatore.cc"))
                .andExpect(jsonPath("$[*].name", not(hasItem(name))));
        // in carico a tutor1 nel progetto disattivato: lì non nasce più nessuna segnalazione (US-1414)
        Beneficiary beneficiary = scenarios.beneficiaryInCharge(actors.tutor1(), place,
                em.find(Project.class, TsidMapper.toInternal(id)));
        mockMvc.perform(post("/api/v1/tickets").header(USER, "tutor1").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"beneficiaryId": "%s", "projectId": "%s", "jobCategoryId": "%s", "internshipTypeId": "0RSRFD8XW8G36"}
                                """.formatted(TsidMapper.toExternal(beneficiary.getId()), id,
                                TsidMapper.toExternal(place.category().getId()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("projectId"));
        // la segnalazione già fatta resta consultabile, con il suo progetto
        mockMvc.perform(get("/api/v1/tickets/" + TsidMapper.toExternal(ticket.getId())).header(USER, "tutor1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.project.name").value(name));
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.PROJECT,
                project.getId())).extracting(e -> e.getAction()).containsExactly("CREATE", "DEACTIVATE");
        // gestiti solo dall'ADMIN
        mockMvc.perform(get(PROJECTS).header(USER, "operatore.cc")).andExpect(status().isForbidden());
    }
}
