package it.nexus.domain.dto;

import java.time.LocalDate;

/**
 * Un incontro del diario (US-1404). {@code notes} solo al Tutor del tutoraggio e al Coordinatore del progetto; agli
 * altri Tutor del progetto date e tipologie (Q20).
 */
public record MeetingDTO(String id, LocalDate date, ReferenceItemDTO type, String notes) {
}
