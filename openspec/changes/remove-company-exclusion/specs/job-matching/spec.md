## ADDED Requirements

### Requirement: Rimozione dell'esclusione di un'azienda
Il Call Center e l'ADMIN SHALL poter togliere l'esclusione di un'azienda per una segnalazione presa in carico, in
lavorazione o riaperta, indicando un motivo obbligatorio, anche quando l'esclusione è nata dal rifiuto della proposta.
L'azienda SHALL tornare tra le mansioni compatibili della segnalazione e si SHALL poter escludere di nuovo.
L'esclusione tolta MUST NOT sparire: il dettaglio SHALL elencarla tra le esclusioni tolte, con il motivo
dell'esclusione e quello della rimozione, autore e data; la cronologia e lo storico dell'azienda SHALL registrare la
rimozione con il motivo.

#### Scenario: Rimozione
- **WHEN** l'operatore toglie l'esclusione di Alfa Logistica con il motivo "Ha ripreso ad assumere"
- **THEN** le mansioni di Alfa Logistica tornano tra le compatibili, Alfa Logistica compare tra le esclusioni tolte
  con i due motivi, e la cronologia registra «Esclusione tolta»

#### Scenario: Esclusione dal rifiuto della proposta
- **WHEN** l'operatore toglie l'esclusione nata dal rifiuto della proposta da parte del Tutor
- **THEN** l'azienda torna tra le compatibili come per ogni altra esclusione

#### Scenario: Nuova esclusione dopo la rimozione
- **WHEN** l'operatore esclude di nuovo un'azienda di cui aveva tolto l'esclusione
- **THEN** l'azienda è di nuovo esclusa e l'esclusione tolta resta nell'elenco delle tolte

#### Scenario: Motivo mancante o esclusione già tolta
- **WHEN** l'operatore non indica il motivo, o l'esclusione è già stata tolta da un collega
- **THEN** il sistema chiede il motivo, oppure risponde `409`

#### Scenario: Stato o ruolo non ammessi
- **WHEN** la segnalazione non è presa in carico o non è in lavorazione né riaperta, oppure chi toglie l'esclusione è
  un Tutor
- **THEN** la risposta è rispettivamente `409` e `403`
