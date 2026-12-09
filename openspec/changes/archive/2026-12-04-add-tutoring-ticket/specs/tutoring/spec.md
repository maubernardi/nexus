## ADDED Requirements

### Requirement: Segnalazione collegata al tutoraggio
Tutoraggio e segnalazioni SHALL restare due circuiti distinti, collegabili quando il progetto ha entrambe le
funzionalità. La segnalazione inviata dal Tutor del tutoraggio aperto nello stesso progetto SHALL nascere collegata al
tutoraggio; dalla sezione «Tutoraggio» della scheda il suo Tutor SHALL poterla inserire con «Inserisci una
segnalazione», con il beneficiario e il progetto già scelti, finché il progetto è attivo, suo e con le segnalazioni
accese e il beneficiario non ha un'altra segnalazione aperta. Se il Tutor avvia il tutoraggio con una sua segnalazione
aperta nello stesso progetto, la segnalazione SHALL collegarsi da sola; quella di un altro progetto MUST NOT collegarsi.
Il collegamento MUST valere solo per lo stesso beneficiario e lo stesso progetto: se il Tutor corregge il progetto della
segnalazione, il collegamento SHALL seguire il progetto.

Il collegamento SHALL vedersi dai due lati: nella scheda le segnalazioni collegate del tutoraggio aperto e di quelli
chiusi, con numero e stato, a chi vede la segnalazione; nel dettaglio della segnalazione il tutoraggio collegato, con
Tutor e date, che apre la scheda del beneficiario. Il Call Center SHALL vedere la segnalazione e il collegamento, non il
diario degli incontri. Il tutoraggio SHALL chiudersi anche con la segnalazione collegata aperta, che prosegue e resta
collegata (Q16). L'invio e l'avvio SHALL registrare il collegamento nell'audit.

#### Scenario: Invio dal tutoraggio
- **WHEN** Mario Rossi, Tutor del tutoraggio aperto in GOL di un beneficiario registrato da un collega, preme «Inserisci
  una segnalazione» e la invia
- **THEN** la segnalazione è di Mario Rossi in GOL, collegata al tutoraggio, e nella scheda compare con il suo numero;
  «Inserisci una segnalazione» non compare più finché resta aperta

#### Scenario: Segnalazione aperta all'avvio
- **WHEN** il Tutor avvia il tutoraggio in GOL con una sua segnalazione aperta in GOL
- **THEN** la segnalazione si collega al tutoraggio e l'audit dell'avvio registra il suo numero

#### Scenario: Segnalazione di un altro progetto
- **WHEN** il Tutor avvia il tutoraggio in GOL con una sua segnalazione aperta in POLIS
- **THEN** la segnalazione non si collega

#### Scenario: Dalla segnalazione al tutoraggio
- **WHEN** il Call Center apre una segnalazione collegata
- **THEN** vede «Tutoraggio collegato» con il Tutor e la data di avvio, che apre la scheda del beneficiario, senza il
  diario degli incontri

#### Scenario: Chiusura con la segnalazione aperta
- **WHEN** il Tutor chiude il tutoraggio mentre la segnalazione collegata è nuova
- **THEN** la segnalazione prosegue, resta collegata e compare nei tutoraggi precedenti; il dettaglio dice anche la data
  di chiusura

#### Scenario: Correzione del progetto
- **WHEN** il Tutor sposta la segnalazione collegata da GOL a POLIS, dove il beneficiario non è in tutoraggio con lui
- **THEN** la segnalazione non è più collegata; riportata in GOL, si collega di nuovo
