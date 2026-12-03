## Why

Storia **US-1405** (Sprint 23), dalla raccolta dello Sprint 20 (PO, 30/11). Un tutoraggio finisce: chiudendolo con un
esito, il beneficiario può essere seguito in seguito da un altro Tutor o in un altro progetto.

## What Changes

- **Chiusura del tutoraggio** dalla sezione «Tutoraggio» della scheda: «Chiudi il tutoraggio», l'esito obbligatorio
  (Concluso, Abbandono, Inserito al lavoro, uguale per tutti i progetti) e la conferma.
- **Chi chiude**: il Tutor del tutoraggio o il Coordinatore del progetto (PO, 30/11).
- **Dopo la chiusura**: il diario è di sola lettura (US-1404), la scheda torna al proprietario (Q14), il beneficiario
  esce da «I miei tutoraggi» e si può avviare a un nuovo tutoraggio. Un tutoraggio chiuso non si riapre.
- Si chiude anche con una segnalazione aperta, che prosegue (Q16).
- **Audit** del beneficiario: `TUTORING_CLOSED` con l'esito.

## Capabilities

### New Capabilities

### Modified Capabilities
- `tutoring`: la chiusura con l'esito.

## Non-goals

- Lo storico dei tutoraggi chiusi nella scheda, con il diario in sola lettura (US-1406).
- Il collegamento della segnalazione al tutoraggio (US-1407).

## Impact

- **Database**: migrazione **V66**, colonna `outcome` di `tutoring` con `ck_tutoring_outcome` e
  `ck_tutoring_closed_outcome` (chiuso se e solo se ha l'esito).
- **Backend**: `POST /tutorings/{id}/close` (solo Tutor); nella scheda `closable`.
- **Frontend**: pulsante e finestra di chiusura nella sezione «Tutoraggio».
- **Collaudo**: prove T-56 sul PC del PO prima del merge (EN-11).
