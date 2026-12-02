package it.nexus.domain.dto;

import java.time.Instant;

/**
 * Tutoraggio aperto o segnalazione aperta di un beneficiario, come li vede l'utente corrente (US-1403, Q15): il nome
 * del Tutor e la data di avvio solo a chi è dello stesso progetto, al Call Center e all'ADMIN; agli altri solo il
 * progetto. {@code mine}: il Tutor è l'utente corrente.
 */
public record TutoringNoticeDTO(String projectName, String tutorName, Instant startedAt, boolean mine) {
}
