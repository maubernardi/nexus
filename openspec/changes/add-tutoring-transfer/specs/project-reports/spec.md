## MODIFIED Requirements

### Requirement: Esiti
«Esiti» SHALL contare le prese in carico del progetto chiuse nel periodo, in tutto e per esito («Concluso», «Abbandono»,
«Inserito al lavoro»), e i tirocini conclusi nel periodo secondo la fine effettiva, in tutto, con assunzione e senza. Le
percentuali SHALL essere sul totale del proprio gruppo. Contano i fatti avvenuti nel periodo, anche se la presa in
carico o il tirocinio erano cominciati prima. Le prese in carico chiuse con «Spostato a un altro Tutor» MUST NOT
contare: il percorso continua con il nuovo Tutor (US-1409).

#### Scenario: Chiusura nel periodo
- **WHEN** una presa in carico avviata a ottobre si chiude il 10 dicembre come «Inserito al lavoro», e «Dal» è il 1°
  dicembre
- **THEN** conta nel report del 10 dicembre, non in quello del 9

#### Scenario: Tirocinio con assunzione
- **WHEN** nel periodo si concludono quattro tirocini e uno porta all'assunzione
- **THEN** «Con assunzione» riporta 1 e 25%, «Senza assunzione» 3 e 75%

#### Scenario: Spostamento
- **WHEN** nel periodo una presa in carico è spostata a un altro Tutor e un'altra si chiude come «Concluso»
- **THEN** «Prese in carico chiuse» riporta 1, «Concluso» 1 e 100%
