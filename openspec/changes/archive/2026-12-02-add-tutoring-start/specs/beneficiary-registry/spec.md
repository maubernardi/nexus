## MODIFIED Requirements

### Requirement: Consultazione dei beneficiari
Un Tutor SHALL poter elencare solo i beneficiari di cui è proprietario e quelli di cui ha un tutoraggio aperto, con
ricerca per nome e cognome, zona di residenza e numero dell'eventuale segnalazione aperta, e aprirne la scheda. Il
dettaglio di un beneficiario, con i dati completi, SHALL essere visibile solo al Tutor proprietario, al Tutor del
tutoraggio aperto, ai Tutor dei progetti in cui il beneficiario ha segnalazioni o tutoraggi, al Call Center e all'ADMIN;
negli altri casi il sistema MUST rispondere 404 senza rivelare l'esistenza del beneficiario. Il controllo SHALL essere
nelle API.

#### Scenario: Elenco del Tutor
- **WHEN** un Tutor richiede l'elenco dei beneficiari
- **THEN** riceve solo i beneficiari di cui è proprietario e quelli di cui ha un tutoraggio aperto, non quelli dei
  colleghi, neppure dello stesso progetto

#### Scenario: Ricerca
- **WHEN** il Tutor cerca "verdi lucia" in "I miei beneficiari"
- **THEN** l'elenco mostra solo "Verdi Lucía" e il conteggio è annunciato

#### Scenario: Collega di progetto
- **WHEN** un Tutor assegnato al progetto di una segnalazione del beneficiario ne apre la scheda
- **THEN** vede nome, cognome e gli altri dati, senza "Modifica"

#### Scenario: Dettaglio di un beneficiario altrui
- **WHEN** un Tutor assegnato solo ad altri progetti richiede il dettaglio di un beneficiario di un altro Tutor
- **THEN** il sistema risponde 404

#### Scenario: Tutor del tutoraggio
- **WHEN** un Tutor avvia il tutoraggio di un beneficiario di un collega di un altro progetto
- **THEN** il beneficiario compare nel suo elenco e ne vede la scheda completa

### Requirement: Modifica del beneficiario
Il sistema SHALL consentire la modifica dei dati di un beneficiario, CV compreso, solo al Tutor del tutoraggio aperto
oppure, senza tutoraggio aperto, al Tutor proprietario (Q14), con le stesse regole della registrazione; SHALL registrare
nell'audit autore, istante e i soli nomi dei campi cambiati, senza valori.

#### Scenario: Modifica del proprietario
- **WHEN** il proprietario cambia nome e iscrizione L. 68/99
- **THEN** i dati sono aggiornati e l'audit contiene un evento `UPDATE` con i campi `firstName` e `hasLaw68`, senza valori

#### Scenario: Nessuna modifica
- **WHEN** il proprietario salva senza cambiare nulla
- **THEN** non si aggiunge alcun evento di audit

#### Scenario: Non proprietario
- **WHEN** un Tutor dello stesso progetto, o il Call Center, prova a modificare il beneficiario
- **THEN** la risposta è `403`; per un Tutor che non lo vede è `404`

#### Scenario: Tutoraggio aperto di un collega
- **WHEN** il proprietario prova a modificare un suo beneficiario in tutoraggio con un collega
- **THEN** la risposta è `403` e la scheda non mostra «Modifica»; la modifica è del Tutor del tutoraggio

### Requirement: Conservazione e anonimizzazione
Il sistema SHALL segnare ogni notte «Da anonimizzare» i beneficiari senza attività da più del periodo di conservazione,
per ora 10 anni. L'attività SHALL contarsi dall'ultima attività delle segnalazioni del beneficiario, schede dei
tirocini comprese, e dall'ultimo avvio di un tutoraggio, oppure dalla registrazione per chi non ha né segnalazioni né
tutoraggi; la sola modifica della scheda del beneficiario
MUST NOT contare come attività. Una nuova attività SHALL togliere il segno; il controllo SHALL togliere il segno anche a
chi, dopo un allungamento del periodo, non è più senza attività da tutto il periodo. Il Tutor proprietario e l'ADMIN
SHALL vedere evidenziati e filtrare i beneficiari da anonimizzare e decidere: anonimizzarli, dopo una conferma, oppure
tenerne i dati per sempre con un motivo obbligatorio. L'anonimizzazione MUST lasciare di nome e cognome solo le iniziali
e cancellare CV, vincoli e, dalle schede dei tirocini, codice fiscale, data e luogo di nascita, residenza e note; i dati
statistici MUST restare. Ogni passaggio SHALL essere registrato nell'audit senza valori personali. Un beneficiario
anonimizzato MUST NOT essere modificato né segnalato.

#### Scenario: Segno notturno
- **WHEN** l'ultima segnalazione di un beneficiario si è mossa più di 10 anni fa
- **THEN** il controllo della notte lo segna «Da anonimizzare», senza che il segno conti come attività

#### Scenario: Nuova attività
- **WHEN** una segnalazione del beneficiario segnato si muove, o il Tutor gli fa una segnalazione nuova o ne avvia il
  tutoraggio
- **THEN** il beneficiario non è più da anonimizzare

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
- **THEN** restano «M» e «R», l'anno di nascita, la zona e gli altri dati statistici; vincoli e dati identificativi della
  scheda del tirocinio sono cancellati e l'audit non contiene i valori

#### Scenario: Dati tenuti
- **WHEN** l'ADMIN sceglie di tenere i dati senza scrivere il motivo
- **THEN** la richiesta è rifiutata; con il motivo i dati si tengono e il beneficiario non viene più segnato

#### Scenario: Chi decide
- **WHEN** un altro Tutor o un operatore prova a decidere su un beneficiario, o qualcuno decide su un beneficiario non
  da anonimizzare
- **THEN** la richiesta è rifiutata
