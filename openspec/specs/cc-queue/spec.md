# cc-queue Specification

## Purpose
Coda di lavoro del Call Center: le segnalazioni da acquisire e lavorare, in ordine equo, con priorità alle speciali.
Dal 10/12 il Call Center «acquisisce» le segnalazioni: «presa in carico» è solo del Tutor sul beneficiario (US-406).
## Requirements
### Requirement: Contenuto e ordine della coda
Il sistema SHALL mostrare al Call Center e all'ADMIN, nella vista "Da acquisire" della Home (predefinita per
questi ruoli), i ticket aperti non assegnati a un operatore, esclusi quelli in attesa di approvazione della tipologia,
ordinati mettendo prima i fast-track e poi dal più vecchio al più recente. Oltre ai ticket `NUOVA` e alle speciali
`IN_LAVORAZIONE` non assegnate, la coda comprende i ticket tornati liberi perché l'operatore che li aveva acquisiti è
stato disattivato o è diventato Tutor (US-105), in qualunque fase: chi li acquisisce MUST seguirli dalla fase in
cui erano, senza che lo stato cambi. Il Tutor SHALL NOT accedere a questa vista.

#### Scenario: Nuova segnalazione in coda
- **WHEN** un Tutor invia una segnalazione
- **THEN** il ticket compare in "Da acquisire" dopo i fast-track e dopo i ticket arrivati prima

#### Scenario: Fast-track in cima
- **WHEN** la coda contiene un ticket fast-track arrivato dopo alcuni ticket normali
- **THEN** il fast-track è il primo e ha un badge con il testo "Fast-track"

#### Scenario: Ticket assegnati o avanzati
- **WHEN** un ticket è assegnato a un operatore, in qualunque fase, oppure è in attesa di approvazione della tipologia
- **THEN** non compare in "Da acquisire"

#### Scenario: Ticket tornato in coda
- **WHEN** l'operatore di un ticket in stato APPUNTAMENTO viene disattivato e un collega lo prende dalla coda
- **THEN** il ticket è del collega, resta in APPUNTAMENTO e l'acquisizione è nella cronologia

#### Scenario: Accesso del Tutor
- **WHEN** un Tutor chiede all'API la vista "Da acquisire"
- **THEN** la risposta è `400` e l'interfaccia non gli mostra questa vista

### Requirement: Filtri della coda
La coda e le altre viste della Home SHALL essere filtrabili per stato e per progetto, senza filtro per zona (nota del
PO del 24/10). I filtri SHALL essere riportati nell'indirizzo della pagina e il numero di risultati SHALL essere
annunciato alle tecnologie assistive.

#### Scenario: Filtro per progetto
- **WHEN** l'operatore sceglie un progetto
- **THEN** l'elenco mostra solo i ticket di quel progetto, l'indirizzo contiene il filtro e viene annunciato il numero
  di segnalazioni

#### Scenario: Filtro per stato
- **WHEN** l'operatore sceglie uno stato
- **THEN** l'elenco mostra solo i ticket in quello stato

#### Scenario: Filtro non valido
- **WHEN** l'API riceve un identificativo di progetto non valido
- **THEN** la risposta è `400`

### Requirement: Vista accessibile
L'elenco SHALL essere una tabella dati accessibile (didascalia, intestazioni di colonna e di riga), ottimizzata per
desktop e utilizzabile a 320 px senza scorrimento orizzontale della pagina; SHALL indicare quando la vista è vuota.

#### Scenario: Coda vuota
- **WHEN** non ci sono ticket da acquisire con i filtri scelti
- **THEN** la pagina lo dice al posto della tabella

### Requirement: Presa in carico
Il sistema SHALL permettere a Call Center e ADMIN di acquisire una segnalazione della coda indicando la versione
vista: il ticket passa in `IN_LAVORAZIONE`, è assegnato all'operatore, esce dalla coda e l'azione è registrata nella
cronologia e nell'audit. Se la segnalazione è già assegnata o è cambiata nel frattempo, il sistema SHALL rispondere
`409` senza modificarla.

#### Scenario: Presa in carico riuscita
- **WHEN** un operatore acquisisce una segnalazione `NUOVA`
- **THEN** il ticket è `IN_LAVORAZIONE`, assegnato a lui, non compare più nella coda e l'audit registra `TAKE_CHARGE`
  con stato prima/dopo e operatore assegnato

#### Scenario: Collega più veloce
- **WHEN** due operatori acquisiscono la stessa segnalazione partendo dalla stessa versione
- **THEN** il primo riesce e il secondo riceve `409` e vede un messaggio che lo spiega, con la coda aggiornata

#### Scenario: Ruolo non autorizzato
- **WHEN** un Tutor tenta l'acquisizione
- **THEN** la risposta è `403`

### Requirement: Le mie lavorazioni
Il sistema SHALL mostrare all'operatore, nella vista "Acquisite da me" della Home, le segnalazioni aperte assegnate a
lui, dalla più vecchia, in una tabella accessibile come quella della coda.

#### Scenario: Dopo la presa in carico
- **WHEN** l'operatore ha acquisito una segnalazione
- **THEN** la trova in "Acquisite da me", e un altro operatore non la vede tra le proprie

