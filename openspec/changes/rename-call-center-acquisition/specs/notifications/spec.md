## MODIFIED Requirements

### Requirement: Notifiche ai destinatari
Il sistema SHALL avvisare con una notifica in app la controparte di ogni passaggio della segnalazione: il Tutor della
segnalazione per la proposta all'azienda e per la decisione sulla nuova tipologia, l'operatore che ha acquisito la
segnalazione per l'accettazione della proposta. Chi compie l'azione MUST NOT ricevere la propria notifica. Le notifiche
MUST NOT contenere dati personali oltre al riferimento alla segnalazione.

#### Scenario: Proposta al Tutor
- **WHEN** l'operatore propone una mansione per la segnalazione n. 15
- **THEN** il Tutor della segnalazione ha una notifica non letta "C'è una proposta di tirocinio per la segnalazione n.
  15" e l'operatore nessuna

#### Scenario: Accettazione all'operatore
- **WHEN** il Tutor accetta la proposta
- **THEN** l'operatore che ha acquisito la segnalazione riceve la notifica dell'accettazione
