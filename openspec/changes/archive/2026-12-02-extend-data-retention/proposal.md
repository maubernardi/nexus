## Why

Storia **US-1314** (Sprint 22), dalla raccolta dello Sprint 20 (PO, 30/11). Con il tutoraggio il beneficiario è seguito
nel tempo e la sua storia deve restare disponibile più a lungo. Il motivo dei 10 anni (PO, 01/12) è **cautelativo**:
«occorre poter risalire all'indietro ai dati per un po' di tempo»; per ora 10 anni, poi si valuta se ridurli.

## What Changes

- **Periodo di conservazione da 2 a 10 anni**, per tutti i beneficiari (parametro `RETENTION_PERIOD`, ora `P10Y`).
- **Da quando si conta**: dall'ultima attività delle segnalazioni del beneficiario, schede dei tirocini comprese; senza
  segnalazioni, dalla registrazione. Gli incontri del diario (US-1404) si aggiungeranno al conteggio con quella storia.
- **La sola modifica della scheda del beneficiario non conta più**: non fa ripartire il conteggio e non toglie il segno
  «Da anonimizzare».
- **Periodo allungato**: il controllo della notte toglie il segno anche a chi era stato segnato con il periodo più breve
  e non è fermo da tutto il periodo nuovo, con l'audit come per una nuova attività.
- Resta tutto il resto di US-1303: controllo notturno, decisione tra anonimizzare e tenere per sempre, cosa si cancella.
- **Documentazione della privacy**: nuova pagina `docs/security/conservazione-dati.md` con la regola e il motivo dei
  10 anni, per il registro dei trattamenti.
- **Collaudo**: sul PC il controllo gira ogni 2 minuti, per provarlo senza aspettare la notte.

## Capabilities

### New Capabilities
<!-- nessuna -->

### Modified Capabilities
- `beneficiary-registry`: conservazione per 10 anni dall'ultima attività delle segnalazioni.

## Non-goals

- Il conteggio dagli incontri del diario: gli incontri non esistono ancora (US-1404).
- Periodi diversi per progetto o per tipo di dato.

## Impact

- **Database**: nessuna migrazione.
- **Backend**: `BeneficiaryRepository` (ultima attività, segni da togliere), `BeneficiaryRetentionServiceImpl`,
  `BeneficiaryServiceImpl` (la modifica non toglie il segno), periodo predefinito `P10Y`.
- **Frontend**: testi della conservazione con i 10 anni.
- **Dati finti**: «Demo Nove», registrato 11 anni fa e senza segnalazioni, con la scheda modificata da poco.
- **Collaudo**: prove T-50 sul PC del PO prima del merge (EN-11); `RETENTION_CRON` ogni 2 minuti nel collaudo.
