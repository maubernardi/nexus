package it.nexus.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.nexus.domain.AppUser;
import it.nexus.domain.Project;
import it.nexus.domain.UserProject;

@Repository
public interface UserProjectRepository extends JpaRepository<UserProject, UserProject.Id> {

    List<UserProject> findByIdUserId(Long userId);

    /** Tutte le assegnazioni con il progetto, per l'elenco degli utenti in una sola query (US-104). */
    @Query("select up from UserProject up join fetch up.project")
    List<UserProject> findAllWithProject();

    /** Assegnazioni di un utente con il progetto (US-104). */
    @Query("select up from UserProject up join fetch up.project where up.user.id = :userId")
    List<UserProject> findByUserIdWithProject(@Param("userId") Long userId);

    /** Tutor attivi assegnati al progetto, per cognome e nome (US-111). */
    @Query(value = """
            select u.* from user_project up join app_user u on u.id = up.user_id
            where up.project_id = :projectId and u.active and 'TUTOR' = any (u.roles)
            order by u.last_name, u.first_name
            """, nativeQuery = true)
    List<AppUser> findActiveTutorsOf(@Param("projectId") Long projectId);

    /** Progetti che l'utente coordina, con il progetto, per nome (US-112). */
    @Query("""
            select up from UserProject up join fetch up.project
            where up.user.id = :userId and up.coordinator = true
            order by lower(up.project.name), up.project.id
            """)
    List<UserProject> findCoordinatedBy(@Param("userId") Long userId);

    /** Progetti che l'utente (per identificativo di Keycloak) coordina: quelli dei suoi report (US-1411). */
    @Query("""
            select up.project from UserProject up
            where up.user.externalId = :externalId and up.coordinator = true
            """)
    List<Project> findProjectsCoordinatedBy(@Param("externalId") String externalId);

    /** Vero se l'utente (per identificativo di Keycloak) coordina almeno un progetto (US-112). */
    boolean existsByUserExternalIdAndCoordinatorTrue(String externalId);

    /**
     * Vero se l'utente (per identificativo di Keycloak) è in un progetto attivo (US-1408): la presa in carico c'è in
     * tutti i progetti, con o senza il tutoraggio (US-1413).
     */
    @Query("""
            select count(up) > 0 from UserProject up
            where up.user.externalId = :externalId and up.project.active = true
            """)
    boolean hasActiveProject(@Param("externalId") String externalId);
}
