# beneficiary-registry Specification

## Purpose
Permette ai Tutor di censire i beneficiari (tirocinanti) partendo dal codice fiscale, prendendoli in carico in un loro
progetto attivo (US-208), e ai ruoli autorizzati di consultarli. La scheda del beneficiario raccoglie anche nascita e
residenza per i documenti del tirocinio, con dati validi e accesso limitato ai soli aventi diritto.
## Requirements
### Requirement: Registrazione del beneficiario
Un utente con ruolo `TUTOR` SHALL poter censire un beneficiario (fino all'11/12 «registrare»; US-208). Al censimento
sono obbligatori:
- nome, cognome, codice fiscale, sesso e anno di nascita;
- la presa in carico: un progetto tra i progetti attivi del Tutor e la data di avvio, scelta da chi censisce;
- l'ente che lo ha in carico, obbligatorio per la presa in carico.

Tutti gli altri dati SHALL potersi inserire già al censimento e sono facoltativi (PO, 11/12): zona di residenza, tipi di
patente, mezzo proprio, iscrizione al collocamento mirato (L. 68/99), nazionalità, cittadinanza, mezzo di trasporto,
titolo di studio, vincoli, lingue, contatti, case manager, data e luogo di nascita, residenza. Zona di residenza e mezzo
di trasporto servono poi per inserire la segnalazione (US-209, vedi `ticket-submission`).

Il beneficiario e la sua presa in carico SHALL nascere insieme, o nessuno dei due: la presa in carico segue le regole di
«Prendi in carico», è del Tutor che censisce e ha il diario se il progetto ha il tutoraggio acceso. Il Tutor che
censisce SHALL diventare il proprietario. Utenti con altri ruoli MUST NOT censire beneficiari. L'audit SHALL registrare
il censimento (`CREATE`) e la presa in carico (`TUTORING_STARTED`), senza dati personali.

#### Scenario: Registrazione riuscita
- **WHEN** Mario Rossi, Tutor di GOL, censisce un beneficiario con i dati obbligatori, GOL, la data di oggi e l'ente
  «Comune di Firenze»
- **THEN** il sistema risponde 201 con il beneficiario censito, proprietario Mario Rossi, in carico a Mario Rossi in GOL
  da oggi, e la pagina dice «Beneficiario censito»

#### Scenario: Ruolo non autorizzato
- **WHEN** un operatore Call Center tenta di censire un beneficiario
- **THEN** il sistema risponde 403

#### Scenario: Presa in carico mancante o non valida
- **WHEN** il Tutor censisce senza scegliere il progetto, oppure con un progetto non suo, una data futura o senza ente
- **THEN** la richiesta è rifiutata con l'errore sul campo, e né il beneficiario né la presa in carico sono salvati

#### Scenario: Dati facoltativi
- **WHEN** il Tutor censisce un beneficiario senza zona, patente, mezzo proprio e L. 68/99
- **THEN** il beneficiario è censito e quei dati risultano non indicati

### Requirement: Validazione dei dati del beneficiario
Il sistema SHALL rifiutare con 400 e l'indicazione dei campi errati i dati non validi:
- campi obbligatori mancanti;
- anno di nascita nel futuro o precedente al 1900, data di nascita non passata;
- nazionalità o cittadinanza non ISO 3166-1 alpha-2, lingua non ISO 639-1, lingua ripetuta;
- livello o valori codificati non ammessi;
- zona indicata inesistente o disattivata, comune della residenza inesistente.

Il possesso della patente SHALL essere dedotto dalla presenza di almeno un tipo di patente quando la patente è indicata;
la patente SHALL potersi lasciare non indicata.

#### Scenario: Anno di nascita futuro
- **WHEN** un Tutor invia un anno di nascita successivo all'anno corrente
- **THEN** il sistema risponde 400 con un errore sul campo `birthYear`

#### Scenario: Lingua ripetuta
- **WHEN** un Tutor indica due volte la stessa lingua
- **THEN** il sistema risponde 400 con un errore sul campo `languages`

#### Scenario: Patente dedotta dai tipi
- **WHEN** un Tutor indica i tipi di patente B e CQC
- **THEN** il beneficiario risulta in possesso di patente

#### Scenario: Data di nascita futura
- **WHEN** un Tutor invia la data di nascita di domani
- **THEN** il sistema risponde 400 con un errore sul campo `birthDate`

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

### Requirement: Modulo accessibile di registrazione
Il modulo del censimento e della modifica SHALL associare a ogni campo un'etichetta visibile, indicare in testo i campi
obbligatori, mostrare gli errori accanto ai campi e in un riepilogo in cima al modulo con collegamenti ai campi,
annunciare il riepilogo alle tecnologie assistive e spostarvi il focus all'invio non riuscito. Nel censimento il modulo
SHALL avere la sezione «Presa in carico» con progetto, data di avvio ed ente. Il modulo SHALL essere utilizzabile solo
da tastiera e senza scroll orizzontale a 320 px.

#### Scenario: Invio con errori
- **WHEN** il Tutor invia il modulo senza cognome
- **THEN** il focus si sposta sul riepilogo degli errori, che contiene un collegamento al campo Cognome, e il campo è
  marcato come non valido

#### Scenario: Un solo progetto
- **WHEN** un Tutor con il solo progetto attivo GOL apre il modulo del censimento
- **THEN** la sezione «Presa in carico» mostra GOL già scelto e la data di oggi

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

### Requirement: Conservazione e anonimizzazione
Il sistema SHALL segnare ogni notte «Da anonimizzare» i beneficiari senza attività da più del periodo di conservazione,
per ora 10 anni. L'attività SHALL contarsi dall'ultima attività delle segnalazioni del beneficiario, schede dei tirocini
comprese, dall'ultimo avvio di un tutoraggio, quando è registrato, e dall'ultimo incontro del diario registrato o
corretto, oppure dalla registrazione per chi non ha né segnalazioni né tutoraggi; la sola modifica della scheda del
beneficiario MUST NOT contare come attività. Una nuova attività SHALL togliere il segno; il controllo SHALL togliere il
segno anche a chi, dopo un allungamento del periodo, non è più senza attività da tutto il periodo. Il Tutor proprietario
e l'ADMIN SHALL vedere evidenziati e filtrare i beneficiari da anonimizzare e decidere: anonimizzarli, dopo una
conferma, oppure tenerne i dati per sempre con un motivo obbligatorio. L'anonimizzazione MUST lasciare di nome e cognome
solo le iniziali e cancellare CV, vincoli, le note degli incontri del diario, dalla scheda del beneficiario codice
fiscale, data e luogo di nascita e residenza, e dalle schede dei tirocini le note; i dati statistici MUST restare, anno
di nascita compreso. Ogni passaggio SHALL essere registrato nell'audit senza valori personali. Un beneficiario
anonimizzato MUST NOT essere modificato né segnalato.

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
- **WHEN** il Tutor conferma l'anonimizzazione di Mario Rossi, nato il 10/12/1985 a Firenze
- **THEN** restano «M» e «R», l'anno 1985, la zona e gli altri dati statistici; vincoli, codice fiscale, data e luogo di
  nascita, residenza e note degli incontri sono cancellati e l'audit non contiene i valori

#### Scenario: Dati tenuti
- **WHEN** l'ADMIN sceglie di tenere i dati senza scrivere il motivo
- **THEN** la richiesta è rifiutata; con il motivo i dati si tengono e il beneficiario non viene più segnato

#### Scenario: Chi decide
- **WHEN** un altro Tutor o un operatore prova a decidere su un beneficiario, o qualcuno decide su un beneficiario non
  da anonimizzare
- **THEN** la richiesta è rifiutata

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

### Requirement: Codice fiscale del beneficiario
La scheda del beneficiario SHALL avere il codice fiscale, obbligatorio al censimento e in modifica: è l'unico posto in
cui NEXUS tiene il codice fiscale del beneficiario (US-208). Il codice SHALL essere controllato nella struttura
ufficiale e nel carattere di controllo, anche con le omocodie, e salvato in maiuscolo. Due beneficiari MUST NOT avere lo
stesso codice fiscale; il rifiuto MUST NOT dire chi segue l'altro beneficiario. Un beneficiario senza codice fiscale
SHALL risultare «da completare» nell'elenco e nella scheda, e il codice SHALL essere chiesto alla prima modifica o nella
finestra «Prendi in carico». La scheda del tirocinio e i documenti SHALL usare il codice della scheda del beneficiario.
Il codice MUST NOT finire nei log né nei valori dell'audit, e l'anonimizzazione SHALL cancellarlo.

#### Scenario: Registrazione con il codice fiscale
- **WHEN** il Tutor censisce un beneficiario con il codice `rssmra85t10a562s`
- **THEN** il beneficiario è salvato con `RSSMRA85T10A562S`

#### Scenario: Codice non valido o mancante
- **WHEN** il Tutor scrive un codice con il carattere di controllo sbagliato, o lo lascia vuoto
- **THEN** il campo segnala l'errore e nulla viene salvato

#### Scenario: Codice già registrato
- **WHEN** il Tutor censisce, o modifica, un beneficiario con il codice di un beneficiario che esiste già
- **THEN** il campo dice che il codice è già censito, senza dire chi lo segue, e nulla viene salvato

#### Scenario: Beneficiario da completare
- **WHEN** un beneficiario registrato prima di questa regola non ha il codice fiscale
- **THEN** l'elenco e la scheda lo mostrano «da completare», e alla prima modifica o presa in carico il codice è
  richiesto

#### Scenario: Scheda del tirocinio
- **WHEN** il Tutor apre la scheda del tirocinio di un beneficiario con il codice fiscale
- **THEN** la scheda mostra il codice del beneficiario in sola lettura, e il documento lo riporta

#### Scenario: Anonimizzazione
- **WHEN** il beneficiario viene anonimizzato
- **THEN** il codice fiscale si cancella

### Requirement: Censimento a partire dal codice fiscale
La pagina «Censimento del beneficiario» SHALL chiedere prima il solo codice fiscale (PO, 11/12), per non censire due
volte la stessa persona. Il codice SHALL essere controllato nella struttura e nel carattere di controllo prima di
cercare, e MUST viaggiare nel corpo della richiesta, mai nell'URL. Se un beneficiario non anonimizzato ha già quel
codice, la pagina SHALL mostrare nome, cognome e anno di nascita, con «Apri la scheda» se l'utente la vede già e con la
sezione «Presa in carico» per prenderlo in carico, senza aprire il modulo. Altrimenti la pagina SHALL aprire il modulo
del censimento con il codice già scritto, spostando il focus sul titolo del modulo. Dal modulo SHALL potersi tornare a
cambiare il codice.

#### Scenario: Codice nuovo
- **WHEN** il Tutor scrive un codice fiscale valido che nessun beneficiario ha e preme «Continua»
- **THEN** si apre il modulo del censimento con quel codice già scritto e il focus va sul titolo del modulo

#### Scenario: Codice già censito
- **WHEN** il Tutor scrive il codice fiscale di un beneficiario seguito da un collega di un altro progetto
- **THEN** la pagina mostra nome, cognome e anno di nascita e la sezione «Presa in carico», non il modulo

#### Scenario: Codice di un beneficiario che vede
- **WHEN** il Tutor scrive il codice fiscale di un beneficiario che ha censito lui
- **THEN** la pagina mostra anche «Apri la scheda»

#### Scenario: Codice non valido
- **WHEN** il Tutor scrive un codice con il carattere di controllo sbagliato
- **THEN** il campo segnala l'errore, il focus resta sul campo e non si cerca

### Requirement: Nascita e residenza nella scheda del beneficiario
La scheda del beneficiario SHALL avere tutti i dati della persona, anche data e luogo di nascita e residenza, con il
comune scelto dall'elenco ufficiale, la via e il numero civico (US-208). Sono tutti facoltativi. Con la data di nascita
l'anno di nascita SHALL essere quello della data. La data di nascita MUST essere passata, e il codice fiscale MUST
corrispondere alla data di nascita quando ci sono entrambi. Questi dati MUST NOT finire nei log né nei valori
dell'audit: l'audit dice solo che sono cambiati. La residenza SHALL essere una voce sola dell'audit, cambiata se cambia
una delle sue parti. I dati che la scheda del tirocinio aveva già SHALL passare nella scheda del beneficiario: quelli
della scheda del tirocinio più recente, solo dove la scheda del beneficiario non li ha. Poi SHALL essere cancellati
dalle schede dei tirocini.

#### Scenario: Data di nascita e anno
- **WHEN** il Tutor salva la data di nascita 10/12/1985 con l'anno 1990
- **THEN** il beneficiario ha la data 10/12/1985 e l'anno 1985

#### Scenario: Codice fiscale e data di nascita
- **WHEN** il codice fiscale indica un'altra data di nascita
- **THEN** il campo del codice fiscale lo segnala e nulla è salvato

#### Scenario: Residenza
- **WHEN** il Tutor sceglie «Sesto Fiorentino (FI)», scrive «Via Gramsci» e «12» e salva
- **THEN** la scheda mostra la residenza e l'audit registra `residence` solo come cambiata

#### Scenario: Dati della scheda del tirocinio
- **WHEN** un beneficiario senza data di nascita ha due schede del tirocinio, la più recente con il 10/12/1985
- **THEN** dopo la migrazione la sua scheda ha il 10/12/1985 e le schede dei tirocini non hanno più la data

#### Scenario: Codice fiscale di un altro
- **WHEN** la scheda del tirocinio di un beneficiario senza codice fiscale ha un codice che un altro beneficiario ha già
- **THEN** la migrazione non lo copia e il beneficiario resta «da completare»

### Requirement: Dati non indicati
Un dato facoltativo non inserito SHALL comparire «Non indicato» nella scheda del beneficiario, e la zona nell'elenco
dei beneficiari e nel dettaglio della segnalazione. Per la patente SHALL essere distinto «Non indicato» da «Nessuna».
Nelle API il dato non indicato SHALL mancare.

#### Scenario: Scheda con i dati mancanti
- **WHEN** il Tutor apre la scheda di un beneficiario censito senza zona, patente, mezzo proprio e L. 68/99
- **THEN** la scheda dice «Non indicato» per ciascuno

#### Scenario: Senza patente
- **WHEN** il Tutor indica che il beneficiario non ha la patente
- **THEN** la scheda dice «Nessuna», non «Non indicato»

