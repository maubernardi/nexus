package it.nexus.services;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import it.nexus.domain.AppUser;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.Project;
import it.nexus.domain.Ticket;
import it.nexus.domain.Tutoring;
import it.nexus.domain.UserProject;
import it.nexus.domain.dto.BeneficiaryTutoringDTO;
import it.nexus.domain.dto.TutoringHistoryDTO;
import it.nexus.domain.dto.TutoringNoticeDTO;
import it.nexus.domain.dto.TutoringTicketDTO;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.ReferenceMapper;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.web.errors.ConflictException;
import it.nexus.web.errors.FieldValidationException;
import lombok.RequiredArgsConstructor;

/**
 * Regole dell'avvio del tutoraggio in un posto solo (US-1403), per la scheda, la ricerca per codice fiscale e l'avvio.
 * Un solo tutoraggio aperto per beneficiario e nessuno con la segnalazione aperta di un altro Tutor (Q15); il Tutor
 * della segnalazione invece lo avvia, perché sullo stesso Tutor segnalazione e tutoraggio convivono (PO, 02/12). Il
 * nome del Tutor e la data li sa solo chi è dello stesso progetto, il Call Center e l'ADMIN; agli altri si dice solo il
 * progetto (PO, 30/11).
 */
@Component
@RequiredArgsConstructor
public class TutoringRules {

    private final TutoringRepository tutoringRepository;
    private final TicketRepository ticketRepository;
    private final UserProjectRepository userProjectRepository;
    private final CurrentAppUserService currentAppUserService;
    private final ReferenceMapper referenceMapper;

    /**
     * Tutoraggio nella scheda del beneficiario, come lo vede l'utente corrente; con {@code withHistory}, solo per chi
     * vede la scheda, anche i tutoraggi chiusi (US-1406), le segnalazioni collegate e l'invio di una segnalazione dal
     * tutoraggio aperto (US-1407).
     */
    public BeneficiaryTutoringDTO statusFor(Beneficiary beneficiary, boolean withHistory) {
        Viewer viewer = viewer();
        Optional<Tutoring> openTutoring = openTutoring(beneficiary);
        Map<Long, List<TutoringTicketDTO>> tickets = withHistory ? linkedTickets(beneficiary, viewer) : Map.of();
        TutoringNoticeDTO open = openTutoring
                .map(t -> notice(viewer, t.getProject(), t.getTutor(), t.getStartedAt(), diaryId(viewer, t),
                        withHistory ? tickets.getOrDefault(t.getId(), List.of()) : null, t.isWithDiary()))
                .orElse(null);
        TutoringNoticeDTO openTicket = blockingTicket(beneficiary, viewer.me())
                .map(t -> notice(viewer, t.getProject(), t.getTutor(), null, null, null, false))
                .orElse(null);
        List<Project> projects = startProjects(viewer.me());
        // senza codice fiscale si prende in carico lo stesso: il codice si scrive nella finestra (US-208)
        boolean startable = !projects.isEmpty() && open == null && openTicket == null
                && beneficiary.getAnonymizedAt() == null;
        boolean closable = openTutoring.map(this::canClose).orElse(false);
        String transferableId = openTutoring.filter(t -> withHistory && canTransfer(t))
                .map(t -> TsidMapper.toExternal(t.getId()))
                .orElse(null);
        List<TutoringHistoryDTO> history = withHistory ? history(beneficiary, viewer, tickets) : List.of();
        String ticketProjectId = openTutoring.filter(t -> withHistory && canSendTicket(t, viewer))
                .map(t -> TsidMapper.toExternal(t.getProject().getId()))
                .orElse(null);
        return new BeneficiaryTutoringDTO(open, openTicket, projects.stream().map(referenceMapper::toDto).toList(),
                startable, closable, transferableId, history, ticketProjectId, beneficiary.getCareAgency() == null);
    }

    /**
     * Segnalazioni collegate ai tutoraggi del beneficiario (US-1407), per tutoraggio e per numero: solo quelle che
     * l'utente vede, come nel dettaglio della segnalazione (Call Center, ADMIN, il suo Tutor, i Tutor del progetto).
     */
    private Map<Long, List<TutoringTicketDTO>> linkedTickets(Beneficiary beneficiary, Viewer viewer) {
        return ticketRepository.findByBeneficiaryIdAndTutoringIsNotNullOrderByNumberAsc(beneficiary.getId()).stream()
                .filter(t -> viewer.shares(t.getProject()) || t.getTutor().getId().equals(viewer.me().getId()))
                .collect(Collectors.groupingBy(t -> t.getTutoring().getId(), Collectors.mapping(
                        t -> new TutoringTicketDTO(TsidMapper.toExternal(t.getId()), t.getNumber(), t.getStatus()),
                        Collectors.toList())));
    }

    /**
     * Dal tutoraggio aperto il suo Tutor invia una segnalazione nello stesso progetto (US-1407): progetto attivo, suo e
     * con le segnalazioni accese; beneficiario non anonimizzato e senza un'altra segnalazione aperta.
     */
    private boolean canSendTicket(Tutoring tutoring, Viewer viewer) {
        Project project = tutoring.getProject();
        Beneficiary beneficiary = tutoring.getBeneficiary();
        return viewer.me().hasRole(Role.TUTOR) && tutoring.getTutor().getId().equals(viewer.me().getId())
                && project.isActive() && project.isReferralsEnabled() && viewer.projectIds().contains(project.getId())
                && beneficiary.getAnonymizedAt() == null
                && ticketRepository.findFirstByBeneficiaryIdAndStatusNot(beneficiary.getId(), TicketStatus.CLOSED)
                        .isEmpty();
    }

    /**
     * All'invio di una segnalazione (US-1407): il beneficiario in tutoraggio con un altro Tutor non si segnala (Q21),
     * con l'avviso dell'avvio: il Tutor a chi è dello stesso progetto, agli altri il progetto.
     */
    public void requireNoOtherTutoring(Beneficiary beneficiary) {
        Viewer viewer = viewer();
        openTutoring(beneficiary).filter(t -> !t.getTutor().getId().equals(viewer.me().getId())).ifPresent(t -> {
            throw new FieldValidationException("beneficiaryId", viewer.shares(t.getProject())
                    ? "In carico a " + name(t.getTutor())
                    : "In carico nel progetto " + t.getProject().getName());
        });
    }

    /** Il Tutor ha in carico il beneficiario: solo lui gli inserisce le segnalazioni (Q14, US-1407, US-1414). */
    public boolean tutors(Beneficiary beneficiary, AppUser tutor) {
        return inChargeOf(beneficiary, tutor).isPresent();
    }

    /** La presa in carico aperta del beneficiario, se è del Tutor: la segnalazione nasce lì (US-1414). */
    public Optional<Tutoring> inChargeOf(Beneficiary beneficiary, AppUser tutor) {
        return openTutoring(beneficiary).filter(t -> t.getTutor().getId().equals(tutor.getId()));
    }

    /**
     * Per l'elenco dei beneficiari del Tutor (US-1407, Q21): i tutoraggi aperti di altri Tutor, che impedivano la
     * segnalazione, con l'avviso dell'avvio; per beneficiario.
     */
    public Map<Long, TutoringNoticeDTO> blockingTutorings(Collection<Long> beneficiaryIds) {
        if (beneficiaryIds.isEmpty()) {
            return Map.of();
        }
        Viewer viewer = viewer();
        return tutoringRepository.findByBeneficiaryIdInAndClosedAtIsNull(beneficiaryIds).stream()
                .filter(t -> !t.getTutor().getId().equals(viewer.me().getId()))
                .collect(Collectors.toMap(t -> t.getBeneficiary().getId(),
                        t -> notice(viewer, t.getProject(), t.getTutor(), null, null, null, false)));
    }

    /**
     * Tutoraggi chiusi, dal più recente (US-1406): progetto, Tutor, date ed esito anche di altri progetti; il diario
     * (l'id) ai Tutor, non al Call Center né all'ADMIN.
     */
    private List<TutoringHistoryDTO> history(Beneficiary beneficiary, Viewer viewer,
            Map<Long, List<TutoringTicketDTO>> tickets) {
        boolean tutor = viewer.me().hasRole(Role.TUTOR);
        return tutoringRepository.findByBeneficiaryIdAndClosedAtIsNotNullOrderByClosedAtDescIdDesc(beneficiary.getId())
                .stream()
                .map(t -> new TutoringHistoryDTO(tutor ? TsidMapper.toExternal(t.getId()) : null,
                        t.getProject().getName(), name(t.getTutor()), t.getStartedAt(), t.getClosedAt(),
                        t.getOutcome(), tickets.getOrDefault(t.getId(), List.of()), t.isWithDiary()))
                .toList();
    }

    /** Chiude il tutoraggio (US-1405) il suo Tutor o il Coordinatore del progetto, con il ruolo Tutor. */
    /** Sposta la presa in carico a un altro Tutor (US-1409): l'ADMIN, o il Coordinatore del progetto con il ruolo Tutor. */
    public boolean canTransfer(Tutoring tutoring) {
        AppUser me = currentAppUserService.getCurrentAppUser();
        return me.hasRole(Role.ADMIN) || me.hasRole(Role.TUTOR) && userProjectRepository
                .findById(new UserProject.Id(me.getId(), tutoring.getProject().getId()))
                .map(UserProject::isCoordinator)
                .orElse(false);
    }

    public boolean canClose(Tutoring tutoring) {
        AppUser me = currentAppUserService.getCurrentAppUser();
        if (!me.hasRole(Role.TUTOR)) {
            return false;
        }
        return tutoring.getTutor().getId().equals(me.getId())
                || userProjectRepository.findById(new UserProject.Id(me.getId(), tutoring.getProject().getId()))
                        .map(UserProject::isCoordinator)
                        .orElse(false);
    }

    /**
     * Progetti attivi del Tutor, per nome: la presa in carico c'è in tutti, con o senza il tutoraggio (US-1413, PO
     * 09/12); vuoto per chi non è Tutor.
     */
    public List<Project> startProjects(AppUser me) {
        if (!me.hasRole(Role.TUTOR)) {
            return List.of();
        }
        return userProjectRepository.findByUserIdWithProject(me.getId()).stream()
                .map(UserProject::getProject)
                .filter(Project::isActive)
                .sorted(Comparator.comparing(Project::getName))
                .toList();
    }

    /**
     * Avvio bloccato da un tutoraggio aperto o dalla segnalazione aperta di un altro Tutor, con l'avviso giusto per chi
     * prova.
     */
    public void requireNoOpenTutoringOrTicket(Beneficiary beneficiary) {
        Viewer viewer = viewer();
        Optional<Tutoring> open = openTutoring(beneficiary);
        if (open.isPresent()) {
            Tutoring t = open.get();
            throw new ConflictException(t.getTutor().getId().equals(viewer.me().getId())
                    ? "Lo hai già in carico tu"
                    : viewer.shares(t.getProject())
                            ? "In carico a " + name(t.getTutor())
                            : "In carico nel progetto " + t.getProject().getName());
        }
        Optional<Ticket> ticket = blockingTicket(beneficiary, viewer.me());
        if (ticket.isPresent()) {
            Ticket t = ticket.get();
            throw new ConflictException(viewer.shares(t.getProject())
                    ? "Ha una segnalazione aperta con " + name(t.getTutor())
                    : "Ha una segnalazione aperta nel progetto " + t.getProject().getName());
        }
    }

    private Optional<Tutoring> openTutoring(Beneficiary beneficiary) {
        return tutoringRepository.findByBeneficiaryIdAndClosedAtIsNull(beneficiary.getId());
    }

    /** La segnalazione aperta che blocca l'avvio: solo quella di un altro Tutor, non la propria (PO, 02/12). */
    private Optional<Ticket> blockingTicket(Beneficiary beneficiary, AppUser me) {
        return ticketRepository.findFirstByBeneficiaryIdAndStatusNot(beneficiary.getId(), TicketStatus.CLOSED)
                .filter(t -> !t.getTutor().getId().equals(me.getId()));
    }

    private static TutoringNoticeDTO notice(Viewer viewer, Project project, AppUser tutor, LocalDate startedAt,
            String id, List<TutoringTicketDTO> tickets, boolean diary) {
        boolean mine = tutor.getId().equals(viewer.me().getId());
        boolean shared = mine || viewer.shares(project);
        return new TutoringNoticeDTO(project.getName(), shared ? name(tutor) : null, shared ? startedAt : null, mine,
                id, tickets, diary);
    }

    /**
     * Il tutoraggio, per il diario degli incontri (US-1404): al suo Tutor e ai Tutor del progetto; non al Call Center
     * né all'ADMIN, che pure vedono tutto il resto.
     */
    private static String diaryId(Viewer viewer, Tutoring tutoring) {
        boolean tutor = viewer.me().hasRole(Role.TUTOR);
        boolean sees = tutoring.getTutor().getId().equals(viewer.me().getId())
                || viewer.projectIds().contains(tutoring.getProject().getId());
        return tutor && sees ? TsidMapper.toExternal(tutoring.getId()) : null;
    }

    private Viewer viewer() {
        AppUser me = currentAppUserService.getCurrentAppUser();
        Set<Long> projectIds = userProjectRepository.findByIdUserId(me.getId()).stream()
                .map(up -> up.getId().getProjectId())
                .collect(Collectors.toSet());
        return new Viewer(me, currentAppUserService.hasGlobalVisibility(), projectIds);
    }

    private static String name(AppUser user) {
        return user.getFirstName() + " " + user.getLastName();
    }

    /** Chi guarda: i suoi progetti e se vede tutto (Call Center, ADMIN). */
    private record Viewer(AppUser me, boolean global, Set<Long> projectIds) {
        boolean shares(Project project) {
            return global || projectIds.contains(project.getId());
        }
    }
}
