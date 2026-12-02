package it.nexus.domain.dto;

import it.nexus.validation.FiscalCode;
import jakarta.validation.constraints.NotBlank;

/**
 * Avvio del tutoraggio (US-1403): il beneficiario si indica con il codice fiscale, che serve comunque all'avvio e che
 * il Tutor conosce anche per un beneficiario di altri; il codice resta nel corpo, mai nell'URL.
 */
public record TutoringStartDTO(
        @NotBlank(message = "Scrivi il codice fiscale") @FiscalCode String fiscalCode,
        @NotBlank(message = "Scegli il progetto") String projectId) {
}
