## ADDED Requirements

### Requirement: Chiusura del tutoraggio
Il Tutor del tutoraggio o il Coordinatore del progetto SHALL poter chiudere un tutoraggio aperto con un esito
obbligatorio, uguale per tutti i progetti: Concluso, Abbandono, Inserito al lavoro. Gli altri utenti MUST NOT poterlo
chiudere. Un tutoraggio chiuso MUST NOT riaprirsi né richiudersi; il suo diario MUST NOT cambiare. Dopo la chiusura la
scheda SHALL tornare al proprietario e il beneficiario SHALL potersi avviare a un nuovo tutoraggio. La chiusura SHALL
essere possibile anche con una segnalazione aperta e SHALL essere registrata nell'audit del beneficiario con l'esito.
Il database MUST avere l'esito se e solo se il tutoraggio è chiuso.

#### Scenario: Chiusura del Tutor
- **WHEN** Mario Rossi chiude il suo tutoraggio con l'esito «Inserito al lavoro»
- **THEN** il tutoraggio è chiuso con l'esito, l'audit registra `TUTORING_CLOSED`, il beneficiario esce da «I miei
  tutoraggi» e la scheda torna al proprietario, che può avviarne un nuovo tutoraggio

#### Scenario: Chiusura del Coordinatore
- **WHEN** Lucia Verdi, Coordinatrice di GOL, chiude il tutoraggio di Mario Rossi in GOL con l'esito «Abbandono»
- **THEN** il tutoraggio è chiuso con l'esito «Abbandono»

#### Scenario: Chi non può chiudere
- **WHEN** un collega di GOL che non coordina, un operatore del Call Center o l'ADMIN prova a chiudere il tutoraggio
- **THEN** la risposta è `403`, il tutoraggio resta aperto e nella scheda non c'è «Chiudi il tutoraggio»

#### Scenario: Esito mancante o tutoraggio già chiuso
- **WHEN** il Tutor chiude senza esito, o chiude un tutoraggio già chiuso
- **THEN** la richiesta è rifiutata: senza esito con l'errore sul campo, già chiuso con `409`

#### Scenario: Con una segnalazione aperta
- **WHEN** il Tutor chiude il tutoraggio di un beneficiario con una sua segnalazione aperta
- **THEN** il tutoraggio è chiuso e la segnalazione resta aperta
