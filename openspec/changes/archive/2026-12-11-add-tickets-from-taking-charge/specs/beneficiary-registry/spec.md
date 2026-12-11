## MODIFIED Requirements

### Requirement: Consultazione dei beneficiari
Un Tutor SHALL poter elencare solo i beneficiari che ha registrato e quelli che ha in carico, con ricerca per nome e
cognome, zona di residenza e numero dell'eventuale segnalazione aperta, e aprirne la scheda. I beneficiari che ha
registrato ma non ha in carico SHALL restare nell'elenco in sola lettura (PO, 10/12): chi registra dà la visibilità, non
diritti. Per ognuno l'elenco SHALL dire il progetto in cui il Tutor lo ha in carico, se lo ha. Il dettaglio di un
beneficiario, con i dati completi, SHALL essere visibile solo al Tutor che lo ha registrato, al Tutor della presa in
carico aperta, ai Tutor dei progetti in cui il beneficiario ha segnalazioni o prese in carico, al Call Center e
all'ADMIN; negli altri casi il sistema MUST rispondere 404 senza rivelare l'esistenza del beneficiario. Il controllo
SHALL essere nelle API.

#### Scenario: Elenco del Tutor
- **WHEN** un Tutor richiede l'elenco dei beneficiari
- **THEN** riceve solo i beneficiari che ha registrato e quelli che ha in carico, con il progetto della presa in carico,
  non quelli dei colleghi, neppure dello stesso progetto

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
- **WHEN** un Tutor prende in carico il beneficiario registrato da un collega di un altro progetto
- **THEN** il beneficiario compare nel suo elenco e ne vede la scheda completa

#### Scenario: Registrato ma non in carico
- **WHEN** il Tutor apre la scheda di un beneficiario che ha registrato e che non ha in carico
- **THEN** vede i dati completi, senza "Modifica"

### Requirement: Modifica del beneficiario
Il sistema SHALL consentire la modifica dei dati di un beneficiario, CV compreso, solo al Tutor che lo ha in carico
(US-1414, PO 10/12), con le stesse regole della registrazione; chi lo ha registrato MUST NOT modificarlo se non lo ha in
carico. Un beneficiario anonimizzato MUST NOT essere modificato, e la risposta SHALL dirlo prima di ogni altro
controllo. Il sistema SHALL registrare nell'audit autore, istante e i soli nomi dei campi cambiati, senza valori.

#### Scenario: Modifica del proprietario
- **WHEN** il Tutor che ha in carico il beneficiario ne cambia nome e iscrizione L. 68/99
- **THEN** i dati sono aggiornati e l'audit contiene un evento `UPDATE` con i campi `firstName` e `hasLaw68`, senza
  valori

#### Scenario: Nessuna modifica
- **WHEN** il Tutor che ha in carico il beneficiario salva senza cambiare nulla
- **THEN** non si aggiunge alcun evento di audit

#### Scenario: Non proprietario
- **WHEN** un Tutor dello stesso progetto, o il Call Center, prova a modificare il beneficiario
- **THEN** la risposta è `403`; per un Tutor che non lo vede è `404`

#### Scenario: Tutoraggio aperto di un collega
- **WHEN** il Tutor che ha registrato il beneficiario prova a modificarlo mentre è in carico a un collega
- **THEN** la risposta è `403` e la scheda non mostra «Modifica»; la modifica è del Tutor della presa in carico

#### Scenario: Registrato ma non in carico
- **WHEN** il Tutor che ha registrato il beneficiario prova a modificarlo senza averlo in carico
- **THEN** la risposta è `403` con «Solo il Tutor che ha in carico il beneficiario ne modifica la scheda», e la scheda
  non mostra «Modifica»

### Requirement: Curriculum del beneficiario
Il Tutor che ha in carico il beneficiario SHALL poter caricare, sostituire e togliere il suo CV (US-1414). Il CV MUST
essere un PDF, riconosciuto dal contenuto, di al massimo 5 MB. Il CV SHALL potersi scaricare solo da chi vede il
beneficiario (chi lo ha registrato, il Tutor della presa in carico, i Tutor dei progetti delle sue segnalazioni, Call
Center, ADMIN), sempre come allegato. L'anonimizzazione MUST cancellare il CV; un beneficiario anonimizzato MUST NOT
avere un CV. Ogni caricamento, sostituzione e rimozione SHALL essere registrato nell'audit senza il nome del file.

#### Scenario: Caricamento
- **WHEN** il Tutor che ha in carico il beneficiario carica un PDF di 300 KB
- **THEN** la scheda mostra nome e dimensione del CV e chi vede il beneficiario può scaricarlo

#### Scenario: File non valido
- **WHEN** il Tutor carica un'immagine rinominata in `.pdf`, oppure un PDF di 6 MB
- **THEN** il caricamento è rifiutato con «Il CV deve essere un file PDF» o «Il CV supera i 5 MB»

#### Scenario: Chi non lo vede
- **WHEN** un Tutor che non vede il beneficiario chiede il CV
- **THEN** la risposta è `404`; un operatore che prova a caricarlo riceve `403`

#### Scenario: Anonimizzazione
- **WHEN** un beneficiario con il CV viene anonimizzato
- **THEN** il CV è cancellato e non se ne può caricare un altro

### Requirement: Contatti e presa in carico
Il Tutor che ha in carico il beneficiario SHALL poter indicare, nella sezione «Ente e case manager» della scheda, tutti
facoltativi: mail e telefono, l'ente che lo ha in carico (dal catalogo degli enti attivi) e il case manager (nome, sede
operativa, telefono, mail). L'ente MUST NOT cambiare mentre il beneficiario ha un tirocinio aperto, cioè una
segnalazione non in FORM_RESTITUZIONE con la scheda del tirocinio. Mentre il beneficiario è preso in carico l'ente MUST
NOT potersi togliere, perché è obbligatorio per la presa in carico (PO, 10/12; US-1413). Il case manager SHALL potersi
sostituire anche durante il tirocinio, ma durante un tirocinio di inclusione aperto nome, mail e telefono MUST NOT
essere svuotati. Nell'audit SHALL comparire solo quali campi sono cambiati; l'anonimizzazione MUST cancellare contatti,
ente e case manager.

#### Scenario: Ente e case manager
- **WHEN** il Tutor indica l'ente «Comune di Firenze» e il case manager con nome, mail e telefono
- **THEN** la sezione «Ente e case manager» della scheda li mostra e l'audit registra i campi cambiati senza i valori

#### Scenario: Ente bloccato
- **WHEN** il Tutor cambia l'ente di un beneficiario con un tirocinio aperto, oppure toglie l'ente a un beneficiario
  preso in carico
- **THEN** il campo segnala che l'ente non si può cambiare durante il tirocinio, o togliere durante la presa in carico,
  e nulla è salvato

#### Scenario: Case manager durante l'inclusione
- **WHEN** il Tutor svuota la mail del case manager durante un tirocinio di inclusione aperto
- **THEN** il campo segnala che è obbligatoria durante il tirocinio di inclusione

#### Scenario: Anonimizzazione
- **WHEN** un beneficiario con contatti, ente e case manager viene anonimizzato
- **THEN** questi dati sono cancellati
