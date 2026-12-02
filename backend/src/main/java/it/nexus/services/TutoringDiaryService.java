package it.nexus.services;

import it.nexus.domain.dto.MeetingDTO;
import it.nexus.domain.dto.MeetingFormDTO;
import it.nexus.domain.dto.TutoringDiaryDTO;

/** Diario degli incontri del tutoraggio (US-1404). */
public interface TutoringDiaryService {

    /**
     * Il diario come lo vede l'utente corrente: il Tutor del tutoraggio e il Coordinatore del progetto con le note, gli
     * altri Tutor del progetto senza (Q20).
     *
     * @throws it.nexus.web.errors.NotFoundException per chi non è del progetto del tutoraggio
     */
    TutoringDiaryDTO diary(String tutoringId);

    /** Nuovo incontro: solo il Tutor del tutoraggio, finché è aperto; nell'audit del beneficiario, senza le note. */
    MeetingDTO add(String tutoringId, MeetingFormDTO form);

    /** Correzione di un incontro (Q17): come l'aggiunta; nell'audit prima e dopo, delle note solo che sono cambiate. */
    MeetingDTO correct(String tutoringId, String meetingId, MeetingFormDTO form);
}
