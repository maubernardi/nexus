package it.nexus.services;

import java.util.List;

import it.nexus.domain.dto.TutoringCloseDTO;
import it.nexus.domain.dto.TutoringPageDTO;
import it.nexus.domain.dto.TutoringStartDTO;
import it.nexus.domain.dto.TutoringStartedDTO;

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
     * Chiude il tutoraggio con l'esito (US-1405): il suo Tutor o il Coordinatore del progetto. Il diario diventa di
     * sola lettura e il beneficiario si può avviare a un nuovo tutoraggio; nell'audit del beneficiario.
     *
     * @throws it.nexus.web.errors.ConflictException se è già chiuso
     */
    void close(String tutoringId, TutoringCloseDTO dto);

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
