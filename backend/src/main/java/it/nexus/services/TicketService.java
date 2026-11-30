package it.nexus.services;

import java.util.List;

import it.nexus.domain.dto.AppointmentFailedDTO;
import it.nexus.domain.dto.AppointmentNoteCorrectionDTO;
import it.nexus.domain.dto.AppointmentSetDTO;
import it.nexus.domain.dto.ApproveCategoryDTO;
import it.nexus.domain.dto.ClosureReportFormDTO;
import it.nexus.domain.dto.CompanyExclusionDTO;
import it.nexus.domain.dto.CompanyExclusionFormDTO;
import it.nexus.domain.dto.CompanyExclusionRemovalDTO;
import it.nexus.domain.dto.CompetenceSiteChangeDTO;
import it.nexus.domain.dto.InternshipTypeChangeDTO;
import it.nexus.domain.dto.FastTrackRejectDTO;
import it.nexus.domain.dto.JobSlotMatchDTO;
import it.nexus.domain.dto.MatchRequestDTO;
import it.nexus.domain.dto.ProposalRejectDTO;
import it.nexus.domain.dto.RejectCategoryDTO;
import it.nexus.domain.dto.InternshipToCloseDTO;
import it.nexus.domain.dto.TicketCreateDTO;
import it.nexus.domain.dto.TicketDTO;
import it.nexus.domain.dto.TicketDetailDTO;
import it.nexus.domain.dto.TicketRequestCorrectionDTO;
import it.nexus.domain.dto.TicketEventDTO;
import it.nexus.domain.dto.TicketListItemDTO;
import it.nexus.domain.dto.TicketSpecialCreateDTO;
import it.nexus.domain.enumeration.TicketListView;
import it.nexus.domain.enumeration.TicketStatus;

public interface TicketService {

    /** Segnalazione normale del Tutor corrente: nasce in {@code NUOVA} ed entra nella coda del Call Center. */
    TicketDTO submit(TicketCreateDTO dto);

    /**
     * Segnalazione speciale dalla bacheca (US-306): beneficiario del Tutor senza segnalazioni aperte, annuncio pubblicato
     * e visibile al Tutor, non già bloccato da un'altra candidatura (409).
     */
    TicketDTO submitSpecial(TicketSpecialCreateDTO dto);

    /**
     * Tirocini del Tutor corrente finiti alla data prevista e non chiusi (US-1203): finché ce ne sono non apre nuove
     * segnalazioni.
     */
    List<InternshipToCloseDTO> internshipsToClose();

    /** Corregge la sede di competenza (US-308): solo l'ADMIN e il Coordinatore del progetto, con l'audit. */
    TicketDetailDTO changeCompetenceSite(String ticketId, CompetenceSiteChangeDTO dto);

    /** Il Tutor della segnalazione indica o corregge il tipo di tirocinio, fino all'avvio (US-605). */
    TicketDetailDTO changeInternshipType(String ticketId, InternshipTypeChangeDTO dto);

    /**
     * Correzione del progetto e della mansione richiesta (US-309): solo il Tutor della segnalazione, prima della proposta
     * all'azienda, nelle segnalazioni normali.
     */
    TicketDetailDTO correctRequest(String ticketId, TicketRequestCorrectionDTO dto);

    /** Corregge la nota dell'appuntamento (US-804): il Tutor della segnalazione, in «Appuntamento». */
    TicketDetailDTO correctAppointmentNote(String ticketId, AppointmentNoteCorrectionDTO dto);


    /** Presa in carico da parte dell'operatore corrente (US-402); 409 se un collega l'ha già presa. */
    TicketListItemDTO takeCharge(String ticketId, long expectedVersion);


    /**
     * Dettaglio della segnalazione (US-305): Call Center e ADMIN vedono tutte le segnalazioni, il Tutor le proprie e
     * quelle dei suoi progetti; altrimenti 404 (non si rivela l'esistenza).
     */
    TicketDetailDTO getDetail(String ticketId);

    /** Cronologia della segnalazione, dalla più vecchia, con le stesse regole di visibilità del dettaglio. */
    List<TicketEventDTO> history(String ticketId);

    /**
     * Elenco delle segnalazioni della Home (US-303) nella vista indicata (null = predefinita per il ruolo), con filtri
     * facoltativi per stato e progetto.
     *
     * @throws it.nexus.web.errors.BadRequestException se la vista non è consentita al ruolo o il filtro non è valido
     */
    List<TicketListItemDTO> list(TicketListView view, TicketStatus status, String projectId);

    /** Mansioni proponibili per la segnalazione; filtri facoltativi (id esterni, null = tutte). */
    List<JobSlotMatchDTO> compatibleJobSlots(String ticketId, String zoneId, String jobCategoryId);

    /**
     * Abbina la mansione e propone il beneficiario all'azienda: ticket in PROPOSTA_AZIENDA, mansione BLOCCATA.
     *
     * @throws it.nexus.web.errors.ConflictException se ticket o mansione sono cambiati o la mansione non è più proponibile
     */
    TicketDetailDTO match(String ticketId, MatchRequestDTO request);

    /**
     * Approva la corsia veloce di una segnalazione speciale presa in carico (US-403): proposta all'azienda con la
     * mansione dell'annuncio, mansione bloccata e annuncio archiviato, in un'unica operazione (409 se non si può).
     */
    TicketDetailDTO approveFastTrack(String ticketId, long expectedVersion);

    /**
     * Rifiuta la corsia veloce di una segnalazione speciale presa in carico, con il motivo (US-404): resta SPECIAL e in
     * lavorazione, l'annuncio torna candidabile, il Tutor è avvisato.
     */
    TicketDetailDTO rejectFastTrack(String ticketId, FastTrackRejectDTO dto);

    /** "Prendila in carico tu": la segnalazione in carico a un collega passa all'operatore corrente (US-405). */
    TicketDetailDTO takeOver(String ticketId, long expectedVersion);

    /**
     * Il Tutor della segnalazione accetta la proposta (US-701): stato PROPOSTA_ACCOLTA e timer fino al 7° giorno
     * lavorativo successivo; evento nello storico dell'azienda.
     */
    TicketDetailDTO accept(String ticketId, long expectedVersion);

    /** Il Tutor della segnalazione registra l'appuntamento fissato: stato APPUNTAMENTO, il timer si ferma (US-801). */
    TicketDetailDTO appointmentSet(String ticketId, AppointmentSetDTO dto);

    /**
     * Il Tutor della segnalazione avvia il tirocinio (US-1003): stato IN_TIROCINIO, solo con la scheda completa;
     * evento nello storico dell'azienda e notifica all'operatore.
     *
     * @throws it.nexus.web.errors.ConflictException se la scheda è incompleta, lo stato non lo ammette o la versione è
     *         superata
     */
    TicketDetailDTO startInternship(String ticketId, long expectedVersion);

    /**
     * Il Tutor della segnalazione invia il report di restituzione (US-1101): stato FORM_RESTITUZIONE, il report non si
     * modifica più; notifica all'operatore.
     *
     * @throws it.nexus.web.errors.FieldValidationException se manca la formula o il motivo, o la voce non è attiva
     * @throws it.nexus.web.errors.ConflictException se lo stato non lo ammette o la versione è superata
     */
    TicketDetailDTO submitClosureReport(String ticketId, ClosureReportFormDTO form);

    /**
     * Il Tutor della segnalazione registra l'appuntamento fallito, con causa: stato RIAPERTO in carico allo stesso
     * operatore, mansione di nuovo libera, nessuna esclusione automatica dell'azienda (US-802).
     */
    TicketDetailDTO appointmentFailed(String ticketId, AppointmentFailedDTO dto);

    /**
     * Il Tutor della segnalazione rifiuta la proposta con motivo: stato RIAPERTO in carico allo stesso operatore,
     * mansione di nuovo libera, azienda esclusa per la segnalazione (US-702, Q3).
     */
    TicketDetailDTO rejectProposal(String ticketId, ProposalRejectDTO dto);

    /** Aziende escluse per la segnalazione, dalla prima (US-603). */
    List<CompanyExclusionDTO> exclusions(String ticketId);

    /**
     * Il Call Center esclude un'azienda per la segnalazione, con motivo: non compare più tra le compatibili (US-603).
     * Solo su segnalazioni prese in carico e senza una proposta in corso.
     */
    List<CompanyExclusionDTO> excludeCompany(String ticketId, CompanyExclusionFormDTO dto);

    /**
     * Il Call Center toglie l'esclusione di un'azienda, con motivo: l'azienda torna tra le compatibili e l'esclusione
     * resta tra quelle tolte (US-606). Alle stesse condizioni dell'esclusione.
     */
    List<CompanyExclusionDTO> removeExclusion(String ticketId, String companyId, CompanyExclusionRemovalDTO dto);

    /** Il Call Center approva la nuova tipologia proposta dal Tutor, che entra nel catalogo (US-302). */
    TicketDetailDTO approveCategory(String ticketId, ApproveCategoryDTO dto);

    /** Il Call Center respinge la nuova tipologia e sceglie quella del catalogo, con il motivo (US-302). */
    TicketDetailDTO rejectCategory(String ticketId, RejectCategoryDTO dto);
}
