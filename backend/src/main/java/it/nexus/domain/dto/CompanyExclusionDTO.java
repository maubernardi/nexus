package it.nexus.domain.dto;

import java.time.Instant;

/**
 * Azienda esclusa per la segnalazione, con il motivo, chi l'ha esclusa e quando (US-603). Per un'esclusione tolta
 * (US-606) anche quando, da chi e perché; per quelle attive i tre campi mancano.
 */
public record CompanyExclusionDTO(String companyId, String companyName, String reason, Instant createdAt,
        String authorName, Instant removedAt, String removalAuthorName, String removalReason) {
}
