package it.nexus.services.identity;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import it.nexus.domain.enumeration.Role;
import lombok.extern.slf4j.Slf4j;

/**
 * Senza Keycloak (sviluppo locale con utenti mock, test): non c'è nulla da aggiornare. Un utente creato qui esiste solo
 * in NEXUS e non può accedere con gli utenti mock.
 */
@Slf4j
@Component
@Profile("!keycloak")
public class LocalIdentityProviderUsers implements IdentityProviderUsers {

    @Override
    public void updateEmail(String externalId, String email) {
        log.info("Identity provider assente (profilo senza keycloak): email aggiornata solo in NEXUS");
    }

    @Override
    public String createUser(NewIdentityUser user) {
        log.info("Identity provider assente (profilo senza keycloak): utente creato solo in NEXUS");
        return UUID.randomUUID().toString();
    }

    @Override
    public void updateDetails(String externalId, IdentityUserDetails details) {
        log.info("Identity provider assente (profilo senza keycloak): dati aggiornati solo in NEXUS");
    }

    /** Senza Keycloak nessun account ha una password: lo username resta correggibile. */
    @Override
    public boolean hasPassword(String externalId) {
        return false;
    }

    @Override
    public void deleteUser(String externalId) {
        // nulla da annullare
    }

    @Override
    public void sendPasswordSetupEmail(String externalId, Duration lifespan, String redirectUri) {
        log.info("Identity provider assente (profilo senza keycloak): nessuna email per la password");
    }

    @Override
    public void setEnabled(String externalId, boolean enabled) {
        log.info("Identity provider assente (profilo senza keycloak): stato aggiornato solo in NEXUS");
    }

    @Override
    public void setRoles(String externalId, Set<Role> roles) {
        log.info("Identity provider assente (profilo senza keycloak): ruoli aggiornati solo in NEXUS");
    }

    @Override
    public void logout(String externalId) {
        // nessuna sessione da chiudere
    }

    @Override
    public List<LoginEvent> loginEvents(String externalId, int first, int max) {
        return List.of(); // gli utenti mock non passano da una pagina di accesso
    }

    @Override
    public List<LoginEvent> failedLogins(int first, int max) {
        return List.of();
    }
}
