package it.nexus.domain.dto;

import java.time.LocalDate;

import it.nexus.domain.enumeration.TutoringOutcome;
import jakarta.validation.constraints.NotNull;

/**
 * Chiusura del tutoraggio (US-1405): l'esito e il giorno di chiusura, scelto da chi lo chiude (PO, 03/12); non futuro,
 * non prima dell'avvio né dell'ultimo incontro.
 */
public record TutoringCloseDTO(
        @NotNull(message = "Scegli l'esito") TutoringOutcome outcome,
        @NotNull(message = "Scrivi la data di chiusura") LocalDate closeDate) {
}
