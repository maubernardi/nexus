## ADDED Requirements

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

## MODIFIED Requirements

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
