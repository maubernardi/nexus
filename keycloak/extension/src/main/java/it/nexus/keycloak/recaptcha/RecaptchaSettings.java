package it.nexus.keycloak.recaptcha;

import java.net.URI;
import java.util.Map;
import java.util.Optional;

/**
 * Impostazioni di reCAPTCHA lette dall'ambiente all'avvio di Keycloak (US-1316). Senza una delle due chiavi il
 * controllo è spento; una soglia non valida ferma l'avvio, invece di spegnere il controllo senza dirlo.
 *
 * @param siteKey   chiave del sito, pubblica: va nella pagina
 * @param secretKey chiave segreta, solo per la verifica con Google; mai nei log
 * @param threshold punteggio minimo, da 0 a 1: con un punteggio pari o superiore la richiesta prosegue
 * @param verifyUrl indirizzo della verifica di Google; cambia solo nelle prove, con un Google finto
 */
public record RecaptchaSettings(String siteKey, String secretKey, double threshold, URI verifyUrl) {

    public static final String SITE_KEY = "NEXUS_RECAPTCHA_SITE_KEY";
    public static final String SECRET_KEY = "NEXUS_RECAPTCHA_SECRET_KEY";
    public static final String THRESHOLD = "NEXUS_RECAPTCHA_THRESHOLD";
    public static final String VERIFY_URL = "NEXUS_RECAPTCHA_VERIFY_URL";

    /** Soglia iniziale scelta dal PO il 26/12. */
    public static final double DEFAULT_THRESHOLD = 0.4;
    public static final URI GOOGLE_VERIFY_URL = URI.create("https://www.google.com/recaptcha/api/siteverify");

    /** Il realm in cui vale il controllo: mai «master», cioè la console di amministrazione. */
    public static final String REALM = "nexus";

    public static RecaptchaSettings fromEnvironment(Map<String, String> env) {
        String threshold = blankToNull(env.get(THRESHOLD));
        String verifyUrl = blankToNull(env.get(VERIFY_URL));
        return new RecaptchaSettings(
                blankToNull(env.get(SITE_KEY)),
                blankToNull(env.get(SECRET_KEY)),
                threshold == null ? DEFAULT_THRESHOLD : parseThreshold(threshold),
                verifyUrl == null ? GOOGLE_VERIFY_URL : URI.create(verifyUrl));
    }

    /** Acceso solo con tutte e due le chiavi. */
    public boolean enabled() {
        return siteKey != null && secretKey != null;
    }

    public Optional<String> activeSiteKey() {
        return enabled() ? Optional.of(siteKey) : Optional.empty();
    }

    private static double parseThreshold(String value) {
        double threshold;
        try {
            // nel .env si può scrivere 0,4 come 0.4
            threshold = Double.parseDouble(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalStateException(THRESHOLD + " non è un numero: " + value, e);
        }
        if (Double.isNaN(threshold) || threshold < 0 || threshold > 1) {
            throw new IllegalStateException(THRESHOLD + " deve essere tra 0 e 1: " + value);
        }
        return threshold;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** Senza la chiave segreta: il record finisce nei messaggi di errore e nei log. */
    @Override
    public String toString() {
        return "RecaptchaSettings[enabled=" + enabled() + ", threshold=" + threshold + ", verifyUrl=" + verifyUrl + "]";
    }
}
