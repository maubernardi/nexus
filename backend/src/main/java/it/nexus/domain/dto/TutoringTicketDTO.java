package it.nexus.domain.dto;

import it.nexus.domain.enumeration.TicketStatus;

/**
 * Segnalazione collegata a un tutoraggio (US-1407), nella scheda del beneficiario: numero e stato; dal numero si apre
 * la segnalazione. Solo a chi la vede: il Call Center, l'ADMIN, il suo Tutor e i Tutor del progetto.
 */
public record TutoringTicketDTO(String id, Long number, TicketStatus status) {
}
