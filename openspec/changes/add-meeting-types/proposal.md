## Why

Storia **US-1402** (Sprint 22), dalla raccolta dello Sprint 20 (PO, 30/11). Nel diario del tutoraggio (US-1404) ogni
incontro ha una tipologia, e ogni progetto ha le sue: per esempio ALISEO con Orientamento e Verifica, GOL con A3, B3 e
B4. Serve un catalogo delle tipologie e, per ogni progetto con il tutoraggio, l'elenco di quelle ammesse.

## What Changes

- **Catalogo «Tipologie di incontro»** nella pagina «Cataloghi» dell'ADMIN, gestito come gli altri (US-106): nome, attiva
  o no; le voci si aggiungono, si rinominano e si disattivano, mai si cancellano.
- **«Pregresso»** è nel catalogo fin dall'inizio e c'è sempre in tutti i progetti con il tutoraggio: serve a riassumere
  in una voce, con una nota, gli incontri fatti prima di NEXUS. Non si disattiva e non si toglie da un progetto.
- **Tipologie per progetto**: nella sezione «Tipologie di incontro per progetto», per ogni progetto con il tutoraggio
  acceso (US-1401), l'ADMIN sceglie le tipologie ammesse, come i tipi di tirocinio per progetto (US-115). Si aggiungono
  solo tipologie attive; quelle già scelte restano anche se poi disattivate. Ogni cambio è nell'audit del progetto.

## Capabilities

### New Capabilities
<!-- nessuna -->

### Modified Capabilities
- `reference-data`: catalogo delle tipologie di incontro e tipologie ammesse per progetto.

## Non-goals

- Gli incontri e il diario (US-1404): lì la tipologia si sceglie tra quelle del progetto.
- La durata della tipologia o dell'incontro (PO, 30/11).
- Le tipologie reali dei progetti in produzione: le inserisce l'ADMIN. Gli esempi del PO sono solo nei dati finti.

## Impact

- **Database**: migrazione **V62**, tabelle `meeting_type` (con «Pregresso») e `project_meeting_type`.
- **Backend**: catalogo `meeting-types` in `/catalogs`; `GET /document-catalogs/project-meeting-types` e
  `PUT /document-catalogs/projects/{id}/meeting-types` per l'ADMIN.
- **Frontend**: due sezioni nei cataloghi, dopo «Funzionalità dei progetti»; testi in `it.ts`.
- **Collaudo**: prove T-49 sul PC del PO prima del merge (EN-11).
