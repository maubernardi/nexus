package it.nexus.keycloak.recaptcha;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.authenticators.browser.UsernamePasswordForm;
import org.keycloak.events.Details;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.UserModel;
import org.keycloak.models.utils.KeycloakModelUtils;
import org.keycloak.services.managers.AuthenticationManager;

/**
 * La pagina di accesso di Keycloak con il controllo reCAPTCHA prima della password (US-1316). Il rifiuto è un evento
 * {@code LOGIN_ERROR} con l'errore {@code recaptcha_rejected} e passa da {@code context.challenge}, che a differenza di
 * {@code failureChallenge} non conta per il blocco dopo i tentativi falliti. Fuori dal realm «nexus» o senza chiavi è
 * la pagina di Keycloak.
 */
public class RecaptchaUsernamePasswordForm extends UsernamePasswordForm {

    static final String ACTION = "login";

    public RecaptchaUsernamePasswordForm(KeycloakSession session) {
        super(session);
    }

    @Override
    public void authenticate(AuthenticationFlowContext context) {
        if (RecaptchaSupport.active(context)) {
            RecaptchaSupport.addToPage(context, ACTION);
        }
        super.authenticate(context);
    }

    @Override
    public void action(AuthenticationFlowContext context) {
        if (!RecaptchaSupport.active(context)) {
            super.action(context);
            return;
        }
        RecaptchaSupport.addToPage(context, ACTION);
        MultivaluedMap<String, String> formData = context.getHttpRequest().getDecodedFormParameters();
        // «Annulla» non manda credenziali: niente da controllare
        if (formData.containsKey("cancel")
                || RecaptchaSupport.verify(formData, ACTION) != RecaptchaVerifier.Outcome.REJECTED) {
            super.action(context);
            return;
        }
        reject(context, formData.getFirst(AuthenticationManager.FORM_USERNAME));
    }

    private void reject(AuthenticationFlowContext context, String username) {
        if (username != null && !username.isBlank()) {
            context.getEvent().detail(Details.USERNAME, username);
            // l'evento va negli accessi dell'utente, se esiste; nessun conteggio per il blocco
            UserModel user = KeycloakModelUtils.findUserByNameOrEmail(context.getSession(), context.getRealm(),
                    username.trim());
            if (user != null) {
                context.getEvent().user(user);
            }
        }
        context.getEvent().error(RecaptchaSupport.REJECTED_ERROR);
        // la pagina resta quella di accesso con lo username già scritto, senza la password
        MultivaluedMap<String, String> kept = new MultivaluedHashMap<>();
        if (username != null) {
            kept.putSingle(AuthenticationManager.FORM_USERNAME, username);
        }
        context.form().setFormData(kept);
        context.challenge(challenge(context, RecaptchaSupport.REJECTED_MESSAGE, null));
    }
}
