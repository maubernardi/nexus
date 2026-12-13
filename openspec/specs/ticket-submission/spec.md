# ticket-submission Specification

## Purpose
Permette al Tutor di segnalare un beneficiario che ha in carico, avviando il percorso di tirocinio: la segnalazione
nasce dalla presa in carico, nel suo progetto, e resta collegata (US-1407, US-1413, US-1414). Il progetto della
segnalazione non si cambia.
## Requirements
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

### Requirement: Una sola segnalazione aperta per beneficiario
Il sistema SHALL impedire di inviare una segnalazione per un beneficiario che ne ha già una aperta, cioè in qualunque
stato diverso da `FORM_RESTITUZIONE`. Il modulo SHALL mostrare i beneficiari con una segnalazione aperta come non
selezionabili, indicandone il numero.

#### Scenario: Segnalazione già aperta
- **WHEN** il Tutor invia una segnalazione per un beneficiario che ha la segnalazione n. N aperta
- **THEN** la risposta è `400` con un errore sul campo `beneficiaryId` che cita la segnalazione n. N, e nessun ticket
  viene creato

#### Scenario: Percorso concluso
- **WHEN** l'unica segnalazione del beneficiario è in `FORM_RESTITUZIONE`
- **THEN** il Tutor può inviarne una nuova

#### Scenario: Invii concorrenti
- **WHEN** due richieste per lo stesso beneficiario superano insieme il controllo
- **THEN** il database ne accetta una sola e l'altra riceve `409`

#### Scenario: Modulo
- **WHEN** il Tutor apre il modulo e un suo beneficiario ha la segnalazione n. N aperta
- **THEN** quel beneficiario compare come non selezionabile con il testo "segnalazione n. N aperta"; se tutti i suoi
  beneficiari sono in questa situazione, la pagina lo spiega al posto del modulo

### Requirement: Nuova tipologia di mansione dal Tutor
Il Tutor SHALL poter descrivere una tipologia di mansione che non è nel catalogo al posto di sceglierne una; la
segnalazione SHALL nascere in `IN_ATTESA_APPROVAZIONE` e non entrare in coda. Una tipologia già nel catalogo (stesso
nome, senza distinguere maiuscole) MUST essere scelta dall'elenco. Un operatore del Call Center o l'ADMIN SHALL poter:
approvarla, anche correggendone il nome, e allora la tipologia entra nel catalogo; oppure respingerla scegliendo una
tipologia del catalogo con un motivo obbligatorio. In entrambi i casi la segnalazione passa in `NUOVA` (coda) e la
decisione è registrata nell'audit e in cronologia; il Tutor della segnalazione ne riceve una notifica in app.

#### Scenario: Invio con tipologia nuova
- **WHEN** il Tutor descrive la tipologia "Tecnico del suono" e invia
- **THEN** la segnalazione è "In attesa di approvazione" e il Call Center la trova in "Da approvare", non in coda

#### Scenario: Approvazione con nome corretto
- **WHEN** l'operatore approva la tipologia con il nome "Tecnico audio"
- **THEN** "Tecnico audio" entra nel catalogo, la segnalazione va in coda con quella tipologia e la cronologia mostra
  "Nuova tipologia approvata"

#### Scenario: Respingimento
- **WHEN** l'operatore sceglie "Magazziniere" dal catalogo con il motivo "Rientra nel catalogo"
- **THEN** la segnalazione va in coda come "Magazziniere", la cronologia mostra proposta → scelta e il motivo, e il Tutor
  riceve la notifica "tipologia cambiata"

#### Scenario: Tipologia già nel catalogo
- **WHEN** il Tutor descrive una tipologia con il nome di una già presente
- **THEN** il sistema chiede di sceglierla dall'elenco

#### Scenario: Altri ruoli
- **WHEN** un Tutor prova ad approvare o respingere una tipologia
- **THEN** la risposta è `403`

### Requirement: Sede di competenza alla creazione
Creando una segnalazione, normale o dalla bacheca, il Tutor SHALL scegliere la sede di competenza tra le sedi attive del
progetto della segnalazione. La sede MUST essere indicata se il progetto ha almeno una sede attiva e MUST appartenere al
progetto; se il progetto non ha sedi il campo non c'è.

#### Scenario: Progetto con sedi
- **WHEN** il Tutor crea una segnalazione di GOL senza indicare la sede
- **THEN** il campo segnala che la sede è obbligatoria e la segnalazione non è creata

#### Scenario: Sede di un altro progetto
- **WHEN** il Tutor indica una sede che non è del progetto della segnalazione
- **THEN** il campo segnala che la sede non è valida

#### Scenario: Progetto senza sedi
- **WHEN** il Tutor crea una segnalazione di un progetto senza sedi
- **THEN** la segnalazione è creata senza sede

### Requirement: Tipo di tirocinio della segnalazione
Il Tutor SHALL indicare il tipo di tirocinio quando crea una segnalazione, normale o dalla bacheca. Il tipo è
obbligatorio e si sceglie tra i tipi attivi ammessi dal progetto della segnalazione. «Di inclusione» MUST NOT essere
scelto se il beneficiario non ha il nome, la mail e il telefono del case manager; l'ente che lo ha in carico c'è dalla
presa in carico e non si chiede più (US-209).

Il Tutor SHALL poter correggere il tipo di una propria segnalazione aperta fino all'avvio del tirocinio. Il tipo nuovo
MUST NOT essere uno che sulla mansione abbinata ha già un'altra segnalazione assegnata.

Le segnalazioni aperte prima di questa funzione prendono il tipo dalla scheda del tirocinio, se c'è. Altrimenti il tipo
è «non indicato» finché il Tutor non lo indica. Il Call Center SHALL vedere il tipo, o «tipo non indicato», nel
dettaglio della segnalazione.

#### Scenario: Segnalazione con il tipo
- **WHEN** il Tutor crea una segnalazione con il tipo «Extracurriculare», ammesso dal progetto
- **THEN** la segnalazione ha quel tipo e il Call Center lo vede nel dettaglio

#### Scenario: Tipo mancante o non ammesso
- **WHEN** il Tutor crea una segnalazione senza tipo, o con un tipo che il progetto non ammette
- **THEN** la risposta è `400` con l'errore sul campo `internshipTypeId` e nessuna segnalazione viene creata

#### Scenario: Inclusione senza case manager
- **WHEN** il Tutor sceglie «Di inclusione» per un beneficiario senza il case manager
- **THEN** la risposta è `400` sul campo `internshipTypeId`, con i dati che mancano

#### Scenario: Inclusione senza ente
- **WHEN** il Tutor sceglie «Di inclusione» per un beneficiario con nome, mail e telefono del case manager ma senza
  l'ente nella scheda
- **THEN** la segnalazione si crea con il tipo «Di inclusione»: l'ente non è tra i dati richiesti

#### Scenario: Candidatura dalla bacheca
- **WHEN** il Tutor candida un beneficiario a un annuncio indicando il tipo
- **THEN** la segnalazione speciale ha quel tipo

#### Scenario: Correzione del tipo
- **WHEN** il Tutor cambia il tipo di una segnalazione abbinata a una mansione che non ha altre segnalazioni del tipo
  nuovo
- **THEN** il tipo cambia, anche nella scheda, e l'audit registra il tipo prima e dopo

#### Scenario: Correzione verso un tipo già assegnato
- **WHEN** il Tutor sceglie un tipo che sulla mansione abbinata ha già un'altra segnalazione
- **THEN** la risposta è `400` sul campo `internshipTypeId` con il numero di quella segnalazione

#### Scenario: Correzione dopo l'avvio
- **WHEN** il Tutor cambia il tipo di un tirocinio avviato
- **THEN** la risposta è `409` e il tipo resta com'è

### Requirement: Nessuna nuova segnalazione con tirocini finiti da chiudere
Dal giorno dopo la fine prevista di un suo tirocinio, che tiene conto delle proroghe, finché il tirocinio non è chiuso
con il report di restituzione o prorogato, il Tutor MUST NOT poter aprire nuove segnalazioni, né dal modulo né dalla
bacheca (PO, 22/11). Le pagine SHALL mostrare al posto del modulo l'elenco dei tirocini da chiudere, con il numero
della segnalazione, la fine prevista e il collegamento. Il backend SHALL rifiutare con `409` e l'elenco delle
segnalazioni. Gli altri Tutor MUST NOT essere bloccati.

#### Scenario: Tirocinio finito ieri
- **WHEN** il Tutor ha un tirocinio in corso finito ieri e apre «Nuova segnalazione»
- **THEN** vede «Prima chiudi i tirocini finiti» con il collegamento alla segnalazione, e il modulo non c'è

#### Scenario: Richiesta diretta all'API
- **WHEN** lo stesso Tutor invia comunque una segnalazione, o una candidatura dalla bacheca
- **THEN** la risposta è `409` e il messaggio elenca le segnalazioni da chiudere

#### Scenario: Fine oggi
- **WHEN** il tirocinio finisce oggi
- **THEN** il Tutor apre nuove segnalazioni normalmente

#### Scenario: Proroga
- **WHEN** il Tutor registra una proroga del tirocinio finito
- **THEN** l'elenco si svuota e può di nuovo aprire segnalazioni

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

### Requirement: Dati del beneficiario per la segnalazione
Per inserire una segnalazione, normale o dalla bacheca, il beneficiario SHALL avere nella scheda la zona di
residenza e il mezzo di trasporto abituale (US-209, PO 13/12): servono al Call Center per cercare la mansione e per
sapere come si muove. Patente, veicolo proprio e iscrizione alla L. 68/99 MUST NOT essere chiesti: restano
facoltativi. Se ne manca qualcuno, il sistema MUST rifiutare la segnalazione con `400` sul campo `beneficiaryId` e un
messaggio che elenca i dati mancanti, senza creare nulla.

Nel modulo della segnalazione e in quello della candidatura il beneficiario con dati mancanti SHALL restare
sceglibile, con «dati da completare» nell'opzione. Scelto, il modulo SHALL elencare i dati che mancano, solo come
fatti («Mancano: …», PO 02/12), con il collegamento «Completa i dati nella scheda del beneficiario» alla modifica
della sua scheda, e MUST NOT inviare la segnalazione finché mancano. L'elenco SHALL essere collegato al campo del
beneficiario per le tecnologie assistive.

Le segnalazioni già aperte non cambiano.

#### Scenario: Dati mancanti
- **WHEN** il Tutor inserisce una segnalazione per un beneficiario censito senza zona e senza mezzo di trasporto
  abituale
- **THEN** la risposta è `400` sul campo `beneficiaryId` con «zona di residenza» e «mezzo di trasporto abituale» nel
  messaggio, e nessuna segnalazione viene creata

#### Scenario: Elenco nel modulo
- **WHEN** il Tutor sceglie nel modulo un beneficiario con la zona ma senza mezzo di trasporto abituale
- **THEN** il modulo mostra «Mancano: mezzo di trasporto abituale» con il collegamento alla modifica della scheda, e
  premendo «Inserisci segnalazione» non parte nessuna richiesta

#### Scenario: Patente, veicolo e L. 68/99 non servono
- **WHEN** il beneficiario ha la zona e il mezzo di trasporto abituale, e patente, veicolo proprio e L. 68/99 «Non
  indicato»
- **THEN** la segnalazione si inserisce

#### Scenario: Candidatura dalla bacheca
- **WHEN** il Tutor candida a un annuncio un beneficiario senza la zona
- **THEN** la risposta è `400` sul campo `beneficiaryId` con «zona di residenza» nel messaggio, e l'annuncio non resta
  bloccato da una candidatura

