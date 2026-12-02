package it.nexus.domain.dto;

import it.nexus.validation.FiscalCode;
import jakarta.validation.constraints.NotBlank;

/** Ricerca per codice fiscale esatto (US-1403): nel corpo della richiesta, mai nell'URL (dato personale). */
public record FiscalCodeLookupDTO(@NotBlank(message = "Scrivi il codice fiscale") @FiscalCode String fiscalCode) {
}
