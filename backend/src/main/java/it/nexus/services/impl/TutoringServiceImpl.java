package it.nexus.services.impl;

import java.text.Normalizer;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.config.TimeConfig;
import it.nexus.domain.AppUser;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.CareAgency;
import it.nexus.domain.Project;
import it.nexus.domain.Ticket;
import it.nexus.domain.Tutoring;
import it.nexus.domain.UserProject;
import it.nexus.domain.audit.AuditChanges;
import it.nexus.domain.dto.ReferenceItemDTO;
import it.nexus.domain.dto.TutorOptionDTO;
import it.nexus.domain.dto.TutoringCloseDTO;
import it.nexus.domain.dto.TutoringItemDTO;
import it.nexus.domain.dto.TutoringPageDTO;
import it.nexus.domain.dto.TutoringStartDTO;
import it.nexus.domain.dto.TutoringStartedDTO;
import it.nexus.domain.dto.TutoringTransferDTO;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.NotificationType;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.ReferenceMapper;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.CareAgencyRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringMeetingRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.services.AuditService;
import it.nexus.services.BeneficiaryVisibility;
import it.nexus.services.CurrentAppUserService;
import it.nexus.services.NotificationService;
import it.nexus.services.TutoringRules;
import it.nexus.services.TutoringService;
import it.nexus.services.TutoringTransfer;
import it.nexus.web.errors.BadRequestException;
import it.nexus.web.errors.ConflictException;
import it.nexus.web.errors.FieldValidationException;
import it.nexus.web.errors.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class TutoringServiceImpl implements TutoringService {

    /** Id che non è di nessun progetto: un filtro non valido, o nessun progetto coordinato. */
    private static final long NO_MATCH = -1L;

    /** Date nei messaggi: 03/12/2026. */
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final TutoringRepository tutoringRepository;
    private final TicketRepository ticketRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final CareAgencyRepository careAgencyRepository;
    private final TutoringMeetingRepository meetingRepository;
    private final UserProjectRepository userProjectRepository;
    private final TutoringRules tutoringRules;
    private final CurrentAppUserService currentAppUserService;
    private final ReferenceMapper referenceMapper;
    private final AuditService auditService;
    private final BeneficiaryVisibility beneficiaryVisibility;
    private final AppUserRepository appUserRepository;
    private final TutoringTransfer tutoringTransfer;
    private final NotificationService notificationService;
    private final Clock clock;

    @Override
    public TutoringStartedDTO start(TutoringStartDTO dto) {
        AppUser me = currentAppUserService.getCurrentAppUser();
        Project project = myTutoringProject(me, dto.projectId());
        String code = dto.fiscalCode().strip().toUpperCase(Locale.ROOT);
        Beneficiary beneficiary = dto.beneficiaryId() == null || dto.beneficiaryId().isBlank() ? byFiscalCode(code)
                : byIdWithFiscalCode(dto.beneficiaryId(), code);
        tutoringRules.requireNoOpenTutoringOrTicket(beneficiary);
        // l'ente che lo ha in carico serve per la presa in carico (PO, 10/12): se manca lo sceglie chi la avvia
        CareAgency agency = beneficiary.getCareAgency() == null ? chosenCareAgency(dto.careAgencyId()) : null;
        LocalDate startDate = notFuture("startDate", dto.startDate(), "La data di avvio non può essere futura");
        Optional<LocalDate> previous = tutoringRepository
                .findFirstByBeneficiaryIdAndClosedAtIsNotNullOrderByClosedAtDesc(beneficiary.getId())
                .map(Tutoring::getClosedAt);
        if (previous.isPresent() && startDate.isBefore(previous.get())) {
            throw new FieldValidationException("startDate", "La data di avvio non può essere prima della chiusura della "
                    + "presa in carico precedente (" + DATE.format(previous.get()) + ")");
        }

        // il codice scritto nella finestra entra nella scheda (US-208): come nelle modifiche, solo che è cambiato (GDPR)
        AuditChanges profile = AuditChanges.of();
        if (beneficiary.getFiscalCode() == null) {
            beneficiary.setFiscalCode(code);
            profile.redacted("fiscalCode");
        }
        if (agency != null) {
            beneficiary.setCareAgency(agency);
            profile.redacted("careAgency");
        }
        return open(beneficiary, project, me, startDate, profile);
    }

    @Override
    public void startAtCensus(Beneficiary beneficiary, String projectId, LocalDate startDate) {
        // il beneficiario è appena nato: niente prese in carico, segnalazioni o chiusure precedenti
        open(beneficiary, censusProject(projectId), currentAppUserService.getCurrentAppUser(),
                censusStartDate(startDate), AuditChanges.of());
    }

    @Override
    public void checkCensus(String projectId, LocalDate startDate) {
        censusProject(projectId);
        censusStartDate(startDate);
    }

    private Project censusProject(String projectId) {
        if (projectId == null || projectId.isBlank()) {
            throw new FieldValidationException("projectId", "Scegli il progetto");
        }
        return myTutoringProject(currentAppUserService.getCurrentAppUser(), projectId);
    }

    private LocalDate censusStartDate(LocalDate startDate) {
        if (startDate == null) {
            throw new FieldValidationException("startDate", "Scrivi la data di avvio");
        }
        return notFuture("startDate", startDate, "La data di avvio non può essere futura");
    }

    /**
     * Apre la presa in carico: il vincolo uq_tutoring_open_beneficiary copre due avvii nello stesso istante. La
     * segnalazione aperta del Tutor nello stesso progetto si collega da sola (US-1407, PO 02/12). {@code profile}: i
     * dati entrati nella scheda con la presa in carico, solo come cambiati.
     */
    private TutoringStartedDTO open(Beneficiary beneficiary, Project project, AppUser me, LocalDate startDate,
            AuditChanges profile) {
        Tutoring tutoring = tutoringRepository.saveAndFlush(new Tutoring(beneficiary, project, me, startDate));
        // nuova attività: non è più da anonimizzare (US-1303, US-1403)
        beneficiary.clearAnonymizationDue();
        Optional<Ticket> linked = ticketRepository
                .findFirstByBeneficiaryIdAndStatusNot(beneficiary.getId(), TicketStatus.CLOSED)
                .filter(t -> t.getTutor().getId().equals(me.getId()) && t.getProject().getId().equals(project.getId()));
        linked.ifPresent(t -> t.setTutoring(tutoring));
        String tutoringId = TsidMapper.toExternal(tutoring.getId());
        auditService.record(AuditEntityType.BENEFICIARY, beneficiary.getId(), "TUTORING_STARTED",
                AuditChanges.of().value("project", null, project.getCode()).value("tutoring", null, tutoringId)
                        .value("startDate", null, startDate.toString())
                        .value("ticketNumber", null, linked.map(Ticket::getNumber).orElse(null))
                        .value("withDiary", null, tutoring.isWithDiary())
                        .merge(profile),
                null);
        return new TutoringStartedDTO(tutoringId, TsidMapper.toExternal(beneficiary.getId()));
    }

    /** Dalla ricerca per codice fiscale: un anonimizzato non ha più il codice, non si trova e non si avvia. */
    private Beneficiary byFiscalCode(String code) {
        return beneficiaryRepository.findByFiscalCode(code)
                .filter(b -> b.getAnonymizedAt() == null)
                .orElseThrow(() -> new NotFoundException("Nessun beneficiario ha questo codice fiscale"));
    }

    /**
     * Dalla scheda del beneficiario (US-208). Con il codice nella scheda, quello scritto deve essere lo stesso: chi lo
     * conosce può prenderlo in carico anche se non ne vede la scheda, come dalla ricerca. Senza il codice, la scheda
     * deve essere visibile e il codice libero: entra nella scheda con la presa in carico.
     */
    private Beneficiary byIdWithFiscalCode(String beneficiaryId, String code) {
        Beneficiary beneficiary = Optional.ofNullable(TsidMapper.toInternal(beneficiaryId))
                .flatMap(beneficiaryRepository::findById)
                .filter(b -> b.getAnonymizedAt() == null)
                .filter(b -> b.getFiscalCode() != null || beneficiaryVisibility.canSee(b))
                .orElseThrow(() -> new NotFoundException("Beneficiario non trovato"));
        if (beneficiary.getFiscalCode() != null && !beneficiary.getFiscalCode().equals(code)) {
            throw new FieldValidationException("fiscalCode", "Non è il codice fiscale del beneficiario");
        }
        if (beneficiary.getFiscalCode() == null && beneficiaryRepository.existsByFiscalCode(code)) {
            throw new FieldValidationException("fiscalCode", "Questo codice fiscale è già registrato per un altro"
                    + " beneficiario: lo trovi con «Trova con il codice fiscale» in «I miei beneficiari»");
        }
        return beneficiary;
    }

    /** L'ente scelto con la presa in carico: obbligatorio se la scheda non ce l'ha, e attivo (PO, 10/12). */
    private CareAgency chosenCareAgency(String careAgencyId) {
        if (careAgencyId == null || careAgencyId.isBlank()) {
            throw new FieldValidationException("careAgencyId", "Scegli l'ente che lo ha in carico");
        }
        return Optional.ofNullable(TsidMapper.toInternal(careAgencyId))
                .flatMap(careAgencyRepository::findById)
                .filter(CareAgency::isActive)
                .orElseThrow(() -> new FieldValidationException("careAgencyId", "Ente non valido"));
    }

    @Override
    public void close(String tutoringId, TutoringCloseDTO dto) {
        Tutoring tutoring = Optional.ofNullable(TsidMapper.toInternal(tutoringId))
                .flatMap(tutoringRepository::findById)
                .orElseThrow(() -> new NotFoundException("Presa in carico non trovata"));
        if (!tutoringRules.canClose(tutoring)) {
            throw new AccessDeniedException("La presa in carico la chiude il suo Tutor o il Coordinatore del progetto");
        }
        if (!tutoring.isOpen()) {
            throw new ConflictException("La presa in carico è già chiusa");
        }
        if (!dto.outcome().isChoosable()) {
            throw new FieldValidationException("outcome",
                    "«Spostato a un altro Tutor» non si sceglie: usa «Sposta a un altro Tutor»");
        }
        LocalDate closeDate = endDate(tutoring, "closeDate", dto.closeDate(), "La data di chiusura");
        tutoring.close(closeDate, dto.outcome());
        tutoringRepository.saveAndFlush(tutoring);
        auditService.record(AuditEntityType.BENEFICIARY, tutoring.getBeneficiary().getId(), "TUTORING_CLOSED",
                AuditChanges.of()
                        .value("tutoring", null, TsidMapper.toExternal(tutoring.getId()))
                        .value("outcome", null, dto.outcome().name())
                        .value("closeDate", null, closeDate.toString()),
                null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TutorOptionDTO> transferTargets(String tutoringId) {
        Tutoring tutoring = transferable(tutoringId);
        return userProjectRepository.findActiveTutorsOf(tutoring.getProject().getId()).stream()
                .filter(u -> !u.getId().equals(tutoring.getTutor().getId()))
                .map(u -> new TutorOptionDTO(TsidMapper.toExternal(u.getId()), u.getFirstName() + " " + u.getLastName()))
                .toList();
    }

    @Override
    public void transfer(String tutoringId, TutoringTransferDTO dto) {
        Tutoring tutoring = transferable(tutoringId);
        AppUser target = Optional.ofNullable(TsidMapper.toInternal(dto.tutorId())).flatMap(appUserRepository::findById)
                .filter(u -> u.hasRole(Role.TUTOR) && u.isActive())
                .orElseThrow(() -> new FieldValidationException("tutorId", "Scegli un Tutor attivo"));
        if (target.getId().equals(tutoring.getTutor().getId())) {
            throw new FieldValidationException("tutorId", "È già il Tutor della presa in carico: scegline un altro");
        }
        if (!userProjectRepository.existsById(new UserProject.Id(target.getId(), tutoring.getProject().getId()))) {
            throw new FieldValidationException("tutorId",
                    "Il Tutor scelto non è assegnato al progetto " + tutoring.getProject().getName());
        }
        LocalDate on = endDate(tutoring, "transferDate", dto.transferDate(), "La data dello spostamento");
        Tutoring next = tutoringTransfer.transfer(tutoring, target, on);
        notificationService.notify(target, NotificationType.TUTORING_TRANSFERRED, next);
    }

    /** La presa in carico aperta che l'utente corrente può spostare (US-1409). */
    private Tutoring transferable(String tutoringId) {
        Tutoring tutoring = Optional.ofNullable(TsidMapper.toInternal(tutoringId))
                .flatMap(tutoringRepository::findById)
                .orElseThrow(() -> new NotFoundException("Presa in carico non trovata"));
        if (!tutoringRules.canTransfer(tutoring)) {
            throw new AccessDeniedException("La presa in carico la sposta il Coordinatore del progetto o l'ADMIN");
        }
        if (!tutoring.isOpen()) {
            throw new ConflictException("La presa in carico è già chiusa");
        }
        return tutoring;
    }

    /**
     * Il giorno in cui la presa in carico finisce, per chiusura o spostamento (PO, 03/12; US-1409): non futuro, non
     * prima dell'avvio né dell'ultimo incontro del diario.
     */
    private LocalDate endDate(Tutoring tutoring, String field, LocalDate date, String what) {
        notFuture(field, date, what + " non può essere futura");
        if (date.isBefore(tutoring.getStartedAt())) {
            throw new FieldValidationException(field,
                    what + " non può essere prima dell'avvio (" + DATE.format(tutoring.getStartedAt()) + ")");
        }
        LocalDate lastMeeting = meetingRepository.lastDate(tutoring.getId());
        if (lastMeeting != null && date.isBefore(lastMeeting)) {
            throw new FieldValidationException(field,
                    what + " non può essere prima dell'ultimo incontro (" + DATE.format(lastMeeting) + ")");
        }
        return date;
    }

    @Override
    @Transactional(readOnly = true)
    public TutoringPageDTO mine(String search, String projectId, int page, int size) {
        if (page < 0) {
            throw new BadRequestException("Pagina non valida: %d", page);
        }
        if (!PAGE_SIZES.contains(size)) {
            throw new BadRequestException("Prese in carico per pagina: uno tra %s", PAGE_SIZES);
        }
        AppUser me = currentAppUserService.getCurrentAppUser();
        Set<Long> coordinated = userProjectRepository.findCoordinatedBy(me.getId()).stream()
                .map(up -> up.getProject().getId())
                .collect(Collectors.toSet());
        List<Tutoring> visible = tutoringRepository.findOpenVisibleTo(me.getId(),
                coordinated.isEmpty() ? Set.of(NO_MATCH) : coordinated);

        List<ReferenceItemDTO> projects = visible.stream()
                .map(Tutoring::getProject)
                .distinct()
                .sorted(Comparator.comparing((Project p) -> p.getName().toLowerCase(Locale.ROOT))
                        .thenComparing(Project::getId))
                .map(referenceMapper::toDto)
                .toList();
        Long project = projectFilter(projectId);
        List<String> words = words(search);
        List<Tutoring> matching = visible.stream()
                .filter(t -> project == null || t.getProject().getId().equals(project))
                .filter(t -> words.stream().allMatch(fold(fullName(t.getBeneficiary()))::contains))
                .sorted(Comparator.comparing((Tutoring t) -> fold(t.getBeneficiary().getLastName()))
                        .thenComparing(t -> fold(t.getBeneficiary().getFirstName()))
                        .thenComparing(Tutoring::getId))
                .toList();
        List<Tutoring> shown = matching.stream().skip((long) page * size).limit(size).toList();
        // ultimo incontro e numero di incontri della pagina (US-1404)
        Map<Long, TutoringMeetingRepository.Summary> meetings = shown.isEmpty() ? Map.of()
                : meetingRepository.summaries(shown.stream().map(Tutoring::getId).toList()).stream()
                        .collect(Collectors.toMap(TutoringMeetingRepository.Summary::getTutoringId, m -> m));
        List<TutoringItemDTO> items = shown.stream().map(t -> item(t, me, meetings.get(t.getId()))).toList();
        return new TutoringPageDTO(items, matching.size(), page, size, projects);
    }

    private static TutoringItemDTO item(Tutoring t, AppUser me, TutoringMeetingRepository.Summary meetings) {
        Beneficiary b = t.getBeneficiary();
        AppUser tutor = t.getTutor();
        return new TutoringItemDTO(TsidMapper.toExternal(t.getId()), TsidMapper.toExternal(b.getId()),
                b.getFirstName(), b.getLastName(), t.getProject().getName(),
                tutor.getFirstName() + " " + tutor.getLastName(), t.getStartedAt(), tutor.getId().equals(me.getId()),
                meetings == null ? null : meetings.getLastDate(), meetings == null ? 0 : meetings.getCount(),
                t.isWithDiary());
    }

    /** Id interno del progetto del filtro: {@code null} senza filtro; un id non valido non è di nessun progetto. */
    private static Long projectFilter(String projectId) {
        if (projectId == null || projectId.isBlank()) {
            return null;
        }
        Long id = TsidMapper.toInternal(projectId.strip());
        return id == null ? NO_MATCH : id;
    }

    private static String fullName(Beneficiary b) {
        return b.getFirstName() + " " + b.getLastName();
    }

    private static List<String> words(String search) {
        return search == null ? List.of()
                : Arrays.stream(fold(search).split("\\s+")).filter(w -> !w.isEmpty()).toList();
    }

    /** Minuscole e senza accenti, per la ricerca e l'ordine. */
    private static String fold(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }

    /** Le date del tutoraggio sono di giorni già arrivati, in ora italiana (PO, 03/12). */
    private LocalDate notFuture(String field, LocalDate date, String message) {
        if (date.isAfter(LocalDate.now(clock.withZone(TimeConfig.ZONE)))) {
            throw new FieldValidationException(field, message);
        }
        return date;
    }

    /** Progetto del Tutor con il tutoraggio acceso; altrimenti errore sul campo. */
    private Project myTutoringProject(AppUser me, String projectId) {
        Long id = TsidMapper.toInternal(projectId);
        return Optional.ofNullable(id)
                .flatMap(pid -> tutoringRules.startProjects(me).stream().filter(p -> p.getId().equals(pid)).findFirst())
                .orElseThrow(() -> new FieldValidationException("projectId",
                        "Scegli uno dei tuoi progetti attivi"));
    }
}
