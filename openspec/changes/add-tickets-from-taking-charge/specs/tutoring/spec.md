## MODIFIED Requirements

### Requirement: Chiusura del tutoraggio
Il Tutor della presa in carico o il Coordinatore del progetto SHALL poter chiudere una presa in carico aperta con un
esito obbligatorio, uguale per tutti i progetti: Concluso, Abbandono, Inserito al lavoro, e con la data di chiusura
scelta da chi chiude, che MUST NOT essere futura né precedere l'avvio o l'ultimo incontro del diario. Gli altri utenti
MUST NOT poterla chiudere. Una presa in carico chiusa MUST NOT riaprirsi né richiudersi; il suo diario MUST NOT
cambiare. Dopo la chiusura la scheda MUST NOT essere modificabile da nessuno finché un Tutor non riprende in carico il
beneficiario (US-1414), e il beneficiario SHALL potersi prendere in carico di nuovo. La chiusura SHALL essere possibile
anche con una segnalazione aperta e SHALL essere registrata nell'audit del beneficiario con l'esito. Il database MUST
avere l'esito se e solo se la presa in carico è chiusa.

#### Scenario: Chiusura del Tutor
- **WHEN** Mario Rossi chiude la sua presa in carico con l'esito «Inserito al lavoro»
- **THEN** la presa in carico è chiusa con l'esito, l'audit registra `TUTORING_CLOSED`, il beneficiario esce da «I miei
  beneficiari in carico» e la scheda non ha più «Modifica»; un Tutor può prenderlo di nuovo in carico

#### Scenario: Data di chiusura
- **WHEN** il Tutor chiude con la data di domani, o con una data prima dell'avvio o dell'ultimo incontro
- **THEN** la richiesta è rifiutata con l'errore sulla data; con il giorno dell'ultimo incontro la presa in carico è
  chiusa in quella data

#### Scenario: Chiusura del Coordinatore
- **WHEN** Lucia Verdi, Coordinatrice di GOL, chiude la presa in carico di Mario Rossi in GOL con l'esito «Abbandono»
- **THEN** la presa in carico è chiusa con l'esito «Abbandono»

#### Scenario: Chi non può chiudere
- **WHEN** un collega di GOL che non coordina, un operatore del Call Center o l'ADMIN prova a chiudere la presa in
  carico
- **THEN** la risposta è `403`, la presa in carico resta aperta e nella scheda non c'è «Chiudi la presa in carico»

#### Scenario: Esito mancante o tutoraggio già chiuso
- **WHEN** il Tutor chiude senza esito, o chiude una presa in carico già chiusa
- **THEN** la richiesta è rifiutata: senza esito con l'errore sul campo, già chiusa con `409`

#### Scenario: Con una segnalazione aperta
- **WHEN** il Tutor chiude la presa in carico di un beneficiario con una sua segnalazione aperta
- **THEN** la presa in carico è chiusa e la segnalazione resta aperta

### Requirement: Segnalazione collegata al tutoraggio
Ogni segnalazione SHALL nascere dalla presa in carico del suo Tutor, nel progetto della presa in carico, e restarvi
collegata (US-1414). Dalla sezione della presa in carico nella scheda il suo Tutor SHALL poter inserire la segnalazione
con «Inserisci una segnalazione», con il beneficiario già scelto, finché il progetto è attivo, suo e con le segnalazioni
accese e il beneficiario non ha un'altra segnalazione aperta. Se il Tutor riprende in carico, nello stesso progetto, un
beneficiario con una sua segnalazione ancora aperta, la segnalazione SHALL collegarsi alla presa in carico nuova; quella
di un altro progetto MUST NOT collegarsi e resta collegata alla presa in carico chiusa. Il progetto della segnalazione
MUST NOT cambiare, quindi il collegamento resta.

Il collegamento SHALL vedersi dai due lati: nella scheda le segnalazioni collegate della presa in carico aperta e di
quelle chiuse, con numero e stato, a chi vede la segnalazione; nel dettaglio della segnalazione la presa in carico
collegata, con Tutor e date, che apre la scheda del beneficiario. Il Call Center SHALL vedere la segnalazione e il
collegamento, non il diario degli incontri. La presa in carico SHALL chiudersi anche con la segnalazione collegata
aperta, che prosegue e resta collegata (Q16). L'invio e l'avvio SHALL registrare il collegamento nell'audit.

#### Scenario: Invio dal tutoraggio
- **WHEN** Mario Rossi, Tutor della presa in carico aperta in GOL di un beneficiario registrato da un collega, preme
  «Inserisci una segnalazione» e la invia
- **THEN** la segnalazione è di Mario Rossi in GOL, collegata alla presa in carico, e nella scheda compare con il suo
  numero; «Inserisci una segnalazione» non compare più finché resta aperta

#### Scenario: Segnalazione aperta all'avvio
- **WHEN** il Tutor riprende in carico in GOL un beneficiario la cui presa in carico è stata chiusa con la sua
  segnalazione ancora aperta in GOL
- **THEN** la segnalazione si collega alla presa in carico nuova e l'audit dell'avvio registra il suo numero

#### Scenario: Segnalazione di un altro progetto
- **WHEN** il Tutor riprende in carico in GOL un beneficiario con la sua segnalazione ancora aperta in POLIS
- **THEN** la segnalazione resta collegata alla presa in carico chiusa di POLIS

#### Scenario: Dalla segnalazione al tutoraggio
- **WHEN** il Call Center apre una segnalazione collegata
- **THEN** vede «Presa in carico collegata» con il Tutor e la data di avvio, che apre la scheda del beneficiario, senza
  il diario degli incontri

#### Scenario: Chiusura con la segnalazione aperta
- **WHEN** il Tutor chiude la presa in carico mentre la segnalazione collegata è nuova
- **THEN** la segnalazione prosegue, resta collegata e compare nelle prese in carico precedenti; il dettaglio dice anche
  la data di chiusura

#### Scenario: Correzione del progetto
- **WHEN** il Tutor prova a spostare la segnalazione collegata da GOL a POLIS
- **THEN** la correzione non si salva e la segnalazione resta in GOL, collegata alla presa in carico
