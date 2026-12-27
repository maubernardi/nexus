package it.nexus.keycloak.recaptcha;

import jakarta.ws.rs.core.MultivaluedMap;
import java.util.Map;
import org.jboss.logging.Logger;
import org.keycloak.authentication.AuthenticationFlowContext;

/**
 * Parti comuni ai due autenticatori (US-1316): le impostazioni lette all'avvio, il realm in cui vale il controllo, gli
 * attributi per la pagina e la verifica del segno arrivato con il modulo.
 */
public final class RecaptchaSupport {

    /** Campo nascosto con il segno, riempito da nexus-recaptcha.js. */
    public static final String TOKEN_FIELD = "g-recaptcha-response";
    /** Attributi per template.ftl: senza, la pagina non carica nulla da Google. */
    public static final String SITE_KEY_ATTRIBUTE = "nexusRecaptchaSiteKey";
    public static final String ACTION_ATTRIBUTE = "nexusRecaptchaAction";
    /** Messaggio del rifiuto, in messages_it.properties del tema. */
    public static final String REJECTED_MESSAGE = "nexusRecaptchaRejected";
    /** Codice dell'errore negli eventi di Keycloak, letto dal registro degli accessi di NEXUS. */
    public static final String REJECTED_ERROR = "recaptcha_rejected";

    private static final Logger LOGGER = Logger.getLogger(RecaptchaSupport.class);

    private static volatile RecaptchaSettings settings = RecaptchaSettings.fromEnvironment(Map.of());
    private static volatile RecaptchaVerifier verifier = new RecaptchaVerifier(settings);
    private static volatile boolean initialized;

    private RecaptchaSupport() {
    }

    /** All'avvio di Keycloak, dalle fabbriche: legge l'ambiente una volta sola. */
    public static synchronized void init(Map<String, String> env) {
        if (initialized) {
            return;
        }
        RecaptchaSettings read = RecaptchaSettings.fromEnvironment(env);
        settings = read;
        verifier = new RecaptchaVerifier(read);
        initialized = true;
        if (read.enabled()) {
            LOGGER.infof("reCAPTCHA acceso nel realm %s, soglia %.2f", RecaptchaSettings.REALM, read.threshold());
        } else {
            LOGGER.infof("reCAPTCHA spento: mancano %s o %s", RecaptchaSettings.SITE_KEY, RecaptchaSettings.SECRET_KEY);
        }
    }

    /** Il controllo vale solo nel realm «nexus» e con le chiavi. */
    public static boolean active(AuthenticationFlowContext context) {
        return settings.enabled() && RecaptchaSettings.REALM.equals(context.getRealm().getName());
    }

    /** Gli attributi per la pagina: valgono per ogni pagina creata da context.form() nella stessa richiesta. */
    public static void addToPage(AuthenticationFlowContext context, String action) {
        settings.activeSiteKey().ifPresent(siteKey -> context.form()
                .setAttribute(SITE_KEY_ATTRIBUTE, siteKey)
                .setAttribute(ACTION_ATTRIBUTE, action));
    }

    public static RecaptchaVerifier.Outcome verify(MultivaluedMap<String, String> formData, String action) {
        return verifier.verify(formData.getFirst(TOKEN_FIELD), action);
    }
}
