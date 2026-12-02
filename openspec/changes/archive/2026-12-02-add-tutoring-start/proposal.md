## Why

Storia **US-1403** (Sprint 23), dalla raccolta dello Sprint 20 (PO, 30/11). È il primo passo del tutoraggio: nei
progetti che lo prevedono (US-1401) il Tutor segue il beneficiario nel tempo, e il beneficiario diventa il centro di
NEXUS. Prima di scrivere il diario degli incontri (US-1404) il tutoraggio deve poter iniziare.

## What Changes

- **Avvio del tutoraggio**: il Tutor avvia il tutoraggio di un beneficiario in un suo progetto con il tutoraggio acceso,
  dalla scheda del beneficiario. Serve il codice fiscale (US-207); un beneficiario anonimizzato non si avvia.
- **Beneficiario di altri**: in «I miei beneficiari» il Tutor lo trova **solo con il codice fiscale esatto**, senza
  sfogliare l'elenco di tutti, e da lì avvia il tutoraggio.
- **Un solo tutoraggio aperto** per beneficiario. L'avvio è bloccato con un avviso se il beneficiario:
  - è già in tutoraggio: «In tutoraggio con Mario Rossi» nello stesso progetto, solo il nome del progetto in un altro;
  - ha una segnalazione aperta di un altro Tutor (Q15): il Tutor della segnalazione nello stesso progetto, solo il
    progetto in un altro. Con la propria segnalazione aperta il Tutor avvia il tutoraggio e la segnalazione prosegue
    (PO, 02/12).
- **Ogni avvio è nuovo**: un tutoraggio chiuso (US-1405) non si riapre.
- **Chi modifica la scheda (Q14)**: con un tutoraggio aperto, il suo Tutor; senza, il proprietario di oggi. Con il
  tutoraggio aperto il beneficiario è tra quelli del Tutor e lui lo vede.
- **Scheda del beneficiario**: una sezione «Tutoraggio» con il tutoraggio in corso (progetto, Tutor, data di avvio)
  oppure il pulsante «Avvia il tutoraggio» o il motivo per cui non si avvia.
- **Audit**: l'avvio è un evento del beneficiario (`TUTORING_STARTED`) con progetto e tutoraggio.
- **Conservazione**: l'avvio conta come attività, come una segnalazione nuova, e toglie il segno «Da anonimizzare».

## Capabilities

### New Capabilities
- `tutoring`: avvio del tutoraggio, ricerca per codice fiscale, un solo tutoraggio aperto, avvisi di blocco.

### Modified Capabilities
- `beneficiary-registry`: chi vede e chi modifica la scheda con il tutoraggio; l'avvio come attività per la
  conservazione.

## Non-goals

- Diario degli incontri (US-1404), chiusura (US-1405), storico dei tutoraggi (US-1406), segnalazione collegata
  (US-1407), elenco «I miei tutoraggi» (US-1408), spostamento tra Tutor (US-1409).
- Bloccare una nuova segnalazione per un beneficiario in tutoraggio con un altro Tutor (Q21): arriva con US-1407.

## Impact

- **Database**: migrazione **V64**, tabella `tutoring` (beneficiario, progetto, Tutor, avvio, chiusura) con
  `uq_tutoring_open_beneficiary` (un solo tutoraggio aperto) e `ck_tutoring_dates`.
- **Backend**: `POST /tutorings` (avvio, con codice fiscale e progetto nel corpo, mai nell'URL) e
  `POST /beneficiaries/lookup` (ricerca per codice fiscale esatto), solo per il Tutor; nella scheda il tutoraggio in
  corso, l'eventuale blocco e la possibilità di modificarla secondo Q14.
- **Frontend**: sezione «Tutoraggio» nella scheda del beneficiario; «Trova con il codice fiscale» in «I miei
  beneficiari».
- **Dati finti**: due beneficiari di `tutor2` senza segnalazioni, per provare la ricerca e l'avvio.
- **Collaudo**: prove T-53 sul PC del PO prima del merge (EN-11).
