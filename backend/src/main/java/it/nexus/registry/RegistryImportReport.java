package it.nexus.registry;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Resoconto dell'importazione dal Registro Imprese (US-516): solo conteggi, niente nomi di aziende o di società,
 * partite IVA o indirizzi.
 */
public final class RegistryImportReport {

    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.of("Europe/Rome"));

    final Instant startedAt;
    int files;
    int rows;
    int unreadable;
    int societies;
    int examined;
    int unnamed;
    int withoutTown;
    int applied;
    int appliedCancelled;
    int toEvaluate;
    int toEvaluateCancelled;
    int toEvaluateElsewhere;
    int withoutProposal;
    int exactWithTakenVat;
    /** Aziende con dati del Registro cambiati da questa importazione (le altre erano già così). */
    int changed;
    int cleared;
    int stillRejected;

    RegistryImportReport(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public int applied() {
        return applied;
    }

    public int toEvaluate() {
        return toEvaluate;
    }

    public int changed() {
        return changed;
    }

    public int unreadable() {
        return unreadable;
    }

    /** Riga per il log: solo conteggi. */
    public String summary() {
        return ("Importazione dal Registro Imprese: %d file, %d righe (%d non lette); aziende esaminate %d; trascritte "
                + "%d (cancellate %d); da valutare %d; senza proposta %d; aziende cambiate %d").formatted(files, rows,
                unreadable, examined, applied, appliedCancelled, toEvaluate, withoutProposal, changed);
    }

    public String toText() {
        StringBuilder out = new StringBuilder();
        out.append("Importazione dal Registro Imprese (US-516) — ").append(WHEN.format(startedAt)).append("\n\n");
        out.append("Fonte: Registro Imprese, dati ad elevato valore (CC BY 4.0)\n\n");
        out.append("## File\n\n");
        line(out, "File letti", files);
        line(out, "Righe lette", rows);
        line(out, "  non lette (senza codice fiscale con lo stato, nome o comune)", unreadable);
        line(out, "Società distinte", societies);
        out.append("\n## Aziende senza partita IVA\n\n");
        line(out, "Esaminate", examined);
        line(out, "  senza nome (non abbinabili)", unnamed);
        line(out, "  senza il comune della sede legale", withoutTown);
        line(out, "Partite IVA trascritte (abbinamento esatto)", applied);
        line(out, "  da società cancellate nel Registro", appliedCancelled);
        line(out, "Da valutare (proposta della società)", toEvaluate);
        line(out, "  con una società cancellata nel Registro", toEvaluateCancelled);
        line(out, "  con la società in un altro comune o senza comune", toEvaluateElsewhere);
        line(out, "Senza proposta", withoutProposal);
        line(out, "  già scartate con «Non è lei» (restano così)", stillRejected);
        line(out, "Abbinamenti esatti con la partita IVA di un'altra azienda (non trascritti)", exactWithTakenVat);
        out.append("\n## Scritture\n\n");
        line(out, "Aziende cambiate da questa importazione (le altre erano già così)", changed);
        line(out, "  proposte tolte", cleared);
        return out.toString();
    }

    private static void line(StringBuilder out, String label, int value) {
        out.append(label.startsWith("  ") ? "  - " + label.strip() : "- " + label).append(": ").append(value)
                .append('\n');
    }
}
