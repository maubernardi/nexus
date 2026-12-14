package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

import it.nexus.TestcontainersConfiguration;
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.AuditEvent;
import it.nexus.domain.Company;
import it.nexus.domain.CompanyPlaceholders;
import it.nexus.domain.RegistrySociety;
import it.nexus.domain.TestEntities;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.Role;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.CompanyRepository;

/** La proposta del Registro Imprese nella scheda e nell'elenco delle aziende (US-516). */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class CompanyRegistryIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;
    private static final String API = "/api/v1/companies";
    private static final String VAT = "87100000001";

    @Autowired MockMvc mockMvc;
    @Autowired AppUserRepository users;
    @Autowired AuditEventRepository audit;
    @Autowired CompanyRepository companies;

    @BeforeEach
    void setUp() {
        users.save(TestEntities.user("tutor1", Role.TUTOR, "00000000-0000-4000-8000-000000000001"));
        users.save(TestEntities.user("operatore.cc", Role.CALL_CENTER, "00000000-0000-4000-8000-000000000003"));
    }

    /** Azienda senza partita IVA con la proposta della società {@code vat}. */
    private Company proposed(String name, String vat, boolean cancelled) {
        Company company = new Company(name, CompanyPlaceholders.VAT_CODE);
        company.proposeRegistry(new RegistrySociety(vat, "REGISTROPROVA BAR SPORT 2 S.N.C.", "SESTO FIORENTINO",
                cancelled));
        return companies.saveAndFlush(company);
    }

    private ResultActions choose(String user, Company company, String choice, long version) throws Exception {
        return mockMvc.perform(post(API + "/" + TsidMapper.toExternal(company.getId()) + "/registry/" + choice)
                .header(USER, user).contentType(MediaType.APPLICATION_JSON).content("{\"version\": " + version + "}"));
    }

    private List<AuditEvent> events(Company company) {
        return audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.COMPANY, company.getId());
    }

    @Test
    void schedaConLaProposta() throws Exception {
        Company bar = proposed("Registroprova Bar Sport", VAT, true);
        mockMvc.perform(get(API + "/" + TsidMapper.toExternal(bar.getId())).header(USER, "operatore.cc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registry.vatCode").value(VAT))
                .andExpect(jsonPath("$.registry.name").value("REGISTROPROVA BAR SPORT 2 S.N.C."))
                .andExpect(jsonPath("$.registry.town").value("SESTO FIORENTINO"))
                .andExpect(jsonPath("$.registry.cancelled").value(true))
                .andExpect(jsonPath("$.registry.outcome").value("PROPOSED"));
    }

    @Test
    void schedaSenzaDatiDelRegistro() throws Exception {
        Company plain = companies.saveAndFlush(new Company("Registroprova Senza", "87100000002"));
        mockMvc.perform(get(API + "/" + TsidMapper.toExternal(plain.getId())).header(USER, "operatore.cc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registry").doesNotExist());
    }

    @Test
    void usaQuestaPartitaIva() throws Exception {
        Company bar = proposed("Registroprova Bar Sport", VAT, false);
        // la stessa transazione del test: l'entità cambia versione con la richiesta
        long version = bar.getVersion();
        choose("operatore.cc", bar, "accept", version)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vatCode").value(VAT))
                .andExpect(jsonPath("$.name").value("Registroprova Bar Sport"))
                .andExpect(jsonPath("$.missingData").isEmpty())
                .andExpect(jsonPath("$.registry.outcome").value("APPLIED"))
                .andExpect(jsonPath("$.version").value(version + 1));
        AuditEvent event = events(bar).getLast();
        assertThat(event.getAction()).isEqualTo("REGISTRY_ACCEPT");
        assertThat(event.getCreatedBy()).isEqualTo("operatore.cc");
        assertThat(event.getChanges()).containsKey("vatCode").containsKey("registryVatCode");
    }

    @Test
    void nonELei() throws Exception {
        Company bar = proposed("Registroprova Bar Sport", VAT, false);
        choose("operatore.cc", bar, "reject", bar.getVersion())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vatCode").value(CompanyPlaceholders.VAT_CODE))
                .andExpect(jsonPath("$.missingData", contains("VAT_CODE")))
                .andExpect(jsonPath("$.registry.outcome").value("REJECTED"));
        assertThat(events(bar).getLast().getAction()).isEqualTo("REGISTRY_REJECT");
        mockMvc.perform(get(API).param("search", "Registroprova").param("toEvaluate", "true")
                        .header(USER, "operatore.cc"))
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void propostaGiaValutataDaUnCollega_409() throws Exception {
        Company bar = proposed("Registroprova Bar Sport", VAT, false);
        long version = bar.getVersion();
        choose("operatore.cc", bar, "reject", version).andExpect(status().isOk());
        // la scheda aperta da prima ha la versione vecchia
        choose("operatore.cc", bar, "accept", version)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("ricarica la pagina")));
        // con la versione nuova la proposta non c'è più
        choose("operatore.cc", bar, "accept", version + 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("non è più da valutare")));
    }

    @Test
    void partitaIvaDiUnAltraAzienda_409() throws Exception {
        Company bar = proposed("Registroprova Bar Sport", VAT, false);
        companies.saveAndFlush(new Company("Registroprova Altra", VAT));
        choose("operatore.cc", bar, "accept", bar.getVersion())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("Un'altra azienda ha già la partita IVA")));
        assertThat(companies.findById(bar.getId()).orElseThrow().getVatCode()).isEqualTo(CompanyPlaceholders.VAT_CODE);
    }

    @Test
    void ilTutorNonSceglie_403() throws Exception {
        Company bar = proposed("Registroprova Bar Sport", VAT, false);
        choose("tutor1", bar, "accept", bar.getVersion()).andExpect(status().isForbidden());
        choose("tutor1", bar, "reject", bar.getVersion()).andExpect(status().isForbidden());
    }

    @Test
    void filtroDaValutare() throws Exception {
        Company bar = proposed("Registroprova Bar Sport", VAT, false);
        Company applied = new Company("Registroprova Trascritta", "87100000003");
        applied.applyRegistry(new RegistrySociety("87100000003", "REGISTROPROVA TRASCRITTA SRL", "FIRENZE", true));
        companies.saveAndFlush(applied);
        companies.saveAndFlush(new Company("Registroprova Da completare", CompanyPlaceholders.VAT_CODE));

        mockMvc.perform(get(API).param("search", "Registroprova").param("toEvaluate", "true")
                        .header(USER, "operatore.cc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.companies[0].id").value(TsidMapper.toExternal(bar.getId())));
        mockMvc.perform(get(API).param("search", "Registroprova").header(USER, "operatore.cc"))
                .andExpect(jsonPath("$.total").value(3));
    }
}
