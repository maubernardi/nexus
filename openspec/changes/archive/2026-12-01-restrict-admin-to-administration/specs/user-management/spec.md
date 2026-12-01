## ADDED Requirements

### Requirement: L'Admin solo per l'amministrazione
Il ruolo ADMIN SHALL dare l'amministrazione:
- utenti, progetti, cataloghi, calendario, modelli dei documenti e testi dei messaggi;
- registro degli accessi, beneficiari da anonimizzare, spostamento delle segnalazioni e sede di competenza;
- consultazione in sola lettura delle segnalazioni (vista «Tutte», dettaglio e cronologia) e dei beneficiari.

Il lavoro del Call Center MUST richiedere il ruolo CALL_CENTER:
- coda, presa in carico, subentro, abbinamento, mansioni compatibili ed esclusioni;
- fast-track e approvazione delle nuove tipologie;
- bacheca, aziende e mansioni, richieste di contatto.

Un utente che ha solo il ruolo ADMIN MUST ricevere `403` su queste API e non SHALL vederne le voci nel menu. I ticket in
carico a un utente che perde il ruolo CALL_CENTER MUST tornare liberi nella coda.

#### Scenario: Solo Admin
- **WHEN** un utente con il solo ruolo ADMIN prova a prendere in carico una segnalazione, ad aprire le aziende o la gestione
  della bacheca
- **THEN** la risposta è `403` e il menu non ha Aziende, Bacheca né Richieste di contatto

#### Scenario: Consultazione
- **WHEN** un utente con il solo ruolo ADMIN apre l'elenco delle segnalazioni
- **THEN** vede la vista «Tutte» e il dettaglio di ogni segnalazione, senza azioni del Call Center

#### Scenario: Admin e Operatore
- **WHEN** un utente con i ruoli ADMIN e CALL_CENTER lavora la coda
- **THEN** ha tutte le funzioni del Call Center e quelle dell'amministrazione

#### Scenario: Operatore tolto
- **WHEN** l'ADMIN toglie il ruolo CALL_CENTER a un utente che resta solo ADMIN e ha due ticket in carico
- **THEN** i due ticket tornano liberi nella coda
