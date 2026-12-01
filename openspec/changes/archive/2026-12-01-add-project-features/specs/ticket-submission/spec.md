## ADDED Requirements

### Requirement: Segnalazioni solo nei progetti che le hanno accese
Una segnalazione SHALL nascere solo in un progetto con le segnalazioni accese (US-1401): la segnalazione nuova, la
candidatura dalla bacheca e la correzione del progetto MUST essere rifiutate verso un progetto con le segnalazioni
spente, con il campo del progetto indicato. Il modulo SHALL proporre solo i progetti del Tutor con le segnalazioni accese.
Le segnalazioni già aperte in un progetto che le spegne SHALL proseguire fino alla fine.

#### Scenario: Segnalazione nuova
- **WHEN** il Tutor invia una segnalazione in un suo progetto con le segnalazioni spente
- **THEN** la segnalazione non si salva e il campo del progetto dice che nel progetto le segnalazioni non sono attive

#### Scenario: Progetti nel modulo
- **WHEN** il Tutor apre il modulo della segnalazione e uno dei suoi progetti ha le segnalazioni spente
- **THEN** quel progetto non è tra le scelte

#### Scenario: Candidatura dalla bacheca
- **WHEN** il Tutor candida un beneficiario a un annuncio riservato a un progetto con le segnalazioni spente
- **THEN** la candidatura non si salva

#### Scenario: Correzione del progetto
- **WHEN** il Tutor sposta una sua segnalazione nuova su un progetto con le segnalazioni spente
- **THEN** la correzione non si salva e il campo del progetto è indicato

#### Scenario: Segnalazioni aperte
- **WHEN** l'ADMIN spegne le segnalazioni di un progetto che ha segnalazioni in lavorazione
- **THEN** quelle segnalazioni proseguono come prima e il Tutor ne corregge ancora la mansione
