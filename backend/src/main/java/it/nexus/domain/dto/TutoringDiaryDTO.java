package it.nexus.domain.dto;

import java.util.List;

/**
 * Diario degli incontri di un tutoraggio (US-1404), come lo vede l'utente corrente. {@code notesVisible}: il Tutor del
 * tutoraggio e il Coordinatore del progetto; {@code editable}: il suo Tutor, finché il tutoraggio è aperto;
 * {@code types}: le tipologie che può scegliere (quelle attive del progetto e «Pregresso»), vuote se non scrive.
 */
public record TutoringDiaryDTO(String tutoringId, String tutorName, boolean notesVisible, boolean editable,
        List<MeetingDTO> meetings, List<ReferenceItemDTO> types) {
}
