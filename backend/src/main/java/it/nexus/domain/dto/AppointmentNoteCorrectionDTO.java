package it.nexus.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Correzione della nota dell'appuntamento (US-804): obbligatoria, come la nota dell'appuntamento al massimo 1000. */
public record AppointmentNoteCorrectionDTO(
        @NotNull(message = "Versione mancante") @PositiveOrZero Long version,
        @NotBlank(message = "Scrivi la nota dell'appuntamento")
        @Size(max = 1000, message = "Massimo 1000 caratteri") String note) {
}
