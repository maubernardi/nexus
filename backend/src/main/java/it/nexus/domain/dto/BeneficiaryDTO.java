package it.nexus.domain.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import it.nexus.domain.enumeration.EducationLevel;
import it.nexus.domain.enumeration.Gender;
import it.nexus.domain.enumeration.LicenseType;
import it.nexus.domain.enumeration.TransportMode;

/**
 * Scheda del beneficiario. {@code editable}: l'utente corrente può modificarlo: il Tutor del tutoraggio aperto oppure,
 * senza tutoraggio, il Tutor proprietario (US-203, Q14).
 */
public record BeneficiaryDTO(
        String id,
        String firstName,
        String lastName,
        /** Assente nei beneficiari «da completare» (US-207). */
        String fiscalCode,
        Integer birthYear,
        Gender gender,
        String nationality,
        String citizenship,
        /* zona, patente, mezzo proprio e L. 68/99: assenti se non indicati (US-208) */
        ReferenceItemDTO residenceZone,
        Boolean hasDrivingLicense,
        List<LicenseType> licenseTypes,
        Boolean hasVehicle,
        TransportMode transportMode,
        Boolean hasLaw68,
        EducationLevel educationLevel,
        String constraints,
        List<BeneficiaryLanguageDTO> languages,
        Instant createdAt,
        String ownerTutorName,
        boolean editable,
        /** Nome del CV caricato (US-205), assente se non c'è. */
        String cvFileName,
        Long cvSizeBytes,
        /* contatti e presa in carico (US-206) */
        String email,
        String phone,
        ReferenceItemDTO careAgency,
        String caseManagerName,
        String caseManagerOffice,
        String caseManagerPhone,
        String caseManagerEmail,
        /* nascita e residenza (US-208), assenti se non indicate */
        LocalDate birthDate,
        String birthPlace,
        MunicipalityDTO residenceMunicipality,
        String residenceStreet,
        String residenceStreetNumber,
        /** Ha un tirocinio aperto: l'ente non si cambia. */
        boolean careAgencyLocked,
        /** Ha un tirocinio di inclusione aperto: nome, mail e telefono del case manager non si svuotano. */
        boolean caseManagerRequired,
        /** Tutoraggio in corso, blocchi e progetti per l'avvio, per l'utente corrente (US-1403). */
        BeneficiaryTutoringDTO tutoring) {
}
