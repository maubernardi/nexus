package it.nexus.domain.dto;

import java.util.List;

/**
 * Tipologie di incontro di un progetto (US-1402): prima «Pregresso», che c'è sempre, poi quelle scelte per nome;
 * {@code tutoring} dice se il progetto ha il tutoraggio acceso (US-1401).
 */
public record ProjectMeetingTypesDTO(ReferenceItemDTO project, boolean active, boolean tutoring,
        List<ReferenceItemDTO> meetingTypes) {
}
