package it.nexus.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.nexus.domain.AppUser;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByExternalId(String externalId);

    /** Utenti dei tentativi di accesso falliti, per mostrarne il nome (US-113). */
    List<AppUser> findByExternalIdIn(Collection<String> externalIds);

    Optional<AppUser> findByUsername(String username);

    List<AppUser> findByUsernameIn(Collection<String> usernames);

    /** Elenco per l'ADMIN (US-103): prima gli attivi, poi per cognome e nome. */
    List<AppUser> findAllByOrderByActiveDescLastNameAscFirstNameAsc();

    boolean existsByUsernameIgnoreCase(String username);

    /** Username già usato da un altro utente (US-116). */
    boolean existsByUsernameIgnoreCaseAndIdNot(String username, Long id);

    /** C'è almeno un utente con il ruolo, attivo o no: per il primo ADMIN della produzione (US-1306). */
    @Query(value = "select exists (select 1 from app_user where :role = any (roles))", nativeQuery = true)
    boolean existsWithRole(@Param("role") String role);

    /** Utenti attivi con il ruolo, tranne {@code id}: in NEXUS resta sempre almeno un ADMIN attivo (US-117). */
    @Query(value = "select count(*) from app_user where active and :role = any (roles) and id <> :id", nativeQuery = true)
    long countActiveWithRoleOtherThan(@Param("role") String role, @Param("id") Long id);

    boolean existsByEmailIgnoreCase(String email);

    /** Indirizzo già usato da un altro utente (unicità senza distinzione tra maiuscole e minuscole). */
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
