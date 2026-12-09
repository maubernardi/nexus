# tutoring Specification

## Purpose
Il tutoraggio (E14): nei progetti che lo prevedono il Tutor segue nel tempo un beneficiario, anche registrato da altri,
con un solo tutoraggio aperto alla volta per beneficiario (US-1403); ne scrive il diario degli incontri (US-1404), li
ritrova in «I miei tutoraggi» (US-1408), li chiude con un esito (US-1405) e nella scheda ne vede lo storico (US-1406).
Le date di avvio e di chiusura le sceglie chi avvia o chiude il tutoraggio (PO, 03/12). Nei progetti con tutoraggio e
segnalazioni la segnalazione del Tutor del tutoraggio aperto resta collegata al tutoraggio, e un altro Tutor non segnala
il beneficiario in tutoraggio (US-1407).
## Requirements
### Requirement: Avvio del tutoraggio
Un Tutor SHALL poter avviare il tutoraggio di un beneficiario in uno dei suoi progetti con il tutoraggio acceso, dalla
scheda del beneficiario. L'avvio MUST richiedere il codice fiscale del beneficiario e MUST essere rifiutato per un
beneficiario anonimizzato, per un progetto senza il tutoraggio o per un progetto a cui il Tutor non è assegnato. Ogni
avvio SHALL creare un tutoraggio nuovo, con il Tutor, il progetto e la data di avvio scelta da chi avvia: un tutoraggio
chiuso MUST NOT riaprirsi. La data di avvio MUST NOT essere futura, in ora italiana, né precedere la chiusura del
tutoraggio precedente dello stesso beneficiario. L'avvio SHALL essere registrato nell'audit del beneficiario, con la
data e senza dati personali.

#### Scenario: Avvio dalla scheda
- **WHEN** Mario Rossi, Tutor di GOL con il tutoraggio acceso, avvia il tutoraggio di un suo beneficiario in GOL
- **THEN** il tutoraggio è aperto con Mario Rossi in GOL e l'audit del beneficiario registra `TUTORING_STARTED` con il
  progetto

#### Scenario: Data di avvio
- **WHEN** il Tutor avvia il tutoraggio con la data di due mesi fa, oppure con quella di domani, oppure prima della
  chiusura del tutoraggio precedente
- **THEN** con due mesi fa il tutoraggio parte da quella data; negli altri casi la richiesta è rifiutata con l'errore
  sulla data

#### Scenario: Progetto senza tutoraggio
- **WHEN** il Tutor prova ad avviare il tutoraggio in un progetto con il tutoraggio spento, o in un progetto non suo
- **THEN** la richiesta è rifiutata e nessun tutoraggio è creato

#### Scenario: Senza codice fiscale
- **WHEN** il beneficiario non ha il codice fiscale
- **THEN** la scheda dice che per avviare il tutoraggio serve il codice fiscale e l'avvio non è possibile

#### Scenario: Beneficiario anonimizzato
- **WHEN** il Tutor prova ad avviare il tutoraggio di un beneficiario anonimizzato
- **THEN** la richiesta è rifiutata

#### Scenario: Solo il Tutor
- **WHEN** un operatore del Call Center o l'ADMIN senza il ruolo Tutor prova ad avviare un tutoraggio
- **THEN** la risposta è `403`

### Requirement: Ricerca per codice fiscale
Un Tutor SHALL poter trovare un beneficiario seguito da altri solo con il codice fiscale esatto, senza poter sfogliare
l'elenco dei beneficiari di altri. Il risultato SHALL mostrare nome, cognome e anno di nascita, per riconoscere la
persona, e se il tutoraggio si può avviare; da lì il Tutor SHALL poter avviare il tutoraggio. Il codice fiscale MUST
viaggiare nel corpo della richiesta, mai nell'URL.

#### Scenario: Codice esatto
- **WHEN** un Tutor di GOL cerca il codice fiscale esatto di un beneficiario di un collega di POLIS
- **THEN** vede nome, cognome e anno di nascita e il pulsante «Avvia il tutoraggio»

#### Scenario: Codice non registrato
- **WHEN** il Tutor cerca un codice fiscale valido che nessun beneficiario ha
- **THEN** il risultato dice che nessun beneficiario ha quel codice fiscale

#### Scenario: Codice parziale o non valido
- **WHEN** il Tutor cerca una parte del codice fiscale, o un testo che non è un codice fiscale
- **THEN** la richiesta è rifiutata con l'errore sul campo, senza cercare

### Requirement: Un solo tutoraggio aperto
Un beneficiario SHALL avere al massimo un tutoraggio aperto, anche nel database. L'avvio MUST essere bloccato se il
beneficiario è già in tutoraggio o ha una segnalazione aperta di un altro Tutor. Il Tutor della segnalazione SHALL
poterlo avviare: sullo stesso Tutor segnalazione e tutoraggio convivono, e la segnalazione prosegue. L'avviso SHALL dire
il nome del Tutor se il tutoraggio o la segnalazione sono in un progetto del Tutor che prova ad avviare, e solo il nome
del progetto negli altri casi.

#### Scenario: In tutoraggio nello stesso progetto
- **WHEN** un Tutor di GOL prova ad avviare il tutoraggio di un beneficiario in tutoraggio con Mario Rossi in GOL
- **THEN** l'avvio è bloccato con l'avviso «In tutoraggio con Mario Rossi»

#### Scenario: In tutoraggio in un altro progetto
- **WHEN** un Tutor di GOL prova ad avviare il tutoraggio di un beneficiario in tutoraggio in POLIS
- **THEN** l'avvio è bloccato con l'avviso che indica solo il progetto POLIS, senza il nome del Tutor

#### Scenario: Segnalazione aperta
- **WHEN** il beneficiario ha una segnalazione aperta di un altro Tutor
- **THEN** l'avvio è bloccato; l'avviso dice il Tutor della segnalazione se è in un progetto del Tutor, altrimenti solo
  il progetto

#### Scenario: Segnalazione aperta propria
- **WHEN** Mario Rossi avvia il tutoraggio di un beneficiario con una sua segnalazione aperta
- **THEN** il tutoraggio si avvia e la segnalazione resta aperta

#### Scenario: Due avvii insieme
- **WHEN** due Tutor avviano nello stesso istante il tutoraggio dello stesso beneficiario
- **THEN** il vincolo `uq_tutoring_open_beneficiary` del database lascia aperto un solo tutoraggio

### Requirement: Tutoraggio nella scheda del beneficiario
La scheda del beneficiario SHALL mostrare una sezione «Tutoraggio»: il tutoraggio in corso con progetto e data di avvio,
e il nome del Tutor a chi è dello stesso progetto, al Call Center e all'ADMIN; altrimenti, per un Tutor, il pulsante
«Avvia il tutoraggio» oppure il motivo per cui non si avvia. Con più progetti con il tutoraggio, il Tutor SHALL
scegliere il progetto prima di confermare.

#### Scenario: Tutoraggio in corso
- **WHEN** il proprietario apre la scheda di un suo beneficiario in tutoraggio con un collega di GOL, il suo progetto
- **THEN** la sezione dice «In tutoraggio con» il collega, il progetto e la data di avvio

#### Scenario: Scelta del progetto
- **WHEN** un Tutor di GOL e POLIS, entrambi con il tutoraggio, preme «Avvia il tutoraggio»
- **THEN** sceglie il progetto e conferma; con un solo progetto conferma soltanto

### Requirement: I miei tutoraggi
Un Tutor SHALL vedere l'elenco dei suoi tutoraggi aperti, con beneficiario, progetto e data di avvio, in ordine di
cognome e nome; dal nome SHALL aprirsi la scheda del beneficiario. Il Coordinatore di un progetto SHALL vedere anche i
tutoraggi aperti dei Tutor di quel progetto, con il nome del Tutor. L'elenco SHALL avere la ricerca per nome e cognome,
il filtro per progetto e le pagine come l'elenco delle aziende. I tutoraggi chiusi MUST NOT comparire. Solo il Tutor
SHALL poter chiedere l'elenco.

#### Scenario: I tutoraggi del Tutor
- **WHEN** Mario Rossi, Tutor di GOL, apre «I miei tutoraggi» con due tutoraggi aperti e uno chiuso
- **THEN** vede i due tutoraggi aperti, in ordine di cognome, con progetto e data di avvio

#### Scenario: Il Coordinatore
- **WHEN** Mario Rossi coordina GOL e Lucia Verdi ha un tutoraggio aperto in GOL e uno in POLIS
- **THEN** in «I miei tutoraggi» Mario Rossi vede anche quello di Lucia Verdi in GOL, con il suo nome, e non quello in
  POLIS

#### Scenario: Ricerca e filtro
- **WHEN** il Tutor cerca «santis nicolo» e sceglie il progetto GOL
- **THEN** vede solo i tutoraggi di GOL con un beneficiario che si chiama Nicolò De Santis

#### Scenario: Pagine
- **WHEN** il Tutor ha 11 tutoraggi aperti e sceglie 10 righe per pagina
- **THEN** la prima pagina ne mostra 10 e la seconda uno; un numero di righe diverso da 10, 25, 50 e 100 è rifiutato

#### Scenario: Solo il Tutor
- **WHEN** un operatore del Call Center o l'ADMIN senza il ruolo Tutor chiede l'elenco
- **THEN** la risposta è `403`

### Requirement: Diario degli incontri
Il Tutor del tutoraggio SHALL registrare gli incontri con il beneficiario finché il tutoraggio è aperto: data, tipologia
e note, tutte obbligatorie. La data MUST NOT essere futura, in ora italiana; la tipologia MUST essere tra quelle attive
del progetto del tutoraggio o «Pregresso». Un incontro SHALL potersi correggere finché il tutoraggio è aperto e MUST NOT
potersi cancellare. Le note SHALL vederle solo il Tutor del tutoraggio e il Coordinatore del progetto; gli altri Tutor
del progetto SHALL vedere date e tipologie; gli altri utenti MUST NOT vedere il diario, tranne quello di un tutoraggio
chiuso: date e tipologie SHALL vederle anche i Tutor che vedono la scheda del beneficiario, di qualsiasi progetto.
L'aggiunta e la correzione SHALL essere nell'audit del beneficiario senza il testo delle note. In «I miei tutoraggi»
SHALL comparire la data dell'ultimo incontro e il numero di incontri.

#### Scenario: Registrazione
- **WHEN** Mario Rossi registra nel suo tutoraggio in GOL un incontro di ieri, tipologia A3, con le note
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
- **WHEN** il tutoraggio è chiuso
- **THEN** il diario si legge ma non si aggiunge né si corregge nulla

#### Scenario: Colleghi e Coordinatore
- **WHEN** Lucia Verdi, Tutor di GOL, apre il diario del tutoraggio di Mario Rossi in GOL
- **THEN** vede date e tipologie senza le note; se coordina GOL vede anche le note, senza poter scrivere

#### Scenario: Chi non è del progetto
- **WHEN** un Tutor di un altro progetto, un operatore del Call Center o l'ADMIN chiede il diario di un tutoraggio
  aperto
- **THEN** la risposta è `404` per il Tutor e `403` per gli altri, e nella scheda non c'è il diario

#### Scenario: Tutoraggio chiuso di un altro progetto
- **WHEN** Mario Rossi, che segue ora in GOL un beneficiario seguito prima da Lucia Verdi in POLIS, apre il diario di
  quel tutoraggio chiuso
- **THEN** vede date e tipologie degli incontri e il nome di Lucia Verdi, senza le note e senza poter scrivere

#### Scenario: Ultimo incontro nei miei tutoraggi
- **WHEN** il Tutor ha registrato due incontri, l'ultimo ieri
- **THEN** in «I miei tutoraggi» il tutoraggio ha come ultimo incontro ieri e 2 incontri

### Requirement: Chiusura del tutoraggio
Il Tutor del tutoraggio o il Coordinatore del progetto SHALL poter chiudere un tutoraggio aperto con un esito
obbligatorio, uguale per tutti i progetti: Concluso, Abbandono, Inserito al lavoro, e con la data di chiusura scelta da
chi chiude, che MUST NOT essere futura né precedere l'avvio o l'ultimo incontro del diario. Gli altri utenti MUST NOT
poterlo chiudere. Un tutoraggio chiuso MUST NOT riaprirsi né richiudersi; il suo diario MUST NOT cambiare. Dopo la
chiusura la scheda SHALL tornare al proprietario e il beneficiario SHALL potersi avviare a un nuovo tutoraggio. La
chiusura SHALL essere possibile anche con una segnalazione aperta e SHALL essere registrata nell'audit del beneficiario
con l'esito. Il database MUST avere l'esito se e solo se il tutoraggio è chiuso.

#### Scenario: Chiusura del Tutor
- **WHEN** Mario Rossi chiude il suo tutoraggio con l'esito «Inserito al lavoro»
- **THEN** il tutoraggio è chiuso con l'esito, l'audit registra `TUTORING_CLOSED`, il beneficiario esce da «I miei
  tutoraggi» e la scheda torna al proprietario, che può avviarne un nuovo tutoraggio

#### Scenario: Data di chiusura
- **WHEN** il Tutor chiude con la data di domani, o con una data prima dell'avvio o dell'ultimo incontro
- **THEN** la richiesta è rifiutata con l'errore sulla data; con il giorno dell'ultimo incontro il tutoraggio è chiuso
  in quella data

#### Scenario: Chiusura del Coordinatore
- **WHEN** Lucia Verdi, Coordinatrice di GOL, chiude il tutoraggio di Mario Rossi in GOL con l'esito «Abbandono»
- **THEN** il tutoraggio è chiuso con l'esito «Abbandono»

#### Scenario: Chi non può chiudere
- **WHEN** un collega di GOL che non coordina, un operatore del Call Center o l'ADMIN prova a chiudere il tutoraggio
- **THEN** la risposta è `403`, il tutoraggio resta aperto e nella scheda non c'è «Chiudi il tutoraggio»

#### Scenario: Esito mancante o tutoraggio già chiuso
- **WHEN** il Tutor chiude senza esito, o chiude un tutoraggio già chiuso
- **THEN** la richiesta è rifiutata: senza esito con l'errore sul campo, già chiuso con `409`

#### Scenario: Con una segnalazione aperta
- **WHEN** il Tutor chiude il tutoraggio di un beneficiario con una sua segnalazione aperta
- **THEN** il tutoraggio è chiuso e la segnalazione resta aperta

### Requirement: Storico dei tutoraggi
La scheda del beneficiario SHALL elencare i suoi tutoraggi chiusi, dal più recente, con progetto, Tutor, date di avvio e
di chiusura ed esito, anche di altri progetti, a chi vede la scheda. Dal tutoraggio SHALL aprirsi il suo diario in sola
lettura per i Tutor; il Call Center e l'ADMIN SHALL vedere l'elenco senza gli incontri. La ricerca per codice fiscale
MUST NOT mostrare lo storico.

#### Scenario: Il nuovo Tutor
- **WHEN** Mario Rossi apre la scheda di un beneficiario seguito prima da Lucia Verdi in POLIS e poi in GOL
- **THEN** vede prima il tutoraggio di GOL e poi quello di POLIS, con Lucia Verdi, le date e l'esito, e ne apre il
  diario in sola lettura

#### Scenario: Call Center e ADMIN
- **WHEN** un operatore del Call Center o l'ADMIN apre la scheda
- **THEN** vede i tutoraggi precedenti con progetto, Tutor, date ed esito, senza gli incontri

#### Scenario: Ricerca per codice fiscale
- **WHEN** un Tutor cerca il beneficiario con il codice fiscale
- **THEN** il risultato non ha lo storico dei tutoraggi

### Requirement: Segnalazione collegata al tutoraggio
Tutoraggio e segnalazioni SHALL restare due circuiti distinti, collegabili quando il progetto ha entrambe le
funzionalità. La segnalazione inviata dal Tutor del tutoraggio aperto nello stesso progetto SHALL nascere collegata al
tutoraggio; dalla sezione «Tutoraggio» della scheda il suo Tutor SHALL poterla inserire con «Inserisci una
segnalazione», con il beneficiario e il progetto già scelti, finché il progetto è attivo, suo e con le segnalazioni
accese e il beneficiario non ha un'altra segnalazione aperta. Se il Tutor avvia il tutoraggio con una sua segnalazione
aperta nello stesso progetto, la segnalazione SHALL collegarsi da sola; quella di un altro progetto MUST NOT collegarsi.
Il collegamento MUST valere solo per lo stesso beneficiario e lo stesso progetto: se il Tutor corregge il progetto della
segnalazione, il collegamento SHALL seguire il progetto.

Il collegamento SHALL vedersi dai due lati: nella scheda le segnalazioni collegate del tutoraggio aperto e di quelli
chiusi, con numero e stato, a chi vede la segnalazione; nel dettaglio della segnalazione il tutoraggio collegato, con
Tutor e date, che apre la scheda del beneficiario. Il Call Center SHALL vedere la segnalazione e il collegamento, non il
diario degli incontri. Il tutoraggio SHALL chiudersi anche con la segnalazione collegata aperta, che prosegue e resta
collegata (Q16). L'invio e l'avvio SHALL registrare il collegamento nell'audit.

#### Scenario: Invio dal tutoraggio
- **WHEN** Mario Rossi, Tutor del tutoraggio aperto in GOL di un beneficiario registrato da un collega, preme «Inserisci
  una segnalazione» e la invia
- **THEN** la segnalazione è di Mario Rossi in GOL, collegata al tutoraggio, e nella scheda compare con il suo numero;
  «Inserisci una segnalazione» non compare più finché resta aperta

#### Scenario: Segnalazione aperta all'avvio
- **WHEN** il Tutor avvia il tutoraggio in GOL con una sua segnalazione aperta in GOL
- **THEN** la segnalazione si collega al tutoraggio e l'audit dell'avvio registra il suo numero

#### Scenario: Segnalazione di un altro progetto
- **WHEN** il Tutor avvia il tutoraggio in GOL con una sua segnalazione aperta in POLIS
- **THEN** la segnalazione non si collega

#### Scenario: Dalla segnalazione al tutoraggio
- **WHEN** il Call Center apre una segnalazione collegata
- **THEN** vede «Tutoraggio collegato» con il Tutor e la data di avvio, che apre la scheda del beneficiario, senza il
  diario degli incontri

#### Scenario: Chiusura con la segnalazione aperta
- **WHEN** il Tutor chiude il tutoraggio mentre la segnalazione collegata è nuova
- **THEN** la segnalazione prosegue, resta collegata e compare nei tutoraggi precedenti; il dettaglio dice anche la data
  di chiusura

#### Scenario: Correzione del progetto
- **WHEN** il Tutor sposta la segnalazione collegata da GOL a POLIS, dove il beneficiario non è in tutoraggio con lui
- **THEN** la segnalazione non è più collegata; riportata in GOL, si collega di nuovo

