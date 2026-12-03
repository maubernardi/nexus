package it.nexus.domain.dto;

import java.time.LocalDate;

import it.nexus.validation.FiscalCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Avvio del tutoraggio (US-1403): il beneficiario si indica con il codice fiscale, che serve comunque all'avvio e che
 * il Tutor conosce anche per un beneficiario di altri; il codice resta nel corpo, mai nell'URL.
 */
public record TutoringStartDTO(
        @NotBlank(message = "Scrivi il codice fiscale") @FiscalCode String fiscalCode,
        @NotBlank(message = "Scegli il progetto") String projectId,
        /** Giorno di avvio, scelto da chi lo avvia (PO, 03/12): non futuro, non prima della chiusura precedente. */
        @NotNull(message = "Scrivi la data di avvio") LocalDate startDate) {
}
