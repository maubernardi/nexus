package it.nexus.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.nexus.domain.ClosureReport;

@Repository
public interface ClosureReportRepository extends JpaRepository<ClosureReport, Long> {

    Optional<ClosureReport> findByTicketId(Long ticketId);

    boolean existsByTicketId(Long ticketId);

    /** Valutazioni di un'azienda (US-1104): i report con i voti, dal tirocinio finito più di recente. */
    @Query(value = """
            select r from ClosureReport r
            where r.company.id = :companyId and r.companyInteraction is not null
            order by r.actualEndDate desc nulls last, r.createdAt desc, r.id desc
            """, countQuery = """
            select count(r) from ClosureReport r
            where r.company.id = :companyId and r.companyInteraction is not null
            """)
    Page<ClosureReport> findCompanyReviews(@Param("companyId") Long companyId, Pageable page);

    /**
     * Per ogni azienda indicata con almeno una valutazione: id, media delle medie dei tre voti e numero delle
     * valutazioni (US-1104).
     */
    @Query("""
            select r.company.id, avg((r.companyInteraction + r.companyWelcome + r.companyTraining) / 3.0), count(r)
            from ClosureReport r
            where r.company.id in :companyIds and r.companyInteraction is not null
            group by r.company.id
            """)
    List<Object[]> companyReviewSummaries(@Param("companyIds") Collection<Long> companyIds);

    /** Tirocini conclusi, e quanti di questi con l'assunzione (US-1412). */
    interface Concluded {

        long getTotal();

        long getHired();
    }

    /**
     * Tirocini del progetto conclusi nel periodo, estremi compresi (US-1412): vale la fine effettiva; nei report di prima
     * di US-1009, che non l'hanno, il giorno dell'invio.
     */
    @Query(value = """
            select count(*) as total, count(*) filter (where c.hired) as hired
            from closure_report c
                     join ticket t on t.id = c.ticket_id
            where t.project_id = :projectId
              and coalesce(c.actual_end_date, (c.created_at at time zone 'Europe/Rome')::date) between :since and :until
            """, nativeQuery = true)
    Concluded countConcluded(@Param("projectId") Long projectId, @Param("since") LocalDate since,
            @Param("until") LocalDate until);
}
