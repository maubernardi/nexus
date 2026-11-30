## Why

Storia **US-118** (Sprint 21), dalla raccolta dello Sprint 20 (PO, 30/11). Con i ruoli sommati (US-117) l'Admin non deve
più essere un «super operatore»: serve all'amministrazione, e chi lavora le segnalazioni ha il ruolo Operatore.

## What Changes

- **L'Admin tiene l'amministrazione**:
  - utenti, progetti, cataloghi, calendario, modelli dei documenti, testi dei messaggi, registro degli accessi;
  - beneficiari da anonimizzare, spostamento delle segnalazioni tra Tutor, sede di competenza della segnalazione.
  - In sola lettura consulta le segnalazioni (vista «Tutte», dettaglio e cronologia) e i beneficiari.
- **Solo l'Operatore lavora**:
  - coda, presa in carico e subentro, abbinamento, mansioni compatibili ed esclusioni;
  - fast-track e approvazione delle nuove tipologie;
  - bacheca, aziende e mansioni, richieste di contatto.
  - Lo controlla il server in ogni API.
- **Menu dell'Admin** senza Aziende, Bacheca e Richieste di contatto; nella Home la sola vista «Tutte», senza azioni.
- **Migrazione**: in produzione c'è un solo Admin, il PO, che si aggiunge il ruolo Operatore da «Accesso e ruoli»
  (US-117), meglio prima del deploy; niente script.
- **Correzione del PO (30/11)**: dopo la registrazione di un beneficiario il pulsante si chiama «Inserisci
  segnalazione», non più «Segnala questo beneficiario».

## Capabilities

### New Capabilities
<!-- nessuna -->

### Modified Capabilities
- `user-management`: l'Admin solo per l'amministrazione.

## Non-goals

- Il ruolo con cui si è agito nell'audit (US-119).
- La nuova Home con i pulsanti per ruolo (US-1315).

## Impact

- **Database**: nessuna migrazione.
- **Backend**:
  - `@PreAuthorize` delle API del Call Center solo per `CALL_CENTER`;
  - transizioni della segnalazione e viste della coda solo per l'Operatore, «Tutte» anche per l'Admin;
  - chi non è più Operatore lascia i ticket in carico.
- **Frontend**: pagine e menu distinguono «lavora la coda» (Operatore) da «vede tutto» (Operatore o Admin); route di
  aziende, bacheca e richieste di contatto senza l'Admin.
- **Collaudo**: prove T-46 sul PC del PO prima del merge (EN-11).
