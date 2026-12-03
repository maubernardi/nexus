package it.nexus.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.nexus.domain.TutoringMeeting;

@Repository
public interface TutoringMeetingRepository extends JpaRepository<TutoringMeeting, Long> {

    /** Il diario di un tutoraggio, dal più recente; a pari data, dall'ultimo registrato. */
    @EntityGraph(attributePaths = "type")
    List<TutoringMeeting> findByTutoringIdOrderByDateDescIdDesc(Long tutoringId);

    Optional<TutoringMeeting> findByIdAndTutoringId(Long id, Long tutoringId);

    /** Data dell'ultimo incontro del tutoraggio, {@code null} senza incontri: la chiusura non va prima (PO, 03/12). */
    @Query("select max(m.date) from TutoringMeeting m where m.tutoring.id = :tutoringId")
    LocalDate lastDate(@Param("tutoringId") Long tutoringId);

    /** Tutti gli incontri di un beneficiario, di tutti i suoi tutoraggi: per l'anonimizzazione. */
    List<TutoringMeeting> findByTutoringBeneficiaryId(Long beneficiaryId);

    /** Ultimo incontro e numero di incontri di alcuni tutoraggi, per «I miei tutoraggi» (US-1408). */
    @Query("""
            select m.tutoring.id as tutoringId, max(m.date) as lastDate, count(m) as count
            from TutoringMeeting m where m.tutoring.id in :tutoringIds group by m.tutoring.id
            """)
    List<Summary> summaries(@Param("tutoringIds") Collection<Long> tutoringIds);

    interface Summary {
        Long getTutoringId();

        LocalDate getLastDate();

        long getCount();
    }
}
