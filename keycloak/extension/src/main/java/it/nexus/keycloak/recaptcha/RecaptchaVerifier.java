package it.nexus.keycloak.recaptcha;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import org.jboss.logging.Logger;

/**
 * Verifica con Google del segno di reCAPTCHA v3 (US-1316, design §3). Rifiuta un segno mancante, non valido, scaduto,
 * di un'altra azione o con un punteggio sotto la soglia; se Google non risponde o risponde con un errore che non
 * riguarda il segno, la richiesta prosegue (scelta del PO del 26/12). Nel log solo l'esito, il punteggio e i codici
 * d'errore di Google: mai il segno, la chiave, lo username o l'IP.
 */
public class RecaptchaVerifier {

    /** Esito del controllo. */
    public enum Outcome {
        /** Punteggio pari o superiore alla soglia. */
        PASSED,
        /** Richiesta da rifiutare. */
        REJECTED,
        /** Google non ha verificato: si prosegue come se il controllo fosse riuscito. */
        SKIPPED
    }

    static final Duration TIMEOUT = Duration.ofSeconds(3);

    /** Errori di Google che riguardano il segno mandato dalla pagina: la richiesta si rifiuta. */
    private static final Set<String> TOKEN_ERRORS =
            Set.of("missing-input-response", "invalid-input-response", "timeout-or-duplicate");

    private static final Logger LOGGER = Logger.getLogger(RecaptchaVerifier.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final RecaptchaSettings settings;
    private final HttpClient client;

    public RecaptchaVerifier(RecaptchaSettings settings) {
        this(settings, HttpClient.newBuilder().connectTimeout(TIMEOUT).build());
    }

    RecaptchaVerifier(RecaptchaSettings settings, HttpClient client) {
        this.settings = settings;
        this.client = client;
    }

    /**
     * @param token  il segno arrivato con il modulo, {@code null} se manca
     * @param action l'azione attesa: {@code login} o {@code reset_password}
     */
    public Outcome verify(String token, String action) {
        if (token == null || token.isBlank()) {
            LOGGER.infof("reCAPTCHA (%s): rifiutato, segno mancante", action);
            return Outcome.REJECTED;
        }
        HttpResponse<String> response;
        try {
            response = client.send(request(token), HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            LOGGER.warnf("reCAPTCHA (%s): controllo saltato, Google non risponde (%s)", action, e.getClass().getSimpleName());
            return Outcome.SKIPPED;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.warnf("reCAPTCHA (%s): controllo saltato, verifica interrotta", action);
            return Outcome.SKIPPED;
        }
        if (response.statusCode() != 200) {
            LOGGER.warnf("reCAPTCHA (%s): controllo saltato, Google risponde %d", action, response.statusCode());
            return Outcome.SKIPPED;
        }
        JsonNode body;
        try {
            body = MAPPER.readTree(response.body());
        } catch (IOException e) {
            LOGGER.warnf("reCAPTCHA (%s): controllo saltato, risposta di Google non leggibile", action);
            return Outcome.SKIPPED;
        }
        return outcome(body, action);
    }

    private Outcome outcome(JsonNode body, String action) {
        Set<String> errors = new HashSet<>();
        body.path("error-codes").forEach(code -> errors.add(code.asText()));
        if (!body.path("success").asBoolean(false)) {
            if (errors.isEmpty() || errors.stream().anyMatch(TOKEN_ERRORS::contains)) {
                LOGGER.infof("reCAPTCHA (%s): rifiutato, segno non valido %s", action, errors);
                return Outcome.REJECTED;
            }
            // per esempio invalid-input-secret o le verifiche del mese finite: non dipende da chi accede
            LOGGER.warnf("reCAPTCHA (%s): controllo saltato, Google risponde %s", action, errors);
            return Outcome.SKIPPED;
        }
        String actualAction = body.path("action").asText("");
        if (!action.equals(actualAction)) {
            LOGGER.infof("reCAPTCHA (%s): rifiutato, segno di un'altra azione", action);
            return Outcome.REJECTED;
        }
        JsonNode score = body.path("score");
        if (!score.isNumber()) {
            LOGGER.infof("reCAPTCHA (%s): rifiutato, risposta senza punteggio", action);
            return Outcome.REJECTED;
        }
        if (score.asDouble() < settings.threshold()) {
            LOGGER.infof("reCAPTCHA (%s): rifiutato, punteggio %.1f sotto la soglia %.2f", action, score.asDouble(),
                    settings.threshold());
            return Outcome.REJECTED;
        }
        LOGGER.debugf("reCAPTCHA (%s): riuscito, punteggio %.1f", action, score.asDouble());
        return Outcome.PASSED;
    }

    private HttpRequest request(String token) {
        String form = "secret=" + encode(settings.secretKey()) + "&response=" + encode(token);
        return HttpRequest.newBuilder(settings.verifyUrl())
                .timeout(TIMEOUT)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
