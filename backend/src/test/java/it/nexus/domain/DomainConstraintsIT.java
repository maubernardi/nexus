package it.nexus.domain;

import static it.nexus.domain.TestEntities.boardPost;
import static it.nexus.domain.TestEntities.company;
import static it.nexus.domain.TestEntities.jobCategory;
import static it.nexus.domain.TestEntities.project;
import static it.nexus.domain.TestEntities.ticket;
import static it.nexus.domain.TestEntities.user;
import static it.nexus.domain.TestEntities.zone;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.TestcontainersConfiguration;
import it.nexus.domain.DomainFixtures.Graph;
import it.nexus.domain.enumeration.BoardPostStatus;
import it.nexus.domain.enumeration.InternshipDocumentKind;
import it.nexus.domain.enumeration.JobSlotStatus;
import it.nexus.domain.enumeration.LanguageLevel;
import it.nexus.domain.enumeration.LicenseType;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.domain.enumeration.TicketType;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.BoardPostRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.AuditEventRepository;
import it.nexus.repository.BusinessCategoryRepository;
import it.nexus.repository.ContactRoleRepository;
import it.nexus.repository.ClosureReportRepository;
import it.nexus.repository.CompanyAuditEventRepository;
import it.nexus.repository.CompanyNoteRepository;
import it.nexus.repository.CompanyRepository;
import it.nexus.repository.CompanyAtecoCodeRepository;
import it.nexus.repository.InternshipRepository;
import it.nexus.repository.CompanyLegalRepresentativeRepository;
import it.nexus.repository.DocumentTemplateRepository;
import it.nexus.repository.EmailChangeRequestRepository;
import it.nexus.repository.HiringFormulaRepository;
import it.nexus.repository.InternshipTypeRepository;
import it.nexus.repository.NoHireReasonRepository;
import it.nexus.repository.JobCategoryRepository;
import it.nexus.repository.JobSlotRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.StoredFileRepository;
import it.nexus.repository.RemovedCompanyExclusionRepository;
import it.nexus.repository.TicketCompanyBlacklistRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.SupervisorProjectRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.repository.ZoneRepository;
import it.nexus.support.TestFiscalCodes;
import jakarta.persistence.EntityManager;

/**
 * Vincoli di integrità garantiti dal database (spec domain-model e company-audit-trail), verificati su PostgreSQL
 * reale. Ogni test controlla che scatti il vincolo atteso, per nome. I casi non esprimibili tramite le entità
 * (valori fuori dagli enum, modifiche all'audit trail) passano da SQL diretto.
 */
@SpringBootTest
@Transactional
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, DomainFixtures.class})
class DomainConstraintsIT {

    @Autowired DomainFixtures fixtures;
    @Autowired EntityManager em;
    @Autowired JdbcTemplate jdbc;
    @Autowired ProjectRepository projects;
    @Autowired ZoneRepository zones;
    @Autowired BusinessCategoryRepository businessCategories;
    @Autowired ContactRoleRepository contactRoles;
    @Autowired JobCategoryRepository categories;
    @Autowired InternshipTypeRepository internshipTypes;
    @Autowired HiringFormulaRepository hiringFormulas;
    @Autowired NoHireReasonRepository noHireReasons;
    @Autowired CompanyLegalRepresentativeRepository legalRepresentatives;
    @Autowired CompanyAtecoCodeRepository atecoCodes;
    @Autowired InternshipRepository internships;
    @Autowired AppUserRepository users;
    @Autowired UserProjectRepository userProjects;
    @Autowired SupervisorProjectRepository supervisorProjects;
    @Autowired CompanyRepository companies;
    @Autowired JobSlotRepository jobSlots;
    @Autowired BeneficiaryRepository beneficiaries;
    @Autowired TicketRepository tickets;
    @Autowired TicketCompanyBlacklistRepository blacklist;
    @Autowired RemovedCompanyExclusionRepository removedExclusions;
    @Autowired BoardPostRepository boardPosts;
    @Autowired CompanyAuditEventRepository auditEvents;
    @Autowired CompanyNoteRepository companyNotes;
    @Autowired ClosureReportRepository closureReports;
    @Autowired AuditEventRepository auditLog;
    @Autowired EmailChangeRequestRepository emailChanges;
    @Autowired DocumentTemplateRepository documentTemplates;
    @Autowired StoredFileRepository storedFiles;

    private static CompanyLegalRepresentative legalRepresentative(Company company, String fiscalCode) {
        CompanyLegalRepresentative rep = new CompanyLegalRepresentative(company);
        rep.setFirstName("Laura");
        rep.setLastName("Bianchi");
        rep.setFiscalCode(fiscalCode);
        return rep;
    }

    /** L'operazione deve fallire per il vincolo indicato (nome del vincolo o testo dell'errore del database). */
    static void assertViolates(String constraint, ThrowingCallable operation) {
        assertThatThrownBy(operation)
                .isInstanceOf(DataAccessException.class)
                .rootCause().hasMessageContaining(constraint);
    }

    @Nested
    class Unicita {

        @Test
        void nomeDiZonaAttivaDuplicato() {
            String name = "Zona " + DomainFixtures.code("N");
            Zone first = zone(DomainFixtures.code("Z"));
            first.setName(name);
            zones.saveAndFlush(first);
            Zone second = zone(DomainFixtures.code("Z"));
            second.setName(name.toUpperCase());
            assertViolates("uq_zone_active_name", () -> zones.saveAndFlush(second));
        }

        @Test
        void nomeDiTipologiaAttivaDuplicato_ammessoSeLAltraEDisattivata() {
            String name = "Tipologia " + DomainFixtures.code("N");
            JobCategory inactive = jobCategory(DomainFixtures.code("C"));
            inactive.setName(name);
            inactive.setActive(false);
            categories.saveAndFlush(inactive);
            JobCategory active = jobCategory(DomainFixtures.code("C"));
            active.setName(name);
            categories.saveAndFlush(active);
            JobCategory twin = jobCategory(DomainFixtures.code("C"));
            twin.setName(name.toLowerCase());
            assertViolates("uq_job_category_active_name", () -> categories.saveAndFlush(twin));
        }

        @Test
        void nomeDiProgettoAttivoDuplicato() {
            Project first = project(DomainFixtures.code("P"));
            first.setName("Progetto " + first.getCode());
            projects.saveAndFlush(first);
            Project twin = project(DomainFixtures.code("P"));
            twin.setName(first.getName().toUpperCase());
            assertViolates("uq_project_active_name", () -> projects.saveAndFlush(twin));
        }

        @Test
        void nomeDiProgettoVuoto() {
            Project blank = project(DomainFixtures.code("P"));
            blank.setName("  ");
            assertViolates("ck_project_name", () -> projects.saveAndFlush(blank));
        }

        @Test
        void codiceTipoDiTirocinioDuplicato() {
            assertViolates("uq_internship_type_code", () -> internshipTypes.saveAndFlush(
                    new InternshipType("CURRICULARE", "Curriculare bis")));
        }

        @Test
        void nomeDiTipoDiTirocinioAttivoDuplicato() {
            assertViolates("uq_internship_type_active_name", () -> internshipTypes.saveAndFlush(
                    new InternshipType(DomainFixtures.code("T"), "di INCLUSIONE")));
        }

        @Test
        void codiceFormulaDiAssunzioneDuplicato() {
            assertViolates("uq_hiring_formula_code", () -> hiringFormulas.saveAndFlush(
                    new HiringFormula("TEMPO_INDETERMINATO", "Tempo indeterminato bis")));
        }

        @Test
        void nomeDiMotivoDiMancataAssunzioneAttivoDuplicato() {
            assertViolates("uq_no_hire_reason_active_name", () -> noHireReasons.saveAndFlush(
                    new NoHireReason(DomainFixtures.code("M"), "l'azienda NON ha risorse")));
        }

        @Test
        void nomeDiFormulaVuoto() {
            assertViolates("ck_hiring_formula_name", () -> hiringFormulas.saveAndFlush(
                    new HiringFormula(DomainFixtures.code("F"), "  ")));
        }

        @Test
        void nomeDiCatalogoVuoto() {
            Zone zone = zone(DomainFixtures.code("Z"));
            zone.setName("  ");
            assertViolates("ck_zone_name", () -> zones.saveAndFlush(zone));
        }

        @Test
        void unSoloLegaleRappresentantePerAzienda() {
            Company c = companies.saveAndFlush(company(DomainFixtures.vatCode()));
            legalRepresentatives.saveAndFlush(legalRepresentative(c, null));
            assertViolates("uq_company_legal_representative_company",
                    () -> legalRepresentatives.saveAndFlush(legalRepresentative(c, null)));
        }

        @Test
        void codiceFiscaleDelLegaleRappresentanteFuoriFormato() {
            Company c = companies.saveAndFlush(company(DomainFixtures.vatCode()));
            assertViolates("ck_company_legal_representative_fiscal_code",
                    () -> legalRepresentatives.saveAndFlush(legalRepresentative(c, "rss-mra")));
        }

        @Test
        void stelleEPolliciFuoriIntervallo() {
            Company stars = company(DomainFixtures.vatCode());
            stars.setReliability(5);
            assertViolates("ck_company_reliability", () -> companies.saveAndFlush(stars));
        }

        @Test
        void polliciFuoriIntervallo() {
            Company thumbs = company(DomainFixtures.vatCode());
            thumbs.setProjectInterest(0);
            assertViolates("ck_company_project_interest", () -> companies.saveAndFlush(thumbs));
        }

        @Test
        void zonaInesistenteDellAzienda() {
            Company withZone = company(DomainFixtures.vatCode());
            companies.saveAndFlush(withZone);
            assertViolates("fk_company_zone", () -> jdbc.update("UPDATE company SET zone_id = -5 WHERE id = ?",
                    withZone.getId()));
        }

        @Test
        void nomeConISimboliDelDatabaseAttuale() {
            Company marked = company(DomainFixtures.vatCode());
            marked.setName("£$ Officina");
            assertViolates("ck_company_name_legacy_marks", () -> companies.saveAndFlush(marked));
        }

        @Test
        void codiceAtecoDuplicatoPerAzienda() {
            Company c = companies.saveAndFlush(company(DomainFixtures.vatCode()));
            atecoCodes.saveAndFlush(new CompanyAtecoCode(c, "56.10.11", null));
            assertViolates("uq_company_ateco_code", () -> atecoCodes.saveAndFlush(new CompanyAtecoCode(c, "56.10.11", "bis")));
        }

        @Test
        void codiceAtecoFuoriFormato() {
            Company c = companies.saveAndFlush(company(DomainFixtures.vatCode()));
            assertViolates("ck_company_ateco_code_format", () -> atecoCodes.saveAndFlush(new CompanyAtecoCode(c, "561011", null)));
        }

        @Test
        void codiceProgettoDuplicato() {
            String code = DomainFixtures.code("GOL");
            projects.saveAndFlush(project(code));
            assertViolates("uq_project_code", () -> projects.saveAndFlush(project(code)));
        }

        @Test
        void codiceZonaDuplicato() {
            String code = DomainFixtures.code("NORD");
            zones.saveAndFlush(zone(code));
            assertViolates("uq_zone_code", () -> zones.saveAndFlush(zone(code)));
        }

        @Test
        void partitaIvaDuplicata() {
            String vat = DomainFixtures.vatCode();
            companies.saveAndFlush(company(vat));
            assertViolates("uq_company_vat_code", () -> companies.saveAndFlush(company(vat)));
        }

        @Test
        void partitaIvaSegnaposto_ripetibile() {
            // le aziende del database attuale senza partita IVA (US-508): l'unicità non le conta
            companies.saveAndFlush(company(CompanyPlaceholders.VAT_CODE));
            assertThatCode(() -> companies.saveAndFlush(company(CompanyPlaceholders.VAT_CODE))).doesNotThrowAnyException();
        }

        @Test
        void datiDelRegistroAMeta() {
            // US-516: la società del Registro senza l'esito
            Long id = companies.saveAndFlush(company(CompanyPlaceholders.VAT_CODE)).getId();
            assertViolates("ck_company_registry_complete", () -> jdbc.update(
                    "UPDATE company SET registry_vat_code = '01234567890' WHERE id = ?", id));
        }

        @Test
        void partitaIvaDelRegistroNonValida() {
            Company c = company(CompanyPlaceholders.VAT_CODE);
            c.proposeRegistry(new RegistrySociety("1234", "ROSSI SRL", "FIRENZE", false));
            assertViolates("ck_company_registry_vat_code", () -> companies.saveAndFlush(c));
        }

        @Test
        void esitoDelRegistroSconosciuto() {
            Company c = company(CompanyPlaceholders.VAT_CODE);
            c.proposeRegistry(new RegistrySociety("01234567890", "ROSSI SRL", "FIRENZE", false));
            Long id = companies.saveAndFlush(c).getId();
            assertViolates("ck_company_registry_outcome", () -> jdbc.update(
                    "UPDATE company SET registry_outcome = 'ALTRO' WHERE id = ?", id));
        }

        @Test
        void stessaPropostaDelRegistroPerDueAziende() {
            // i dati del Registro non contano per l'unicità della partita IVA (US-516)
            RegistrySociety society = new RegistrySociety(DomainFixtures.vatCode(), "ROSSI SRL", "FIRENZE", false);
            Company first = company(CompanyPlaceholders.VAT_CODE);
            first.proposeRegistry(society);
            Company second = company(CompanyPlaceholders.VAT_CODE);
            second.proposeRegistry(society);
            companies.saveAndFlush(first);
            assertThatCode(() -> companies.saveAndFlush(second)).doesNotThrowAnyException();
        }

        @Test
        void attivitaDellAziendaVuota() {
            Company c = company(DomainFixtures.vatCode());
            c.setActivity("  ");
            assertViolates("ck_company_activity", () -> companies.saveAndFlush(c));
        }

        @Test
        void codiceCategoriaMerceologicaDuplicato() {
            // ALBERGO è una delle voci iniziali di V46 (US-509)
            assertViolates("uq_business_category_code",
                    () -> businessCategories.saveAndFlush(new BusinessCategory("ALBERGO", "Albergo bis")));
        }

        @Test
        void codiceCategoriaMerceologicaFuoriFormato() {
            assertViolates("ck_business_category_code",
                    () -> businessCategories.saveAndFlush(new BusinessCategory("cat-1", "Categoria di prova")));
        }

        @Test
        void nomeCategoriaMerceologicaVuoto() {
            assertViolates("ck_business_category_name",
                    () -> businessCategories.saveAndFlush(new BusinessCategory(DomainFixtures.code("C"), "  ")));
        }

        @Test
        void nomeCategoriaMerceologicaAttivaDuplicato() {
            assertViolates("uq_business_category_active_name",
                    () -> businessCategories.saveAndFlush(new BusinessCategory(DomainFixtures.code("C"), "pizzeria")));
        }

        @Test
        void codiceRuoloDelReferenteDuplicato() {
            // TITOLARE è una delle voci iniziali di V47 (US-510)
            assertViolates("uq_contact_role_code",
                    () -> contactRoles.saveAndFlush(new ContactRole("TITOLARE", "Titolare bis")));
        }

        @Test
        void codiceRuoloDelReferenteFuoriFormato() {
            assertViolates("ck_contact_role_code",
                    () -> contactRoles.saveAndFlush(new ContactRole("ruolo-1", "Ruolo di prova")));
        }

        @Test
        void nomeRuoloDelReferenteVuoto() {
            assertViolates("ck_contact_role_name",
                    () -> contactRoles.saveAndFlush(new ContactRole(DomainFixtures.code("R"), "  ")));
        }

        @Test
        void nomeRuoloDelReferenteAttivoDuplicato() {
            assertViolates("uq_contact_role_active_name",
                    () -> contactRoles.saveAndFlush(new ContactRole(DomainFixtures.code("R"), "titolare")));
        }

        private int insertMessageText(long id, String message, String part, String text) {
            return jdbc.update("""
                    INSERT INTO message_text (id, message, part, text, created_at, created_by, updated_at, updated_by)
                    VALUES (?, ?, ?, ?, now(), 'test', now(), 'test')""", id, message, part, text);
        }

        @Test
        void testoDelMessaggioRipetutoPerLaStessaParte() {
            insertMessageText(1, "PROPOSAL_SENT", "APP", "Proposta {numero}");
            assertViolates("uq_message_text", () -> insertMessageText(2, "PROPOSAL_SENT", "APP", "Altra {numero}"));
        }

        @Test
        void testoDelMessaggioConUnaParteSconosciuta() {
            assertViolates("ck_message_text_part", () -> insertMessageText(1, "PROPOSAL_SENT", "SMS", "Proposta"));
        }

        @Test
        void testoDelMessaggioVuoto() {
            assertViolates("ck_message_text_text", () -> insertMessageText(1, "PROPOSAL_SENT", "APP", "  "));
        }

        @Test
        void testoDelMessaggioConUnNomeNonValido() {
            assertViolates("ck_message_text_message", () -> insertMessageText(1, "proposta", "APP", "Proposta"));
        }

        private int insertLegacyCall(long id, int number, Long companyId) {
            return jdbc.update("""
                    INSERT INTO legacy_call (id, legacy_number, company_id, legacy_company_number, handled, internship,
                                             stage, ist, work_grant, hiring, giovanisi, created_at, created_by)
                    VALUES (?, ?, ?, 0, false, false, false, false, false, false, false, now(), 'test')""",
                    id, number, companyId);
        }

        @Test
        void chiamataDiArchivioConNumeroRipetuto() {
            insertLegacyCall(1, 7, null);
            assertViolates("uq_legacy_call_legacy_number", () -> insertLegacyCall(2, 7, null));
        }

        @Test
        void chiamataDiArchivioSenzaNumero() {
            assertViolates("ck_legacy_call_legacy_number", () -> insertLegacyCall(1, 0, null));
        }

        @Test
        void chiamataDiArchivioDiUnAziendaInesistente() {
            assertViolates("fk_legacy_call_company", () -> insertLegacyCall(1, 7, 1L));
        }

        @Test
        void chiamataDiArchivioConIdRipetuto() {
            insertLegacyCall(1, 7, null);
            assertViolates("pk_legacy_call", () -> insertLegacyCall(1, 8, null));
        }

        @Test
        void referenteSenzaNomeNeRuolo() {
            Company c = company(DomainFixtures.vatCode());
            c.addContact(null, null, "055 1234", null, null);
            assertViolates("ck_company_contact_name_or_role", () -> companies.saveAndFlush(c));
        }

        @Test
        void nomeDelReferenteVuoto() {
            Company c = company(DomainFixtures.vatCode());
            c.addContact("  ", contactRoles.findById(ContactRole.LEGACY_ID_BASE + 13).orElseThrow(), null, null, null);
            assertViolates("ck_company_contact_name", () -> companies.saveAndFlush(c));
        }

        @Test
        void posizioneDelReferenteRipetuta() {
            Company c = company(DomainFixtures.vatCode());
            c.addContact("Paola Neri", null, null, null, null);
            Long id = companies.saveAndFlush(c).getId();
            assertViolates("uq_company_contact_position", () -> jdbc.update("""
                    INSERT INTO company_contact (id, company_id, position, name, created_at, created_by)
                    VALUES (1, ?, 0, 'Altro', now(), 'test')""", id));
        }

        @Test
        void posizioneDelReferenteNegativa() {
            Long id = companies.saveAndFlush(company(DomainFixtures.vatCode())).getId();
            assertViolates("ck_company_contact_position", () -> jdbc.update("""
                    INSERT INTO company_contact (id, company_id, position, name, created_at, created_by)
                    VALUES (?, ?, -1, 'Altro', now(), 'test')""", id, id));
        }

        @Test
        void ruoloDelReferenteInesistente() {
            Long id = companies.saveAndFlush(company(DomainFixtures.vatCode())).getId();
            assertViolates("fk_company_contact_role", () -> jdbc.update("""
                    INSERT INTO company_contact (id, company_id, position, role_id, created_at, created_by)
                    VALUES (?, ?, 0, 1, now(), 'test')""", id, id));
        }

        @Test
        void partitaIvaNonValida() {
            assertViolates("ck_company_vat_code", () -> companies.saveAndFlush(company("12AB")));
        }

        @Test
        void externalIdDuplicato() {
            users.saveAndFlush(user("utente.a", Role.TUTOR, "sub-dup"));
            assertViolates("uq_app_user_external_id", () -> users.saveAndFlush(user("utente.b", Role.TUTOR, "sub-dup")));
        }

        /** Ruoli dell'utente (US-117, V59, V73): da 1 a 4, tra quelli noti, senza ripetizioni. */
        @ParameterizedTest
        @ValueSource(strings = {"{}", "{OSPITE}", "{TUTOR,TUTOR}", "{TUTOR,CALL_CENTER,ADMIN,TUTOR}",
                "{SUPERVISOR,SUPERVISOR}", "{TUTOR,CALL_CENTER,ADMIN,SUPERVISOR,TUTOR}"})
        void ruoliNonValidi(String roles) {
            Long id = users.saveAndFlush(user("utente.ruoli", Role.TUTOR)).getId();
            assertViolates("ck_app_user_roles",
                    () -> jdbc.update("UPDATE app_user SET roles = ?::varchar(20)[] WHERE id = ?", roles, id));
        }

        @Test
        void piùRuoliInsieme() {
            AppUser user = user("utente.misto", Role.TUTOR);
            user.setRoles(Set.of(Role.ADMIN, Role.TUTOR, Role.CALL_CENTER));
            Long id = users.saveAndFlush(user).getId();
            em.clear();
            assertThat(users.findById(id).orElseThrow().getRoles())
                    .containsExactly(Role.TUTOR, Role.CALL_CENTER, Role.ADMIN);
            assertThat(jdbc.queryForObject("SELECT array_to_string(roles, ',') FROM app_user WHERE id = ?",
                    String.class, id)).isEqualTo("TUTOR,CALL_CENTER,ADMIN");
        }

        /** Il Supervisore (US-1410, V73), da solo o con tutti gli altri ruoli, in fondo all'ordine fisso. */
        @Test
        void supervisore() {
            AppUser alone = user("utente.supervisore", Role.SUPERVISOR);
            Long aloneId = users.saveAndFlush(alone).getId();
            AppUser all = user("utente.tutti", Role.TUTOR);
            all.setRoles(Set.of(Role.SUPERVISOR, Role.ADMIN, Role.TUTOR, Role.CALL_CENTER));
            Long allId = users.saveAndFlush(all).getId();
            em.clear();
            assertThat(users.findById(aloneId).orElseThrow().getRoles()).containsExactly(Role.SUPERVISOR);
            assertThat(jdbc.queryForObject("SELECT array_to_string(roles, ',') FROM app_user WHERE id = ?",
                    String.class, allId)).isEqualTo("TUTOR,CALL_CENTER,ADMIN,SUPERVISOR");
        }

        @Test
        void emailDuplicataSenzaDistinzioneMaiuscole() {
            users.saveAndFlush(user("mario", Role.TUTOR));
            AppUser other = user("mario2", Role.TUTOR);
            other.setEmail("MARIO@nexus.test");
            assertViolates("uq_app_user_email_lower", () -> users.saveAndFlush(other));
        }

        @Test
        void assegnazioneProgettoDuplicata() {
            Graph g = fixtures.graph();
            userProjects.saveAndFlush(new UserProject(g.tutor(), g.project()));
            em.clear();
            assertViolates("pk_user_project", () -> userProjects.saveAndFlush(new UserProject(g.tutor(), g.project())));
        }

        /** Progetti del Supervisore (US-1410, V73): uno solo per progetto, utente e progetto esistenti. */
        @Test
        void progettoDelSupervisoreDuplicato() {
            Graph g = fixtures.graph();
            AppUser supervisor = users.saveAndFlush(user("utente.supervisore", Role.SUPERVISOR));
            supervisorProjects.saveAndFlush(new SupervisorProject(supervisor, g.project()));
            em.clear();
            assertViolates("pk_supervisor_project",
                    () -> supervisorProjects.saveAndFlush(new SupervisorProject(supervisor, g.project())));
        }

        @Test
        void progettoDelSupervisoreInesistente() {
            AppUser supervisor = users.saveAndFlush(user("utente.supervisore", Role.SUPERVISOR));
            assertViolates("fk_supervisor_project_project", () -> jdbc.update("""
                    INSERT INTO supervisor_project (user_id, project_id, created_at, created_by)
                    VALUES (?, 42, now(), 'test')""", supervisor.getId()));
        }

        @Test
        void supervisoreInesistente() {
            Long project = fixtures.graph().project().getId();
            assertViolates("fk_supervisor_project_user", () -> jdbc.update("""
                    INSERT INTO supervisor_project (user_id, project_id, created_at, created_by)
                    VALUES (42, ?, now(), 'test')""", project));
        }

        @Test
        void aziendaEsclusaDueVolte() {
            Graph g = fixtures.graph();
            Ticket t = fixtures.ticket(g);
            blacklist.saveAndFlush(new TicketCompanyBlacklist(t, g.company(), "prima esclusione"));
            em.clear();
            assertViolates("pk_ticket_company_blacklist",
                    () -> blacklist.saveAndFlush(new TicketCompanyBlacklist(t, g.company(), "seconda esclusione")));
        }
    }

    /** Codice fiscale del beneficiario (US-207, V60): 16 caratteri maiuscoli, unico, facoltativo per i vecchi. */
    @Nested
    class CodiceFiscaleDelBeneficiario {

        @Test
        void formaNonValida() {
            Long id = fixtures.graph().beneficiary().getId();
            assertViolates("ck_beneficiary_fiscal_code",
                    () -> jdbc.update("UPDATE beneficiary SET fiscal_code = 'rssmra85t10a562s' WHERE id = ?", id));
            assertViolates("ck_beneficiary_fiscal_code",
                    () -> jdbc.update("UPDATE beneficiary SET fiscal_code = 'RSSMRA85' WHERE id = ?", id));
        }

        @Test
        void duplicato() {
            String code = TestFiscalCodes.next();
            Beneficiary first = fixtures.graph().beneficiary();
            first.setFiscalCode(code);
            beneficiaries.saveAndFlush(first);
            Beneficiary second = fixtures.graph().beneficiary();
            second.setFiscalCode(code);
            assertViolates("uq_beneficiary_fiscal_code", () -> beneficiaries.saveAndFlush(second));
        }

        @Test
        void piùBeneficiariSenzaCodice() {
            fixtures.graph();
            fixtures.graph();
            assertThat(jdbc.queryForObject("SELECT count(*) FROM beneficiary WHERE fiscal_code IS NULL", Long.class))
                    .isGreaterThanOrEqualTo(2);
        }
    }

    /** Funzionalità del progetto (US-1401, V61): i progetti di oggi fanno solo segnalazioni. */
    @Nested
    class FunzionalitaDelProgetto {

        @Test
        void predefinite_segnalazioniAcceseTutoraggioSpento() {
            // come i progetti già in produzione: righe scritte senza le colonne nuove
            jdbc.update("INSERT INTO project (id, code, name, active, created_at, created_by, updated_at, updated_by) "
                    + "VALUES (915606978083600001, 'V61_PROVA', 'Progetto V61', true, now(), 'test', now(), 'test')");
            assertThat(jdbc.queryForMap("SELECT referrals_enabled, tutoring_enabled FROM project WHERE id = ?",
                    915606978083600001L))
                    .containsEntry("referrals_enabled", true)
                    .containsEntry("tutoring_enabled", false);
        }

        @Test
        void segnalazioniObbligatorie() {
            Long id = fixtures.graph().project().getId();
            assertViolates("referrals_enabled",
                    () -> jdbc.update("UPDATE project SET referrals_enabled = NULL WHERE id = ?", id));
        }

        @Test
        void tutoraggioObbligatorio() {
            Long id = fixtures.graph().project().getId();
            assertViolates("tutoring_enabled",
                    () -> jdbc.update("UPDATE project SET tutoring_enabled = NULL WHERE id = ?", id));
        }
    }

    /** Ruoli con cui l'autore ha agito (US-119, V63): facoltativi, almeno uno, solo ruoli di NEXUS. */
    @Nested
    class RuoliDellAutore {

        private int auditEvent(String roles) {
            return jdbc.update("""
                    INSERT INTO audit_event (id, entity_type, entity_id, action, changes, created_at, created_by,
                      actor_roles)
                    VALUES (915606978083600021, 'TICKET', 42, 'SUBMIT', '{}', now(), 'test', %s)""".formatted(roles));
        }

        @Test
        void eventoConRuoli() {
            auditEvent("ARRAY['TUTOR', 'CALL_CENTER']");
            assertThat(jdbc.queryForObject("SELECT array_to_string(actor_roles, ',') FROM audit_event "
                    + "WHERE id = 915606978083600021", String.class)).isEqualTo("TUTOR,CALL_CENTER");
        }

        @Test
        void eventoSenzaRuoli() {
            auditEvent("NULL");
            assertThat(jdbc.queryForObject("SELECT actor_roles IS NULL FROM audit_event "
                    + "WHERE id = 915606978083600021", Boolean.class)).isTrue();
        }

        @Test
        void eventoDelSupervisore() {
            auditEvent("ARRAY['SUPERVISOR']");
            assertThat(jdbc.queryForObject("SELECT array_to_string(actor_roles, ',') FROM audit_event "
                    + "WHERE id = 915606978083600021", String.class)).isEqualTo("SUPERVISOR");
        }

        @Test
        void ruoloSconosciuto() {
            assertViolates("ck_audit_event_actor_roles", () -> auditEvent("ARRAY['TUTOR', 'PIPPO']"));
        }

        @Test
        void elencoVuoto() {
            assertViolates("ck_audit_event_actor_roles", () -> auditEvent("ARRAY[]::varchar[]"));
        }

        @Test
        void storicoDellAzienda() {
            Long company = fixtures.graph().company().getId();
            assertViolates("ck_company_audit_event_actor_roles", () -> jdbc.update("""
                    INSERT INTO company_audit_event (id, company_id, event_type, details, created_at, created_by,
                      actor_roles)
                    VALUES (915606978083600022, ?, 'PROPOSTA_INVIATA', '{}', now(), 'test', ARRAY['PIPPO'])""",
                    company));
        }

        @Test
        void esclusione() {
            Graph g = fixtures.graph();
            Ticket t = fixtures.ticket(g);
            assertViolates("ck_ticket_company_blacklist_actor_roles", () -> jdbc.update("""
                    INSERT INTO ticket_company_blacklist (ticket_id, company_id, reason, created_at, created_by,
                      actor_roles)
                    VALUES (?, ?, 'esclusa', now(), 'test', ARRAY[]::varchar[])""", t.getId(), g.company().getId()));
        }

        private int removedExclusion(String excludedByRoles, String actorRoles) {
            Graph g = fixtures.graph();
            Ticket t = fixtures.ticket(g);
            return jdbc.update("""
                    INSERT INTO removed_company_exclusion (id, ticket_id, company_id, exclusion_reason, excluded_at,
                      excluded_by, reason, created_at, created_by, excluded_by_roles, actor_roles)
                    VALUES (915606978083600023, ?, ?, 'esclusa', now(), 'test', 'tolta', now(), 'test', %s, %s)"""
                    .formatted(excludedByRoles, actorRoles), t.getId(), g.company().getId());
        }

        @Test
        void esclusioneTolta_messaPrimaSenzaRuoli() {
            assertThat(removedExclusion("NULL", "ARRAY['CALL_CENTER']")).isEqualTo(1);
        }

        @Test
        void esclusioneTolta_ruoliDiChiLAvevaMessa() {
            assertViolates("ck_removed_company_exclusion_excluded_by_roles",
                    () -> removedExclusion("ARRAY['PIPPO']", "NULL"));
        }

        @Test
        void esclusioneTolta_ruoliDiChiLaToglie() {
            assertViolates("ck_removed_company_exclusion_actor_roles", () -> removedExclusion("NULL", "ARRAY['PIPPO']"));
        }
    }

    /** Tipologie di incontro (US-1402, V62). */
    @Nested
    class TipologieDiIncontro {

        private int insert(long id, String code, String name) {
            return jdbc.update("""
                    INSERT INTO meeting_type (id, code, name, active, created_at, created_by, updated_at, updated_by)
                    VALUES (?, ?, ?, true, now(), 'test', now(), 'test')""", id, code, name);
        }

        @Test
        void pregressoFinDallInizio() {
            assertThat(jdbc.queryForMap("SELECT code, name, active FROM meeting_type WHERE id = 893700000000000541"))
                    .containsEntry("code", "PREGRESSO")
                    .containsEntry("name", "Pregresso")
                    .containsEntry("active", true);
        }

        @Test
        void codiceDuplicato() {
            assertViolates("uq_meeting_type_code", () -> insert(915606978083600011L, "PREGRESSO", "Pregresso bis"));
        }

        @Test
        void codiceFuoriFormato() {
            assertViolates("ck_meeting_type_code", () -> insert(915606978083600012L, "tipo-1", "Tipo di prova"));
        }

        @Test
        void nomeVuoto() {
            assertViolates("ck_meeting_type_name", () -> insert(915606978083600013L, "VUOTA", "  "));
        }

        @Test
        void nomeAttivoDuplicato() {
            assertViolates("uq_meeting_type_active_name",
                    () -> insert(915606978083600014L, "PREGRESSO_2", "pregresso"));
        }

        @Test
        void tipologiaDelProgettoUnaSolaVolta() {
            Long project = fixtures.graph().project().getId();
            jdbc.update("INSERT INTO project_meeting_type (project_id, meeting_type_id) VALUES (?, 893700000000000541)",
                    project);
            assertViolates("pk_project_meeting_type", () -> jdbc.update(
                    "INSERT INTO project_meeting_type (project_id, meeting_type_id) VALUES (?, 893700000000000541)",
                    project));
        }

        @Test
        void tipologiaDelProgettoEsistente() {
            Long project = fixtures.graph().project().getId();
            assertViolates("fk_project_meeting_type_type", () -> jdbc.update(
                    "INSERT INTO project_meeting_type (project_id, meeting_type_id) VALUES (?, 1)", project));
        }

        @Test
        void progettoDellaTipologiaEsistente() {
            assertViolates("fk_project_meeting_type_project", () -> jdbc.update(
                    "INSERT INTO project_meeting_type (project_id, meeting_type_id) VALUES (1, 893700000000000541)"));
        }
    }

    /** Esclusioni tolte (US-606, V58): motivo obbligatorio, in sola aggiunta. */
    @Nested
    class EsclusioniTolte {

        private Long removeExclusion() {
            Graph g = fixtures.graph();
            Ticket t = fixtures.ticket(g);
            TicketCompanyBlacklist exclusion = blacklist.saveAndFlush(new TicketCompanyBlacklist(t, g.company(), "esclusa"));
            RemovedCompanyExclusion removal = removedExclusions.save(new RemovedCompanyExclusion(exclusion, "tolta"));
            em.flush();
            return removal.getId();
        }

        private void insert(String reason, String excludedAt) {
            Graph g = fixtures.graph();
            Ticket t = fixtures.ticket(g);
            jdbc.update("""
                    INSERT INTO removed_company_exclusion (id, ticket_id, company_id, exclusion_reason, excluded_at,
                      excluded_by, reason, created_at, created_by)
                    VALUES (1, ?, ?, 'esclusa', %s, 'test', ?, now(), 'test')""".formatted(excludedAt),
                    t.getId(), g.company().getId(), reason);
        }

        @Test
        void registrataEConsultabile() {
            Long id = removeExclusion();
            Long ticketId = jdbc.queryForObject("SELECT ticket_id FROM removed_company_exclusion WHERE id = ?",
                    Long.class, id);
            em.clear();
            assertThat(removedExclusions.findByTicketId(ticketId)).singleElement().satisfies(x -> {
                assertThat(x.getReason()).isEqualTo("tolta");
                assertThat(x.getExclusionReason()).isEqualTo("esclusa");
                assertThat(x.getExcludedAt()).isNotNull();
            });
        }

        @Test
        void motivoVuoto() {
            assertViolates("ck_removed_company_exclusion_reason", () -> insert("   ", "now()"));
        }

        @Test
        void toltaPrimaDellEsclusione() {
            assertViolates("ck_removed_company_exclusion_order", () -> insert("tolta", "now() + interval '1 hour'"));
        }

        @Test
        void modificaRifiutata() {
            Long id = removeExclusion();
            assertViolates("removed_company_exclusion è in sola aggiunta",
                    () -> jdbc.update("UPDATE removed_company_exclusion SET reason = 'manomesso' WHERE id = ?", id));
        }

        @Test
        void cancellazioneRifiutata() {
            Long id = removeExclusion();
            assertViolates("removed_company_exclusion è in sola aggiunta",
                    () -> jdbc.update("DELETE FROM removed_company_exclusion WHERE id = ?", id));
        }

        @Test
        void svuotamentoRifiutato() {
            removeExclusion();
            assertViolates("removed_company_exclusion è in sola aggiunta",
                    () -> jdbc.execute("TRUNCATE removed_company_exclusion"));
        }
    }

    @Nested
    class Numerazione {

        @Test
        void ticketEPostHannoSequenzeIndipendenti() {
            Graph g = fixtures.graph();
            Ticket t1 = fixtures.ticket(g);
            Ticket t2 = fixtures.ticket(g);
            BoardPost p1 = boardPosts.saveAndFlush(boardPost(g.slot()));
            BoardPost p2 = boardPosts.saveAndFlush(boardPost(fixtures.slot(g)));

            assertThat(t2.getNumber()).isGreaterThan(t1.getNumber());
            assertThat(p2.getNumber()).isGreaterThan(p1.getNumber());
            // la sequenza dei post non consuma numeri dei ticket
            assertThat(fixtures.ticket(g).getNumber()).isEqualTo(t2.getNumber() + 1);
        }
    }

    @Nested
    class TicketVincoli {

        @Test
        void unaSolaSegnalazioneApertaPerBeneficiario() {
            Graph g = fixtures.graph();
            tickets.saveAndFlush(ticket(g.tutor(), g.project(), g.beneficiary(), g.category()));
            assertViolates("uq_ticket_open_per_beneficiary",
                    () -> tickets.saveAndFlush(ticket(g.tutor(), g.project(), g.beneficiary(), g.category())));
        }

        @Test
        void segnalazioneConclusaNonBloccaLaSuccessiva() {
            Graph g = fixtures.graph();
            Ticket closed = ticket(g.tutor(), g.project(), g.beneficiary(), g.category());
            closed.setStatus(TicketStatus.FORM_RESTITUZIONE);
            tickets.saveAndFlush(closed);

            assertThat(tickets.saveAndFlush(ticket(g.tutor(), g.project(), g.beneficiary(), g.category())).getId())
                    .isNotNull();
        }

        @Test
        void mansioneRichiestaDoppia() {
            Graph g = fixtures.graph();
            Ticket t = ticket(g.tutor(), g.project(), g.beneficiary(), g.category());
            t.setRequestedJobFreeText("Anche testo libero");
            assertViolates("ck_ticket_requested_job", () -> tickets.saveAndFlush(t));
        }

        @Test
        void mansioneRichiestaAssente() {
            Graph g = fixtures.graph();
            Ticket t = ticket(g.tutor(), g.project(), g.beneficiary(), null);
            assertViolates("ck_ticket_requested_job", () -> tickets.saveAndFlush(t));
        }

        @Test
        void testoLiberoVuoto() {
            Graph g = fixtures.graph();
            Ticket t = ticket(g.tutor(), g.project(), g.beneficiary(), null);
            t.setRequestedJobFreeText("   ");
            assertViolates("ck_ticket_requested_job_text", () -> tickets.saveAndFlush(t));
        }

        @Test
        void segnalazioneSpecialeSenzaPost() {
            Graph g = fixtures.graph();
            Ticket t = ticket(g.tutor(), g.project(), g.beneficiary(), g.category());
            t.setType(TicketType.SPECIAL);
            assertViolates("ck_ticket_special_board_post", () -> tickets.saveAndFlush(t));
        }

        @Test
        void segnalazioneSpecialeConPostEAmmessa() {
            Graph g = fixtures.graph();
            BoardPost post = boardPosts.saveAndFlush(boardPost(g.slot()));
            Ticket t = ticket(g.tutor(), g.project(), g.beneficiary(), g.category());
            t.setType(TicketType.SPECIAL);
            t.setFastTrack(true);
            t.setBoardPost(post);
            assertThat(tickets.saveAndFlush(t).getNumber()).isNotNull();
        }

        @Test
        void unaSolaCandidaturaInValutazionePerAnnuncio() {
            Graph g = fixtures.graph();
            BoardPost post = boardPosts.saveAndFlush(boardPost(g.slot()));
            Ticket first = ticket(g.tutor(), g.project(), g.beneficiary(), g.category());
            first.setType(TicketType.SPECIAL);
            first.setFastTrack(true);
            first.setBoardPost(post);
            tickets.saveAndFlush(first);
            Ticket second = fixtures.ticket(g);
            second.setType(TicketType.SPECIAL);
            second.setFastTrack(true);
            second.setBoardPost(post);
            assertViolates("uq_ticket_fast_track_board_post", () -> tickets.saveAndFlush(second));
        }

        @Test
        void candidaturaRifiutataNonBloccaLAnnuncio() {
            Graph g = fixtures.graph();
            BoardPost post = boardPosts.saveAndFlush(boardPost(g.slot()));
            Ticket rejected = ticket(g.tutor(), g.project(), g.beneficiary(), g.category());
            rejected.setType(TicketType.SPECIAL);
            rejected.setBoardPost(post);
            tickets.saveAndFlush(rejected);
            Ticket next = fixtures.ticket(g);
            next.setType(TicketType.SPECIAL);
            next.setFastTrack(true);
            next.setBoardPost(post);
            assertThat(tickets.saveAndFlush(next).getNumber()).isNotNull();
        }

        @Test
        void fastTrackSoloPerSpeciali() {
            Graph g = fixtures.graph();
            Ticket t = ticket(g.tutor(), g.project(), g.beneficiary(), g.category());
            t.setFastTrack(true);
            assertViolates("ck_ticket_fast_track", () -> tickets.saveAndFlush(t));
        }

        @Test
        void timerAvviatoSenzaScadenza() {
            Graph g = fixtures.graph();
            Ticket t = fixtures.ticket(g);
            t.setTimerStartedAt(Instant.now());
            assertViolates("ck_ticket_timer", () -> tickets.saveAndFlush(t));
        }

        @Test
        void scadenzaPrecedenteAllAvvio() {
            Graph g = fixtures.graph();
            Ticket t = fixtures.ticket(g);
            t.setTimerStartedAt(Instant.now());
            t.setTimerDeadlineAt(Instant.now().minus(1, ChronoUnit.DAYS));
            assertViolates("ck_ticket_timer_deadline", () -> tickets.saveAndFlush(t));
        }

        @Test
        void promemoriaSenzaTimer() {
            Graph g = fixtures.graph();
            Ticket t = fixtures.ticket(g);
            t.setTimerReminderSentAt(Instant.now());
            assertViolates("ck_ticket_timer_reminder", () -> tickets.saveAndFlush(t));
        }

        @Test
        void statoNonPrevisto() {
            Graph g = fixtures.graph();
            Ticket t = fixtures.ticket(g);
            assertViolates("ck_ticket_status",
                    () -> jdbc.update("UPDATE ticket SET status = 'CHIUSA' WHERE id = ?", t.getId()));
        }

        @Test
        void tutorConTicketNonCancellabile() {
            Graph g = fixtures.graph();
            fixtures.ticket(g);
            // SQL diretto: Hibernate fermerebbe prima la cancellazione; qui si verifica il vincolo del database
            assertViolates("violates foreign key constraint",
                    () -> jdbc.update("DELETE FROM app_user WHERE id = ?", g.tutor().getId()));
        }
    }

    @Nested
    class Mansione {

        @Test
        void bloccataSenzaTicket() {
            Graph g = fixtures.graph();
            g.slot().setStatus(JobSlotStatus.BLOCCATA);
            assertViolates("ck_job_slot_blocked", () -> jobSlots.saveAndFlush(g.slot()));
        }

        @Test
        void ticketSuMansioneLibera() {
            Graph g = fixtures.graph();
            Ticket t = fixtures.ticket(g);
            g.slot().setBlockedByTicket(t);
            assertViolates("ck_job_slot_blocked", () -> jobSlots.saveAndFlush(g.slot()));
        }

        @Test
        void unTicketBloccaAlMassimoUnaMansione() {
            Graph g = fixtures.graph();
            Ticket t = fixtures.ticket(g);
            g.slot().blockFor(t);
            jobSlots.saveAndFlush(g.slot());
            JobSlot second = fixtures.slot(g);
            second.blockFor(t);
            assertViolates("uq_job_slot_blocked_by_ticket", () -> jobSlots.saveAndFlush(second));
        }

        @Test
        void dueAssegnazioniDelloStessoTipoSullaMansione() {
            Graph g = fixtures.graph();
            InternshipType type = internshipTypes.findById(TestEntities.EXTRACURRICULAR_ID).orElseThrow();
            Ticket first = fixtures.ticket(g);
            first.setInternshipType(type);
            g.slot().blockFor(first);
            tickets.saveAndFlush(first);
            jobSlots.saveAndFlush(g.slot());
            Ticket second = fixtures.ticket(g);
            second.setInternshipType(type);
            second.setJobSlot(g.slot());
            second.setJobSlotHeld(true);
            assertViolates("uq_ticket_job_slot_internship_type", () -> tickets.saveAndFlush(second));
        }

        @Test
        void dueAssegnazioniDiTipiDiversiSullaMansione() {
            Graph g = fixtures.graph();
            Ticket first = fixtures.ticket(g);
            first.setInternshipType(internshipTypes.findById(TestEntities.EXTRACURRICULAR_ID).orElseThrow());
            g.slot().blockFor(first);
            tickets.saveAndFlush(first);
            Ticket second = fixtures.ticket(g);
            second.setInternshipType(internshipTypes.findById(TestEntities.INCLUSION_ID).orElseThrow());
            second.setJobSlot(g.slot());
            second.setJobSlotHeld(true);
            assertThatCode(() -> tickets.saveAndFlush(second)).doesNotThrowAnyException();
        }

        @Test
        void assegnazioneSenzaMansione() {
            Ticket t = fixtures.ticket(fixtures.graph());
            assertViolates("ck_ticket_job_slot_held",
                    () -> jdbc.update("UPDATE ticket SET job_slot_held = true WHERE id = ?", t.getId()));
        }

        @Test
        void tipoDiTirocinioInesistente() {
            Ticket t = fixtures.ticket(fixtures.graph());
            assertViolates("fk_ticket_internship_type",
                    () -> jdbc.update("UPDATE ticket SET internship_type_id = 1 WHERE id = ?", t.getId()));
        }

        @Test
        void bloccoESblocco() {
            Graph g = fixtures.graph();
            Ticket t = fixtures.ticket(g);
            g.slot().blockFor(t);
            jobSlots.saveAndFlush(g.slot());
            g.slot().release();
            jobSlots.saveAndFlush(g.slot());
            assertThat(jobSlots.findByBlockedByTicketId(t.getId())).isEmpty();
        }
    }

    @Nested
    class Tirocinio {

        private Internship internship() {
            Graph g = fixtures.graph();
            return new Internship(tickets.saveAndFlush(ticket(g.tutor(), g.project(), g.beneficiary(), g.category())));
        }

        @Test
        void unaSolaSchedaPerSegnalazione() {
            Internship first = internships.saveAndFlush(internship());
            assertViolates("uq_internship_ticket", () -> internships.saveAndFlush(new Internship(first.getTicket())));
        }

        @Test
        void fineAnterioreAllInizio() {
            Internship i = internship();
            i.setStartDate(LocalDate.of(2027, 1, 10));
            i.setExpectedEndDate(LocalDate.of(2027, 1, 9));
            assertViolates("ck_internship_dates", () -> internships.saveAndFlush(i));
        }

        @Test
        void fasceOrarieSovrapposte() {
            Internship i = internship();
            i.setSecondSlotStart(LocalTime.of(12, 0));
            assertViolates("ck_internship_slots", () -> internships.saveAndFlush(i));
        }

        @Test
        void giornoDellaGrigliaRipetuto() {
            Internship i = internship();
            i.addScheduleDay(1, true, false, null);
            i.addScheduleDay(1, false, true, null);
            assertViolates("uq_internship_schedule_day", () -> internships.saveAndFlush(i));
        }

        @Test
        void giornoDellaGrigliaInesistente() {
            Internship i = internship();
            i.addScheduleDay(8, true, false, null);
            assertViolates("ck_internship_schedule_day_dow", () -> internships.saveAndFlush(i));
        }

        @Test
        void avvisiDiFineTirocinio_faseFuoriIntervallo() {
            Internship i = internships.saveAndFlush(internship());
            assertViolates("ck_internship_end_reminder_stage", () -> internships.markEndReminder(i.getId(),
                    LocalDate.of(2026, 12, 10), 5));
        }

        @Test
        void avvisiDiFineTirocinio_faseSenzaData() {
            Internship i = internships.saveAndFlush(internship());
            assertViolates("ck_internship_end_reminder_for", () -> internships.markEndReminder(i.getId(), null, 1));
        }

        @Test
        void giornoDellaGrigliaSenzaFasce() {
            Internship i = internship();
            i.addScheduleDay(1, false, false, null);
            assertViolates("ck_internship_schedule_day_slot", () -> internships.saveAndFlush(i));
        }

        @Test
        void giornoDellaGrigliaSenzaMinuti() {
            Internship i = internship();
            i.addScheduleDay(1, true, false, 0);
            assertViolates("ck_internship_schedule_day_minutes", () -> internships.saveAndFlush(i));
        }

        // colonne della persona vuote dal censimento (US-208, V71): restano per la release precedente, con i vincoli
        @Test
        void numeroCivicoVuoto() {
            Long id = internships.saveAndFlush(internship()).getId();
            assertViolates("ck_internship_residence_street_number", () -> jdbc.update(
                    "UPDATE internship SET residence_street_number = '  ' WHERE id = ?", id));
        }

        @ParameterizedTest
        @CsvSource({
            "site_municipality_id, fk_internship_site_municipality",
            "residence_municipality_id, fk_internship_residence_municipality",
        })
        void comuneInesistente(String column, String constraint) {
            Long id = internships.saveAndFlush(internship()).getId();
            assertViolates(constraint,
                    () -> jdbc.update("UPDATE internship SET " + column + " = 1 WHERE id = ?", id));
        }

        @Test
        void comuneDellaSedeOperativaInesistente() {
            Long id = fixtures.graph().company().getId();
            assertViolates("fk_company_operating_municipality",
                    () -> jdbc.update("UPDATE company SET operating_municipality_id = 1 WHERE id = ?", id));
        }

        @Test
        void comuneDellaSedeLegaleInesistente() {
            Long id = fixtures.graph().company().getId();
            assertViolates("fk_company_legal_municipality",
                    () -> jdbc.update("UPDATE company SET legal_municipality_id = 1 WHERE id = ?", id));
        }

        @Test
        void codiceFiscaleFuoriFormato() {
            Long id = internships.saveAndFlush(internship()).getId();
            assertViolates("ck_internship_fiscal_code", () -> jdbc.update(
                    "UPDATE internship SET fiscal_code = 'rssmra85t10a562s' WHERE id = ?", id));
        }

        @Test
        void tutorAziendaleSenzaNome() {
            Internship i = internship();
            i.addCompanyTutor("  ", null, null);
            assertViolates("ck_internship_company_tutor_name", () -> internships.saveAndFlush(i));
        }

        @Test
        void ruoloDelTutorAziendaleVuoto() {
            Internship i = internship();
            i.addCompanyTutor("Anna Verdi", "  ", null);
            assertViolates("ck_internship_company_tutor_role", () -> internships.saveAndFlush(i));
        }

        @Test
        void numeroDellaConvenzioneVuoto() {
            Internship i = internship();
            i.setAgreementNumber("  ");
            assertViolates("ck_internship_agreement_number", () -> internships.saveAndFlush(i));
        }

        @Test
        void progettoFormativoConFinePrimaDellInizio() {
            Internship i = internship();
            i.addTrainingProject(LocalDate.of(2027, 3, 1), LocalDate.of(2027, 2, 28), "Cuoco", null);
            assertViolates("ck_internship_training_project_dates", () -> internships.saveAndFlush(i));
        }

        @Test
        void progettoFormativoSenzaMansione() {
            Internship i = internship();
            i.addTrainingProject(LocalDate.of(2026, 12, 1), LocalDate.of(2027, 2, 28), " ", null);
            assertViolates("ck_internship_training_project_job_title", () -> internships.saveAndFlush(i));
        }

        @Test
        void progettoFormativoConDettaglioVuoto() {
            Internship i = internship();
            i.addTrainingProject(LocalDate.of(2026, 12, 1), LocalDate.of(2027, 2, 28), "Cuoco", "  ");
            assertViolates("ck_internship_training_project_job_details", () -> internships.saveAndFlush(i));
        }

        @Test
        void progettiFormativiSovrapposti_ancheDiUnGiorno() {
            Internship i = internship();
            i.addTrainingProject(LocalDate.of(2026, 12, 1), LocalDate.of(2027, 2, 28), "Aiuto cuoco", null);
            i.addTrainingProject(LocalDate.of(2027, 2, 28), LocalDate.of(2027, 5, 31), "Cuoco", null);
            assertViolates("ex_internship_training_project_overlap", () -> internships.saveAndFlush(i));
        }

        /** Proroga dal 15/06 al 30/09/2027 (US-1012), con le date indicate se diverse. */
        private InternshipExtension extension(Internship i, String number, LocalDate from, LocalDate to) {
            return i.addExtension(number, LocalDate.of(2027, 6, 1), LocalDate.of(2027, 6, 10), from, to);
        }

        @Test
        void prorogaConFinePrimaDellInizio() {
            Internship i = internship();
            extension(i, "2027/200", LocalDate.of(2027, 9, 30), LocalDate.of(2027, 6, 15));
            assertViolates("ck_internship_extension_dates", () -> internships.saveAndFlush(i));
        }

        @Test
        void prorogaSenzaNumero() {
            Internship i = internship();
            extension(i, "  ", LocalDate.of(2027, 6, 15), LocalDate.of(2027, 9, 30));
            assertViolates("ck_internship_extension_agreement_number", () -> internships.saveAndFlush(i));
        }

        @Test
        void prorogheSovrapposte_ancheDiUnGiorno() {
            Internship i = internship();
            extension(i, "2027/200", LocalDate.of(2027, 6, 15), LocalDate.of(2027, 9, 30));
            extension(i, "2027/300", LocalDate.of(2027, 9, 30), LocalDate.of(2027, 12, 31));
            assertViolates("ex_internship_extension_overlap", () -> internships.saveAndFlush(i));
        }

        @Test
        void progettoConLaProrogaDiUnAltroTirocinio() {
            Internship other = internship();
            InternshipExtension foreign = extension(other, "2027/200", LocalDate.of(2027, 6, 15),
                    LocalDate.of(2027, 9, 30));
            internships.saveAndFlush(other);
            Internship i = internships.saveAndFlush(internship());
            i.addTrainingProject(foreign, LocalDate.of(2027, 6, 15), LocalDate.of(2027, 9, 30), "Cuoco", null);
            assertViolates("fk_internship_training_project_extension", () -> internships.saveAndFlush(i));
        }

        @Test
        void sospensioneConFinePrimaDellInizio() {
            Internship i = internship();
            i.addSuspension(LocalDate.of(2027, 1, 6), LocalDate.of(2027, 1, 5));
            assertViolates("ck_internship_suspension_dates", () -> internships.saveAndFlush(i));
        }

        @Test
        void sospensioniSovrapposte() {
            Internship i = internship();
            i.addSuspension(LocalDate.of(2026, 12, 22), LocalDate.of(2027, 1, 6));
            i.addSuspension(LocalDate.of(2027, 1, 6), LocalDate.of(2027, 1, 10));
            assertViolates("ex_internship_suspension_overlap", () -> internships.saveAndFlush(i));
        }

        @Test
        void sospensioniContigueEdiAltriTirociniAmmesse() {
            Internship i = internship();
            i.addSuspension(LocalDate.of(2026, 12, 22), LocalDate.of(2027, 1, 6));
            i.addSuspension(LocalDate.of(2027, 1, 7), LocalDate.of(2027, 1, 10));
            internships.saveAndFlush(i);
            Internship other = internship();
            other.addSuspension(LocalDate.of(2026, 12, 22), LocalDate.of(2027, 1, 6));

            assertThat(internships.saveAndFlush(other).getSuspensions()).hasSize(1);
        }

        @Test
        void codiceAtecoSceltoNonCancellabile() {
            Internship i = internship();
            CompanyAtecoCode code = atecoCodes.saveAndFlush(new CompanyAtecoCode(fixtures.graph().company(), "56.10.11",
                    null));
            i.setAtecoCode(code);
            internships.saveAndFlush(i);
            // direttamente nel database: Hibernate fermerebbe prima la cancellazione di un'entità referenziata
            assertViolates("fk_internship_ateco_code",
                    () -> jdbc.update("DELETE FROM company_ateco_code WHERE id = ?", code.getId()));
        }
    }

    @Nested
    class Bacheca {

        @Test
        void unSoloPostAttivoPerMansione() {
            Graph g = fixtures.graph();
            BoardPost published = boardPost(g.slot());
            published.setStatus(BoardPostStatus.PUBLISHED);
            published.setPublishedAt(Instant.now());
            boardPosts.saveAndFlush(published);
            assertViolates("uq_board_post_active_job_slot", () -> boardPosts.saveAndFlush(boardPost(g.slot())));
        }

        @Test
        void dopoLArchiviazioneSiPuoRipubblicare() {
            Graph g = fixtures.graph();
            BoardPost first = boardPosts.saveAndFlush(boardPost(g.slot()));
            first.setStatus(BoardPostStatus.ARCHIVED);
            boardPosts.saveAndFlush(first);
            assertThat(boardPosts.saveAndFlush(boardPost(g.slot())).getNumber()).isGreaterThan(first.getNumber());
        }

        @Test
        void pubblicatoSenzaData() {
            Graph g = fixtures.graph();
            BoardPost post = boardPost(g.slot());
            post.setStatus(BoardPostStatus.PUBLISHED);
            assertViolates("ck_board_post_published", () -> boardPosts.saveAndFlush(post));
        }

        @Test
        void resoPubblicoConProgetto() {
            Graph g = fixtures.graph();
            BoardPost post = boardPost(g.slot());
            post.setProject(g.project());
            post.setMadePublicAt(Instant.now());
            assertViolates("ck_board_post_made_public", () -> boardPosts.saveAndFlush(post));
        }

        @Test
        void etaMinimaSuperioreAllaMassima() {
            Graph g = fixtures.graph();
            BoardPost post = boardPost(g.slot());
            post.setAgeMin(30);
            post.setAgeMax(18);
            assertViolates("ck_board_post_age_range", () -> boardPosts.saveAndFlush(post));
        }

        @Test
        void oreSettimanaliNonPositive() {
            Graph g = fixtures.graph();
            BoardPost post = boardPost(g.slot());
            post.setWeeklyHours(0);
            assertViolates("ck_board_post_weekly_hours", () -> boardPosts.saveAndFlush(post));
        }

        @Test
        void durataNonPositiva() {
            Graph g = fixtures.graph();
            BoardPost post = boardPost(g.slot());
            post.setDurationMonths(0);
            assertViolates("ck_board_post_duration", () -> boardPosts.saveAndFlush(post));
        }
    }

    @Nested
    class Beneficiario {

        @Test
        void patenteDichiarataSenzaTipi() {
            Graph g = fixtures.graph();
            assertViolates("ck_beneficiary_driving_license", () -> jdbc.update(
                    "UPDATE beneficiary SET has_driving_license = true, license_types = '{}' WHERE id = ?",
                    g.beneficiary().getId()));
        }

        @Test
        void patenteNonIndicataConITipi() {
            Graph g = fixtures.graph();
            assertViolates("ck_beneficiary_driving_license", () -> jdbc.update(
                    "UPDATE beneficiary SET has_driving_license = NULL, license_types = '{B}' WHERE id = ?",
                    g.beneficiary().getId()));
        }

        @Test
        void tipiDiPatenteCoerenti() {
            Graph g = fixtures.graph();
            g.beneficiary().setLicenseTypes(LicenseType.B, LicenseType.CQC);
            beneficiaries.saveAndFlush(g.beneficiary());
            assertThat(g.beneficiary().getHasDrivingLicense()).isTrue();
        }

        /** Al censimento zona, patente, mezzo proprio e L. 68/99 possono mancare (US-208, PO 11/12). */
        @Test
        void datiDelCallCenterNonIndicati() {
            Graph g = fixtures.graph();
            g.beneficiary().setResidenceZone(null);
            g.beneficiary().clearDrivingLicense();
            g.beneficiary().setHasVehicle(null);
            g.beneficiary().setHasLaw68(null);
            beneficiaries.saveAndFlush(g.beneficiary());
            assertThat(jdbc.queryForObject("SELECT residence_zone_id IS NULL AND has_driving_license IS NULL"
                    + " AND has_vehicle IS NULL AND has_law68 IS NULL FROM beneficiary WHERE id = ?", Boolean.class,
                    g.beneficiary().getId())).isTrue();
        }

        @Test
        void annoDiversoDallaDataDiNascita() {
            Graph g = fixtures.graph();
            assertViolates("ck_beneficiary_birth_year_date", () -> jdbc.update(
                    "UPDATE beneficiary SET birth_date = DATE '1985-12-10', birth_year = 1990 WHERE id = ?",
                    g.beneficiary().getId()));
        }

        @ParameterizedTest
        @CsvSource({
            "birth_place, ck_beneficiary_birth_place",
            "residence_street, ck_beneficiary_residence_street",
            "residence_street_number, ck_beneficiary_residence_street_number",
        })
        void testoVuoto(String column, String constraint) {
            Graph g = fixtures.graph();
            assertViolates(constraint, () -> jdbc.update(
                    "UPDATE beneficiary SET " + column + " = '  ' WHERE id = ?", g.beneficiary().getId()));
        }

        @Test
        void comuneDellaResidenzaInesistente() {
            Graph g = fixtures.graph();
            assertViolates("fk_beneficiary_residence_municipality", () -> jdbc.update(
                    "UPDATE beneficiary SET residence_municipality_id = 1 WHERE id = ?", g.beneficiary().getId()));
        }

        @Test
        void tipoDiPatenteEstraneo() {
            Graph g = fixtures.graph();
            assertViolates("ck_beneficiary_license_types", () -> jdbc.update(
                    "UPDATE beneficiary SET license_types = '{B,Z9}', has_driving_license = true WHERE id = ?",
                    g.beneficiary().getId()));
        }

        @Test
        void contenutoDelFileVuoto() {
            jdbc.update("INSERT INTO stored_file (id, original_name, content_type, size_bytes, checksum_sha256, storage_key,"
                    + " created_at, created_by, updated_at, updated_by) VALUES (1, 'cv.pdf', 'application/pdf', 0, ?, 'db:t',"
                    + " now(), 't', now(), 't')", "0".repeat(64));
            assertViolates("ck_stored_file_content_size", () -> jdbc.update(
                    "INSERT INTO stored_file_content (file_id, content) VALUES (1, ''::bytea)"));
        }

        @Test
        void motivoPerTenereIDatiVuoto() {
            Graph g = fixtures.graph();
            assertViolates("ck_beneficiary_kept_reason", () -> jdbc.update(
                    "UPDATE beneficiary SET kept_reason = '  ' WHERE id = ?", g.beneficiary().getId()));
        }

        @Test
        void daAnonimizzareMaGiaTenutoOAnonimizzato() {
            Graph g = fixtures.graph();
            assertViolates("ck_beneficiary_retention", () -> jdbc.update(
                    "UPDATE beneficiary SET anonymization_due_since = now(), kept_reason = 'progetto in corso' WHERE id = ?",
                    g.beneficiary().getId()));
            assertViolates("ck_beneficiary_retention", () -> jdbc.update(
                    "UPDATE beneficiary SET anonymization_due_since = now(), anonymized_at = now() WHERE id = ?",
                    g.beneficiary().getId()));
        }

        @Test
        void nazionalitaNonIso() {
            Graph g = fixtures.graph();
            g.beneficiary().setNationality("it");
            assertViolates("ck_beneficiary_nationality", () -> beneficiaries.saveAndFlush(g.beneficiary()));
        }

        @Test
        void nomeObbligatorioSeNonAnonimizzato() {
            Graph g = fixtures.graph();
            g.beneficiary().setFirstName(null);
            assertViolates("ck_beneficiary_name", () -> beneficiaries.saveAndFlush(g.beneficiary()));
        }

        @Test
        void anonimizzatoSenzaNomeEAmmesso() {
            Graph g = fixtures.graph();
            g.beneficiary().setFirstName(null);
            g.beneficiary().setLastName(null);
            g.beneficiary().setAnonymizedAt(Instant.now());
            beneficiaries.saveAndFlush(g.beneficiary());
            assertThat(g.beneficiary().getAnonymizedAt()).isNotNull();
        }

        @Test
        void livelloLinguisticoNonValido() {
            Graph g = fixtures.graph();
            assertViolates("ck_beneficiary_language_level", () -> jdbc.update(
                    "INSERT INTO beneficiary_language (id, beneficiary_id, language, level, created_at, created_by, updated_at, updated_by)"
                            + " VALUES (1, ?, 'it', 'B3', now(), 't', now(), 't')",
                    g.beneficiary().getId()));
        }

        @Test
        void linguaDuplicata() {
            Graph g = fixtures.graph();
            g.beneficiary().addLanguage(new BeneficiaryLanguage("it", LanguageLevel.C2));
            g.beneficiary().addLanguage(new BeneficiaryLanguage("it", LanguageLevel.B1));
            assertViolates("uq_beneficiary_language", () -> beneficiaries.saveAndFlush(g.beneficiary()));
        }
    }

    @Nested
    class AuditTrail {

        private Long registerEvent() {
            Graph g = fixtures.graph();
            CompanyAuditEvent event = auditEvents.save(
                    new CompanyAuditEvent(g.company(), null, "TIROCINIO_CONCLUSO", Map.of("assunto", true)));
            em.flush();
            return event.getId();
        }

        @Test
        void eventoRegistratoEConsultabile() {
            Long id = registerEvent();
            em.clear();
            assertThat(auditEvents.findById(id)).get()
                    .extracting(CompanyAuditEvent::getEventType).isEqualTo("TIROCINIO_CONCLUSO");
        }

        @Test
        void modificaRifiutata() {
            Long id = registerEvent();
            assertViolates("company_audit_event è in sola aggiunta",
                    () -> jdbc.update("UPDATE company_audit_event SET event_type = 'MANOMESSO' WHERE id = ?", id));
        }

        @Test
        void cancellazioneRifiutata() {
            Long id = registerEvent();
            assertViolates("company_audit_event è in sola aggiunta",
                    () -> jdbc.update("DELETE FROM company_audit_event WHERE id = ?", id));
        }

        @Test
        void svuotamentoRifiutato() {
            registerEvent();
            assertViolates("company_audit_event è in sola aggiunta",
                    () -> jdbc.execute("TRUNCATE company_audit_event"));
        }
    }

    @Nested
    class DiarioNote {

        private Long addNote() {
            CompanyNote note = companyNotes.save(new CompanyNote(fixtures.graph().company(), "Nota di prova"));
            em.flush();
            return note.getId();
        }

        @Test
        void testoVuoto() {
            Long companyId = fixtures.graph().company().getId();
            assertViolates("ck_company_note_text", () -> jdbc.update(
                    "INSERT INTO company_note (id, company_id, text, created_at, created_by) VALUES (1, ?, '   ', now(), 'test')",
                    companyId));
        }

        @Test
        void modificaRifiutata() {
            Long id = addNote();
            assertViolates("company_note è in sola aggiunta",
                    () -> jdbc.update("UPDATE company_note SET text = 'manomessa' WHERE id = ?", id));
        }

        @Test
        void cancellazioneRifiutata() {
            Long id = addNote();
            assertViolates("company_note è in sola aggiunta", () -> jdbc.update("DELETE FROM company_note WHERE id = ?", id));
        }

        @Test
        void svuotamentoRifiutato() {
            addNote();
            assertViolates("company_note è in sola aggiunta", () -> jdbc.execute("TRUNCATE company_note"));
        }
    }

    @Nested
    class ReportDiRestituzione {

        private Ticket newTicket() {
            Graph g = fixtures.graph();
            return tickets.saveAndFlush(ticket(g.tutor(), g.project(), g.beneficiary(), g.category()));
        }

        private ClosureReport report(Ticket ticket, int companySatisfaction) {
            return new ClosureReport(ticket, LocalDate.of(2027, 5, 31), null, null, (short) companySatisfaction,
                    (short) 4, "Obiettivi raggiunti", null, hiringFormulas.findByActiveTrueOrderByNameAsc().getFirst(),
                    null, true, null);
        }

        private Long addReport() {
            return closureReports.saveAndFlush(report(newTicket(), 5)).getId();
        }

        @Test
        void soddisfazioneFuoriScala() {
            assertViolates("ck_closure_report_company_satisfaction",
                    () -> closureReports.saveAndFlush(report(newTicket(), 6)));
        }

        @Test
        void assuntoConIlMotivoInveceDellaFormula() {
            Long ticketId = newTicket().getId();
            assertViolates("ck_closure_report_outcome", () -> jdbc.update("""
                    INSERT INTO closure_report (id, ticket_id, company_satisfaction, beneficiary_satisfaction, hired,
                        no_hire_reason_id, job_slot_still_available, created_at, created_by)
                    VALUES (1, ?, 3, 3, true, 893700000000000301, false, now(), 'test')""", ticketId));
        }

        @Test
        void valutazioneDellAzienda_votoFuoriScala() {
            Long ticketId = newTicket().getId();
            assertViolates("ck_closure_report_company_welcome", () -> jdbc.update("""
                    INSERT INTO closure_report (id, ticket_id, company_satisfaction, beneficiary_satisfaction, hired,
                        no_hire_reason_id, job_slot_still_available, created_at, created_by, company_id,
                        company_interaction, company_welcome, company_training)
                    VALUES (1, ?, 3, 3, false, 893700000000000301, false, now(), 'test',
                        (SELECT id FROM company LIMIT 1), 4, 6, 4)""", ticketId));
        }

        @Test
        void valutazioneDellAzienda_votiIncompletiOSenzaAzienda() {
            Long ticketId = newTicket().getId();
            companies.saveAndFlush(company(DomainFixtures.vatCode()));
            assertViolates("ck_closure_report_company_review", () -> jdbc.update("""
                    INSERT INTO closure_report (id, ticket_id, company_satisfaction, beneficiary_satisfaction, hired,
                        no_hire_reason_id, job_slot_still_available, created_at, created_by, company_id,
                        company_interaction, company_welcome)
                    VALUES (1, ?, 3, 3, false, 893700000000000301, false, now(), 'test',
                        (SELECT id FROM company LIMIT 1), 4, 4)""", ticketId));
            assertViolates("ck_closure_report_company_review", () -> jdbc.update("""
                    INSERT INTO closure_report (id, ticket_id, company_satisfaction, beneficiary_satisfaction, hired,
                        no_hire_reason_id, job_slot_still_available, created_at, created_by,
                        company_interaction, company_welcome, company_training)
                    VALUES (2, ?, 3, 3, false, 893700000000000301, false, now(), 'test', 4, 4, 4)""", ticketId));
        }

        @Test
        void valutazioneDellAzienda_notaVuota() {
            Long ticketId = newTicket().getId();
            companies.saveAndFlush(company(DomainFixtures.vatCode()));
            assertViolates("ck_closure_report_company_review_note", () -> jdbc.update("""
                    INSERT INTO closure_report (id, ticket_id, company_satisfaction, beneficiary_satisfaction, hired,
                        no_hire_reason_id, job_slot_still_available, created_at, created_by, company_id,
                        company_interaction, company_welcome, company_training, company_review_note)
                    VALUES (1, ?, 3, 3, false, 893700000000000301, false, now(), 'test',
                        (SELECT id FROM company LIMIT 1), 4, 4, 4, '  ')""", ticketId));
        }

        @Test
        void testoVuoto() {
            Long ticketId = newTicket().getId();
            assertViolates("ck_closure_report_objectives", () -> jdbc.update("""
                    INSERT INTO closure_report (id, ticket_id, company_satisfaction, beneficiary_satisfaction,
                        objectives, hired, no_hire_reason_id, job_slot_still_available, created_at, created_by)
                    VALUES (1, ?, 3, 3, '   ', false, 893700000000000301, false, now(), 'test')""", ticketId));
        }

        @Test
        void senzaFineEffettiva_comeIReportDiPrimaELaReleasePrecedente() {
            // A16: la colonna resta facoltativa nel database; l'obbligo è nel servizio (US-1009, D2)
            Long ticketId = newTicket().getId();
            jdbc.update("""
                    INSERT INTO closure_report (id, ticket_id, company_satisfaction, beneficiary_satisfaction, hired,
                        no_hire_reason_id, job_slot_still_available, created_at, created_by)
                    VALUES (1, ?, 3, 3, false, 893700000000000301, false, now(), 'test')""", ticketId);
            assertThat(closureReports.findByTicketId(ticketId)).get()
                    .extracting(ClosureReport::getActualEndDate).isNull();
        }

        @Test
        void descrizioneDellInterruzioneVuota() {
            Long ticketId = newTicket().getId();
            assertViolates("ck_closure_report_interruption_details", () -> jdbc.update("""
                    INSERT INTO closure_report (id, ticket_id, company_satisfaction, beneficiary_satisfaction, hired,
                        no_hire_reason_id, job_slot_still_available, interruption_details, created_at, created_by)
                    VALUES (3, ?, 3, 3, false, 893700000000000301, false, '   ', now(), 'test')""", ticketId));
        }

        @Test
        void motivoDiChiusuraInesistente() {
            assertViolates("fk_closure_report_closure_reason", () -> jdbc.update("""
                    INSERT INTO closure_report (id, ticket_id, company_satisfaction, beneficiary_satisfaction, hired,
                        no_hire_reason_id, job_slot_still_available, closure_reason_id, created_at, created_by)
                    VALUES (2, ?, 3, 3, false, 893700000000000301, false, 1, now(), 'test')""", newTicket().getId()));
        }

        @Test
        void unSoloReportPerSegnalazione() {
            Ticket t = newTicket();
            closureReports.saveAndFlush(report(t, 5));
            assertViolates("uq_closure_report_ticket", () -> closureReports.saveAndFlush(report(t, 4)));
        }

        @Test
        void modificaRifiutata() {
            Long id = addReport();
            assertViolates("closure_report non si modifica dopo l'invio",
                    () -> jdbc.update("UPDATE closure_report SET company_satisfaction = 1 WHERE id = ?", id));
        }

        @Test
        void cancellazioneRifiutata() {
            Long id = addReport();
            assertViolates("closure_report non si modifica dopo l'invio",
                    () -> jdbc.update("DELETE FROM closure_report WHERE id = ?", id));
        }

        @Test
        void svuotamentoRifiutato() {
            addReport();
            assertViolates("closure_report non si modifica dopo l'invio", () -> jdbc.execute("TRUNCATE closure_report"));
        }
    }

    @Nested
    class RichiesteDiContatto {

        private DomainFixtures.Graph g;

        @BeforeEach
        void graph() {
            g = fixtures.graph();
        }

        /** Una richiesta scritta direttamente nel database, per provarne i vincoli (US-507). */
        private void insert(long id, Long number, Long companyId, String name, Long zoneId, String status,
                Long operatorId) {
            jdbc.update("""
                    INSERT INTO contact_request (id, number, requested_by_id, company_id, company_name, zone_id, status,
                        assigned_operator_id, taken_at, created_at, created_by, updated_at, updated_by)
                    VALUES (?, coalesce(?, nextval('contact_request_number_seq')), ?, ?, ?, ?, ?, ?,
                        CASE WHEN ?::bigint IS NOT NULL THEN now() END, now(), 'test', now(), 'test')
                    """, id, number, g.tutor().getId(), companyId, name, zoneId, status, operatorId, operatorId);
        }

        @Test
        void nomeEZona_lAziendaDellAnagraficaSoloSeCollegata() {
            insert(1, null, null, "Officina del Ponte", g.zone().getId(), "APERTA", null);
            // con l'azienda dell'anagrafica, che l'operatore collega alla chiusura (US-512)
            insert(2, null, g.company().getId(), "Bar Centrale", g.zone().getId(), "IN_CARICO", g.tutor().getId());
            assertThat(jdbc.queryForObject("SELECT count(*) FROM contact_request", Long.class)).isEqualTo(2);
        }

        @Test
        void senzaNome() {
            assertViolates("company_name", () -> insert(1, null, null, null, g.zone().getId(), "APERTA", null));
        }

        @Test
        void nomeVuoto() {
            assertViolates("ck_contact_request_company_name",
                    () -> insert(1, null, null, "  ", g.zone().getId(), "APERTA", null));
        }

        @Test
        void senzaZona() {
            assertViolates("zone_id", () -> insert(1, null, null, "Officina", null, "APERTA", null));
        }

        @Test
        void statoSconosciuto() {
            assertViolates("ck_contact_request_status",
                    () -> insert(1, null, null, "Officina", g.zone().getId(), "SCONOSCIUTO", g.tutor().getId()));
        }

        @Test
        void inCaricoSenzaOperatore() {
            assertViolates("ck_contact_request_assigned",
                    () -> insert(1, null, null, "Officina", g.zone().getId(), "IN_CARICO", null));
        }

        @Test
        void apertaConOperatore() {
            assertViolates("ck_contact_request_assigned",
                    () -> insert(1, null, null, "Officina", g.zone().getId(), "APERTA", g.tutor().getId()));
        }

        @Test
        void numeroDuplicato() {
            insert(1, 90507L, null, "Officina", g.zone().getId(), "APERTA", null);
            assertViolates("uq_contact_request_number",
                    () -> insert(2, 90507L, null, "Bar", g.zone().getId(), "APERTA", null));
        }

        @Test
        void zonaInesistente() {
            assertViolates("fk_contact_request_zone", () -> insert(1, null, null, "Bar", -5L, "APERTA", null));
        }

        @Test
        void chiusaSenzaEsito() {
            assertViolates("ck_contact_request_closed",
                    () -> insert(1, null, null, "Bar", g.zone().getId(), "CHIUSA", g.tutor().getId()));
        }

        @Test
        void chiusaConEsitoENota() {
            insert(1, null, null, "Bar", g.zone().getId(), "IN_CARICO", g.tutor().getId());
            jdbc.update("UPDATE contact_request SET status = 'CHIUSA', outcome = 'DISPONIBILE', closing_note = 'Ok',"
                    + " closed_at = now() WHERE id = 1");
            assertViolates("ck_contact_request_closed", () -> jdbc.update(
                    "UPDATE contact_request SET closing_note = '  ' WHERE id = 1"));
        }

        @Test
        void esitoSconosciuto() {
            insert(1, null, null, "Bar", g.zone().getId(), "IN_CARICO", g.tutor().getId());
            assertViolates("ck_contact_request_outcome", () -> jdbc.update(
                    "UPDATE contact_request SET status = 'CHIUSA', outcome = 'FORSE', closing_note = 'Ok',"
                            + " closed_at = now() WHERE id = 1"));
        }

        @Test
        void esitoDelTentativo() {
            insert(1, null, null, "Bar", g.zone().getId(), "IN_CARICO", g.tutor().getId());
            assertViolates("ck_contact_request_attempt_outcome", () -> jdbc.update(
                    "INSERT INTO contact_request_attempt (id, contact_request_id, attempt_date, outcome, created_at,"
                            + " created_by) VALUES (1, 1, current_date, 'FORSE', now(), 'test')"));
        }

        @Test
        void avvisoVersoUnaRichiestaInesistente() {
            assertViolates("fk_notification_contact_request", () -> jdbc.update(
                    "INSERT INTO notification (id, recipient_id, type, contact_request_id, created_at, created_by)"
                            + " VALUES (1, ?, 'CONTACT_REQUEST_CLOSED', -5, now(), 'test')", g.tutor().getId()));
        }
    }

    @Nested
    class Notifiche {

        @Test
        void tipoNonValido() {
            Long userId = fixtures.graph().tutor().getId();
            assertViolates("ck_notification_type", () -> jdbc.update(
                    "INSERT INTO notification (id, recipient_id, type, created_at, created_by)"
                            + " VALUES (1, ?, 'tipo non valido', now(), 'test')", userId));
        }

        @Test
        void aziendaInesistente() {
            Long userId = fixtures.graph().tutor().getId();
            assertViolates("fk_notification_company", () -> jdbc.update(
                    "INSERT INTO notification (id, recipient_id, type, company_id, created_at, created_by)"
                            + " VALUES (1, ?, 'TRAINING_SHIP_PROPOSED', -5, now(), 'test')", userId));
        }

        @Test
        void presaInCaricoInesistente() {
            Long userId = fixtures.graph().tutor().getId();
            assertViolates("fk_notification_tutoring", () -> jdbc.update(
                    "INSERT INTO notification (id, recipient_id, type, tutoring_id, created_at, created_by)"
                            + " VALUES (1, ?, 'TUTORING_TRANSFERRED', -5, now(), 'test')", userId));
        }
    }

    @Nested
    class Calendario {

        @Test
        void unaSolaRiga() {
            assertViolates("ck_work_calendar_single_row", () -> jdbc.update(
                    "INSERT INTO work_calendar (id, patron_month, patron_day, created_at, created_by, updated_at, updated_by)"
                            + " VALUES (2, 6, 24, now(), 'test', now(), 'test')"));
        }

        @Test
        void meseDelPatronoFuoriIntervallo() {
            assertViolates("ck_work_calendar_patron_month",
                    () -> jdbc.update("UPDATE work_calendar SET patron_month = 13 WHERE id = 1"));
        }

        @Test
        void giornoDelPatronoFuoriIntervallo() {
            assertViolates("ck_work_calendar_patron_day",
                    () -> jdbc.update("UPDATE work_calendar SET patron_day = 0 WHERE id = 1"));
        }

        @Test
        void chiusuraConFinePrimaDellInizio() {
            assertViolates("ck_calendar_closure_period", () -> jdbc.update(
                    "INSERT INTO calendar_closure (id, start_date, end_date, description, created_at, created_by, updated_at, updated_by)"
                            + " VALUES (1, DATE '2026-08-21', DATE '2026-08-10', 'Ferie', now(), 'test', now(), 'test')"));
        }

        @Test
        void chiusuraSenzaDescrizione() {
            assertViolates("ck_calendar_closure_description", () -> jdbc.update(
                    "INSERT INTO calendar_closure (id, start_date, end_date, description, created_at, created_by, updated_at, updated_by)"
                            + " VALUES (1, DATE '2026-08-10', DATE '2026-08-10', '  ', now(), 'test', now(), 'test')"));
        }
    }

    @Nested
    class MansioneRitirata {

        @Test
        void mansioneBloccataNonPuoEssereRitirata() {
            Graph g = fixtures.graph();
            JobSlot slot = g.slot();
            slot.blockFor(fixtures.ticket(g));
            slot.setActive(false);
            assertViolates("ck_job_slot_active_free", () -> jobSlots.saveAndFlush(slot));
        }
    }

    @Nested
    class AuditLog {

        private Long registerEvent() {
            AuditEvent event = auditLog.save(new AuditEvent(AuditEntityType.TICKET, 42L, "SUBMIT",
                    Map.of("status", Map.of("after", "NUOVA")), "nota"));
            em.flush();
            return event.getId();
        }

        @Test
        void tipoEAzioneInMaiuscolo() {
            assertViolates("ck_audit_event_action", () -> auditLog.saveAndFlush(
                    new AuditEvent(AuditEntityType.TICKET, 42L, "submit", Map.of(), null)));
        }

        @Test
        void motivoVuotoRifiutato() {
            assertViolates("ck_audit_event_reason", () -> auditLog.saveAndFlush(
                    new AuditEvent(AuditEntityType.TICKET, 42L, "SUBMIT", Map.of(), "  ")));
        }

        @Test
        void modificaRifiutata() {
            Long id = registerEvent();
            assertViolates("audit_event è in sola aggiunta",
                    () -> jdbc.update("UPDATE audit_event SET action = 'MANOMESSO' WHERE id = ?", id));
        }

        @Test
        void cancellazioneRifiutata() {
            Long id = registerEvent();
            assertViolates("audit_event è in sola aggiunta", () -> jdbc.update("DELETE FROM audit_event WHERE id = ?", id));
        }

        @Test
        void svuotamentoRifiutato() {
            registerEvent();
            assertViolates("audit_event è in sola aggiunta", () -> jdbc.execute("TRUNCATE audit_event"));
        }
    }

    @Nested
    class CambioEmail {

        private AppUser newUser(String username) {
            return users.saveAndFlush(TestEntities.user(username, Role.TUTOR));
        }

        private EmailChangeRequest request(AppUser user, String email) {
            Instant now = Instant.parse("2026-11-05T10:00:00Z");
            return new EmailChangeRequest(user, email, "$2a$10$hash", now, now.plusSeconds(1800));
        }

        @Test
        void unaSolaRichiestaPerUtente() {
            AppUser user = newUser("email.uno");
            emailChanges.saveAndFlush(request(user, "a@example.org"));
            assertViolates("uq_email_change_request_user",
                    () -> emailChanges.saveAndFlush(request(user, "b@example.org")));
        }

        @Test
        void indirizzoNonValido() {
            assertViolates("ck_email_change_request_new_email",
                    () -> emailChanges.saveAndFlush(request(newUser("email.due"), "senza-chiocciola")));
        }

        @Test
        void tentativiOltreIlMassimo() {
            Long id = emailChanges.saveAndFlush(request(newUser("email.tre"), "c@example.org")).getId();
            assertViolates("ck_email_change_request_attempts",
                    () -> jdbc.update("UPDATE email_change_request SET attempts = 6 WHERE id = ?", id));
        }

        @Test
        void scadenzaPrimaDellInvio() {
            Long id = emailChanges.saveAndFlush(request(newUser("email.quattro"), "d@example.org")).getId();
            assertViolates("ck_email_change_request_expiry",
                    () -> jdbc.update("UPDATE email_change_request SET expires_at = sent_at WHERE id = ?", id));
        }
    }

    @Nested
    class ModelliDeiDocumenti {

        private DocumentTemplate template(String name) {
            Graph g = fixtures.graph();
            InternshipType type = internshipTypes.findByActiveTrueOrderByNameAsc().getFirst();
            StoredFile file = storedFiles.save(new StoredFile("modello.docx", "application/octet-stream", 1, "0".repeat(64),
                    "db:" + UUID.randomUUID()));
            return new DocumentTemplate(InternshipDocumentKind.CONVENZIONE, g.project(), type, null, name, file);
        }

        @Test
        void nomeVuoto() {
            DocumentTemplate t = template("  ");
            assertViolates("ck_document_template_name", () -> documentTemplates.saveAndFlush(t));
        }

        @Test
        void documentoSconosciuto() {
            Long id = documentTemplates.saveAndFlush(template("Convenzione")).getId();
            assertViolates("ck_document_template_kind", () -> jdbc.update(
                    "UPDATE document_template SET document_kind = 'LETTERA' WHERE id = ?", id));
        }

        @Test
        void stessoFileInDueModelli() {
            DocumentTemplate first = documentTemplates.saveAndFlush(template("Convenzione"));
            Long fileId = first.getFile().getId();
            Long second = documentTemplates.saveAndFlush(template("Convenzione bis")).getId();
            assertViolates("uq_document_template_file", () -> jdbc.update(
                    "UPDATE document_template SET file_id = ? WHERE id = ?", fileId, second));
        }

        @Test
        void avvisoDelProgettoVuoto() {
            Long id = fixtures.graph().project().getId();
            assertViolates("ck_project_notice_reference", () -> jdbc.update(
                    "UPDATE project SET notice_reference = '  ' WHERE id = ?", id));
        }

        @Test
        void intestazioneDelProgettoVuota() {
            Long id = fixtures.graph().project().getId();
            assertViolates("ck_project_header_line", () -> jdbc.update(
                    "UPDATE project SET header_line = '' WHERE id = ?", id));
        }

        @Test
        void promotoreDelProgettoVuoto() {
            Long id = fixtures.graph().project().getId();
            assertViolates("ck_project_promoter_not_blank", () -> jdbc.update(
                    "UPDATE project SET promoter_pec = ' ' WHERE id = ?", id));
        }

        private static final String INSERT_VARIABLE = "INSERT INTO project_variable (id, project_id, name, value, "
                + "description, created_at, created_by, updated_at, updated_by) "
                + "VALUES (?, ?, ?, ?, ?, now(), 'test', now(), 'test')";

        @Test
        void variabileRipetutaNelProgetto() {
            Long id = fixtures.graph().project().getId();
            jdbc.update(INSERT_VARIABLE, 893700000000099001L, id, "SEDE_OPERATIVA", "Via Roma 1", null);
            assertViolates("uq_project_variable_name", () -> jdbc.update(INSERT_VARIABLE, 893700000000099002L, id,
                    "SEDE_OPERATIVA", "Via Verdi 2", null));
        }

        @Test
        void nomeDellaVariabileNonValido() {
            Long id = fixtures.graph().project().getId();
            assertViolates("ck_project_variable_name", () -> jdbc.update(INSERT_VARIABLE, 893700000000099003L, id,
                    "sede operativa", "Via Roma 1", null));
        }

        @Test
        void valoreDellaVariabileVuoto() {
            Long id = fixtures.graph().project().getId();
            assertViolates("ck_project_variable_value", () -> jdbc.update(INSERT_VARIABLE, 893700000000099004L, id,
                    "ALTRA", " ", null));
        }

        @Test
        void descrizioneDellaVariabileVuota() {
            Long id = fixtures.graph().project().getId();
            assertViolates("ck_project_variable_description", () -> jdbc.update(INSERT_VARIABLE,
                    893700000000099005L, id, "ALTRA", "x", ""));
        }

        @Test
        void variabileSenzaProgetto() {
            assertViolates("fk_project_variable_project", () -> jdbc.update(INSERT_VARIABLE, 893700000000099006L,
                    -1L, "ALTRA", "x", null));
        }
    }

    /** Tutoraggio (US-1403, V64): uno solo aperto per beneficiario, chiusura non prima dell'avvio. */
    @Nested
    class Tutoraggio {

        private static final String INSERT = "INSERT INTO tutoring (id, beneficiary_id, project_id, tutor_id, "
                + "with_diary, started_at, closed_at, outcome, created_at, created_by, updated_at, updated_by) "
                + "VALUES (?, ?, ?, ?, true, now(), %s, ?, now(), 'test', now(), 'test')";

        /** Chiuso con l'esito «Concluso», aperto senza esito (US-1405). */
        private int insert(long id, Long beneficiary, Long project, Long tutor, String closedAt) {
            return insert(id, beneficiary, project, tutor, closedAt, "NULL".equals(closedAt) ? null : "CONCLUDED");
        }

        private int insert(long id, Long beneficiary, Long project, Long tutor, String closedAt, String outcome) {
            return jdbc.update(INSERT.formatted(closedAt), id, beneficiary, project, tutor, outcome);
        }

        @Test
        void dueTutoraggiAperti() {
            Graph g = fixtures.graph();
            insert(915606978083600101L, g.beneficiary().getId(), g.project().getId(), g.tutor().getId(), "NULL");
            assertViolates("uq_tutoring_open_beneficiary", () -> insert(915606978083600102L, g.beneficiary().getId(),
                    g.project().getId(), g.tutor().getId(), "NULL"));
        }

        @Test
        void unoChiusoEUnoAperto() {
            Graph g = fixtures.graph();
            insert(915606978083600103L, g.beneficiary().getId(), g.project().getId(), g.tutor().getId(),
                    "now() + interval '1 minute'");
            insert(915606978083600104L, g.beneficiary().getId(), g.project().getId(), g.tutor().getId(), "NULL");
            assertThat(jdbc.queryForObject("SELECT count(*) FROM tutoring WHERE beneficiary_id = ?", Long.class,
                    g.beneficiary().getId())).isEqualTo(2L);
        }

        @Test
        void chiusoPrimaDellAvvio() {
            Graph g = fixtures.graph();
            assertViolates("ck_tutoring_dates", () -> insert(915606978083600105L, g.beneficiary().getId(),
                    g.project().getId(), g.tutor().getId(), "now() - interval '1 day'"));
        }

        @Test
        void beneficiarioEsistente() {
            Graph g = fixtures.graph();
            assertViolates("fk_tutoring_beneficiary", () -> insert(915606978083600106L, -1L, g.project().getId(),
                    g.tutor().getId(), "NULL"));
        }

        @Test
        void progettoEsistente() {
            Graph g = fixtures.graph();
            assertViolates("fk_tutoring_project", () -> insert(915606978083600107L, g.beneficiary().getId(), -1L,
                    g.tutor().getId(), "NULL"));
        }

        @Test
        void tutorEsistente() {
            Graph g = fixtures.graph();
            assertViolates("fk_tutoring_tutor", () -> insert(915606978083600108L, g.beneficiary().getId(),
                    g.project().getId(), -1L, "NULL"));
        }

        @Test
        void esitoSconosciuto() {
            Graph g = fixtures.graph();
            assertViolates("ck_tutoring_outcome", () -> insert(915606978083600109L, g.beneficiary().getId(),
                    g.project().getId(), g.tutor().getId(), "now() + interval '1 minute'", "RINUNCIA"));
        }

        @Test
        void chiusoSenzaEsito() {
            Graph g = fixtures.graph();
            assertViolates("ck_tutoring_closed_outcome", () -> insert(915606978083600110L, g.beneficiary().getId(),
                    g.project().getId(), g.tutor().getId(), "now() + interval '1 minute'", null));
        }

        @Test
        void esitoSenzaChiusura() {
            Graph g = fixtures.graph();
            assertViolates("ck_tutoring_closed_outcome", () -> insert(915606978083600111L, g.beneficiary().getId(),
                    g.project().getId(), g.tutor().getId(), "NULL", "CONCLUDED"));
        }

        @Test
        void spostatoAUnAltroTutor() {
            Graph g = fixtures.graph();
            insert(915606978083600112L, g.beneficiary().getId(), g.project().getId(), g.tutor().getId(),
                    "now() + interval '1 minute'", "TRANSFERRED");
            assertThat(jdbc.queryForObject("SELECT outcome FROM tutoring WHERE id = 915606978083600112", String.class))
                    .isEqualTo("TRANSFERRED");
        }

        @Test
        void spostataDaUnaPresaInCaricoInesistente() {
            Graph g = fixtures.graph();
            insert(915606978083600113L, g.beneficiary().getId(), g.project().getId(), g.tutor().getId(), "NULL");
            assertViolates("fk_tutoring_transferred_from", () -> jdbc.update(
                    "UPDATE tutoring SET transferred_from_id = -1 WHERE id = 915606978083600113"));
        }

        @Test
        void spostataDueVolteDallaStessa() {
            Graph g = fixtures.graph();
            insert(915606978083600114L, g.beneficiary().getId(), g.project().getId(), g.tutor().getId(),
                    "now() + interval '1 minute'", "TRANSFERRED");
            insert(915606978083600115L, g.beneficiary().getId(), g.project().getId(), g.tutor().getId(),
                    "now() + interval '1 minute'", "TRANSFERRED");
            insert(915606978083600116L, g.beneficiary().getId(), g.project().getId(), g.tutor().getId(), "NULL");
            jdbc.update("UPDATE tutoring SET transferred_from_id = 915606978083600114 WHERE id = 915606978083600115");
            assertViolates("uq_tutoring_transferred_from", () -> jdbc.update(
                    "UPDATE tutoring SET transferred_from_id = 915606978083600114 WHERE id = 915606978083600116"));
        }
    }

    /** Diario degli incontri (US-1404): tutoraggio e tipologia esistenti, note scritte e non troppo lunghe. */
    @Nested
    class DiarioDegliIncontri {

        private static final long TUTORING = 915606978083600201L;
        /** «Pregresso», di V62. */
        private static final long PRIOR = 893700000000000541L;
        private static final String INSERT = "INSERT INTO tutoring_meeting (id, tutoring_id, meeting_date, "
                + "meeting_type_id, notes, created_at, created_by, updated_at, updated_by) "
                + "VALUES (?, ?, current_date, ?, ?, now(), 'test', now(), 'test')";

        private void tutoring() {
            Graph g = fixtures.graph();
            jdbc.update("INSERT INTO tutoring (id, beneficiary_id, project_id, tutor_id, with_diary, started_at, "
                    + "created_at, created_by, updated_at, updated_by) "
                    + "VALUES (?, ?, ?, ?, true, now(), now(), 'test', now(), 'test')",
                    TUTORING, g.beneficiary().getId(), g.project().getId(), g.tutor().getId());
        }

        private int insert(long id, long tutoring, long type, String notes) {
            return jdbc.update(INSERT, id, tutoring, type, notes);
        }

        @Test
        void incontroValido() {
            tutoring();
            insert(915606978083600202L, TUTORING, PRIOR, "Primo colloquio");
            assertThat(jdbc.queryForObject("SELECT count(*) FROM tutoring_meeting WHERE tutoring_id = ?", Long.class,
                    TUTORING)).isEqualTo(1L);
        }

        @Test
        void tutoraggioEsistente() {
            tutoring();
            assertViolates("fk_tutoring_meeting_tutoring", () -> insert(915606978083600203L, -1L, PRIOR, "Note"));
        }

        @Test
        void tipologiaEsistente() {
            tutoring();
            assertViolates("fk_tutoring_meeting_type", () -> insert(915606978083600204L, TUTORING, -1L, "Note"));
        }

        @Test
        void noteVuote() {
            tutoring();
            assertViolates("ck_tutoring_meeting_notes", () -> insert(915606978083600205L, TUTORING, PRIOR, "  "));
        }

        @Test
        void noteTroppoLunghe() {
            tutoring();
            assertViolates("ck_tutoring_meeting_notes",
                    () -> insert(915606978083600206L, TUTORING, PRIOR, "x".repeat(4001)));
        }
    }

    /** Segnalazione collegata al tutoraggio (US-1407): solo dello stesso beneficiario e dello stesso progetto. */
    @Nested
    class SegnalazioneCollegata {

        private static final long TUTORING = 915606978083600301L;

        private void tutoring(Beneficiary beneficiary, Project project, AppUser tutor) {
            jdbc.update("INSERT INTO tutoring (id, beneficiary_id, project_id, tutor_id, with_diary, started_at, "
                    + "created_at, created_by, updated_at, updated_by) "
                    + "VALUES (?, ?, ?, ?, true, current_date, now(), 'test', now(), 'test')", TUTORING, beneficiary.getId(), project.getId(), tutor.getId());
        }

        private int link(Ticket ticket, long tutoring) {
            return jdbc.update("UPDATE ticket SET tutoring_id = ? WHERE id = ?", tutoring, ticket.getId());
        }

        @Test
        void collegataAlTutoraggioDelBeneficiario() {
            Graph g = fixtures.graph();
            Ticket ticket = fixtures.ticket(g);
            tutoring(ticket.getBeneficiary(), g.project(), g.tutor());
            assertThat(link(ticket, TUTORING)).isEqualTo(1);
        }

        @Test
        void tutoraggioEsistente() {
            Ticket ticket = fixtures.ticket(fixtures.graph());
            assertViolates("fk_ticket_tutoring", () -> link(ticket, -1L));
        }

        @Test
        void tutoraggioDiUnAltroBeneficiario() {
            Graph g = fixtures.graph();
            Ticket ticket = fixtures.ticket(g);
            tutoring(g.beneficiary(), g.project(), g.tutor());
            assertViolates("fk_ticket_tutoring", () -> link(ticket, TUTORING));
        }

        @Test
        void tutoraggioDiUnAltroProgetto() {
            Graph g = fixtures.graph();
            Ticket ticket = fixtures.ticket(g);
            tutoring(ticket.getBeneficiary(), fixtures.graph().project(), g.tutor());
            assertViolates("fk_ticket_tutoring", () -> link(ticket, TUTORING));
        }
    }
}
