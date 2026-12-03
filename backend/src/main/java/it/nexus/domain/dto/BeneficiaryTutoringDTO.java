package it.nexus.domain.dto;

import java.util.List;

/**
 * Tutoraggio nella scheda del beneficiario (US-1403). {@code open}: tutoraggio aperto; {@code openTicket}: segnalazione
 * aperta di un altro Tutor, che impedisce l'avvio (Q15; la propria non lo impedisce, PO 02/12); assenti se non ci sono.
 * {@code startProjects}: progetti del Tutor corrente con il tutoraggio acceso, vuoto per chi non è Tutor;
 * {@code startable}: il Tutor corrente può avviarlo adesso; {@code closable}: può chiudere quello aperto, come suo
 * Tutor o Coordinatore del progetto (US-1405); {@code history}: i tutoraggi chiusi, dal più recente, solo nella scheda
 * (US-1406), vuoto nella ricerca per codice fiscale; {@code ticketProjectId}: il progetto in cui il Tutor del
 * tutoraggio aperto invia da lì una segnalazione, che nasce collegata (US-1407); assente se ora non può.
 */
public record BeneficiaryTutoringDTO(TutoringNoticeDTO open, TutoringNoticeDTO openTicket,
        List<ReferenceItemDTO> startProjects, boolean startable, boolean closable, List<TutoringHistoryDTO> history,
        String ticketProjectId) {
}
