package it.nexus.services;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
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
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.ReferenceMapper;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.web.errors.ConflictException;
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
     * Tutoraggio nella scheda del beneficiario, come lo vede l'utente corrente; con {@code withHistory} anche i
     * tutoraggi chiusi (US-1406), solo per chi vede la scheda.
     */
    public BeneficiaryTutoringDTO statusFor(Beneficiary beneficiary, boolean withHistory) {
        Viewer viewer = viewer();
        TutoringNoticeDTO open = openTutoring(beneficiary)
                .map(t -> notice(viewer, t.getProject(), t.getTutor(), t.getStartedAt(), diaryId(viewer, t)))
                .orElse(null);
        TutoringNoticeDTO openTicket = blockingTicket(beneficiary, viewer.me())
                .map(t -> notice(viewer, t.getProject(), t.getTutor(), null, null))
                .orElse(null);
        List<Project> projects = startProjects(viewer.me());
        boolean startable = !projects.isEmpty() && open == null && openTicket == null
                && beneficiary.getFiscalCode() != null && beneficiary.getAnonymizedAt() == null;
        boolean closable = openTutoring(beneficiary).map(this::canClose).orElse(false);
        List<TutoringHistoryDTO> history = withHistory ? history(beneficiary, viewer) : List.of();
        return new BeneficiaryTutoringDTO(open, openTicket, projects.stream().map(referenceMapper::toDto).toList(),
                startable, closable, history);
    }

    /**
     * Tutoraggi chiusi, dal più recente (US-1406): progetto, Tutor, date ed esito anche di altri progetti; il diario
     * (l'id) ai Tutor, non al Call Center né all'ADMIN.
     */
    private List<TutoringHistoryDTO> history(Beneficiary beneficiary, Viewer viewer) {
        boolean tutor = viewer.me().hasRole(Role.TUTOR);
        return tutoringRepository.findByBeneficiaryIdAndClosedAtIsNotNullOrderByClosedAtDescIdDesc(beneficiary.getId())
                .stream()
                .map(t -> new TutoringHistoryDTO(tutor ? TsidMapper.toExternal(t.getId()) : null,
                        t.getProject().getName(), name(t.getTutor()), t.getStartedAt(), t.getClosedAt(),
                        t.getOutcome()))
                .toList();
    }

    /** Chiude il tutoraggio (US-1405) il suo Tutor o il Coordinatore del progetto, con il ruolo Tutor. */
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

    /** Progetti attivi del Tutor con il tutoraggio acceso, per nome; vuoto per chi non è Tutor. */
    public List<Project> startProjects(AppUser me) {
        if (!me.hasRole(Role.TUTOR)) {
            return List.of();
        }
        return userProjectRepository.findByUserIdWithProject(me.getId()).stream()
                .map(UserProject::getProject)
                .filter(p -> p.isActive() && p.isTutoringEnabled())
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
                    ? "Lo segui già tu in tutoraggio"
                    : viewer.shares(t.getProject())
                            ? "In tutoraggio con " + name(t.getTutor())
                            : "In tutoraggio nel progetto " + t.getProject().getName());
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
            String id) {
        boolean mine = tutor.getId().equals(viewer.me().getId());
        boolean shared = mine || viewer.shares(project);
        return new TutoringNoticeDTO(project.getName(), shared ? name(tutor) : null, shared ? startedAt : null, mine,
                id);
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
