package it.nexus.keycloak.recaptcha;

import jakarta.ws.rs.core.MultivaluedMap;
import org.keycloak.Config;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.authenticators.resetcred.ResetCredentialChooseUser;

/**
 * «Password dimenticata» con il controllo reCAPTCHA prima della ricerca dell'utente (US-1316): se il segno non passa,
 * la pagina resta con il messaggio e non parte nessuna email. Prende il posto dell'autenticatore di Keycloak con lo
 * stesso id ({@code reset-credentials-choose-user}), che è anche la sua fabbrica.
 */
public class RecaptchaResetCredentialChooseUser extends ResetCredentialChooseUser {

    static final String ACTION = "reset_password";

    @Override
    public void init(Config.Scope config) {
        super.init(config);
        RecaptchaSupport.init(System.getenv());
    }

    @Override
    public int order() {
        return RecaptchaUsernamePasswordFormFactory.ORDER;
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
        if (RecaptchaSupport.verify(formData, ACTION) != RecaptchaVerifier.Outcome.REJECTED) {
            super.action(context);
            return;
        }
        // RESET_PASSWORD_ERROR: il realm non lo conserva, resta la riga nel log di Keycloak
        context.getEvent().error(RecaptchaSupport.REJECTED_ERROR);
        context.challenge(context.form().setError(RecaptchaSupport.REJECTED_MESSAGE).createPasswordReset());
    }
}
