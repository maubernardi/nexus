package it.nexus.domain.dto;

import java.time.LocalDate;

/**
 * Il tutoraggio a cui è collegata la segnalazione (US-1407): Tutor, avvio e, se è chiuso, chiusura. Dalla segnalazione
 * si apre la scheda del beneficiario; il diario degli incontri resta lì, solo ai Tutor.
 */
public record TicketTutoringDTO(String tutorName, LocalDate startedAt, LocalDate closedAt) {
}
