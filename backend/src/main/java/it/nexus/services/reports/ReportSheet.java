package it.nexus.services.reports;

import java.util.List;

/**
 * Un foglio del report del progetto (US-1411).
 *
 * @param name nome del foglio e suo titolo
 * @param period vero se i numeri sono di un periodo («Dal» e «Al»), falso se sono alla data («Alla data»)
 * @param counting come si conta, scritto sotto i numeri
 * @param lines le voci con il loro numero
 */
public record ReportSheet(String name, boolean period, String counting, List<Line> lines) {

    /** Una voce con il suo numero; {@code main} la mette in evidenza. */
    public record Line(String label, long value, boolean main) {

        public static Line main(String label, long value) {
            return new Line(label, value, true);
        }

        public static Line detail(String label, long value) {
            return new Line(label, value, false);
        }
    }
}
