## Why

Decisione del PO del 09/12, con priorità su tutto: «La presa in carico di un beneficiario è FONDAMENTALE sia per il
diario CHE PER LE SEGNALAZIONI». Il PO ha scelto un'unica presa in carico (Q22): il tutoraggio di oggi diventa la presa
in carico del beneficiario, in tutti i progetti, e il diario degli incontri resta solo dove il tutoraggio è acceso. Il
10/12 ha aggiunto che l'ente che lo ha in carico è obbligatorio per la presa in carico. Storia **US-1413**, la base di
US-1414 (segnalazioni dalla presa in carico) e US-208 (censimento).

## What Changes

- **Presa in carico in tutti i progetti**: il Tutor prende in carico il beneficiario in uno qualunque dei suoi progetti
  attivi, con o senza il tutoraggio. Restano le regole del tutoraggio: una sola aperta per beneficiario, codice fiscale,
  data di avvio, chiusura con data ed esito.
- **Il diario solo con il tutoraggio**: la presa in carico ha il diario se il progetto ha il tutoraggio acceso
  all'avvio; accendendolo dopo, il diario arriva anche alle prese in carico già aperte (PO, 10/12: «le funzionalità
  aggiunte valgono anche per il pregresso»); spegnendolo, quelle aperte lo tengono fino alla chiusura (US-1401). Senza
  diario non si registrano incontri; in «I miei beneficiari in carico» la riga dice «Senza diario».
- **«I miei beneficiari in carico»** (PO, 10/12): la pagina dei beneficiari in carico al Tutor, con «N beneficiari in
  carico».
- **«Torna alla Home»** (PO, 10/12): sopra il titolo delle pagine che si aprono dalla Home e dal menu.
- **Ente obbligatorio**: se la scheda non ha l'ente che lo ha in carico, chi prende in carico lo sceglie nella finestra
  e l'ente entra nella scheda; finché la presa in carico è aperta l'ente si cambia ma non si toglie.
- **Le parole**: «Prendi in carico», «Chiudi la presa in carico», «Prese in carico precedenti», «I miei beneficiari in
  carico» (indirizzo `/beneficiari-in-carico`; `/tutoraggi` porta lì), avvisi «In carico a …». La sezione con ente e
  case manager diventa «Ente e case manager». «Tutoraggio con diario» resta il nome della funzionalità del progetto.
- **Home**: «I miei beneficiari in carico» per ogni Tutor con un progetto attivo o una presa in carico aperta.

## Capabilities

### New Capabilities

### Modified Capabilities
- `tutoring`: la presa in carico in tutti i progetti, il diario solo con il tutoraggio, l'ente obbligatorio.
- `beneficiary-registry`: sezione «Ente e case manager»; l'ente non si toglie durante la presa in carico.
- `home-shortcuts`: «I miei beneficiari in carico» per ogni Tutor con un progetto attivo; «Torna alla Home» nelle
  sezioni.
- `ticket-submission`: l'avviso «In carico a …» per il beneficiario di un altro Tutor.
- `reference-data`: il tutoraggio del progetto è il diario delle prese in carico.

## Non-goals

- Le segnalazioni che partono solo dalla presa in carico e il proprietario della scheda che sparisce: US-1414.
- Il censimento con la presa in carico obbligatoria: US-208.
- Rinominare nel codice, nelle API e nel database `tutoring` in «presa in carico» (vedi design).

## Impact

- **Database**: migrazione **V69**, `tutoring.with_diary` (vero per le prese in carico di oggi, tutte con il
  tutoraggio).
- **Backend**: presa in carico nei progetti attivi; `careAgencyId` in `POST /tutorings`; `diary` nella scheda, nello
  storico e in «I miei beneficiari in carico»; diario rifiutato senza tutoraggio; l'ente non si toglie dalla scheda;
  messaggi.
- **Frontend**: testi, ente nella finestra, diario solo con `diary`, indirizzo della pagina.
- **Collaudo**: prove T-61 sul PC del PO prima del merge (EN-11).
