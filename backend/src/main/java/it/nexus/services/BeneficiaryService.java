package it.nexus.services;

import java.util.List;

import it.nexus.domain.dto.BeneficiaryDTO;
import it.nexus.domain.dto.BeneficiaryFormDTO;
import it.nexus.domain.dto.BeneficiaryLookupDTO;
import it.nexus.domain.dto.BeneficiarySummaryDTO;
import it.nexus.domain.dto.FiscalCodeLookupDTO;

public interface BeneficiaryService {

    /** Registra un beneficiario di proprietà del Tutor corrente. */
    BeneficiaryDTO register(BeneficiaryFormDTO dto);

    /** Beneficiari di cui il Tutor corrente è proprietario. */
    List<BeneficiarySummaryDTO> listMine();

    /**
     * Dettaglio visibile al proprietario, ai Tutor dei progetti in cui il beneficiario ha segnalazioni, al Call Center e
     * all'ADMIN; altrimenti NotFound (US-204).
     */
    BeneficiaryDTO getById(String id);

    /**
     * Ricerca per codice fiscale esatto (US-1403): quanto basta per riconoscere la persona e avviare il tutoraggio,
     * anche per un beneficiario di altri; altrimenti NotFound.
     */
    BeneficiaryLookupDTO lookup(FiscalCodeLookupDTO dto);

    /**
     * Modifica riservata al Tutor del tutoraggio aperto o, senza tutoraggio, al Tutor proprietario (US-203, Q14);
     * nell'audit solo i nomi dei campi cambiati.
     */
    BeneficiaryDTO update(String id, BeneficiaryFormDTO dto);

    /**
     * Carica o sostituisce il CV (US-205): solo chi modifica la scheda, solo PDF fino a 5 MB, non per un anonimizzato.
     *
     * @throws it.nexus.web.errors.FieldValidationException file vuoto, troppo grande o non PDF
     */
    BeneficiaryDTO uploadCv(String id, String fileName, byte[] content);

    /** CV da scaricare, per chi vede il beneficiario (US-205). */
    DownloadedFile downloadCv(String id);

    /** Toglie il CV (US-205): solo chi modifica la scheda. */
    BeneficiaryDTO deleteCv(String id);
}
