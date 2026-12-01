package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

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
import it.nexus.domain.BoardPost;
import it.nexus.domain.Company;
import it.nexus.domain.JobCategory;
import it.nexus.domain.JobSlot;
import it.nexus.domain.Project;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Ticket;
import it.nexus.domain.TicketCompanyBlacklist;
import it.nexus.domain.Zone;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.BoardPostStatus;
import it.nexus.domain.enumeration.JobSlotStatus;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.BoardPostRepository;
import it.nexus.repository.CompanyAuditEventRepository;
import it.nexus.repository.CompanyRepository;
import it.nexus.repository.InternshipTypeRepository;
import it.nexus.repository.JobCategoryRepository;
import it.nexus.repository.JobSlotRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.TicketCompanyBlacklistRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TicketStatusHistoryRepository;
import it.nexus.repository.ZoneRepository;
import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class TicketMatchingIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;

    @Autowired MockMvc mockMvc;
    @Autowired EntityManager em;
    @Autowired AppUserRepository users;
    @Autowired InternshipTypeRepository internshipTypes;
    @Autowired ProjectRepository projects;
    @Autowired ZoneRepository zones;
    @Autowired JobCategoryRepository categories;
    @Autowired BeneficiaryRepository beneficiaries;
    @Autowired CompanyRepository companies;
    @Autowired JobSlotRepository jobSlots;
    @Autowired TicketRepository tickets;
    @Autowired TicketCompanyBlacklistRepository blacklist;
    @Autowired TicketStatusHistoryRepository history;
    @Autowired AuditEventRepository audit;
    @Autowired CompanyAuditEventRepository companyAudit;
    @Autowired BoardPostRepository boardPosts;

    private AppUser tutor;
    private AppUser operator;
    private AppUser colleague;
    private Project project;
    private Zone near;
    private Zone far;
    private JobCategory wanted;
    private JobCategory other;
    private Ticket ticket;
    private JobSlot match;
    private JobSlot blocked;

    @BeforeEach
    void setUp() {
        tutor = users.save(TestEntities.user("tutor1", Role.TUTOR, "00000000-0000-4000-8000-000000000001"));
        operator = users.save(TestEntities.user("operatore.cc", Role.CALL_CENTER, "00000000-0000-4000-8000-000000000003"));
        users.save(TestEntities.user("admin", Role.ADMIN, "00000000-0000-4000-8000-000000000004"));
        // un secondo operatore con l'utente finto: l'ADMIN non lavora la coda (US-118)
        AppUser second = TestEntities.user("tutor.operatore", Set.of(Role.TUTOR, Role.CALL_CENTER));
        second.setExternalId("00000000-0000-4000-8000-000000000005");
        users.save(second);
        colleague = users.save(TestEntities.user("collega.cc", Role.CALL_CENTER));
        project = projects.save(TestEntities.project("PMATCH"));
        near = zones.save(TestEntities.zone("ZVICINA"));
        far = zones.save(TestEntities.zone("ZLONTANA"));
        wanted = categories.save(TestEntities.jobCategory("CRICHIESTA"));
        other = categories.save(TestEntities.jobCategory("CALTRA"));

        ticket = workingTicket(operator);

        Company alfa = named("Alfa Logistica", "99900000101");
        // nave scuola (US-515): il 🚢 accanto al nome nell'abbinamento e nella proposta
        alfa.setTrainingShip(true);
        alfa = companies.save(alfa);
        Company beta = companies.save(named("Beta Servizi", "99900000102"));
        Company chiusa = named("Chiusa S.r.l.", "99900000103");
        chiusa.setActive(false);
        chiusa = companies.save(chiusa);
        Company esclusa = companies.save(named("Esclusa S.p.A.", "99900000104"));

        match = slot(alfa, wanted, near, "Magazziniere");
        slot(beta, wanted, far, "Magazziniere notturno");
        slot(beta, other, near, "Cuoco");
        blocked = slot(alfa, wanted, near, "Carrellista");
        blocked.blockFor(workingTicket(operator));
        jobSlots.save(blocked);
        JobSlot withdrawn = slot(alfa, wanted, near, "Ritirata");
        withdrawn.setActive(false);
        jobSlots.save(withdrawn);
        slot(chiusa, wanted, near, "In azienda chiusa");
        slot(esclusa, wanted, near, "In azienda esclusa");
        em.flush();
        blacklist.save(new TicketCompanyBlacklist(ticket, esclusa, "Esito negativo precedente"));
        em.flush();
    }

    private static Company named(String name, String vat) {
        Company c = TestEntities.company(vat);
        c.setName(name);
        return c;
    }

    private JobSlot slot(Company company, JobCategory category, Zone zone, String title) {
        JobSlot s = TestEntities.jobSlot(company, category, zone);
        s.setTitle(title);
        return jobSlots.save(s);
    }

    private Ticket workingTicket(AppUser assignee) {
        Ticket t = TestEntities.ticket(tutor, project, beneficiaries.save(TestEntities.beneficiary(tutor, near)), wanted);
        t.setInternshipType(internshipTypes.findById(TestEntities.EXTRACURRICULAR_ID).orElseThrow());
        t.setStatus(TicketStatus.IN_LAVORAZIONE);
        t.setAssignedCcOperator(assignee);
        return tickets.saveAndFlush(t);
    }

    private String id(Object entity) {
        return TsidMapper.toExternal(entity instanceof Ticket t ? t.getId() : ((JobSlot) entity).getId());
    }

    private ResultActions doMatch(String user, Ticket t, JobSlot s, long slotVersion) throws Exception {
        return mockMvc.perform(post("/api/v1/tickets/" + id(t) + "/match").header(USER, user)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"jobSlotId\": \"%s\", \"ticketVersion\": %d, \"jobSlotVersion\": %d}"
                        .formatted(id(s), t.getVersion(), slotVersion)));
    }

    @Test
    void compatibili_perZonaETipologia_soloLibereAttiveNonEscluse() throws Exception {
        String url = "/api/v1/tickets/" + id(ticket) + "/compatible-job-slots";
        mockMvc.perform(get(url).param("zoneId", TsidMapper.toExternal(near.getId()))
                        .param("jobCategoryId", TsidMapper.toExternal(wanted.getId())).header(USER, "operatore.cc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title", contains("Magazziniere")))
                .andExpect(jsonPath("$[0].companyName").value("Alfa Logistica"))
                .andExpect(jsonPath("$[0].companyTrainingShip").value(true));
        // allargando a tutte le zone e tipologie: per azienda, poi per titolo
        mockMvc.perform(get(url).header(USER, "operatore.cc"))
                .andExpect(jsonPath("$[*].title", contains("Magazziniere", "Cuoco", "Magazziniere notturno")))
                .andExpect(jsonPath("$[*].companyTrainingShip", contains(true, false, false)));
    }

    @Test
    void dettaglioPerLaLavorazione() throws Exception {
        mockMvc.perform(get("/api/v1/tickets/" + id(ticket) + "").header(USER, "operatore.cc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_LAVORAZIONE"))
                .andExpect(jsonPath("$.assignedToMe").value(true))
                .andExpect(jsonPath("$.beneficiary.residenceZoneName").value("Zona ZVICINA"))
                .andExpect(jsonPath("$.beneficiaryZone.code").value("ZVICINA"))
                .andExpect(jsonPath("$.requestedJobCategory.code").value("CRICHIESTA"))
                .andExpect(jsonPath("$.proposal").doesNotExist());
    }

    @Test
    void abbinamento_propostaAllAziendaMansioneBloccataTuttoTracciato() throws Exception {
        doMatch("operatore.cc", ticket, match, match.getVersion())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROPOSTA_AZIENDA"))
                .andExpect(jsonPath("$.proposal.id").value(id(match)))
                .andExpect(jsonPath("$.proposal.companyName").value("Alfa Logistica"))
                .andExpect(jsonPath("$.proposal.companyTrainingShip").value(true));
        em.flush();
        em.clear();

        JobSlot reloaded = jobSlots.findById(match.getId()).orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(JobSlotStatus.BLOCCATA);
        assertThat(reloaded.getBlockedByTicket().getId()).isEqualTo(ticket.getId());
        assertThat(history.findByTicketIdOrderByCreatedAtAsc(ticket.getId())).extracting(r -> r.getToStatus())
                .containsExactly(TicketStatus.PROPOSTA_AZIENDA);
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.TICKET, ticket.getId()))
                .singleElement()
                .satisfies(e -> {
                    assertThat(e.getAction()).isEqualTo("MATCH");
                    assertThat(e.getChanges())
                            .containsEntry("status", Map.of("before", "IN_LAVORAZIONE", "after", "PROPOSTA_AZIENDA"))
                            .containsKeys("jobSlotId", "companyId");
                });
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.JOB_SLOT, match.getId()))
                .extracting(e -> e.getAction()).containsExactly("BLOCK");
        assertThat(companyAudit.findByCompanyIdOrderByCreatedAtAsc(match.getCompany().getId()))
                .extracting(e -> e.getEventType()).containsExactly("PROPOSTA_INVIATA");
    }

    @Test
    void abbinamento_archiviaLAnnuncioDellaMansione() throws Exception {
        BoardPost post = TestEntities.boardPost(match);
        post.setStatus(BoardPostStatus.PUBLISHED);
        post.setPublishedAt(Instant.now());
        post = boardPosts.saveAndFlush(post);

        doMatch("operatore.cc", ticket, match, match.getVersion()).andExpect(status().isOk());
        em.flush();
        em.clear();

        assertThat(boardPosts.findById(post.getId()).orElseThrow().getStatus())
                .isEqualTo(BoardPostStatus.ARCHIVED);
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.BOARD_POST, post.getId()))
                .singleElement()
                .satisfies(e -> {
                    assertThat(e.getAction()).isEqualTo("ARCHIVE");
                    assertThat(e.getReason()).isEqualTo("Mansione abbinata alla segnalazione n. " + ticket.getNumber());
                });
    }

    @Test
    void mansioneAppenaBloccataOVersioneSuperata_409() throws Exception {
        // già assegnata a un'altra segnalazione dello stesso tipo (US-605)
        doMatch("operatore.cc", ticket, blocked, blocked.getVersion())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString(
                        "è già assegnata alla segnalazione n. ")));
        doMatch("operatore.cc", ticket, match, match.getVersion() + 1).andExpect(status().isConflict());
        em.flush();
        em.clear();
        assertThat(tickets.findById(ticket.getId()).orElseThrow().getStatus()).isEqualTo(TicketStatus.IN_LAVORAZIONE);
    }

    @Test
    void segnalazioneDiUnCollega_abbinabile_lAssegnazioneResta() throws Exception {
        Ticket ofColleague = workingTicket(colleague);
        doMatch("operatore.cc", ofColleague, match, match.getVersion())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedOperatorName").value("Nome Cognome"))
                .andExpect(jsonPath("$.assignedToMe").value(false));
        em.flush();
        em.clear();
        assertThat(tickets.findById(ofColleague.getId()).orElseThrow().getAssignedCcOperator().getId())
                .isEqualTo(colleague.getId());
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.TICKET, ofColleague.getId()))
                .singleElement().satisfies(e -> assertThat(e.getCreatedBy()).isEqualTo("operatore.cc"));
    }

    @Test
    void nonPresaInCarico_409() throws Exception {
        Ticket unassigned = workingTicket(null);
        doMatch("tutor.operatore", unassigned, match, match.getVersion())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Prendi in carico")));
    }

    @Test
    void prendilaInCaricoTu_spostaLAssegnazioneConAudit() throws Exception {
        Ticket ofColleague = workingTicket(colleague);
        mockMvc.perform(post("/api/v1/tickets/" + id(ofColleague) + "/take-over").header(USER, "operatore.cc")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"version\": " + ofColleague.getVersion() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedToMe").value(true));
        em.flush();
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.TICKET, ofColleague.getId()))
                .singleElement()
                .satisfies(e -> {
                    assertThat(e.getAction()).isEqualTo("TAKE_OVER");
                    assertThat(e.getChanges()).containsEntry("assignedCcOperatorId", Map.of(
                            "before", TsidMapper.toExternal(colleague.getId()),
                            "after", TsidMapper.toExternal(operator.getId())));
                });
        // versione superata: 409
        mockMvc.perform(post("/api/v1/tickets/" + id(ofColleague) + "/take-over").header(USER, "tutor.operatore")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"version\": 0}"))
                .andExpect(status().isConflict());
        // l'ADMIN non subentra: non lavora la coda (US-118)
        mockMvc.perform(post("/api/v1/tickets/" + id(ofColleague) + "/take-over").header(USER, "admin")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"version\": 0}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void ruoloDellAutore_nellaCronologiaENelloStorico() throws Exception {
        // Tutor e Operatore: abbinare ed escludere sono azioni del Call Center, quindi agisce come Operatore (US-119)
        Ticket mine = workingTicket(users.findByUsername("tutor.operatore").orElseThrow());
        doMatch("tutor.operatore", mine, match, match.getVersion()).andExpect(status().isOk());
        em.flush();
        assertThat(audit.findByEntityTypeAndEntityIdOrderByCreatedAtAscIdAsc(AuditEntityType.TICKET, mine.getId()))
                .singleElement().satisfies(e -> {
                    assertThat(e.getAction()).isEqualTo("MATCH");
                    assertThat(e.getActorRoles()).containsExactly(Role.CALL_CENTER);
                });
        mockMvc.perform(get("/api/v1/tickets/" + id(mine) + "/history").header(USER, "tutor.operatore"))
                .andExpect(jsonPath("$[?(@.action == 'MATCH')].authorRoles[*]").value(contains("CALL_CENTER")));
        mockMvc.perform(get("/api/v1/companies/" + TsidMapper.toExternal(match.getCompany().getId()) + "/history")
                        .header(USER, "operatore.cc"))
                .andExpect(jsonPath("$.events[?(@.type == 'PROPOSTA_INVIATA')].authorRoles[*]")
                        .value(contains("CALL_CENTER")));

        // l'esclusione dei dati di prova è nata senza utente: senza ruolo; chi la toglie ha il suo
        Company esclusa = companies.findAll().stream().filter(c -> "Esclusa S.p.A.".equals(c.getName()))
                .findFirst().orElseThrow();
        removeExclusion("tutor.operatore", ticket, esclusa, "Ha ripreso ad assumere").andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/companies/" + TsidMapper.toExternal(esclusa.getId()) + "/history")
                        .header(USER, "operatore.cc"))
                .andExpect(jsonPath("$.events[*].type", contains("ESCLUSIONE_TOLTA", "ESCLUSIONE")))
                .andExpect(jsonPath("$.events[0].authorRoles", contains("CALL_CENTER")))
                .andExpect(jsonPath("$.events[1].authorRoles").doesNotExist());
        // esclusa di nuovo: ruolo anche sull'esclusione
        exclude("tutor.operatore", ticket, esclusa, "Di nuovo senza posti").andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/companies/" + TsidMapper.toExternal(esclusa.getId()) + "/history")
                        .header(USER, "operatore.cc"))
                .andExpect(jsonPath("$.events[0].type").value("ESCLUSIONE"))
                .andExpect(jsonPath("$.events[0].authorRoles", contains("CALL_CENTER")));
    }

    private ResultActions exclude(String user, Ticket t, Company c, String reason) throws Exception {
        return mockMvc.perform(post("/api/v1/tickets/" + id(t) + "/exclusions").header(USER, user)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"companyId\": \"%s\", \"reason\": \"%s\"}".formatted(TsidMapper.toExternal(c.getId()),
                        reason)));
    }

    @Test
    void esclusione_aziendaNonPiuTraLeCompatibili_conMotivoInCronologia() throws Exception {
        Company alfa = match.getCompany();
        exclude("operatore.cc", ticket, alfa, " ").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("reason"));

        exclude("operatore.cc", ticket, alfa, "Non assume nel periodo estivo")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].companyName", hasItems("Esclusa S.p.A.", "Alfa Logistica")))
                .andExpect(jsonPath("$[1].reason").value("Non assume nel periodo estivo"))
                .andExpect(jsonPath("$[1].authorName").isString());

        mockMvc.perform(get("/api/v1/tickets/" + id(ticket) + "/compatible-job-slots").header(USER, "operatore.cc"))
                .andExpect(jsonPath("$[*].companyName", not(hasItem("Alfa Logistica"))));
        mockMvc.perform(get("/api/v1/tickets/" + id(ticket) + "/history").header(USER, "operatore.cc"))
                .andExpect(jsonPath("$[-1].action").value("COMPANY_EXCLUDE"))
                .andExpect(jsonPath("$[-1].detail").value("Alfa Logistica esclusa per questa segnalazione"))
                .andExpect(jsonPath("$[-1].note").value("Non assume nel periodo estivo"));
        mockMvc.perform(get("/api/v1/companies/" + TsidMapper.toExternal(alfa.getId()) + "/history")
                        .header(USER, "operatore.cc"))
                .andExpect(jsonPath("$.events[0].type").value("ESCLUSIONE"));
        // una seconda volta no
        exclude("operatore.cc", ticket, alfa, "Ancora").andExpect(status().isConflict());
    }

    @Test
    void esclusione_soloCallCenterESuSegnalazioneInLavorazione() throws Exception {
        exclude("tutor1", ticket, match.getCompany(), "Motivo").andExpect(status().isForbidden());
        Ticket notTaken = TestEntities.ticket(tutor, project, beneficiaries.save(TestEntities.beneficiary(tutor, near)),
                wanted);
        exclude("operatore.cc", tickets.saveAndFlush(notTaken), match.getCompany(), "Motivo")
                .andExpect(status().isConflict());
    }

    // US-606: togliere l'esclusione

    private ResultActions removeExclusion(String user, Ticket t, String companyId, String reason) throws Exception {
        return mockMvc.perform(post("/api/v1/tickets/" + id(t) + "/exclusions/" + companyId + "/removal")
                .header(USER, user).contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\": \"%s\"}".formatted(reason)));
    }

    private ResultActions removeExclusion(String user, Ticket t, Company c, String reason) throws Exception {
        return removeExclusion(user, t, TsidMapper.toExternal(c.getId()), reason);
    }

    private Company excluded() {
        return companies.findAll().stream().filter(c -> "Esclusa S.p.A.".equals(c.getName())).findFirst()
                .orElseThrow();
    }

    @Test
    void rimozione_aziendaTornaTraLeCompatibili_esclusioneTraLeTolte() throws Exception {
        Company esclusa = excluded();
        removeExclusion("operatore.cc", ticket, esclusa, " ").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("reason"));

        removeExclusion("operatore.cc", ticket, esclusa, "Ha ripreso ad assumere")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].companyName").value("Esclusa S.p.A."))
                .andExpect(jsonPath("$[0].reason").value("Esito negativo precedente"))
                .andExpect(jsonPath("$[0].authorName").isString())
                .andExpect(jsonPath("$[0].removedAt").isString())
                .andExpect(jsonPath("$[0].removalReason").value("Ha ripreso ad assumere"))
                .andExpect(jsonPath("$[0].removalAuthorName").isString());

        mockMvc.perform(get("/api/v1/tickets/" + id(ticket) + "/compatible-job-slots").header(USER, "operatore.cc"))
                .andExpect(jsonPath("$[*].companyName", hasItem("Esclusa S.p.A.")));
        mockMvc.perform(get("/api/v1/tickets/" + id(ticket) + "/history").header(USER, "operatore.cc"))
                .andExpect(jsonPath("$[-1].action").value("COMPANY_EXCLUSION_REMOVE"))
                .andExpect(jsonPath("$[-1].detail")
                        .value("Esclusa S.p.A. di nuovo tra le compatibili di questa segnalazione"))
                .andExpect(jsonPath("$[-1].note").value("Ha ripreso ad assumere"));
        // nello storico dell'azienda l'esclusione resta e si aggiunge la rimozione, dalla più recente
        mockMvc.perform(get("/api/v1/companies/" + TsidMapper.toExternal(esclusa.getId()) + "/history")
                        .header(USER, "operatore.cc"))
                .andExpect(jsonPath("$.events[*].type", contains("ESCLUSIONE_TOLTA", "ESCLUSIONE")))
                .andExpect(jsonPath("$.events[0].detail").value("Ha ripreso ad assumere"))
                .andExpect(jsonPath("$.events[1].detail").value("Esito negativo precedente"));

        // una seconda volta no: l'esclusione non c'è più
        removeExclusion("operatore.cc", ticket, esclusa, "Ancora").andExpect(status().isConflict());
        // si può escludere di nuovo: quella tolta resta nell'elenco
        exclude("tutor.operatore", ticket, esclusa, "Di nuovo senza posti")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].companyName", contains("Esclusa S.p.A.", "Esclusa S.p.A.")))
                .andExpect(jsonPath("$[0].removalReason").value("Ha ripreso ad assumere"))
                .andExpect(jsonPath("$[1].reason").value("Di nuovo senza posti"))
                .andExpect(jsonPath("$[1].removedAt").doesNotExist());
        mockMvc.perform(get("/api/v1/tickets/" + id(ticket) + "/compatible-job-slots").header(USER, "operatore.cc"))
                .andExpect(jsonPath("$[*].companyName", not(hasItem("Esclusa S.p.A."))));
    }

    @Test
    void rimozione_esclusioneDalRifiutoDellaProposta_segnalazioneRiaperta() throws Exception {
        Company alfa = match.getCompany();
        Ticket reopened = workingTicket(colleague);
        reopened.setStatus(TicketStatus.RIAPERTO);
        reopened = tickets.saveAndFlush(reopened);
        blacklist.saveAndFlush(new TicketCompanyBlacklist(reopened, alfa, "Il beneficiario ha cambiato idea"));

        removeExclusion("admin", reopened, alfa, "Motivo").andExpect(status().isForbidden());
        removeExclusion("tutor.operatore", reopened, alfa, "Il beneficiario ci ha ripensato").andExpect(status().isOk())
                .andExpect(jsonPath("$[0].removalReason").value("Il beneficiario ci ha ripensato"));
        mockMvc.perform(get("/api/v1/tickets/" + id(reopened) + "/compatible-job-slots").header(USER, "tutor.operatore"))
                .andExpect(jsonPath("$[*].companyName", hasItem("Alfa Logistica")));
    }

    @Test
    void rimozione_soloCallCenter_suSegnalazioneInLavorazionePresaInCarico() throws Exception {
        Company esclusa = excluded();
        removeExclusion("tutor1", ticket, esclusa, "Motivo").andExpect(status().isForbidden());

        Ticket notTaken = TestEntities.ticket(tutor, project, beneficiaries.save(TestEntities.beneficiary(tutor, near)),
                wanted);
        notTaken.setStatus(TicketStatus.IN_LAVORAZIONE);
        notTaken = tickets.saveAndFlush(notTaken);
        blacklist.saveAndFlush(new TicketCompanyBlacklist(notTaken, esclusa, "Esclusa"));
        removeExclusion("operatore.cc", notTaken, esclusa, "Motivo").andExpect(status().isConflict());

        Ticket proposed = workingTicket(operator);
        proposed.setStatus(TicketStatus.PROPOSTA_AZIENDA);
        proposed = tickets.saveAndFlush(proposed);
        blacklist.saveAndFlush(new TicketCompanyBlacklist(proposed, esclusa, "Esclusa"));
        removeExclusion("operatore.cc", proposed, esclusa, "Motivo").andExpect(status().isConflict());

        // azienda non esclusa: 409; azienda inesistente: 404
        removeExclusion("operatore.cc", ticket, match.getCompany(), "Motivo").andExpect(status().isConflict());
        removeExclusion("operatore.cc", ticket, "0000000000000", "Motivo").andExpect(status().isNotFound());
    }

    @Test
    void tutor_403() throws Exception {
        doMatch("tutor1", ticket, match, match.getVersion()).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/tickets/" + id(ticket) + "/compatible-job-slots").header(USER, "tutor1"))
                .andExpect(status().isForbidden());
    }
}
