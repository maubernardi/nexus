package it.nexus.domain.dto;

import java.time.LocalDate;

import it.nexus.domain.TutoringMeeting;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Incontro nuovo o corretto (US-1404): data non futura, tipologia del progetto o «Pregresso», note. */
public record MeetingFormDTO(
        @NotNull(message = "Scrivi la data dell'incontro") LocalDate date,
        @NotBlank(message = "Scegli la tipologia") String meetingTypeId,
        @NotBlank(message = "Scrivi le note dell'incontro")
        @Size(max = TutoringMeeting.NOTES_MAX, message = "Massimo 4000 caratteri") String notes) {
}
