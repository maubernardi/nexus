package it.nexus.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;

import it.nexus.domain.RemovedCompanyExclusion;

/**
 * Esclusioni tolte (US-606), in sola aggiunta: solo inserimento e lettura, nessun metodo di modifica o cancellazione
 * (che il database comunque rifiuta).
 */
@org.springframework.stereotype.Repository
public interface RemovedCompanyExclusionRepository extends Repository<RemovedCompanyExclusion, Long> {

    RemovedCompanyExclusion save(RemovedCompanyExclusion removal);

    /** Esclusioni tolte della segnalazione, con l'azienda. */
    @EntityGraph(attributePaths = "company")
    List<RemovedCompanyExclusion> findByTicketId(Long ticketId);

    /** Esclusioni tolte dell'azienda, con la segnalazione (storico dell'azienda, US-503). */
    @EntityGraph(attributePaths = "ticket")
    List<RemovedCompanyExclusion> findByCompanyId(Long companyId);
}
