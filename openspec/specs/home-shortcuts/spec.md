# home-shortcuts Specification

## Purpose
Nella Home ognuno trova subito le funzioni principali dei suoi ruoli, sopra l'elenco delle segnalazioni (US-1315).
## Requirements
### Requirement: Funzioni principali nella Home
La Home SHALL mostrare in cima, sotto il titolo «Home», le funzioni principali dei ruoli della persona: fino a quattro
pulsanti grandi per ruolo e alcuni collegamenti più piccoli. Con più ruoli le funzioni SHALL essere raggruppate per
ruolo, nell'ordine Tutor, Operatore, Amministratore, e ogni funzione SHALL comparire una volta sola, come pulsante grande
se lo è in uno dei ruoli. Il Coordinamento SHALL comparire solo a chi coordina un progetto, «I miei tutoraggi» solo al
Tutor con un progetto con il tutoraggio o con un tutoraggio aperto. Sotto le funzioni SHALL restare l'elenco delle
segnalazioni con le sue viste e i filtri.

#### Scenario: Tutor
- **WHEN** un Tutor senza progetti con il tutoraggio apre la Home
- **THEN** vede i pulsanti grandi «Nuova segnalazione», «I miei beneficiari» con «Nuovo beneficiario», «Bacheca», e i
  collegamenti «Aziende» e «Le mie richieste di contatto»; senza ruoli raggruppati

#### Scenario: Tutor con il tutoraggio
- **WHEN** un Tutor di GOL, con il tutoraggio acceso, apre la Home
- **THEN** tra i pulsanti grandi vede anche «I miei tutoraggi», prima di «Bacheca»

#### Scenario: Operatore
- **WHEN** un Operatore apre la Home e ci sono 3 segnalazioni e 2 richieste di contatto da prendere in carico
- **THEN** vede «Coda delle segnalazioni» con 3, «Segnalazioni in carico a me», «Richieste di contatto» con 2,
  «Aziende» con «Nuova azienda», e il collegamento «Bacheca»; il numero fa parte del nome del pulsante

#### Scenario: Amministratore
- **WHEN** l'ADMIN apre la Home e 4 beneficiari sono da anonimizzare
- **THEN** vede «Utenti» con «Nuovo utente», «Progetti e cataloghi», «Beneficiari da anonimizzare» con 4, che apre
  l'elenco già filtrato, «Modelli dei documenti», e i collegamenti «Testi dei messaggi», «Calendario» e «Accessi falliti»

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

