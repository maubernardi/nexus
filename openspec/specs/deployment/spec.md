# deployment Specification

## Purpose
Definisce come NEXUS viene pubblicata online: comunicazioni cifrate, superficie esposta minima, segreti fuori dal
codice, deploy riproducibile e controllato, e le regole dell'ambiente demo.
## Requirements
### Requirement: Solo HTTPS
L'applicazione e l'identity provider SHALL essere raggiungibili solo tramite HTTPS con certificato valido; le richieste
HTTP MUST essere reindirizzate a HTTPS. Le risposte SHALL includere HSTS, una Content Security Policy restrittiva e il
divieto di essere incorporate in frame di altri siti.

#### Scenario: Accesso in HTTP
- **WHEN** un browser apre `http://portalenexus.it`
- **THEN** viene reindirizzato permanentemente a `https://portalenexus.it`

#### Scenario: Dominio www
- **WHEN** un browser apre `https://www.portalenexus.it`
- **THEN** viene reindirizzato a `https://portalenexus.it`

#### Scenario: Header di sicurezza
- **WHEN** si scarica la pagina principale
- **THEN** la risposta contiene `Strict-Transport-Security`, `Content-Security-Policy` e `X-Content-Type-Options: nosniff`

### Requirement: Superficie esposta minima
Dal server SHALL essere raggiungibili da Internet solo SSH e le porte web 80/443. Database, backend e identity provider
MUST NOT essere raggiungibili direttamente. Le API SHALL essere servite sotto `/api` dello stesso dominio dell'app e gli
endpoint tecnici del backend (actuator, documentazione OpenAPI) MUST NOT essere esposti. La console di amministrazione
dell'identity provider e l'accesso dei suoi amministratori (realm `master`) MUST NOT essere esposti su Internet: si
usano solo con un tunnel SSH.

#### Scenario: Database non raggiungibile
- **WHEN** da Internet si tenta una connessione alla porta di PostgreSQL del server
- **THEN** la connessione non riesce

#### Scenario: Console di amministrazione
- **WHEN** da Internet si apre `https://auth.portalenexus.it/admin/`
- **THEN** l'accesso è negato

#### Scenario: Accesso degli amministratori dell'identity provider
- **WHEN** da Internet si chiede un token o la pagina di accesso del realm `master` (`https://auth.portalenexus.it/realms/master/...`)
- **THEN** l'accesso è negato, mentre l'accesso degli utenti di NEXUS (realm `nexus`) resta raggiungibile

#### Scenario: Console dal tunnel SSH
- **WHEN** il PO apre la console con il tunnel SSH (`http://localhost:8081/admin`) e accede come amministratore
- **THEN** l'accesso riesce, perché il tunnel raggiunge l'identity provider senza passare dal reverse proxy

#### Scenario: Endpoint tecnici
- **WHEN** da Internet si apre `https://portalenexus.it/actuator/health` o `https://portalenexus.it/v3/api-docs`
- **THEN** la risorsa non è disponibile

### Requirement: Segreti fuori dal codice
Password del database e credenziali di amministrazione SHALL essere generate sul server e conservate solo lì, leggibili
solo dall'utente di deploy; MUST NOT comparire nel repository, nelle immagini o nei log della pipeline. La preparazione
di un server nuovo MUST NOT creare utenti di prova né le loro password.

#### Scenario: Immagine pubblicata
- **WHEN** si ispeziona un'immagine pubblicata su GitHub Container Registry
- **THEN** non contiene password né chiavi

#### Scenario: Server nuovo
- **WHEN** `bootstrap.sh` prepara un server nuovo
- **THEN** il `.env` non ha password di utenti di prova e ha le righe vuote dei dati del primo ADMIN, da compilare
  prima del primo deploy

### Requirement: Deploy su comando e riproducibile
Il deploy SHALL partire solo su azione esplicita del committente, SHALL installare esattamente le immagini costruite
da un commit identificato del repository e SHALL concludersi con una verifica che l'app e l'identity provider
rispondano. La credenziale usata dalla pipeline per accedere al server MUST permettere solo l'esecuzione del deploy.

#### Scenario: Deploy di un commit
- **WHEN** il committente avvia il deploy su un commit di `main`
- **THEN** il server esegue le immagini taggate con quel commit e la pipeline termina con successo solo se l'app risponde

#### Scenario: Uso improprio della chiave di deploy
- **WHEN** qualcuno usa la chiave di deploy per aprire una shell o eseguire un comando arbitrario sul server
- **THEN** il server rifiuta ed esegue solo lo script di deploy

### Requirement: Privilegi del database
L'applicazione SHALL accedere al database con un utente privo di permessi sullo schema (niente DDL); le migrazioni
SHALL essere eseguite da un utente distinto, proprietario dello schema.

#### Scenario: Tentativo di rimuovere il trigger dell'audit trail
- **WHEN** l'utente applicativo tenta di eliminare il trigger di immutabilità dell'audit trail
- **THEN** il database rifiuta l'operazione

### Requirement: Controllo delle migrazioni nelle PR
La CI SHALL rifiutare una PR che aggiunge una migrazione Flyway con numero non superiore all'ultima del branch di
destinazione o duplicato, oppure che modifica, rinomina o cancella una migrazione già presente sul branch di
destinazione, indicando nel messaggio il problema e, per la numerazione, il numero da usare.

#### Scenario: PR rimasta indietro
- **WHEN** una PR aggiunge `V4__…` e sul branch di destinazione esistono già V4 e V5
- **THEN** il controllo fallisce e suggerisce di rinominarla in `V6__…`

#### Scenario: Migrazione già unita modificata
- **WHEN** una PR modifica una migrazione presente sul branch di destinazione
- **THEN** il controllo fallisce e invita a creare una nuova migrazione

#### Scenario: PR senza migrazioni
- **WHEN** una PR non tocca le migrazioni
- **THEN** il controllo passa

### Requirement: Controllo della disponibilità
Un controllo esterno SHALL verificare ogni 10 minuti, dalle 8 alle 20 ora italiana, che la PWA, Keycloak e il backend
del sito rispondano e che i certificati non scadano entro 14 giorni. Un controllo fallito dopo 3 tentativi SHALL
avvisare il PO per email. Il controllo MUST NOT usare segreti.

#### Scenario: Sito online
- **WHEN** il controllo gira alle 10:00 e sito, Keycloak e API rispondono come previsto
- **THEN** il controllo riesce e nessuno viene avvisato

#### Scenario: Backend giù
- **WHEN** l'API risponde `502` per tre tentativi di fila
- **THEN** il controllo fallisce e il PO riceve un'email da GitHub

#### Scenario: Fuori orario
- **WHEN** il controllo pianificato parte alle 21:30 ora italiana
- **THEN** non controlla nulla e non avvisa

### Requirement: Revisione di sicurezza
Prima del passaggio in produzione SHALL esserci una revisione di sicurezza secondo OWASP ASVS livello 1, con l'esito di
ogni requisito applicabile, le lacune e le azioni proposte; SHALL essere aggiornata quando cambiano parti esaminate
(caricamento di file, produzione).

#### Scenario: Esito documentato
- **WHEN** il PO apre `docs/security/asvs-l1.md`
- **THEN** trova per ogni capitolo i requisiti con esito ed evidenza, e le lacune con chi e quando le chiude

### Requirement: Dipendenze aggiornate
Le dipendenze del frontend, del backend, delle immagini e della CI SHALL essere all'ultima versione stabile; Java e Node
MUST essere all'ultima LTS. Gli aggiornamenti SHALL arrivare con le PR di Dependabot, una a settimana per ecosistema per
le versioni minori e una per ogni versione principale, e passare dalla CI prima del merge del PO. Le vulnerabilità
segnalate SHALL essere chiuse aggiornando; un avviso senza correzione esistente MAY essere archiviato con il motivo e
l'ok del PO. Le immagini usate dai test, dal backup, dal ripristino di prova e dallo script di aggiornamento MUST essere
le stesse della produzione. Il volume dei dati di PostgreSQL MUST avere nel nome la versione principale dell'immagine.

#### Scenario: Aggiornamento settimanale
- **WHEN** esce una versione minore di una dipendenza del frontend
- **THEN** il lunedì successivo Dependabot apre una PR con tutte le minori del frontend, che il PO unisce dopo la CI verde

#### Scenario: Versione principale
- **WHEN** esce una nuova versione principale di una dipendenza
- **THEN** Dependabot apre una PR solo per quella; per Java e per i tipi di Node non la apre, perché seguono la LTS

#### Scenario: Immagini dei test diverse dalla produzione
- **WHEN** l'immagine di PostgreSQL o di Keycloak della produzione cambia e quella dei test no
- **THEN** la CI fallisce indicando il file da aggiornare

#### Scenario: Nuova versione principale di PostgreSQL senza volume nuovo
- **WHEN** una PR porta PostgreSQL a una nuova versione principale e lascia il volume con il nome della precedente
- **THEN** la CI fallisce e rimanda alla procedura di aggiornamento del README

### Requirement: Backup notturno cifrato fuori dal server
Ogni notte alle 3:30, ora italiana, il server SHALL salvare i database di NEXUS e di Keycloak in un unico archivio.
L'archivio SHALL essere cifrato sul server con la chiave pubblica del PO e caricato su IONOS Object Storage, con i dati
in Germania. La chiave che decifra MUST NOT stare sul server, nel repository o nelle immagini. Le chiavi di IONOS
SHALL stare solo nel `.env` del server. Dopo il caricamento il servizio SHALL controllare che l'archivio sia arrivato
intero, e SHALL registrare l'esito: data, dimensione e nome dell'ultimo backup riuscito, oppure il passo fallito.
L'esito e i log MUST NOT contenere dati personali.

#### Scenario: Backup della notte
- **WHEN** alle 3:30 il database risponde e IONOS è raggiungibile
- **THEN** su IONOS c'è un nuovo archivio cifrato con i due database, e l'esito riporta il backup come riuscito

#### Scenario: Archivio senza la chiave del PO
- **WHEN** qualcuno scarica un archivio da IONOS senza la chiave privata del PO
- **THEN** non può leggerne il contenuto

#### Scenario: Backup non configurato
- **WHEN** nel `.env` mancano le chiavi di IONOS o la chiave pubblica
- **THEN** il servizio non si ferma e non blocca il deploy; l'esito dice «non configurato» e indica la variabile
  mancante

#### Scenario: Caricamento fallito
- **WHEN** IONOS rifiuta il caricamento
- **THEN** l'esito indica il passo fallito, l'ultimo backup riuscito resta quello di prima e sul server non rimane
  nessuna copia dei dati

### Requirement: Conservazione e protezione dei backup
I backup SHALL restare su IONOS per 30 giorni, poi SHALL cancellarsi da soli con una regola del contenitore impostata
dal servizio. Il contenitore SHALL avere il blocco degli oggetti in modalità *governance* per 30 giorni: per 30 giorni
una richiesta normale MUST NOT poter cancellare o sovrascrivere un backup, nemmeno con le chiavi del server. Solo chi
ha il permesso di scavalcare il blocco e lo chiede esplicitamente MAY farlo: il PO, dalla console di IONOS.

#### Scenario: Backup più vecchio di 30 giorni
- **WHEN** un backup ha più di 30 giorni
- **THEN** IONOS lo cancella da solo, senza interventi

#### Scenario: Tentativo di cancellare un backup recente
- **WHEN** con le chiavi del server si tenta di cancellare definitivamente un backup di 10 giorni prima
- **THEN** IONOS rifiuta e il backup resta

#### Scenario: Cancellazione voluta dal PO
- **WHEN** il PO, dalla console di IONOS, sceglie di scavalcare il blocco per cancellare un backup
- **THEN** IONOS lo permette

#### Scenario: Blocco assente
- **WHEN** il contenitore è stato creato senza il blocco degli oggetti
- **THEN** il backup riesce, ma l'esito lo segnala come non protetto

### Requirement: Controllo del mattino dei backup
Ogni mattina alle 9, ora italiana, anche con l'ora legale, un workflow SHALL leggere l'esito dal server con la
chiave di deploy. Se manca un backup riuscito nelle ultime 26 ore, il controllo SHALL fallire e GitHub SHALL avvisare
il PO per email. Dalle Actions il PO SHALL poter leggere lo stato dei backup e i log del servizio, e avviare un backup
subito.

#### Scenario: Backup della notte riuscito
- **WHEN** il controllo gira alle 9 e l'ultimo backup riuscito è delle 3:30
- **THEN** il controllo riesce e nessuno viene avvisato

#### Scenario: Backup mancante
- **WHEN** l'ultimo backup riuscito ha più di 26 ore, o non ce n'è nessuno
- **THEN** il controllo fallisce e il PO riceve un'email da GitHub

#### Scenario: Ora legale
- **WHEN** in estate il cron di GitHub parte alle 7:00 UTC e in inverno alle 8:00 UTC
- **THEN** il controllo gira una sola volta al giorno, alle 9 ora italiana

#### Scenario: Backup su richiesta
- **WHEN** il PO avvia dalle Actions un backup subito
- **THEN** il backup parte, l'esito compare nel log del workflow, e un backup notturno già in corso non viene
  duplicato

### Requirement: Ripristino provato
Il ripristino SHALL essere documentato nel README e provato: scaricare l'archivio, decifrarlo con la chiave del PO,
controllare le impronte, ripristinare i due database e ritrovare i dati. Uno script SHALL fare la prova sul PC del PO
in un PostgreSQL temporaneo. La CI SHALL provare a ogni PR il percorso completo, dal backup al ripristino, su un
servizio S3 di prova con una chiave generata al momento.

#### Scenario: Ripristino di prova
- **WHEN** il PO lancia lo script con un archivio scaricato e la sua chiave privata
- **THEN** i due database sono ripristinati in un PostgreSQL temporaneo e lo script mostra il numero di righe delle
  tabelle principali e l'ultima migrazione

#### Scenario: Archivio alterato
- **WHEN** l'archivio è stato modificato dopo il backup, o la chiave non è quella giusta
- **THEN** lo script si ferma con un errore chiaro e non ripristina nulla

#### Scenario: Prova nella CI
- **WHEN** una PR cambia il servizio di backup
- **THEN** la CI fa un backup di un database di prova, lo carica, lo ripristina e confronta le righe, e fallisce se
  non coincidono

### Requirement: Aggiornamento della versione principale di PostgreSQL
Il passaggio a una nuova versione principale di PostgreSQL SHALL spostare i dati con un backup e un ripristino, senza
perdite. I dati della nuova versione MUST stare in un volume nuovo, con la versione principale nel nome. Il volume della
versione precedente MUST restare intatto finché il PO non lo toglie. Uno script, lanciato dal PO con sudo prima del
deploy, SHALL:
1. fare un backup su IONOS;
2. copiare i due database;
3. ripristinarli nella nuova versione, sul volume nuovo;
4. confrontare righe per tabella, trigger, ultima migrazione e utenti di Keycloak.

Dopo il deploy, lo stesso script SHALL rifare il confronto e un backup. Nel terminale MUST comparire solo numeri e
codici, nessun dato personale.

#### Scenario: Aggiornamento riuscito
- **WHEN** il PO lancia lo script sulla versione precedente, conferma, e poi si fa il deploy della nuova
- **THEN** la nuova versione parte sul volume già ripristinato, con le stesse righe, gli stessi trigger e la stessa
  ultima migrazione, e backend e Keycloak non partono mai su un database vuoto

#### Scenario: Ripristino con numeri diversi
- **WHEN** dopo il ripristino le righe, i trigger o gli utenti di Keycloak non coincidono con l'origine
- **THEN** lo script si ferma, toglie il volume nuovo e spiega come riavviare il sito sulla versione precedente, che non
  è cambiata

#### Scenario: Ritorno indietro
- **WHEN** dopo l'aggiornamento si fa il deploy del commit precedente
- **THEN** la versione precedente riparte dal suo volume con i dati di prima dell'aggiornamento

#### Scenario: Deploy durante lo script
- **WHEN** parte un deploy mentre lo script copia o ripristina i dati
- **THEN** il deploy si ferma con «un altro deploy è in corso» e non avvia niente

#### Scenario: Pulizia
- **WHEN** il PO lancia la pulizia con la nuova versione in esecuzione sul volume nuovo
- **THEN** dopo la sua conferma il volume della versione precedente è cancellato; se la nuova versione non è quella in
  esecuzione, la pulizia si rifiuta

### Requirement: Ambiente di collaudo sul PC
Il sistema SHALL offrire un ambiente di collaudo che si avvia sul PC del PO con un comando, per una PR, un branch o un
commit, prima del merge. L'ambiente MUST usare lo stack della produzione di quel commit: servizi, immagini costruite dai
suoi sorgenti, realm con le stesse regole e lo stesso proxy. MUST avere dati e utenti finti e MUST NOT usare i dati
veri. Le email MUST restare in una casella finta, leggibile nel browser, e MUST NOT uscire dal PC. Le porte MUST essere
aperte solo su `127.0.0.1` e MUST NOT includere quella del tunnel verso la console della produzione (8081). Ogni avvio
MUST ripartire dai dati finti; l'ambiente si può fermare e riprendere con i suoi dati, e cancellare senza lasciare
container, volumi né immagini. Un comando SHALL fare sull'ambiente lo stesso azzeramento della pre-produzione, con la
prova a vuoto e la conferma. La CI MUST provarlo a ogni PR.

#### Scenario: Collaudo di una PR
- **WHEN** il comando di avvio riceve il numero di una PR
- **THEN** l'ambiente parte con il codice della PR, i dati finti e gli utenti finti
- **AND** NEXUS risponde su `http://localhost:8090`; le API senza accesso rispondono `401`

#### Scenario: Accesso come in produzione
- **WHEN** un utente finto accede dalla pagina di Keycloak dell'ambiente
- **THEN** entra in NEXUS con il suo ruolo, con la pagina, la policy delle password e le durate di sessione della
  produzione

#### Scenario: Email nella casella finta
- **WHEN** NEXUS o Keycloak mandano un'email, per esempio un codice o il recupero della password
- **THEN** l'email compare nella casella del collaudo, su `http://localhost:8025`
- **AND** non esce dal PC

#### Scenario: Accesso degli amministratori bloccato
- **WHEN** si apre `/admin` o `/realms/master` dall'indirizzo di Keycloak dell'ambiente
- **THEN** la risposta è `403`, come in produzione

#### Scenario: Porta del tunnel libera
- **WHEN** l'ambiente è avviato
- **THEN** la porta 8081 del PC resta libera per il tunnel verso la produzione

#### Scenario: Nuovo avvio
- **WHEN** si avvia il collaudo di un'altra PR
- **THEN** i dati del collaudo precedente sono cancellati e l'ambiente riparte dai dati finti

#### Scenario: Cancellazione
- **WHEN** si cancella l'ambiente
- **THEN** non restano container, volumi, immagini né sorgenti del collaudo

#### Scenario: Azzeramento sul collaudo
- **WHEN** il PO lancia l'azzeramento sull'ambiente di collaudo e conferma
- **THEN** l'ambiente ha gli stessi risultati dell'azzeramento della pre-produzione: restano gli utenti finti e le
  aziende dimostrative del database attuale, come dopo l'importazione

### Requirement: Passaggio dalla demo alla produzione
Il passaggio SHALL avvenire sullo stesso server con uno script lanciato dal PO, che chiede conferma prima di toccare i
dati e parte da un backup della demo su IONOS. La produzione SHALL tenere configurazione e cataloghi della demo e le
impostazioni di Keycloak. SHALL togliere segnalazioni, beneficiari, utenti (in NEXUS e in Keycloak, tranne l'account
tecnico del backend) e aziende della demo, con la loro storia. Le aziende SHALL arrivare dal database attuale.
La pulizia del database SHALL avvenire in una sola transazione. Le regole di sola aggiunta MAY essere sospese solo
dentro quella transazione e MUST tornare attive alla fine. Dopo il passaggio il backend MUST NOT caricare dati
dimostrativi, e Keycloak MUST NOT poter ricreare gli utenti di prova. Lo script e la pulizia MUST NOT stampare dati
personali.

#### Scenario: Pulizia riuscita
- **WHEN** la pulizia gira sul database della demo
- **THEN** segnalazioni, beneficiari, utenti, aziende e le loro voci dell'audit non ci sono più. Configurazione e
  cataloghi hanno le stesse righe di prima, e le regole di sola aggiunta rifiutano di nuovo le cancellazioni

#### Scenario: Pulizia interrotta
- **WHEN** un passo o un controllo della pulizia fallisce
- **THEN** la transazione si annulla, il database resta quello della demo e lo script dice come riavviarla

#### Scenario: Voci dimostrative rimaste
- **WHEN** la pulizia finisce
- **THEN** elenca, solo con il codice, progetti e tipologie di mansione mai modificati dopo i dati dimostrativi e gli
  enti con i dati inventati, da controllare dai Cataloghi

#### Scenario: Backend senza dati dimostrativi
- **WHEN** dopo la pulizia il backend parte senza il profilo `seed`
- **THEN** Flyway valida le migrazioni e l'applicazione parte

#### Scenario: Keycloak ripartito vuoto
- **WHEN** il database di Keycloak della produzione riparte vuoto e Keycloak importa il realm
- **THEN** il realm non ha utenti, tranne l'account tecnico del backend

#### Scenario: Tornare alla demo
- **WHEN** il passaggio non riesce dopo la pulizia
- **THEN** il PO ripristina il backup fatto all'inizio dello script, seguendo il README, e la demo torna com'era

### Requirement: Ambiente di produzione
Dopo il passaggio il server SHALL partire senza dati dimostrativi: il profilo predefinito del backend MUST NOT
comprendere `seed`, che resta solo per lo sviluppo in locale. Il realm scaricato dal deploy MUST NOT contenere utenti di
prova: il primo ADMIN lo crea il backend con i dati del `.env`. Le password di sviluppo MUST NOT funzionare online.

#### Scenario: Profilo predefinito
- **WHEN** si fa il deploy senza `NEXUS_BACKEND_PROFILES` nel `.env`
- **THEN** il backend parte con i profili `keycloak` e `postgresql`, senza dati dimostrativi

#### Scenario: Password di sviluppo
- **WHEN** si tenta l'accesso a `https://auth.portalenexus.it` come `tutor1` con la password di sviluppo
- **THEN** l'accesso è rifiutato

### Requirement: Azzeramento della pre-produzione
L'azzeramento SHALL avvenire sul server con uno script una tantum lanciato dal PO, che parte da un backup su IONOS e
ferma backend e sito. Prima di cambiare i dati MUST fare l'azzeramento a vuoto, in una transazione annullata, e
mostrare i conteggi di quello che toglierebbe e riporterebbe indietro; MUST chiedere conferma. L'azzeramento SHALL
avvenire in una sola transazione. Le regole di sola aggiunta MAY essere sospese solo dentro quella transazione e MUST
tornare attive alla fine.

L'azzeramento SHALL togliere i dati inseriti per prova: segnalazioni, beneficiari, prese in carico, tirocini, annunci,
mansioni, richieste di contatto, avvisi, report di chiusura, esclusioni, curriculum, la storia delle segnalazioni nelle
aziende e le aziende create a mano. Delle aziende del database attuale SHALL togliere note, legali rappresentanti e
codici ATECO aggiunti a mano. SHALL riportare i loro dati al valore che avevano prima della prima modifica a mano,
come lo registra l'audit; una proposta del Registro Imprese valutata a mano SHALL tornare da valutare. Le partite IVA
trascritte dall'importazione del Registro Imprese MUST restare. Recapiti e referenti cambiati a mano, di cui l'audit
non tiene i valori, MUST restare come sono e MUST essere contati.

SHALL restare gli utenti con ruoli e progetti, in NEXUS e in Keycloak, le aziende del database attuale con referenti,
note e chiamate dell'importazione, la configurazione e i cataloghi. Dell'audit SHALL restare solo le voci degli utenti,
della configurazione e delle importazioni. Tutti i contatori dello schema SHALL ripartire da 1. Lo script e
l'azzeramento MUST NOT stampare dati personali, e lo script MUST NOT partire una seconda volta.

#### Scenario: Prova a vuoto
- **WHEN** lo script arriva alla conferma
- **THEN** mostra i conteggi di quello che l'azzeramento toglierebbe e riporterebbe indietro, compresi i recapiti e i
  referenti che non tornano
- **AND** il database non è cambiato

#### Scenario: Conferma negata
- **WHEN** il PO non scrive «SI»
- **THEN** il database resta com'era e backend e sito ripartono

#### Scenario: Azzeramento riuscito
- **WHEN** l'azzeramento gira dopo la conferma
- **THEN** segnalazioni, beneficiari, prese in carico, tirocini, annunci, mansioni, richieste di contatto, avvisi e le
  aziende create a mano non ci sono più
- **AND** utenti, configurazione e cataloghi hanno le stesse righe di prima
- **AND** le regole di sola aggiunta rifiutano di nuovo le cancellazioni

#### Scenario: Aziende del database attuale come dopo l'importazione
- **WHEN** un'azienda del database attuale ha avuto modifiche a mano a nome, partita IVA, indirizzo, comune, zona,
  nave scuola o attivazione, e una nota aggiunta a mano
- **THEN** dopo l'azzeramento ha i valori di prima della prima modifica e solo le note dell'importazione
- **AND** nell'audit restano solo le voci delle importazioni

#### Scenario: Proposta del Registro valutata a mano
- **WHEN** il Call Center ha usato o scartato la proposta del Registro Imprese di un'azienda del database attuale
- **THEN** dopo l'azzeramento la proposta è di nuovo da valutare e l'azienda ha di nuovo la partita IVA di prima

#### Scenario: Partita IVA trascritta dal Registro
- **WHEN** un'azienda ha la partita IVA trascritta dall'importazione del Registro Imprese
- **THEN** dopo l'azzeramento la partita IVA è la stessa

#### Scenario: Recapiti cambiati a mano
- **WHEN** un'azienda del database attuale ha i recapiti o i referenti cambiati a mano
- **THEN** l'azzeramento li lascia come sono e li conta nel resoconto

#### Scenario: Contatori da 1
- **WHEN** l'azzeramento finisce
- **THEN** ogni contatore dello schema darà 1 come prossimo numero, per esempio alla prossima segnalazione

#### Scenario: Azzeramento interrotto
- **WHEN** un passo o un controllo dell'azzeramento fallisce
- **THEN** la transazione si annulla, il database resta com'era e backend e sito ripartono

#### Scenario: Seconda volta
- **WHEN** il PO lancia lo script dopo un azzeramento riuscito
- **THEN** lo script si ferma prima di toccare qualcosa e dice quando è stato fatto

### Requirement: Ruoli di Keycloak
I realm di Keycloak di sviluppo e di produzione (da cui nasce quello del collaudo) MUST avere tutti e soli i ruoli di
NEXUS, ciascuno con la sua descrizione, e gli utenti finti MUST usare solo quei ruoli: la CI SHALL verificarlo. Sul
server il realm non si reimporta: lo script una tantum `infra/deploy/keycloak-realm-roles.sh`, lanciato dal PO con
`sudo`, SHALL aggiungere al realm `nexus` i ruoli di NEXUS che mancano, senza toccare quelli che ci sono, gli utenti e i
loro ruoli. Lo script SHALL potersi rilanciare, potersi lanciare prima o dopo il deploy, e stampare solo nomi di ruoli e
conteggi. La CI SHALL provarlo su un server finto con il realm di produzione senza il ruolo Supervisore.

#### Scenario: Realm con un ruolo in meno
- **WHEN** il realm di sviluppo o di produzione non ha il ruolo `SUPERVISOR`, o un utente finto ha un ruolo che NEXUS
  non conosce
- **THEN** la CI fallisce

#### Scenario: Primo lancio sul server
- **WHEN** il PO lancia lo script sul server, dove il realm non ha ancora il ruolo Supervisore
- **THEN** lo script aggiunge `SUPERVISOR` con la descrizione «Supervisore», lascia com'erano gli altri ruoli e gli
  utenti, e da lì l'ADMIN può dare il ruolo da NEXUS

#### Scenario: Secondo lancio
- **WHEN** il PO lancia di nuovo lo script
- **THEN** lo script non cambia nulla e dice che i ruoli ci sono già

### Requirement: Indirizzo pubblico di stato
Il backend SHALL avere un indirizzo pubblico, `/api/v1/status`, raggiungibile senza accesso. Se il backend e il suo
database rispondono SHALL rispondere `200` con il solo testo «attivo»; altrimenti SHALL rispondere `503` con il solo
testo «non attivo». La risposta MUST NOT contenere dati, nomi, versioni o dettagli sui componenti, e MUST NOT essere
messa in cache. L'invio delle email non conta: un SMTP irraggiungibile non rende il backend «non attivo».

#### Scenario: Backend attivo
- **WHEN** da Internet, senza accesso, si apre `https://portalenexus.it/api/v1/status` e il database risponde
- **THEN** la risposta è `200` con il testo «attivo»

#### Scenario: Database giù
- **WHEN** il backend risponde ma il database no
- **THEN** la risposta è `503` con il testo «non attivo»

#### Scenario: Nessun dettaglio
- **WHEN** si legge la risposta, anche con l'utente di un ruolo qualsiasi
- **THEN** c'è solo la parola, senza componenti, versione o altri dati, e la risposta dice di non metterla in cache

### Requirement: Controllo continuo del sito
Un servizio esterno, UptimeRobot (scelta del PO, 27/11), SHALL controllare ogni 5 minuti, giorno e notte, che
rispondano la PWA, Keycloak (la configurazione pubblica del realm `nexus`) e l'indirizzo pubblico di stato. Se un
controllo fallisce, il servizio SHALL avvisare il PO per email. Al servizio SHALL arrivare solo gli indirizzi
pubblici, senza segreti. L'account e i controlli li SHALL creare il PO, con le istruzioni del README. Il controllo di
GitHub (Controllo della disponibilità) SHALL restare come seconda rete.

#### Scenario: Sito giù di notte
- **WHEN** alle 2 di notte il backend smette di rispondere
- **THEN** il controllo dell'indirizzo di stato fallisce entro pochi minuti e il PO riceve un'email

#### Scenario: Sito online
- **WHEN** la PWA, Keycloak e l'indirizzo di stato rispondono
- **THEN** nessuno viene avvisato

### Requirement: Segnale del backup
Il servizio di backup SHALL mandare a un servizio esterno, Healthchecks.io (scelta del PO, 27/11), un segnale quando
il backup parte, uno quando riesce e uno quando fallisce, compreso il caso «non configurato». Il servizio esterno,
configurato dal PO con le istruzioni del README, SHALL aspettare il segnale di riuscita del backup delle 3:30 entro le
9, ora italiana, anche con l'ora legale, e SHALL avvisare il PO per email se non arriva, o subito se arriva il segnale
di fallimento. L'indirizzo del segnale SHALL stare solo nel `.env` del server, MUST NOT comparire nei log o
nell'esito, e SHALL essere HTTPS. Il segnale MUST NOT portare dati. Un segnale non arrivato MUST NOT far fallire il
backup: l'esito lo SHALL riportare come avviso. Senza indirizzo il backup SHALL funzionare come prima e l'esito SHALL
dire che il segnale non è configurato. Il controllo del mattino di GitHub SHALL restare come seconda rete.

#### Scenario: Backup della notte riuscito
- **WHEN** il backup delle 3:30 riesce
- **THEN** Healthchecks.io riceve il segnale di partenza e quello di riuscita, e alle 9 nessuno viene avvisato

#### Scenario: Backup fallito
- **WHEN** il caricamento su IONOS fallisce, o il backup non è configurato
- **THEN** Healthchecks.io riceve il segnale di fallimento e il PO riceve un'email senza aspettare le 9

#### Scenario: Server spento
- **WHEN** alle 9 Healthchecks.io non ha ricevuto il segnale di riuscita della notte
- **THEN** il PO riceve un'email

#### Scenario: Healthchecks.io irraggiungibile
- **WHEN** il backup riesce ma il segnale non arriva a Healthchecks.io
- **THEN** il backup resta riuscito e l'esito riporta l'avviso del segnale non arrivato

#### Scenario: Segnale non configurato
- **WHEN** nel `.env` manca l'indirizzo del segnale
- **THEN** il backup funziona come prima e l'esito dice che il segnale non è configurato

#### Scenario: Indirizzo senza HTTPS
- **WHEN** l'indirizzo del segnale non comincia con `https://`
- **THEN** il segnale non parte e l'esito lo segnala, senza mostrare l'indirizzo

#### Scenario: Prova nella CI
- **WHEN** una PR cambia il servizio di backup
- **THEN** la CI riceve i segnali con un servizio finto e controlla la partenza, la riuscita, il fallimento e che
  l'indirizzo non compaia nei log

