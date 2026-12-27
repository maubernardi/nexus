package it.nexus.keycloak.recaptcha;

import org.keycloak.Config;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.authenticators.browser.UsernamePasswordFormFactory;
import org.keycloak.models.KeycloakSession;

/**
 * Prende il posto della fabbrica di Keycloak con lo stesso id ({@code auth-username-password-form}): un
 * {@code order()} più alto fa scegliere questa (design §1). Così il flusso «browser» del realm non cambia.
 */
public class RecaptchaUsernamePasswordFormFactory extends UsernamePasswordFormFactory {

    /** Più alto dello 0 delle fabbriche di Keycloak. */
    static final int ORDER = 100;

    @Override
    public void init(Config.Scope config) {
        super.init(config);
        RecaptchaSupport.init(System.getenv());
    }

    @Override
    public Authenticator create(KeycloakSession session) {
        return new RecaptchaUsernamePasswordForm(session);
    }

    @Override
    public int order() {
        return ORDER;
    }
}
