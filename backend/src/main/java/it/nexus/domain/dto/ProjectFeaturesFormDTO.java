package it.nexus.domain.dto;

import jakarta.validation.constraints.NotNull;

/** Funzionalità da accendere in un progetto (US-1401). */
public record ProjectFeaturesFormDTO(
        @NotNull(message = "Indica se il progetto fa segnalazioni") Boolean referrals,
        @NotNull(message = "Indica se il progetto fa tutoraggio") Boolean tutoring) {
}
