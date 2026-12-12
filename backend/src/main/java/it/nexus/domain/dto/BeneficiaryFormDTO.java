package it.nexus.domain.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import it.nexus.domain.enumeration.EducationLevel;
import it.nexus.domain.enumeration.Gender;
import it.nexus.domain.enumeration.LicenseType;
import it.nexus.domain.enumeration.TransportMode;
import it.nexus.validation.BirthYear;
import it.nexus.validation.FiscalCode;
import it.nexus.validation.IsoCountry;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Dati del beneficiario inviati dal modulo, al censimento e in modifica (US-208). Obbligatori: nome, cognome, codice
 * fiscale, sesso e anno di nascita (l'anno, se c'è la data di nascita, viene da quella); tutti gli altri sono
 * facoltativi, anche zona, patente, mezzo proprio e L. 68/99: {@code null} = non indicato (PO, 11/12).
 * Patente: con almeno un tipo il beneficiario ce l'ha; senza tipi {@code hasDrivingLicense} dice «nessuna» ({@code
 * false}) o «non indicata» ({@code null}). {@code projectId} e {@code startDate} sono la presa in carico del censimento:
 * la modifica li ignora.
 */
public record BeneficiaryFormDTO(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        /* obbligatorio (US-207): struttura e carattere di controllo, anche con omocodia */
        @NotBlank(message = "Scrivi il codice fiscale") @FiscalCode String fiscalCode,
        /* obbligatorio senza la data di nascita: lo controlla il servizio */
        @BirthYear Integer birthYear,
        @NotNull Gender gender,
        @IsoCountry String nationality,
        @IsoCountry String citizenship,
        String residenceZoneId,
        Boolean hasDrivingLicense,
        Set<LicenseType> licenseTypes,
        Boolean hasVehicle,
        TransportMode transportMode,
        Boolean hasLaw68,
        EducationLevel educationLevel,
        @Size(max = 2000) String constraints,
        @Valid @Size(max = 12) List<BeneficiaryLanguageDTO> languages,
        /* contatti e presa in carico (US-206), tutti facoltativi */
        @Size(max = 254, message = "Massimo 254 caratteri")
        @Email(message = "Inserisci un indirizzo email valido") String email,
        @Size(max = 30, message = "Massimo 30 caratteri")
        @Pattern(regexp = PHONE, message = "Inserisci solo cifre, spazi e + . / ( ) -") String phone,
        String careAgencyId,
        @Size(max = 200, message = "Massimo 200 caratteri") String caseManagerName,
        @Size(max = 300, message = "Massimo 300 caratteri") String caseManagerOffice,
        @Size(max = 30, message = "Massimo 30 caratteri")
        @Pattern(regexp = PHONE, message = "Inserisci solo cifre, spazi e + . / ( ) -") String caseManagerPhone,
        @Size(max = 254, message = "Massimo 254 caratteri")
        @Email(message = "Inserisci un indirizzo email valido") String caseManagerEmail,
        /* nascita e residenza (US-208, prima nella scheda del tirocinio), facoltative */
        @Past(message = "La data di nascita deve essere passata") LocalDate birthDate,
        @Size(max = 200, message = "Massimo 200 caratteri") String birthPlace,
        String residenceMunicipalityId,
        @Size(max = 300, message = "Massimo 300 caratteri") String residenceStreet,
        @Size(max = 20, message = "Massimo 20 caratteri") String residenceStreetNumber,
        /* presa in carico del censimento (US-208): progetto e data di avvio, ignorati in modifica */
        String projectId,
        LocalDate startDate) {

    /** Telefono: cifre e i segni usati per scriverlo; vuoto ammesso (campo facoltativo). */
    public static final String PHONE = "^[0-9 +./()-]*$";

    public BeneficiaryFormDTO {
        licenseTypes = licenseTypes == null ? Set.of() : Set.copyOf(licenseTypes);
        languages = languages == null ? List.of() : List.copyOf(languages);
    }
}
