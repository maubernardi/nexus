# user-management Specification

## Purpose
TBD - created by archiving change add-user-creation. Update Purpose after archive.
## Requirements
### Requirement: Creazione degli utenti
L'ADMIN SHALL creare un utente da NEXUS indicando nome, cognome, username, email, telefono facoltativo e uno o più ruoli
tra Tutor, Operatore del Call Center, Admin e Supervisore. L'utente MUST esistere in Keycloak e in NEXUS con lo stesso
identificativo e i ruoli scelti. Username ed email MUST essere unici, senza distinguere maiuscole e minuscole. Se
l'account Keycloak viene creato ma NEXUS non salva l'utente, l'account MUST essere cancellato. La creazione SHALL essere
registrata nell'audit senza i valori dei dati personali.

#### Scenario: Nuovo utente
- **WHEN** l'ADMIN crea «Mario Rossi», username `mario.rossi`, con i ruoli Tutor e Operatore
- **THEN** l'utente esiste in NEXUS e in Keycloak con lo stesso identificativo e i due ruoli, compare nell'elenco degli
  utenti e la creazione è nell'audit

#### Scenario: Nuovo Supervisore
- **WHEN** l'ADMIN crea un utente con il solo ruolo Supervisore
- **THEN** l'utente esiste in NEXUS e in Keycloak con il ruolo `SUPERVISOR`, e nell'elenco degli utenti il ruolo è
  «Supervisore»

#### Scenario: Nessun ruolo
- **WHEN** l'ADMIN non spunta nessun ruolo
- **THEN** il campo dei ruoli segnala che ne serve almeno uno e nessun utente viene creato

#### Scenario: Username proposto
- **WHEN** l'ADMIN scrive nome e cognome e lo username è vuoto
- **THEN** lo username proposto è `nome.cognome`, senza accenti né spazi, e si può cambiare

#### Scenario: Dati già usati
- **WHEN** lo username o l'email sono già usati da un altro utente, in NEXUS o in Keycloak
- **THEN** il campo segnala il problema e nessun utente viene creato

#### Scenario: Salvataggio in NEXUS non riuscito
- **WHEN** Keycloak crea l'account ma NEXUS non riesce a salvare l'utente
- **THEN** l'account Keycloak viene cancellato e l'ADMIN vede l'errore

#### Scenario: Solo l'ADMIN
- **WHEN** un Tutor o un operatore chiede l'elenco o la creazione degli utenti
- **THEN** la risposta è `403`

### Requirement: Email per impostare la password
Alla creazione l'utente SHALL ricevere da Keycloak un'email con il collegamento per impostare la password, valido
3 giorni, che dopo porta all'app. Se l'email non parte, l'utente MUST restare creato e l'ADMIN SHALL poterla inviare
di nuovo dall'elenco degli utenti. Ogni invito inviato SHALL essere registrato nell'audit.

#### Scenario: Invito inviato
- **WHEN** l'ADMIN crea un utente
- **THEN** l'utente riceve l'email per impostare la password e l'elenco conferma l'invio

#### Scenario: Invito non partito
- **WHEN** l'email non parte (server di posta di Keycloak non configurato o irraggiungibile)
- **THEN** l'utente è creato, l'elenco avvisa che l'invito non è partito e offre «Invia di nuovo l'invito»

### Requirement: Progetti assegnati ai Tutor
L'ADMIN SHALL assegnare e togliere i progetti di un Tutor da NEXUS. Il Tutor MUST vedere in sola lettura i ticket dei
progetti assegnati e poter segnalare solo su quelli, a partire dalla richiesta successiva. Solo i Tutor SHALL avere
progetti assegnati come Tutor: Call Center e ADMIN vedono già tutti i progetti, il Supervisore ha i suoi progetti a
parte (requisito «Progetti del Supervisore»). Un progetto disattivato MUST NOT essere assegnato, ma se è già assegnato
SHALL poter essere tolto. Ogni modifica SHALL essere registrata nell'audit con i progetti prima e dopo.

#### Scenario: Assegnazione di un progetto
- **WHEN** l'ADMIN assegna il progetto POLIS a un Tutor
- **THEN** il Tutor vede in sola lettura i ticket di POLIS, può scegliere POLIS in una nuova segnalazione e la
  modifica è nell'audit

#### Scenario: Progetto tolto
- **WHEN** l'ADMIN toglie il progetto POLIS a un Tutor
- **THEN** il Tutor non vede più i ticket di POLIS degli altri Tutor; i ticket che ha segnalato lui restano suoi

#### Scenario: Progetto disattivato
- **WHEN** l'ADMIN prova ad assegnare un progetto disattivato
- **THEN** l'assegnazione è rifiutata; un progetto disattivato già assegnato si può togliere

#### Scenario: Utente che non è Tutor
- **WHEN** l'ADMIN prova ad assegnare progetti come Tutor a un operatore del Call Center, a un ADMIN o a un
  Supervisore
- **THEN** l'assegnazione è rifiutata e l'elenco degli utenti indica «Tutti» per i progetti dell'operatore e
  dell'ADMIN

#### Scenario: Solo l'ADMIN
- **WHEN** un Tutor o un operatore prova a cambiare i progetti di un utente
- **THEN** la risposta è `403`

### Requirement: Disattivazione e cambio di ruolo
L'ADMIN SHALL disattivare, riattivare e cambiare i ruoli di un utente da NEXUS; ogni cambio MUST valere sia in NEXUS sia
in Keycloak, e se Keycloak non risponde nulla cambia. Un utente disattivato MUST NOT accedere e le sue sessioni si
chiudono; i suoi ticket restano consultabili. I nuovi ruoli SHALL valere dal login successivo. A un Tutor con
segnalazioni aperte MUST NOT essere tolto il ruolo Tutor, né può essere disattivato, finché non sono spostate. I ticket
acquisiti a un utente disattivato, o che non ha più né il ruolo Operatore né il ruolo Admin, MUST tornare liberi nella
coda del Call Center; togliendo il ruolo Tutor cade il coordinamento dei progetti. L'ADMIN MUST NOT disattivare se
stesso né togliersi il ruolo Admin; SHALL poter aggiungere o togliere a se stesso i ruoli Tutor e Operatore. In NEXUS
MUST restare sempre almeno un ADMIN attivo. Ogni cambio SHALL essere registrato nell'audit, con i ruoli prima e dopo.

#### Scenario: Operatore disattivato
- **WHEN** l'ADMIN disattiva un operatore con due ticket acquisiti, dopo l'avviso
- **THEN** l'operatore non accede più a NEXUS né a Keycloak, i due ticket sono liberi nella coda e la cronologia
  mostra «Tornata in coda»

#### Scenario: Riattivazione
- **WHEN** l'ADMIN riattiva un utente disattivato
- **THEN** l'utente accede di nuovo con la sua password

#### Scenario: Tutor con segnalazioni aperte
- **WHEN** l'ADMIN prova a disattivare un Tutor, o a togliergli il ruolo Tutor, mentre ha segnalazioni aperte
- **THEN** l'operazione è rifiutata e la pagina rimanda allo spostamento delle segnalazioni

#### Scenario: Cambio di ruolo
- **WHEN** l'ADMIN aggiunge il ruolo Tutor a un operatore
- **THEN** l'utente ha i due ruoli in NEXUS e in Keycloak, le sue sessioni si chiudono e al login successivo vede le
  funzioni di tutti e due; un token emesso prima del cambio non riporta indietro i ruoli in NEXUS

#### Scenario: Ruolo Operatore tolto
- **WHEN** l'ADMIN toglie il ruolo Operatore a un utente che resta solo Tutor e ha due ticket acquisiti
- **THEN** i due ticket tornano liberi nella coda

#### Scenario: L'ADMIN stesso
- **WHEN** l'ADMIN prova a disattivare il proprio utente o a togliersi il ruolo Admin
- **THEN** l'operazione è rifiutata

#### Scenario: L'ADMIN si aggiunge un ruolo
- **WHEN** l'ADMIN si aggiunge il ruolo Tutor
- **THEN** il ruolo vale in NEXUS e in Keycloak dal suo prossimo accesso, e la sua sessione resta aperta

#### Scenario: Keycloak non raggiungibile
- **WHEN** Keycloak non risponde durante la disattivazione o il cambio dei ruoli
- **THEN** la risposta è `503` e in NEXUS non cambia nulla

### Requirement: Registro degli accessi
Ogni accesso a NEXUS, riuscito o fallito, SHALL essere registrato con data, ora, indirizzo IP ed esito; un tentativo
fallito SHALL riportare il motivo, anche il rifiuto del controllo anti-robot della pagina di accesso (US-1316). Il
registro SHALL essere conservato 12 mesi e poi cancellato automaticamente.
L'ADMIN SHALL consultare il registro di ogni utente e una pagina con i tentativi falliti di tutti, anche con uno
username inesistente; ogni utente SHALL consultare i propri accessi nel profilo. Data e ora MUST essere italiane.

#### Scenario: Accessi di un utente
- **WHEN** l'ADMIN apre gli accessi di un utente che è entrato una volta e ha sbagliato la password una volta
- **THEN** vede due righe dalla più recente: «Riuscito» e «Non riuscito: password sbagliata», con data, ora e IP

#### Scenario: Tentativi falliti di tutti
- **WHEN** qualcuno prova ad accedere con uno username che non esiste
- **THEN** nella pagina «Accessi non riusciti» l'ADMIN vede lo username scritto, «Utente inesistente», data, ora e IP

#### Scenario: I miei accessi
- **WHEN** un utente apre il suo profilo
- **THEN** vede i propri accessi, riusciti e falliti, e non quelli degli altri

#### Scenario: Più di 20 accessi
- **WHEN** gli accessi sono più di 20
- **THEN** se ne vedono 20 e «Mostra accessi più vecchi» carica i successivi

#### Scenario: Registro non disponibile
- **WHEN** Keycloak non risponde
- **THEN** la pagina dice che il registro non è disponibile e propone «Riprova»

#### Scenario: Solo l'ADMIN
- **WHEN** un Tutor o un operatore chiede gli accessi di un altro utente o i tentativi falliti
- **THEN** la risposta è `403`

#### Scenario: Rifiuto del controllo anti-robot
- **WHEN** il modulo di accesso con lo username di un utente è rifiutato dal controllo anti-robot
- **THEN** negli accessi dell'utente e nella pagina «Accessi non riusciti» l'ADMIN vede «Non riuscito: controllo
  anti-robot», con lo username scritto, data, ora e IP

### Requirement: Correzione dei dati dell'utente
L'ADMIN SHALL correggere da NEXUS nome, cognome, username, email e telefono di un utente, attivo o disattivato. Ogni
correzione MUST valere sia in NEXUS sia in Keycloak; se Keycloak non risponde o rifiuta, in NEXUS non cambia nulla.
Username ed email MUST restare unici, senza distinguere maiuscole e minuscole, con le stesse regole della creazione.
Lo username SHALL potersi correggere solo finché l'utente non ha mai impostato la password, perché l'audit registra con
lo username l'autore delle azioni; dopo, MUST essere rifiutato. Se cambia l'email di un utente che non ha ancora
impostato la password, NEXUS SHALL inviargli di nuovo l'invito al nuovo indirizzo, e il collegamento inviato al vecchio
MUST NOT valere più. Se cambia l'email di un utente che ha già la password, il vecchio indirizzo SHALL ricevere
l'avviso del cambio; una sua richiesta di cambio dell'email ancora in attesa MUST essere annullata. Ogni correzione
SHALL essere registrata nell'audit con i campi cambiati: lo username con i valori prima e dopo, gli altri dati
personali senza i valori.

#### Scenario: Username sbagliato di un utente mai entrato
- **WHEN** l'ADMIN corregge lo username `mario.rosi` in `mario.rossi` di un utente che non ha ancora impostato la
  password
- **THEN** lo username cambia in NEXUS e in Keycloak, l'invito già ricevuto resta valido, l'utente entra con
  `mario.rossi` e la correzione è nell'audit con i due username

#### Scenario: Utente già entrato
- **WHEN** l'ADMIN apre i dati di un utente che ha già impostato la password
- **THEN** lo username è in sola lettura con il motivo; nome, cognome, email e telefono si possono correggere, e una
  richiesta che cambia lo username è rifiutata

#### Scenario: Email di un utente mai entrato
- **WHEN** l'ADMIN corregge l'email di un utente che non ha ancora impostato la password
- **THEN** l'invito parte verso il nuovo indirizzo e il collegamento inviato al vecchio indirizzo non funziona più

#### Scenario: Email di un utente già entrato
- **WHEN** l'ADMIN corregge l'email di un utente che ha già impostato la password
- **THEN** l'email cambia in NEXUS e in Keycloak, il vecchio indirizzo riceve l'avviso del cambio e nessun invito parte

#### Scenario: Dati già usati
- **WHEN** il nuovo username o la nuova email sono già usati da un altro utente, in NEXUS o in Keycloak
- **THEN** il campo segnala il problema e non cambia nulla

#### Scenario: Keycloak non raggiungibile
- **WHEN** Keycloak non risponde durante la correzione
- **THEN** la risposta è `503` e in NEXUS non cambia nulla

#### Scenario: Solo l'ADMIN
- **WHEN** un Tutor o un operatore chiede di leggere o correggere i dati di un utente
- **THEN** la risposta è `403`

### Requirement: Primo ADMIN della produzione
Se in NEXUS non c'è nessun ADMIN e nella configurazione del server ci sono username, nome, cognome ed email dell'ADMIN
iniziale, l'applicazione SHALL crearlo come farebbe un ADMIN da «Utenti»: account in Keycloak con il ruolo ADMIN,
utente in NEXUS, audit con l'autore di sistema e invito per email. Se Keycloak non risponde, SHALL riprovare finché
non riesce. Con un ADMIN già presente, o con dati mancanti o non validi, MUST NOT creare nessuno.

#### Scenario: Produzione senza utenti
- **WHEN** il backend parte dopo il passaggio in produzione, senza utenti e con i dati dell'ADMIN nel `.env`
- **THEN** entro un paio di minuti l'ADMIN esiste in Keycloak e in NEXUS e riceve l'email per impostare la password

#### Scenario: ADMIN già presente
- **WHEN** in NEXUS c'è già un ADMIN, attivo o no
- **THEN** non viene creato nessuno

#### Scenario: Keycloak non ancora pronto
- **WHEN** alla prima prova Keycloak non risponde
- **THEN** l'ADMIN non viene creato, e la prova successiva lo crea

#### Scenario: Dati non validi
- **WHEN** l'email dell'ADMIN nel `.env` non è un indirizzo valido
- **THEN** non viene creato nessuno e il log del backend dice quale dato correggere

### Requirement: Più ruoli per lo stesso utente
Un utente con più ruoli SHALL vedere in un unico menu le funzioni di tutti i suoi ruoli, senza scegliere ogni volta il
ruolo con cui lavorare, e senza voci doppie. L'elenco delle segnalazioni SHALL offrire le viste di ogni suo ruolo. Un
utente che è insieme Tutor e Operatore SHALL poter acquisire e lavorare anche le segnalazioni che ha inviato
come Tutor.

#### Scenario: Tutor e Operatore
- **WHEN** un utente con i ruoli Tutor e Operatore entra in NEXUS
- **THEN** il menu ha le voci di tutti e due i ruoli una sola volta, e l'elenco delle segnalazioni offre «Le mie» e
  «Del progetto» insieme alle viste della coda

#### Scenario: Le proprie segnalazioni
- **WHEN** un utente con i ruoli Tutor e Operatore acquisisce una segnalazione che ha inviato lui
- **THEN** l'acquisizione riesce, e da lì può lavorarla come ogni altro operatore

### Requirement: L'Admin solo per l'amministrazione
Il ruolo ADMIN SHALL dare l'amministrazione:
- utenti, progetti, cataloghi, calendario, modelli dei documenti e testi dei messaggi;
- registro degli accessi, beneficiari da anonimizzare, spostamento delle segnalazioni e sede di competenza;
- consultazione in sola lettura delle segnalazioni (vista «Tutte», dettaglio e cronologia) e dei beneficiari.

Il lavoro del Call Center MUST richiedere il ruolo CALL_CENTER:
- coda, acquisizione, subentro, abbinamento, mansioni compatibili ed esclusioni;
- fast-track e approvazione delle nuove tipologie;
- bacheca, aziende e mansioni, richieste di contatto.

Un utente che ha solo il ruolo ADMIN MUST ricevere `403` su queste API e non SHALL vederne le voci nel menu. I ticket
acquisiti a un utente che perde il ruolo CALL_CENTER MUST tornare liberi nella coda.

#### Scenario: Solo Admin
- **WHEN** un utente con il solo ruolo ADMIN prova a acquisire una segnalazione, ad aprire le aziende o la gestione
  della bacheca
- **THEN** la risposta è `403` e il menu non ha Aziende, Bacheca né Richieste di contatto

#### Scenario: Consultazione
- **WHEN** un utente con il solo ruolo ADMIN apre l'elenco delle segnalazioni
- **THEN** vede la vista «Tutte» e il dettaglio di ogni segnalazione, senza azioni del Call Center

#### Scenario: Admin e Operatore
- **WHEN** un utente con i ruoli ADMIN e CALL_CENTER lavora la coda
- **THEN** ha tutte le funzioni del Call Center e quelle dell'amministrazione

#### Scenario: Operatore tolto
- **WHEN** l'ADMIN toglie il ruolo CALL_CENTER a un utente che resta solo ADMIN e ha due ticket acquisiti
- **THEN** i due ticket tornano liberi nella coda

### Requirement: Il ruolo Supervisore
NEXUS SHALL avere il ruolo **Supervisore** (`SUPERVISOR`), che si somma agli altri ruoli con le regole di tutti i ruoli
(cambio dall'ADMIN, in NEXUS e in Keycloak insieme, dal login successivo, nell'audit). Il Supervisore MUST NOT vedere le
persone: le API delle segnalazioni, dei beneficiari, delle prese in carico e del diario, delle aziende e dei cataloghi
MUST rispondergli `403` se non ha anche un altro ruolo che le consente. Il Supervisore SHALL usare il suo utente, il
profilo, le notifiche e il registro dei suoi accessi. Nel menu SHALL avere solo «Home» e «Report». Nella pagina «Report»
SHALL scegliere uno dei suoi progetti e scaricarne i numeri (spec `project-reports`); un progetto disattivato SHALL
comparire con l'indicazione «disattivato».

#### Scenario: Solo Supervisore
- **WHEN** un utente con il solo ruolo Supervisore chiede l'elenco delle segnalazioni, la scheda di un beneficiario o
  le aziende
- **THEN** la risposta è `403`, e il menu ha solo «Home» e «Report»

#### Scenario: Il suo profilo
- **WHEN** il Supervisore apre il profilo, le notifiche o i suoi accessi
- **THEN** li vede come ogni altro utente

#### Scenario: Pagina «Report»
- **WHEN** il Supervisore di GOL e POLIS apre «Report»
- **THEN** la pagina gli fa scegliere tra GOL e POLIS, e non ha nessun dato di persone

#### Scenario: Tutor e Supervisore
- **WHEN** un utente Tutor di GOL è anche Supervisore di POLIS
- **THEN** vede le funzioni del Tutor sui ticket di GOL e la pagina «Report» con POLIS, ma non i ticket né i beneficiari
  di POLIS

### Requirement: Progetti del Supervisore
L'ADMIN SHALL scegliere i progetti di un Supervisore nella pagina «Progetti» dell'utente, in una sezione separata da
quella dei progetti del Tutor. Solo i Supervisori SHALL avere progetti come Supervisore. Un progetto disattivato MUST
NOT essere assegnato, ma se è già assegnato SHALL poter essere tolto. Ogni modifica SHALL essere registrata nell'audit
con i progetti prima e dopo. Ogni progetto MUST comparire una sola volta tra quelli di un Supervisore, anche nel
database. I progetti di chi perde il ruolo Supervisore SHALL restare, come quelli del Tutor, e tornare validi se il
ruolo torna.

#### Scenario: Assegnazione
- **WHEN** l'ADMIN assegna GOL e POLIS a un Supervisore
- **THEN** la pagina «Report» del Supervisore elenca GOL e POLIS, l'elenco degli utenti li indica come «GOL
  (Supervisore)» e «POLIS (Supervisore)», e la modifica è nell'audit

#### Scenario: Utente che non è Supervisore
- **WHEN** l'ADMIN prova ad assegnare progetti come Supervisore a un utente senza il ruolo
- **THEN** l'assegnazione è rifiutata

#### Scenario: Progetto disattivato
- **WHEN** l'ADMIN prova ad assegnare a un Supervisore un progetto disattivato
- **THEN** l'assegnazione è rifiutata; un progetto disattivato già assegnato si può togliere

#### Scenario: Tutor e Supervisore
- **WHEN** l'ADMIN apre i progetti di un utente Tutor e Supervisore e cambia solo quelli del Supervisore
- **THEN** i progetti del Tutor e i coordinamenti restano come prima

