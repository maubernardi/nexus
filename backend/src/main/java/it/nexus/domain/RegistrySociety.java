package it.nexus.domain;

/**
 * Società del Registro Imprese (US-516) come la scrive il Registro: partita IVA (il codice fiscale della società), nome,
 * comune della sede legale e se è cancellata. Dati pubblici (CC BY 4.0), ma nei log non vanno.
 */
public record RegistrySociety(String vatCode, String name, String town, boolean cancelled) {

    @Override
    public String toString() {
        return "RegistrySociety[cancelled=" + cancelled + "]";
    }
}
