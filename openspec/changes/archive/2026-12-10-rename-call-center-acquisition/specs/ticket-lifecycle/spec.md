## MODIFIED Requirements

### Requirement: Appuntamento fissato
Il Tutor della segnalazione SHALL poter registrare, previa conferma e con una nota facoltativa, che l'appuntamento con
l'azienda è fissato, per una segnalazione in `PROPOSTA_ACCOLTA`: la segnalazione passa in `APPUNTAMENTO` e il timer si
ferma. L'evento SHALL essere registrato nell'audit (con i valori del timer), nella cronologia e nello storico
dell'azienda, e notificato all'operatore che ha acquisito la segnalazione. Altri utenti MUST NOT poterlo registrare.

#### Scenario: Appuntamento registrato
- **WHEN** il Tutor registra l'appuntamento con la nota "Giovedì alle 10"
- **THEN** lo stato è "Appuntamento", la scadenza del timer non c'è più, la cronologia mostra "Appuntamento fissato" con
  la nota e l'operatore riceve la notifica

#### Scenario: Prima dell'accettazione
- **WHEN** il Tutor prova a registrare l'appuntamento su una proposta non ancora accettata
- **THEN** il sistema risponde `409`

#### Scenario: Collega o Call Center
- **WHEN** un collega di progetto o un operatore prova a registrare l'appuntamento
- **THEN** la risposta è `403`

### Requirement: Appuntamento non andato a buon fine
Il Tutor della segnalazione SHALL poter registrare, per una segnalazione in `APPUNTAMENTO`, che l'appuntamento non è
andato a buon fine, indicando una causa (dall'elenco) e una nota, obbligatoria con la causa "Altro". La segnalazione
passa in `RIAPERTO`, resta allo stesso operatore e la mansione torna libera; l'azienda MUST NOT essere esclusa
automaticamente. L'evento SHALL essere registrato nell'audit, in cronologia (con causa e nota) e nello storico
dell'azienda, e notificato all'operatore. Una segnalazione riaperta SHALL poter essere abbinata di nuovo.

#### Scenario: Appuntamento fallito
- **WHEN** il Tutor registra la causa "L'azienda non ha confermato il tirocinio"
- **THEN** la segnalazione è "Riaperto", la mansione è libera, la cronologia mostra la causa, lo storico dell'azienda
  conta un appuntamento fallito e l'operatore riceve la notifica

#### Scenario: Causa "Altro" senza nota
- **WHEN** il Tutor sceglie "Altro" senza scrivere la nota
- **THEN** il sistema chiede la nota

#### Scenario: Nuova proposta
- **WHEN** l'operatore apre la segnalazione riaperta
- **THEN** trova le mansioni compatibili e può proporne una, anche della stessa azienda

#### Scenario: Altri utenti o stato diverso
- **WHEN** un operatore prova a registrarlo, o il Tutor lo fa prima dell'appuntamento
- **THEN** la risposta è rispettivamente `403` e `409`

### Requirement: Rifiuto della proposta
Il Tutor della segnalazione SHALL poter rifiutare, con motivo obbligatorio, una proposta non ancora accettata
(`PROPOSTA_AZIENDA`): la segnalazione passa in `RIAPERTO` allo stesso operatore, la mansione torna libera e
l'azienda è esclusa per quella segnalazione, così da non comparire più tra le mansioni compatibili. Il rifiuto SHALL
essere registrato nell'audit, in cronologia (con il motivo) e nello storico dell'azienda, e notificato all'operatore.

#### Scenario: Rifiuto
- **WHEN** il Tutor rifiuta la proposta di Alfa Logistica con il motivo "Orari incompatibili"
- **THEN** la segnalazione è "Riaperto", la mansione è libera, Alfa Logistica non compare tra le compatibili della
  segnalazione e l'operatore riceve la notifica

#### Scenario: Motivo mancante
- **WHEN** il Tutor prova a rifiutare senza motivo
- **THEN** il sistema chiede il motivo

#### Scenario: Dopo l'accettazione o da altri utenti
- **WHEN** il Tutor prova a rifiutare una proposta già accettata, o la rifiuta un collega o un operatore
- **THEN** la risposta è rispettivamente `409` e `403`

### Requirement: Scadenza del timer
Il sistema SHALL controllare ogni ora le proposte accettate e, raggiunta la scadenza del timer (fine del 7° giorno
lavorativo, ora di Roma), SHALL riportare la segnalazione in `RIAPERTO` allo stesso operatore, azzerare il
timer e liberare la mansione, registrando l'evento nell'audit e nello storico degli stati come azione del sistema e
notificandolo al Tutor e all'operatore. La scadenza MUST essere applicata solo dal sistema, mai su richiesta di un
utente, e MUST NOT essere seguita dal promemoria.

#### Scenario: Scadenza
- **WHEN** il controllo gira all'istante della scadenza di una proposta accettata senza appuntamento
- **THEN** la segnalazione è "Riaperto", la mansione è libera, in cronologia c'è "Scadenza del timer" con autore
  "Sistema", e Tutor e operatore ricevono la notifica

#### Scenario: Prima della scadenza
- **WHEN** il controllo gira un secondo prima della scadenza
- **THEN** non succede nulla

#### Scenario: Nessun utente
- **WHEN** un utente, anche ADMIN, prova ad applicare la scadenza
- **THEN** l'operazione è negata

### Requirement: Avvio del tirocinio
Il Tutor della segnalazione SHALL poter avviare il tirocinio di una segnalazione con l'appuntamento fissato. La
segnalazione passa in `IN_TIROCINIO` solo se la scheda del tirocinio è completa. L'avvio MUST essere registrato:
- nella cronologia e nell'audit;
- nello storico dell'azienda (`TIROCINIO_AVVIATO`);
- con una notifica all'operatore che ha acquisito la segnalazione.

Gli altri utenti MUST NOT poter avviare il tirocinio.

#### Scenario: Avvio con la scheda completa
- **WHEN** il Tutor avvia il tirocinio di una segnalazione con l'appuntamento fissato e la scheda completa
- **THEN** la segnalazione è «In tirocinio», lo storico dell'azienda registra l'avvio e l'operatore riceve la notifica

#### Scenario: Scheda incompleta
- **WHEN** il Tutor avvia il tirocinio con la scheda senza griglia oraria
- **THEN** l'avvio è rifiutato con l'elenco di ciò che manca e la segnalazione resta con l'appuntamento fissato

#### Scenario: Un altro utente
- **WHEN** un collega di progetto o il Call Center provano ad avviare il tirocinio
- **THEN** la richiesta è rifiutata

### Requirement: Report di restituzione
Il Tutor della segnalazione SHALL poter inviare il report di restituzione durante il tirocinio. La segnalazione passa
così in `FORM_RESTITUZIONE`. Il report contiene:
- soddisfazione dell'azienda e del beneficiario, da 1 a 5;
- obiettivi raggiunti e difficoltà riscontrate (facoltativi);
- assunto sì/no: sì con la formula di assunzione, no con il motivo, scelti tra le voci attive dei cataloghi;
- mansione ancora disponibile sì/no.

Il report MUST NOT essere modificabile dopo l'invio. L'invio MUST essere registrato:
- nella cronologia e nell'audit, con le scelte ma senza i testi liberi;
- con una notifica all'operatore che ha acquisito la segnalazione.

Gli altri utenti MUST NOT poter inviare il report. Il report inviato SHALL essere visibile nel dettaglio della
segnalazione a chi vede la segnalazione.

#### Scenario: Invio del report
- **WHEN** il Tutor invia il report di una segnalazione in tirocinio, con il beneficiario assunto a tempo indeterminato
- **THEN** la segnalazione è in «Report di restituzione», il dettaglio mostra il report e l’operatore riceve la notifica

#### Scenario: Assunto senza formula
- **WHEN** il Tutor invia il report con "assunto sì" senza la formula di assunzione
- **THEN** l'invio è rifiutato con l'errore sul campo e la segnalazione resta in tirocinio

#### Scenario: Report non modificabile
- **WHEN** il report è stato inviato
- **THEN** non si può inviarne un altro né modificarlo, nemmeno direttamente nel database

#### Scenario: Un altro utente
- **WHEN** un collega di progetto o il Call Center provano a inviare il report
- **THEN** la richiesta è rifiutata
