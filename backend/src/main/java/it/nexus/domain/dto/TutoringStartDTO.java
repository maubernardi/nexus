package it.nexus.domain.dto;

import java.time.LocalDate;

import it.nexus.validation.FiscalCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Avvio della presa in carico (US-1403, US-1413; fino al 09/12 «tutoraggio»): il beneficiario si indica con il codice
 * fiscale, che serve comunque all'avvio e che il Tutor conosce anche per un beneficiario di altri; il codice resta nel
 * corpo, mai nell'URL.
 */
public record TutoringStartDTO(
        @NotBlank(message = "Scrivi il codice fiscale") @FiscalCode String fiscalCode,
        @NotBlank(message = "Scegli il progetto") String projectId,
        /** Giorno di avvio, scelto da chi lo avvia (PO, 03/12): non futuro, non prima della chiusura precedente. */
        @NotNull(message = "Scrivi la data di avvio") LocalDate startDate,
        /**
         * Ente che lo ha in carico, obbligatorio per la presa in carico (PO, 10/12): serve solo se la scheda non ce
         * l'ha, e allora va nella scheda; altrimenti si ignora (si cambia con «Modifica»).
         */
        String careAgencyId,
        /**
         * Dalla scheda del beneficiario (US-208): con il codice nella scheda, il codice scritto deve essere quello; senza,
         * il codice entra nella scheda. Assente dalla ricerca per codice fiscale.
         */
        String beneficiaryId) {
}
