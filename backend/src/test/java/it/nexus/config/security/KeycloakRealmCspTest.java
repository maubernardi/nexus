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
 * Content-Security-Policy delle pagine di Keycloak (US-1316): i realm di produzione e di sviluppo permettono il
 * riquadro di reCAPTCHA da https://www.google.com, con la stessa policy che lo script del server mette nel realm già
 * installato.
 */
class KeycloakRealmCspTest {

    private static final Path PRODUCTION = Path.of("..", "infra", "deploy", "keycloak", "nexus-realm.json");
    private static final Path DEVELOPMENT = Path.of("..", "infra", "keycloak", "nexus-realm.json");
    private static final Path SCRIPT = Path.of("..", "infra", "deploy", "keycloak-recaptcha-csp.sh");

    /** La policy di Keycloak 26.8.4 con Google in frame-src. */
    private static final String CSP =
            "frame-src 'self' https://www.google.com; frame-ancestors 'self'; object-src 'none';";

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
}
