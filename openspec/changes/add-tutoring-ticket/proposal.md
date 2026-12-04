## Why

Storia **US-1407** (Sprint 23), dalla raccolta dello Sprint 20 (PO, 30/11). Tutoraggio e segnalazioni restano due
circuiti distinti, ma nei progetti con entrambe le funzionalità il Tutor vuole tutto il percorso del beneficiario in un
posto: la segnalazione nasce dal tutoraggio aperto e resta collegata.

## What Changes

- **Invio dal tutoraggio**: nella sezione «Tutoraggio» della scheda il Tutor del tutoraggio aperto preme «Invia una
  segnalazione»; il modulo arriva con il beneficiario e il progetto del tutoraggio già scelti. La segnalazione del
  Tutor del tutoraggio aperto nello stesso progetto nasce collegata, anche se il beneficiario non è suo (Q14).
- **Collegamento all'avvio**: se il Tutor avvia il tutoraggio con una sua segnalazione aperta nello stesso progetto,
  la segnalazione si collega da sola (PO, 02/12).
- **Dai due lati**: nella scheda le segnalazioni collegate, del tutoraggio aperto e di quelli precedenti, si aprono dal
  numero; nel dettaglio della segnalazione il tutoraggio collegato apre la scheda del beneficiario. Il Call Center vede
  la segnalazione e il collegamento, non il diario.
- **Chiusura**: il tutoraggio si chiude anche con la segnalazione collegata aperta, che prosegue e resta collegata
  (Q16).
- **Un altro Tutor non segnala**: il beneficiario in tutoraggio con un Tutor non riceve la segnalazione di un altro
  Tutor, con l'avviso dell'avvio (Q21); nel modulo resta nell'elenco ma non si sceglie.
- Senza tutoraggio aperto la segnalazione si invia come oggi; nei progetti con le sole segnalazioni non cambia nulla.

## Capabilities

### New Capabilities

### Modified Capabilities
- `tutoring`: la segnalazione collegata al tutoraggio.
- `ticket-submission`: l'invio del Tutor del tutoraggio aperto e il blocco per gli altri Tutor (Q21).

## Non-goals

- Lo spostamento del tutoraggio tra Tutor (US-1409).
- Il collegamento a mano di una segnalazione già aperta di un altro progetto.

## Impact

- **Database**: **V68** `ticket.tutoring_id`, con la chiave esterna composta `fk_ticket_tutoring` (stesso beneficiario e
  stesso progetto) e `uq_tutoring_beneficiary_project`.
- **Backend**: collegamento all'invio, all'avvio e alla correzione del progetto; `tickets` e `ticketProjectId` nel
  tutoraggio della scheda; `tutoring` nel dettaglio della segnalazione; `blockingTutoring` nell'elenco dei beneficiari
  del Tutor; audit dell'invio e dell'avvio con il collegamento.
- **Frontend**: «Inserisci una segnalazione» e le segnalazioni collegate nella sezione «Tutoraggio»; il parametro
  `progetto` della nuova segnalazione; «Tutoraggio collegato» nel dettaglio.
- **Collaudo**: prove T-59 sul PC del PO prima del merge (EN-11).
