package it.nexus.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.nexus.domain.Tutoring;
import it.nexus.domain.enumeration.EducationLevel;
import it.nexus.domain.enumeration.Gender;
import it.nexus.domain.enumeration.TutoringOutcome;

@Repository
public interface TutoringRepository extends JpaRepository<Tutoring, Long> {

    /**
     * Il tutoraggio acceso nel progetto vale anche per il pregresso (PO, 10/12): le prese in carico aperte senza diario
     * lo ricevono. Restituisce quante.
     */
    @Modifying(flushAutomatically = true)
    @Query("update Tutoring t set t.withDiary = true where t.project.id = :projectId and t.closedAt is null "
            + "and t.withDiary = false")
    int giveDiaryToOpen(@Param("projectId") Long projectId);

    /** Tutoraggio aperto del beneficiario: al più uno ({@code uq_tutoring_open_beneficiary}). */
    Optional<Tutoring> findByBeneficiaryIdAndClosedAtIsNull(Long beneficiaryId);

    /** Tutoraggi aperti di un Tutor: i suoi beneficiari in più (Q14). */
    List<Tutoring> findByTutorIdAndClosedAtIsNull(Long tutorId);

    /** Tutoraggi aperti di alcuni beneficiari, per l'elenco. */
    List<Tutoring> findByBeneficiaryIdInAndClosedAtIsNull(Collection<Long> beneficiaryIds);

    /** Il beneficiario ha tutoraggi nei progetti indicati: dentro il progetto le informazioni sono condivise (Q11). */
    boolean existsByBeneficiaryIdAndProjectIdIn(Long beneficiaryId, Collection<Long> projectIds);

    /**
     * Tutoraggi aperti del Tutor e quelli dei progetti che coordina (US-1408), con beneficiario, progetto e Tutor.
     * {@code projectIds} mai vuoto: senza progetti coordinati, un id che non esiste.
     */
    @EntityGraph(attributePaths = {"beneficiary", "project", "tutor"})
    @Query("""
            select t from Tutoring t
            where t.closedAt is null and (t.tutor.id = :tutorId or t.project.id in :projectIds)
            """)
    List<Tutoring> findOpenVisibleTo(@Param("tutorId") Long tutorId, @Param("projectIds") Collection<Long> projectIds);

    /** Tutoraggi chiusi del beneficiario, dal più recente, per lo storico della scheda (US-1406). */
    @EntityGraph(attributePaths = {"project", "tutor"})
    List<Tutoring> findByBeneficiaryIdAndClosedAtIsNotNullOrderByClosedAtDescIdDesc(Long beneficiaryId);

    /** La presa in carico nata da questa per spostamento (US-1409), se c'è: al più una ({@code uq_tutoring_transferred_from}). */
    Optional<Tutoring> findByTransferredFromId(Long tutoringId);

    /** L'ultimo tutoraggio chiuso del beneficiario: il nuovo non si avvia prima della sua chiusura (PO, 03/12). */
    Optional<Tutoring> findFirstByBeneficiaryIdAndClosedAtIsNotNullOrderByClosedAtDesc(Long beneficiaryId);

    /**
     * Beneficiari attivi del progetto alla data (US-1411): con la presa in carico aperta quel giorno, compreso quello
     * della chiusura. Ogni persona una volta, anche se quel giorno passa da un Tutor a un altro.
     */
    @Query("""
            select count(distinct t.beneficiary.id) from Tutoring t
            where t.project.id = :projectId and t.startedAt <= :date and (t.closedAt is null or t.closedAt >= :date)
            """)
    long countBeneficiariesInCharge(@Param("projectId") Long projectId, @Param("date") LocalDate date);

    /**
     * Le caratteristiche di una persona in carico (US-1412), per contarle: mai nome, codice fiscale o identificativo. Il
     * dato mancante è nullo.
     */
    record PersonInCharge(Gender gender, Integer birthYear, LocalDate birthDate, String nationality, String zone,
            Boolean drivingLicense, Boolean vehicle, Boolean law68, EducationLevel educationLevel, String careAgency) {
    }

    /**
     * Le persone in carico sul progetto almeno un giorno del periodo, estremi compresi (US-1412; PO, 17/12): anche chi lo
     * era già prima e chi ha chiuso. Una riga per persona, anche con più prese in carico.
     */
    @Query("""
            select new it.nexus.repository.TutoringRepository$PersonInCharge(b.gender, b.birthYear, b.birthDate,
                       b.nationality, z.name, b.hasDrivingLicense, b.hasVehicle, b.hasLaw68, b.educationLevel, a.name)
            from Beneficiary b left join b.residenceZone z left join b.careAgency a
            where exists (select 1 from Tutoring t
                          where t.beneficiary = b and t.project.id = :projectId and t.startedAt <= :until
                            and (t.closedAt is null or t.closedAt >= :since))
            """)
    List<PersonInCharge> findPeopleInCharge(@Param("projectId") Long projectId, @Param("since") LocalDate since,
            @Param("until") LocalDate until);

    /** Quante prese in carico si sono chiuse con un esito (US-1412). */
    interface OutcomeCount {

        TutoringOutcome getOutcome();

        long getTotal();
    }

    /**
     * Prese in carico del progetto chiuse nel periodo, estremi compresi, per esito (US-1412). Lo spostamento a un altro
     * Tutor non è un esito: il percorso continua (US-1409).
     */
    @Query("""
            select t.outcome as outcome, count(t) as total from Tutoring t
            where t.project.id = :projectId and t.closedAt between :since and :until
              and t.outcome <> it.nexus.domain.enumeration.TutoringOutcome.TRANSFERRED
            group by t.outcome
            """)
    List<OutcomeCount> countClosedByOutcome(@Param("projectId") Long projectId, @Param("since") LocalDate since,
            @Param("until") LocalDate until);

    /** Il Tutor (per identificativo di Keycloak) ha almeno un tutoraggio aperto: vede «I miei tutoraggi» (US-1408). */
    boolean existsByTutorExternalIdAndClosedAtIsNull(String externalId);
}
