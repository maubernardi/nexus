package it.nexus.keycloak.recaptcha;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import it.nexus.keycloak.recaptcha.RecaptchaVerifier.Outcome;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** La tabella degli esiti del design (§3) contro un Google finto. */
class RecaptchaVerifierTest {

    private HttpServer google;
    private final AtomicInteger status = new AtomicInteger(200);
    private final AtomicReference<String> body = new AtomicReference<>("{}");
    private final AtomicInteger delayMillis = new AtomicInteger();
    private final List<String> requests = new ArrayList<>();
    private RecaptchaVerifier verifier;

    @BeforeEach
    void start() throws IOException {
        google = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        google.createContext("/verifica", exchange -> {
            requests.add(URLDecoder.decode(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8),
                    StandardCharsets.UTF_8));
            try {
                Thread.sleep(delayMillis.get());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            byte[] bytes = body.get().getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status.get(), bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        google.start();
        URI url = URI.create("http://127.0.0.1:" + google.getAddress().getPort() + "/verifica");
        verifier = new RecaptchaVerifier(new RecaptchaSettings("sito", "segreta", 0.4, url));
    }

    @AfterEach
    void stop() {
        google.stop(0);
    }

    @Test
    void punteggioSopraLaSogliaPassa() {
        body.set("{\"success\":true,\"score\":0.9,\"action\":\"login\",\"hostname\":\"localhost\"}");
        assertThat(verifier.verify("segno", "login")).isEqualTo(Outcome.PASSED);
        assertThat(requests).containsExactly("secret=segreta&response=segno");
    }

    @Test
    void punteggioUgualeAllaSogliaPassa() {
        body.set("{\"success\":true,\"score\":0.4,\"action\":\"login\"}");
        assertThat(verifier.verify("segno", "login")).isEqualTo(Outcome.PASSED);
    }

    @Test
    void punteggioSottoLaSogliaRifiutato() {
        body.set("{\"success\":true,\"score\":0.1,\"action\":\"login\"}");
        assertThat(verifier.verify("segno", "login")).isEqualTo(Outcome.REJECTED);
    }

    @Test
    void segnoMancanteRifiutatoSenzaChiamareGoogle() {
        assertThat(verifier.verify(null, "login")).isEqualTo(Outcome.REJECTED);
        assertThat(verifier.verify(" ", "login")).isEqualTo(Outcome.REJECTED);
        assertThat(requests).isEmpty();
    }

    @Test
    void segnoDiUnAltraAzioneRifiutato() {
        body.set("{\"success\":true,\"score\":0.9,\"action\":\"login\"}");
        assertThat(verifier.verify("segno", "reset_password")).isEqualTo(Outcome.REJECTED);
    }

    @Test
    void rispostaSenzaPunteggioRifiutata() {
        body.set("{\"success\":true,\"action\":\"login\"}");
        assertThat(verifier.verify("segno", "login")).isEqualTo(Outcome.REJECTED);
    }

    @Test
    void segnoNonValidoOScadutoRifiutato() {
        for (String code : List.of("invalid-input-response", "timeout-or-duplicate", "missing-input-response")) {
            body.set("{\"success\":false,\"error-codes\":[\"" + code + "\"]}");
            assertThat(verifier.verify("segno", "login")).as(code).isEqualTo(Outcome.REJECTED);
        }
        body.set("{\"success\":false}");
        assertThat(verifier.verify("segno", "login")).isEqualTo(Outcome.REJECTED);
    }

    @Test
    void erroreDiGoogleNonDelSegnoSiProsegue() {
        body.set("{\"success\":false,\"error-codes\":[\"invalid-input-secret\"]}");
        assertThat(verifier.verify("segno", "login")).isEqualTo(Outcome.SKIPPED);
    }

    @Test
    void erroreHttpSiProsegue() {
        status.set(429);
        assertThat(verifier.verify("segno", "login")).isEqualTo(Outcome.SKIPPED);
        status.set(503);
        assertThat(verifier.verify("segno", "login")).isEqualTo(Outcome.SKIPPED);
    }

    @Test
    void rispostaNonLeggibileSiProsegue() {
        body.set("<html>errore</html>");
        assertThat(verifier.verify("segno", "login")).isEqualTo(Outcome.SKIPPED);
    }

    @Test
    void googleMutoSiProsegueDopoTreSecondi() {
        delayMillis.set(5_000);
        long start = System.nanoTime();
        assertThat(verifier.verify("segno", "login")).isEqualTo(Outcome.SKIPPED);
        assertThat((System.nanoTime() - start) / 1_000_000).isLessThan(4_500);
    }

    @Test
    void googleIrraggiungibileSiProsegue() {
        google.stop(0);
        assertThat(verifier.verify("segno", "login")).isEqualTo(Outcome.SKIPPED);
    }
}
