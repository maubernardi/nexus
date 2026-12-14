package it.nexus.domain.enumeration;

/** Esito della società del Registro Imprese abbinata a un'azienda (US-516). */
public enum RegistryOutcome {
    /** Proposta da valutare: l'azienda non ha ancora la partita IVA. */
    PROPOSED,
    /** Partita IVA trascritta, dall'importazione o con «Usa questa partita IVA». */
    APPLIED,
    /** Scartata con «Non è lei»: un'importazione nuova non la ripropone. */
    REJECTED
}
