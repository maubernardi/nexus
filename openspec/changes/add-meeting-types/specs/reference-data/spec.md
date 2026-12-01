## ADDED Requirements

### Requirement: Tipologie di incontro
L'ADMIN SHALL gestire nella pagina «Cataloghi» il catalogo delle tipologie di incontro, come gli altri cataloghi: nome,
attiva o no; le voci si aggiungono, si rinominano e si disattivano, mai si cancellano. Il catalogo SHALL contenere fin
dall'inizio la tipologia «Pregresso», che riassume gli incontri fatti prima di NEXUS e che SHALL NOT essere disattivata.
Nessuna tipologia SHALL avere una durata.

#### Scenario: Pregresso fin dall'inizio
- **WHEN** l'ADMIN apre il catalogo delle tipologie di incontro dopo l'aggiornamento
- **THEN** il catalogo contiene «Pregresso», attiva

#### Scenario: Nuova tipologia
- **WHEN** l'ADMIN aggiunge la tipologia «Orientamento»
- **THEN** «Orientamento» è nel catalogo, attiva, e l'audit registra la creazione

#### Scenario: Pregresso non si disattiva
- **WHEN** l'ADMIN prova a disattivare «Pregresso»
- **THEN** riceve un rifiuto che spiega che «Pregresso» c'è sempre nei progetti con il tutoraggio

#### Scenario: Altri ruoli
- **WHEN** un Tutor o un operatore del Call Center prova a leggere o cambiare il catalogo
- **THEN** riceve un rifiuto

### Requirement: Tipologie di incontro per progetto
L'ADMIN SHALL scegliere nella pagina «Cataloghi», per ogni progetto con il tutoraggio acceso, le tipologie di incontro
ammesse. «Pregresso» SHALL essere sempre tra le tipologie di ogni progetto, senza bisogno di sceglierla, e SHALL NOT
essere tolta. Si SHALL aggiungere solo tipologie attive; quelle già scelte SHALL restare anche se nel frattempo
disattivate. Ogni cambio SHALL essere nell'audit del progetto con prima e dopo. Solo l'ADMIN MAY cambiarle.

#### Scenario: Progetto senza tipologie scelte
- **WHEN** l'ADMIN accende il tutoraggio di un progetto e apre le sue tipologie di incontro
- **THEN** il progetto ha solo «Pregresso»

#### Scenario: Tipologie scelte
- **WHEN** l'ADMIN sceglie per GOL le tipologie A3, B3 e B4
- **THEN** GOL ha «Pregresso», A3, B3 e B4, e l'audit del progetto registra le tipologie prima e dopo

#### Scenario: Tipologia disattivata
- **WHEN** l'ADMIN disattiva B4, già scelta per GOL, e poi prova ad aggiungerla a un altro progetto
- **THEN** B4 resta tra le tipologie di GOL, mentre l'aggiunta all'altro progetto è rifiutata

#### Scenario: Solo i progetti con il tutoraggio
- **WHEN** l'ADMIN apre la sezione delle tipologie per progetto e nessun progetto ha il tutoraggio acceso
- **THEN** la sezione lo dice e rimanda alle funzionalità dei progetti

#### Scenario: Altri ruoli
- **WHEN** un Tutor o un operatore del Call Center prova a cambiare le tipologie di un progetto
- **THEN** riceve un rifiuto
