# reference-data Specification

## Purpose
Fornisce ai moduli dell'applicazione gli elenchi di riferimento condivisi (zone, tipologie di mansione), limitati alle
voci attive.
## Requirements
### Requirement: Elenchi di riferimento
Il sistema SHALL esporre agli utenti autenticati gli elenchi delle zone e delle tipologie di mansione **attive**, con
identificativo, codice e nome, ordinati per nome.

#### Scenario: Voce disattivata
- **WHEN** una zona è disattivata
- **THEN** non compare nell'elenco delle zone

### Requirement: Zone iniziali
Il sistema SHALL fornire in ogni ambiente, come zone iniziali attive, i quartieri di Firenze con il nome preceduto da
"Firenze " (Firenze Novoli, Firenze Isolotto, Firenze Legnaia, Firenze Rifredi, Firenze Campo di Marte, Firenze Santa
Croce, Firenze Oltrarno, Firenze Galluzzo, Firenze Le Piagge, Firenze Rovezzano, Firenze Le Cure, Firenze Trespiano,
Firenze Sorgane, Firenze Casellina, Firenze Soffiano, Firenze Serpiolle, Firenze Castello, Firenze San Niccolò, Firenze
Varlungo, Firenze Santo Spirito, Firenze Due Strade, Firenze Porta al Prato, Firenze San Giovanni, Firenze Statuto,
Firenze Europa, Firenze Gavinana, Firenze San Lorenzo, Firenze San Frediano, Firenze San Miniato, Firenze San Marco) e i
comuni dell'hinterland senza prefisso (Scandicci, Sesto Fiorentino, Campi Bisenzio, Borgo San Lorenzo, Scarperia e San
Piero, Vicchio, Dicomano, Bagno a Ripoli, Impruneta, Fiesole).

#### Scenario: Ambiente nuovo
- **WHEN** l'applicazione parte su un database vuoto, senza dati demo
- **THEN** l'elenco delle zone contiene le 40 zone iniziali, con i quartieri preceduti da "Firenze "

#### Scenario: Demo esistente
- **WHEN** l'applicazione parte su un database demo con le zone segnaposto
- **THEN** le zone segnaposto sono disattivate e nessun beneficiario o mansione demo vi resta collegato

#### Scenario: Quartiere e comune omonimi
- **WHEN** l'utente apre l'elenco delle zone
- **THEN** distingue "Firenze San Lorenzo" (quartiere) da "Borgo San Lorenzo" (comune)

### Requirement: Gestione dei cataloghi
L'ADMIN SHALL poter aggiungere, rinominare, disattivare e riattivare zone e tipologie di mansione da una pagina
dedicata, senza rilasci. Le voci MUST NOT essere cancellate: una voce disattivata non è più selezionabile per le scelte
nuove ma resta sui dati che la usano. Il codice si ricava dal nome alla creazione e poi non cambia. Tra le voci attive
il nome MUST essere unico, senza distinguere maiuscole e minuscole. Ogni modifica SHALL essere registrata nell'audit.

#### Scenario: Nuova zona
- **WHEN** l'ADMIN aggiunge la zona «Sesto Fiorentino»
- **THEN** la zona è attiva con il codice `SESTO_FIORENTINO`, compare nei menu degli altri moduli e la creazione è
  nell'audit

#### Scenario: Nome già presente
- **WHEN** l'ADMIN aggiunge «fiesole» e la zona attiva «Fiesole» esiste già
- **THEN** il campo segnala che «Fiesole» è già nel catalogo

#### Scenario: Disattivazione
- **WHEN** l'ADMIN disattiva una zona usata da un beneficiario
- **THEN** la zona non compare più nei menu per le scelte nuove, ma il beneficiario la mantiene

#### Scenario: Solo l'ADMIN
- **WHEN** un operatore del Call Center chiede la gestione dei cataloghi
- **THEN** la risposta è `403`

### Requirement: Tipi di tirocinio
L'ADMIN SHALL gestire il catalogo dei tipi di tirocinio con le stesse regole di zone e tipologie: aggiunta, nuovo
nome, disattivazione e riattivazione, audit, nessuna cancellazione. Le voci iniziali SHALL essere Curriculare,
Extracurriculare, Di inclusione e Di inserimento socio-terapeutico. I tipi attivi SHALL essere disponibili per la scheda
del tirocinio.

#### Scenario: Voci iniziali
- **WHEN** l'ADMIN apre la pagina "Cataloghi"
- **THEN** la sezione "Tipi di tirocinio" mostra le quattro voci iniziali, attive

#### Scenario: Tipo disattivato
- **WHEN** l'ADMIN disattiva un tipo
- **THEN** il tipo non è più tra quelli che si possono scegliere nella scheda del tirocinio

### Requirement: Cataloghi del report di restituzione
L'ADMIN SHALL gestire le formule di assunzione e i motivi della mancata assunzione come gli altri cataloghi:
aggiunta, nuovo nome, disattivazione e riattivazione, con l'audit. Il sistema SHALL partire con le voci provvisorie
indicate dal PO (Q6). Il report di restituzione SHALL proporre solo le voci attive.

#### Scenario: Voci iniziali
- **WHEN** l'ADMIN apre la pagina "Cataloghi"
- **THEN** trova le formule (tempo determinato 3, 6 e 12 mesi, tempo indeterminato, contratto a chiamata, prestazione
  occasionale) e i tre motivi della mancata assunzione

#### Scenario: Motivo disattivato
- **WHEN** l'ADMIN disattiva un motivo della mancata assunzione
- **THEN** il motivo non è più tra quelli proposti per il report, ma resta sui report che lo usano

### Requirement: Progetti nei cataloghi
L'ADMIN SHALL gestire i progetti finanziati nella pagina «Cataloghi», con le stesse regole degli altri cataloghi:
aggiunta, nuovo nome, disattivazione e riattivazione, codice ricavato dal nome, nome unico tra i progetti attivi,
audit di ogni modifica. Un progetto disattivato MUST NOT essere selezionabile per una nuova segnalazione né nei
filtri; le segnalazioni che già lo usano MUST restare consultabili con il loro progetto.

#### Scenario: Nuovo progetto
- **WHEN** l'ADMIN aggiunge il progetto «FSE+ Inclusione 2027»
- **THEN** il progetto è attivo con il codice `FSE_INCLUSIONE_2027`, si può assegnare ai Tutor e la creazione è
  nell'audit

#### Scenario: Progetto disattivato
- **WHEN** l'ADMIN disattiva un progetto che ha già delle segnalazioni
- **THEN** il Tutor non lo trova più tra i progetti della nuova segnalazione e una segnalazione con quel progetto è
  rifiutata, ma le segnalazioni esistenti restano consultabili con il loro progetto

### Requirement: Comuni e province
Il sistema SHALL conoscere i comuni e le province italiane con il loro periodo di validità. L'ADMIN SHALL caricarli dal
file dell'ISTAT «Elenco dei comuni italiani», indicando la data da cui il file vale, e SHALL vedere l'anteprima delle
differenze (comuni e province nuovi, soppressi, cambiati di nome, codice o provincia) prima di confermare. Alla conferma
ogni versione soppressa o cambiata MUST chiudersi alla data indicata e la nuova versione MUST aprirsi da quella data;
nessuna versione MUST essere cancellata. Il comune MUST essere identificato dal codice catastale. Un file non
riconosciuto o incompleto, o una data non successiva all'ultimo caricamento, MUST essere rifiutato con il motivo. Ogni
caricamento SHALL essere registrato nell'audit. Gli utenti autenticati SHALL poter cercare i comuni validi per nome,
dalla seconda lettera, con la sigla della provincia.

#### Scenario: Primo caricamento
- **WHEN** l'ADMIN controlla il file ISTAT su un elenco vuoto
- **THEN** l'anteprima indica tutti i comuni e le province come nuovi e, alla conferma, la ricerca «sesto f» trova
  «Sesto Fiorentino (FI)»

#### Scenario: Comune cambiato
- **WHEN** l'ADMIN carica un file in cui un comune ha un nuovo nome o una nuova provincia
- **THEN** l'anteprima lo indica tra i cambiati; dopo la conferma la versione precedente vale fino alla data del
  caricamento e la ricerca trova solo il nuovo nome

#### Scenario: Comune soppresso
- **WHEN** l'ADMIN carica un file senza un comune presente nell'elenco
- **THEN** il comune è tra i soppressi e, dopo la conferma, non compare più nella ricerca ma la sua versione resta

#### Scenario: File sbagliato
- **WHEN** l'ADMIN carica un file che non è l'elenco dell'ISTAT, oppure un elenco con pochi comuni
- **THEN** il caricamento è rifiutato con il motivo e l'elenco non cambia

#### Scenario: Data non valida
- **WHEN** l'ADMIN indica una data non successiva a quella dell'ultimo caricamento
- **THEN** il caricamento è rifiutato

#### Scenario: Solo l'ADMIN carica
- **WHEN** un Tutor chiede di caricare il file
- **THEN** la risposta è `403`; la ricerca invece gli è permessa

### Requirement: Sedi di competenza
L'ADMIN SHALL gestire il catalogo delle sedi di competenza con le regole degli altri cataloghi (aggiunta, nuovo nome,
disattivazione e riattivazione, audit, nessuna cancellazione) e SHALL indicare per ogni sede uno o più progetti. Una
sede MUST NOT essere legata a un comune. Le voci iniziali SHALL essere Firenze, Borgo San Lorenzo e Sesto Fiorentino,
del progetto GOL.

#### Scenario: Sede per più progetti
- **WHEN** l'ADMIN assegna la sede «Firenze» ai progetti GOL e POLIS
- **THEN** la sede vale per entrambi i progetti e la modifica è nell'audit

#### Scenario: Sede disattivata
- **WHEN** l'ADMIN disattiva una sede
- **THEN** non si può più scegliere, ma resta dove è già usata

### Requirement: Tipi di tirocinio per progetto
L'ADMIN SHALL indicare per ogni progetto i tipi di tirocinio ammessi; un progetto senza tipi indicati SHALL ammettere
tutti i tipi attivi. GOL SHALL partire con Extracurriculare e Di inclusione. Ogni modifica SHALL essere nell'audit.

#### Scenario: GOL
- **WHEN** l'ADMIN apre i tipi ammessi di GOL
- **THEN** sono Extracurriculare e Di inclusione

#### Scenario: Nessuna limitazione
- **WHEN** l'ADMIN toglie tutti i tipi a un progetto
- **THEN** il progetto ammette tutti i tipi attivi

### Requirement: Enti di presa in carico
L'ADMIN SHALL gestire il catalogo degli enti che hanno in carico i beneficiari con le regole degli altri cataloghi e,
per ogni ente, SHALL poter indicare tipologia, codice fiscale o partita IVA, sede legale, legale rappresentante (nome,
qualifica, luogo e data di nascita) e referente per la convenzione (nome, telefono, mail); i dati sono facoltativi. Le
voci iniziali SHALL essere Comune di Firenze, Società della Salute di Firenze, Società della Salute Mugello e Società
della Salute Fiorentina Nord Ovest, senza dati di persone. Ogni modifica SHALL essere nell'audit.

#### Scenario: Dati dell'ente
- **WHEN** l'ADMIN indica il referente per la convenzione di un ente
- **THEN** i dati sono salvati e la modifica è nell'audit

#### Scenario: Dati non validi
- **WHEN** l'ADMIN indica una mail del referente non valida o una data di nascita futura
- **THEN** il campo segnala l'errore e nulla è salvato

#### Scenario: Solo l'ADMIN
- **WHEN** un Tutor chiede di modificare un ente o i tipi di un progetto
- **THEN** la risposta è `403`

### Requirement: Comune scelto dall'elenco nei moduli
Dove un modulo chiede il comune di un indirizzo, l'utente SHALL sceglierlo dall'elenco dei comuni validi oggi, con una
casella che propone i comuni dalla seconda lettera con la sigla della provincia (es. «Sesto Fiorentino (FI)»). La
casella MUST potersi usare solo da tastiera e MUST annunciare allo screen reader i suggerimenti, quello attivo e il
numero dei risultati. Il sistema SHALL salvare la versione del comune scelta: un caricamento successivo dell'elenco che
cambia nome o provincia del comune MUST NOT cambiare i dati già salvati. Un comune già salvato SHALL restare valido
anche se la sua versione è stata chiusa; un comune nuovo MUST essere tra quelli validi oggi, altrimenti il salvataggio
è rifiutato con un errore sul campo.

#### Scenario: Scelta da tastiera
- **WHEN** l'utente scrive «sesto f» nella casella del comune, scende con la freccia e preme Invio
- **THEN** il campo mostra «Sesto Fiorentino (FI)» e il comune è quello che verrà salvato

#### Scenario: Testo senza scelta
- **WHEN** l'utente scrive un nome nella casella ma non sceglie un comune dall'elenco e salva
- **THEN** il campo segnala che il comune va scelto dall'elenco e nulla è salvato

#### Scenario: Comune cambiato dopo il salvataggio
- **WHEN** un comune già salvato in un indirizzo cambia provincia con un nuovo caricamento dell'elenco
- **THEN** l'indirizzo salvato mantiene la provincia di prima e, risalvando il modulo senza toccarlo, nulla cambia

#### Scenario: Comune non più valido scelto di nuovo
- **WHEN** un modulo invia, come nuova scelta, una versione di comune già chiusa
- **THEN** il salvataggio è rifiutato con un errore sul campo del comune

### Requirement: Motivi di chiusura del tirocinio
L'ADMIN SHALL gestire i motivi di chiusura del tirocinio come gli altri cataloghi: aggiunta, rinomina, disattivazione
e riattivazione, con l'audit. Le voci iniziali MUST essere «Chiusura regolare», «Interruzione anticipata per volontà
dell'azienda» e «Interruzione anticipata per volontà del destinatario». «Chiusura regolare» è il motivo automatico dei
tirocini chiusi alla data prevista o dopo: MUST NOT essere disattivabile. Le altre voci attive sono le interruzioni che
il Tutor può scegliere.

#### Scenario: Nuovo motivo
- **WHEN** l'ADMIN aggiunge «Interruzione anticipata per assunzione altrove»
- **THEN** la voce è attiva e il Tutor la trova tra i motivi dell'interruzione

#### Scenario: Chiusura regolare non disattivabile
- **WHEN** l'ADMIN prova a disattivare «Chiusura regolare»
- **THEN** l'operazione è rifiutata con la spiegazione e la voce resta attiva

### Requirement: Dati dei documenti per progetto
L'ADMIN SHALL poter indicare per ogni progetto, nei cataloghi:
- il riferimento all'avviso, che parte da un testo predefinito (l'Avviso pubblico n. 10 di GOL);
- la riga di intestazione con codice e CUP, per esempio «Firenze in Rete 2 – Codice 9014358 – CUP B81D24000440006».

Entrambi sono facoltativi: senza riferimento vale il testo predefinito, senza intestazione il documento ha la riga da
completare. Ogni modifica SHALL essere nell'audit del progetto. Gli altri utenti MUST NOT modificarli.

#### Scenario: Intestazione del progetto
- **WHEN** l'ADMIN indica per GOL l'intestazione «Firenze in Rete 2 – Codice 9014358 – CUP B81D24000440006»
- **THEN** il testo è salvato, la modifica è nell'audit e i documenti delle segnalazioni di GOL lo riportano

#### Scenario: Testo predefinito dell'avviso
- **WHEN** l'ADMIN svuota il riferimento all'avviso di un progetto e salva
- **THEN** il progetto torna al testo predefinito, e i cataloghi lo indicano come predefinito

#### Scenario: Solo l'ADMIN
- **WHEN** un Tutor chiede di modificare i dati dei documenti di un progetto
- **THEN** la risposta è `403`

### Requirement: Dati del promotore per progetto
L'ADMIN SHALL poter indicare per ogni progetto, nei cataloghi, i dati del soggetto promotore usati nei documenti:
- denominazione, sede e codice fiscale;
- legale rappresentante con ruolo, luogo e data di nascita;
- telefono, mail e PEC;
- posizione INAIL;
- polizza RC con compagnia, numero e scadenza.

Tutti i dati sono facoltativi. Mail e PEC MUST essere indirizzi validi. Ogni modifica SHALL essere nell'audit del
progetto; per nome, luogo e data di nascita del legale rappresentante l'audit MUST registrare solo che sono cambiati.
Gli altri utenti MUST NOT modificarli.

#### Scenario: Dati di GOL
- **WHEN** l'ADMIN indica per GOL la polizza «RC-1» con scadenza 22/07/2027 e salva
- **THEN** i dati sono salvati e la modifica è nell'audit del progetto

#### Scenario: Data di nascita nell'audit
- **WHEN** l'ADMIN cambia la data di nascita del legale rappresentante
- **THEN** l'audit dice che è cambiata, senza la data vecchia né la nuova

#### Scenario: Solo l'ADMIN
- **WHEN** un Tutor chiede di modificare i dati del promotore di un progetto
- **THEN** la risposta è `403`

### Requirement: Variabili libere per progetto
L'ADMIN SHALL poter aggiungere, modificare e togliere variabili per ogni progetto: nome, valore e descrizione
facoltativa. Il nome MUST essere fatto di lettere maiuscole, cifre e trattino basso, cominciare con una lettera e avere
al massimo 50 caratteri; MUST NOT ripetersi nel progetto né essere un segnaposto di NEXUS. Il valore è obbligatorio.
Il nome di una variabile salvata non si modifica. Una variabile usata da un modello attivo del progetto MUST NOT
essere tolta: il messaggio SHALL dire quale modello la usa. Ogni modifica SHALL essere nell'audit del progetto.

#### Scenario: Variabile nuova
- **WHEN** l'ADMIN aggiunge a GOL la variabile `SEDE_OPERATIVA` con valore «Via Roma 1, Firenze»
- **THEN** la variabile è salvata e la modifica è nell'audit

#### Scenario: Nome di NEXUS
- **WHEN** l'ADMIN aggiunge la variabile `PROMOTORE`
- **THEN** il salvataggio è rifiutato: `PROMOTORE` è già un segnaposto di NEXUS

#### Scenario: Variabile usata da un modello
- **WHEN** l'ADMIN toglie `SEDE_OPERATIVA` e il modello attivo «Convenzione GOL» la usa
- **THEN** il salvataggio è rifiutato con il nome del modello

### Requirement: Categorie merceologiche
L'ADMIN SHALL gestire le categorie merceologiche delle aziende come gli altri cataloghi: aggiunta, rinomina,
disattivazione e riattivazione, con l'audit. Le voci iniziali MUST essere le 53 categorie del database attuale, con
due nomi corretti (refusi e spaziature). L'id di ogni voce iniziale MUST essere 893700000000000400 più il numero della
categoria nel database attuale, perché l'importazione la ritrovi anche dopo una rinomina. Il Call Center e l'ADMIN
SHALL ricevere le categorie attive per i loro moduli e filtri; il Tutor MUST NOT riceverle.

#### Scenario: Voci iniziali
- **WHEN** l'ADMIN apre il catalogo delle categorie merceologiche
- **THEN** trova 53 voci attive, tra cui «Albergo», «Ristorante / Trattoria / Bistrot» e «Pulizie e facchinaggio»

#### Scenario: Nuova categoria
- **WHEN** l'ADMIN aggiunge «Agenzia immobiliare»
- **THEN** la voce è attiva, il Call Center la trova nel modulo dell'azienda e la creazione è nell'audit

#### Scenario: Categoria disattivata
- **WHEN** l'ADMIN disattiva «Pensione», che è la categoria di un'azienda
- **THEN** «Pensione» non si sceglie più per le altre aziende, ma l'azienda la mantiene

#### Scenario: Tutor
- **WHEN** un Tutor chiede le categorie merceologiche
- **THEN** la risposta è `403`

### Requirement: Ruoli dei referenti
L'ADMIN SHALL gestire i ruoli dei referenti delle aziende come gli altri cataloghi: aggiunta, rinomina,
disattivazione e riattivazione, con l'audit. Le voci iniziali MUST essere i 12 ruoli del database attuale, ripuliti
dalle righe vuote, da quelle che non sono ruoli e dai doppioni. L'id di ogni voce iniziale MUST essere
893700000000000500 più il numero del ruolo nel database attuale, perché l'importazione lo ritrovi anche dopo una
rinomina. Il Call Center e l'ADMIN SHALL ricevere i ruoli attivi per il modulo dell'azienda; il Tutor MUST NOT
riceverli.

#### Scenario: Voci iniziali
- **WHEN** l'ADMIN apre il catalogo dei ruoli dei referenti
- **THEN** trova 12 voci attive, tra cui «Titolare», «Responsabile del personale» e «Legale rappresentante»

#### Scenario: Nuovo ruolo
- **WHEN** l'ADMIN aggiunge «Responsabile di cucina»
- **THEN** la voce è attiva, il Call Center la trova nel modulo dell'azienda e la creazione è nell'audit

#### Scenario: Tutor
- **WHEN** un Tutor chiede i ruoli dei referenti
- **THEN** la risposta è `403`

### Requirement: Funzionalità dei progetti
L'ADMIN SHALL accendere e spegnere per ogni progetto, nella pagina «Cataloghi», due funzionalità: «Segnalazioni» e
«Tutoraggio con diario». Il tutoraggio è il diario degli incontri delle prese in carico: la presa in carico c'è in tutti
i progetti (US-1413). I progetti esistenti e quelli nuovi SHALL partire con le segnalazioni accese e il tutoraggio
spento. Accendere il tutoraggio SHALL dare il diario anche alle prese in carico già aperte del progetto (PO, 10/12: le
funzionalità aggiunte valgono anche per il pregresso), e l'audit del progetto SHALL dire quante. Spegnere una
funzionalità SHALL impedire di avviarne di nuove: le segnalazioni già aperte SHALL proseguire fino alla fine e le prese
in carico già aperte SHALL tenere il loro diario. Ogni cambio SHALL essere nell'audit del progetto
con prima e dopo. Solo l'ADMIN MAY cambiarle.

#### Scenario: Progetti di oggi
- **WHEN** l'ADMIN apre le funzionalità dei progetti dopo l'aggiornamento
- **THEN** ogni progetto ha le segnalazioni accese e il tutoraggio spento

#### Scenario: Tutoraggio acceso
- **WHEN** l'ADMIN accende il tutoraggio di ALISEO
- **THEN** ALISEO ha segnalazioni e tutoraggio accesi, le prese in carico di ALISEO, nuove e già aperte, hanno il diario
  e l'audit del progetto registra il tutoraggio da spento ad acceso

#### Scenario: Nuovo progetto
- **WHEN** l'ADMIN aggiunge un progetto al catalogo
- **THEN** il progetto ha le segnalazioni accese e il tutoraggio spento

#### Scenario: Altri ruoli
- **WHEN** un Tutor o un operatore del Call Center prova a cambiare le funzionalità di un progetto
- **THEN** riceve un rifiuto

### Requirement: Tipologie di incontro
L'ADMIN SHALL gestire nella pagina «Cataloghi» il catalogo delle tipologie di incontro, come gli altri cataloghi: nome,
attiva o no; le voci si aggiungono, si rinominano e si disattivano, mai si cancellano. Il catalogo SHALL contenere fin
dall'inizio la tipologia «Pregresso», che riassume gli incontri fatti prima di NEXUS e che SHALL NOT essere disattivata.
Nessuna tipologia SHALL avere una durata.

#### Scenario: Pregresso fin dall'inizio
- **WHEN** l'ADMIN apre il catalogo delle tipologie di incontro dopo l'aggiornamento
- **THEN** il catalogo contiene «Pregresso», attiva

#### Scenario: Nuova tipologia
- **WHEN** l'ADMIN aggiunge la tipologia «Orientamento»
- **THEN** «Orientamento» è nel catalogo, attiva, e l'audit registra la creazione

#### Scenario: Pregresso non si disattiva
- **WHEN** l'ADMIN prova a disattivare «Pregresso»
- **THEN** riceve un rifiuto che spiega che «Pregresso» c'è sempre nei progetti con il tutoraggio

#### Scenario: Altri ruoli
- **WHEN** un Tutor o un operatore del Call Center prova a leggere o cambiare il catalogo
- **THEN** riceve un rifiuto

### Requirement: Tipologie di incontro per progetto
L'ADMIN SHALL scegliere nella pagina «Cataloghi», per ogni progetto con il tutoraggio acceso, le tipologie di incontro
ammesse. «Pregresso» SHALL essere sempre tra le tipologie di ogni progetto, senza bisogno di sceglierla, e SHALL NOT
essere tolta. Si SHALL aggiungere solo tipologie attive; quelle già scelte SHALL restare anche se nel frattempo
disattivate. Ogni cambio SHALL essere nell'audit del progetto con prima e dopo. Solo l'ADMIN MAY cambiarle.

#### Scenario: Progetto senza tipologie scelte
- **WHEN** l'ADMIN accende il tutoraggio di un progetto e apre le sue tipologie di incontro
- **THEN** il progetto ha solo «Pregresso»

#### Scenario: Tipologie scelte
- **WHEN** l'ADMIN sceglie per GOL le tipologie A3, B3 e B4
- **THEN** GOL ha «Pregresso», A3, B3 e B4, e l'audit del progetto registra le tipologie prima e dopo

#### Scenario: Tipologia disattivata
- **WHEN** l'ADMIN disattiva B4, già scelta per GOL, e poi prova ad aggiungerla a un altro progetto
- **THEN** B4 resta tra le tipologie di GOL, mentre l'aggiunta all'altro progetto è rifiutata

#### Scenario: Solo i progetti con il tutoraggio
- **WHEN** l'ADMIN apre la sezione delle tipologie per progetto e nessun progetto ha il tutoraggio acceso
- **THEN** la sezione lo dice e rimanda alle funzionalità dei progetti

#### Scenario: Altri ruoli
- **WHEN** un Tutor o un operatore del Call Center prova a cambiare le tipologie di un progetto
- **THEN** riceve un rifiuto

