## ADDED Requirements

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

## MODIFIED Requirements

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
