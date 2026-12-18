package it.nexus.repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.nexus.domain.Ticket;
import it.nexus.domain.enumeration.TicketStatus;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {

    /** Segnalazioni assegnate alla mansione (US-605), con il tipo, dal numero più basso. */
    @Query("""
            select t from Ticket t left join fetch t.internshipType
            where t.jobSlot.id = :jobSlotId and t.jobSlotHeld = true
            order by t.number
            """)
    List<Ticket> findHolders(@Param("jobSlotId") Long jobSlotId);

    /** Segnalazioni assegnate a una delle mansioni (US-605), con il tipo: le assegnazioni di un elenco di mansioni. */
    @Query("""
            select t from Ticket t join fetch t.jobSlot left join fetch t.internshipType
            where t.jobSlot.id in :jobSlotIds and t.jobSlotHeld = true
            order by t.number
            """)
    List<Ticket> findHolders(@Param("jobSlotIds") Collection<Long> jobSlotIds);


    Optional<Ticket> findByNumber(Long number);

    /** Segnalazioni del Tutor non chiuse, per lo spostamento (US-111). */
    List<Ticket> findByTutorIdAndStatusNotOrderByNumberAsc(Long tutorId, TicketStatus closed);

    /** Segnalazioni del progetto non chiuse, per il Coordinatore (US-112). */
    List<Ticket> findByProjectIdAndStatusNotOrderByNumberAsc(Long projectId, TicketStatus closed);

    /** Segnalazioni aperte di cui l'utente è il Tutor: bloccano disattivazione e cambio di ruolo (US-105). */
    long countByTutorIdAndStatusNot(Long tutorId, TicketStatus closed);

    /** Ticket aperti acquisiti dall'operatore: tornano in coda quando esce (US-105). */
    List<Ticket> findByAssignedCcOperatorIdAndStatusNot(Long operatorId, TicketStatus closed);

    /** Segnalazioni non concluse dei beneficiari indicati (al più una per beneficiario). */
    List<Ticket> findByBeneficiaryIdInAndStatusNot(Collection<Long> beneficiaryIds, TicketStatus closed);

    /** Vero se il beneficiario ha almeno una segnalazione (anche conclusa) in uno dei progetti indicati (US-204). */
    boolean existsByBeneficiaryIdAndProjectIdIn(Long beneficiaryId, Collection<Long> projectIds);

    /** Proposte accettate con il timer attivo e il promemoria non ancora inviato (US-704). */
    List<Ticket> findByStatusAndTimerStartedAtIsNotNullAndTimerReminderSentAtIsNull(TicketStatus status);

    /** Proposte accettate con il timer scaduto all'istante indicato (US-705). */
    List<Ticket> findByStatusAndTimerDeadlineAtLessThanEqual(TicketStatus status, Instant at);

    Optional<Ticket> findFirstByBeneficiaryIdAndStatusNot(Long beneficiaryId, TicketStatus closed);

    /** Segnalazioni del beneficiario collegate a un tutoraggio (US-1407), per numero. */
    List<Ticket> findByBeneficiaryIdAndTutoringIsNotNullOrderByNumberAsc(Long beneficiaryId);

    /** Segnalazioni non chiuse collegate alla presa in carico, che passano con lei al nuovo Tutor (US-1409). */
    List<Ticket> findByTutoringIdAndStatusNot(Long tutoringId, TicketStatus closed);

    /** Candidatura in valutazione sull'annuncio: al più una ({@code uq_ticket_fast_track_board_post}, US-306). */
    Optional<Ticket> findFirstByBoardPostIdAndFastTrackTrue(Long boardPostId);

    /** Candidature in valutazione sugli annunci indicati (US-306). */
    List<Ticket> findByBoardPostIdInAndFastTrackTrue(Collection<Long> boardPostIds);

    /** Quante segnalazioni sono in uno stato (US-1411). */
    interface StatusCount {

        String getStatus();

        long getTotal();
    }

    /**
     * Segnalazioni del progetto inserite tra i due istanti, il secondo escluso, per lo stato che avevano al secondo
     * (US-1411): l'ultimo cambio fino a lì; se lo storico comincia dopo (dati dimostrativi), il suo primo stato; senza
     * storico, lo stato di oggi.
     */
    @Query(value = """
            select coalesce(
                       (select h.to_status from ticket_status_history h
                        where h.ticket_id = t.id and h.created_at < :until
                        order by h.created_at desc, h.id desc limit 1),
                       (select h.to_status from ticket_status_history h
                        where h.ticket_id = t.id
                        order by h.created_at, h.id limit 1),
                       t.status) as status,
                   count(*) as total
            from ticket t
            where t.project_id = :projectId and t.created_at >= :since and t.created_at < :until
            group by 1
            """, nativeQuery = true)
    List<StatusCount> countInsertedByStatus(@Param("projectId") Long projectId, @Param("since") Instant since,
            @Param("until") Instant until);

    /** Quante segnalazioni chiedono una mansione del catalogo (US-1412). */
    interface JobCount {

        String getName();

        long getTotal();
    }

    /**
     * Segnalazioni del progetto inserite tra i due istanti, il secondo escluso, per mansione del catalogo (US-1412).
     * Restano fuori quelle con la mansione scritta a mano ancora da approvare: il Call Center, approvandola o scegliendone
     * un'altra, la porta nel catalogo (US-302).
     */
    @Query("""
            select c.name as name, count(t) as total from Ticket t join t.requestedJobCategory c
            where t.project.id = :projectId and t.createdAt >= :since and t.createdAt < :until
            group by c.name
            """)
    List<JobCount> countInsertedByJob(@Param("projectId") Long projectId, @Param("since") Instant since,
            @Param("until") Instant until);

    /** Giorni di calendario passati in media dalla segnalazione, e su quante segnalazioni (US-1412); nulla se nessuna. */
    interface Wait {

        Double getDays();

        long getTickets();
    }

    /**
     * Dalla segnalazione alla prima proposta dell'azienda, per le prime proposte fatte nel periodo, estremi compresi
     * (US-1412). Dopo una riapertura vale sempre la prima.
     */
    @Query(value = """
            select cast(avg(p.proposed - p.inserted) as double precision) as days, count(*) as tickets
            from (select (t.created_at at time zone 'Europe/Rome')::date as inserted,
                         min((h.created_at at time zone 'Europe/Rome')::date) as proposed
                  from ticket t
                           join ticket_status_history h on h.ticket_id = t.id and h.to_status = 'PROPOSTA_AZIENDA'
                  where t.project_id = :projectId
                  group by t.id) p
            where p.proposed between :since and :until
            """, nativeQuery = true)
    Wait waitForProposal(@Param("projectId") Long projectId, @Param("since") LocalDate since,
            @Param("until") LocalDate until);

    /**
     * Dalla segnalazione all'inizio del tirocinio, per i tirocini iniziati nel periodo, estremi compresi (US-1412).
     * L'inizio è quello dei tirocini attivi ({@link InternshipRepository#countActiveOn}); un tirocinio registrato dopo
     * che era già iniziato vale zero giorni.
     */
    @Query(value = """
            select cast(avg(greatest(p.started - p.inserted, 0)) as double precision) as days, count(*) as tickets
            from (select (t.created_at at time zone 'Europe/Rome')::date as inserted,
                         coalesce(i.start_date, (
                             select min((h.created_at at time zone 'Europe/Rome')::date) from ticket_status_history h
                             where h.ticket_id = t.id and h.to_status = 'IN_TIROCINIO')) as started
                  from ticket t
                           join internship i on i.ticket_id = t.id
                  where t.project_id = :projectId and t.status in ('IN_TIROCINIO', 'FORM_RESTITUZIONE')) p
            where p.started between :since and :until
            """, nativeQuery = true)
    Wait waitForInternship(@Param("projectId") Long projectId, @Param("since") LocalDate since,
            @Param("until") LocalDate until);
}
