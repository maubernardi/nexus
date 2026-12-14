## MODIFIED Requirements

### Requirement: Dati da completare
Un'azienda arrivata dal database attuale SHALL avere al posto dei dati che mancano i valori segnaposto:
- la P.IVA «00000000000»;
- il nome «Azienda senza nome n. ‹numero›».

Il sistema SHALL indicare per ogni azienda quali di questi dati sono da completare.
- **Nell'elenco delle aziende** SHALL comparire «Da completare» nella colonna del dato che manca, e l'elenco SHALL
  potersi filtrare sulle sole aziende da completare. Per un'azienda con una proposta del Registro Imprese da valutare,
  nella colonna della partita IVA SHALL comparire «Da valutare» al posto di «Da completare».
- **Nella scheda e nel dettaglio dell'abbinamento** SHALL comparire quali dati mancano, MUST NOT comparire la P.IVA
  segnaposto.

Registrazione e modifica dell'azienda MUST rifiutare con `400` sul campo:
- la P.IVA «00000000000»;
- un nome che comincia con «Azienda senza nome n.», senza distinguere maiuscole e minuscole.

Nella scheda i campi con il segnaposto SHALL aprirsi vuoti, così il salvataggio chiede i dati veri. Le altre sezioni
della scheda (legale rappresentante, codici ATECO, mansioni, note) SHALL restare modificabili.

#### Scenario: Azienda senza partita IVA nell'elenco
- **WHEN** l'operatore cerca un'azienda che ha la P.IVA «00000000000»
- **THEN** nella colonna della partita IVA compare «Da completare» al posto degli zeri

#### Scenario: Azienda da valutare nell'elenco
- **WHEN** l'operatore cerca un'azienda senza partita IVA con una proposta del Registro Imprese da valutare
- **THEN** nella colonna della partita IVA compare «Da valutare»

#### Scenario: Filtro sulle aziende da completare
- **WHEN** l'operatore sceglie «Solo le aziende da completare»
- **THEN** l'elenco mostra solo le aziende senza partita IVA o senza nome, e il filtro resta nell'indirizzo della
  pagina

#### Scenario: Scheda da completare
- **WHEN** l'operatore apre la scheda dell'azienda «Azienda senza nome n. 1234», che non ha la partita IVA
- **THEN** la pagina dice che mancano ragione sociale e partita IVA, e nel modulo i due campi sono vuoti e obbligatori

#### Scenario: Segnaposto rifiutato
- **WHEN** si registra o modifica un'azienda con la P.IVA «00000000000» o con il nome «azienda senza nome n. 12»
- **THEN** la risposta è `400` con l'errore sul campo `vatCode` o `name`, che chiede il dato vero, e nulla è salvato

#### Scenario: Completamento
- **WHEN** l'operatore inserisce ragione sociale e partita IVA vere e salva
- **THEN** l'azienda non è più da completare e l'audit registra i valori prima e dopo

## ADDED Requirements

### Requirement: Proposta del Registro Imprese nella scheda
Nella scheda di un'azienda senza partita IVA con una proposta del Registro Imprese SHALL esserci la sezione «Partita
IVA dal Registro Imprese». La sezione mostra:
- il nome, la partita IVA e il comune della sede della società nel Registro;
- «Cancellata nel Registro Imprese» se la società è cancellata, scritto e non affidato al solo colore;
- la fonte «Fonte: Registro Imprese, dati ad elevato valore (CC BY 4.0)».

Chi può modificare l'azienda, cioè il Call Center (un ADMIN solo se ha anche quel ruolo, US-118), SHALL poter
scegliere:
- «Usa questa partita IVA», che trascrive la partita IVA nell'azienda;
- «Non è lei», che toglie la proposta: l'azienda resta da completare.

Ogni scelta SHALL entrare nell'audit con l'autore, l'istante e la partita IVA proposta; «Usa questa partita IVA» anche
con la partita IVA prima e dopo. Il nome dell'azienda MUST NOT cambiare. Le due scelte MUST rifiutare con `409`:
- una versione dell'azienda superata;
- un'azienda che non ha più la proposta da valutare o che ha già la partita IVA.

«Usa questa partita IVA» MUST rifiutare con `409` anche una partita IVA che un'altra azienda ha già, con un
messaggio che lo dice.

#### Scenario: Usa questa partita IVA
- **WHEN** l'operatore apre la scheda di «Bar Sport», che ha la proposta di «BAR SPORT 2 S.N.C.», e preme «Usa questa
  partita IVA»
- **THEN** l'azienda ha la partita IVA della società, non è più da completare, il nome resta «Bar Sport» e l'audit
  registra la scelta con la partita IVA prima e dopo

#### Scenario: Proposta con la sede in un altro comune
- **WHEN** l'operatore apre la scheda di «Trattoria Da Gino» di Firenze, che ha la proposta di una società con la sede
  a Sesto Fiorentino
- **THEN** la sezione mostra il comune «SESTO FIORENTINO» con il nome e la partita IVA della società

#### Scenario: Non è lei
- **WHEN** l'operatore preme «Non è lei»
- **THEN** la sezione della proposta sparisce, l'azienda resta da completare e non è più da valutare

#### Scenario: Proposta già valutata da un collega
- **WHEN** un collega ha appena scelto «Non è lei» e l'operatore, con la scheda aperta da prima, preme «Usa questa
  partita IVA»
- **THEN** la risposta è `409` e un messaggio invita a ricaricare la pagina

#### Scenario: Partita IVA già di un'altra azienda
- **WHEN** l'operatore preme «Usa questa partita IVA» e un'altra azienda ha già quella partita IVA
- **THEN** la risposta è `409` con un messaggio che lo dice, e l'azienda resta com'era

### Requirement: Partita IVA trascritta dal Registro Imprese
Nella scheda di un'azienda la cui partita IVA è quella trascritta dal Registro Imprese, in automatico o con «Usa questa
partita IVA», SHALL comparire accanto alla partita IVA:
- che viene dal Registro Imprese, con il nome della società nel Registro;
- «Cancellata nel Registro Imprese» se la società è cancellata;
- la fonte «Fonte: Registro Imprese, dati ad elevato valore (CC BY 4.0)».

Se poi la partita IVA viene cambiata a mano, queste indicazioni MUST NOT comparire più.

#### Scenario: Società cancellata
- **WHEN** l'operatore apre la scheda di un'azienda con la partita IVA trascritta da una società cancellata
- **THEN** accanto alla partita IVA legge che viene dal Registro Imprese, il nome nel Registro, «Cancellata nel
  Registro Imprese» e la fonte

#### Scenario: Partita IVA cambiata a mano
- **WHEN** l'operatore cambia a mano la partita IVA trascritta e salva
- **THEN** accanto alla partita IVA non c'è più il Registro Imprese

### Requirement: Aziende da valutare nell'elenco
Nell'elenco delle aziende del Call Center SHALL esserci il filtro «Solo le aziende da valutare»: le aziende senza
partita IVA con una proposta del Registro Imprese. Il filtro SHALL restare nell'indirizzo della pagina come gli altri,
si SHALL combinare con la ricerca e gli altri filtri e SHALL essere tolto da «Azzera i filtri».

#### Scenario: Filtro da valutare
- **WHEN** l'operatore sceglie «Solo le aziende da valutare»
- **THEN** l'elenco mostra solo le aziende con una proposta da valutare e l'indirizzo ha `daValutare=1`

#### Scenario: Dopo la scelta
- **WHEN** l'operatore usa la partita IVA proposta o sceglie «Non è lei», e torna all'elenco filtrato
- **THEN** l'azienda non è più tra quelle da valutare
