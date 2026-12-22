package it.nexus.domain.dto;

import java.util.List;

/**
 * Presa in carico nella scheda del beneficiario (US-1403; fino al 09/12 «tutoraggio», US-1413). {@code open}: presa in
 * carico aperta; {@code openTicket}: segnalazione aperta di un altro Tutor, che impedisce l'avvio (Q15; la propria non
 * lo impedisce, PO 02/12); assenti se non ci sono. {@code startProjects}: progetti attivi del Tutor corrente, con o
 * senza il tutoraggio (US-1413), vuoto per chi non è Tutor; {@code careAgencyMissing}: manca l'ente che lo ha in
 * carico, obbligatorio per la presa in carico (PO, 10/12): chi lo prende in carico lo sceglie;
 * {@code startable}: il Tutor corrente può avviarlo adesso; {@code closable}: può chiudere quello aperto, come suo
 * Tutor o Coordinatore del progetto (US-1405); {@code history}: i tutoraggi chiusi, dal più recente, solo nella scheda
 * (US-1406), vuoto nella ricerca per codice fiscale; {@code ticketProjectId}: il progetto in cui il Tutor del
 * tutoraggio aperto invia da lì una segnalazione, che nasce collegata (US-1407); assente se ora non può.
 */
public record BeneficiaryTutoringDTO(TutoringNoticeDTO open, TutoringNoticeDTO openTicket,
        List<ReferenceItemDTO> startProjects, boolean startable, boolean closable,
        /**
         * La presa in carico aperta che l'utente può spostare a un altro Tutor (US-1409): all'ADMIN e al Coordinatore del
         * progetto, solo nella scheda; a parte da {@code open.id}, che va solo a chi ne vede il diario.
         */
        String transferableId, List<TutoringHistoryDTO> history,
        String ticketProjectId, boolean careAgencyMissing) {
}
