package it.nexus.domain.enumeration;

/**
 * Esito della chiusura del tutoraggio (US-1405): uguale per tutti i progetti (PO, 30/11). {@link #TRANSFERRED} lo mette
 * solo lo spostamento (US-1409): non si sceglie chiudendo.
 */
public enum TutoringOutcome {
    /** Concluso. */
    CONCLUDED,
    /** Abbandono. */
    DROPPED_OUT,
    /** Inserito al lavoro. */
    EMPLOYED,
    /** Spostato a un altro Tutor (US-1409): il percorso continua con la presa in carico nuova. */
    TRANSFERRED;

    /** Gli esiti che chi chiude può scegliere: tutti tranne lo spostamento. */
    public boolean isChoosable() {
        return this != TRANSFERRED;
    }
}
