## Why

Storia **US-1408** (Sprint 23), dalla raccolta dello Sprint 20 (PO, 30/11). Avviati i tutoraggi (US-1403), il Tutor
deve ritrovare in un posto i beneficiari che segue, e il Coordinatore quelli dei Tutor del suo progetto.

## What Changes

- **«I miei tutoraggi»**: nuova pagina con i tutoraggi aperti del Tutor (beneficiario, progetto, data di avvio), in
  ordine di cognome; dal nome si apre la scheda del beneficiario.
- **Coordinatore**: vede anche i tutoraggi dei Tutor dei progetti che coordina, con il nome del Tutor.
- **Ricerca e pagine**: ricerca per nome e cognome (parole in qualsiasi ordine, senza badare a maiuscole e accenti),
  filtro per progetto, pagine da 10, 25, 50 o 100 righe come le aziende (US-513); tutto nell'indirizzo.
- **Home**: il pulsante grande «I miei tutoraggi» del Tutor, prima di «Bacheca», solo per chi ha un progetto con il
  tutoraggio o un tutoraggio aperto. Nel menu non c'è: con sei voci il menu del Tutor non sta più in riga.
- **Ultimo incontro e numero di incontri**: arrivano con il diario degli incontri (US-1404), la storia successiva.

## Capabilities

### New Capabilities

### Modified Capabilities
- `tutoring`: l'elenco «I miei tutoraggi».
- `home-shortcuts`: il pulsante «I miei tutoraggi» del Tutor.

## Non-goals

- Ultimo incontro e numero di incontri nell'elenco (US-1404); tutoraggi chiusi (US-1405, US-1406).
- Una voce nel menu principale.

## Impact

- **Backend**: `GET /tutorings` (solo Tutor) con ricerca, progetto e pagina; in `/me` il nuovo `tutoring`. Nessuna
  migrazione.
- **Frontend**: pagina `/tutoraggi`, pulsante nella Home.
- **Collaudo**: prove T-54 sul PC del PO prima del merge (EN-11).
