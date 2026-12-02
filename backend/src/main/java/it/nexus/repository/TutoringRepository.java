package it.nexus.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import it.nexus.domain.Tutoring;

@Repository
public interface TutoringRepository extends JpaRepository<Tutoring, Long> {

    /** Tutoraggio aperto del beneficiario: al più uno ({@code uq_tutoring_open_beneficiary}). */
    Optional<Tutoring> findByBeneficiaryIdAndClosedAtIsNull(Long beneficiaryId);

    /** Tutoraggi aperti di un Tutor: i suoi beneficiari in più (Q14). */
    List<Tutoring> findByTutorIdAndClosedAtIsNull(Long tutorId);

    /** Tutoraggi aperti di alcuni beneficiari, per l'elenco. */
    List<Tutoring> findByBeneficiaryIdInAndClosedAtIsNull(Collection<Long> beneficiaryIds);

    /** Il beneficiario ha tutoraggi nei progetti indicati: dentro il progetto le informazioni sono condivise (Q11). */
    boolean existsByBeneficiaryIdAndProjectIdIn(Long beneficiaryId, Collection<Long> projectIds);
}
