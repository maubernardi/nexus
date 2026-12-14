## Why

Dal 25/11 portalenexus.it è una pre-produzione: Tutor e Call Center ci hanno provato segnalazioni, beneficiari,
mansioni e annunci, e hanno modificato a mano qualche azienda. Prima che si lavori sul serio, il PO vuole azzerarla
quando decide: via i dati di prova, restano gli utenti (gli account sono già stati dati) e le aziende del database
attuale come dopo l'importazione (US-1313, PO 13/12).

## What Changes

- **Uno script una tantum per il server**, `infra/deploy/azzeramento-preproduzione.sh`, che il PO lancia con `sudo`,
  come quello del passaggio in produzione (US-1306):
  - controlla il server, fa un backup su IONOS e ferma backend e sito;
  - fa l'azzeramento **a vuoto**: la transazione si annulla e lo script stampa solo i conteggi di quello che toglierebbe
    e riporterebbe indietro; poi chiede «SI»;
  - con il «SI» fa l'azzeramento vero in una sola transazione, riavvia, segna che è fatto e fa un altro backup;
  - se qualcosa non va prima del «SI» o durante la transazione, il database resta com'era e il sito riparte;
  - una seconda volta non parte: dopo l'azzeramento i dati sono veri.
- **L'azzeramento**, `infra/deploy/azzeramento-preproduzione.sql`:
  - toglie segnalazioni, beneficiari, prese in carico e diari, tirocini, annunci, mansioni, richieste di contatto,
    avvisi, report di chiusura, esclusioni, i curriculum caricati e la storia delle segnalazioni nelle aziende;
  - toglie le aziende create a mano e, sulle aziende del database attuale, le note, i legali rappresentanti e i codici
    ATECO aggiunti a mano;
  - **riporta le aziende del database attuale a dopo l'importazione**, con l'audit (EN-2): ogni modifica a mano ha il
    valore di prima. Tornano nome, partita IVA, indirizzi e comuni, categoria, attività, zona, affidabilità, interesse
    al progetto, nave scuola e attiva. Le proposte del Registro valutate a mano tornano «da valutare». Le partite IVA
    trascritte dall'importazione del Registro Imprese restano (US-516);
  - **recapiti e referenti cambiati a mano non tornano**: l'audit, per scelta (EN-4), registra solo che sono cambiati.
    L'azzeramento li conta e li lascia come sono (proposta del team, 14/12);
  - toglie dall'audit le voci di quello che si è tolto e delle modifiche a mano annullate; restano quelle degli utenti,
    della configurazione e delle importazioni;
  - **tutti i contatori ripartono da 1**: li trova da solo tra le sequenze dello schema e controlla che il prossimo
    numero sia 1;
  - restano gli utenti con ruoli e progetti (in NEXUS e in Keycloak), le aziende del database attuale con referenti,
    note e chiamate, la configurazione e i cataloghi;
  - stampa solo conteggi, nessun dato personale.
- **Collaudo sul PC**: `infra/collaudo/collaudo.sh azzera` fa lo stesso azzeramento sull'ambiente di collaudo, con la
  prova a vuoto e il «SI». Nei dati finti due aziende «del database attuale», inventate, per provare l'annullamento
  delle modifiche a mano: «Demo Officina Bianchi», con la partita IVA trascritta dal Registro, e «Demo Lavanderia
  Verdi», con una proposta da valutare. Con questa, le aziende da valutare dei dati finti diventano tre.
- README: la sezione «Azzeramento della pre-produzione» con i passi.

## Capabilities

### New Capabilities

<!-- nessuna -->

### Modified Capabilities

- `deployment`:
  - il requisito nuovo «Azzeramento della pre-produzione»: script, prova a vuoto, transazione, cosa resta e cosa si
    toglie, aziende riportate a dopo l'importazione, contatori, una volta sola;
  - nell'ambiente di collaudo il comando che fa lo stesso azzeramento.
- `dev-seed-data`:
  - il requisito nuovo con le due aziende inventate «del database attuale», con referente, nota e chiamata, per il
    collaudo dell'azzeramento;
  - tra le aziende da valutare dei dati finti anche «Demo Lavanderia Verdi».

## Non-goals

- Riportare indietro recapiti e referenti cambiati a mano: l'audit non ne ha i valori (EN-4).
- Togliere utenti, in NEXUS o in Keycloak: restano tutti (PO, 13/12), al posto della decisione del 09/12.
- Rifare l'importazione dal database attuale: il file Access non serve più sul server.
- Rilanciare l'importazione dal Registro Imprese: se qualche partita IVA torna «da completare», il README dice come
  rilanciarla, che è già ripetibile (US-516).
- Scegliere la data: la decide il PO, d'accordo con chi usa già la pre-produzione.

## Impact

- Nuovi file: `infra/deploy/azzeramento-preproduzione.sh` e `.sql`. Nella CI: il test `PreprodResetIT` sullo schema
  vero, la prova dello script su un server finto e l'azzeramento sull'ambiente di collaudo.
- `infra/collaudo/collaudo.sh`: il comando `azzera`.
- Dati finti: un file nuovo del seed con le due aziende «del database attuale».
- Nessuna migrazione, nessuna API, nessuna schermata nuova: niente da cambiare per accessibilità e PWA.
- Produzione: lo lancia il PO alla data che sceglie; prima c'è il backup, dopo un altro backup.
