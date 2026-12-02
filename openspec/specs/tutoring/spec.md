# tutoring Specification

## Purpose
Il tutoraggio (E14): nei progetti che lo prevedono il Tutor segue nel tempo un beneficiario, anche registrato da altri,
con un solo tutoraggio aperto alla volta per beneficiario (US-1403).

## Requirements
### Requirement: Avvio del tutoraggio
Un Tutor SHALL poter avviare il tutoraggio di un beneficiario in uno dei suoi progetti con il tutoraggio acceso, dalla
scheda del beneficiario. L'avvio MUST richiedere il codice fiscale del beneficiario e MUST essere rifiutato per un
beneficiario anonimizzato, per un progetto senza il tutoraggio o per un progetto a cui il Tutor non è assegnato. Ogni
avvio SHALL creare un tutoraggio nuovo, con il Tutor, il progetto e l'istante di avvio: un tutoraggio chiuso MUST NOT
riaprirsi. L'avvio SHALL essere registrato nell'audit del beneficiario, senza dati personali.

#### Scenario: Avvio dalla scheda
- **WHEN** Mario Rossi, Tutor di GOL con il tutoraggio acceso, avvia il tutoraggio di un suo beneficiario in GOL
- **THEN** il tutoraggio è aperto con Mario Rossi in GOL e l'audit del beneficiario registra `TUTORING_STARTED` con il
  progetto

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

