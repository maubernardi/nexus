## MODIFIED Requirements

### Requirement: Conservazione e anonimizzazione
Il sistema SHALL segnare ogni notte «Da anonimizzare» i beneficiari senza attività da più del periodo di conservazione,
per ora 10 anni. L'attività SHALL contarsi dall'ultima attività delle segnalazioni del beneficiario, schede dei tirocini
comprese, dall'ultimo avvio di un tutoraggio, quando è registrato, e dall'ultimo incontro del diario registrato o
corretto, oppure dalla registrazione per chi non ha né segnalazioni né tutoraggi; la sola modifica della scheda del
beneficiario MUST NOT contare come attività. Una nuova attività SHALL togliere il segno; il controllo SHALL togliere il
segno anche a chi, dopo un allungamento del periodo, non è più senza attività da tutto il periodo. Il Tutor proprietario
e l'ADMIN SHALL vedere evidenziati e filtrare i beneficiari da anonimizzare e decidere: anonimizzarli, dopo una
conferma, oppure tenerne i dati per sempre con un motivo obbligatorio. L'anonimizzazione MUST lasciare di nome e cognome
solo le iniziali e cancellare CV, vincoli, le note degli incontri del diario e, dalle schede dei tirocini, codice
fiscale, data e luogo di nascita, residenza e note; i dati statistici MUST restare. Ogni passaggio SHALL essere
registrato nell'audit senza valori personali. Un beneficiario anonimizzato MUST NOT essere modificato né segnalato.

#### Scenario: Segno notturno
- **WHEN** l'ultima segnalazione di un beneficiario si è mossa più di 10 anni fa
- **THEN** il controllo della notte lo segna «Da anonimizzare», senza che il segno conti come attività

#### Scenario: Nuova attività
- **WHEN** una segnalazione del beneficiario segnato si muove, o il Tutor gli fa una segnalazione nuova, ne avvia il
  tutoraggio o registra un incontro nel diario
- **THEN** il beneficiario non è più da anonimizzare

#### Scenario: Incontro del diario
- **WHEN** un beneficiario registrato e in tutoraggio da più di 10 anni ha un incontro registrato un anno fa
- **THEN** il controllo della notte non lo segna

#### Scenario: Senza segnalazioni
- **WHEN** un beneficiario registrato 11 anni fa non ha mai avuto segnalazioni
- **THEN** il controllo della notte lo segna «Da anonimizzare»; registrato 3 anni fa, no

#### Scenario: Modifica della scheda
- **WHEN** il Tutor modifica la scheda di un beneficiario senza attività da più di 10 anni, segnato o no
- **THEN** il conteggio non riparte: il beneficiario è o resta «Da anonimizzare»

#### Scenario: Periodo allungato
- **WHEN** un beneficiario segnato con i 2 anni di prima ha avuto l'ultima segnalazione 3 anni fa
- **THEN** il controllo della notte gli toglie il segno e l'audit registra l'annullamento

#### Scenario: Anonimizzazione confermata
- **WHEN** il Tutor conferma l'anonimizzazione di Mario Rossi
- **THEN** restano «M» e «R», l'anno di nascita, la zona e gli altri dati statistici; vincoli, dati identificativi della
  scheda del tirocinio e note degli incontri sono cancellati e l'audit non contiene i valori

#### Scenario: Dati tenuti
- **WHEN** l'ADMIN sceglie di tenere i dati senza scrivere il motivo
- **THEN** la richiesta è rifiutata; con il motivo i dati si tengono e il beneficiario non viene più segnato

#### Scenario: Chi decide
- **WHEN** un altro Tutor o un operatore prova a decidere su un beneficiario, o qualcuno decide su un beneficiario non
  da anonimizzare
- **THEN** la richiesta è rifiutata
