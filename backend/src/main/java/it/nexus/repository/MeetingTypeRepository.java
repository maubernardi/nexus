package it.nexus.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import it.nexus.domain.MeetingType;

@Repository
public interface MeetingTypeRepository extends JpaRepository<MeetingType, Long> {

    /** Catalogo per l'ADMIN (US-1402): prima le voci attive, poi per nome. */
    List<MeetingType> findAllByOrderByActiveDescNameAsc();

    /** Voce attiva con lo stesso nome ({@code uq_meeting_type_active_name}). */
    Optional<MeetingType> findFirstByNameIgnoreCaseAndActiveTrue(String name);

    boolean existsByCode(String code);

    Optional<MeetingType> findByCode(String code);
}
