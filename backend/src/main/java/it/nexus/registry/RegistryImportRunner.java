package it.nexus.registry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Istanza dell'importazione dal Registro Imprese (US-516), con il profilo {@code registry-import}: importa la cartella,
 * scrive il resoconto e chiude l'applicazione (0 = riuscita, 1 = fallita). Nel log solo conteggi e messaggi senza dati.
 */
@Slf4j
@Component
@Profile("registry-import")
@Order(Ordered.LOWEST_PRECEDENCE)
@RequiredArgsConstructor
public class RegistryImportRunner implements ApplicationRunner {

    private final RegistryImportService service;
    private final RegistryImportProperties properties;
    private final ConfigurableApplicationContext context;

    @Override
    public void run(ApplicationArguments args) {
        int exit = importDir();
        System.exit(SpringApplication.exit(context, () -> exit));
    }

    /** L'importazione con il resoconto: 0 = riuscita, 1 = fallita senza scritture. */
    int importDir() {
        try {
            Path dir = properties.dir();
            RegistryImportReport report = service.importDir(dir);
            Path out = properties.report() != null ? properties.report()
                    : dir.toAbsolutePath().resolveSibling(dir.getFileName() + "-resoconto.txt");
            Files.writeString(out, report.toText(), StandardCharsets.UTF_8);
            log.info(report.summary());
            log.info("Resoconto dell'importazione: {}", out);
            return 0;
        } catch (RegistryImportException e) {
            log.error("Importazione non eseguita: {}", e.getMessage());
        } catch (IOException | RuntimeException e) {
            // il tipo dell'errore e il punto del codice: il messaggio potrebbe citare dati dei file
            log.error("Importazione fallita, nessun dato scritto: {} in {}", e.getClass().getSimpleName(), where(e));
        }
        return 1;
    }

    /** Il primo punto del nostro codice nella pila dell'errore, oppure il primo in assoluto. */
    static String where(Throwable e) {
        StackTraceElement[] stack = e.getStackTrace();
        return Arrays.stream(stack).filter(f -> f.getClassName().startsWith("it.nexus.")).findFirst()
                .or(() -> Arrays.stream(stack).findFirst())
                .map(f -> f.getClassName() + ":" + f.getLineNumber()).orElse("?");
    }
}
