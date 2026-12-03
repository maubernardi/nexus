package it.nexus.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.nexus.domain.Beneficiary;

@Repository
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    /**
     * Ultima attività di un beneficiario (US-1314): le sue segnalazioni, le schede dei tirocini, l'avvio dei tutoraggi
     * quando è registrato (US-1403; la data di avvio la sceglie il Tutor e può essere passata) e gli incontri del
     * diario, registrati o corretti (US-1404); senza né segnalazioni né tutoraggi, la
     * registrazione. La modifica della scheda del beneficiario non conta. {@code GREATEST} ignora i {@code NULL} delle
     * sottoquery senza righe.
     */
    String LAST_ACTIVITY = """
            GREATEST(b.created_at,
                (SELECT max(t.updated_at) FROM ticket t WHERE t.beneficiary_id = b.id),
                (SELECT max(i.updated_at) FROM internship i JOIN ticket t ON t.id = i.ticket_id
                 WHERE t.beneficiary_id = b.id),
                (SELECT max(tu.created_at) FROM tutoring tu WHERE tu.beneficiary_id = b.id),
                (SELECT max(m.updated_at) FROM tutoring_meeting m JOIN tutoring tu ON tu.id = m.tutoring_id
                 WHERE tu.beneficiary_id = b.id))
            """;

    @EntityGraph(attributePaths = "residenceZone")
    List<Beneficiary> findByOwnerTutorIdOrderByLastNameAscFirstNameAsc(Long ownerTutorId);

    /** Tutti, per l'ADMIN (US-1303). */
    @EntityGraph(attributePaths = {"residenceZone", "ownerTutor"})
    List<Beneficiary> findAllByOrderByLastNameAscFirstNameAsc();

    /** Da segnare: né anonimizzati, né tenuti, né già segnati, senza attività da prima di {@code threshold}. */
    @Query(value = "SELECT b.id FROM beneficiary b WHERE b.anonymized_at IS NULL AND b.kept_reason IS NULL"
            + " AND b.anonymization_due_since IS NULL AND " + LAST_ACTIVITY + " < :threshold", nativeQuery = true)
    List<Long> findIdsInactiveSince(@Param("threshold") Instant threshold);

    /**
     * Segnati che non sono più da anonimizzare: hanno avuto attività dopo il segno, oppure dopo {@code threshold}
     * (il periodo di conservazione è stato allungato, US-1314).
     */
    @Query(value = "SELECT b.id FROM beneficiary b WHERE b.anonymization_due_since IS NOT NULL"
            + " AND b.anonymized_at IS NULL AND (" + LAST_ACTIVITY + " > b.anonymization_due_since OR "
            + LAST_ACTIVITY + " >= :threshold)", nativeQuery = true)
    List<Long> findIdsNoLongerDue(@Param("threshold") Instant threshold);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Beneficiary b set b.anonymizationDueSince = :due where b.id in :ids")
    int setAnonymizationDue(@Param("ids") Collection<Long> ids, @Param("due") Instant due);

    /** Da anonimizzare (US-1315): con il segno del controllo notturno. */
    long countByAnonymizationDueSinceIsNotNull();

    /** Codice fiscale già registrato (US-207). */
    boolean existsByFiscalCode(String fiscalCode);

    boolean existsByFiscalCodeAndIdNot(String fiscalCode, Long id);

    /** Ricerca per codice fiscale esatto, già in maiuscolo (US-1403). */
    Optional<Beneficiary> findByFiscalCode(String fiscalCode);

    /** Beneficiari indicati, con la zona, per l'elenco del Tutor (US-1403). */
    @EntityGraph(attributePaths = "residenceZone")
    List<Beneficiary> findByIdIn(Collection<Long> ids);
}
