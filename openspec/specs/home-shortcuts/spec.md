# home-shortcuts Specification

## Purpose
Nella Home ognuno trova subito le funzioni principali dei suoi ruoli, sopra l'elenco delle segnalazioni (US-1315); da
ogni pagina che si apre dalla Home si torna con «Torna alla Home» (US-1413).
## Requirements
### Requirement: Funzioni principali nella Home
La Home SHALL mostrare in cima, sotto il titolo «Home», le funzioni principali dei ruoli della persona: fino a quattro
pulsanti grandi per ruolo e alcuni collegamenti più piccoli. Con più ruoli le funzioni SHALL essere raggruppate per
ruolo, nell'ordine Tutor, Operatore, Amministratore, e ogni funzione SHALL comparire una volta sola, come pulsante
grande se lo è in uno dei ruoli. Il Coordinamento e «Report» (US-1411) SHALL comparire al Tutor solo se coordina un
progetto, «I miei beneficiari in carico» al Tutor con un progetto attivo o con una presa in carico aperta (US-1413),
«Censisci un beneficiario» solo al Tutor con un progetto attivo, perché il censimento apre la presa in carico (US-208).
Sotto le funzioni SHALL restare l'elenco delle segnalazioni con le sue viste e i filtri.

#### Scenario: Tutor
- **WHEN** un Tutor senza progetti attivi apre la Home
- **THEN** vede i pulsanti grandi «Nuova segnalazione», «I miei beneficiari», «Bacheca», e i collegamenti «Aziende» e
  «Le mie richieste di contatto»; senza ruoli raggruppati e senza «Censisci un beneficiario»

#### Scenario: Tutor con il tutoraggio
- **WHEN** un Tutor di GOL, con o senza il tutoraggio acceso, apre la Home
- **THEN** tra i pulsanti grandi vede anche «I miei beneficiari in carico», prima di «Bacheca», e «I miei beneficiari»
  ha accanto «Censisci un beneficiario»

#### Scenario: Coordinatore
- **WHEN** un Tutor che coordina un progetto apre la Home
- **THEN** tra i collegamenti più piccoli vede anche «Coordinamento» e «Report»; se è anche Supervisore, «Report» compare
  solo come pulsante grande del gruppo «Supervisore»

#### Scenario: Operatore
- **WHEN** un Operatore apre la Home e ci sono 3 segnalazioni e 2 richieste di contatto da acquisire
- **THEN** vede «Coda delle segnalazioni» con 3, «Segnalazioni acquisite da me», «Richieste di contatto» con 2,
  «Aziende» con «Nuova azienda», e il collegamento «Bacheca»; il numero fa parte del nome del pulsante

#### Scenario: Amministratore
- **WHEN** l'ADMIN apre la Home e 4 beneficiari sono da anonimizzare
- **THEN** vede «Utenti» con «Nuovo utente», «Progetti e cataloghi», «Beneficiari da anonimizzare» con 4, che apre
  l'elenco già filtrato, «Modelli dei documenti», e i collegamenti «Testi dei messaggi», «Calendario» e «Accessi
  falliti»

#### Scenario: Tutor e Operatore
- **WHEN** una persona Tutor e Operatore apre la Home
- **THEN** vede il gruppo «Tutor territoriale» e il gruppo «Operatore Call Center»; «Bacheca» compare solo come pulsante
  grande del Tutor e «Aziende» solo come pulsante grande dell'Operatore

### Requirement: Numero dei beneficiari da anonimizzare
Il sistema SHALL dare all'ADMIN il numero dei beneficiari da anonimizzare senza l'elenco di tutti i beneficiari. Gli altri
ruoli MUST NOT ottenerlo.

#### Scenario: Conteggio
- **WHEN** l'ADMIN chiede quanti beneficiari sono da anonimizzare e il controllo notturno ne ha segnati 2
- **THEN** la risposta è 2; un beneficiario tenuto o anonimizzato non conta

#### Scenario: Altri ruoli
- **WHEN** un Tutor o un Operatore chiede il numero
- **THEN** la risposta è `403`

### Requirement: Ritorno alla Home
Le pagine che si aprono dalla Home e dal menu (elenchi, pannelli e moduli di inserimento) SHALL avere sopra il titolo il
collegamento «Torna alla Home» (PO, 10/12). Le schede, che hanno già il loro ritorno all'elenco o alla pagina di
partenza, e la Home stessa MUST NOT averlo.

#### Scenario: Da una sezione
- **WHEN** un Tutor apre «I miei beneficiari in carico» dalla Home
- **THEN** sopra il titolo c'è «Torna alla Home», che riporta alla Home

#### Scenario: Una scheda
- **WHEN** il Tutor apre la scheda di un beneficiario
- **THEN** c'è il ritorno della scheda e non «Torna alla Home»

### Requirement: Home del Supervisore
La Home del Supervisore SHALL avere, sotto il titolo «Home», il solo pulsante grande «Report», che apre la pagina
«Report». Chi ha solo il ruolo Supervisore MUST NOT vedere l'elenco delle segnalazioni, e la Home MUST NOT chiedere
segnalazioni né progetti per l'elenco. Con altri ruoli il gruppo «Supervisore» SHALL venire dopo quelli degli altri
ruoli, e l'elenco delle segnalazioni SHALL restare quello degli altri ruoli.

#### Scenario: Solo Supervisore
- **WHEN** un utente con il solo ruolo Supervisore apre la Home
- **THEN** vede il pulsante «Report» e nessun elenco delle segnalazioni, e la Home non riceve errori `403`

#### Scenario: Tutor e Supervisore
- **WHEN** una persona Tutor e Supervisore apre la Home
- **THEN** vede il gruppo «Tutor territoriale», poi il gruppo «Supervisore» con «Report», e sotto l'elenco delle
  segnalazioni del Tutor

