package it.nexus.services;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import it.nexus.domain.AppUser;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.Ticket;
import it.nexus.domain.Tutoring;
import it.nexus.domain.audit.AuditChanges;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.domain.enumeration.TutoringOutcome;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringRepository;
import lombok.RequiredArgsConstructor;

/**
 * Spostamento di una presa in carico a un altro Tutor (US-1409; PO, 17/12): si chiude sempre con «Spostato a un altro
 * Tutor» e ne parte una nuova dalla stessa data, collegata a quella di prima. Le segnalazioni aperte collegate passano
 * con lei, con le tracce dello spostamento delle segnalazioni (US-111). Lo usano la scheda del beneficiario e lo
 * spostamento delle segnalazioni; i controlli su chi sposta, verso chi e in che data li fanno loro.
 */
@Component
@RequiredArgsConstructor
public class TutoringTransfer {

    /** Azione nell'audit del beneficiario. */
    public static final String TUTORING_ACTION = "TUTORING_TRANSFERRED";
    /** Azione nell'audit della segnalazione e del beneficiario, come in US-111. */
    public static final String TICKET_ACTION = "TRANSFER";

    private final TutoringRepository tutoringRepository;
    private final TicketRepository ticketRepository;
    private final AuditService auditService;

    /** Chiude la presa in carico aperta, apre quella del nuovo Tutor dalla stessa data e restituisce la nuova. */
    public Tutoring transfer(Tutoring tutoring, AppUser target, LocalDate on) {
        String previousTutor = TsidMapper.toExternal(tutoring.getTutor().getId());
        tutoring.close(on, TutoringOutcome.TRANSFERRED);
        // prima la chiusura: il beneficiario ha una sola presa in carico aperta (uq_tutoring_open_beneficiary)
        tutoringRepository.saveAndFlush(tutoring);
        Tutoring next = tutoringRepository.saveAndFlush(tutoring.continuedBy(target, on));
        auditService.record(AuditEntityType.BENEFICIARY, tutoring.getBeneficiary().getId(), TUTORING_ACTION,
                AuditChanges.of()
                        .value("tutoring", TsidMapper.toExternal(tutoring.getId()), TsidMapper.toExternal(next.getId()))
                        .value("tutoringTutorId", previousTutor, TsidMapper.toExternal(target.getId()))
                        .value("transferDate", null, on.toString()),
                null);
        for (Ticket ticket : ticketRepository.findByTutoringIdAndStatusNot(tutoring.getId(), TicketStatus.CLOSED)) {
            ticket.setTutoring(next);
            moveTicket(ticket, target);
        }
        return next;
    }

    /**
     * La segnalazione passa al nuovo Tutor, con il beneficiario (decisione del PO, 06/11); le chiuse restano nello
     * storico. Non salva: la segnalazione è già nel contesto di persistenza.
     */
    public void moveTicket(Ticket ticket, AppUser target) {
        String targetId = TsidMapper.toExternal(target.getId());
        if (!ticket.getTutor().getId().equals(target.getId())) {
            String previous = TsidMapper.toExternal(ticket.getTutor().getId());
            ticket.setTutor(target);
            auditService.record(AuditEntityType.TICKET, ticket.getId(), TICKET_ACTION,
                    AuditChanges.of().value("tutorId", previous, targetId), null);
        }
        Beneficiary beneficiary = ticket.getBeneficiary();
        if (!beneficiary.getOwnerTutor().getId().equals(target.getId())) {
            String owner = TsidMapper.toExternal(beneficiary.getOwnerTutor().getId());
            beneficiary.setOwnerTutor(target);
            auditService.record(AuditEntityType.BENEFICIARY, beneficiary.getId(), TICKET_ACTION,
                    AuditChanges.of().value("ownerTutorId", owner, targetId), null);
        }
    }
}
