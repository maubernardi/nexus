package it.nexus.services.impl;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.config.ApplicationProperties;
import it.nexus.domain.AppUser;
import it.nexus.domain.Project;
import it.nexus.domain.Ticket;
import it.nexus.domain.SupervisorProject;
import it.nexus.domain.UserProject;
import it.nexus.domain.audit.AuditChanges;
import it.nexus.domain.dto.UserCreateDTO;
import it.nexus.domain.dto.UserCreatedDTO;
import it.nexus.domain.dto.ReferenceItemDTO;
import it.nexus.domain.dto.UserDTO;
import it.nexus.domain.dto.UserDetailsDTO;
import it.nexus.domain.dto.UserDetailsSavedDTO;
import it.nexus.domain.dto.UserDetailsUpdateDTO;
import it.nexus.domain.dto.UserImpactDTO;
import it.nexus.domain.dto.UserProjectsDTO;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.EmailChangeRequestRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.SupervisorProjectRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.services.AuditService;
import it.nexus.services.CurrentAppUserService;
import it.nexus.services.UserAdminService;
import it.nexus.services.identity.IdentityProviderException;
import it.nexus.services.identity.IdentityProviderUsers;
import it.nexus.services.identity.IdentityUserDetails;
import it.nexus.services.identity.NewIdentityUser;
import it.nexus.services.mail.EmailChangedEvent;
import it.nexus.web.errors.BadRequestException;
import it.nexus.web.errors.FieldValidationException;
import it.nexus.web.errors.NotFoundException;
import it.nexus.web.errors.ServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class UserAdminServiceImpl implements UserAdminService {

    /** Validità del collegamento per impostare la password (decisione del PO, 06/11). */
    static final Duration INVITATION_VALIDITY = Duration.ofDays(3);

    private static final Comparator<Project> BY_NAME = Comparator.comparing(Project::getName, String.CASE_INSENSITIVE_ORDER);

    private final AppUserRepository appUserRepository;
    private final ProjectRepository projectRepository;
    private final UserProjectRepository userProjectRepository;
    private final SupervisorProjectRepository supervisorProjectRepository;
    private final TicketRepository ticketRepository;
    private final CurrentAppUserService currentAppUserService;
    private final IdentityProviderUsers identityProviderUsers;
    private final AuditService auditService;
    private final ApplicationProperties applicationProperties;
    private final EmailChangeRequestRepository emailChangeRequestRepository;
    private final ApplicationEventPublisher events;

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> list() {
        Map<Long, List<UserProject>> projectsByUser = userProjectRepository.findAllWithProject().stream()
                .collect(Collectors.groupingBy(up -> up.getId().getUserId()));
        Map<Long, List<SupervisorProject>> supervisedByUser = supervisorProjectRepository.findAllWithProject().stream()
                .collect(Collectors.groupingBy(sp -> sp.getId().getUserId()));
        return appUserRepository.findAllByOrderByActiveDescLastNameAscFirstNameAsc().stream()
                .map(u -> toDto(u, projectsByUser.getOrDefault(u.getId(), List.of()),
                        supervisedByUser.getOrDefault(u.getId(), List.of())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO get(String id) {
        AppUser user = findUser(id);
        return dto(user);
    }

    @Override
    public UserDTO updateProjects(String id, UserProjectsDTO dto) {
        AppUser user = findUser(id);
        boolean tutor = user.hasRole(Role.TUTOR);
        boolean supervisor = user.hasRole(Role.SUPERVISOR);
        if (!tutor && !supervisor) {
            throw new BadRequestException("Solo i Tutor e i Supervisori hanno progetti assegnati: Call Center e ADMIN "
                    + "vedono già tutti i progetti");
        }
        if (dto.projectIds() == null && dto.supervisedProjectIds() == null) {
            throw new FieldValidationException("projectIds", "Indica i progetti");
        }
        if (dto.projectIds() == null && dto.coordinatedProjectIds() != null) {
            throw new FieldValidationException("coordinatedProjectIds",
                    "Un Tutor coordina solo i progetti a cui è assegnato");
        }
        if (dto.projectIds() != null && !tutor) {
            throw new FieldValidationException("projectIds", "Solo i Tutor hanno progetti come Tutor");
        }
        if (dto.supervisedProjectIds() != null && !supervisor) {
            throw new FieldValidationException("supervisedProjectIds",
                    "Solo i Supervisori hanno progetti come Supervisore");
        }

        // prima i controlli di tutti e due gli elenchi, poi le modifiche
        List<UserProject> current = assignedProjects(user);
        List<SupervisorProject> currentSupervised = supervisedProjects(user);
        Set<Long> requested = dto.projectIds() == null ? Set.of() : projectIds(dto.projectIds(), "projectIds");
        Set<Long> coordinated = projectIds(
                dto.coordinatedProjectIds() == null ? List.of() : dto.coordinatedProjectIds(), "coordinatedProjectIds");
        if (!requested.containsAll(coordinated)) {
            throw new FieldValidationException("coordinatedProjectIds",
                    "Un Tutor coordina solo i progetti a cui è assegnato");
        }
        List<Project> added = dto.projectIds() == null ? List.of()
                : addedProjects(requested, current.stream().map(up -> up.getId().getProjectId()).toList(),
                        "projectIds");
        Set<Long> supervisedRequested = dto.supervisedProjectIds() == null ? Set.of()
                : projectIds(dto.supervisedProjectIds(), "supervisedProjectIds");
        List<Project> supervisedAdded = dto.supervisedProjectIds() == null ? List.of()
                : addedProjects(supervisedRequested,
                        currentSupervised.stream().map(sp -> sp.getId().getProjectId()).toList(),
                        "supervisedProjectIds");

        AuditChanges changes = AuditChanges.of();
        List<UserProject> after = dto.projectIds() == null ? current
                : updateTutorProjects(user, current, requested, coordinated, added, changes);
        List<SupervisorProject> supervisedAfter = dto.supervisedProjectIds() == null ? currentSupervised
                : updateSupervisedProjects(user, currentSupervised, supervisedRequested, supervisedAdded, changes);
        if (!changes.asMap().isEmpty()) {
            auditService.record(AuditEntityType.APP_USER, user.getId(), "PROJECTS_CHANGED", changes, null);
        }
        return toDto(user, after, supervisedAfter);
    }

    /**
     * I progetti scelti che l'utente non ha ancora, dopo aver controllato che esistano tutti. Un progetto disattivato
     * non si assegna; se è già assegnato resta finché l'ADMIN non lo toglie (US-104).
     */
    private List<Project> addedProjects(Set<Long> requested, List<Long> currentIds, String field) {
        Map<Long, Project> chosen = projectRepository.findAllById(requested).stream()
                .collect(Collectors.toMap(Project::getId, Function.identity()));
        if (chosen.size() != requested.size()) {
            throw new FieldValidationException(field, "Progetto non valido");
        }
        List<Project> added = chosen.values().stream().filter(p -> !currentIds.contains(p.getId())).toList();
        added.stream().filter(p -> !p.isActive()).findFirst().ifPresent(p -> {
            throw new FieldValidationException(field,
                    "Il progetto " + p.getName() + " è disattivato: non si può assegnare");
        });
        return added;
    }

    /** Progetti del Tutor (US-104) e coordinamenti (US-112): audit dei codici prima e dopo, se cambiano. */
    private List<UserProject> updateTutorProjects(AppUser user, List<UserProject> current, Set<Long> requested,
            Set<Long> coordinated, List<Project> added, AuditChanges changes) {
        List<UserProject> removed = current.stream()
                .filter(up -> !requested.contains(up.getId().getProjectId())).toList();
        List<UserProject> kept = current.stream().filter(up -> requested.contains(up.getId().getProjectId())).toList();
        List<UserProject> toggled = kept.stream()
                .filter(up -> up.isCoordinator() != coordinated.contains(up.getId().getProjectId())).toList();
        if (added.isEmpty() && removed.isEmpty() && toggled.isEmpty()) {
            return current;
        }

        List<String> projectsBefore = codes(current, false);
        List<String> coordinatedBefore = codes(current, true);
        toggled.forEach(up -> up.setCoordinator(!up.isCoordinator()));
        List<UserProject> created = added.stream().map(p -> {
            UserProject up = new UserProject(user, p);
            up.setCoordinator(coordinated.contains(p.getId()));
            return up;
        }).toList();
        userProjectRepository.deleteAll(removed);
        userProjectRepository.saveAll(created);
        userProjectRepository.flush();
        List<UserProject> after = new ArrayList<>(kept);
        after.addAll(created);
        changes.value("projects", projectsBefore, codes(after, false))
                .value("coordinated", coordinatedBefore, codes(after, true));
        log.info("Progetti di {} aggiornati: +{} -{}, coordinamento cambiato su {}", user, added.size(), removed.size(),
                toggled.size());
        return after;
    }

    /** Progetti del Supervisore (US-1410): audit dei codici prima e dopo, se cambiano. */
    private List<SupervisorProject> updateSupervisedProjects(AppUser user, List<SupervisorProject> current,
            Set<Long> requested, List<Project> added, AuditChanges changes) {
        List<SupervisorProject> removed = current.stream()
                .filter(sp -> !requested.contains(sp.getId().getProjectId())).toList();
        if (added.isEmpty() && removed.isEmpty()) {
            return current;
        }
        List<SupervisorProject> created = added.stream().map(p -> new SupervisorProject(user, p)).toList();
        supervisorProjectRepository.deleteAll(removed);
        supervisorProjectRepository.saveAll(created);
        supervisorProjectRepository.flush();
        List<SupervisorProject> after = new ArrayList<>(current);
        after.removeAll(removed);
        after.addAll(created);
        changes.value("supervised", supervisedCodes(current), supervisedCodes(after));
        log.info("Progetti del Supervisore {} aggiornati: +{} -{}", user, added.size(), removed.size());
        return after;
    }

    private static Set<Long> projectIds(List<String> ids, String field) {
        Set<Long> result = new LinkedHashSet<>();
        for (String projectId : ids) {
            Long internal = TsidMapper.toInternal(projectId);
            if (internal == null) {
                throw new FieldValidationException(field, "Progetto non valido");
            }
            result.add(internal);
        }
        return result;
    }

    @Override
    public UserCreatedDTO create(UserCreateDTO dto) {
        // come Keycloak, che salva username ed email in minuscolo: le due copie restano identiche
        String username = dto.username().strip().toLowerCase(Locale.ROOT);
        String email = dto.email().strip().toLowerCase(Locale.ROOT);
        if (appUserRepository.existsByUsernameIgnoreCase(username)) {
            throw new FieldValidationException("username", "Username già usato da un altro utente");
        }
        if (appUserRepository.existsByEmailIgnoreCase(email)) {
            throw new FieldValidationException("email", "Indirizzo già usato da un altro utente");
        }
        String firstName = dto.firstName().strip();
        String lastName = dto.lastName().strip();
        String phone = dto.phone() == null || dto.phone().isBlank() ? null : dto.phone().strip();

        // prima Keycloak, che dà l'identificativo; se NEXUS poi non salva, l'account si cancella
        String externalId;
        try {
            externalId = identityProviderUsers.createUser(
                    new NewIdentityUser(username, firstName, lastName, email, dto.roles()));
        } catch (IdentityProviderException e) {
            if (e.isUsernameTaken()) {
                throw new FieldValidationException("username", "Username già usato da un account di accesso");
            }
            if (e.isEmailTaken()) {
                throw new FieldValidationException("email", "Indirizzo già usato da un account di accesso");
            }
            throw new ServiceUnavailableException(
                    "Non è stato possibile creare l'account di accesso: l'utente non è stato creato, riprova più tardi");
        }
        AppUser saved;
        try {
            saved = appUserRepository.saveAndFlush(
                    new AppUser(externalId, username, firstName, lastName, email, phone, dto.roles()));
        } catch (RuntimeException e) {
            undo(externalId);
            throw e;
        }
        auditService.record(AuditEntityType.APP_USER, saved.getId(), "CREATE", AuditChanges.of()
                .value("username", null, username)
                .value("roles", null, names(saved.getRoles()))
                .redacted("firstName")
                .redacted("lastName")
                .redacted("email")
                .merge(phone == null ? null : AuditChanges.of().redacted("phone")), null);
        log.info("Utente {} creato con i ruoli {}", saved, saved.getRoles());
        return new UserCreatedDTO(toDto(saved, List.of(), List.of()), invite(saved));
    }

    @Override
    public void resendInvitation(String id) {
        AppUser user = findUser(id);
        if (!user.isActive()) {
            throw new BadRequestException("L'utente è disattivato: riattivalo prima di invitarlo");
        }
        if (!invite(user)) {
            throw new ServiceUnavailableException(
                    "L'email per impostare la password non è partita: controlla la configurazione email di Keycloak e riprova");
        }
    }

    /** Email per impostare la password; un errore non annulla la creazione (si reinvia dall'elenco). */
    private boolean invite(AppUser user) {
        try {
            identityProviderUsers.sendPasswordSetupEmail(user.getExternalId(), INVITATION_VALIDITY,
                    applicationProperties.getMail().getAppUrl() + "/");
        } catch (IdentityProviderException e) {
            log.warn("Email per la password di {} non inviata: {}", user, e.getMessage());
            return false;
        }
        auditService.record(AuditEntityType.APP_USER, user.getId(), "INVITATION_SENT", AuditChanges.none(), null);
        return true;
    }

    private void undo(String externalId) {
        try {
            identityProviderUsers.deleteUser(externalId);
        } catch (IdentityProviderException e) {
            log.error("Account Keycloak {} creato ma utente NEXUS non salvato: va rimosso dalla console", externalId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetailsDTO details(String id) {
        AppUser user = findUser(id);
        return toDetails(user, !hasPassword(user));
    }

    @Override
    public UserDetailsSavedDTO updateDetails(String id, UserDetailsUpdateDTO dto) {
        AppUser user = findUser(id);
        // come alla creazione: username ed email in minuscolo, come li salva Keycloak; un cambio solo di maiuscole non
        // è un cambio
        String username = dto.username().strip().toLowerCase(Locale.ROOT);
        String email = dto.email().strip().toLowerCase(Locale.ROOT);
        boolean usernameChanged = !username.equalsIgnoreCase(user.getUsername());
        boolean emailChanged = !email.equalsIgnoreCase(user.getEmail());
        username = usernameChanged ? username : user.getUsername();
        email = emailChanged ? email : user.getEmail();
        String firstName = dto.firstName().strip();
        String lastName = dto.lastName().strip();
        String phone = dto.phone() == null || dto.phone().isBlank() ? null : dto.phone().strip();
        boolean accountChanged = usernameChanged || emailChanged || !firstName.equals(user.getFirstName())
                || !lastName.equals(user.getLastName());
        boolean passwordSet = hasPassword(user);
        if (!accountChanged && Objects.equals(phone, user.getPhone())) {
            return new UserDetailsSavedDTO(toDetails(user, !passwordSet), null);
        }
        if (usernameChanged && appUserRepository.existsByUsernameIgnoreCaseAndIdNot(username, user.getId())) {
            throw new FieldValidationException("username", "Username già usato da un altro utente");
        }
        if (emailChanged && appUserRepository.existsByEmailIgnoreCaseAndIdNot(email, user.getId())) {
            throw new FieldValidationException("email", "Indirizzo già usato da un altro utente");
        }
        // l'audit registra l'autore con lo username: chi è già entrato può avere righe con quello attuale
        if (usernameChanged && passwordSet) {
            throw new FieldValidationException("username",
                    "È già entrato in NEXUS: lo username non si può più cambiare");
        }

        AuditChanges changes = AuditChanges.of()
                .value("username", user.getUsername(), username)
                .redactedIfChanged("firstName", user.getFirstName(), firstName)
                .redactedIfChanged("lastName", user.getLastName(), lastName)
                .redactedIfChanged("email", user.getEmail(), email)
                .redactedIfChanged("phone", user.getPhone(), phone);
        String previousEmail = user.getEmail();
        user.setUsername(username);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPhone(phone);
        appUserRepository.saveAndFlush(user);
        if (emailChanged) {
            // un cambio chiesto dall'utente (US-110) e non ancora confermato non vale più
            emailChangeRequestRepository.findByUserId(user.getId()).ifPresent(emailChangeRequestRepository::delete);
        }
        auditService.record(AuditEntityType.APP_USER, user.getId(), "DETAILS_CHANGED", changes, null);
        // Keycloak per ultimo: se rifiuta o non risponde la transazione si annulla e in NEXUS non cambia nulla
        if (accountChanged) {
            try {
                identityProviderUsers.updateDetails(user.getExternalId(),
                        new IdentityUserDetails(username, firstName, lastName, email));
            } catch (IdentityProviderException e) {
                if (e.isUsernameTaken()) {
                    throw new FieldValidationException("username", "Username già usato da un account di accesso");
                }
                if (e.isEmailTaken()) {
                    throw new FieldValidationException("email", "Indirizzo già usato da un account di accesso");
                }
                throw new ServiceUnavailableException(
                        "Non è stato possibile aggiornare l'account di accesso: i dati non sono cambiati, riprova più tardi");
            }
        }
        Boolean invitationSent = null;
        if (emailChanged && !passwordSet && user.isActive()) {
            // il collegamento inviato al vecchio indirizzo non vale più (contiene l'email): ne serve uno nuovo
            invitationSent = invite(user);
        } else if (emailChanged && passwordSet) {
            events.publishEvent(new EmailChangedEvent(user.getId(), previousEmail));
        }
        log.info("Dati di {} corretti: {}", user, changes.asMap().keySet());
        return new UserDetailsSavedDTO(toDetails(user, !passwordSet), invitationSent);
    }

    /** Senza password l'utente non è mai entrato: nessuna riga dell'audit ha il suo username come autore. */
    private boolean hasPassword(AppUser user) {
        try {
            return identityProviderUsers.hasPassword(user.getExternalId());
        } catch (IdentityProviderException e) {
            throw new ServiceUnavailableException(
                    "Non è stato possibile leggere l'account di accesso: riprova più tardi");
        }
    }

    private static UserDetailsDTO toDetails(AppUser user, boolean usernameEditable) {
        return new UserDetailsDTO(TsidMapper.toExternal(user.getId()), user.getUsername(), user.getFirstName(),
                user.getLastName(), user.getEmail(), user.getPhone(), user.isActive(), usernameEditable);
    }

    @Override
    @Transactional(readOnly = true)
    public UserImpactDTO impact(String id) {
        AppUser user = findUser(id);
        return new UserImpactDTO(
                ticketRepository.countByTutorIdAndStatusNot(user.getId(), TicketStatus.CLOSED),
                ticketRepository.findByAssignedCcOperatorIdAndStatusNot(user.getId(), TicketStatus.CLOSED).size(),
                isMe(user));
    }

    @Override
    public UserDTO setActive(String id, boolean active) {
        AppUser user = findUser(id);
        if (user.isActive() == active) {
            return dto(user);
        }
        if (isMe(user)) {
            throw new BadRequestException("Non puoi disattivare il tuo utente: chiedi a un altro ADMIN");
        }
        AuditChanges changes = AuditChanges.of().value("active", !active, active);
        if (!active) {
            if (user.hasRole(Role.ADMIN)) {
                requireAnotherActiveAdmin(user);
            }
            requireNoOpenTickets(user, "disattivarlo");
            changes.merge(released(release(user)));
        }
        user.setActive(active);
        appUserRepository.saveAndFlush(user);
        auditService.record(AuditEntityType.APP_USER, user.getId(), active ? "REACTIVATE" : "DEACTIVATE", changes, null);
        // Keycloak per ultimo: se non risponde la transazione si annulla e in NEXUS non cambia nulla
        try {
            identityProviderUsers.setEnabled(user.getExternalId(), active);
        } catch (IdentityProviderException e) {
            throw new ServiceUnavailableException(
                    "Non è stato possibile aggiornare l'account di accesso: l'utente non è cambiato, riprova più tardi");
        }
        if (!active) {
            logoutQuietly(user);
        }
        log.info("Utente {} {}", user, active ? "riattivato" : "disattivato");
        return dto(user);
    }

    @Override
    public UserDTO changeRoles(String id, Set<Role> roles) {
        AppUser user = findUser(id);
        Set<Role> before = user.getRoles();
        Set<Role> after = EnumSet.copyOf(roles);
        if (before.equals(after)) {
            return dto(user);
        }
        boolean me = isMe(user);
        if (before.contains(Role.ADMIN) && !after.contains(Role.ADMIN)) {
            if (me) {
                throw new BadRequestException("Non puoi toglierti il ruolo ADMIN: chiedi a un altro ADMIN");
            }
            requireAnotherActiveAdmin(user);
        }
        AuditChanges changes = AuditChanges.of().value("roles", names(before), names(after));
        if (before.contains(Role.TUTOR) && !after.contains(Role.TUTOR)) {
            requireNoOpenTickets(user, "togliergli il ruolo Tutor");
            // il coordinamento è un permesso in più del Tutor (US-112): senza il ruolo non resta in sospeso
            List<UserProject> coordinated = userProjectRepository.findCoordinatedBy(user.getId());
            changes.value("coordinated", codes(coordinated, false), List.of());
            coordinated.forEach(up -> up.setCoordinator(false));
        }
        // chi non lavora più la coda (non è più Operatore) lascia liberi i ticket che aveva acquisito
        if (worksQueue(before) && !worksQueue(after)) {
            changes.merge(released(release(user)));
        }
        user.setRoles(after);
        appUserRepository.saveAndFlush(user);
        auditService.record(AuditEntityType.APP_USER, user.getId(), "ROLE_CHANGE", changes, null);
        try {
            identityProviderUsers.setRoles(user.getExternalId(), after);
        } catch (IdentityProviderException e) {
            throw new ServiceUnavailableException(
                    "Non è stato possibile aggiornare l'account di accesso: i ruoli non sono cambiati, riprova più tardi");
        }
        // per l'ADMIN stesso i ruoli nuovi valgono dal prossimo accesso: chiudergli la sessione lo butterebbe fuori
        if (!me) {
            logoutQuietly(user);
        }
        log.info("Ruoli di {} cambiati: {} -> {}", user, before, after);
        return dto(user);
    }

    /** Lavora la coda: solo l'Operatore, l'ADMIN è solo amministrazione (US-118). */
    private static boolean worksQueue(Set<Role> roles) {
        return roles.contains(Role.CALL_CENTER);
    }

    /** Ruoli per l'audit, in ordine fisso. */
    private static List<String> names(Set<Role> roles) {
        return roles.stream().sorted().map(Role::name).toList();
    }

    /** In NEXUS resta sempre almeno un ADMIN attivo, per gestire gli utenti (US-117). */
    private void requireAnotherActiveAdmin(AppUser user) {
        if (appUserRepository.countActiveWithRoleOtherThan(Role.ADMIN.name(), user.getId()) == 0) {
            throw new BadRequestException("È l'unico ADMIN attivo: prima dai il ruolo ADMIN a un altro utente");
        }
    }

    private boolean isMe(AppUser user) {
        return user.getId().equals(currentAppUserService.getCurrentAppUser().getId());
    }

    /** Le segnalazioni aperte di un Tutor non restano senza nessuno: prima si spostano (US-111, decisione del PO). */
    private void requireNoOpenTickets(AppUser user, String action) {
        long open = ticketRepository.countByTutorIdAndStatusNot(user.getId(), TicketStatus.CLOSED);
        if (open > 0) {
            throw new BadRequestException(("Ha %d segnalazion%s apert%s: prima di %s spostale su un altro Tutor dello "
                    + "stesso progetto, con il pulsante Segnalazioni dell'elenco").formatted(open,
                    open == 1 ? "e" : "i", open == 1 ? "a" : "e", action));
        }
    }

    /** I ticket aperti in carico all'utente tornano liberi nella coda del Call Center (decisione del PO, 06/11). */
    private int release(AppUser user) {
        List<Ticket> inCharge = ticketRepository.findByAssignedCcOperatorIdAndStatusNot(user.getId(), TicketStatus.CLOSED);
        String operatorId = TsidMapper.toExternal(user.getId());
        for (Ticket ticket : inCharge) {
            ticket.setAssignedCcOperator(null);
            auditService.record(AuditEntityType.TICKET, ticket.getId(), "RELEASE",
                    AuditChanges.of().value("assignedCcOperatorId", operatorId, null), null);
        }
        ticketRepository.saveAll(inCharge);
        return inCharge.size();
    }

    private static AuditChanges released(int count) {
        return count == 0 ? null : AuditChanges.of().value("releasedTickets", null, count);
    }

    /** Chiudere le sessioni è un di più: l'account è già aggiornato e il token vecchio scade in pochi minuti. */
    private void logoutQuietly(AppUser user) {
        try {
            identityProviderUsers.logout(user.getExternalId());
        } catch (IdentityProviderException e) {
            log.warn("Sessioni di {} non chiuse: {}", user, e.getMessage());
        }
    }

    private AppUser findUser(String id) {
        return Optional.ofNullable(TsidMapper.toInternal(id)).flatMap(appUserRepository::findById)
                .orElseThrow(() -> new NotFoundException("Utente non trovato"));
    }

    private List<UserProject> assignedProjects(AppUser user) {
        return userProjectRepository.findByUserIdWithProject(user.getId());
    }

    private List<SupervisorProject> supervisedProjects(AppUser user) {
        return supervisorProjectRepository.findByUserIdWithProject(user.getId());
    }

    private UserDTO dto(AppUser user) {
        return toDto(user, assignedProjects(user), supervisedProjects(user));
    }

    /** Codici dei progetti assegnati (o solo coordinati) in ordine alfabetico, per l'audit. */
    private static List<String> codes(List<UserProject> assignments, boolean onlyCoordinated) {
        return assignments.stream().filter(up -> !onlyCoordinated || up.isCoordinator())
                .map(up -> up.getProject().getCode()).sorted().toList();
    }

    private static List<String> supervisedCodes(List<SupervisorProject> assignments) {
        return assignments.stream().map(sp -> sp.getProject().getCode()).sorted().toList();
    }

    private static UserDTO toDto(AppUser user, List<UserProject> assignments, List<SupervisorProject> supervised) {
        List<UserProject> sorted = assignments.stream().sorted(Comparator.comparing(UserProject::getProject, BY_NAME))
                .toList();
        return new UserDTO(TsidMapper.toExternal(user.getId()), user.getUsername(), user.getFirstName(),
                user.getLastName(), user.getEmail(), user.getPhone(), List.copyOf(user.getRoles()), user.isActive(),
                sorted.stream().map(UserProject::getProject).map(UserAdminServiceImpl::item).toList(),
                sorted.stream().filter(UserProject::isCoordinator).map(UserProject::getProject)
                        .map(UserAdminServiceImpl::item).toList(),
                supervised.stream().map(SupervisorProject::getProject).sorted(BY_NAME)
                        .map(UserAdminServiceImpl::item).toList());
    }

    private static ReferenceItemDTO item(Project p) {
        return new ReferenceItemDTO(TsidMapper.toExternal(p.getId()), p.getCode(), p.getName());
    }
}
