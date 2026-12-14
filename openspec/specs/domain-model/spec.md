# domain-model Specification

## Purpose
Definisce le entità del dominio NEXUS (progetti, utenti, beneficiari, segnalazioni, aziende, mansioni, bacheca), i loro
identificativi e i vincoli di integrità che il sistema garantisce indipendentemente dalla logica applicativa.
## Requirements
### Requirement: Identificativi delle entità
Ogni entità SHALL avere un identificativo tecnico TSID (intero a 64 bit ordinato nel tempo). Verso l'esterno
l'identificativo MUST essere rappresentato come stringa di 13 caratteri, mai come numero. Ticket e BoardPost SHALL
avere inoltre un numero progressivo leggibile, unico per tipo di entità e assegnato dal sistema alla creazione.

#### Scenario: Numerazione progressiva dei ticket
- **WHEN** vengono creati due ticket in sequenza
- **THEN** il secondo riceve un numero progressivo maggiore del primo e i due numeri sono diversi

#### Scenario: Numerazione indipendente della bacheca
- **WHEN** viene creato un post di bacheca
- **THEN** riceve un numero progressivo della sequenza dei post, indipendente da quella dei ticket

### Requirement: Tracciabilità delle modifiche
Ogni record SHALL registrare data e autore della creazione e dell'ultima modifica, valorizzati automaticamente con
l'utente autenticato o con un identificativo di sistema per le operazioni automatiche. Le date MUST essere in UTC.

#### Scenario: Creazione da parte di un utente
- **WHEN** un utente autenticato crea un record
- **THEN** creazione e ultima modifica riportano quell'utente e l'istante corrente

### Requirement: Modifiche concorrenti
Ticket, JobSlot e BoardPost SHALL essere protetti dalle modifiche concorrenti: se due modifiche partono dalla stessa
versione di un record, la seconda MUST essere rifiutata invece di sovrascrivere la prima.

#### Scenario: Due operatori sulla stessa mansione
- **WHEN** due operatori leggono la stessa mansione e la modificano uno dopo l'altro
- **THEN** la modifica del secondo operatore viene rifiutata per conflitto di versione

### Requirement: Utenti e progetti
Ogni utente SHALL avere un identificativo esterno unico (il soggetto dell'identity provider), username ed email unici,
un solo ruolo tra `TUTOR`, `CALL_CENTER` e `ADMIN` e uno stato attivo/disattivo. Gli utenti SHALL poter essere assegnati a
più progetti. Ogni progetto SHALL avere un codice unico. Utenti, progetti e aziende MUST essere disattivati, mai cancellati,
quando esistono dati collegati.

#### Scenario: Codice progetto duplicato
- **WHEN** si tenta di creare un progetto con un codice già esistente
- **THEN** l'operazione viene rifiutata

#### Scenario: Cancellazione di un tutor con ticket
- **WHEN** si tenta di cancellare un utente che è tutor di almeno un ticket
- **THEN** l'operazione viene rifiutata e l'utente può solo essere disattivato

### Requirement: Dati del beneficiario
Ogni beneficiario SHALL avere un tutor proprietario. Genere, nazionalità e cittadinanza (codici ISO 3166-1 alpha-2),
titolo di studio, mezzo di trasporto, tipi di patente e livello delle lingue (A1–C2 o madrelingua) MUST assumere solo
valori ammessi. Zona di residenza, possesso della patente, mezzo proprio e iscrizione alla L. 68/99 SHALL poter mancare
(US-208). Il possesso della patente MUST essere coerente con i tipi: con la patente almeno un tipo, senza patente o con
la patente non indicata nessun tipo. Con la data di nascita, l'anno di nascita MUST essere quello della data. Il numero
civico e il luogo di nascita, se ci sono, MUST NOT essere vuoti. Ogni lingua compare al massimo una volta per
beneficiario. Il beneficiario SHALL poter riferire un file di CV e registrare la data di un'eventuale anonimizzazione. I
vincoli SHALL essere anche nel database, con nomi espliciti.

#### Scenario: Patente incoerente
- **WHEN** si salva un beneficiario che dichiara la patente senza indicarne alcun tipo, oppure con la patente non
  indicata e un tipo
- **THEN** l'operazione viene rifiutata

#### Scenario: Livello linguistico non valido
- **WHEN** si registra una lingua con livello "B3"
- **THEN** l'operazione viene rifiutata

#### Scenario: Anno diverso dalla data di nascita
- **WHEN** si salva nel database un beneficiario nato il 10/12/1985 con l'anno 1990
- **THEN** il vincolo `ck_beneficiary_birth_year_date` rifiuta l'operazione

### Requirement: Segnalazione (Ticket)
Ogni ticket SHALL riferire tutor, progetto e beneficiario, avere tipo `NORMAL` o `SPECIAL` e uno stato tra `NUOVA`,
`IN_ATTESA_APPROVAZIONE`, `IN_LAVORAZIONE`, `PROPOSTA_AZIENDA`, `PROPOSTA_ACCOLTA`, `APPUNTAMENTO`, `IN_TIROCINIO`,
`FORM_RESTITUZIONE`, `RIAPERTO`. La mansione richiesta MUST essere indicata da una tipologia del catalogo oppure da un
testo libero, mai entrambi e mai nessuno dei due. Un ticket `SPECIAL` MUST riferire il post di bacheca da cui è nato;
un ticket fast-track MUST essere di tipo `SPECIAL`. Il timer SHALL registrare avvio, invio del promemoria e scadenza;
scadenza e avvio MUST essere presenti insieme. Azienda e zona della proposta si ricavano dalla mansione abbinata.

#### Scenario: Mansione richiesta doppia
- **WHEN** si salva un ticket con sia una tipologia del catalogo sia un testo libero
- **THEN** l'operazione viene rifiutata

#### Scenario: Segnalazione speciale senza post
- **WHEN** si salva un ticket `SPECIAL` senza riferimento a un post di bacheca
- **THEN** l'operazione viene rifiutata

#### Scenario: Stato non previsto
- **WHEN** si salva un ticket con uno stato non elencato
- **THEN** l'operazione viene rifiutata

### Requirement: Storico e blacklist del ticket
Il sistema SHALL conservare lo storico dei cambi di stato di ogni ticket (stato di partenza, stato di arrivo, istante,
autore, nota) e l'elenco delle aziende escluse per quel ticket, ciascuna al massimo una volta, con data e motivo.

#### Scenario: Azienda esclusa due volte
- **WHEN** si esclude per lo stesso ticket un'azienda già esclusa
- **THEN** l'operazione viene rifiutata

### Requirement: Mansione e blocco
Ogni mansione SHALL appartenere a un'azienda, a una tipologia del catalogo e a una zona, con stato `LIBERA` o
`BLOCCATA`. Una mansione SHALL essere assegnata a più segnalazioni, al massimo una per tipo di tirocinio: il database
MUST rifiutare la seconda assegnazione dello stesso tipo. Una segnalazione MUST essere assegnata al più a una mansione.
Lo stato SHALL essere `BLOCCATA` se e solo se la mansione ha almeno un'assegnazione, e la mansione MUST riferire una
delle segnalazioni assegnate.

#### Scenario: Mansione bloccata senza ticket
- **WHEN** si imposta una mansione a `BLOCCATA` senza indicare il ticket
- **THEN** l'operazione viene rifiutata

#### Scenario: Stesso ticket su due mansioni
- **WHEN** si tenta di far bloccare a un ticket una seconda mansione
- **THEN** l'operazione viene rifiutata

#### Scenario: Due assegnazioni dello stesso tipo
- **WHEN** si assegna la stessa mansione a due segnalazioni dello stesso tipo di tirocinio
- **THEN** il database rifiuta la seconda (`uq_ticket_job_slot_internship_type`)

### Requirement: Post di bacheca
Ogni post SHALL riferire una mansione (azienda e zona si ricavano da essa), avere stato `DRAFT`, `PUBLISHED` o `ARCHIVED`
e poter essere riservato a un progetto o pubblico. Un post `PUBLISHED` MUST avere la data di pubblicazione. Per ogni
mansione MUST esistere al massimo un post in stato `DRAFT` o `PUBLISHED`. I requisiti di età, se presenti, esprimono
vincoli del programma di finanziamento e MUST rispettare `age_min <= age_max`; ore settimanali e durata in mesi MUST
essere positive. Il sistema SHALL registrare quando un post riservato è stato reso pubblico e il ticket da cui è nato.

#### Scenario: Secondo post attivo sulla stessa mansione
- **WHEN** si crea un post in bozza per una mansione che ha già un post pubblicato
- **THEN** l'operazione viene rifiutata

#### Scenario: Pubblicato senza data
- **WHEN** si salva un post `PUBLISHED` senza data di pubblicazione
- **THEN** l'operazione viene rifiutata

#### Scenario: Post archiviato e nuovo post
- **WHEN** il post di una mansione è `ARCHIVED` e si crea un nuovo post per la stessa mansione
- **THEN** l'operazione è consentita

### Requirement: Tabelle di riferimento
Zone e tipologie di mansione SHALL essere tabelle con codice unico, nome e stato attivo/disattivo, condivise da
beneficiari, mansioni e segnalazioni.

#### Scenario: Zona duplicata
- **WHEN** si crea una zona con un codice già esistente
- **THEN** l'operazione viene rifiutata

### Requirement: Vincolo sulla segnalazione aperta
Il database SHALL garantire con l'indice unico parziale `uq_ticket_open_per_beneficiary` che ogni beneficiario abbia al
più un ticket in stato diverso da `FORM_RESTITUZIONE`.

#### Scenario: Secondo ticket aperto
- **WHEN** si inserisce un secondo ticket non concluso per lo stesso beneficiario
- **THEN** l'inserimento fallisce violando `uq_ticket_open_per_beneficiary`

#### Scenario: Ticket concluso
- **WHEN** il beneficiario ha solo ticket in `FORM_RESTITUZIONE`
- **THEN** l'inserimento di un nuovo ticket riesce

### Requirement: Dati del Registro Imprese nell'azienda
L'azienda SHALL poter avere i dati di una società del Registro Imprese (US-516):
- la partita IVA, di 11 cifre;
- il nome nel Registro;
- il comune della sede nel Registro;
- se la società è cancellata nel Registro;
- l'esito: proposta da valutare, partita IVA trascritta oppure scartata con «Non è lei».

Questi dati SHALL esserci tutti insieme o mancare tutti. Il database MUST rifiutarli altrimenti, con vincoli `CHECK`
con nome:
- `ck_company_registry_complete`, che chiede tutti i dati o nessuno;
- `ck_company_registry_vat_code`, che chiede 11 cifre;
- `ck_company_registry_outcome`, che ammette solo i tre esiti.

I dati del Registro MUST NOT contare per l'unicità della partita IVA dell'azienda: due aziende possono avere la stessa
società proposta.

#### Scenario: Dati a metà
- **WHEN** si salva un'azienda con la partita IVA del Registro e senza l'esito
- **THEN** il database rifiuta la riga con il vincolo `ck_company_registry_complete`

#### Scenario: Partita IVA del Registro non valida
- **WHEN** si salva un'azienda con la partita IVA del Registro «1234»
- **THEN** il database rifiuta la riga con il vincolo `ck_company_registry_vat_code`

#### Scenario: Stessa proposta per due aziende
- **WHEN** due aziende hanno la proposta della stessa società
- **THEN** il database le accetta entrambe

