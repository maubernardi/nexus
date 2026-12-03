## Why

Storia **US-1406** (Sprint 23), dalla raccolta dello Sprint 20 (PO, 30/11). Chiuso un tutoraggio (US-1405), chi segue
il beneficiario dopo deve sapere cosa è già stato fatto con lui, anche in altri progetti.

## What Changes

- **Tutoraggi precedenti** nella sezione «Tutoraggio» della scheda: i tutoraggi chiusi, dal più recente, con progetto,
  Tutor, date di avvio e chiusura ed esito, anche di altri progetti.
- **Incontri**: dal tutoraggio si apre il diario in sola lettura. Date e tipologie le vede ogni Tutor che vede la
  scheda, anche di un altro progetto (P9, Q20); le note solo il Tutor di quel tutoraggio e il Coordinatore del suo
  progetto (US-1404). Il diario di un tutoraggio aperto in un altro progetto resta nascosto come prima.
- **Call Center e ADMIN**: l'elenco senza gli incontri.
- La ricerca per codice fiscale non mostra lo storico.

## Capabilities

### New Capabilities

### Modified Capabilities
- `tutoring`: lo storico dei tutoraggi; il diario dei tutoraggi chiusi a chi vede la scheda.

## Non-goals

- Il collegamento con le segnalazioni (US-1407).

## Impact

- **Backend**: `history` nel tutoraggio della scheda; il diario di un tutoraggio chiuso si legge anche da chi vede la
  scheda. La regola «chi vede la scheda» passa in `BeneficiaryVisibility`, usata dalla scheda e dal diario. Nessuna
  migrazione.
- **Frontend**: «Tutoraggi precedenti» nella sezione «Tutoraggio», con «Mostra gli incontri».
- **Collaudo**: prove T-57 sul PC del PO prima del merge (EN-11).
