package it.nexus.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Rimozione dell'esclusione di un'azienda per la segnalazione (US-606): il motivo è obbligatorio. */
public record CompanyExclusionRemovalDTO(
        @NotBlank(message = "Scrivi perché togli l'esclusione") @Size(max = 500, message = "Massimo 500 caratteri") String reason) {
}
