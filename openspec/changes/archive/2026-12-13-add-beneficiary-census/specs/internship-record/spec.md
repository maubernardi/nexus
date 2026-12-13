## MODIFIED Requirements

### Requirement: Scheda del tirocinio del Tutor
Il Tutor della segnalazione SHALL poter compilare la scheda amministrativa del tirocinio dopo l'appuntamento fissato e
correggerla in qualunque momento, anche a tirocinio avviato. La scheda contiene:
- tipo di tirocinio, data di inizio, data di fine prevista, sede (l'orario è la griglia oraria di US-1002);
- uno o più tutor aziendali, con nome e recapito;
- il codice ATECO scelto tra quelli dell'azienda;
- periodi di sospensione;
- note.

Codice fiscale, data e luogo di nascita e residenza del beneficiario SHALL stare nella scheda del beneficiario (US-208):
la scheda del tirocinio SHALL mostrarli in sola lettura, con il collegamento alla scheda del beneficiario, e MUST NOT
riceverli né salvarli.

La scheda SHALL potersi salvare anche incompleta. Solo il Tutor della segnalazione SHALL leggerla e modificarla: gli
altri utenti, Call Center e ADMIN compresi, MUST NOT accedervi.

#### Scenario: Primo salvataggio parziale
- **WHEN** il Tutor, con l'appuntamento fissato, salva la scheda con il solo tipo di tirocinio e la data di inizio
- **THEN** la scheda è salvata e, riaprendola, mostra quei dati con gli altri campi vuoti

#### Scenario: Tirocinio avviato
- **WHEN** il Tutor corregge la sede nella scheda di un tirocinio già avviato
- **THEN** la modifica è salvata

#### Scenario: Prima dell'appuntamento
- **WHEN** il Tutor apre la scheda di una segnalazione con la proposta appena accolta
- **THEN** la richiesta è rifiutata: la scheda si compila dopo l'appuntamento fissato

#### Scenario: Altri utenti
- **WHEN** un altro Tutor dello stesso progetto, l'operatore del Call Center o l'ADMIN aprono la scheda
- **THEN** l'accesso è negato

#### Scenario: Modifica concorrente
- **WHEN** il Tutor salva la scheda con una versione superata
- **THEN** il salvataggio è rifiutato con un conflitto e nulla cambia

#### Scenario: Dati della persona dalla scheda del beneficiario
- **WHEN** il Tutor apre la scheda del tirocinio di un beneficiario nato il 10/12/1985 a Firenze
- **THEN** la scheda mostra la data e il luogo di nascita in sola lettura, con il collegamento alla scheda del
  beneficiario, senza campi per modificarli

### Requirement: Controlli sui dati della scheda
La scheda MUST controllare i dati presenti:
- la fine prevista non precede l'inizio;
- il tipo di tirocinio è attivo;
- il codice ATECO è dell'azienda della segnalazione;
- ogni tutor aziendale ha il nome.

Il controllo tra codice fiscale e data di nascita SHALL farsi nella scheda del beneficiario, dove stanno entrambi
(US-208).

I periodi di sospensione MUST avere inizio e fine nell'ordine giusto, MUST NOT sovrapporsi e MUST stare dentro il
periodo del tirocinio quando le date sono note. Il database MUST impedire le sovrapposizioni.

#### Scenario: Sospensioni sovrapposte
- **WHEN** il Tutor indica una sospensione dal 22/12 al 6/1 e un'altra dal 6/1 al 10/1
- **THEN** il campo della seconda segnala la sovrapposizione e nulla è salvato

#### Scenario: Codice fiscale e data di nascita
- **WHEN** il codice fiscale indica un'altra data di nascita
- **THEN** lo segnala il campo del codice fiscale della scheda del beneficiario, al salvataggio di quella scheda

#### Scenario: Codice ATECO di un'altra azienda
- **WHEN** il Tutor sceglie un codice ATECO che non è dell'azienda della segnalazione
- **THEN** la scelta è rifiutata

### Requirement: Appuntamento fallito dopo la compilazione
Se l'appuntamento con l'azienda non va a buon fine, i dati della scheda riguardavano quell'azienda e MUST essere
azzerati, con l'azzeramento registrato nell'audit. I dati della persona stanno nella scheda del beneficiario e SHALL
restare (US-208).

#### Scenario: Scheda dopo l'appuntamento fallito
- **WHEN** il Tutor registra l'appuntamento non andato a buon fine di una segnalazione con la scheda compilata
- **THEN** la scheda non ha più tipo, date, sede, ATECO, tutor aziendali, sospensioni e note, e la scheda del
  beneficiario conserva codice fiscale, nascita e residenza

### Requirement: Audit della scheda
Ogni salvataggio con modifiche SHALL essere registrato nell'audit della segnalazione con autore e istante. I dati del
tirocinio SHALL comparire con i valori. Per i dati personali (tutor aziendali, note) l'audit MUST registrare solo che
sono cambiati; quelli del beneficiario si registrano nell'audit della sua scheda. La cronologia della segnalazione SHALL
mostrare l'aggiornamento della scheda, senza dati.

#### Scenario: Audit senza dati personali
- **WHEN** il Tutor salva le note della scheda e la data di inizio
- **THEN** l'audit registra la data di inizio con il valore e le note solo come cambiate

### Requirement: Scheda completa per l'avvio
La scheda SHALL indicare che cosa manca per avviare il tirocinio, in base ai dati salvati. Per l'avvio servono:
- tipo di tirocinio, data di inizio, data di fine prevista, sede, codice ATECO;
- almeno un tutor aziendale e la griglia oraria con almeno un giorno;
- codice fiscale, data e luogo di nascita e residenza del beneficiario, dalla sua scheda;
- il legale rappresentante dell'azienda con codice fiscale, nascita e residenza.

I dati del beneficiario che mancano SHALL avere il collegamento alla scheda del beneficiario, dove si completano.
Sospensioni e note MUST NOT essere richieste.

#### Scenario: Elenco di ciò che manca
- **WHEN** il Tutor apre la scheda del tirocinio di un beneficiario senza codice fiscale, con la scheda senza tutor
  aziendali
- **THEN** la pagina elenca proprio questi due dati: il codice fiscale con il collegamento alla scheda del beneficiario,
  i tutor aziendali con il collegamento al campo

#### Scenario: Legale rappresentante incompleto
- **WHEN** il legale rappresentante dell'azienda è indicato senza codice fiscale
- **THEN** la pagina dice che i suoi dati vanno completati dal Call Center

### Requirement: Sede e residenza con il comune
Nella scheda del tirocinio la sede SHALL avere l'indirizzo e il comune scelto dall'elenco ufficiale. La residenza del
beneficiario, con comune, via e numero civico, SHALL stare nella scheda del beneficiario (US-208). Per l'avvio del
tirocinio la sede MUST avere indirizzo e comune e la residenza MUST avere comune, via e numero civico: se manca una
parte, la scheda indica la sede o la residenza tra i dati mancanti. L'audit SHALL registrare la sede con i valori e la
residenza solo come cambiata. L'anonimizzazione del beneficiario MUST cancellare tutta la residenza.

#### Scenario: Residenza completa
- **WHEN** la scheda del beneficiario ha la residenza «Via Gramsci» «12» a «Sesto Fiorentino (FI)»
- **THEN** la scheda del tirocinio mostra la residenza e non la elenca tra i dati mancanti

#### Scenario: Sede senza comune
- **WHEN** la scheda ha l'indirizzo della sede ma non il comune
- **THEN** la sede è tra i dati che mancano per l'avvio

#### Scenario: Residenza già inserita come testo libero
- **WHEN** una scheda del tirocinio compilata prima di US-1007 aveva la residenza solo come testo
- **THEN** dopo la migrazione il testo è nella via della scheda del beneficiario, comune e numero civico sono vuoti e la
  residenza è tra i dati mancanti

#### Scenario: Anonimizzazione
- **WHEN** il beneficiario viene anonimizzato
- **THEN** comune, via e numero civico della residenza nella scheda del beneficiario sono cancellati
