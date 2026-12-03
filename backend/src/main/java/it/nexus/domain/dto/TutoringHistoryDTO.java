package it.nexus.domain.dto;

import java.time.LocalDate;

import it.nexus.domain.enumeration.TutoringOutcome;

/**
 * Un tutoraggio chiuso nello storico della scheda (US-1406): progetto, Tutor, avvio, chiusura ed esito, anche di altri
 * progetti. {@code id}: per il diario in sola lettura, solo ai Tutor che vedono la scheda (il Call Center e l'ADMIN non
 * vedono gli incontri).
 */
public record TutoringHistoryDTO(String id, String projectName, String tutorName, LocalDate startedAt,
        LocalDate closedAt, TutoringOutcome outcome) {
}
