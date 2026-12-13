package it.nexus.domain;

import java.util.Set;

import it.nexus.domain.enumeration.Gender;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.domain.enumeration.TicketType;
import it.nexus.domain.enumeration.TransportMode;

/** Costruttori di entità valide per i test (stesso package: accede ai costruttori protected). */
public final class TestEntities {

    private TestEntities() {
    }

    public static Project project(String code) {
        Project project = new Project();
        project.setCode(code);
        project.setName("Progetto " + code);
        return project;
    }

    public static Zone zone(String code) {
        Zone zone = new Zone();
        zone.setCode(code);
        zone.setName("Zona " + code);
        return zone;
    }

    public static JobCategory jobCategory(String code) {
        JobCategory category = new JobCategory();
        category.setCode(code);
        category.setName("Categoria " + code);
        return category;
    }

    public static AppUser user(String username, Role role) {
        return user(username, role, "ext-" + username);
    }

    /** Utente con più ruoli (US-117). */
    public static AppUser user(String username, Set<Role> roles) {
        AppUser user = user(username, Role.TUTOR, "ext-" + username);
        user.setRoles(roles);
        return user;
    }

    public static AppUser user(String username, Role role, String externalId) {
        AppUser user = new AppUser();
        user.setExternalId(externalId);
        user.setUsername(username);
        user.setFirstName("Nome");
        user.setLastName("Cognome");
        user.setEmail(username + "@nexus.test");
        user.setRoles(Set.of(role));
        return user;
    }

    public static Company company(String vatCode) {
        Company company = new Company();
        company.setName("Azienda " + vatCode);
        company.setVatCode(vatCode);
        return company;
    }

    public static JobSlot jobSlot(Company company, JobCategory category, Zone zone) {
        JobSlot slot = new JobSlot();
        slot.setCompany(company);
        slot.setJobCategory(category);
        slot.setZone(zone);
        slot.setTitle("Mansione di prova");
        return slot;
    }

    public static Beneficiary beneficiary(AppUser tutor, Zone zone) {
        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setOwnerTutor(tutor);
        beneficiary.setFirstName("Mario");
        beneficiary.setLastName("Rossi");
        beneficiary.setBirthYear(1995);
        beneficiary.setGender(Gender.M);
        beneficiary.setResidenceZone(zone);
        // zona e mezzo di trasporto servono per inserire la segnalazione (US-209)
        beneficiary.setTransportMode(TransportMode.MEZZI_PUBBLICI);
        return beneficiary;
    }

    /** Voci iniziali dei tipi di tirocinio (V21): «Curriculare», «Extracurriculare» e «Di inclusione». */
    public static final long CURRICULAR_ID = 893700000000000101L;
    public static final long EXTRACURRICULAR_ID = 893700000000000102L;
    public static final long INCLUSION_ID = 893700000000000103L;
    /** Id esterno di «Extracurriculare», per i moduli delle segnalazioni (US-605). */
    public static final String EXTRACURRICULAR = "0RSRFD8XW8G36";

    public static Ticket ticket(AppUser tutor, Project project, Beneficiary beneficiary, JobCategory requested) {
        Ticket ticket = new Ticket();
        ticket.setTutor(tutor);
        ticket.setProject(project);
        ticket.setBeneficiary(beneficiary);
        ticket.setType(TicketType.NORMAL);
        ticket.setStatus(TicketStatus.NUOVA);
        ticket.setRequestedJobCategory(requested);
        return ticket;
    }

    public static BoardPost boardPost(JobSlot slot) {
        BoardPost post = new BoardPost();
        post.setJobSlot(slot);
        post.setTitle("Annuncio di prova");
        return post;
    }
}
