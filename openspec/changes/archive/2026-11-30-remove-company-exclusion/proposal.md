## Why

Storia **US-606** (Sprint 20), dalla ricerca A42 della review dello Sprint 19. Un'azienda esclusa per una segnalazione
(US-603, o per il rifiuto della proposta, US-702) oggi resta esclusa per sempre: se l'esclusione è stata messa per
sbaglio o le cose sono cambiate, l'azienda non torna più tra le mansioni compatibili.

## What Changes

- **Togliere l'esclusione**: Call Center e ADMIN tolgono un'esclusione dall'elenco delle aziende escluse della
  segnalazione, con un motivo obbligatorio, alle stesse condizioni dell'esclusione (segnalazione presa in carico, in
  lavorazione o riaperta). Vale anche per l'esclusione nata dal rifiuto della proposta.
- **L'azienda torna tra le compatibili** della segnalazione e si può escludere di nuovo.
- **L'esclusione non si cancella**: nel dettaglio resta tra le «Esclusioni tolte», con il motivo dell'esclusione e
  quello della rimozione, chi e quando; anche lo storico dell'azienda la mostra.
- **Cronologia e audit** (EN-2): voce «Esclusione tolta» con l'azienda e il motivo.

## Capabilities

### New Capabilities
<!-- nessuna -->

### Modified Capabilities
- `job-matching`: rimozione dell'esclusione di un'azienda per una segnalazione.

## Non-goals

- Togliere un'esclusione quando la segnalazione non si può abbinare (per esempio con una proposta in corso): si toglie
  quando torna in lavorazione o riaperta, come si esclude.
- Avvisi al Tutor: la rimozione si vede nella cronologia.

## Impact

- **Database**: migrazione **V58**, tabella `removed_company_exclusion` in sola aggiunta (trigger come
  `company_note`): l'esclusione attiva resta in `ticket_company_blacklist`, che continua a filtrare le compatibili.
  `infra/deploy/pulizia-demo.sql` svuota anche la tabella nuova.
- **Backend**:
  - `POST /api/v1/tickets/{id}/exclusions/{companyId}/removal` con il motivo, per Call Center e ADMIN;
  - l'elenco delle esclusioni comprende quelle tolte (`removedAt`, `removalAuthorName`, `removalReason`);
  - voce `COMPANY_EXCLUSION_REMOVE` nella cronologia; evento `ESCLUSIONE_TOLTA` nello storico dell'azienda.
- **Frontend**: nell'elenco delle aziende escluse il comando «Togli l'esclusione» con il motivo; le esclusioni tolte
  in un elenco a parte; la voce nella cronologia e nello storico dell'azienda; testi in `it.ts`.
- **Accessibilità**: modulo con etichetta e riepilogo degli errori, esito annunciato con il focus; test con axe.
- **Collaudo**: prove T-44 sul PC del PO prima del merge (EN-11).
