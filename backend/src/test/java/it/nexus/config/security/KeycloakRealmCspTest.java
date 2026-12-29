package it.nexus.config.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

/**
 * Content-Security-Policy delle pagine di Keycloak (US-1316, US-1318): i realm di produzione e di sviluppo permettono
 * il riquadro di reCAPTCHA da https://www.recaptcha.net, e da https://www.google.com per le versioni di NEXUS prima di
 * US-1318, con la stessa policy che lo script del server mette nel realm già installato. Il tema carica reCAPTCHA da un
 * indirizzo ammesso: un riquadro bloccato fa rifiutare ogni accesso.
 */
class KeycloakRealmCspTest {

    private static final Path PRODUCTION = Path.of("..", "infra", "deploy", "keycloak", "nexus-realm.json");
    private static final Path DEVELOPMENT = Path.of("..", "infra", "keycloak", "nexus-realm.json");
    private static final Path SCRIPT = Path.of("..", "infra", "deploy", "keycloak-recaptcha-csp.sh");

    /** La policy di Keycloak 26.8.4 con i due indirizzi di Google in frame-src. */
    private static final String CSP = "frame-src 'self' https://www.recaptcha.net https://www.google.com; "
            + "frame-ancestors 'self'; object-src 'none';";

    private static final Path THEME = Path.of("..", "keycloak", "themes", "nexus", "login", "template.ftl");

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private static String csp(Path realm) {
        return JSON.readTree(realm.toFile()).path("browserSecurityHeaders").path("contentSecurityPolicy").asString("");
    }

    @Test
    void realmDiProduzioneEDiSviluppo_conGoogleInFrameSrc() {
        assertThat(csp(PRODUCTION)).isEqualTo(CSP);
        assertThat(csp(DEVELOPMENT)).isEqualTo(CSP);
    }

    @Test
    void scriptDelServer_conLaStessaPolicy() throws IOException {
        Matcher policy = Pattern.compile("(?m)^readonly CSP=\"([^\"]+)\"$").matcher(Files.readString(SCRIPT));
        assertThat(policy.find()).isTrue();
        assertThat(policy.group(1)).isEqualTo(CSP);
    }

    @Test
    void temaDiKeycloak_caricaRecaptchaDaRecaptchaNet_ammessoDallaPolicy() throws IOException {
        Matcher script = Pattern.compile("src=\"(https://[^/\"]+)/recaptcha/api\\.js").matcher(Files.readString(THEME));
        assertThat(script.find()).isTrue();
        assertThat(script.group(1)).isEqualTo("https://www.recaptcha.net");
        assertThat(CSP).contains(" " + script.group(1) + " ");
        assertThat(script.find()).isFalse();
    }
}
