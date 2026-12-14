package it.nexus.registry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import it.nexus.domain.RegistrySociety;

/**
 * File CSV del portale dei dati ad elevato valore delle imprese (InfoCamere, CC BY 4.0), US-516. Colonne: ragione
 * sociale, forma giuridica, codice fiscale, stato («Registrata» o «Cancellata»), data di registrazione, indirizzo della
 * sede legale ({@code VIA_CIVICO_PROV_COMUNE_CAP}), codice NACE, data di aggiornamento e di erogazione.
 *
 * <p>Le virgole nella ragione sociale e nell'indirizzo non sono tra virgolette: la riga si legge a partire dal primo
 * codice fiscale di 11 cifre seguito dallo stato. A sinistra ci sono ragione sociale e forma giuridica, a destra la
 * data, l'indirizzo e le ultime tre colonne.
 */
final class RegistryCsvReader {

    private static final Pattern FISCAL_CODE = Pattern.compile("\\d{11}");
    private static final String REGISTERED = "Registrata";
    private static final String CANCELLED = "Cancellata";
    /** Colonne dopo l'indirizzo: codice NACE, data di aggiornamento e di erogazione. */
    private static final int TRAILING = 3;

    /** Società lette dalla cartella, con i conteggi per il resoconto. */
    record Result(List<RegistrySociety> societies, int files, int rows, int unreadable) {
    }

    private RegistryCsvReader() {
    }

    /** I file {@code .csv} della cartella, in ordine di nome; la prima riga di ogni file è l'intestazione. */
    static Result read(Path dir) throws IOException {
        List<Path> files;
        try (Stream<Path> list = Files.list(dir)) {
            files = list.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".csv"))
                    .sorted().toList();
        }
        List<RegistrySociety> societies = new ArrayList<>();
        int rows = 0;
        int unreadable = 0;
        for (Path file : files) {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (String line : lines.subList(Math.min(1, lines.size()), lines.size())) {
                if (line.isBlank()) {
                    continue;
                }
                rows++;
                RegistrySociety society = parse(line);
                if (society == null) {
                    unreadable++;
                } else {
                    societies.add(society);
                }
            }
        }
        return new Result(List.copyOf(societies), files.size(), rows, unreadable);
    }

    /** Una riga del file, oppure {@code null} se non si legge: niente codice fiscale con lo stato, nome o comune. */
    static RegistrySociety parse(String line) {
        String[] fields = stripBom(line).split(",", -1);
        // servono almeno: nome, forma, codice fiscale, stato, data, indirizzo e le ultime tre colonne
        for (int i = 2; i + 4 + TRAILING <= fields.length; i++) {
            if (FISCAL_CODE.matcher(fields[i]).matches()
                    && (REGISTERED.equals(fields[i + 1]) || CANCELLED.equals(fields[i + 1]))) {
                String name = unquote(String.join(",", Arrays.copyOfRange(fields, 0, i - 1)));
                String address = String.join(",", Arrays.copyOfRange(fields, i + 3, fields.length - TRAILING));
                String town = town(address);
                if (name.isEmpty() || town.isEmpty()) {
                    return null;
                }
                return new RegistrySociety(fields[i], name, town, CANCELLED.equals(fields[i + 1]));
            }
        }
        return null;
    }

    /** Il comune è la penultima parte dell'indirizzo separata da «_»; vuoto se l'indirizzo non ha quella forma. */
    static String town(String address) {
        String[] parts = address.split("_", -1);
        return parts.length < 3 ? "" : parts[parts.length - 2].strip();
    }

    /** Un nome tutto tra virgolette, come lo scrive un CSV, perde le virgolette esterne e raddoppiate. */
    private static String unquote(String name) {
        String value = name.strip();
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1).replace("\"\"", "\"").strip();
        }
        return value;
    }

    private static String stripBom(String line) {
        return line.startsWith("﻿") ? line.substring(1) : line;
    }
}
