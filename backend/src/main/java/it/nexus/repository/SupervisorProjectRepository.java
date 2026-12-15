package it.nexus.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.nexus.domain.SupervisorProject;

@Repository
public interface SupervisorProjectRepository extends JpaRepository<SupervisorProject, SupervisorProject.Id> {

    /** Tutti i progetti dei Supervisori con il progetto, per l'elenco degli utenti in una sola query (US-1410). */
    @Query("select sp from SupervisorProject sp join fetch sp.project")
    List<SupervisorProject> findAllWithProject();

    /** Progetti di un Supervisore con il progetto (US-1410). */
    @Query("select sp from SupervisorProject sp join fetch sp.project where sp.user.id = :userId")
    List<SupervisorProject> findByUserIdWithProject(@Param("userId") Long userId);

    /** Progetti di un Supervisore (per identificativo di Keycloak), per nome: quelli dei suoi report (US-1410). */
    @Query("""
            select sp from SupervisorProject sp join fetch sp.project
            where sp.user.externalId = :externalId
            order by lower(sp.project.name), sp.project.id
            """)
    List<SupervisorProject> findByUserExternalId(@Param("externalId") String externalId);
}
