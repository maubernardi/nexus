package it.nexus.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.nexus.domain.TicketCompanyBlacklist;
import jakarta.persistence.LockModeType;

@Repository
public interface TicketCompanyBlacklistRepository extends JpaRepository<TicketCompanyBlacklist, TicketCompanyBlacklist.Id> {

    List<TicketCompanyBlacklist> findByIdTicketId(Long ticketId);

    /** Esclusioni dell'azienda con la segnalazione collegata (US-503). */
    @EntityGraph(attributePaths = "ticket")
    List<TicketCompanyBlacklist> findByIdCompanyId(Long companyId);

    /**
     * L'esclusione attiva, bloccata fino alla fine della transazione: se due operatori la tolgono insieme, il secondo
     * aspetta e poi non la trova più (US-606).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from TicketCompanyBlacklist b where b.id = :id")
    Optional<TicketCompanyBlacklist> lockById(@Param("id") TicketCompanyBlacklist.Id id);
}
