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
import it.nexus.domain.audit.AuditChanges;
import it.nexus.domain.dto.ReferenceItemDTO;
import it.nexus.domain.dto.TutoringCloseDTO;
import it.nexus.domain.dto.TutoringItemDTO;
import it.nexus.domain.dto.TutoringPageDTO;
import it.nexus.domain.dto.TutoringStartDTO;
import it.nexus.domain.dto.TutoringStartedDTO;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.ReferenceMapper;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.CareAgencyRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringMeetingRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.services.AuditService;
import it.nexus.services.CurrentAppUserService;
import it.nexus.services.TutoringRules;
import it.nexus.services.TutoringService;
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
    private final Clock clock;

    @Override
    public TutoringStartedDTO start(TutoringStartDTO dto) {
        AppUser me = currentAppUserService.getCurrentAppUser();
        Project project = myTutoringProject(me, dto.projectId());
        // un anonimizzato non ha più il codice fiscale: non si trova e non si avvia
        String code = dto.fiscalCode().strip().toUpperCase(Locale.ROOT);
        Beneficiary beneficiary = beneficiaryRepository.findByFiscalCode(code)
                .filter(b -> b.getAnonymizedAt() == null)
                .orElseThrow(() -> new NotFoundException("Nessun beneficiario ha questo codice fiscale"));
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

        // il vincolo uq_tutoring_open_beneficiary copre due avvii nello stesso istante
        Tutoring tutoring = tutoringRepository.saveAndFlush(new Tutoring(beneficiary, project, me, startDate));
        if (agency != null) {
            beneficiary.setCareAgency(agency);
        }
        // nuova attività: non è più da anonimizzare (US-1303, US-1403)
        beneficiary.clearAnonymizationDue();
        // la sua segnalazione aperta nello stesso progetto si collega da sola (US-1407, PO 02/12)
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
                        // l'ente scelto adesso entra nella scheda: come nelle modifiche, solo che è cambiato (GDPR)
                        .merge(agency == null ? AuditChanges.of() : AuditChanges.of().redacted("careAgency")),
                null);
        return new TutoringStartedDTO(tutoringId, TsidMapper.toExternal(beneficiary.getId()));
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
        LocalDate closeDate = notFuture("closeDate", dto.closeDate(), "La data di chiusura non può essere futura");
        if (closeDate.isBefore(tutoring.getStartedAt())) {
            throw new FieldValidationException("closeDate",
                    "La data di chiusura non può essere prima dell'avvio (" + DATE.format(tutoring.getStartedAt())
                            + ")");
        }
        LocalDate lastMeeting = meetingRepository.lastDate(tutoring.getId());
        if (lastMeeting != null && closeDate.isBefore(lastMeeting)) {
            throw new FieldValidationException("closeDate",
                    "La data di chiusura non può essere prima dell'ultimo incontro (" + DATE.format(lastMeeting) + ")");
        }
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
