package it.nexus.services;

import java.time.LocalDate;
import java.util.List;

import it.nexus.domain.Beneficiary;
import it.nexus.domain.dto.TutorOptionDTO;
import it.nexus.domain.dto.TutoringCloseDTO;
import it.nexus.domain.dto.TutoringPageDTO;
import it.nexus.domain.dto.TutoringStartDTO;
import it.nexus.domain.dto.TutoringStartedDTO;
import it.nexus.domain.dto.TutoringTransferDTO;

/** Tutoraggio dei beneficiari (US-1403, US-1405, US-1408). */
public interface TutoringService {

    /** Righe per pagina di «I miei tutoraggi», come le aziende (US-513). */
    List<Integer> PAGE_SIZES = List.of(10, 25, 50, 100);

    int DEFAULT_PAGE_SIZE = 25;

    /**
     * Avvia il tutoraggio del beneficiario con quel codice fiscale, in un progetto del Tutor corrente con il tutoraggio
     * acceso. Bloccato da un tutoraggio aperto o dalla segnalazione aperta di un altro Tutor (Q15); la propria no (PO,
     * 02/12). Nell'audit del beneficiario.
     */
    TutoringStartedDTO start(TutoringStartDTO dto);

    /**
     * Censimento (US-208): controlla progetto e data di avvio della presa in carico prima di salvare il beneficiario,
     * così l'errore arriva sul campo senza scrivere nulla.
     */
    void checkCensus(String projectId, LocalDate startDate);

    /**
     * Censimento (US-208): apre la presa in carico del beneficiario appena salvato, con le regole di {@link #start},
     * nella stessa transazione: se non si apre, il beneficiario non nasce.
     */
    void startAtCensus(Beneficiary beneficiary, String projectId, LocalDate startDate);

    /**
     * Chiude il tutoraggio con l'esito (US-1405): il suo Tutor o il Coordinatore del progetto. Il diario diventa di
     * sola lettura e il beneficiario si può avviare a un nuovo tutoraggio; nell'audit del beneficiario.
     *
     * @throws it.nexus.web.errors.ConflictException se è già chiuso
     */
    void close(String tutoringId, TutoringCloseDTO dto);

    /**
     * I Tutor a cui spostare la presa in carico aperta (US-1409): gli attivi del progetto, per cognome e nome, tranne il
     * suo; per l'ADMIN e il Coordinatore del progetto, che si trova anche tra loro.
     */
    List<TutorOptionDTO> transferTargets(String tutoringId);

    /**
     * Sposta la presa in carico aperta a un altro Tutor del progetto (US-1409): si chiude con «Spostato a un altro
     * Tutor» e ne parte una nuova dalla stessa data, con le segnalazioni aperte collegate; avviso al nuovo Tutor.
     *
     * @throws it.nexus.web.errors.ConflictException se è già chiusa
     */
    void transfer(String tutoringId, TutoringTransferDTO dto);

    /**
     * «I miei tutoraggi» (US-1408): i tutoraggi aperti del Tutor corrente e, se è Coordinatore, quelli dei progetti che
     * coordina; per cognome e nome. {@code search}: parole del nome e del cognome, in qualsiasi ordine, senza badare a
     * maiuscole e accenti; {@code projectId}: solo quel progetto.
     *
     * @throws it.nexus.web.errors.BadRequestException se la pagina è negativa o le righe per pagina non sono una tra
     *         {@link #PAGE_SIZES}
     */
    TutoringPageDTO mine(String search, String projectId, int page, int size);
}
