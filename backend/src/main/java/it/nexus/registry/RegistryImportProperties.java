package it.nexus.registry;

import java.nio.file.Path;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Importazione dal Registro Imprese (US-516), con il profilo {@code registry-import}: la cartella con tutti i file CSV
 * scaricati dal portale e, se indicato, dove scrivere il resoconto (altrimenti accanto alla cartella).
 */
@ConfigurationProperties(prefix = "nexus.registry-import")
public record RegistryImportProperties(Path dir, Path report) {
}
