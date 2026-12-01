package it.nexus.services.impl;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.domain.AbstractCreationAuditingEntity;
import it.nexus.domain.CompanyAuditEvent;
import it.nexus.domain.RemovedCompanyExclusion;
import it.nexus.domain.Ticket;
import it.nexus.domain.TicketCompanyBlacklist;
import it.nexus.domain.dto.CompanyHistoryDTO;
import it.nexus.domain.enumeration.AppointmentFailureCause;
import it.nexus.domain.enumeration.CompanyEventType;
import it.nexus.domain.enumeration.Role;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.CompanyAuditEventRepository;
import it.nexus.repository.CompanyRepository;
import it.nexus.repository.RemovedCompanyExclusionRepository;
import it.nexus.repository.TicketCompanyBlacklistRepository;
import it.nexus.services.CompanyHistoryService;
import it.nexus.services.UserDisplayNameService;
import it.nexus.web.errors.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CompanyHistoryServiceImpl implements CompanyHistoryService {

    /** Tipo degli eventi che vengono dalle esclusioni dell'azienda per una segnalazione. */
    static final String EXCLUSION = "ESCLUSIONE";

    /** Tipo degli eventi che vengono dalle esclusioni tolte (US-606). */
    static final String EXCLUSION_REMOVED = "ESCLUSIONE_TOLTA";

    private final CompanyRepository companyRepository;
    private final CompanyAuditEventRepository eventRepository;
    private final TicketCompanyBlacklistRepository blacklistRepository;
    private final RemovedCompanyExclusionRepository removedExclusionRepository;
    private final UserDisplayNameService userDisplayNameService;

    @Override
    public CompanyHistoryDTO history(String companyId) {
        Long id = Optional.ofNullable(TsidMapper.toInternal(companyId))
                .flatMap(companyRepository::findById)
                .orElseThrow(() -> new NotFoundException("Azienda non trovata"))
                .getId();
        List<CompanyAuditEvent> events = eventRepository.findWithTicketByCompanyId(id);
        List<TicketCompanyBlacklist> exclusions = blacklistRepository.findByIdCompanyId(id);
        List<RemovedCompanyExclusion> removed = removedExclusionRepository.findByCompanyId(id);
        Map<String, String> names = userDisplayNameService.displayNames(Stream.of(
                Stream.concat(events.stream(), exclusions.stream()).map(AbstractCreationAuditingEntity::getCreatedBy),
                removed.stream().flatMap(x -> Stream.of(x.getExcludedBy(), x.getCreatedBy())))
                .flatMap(Function.identity()).toList());

        // un'esclusione tolta conserva l'evento dell'esclusione e aggiunge quello della rimozione (US-606)
        List<CompanyHistoryDTO.Event> items = Stream.of(
                events.stream().map(e -> event(e.getCreatedAt(), e.getEventType(), e.getTicket(), describe(e),
                        names.get(e.getCreatedBy()), e.getActorRoles())),
                exclusions.stream().map(x -> event(x.getCreatedAt(), EXCLUSION, x.getTicket(), x.getReason(),
                        names.get(x.getCreatedBy()), x.getActorRoles())),
                removed.stream().flatMap(x -> Stream.of(
                        event(x.getExcludedAt(), EXCLUSION, x.getTicket(), x.getExclusionReason(),
                                names.get(x.getExcludedBy()), x.getExcludedByRoles()),
                        event(x.getCreatedAt(), EXCLUSION_REMOVED, x.getTicket(), x.getReason(),
                                names.get(x.getCreatedBy()), x.getActorRoles()))))
                .flatMap(Function.identity())
                .sorted(Comparator.comparing(CompanyHistoryDTO.Event::at).reversed())
                .toList();
        return new CompanyHistoryDTO(summary(events), items);
    }

    private static CompanyHistoryDTO.Summary summary(List<CompanyAuditEvent> events) {
        return new CompanyHistoryDTO.Summary(
                count(events, CompanyEventType.PROPOSTA_INVIATA),
                count(events, CompanyEventType.PROPOSTA_ACCOLTA),
                count(events, CompanyEventType.APPUNTAMENTO_FALLITO),
                count(events, CompanyEventType.TIROCINIO_AVVIATO),
                events.stream().filter(e -> isConcluded(e) && hired(e)).count(),
                events.stream().filter(e -> isConcluded(e) && !hired(e)).count());
    }

    private static long count(List<CompanyAuditEvent> events, CompanyEventType type) {
        return events.stream().filter(e -> type.name().equals(e.getEventType())).count();
    }

    private static boolean isConcluded(CompanyAuditEvent event) {
        return CompanyEventType.TIROCINIO_CONCLUSO.name().equals(event.getEventType());
    }

    private static boolean hired(CompanyAuditEvent event) {
        return Boolean.TRUE.equals(event.getDetails().get("assunto"));
    }

    /** Dettaglio leggibile dell'evento: la mansione proposta o accettata, oppure l'esito. */
    private static String describe(CompanyAuditEvent event) {
        Map<String, Object> d = event.getDetails();
        boolean proposal = CompanyEventType.PROPOSTA_INVIATA.name().equals(event.getEventType())
                || CompanyEventType.PROPOSTA_ACCOLTA.name().equals(event.getEventType())
                || CompanyEventType.APPUNTAMENTO_FISSATO.name().equals(event.getEventType())
                || CompanyEventType.PROPOSTA_RIFIUTATA.name().equals(event.getEventType());
        if (proposal && d.get("jobSlotTitle") != null) {
            return "«" + d.get("jobSlotTitle") + "»";
        }
        if (CompanyEventType.APPUNTAMENTO_FALLITO.name().equals(event.getEventType())) {
            if (Boolean.TRUE.equals(d.get("rilancioInBacheca"))) {
                return "Con rilancio in bacheca";
            }
            if (d.get("cause") != null) {
                return "Causa: " + AppointmentFailureCause.valueOf(d.get("cause").toString()).label();
            }
        }
        if (isConcluded(event)) {
            // dal report di restituzione (US-1102): formula o motivo e sorte della mansione, se registrati
            String outcome = hired(event) ? "Con assunzione" : "Senza assunzione";
            Object choice = d.get(hired(event) ? "formula" : "motivo");
            if (choice != null) {
                outcome += ": «" + choice + "»";
            }
            if (d.get("mansioneDisponibile") != null) {
                outcome += Boolean.TRUE.equals(d.get("mansioneDisponibile")) ? "; mansione di nuovo libera"
                        : "; mansione non più disponibile";
            }
            return outcome;
        }
        return null;
    }

    /** {@code roles}: i ruoli con cui l'autore ha agito (US-119), {@code null} negli eventi registrati prima. */
    private static CompanyHistoryDTO.Event event(Instant at, String type, Ticket ticket, String detail,
            String authorName, Role[] roles) {
        return new CompanyHistoryDTO.Event(at, type,
                ticket == null ? null : TsidMapper.toExternal(ticket.getId()),
                ticket == null ? null : ticket.getNumber(), detail, authorName, roles == null ? null : List.of(roles));
    }
}
