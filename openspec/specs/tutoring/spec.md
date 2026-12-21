# tutoring Specification

## Purpose
La presa in carico del beneficiario (E14; fino al 09/12 «tutoraggio», US-1413): in tutti i progetti il Tutor prende in
carico un beneficiario, anche registrato da altri, con un solo beneficiario in carico a un Tutor alla volta e l'ente che
lo ha in carico obbligatorio (US-1403, US-1413); nei progetti con il tutoraggio ne scrive il diario degli incontri
(US-1404), anche per le prese in carico già aperte quando il tutoraggio si accende. Li ritrova in «I miei beneficiari in
carico» (US-1408), chiude la presa in carico con un esito (US-1405) e nella scheda ne vede lo storico (US-1406). Le date
di avvio e di chiusura le sceglie chi le registra (PO, 03/12). La segnalazione del Tutor della presa in carico aperta
resta collegata, e un altro Tutor non segnala il beneficiario in carico (US-1407); ogni segnalazione nasce dalla presa
in carico, e scheda e CV li modifica solo il Tutor della presa in carico (US-1414). Nel codice, nelle API e nel database
la presa in carico si chiama ancora `tutoring`; «tutoraggio» nei requisiti vuol dire presa in carico.
## Requirements
### Requirement: Avvio del tutoraggio
Un Tutor SHALL poter prendere in carico un beneficiario in uno qualunque dei suoi progetti attivi, con o senza il
tutoraggio acceso, dalla scheda del beneficiario, dalla ricerca per codice fiscale o al censimento: il tutoraggio
diventa la presa in carico del beneficiario (PO, 09/12; Q22). La presa in carico MUST richiedere il codice fiscale del
beneficiario, che si scrive nella finestra se la scheda non ce l'ha, e MUST essere rifiutata per un beneficiario
anonimizzato o per un progetto a cui il Tutor non è assegnato. Ogni presa in carico SHALL essere nuova, con il Tutor, il
progetto e la data di avvio scelta da chi la registra: una presa in carico chiusa MUST NOT riaprirsi. La data di avvio
MUST NOT essere futura, in ora italiana, né precedere la chiusura della presa in carico precedente dello stesso
beneficiario. La presa in carico SHALL avere il diario degli incontri se il progetto ha il tutoraggio acceso all'avvio;
quando l'ADMIN accende il tutoraggio dopo, le prese in carico aperte del progetto SHALL avere il diario da subito (PO,
10/12: le funzionalità aggiunte valgono anche per il pregresso). Spegnendo il tutoraggio, le prese in carico aperte
SHALL tenere il loro diario fino alla chiusura. La presa in carico SHALL essere registrata nell'audit del beneficiario,
con la data e se ha il diario, senza dati personali.

#### Scenario: Avvio dalla scheda
- **WHEN** Mario Rossi, Tutor di GOL con il tutoraggio acceso, prende in carico un suo beneficiario in GOL
- **THEN** la presa in carico è aperta con Mario Rossi in GOL, con il diario, e l'audit del beneficiario registra
  `TUTORING_STARTED` con il progetto

#### Scenario: Data di avvio
- **WHEN** il Tutor prende in carico con la data di due mesi fa, oppure con quella di domani, oppure prima della
  chiusura della presa in carico precedente
- **THEN** con due mesi fa la presa in carico parte da quella data; negli altri casi la richiesta è rifiutata con
  l'errore sulla data

#### Scenario: Progetto senza tutoraggio
- **WHEN** il Tutor prende in carico in un suo progetto con il tutoraggio spento, oppure prova in un progetto non suo
- **THEN** nel suo progetto la presa in carico è aperta senza il diario degli incontri; nel progetto non suo la
  richiesta è rifiutata e nessuna presa in carico è creata

#### Scenario: Senza codice fiscale
- **WHEN** il beneficiario non ha il codice fiscale e il Tutor preme «Prendi in carico» senza scriverlo nella finestra
- **THEN** la richiesta è rifiutata con l'errore sul campo del codice fiscale e nessuna presa in carico è aperta

#### Scenario: Beneficiario anonimizzato
- **WHEN** il Tutor prova a prendere in carico un beneficiario anonimizzato
- **THEN** la richiesta è rifiutata

#### Scenario: Solo il Tutor
- **WHEN** un operatore del Call Center o l'ADMIN senza il ruolo Tutor prova a prendere in carico un beneficiario
- **THEN** la risposta è `403`

#### Scenario: Avvio al censimento
- **WHEN** Mario Rossi censisce un beneficiario in POLIS, progetto con il tutoraggio spento, con la data di ieri
- **THEN** il beneficiario nasce in carico a Mario Rossi in POLIS da ieri, senza il diario, e l'audit registra
  `CREATE` e `TUTORING_STARTED`

### Requirement: Ricerca per codice fiscale
Un Tutor SHALL poter trovare un beneficiario seguito da altri solo con il codice fiscale esatto, senza poter sfogliare
l'elenco dei beneficiari di altri. Il risultato SHALL mostrare nome, cognome e anno di nascita, per riconoscere la
persona, e se si può prendere in carico; da lì il Tutor SHALL poterlo prendere in carico. Il codice fiscale MUST
viaggiare nel corpo della richiesta, mai nell'URL.

#### Scenario: Codice esatto
- **WHEN** un Tutor di GOL cerca il codice fiscale esatto di un beneficiario di un collega di POLIS
- **THEN** vede nome, cognome e anno di nascita e il pulsante «Prendi in carico»

#### Scenario: Codice non registrato
- **WHEN** il Tutor cerca un codice fiscale valido che nessun beneficiario ha
- **THEN** il risultato dice che nessun beneficiario ha quel codice fiscale

#### Scenario: Codice parziale o non valido
- **WHEN** il Tutor cerca una parte del codice fiscale, o un testo che non è un codice fiscale
- **THEN** la richiesta è rifiutata con l'errore sul campo, senza cercare

### Requirement: Un solo tutoraggio aperto
Un beneficiario SHALL avere al massimo una presa in carico aperta, anche nel database. La presa in carico MUST essere
bloccata se il beneficiario è già in carico o ha una segnalazione aperta di un altro Tutor. Il Tutor della segnalazione
SHALL poterlo prendere in carico: sullo stesso Tutor segnalazione e presa in carico convivono, e la segnalazione
prosegue. L'avviso SHALL dire il nome del Tutor se la presa in carico o la segnalazione sono in un progetto del Tutor
che prova, e solo il nome del progetto negli altri casi.

#### Scenario: In tutoraggio nello stesso progetto
- **WHEN** un Tutor di GOL prova a prendere in carico un beneficiario in carico a Mario Rossi in GOL
- **THEN** la presa in carico è bloccata con l'avviso «In carico a Mario Rossi»

#### Scenario: In tutoraggio in un altro progetto
- **WHEN** un Tutor di GOL prova a prendere in carico un beneficiario in carico in POLIS
- **THEN** la presa in carico è bloccata con l'avviso che indica solo il progetto POLIS, senza il nome del Tutor

#### Scenario: Segnalazione aperta
- **WHEN** il beneficiario ha una segnalazione aperta di un altro Tutor
- **THEN** la presa in carico è bloccata; l'avviso dice il Tutor della segnalazione se è in un progetto del Tutor,
  altrimenti solo il progetto

#### Scenario: Segnalazione aperta propria
- **WHEN** Mario Rossi prende in carico un beneficiario con una sua segnalazione aperta
- **THEN** la presa in carico si apre e la segnalazione resta aperta

#### Scenario: Due avvii insieme
- **WHEN** due Tutor prendono in carico nello stesso istante lo stesso beneficiario
- **THEN** il vincolo `uq_tutoring_open_beneficiary` del database lascia aperta una sola presa in carico

### Requirement: Tutoraggio nella scheda del beneficiario
La scheda del beneficiario SHALL mostrare una sezione «Presa in carico»: quella in corso con progetto e data di avvio, e
il nome del Tutor a chi è dello stesso progetto, al Call Center e all'ADMIN; altrimenti, per un Tutor, il pulsante
«Prendi in carico» oppure il motivo per cui non si può. Con più progetti attivi, il Tutor SHALL scegliere il progetto
prima di confermare.

#### Scenario: Tutoraggio in corso
- **WHEN** il proprietario apre la scheda di un suo beneficiario in carico a un collega di GOL, il suo progetto
- **THEN** la sezione dice «In carico a» il collega, il progetto e la data di avvio

#### Scenario: Scelta del progetto
- **WHEN** un Tutor di GOL e POLIS, con o senza il tutoraggio, preme «Prendi in carico»
- **THEN** sceglie il progetto e conferma; con un solo progetto conferma soltanto

### Requirement: I miei tutoraggi
Un Tutor SHALL vedere in «I miei beneficiari in carico» i beneficiari che ha in carico, con progetto e data di avvio,
in ordine di cognome e nome, e quanti sono («N beneficiari in carico», PO, 10/12); dal nome SHALL aprirsi la scheda del
beneficiario. Il Coordinatore di un progetto SHALL vedere anche i beneficiari in carico ai Tutor di quel progetto, con
il nome del Tutor. L'elenco SHALL avere la ricerca per nome e cognome, il filtro per progetto e le pagine come l'elenco
delle aziende. Le prese in carico chiuse MUST NOT comparire. Solo il Tutor SHALL poter chiedere l'elenco.

#### Scenario: I tutoraggi del Tutor
- **WHEN** Mario Rossi, Tutor di GOL, apre «I miei beneficiari in carico» con due prese in carico aperte e una chiusa
- **THEN** vede «2 beneficiari in carico», in ordine di cognome, con progetto e data di avvio

#### Scenario: Il Coordinatore
- **WHEN** Mario Rossi coordina GOL e Lucia Verdi ha una presa in carico aperta in GOL e una in POLIS
- **THEN** in «I miei beneficiari in carico» Mario Rossi vede anche quella di Lucia Verdi in GOL, con il suo nome, e non
  quella in POLIS

#### Scenario: Ricerca e filtro
- **WHEN** il Tutor cerca «santis nicolo» e sceglie il progetto GOL
- **THEN** vede solo le prese in carico di GOL con un beneficiario che si chiama Nicolò De Santis

#### Scenario: Pagine
- **WHEN** il Tutor ha 11 prese in carico aperte e sceglie 10 righe per pagina
- **THEN** la prima pagina ne mostra 10 e la seconda una; un numero di righe diverso da 10, 25, 50 e 100 è rifiutato

#### Scenario: Solo il Tutor
- **WHEN** un operatore del Call Center o l'ADMIN senza il ruolo Tutor chiede l'elenco
- **THEN** la risposta è `403`

### Requirement: Diario degli incontri
Il Tutor della presa in carico SHALL registrare gli incontri con il beneficiario finché la presa in carico è aperta, se
ha il diario (nei progetti con il tutoraggio, US-1413): data, tipologia e note, tutte obbligatorie. Senza il diario la
registrazione MUST essere rifiutata e il diario MUST NOT comparire. La data MUST NOT essere futura, in ora italiana; la
tipologia MUST essere tra quelle attive del progetto della presa in carico o «Pregresso». Un incontro SHALL potersi
correggere finché la presa in carico è aperta e MUST NOT potersi cancellare. Le note SHALL vederle solo il Tutor della
presa in carico, il Coordinatore del progetto e il Tutor di una presa in carico nata da quella per spostamento, anche a
catena (US-1409); gli altri Tutor del progetto SHALL vedere date e tipologie; gli altri
utenti MUST NOT vedere il diario, tranne quello di una presa in carico chiusa: date e tipologie SHALL vederle anche i
Tutor che vedono la scheda del beneficiario, di qualsiasi progetto. L'aggiunta e la correzione SHALL essere nell'audit
del beneficiario senza il testo delle note. In «I miei beneficiari in carico» SHALL comparire la data dell'ultimo
incontro e il numero di incontri; per una presa in carico senza diario, «Senza diario».

#### Scenario: Registrazione
- **WHEN** Mario Rossi registra nella sua presa in carico in GOL, con il tutoraggio, un incontro di ieri, tipologia A3,
  con le note
- **THEN** il diario lo mostra per primo con le note e l'audit registra `MEETING_ADDED` con data e tipologia, senza le
  note

#### Scenario: Data futura o tipologia di un altro progetto
- **WHEN** il Tutor registra un incontro con la data di domani, o con una tipologia che GOL non ha
- **THEN** la richiesta è rifiutata con l'errore sul campo

#### Scenario: Correzione
- **WHEN** il Tutor corregge data, tipologia e note di un incontro
- **THEN** il diario mostra i valori nuovi e l'audit registra `MEETING_CORRECTED` con data e tipologia prima e dopo, e
  delle note solo che sono cambiate

#### Scenario: Tutoraggio chiuso
- **WHEN** la presa in carico è chiusa
- **THEN** il diario si legge ma non si aggiunge né si corregge nulla

#### Scenario: Colleghi e Coordinatore
- **WHEN** Lucia Verdi, Tutor di GOL, apre il diario della presa in carico di Mario Rossi in GOL
- **THEN** vede date e tipologie senza le note; se coordina GOL vede anche le note, senza poter scrivere

#### Scenario: Chi non è del progetto
- **WHEN** un Tutor di un altro progetto, un operatore del Call Center o l'ADMIN chiede il diario di una presa in carico
  aperta
- **THEN** la risposta è `404` per il Tutor e `403` per gli altri, e nella scheda non c'è il diario

#### Scenario: Tutoraggio chiuso di un altro progetto
- **WHEN** Mario Rossi, che segue ora in GOL un beneficiario seguito prima da Lucia Verdi in POLIS, apre il diario di
  quella presa in carico chiusa
- **THEN** vede date e tipologie degli incontri e il nome di Lucia Verdi, senza le note e senza poter scrivere

#### Scenario: Ultimo incontro nei miei tutoraggi
- **WHEN** il Tutor ha registrato due incontri, l'ultimo ieri
- **THEN** in «I miei beneficiari in carico» la presa in carico ha come ultimo incontro ieri e 2 incontri

#### Scenario: Presa in carico senza diario
- **WHEN** Mario Rossi ha in carico un beneficiario in un progetto con il tutoraggio spento e prova a registrare un
  incontro
- **THEN** la richiesta è rifiutata con `409`, la scheda non ha il diario né «Registra un incontro», e in «I miei
  beneficiari in carico» la riga dice «Senza diario»; quando l'ADMIN accende il tutoraggio del progetto, la stessa presa
  in carico ha il diario e l'incontro si registra

#### Scenario: Il nuovo Tutor dopo lo spostamento
- **WHEN** la presa in carico di Mario Rossi in GOL è stata spostata a Lucia Verdi, e Lucia Verdi apre il diario di
  quella chiusa
- **THEN** vede date, tipologie e note degli incontri di Mario Rossi, senza poterli correggere; nel diario della sua
  nuova presa in carico scrive lei

### Requirement: Chiusura del tutoraggio
Il Tutor della presa in carico o il Coordinatore del progetto SHALL poter chiudere una presa in carico aperta con un
esito obbligatorio, uguale per tutti i progetti: Concluso, Abbandono, Inserito al lavoro (l'esito «Spostato a un altro
Tutor» lo mette solo lo spostamento e MUST NOT potersi scegliere), e con la data di chiusura
scelta da chi chiude, che MUST NOT essere futura né precedere l'avvio o l'ultimo incontro del diario. Gli altri utenti
MUST NOT poterla chiudere. Una presa in carico chiusa MUST NOT riaprirsi né richiudersi; il suo diario MUST NOT
cambiare. Dopo la chiusura la scheda MUST NOT essere modificabile da nessuno finché un Tutor non riprende in carico il
beneficiario (US-1414), e il beneficiario SHALL potersi prendere in carico di nuovo. La chiusura SHALL essere possibile
anche con una segnalazione aperta e SHALL essere registrata nell'audit del beneficiario con l'esito. Il database MUST
avere l'esito se e solo se la presa in carico è chiusa.

#### Scenario: Chiusura del Tutor
- **WHEN** Mario Rossi chiude la sua presa in carico con l'esito «Inserito al lavoro»
- **THEN** la presa in carico è chiusa con l'esito, l'audit registra `TUTORING_CLOSED`, il beneficiario esce da «I miei
  beneficiari in carico» e la scheda non ha più «Modifica»; un Tutor può prenderlo di nuovo in carico

#### Scenario: Data di chiusura
- **WHEN** il Tutor chiude con la data di domani, o con una data prima dell'avvio o dell'ultimo incontro
- **THEN** la richiesta è rifiutata con l'errore sulla data; con il giorno dell'ultimo incontro la presa in carico è
  chiusa in quella data

#### Scenario: Chiusura del Coordinatore
- **WHEN** Lucia Verdi, Coordinatrice di GOL, chiude la presa in carico di Mario Rossi in GOL con l'esito «Abbandono»
- **THEN** la presa in carico è chiusa con l'esito «Abbandono»

#### Scenario: Chi non può chiudere
- **WHEN** un collega di GOL che non coordina, un operatore del Call Center o l'ADMIN prova a chiudere la presa in
  carico
- **THEN** la risposta è `403`, la presa in carico resta aperta e nella scheda non c'è «Chiudi la presa in carico»

#### Scenario: Esito mancante o tutoraggio già chiuso
- **WHEN** il Tutor chiude senza esito, o chiude una presa in carico già chiusa
- **THEN** la richiesta è rifiutata: senza esito con l'errore sul campo, già chiusa con `409`

#### Scenario: Con una segnalazione aperta
- **WHEN** il Tutor chiude la presa in carico di un beneficiario con una sua segnalazione aperta
- **THEN** la presa in carico è chiusa e la segnalazione resta aperta

#### Scenario: L'esito dello spostamento non si sceglie
- **WHEN** il Tutor chiude la presa in carico con l'esito «Spostato a un altro Tutor»
- **THEN** la richiesta è rifiutata con l'errore sull'esito, e la finestra di chiusura non lo propone

### Requirement: Storico dei tutoraggi
La scheda del beneficiario SHALL elencare le sue prese in carico chiuse in «Prese in carico precedenti», dal più
recente, con progetto, Tutor, date di avvio e di chiusura ed esito, anche di altri progetti, a chi vede la scheda. Da
una presa in carico con il diario SHALL aprirsi il suo diario in sola lettura per i Tutor; il Call Center e l'ADMIN
SHALL vedere l'elenco senza gli incontri. La ricerca per codice fiscale MUST NOT mostrare lo storico.

#### Scenario: Il nuovo Tutor
- **WHEN** Mario Rossi apre la scheda di un beneficiario seguito prima da Lucia Verdi in POLIS e poi in GOL
- **THEN** vede prima la presa in carico di GOL e poi quella di POLIS, con Lucia Verdi, le date e l'esito, e ne apre il
  diario in sola lettura se ce l'hanno

#### Scenario: Call Center e ADMIN
- **WHEN** un operatore del Call Center o l'ADMIN apre la scheda
- **THEN** vede le prese in carico precedenti con progetto, Tutor, date ed esito, senza gli incontri

#### Scenario: Ricerca per codice fiscale
- **WHEN** un Tutor cerca il beneficiario con il codice fiscale
- **THEN** il risultato non ha lo storico delle prese in carico

### Requirement: Segnalazione collegata al tutoraggio
Ogni segnalazione SHALL nascere dalla presa in carico del suo Tutor, nel progetto della presa in carico, e restarvi
collegata (US-1414). Dalla sezione della presa in carico nella scheda il suo Tutor SHALL poter inserire la segnalazione
con «Inserisci una segnalazione», con il beneficiario già scelto, finché il progetto è attivo, suo e con le segnalazioni
accese e il beneficiario non ha un'altra segnalazione aperta. Se il Tutor riprende in carico, nello stesso progetto, un
beneficiario con una sua segnalazione ancora aperta, la segnalazione SHALL collegarsi alla presa in carico nuova; quella
di un altro progetto MUST NOT collegarsi e resta collegata alla presa in carico chiusa. Il progetto della segnalazione
MUST NOT cambiare, quindi il collegamento resta.

Il collegamento SHALL vedersi dai due lati: nella scheda le segnalazioni collegate della presa in carico aperta e di
quelle chiuse, con numero e stato, a chi vede la segnalazione; nel dettaglio della segnalazione la presa in carico
collegata, con Tutor e date, che apre la scheda del beneficiario. Il Call Center SHALL vedere la segnalazione e il
collegamento, non il diario degli incontri. La presa in carico SHALL chiudersi anche con la segnalazione collegata
aperta, che prosegue e resta collegata (Q16). L'invio e l'avvio SHALL registrare il collegamento nell'audit.

#### Scenario: Invio dal tutoraggio
- **WHEN** Mario Rossi, Tutor della presa in carico aperta in GOL di un beneficiario registrato da un collega, preme
  «Inserisci una segnalazione» e la invia
- **THEN** la segnalazione è di Mario Rossi in GOL, collegata alla presa in carico, e nella scheda compare con il suo
  numero; «Inserisci una segnalazione» non compare più finché resta aperta

#### Scenario: Segnalazione aperta all'avvio
- **WHEN** il Tutor riprende in carico in GOL un beneficiario la cui presa in carico è stata chiusa con la sua
  segnalazione ancora aperta in GOL
- **THEN** la segnalazione si collega alla presa in carico nuova e l'audit dell'avvio registra il suo numero

#### Scenario: Segnalazione di un altro progetto
- **WHEN** il Tutor riprende in carico in GOL un beneficiario con la sua segnalazione ancora aperta in POLIS
- **THEN** la segnalazione resta collegata alla presa in carico chiusa di POLIS

#### Scenario: Dalla segnalazione al tutoraggio
- **WHEN** il Call Center apre una segnalazione collegata
- **THEN** vede «Presa in carico collegata» con il Tutor e la data di avvio, che apre la scheda del beneficiario, senza
  il diario degli incontri

#### Scenario: Chiusura con la segnalazione aperta
- **WHEN** il Tutor chiude la presa in carico mentre la segnalazione collegata è nuova
- **THEN** la segnalazione prosegue, resta collegata e compare nelle prese in carico precedenti; il dettaglio dice anche
  la data di chiusura

#### Scenario: Correzione del progetto
- **WHEN** il Tutor prova a spostare la segnalazione collegata da GOL a POLIS
- **THEN** la correzione non si salva e la segnalazione resta in GOL, collegata alla presa in carico

### Requirement: Ente obbligatorio per la presa in carico
L'ente che ha in carico il beneficiario SHALL essere obbligatorio per la presa in carico (PO, 10/12). Se la scheda non
ce l'ha, chi prende in carico SHALL sceglierlo tra gli enti attivi nella finestra «Prendi in carico», e l'ente SHALL
entrare nella scheda del beneficiario; nell'audit della presa in carico SHALL comparire solo che è cambiato. Se la
scheda ce l'ha già, la finestra MUST NOT chiederlo. Finché la presa in carico è aperta, l'ente SHALL potersi cambiare ma
MUST NOT potersi togliere; se la scheda di un beneficiario in carico non ha l'ente (prese in carico nate dalle
segnalazioni), modificando la scheda l'ente SHALL essere obbligatorio.

#### Scenario: Ente mancante
- **WHEN** Mario Rossi prende in carico un beneficiario senza ente e non sceglie l'ente
- **THEN** la richiesta è rifiutata con l'errore sul campo dell'ente; scegliendo «Comune di Firenze» la presa in carico
  si apre e la scheda ha l'ente

#### Scenario: Ente già nella scheda
- **WHEN** il beneficiario ha già l'ente
- **THEN** la finestra non lo chiede e l'ente non cambia

#### Scenario: Ente durante la presa in carico
- **WHEN** il Tutor modifica la scheda di un beneficiario in carico e toglie l'ente, oppure lo cambia
- **THEN** togliendolo il campo segnala che l'ente non si può togliere e nulla è salvato; cambiandolo la scheda è
  salvata

#### Scenario: Ente mancante durante la presa in carico
- **WHEN** il Tutor modifica la scheda di un beneficiario in carico che non ha l'ente
- **THEN** il campo dell'ente è obbligatorio, con l'aiuto «Obbligatorio per la presa in carico.»; salvando senza
  sceglierlo il campo chiede «Scegli l'ente che lo ha in carico» e nulla è salvato; scegliendolo la scheda è salvata

### Requirement: Codice fiscale nella finestra «Prendi in carico»
Se il beneficiario non ha il codice fiscale (registrato prima di US-207), chi lo prende in carico dalla sua scheda SHALL
scriverlo nella finestra «Prendi in carico», come l'ente (PO, 10/12; US-208). Il codice SHALL essere controllato come
nella scheda del beneficiario, anche nell'unicità, ed entrare nella scheda insieme all'apertura della presa in carico;
se la presa in carico è rifiutata, il codice MUST NOT essere salvato. Nell'audit della presa in carico SHALL comparire
solo che il codice è cambiato. Se la scheda ha già il codice, la finestra MUST NOT chiederlo.

#### Scenario: Codice scritto nella finestra
- **WHEN** Mario Rossi prende in carico in GOL un beneficiario senza codice fiscale e scrive `RSSMRA85T10A562S`
- **THEN** la presa in carico si apre, la scheda ha il codice e l'audit registra `fiscalCode` solo come cambiato

#### Scenario: Codice di un altro beneficiario
- **WHEN** il codice scritto nella finestra è già di un altro beneficiario
- **THEN** il campo dice che il codice è già censito, senza dire chi lo segue, e nessuna presa in carico è aperta

#### Scenario: Codice già nella scheda
- **WHEN** il beneficiario ha già il codice fiscale
- **THEN** la finestra non lo chiede e il codice non cambia

### Requirement: Spostamento della presa in carico tra Tutor
L'ADMIN, in ogni progetto, e il Coordinatore, nei progetti che coordina, SHALL poter spostare dalla scheda del
beneficiario la sua presa in carico aperta a un altro Tutor attivo assegnato allo stesso progetto, il Coordinatore anche
a sé, con la data dello spostamento: oggi se non si cambia, MUST NOT essere futura né precedere l'avvio o l'ultimo
incontro del diario. La presa in carico SHALL chiudersi con l'esito «Spostato a un altro Tutor» in quella data e una
nuova SHALL partire sul nuovo Tutor dalla stessa data, nello stesso progetto, con il diario se ce l'aveva quella di
prima; vale anche senza diario. Le segnalazioni aperte collegate SHALL passare al nuovo Tutor e collegarsi alla nuova
presa in carico, con le tracce dello spostamento delle segnalazioni. Lo spostamento SHALL essere registrato nell'audit
del beneficiario con la presa in carico vecchia e nuova, i due Tutor e la data, e il nuovo Tutor SHALL ricevere un
avviso. Gli altri utenti, compreso il Tutor della presa in carico che non coordina il progetto, MUST NOT spostarla.

#### Scenario: Spostamento dalla scheda
- **WHEN** Lucia Verdi, Coordinatrice di GOL, sposta a Paolo Bianchi la presa in carico di Mario Rossi in GOL con la
  data di ieri
- **THEN** la presa in carico di Mario Rossi è chiusa ieri con «Spostato a un altro Tutor», Paolo Bianchi ha in carico
  il beneficiario da ieri, lo storico della scheda mostra la presa in carico di Mario Rossi, l'audit registra
  `TUTORING_TRANSFERRED` e Paolo Bianchi riceve l'avviso

#### Scenario: Con la segnalazione aperta
- **WHEN** il beneficiario ha una segnalazione aperta collegata alla presa in carico spostata
- **THEN** la segnalazione è di Paolo Bianchi, collegata alla nuova presa in carico, e la sua cronologia mostra «Passata
  a un altro Tutor»; le segnalazioni chiuse restano collegate alla presa in carico di prima

#### Scenario: Senza diario
- **WHEN** l'ADMIN sposta una presa in carico in un progetto con il tutoraggio spento
- **THEN** la presa in carico si chiude e riparte sul nuovo Tutor allo stesso modo, senza diario

#### Scenario: Data non valida
- **WHEN** chi sposta sceglie la data di domani, o una data prima dell'avvio o dell'ultimo incontro
- **THEN** la richiesta è rifiutata con l'errore sulla data e nulla cambia

#### Scenario: Tutor non valido
- **WHEN** il Tutor scelto è disattivato, non è assegnato al progetto o è già quello della presa in carico
- **THEN** la richiesta è rifiutata con l'errore sul Tutor e nulla cambia

#### Scenario: Chi non può spostare
- **WHEN** il Tutor della presa in carico che non coordina il progetto, un collega di GOL, il Coordinatore di un altro
  progetto o un operatore del Call Center prova a spostarla
- **THEN** la risposta è `403`, nulla cambia e nella scheda non c'è «Sposta a un altro Tutor»

#### Scenario: Presa in carico chiusa
- **WHEN** si prova a spostare una presa in carico già chiusa
- **THEN** la risposta è `409` e nulla cambia

