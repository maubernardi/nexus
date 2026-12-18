package it.nexus.services.impl;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.config.TimeConfig;
import it.nexus.domain.AppUser;
import it.nexus.domain.MeetingType;
import it.nexus.domain.Tutoring;
import it.nexus.domain.TutoringMeeting;
import it.nexus.domain.UserProject;
import it.nexus.domain.audit.AuditChanges;
import it.nexus.domain.dto.MeetingDTO;
import it.nexus.domain.dto.MeetingFormDTO;
import it.nexus.domain.dto.ReferenceItemDTO;
import it.nexus.domain.dto.TutoringDiaryDTO;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.Role;
import it.nexus.mapper.ReferenceMapper;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.MeetingTypeRepository;
import it.nexus.repository.TutoringMeetingRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.services.AuditService;
import it.nexus.services.BeneficiaryVisibility;
import it.nexus.services.CurrentAppUserService;
import it.nexus.services.TutoringDiaryService;
import it.nexus.web.errors.ConflictException;
import it.nexus.web.errors.FieldValidationException;
import it.nexus.web.errors.NotFoundException;
import lombok.RequiredArgsConstructor;

/**
 * Diario degli incontri (US-1404). Lo scrive e lo corregge il Tutor del tutoraggio finché è aperto (Q17); le note le
 * leggono lui, il Coordinatore del progetto e il Tutor a cui è stato spostato (US-1409), gli altri Tutor del progetto
 * vedono date e tipologie (Q20); chi non è del
 * progetto non lo vede, e nemmeno il Call Center (PO, 30/11), tranne i tutoraggi chiusi: date e tipologie a ogni Tutor
 * che vede la scheda (US-1406). Le note non vanno mai nell'audit né nei log.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class TutoringDiaryServiceImpl implements TutoringDiaryService {

    private final TutoringRepository tutoringRepository;
    private final TutoringMeetingRepository meetingRepository;
    private final MeetingTypeRepository meetingTypeRepository;
    private final UserProjectRepository userProjectRepository;
    private final CurrentAppUserService currentAppUserService;
    private final BeneficiaryVisibility beneficiaryVisibility;
    private final ReferenceMapper referenceMapper;
    private final AuditService auditService;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public TutoringDiaryDTO diary(String tutoringId) {
        Tutoring tutoring = findTutoring(tutoringId);
        Access access = access(tutoring);
        if (!tutoring.isWithDiary()) {
            // presa in carico in un progetto senza il tutoraggio (US-1413): il diario non c'è
            throw new NotFoundException("Questa presa in carico non ha il diario degli incontri");
        }
        List<MeetingDTO> meetings = meetingRepository.findByTutoringIdOrderByDateDescIdDesc(tutoring.getId()).stream()
                .map(m -> toDto(m, access.notes()))
                .toList();
        List<ReferenceItemDTO> types = access.writes()
                ? allowedTypes(tutoring).stream().map(referenceMapper::toDto).toList()
                : List.of();
        AppUser tutor = tutoring.getTutor();
        return new TutoringDiaryDTO(TsidMapper.toExternal(tutoring.getId()),
                tutor.getFirstName() + " " + tutor.getLastName(), access.notes(), access.writes(), meetings, types);
    }

    @Override
    public MeetingDTO add(String tutoringId, MeetingFormDTO form) {
        Tutoring tutoring = writableTutoring(tutoringId);
        MeetingType type = chosenType(tutoring, form.meetingTypeId(), null);
        LocalDate date = pastDate(form.date());
        TutoringMeeting meeting = meetingRepository.saveAndFlush(
                new TutoringMeeting(tutoring, date, type, form.notes().strip()));
        // nuova attività: non è più da anonimizzare (US-1303, US-1314)
        tutoring.getBeneficiary().clearAnonymizationDue();
        auditService.record(AuditEntityType.BENEFICIARY, tutoring.getBeneficiary().getId(), "MEETING_ADDED",
                AuditChanges.of()
                        .value("tutoring", null, TsidMapper.toExternal(tutoring.getId()))
                        .value("meeting", null, TsidMapper.toExternal(meeting.getId()))
                        .value("date", null, date.toString())
                        .value("type", null, type.getCode())
                        .redacted("notes"),
                null);
        return toDto(meeting, true);
    }

    @Override
    public MeetingDTO correct(String tutoringId, String meetingId, MeetingFormDTO form) {
        Tutoring tutoring = writableTutoring(tutoringId);
        TutoringMeeting meeting = Optional.ofNullable(TsidMapper.toInternal(meetingId))
                .flatMap(id -> meetingRepository.findByIdAndTutoringId(id, tutoring.getId()))
                .orElseThrow(() -> new NotFoundException("Incontro non trovato"));
        // una tipologia disattivata dopo resta all'incontro che la usa (US-1402)
        MeetingType type = chosenType(tutoring, form.meetingTypeId(), meeting.getType());
        LocalDate date = pastDate(form.date());
        String notes = form.notes().strip();
        AuditChanges changes = AuditChanges.of()
                .value("date", meeting.getDate().toString(), date.toString())
                .value("type", meeting.getType().getCode(), type.getCode())
                .redactedIfChanged("notes", meeting.getNotes(), notes);
        meeting.correct(date, type, notes);
        meetingRepository.saveAndFlush(meeting);
        tutoring.getBeneficiary().clearAnonymizationDue();
        auditService.record(AuditEntityType.BENEFICIARY, tutoring.getBeneficiary().getId(), "MEETING_CORRECTED",
                AuditChanges.of()
                        .value("tutoring", null, TsidMapper.toExternal(tutoring.getId()))
                        .value("meeting", null, TsidMapper.toExternal(meeting.getId()))
                        .merge(changes),
                null);
        return toDto(meeting, true);
    }

    /** Chi guarda il diario: il Tutor del tutoraggio scrive (se è aperto) e legge le note, il Coordinatore le legge. */
    private record Access(boolean notes, boolean writes) {
    }

    private Access access(Tutoring tutoring) {
        AppUser me = currentAppUserService.getCurrentAppUser();
        if (!me.hasRole(Role.TUTOR)) {
            throw new NotFoundException("Presa in carico non trovata");
        }
        if (tutoring.getTutor().getId().equals(me.getId())) {
            return new Access(true, tutoring.isOpen());
        }
        if (continuedBy(tutoring, me)) {
            return new Access(true, false);
        }
        Optional<UserProject> assignment = userProjectRepository
                .findById(new UserProject.Id(me.getId(), tutoring.getProject().getId()));
        if (assignment.isPresent()) {
            return new Access(assignment.get().isCoordinator(), false);
        }
        // un tutoraggio chiuso, anche di un altro progetto: date e tipologie a chi vede la scheda (US-1406)
        if (!tutoring.isOpen() && beneficiaryVisibility.canSee(tutoring.getBeneficiary())) {
            return new Access(false, false);
        }
        throw new NotFoundException("Presa in carico non trovata");
    }

    /**
     * Il Tutor segue una presa in carico nata da questa per spostamento, anche a catena (US-1409; PO, 09/12): continua
     * lo stesso lavoro e ne legge le note. Ogni presa in carico ne continua al più una, e le catene sono corte.
     */
    private boolean continuedBy(Tutoring tutoring, AppUser me) {
        Optional<Tutoring> next = tutoringRepository.findByTransferredFromId(tutoring.getId());
        while (next.isPresent()) {
            if (next.get().getTutor().getId().equals(me.getId())) {
                return true;
            }
            next = tutoringRepository.findByTransferredFromId(next.get().getId());
        }
        return false;
    }

    private Tutoring findTutoring(String tutoringId) {
        return Optional.ofNullable(TsidMapper.toInternal(tutoringId))
                .flatMap(tutoringRepository::findById)
                .orElseThrow(() -> new NotFoundException("Presa in carico non trovata"));
    }

    /** La presa in carico che l'utente corrente può scrivere: la sua, aperta, con il diario (US-1413). */
    private Tutoring writableTutoring(String tutoringId) {
        Tutoring tutoring = findTutoring(tutoringId);
        if (!tutoring.isWithDiary()) {
            throw new ConflictException("Nel progetto " + tutoring.getProject().getName()
                    + " la presa in carico non ha il diario degli incontri: il tutoraggio è spento");
        }
        if (!access(tutoring).writes()) {
            throw new AccessDeniedException(tutoring.isOpen()
                    ? "Il diario lo scrive il Tutor della presa in carico"
                    : "La presa in carico è chiusa: il diario non si modifica");
        }
        return tutoring;
    }

    /** Tipologie ammesse: le attive del progetto, per nome, e «Pregresso» in fondo (US-1402). */
    private List<MeetingType> allowedTypes(Tutoring tutoring) {
        Stream<MeetingType> project = tutoring.getProject().getMeetingTypes().stream()
                .filter(MeetingType::isActive)
                .filter(t -> !t.isPrior())
                .sorted(Comparator.comparing(MeetingType::getName, String.CASE_INSENSITIVE_ORDER));
        return Stream.concat(project, meetingTypeRepository.findByCode(MeetingType.PRIOR).stream()).toList();
    }

    private MeetingType chosenType(Tutoring tutoring, String typeId, MeetingType current) {
        Long id = TsidMapper.toInternal(typeId);
        return Stream.concat(allowedTypes(tutoring).stream(), Stream.ofNullable(current))
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new FieldValidationException("meetingTypeId",
                        "Scegli una tipologia del progetto"));
    }

    /** Solo incontri già fatti (PO, 30/11): oggi in ora italiana al più tardi. */
    private LocalDate pastDate(LocalDate date) {
        if (date.isAfter(LocalDate.now(clock.withZone(TimeConfig.ZONE)))) {
            throw new FieldValidationException("date", "La data dell'incontro non può essere futura");
        }
        return date;
    }

    private MeetingDTO toDto(TutoringMeeting meeting, boolean notes) {
        return new MeetingDTO(TsidMapper.toExternal(meeting.getId()), meeting.getDate(),
                referenceMapper.toDto(meeting.getType()), notes ? meeting.getNotes() : null);
    }
}
