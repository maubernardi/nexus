# project-reports Specification

## Purpose
Chi segue un progetto senza vedere le persone (il Supervisore) e chi lo coordina (il Coordinatore) ne scarica i numeri a
una data in un file Excel: beneficiari attivi, tirocini attivi e segnalazioni inserite (US-1411).
## Requirements
### Requirement: Chi scarica i report
I report di un progetto SHALL poterli scaricare il Supervisore, per i progetti di cui è Supervisore, e il Coordinatore,
per i progetti che coordina; chi è tutte e due le cose SHALL avere un solo elenco, con ogni progetto una volta, per nome.
Un progetto disattivato SHALL restare scaricabile, con l'indicazione «disattivato». Ogni altro progetto MUST rispondere
`404`, come uno che non esiste. L'Operatore del Call Center e l'ADMIN senza uno di quei ruoli MUST ricevere `403`. Chi
perde il ruolo MUST NOT scaricare più i report, anche se i progetti gli restano assegnati.

#### Scenario: Supervisore
- **WHEN** il Supervisore di POLIS chiede il report di POLIS, e poi quello di GOL
- **THEN** il primo si scarica, il secondo risponde `404`

#### Scenario: Coordinatore
- **WHEN** un Tutor di GOL e POLIS coordina solo GOL
- **THEN** la pagina «Report» gli propone solo GOL, e il report di POLIS risponde `404`

#### Scenario: Tutor che non coordina
- **WHEN** un Tutor che non coordina progetti apre l'indirizzo della pagina «Report»
- **THEN** vede «Accesso non consentito», e nel menu e nella Home non ha la voce «Report»

#### Scenario: Ruolo tolto
- **WHEN** l'ADMIN toglie il ruolo Supervisore a un Tutor che era Supervisore di POLIS
- **THEN** il report di POLIS gli risponde `404`

### Requirement: Scelta del periodo
La pagina «Report» SHALL chiedere il progetto, la data («Alla data», oggi se non si cambia) e, facoltativo, il giorno da
cui contare le segnalazioni («Dal»). Con un solo progetto SHALL proporlo già scelto. La data MUST NOT essere nel futuro e
«Dal» MUST NOT essere dopo la data: il modulo e l'API SHALL segnalarlo sul campo. Dopo lo scaricamento la pagina SHALL
dirlo con il nome del file.

#### Scenario: Report di oggi
- **WHEN** il Supervisore con il solo progetto POLIS apre «Report» e preme «Scarica il report (.xlsx)»
- **THEN** riceve il file di POLIS alla data di oggi e la pagina ne dice il nome

#### Scenario: Date non valide
- **WHEN** la data manca o è domani, o «Dal» è dopo la data
- **THEN** il campo segnala il problema e nessun file si scarica

### Requirement: Il file del report
Il report SHALL essere un file Excel (`.xlsx`) con un foglio per ciascun numero: «Beneficiari attivi», «Tirocini attivi»,
«Segnalazioni inserite». Ogni foglio SHALL riportare il progetto, la data, le voci con il loro numero e come si conta. Il
file MUST contenere solo numeri: mai nomi, codici, numeri di segnalazione o altri dati che riconoscano una persona. La
risposta MUST NOT essere conservata nelle cache.

#### Scenario: Contenuto
- **WHEN** si scarica il report di un progetto
- **THEN** il file ha i tre fogli, i numeri sono celle numeriche, le date sono date, e non c'è nessun dato di persone

#### Scenario: Progetto senza attività
- **WHEN** il progetto non ha prese in carico, tirocini né segnalazioni
- **THEN** il file si scarica con tutti i numeri a zero

### Requirement: Beneficiari attivi
«Beneficiari attivi» SHALL contare le persone con una presa in carico sul progetto aperta alla data scelta: avviata quel
giorno o prima, e non chiusa o chiusa quel giorno o dopo. Ogni persona SHALL contare una volta sola.

#### Scenario: Giorno della chiusura
- **WHEN** una presa in carico va dal 1° al 10 dicembre
- **THEN** la persona conta nei report dal 1° al 10 dicembre, non in quelli del 30 novembre e dell'11 dicembre

#### Scenario: Due prese in carico della stessa persona
- **WHEN** una persona lascia un Tutor e passa in carico a un altro Tutor dello stesso progetto nello stesso giorno
- **THEN** nel report di quel giorno conta una volta

### Requirement: Tirocini attivi
«Tirocini attivi» SHALL contare i tirocini del progetto avviati e non ancora conclusi alla data scelta: con la data di
inizio quel giorno o prima, e senza report di restituzione o con la fine effettiva quel giorno o dopo. La fine prevista
MUST NOT contare. I tirocini sospesi quel giorno SHALL contare, e la riga «di cui sospesi» SHALL dire quanti sono.

#### Scenario: Fine effettiva
- **WHEN** un tirocinio previsto fino al 31 dicembre si è concluso il 15 dicembre
- **THEN** conta nel report del 15 dicembre e non in quello del 16

#### Scenario: Oltre la fine prevista
- **WHEN** la fine prevista è passata ma il report di restituzione non c'è ancora
- **THEN** il tirocinio conta tra gli attivi

#### Scenario: Tirocinio sospeso
- **WHEN** un tirocinio è sospeso dal 24 al 31 dicembre e la data è il 27
- **THEN** conta tra gli attivi e nella riga «di cui sospesi»

#### Scenario: Inizio nel futuro
- **WHEN** il Tutor ha già avviato in NEXUS un tirocinio che comincia fra tre giorni
- **THEN** nel report di oggi non conta

### Requirement: Segnalazioni inserite
«Segnalazioni inserite» SHALL contare le segnalazioni del progetto inserite da «Dal» (o dall'inizio) alla data scelta,
estremi compresi secondo l'ora italiana, in tutto e per stato. Lo stato SHALL essere quello che la segnalazione aveva
alla fine della data scelta, non quello di oggi. Tutti gli stati SHALL comparire, anche con zero, nell'ordine del
percorso e con i nomi delle schermate.

#### Scenario: Stato alla data
- **WHEN** una segnalazione è stata acquisita il 5 dicembre e ha ricevuto la proposta il 12
- **THEN** nel report del 10 dicembre è «In lavorazione», in quello del 12 è «Proposta all'azienda»

#### Scenario: Periodo
- **WHEN** «Dal» è il 1° dicembre e la data è il 10 dicembre
- **THEN** si contano le segnalazioni inserite dal 1° al 10 dicembre compresi, e il foglio riporta i due giorni

#### Scenario: Senza «Dal»
- **WHEN** «Dal» è vuoto
- **THEN** si contano tutte le segnalazioni fino alla data, e nel foglio «Dal» riporta «inizio»

