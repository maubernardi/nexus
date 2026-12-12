package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.Year;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.JobCategoryRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.repository.ZoneRepository;
import it.nexus.support.TestFiscalCodes;
import it.nexus.support.WorkflowScenarios;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class BeneficiaryResourceIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;

    @Autowired MockMvc mockMvc;
    @Autowired AppUserRepository users;
    @Autowired ZoneRepository zones;
    @Autowired AuditEventRepository audit;
    @Autowired JdbcTemplate jdbc;
    @Autowired ProjectRepository projects;
    @Autowired UserProjectRepository userProjects;
    @Autowired JobCategoryRepository categories;
    @Autowired BeneficiaryRepository beneficiaries;
    @Autowired TutoringRepository tutorings;
    @Autowired TicketRepository tickets;
    @Autowired WorkflowScenarios scenarios;

    private String zoneId;
    private String inactiveZoneId;
    /** Progetto attivo di ogni Tutor, per la presa in carico del censimento (US-208). */
    private final Map<String, String> censusProjects = new HashMap<>();
    /** L'ente che lo ha in carico: con la presa in carico aperta non si toglie (US-1413). */
    private static final String COMUNE = TsidMapper.toExternal(893700000000000351L);

    @BeforeEach
    void setUp() {
        users.save(TestEntities.user("tutor1", Role.TUTOR, "00000000-0000-4000-8000-000000000001"));
        users.save(TestEntities.user("tutor2", Role.TUTOR, "00000000-0000-4000-8000-000000000002"));
        users.save(TestEntities.user("operatore.cc", Role.CALL_CENTER, "00000000-0000-4000-8000-000000000003"));
        zoneId = TsidMapper.toExternal(zones.save(TestEntities.zone("ZNORD")).getId());
        Zone inactive = TestEntities.zone("ZCHIUSA");
        inactive.setActive(false);
        inactiveZoneId = TsidMapper.toExternal(zones.saveAndFlush(inactive).getId());
        for (String tutor : List.of("tutor1", "tutor2")) {
            Project project = TestEntities.project("QCENS_" + tutor.toUpperCase(Locale.ROOT));
            project.setTutoringEnabled(true);
            projects.save(project);
            userProjects.save(new UserProject(users.findByUsername(tutor).orElseThrow(), project));
            censusProjects.put(tutor, TsidMapper.toExternal(project.getId()));
        }
    }

    /** Modulo valido, con un codice fiscale nuovo a ogni chiamata (US-207: un codice, un beneficiario). */
    private String body(String overrides) {
        return body(TestFiscalCodes.next(), overrides);
    }

    private String body(String fiscalCode, String overrides) {
        return """
                {"firstName": "Mario", "lastName": "Rossi", "fiscalCode": "%s", "birthYear": 1998, "gender": "M",
                 "nationality": "IT", "citizenship": "IT", "residenceZoneId": "%s",
                 "licenseTypes": ["B", "CQC"], "hasVehicle": true, "transportMode": "AUTO_PROPRIA",
                 "hasLaw68": false, "educationLevel": "DIPLOMA", "constraints": "  ",
                 "languages": [{"language": "it", "level": "MADRELINGUA"}, {"language": "en", "level": "B1"}],
                 "careAgencyId": "%s", "projectId": "@PROJECT@", "startDate": "%s" %s}
                """.formatted(fiscalCode, zoneId, COMUNE, LocalDate.now(TimeConfig.ZONE), overrides);
    }

    /** Censimento (US-208): la presa in carico nel progetto attivo di chi censisce. */
    private ResultActions register(String user, String json) throws Exception {
        return mockMvc.perform(post("/api/v1/beneficiaries").header(USER, user).contentType(MediaType.APPLICATION_JSON)
                .content(json.replace("@PROJECT@", censusProjects.getOrDefault(user, ""))));
    }

    @Test
    void registrazioneRiuscita_proprietarioETipiDiPatente() throws Exception {
        String response = register("tutor1", body(""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/v1/beneficiaries/")))
                .andExpect(jsonPath("$.id").isString())
                .andExpect(jsonPath("$.hasDrivingLicense").value(true))
                .andExpect(jsonPath("$.licenseTypes").value(containsInAnyOrder("B", "CQC")))
                .andExpect(jsonPath("$.constraints").doesNotExist())
                .andExpect(jsonPath("$.residenceZone.code").value("ZNORD"))
                .andExpect(jsonPath("$.languages", hasSize(2)))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(response, "$.id");

        mockMvc.perform(get("/api/v1/beneficiaries/" + id).header(USER, "tutor1")).andExpect(status().isOk());
    }

    @Test
    void cognomeMancante_400ConErroreSulCampo() throws Exception {
        register("tutor1", body("").replace("\"lastName\": \"Rossi\",", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("lastName"));
    }

    @Test
    void annoDiNascitaFuturo_400() throws Exception {
        register("tutor1", body("").replace("1998", String.valueOf(Year.now().getValue() + 1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("birthYear"));
    }

    @Test
    void nazionalitaNonIso_400() throws Exception {
        register("tutor1", body("").replace("\"nationality\": \"IT\"", "\"nationality\": \"Italia\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("nationality"));
    }

    @Test
    void linguaRipetuta_400() throws Exception {
        register("tutor1", body("").replace("\"language\": \"en\"", "\"language\": \"it\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("languages"));
    }

    @Test
    void zonaDisattivata_400() throws Exception {
        register("tutor1", body("").replace(zoneId, inactiveZoneId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("residenceZoneId"));
    }

    @Test
    void codiceFiscale_inMaiuscolo_obbligatorio_controllato_unico() throws Exception {
        String code = TestFiscalCodes.next();
        String id = JsonPath.read(register("tutor1", body(" " + code.toLowerCase() + " ", ""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fiscalCode").value(code))
                .andReturn().getResponse().getContentAsString(), "$.id");

        register("tutor1", body("").replaceFirst("\"fiscalCode\": \"[A-Z0-9]+\", ", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("fiscalCode"));
        // carattere di controllo sbagliato
        String wrong = code.substring(0, 15) + (code.charAt(15) == 'A' ? 'B' : 'A');
        register("tutor1", body(wrong, ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("fiscalCode"));
        // già registrato, anche da un altro Tutor: l'avviso non dice chi lo segue
        register("tutor2", body(code, "").replace("Mario", "Luigi"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("fiscalCode"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("Questo codice fiscale è già registrato per un"
                        + " altro beneficiario: lo trovi con «Trova con il codice fiscale» in «I miei beneficiari»"));
        // in modifica lo stesso beneficiario tiene il suo codice
        update("tutor1", id, body(code, "").replace("Mario", "Marco")).andExpect(status().isOk());
    }

    @Test
    void senzaCodiceFiscale_daCompletare_eLaModificaLoChiede() throws Exception {
        // registrato prima della regola (US-207): nessun codice
        Beneficiary old = beneficiaries.saveAndFlush(TestEntities.beneficiary(users.findByUsername("tutor1").orElseThrow(),
                zones.findById(TsidMapper.toInternal(zoneId)).orElseThrow()));
        inCharge("tutor1", TsidMapper.toExternal(old.getId()));
        registered("tutor1");

        mockMvc.perform(get("/api/v1/beneficiaries").header(USER, "tutor1"))
                .andExpect(jsonPath("$[?(@.id == '%s')].fiscalCodeMissing".formatted(TsidMapper.toExternal(old.getId())))
                        .value(hasItem(true)))
                .andExpect(jsonPath("$[?(@.firstName == 'Mario')].fiscalCodeMissing").value(hasItem(false)));
        mockMvc.perform(get("/api/v1/beneficiaries/" + TsidMapper.toExternal(old.getId())).header(USER, "tutor1"))
                .andExpect(jsonPath("$.fiscalCode").doesNotExist());
        update("tutor1", TsidMapper.toExternal(old.getId()),
                body("").replaceFirst("\"fiscalCode\": \"[A-Z0-9]+\", ", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("fiscalCode"));
        update("tutor1", TsidMapper.toExternal(old.getId()), body("")).andExpect(status().isOk());

        // nell'audit solo «cambiato», mai il valore
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY,
                old.getId()).getLast().getChanges()).containsEntry("fiscalCode", Map.of("redacted", true));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_event WHERE changes::text LIKE '%TSTBNF%'",
                Long.class)).isZero();
    }

    @Test
    void callCenterNonPuoRegistrare_403() throws Exception {
        register("operatore.cc", body("")).andExpect(status().isForbidden());
    }

    @Test
    void elencoSoloDeiPropriBeneficiari() throws Exception {
        register("tutor1", body("")).andExpect(status().isCreated());
        register("tutor2", body("").replace("Mario", "Luigi")).andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/beneficiaries").header(USER, "tutor1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName").value("Mario"))
                .andExpect(jsonPath("$[0].residenceZoneName").value("Zona ZNORD"));
    }

    @Test
    void dettaglioAltrui_404PerAltroTutor_200PerCallCenter() throws Exception {
        String id = JsonPath.read(register("tutor1", body("")).andReturn().getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/beneficiaries/" + id).header(USER, "tutor2")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/beneficiaries/" + id).header(USER, "operatore.cc")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/beneficiaries/non-un-id").header(USER, "operatore.cc")).andExpect(status().isNotFound());
    }

    @Test
    void zoneDiRiferimento_soloAttive() throws Exception {
        mockMvc.perform(get("/api/v1/reference/zones").header(USER, "tutor1"))
                .andExpect(status().isOk())
                // le zone iniziali (V11) più quella attiva del test; mai quella disattivata
                .andExpect(jsonPath("$[*].code").value(hasItems("ZNORD", "NOVOLI", "FIESOLE")))
                .andExpect(jsonPath("$[*].code").value(not(hasItem("ZCHIUSA"))));
    }

    @Test
    void registrazione_auditSenzaDatiPersonali() throws Exception {
        String id = JsonPath.read(register("tutor1", body("")).andReturn().getResponse().getContentAsString(), "$.id");

        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY,
                TsidMapper.toInternal(id)).getFirst())
                .satisfies(event -> {
                    assertThat(event.getAction()).isEqualTo("CREATE");
                    assertThat(event.getCreatedBy()).isEqualTo("tutor1");
                    assertThat(event.getChanges()).isEmpty();
                    assertThat(event.getReason()).isNull();
                });
        // nessuna traccia dei valori personali nel registro
        assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_event WHERE changes::text LIKE '%Rossi%'", Long.class))
                .isZero();
    }

    private ResultActions update(String user, String id, String json) throws Exception {
        return mockMvc.perform(put("/api/v1/beneficiaries/" + id).header(USER, user).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    /** Codice fiscale dell'ultimo beneficiario registrato con {@link #registered}: le modifiche lo ripetono. */
    private String cf;

    private String registered(String user) throws Exception {
        cf = TestFiscalCodes.next();
        // il censimento lo prende già in carico (US-208): ne modifica la scheda
        return JsonPath.read(register(user, body(cf, "")).andReturn().getResponse().getContentAsString(), "$.id");
    }

    private int projectSeq;

    /** Il beneficiario in carico a chi l'ha registrato, in un suo progetto: così ne modifica la scheda (US-1414). */
    private void inCharge(String user, String beneficiaryId) {
        AppUser tutor = users.findByUsername(user).orElseThrow();
        Project project = projects.save(TestEntities.project("QREG" + ++projectSeq));
        userProjects.save(new UserProject(tutor, project));
        tutorings.save(new Tutoring(beneficiaries.findById(TsidMapper.toInternal(beneficiaryId)).orElseThrow(), project,
                tutor, LocalDate.now(TimeConfig.ZONE)));
    }

    @Test
    void modificaDelProprietario_campiELingueAggiornati() throws Exception {
        String id = registered("tutor1");
        String changed = body(cf, "").replace("Mario", "Luigi")
                .replace("[\"B\", \"CQC\"]", "[], \"hasDrivingLicense\": false")
                .replace("{\"language\": \"en\", \"level\": \"B1\"}", "{\"language\": \"fr\", \"level\": \"A2\"}")
                .replace("\"MADRELINGUA\"", "\"C2\"");

        update("tutor1", id, changed)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Luigi"))
                .andExpect(jsonPath("$.hasDrivingLicense").value(false))
                .andExpect(jsonPath("$.languages[*].language").value(containsInAnyOrder("it", "fr")))
                .andExpect(jsonPath("$.languages[?(@.language == 'it')].level").value(hasItem("C2")))
                .andExpect(jsonPath("$.editable").value(true));
    }

    @Test
    void modifica_auditConISoliNomiDeiCampi() throws Exception {
        String id = registered("tutor1");
        update("tutor1", id, body(cf, "").replace("Mario", "Luigi").replace("\"hasLaw68\": false", "\"hasLaw68\": true"))
                .andExpect(status().isOk());
        // nessuna modifica: nessun nuovo evento
        update("tutor1", id, body(cf, "").replace("Mario", "Luigi").replace("\"hasLaw68\": false", "\"hasLaw68\": true"))
                .andExpect(status().isOk());

        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY,
                TsidMapper.toInternal(id)))
                .extracting(e -> e.getAction())
                .containsExactly("CREATE", "TUTORING_STARTED", "UPDATE");
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY,
                TsidMapper.toInternal(id)).get(2).getChanges())
                .containsOnlyKeys("firstName", "hasLaw68")
                .containsEntry("firstName", Map.of("redacted", true));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_event WHERE changes::text LIKE '%Luigi%'", Long.class))
                .isZero();
    }

    @Test
    void modifica_soloIlProprietario() throws Exception {
        String id = registered("tutor1");
        update("tutor2", id, body(cf, "")).andExpect(status().isNotFound());
        shareProject("tutor1", "tutor2", id);

        update("tutor2", id, body(cf, "")).andExpect(status().isForbidden());
        update("operatore.cc", id, body(cf, "")).andExpect(status().isForbidden());
    }

    @Test
    void modifica_zonaGiaAssegnataAncheSeDisattivata() throws Exception {
        String id = registered("tutor1");
        zones.findById(TsidMapper.toInternal(zoneId)).orElseThrow().setActive(false);

        update("tutor1", id, body(cf, "").replace("Mario", "Luigi")).andExpect(status().isOk());
        update("tutor1", id, body(cf, "").replace(zoneId, inactiveZoneId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("residenceZoneId"));
    }

    @Test
    void visibilita_tutorDelProgettoVedeIDatiCompletiInSolaLettura() throws Exception {
        String id = registered("tutor1");
        // un Tutor di un altro progetto non lo vede
        Project other = projects.save(TestEntities.project("QALTRO"));
        userProjects.save(new UserProject(users.findByUsername("tutor2").orElseThrow(), other));
        mockMvc.perform(get("/api/v1/beneficiaries/" + id).header(USER, "tutor2")).andExpect(status().isNotFound());

        shareProject("tutor1", "tutor2", id);
        mockMvc.perform(get("/api/v1/beneficiaries/" + id).header(USER, "tutor2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Mario"))
                .andExpect(jsonPath("$.lastName").value("Rossi"))
                .andExpect(jsonPath("$.editable").value(false));
        mockMvc.perform(get("/api/v1/beneficiaries/" + id).header(USER, "tutor1"))
                .andExpect(jsonPath("$.editable").value(true))
                .andExpect(jsonPath("$.ownerTutorName").isString());
        // "I miei beneficiari" resta solo del proprietario
        mockMvc.perform(get("/api/v1/beneficiaries").header(USER, "tutor2")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void censimento_apreLaPresaInCarico_auditCreateETutoringStarted() throws Exception {
        String id = JsonPath.read(register("tutor1", body("")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.editable").value(true))
                // la conferma del censimento dice in quale progetto è in carico
                .andExpect(jsonPath("$.tutoring.open.mine").value(true))
                .andExpect(jsonPath("$.tutoring.open.projectName").value("Progetto QCENS_TUTOR1"))
                .andReturn().getResponse().getContentAsString(), "$.id");

        Tutoring tutoring = tutorings.findByBeneficiaryIdAndClosedAtIsNull(TsidMapper.toInternal(id)).orElseThrow();
        assertThat(tutoring.getTutor().getUsername()).isEqualTo("tutor1");
        assertThat(TsidMapper.toExternal(tutoring.getProject().getId())).isEqualTo(censusProjects.get("tutor1"));
        assertThat(tutoring.getStartedAt()).isEqualTo(LocalDate.now(TimeConfig.ZONE));
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY,
                TsidMapper.toInternal(id))).extracting(e -> e.getAction()).containsExactly("CREATE", "TUTORING_STARTED");
    }

    @Test
    void censimento_progettoDataEdEnteObbligatori_nienteSalvato() throws Exception {
        String code = TestFiscalCodes.next();
        String today = LocalDate.now(TimeConfig.ZONE).toString();
        register("tutor1", body(code, "").replace("\"projectId\": \"@PROJECT@\", ", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("projectId"));
        // il progetto di un altro Tutor
        register("tutor1", body(code, "").replace("@PROJECT@", censusProjects.get("tutor2")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("projectId"));
        register("tutor1", body(code, "").replace(today, LocalDate.now(TimeConfig.ZONE).plusDays(1).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("startDate"));
        register("tutor1", body(code, "").replace("\"careAgencyId\": \"" + COMUNE + "\", ", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("careAgencyId"));
        assertThat(beneficiaries.existsByFiscalCode(code)).isFalse();
    }

    /** Zona, patente, mezzo proprio e L. 68/99 facoltativi (PO, 11/12): l'API li omette. */
    @Test
    void censimento_datiDelCallCenterFacoltativi() throws Exception {
        String minimal = """
                {"firstName": "Anna", "lastName": "Verdi", "fiscalCode": "%s", "birthYear": 1990, "gender": "F",
                 "careAgencyId": "%s", "projectId": "@PROJECT@", "startDate": "%s"}
                """.formatted(TestFiscalCodes.next(), COMUNE, LocalDate.now(TimeConfig.ZONE));
        String id = JsonPath.read(register("tutor1", minimal).andExpect(status().isCreated())
                .andExpect(jsonPath("$.residenceZone").doesNotExist())
                .andExpect(jsonPath("$.hasDrivingLicense").doesNotExist())
                .andExpect(jsonPath("$.hasVehicle").doesNotExist())
                .andExpect(jsonPath("$.hasLaw68").doesNotExist())
                .andReturn().getResponse().getContentAsString(), "$.id");
        mockMvc.perform(get("/api/v1/beneficiaries").header(USER, "tutor1"))
                .andExpect(jsonPath("$[0].residenceZoneName").doesNotExist());

        // «nessuna patente» si distingue da «non indicata»; «sì» senza tipi no
        String noLicense = minimal.replace("\"gender\": \"F\",", "\"gender\": \"F\", \"hasDrivingLicense\": false,");
        update("tutor1", id, noLicense).andExpect(status().isOk())
                .andExpect(jsonPath("$.hasDrivingLicense").value(false));
        update("tutor1", id, noLicense.replace("\"hasDrivingLicense\": false", "\"hasDrivingLicense\": true"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("licenseTypes"));
    }

    @Test
    void nascitaEResidenza_annoDallaData_codiceCoerente_residenzaUnaVoce() throws Exception {
        // i codici di prova sono di nati il 01/01/1980
        String code = TestFiscalCodes.next();
        String firenze = TsidMapper.toExternal(scenarios.municipality("Firenze", "FI").getId());
        String person = (", \"birthDate\": \"1980-01-01\", \"birthPlace\": \" Firenze \", "
                + "\"residenceMunicipalityId\": \"%s\", \"residenceStreet\": \"Via Dante\", "
                + "\"residenceStreetNumber\": \"2\"").formatted(firenze);
        String id = JsonPath.read(register("tutor1", body(code, person)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.birthYear").value(1980))
                .andExpect(jsonPath("$.birthDate").value("1980-01-01"))
                .andExpect(jsonPath("$.birthPlace").value("Firenze"))
                .andExpect(jsonPath("$.residenceMunicipality.name").value("Firenze"))
                .andExpect(jsonPath("$.residenceStreet").value("Via Dante"))
                .andExpect(jsonPath("$.residenceStreetNumber").value("2"))
                .andReturn().getResponse().getContentAsString(), "$.id");

        update("tutor1", id, body(code, person.replace("1980-01-01", "1980-01-02")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("fiscalCode"))
                .andExpect(jsonPath("$.fieldErrors[0].message")
                        .value("Il codice fiscale non corrisponde alla data di nascita"));
        update("tutor1", id, body(code, person.replace("1980-01-01",
                        LocalDate.now(TimeConfig.ZONE).plusDays(1).toString())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("birthDate"));
        update("tutor1", id, body(code, person.replace(firenze, "0ABCDEFGHJKMN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("residenceMunicipalityId"));

        // solo il numero civico cambia: la residenza risulta cambiata, senza valori
        update("tutor1", id, body(code, person.replace("\"2\"", "\"2/A\""))).andExpect(status().isOk());
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BENEFICIARY,
                TsidMapper.toInternal(id)).getLast().getChanges())
                .containsOnlyKeys("residence")
                .containsEntry("residence", Map.of("redacted", true));
    }

    /** Segnalazione del beneficiario nel progetto QSHARE, a cui sono assegnati il proprietario e il collega. */
    private void shareProject(String owner, String colleague, String beneficiaryId) {
        AppUser ownerUser = users.findByUsername(owner).orElseThrow();
        Project project = projects.save(TestEntities.project("QSHARE"));
        userProjects.save(new UserProject(ownerUser, project));
        userProjects.save(new UserProject(users.findByUsername(colleague).orElseThrow(), project));
        JobCategory category = categories.save(TestEntities.jobCategory("QCAT"));
        Beneficiary beneficiary = beneficiaries.findById(TsidMapper.toInternal(beneficiaryId)).orElseThrow();
        tickets.saveAndFlush(TestEntities.ticket(ownerUser, project, beneficiary, category));
    }
}
