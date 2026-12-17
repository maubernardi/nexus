package it.nexus.services.reports;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Un foglio del report del progetto (US-1411, US-1412).
 *
 * @param name nome del foglio e suo titolo; Excel non ammette «/» né più di 31 caratteri
 * @param period vero se i numeri sono di un periodo («Dal» e «Al»), falso se sono a un giorno solo («Alla data»)
 * @param counting come si conta, scritto sotto i numeri
 * @param columns le colonne dopo la voce
 * @param lines le voci, con un valore per colonna
 */
public record ReportSheet(String name, boolean period, String counting, List<Column> columns, List<Line> lines) {

    /** Una colonna di valori: l'intestazione e il formato di Excel. */
    public enum Column {
        NUMBER("Numero", "#,##0"),
        PERCENT("Percentuale", "0.0%"),
        AVERAGE_DAYS("Giorni in media", "#,##0.0"),
        TICKETS("Segnalazioni", "#,##0");

        private final String header;
        private final String format;

        Column(String header, String format) {
            this.header = header;
            this.format = format;
        }

        public String header() {
            return header;
        }

        public String format() {
            return format;
        }
    }

    /** Una voce con i suoi valori, nell'ordine delle colonne (nullo = cella vuota); {@code main} la mette in evidenza. */
    public record Line(String label, boolean main, List<Number> values) {

        public static Line main(String label, Number... values) {
            return new Line(label, true, Collections.unmodifiableList(Arrays.asList(values)));
        }

        public static Line detail(String label, Number... values) {
            return new Line(label, false, Collections.unmodifiableList(Arrays.asList(values)));
        }

        /** Il totale di un gruppo di voci, con la sua percentuale. */
        public static Line total(String label, long total) {
            return main(label, total, share(total, total));
        }

        /** Una voce del gruppo, con la percentuale sul totale. */
        public static Line part(String label, long value, long total) {
            return detail(label, value, share(value, total));
        }

        /** Su un totale zero la percentuale non esiste: cella vuota, non zero. */
        private static Double share(long value, long total) {
            return total == 0 ? null : (double) value / total;
        }
    }
}
