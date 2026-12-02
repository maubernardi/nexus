package it.nexus.domain.dto;

import it.nexus.domain.enumeration.TutoringOutcome;
import jakarta.validation.constraints.NotNull;

/** Chiusura del tutoraggio (US-1405): l'esito è obbligatorio. */
public record TutoringCloseDTO(@NotNull(message = "Scegli l'esito") TutoringOutcome outcome) {
}
