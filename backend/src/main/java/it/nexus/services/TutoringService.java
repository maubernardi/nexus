package it.nexus.services;

import it.nexus.domain.dto.TutoringStartDTO;
import it.nexus.domain.dto.TutoringStartedDTO;

/** Tutoraggio dei beneficiari (US-1403). */
public interface TutoringService {

    /**
     * Avvia il tutoraggio del beneficiario con quel codice fiscale, in un progetto del Tutor corrente con il tutoraggio
     * acceso. Bloccato da un tutoraggio aperto o dalla segnalazione aperta di un altro Tutor (Q15); la propria no (PO,
     * 02/12). Nell'audit del beneficiario.
     */
    TutoringStartedDTO start(TutoringStartDTO dto);
}
