## Why

Storia **US-804** (Sprint 20), dalla ricerca A42 della review dello Sprint 19. La nota dell'appuntamento fissato con
l'azienda (US-801), per esempio data e ora, oggi non si corregge: se il Tutor l'ha scritta male o l'appuntamento viene
spostato, resta quella sbagliata.

## What Changes

- **Correzione della nota da parte del Tutor della segnalazione**, finché la segnalazione è in «Appuntamento», cioè
  prima dell'avvio del tirocinio. La nota corretta è obbligatoria (PO, 30/11): per togliere una nota sbagliata si
  scrive quella giusta.
- **Cronologia**: la nota scritta all'inizio resta, perché la cronologia è di sola aggiunta; la correzione è una voce
  nuova, «Nota dell'appuntamento corretta», con la nota nuova, l'autore e l'istante. La vede anche l'operatore; nessun
  avviso nuovo.
- **Nota in vigore nei dati** (PO, 30/11): con la segnalazione in «Appuntamento», la proposta all'azienda mostra la
  nota in vigore, cioè l'ultima corretta oppure quella dell'appuntamento.
- **Audit** (EN-2): la nota è testo libero, quindi nelle modifiche solo «cambiata»; il testo è il motivo dell'evento,
  come per l'appuntamento fissato.

## Capabilities

### New Capabilities
<!-- nessuna -->

### Modified Capabilities
- `ticket-lifecycle`: correzione della nota dell'appuntamento fissato.

## Non-goals

- Correggere la nota dopo l'avvio del tirocinio o dopo l'appuntamento fallito.
- Correggere la causa o la nota dell'appuntamento fallito.
- Avvisi all'operatore per la correzione: la vede nella cronologia e nei dati.

## Impact

- **Database**: nessuna migrazione; la nota in vigore si legge dall'audit (ultima tra appuntamento fissato e
  correzioni), con lo storico degli stati per le segnalazioni nate prima dell'audit.
- **Backend**:
  - `PUT /api/v1/tickets/{id}/appointment-note`, solo per il Tutor della segnalazione, con la versione;
  - `appointmentNote` e `canCorrectAppointmentNote` nel dettaglio;
  - voce `APPOINTMENT_NOTE_CORRECTED` nella cronologia.
- **Frontend**: nella proposta all'azienda la nota in vigore e il comando «Correggi la nota dell'appuntamento», con il
  modulo; la voce nella cronologia; testi in `it.ts`.
- **Accessibilità**: modulo con etichetta, aiuto e riepilogo degli errori; esito annunciato; test con axe.
- **Collaudo**: prove T-43 sul PC del PO prima del merge (EN-11).
