## MODIFIED Requirements

### Requirement: Invio della segnalazione
Il sistema SHALL permettere al solo Tutor di inviare una segnalazione normale indicando un proprio beneficiario, o uno
di cui segue il tutoraggio aperto (Q14, US-1407), un progetto a cui è assegnato e una tipologia di mansione attiva del
catalogo. Il ticket SHALL nascere di tipo `NORMAL`, senza fast-track, in stato `NUOVA`, con un numero progressivo, e con
la creazione registrata nella cronologia. Il beneficiario in tutoraggio con un altro Tutor MUST NOT ricevere la
segnalazione, normale o dalla bacheca (Q21): l'errore sul campo `beneficiaryId` SHALL dire, come all'avvio del
tutoraggio, il Tutor a chi è dello stesso progetto e altrimenti il solo progetto; nel modulo il beneficiario SHALL
restare nell'elenco con il motivo, senza potersi scegliere.

#### Scenario: Segnalazione riuscita
- **WHEN** il Tutor invia una segnalazione valida
- **THEN** la risposta è `201` con il ticket in stato `NUOVA` e il suo numero, e il ticket compare tra quelli da lavorare
  del Call Center

#### Scenario: Progetto non assegnato
- **WHEN** il Tutor indica un progetto a cui non è assegnato, o disattivato
- **THEN** la risposta è `400` con un errore sul campo `projectId` e nessun ticket viene creato

#### Scenario: Beneficiario di un altro tutor
- **WHEN** il Tutor indica un beneficiario inesistente, o di cui non è proprietario né segue il tutoraggio aperto
- **THEN** la risposta è `400` con un errore sul campo `beneficiaryId`, senza rivelare se il beneficiario esiste

#### Scenario: Ruolo non Tutor
- **WHEN** un operatore Call Center o un ADMIN invia una segnalazione
- **THEN** la risposta è `403`

#### Scenario: Beneficiario in tutoraggio con un altro Tutor
- **WHEN** il proprietario di un beneficiario in tutoraggio con Mario Rossi in GOL, suo progetto, gli invia una
  segnalazione in POLIS
- **THEN** la risposta è `400` con «In tutoraggio con Mario Rossi» sul campo `beneficiaryId`, nessun ticket viene creato
  e nel modulo il beneficiario risulta «in tutoraggio con Mario Rossi», non selezionabile

#### Scenario: Tutor del tutoraggio aperto
- **WHEN** il Tutor del tutoraggio aperto invia la segnalazione di un beneficiario registrato da un collega
- **THEN** la risposta è `201` e la segnalazione è sua
