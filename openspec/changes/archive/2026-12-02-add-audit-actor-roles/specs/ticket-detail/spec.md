## MODIFIED Requirements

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
