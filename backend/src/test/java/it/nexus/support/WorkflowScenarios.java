package it.nexus.support;

import java.time.Instant;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.boot.test.context.TestComponent;

import it.nexus.config.TimeConfig;
import it.nexus.domain.AppUser;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.BoardPost;
import it.nexus.domain.CareAgency;
import it.nexus.domain.Company;
import it.nexus.domain.InternshipType;
import it.nexus.domain.JobCategory;
import it.nexus.domain.JobSlot;
import it.nexus.domain.Municipality;
import it.nexus.domain.Project;
import it.nexus.domain.Province;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Ticket;
import it.nexus.domain.Tutoring;
import it.nexus.domain.UserProject;
import it.nexus.domain.Zone;
import it.nexus.domain.enumeration.BoardPostStatus;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.domain.enumeration.TicketType;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.BoardPostRepository;
import it.nexus.repository.CareAgencyRepository;
import it.nexus.repository.CompanyRepository;
import it.nexus.repository.InternshipTypeRepository;
import it.nexus.repository.JobCategoryRepository;
import it.nexus.repository.JobSlotRepository;
import it.nexus.repository.MunicipalityRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.ProvinceRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.repository.ZoneRepository;
import lombok.RequiredArgsConstructor;

/**
 * Preparazione comune dei test d'integrazione del flusso (azione A7 della retrospettiva): utenti della sicurezza mock,
 * progetti con i loro membri, mansioni libere, annunci pubblicati e segnalazioni in un certo stato, senza ripetere in
 * ogni test le stesse righe. Codici univoci: i test girano in transazioni che si annullano, ma nello stesso database.
 */
@TestComponent
@RequiredArgsConstructor
public class WorkflowScenarios {

    private static final AtomicLong SEQ = new AtomicLong(5_000);

    private final AppUserRepository users;
    private final ProjectRepository projects;
    private final UserProjectRepository userProjects;
    private final ZoneRepository zones;
    private final JobCategoryRepository categories;
    private final CompanyRepository companies;
    private final JobSlotRepository jobSlots;
    private final BeneficiaryRepository beneficiaries;
    private final BoardPostRepository boardPosts;
    private final TicketRepository tickets;
    private final ProvinceRepository provinces;
    private final MunicipalityRepository municipalities;
    private final InternshipTypeRepository internshipTypes;
    private final CareAgencyRepository careAgencies;
    private final TutoringRepository tutorings;

    /** Gli utenti della sicurezza mock (header {@code X-USER-ID}), con gli stessi id esterni della configurazione. */
    public record Actors(AppUser tutor1, AppUser tutor2, AppUser operator, AppUser admin) {
    }

    /** Dove si svolge la scena: una zona, una tipologia e un'azienda attiva. */
    public record Place(Zone zone, JobCategory category, Company company) {
    }

    public Actors actors() {
        return new Actors(
                users.save(TestEntities.user("tutor1", Role.TUTOR, "00000000-0000-4000-8000-000000000001")),
                users.save(TestEntities.user("tutor2", Role.TUTOR, "00000000-0000-4000-8000-000000000002")),
                users.save(TestEntities.user("operatore.cc", Role.CALL_CENTER, "00000000-0000-4000-8000-000000000003")),
                users.save(TestEntities.user("admin", Role.ADMIN, "00000000-0000-4000-8000-000000000004")));
    }

    /** Progetto attivo con i Tutor indicati come membri. */
    public Project project(String prefix, AppUser... members) {
        Project project = projects.save(TestEntities.project(code(prefix)));
        for (AppUser member : members) {
            userProjects.save(new UserProject(member, project));
        }
        return project;
    }

    /**
     * Comune valido dal 01/01/2026 con una provincia sua (US-1007). Codici fuori dall'elenco dell'ISTAT (provincia 9xx,
     * codice catastale Z9xx), così non si scontrano con un elenco vero caricato nello stesso database.
     */
    public Municipality municipality(String name, String provinceAbbreviation) {
        String n = "%02d".formatted(SEQ.incrementAndGet() % 100);
        LocalDate from = LocalDate.of(2026, 1, 1);
        Province province = provinces.save(new Province("9" + n, "Provincia di " + name, provinceAbbreviation, from));
        return municipalities.save(new Municipality("Z9" + n, "999" + "9" + n, name, province, from));
    }

    public Place place() {
        Zone zone = zones.save(TestEntities.zone(code("Z")));
        JobCategory category = categories.save(TestEntities.jobCategory(code("C")));
        Company company = TestEntities.company(String.format("%011d", 20_000_000_000L + SEQ.incrementAndGet()));
        return new Place(zone, category, companies.save(company));
    }

    public JobSlot freeSlot(Place place, String title) {
        JobSlot slot = TestEntities.jobSlot(place.company(), place.category(), place.zone());
        slot.setTitle(title);
        return jobSlots.save(slot);
    }

    /** Annuncio pubblicato ora sulla mansione; {@code project} nullo = aperto a tutti. */
    public BoardPost publishedPost(JobSlot slot, Project project) {
        BoardPost post = TestEntities.boardPost(slot);
        post.setTitle("Annuncio " + slot.getTitle());
        post.setProject(project);
        post.setStatus(BoardPostStatus.PUBLISHED);
        post.setPublishedAt(Instant.now());
        return boardPosts.saveAndFlush(post);
    }

    /** Un nuovo ente di presa in carico attivo: serve per prendere in carico un beneficiario (PO, 10/12; US-1413). */
    public CareAgency careAgency() {
        String code = "ENTE_" + SEQ.incrementAndGet();
        return careAgencies.save(new CareAgency(code, "Ente di prova " + code));
    }

    /** Un nuovo beneficiario del Tutor, senza segnalazioni. */
    public Beneficiary beneficiary(AppUser tutor, Place place) {
        return beneficiaries.save(TestEntities.beneficiary(tutor, place.zone()));
    }

    /**
     * Il beneficiario in carico al Tutor nel progetto, da oggi (US-1413): solo da qui nascono le segnalazioni e solo il
     * Tutor della presa in carico modifica la scheda (US-1414).
     */
    public Tutoring inCharge(Beneficiary beneficiary, AppUser tutor, Project project) {
        return tutorings.saveAndFlush(new Tutoring(beneficiary, project, tutor, LocalDate.now(TimeConfig.ZONE)));
    }

    /** Un nuovo beneficiario del Tutor, già in carico a lui nel progetto (US-1414). */
    public Beneficiary beneficiaryInCharge(AppUser tutor, Place place, Project project) {
        Beneficiary beneficiary = beneficiary(tutor, place);
        inCharge(beneficiary, tutor, project);
        return beneficiary;
    }

    /**
     * Segnalazione speciale candidata all'annuncio, in lavorazione con la corsia veloce (come la crea US-306);
     * {@code operator} non nullo = già acquisita.
     */
    public Ticket specialTicket(AppUser tutor, Project project, BoardPost post, AppUser operator) {
        Ticket ticket = TestEntities.ticket(tutor, project, beneficiary(tutor, placeOf(post)),
                post.getJobSlot().getJobCategory());
        ticket.setInternshipType(extracurricular());
        ticket.setType(TicketType.SPECIAL);
        ticket.setFastTrack(true);
        ticket.setBoardPost(post);
        ticket.setStatus(TicketStatus.IN_LAVORAZIONE);
        ticket.setAssignedCcOperator(operator);
        return tickets.saveAndFlush(ticket);
    }

    /**
     * Segnalazione con l'appuntamento fissato (US-801) sulla mansione, che resta bloccata dalla segnalazione; acquisita
     * dall'operatore indicato.
     */
    public Ticket appointmentTicket(AppUser tutor, Project project, JobSlot slot, AppUser operator) {
        Ticket ticket = TestEntities.ticket(tutor, project, beneficiary(tutor, placeOf(slot)), slot.getJobCategory());
        ticket.setInternshipType(extracurricular());
        ticket.setStatus(TicketStatus.APPUNTAMENTO);
        ticket.setAssignedCcOperator(operator);
        ticket.setJobSlot(slot);
        Ticket saved = tickets.saveAndFlush(ticket);
        slot.blockFor(saved);
        jobSlots.saveAndFlush(slot);
        return saved;
    }

    /** Tipo di tirocinio «Extracurriculare», voce iniziale di V21 (US-605: la proposta richiede il tipo). */
    public InternshipType extracurricular() {
        return internshipTypes.findById(TestEntities.EXTRACURRICULAR_ID).orElseThrow();
    }

    /** Tipo di tirocinio «Curriculare», voce iniziale di V21. */
    public InternshipType curricular() {
        return internshipTypes.findById(TestEntities.CURRICULAR_ID).orElseThrow();
    }

    /** Tipo di tirocinio «Di inclusione», voce iniziale di V21. */
    public InternshipType inclusion() {
        return internshipTypes.findById(TestEntities.INCLUSION_ID).orElseThrow();
    }

    private static Place placeOf(BoardPost post) {
        return placeOf(post.getJobSlot());
    }

    private static Place placeOf(JobSlot slot) {
        return new Place(slot.getZone(), slot.getJobCategory(), slot.getCompany());
    }

    private static String code(String prefix) {
        return prefix + "_" + SEQ.incrementAndGet();
    }
}
