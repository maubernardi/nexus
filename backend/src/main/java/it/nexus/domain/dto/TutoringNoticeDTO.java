package it.nexus.domain.dto;

import java.time.LocalDate;

/**
 * Tutoraggio aperto o segnalazione aperta di un beneficiario, come li vede l'utente corrente (US-1403, Q15): il nome
 * del Tutor e la data di avvio solo a chi è dello stesso progetto, al Call Center e all'ADMIN; agli altri solo il
 * progetto. {@code mine}: il Tutor è l'utente corrente. {@code id}: il tutoraggio aperto, solo a chi ne vede il diario
 * degli incontri, cioè il suo Tutor e i Tutor del progetto (US-1404).
 */
public record TutoringNoticeDTO(String projectName, String tutorName, LocalDate startedAt, boolean mine, String id) {
}
