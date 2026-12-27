package it.nexus.keycloak.recaptcha;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import org.junit.jupiter.api.Test;

class RecaptchaSettingsTest {

    @Test
    void senzaChiaviSpento() {
        RecaptchaSettings settings = RecaptchaSettings.fromEnvironment(Map.of());
        assertThat(settings.enabled()).isFalse();
        assertThat(settings.activeSiteKey()).isEmpty();
        assertThat(settings.threshold()).isEqualTo(0.4);
        assertThat(settings.verifyUrl()).isEqualTo(RecaptchaSettings.GOOGLE_VERIFY_URL);
    }

    @Test
    void unaChiaveSolaOVuotaSpento() {
        assertThat(RecaptchaSettings.fromEnvironment(Map.of("NEXUS_RECAPTCHA_SITE_KEY", "sito")).enabled()).isFalse();
        assertThat(RecaptchaSettings.fromEnvironment(
                Map.of("NEXUS_RECAPTCHA_SITE_KEY", "sito", "NEXUS_RECAPTCHA_SECRET_KEY", "  ")).enabled()).isFalse();
    }

    @Test
    void conLeDueChiaviAcceso() {
        RecaptchaSettings settings = RecaptchaSettings.fromEnvironment(Map.of(
                "NEXUS_RECAPTCHA_SITE_KEY", "sito", "NEXUS_RECAPTCHA_SECRET_KEY", "segreta",
                "NEXUS_RECAPTCHA_THRESHOLD", "0,6", "NEXUS_RECAPTCHA_VERIFY_URL", "http://localhost:1/verifica"));
        assertThat(settings.enabled()).isTrue();
        assertThat(settings.activeSiteKey()).contains("sito");
        assertThat(settings.threshold()).isEqualTo(0.6);
        assertThat(settings.verifyUrl()).hasToString("http://localhost:1/verifica");
    }

    @Test
    void sogliaConIlPunto() {
        assertThat(RecaptchaSettings.fromEnvironment(Map.of("NEXUS_RECAPTCHA_THRESHOLD", "0.5")).threshold())
                .isEqualTo(0.5);
    }

    @Test
    void sogliaNonValidaFermaLAvvio() {
        assertThatThrownBy(() -> RecaptchaSettings.fromEnvironment(Map.of("NEXUS_RECAPTCHA_THRESHOLD", "alta")))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("non è un numero");
        assertThatThrownBy(() -> RecaptchaSettings.fromEnvironment(Map.of("NEXUS_RECAPTCHA_THRESHOLD", "1.5")))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("tra 0 e 1");
        assertThatThrownBy(() -> RecaptchaSettings.fromEnvironment(Map.of("NEXUS_RECAPTCHA_THRESHOLD", "-0.1")))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("tra 0 e 1");
    }

    @Test
    void laChiaveSegretaNonFinisceNelTesto() {
        RecaptchaSettings settings = RecaptchaSettings.fromEnvironment(
                Map.of("NEXUS_RECAPTCHA_SITE_KEY", "sito", "NEXUS_RECAPTCHA_SECRET_KEY", "segreta-123"));
        assertThat(settings.toString()).doesNotContain("segreta-123").contains("enabled=true");
    }
}
