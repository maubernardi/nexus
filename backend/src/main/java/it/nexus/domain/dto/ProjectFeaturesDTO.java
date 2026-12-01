package it.nexus.domain.dto;

/** Funzionalità accese in un progetto (US-1401): segnalazioni e tutoraggio con diario. */
public record ProjectFeaturesDTO(ReferenceItemDTO project, boolean active, boolean referrals, boolean tutoring) {
}
