# ticket-lifecycle Specification

## Purpose
Regole comuni a tutti i cambi di stato del ticket: solo le transizioni ammesse per stato e ruolo, cronologia completa,
nessuna sovrascrittura silenziosa tra utenti concorrenti.
## Requirements
### Requirement: Transizioni ammesse
Il sistema SHALL applicare a un ticket solo le transizioni dichiarate nel catalogo per il suo stato corrente e per il
ruolo dell'utente. Una transizione non ammessa dallo stato corrente SHALL essere rifiutata con `409` senza modificare il
ticket; una transizione non consentita al ruolo SHALL essere rifiutata con `403`.

#### Scenario: Transizione non ammessa
- **WHEN** si richiede una transizione il cui stato di partenza non è quello corrente del ticket
- **THEN** la risposta è `409`, lo stato del ticket non cambia e non viene scritta cronologia

#### Scenario: Ruolo non autorizzato
- **WHEN** un utente richiede una transizione non consentita al suo ruolo
- **THEN** la risposta è `403` e il ticket non cambia

### Requirement: Cronologia degli stati
Il sistema SHALL registrare in `ticket_status_history` ogni cambio di stato riuscito, compresa la creazione, con stato di
partenza (nullo alla creazione), stato di arrivo, autore, istante e nota facoltativa.

#### Scenario: Transizione riuscita
- **WHEN** una transizione ammessa viene applicata
- **THEN** il ticket assume il nuovo stato e la cronologia ha una nuova riga con autore e nota

### Requirement: Modifiche concorrenti
Il sistema SHALL rifiutare con `409` una transizione basata su una versione del ticket non più attuale, sia quando la
versione attesa inviata dal client è superata, sia quando due transazioni modificano lo stesso ticket in parallelo.

#### Scenario: Due operatori sullo stesso ticket
- **WHEN** due richieste partono dalla stessa versione del ticket e la prima va a buon fine
- **THEN** la seconda riceve `409`, lo stato resta quello impostato dalla prima e la cronologia ha una sola riga nuova

### Requirement: Accettazione della proposta
Il Tutor della segnalazione SHALL poter accettare la proposta di una segnalazione in `PROPOSTA_AZIENDA`, previa
conferma: la segnalazione passa in `PROPOSTA_ACCOLTA` e parte un timer che scade alla fine del 7° giorno lavorativo
successivo, secondo il calendario unico. La scadenza SHALL essere visibile nel dettaglio a chi vede la segnalazione.
L'accettazione SHALL essere registrata nell'audit e nello storico dell'azienda. Altri utenti MUST NOT poter accettare.

#### Scenario: Accettazione
- **WHEN** il Tutor della segnalazione accetta la proposta martedì 27 ottobre 2026
- **THEN** lo stato è "Proposta accolta", la scadenza del timer è giovedì 5 novembre 2026, la cronologia mostra
  "Proposta accettata" con la scadenza e lo storico dell'azienda conta una proposta accettata

#### Scenario: Collega di progetto o Call Center
- **WHEN** un collega di progetto o un operatore apre la segnalazione
- **THEN** non trova il comando di accettazione e l'API risponde `403`

#### Scenario: Accettazione già avvenuta o versione superata
- **WHEN** il Tutor accetta una proposta già accettata o partendo da una versione superata
- **THEN** il sistema risponde `409`

### Requirement: Appuntamento fissato
Il Tutor della segnalazione SHALL poter registrare, previa conferma e con una nota facoltativa, che l'appuntamento con
l'azienda è fissato, per una segnalazione in `PROPOSTA_ACCOLTA`: la segnalazione passa in `APPUNTAMENTO` e il timer si
ferma. L'evento SHALL essere registrato nell'audit (con i valori del timer), nella cronologia e nello storico
dell'azienda, e notificato all'operatore che ha in carico la segnalazione. Altri utenti MUST NOT poterlo registrare.

#### Scenario: Appuntamento registrato
- **WHEN** il Tutor registra l'appuntamento con la nota "Giovedì alle 10"
- **THEN** lo stato è "Appuntamento", la scadenza del timer non c'è più, la cronologia mostra "Appuntamento fissato" con
  la nota e l'operatore riceve la notifica

#### Scenario: Prima dell'accettazione
- **WHEN** il Tutor prova a registrare l'appuntamento su una proposta non ancora accettata
- **THEN** il sistema risponde `409`

#### Scenario: Collega o Call Center
- **WHEN** un collega di progetto o un operatore prova a registrare l'appuntamento
- **THEN** la risposta è `403`

### Requirement: Appuntamento non andato a buon fine
Il Tutor della segnalazione SHALL poter registrare, per una segnalazione in `APPUNTAMENTO`, che l'appuntamento non è
andato a buon fine, indicando una causa (dall'elenco) e una nota, obbligatoria con la causa "Altro". La segnalazione
passa in `RIAPERTO`, resta in carico allo stesso operatore e la mansione torna libera; l'azienda MUST NOT essere esclusa
automaticamente. L'evento SHALL essere registrato nell'audit, in cronologia (con causa e nota) e nello storico
dell'azienda, e notificato all'operatore. Una segnalazione riaperta SHALL poter essere abbinata di nuovo.

#### Scenario: Appuntamento fallito
- **WHEN** il Tutor registra la causa "L'azienda non ha confermato il tirocinio"
- **THEN** la segnalazione è "Riaperto", la mansione è libera, la cronologia mostra la causa, lo storico dell'azienda
  conta un appuntamento fallito e l'operatore riceve la notifica

#### Scenario: Causa "Altro" senza nota
- **WHEN** il Tutor sceglie "Altro" senza scrivere la nota
- **THEN** il sistema chiede la nota

#### Scenario: Nuova proposta
- **WHEN** l'operatore apre la segnalazione riaperta
- **THEN** trova le mansioni compatibili e può proporne una, anche della stessa azienda

#### Scenario: Altri utenti o stato diverso
- **WHEN** un operatore prova a registrarlo, o il Tutor lo fa prima dell'appuntamento
- **THEN** la risposta è rispettivamente `403` e `409`

### Requirement: Rifiuto della proposta
Il Tutor della segnalazione SHALL poter rifiutare, con motivo obbligatorio, una proposta non ancora accettata
(`PROPOSTA_AZIENDA`): la segnalazione passa in `RIAPERTO` in carico allo stesso operatore, la mansione torna libera e
l'azienda è esclusa per quella segnalazione, così da non comparire più tra le mansioni compatibili. Il rifiuto SHALL
essere registrato nell'audit, in cronologia (con il motivo) e nello storico dell'azienda, e notificato all'operatore.

#### Scenario: Rifiuto
- **WHEN** il Tutor rifiuta la proposta di Alfa Logistica con il motivo "Orari incompatibili"
- **THEN** la segnalazione è "Riaperto", la mansione è libera, Alfa Logistica non compare tra le compatibili della
  segnalazione e l'operatore riceve la notifica

#### Scenario: Motivo mancante
- **WHEN** il Tutor prova a rifiutare senza motivo
- **THEN** il sistema chiede il motivo

#### Scenario: Dopo l'accettazione o da altri utenti
- **WHEN** il Tutor prova a rifiutare una proposta già accettata, o la rifiuta un collega o un operatore
- **THEN** la risposta è rispettivamente `409` e `403`

### Requirement: Promemoria del timer
Il sistema SHALL controllare ogni ora le proposte accettate con il timer attivo e, a partire dal 4° giorno lavorativo
dopo l'accettazione (calendario unico), SHALL inviare al Tutor della segnalazione un promemoria come notifica in app.
Il promemoria MUST essere inviato una sola volta per timer, anche se il controllo gira più volte, e SHALL comparire in
cronologia come azione del sistema. Le segnalazioni con il timer fermo (es. appuntamento fissato) MUST NOT ricevere il
promemoria.

#### Scenario: Promemoria al 4° giorno lavorativo
- **WHEN** la proposta è stata accettata lunedì 2 novembre 2026 e il controllo gira venerdì 6 novembre
- **THEN** il Tutor riceve il promemoria; giovedì 5 novembre non l'avrebbe ricevuto

#### Scenario: Una sola volta
- **WHEN** il controllo gira di nuovo dopo l'invio
- **THEN** il promemoria non viene ripetuto

#### Scenario: Timer fermo
- **WHEN** l'appuntamento è già stato fissato
- **THEN** nessun promemoria

### Requirement: Scadenza del timer
Il sistema SHALL controllare ogni ora le proposte accettate e, raggiunta la scadenza del timer (fine del 7° giorno
lavorativo, ora di Roma), SHALL riportare la segnalazione in `RIAPERTO` in carico allo stesso operatore, azzerare il
timer e liberare la mansione, registrando l'evento nell'audit e nello storico degli stati come azione del sistema e
notificandolo al Tutor e all'operatore. La scadenza MUST essere applicata solo dal sistema, mai su richiesta di un
utente, e MUST NOT essere seguita dal promemoria.

#### Scenario: Scadenza
- **WHEN** il controllo gira all'istante della scadenza di una proposta accettata senza appuntamento
- **THEN** la segnalazione è "Riaperto", la mansione è libera, in cronologia c'è "Scadenza del timer" con autore
  "Sistema", e Tutor e operatore ricevono la notifica

#### Scenario: Prima della scadenza
- **WHEN** il controllo gira un secondo prima della scadenza
- **THEN** non succede nulla

#### Scenario: Nessun utente
- **WHEN** un utente, anche ADMIN, prova ad applicare la scadenza
- **THEN** l'operazione è negata

### Requirement: Avvio del tirocinio
Il Tutor della segnalazione SHALL poter avviare il tirocinio di una segnalazione con l'appuntamento fissato. La
segnalazione passa in `IN_TIROCINIO` solo se la scheda del tirocinio è completa. L'avvio MUST essere registrato:
- nella cronologia e nell'audit;
- nello storico dell'azienda (`TIROCINIO_AVVIATO`);
- con una notifica all'operatore che ha in carico la segnalazione.

Gli altri utenti MUST NOT poter avviare il tirocinio.

#### Scenario: Avvio con la scheda completa
- **WHEN** il Tutor avvia il tirocinio di una segnalazione con l'appuntamento fissato e la scheda completa
- **THEN** la segnalazione è «In tirocinio», lo storico dell'azienda registra l'avvio e l'operatore riceve la notifica

#### Scenario: Scheda incompleta
- **WHEN** il Tutor avvia il tirocinio con la scheda senza griglia oraria
- **THEN** l'avvio è rifiutato con l'elenco di ciò che manca e la segnalazione resta con l'appuntamento fissato

#### Scenario: Un altro utente
- **WHEN** un collega di progetto o il Call Center provano ad avviare il tirocinio
- **THEN** la richiesta è rifiutata

### Requirement: Report di restituzione
Il Tutor della segnalazione SHALL poter inviare il report di restituzione durante il tirocinio. La segnalazione passa
così in `FORM_RESTITUZIONE`. Il report contiene:
- soddisfazione dell'azienda e del beneficiario, da 1 a 5;
- obiettivi raggiunti e difficoltà riscontrate (facoltativi);
- assunto sì/no: sì con la formula di assunzione, no con il motivo, scelti tra le voci attive dei cataloghi;
- mansione ancora disponibile sì/no.

Il report MUST NOT essere modificabile dopo l'invio. L'invio MUST essere registrato:
- nella cronologia e nell'audit, con le scelte ma senza i testi liberi;
- con una notifica all'operatore che ha in carico la segnalazione.

Gli altri utenti MUST NOT poter inviare il report. Il report inviato SHALL essere visibile nel dettaglio della
segnalazione a chi vede la segnalazione.

#### Scenario: Invio del report
- **WHEN** il Tutor invia il report di una segnalazione in tirocinio, con il beneficiario assunto a tempo indeterminato
- **THEN** la segnalazione è in «Report di restituzione», il dettaglio mostra il report e l’operatore riceve la notifica

#### Scenario: Assunto senza formula
- **WHEN** il Tutor invia il report con "assunto sì" senza la formula di assunzione
- **THEN** l'invio è rifiutato con l'errore sul campo e la segnalazione resta in tirocinio

#### Scenario: Report non modificabile
- **WHEN** il report è stato inviato
- **THEN** non si può inviarne un altro né modificarlo, nemmeno direttamente nel database

#### Scenario: Un altro utente
- **WHEN** un collega di progetto o il Call Center provano a inviare il report
- **THEN** la richiesta è rifiutata

### Requirement: Data di fine effettiva nel report di restituzione
Il report di restituzione SHALL contenere la data di fine effettiva del tirocinio, obbligatoria. Il modulo SHALL
proporla uguale alla data di fine prevista della scheda del tirocinio, modificabile. La data MUST NOT precedere la data
di inizio della scheda; altrimenti l'invio è rifiutato con l'errore sul campo e la segnalazione resta in tirocinio.

La data SHALL salvarsi con il report, senza modifiche dopo l'invio, e SHALL comparire nel report inviato e nell'audit
della chiusura con il valore. La data vale solo per la relazione finale: la scheda del tirocinio MUST restare
com'era. I report inviati prima di questa funzione restano senza la data.

#### Scenario: Fine come prevista
- **WHEN** il Tutor apre il report di un tirocinio con fine prevista il 31/12/2026 e lo invia senza cambiare la data
- **THEN** il report inviato riporta la fine effettiva al 31/12/2026

#### Scenario: Fine anticipata
- **WHEN** il Tutor indica come fine effettiva il 15/11/2026 per un tirocinio con fine prevista il 31/12/2026
- **THEN** il report riporta il 15/11/2026, l'audit della chiusura registra la data e la scheda ha ancora la fine
  prevista al 31/12/2026

#### Scenario: Fine prima dell'inizio
- **WHEN** il Tutor indica una fine effettiva precedente alla data di inizio del tirocinio
- **THEN** l'invio è rifiutato con l'errore sul campo e la segnalazione resta in tirocinio

#### Scenario: Data mancante
- **WHEN** il Tutor invia il report senza la data di fine effettiva
- **THEN** l'invio è rifiutato con l'errore sul campo

#### Scenario: Report inviato prima
- **WHEN** si apre un report inviato prima di questa funzione
- **THEN** il report si mostra senza la data di fine effettiva

### Requirement: Motivo di chiusura nel report di restituzione
Il report di restituzione SHALL avere il motivo di chiusura del tirocinio:
- se la fine effettiva precede la fine prevista della scheda del tirocinio, il Tutor MUST scegliere il motivo tra le
  voci attive di interruzione e MUST scrivere una descrizione dell'interruzione (testo, al massimo 2000 caratteri, PO
  16/11). Senza motivo o senza descrizione, o con una voce disattivata o con la chiusura regolare, l'invio è rifiutato
  con l'errore sul campo;
- altrimenti il motivo MUST essere «Chiusura regolare», assegnato da NEXUS anche se il modulo ne indica un altro, e
  la descrizione non si salva.

Il motivo SHALL comparire nel report inviato e nella cronologia della chiusura, e SHALL essere registrato nell'audit. La
descrizione SHALL comparire nel report inviato; è testo libero, quindi MUST NOT finire nell'audit né nei log.
I report inviati prima di questa funzione restano senza motivo.

#### Scenario: Interruzione anticipata
- **WHEN** il Tutor indica come fine effettiva il 15/02/2027 per un tirocinio con fine prevista il 31/05/2027 e sceglie
  «Interruzione anticipata per volontà dell'azienda»
- **THEN** il report inviato e la cronologia riportano quel motivo

#### Scenario: Interruzione senza motivo
- **WHEN** la fine effettiva precede quella prevista e il Tutor non sceglie il motivo
- **THEN** l'invio è rifiutato con l'errore sul motivo e la segnalazione resta in tirocinio

#### Scenario: Interruzione senza descrizione
- **WHEN** il Tutor sceglie il motivo dell'interruzione ma non scrive la descrizione
- **THEN** l'invio è rifiutato con l'errore sulla descrizione

#### Scenario: Chiusura regolare
- **WHEN** la fine effettiva coincide con quella prevista
- **THEN** il motivo del report è «Chiusura regolare», senza che il Tutor lo scelga

### Requirement: Fine prevista con le proroghe nel report di restituzione
Per riconoscere l'interruzione anticipata, il report di restituzione SHALL confrontare la fine effettiva con la fine
prevista del tirocinio comprese le proroghe, cioè la fine dell'ultima convenzione.

#### Scenario: Fine durante la proroga
- **WHEN** il tirocinio ha la convenzione fino al 31/05/2027 e una proroga fino al 30/09/2027, e il Tutor indica come
  fine effettiva il 30/07/2027
- **THEN** il report chiede il motivo e la descrizione dell'interruzione anticipata

### Requirement: Valutazione dell'azienda nel report di restituzione
Il report di restituzione SHALL chiedere al Tutor tre voti da 1 a 5, obbligatori, ognuno con cinque faccine e una
parola (Pessima, Scarsa, Sufficiente, Buona, Ottima):
- soddisfazione nell'interazione con l'azienda;
- capacità dell'azienda di accogliere il beneficiario;
- capacità formativa dell'azienda e del tutor aziendale.

Con i tre voti scelti il modulo SHALL mostrare la media come faccina, quella del numero intero più vicino. La nota
SHALL esserci sempre, anche con la media migliore: una sola per i tre voti, facoltativa, al massimo 500 caratteri, con
l'invito a non scrivere dati personali. Il sistema MUST rifiutare con `400` un voto mancante o fuori da 1–5 e una
nota più lunga di 500 caratteri, e il database MUST rifiutarli con un vincolo. La valutazione SHALL restare legata
all'azienda del tirocinio al momento della chiusura. Dopo l'invio MUST NOT cambiare. I voti SHALL entrare nell'audit
della chiusura; la nota, testo libero, MUST NOT entrarci. Il report inviato SHALL mostrare anche la valutazione.

#### Scenario: Media
- **WHEN** il Tutor sceglie 4, 5 e 4
- **THEN** la media è 4,3 e compare la faccina «Buona»

#### Scenario: Valutazione ottima con la nota
- **WHEN** il Tutor sceglie 5, 5 e 4 e scrive una nota
- **THEN** la media è 4,7, la faccina è «Ottima» e la nota si invia con il report

#### Scenario: Voto mancante
- **WHEN** il Tutor invia il report senza la capacità formativa
- **THEN** il modulo non si invia e il riepilogo degli errori indica il voto che manca

#### Scenario: Report già inviati
- **WHEN** si apre un report inviato prima di questa funzione
- **THEN** il report non ha la valutazione e l'azienda non riceve valutazioni da quel tirocinio

### Requirement: Proposta di nave scuola nel report di restituzione
Il report di restituzione SHALL avere la domanda facoltativa «L'azienda è adatta come nave scuola?». Se il Tutor
risponde sì, con l'invio:
- l'operatore della segnalazione SHALL ricevere l'avviso della proposta;
- il diario dell'azienda SHALL avere una nota con la proposta, la segnalazione e la data.

L'azienda MUST NOT diventare nave scuola da sola: decide l'operatore. La risposta SHALL entrare nell'audit della
chiusura e comparire nel report inviato.

#### Scenario: Proposta
- **WHEN** il Tutor invia il report rispondendo sì alla nave scuola
- **THEN** l'operatore della segnalazione riceve l'avviso, il diario dell'azienda ha la nota della proposta e
  l'azienda non è ancora una nave scuola

#### Scenario: Nessuna proposta
- **WHEN** il Tutor invia il report senza rispondere, o rispondendo no
- **THEN** non parte nessun avviso e il diario non cambia

### Requirement: Correzione della nota dell'appuntamento
Il Tutor della segnalazione SHALL poter correggere la nota dell'appuntamento finché la segnalazione è in `APPUNTAMENTO`.
La nota corretta MUST NOT essere vuota. La nota scritta all'inizio SHALL restare nella cronologia; la correzione SHALL
comparire come voce nuova, con la nota nuova, l'autore e l'istante, visibile anche all'operatore, senza avvisi. Con la
segnalazione in `APPUNTAMENTO` il dettaglio SHALL mostrare la nota in vigore. L'audit SHALL registrare che la nota è
cambiata, senza i valori prima e dopo. Altri utenti e altri stati MUST NOT poterla correggere.

#### Scenario: Appuntamento spostato
- **WHEN** il Tutor corregge la nota "Giovedì alle 10" in "Venerdì alle 11"
- **THEN** il dettaglio mostra "Venerdì alle 11" e la cronologia mostra sia l'appuntamento fissato con "Giovedì alle 10"
  sia la correzione con "Venerdì alle 11"

#### Scenario: Nota vuota
- **WHEN** il Tutor salva la correzione senza scrivere la nota
- **THEN** il sistema chiede la nota

#### Scenario: Altri stati
- **WHEN** il tirocinio è avviato o l'appuntamento non è andato a buon fine
- **THEN** la nota non si corregge più

#### Scenario: Altri utenti
- **WHEN** un operatore del Call Center, l'ADMIN o un collega di progetto prova a correggere la nota
- **THEN** riceve un rifiuto

