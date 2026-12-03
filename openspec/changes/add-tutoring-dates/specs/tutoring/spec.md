## MODIFIED Requirements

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
