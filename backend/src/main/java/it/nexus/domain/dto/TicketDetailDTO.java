package it.nexus.domain.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import it.nexus.domain.enumeration.BoardPostStatus;

import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.domain.enumeration.TicketType;

/** Dettaglio della segnalazione (US-305); {@code proposal} è la mansione abbinata, se c'è. */
public record TicketDetailDTO(
        String id,
        Long number,
        TicketType type,
        TicketStatus status,
        boolean fastTrack,
        long version,
        BeneficiarySummaryDTO beneficiary,
        /** Zona di residenza del beneficiario: filtro predefinito della ricerca delle compatibili. */
        ReferenceItemDTO beneficiaryZone,
        ReferenceItemDTO project,
        ReferenceItemDTO requestedJobCategory,
        String requestedJobFreeText,
        String tutorName,
        String assignedOperatorName,
        boolean assignedToMe,
        JobSlotMatchDTO proposal,
        Instant createdAt,
        /** L'utente corrente è il Tutor della segnalazione: può accettare la proposta (US-701). */
        boolean myTicket,
        /** Ultimo giorno lavorativo del timer della proposta accettata (US-701), se il timer è attivo. */
        LocalDate timerDeadline,
        /** Ultimo annuncio nato dal rilancio di questa segnalazione (US-803), se c'è. */
        String relaunchPostId,
        Long relaunchPostNumber,
        BoardPostStatus relaunchPostStatus,
        /** Annuncio della bacheca a cui è candidata la segnalazione speciale (US-306). */
        String boardPostId,
        Long boardPostNumber,
        /** Report di restituzione inviato (US-1101), se c'è. */
        ClosureReportDTO closureReport,
        /** Sede di competenza (US-308), se c'è. */
        ReferenceItemDTO competenceSite,
        /** L'utente corrente può correggere la sede: ADMIN o Coordinatore del progetto. */
        boolean canChangeCompetenceSite,
        /** Tipo di tirocinio (US-605); assente se il Tutor non l'ha ancora indicato. */
        ReferenceItemDTO internshipType,
        /** Il Tutor della segnalazione può indicare o correggere il tipo: fino all'avvio del tirocinio. */
        boolean canChangeInternshipType,
        /** I tipi che il Tutor può scegliere (vuoto se non può cambiarlo). */
        List<ReferenceItemDTO> internshipTypes,
        /** Il Tutor della segnalazione corregge la richiesta (US-309): prima della proposta o da riaperta. */
        boolean canCorrectRequest,
        /** ...e anche il progetto: solo prima della proposta; nella riaperta si corregge la mansione (PO, 28/11). */
        boolean canCorrectProject,
        /** Nota dell'appuntamento in vigore (US-804), solo in «Appuntamento»: l'ultima corretta o quella iniziale. */
        String appointmentNote,
        /** Il Tutor della segnalazione corregge la nota dell'appuntamento: solo in «Appuntamento». */
        boolean canCorrectAppointmentNote,
        /** Il tutoraggio a cui è collegata (US-1407), se c'è. */
        TicketTutoringDTO tutoring) {
}
