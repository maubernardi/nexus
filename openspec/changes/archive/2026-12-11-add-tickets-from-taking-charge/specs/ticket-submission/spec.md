## MODIFIED Requirements

### Requirement: Invio della segnalazione
Il sistema SHALL permettere al solo Tutor di inviare una segnalazione normale per un beneficiario che ha in carico
(US-1414, PO 09/12), con una tipologia di mansione attiva del catalogo. La segnalazione SHALL nascere nel progetto della
presa in carico e collegata a essa: il progetto indicato MUST essere quello della presa in carico, attivo, e il modulo
SHALL mostrarlo in sola lettura, senza farlo scegliere. Il ticket SHALL nascere di tipo `NORMAL`, senza fast-track, in
stato `NUOVA`, con un numero progressivo, e con la creazione registrata nella cronologia. Il beneficiario in carico a un
altro Tutor MUST NOT ricevere la segnalazione, normale o dalla bacheca (Q21): l'errore sul campo `beneficiaryId` SHALL
dire, come alla presa in carico, il Tutor a chi è dello stesso progetto e altrimenti il solo progetto. Il beneficiario
registrato dal Tutor ma non in carico MUST NOT ricevere la segnalazione: l'errore sul campo `beneficiaryId` SHALL dire
di prenderlo prima in carico. Nel modulo i beneficiari che non si segnalano SHALL restare nell'elenco con il motivo,
senza potersi scegliere.

#### Scenario: Segnalazione riuscita
- **WHEN** il Tutor invia una segnalazione valida per un beneficiario che ha in carico
- **THEN** la risposta è `201` con il ticket in stato `NUOVA` e il suo numero, collegato alla presa in carico, e il
  ticket compare tra quelli da lavorare del Call Center

#### Scenario: Progetto non assegnato
- **WHEN** il Tutor indica un progetto diverso da quello della presa in carico, oppure il progetto è disattivato
- **THEN** la risposta è `400` con un errore sul campo `projectId`, che per un altro progetto dice «La segnalazione è
  nel progetto della presa in carico: GOL», e nessun ticket viene creato

#### Scenario: Beneficiario di un altro tutor
- **WHEN** il Tutor indica un beneficiario inesistente, o che non ha registrato né ha in carico
- **THEN** la risposta è `400` con un errore sul campo `beneficiaryId`, senza rivelare se il beneficiario esiste

#### Scenario: Ruolo non Tutor
- **WHEN** un operatore Call Center o un ADMIN invia una segnalazione
- **THEN** la risposta è `403`

#### Scenario: Beneficiario in tutoraggio con un altro Tutor
- **WHEN** il Tutor che ha registrato un beneficiario in carico a Mario Rossi in GOL, suo progetto, gli invia una
  segnalazione
- **THEN** la risposta è `400` con «In carico a Mario Rossi» sul campo `beneficiaryId`, nessun ticket viene creato e nel
  modulo il beneficiario risulta «in carico a Mario Rossi», non selezionabile

#### Scenario: Tutor del tutoraggio aperto
- **WHEN** il Tutor della presa in carico aperta invia la segnalazione di un beneficiario registrato da un collega
- **THEN** la risposta è `201` e la segnalazione è sua

#### Scenario: Beneficiario da prendere in carico
- **WHEN** il Tutor invia la segnalazione di un beneficiario che ha registrato ma non ha in carico
- **THEN** la risposta è `400` con «Prima prendilo in carico, poi inserisci la segnalazione» sul campo `beneficiaryId`;
  nel modulo il beneficiario risulta «da prendere in carico», non selezionabile

#### Scenario: Progetto della presa in carico
- **WHEN** il Tutor sceglie nel modulo un beneficiario che ha in carico in POLIS
- **THEN** sotto «Progetto» il modulo mostra «Il progetto della presa in carico: POLIS.» e la segnalazione nasce in
  POLIS

### Requirement: Progetti dell'utente
Il sistema SHALL esporre all'utente autenticato l'elenco dei progetti attivi a cui è assegnato, ordinati per nome.

#### Scenario: Scelta del progetto
- **WHEN** il Tutor apre il modulo di segnalazione
- **THEN** può scegliere solo i beneficiari che ha in carico nei progetti attivi a cui è assegnato

### Requirement: Modulo di segnalazione accessibile
Il modulo SHALL rispettare le regole dei moduli accessibili (etichette visibili, errori collegati ai campi, riepilogo
che riceve il focus, uso completo da tastiera e a 320 px) e SHALL spiegare cosa fare quando il Tutor non ha beneficiari
da segnalare, compresi quelli che non ha in carico, o progetti.

#### Scenario: Nessun beneficiario
- **WHEN** il Tutor non ha ancora beneficiari
- **THEN** la pagina lo spiega e offre il collegamento a "Nuovo beneficiario" al posto del modulo

#### Scenario: Conferma
- **WHEN** la segnalazione è inviata
- **THEN** il focus va alla conferma, che riporta numero e stato in testo

#### Scenario: Nessuno in carico
- **WHEN** nessuno dei beneficiari del Tutor si può segnalare, perché non li ha in carico o hanno una segnalazione
  aperta
- **THEN** la pagina dice «Nessuno dei tuoi beneficiari si può segnalare ora» e che si segnalano solo i beneficiari in
  carico, al posto del modulo

### Requirement: Correzione del progetto e della mansione richiesta
Dopo l'invio solo il Tutor della segnalazione SHALL poter correggere la mansione richiesta, finché la segnalazione non
ha una proposta all'azienda: nuova, in attesa dell'approvazione della tipologia o in lavorazione; nella segnalazione
riaperta, per le nuove proposte. Il progetto è quello della presa in carico e MUST NOT cambiare (PO, 10/12; US-1414):
una correzione con un altro progetto SHALL essere rifiutata con il campo del progetto indicato. Call Center e ADMIN MUST
NOT poter correggere la mansione, né il Tutor negli altri stati dopo la prima proposta o in una candidatura dalla
bacheca. La mansione richiesta SHALL essere una tipologia attiva del catalogo; se la segnalazione aspetta l'approvazione
della nuova tipologia, si corregge il testo libero. La correzione SHALL entrare nell'audit con prima e dopo e comparire
nello storico della segnalazione.

#### Scenario: Progetto e sede
- **WHEN** il Tutor prova a spostare una sua segnalazione nuova sul suo progetto POLIS
- **THEN** la correzione non si salva e il campo del progetto dice «Il progetto è quello della presa in carico e non si
  cambia: GOL»

#### Scenario: Sede non del progetto
- **WHEN** il Tutor manda la correzione con un altro suo progetto e una sede di quel progetto
- **THEN** la correzione non si salva e il campo indicato è il progetto: sede e tipo di tirocinio restano quelli della
  segnalazione

#### Scenario: Mansione
- **WHEN** il Tutor corregge la mansione di una sua segnalazione nuova
- **THEN** la segnalazione resta nel suo progetto con la mansione nuova, e lo storico mostra la correzione con prima e
  dopo; il modulo di correzione dice che il progetto non si cambia

#### Scenario: Dopo la proposta
- **WHEN** la segnalazione ha già una proposta all'azienda
- **THEN** il Tutor non può più correggere la mansione

#### Scenario: Segnalazione riaperta
- **WHEN** il Tutor corregge la mansione di una sua segnalazione riaperta
- **THEN** la segnalazione resta riaperta con la mansione nuova
- **AND** se prova a cambiare il progetto, la correzione non si salva e il campo del progetto è indicato

#### Scenario: Altri ruoli
- **WHEN** un operatore del Call Center o l'ADMIN prova a correggere la mansione
- **THEN** riceve un rifiuto

### Requirement: Segnalazioni solo nei progetti che le hanno accese
Una segnalazione SHALL nascere solo in un progetto con le segnalazioni accese (US-1401): la segnalazione nuova e la
candidatura dalla bacheca MUST essere rifiutate in un progetto con le segnalazioni spente, con il campo del progetto
indicato. Nel modulo il beneficiario in carico in un progetto con le segnalazioni spente SHALL restare nell'elenco con
il motivo, senza potersi scegliere. Le segnalazioni già aperte in un progetto che le spegne SHALL proseguire fino alla
fine.

#### Scenario: Segnalazione nuova
- **WHEN** il Tutor invia la segnalazione di un beneficiario in carico in un suo progetto con le segnalazioni spente
- **THEN** la segnalazione non si salva e il campo del progetto dice che nel progetto le segnalazioni non sono attive

#### Scenario: Progetti nel modulo
- **WHEN** il Tutor apre il modulo della segnalazione e ha in carico un beneficiario in POLIS, con le segnalazioni
  spente
- **THEN** il beneficiario risulta «in carico a te nel progetto POLIS», non selezionabile

#### Scenario: Candidatura dalla bacheca
- **WHEN** il Tutor candida un beneficiario a un annuncio riservato a un progetto con le segnalazioni spente
- **THEN** la candidatura non si salva

#### Scenario: Correzione del progetto
- **WHEN** il Tutor prova a spostare una sua segnalazione nuova su un altro progetto, anche con le segnalazioni spente
- **THEN** la correzione non si salva e il campo del progetto dice che il progetto è quello della presa in carico

#### Scenario: Segnalazioni aperte
- **WHEN** l'ADMIN spegne le segnalazioni di un progetto che ha segnalazioni in lavorazione
- **THEN** quelle segnalazioni proseguono come prima e il Tutor ne corregge ancora la mansione
