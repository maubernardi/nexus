## Why

Storia **US-207** (Sprint 22), dalla raccolta dello Sprint 20 (PO, 30/11). Con il tutoraggio lo stesso beneficiario passa
tra Tutor e progetti diversi e va riconosciuto con certezza, senza doppioni. Oggi nella scheda del beneficiario il codice
fiscale non c'è (era stato lasciato fuori per minimizzazione): lo chiede solo la scheda del tirocinio.

## What Changes

- **Codice fiscale obbligatorio** nella scheda del beneficiario, in registrazione e in modifica:
  - struttura ufficiale e carattere di controllo, anche con le omocodie;
  - salvato in maiuscolo, come il codice del tirocinio;
  - per ora solo il codice di 16 caratteri.
- **Unico** tra i beneficiari: un secondo inserimento dello stesso codice è rifiutato con un avviso che non dice chi segue
  il beneficiario.
- **I beneficiari di oggi** non hanno il codice: risultano «da completare» nell'elenco e nella scheda, e lo si inserisce
  alla prima modifica.
- **La scheda del tirocinio** propone il codice del beneficiario quando il suo campo è ancora vuoto.
- **Privacy**: nell'audit solo «cambiato», mai il valore; l'anonimizzazione lo cancella.

## Capabilities

### New Capabilities
<!-- nessuna -->

### Modified Capabilities
- `beneficiary-registry`: codice fiscale del beneficiario.

## Non-goals

- La ricerca di un beneficiario per codice fiscale e il blocco dell'avvio del tutoraggio senza codice: arrivano con il
  tutoraggio (US-1403).
- Il codice fiscale provvisorio di 11 cifre.

## Impact

- **Database**: migrazione **V60**, `beneficiary.fiscal_code` con `ck_beneficiary_fiscal_code` (forma) e
  `uq_beneficiary_fiscal_code` (unicità).
- **Backend**: `fiscalCode` nel modulo e nella scheda, `fiscalCodeMissing` nell'elenco; scheda del tirocinio con il codice
  proposto; anonimizzazione.
- **Frontend**: campo nel modulo, «da completare» nell'elenco e nella scheda; testi in `it.ts`.
- **Dati finti**: codici validi per una parte dei beneficiari del seed, gli altri «da completare».
- **Collaudo**: prove T-47 sul PC del PO prima del merge (EN-11).
