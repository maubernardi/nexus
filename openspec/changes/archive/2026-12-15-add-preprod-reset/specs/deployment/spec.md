## ADDED Requirements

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

## MODIFIED Requirements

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
