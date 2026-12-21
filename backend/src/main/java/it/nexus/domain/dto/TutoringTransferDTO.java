package it.nexus.domain.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Spostamento della presa in carico (US-1409): il Tutor che la riceve e il giorno, scelto da chi sposta (A59); non
 * futuro, non prima dell'avvio né dell'ultimo incontro.
 */
public record TutoringTransferDTO(
        @NotBlank(message = "Scegli il Tutor") String tutorId,
        @NotNull(message = "Scrivi la data dello spostamento") LocalDate transferDate) {
}
