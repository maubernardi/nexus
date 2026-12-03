package it.nexus.domain.enumeration;

/** Esito della chiusura del tutoraggio (US-1405): uguale per tutti i progetti (PO, 30/11). */
public enum TutoringOutcome {
    /** Concluso. */
    CONCLUDED,
    /** Abbandono. */
    DROPPED_OUT,
    /** Inserito al lavoro. */
    EMPLOYED
}
