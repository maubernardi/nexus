## MODIFIED Requirements

### Requirement: Scelta del periodo
La pagina «Report» SHALL chiedere il progetto, poi, facoltativo, il giorno da cui contare le segnalazioni e le
statistiche («Dal») e infine la data dei numeri («Al», oggi se non si cambia): «Dal» SHALL venire sempre prima di «Al».
Con un solo progetto SHALL proporlo già scelto. La data MUST NOT essere nel futuro e «Dal» MUST NOT essere dopo «Al»: il
modulo e l'API SHALL segnalarlo sul campo. Dopo lo scaricamento la pagina SHALL dirlo con il nome del file.

#### Scenario: Report di oggi
- **WHEN** il Supervisore con il solo progetto POLIS apre «Report» e preme «Scarica il report (.xlsx)»
- **THEN** riceve il file di POLIS alla data di oggi e la pagina ne dice il nome

#### Scenario: Date non valide
- **WHEN** «Al» manca o è domani, o «Dal» è dopo «Al»
- **THEN** il campo segnala il problema e nessun file si scarica

### Requirement: Il file del report
Il report SHALL essere un file Excel (`.xlsx`) con un foglio per tema, in quest'ordine: «Beneficiari attivi», «Tirocini
attivi», «Segnalazioni inserite», «Sesso», «Fasce d’età», «Nazionalità», «Zona di residenza», «Titolo di studio»,
«Patente e veicolo proprio», «Legge 68 del 1999», «Ente di presa in carico», «Mansioni richieste», «Esiti», «Tempi».
Ogni foglio SHALL riportare il progetto, la data o il periodo, le voci con i loro numeri e come si conta. Il file MUST
contenere solo numeri, percentuali e medie: mai nomi di persone, codici, numeri di segnalazione, testi liberi o righe di
singole persone. I numeri SHALL comparire sempre, anche con pochissime persone. La risposta MUST NOT essere conservata
nelle cache.

#### Scenario: Contenuto
- **WHEN** si scarica il report di un progetto
- **THEN** il file ha i quattordici fogli, i numeri e le percentuali sono celle numeriche, le date sono date, e non c'è
  nessun nome di persona

#### Scenario: Progetto senza attività
- **WHEN** il progetto non ha prese in carico, tirocini né segnalazioni
- **THEN** il file si scarica con tutti i numeri a zero, e le percentuali e le medie vuote

#### Scenario: Una persona sola
- **WHEN** nel periodo il progetto ha una sola persona in carico
- **THEN** i fogli sulle persone riportano le sue voci con 1 e 100%

## ADDED Requirements

### Requirement: Statistiche sulle persone in carico
I fogli da «Sesso» a «Ente di presa in carico» SHALL contare le persone con una presa in carico sul progetto aperta
almeno un giorno tra «Dal» (o dall'inizio) e la data, compreso il giorno della chiusura, ognuna una volta sola, con i
dati che hanno oggi nella scheda. Ogni foglio SHALL riportare il totale delle persone e, per ogni voce, il numero e la
percentuale sul totale. Chi non ha il dato nella scheda SHALL contare in una voce sua («Non indicato») e nelle
percentuali. Le voci degli elenchi chiusi SHALL comparire anche con zero; nazionalità, zone ed enti SHALL comparire dal
più frequente.

#### Scenario: In carico da prima di «Dal»
- **WHEN** una persona è in carico dal 20 novembre, «Dal» è il 1° dicembre e la data è il 10 dicembre
- **THEN** la persona conta

#### Scenario: Presa in carico chiusa
- **WHEN** una presa in carico si è chiusa il 1° dicembre, e un'altra il 30 novembre, con «Dal» il 1° dicembre
- **THEN** conta solo la persona della prima

#### Scenario: Due prese in carico
- **WHEN** una persona è stata presa in carico due volte sul progetto nel periodo
- **THEN** conta una volta

#### Scenario: Dato mancante
- **WHEN** di due persone una non ha la zona di residenza
- **THEN** «Zona di residenza» riporta la zona dell'altra con 1 e 50%, e «Non indicato» con 1 e 50%

### Requirement: Fasce d'età
«Fasce d’età» SHALL contare le persone fino a 24 anni, da 25 a 34, da 35 a 44, da 45 a 54, e da 55 in su. L'età SHALL
essere quella compiuta alla data scelta, con la data di nascita; se nella scheda c'è solo l'anno, SHALL essere l'anno
della data scelta meno l'anno di nascita.

#### Scenario: Con la data di nascita
- **WHEN** una persona nata il 20 dicembre 2001 è nel report del 19 dicembre 2026, e poi in quello del 20
- **THEN** nel primo ha 24 anni («Fino a 24 anni»), nel secondo 25 («Da 25 a 34 anni»)

#### Scenario: Con il solo anno
- **WHEN** di una persona si conosce solo l'anno di nascita, 2001, e la data è il 19 dicembre 2026
- **THEN** conta in «Da 25 a 34 anni»

### Requirement: Mansioni richieste
«Mansioni richieste» SHALL contare le segnalazioni del progetto inserite nel periodo, estremi compresi secondo l'ora
italiana, per mansione del catalogo, dalla più richiesta, con la percentuale. Una segnalazione con una mansione scritta
a mano MUST NOT contare finché aspetta l'approvazione del Call Center; dopo SHALL contare con la mansione confermata.

#### Scenario: Mansione da approvare
- **WHEN** una segnalazione ha la mansione «Tecnico del suono» scritta a mano e in attesa di approvazione
- **THEN** non conta, e «Tecnico del suono» non è nel file

#### Scenario: Mansione approvata
- **WHEN** il Call Center approva la mansione
- **THEN** la segnalazione conta con quella mansione

### Requirement: Esiti
«Esiti» SHALL contare le prese in carico del progetto chiuse nel periodo, in tutto e per esito («Concluso», «Abbandono»,
«Inserito al lavoro»), e i tirocini conclusi nel periodo secondo la fine effettiva, in tutto, con assunzione e senza. Le
percentuali SHALL essere sul totale del proprio gruppo. Contano i fatti avvenuti nel periodo, anche se la presa in
carico o il tirocinio erano cominciati prima.

#### Scenario: Chiusura nel periodo
- **WHEN** una presa in carico avviata a ottobre si chiude il 10 dicembre come «Inserito al lavoro», e «Dal» è il 1°
  dicembre
- **THEN** conta nel report del 10 dicembre, non in quello del 9

#### Scenario: Tirocinio con assunzione
- **WHEN** nel periodo si concludono quattro tirocini e uno porta all'assunzione
- **THEN** «Con assunzione» riporta 1 e 25%, «Senza assunzione» 3 e 75%

### Requirement: Tempi
«Tempi» SHALL riportare i giorni di calendario che passano in media dalla segnalazione alla prima proposta dell'azienda,
per le proposte fatte nel periodo, e dalla segnalazione all'inizio del tirocinio, per i tirocini iniziati nel periodo,
ognuno con il numero di segnalazioni su cui è fatta la media. Una segnalazione riaperta SHALL contare con la prima
proposta. Senza segnalazioni la media SHALL restare vuota.

#### Scenario: Media
- **WHEN** nel periodo due segnalazioni ricevono la prima proposta dopo 10 e dopo 15 giorni
- **THEN** la riga della proposta riporta 12,5 giorni e 2 segnalazioni

#### Scenario: Segnalazione riaperta
- **WHEN** una segnalazione riceve una proposta a novembre, si riapre e ne riceve un'altra a dicembre
- **THEN** conta a novembre, e non nel report con «Dal» il 1° dicembre

#### Scenario: Nessuna proposta
- **WHEN** nel periodo nessuna segnalazione riceve una proposta
- **THEN** la media è vuota e il numero di segnalazioni è 0
