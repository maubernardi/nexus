## ADDED Requirements

### Requirement: Avviso dello spostamento della presa in carico
Quando una presa in carico è spostata dalla scheda (US-1409), il nuovo Tutor SHALL ricevere l'avviso nell'app e per
email, con il progetto e la data dello spostamento e il collegamento alla scheda del beneficiario, mai il suo nome. I
testi SHALL essere tra i «Testi dei messaggi» modificabili dall'ADMIN, con i predefiniti e i segnaposto `{progetto}` e
`{data}`. L'email SHALL avere l'oggetto «PORTALE NEXUS - Presa in carico - …» e la firma «Portale Nexus». Chi si sposta
la presa in carico da solo MUST NOT ricevere l'avviso.

#### Scenario: Avviso nell'app
- **WHEN** il Coordinatore di GOL sposta a Paolo Bianchi una presa in carico
- **THEN** Paolo Bianchi riceve l'avviso con GOL e la data, che apre la scheda del beneficiario

#### Scenario: Email
- **WHEN** parte l'avviso dello spostamento
- **THEN** l'email ha l'oggetto «PORTALE NEXUS - Presa in carico - Beneficiario affidato a te», il collegamento alla
  scheda, la firma «Portale Nexus» e nessun nome del beneficiario

#### Scenario: Il Coordinatore a sé
- **WHEN** il Coordinatore sposta una presa in carico a sé
- **THEN** nessun avviso
