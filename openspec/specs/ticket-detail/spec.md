# ticket-detail Specification

## Purpose
Dettaglio di una segnalazione con la sua cronologia, per tutti i ruoli che possono vederla.
## Requirements
### Requirement: Dettaglio della segnalazione
Il sistema SHALL mostrare il dettaglio di una segnalazione (dati, eventuale proposta, cronologia) a Call Center e ADMIN
per ogni segnalazione, e al Tutor per le proprie e per quelle dei progetti a cui è assegnato; per le altre SHALL
rispondere `404`. Per Call Center e ADMIN il dettaglio include la lavorazione.

#### Scenario: Tutor e segnalazione del collega di progetto
- **WHEN** un Tutor apre una segnalazione di un collega dello stesso progetto
- **THEN** vede dati e cronologia in sola lettura, senza ricerca né azioni del Call Center

#### Scenario: Altro progetto
- **WHEN** un Tutor apre una segnalazione di un progetto a cui non è assegnato
- **THEN** la risposta è `404`

#### Scenario: Vecchio indirizzo
- **WHEN** si apre `/lavorazioni/:id`
- **THEN** si arriva a `/segnalazioni/:id`

### Requirement: Cronologia
La cronologia SHALL elencare, dalla più vecchia, ogni evento della segnalazione con data, autore (nome e cognome) con
i ruoli con cui ha agito, azione, eventuale cambio di stato in testo, dettaglio e nota. Gli eventi senza ruoli
registrati SHALL mostrare il solo nome.

#### Scenario: Dall'invio alla proposta
- **WHEN** una segnalazione è stata inviata, presa in carico e proposta a un'azienda
- **THEN** la cronologia mostra "Segnalazione inviata", "Presa in carico" con l'operatore e "Proposta all'azienda" con
  «mansione» presso azienda, ciascuna con autore e data

#### Scenario: Segnalazione precedente all'audit
- **WHEN** una segnalazione è nata prima dell'audit
- **THEN** la cronologia include anche i cambi di stato registrati solo nello storico

#### Scenario: Ruolo accanto al nome
- **WHEN** Mario Rossi, Tutor e Operatore, ha preso in carico la segnalazione
- **THEN** la cronologia mostra «Mario Rossi (Operatore)»; gli eventi registrati prima mostrano il solo nome

### Requirement: Collegamento alla scheda del beneficiario
Nel dettaglio della segnalazione il nome del beneficiario SHALL aprire la sua scheda, con un nome accessibile che
comincia con il testo visibile; arrivando dalla segnalazione, la scheda SHALL offrire il ritorno alla segnalazione.
La visibilità della scheda segue le regole del beneficiario, verificate dall'API.

#### Scenario: Dalla segnalazione alla scheda e ritorno
- **WHEN** un operatore apre il beneficiario dal dettaglio della segnalazione n. 24
- **THEN** vede la scheda del beneficiario e il link "Torna alla segnalazione n. 24" riporta al dettaglio

### Requirement: Correzione della sede di competenza
Il dettaglio della segnalazione SHALL mostrare la sede di competenza. Dopo la creazione il Tutor MUST NOT cambiarla;
l'ADMIN e il Coordinatore del progetto della segnalazione SHALL poterla correggere con una sede attiva del progetto.
Ogni correzione SHALL essere nell'audit della segnalazione, con la sede prima e dopo.

#### Scenario: Correzione del Coordinatore
- **WHEN** il Coordinatore di GOL corregge la sede di una segnalazione di GOL
- **THEN** la sede è cambiata e la cronologia della segnalazione mostra la correzione

#### Scenario: Tutor non coordinatore
- **WHEN** il Tutor della segnalazione prova a cambiare la sede
- **THEN** la risposta è `403`

#### Scenario: Progetto senza sedi attive
- **WHEN** l'ADMIN apre una segnalazione di un progetto senza sedi attive
- **THEN** il dettaglio mostra «Non indicata» e non propone la correzione

