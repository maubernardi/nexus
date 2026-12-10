## MODIFIED Requirements

### Requirement: Home delle segnalazioni
La pagina iniziale di Tutor, Call Center e ADMIN SHALL essere l'elenco delle segnalazioni, con viste per ruolo, filtri
per stato e progetto riportati nell'indirizzo, numero di risultati annunciato e stato indicato in testo.

#### Scenario: Tutor
- **WHEN** un Tutor apre l'applicazione
- **THEN** vede "Le mie segnalazioni" (le proprie, dalla più recente), può passare a "Del mio progetto" e trova
  "Nuova segnalazione"

#### Scenario: Call Center
- **WHEN** un operatore apre l'applicazione
- **THEN** vede "Da acquisire" e può passare a "Acquisite da me" e a "Tutte", dove compare l'operatore che ha acquisito
  ciascuna segnalazione

#### Scenario: Vecchi indirizzi
- **WHEN** si apre `/coda` o `/lavorazioni`
- **THEN** si arriva rispettivamente alle viste "Da acquisire" e "Acquisite da me"

### Requirement: Segnalazioni del proprio progetto
Il Tutor SHALL vedere, in sola lettura e complete, le segnalazioni dei progetti a cui è assegnato, anche dei colleghi, e
SHALL NOT vedere segnalazioni di altri progetti.

#### Scenario: Collega dello stesso progetto
- **WHEN** un collega dello stesso progetto ha inviato una segnalazione
- **THEN** il Tutor la vede in "Del mio progetto", con nome e cognome del beneficiario e il tutor che l'ha inviata

#### Scenario: Altro progetto
- **WHEN** una segnalazione appartiene a un progetto a cui il Tutor non è assegnato
- **THEN** non compare in nessuna sua vista

#### Scenario: Vista di un altro ruolo
- **WHEN** un Tutor chiede la vista "Da acquisire" all'API
- **THEN** la risposta è `400`

### Requirement: Riaperte in cima
Nella vista "Acquisite da me" le segnalazioni `RIAPERTO` SHALL comparire per prime, con lo stato evidenziato in testo,
seguite dalle altre dalla più vecchia.

#### Scenario: Riaperta in cima
- **WHEN** una segnalazione dell'operatore viene riaperta
- **THEN** compare in cima a "Acquisite da me" con lo stato "Riaperto" evidenziato
