package it.nexus.domain.dto;

import java.time.LocalDate;

/**
 * Un tutoraggio aperto nell'elenco «I miei tutoraggi» (US-1408): beneficiario, progetto, Tutor, avvio, data dell'ultimo
 * incontro e numero di incontri (US-1404). {@code mine}: lo segue l'utente corrente; gli altri li vede come
 * Coordinatore del progetto. {@code diary}: la presa in carico ha il diario degli incontri (US-1413); senza, ultimo
 * incontro e numero non ci sono.
 */
public record TutoringItemDTO(String id, String beneficiaryId, String firstName, String lastName, String projectName,
        String tutorName, LocalDate startedAt, boolean mine, LocalDate lastMeetingDate, long meetingCount,
        boolean diary) {
}
