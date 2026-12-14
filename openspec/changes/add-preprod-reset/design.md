## Context

La produzione ha le aziende del database attuale, importate il 24/11 (US-1309) con id fissi nell'intervallo
`LegacyIds.COMPANY` … `LegacyIds.CONTACT - 1` e l'autore `database-attuale`. Dopo l'importazione le hanno toccate:
- la conversione dei simboli dei nomi (V52, autore `database-attuale`);
- l'importazione dal Registro Imprese del 14/12 (US-516, autore `registro-imprese`);
- le prove a mano in pre-produzione.

Ogni modifica a mano di un'azienda è nell'audit (EN-2) con prima e dopo, tranne recapiti e referenti, che hanno solo
`{"redacted": true}` (EN-4). I comuni ci sono come etichetta «Nome (PR)», categoria e zona come nome. Il file Access non
è più sul server.

Il passaggio in produzione (US-1306) ha già fatto una pulizia simile: `pulizia-demo.sql`, in una transazione, con le
regole di sola aggiunta sospese solo lì dentro (audit, storia delle aziende, note, report di chiusura, esclusioni
tolte), lanciata da uno script con backup e conferma e provata da `DemoCleanupIT`. Qui le aziende non si svuotano: si
tengono e si riportano indietro.

I conteggi del 13/12, in sola lettura: a mano 1 azienda creata e 3 modificate (solo la partita IVA), 1 mansione,
1 annuncio, 1 beneficiario, 1 segnalazione.

## Goals / Non-Goals

**Goals:**
- Un solo file SQL che fa tutto in una transazione e serve sia per la prova a vuoto sia per l'azzeramento vero.
- Le aziende del database attuale tornano a dopo l'importazione per tutto quello che l'audit permette, senza file
  esterni.
- Lo stesso SQL sul server, nel collaudo del PC e nel test della CI sullo schema vero.

**Non-Goals:**
- Ricostruire i valori di recapiti e referenti: non sono da nessuna parte, tranne nei backup.
- Un comando nell'applicazione: è un'operazione una tantum, come il passaggio.

## Decisions

### 1. SQL con prova a vuoto, script come quello del passaggio
`azzeramento-preproduzione.sql` gira con `psql -v conferma=0|1`. Fa tutti i passi e i controlli, e scrive in una tabella
temporanea i conteggi di cosa toglie e cosa riporta indietro. Li stampa e alla fine fa `COMMIT` solo con `conferma=1`,
altrimenti `ROLLBACK`. La prova a vuoto è quindi l'azzeramento vero annullato: i numeri che il PO vede prima del «SI»
sono quelli che avrà.

`azzeramento-preproduzione.sh` segue i passi del passaggio:
1. controlli: `sudo`, `.env`, release, backend acceso, schema almeno a V72, azzeramento non ancora fatto;
2. backup su IONOS;
3. ferma backend e sito: durante la prova a vuoto e l'azzeramento nessuno scrive, e i lock non si scontrano con le
   richieste;
4. prova a vuoto e conferma;
5. azzeramento;
6. riavvio e segno di fatto (`/opt/nexus/.azzeramento-preproduzione`, con data e ora);
7. backup dopo l'azzeramento.

Se lo script si ferma tra il passo 3 e il 5, la transazione è annullata e la trappola di uscita riavvia backend e sito:
il database è come prima. *Alternativa scartata:* prova a vuoto con query di sola lettura separate. Sarebbero un
secondo codice da tenere allineato al primo, e i numeri potrebbero non coincidere.

### 2. Cosa è «a mano»
Le aziende del database attuale sono quelle con l'id nell'intervallo dell'importazione. Le altre sono create a mano e
si tolgono, con referenti e note. Sulle aziende del database attuale, una voce dell'audit `COMPANY` è a mano se
l'autore non è `database-attuale` né `registro-imprese`. *Alternativa scartata:* riconoscerle da `created_by`. L'id è
fisso per costruzione (`LegacyIds`) e non lo cambia nessuna modifica.

### 3. Riportare indietro dall'audit
Per ogni azienda del database attuale e per ogni dato, il valore giusto è il «prima» della **prima** voce a mano che
tocca quel dato (in ordine di istante e id). È il valore che il dato aveva dopo l'importazione e le sue conversioni:
- le voci automatiche di dopo, come la trascrizione dal Registro, non toccano mai un dato già cambiato a mano. Il
  Registro guarda solo le aziende ancora con la partita IVA segnaposto;
- una trascrizione dal Registro fatta prima di una modifica a mano è il «prima» di quella modifica, quindi resta.

I dati e la loro colonna:

| Audit | Colonna | Come |
|---|---|---|
| `name`, `vatCode`, `legalAddress`, `operatingAddress`, `activity` | stesso nome | testo |
| `reliability`, `projectInterest` | stesso nome | numero o vuoto |
| `trainingShip`, `active` | stesso nome | vero/falso |
| `legalMunicipality`, `operatingMunicipality` | `*_municipality_id` | dall'etichetta «Nome (PR)» |
| `businessCategory`, `zone` | `business_category_id`, `zone_id` | dal nome |
| `registryOutcome` | `registry_outcome` | `PROPOSED` dopo «Usa questa partita IVA» o «Non è lei» |

Un'etichetta o un nome che non si trova più nei cataloghi ferma la transazione con il numero dell'azienda: meglio
fermarsi che mettere un valore sbagliato. `registryVatCode` non si riporta, perché «Usa questa partita IVA» registra
`null` come prima, ma la proposta resta nell'azienda. Le aziende riportate indietro hanno la versione aumentata di uno,
così un modulo aperto prima riceve il 409, e `updated_by = 'azzeramento'`.

`phone`, `mobile`, `fax`, `email`, `secondaryEmail` e `contacts` hanno solo `redacted`: si contano le aziende che li
hanno e restano come sono. Un referente cambiato a mano ha cancellato e reinserito tutti i referenti con id nuovi,
quindi non si può nemmeno capire quali erano dell'importazione.

### 4. Cosa si toglie
- `TRUNCATE` senza `CASCADE` delle tabelle dei dati di prova: segnalazioni e tutto quello che ne dipende, beneficiari,
  prese in carico e diari, mansioni, annunci, richieste di contatto, avvisi, storia delle aziende
  (`company_audit_event`), legali rappresentanti e ATECO (l'importazione non ne mette). Senza `CASCADE`, una tabella
  nuova che punta a queste e manca dall'elenco ferma tutto invece di svuotarsi di nascosto.
- `DELETE` delle note non dell'importazione, dei referenti e delle note delle aziende create a mano, e poi di quelle
  aziende. Una chiave esterna non prevista ferma la transazione.
- File: quelli che nessun modello dei documenti usa, come nel passaggio.
- Audit: le voci `TICKET`, `BENEFICIARY` (comprende prese in carico e diari), `JOB_SLOT`, `BOARD_POST`,
  `CONTACT_REQUEST`, le voci `COMPANY` delle aziende tolte e quelle a mano delle aziende riportate indietro. Restano
  `APP_USER`, la configurazione e le voci delle importazioni.

Le regole di sola aggiunta si sospendono con `DISABLE TRIGGER USER` sulle cinque tabelle, solo dentro la transazione;
un controllo finale verifica che nessun trigger dello schema sia rimasto spento.

### 5. Contatori
Tutte le sequenze dello schema `nexus`, lette da `pg_sequences`, ripartono con `ALTER SEQUENCE … RESTART`. Il controllo
finale vuole `last_value` vuoto per ognuna, cioè che il prossimo `nextval` dia 1. Oggi sono tre (segnalazioni, annunci,
richieste di contatto); una nuova entra da sola.

### 6. Controlli finali, nella transazione
- Le tabelle svuotate sono vuote.
- Non ci sono aziende fuori dall'intervallo dell'importazione.
- Nessuna azienda del database attuale ha voci dell'audit a mano.
- Nessuna azienda ha l'esito del Registro `APPLIED` senza la voce `REGISTRY_APPLY` dell'importazione del Registro.
- Le sequenze ripartono da 1.
- Nessun trigger è spento.

Se uno non torna, `RAISE EXCEPTION` e tutto si annulla.

### 7. Collaudo sul PC
`collaudo.sh azzera` ferma backend e sito del collaudo e lancia lo stesso SQL nel container di PostgreSQL. Fa prima la
prova a vuoto, chiede «SI», fa l'azzeramento e riavvia. Niente backup e niente segno di fatto: il collaudo si può
azzerare quante volte si vuole e riparte comunque dai dati finti a ogni `avvia`. Nei dati finti due aziende inventate
«del database attuale», numeri 99001 e 99002: in Access il numero più alto è 14858. Hanno le voci che lascerebbe
l'importazione:
- l'audit `IMPORT`;
- un referente, la nota e una chiamata;
- per l'Officina la partita IVA trascritta dal Registro, con la voce `REGISTRY_APPLY`;
- per la Lavanderia la proposta, con la voce `REGISTRY_PROPOSE`.

## Risks / Trade-offs

- [Recapiti e referenti cambiati a mano restano] → la prova a vuoto li conta prima del «SI». Al 13/12 non ce n'erano;
  se il PO li vuole indietro, c'è il backup.
- [Una modifica a mano a un dato che l'audit non registra] → oggi tutti i dati modificabili dalla scheda sono
  nell'audit. Il test sullo schema vero cambia a mano ogni dato della scheda e confronta tutte le colonne delle
  aziende prima e dopo, tranne versione, autore e data della modifica e i recapiti. Una storia che aggiunge un dato
  modificabile lo aggiunge anche alle modifiche a mano del test.
- [Lo script lanciato dopo che sono entrati i dati veri] → il segno di fatto lo blocca.
- [Lock con il backend acceso] → backend e sito fermi da prima della prova a vuoto.
- [La tabella di una storia futura non nell'elenco] → `TRUNCATE` senza `CASCADE` e le chiavi esterne fermano la
  transazione; il test sullo schema vero se ne accorge a ogni PR.

## Migration Plan

1. Merge e deploy di un commit con questa change (nessuna migrazione).
2. Il PO sceglie la data con chi usa la pre-produzione.
3. Sul server, nella home: `curl` dei due file, al commit del deploy, e `sudo bash azzeramento-preproduzione.sh`.
4. Se qualche partita IVA è tornata «da completare», si rilancia l'importazione dal Registro Imprese con la stessa
   cartella (README, US-516).
5. Per tornare indietro: il backup del passo 2 dello script.
