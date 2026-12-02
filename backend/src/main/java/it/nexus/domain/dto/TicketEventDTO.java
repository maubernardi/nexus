package it.nexus.domain.dto;

import java.time.Instant;
import java.util.List;

import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;

/**
 * Voce della cronologia di una segnalazione (US-305): quando, chi, quale azione, eventuale cambio di stato, dettaglio
 * leggibile (es. "«Magazziniere» presso Alfa Logistica") e nota. {@code authorRoles}: i ruoli con cui l'autore ha agito
 * (US-119), assenti negli eventi registrati prima.
 */
public record TicketEventDTO(
        Instant at,
        String authorName,
        List<Role> authorRoles,
        String action,
        TicketStatus fromStatus,
        TicketStatus toStatus,
        String detail,
        String note) {
}
