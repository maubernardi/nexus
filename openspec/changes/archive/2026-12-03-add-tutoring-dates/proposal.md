## Why

Richiesta del PO del 03/12, durante il collaudo dello storico (US-1406): le date di avvio e di chiusura del tutoraggio
sono dati espliciti, da chiedere a chi avvia e a chi chiude, non l'istante del clic. Un tutoraggio iniziato prima di
essere registrato in NEXUS deve poter avere la sua data vera.

## What Changes

- **Avvio** (US-1403): nella finestra «Avvia il tutoraggio» la «Data di avvio», proposta a oggi. Non futura, in ora
  italiana, e non prima della chiusura del tutoraggio precedente dello stesso beneficiario.
- **Chiusura** (US-1405): nella finestra «Chiudi il tutoraggio» la «Data di chiusura», proposta a oggi. Non futura, non
  prima dell'avvio né dell'ultimo incontro del diario.
- Le date si vedono come giorni («dal 2 dicembre 2026») nella scheda, in «I miei tutoraggi» e nello storico.
- **Audit**: la data di avvio in `TUTORING_STARTED`, quella di chiusura in `TUTORING_CLOSED`.
- **Conservazione** (US-1314): per i 10 anni conta il momento in cui l'avvio è registrato, non la data scelta.

## Capabilities

### New Capabilities

### Modified Capabilities
- `tutoring`: data di avvio e di chiusura scelte da chi avvia e chiude.
- `beneficiary-registry`: l'avvio conta per la conservazione quando è registrato.

## Non-goals

- Correggere le date di un tutoraggio già avviato o chiuso.

## Impact

- **Database**: migrazione **V67**, `started_at` e `closed_at` di `tutoring` diventano date (giorno italiano); i
  vincoli restano.
- **Backend**: `startDate` in `POST /tutorings`, `closeDate` in `POST /tutorings/{id}/close`; date al posto degli
  istanti nella scheda, in «I miei tutoraggi» e nello storico.
- **Frontend**: il campo data nelle due finestre.
- **Collaudo**: prove T-58 sul PC del PO prima del merge (EN-11).
