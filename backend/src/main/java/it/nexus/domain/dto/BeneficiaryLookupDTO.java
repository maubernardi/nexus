package it.nexus.domain.dto;

/**
 * Beneficiario trovato con il codice fiscale esatto (US-1403): quanto basta per riconoscere la persona e avviare il
 * tutoraggio. {@code visible}: l'utente ne può già aprire la scheda.
 */
public record BeneficiaryLookupDTO(String id, String firstName, String lastName, Integer birthYear, boolean visible,
        BeneficiaryTutoringDTO tutoring) {
}
