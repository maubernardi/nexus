## Why

Storia **US-1401** (Sprint 22), dalla raccolta dello Sprint 20 (PO, 30/11). Non tutti i progetti seguono il beneficiario
con un diario degli incontri, e non tutti fanno segnalazioni: il tutoraggio e le segnalazioni diventano due funzionalità
da accendere per progetto. I progetti di oggi fanno solo segnalazioni e per loro non cambia nulla.

## What Changes

- **Due interruttori per progetto**, nella pagina «Cataloghi» dell'ADMIN: «Segnalazioni» e «Tutoraggio con diario».
  - I progetti di oggi e quelli nuovi partono con le segnalazioni accese e il tutoraggio spento.
  - Ogni cambio è nell'audit del progetto.
- **Segnalazioni solo dove sono accese**: il server rifiuta una segnalazione nuova, una candidatura dalla bacheca o la
  correzione del progetto verso un progetto con le segnalazioni spente; il modulo propone solo i progetti con le
  segnalazioni accese.
- **Spegnere non chiude nulla**: le segnalazioni aperte proseguono fino alla fine.
- `GET /me/projects` dice per ogni progetto quali funzionalità ha accese.

## Capabilities

### New Capabilities
<!-- nessuna -->

### Modified Capabilities
- `reference-data`: funzionalità dei progetti.
- `ticket-submission`: segnalazioni solo nei progetti con le segnalazioni accese.

## Non-goals

- Il controllo sull'avvio del tutoraggio: l'interruttore si salva ora, l'avvio arriva con US-1403 e lo rispetterà.
- Le tipologie di incontro (US-1402).

## Impact

- **Database**: migrazione **V61**, `project.referrals_enabled` (predefinito vero) e `project.tutoring_enabled`
  (predefinito falso).
- **Backend**: `GET /document-catalogs/project-features` e `PUT /document-catalogs/projects/{id}/features` per l'ADMIN;
  controllo nelle tre strade che scelgono il progetto di una segnalazione; `referrals` e `tutoring` in `/me/projects`.
- **Frontend**: sezione «Funzionalità dei progetti» nei cataloghi; modulo della segnalazione, candidatura e correzione
  con i soli progetti con le segnalazioni accese; testi in `it.ts`.
- **Collaudo**: prove T-48 sul PC del PO prima del merge (EN-11).
