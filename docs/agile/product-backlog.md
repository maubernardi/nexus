# NEXUS — Product Backlog

Ordinato per priorità dal Product Owner. Stime in story point (Fibonacci); stato: 📋 Backlog · ✅ Ready · 🔨 In corso · 👀 In review · 🎉 Done.
Metodo di lavoro, Definition of Ready e Definition of Done: [README](README.md). Release: [Roadmap](roadmap.md).

**Totale: 141 elementi, 577 punti**. La fondazione tecnica (Sprint 0) è già completata: vedi [sprint-00](sprints/sprint-00.md). Ultimo sprint concluso: [sprint-26](sprints/sprint-26.md), il 27/12 ([review](sprints/sprint-26-review.md)). Dal 28/12, dopo l'azzeramento (T-68.5), i dati in produzione sono veri: lo Sprint 27 si pianifica dopo le prime settimane d'uso (review, §8.4).

## Epiche

| Epica | Titolo | Obiettivo | Storie | Punti |
|---|---|---|---|---|
| E1 | Utenti e progetti | L'ADMIN gestisce utenti, ruoli, progetti, il calendario e i cataloghi senza passare dalla console di Keycloak. | 20 | 84 |
| E2 | Anagrafica beneficiari | Il Tutor registra e mantiene i dati dei tirocinanti, nel rispetto della minimizzazione GDPR. | 9 | 39 |
| E3 | Segnalazioni (fase 1) | Il Tutor segnala un beneficiario per un percorso di tirocinio e ne segue lo stato. | 10 | 34 |
| E4 | Coda Call Center e fast-track (fase 3) | Il Call Center lavora le segnalazioni in ordine FIFO, con priorità alle segnalazioni speciali. | 6 | 19 |
| E5 | Aziende e mansioni | Il Call Center mantiene il database delle aziende ospitanti e delle mansioni offerte. | 16 | 59 |
| E6 | Abbinamento (fase 4) | Il Call Center abbina il beneficiario a una mansione libera e la blocca. | 6 | 28 |
| E7 | Proposta e timer (fase 5) | Il Tutor valuta la proposta; i tempi di risposta sono presidiati da un timer di 7 giorni lavorativi. | 5 | 15 |
| E8 | Appuntamento e rilancio (fase 6) | Il Tutor registra l'esito dell'appuntamento; se fallisce, la mansione può essere rilanciata in bacheca. | 4 | 12 |
| E9 | Bacheca opportunità | Le mansioni disponibili sono visibili ai Tutor in forma anonima e gestite dal Call Center. | 4 | 13 |
| E10 | Tirocinio e documenti (fase 7) | I dati amministrativi del tirocinio producono Convenzione, Progetto Formativo e Relazione finale sui modelli reali in Word. | 13 | 70 |
| E11 | Chiusura e restituzione | Il percorso si chiude con un report e la traccia immodificabile nell'audit trail dell'azienda. | 4 | 14 |
| E12 | Notifiche | Le persone giuste sono avvisate al momento giusto, in app e via email. | 4 | 23 |
| E13 | Trasversali e produzione | Qualità, sicurezza, audit, GDPR e passaggio dalla demo alla produzione. | 26 | 112 |
| E14 | Presa in carico e tutoraggio | Il Tutor prende in carico il beneficiario: da lì partono le segnalazioni e, nei progetti che lo prevedono, il diario degli incontri. Supervisore e Coordinatore scaricano i numeri del progetto. | 14 | 55 |

## Release

| Release | Obiettivo | Storie | Punti |
|---|---|---|---|
| R1 | Flusso base: dalla segnalazione alla proposta | 26 | 79 |
| R2 | Proposta, timer, appuntamenti, bacheca e fast-track | 21 | 69 |
| R3 | Tirocinio, documenti Word, chiusura, email | 11 | 40 |
| R4 | Produzione: utenti, backup, GDPR, UX, sicurezza | 56 | 274 |
| R5 | Ruoli sovrapponibili, presa in carico e tutoraggio (raccolta dello Sprint 20, PO 09/12) | 23 | 95 |

## Domande aperte per il Product Owner

Bloccano la *Definition of Ready* delle storie indicate.

| # | Domanda | Storie | Risposta |
|---|---|---|---|
| Q1 | Rifiuto della segnalazione speciale: il tipo diventa NORMAL o resta SPECIAL senza fast-track? | US-404 | Resta **SPECIAL senza fast-track** (traccia dell'origine dalla bacheca) (PO, 01/10). |
| Q2 | Scadenza del timer: il ticket torna in IN_LAVORAZIONE o in RIAPERTO? | US-705 | **RIAPERTO** (PO, 01/10). |
| Q3 | Il Tutor può rifiutare una proposta? Con quali effetti (es. azienda esclusa automaticamente)? | US-702 | **Sì, con motivo obbligatorio**: ticket al Call Center (RIAPERTO), mansione LIBERA, azienda esclusa per quel ticket (PO, 01/10). |
| Q4 | Festività da escludere: solo nazionali o anche il patrono locale? Chiusure della cooperativa? | US-703, US-107 | Festività nazionali + **patrono configurabile per progetto** (24 giugno per l'attuale) + chiusure; vale il calendario del progetto del ticket (PO, 01/10). **Aggiornata il 24/10 (review dello Sprint 3):** il calendario è **unico per tutti** i progetti: festività nazionali (senza il 4 ottobre), patrono del 24 giugno e chiusure, impostati dall'ADMIN. |
| Q5 | Campi della scheda amministrativa e template Word reali di Convenzione e Progetto Formativo. | US-1001..1005 | Per ora **segnaposto**; i documenti reali arriveranno più avanti. I modelli dovranno essere modificabili (modalità da definire: il PO ci sta pensando) (PO, 01/10). **Risolta il 09/11:** arrivati i modelli reali di GOL (Extracurriculare e Inclusione); li carica l'ADMIN da una pagina di NEXUS, con le condizioni (documento, progetto, tipo di tirocinio, ente): US-1007…US-1011, EN-8. |
| Q6 | Voci esatte dei gradimenti 1–5 del report di restituzione. | US-1101 | Soddisfazione dell'azienda (1–5), soddisfazione del beneficiario (1–5), obiettivi raggiunti (testo), difficoltà riscontrate (testo); assunto sì → formula (menu), no → motivo (menu). Voci dei menu provvisorie, definitive più avanti (PO, 01/10). Le voci si gestiscono come cataloghi dell'ADMIN, US-109 (review dello Sprint 7, §8.4). |
| Q7 | Durata di conservazione dei dati dei beneficiari (decisione della cooperativa/DPO). | US-1303 | **Parametrica**, per ora 2 anni (PO, 01/10). Dal 30/11 **10 anni** dall'ultima attività delle segnalazioni (US-1314). |
| Q8 | Chi approva la mansione a testo libero (ADMIN?) e se, approvata, entra nel catalogo. | US-302 | **ADMIN**; non entra da sola nel catalogo, l'ADMIN può aggiungerla con un clic; se respinta il Tutor vede il motivo (PO, 01/10). **Aggiornata il 24/10:** approva un **operatore** del Call Center (o l'ADMIN) e la tipologia approvata **entra nel catalogo**; se respinta, l'operatore sceglie la tipologia corretta e il Tutor riceve una notifica. |
| Q9 | Canali delle notifiche per evento (solo app, app + email) e destinatari. | US-1201, US-1202 | **In app e via email**, alla controparte del passaggio (Tutor ↔ operatore, già definiti per ogni fase) (PO, 01/10). |
| Q10 | Elenco reale di zone e tipologie di mansione. | US-106 | Maschere di inserimento per l'ADMIN (US-106). Intanto: zone = quartieri di Firenze e comuni dell'hinterland (EN-3); tipologie ancora segnaposto (PO, 01/10). |
| Q11 | Cosa vedono gli altri tutor dello stesso progetto del beneficiario (oltre al divieto su nome e cognome). | US-204 | Ogni tutor gestisce le proprie segnalazioni e vede **complete** (nome e cognome compresi) quelle del proprio progetto: dentro il progetto le informazioni sono condivise (PO, 01/10). |
| Q12 | Un beneficiario può avere più segnalazioni aperte insieme (es. su progetti o mansioni diverse)? | US-301 | **No**: una sola segnalazione aperta alla volta (PO, 01/10). Aperta = qualunque stato tranne FORM_RESTITUZIONE. |
| Q13 | Che cos'è un "servizio", a cui legare il calendario (patrono, chiusure)? | US-107, US-703 | Il "servizio" non esiste: era il **progetto** del Tutor. Il calendario (patrono, chiusure) è del progetto (PO, 01/10). **Aggiornata il 24/10 (review dello Sprint 3):** il calendario è **unico per tutti** i progetti: festività nazionali (senza il 4 ottobre), patrono del 24 giugno e chiusure, impostati dall'ADMIN. |
| Q14 | Con il tutoraggio, chi modifica la scheda del beneficiario? *Proposta: il Tutor del tutoraggio aperto; senza tutoraggio aperto, il proprietario di oggi (chi l'ha registrato o l'ha ricevuto con lo spostamento delle segnalazioni).* | US-1403 | **Confermato** (PO, 30/11): il Tutor del tutoraggio aperto; senza tutoraggio aperto, il proprietario di oggi. |
| Q15 | Un beneficiario con una segnalazione aperta in un progetto senza tutoraggio può essere avviato al tutoraggio da un altro Tutor, in un altro progetto? *Proposta: sì, sono circuiti distinti; l'avviso dice che c'è una segnalazione aperta.* | US-1403, US-1407 | **No** (PO, 30/11): con una segnalazione aperta il tutoraggio non si avvia. L'avviso dice il progetto se è un altro progetto, il Tutor se è lo stesso progetto. Il blocco vale per le segnalazioni di altri Tutor: con la propria segnalazione aperta il Tutor avvia il tutoraggio, perché sullo stesso Tutor convivono (PO, 02/12). |
| Q16 | Si può chiudere un tutoraggio con una segnalazione collegata ancora aperta? *Proposta: sì, la segnalazione prosegue e resta collegata al tutoraggio chiuso.* | US-1405, US-1407 | **Sì** (PO, 30/11): la segnalazione prosegue e resta collegata al tutoraggio chiuso. |
| Q17 | Un incontro registrato si può correggere o cancellare? *Proposta: il Tutor lo corregge finché il tutoraggio è aperto, con la correzione nell'audit; nessuna cancellazione.* | US-1404 | **Sì alla proposta** (PO, 30/11): il Tutor corregge l'incontro finché il tutoraggio è aperto, con la correzione nell'audit; nessuna cancellazione. |
| Q18 | Quali grandi pulsanti nella Home di ogni ruolo? *Proposta in US-1315.* | US-1315 | **Confermato** (PO, 01/12): l'elenco di US-1315; «vediamo come torna, al massimo ristrutturiamo». Dopo il collaudo resta così (PO, 02/12). |
| Q19 | Come si sposta un tutoraggio con un diario già scritto? *Idea del PO (30/11): chiuderlo e riaprirlo sul nuovo Tutor; da definire in un secondo momento.* | US-1409 | **OK** (PO, 30/11): chiudere e riaprire sul nuovo Tutor. **Dettagli decisi il 09/12** (review dello Sprint 23, §8.6): esito «Spostato a un altro Tutor», il nuovo Tutor legge anche le note, la segnalazione collegata aperta passa al nuovo Tutor. |
| Q20 | Cosa vedono del diario gli altri Tutor dello stesso progetto, dato che dentro il progetto le segnalazioni sono condivise (Q11)? *Proposta: solo date e tipologie, come per i tutoraggi precedenti; le note solo il Tutor e il Coordinatore.* | US-1404, US-1406 | **Date, tipologie e nome del Tutor** (PO, 30/11): tra colleghi deve essere possibile sentirsi. Le note solo il Tutor e il Coordinatore. |
| Q21 | Al contrario di Q15: un beneficiario in tutoraggio con un Tutor può ricevere una segnalazione da un altro Tutor, in un altro progetto? *Proposta: no, come in Q15: l'avviso dice il progetto se è un altro progetto, il Tutor se è lo stesso progetto. Nei progetti con entrambe le funzionalità la segnalazione nasce dal tutoraggio (US-1407).* | US-1407 | **No** (PO, 01/12): come in Q15, con lo stesso avviso (il Tutor se è lo stesso progetto, il progetto se è un altro). |
| Q22 | La presa in carico diventa fondamentale per il diario e per le segnalazioni (PO, 09/12): come si modella? | US-1413, US-1414, US-208 | **Un'unica presa in carico** (PO, 09/12): il tutoraggio diventa la presa in carico, in tutti i progetti; il diario nei progetti con il tutoraggio, le segnalazioni nei progetti con le segnalazioni; una sola aperta per beneficiario. |
| Q23 | Al censimento (l'ex inserimento) quali dati della persona sono obbligatori? | US-208, US-209 | **Nome, cognome, codice fiscale, sesso e anno di nascita**, più la presa in carico (progetto e data) (PO, 09/12) e l'**ente che lo ha in carico**, obbligatorio per la presa in carico (PO, 10/12). Tutti gli altri si possono inserire già al censimento e diventano obbligatori solo quando servono. |
| Q24 | Nei report del Supervisore e del Coordinatore, come si sceglie il momento? Quali statistiche oltre a quelle chieste? | US-1411, US-1412 | **Data X e «dal» facoltativo**: attivi alla data X, il resto nel periodo (PO, 09/12). Statistiche in più: caratteristiche, esiti e tempi (PO, 09/12). |
| Q25 | Per l'informativa: i dati del titolare (la cooperativa: denominazione, sede, contatti) e il contatto del DPO. C'è già un'informativa per gli operatori da riprendere? | US-1317 | _Aperta_ |

## Elenco delle storie

| ID | Epica | Storia | Priorità | Punti | Release | Stato |
|---|---|---|---|---|---|---|
| [EN-1](#en-1) | E3 | Motore delle transizioni del ticket | Must | 5 | R1 | 🎉 Done (Sprint 1) |
| [EN-2](#en-2) | E13 | Audit di ogni cambio di stato e scelta | Must | 5 | R1 | 🎉 Done (Sprint 2) |
| [US-101](#us-101) | E1 | Messaggio "utente non abilitato" | Should | 1 | R1 | 🎉 Done (Sprint 1) |
| [US-102](#us-102) | E1 | Gestione progetti | Must | 3 | R4 | 🎉 Done (Sprint 9) |
| [US-103](#us-103) | E1 | Creazione utente | Must | 8 | R4 | 🎉 Done (Sprint 9) |
| [US-104](#us-104) | E1 | Assegnazione utenti ai progetti | Must | 3 | R4 | 🎉 Done (Sprint 9) |
| [US-105](#us-105) | E1 | Disattivazione e cambio ruolo | Must | 3 | R4 | 🎉 Done (Sprint 9) |
| [US-106](#us-106) | E1 | Cataloghi di zone e tipologie di mansione | Must | 3 | R2 | 🎉 Done (Sprint 7) |
| [US-108](#us-108) | E1 | Tipi di tirocinio | Must | 1 | R3 | 🎉 Done (Sprint 7) |
| [US-109](#us-109) | E1 | Cataloghi del report di restituzione | Must | 2 | R3 | 🎉 Done (Sprint 8) |
| [US-110](#us-110) | E1 | Cambio del proprio indirizzo email con codice | Must | 8 | R4 | 🎉 Done (fuori piano, 05/11) |
| [US-111](#us-111) | E1 | Spostamento delle segnalazioni tra Tutor | Must | 5 | R4 | 🎉 Done (Sprint 9) |
| [US-112](#us-112) | E1 | Coordinatore di progetto | Must | 3 | R4 | 🎉 Done (Sprint 9) |
| [US-113](#us-113) | E1 | Registro degli accessi | Must | 7 | R4 | 🎉 Done (Sprint 10) |
| [US-114](#us-114) | E1 | Comuni e province | Must | 8 | R4 | 🎉 Done (Sprint 12) |
| [US-115](#us-115) | E1 | Sedi di competenza, tipi di tirocinio per progetto, enti di presa in carico | Must | 5 | R4 | 🎉 Done (Sprint 12) |
| [US-116](#us-116) | E1 | Correzione dei dati di un utente | Must | 5 | R4 | 🎉 Done (Sprint 17) |
| [US-117](#us-117) | E1 | Più ruoli per lo stesso utente | Must | 8 | R5 | 🎉 Done (Sprint 21) |
| [US-118](#us-118) | E1 | L'Admin solo per l'amministrazione | Must | 3 | R5 | 🎉 Done (Sprint 21) |
| [US-119](#us-119) | E1 | Il ruolo con cui si è agito, nello storico | Should | 3 | R5 | 🎉 Done (Sprint 22) |
| [US-107](#us-107) | E1 | Calendario unico (patrono e chiusure) | Must | 3 | R2 | 🎉 Done (Sprint 4) |
| [EN-3](#en-3) | E1 | Zone iniziali: Firenze e hinterland | Must | 2 | R1 | 🎉 Done (Sprint 2) |
| [EN-4](#en-4) | E13 | Contatti dei referenti aziendali nell'audit senza valori | Must | 1 | R1 | 🎉 Done (Sprint 3) |
| [EN-5](#en-5) | E13 | Controllo della numerazione delle migrazioni nella CI | Must | 1 | R1 | 🎉 Done (Sprint 3) |
| [EN-6](#en-6) | E13 | Dipendenze aggiornate e senza vulnerabilità note | Must | 8 | R4 | 🎉 Done (Sprint 11) |
| [EN-7](#en-7) | E13 | Password comuni rifiutate | Must | 2 | R4 | 🎉 Done (Sprint 11) |
| [EN-9](#en-9) | E13 | Test del frontend stabili | Must | 1 | R4 | 🎉 Done (Sprint 13) |
| [EN-10](#en-10) | E13 | Aggiornamento a PostgreSQL 19 | Must | 5 | R4 | 🎉 Done (Sprint 17) |
| [EN-11](#en-11) | E13 | Ambiente di collaudo sul PC del PO | Must | 5 | R4 | 🎉 Done (Sprint 17) |
| [US-201](#us-201) | E2 | Inserimento beneficiario | Must | 5 | R1 | 🎉 Done (Sprint 1) |
| [US-202](#us-202) | E2 | I miei beneficiari | Must | 3 | R1 | 🎉 Done (Sprint 3) |
| [US-203](#us-203) | E2 | Modifica beneficiario | Must | 2 | R1 | 🎉 Done (Sprint 3) |
| [US-204](#us-204) | E2 | Visibilità dei beneficiari per progetto | Must | 3 | R1 | 🎉 Done (Sprint 3) |
| [US-205](#us-205) | E2 | Curriculum del beneficiario | Could | 5 | — | 🎉 Done (Sprint 11) |
| [US-206](#us-206) | E2 | Contatti, ente di presa in carico e case manager del beneficiario | Must | 5 | R4 | 🎉 Done (Sprint 12) |
| [US-207](#us-207) | E2 | Codice fiscale del beneficiario | Must | 5 | R5 | 🎉 Done (Sprint 22) |
| [US-208](#us-208) | E2 | Censimento del beneficiario, con la presa in carico | Must | 8 | R5 | 🎉 Done (Sprint 24) |
| [US-209](#us-209) | E2 | Dati obbligatori quando servono | Must | 3 | R5 | 🎉 Done (Sprint 24) |
| [US-301](#us-301) | E3 | Nuova segnalazione | Must | 5 | R1 | 🎉 Done (Sprint 1) |
| [US-302](#us-302) | E3 | Nuova tipologia di mansione dal Tutor, approvata dal Call Center | Should | 5 | R2 | 🎉 Done (Sprint 4) |
| [US-303](#us-303) | E3 | Elenco delle segnalazioni (Home) | Must | 5 | R1 | 🎉 Done (Sprint 3) |
| [US-304](#us-304) | E3 | Ticket dei miei progetti | Should | 0 | R1 | ↪️ Assorbita in US-303 |
| [US-305](#us-305) | E3 | Dettaglio e cronologia del ticket | Must | 3 | R1 | 🎉 Done (Sprint 3) |
| [US-306](#us-306) | E3 | Segnalazione speciale dalla bacheca | Must | 3 | R2 | 🎉 Done (Sprint 7) |
| [US-307](#us-307) | E3 | Scadenza nella Home del Tutor | Must | 2 | R2 | 🎉 Done (Sprint 6) |
| [US-308](#us-308) | E3 | Sede di competenza della segnalazione | Must | 3 | R4 | 🎉 Done (Sprint 12) |
| [US-309](#us-309) | E3 | Correzione del progetto e della mansione richiesta di una segnalazione | Must | 3 | R4 | 🎉 Done (Sprint 20) |
| [US-401](#us-401) | E4 | Coda FIFO | Must | 5 | R1 | 🎉 Done (Sprint 1) |
| [US-402](#us-402) | E4 | Presa in carico | Must | 2 | R1 | 🎉 Done (Sprint 2) |
| [US-403](#us-403) | E4 | Approvazione fast-track | Must | 5 | R2 | 🎉 Done (Sprint 7) |
| [US-404](#us-404) | E4 | Rifiuto fast-track | Must | 3 | R2 | 🎉 Done (Sprint 7) |
| [US-405](#us-405) | E4 | Lavorazione condivisa tra operatori | Must | 2 | R1 | 🎉 Done (Sprint 3) |
| [US-406](#us-406) | E4 | «Acquisizione» per il Call Center | Must | 2 | R5 | 🎉 Done (Sprint 24) |
| [US-501](#us-501) | E5 | Anagrafica aziende | Must | 3 | R1 | 🎉 Done (Sprint 2) |
| [US-502](#us-502) | E5 | Mansioni dell'azienda | Must | 3 | R1 | 🎉 Done (Sprint 2) |
| [US-503](#us-503) | E5 | Storico e pregressi dell'azienda | Must | 3 | R1 | 🎉 Done (Sprint 4) |
| [US-504](#us-504) | E5 | Disattivazione impedita con mansioni bloccate | Must | 1 | R1 | 🎉 Done (Sprint 3) |
| [US-505](#us-505) | E5 | Diario delle note dell'azienda | Must | 2 | R1 | 🎉 Done (Sprint 4) |
| [US-506](#us-506) | E5 | Legale rappresentante e codici ATECO dell'azienda | Must | 3 | R3 | 🎉 Done (Sprint 7) |
| [US-507](#us-507) | E5 | Richiesta di contatto di un'azienda dal Tutor | Should | 5 | — | 🎉 Done (Sprint 19) |
| [US-508](#us-508) | E5 | Partita IVA e nome da completare | Must | 3 | R4 | 🎉 Done (Sprint 15) |
| [US-509](#us-509) | E5 | Categoria merceologica e attività dell'azienda | Must | 3 | R4 | 🎉 Done (Sprint 15) |
| [US-510](#us-510) | E5 | Referenti e recapiti dell'azienda | Must | 5 | R4 | 🎉 Done (Sprint 15) |
| [US-511](#us-511) | E5 | Zona dell'azienda e aziende per il Tutor | Must | 5 | R4 | 🎉 Done (Sprint 18) |
| [US-512](#us-512) | E5 | Tentativi di contatto ed esito della richiesta | Should | 5 | — | 🎉 Done (Sprint 19) |
| [US-513](#us-513) | E5 | Elenco delle aziende a pagine | Must | 3 | R4 | 🎉 Done (Sprint 17) |
| [US-514](#us-514) | E5 | Affidabilità e interesse al progetto dell'azienda | Must | 5 | R4 | 🎉 Done (Sprint 18) |
| [US-515](#us-515) | E5 | Azienda «nave scuola» | Must | 5 | R4 | 🎉 Done (Sprint 18) |
| [US-516](#us-516) | E5 | Partita IVA dal Registro Imprese | Must | 5 | — | 🎉 Done (Sprint 25) |
| [US-601](#us-601) | E6 | Ricerca mansioni compatibili | Must | 5 | R1 | 🎉 Done (Sprint 2) |
| [US-602](#us-602) | E6 | Abbinamento e proposta | Must | 5 | R1 | 🎉 Done (Sprint 2) |
| [US-603](#us-603) | E6 | Esclusione di un'azienda | Should | 2 | R2 | 🎉 Done (Sprint 5) |
| [US-604](#us-604) | E6 | Dettagli di azienda e mansione durante l'abbinamento | Must | 5 | R1 | 🎉 Done (Sprint 4) |
| [US-605](#us-605) | E6 | Una mansione per più segnalazioni, una per tipo di tirocinio | Must | 8 | R4 | 🎉 Done (Sprint 15) |
| [US-606](#us-606) | E6 | Togliere l'esclusione di un'azienda per una segnalazione | Must | 3 | R4 | 🎉 Done (Sprint 20) |
| [US-701](#us-701) | E7 | Accettazione della proposta | Must | 3 | R2 | 🎉 Done (Sprint 4) |
| [US-702](#us-702) | E7 | Rifiuto della proposta | Should | 3 | R2 | 🎉 Done (Sprint 5) |
| [US-703](#us-703) | E7 | Calendario dei giorni lavorativi | Must | 3 | R2 | 🎉 Done (Sprint 4) |
| [US-704](#us-704) | E7 | Promemoria al 4° giorno | Must | 3 | R2 | 🎉 Done (Sprint 5) |
| [US-705](#us-705) | E7 | Scadenza del timer | Must | 3 | R2 | 🎉 Done (Sprint 5) |
| [US-801](#us-801) | E8 | Appuntamento preso | Must | 2 | R2 | 🎉 Done (Sprint 5) |
| [US-802](#us-802) | E8 | Appuntamento fallito | Must | 3 | R2 | 🎉 Done (Sprint 5) |
| [US-803](#us-803) | E8 | Rilancio in bacheca | Must | 5 | R2 | 🎉 Done (Sprint 6) |
| [US-804](#us-804) | E8 | Correzione dell'appuntamento registrato | Must | 2 | R4 | 🎉 Done (Sprint 20) |
| [US-901](#us-901) | E9 | Bacheca per il Tutor | Must | 3 | R2 | 🎉 Done (Sprint 6) |
| [US-902](#us-902) | E9 | Gestione della bacheca | Must | 5 | R2 | 🎉 Done (Sprint 6) |
| [US-903](#us-903) | E9 | Sblocco a tutti dopo 7 giorni | Must | 2 | R2 | 🎉 Done (Sprint 6) |
| [US-904](#us-904) | E9 | Annuncio da una mansione libera | Should | 3 | R2 | 🎉 Done (Sprint 6) |
| [US-1001](#us-1001) | E10 | Scheda amministrativa del tirocinio | Must | 8 | R3 | 🎉 Done (Sprint 7) |
| [US-1002](#us-1002) | E10 | Griglia oraria e monte ore | Must | 5 | R3 | 🎉 Done (Sprint 7) |
| [US-1003](#us-1003) | E10 | Avvio del tirocinio | Must | 1 | R3 | 🎉 Done (Sprint 8) |
| [US-1004](#us-1004) | E10 | Convenzione in Word | Must | 5 | R3 | 🎉 Done (Sprint 8) |
| [US-1005](#us-1005) | E10 | Progetto Formativo in Word | Must | 3 | R3 | 🎉 Done (Sprint 8) |
| [US-1006](#us-1006) | E10 | Integrazione dei modelli Word reali | Must | 0 | R4 | ↪️ Sostituita da US-1007…US-1011 e EN-8 |
| [US-1007](#us-1007) | E10 | Indirizzi con il comune | Must | 3 | R4 | 🎉 Done (Sprint 13) |
| [US-1008](#us-1008) | E10 | Convenzione e progetti formativi | Must | 8 | R4 | 🎉 Done (Sprint 13) |
| [US-1009](#us-1009) | E10 | Fine effettiva del tirocinio e ruolo del tutor aziendale | Must | 2 | R4 | 🎉 Done (Sprint 13) |
| [US-1010](#us-1010) | E10 | Modelli dei documenti caricati dall'ADMIN | Must | 8 | R4 | 🎉 Done (Sprint 13) |
| [US-1011](#us-1011) | E10 | Documenti sui modelli reali (GOL) | Must | 8 | R4 | 🎉 Done (Sprint 14) |
| [US-1012](#us-1012) | E10 | Proroga del tirocinio | Must | 8 | R4 | 🎉 Done (Sprint 14) |
| [US-1013](#us-1013) | E10 | Dati del promotore e variabili per progetto | Must | 8 | R4 | 🎉 Done (Sprint 14) |
| [EN-8](#en-8) | E10 | Preparazione dei modelli reali | Must | 3 | R4 | 🎉 Done (Sprint 14) |
| [US-1101](#us-1101) | E11 | Report di restituzione | Must | 5 | R3 | 🎉 Done (Sprint 8) |
| [US-1102](#us-1102) | E11 | Esito sulla mansione e audit trail | Must | 2 | R3 | 🎉 Done (Sprint 8) |
| [US-1103](#us-1103) | E11 | Motivo di chiusura del tirocinio | Must | 2 | R4 | 🎉 Done (Sprint 14) |
| [US-1104](#us-1104) | E11 | Valutazione dell'azienda alla fine del tirocinio | Must | 5 | R4 | 🎉 Done (Sprint 18) |
| [US-1201](#us-1201) | E12 | Notifiche in app | Must | 5 | R2 | 🎉 Done (Sprint 5) |
| [US-1202](#us-1202) | E12 | Email transazionali | Must | 5 | R3 | 🎉 Done (Sprint 8) |
| [US-1203](#us-1203) | E12 | Avvisi di fine tirocinio e blocco delle nuove segnalazioni | Must | 5 | R4 | 🎉 Done (Sprint 16) |
| [US-1204](#us-1204) | E12 | Testi delle notifiche e delle email modificabili dall'ADMIN | Must | 8 | R4 | 🎉 Done (Sprint 16) |
| [US-1301](#us-1301) | E13 | Verifica della PWA online | Must | 2 | R1 | 🎉 Done (Sprint 25) |
| [US-1302](#us-1302) | E13 | Backup del database | Must | 5 | R4 | 🎉 Done (Sprint 16) |
| [US-1303](#us-1303) | E13 | Anonimizzazione a scadenza | Must | 8 | R4 | 🎉 Done (Sprint 10) |
| [US-1304](#us-1304) | E13 | Tema di Keycloak | Should | 3 | R4 | 🎉 Done (Sprint 7, fuori piano) |
| [US-1305](#us-1305) | E13 | Revisione UX/UI | Should | 8 | R4 | 📋 Backlog |
| [US-1306](#us-1306) | E13 | Passaggio in produzione | Must | 8 | R4 | 🎉 Done (Sprint 17) |
| [US-1307](#us-1307) | E13 | Monitoraggio e revisione di sicurezza | Must | 5 | R4 | 🎉 Done (Sprint 10) |
| [US-1308](#us-1308) | E13 | Recupero password | Should | 2 | R4 | 🎉 Done (Sprint 10) |
| [US-1309](#us-1309) | E13 | Importazione dal database attuale | Must | 8 | R4 | 🎉 Done (Sprint 15) |
| [US-1310](#us-1310) | E13 | Sessione attiva finché NEXUS è aperto | Must | 3 | R4 | 🎉 Done (Sprint 17) |
| [US-1311](#us-1311) | E13 | Avvisi affidabili su sito e backup | Must | 3 | R4 | 🎉 Done (Sprint 25) |
| [US-1312](#us-1312) | E13 | Tema chiaro o scuro a scelta e intestazione fissa delle schede | Must | 3 | R4 | 🎉 Done (Sprint 18) |
| [US-1313](#us-1313) | E13 | Azzeramento della pre-produzione | Must | 5 | R4 | 🎉 Done (Sprint 25) |
| [US-1314](#us-1314) | E13 | Conservazione per 10 anni dall'ultimo incontro o dall'ultima segnalazione | Must | 3 | R5 | 🎉 Done (Sprint 22) |
| [US-1315](#us-1315) | E13 | Home con le funzioni principali di ogni ruolo | Should | 5 | R5 | 🎉 Done (Sprint 22) |
| [US-1316](#us-1316) | E13 | reCAPTCHA sull'accesso e su «Password dimenticata» | Should | 8 | R4 | 🎉 Done (Sprint 26) |
| [US-1317](#us-1317) | E13 | Informativa privacy e cookie | Must | 3 | R4 | 📋 Backlog |
| [US-1318](#us-1318) | E13 | reCAPTCHA da `www.recaptcha.net` | Should | 2 | R4 | 👀 In review |
| [US-1401](#us-1401) | E14 | Tutoraggio e segnalazioni come funzionalità del progetto | Must | 3 | R5 | 🎉 Done (Sprint 22) |
| [US-1402](#us-1402) | E14 | Tipologie di incontro per progetto | Must | 3 | R5 | 🎉 Done (Sprint 22) |
| [US-1403](#us-1403) | E14 | Avvio del tutoraggio | Must | 5 | R5 | 🎉 Done (Sprint 23) |
| [US-1404](#us-1404) | E14 | Diario degli incontri | Must | 5 | R5 | 🎉 Done (Sprint 23) |
| [US-1405](#us-1405) | E14 | Chiusura del tutoraggio | Must | 2 | R5 | 🎉 Done (Sprint 23) |
| [US-1406](#us-1406) | E14 | Storico dei tutoraggi nella scheda del beneficiario | Must | 3 | R5 | 🎉 Done (Sprint 23) |
| [US-1407](#us-1407) | E14 | Segnalazione collegata al tutoraggio | Must | 3 | R5 | 🎉 Done (Sprint 23) |
| [US-1408](#us-1408) | E14 | I miei tutoraggi | Must | 3 | R5 | 🎉 Done (Sprint 23) |
| [US-1409](#us-1409) | E14 | Spostamento della presa in carico tra Tutor | Should | 5 | R5 | 🎉 Done (Sprint 25) |
| [US-1410](#us-1410) | E14 | Il ruolo Supervisore | Must | 3 | R5 | 🎉 Done (Sprint 25) |
| [US-1411](#us-1411) | E14 | Report dei numeri del progetto | Must | 5 | R5 | 🎉 Done (Sprint 25) |
| [US-1412](#us-1412) | E14 | Statistiche sui beneficiari | Must | 5 | R5 | 🎉 Done (Sprint 25) |
| [US-1413](#us-1413) | E14 | La presa in carico in tutti i progetti | Must | 5 | R5 | 🎉 Done (Sprint 24) |
| [US-1414](#us-1414) | E14 | Le segnalazioni partono dalla presa in carico | Must | 5 | R5 | 🎉 Done (Sprint 24) |

## Dettaglio per epica

### E1 — Utenti e progetti

_L'ADMIN gestisce utenti, ruoli, progetti e cataloghi senza passare dalla console di Keycloak._

#### US-101
**Messaggio "utente non abilitato"** · Should · 1 punti · R1 · 🎉 Done (Sprint 1)

Come **utente autenticato ma non censito o disattivato** voglio vedere un messaggio chiaro invece di un errore generico per capire che devo rivolgermi all'amministratore.

Criteri di accettazione:
- Dato un utente che riceve 403 "Utente non abilitato a NEXUS", quando apre l'app, allora vede un messaggio dedicato con l'indicazione di contattare l'amministratore e il pulsante Esci, senza "Riprova".

#### US-102
**Gestione progetti** · Must · 3 punti · R4 · 🎉 Done (Sprint 9)

Come **ADMIN** voglio creare, modificare e disattivare i progetti (es. GOL, POLIS) per abilitare nuovi finanziamenti senza interventi tecnici.

Criteri di accettazione:
- Quando creo un progetto con codice univoco e nome, allora compare negli elenchi di selezione.
- Quando disattivo un progetto, allora non è più selezionabile per nuove segnalazioni ma lo storico resta consultabile.

#### US-103
**Creazione utente** · Must · 8 punti · R4 · 🎉 Done (Sprint 9)

Come **ADMIN** voglio creare un utente con ruolo in NEXUS e in Keycloak in un'unica operazione per abilitare nuovi tutor e operatori senza usare la console di Keycloak.

Criteri di accettazione:
- Quando creo un utente (nome, cognome, email, telefono, ruolo), allora esiste in NEXUS e in Keycloak con lo stesso identificativo e il ruolo scelto.
- Se la creazione in Keycloak riesce ma quella in NEXUS fallisce, allora l'account Keycloak viene rimosso (nessuno stato incoerente).
- L'utente riceve le istruzioni per impostare la password (dipende da US-1202 per l'email).

Dipendenze: US-1202 per l'invio email

Decisioni del PO (review dello Sprint 8, §8.7–§8.8): l'email per impostare la password la manda Keycloak, con lo
stesso SMTP di IONOS (password inserita dal PO); lo username lo scrive l'ADMIN, con il suggerimento `nome.cognome`.

#### US-104
**Assegnazione utenti ai progetti** · Must · 3 punti · R4 · 🎉 Done (Sprint 9)

Come **ADMIN** voglio assegnare e rimuovere progetti a un utente per regolare la visibilità dei ticket tra tutor.

Criteri di accettazione:
- Quando assegno un progetto a un tutor, allora vede in sola lettura i ticket di quel progetto (US-304).

#### US-105
**Disattivazione e cambio ruolo** · Must · 3 punti · R4 · 🎉 Done (Sprint 9)

Come **ADMIN** voglio disattivare/riattivare un utente e cambiarne il ruolo per gestire uscite e cambi di mansione senza perdere lo storico.

Criteri di accettazione:
- Quando disattivo un utente, allora non può più accedere (NEXUS e Keycloak) e i suoi ticket restano consultabili.
- Quando cambio il ruolo, allora il nuovo ruolo vale dal login successivo.
- Un Tutor con segnalazioni aperte non si disattiva e non cambia ruolo: prima l'ADMIN le sposta su un altro Tutor
  attivo dello stesso progetto (US-111). Decisione del PO, 06/11.
- Un operatore del Call Center con ticket in carico si può disattivare o cambiare di ruolo, dopo un avviso con il
  numero dei ticket: i ticket tornano senza operatore nella coda da prendere in carico (decisione del PO, 06/11).
- L'ADMIN non può disattivare se stesso né cambiarsi il ruolo.

Dipendenze: US-111

#### US-106
**Cataloghi di zone e tipologie di mansione** · Must · 3 punti · R2 · 🎉 Done (Sprint 7)

Come **ADMIN** voglio inserire, modificare e disattivare zone e tipologie di mansione da maschere dedicate per usare i valori reali della cooperativa senza rilasci.

Criteri di accettazione:
- Quando disattivo una voce, allora non è più selezionabile ma resta sui dati esistenti.
- Ogni modifica è registrata nell'audit (EN-2).

#### US-108
**Tipi di tirocinio** · Must · 1 punti · R3 · 🎉 Done (Sprint 7)

Come **ADMIN** voglio gestire il catalogo dei tipi di tirocinio per classificare ogni tirocinio e scegliere i
documenti giusti. Richiesta del PO, 29/10.

Criteri di accettazione:
- Terzo catalogo della pagina "Cataloghi", con le stesse regole di US-106 (aggiunta, nuovo nome, disattivazione, audit).
- Voci iniziali: Curriculare, Extracurriculare, Di inclusione, Di inserimento socio-terapeutico.
- Il Tutor sceglie il tipo nella scheda del tirocinio (US-1001). Il tipo determina il tipo di documento (US-1004,
  US-1005); altri parametri legati al tipo arriveranno più avanti.

#### US-109
**Cataloghi del report di restituzione** · Must · 2 punti · R3 · 🎉 Done (Sprint 8)

Come **ADMIN** voglio gestire le formule di assunzione e i motivi della mancata assunzione per cambiare le voci del
report di restituzione senza un rilascio. Decisione del PO, review dello Sprint 7 (§8.4).

Criteri di accettazione:
- Due cataloghi in più nella pagina "Cataloghi", con le stesse regole di US-106 (aggiunta, nuovo nome, disattivazione,
  audit).
- Voci iniziali: quelle provvisorie di Q6. Formule: tempo determinato 3, 6 e 12 mesi, tempo indeterminato, contratto a
  chiamata, prestazione occasionale. Motivi: l'azienda non ha risorse; giudica il tirocinante non idoneo; non aveva mai
  espresso l'intenzione di assumere.
- Il report di restituzione (US-1101) propone solo le voci attive.

#### US-110
**Cambio del proprio indirizzo email con codice** · Must · 8 punti · R4 · 🎉 Done (fuori piano, 05/11)

Come **utente di NEXUS** (Tutor, Call Center, ADMIN) voglio cambiare da solo il mio indirizzo email per ricevere le
notifiche all'indirizzo giusto senza chiedere all'amministratore. Richiesta del PO del 05/11, durante la prova delle
email (US-1202): oggi l'indirizzo si cambia solo da database o dalla console di Keycloak.

Criteri di accettazione:
- Pagina «Il mio profilo», raggiungibile dal proprio nome nell'intestazione, con nome, ruolo e indirizzo email.
- Il cambio è sicuro: al nuovo indirizzo arriva un codice di 6 cifre valido 30 minuti; l'indirizzo cambia solo con il
  codice corretto (decisioni del PO, 05/11).
- L'indirizzo cambia sia in NEXUS sia in Keycloak, dove serve anche per accedere: le due copie restano uguali.
- Al vecchio indirizzo arriva un avviso del cambio, con l'invito a contattare l'amministratore se non è stato
  l'utente.
- Al massimo 5 tentativi per codice; un nuovo codice dopo 60 secondi; la richiesta si può annullare.
- Un indirizzo già usato da un altro utente è rifiutato. Il cambio si registra nell'audit, senza gli indirizzi.

#### US-111
**Spostamento delle segnalazioni tra Tutor** · Must · 5 punti · R4 · 🎉 Done (Sprint 9)

Come **ADMIN** voglio spostare le segnalazioni aperte di un Tutor su un altro Tutor dello stesso progetto per non
lasciarle senza nessuno quando un Tutor esce o cambia mansione. Richiesta del PO del 06/11, nel definire US-105.

Criteri di accettazione:
- Si sposta una segnalazione aperta, oppure tutte quelle aperte di un Tutor, su un Tutor attivo assegnato allo stesso
  progetto.
- Con la segnalazione passa al nuovo Tutor anche il beneficiario, con tirocinio e documenti; le segnalazioni già
  chiuse restano nello storico a nome del Tutor di allora (decisione del PO, 06/11).
- Il nuovo Tutor riceve una notifica; lo spostamento si registra nell'audit e nella cronologia della segnalazione.

#### US-112
**Coordinatore di progetto** · Must · 3 punti · R4 · 🎉 Done (Sprint 9)

Come **Coordinatore** di un progetto (un Tutor con un permesso in più) voglio spostare le segnalazioni tra i Tutor del
mio progetto per riorganizzare il lavoro senza passare dall'ADMIN. Richiesta del PO del 06/11.

Criteri di accettazione:
- Il Coordinatore si definisce per progetto: nella pagina dei progetti di un Tutor l'ADMIN lo segna come Coordinatore
  di un progetto; lo stesso Tutor può essere Coordinatore di un progetto e solo Tutor di un altro.
- Il Coordinatore sposta (come in US-111) solo le segnalazioni dei progetti che coordina; per il resto è un Tutor.
- Un progetto può avere più Coordinatori; non serve un nuovo ruolo in Keycloak.

Dipendenze: US-104, US-111

#### US-113
**Registro degli accessi** · Must · 7 punti · R4 · 🎉 Done (Sprint 10)

Come **ADMIN** voglio vedere, per ogni utente, quando e da dove è entrato in NEXUS per accorgermi di accessi anomali.
Richiesta del PO del 06/11.

Criteri di accettazione:
- Ogni accesso registra data, ora, indirizzo IP ed esito; anche i tentativi falliti (es. password sbagliata), distinti
  come «Non riuscito» (decisione del PO, 06/11).
- L'ADMIN consulta il registro di ogni utente dalla pagina Utenti; ogni utente vede i propri accessi nel Profilo.
- Gli accessi si conservano 12 mesi, poi si cancellano da soli: l'IP è un dato personale (decisione del PO, 06/11).
- Una pagina dell'ADMIN mostra tutti i tentativi falliti, anche con uno username inesistente (review dello Sprint 9,
  §8.4: da 5 a 7 punti).
- Ipotesi tecnica: eventi di accesso di Keycloak (con IP e scadenza), letti da NEXUS; attivarli nel realm è un passo
  manuale sul server.

Dipendenze: US-103

#### EN-3
**Zone iniziali: Firenze e hinterland** · Must · 2 punti · R1 · 🎉 Done (Sprint 2)

Come **PO** voglio che le zone disponibili siano i quartieri di Firenze e i comuni dell'hinterland per lavorare subito con dati realistici, in attesa delle maschere dell'ADMIN (US-106).

Criteri di accettazione:
- Zone come dati iniziali (anche in produzione): Novoli, Isolotto, Legnaia, Rifredi, Campo di Marte, Santa Croce, Oltrarno, Galluzzo, Le Piagge, Rovezzano, Le Cure, Trespiano, Sorgane, Casellina, Soffiano, Serpiolle, Castello, San Niccolò, Varlungo, Santo Spirito, Due Strade, Porta al Prato, San Giovanni, Statuto, Europa, Gavinana, San Lorenzo, San Frediano, San Miniato, San Marco; Scandicci, Sesto Fiorentino, Campi Bisenzio, Borgo San Lorenzo, Scarperia e San Piero, Vicchio, Dicomano, Bagno a Ripoli, Impruneta, Fiesole.
- Le zone segnaposto della demo vengono disattivate e i dati demo spostati sulle nuove zone.

#### US-107
**Calendario unico (patrono e chiusure)** · Must · 3 punti · R2 · 🎉 Done (Sprint 4)

Come **ADMIN** voglio impostare il patrono e le chiusure della cooperativa per calcolare le scadenze sui giorni lavorativi
effettivi. Aggiornata nella review dello Sprint 3 (24/10): il calendario è **unico per tutti** i progetti.

Criteri di accettazione:
- Pagina "Calendario" per l'ADMIN: patrono (24 giugno) e chiusure, come date singole o periodi, con descrizione;
  modifiche registrate nell'audit.
- Un solo calendario, valido per tutti i progetti e per tutte le segnalazioni.
#### US-114
**Comuni e province** · Must · 8 punti · R4 · 🎉 Done (Sprint 12)

Come **ADMIN** voglio in NEXUS l'elenco ufficiale dei comuni e delle province italiane per avere indirizzi uniformi nei
documenti (planning del 09/11).

Criteri di accettazione:
- Tutti i comuni e le province d'Italia dall'elenco ISTAT: codice, nome, provincia con sigla.
- **Temporizzati** (PO, 09/11): ogni comune e ogni provincia ha un periodo di validità (dal–al), così fusioni, cambi di
  nome e di provincia non cambiano i dati già inseriti né i documenti già prodotti.
- Un comune non più valido non si propone nei nuovi inserimenti, ma resta visibile dove è già usato.
- Scelta con ricerca per nome (suggerimenti dalla seconda lettera), mostrata come «Sesto Fiorentino (FI)»; accessibile
  da tastiera e con lo screen reader (axe).
- **L'ADMIN carica il file dell'ISTAT** dai Cataloghi (PO, 09/11), sia la prima volta sia a ogni variazione (poche
  all'anno). Prima di confermare vede l'anteprima delle differenze: comuni nuovi, soppressi, rinominati, passati a
  un'altra provincia. Alla conferma i comuni soppressi o cambiati chiudono la loro validità e le nuove versioni la
  aprono; nulla si cancella. Un file non riconosciuto è rifiutato con il motivo. Il caricamento è nell'audit.
- Nella demo il seed carica l'elenco attuale.
- Il luogo di nascita resta testo libero: può essere ovunque nel mondo (PO, 09/11).
- Fatto il 10/11: chiave del comune il codice catastale (non cambia con la provincia); nella demo 7896 comuni e 107
  province dal file ISTAT nel codice (licenza CC BY 4.0). In produzione l'ADMIN carica il file la prima volta. La
  scelta del comune nei moduli arriva con US-1007.

Usato da: US-1007 (sedi e residenza).

#### US-115
**Sedi di competenza, tipi di tirocinio per progetto, enti di presa in carico** · Must · 5 punti · R4 · 🎉 Done (Sprint 12)

Come **ADMIN** voglio gestire nei Cataloghi le sedi di competenza, i tipi di tirocinio ammessi per ogni progetto e gli
enti che hanno in carico i beneficiari, per far scegliere ai Tutor solo valori validi (planning del 09/11).

Criteri di accettazione:
- **Sedi di competenza**: nome e uno o più progetti (una sede può valere per più progetti). Non sono legate a un comune:
  coprono più comuni. Per GOL: Firenze, Borgo San Lorenzo, Sesto Fiorentino.
- **Tipi di tirocinio per progetto** (molti a molti): per ogni progetto i tipi ammessi; GOL ammette Extracurriculare e
  Inclusione; gli altri progetti, fino al censimento, tutti i tipi (PO, 09/11). Nella scheda del tirocinio si scelgono
  solo i tipi ammessi dal progetto della segnalazione; il server rifiuta gli altri.
- **Enti di presa in carico**: tipologia (Comune, Unione dei Comuni, Comunità montana, Società della Salute, Azienda
  Sanitaria, Ufficio interdistrettuale esecuzione penale esterna, Altro), denominazione, codice fiscale o partita IVA,
  sede legale; legale rappresentante (nome, qualifica; luogo e data di nascita facoltativi); referente per la
  convenzione (nome, telefono, mail), che può essere una persona diversa dal legale rappresentante. Enti iniziali, con
  i nomi ufficiali: Comune di Firenze, Società della Salute di Firenze, Società della Salute Mugello, Società della
  Salute Fiorentina Nord Ovest. I dati delle persone li inserisce l'ADMIN: non sono nel codice (nella demo, dati
  inventati).
- Disattivare una sede, un ente o togliere un tipo a un progetto vale solo per i nuovi inserimenti: i dati già inseriti
  restano (PO, 09/11).
- Ogni modifica è registrata nell'audit (EN-2).
- Fatto il 10/11: un progetto senza tipi indicati ammette tutti i tipi; la scheda del tirocinio propone i tipi ammessi
  più quello già scelto. I dati reali degli enti li inserisce l'ADMIN dai Cataloghi.

#### US-116
**Correzione dei dati di un utente** · Must · 5 punti · R4 · 🎉 Done (Sprint 17)

Come **ADMIN** voglio correggere i dati di un utente già creato per rimediare a un errore senza passare dalla console di
Keycloak. Decisa dal PO il 24/11, dopo aver creato in produzione un utente con lo username sbagliato.

Criteri di accettazione:
- Dalla pagina «Utenti», pulsante «Dati»: l'ADMIN corregge **nome, cognome, username, email e telefono**; NEXUS li
  aggiorna anche in Keycloak, in un'unica operazione (o tutto o niente).
- **Lo username si corregge solo finché l'utente non è mai entrato** (in Keycloak nessuna password impostata): lo storico
  registra con lo username chi ha fatto cosa. Dopo, è in sola lettura e la pagina dice perché.
- Username ed email restano unici, come alla creazione.
- Se cambia l'email di un utente non ancora entrato, l'invito riparte verso il nuovo indirizzo e quello vecchio non vale
  più; se l'utente era già entrato, il vecchio indirizzo riceve un avviso, come in US-110.
- Ogni correzione è nell'audit: lo username prima e dopo, gli altri dati oscurati, come alla creazione.
- Nome, cognome, username ed email si cambiano solo da NEXUS: la pagina «il mio account» di Keycloak li mostra in sola
  lettura (prima un utente poteva cambiare nome ed email da lì, senza passare da NEXUS). In produzione lo imposta uno
  script una tantum del PO.
- Fatto il 24/11: PR #204, deploy `8139e84`; il PO ha lanciato `keycloak-user-profile.sh` sul server e corretto in
  produzione l'utente con lo username sbagliato. «Mai entrato» vuol dire nessuna password in Keycloak.

Dipendenze: US-103, US-110

#### US-117
**Più ruoli per lo stesso utente** · Must · 8 punti · R5 · 🎉 Done (Sprint 21)

Come **ADMIN** voglio dare a una persona più ruoli insieme (Tutor, Operatore del Call Center, Admin), perché nella
cooperativa la stessa persona fa più lavori: per esempio un Operatore che è anche Tutor, o un Tutor che è anche Admin
(raccolta dello Sprint 20, PO 30/11).

Criteri di accettazione:
- Nella pagina «Utenti» i ruoli si **spuntano**: almeno uno, anche tutti e tre. Valgono in NEXUS e in Keycloak in
  un'unica operazione (o tutto o niente), dal login successivo, come il cambio di ruolo di oggi (US-105).
- **Menu unico** (PO, 30/11): chi ha più ruoli vede insieme tutte le funzioni dei suoi ruoli, senza scegliere ogni volta
  il ruolo con cui lavorare.
- Un Operatore che è anche Tutor **può** prendere in carico e lavorare anche le segnalazioni che ha inviato come Tutor:
  non c'è conflitto di interessi, tutti concorrono allo stesso fine (PO, 30/11).
- Le regole di oggi valgono per il singolo ruolo:
  - il ruolo **Tutor** non si toglie a chi ha segnalazioni aperte, finché non sono spostate (PO, 30/11);
  - le segnalazioni in carico a chi perde il ruolo **Operatore** tornano libere nella coda.
- **Admin** (PO, 30/11):
  - l'Admin non può togliersi il ruolo Admin né disattivarsi;
  - c'è sempre **almeno un Admin attivo**: all'ultimo non si toglie il ruolo e non si disattiva;
  - si può aggiungere o togliere da solo i ruoli Tutor e Operatore.
- In NEXUS non si cancella nessuno, si disattiva: lo storico registra chi ha fatto cosa. Se un giorno non ci fosse più
  nessun Admin, all'avvio NEXUS crea l'Admin iniziale dalla configurazione del server (US-1306).
- Ogni cambio di ruoli è nell'audit: ruoli prima e dopo.
- In questa storia l'Admin conserva le funzioni del Call Center; le perde con US-118.
- Fatto il 30/11: ruoli in un array dell'utente (V59); per sé l'Admin cambia i ruoli senza che la sessione si chiuda (i
  nuovi valgono dal prossimo accesso); chi è insieme Tutor e Operatore passa nella bacheca dalla gestione alle
  candidature; nel menu le due voci dei beneficiari si chiamano «Beneficiari» e «Tutti i beneficiari»; con più di 5 voci
  il menu resta a tendina anche sullo schermo largo (sconfinava già quello del Tutor coordinatore); utente finto
  `tutor.operatore` per le prove.

Dipendenze: US-103, US-105

#### US-118
**L'Admin solo per l'amministrazione** · Must · 3 punti · R5 · 🎉 Done (Sprint 21)

Come **PO** voglio che il ruolo Admin serva solo all'amministrazione, e che chi lavora le segnalazioni abbia il ruolo
Operatore, perché i ruoli ora si sommano e l'Admin non deve più essere un «super operatore» (PO, 30/11).

Criteri di accettazione:
- Restano all'Admin: utenti, progetti, cataloghi, calendario, modelli dei documenti, testi delle notifiche, registro
  degli accessi, beneficiari da anonimizzare, spostamento delle segnalazioni tra Tutor.
- Passano solo all'Operatore: coda, presa in carico, abbinamento, esclusioni, proposte, bacheca, aziende e mansioni,
  richieste di contatto, approvazione delle nuove tipologie. Il server lo controlla in ogni API.
- **Migrazione**: chi oggi è Admin riceve anche il ruolo Operatore, così nessuno perde nulla (oggi un solo Admin, il PO).
- Le prove di sicurezza coprono ogni API: un Admin senza il ruolo Operatore riceve `403` sulle funzioni del Call Center.
- Fatto il 30/11:
  - l'Admin consulta in sola lettura le segnalazioni (vista «Tutte», dettaglio, cronologia) e i beneficiari, e
    corregge la sede di competenza;
  - la migrazione è un passo del PO, unico Admin in produzione: si aggiunge Operatore da «Accesso e ruoli» (US-117);
  - un test controlla che nessuna API sia riservata a «Call Center e Admin», tranne l'elenco dei progetti per i filtri;
  - insieme c'è la correzione del PO: «Inserisci segnalazione» dopo la registrazione del beneficiario.

Dipendenze: US-117

#### US-119
**Il ruolo con cui si è agito, nello storico** · Should · 3 punti · R5 · 🎉 Done (Sprint 22)

Come **ADMIN** voglio sapere con quale ruolo una persona ha fatto un'azione, perché con i ruoli sommati il solo nome non
basta a capire se ha agito come Tutor o come Operatore (PO, 30/11).

Criteri di accettazione:
- Ogni evento dell'audit registra il ruolo con cui l'azione è stata autorizzata. Se l'azione è permessa a più ruoli
  dell'utente, li registra tutti.
- Cronologia della segnalazione e storico dell'azienda mostrano il ruolo accanto al nome: «Mario Rossi (Operatore)».
- Gli eventi già registrati restano come sono, senza ruolo.
- Fatto il 02/12:
  - migrazione V63, `actor_roles` in `audit_event`, `company_audit_event`, `ticket_company_blacklist` e
    `removed_company_exclusion` (qui anche `excluded_by_roles`);
  - i ruoli sono quelli dell'utente ammessi dal `@PreAuthorize` dell'endpoint, scritti al salvataggio dell'evento;
    senza utente (controlli notturni, importazione) nessun ruolo;
  - nello storico dell'azienda anche le esclusioni messe e tolte hanno il ruolo.
- Collaudo T-51.1 … T-51.4 sul PC del PO il 02/12; unita con la PR #246 (`adba719`).

Dipendenze: US-117

### E2 — Anagrafica beneficiari

_Il Tutor registra e mantiene i dati dei tirocinanti, nel rispetto della minimizzazione GDPR._

#### US-201
**Inserimento beneficiario** · Must · 5 punti · R1 · 🎉 Done (Sprint 1)

Come **Tutor** voglio registrare un beneficiario con i dati previsti (anagrafica minima, patente, mezzi, L. 68/99, titolo di studio, vincoli, lingue) per poterlo segnalare per un tirocinio.

Criteri di accettazione:
- Quando compilo il modulo con dati validi, allora il beneficiario è salvato e ne sono il tutor proprietario.
- Quando un campo non è valido (es. anno di nascita futuro, livello linguistico non ammesso), allora vedo l'errore accanto al campo, annunciato agli screen reader.
- Il modulo è utilizzabile solo da tastiera e su smartphone a 320 px.

#### US-202
**I miei beneficiari** · Must · 3 punti · R1 · 🎉 Done (Sprint 3)

Come **Tutor** voglio vedere l'elenco e il dettaglio dei beneficiari che ho inserito per ritrovarli rapidamente.

Criteri di accettazione:
- Vedo solo i beneficiari di cui sono proprietario, con ricerca per nome.

#### US-203
**Modifica beneficiario** · Must · 2 punti · R1 · 🎉 Done (Sprint 3)

Come **Tutor** voglio correggere i dati di un mio beneficiario per tenerli aggiornati.

Criteri di accettazione:
- Posso modificare solo i miei beneficiari; le modifiche sono tracciate (autore e data).

#### US-204
**Visibilità dei beneficiari per progetto** · Must · 3 punti · R1 · 🎉 Done (Sprint 3)

Come **responsabile della privacy** voglio che i dati di un beneficiario siano visibili solo a chi ne ha diritto: il tutor proprietario, i tutor dei progetti in cui il beneficiario ha segnalazioni, il Call Center e l'ADMIN.

Criteri di accettazione:
- Un tutor dello stesso progetto vede i dati completi (nome e cognome compresi): nel progetto le informazioni sono condivise (Q11).
- Un tutor di altri progetti non vede né il beneficiario né le sue segnalazioni; il controllo è nelle API, non solo nell'interfaccia.

#### US-205
**Curriculum del beneficiario** · Could · 5 punti · — · 🎉 Done (Sprint 11)

Come **Tutor** voglio allegare il CV (PDF) al beneficiario per metterlo a disposizione del Call Center per l'abbinamento.

Criteri di accettazione:
- Accetta solo PDF fino a 5 MB; il file non è accessibile senza autorizzazione.
- Il CV si scarica solo da utenti autorizzati a vedere il beneficiario.
- Fatto il 09/11: PDF riconosciuto dal contenuto, CV nel database (il backup lo copre), cancellato con l'anonimizzazione
  (US-1303).

#### US-206
**Contatti, ente di presa in carico e case manager del beneficiario** · Must · 5 punti · R4 · 🎉 Done (Sprint 12)

Come **Tutor** voglio registrare i contatti del beneficiario e l'ente che lo ha in carico, con il suo case manager, per
compilare i documenti e poter attivare i tirocini di inclusione (planning del 09/11).

Criteri di accettazione:
- **Email e telefono** del beneficiario, facoltativi e validati.
- **Ente che ha in carico** il beneficiario: facoltativo, dal catalogo (US-115). Non si può cambiare mentre il
  beneficiario ha un tirocinio aperto, cioè una segnalazione con il tirocinio non ancora in FORM_RESTITUZIONE (PO,
  09/11): il campo è bloccato con la spiegazione e il server rifiuta la modifica.
- **Case manager**: nome, sede operativa, telefono, mail, tutti facoltativi nella scheda; si può sostituire anche durante
  il tirocinio (i documenti generati dopo mostrano quello nuovo).
- **Tirocinio di inclusione**: si può scegliere il tipo Inclusione solo se il beneficiario ha l'ente e il case manager
  con **nome, mail e telefono** (PO, 09/11). Altrimenti l'opzione è disattivata con l'elenco dei dati mancanti e il
  server rifiuta il salvataggio. Durante un tirocinio di inclusione aperto nome, mail e telefono del case manager non
  si possono svuotare.
- Privacy: la presa in carico da parte dei servizi sociali o sanitari è un dato delicato, come la L. 68/99. Si vede
  solo dove si vede il beneficiario (US-204), mai nei log; ente, case manager, email e telefono rientrano
  nell'anonimizzazione (US-1303).
- Fatto il 10/11: tirocinio aperto = segnalazione non ancora in FORM_RESTITUZIONE con la scheda del tirocinio;
  nell'audit solo quali campi cambiano, senza i valori.

#### US-207
**Codice fiscale del beneficiario** · Must · 5 punti · R5 · 🎉 Done (Sprint 22)

Come **Tutor** voglio che ogni beneficiario abbia il suo codice fiscale, perché con il tutoraggio lo stesso beneficiario
passa tra Tutor e progetti diversi e deve essere riconosciuto con certezza, senza doppioni (PO, 30/11).

Criteri di accettazione:
- Il codice fiscale è **obbligatorio** per i beneficiari nuovi: controllato nella forma e nel carattere di controllo
  (anche per le omocodie), in maiuscolo.
- È **unico** tra i beneficiari non anonimizzati: un secondo inserimento dello stesso codice è rifiutato con un avviso che
  non rivela chi lo segue.
- I beneficiari di oggi, senza codice fiscale, risultano «**da completare**»: lo si inserisce alla prima modifica, e
  fino ad allora non si possono avviare al tutoraggio (US-1403).
- È un dato personale: mai nei log né nell'audit (solo «cambiato»); l'anonimizzazione lo cancella (US-1303).
- La scheda del tirocinio, che già chiede il codice fiscale, lo propone già compilato dalla scheda del beneficiario.
- Fatto il 01/12: migrazione V60 (`ck_beneficiary_fiscal_code`, `uq_beneficiary_fiscal_code`); per ora solo il codice di
  16 caratteri, non quello provvisorio di 11 cifre; nei dati finti un codice fittizio valido per sei beneficiari su otto.
- Collaudo T-47.1 … T-47.5 sul PC del PO il 01/12; unita con la PR #238 (`c55867d`).

Dipendenze: US-201, US-203

#### US-208
**Censimento del beneficiario, con la presa in carico** · Must · 8 punti · R5 · 🎉 Done (Sprint 24)

Come **Tutor** voglio censire un beneficiario inserendo subito tutti i dati che ho, e prenderlo in carico nello stesso
momento, perché da lì partono il diario e le segnalazioni (PO, 09/12: «deve avere priorità su tutto»).

Criteri di accettazione:
- **L'inserimento del beneficiario diventa «censimento»** (PO, 09/12): «Censisci un beneficiario», «Censimento del
  beneficiario», «Beneficiario censito» (testi proposti dal team, da vedere nel collaudo). «Inserisci» resta il verbo
  della segnalazione (A60).
- **La presa in carico è obbligatoria al censimento** (PO, 09/12): progetto, tra quelli attivi del Tutor, e data di
  avvio, scelta da chi censisce (A59). Il beneficiario nasce in carico a chi lo censisce (US-1413).
- **Obbligatori al censimento**: nome, cognome, codice fiscale, sesso e anno di nascita (PO, 09/12; Q23), e l'ente
  che lo ha in carico, obbligatorio per la presa in carico (PO, 10/12; US-1413). Tutti gli altri dati della persona si
  possono inserire già al censimento, facoltativi; diventano obbligatori solo quando servono (US-209).
- **Tutti i dati della persona nella scheda**, anche data e luogo di nascita e residenza (comune, via, numero civico),
  che oggi si scrivono nella scheda del tirocinio (US-1007). Passano nella scheda del beneficiario, con quelli già
  scritti; la scheda del tirocinio e i documenti li prendono da lì. Con la data di nascita l'anno viene da lì
  (proposta del team).
- **Si parte dal codice fiscale** (PO, 11/12): se è già censito NEXUS mostra la persona con «Apri la scheda» e
  «Prendi in carico», nessun doppione (US-207, US-1403); altrimenti apre il modulo con il codice già scritto.
- **Zona, patente, mezzo proprio e L. 68/99 facoltativi già con US-208** (PO, 11/12): si possono lasciare «Non
  indicato»; US-209 li chiederà per inserire la segnalazione.
- **Codice fiscale nella presa in carico** (PO, 10/12): se il beneficiario non ha il codice fiscale (registrato prima di
  US-207), la finestra «Prendi in carico» lo chiede, come l'ente (US-1413). Senza presa in carico nessuno ne modifica
  la scheda (US-1414).
- Change `add-beneficiary-census`, migrazione V71. Collaudo T-63.1 … T-63.5 sul PC del PO il 12/12; unita con la PR
  #281 (`d94d774`).

Dipendenze: US-1413, US-207

#### US-209
**Dati obbligatori quando servono** · Must · 3 punti · R5 · 🎉 Done (Sprint 24)

Come **Tutor** voglio che NEXUS mi chieda i dati del beneficiario solo quando servono, e mi dica quali mancano (PO,
09/12).

Criteri di accettazione:
- Per **inserire la segnalazione** servono i dati che usa il Call Center: zona di residenza e mezzo di trasporto
  abituale (PO, 13/12: «non è obbligatoria la patente, ma come si muove»; patente, veicolo proprio e L. 68/99 restano
  facoltativi). Se mancano, NEXUS li elenca e porta alla scheda per completarli.
- Per **la scheda del tirocinio** e i documenti servono data e luogo di nascita, residenza (comune, via, numero civico)
  e codice fiscale, come sopra.
- L'**ente che lo ha in carico** c'è già dalla presa in carico (US-1413): per il tirocinio di inclusione non si chiede
  più.
- L'elenco dei dati mancanti dice solo i fatti (PO, 02/12).
- Change `require-data-when-needed`, nessuna migrazione; per i documenti del tirocinio (criterio 2) basta quello che
  c'è da US-208. Collaudo T-65.1 … T-65.5 sul PC del PO il 13/12; unita con la PR #284 (`7134320`).

Dipendenze: US-208

### E3 — Segnalazioni (fase 1)

_Il Tutor segnala un beneficiario per un percorso di tirocinio e ne segue lo stato._

#### EN-1
**Motore delle transizioni del ticket** · Must · 5 punti · R1 · 🎉 Done (Sprint 1)

Come **team di sviluppo** voglio un servizio unico che applica le transizioni di stato ammesse per ruolo, registra lo storico e rifiuta le transizioni non valide per ogni storia delle fasi 1–7 aggiunga solo le proprie transizioni senza duplicare regole.

Criteri di accettazione:
- Dato un ticket in uno stato, quando si richiede una transizione non ammessa, allora il sistema risponde 409 e lo stato non cambia.
- Quando una transizione riesce, allora viene aggiunta una riga a `ticket_status_history` con autore e nota.
- Quando due richieste concorrenti modificano lo stesso ticket, allora la seconda riceve 409 (blocco ottimistico).

#### US-301
**Nuova segnalazione** · Must · 5 punti · R1 · 🎉 Done (Sprint 1)

Come **Tutor** voglio segnalare un mio beneficiario per un progetto indicando la mansione desiderata dal catalogo per avviare il percorso di tirocinio.

Criteri di accettazione:
- Quando invio la segnalazione, allora il ticket nasce in stato NUOVA con un numero progressivo ed entra nella coda del Call Center.
- Posso scegliere solo tra i progetti a cui sono assegnato.
- Un beneficiario ha al più una segnalazione aperta: se ne ha già una, non posso inviarne un'altra (Q12).

Dipendenze: EN-1, US-201

#### US-302
**Nuova tipologia di mansione dal Tutor, approvata dal Call Center** · Should · 5 punti · R2 · 🎉 Done (Sprint 4)

Come **Tutor** voglio indicare nella segnalazione una tipologia di mansione che non trovo nel catalogo, che un operatore
del Call Center approva, per non bloccare segnalazioni atipiche. Aggiornata con la nota operativa del PO (24/10): approva
l'**operatore**, non l'ADMIN.

Criteri di accettazione:
- Se la mansione non è nell'elenco, il Tutor la scrive; la segnalazione nasce in attesa di approvazione e compare al
  Call Center come "da approvare".
- Un operatore (o l'ADMIN) approva, potendo correggerne il nome: la tipologia **entra nel catalogo** e la segnalazione
  passa in NUOVA (entra in coda); evento di audit.
- Se l'operatore respinge la proposta, **sceglie lui una tipologia corretta del catalogo** e indica il motivo; la
  segnalazione entra in coda con quella tipologia e il Tutor riceve una **notifica** con il motivo (PO, 24/10).
  Finché non ci sono le notifiche (US-1201): evento "Tipologia cambiata dal Call Center" nella cronologia (proposta →
  scelta, motivo) ed evidenza testuale "Tipologia cambiata" nella Home del Tutor finché non apre la segnalazione
  (review dello Sprint 3, §8.2).
- Lo stato `IN_ATTESA_APPROVAZIONE_ADMIN` diventa `IN_ATTESA_APPROVAZIONE` (non è più solo dell'ADMIN).

#### US-303
**Elenco delle segnalazioni (Home)** · Must · 5 punti · R1 · 🎉 Done (Sprint 3)

Come **Tutor, operatore Call Center o ADMIN** voglio che la pagina iniziale sia l'elenco delle segnalazioni che mi
riguardano per partire subito dal lavoro. Nota operativa del PO, decisa il 24/10: sostituisce "I miei ticket" e assorbe
US-304 e gli elenchi di US-401/US-402.

Criteri di accettazione:
- La Home di tutti i ruoli è la pagina "Segnalazioni"; numero, beneficiario, progetto, mansione, stato in testo e data;
  ogni numero apre il dettaglio con la cronologia (US-305).
- Tutor: vista predefinita "Le mie segnalazioni" e vista "Del mio progetto" (segnalazioni dei colleghi complete, in sola
  lettura; nessuna di altri progetti); pulsante "Nuova segnalazione".
- Call Center e ADMIN: viste "Da prendere in carico" (predefinita: la coda FIFO con le fast-track in cima, con il
  pulsante "Prendi in carico"), "In carico a me" e "Tutte"; le pagine "Coda" e "Le mie lavorazioni" spariscono dal menu.
- Filtri per stato e progetto in ogni vista, **nessun filtro per zona** (nota 4 del PO); vista e filtri nell'indirizzo;
  numero di risultati annunciato.

#### US-304
**Ticket dei miei progetti** · Should · 0 punti · R1 · ↪️ Assorbita in US-303 (24/10)

Confluita nella vista "Del mio progetto" della Home (US-303).

#### US-305
**Dettaglio e cronologia del ticket** · Must · 3 punti · R1 · 🎉 Done (Sprint 3)

Come **Tutor / Call Center** voglio vedere il dettaglio del ticket e la cronologia degli stati per sapere cosa è successo e quando.

Criteri di accettazione:
- La cronologia mostra per ogni cambio di stato data, autore e nota.

#### US-306
**Segnalazione speciale dalla bacheca** · Must · 3 punti · R2 · 🎉 Done (Sprint 7)

Come **Tutor** voglio candidare un mio beneficiario direttamente a un post #N della bacheca per ottenere una corsia prioritaria (fast-track).

Criteri di accettazione:
- Il ticket nasce SPECIAL, fast-track, in IN_LAVORAZIONE, collegato al post, con badge prioritario per il Call Center.
- Dalla bacheca il Tutor candida un suo beneficiario senza segnalazioni aperte; la segnalazione ha la tipologia della mansione dell'annuncio (review dello Sprint 6, §8.2).
- Un annuncio accetta una sola candidatura: la prima lo blocca finché il Call Center non decide; in bacheca l'annuncio bloccato mostra «Candidatura in valutazione», senza il pulsante (review dello Sprint 6, §8.1).

Dipendenze: US-901

#### US-307
**Scadenza nella Home del Tutor** · Must · 2 punti · R2 · 🎉 Done (Sprint 6)

Come **Tutor** voglio vedere nella Home la scadenza delle mie segnalazioni per non perdere il termine del passo in corso.

Criteri di accettazione:
- Nell'elenco del Tutor ("Le mie" e "Del progetto") la colonna "Scadenza" mostra l'ultimo giorno utile del timer attivo (es. "entro mer 04/11"), vuota se non c'è scadenza.
- Dal promemoria (4° giorno lavorativo) la scadenza è in grassetto con la scritta "in scadenza": l'informazione non è affidata al solo colore.
- Le segnalazioni con la scadenza più vicina sono in cima all'elenco.
- Scadenze future (es. sblocco della bacheca) useranno la stessa colonna.

Origine: note operative del PO, review dello Sprint 5 §8.3 (28/10).

Dipendenze: US-704

#### US-308
**Sede di competenza della segnalazione** · Must · 3 punti · R4 · 🎉 Done (Sprint 12)

Come **Tutor** voglio indicare la sede di competenza quando creo la segnalazione, perché è il luogo dei documenti di
fine tirocinio (planning del 09/11).

Criteri di accettazione:
- Alla creazione si sceglie tra le sedi attive del progetto della segnalazione (US-115). È **obbligatoria** se il
  progetto ha almeno una sede; se non ne ha, il campo non compare (PO, 09/11).
- Dopo l'inserimento il Tutor non la può cambiare; la correggono l'ADMIN e il Coordinatore, quest'ultimo solo nei
  progetti che coordina (US-112), con l'audit (prima, dopo, autore) (PO, 09/11).
- Si vede nel dettaglio della segnalazione. Le segnalazioni già esistenti restano senza sede.
- Fatto il 10/11: vale anche per la candidatura dalla bacheca; con una sola sede nel progetto è già selezionata.

#### US-309
**Correzione del progetto e della mansione richiesta di una segnalazione** · Must · 3 punti · R4 · 🎉 Done (Sprint 20)

Come **Tutor** voglio correggere il progetto e la mansione richiesta di una segnalazione inviata per sbaglio, senza
chiedere a qualcuno di intervenire sul database (ricerca A42, review dello Sprint 19).

Criteri di accettazione:
- Dopo l'invio, **solo il Tutor della segnalazione** corregge progetto e mansione richiesta, finché la segnalazione non
  ha una proposta all'azienda. Call Center e ADMIN non li correggono (PO, 28/11).
- Nella segnalazione **riaperta** il Tutor corregge la mansione richiesta, per le nuove proposte; il progetto resta
  (PO, 28/11).
- **Progetto**: uno dei progetti del Tutor della segnalazione. Se la sede di competenza (US-308) o il tipo di tirocinio
  (US-605) non valgono per il progetto nuovo, NEXUS chiede di sceglierli di nuovo, tra quelli del progetto.
- **Mansione richiesta**: una tipologia attiva del catalogo. Il testo libero si corregge solo mentre la segnalazione
  aspetta l'approvazione della nuova tipologia (US-302).
- Ogni correzione entra nell'audit con prima e dopo (EN-2) e compare nello storico della segnalazione.

Dipendenze: US-302, US-308, US-605

### E4 — Coda Call Center e fast-track (fase 3)

_Il Call Center lavora le segnalazioni in ordine FIFO, con priorità alle segnalazioni speciali._

#### US-401
**Coda FIFO** · Must · 5 punti · R1 · 🎉 Done (Sprint 1)

Come **operatore Call Center** voglio vedere la coda delle segnalazioni da lavorare, prima le speciali poi in ordine di arrivo per lavorare in modo equo e rapido.

Criteri di accettazione:
- La coda mostra NUOVA e IN_LAVORAZIONE non assegnate; le fast-track in cima con badge testuale.
- Filtri per progetto e zona; vista ottimizzata per desktop.

#### US-402
**Presa in carico** · Must · 2 punti · R1 · 🎉 Done (Sprint 2)

Come **operatore Call Center** voglio prendere in carico un ticket per evitare che due operatori lavorino lo stesso caso.

Criteri di accettazione:
- Il ticket passa in IN_LAVORAZIONE assegnato a me; se un collega lo ha preso un istante prima, ricevo un avviso (409).

Dipendenze: EN-1

#### US-403
**Approvazione fast-track** · Must · 5 punti · R2 · 🎉 Done (Sprint 7)

Come **operatore Call Center** voglio approvare una segnalazione speciale per trasformarla subito in proposta all'azienda.

Criteri di accettazione:
- All'approvazione: ticket in PROPOSTA_AZIENDA, mansione del post BLOCCATA, post ARCHIVED, in un'unica operazione.

Dipendenze: US-306

#### US-404
**Rifiuto fast-track** · Must · 3 punti · R2 · 🎉 Done (Sprint 7)

Come **operatore Call Center** voglio rifiutare una segnalazione speciale per declassarla a lavorazione normale.

Criteri di accettazione:
- Al rifiuto: fast-track disattivato, il tipo resta SPECIAL (traccia dell'origine), ticket in IN_LAVORAZIONE, post ancora PUBLISHED e di nuovo candidabile (review dello Sprint 6, §8.1).
- Il rifiuto richiede un motivo ed è registrato nell'audit (EN-2).

#### US-405
**Lavorazione condivisa tra operatori** · Must · 2 punti · R1 · 🎉 Done (Sprint 3)

Come **operatore Call Center** voglio poter lavorare anche le segnalazioni prese in carico da un collega per non
bloccare il lavoro quando un collega è assente. Decisione del PO nella review dello Sprint 2 (05/10).

Criteri di accettazione:
- Ogni operatore del Call Center (e l'ADMIN) può lavorare e abbinare una segnalazione in lavorazione anche se è in
  carico a un collega; l'assegnazione non cambia e audit e cronologia registrano chi ha agito.
- Nella lavorazione di una segnalazione di un collega compare "In carico a …" e il pulsante "Prendila in carico tu",
  che sposta l'assegnazione su di sé con evento di audit (operatore prima/dopo).
- "Le mie lavorazioni" offre anche la vista "Tutte le lavorazioni" del Call Center, con la colonna dell'operatore.

#### US-406
**«Acquisizione» per il Call Center** · Must · 2 punti · R5 · 🎉 Done (Sprint 24)

Come **operatore del Call Center** voglio che la mia azione sulla segnalazione e sulla richiesta di contatto si chiami
«acquisizione», perché «presa in carico» ora è solo del Tutor sul beneficiario (PO, 10/12; US-1413).

Criteri di accettazione:
- Nei testi del Call Center «presa in carico» diventa **«acquisizione»** (PO, 10/12). Testi proposti dal team, da
  vedere nel collaudo: «Prendi in carico» → «Acquisisci», «Prendila in carico tu» → «Acquisiscila tu», «in carico a te»
  → «acquisita da te», «non ancora presa in carico» → «non ancora acquisita», lo stato «In carico» della richiesta di
  contatto → «Acquisita».
- Lo stesso nelle notifiche, nelle email, nei messaggi di errore, nell'aiuto e nelle spec. I testi già cambiati
  dall'ADMIN in «Testi dei messaggi» (US-1204) non cambiano da soli.
- «Presa in carico» resta solo per il Tutor sul beneficiario (US-1413); l'ente resta «l'ente che lo ha in carico»
  (US-206).
- Fatto il 10/12:
  - nella Home «Coda delle segnalazioni (1 da acquisire)», «Segnalazioni acquisite da me», «Richieste di contatto (1 da
    acquisire)»; le viste «Da acquisire» e «Acquisite da me», con gli indirizzi `?vista=da-acquisire` e
    `?vista=acquisite`;
  - «Acquisisci», «Segnalazione n. … acquisita.», la colonna «Acquisita da», «acquisita da te», «Acquisiscila tu» e
    l'evento «Acquisizione» nella cronologia;
  - nelle richieste di contatto lo stato «Acquisita», «Hai acquisito la richiesta di contatto n. …» e «Acquisita da …»;
  - gli stessi verbi nei messaggi di errore, nell'avviso della disattivazione di un operatore e nelle spec; nessuna
    migrazione.
- Collaudo T-60.1 … T-60.4 sul PC del PO il 10/12; unita con la PR #274 (`fecc443`).

Dipendenze: US-402, US-405, US-507

### E5 — Aziende e mansioni

_Il Call Center mantiene il database delle aziende ospitanti e delle mansioni offerte._

#### US-501
**Anagrafica aziende** · Must · 3 punti · R1 · 🎉 Done (Sprint 2)

Come **operatore Call Center** voglio creare, modificare e disattivare aziende (ragione sociale, P.IVA, sede, referente, contatti) per avere un database affidabile per il matching.

Criteri di accettazione:
- La P.IVA è validata (11 cifre) e univoca; un'azienda con storico si disattiva, non si cancella.

#### US-502
**Mansioni dell'azienda** · Must · 3 punti · R1 · 🎉 Done (Sprint 2)

Come **operatore Call Center** voglio gestire le mansioni di un'azienda (titolo, descrizione, tipologia, zona) per sapere quali posizioni sono disponibili.

Criteri di accettazione:
- Lo stato LIBERA/BLOCCATA è visibile e non si modifica a mano: lo governano abbinamenti e chiusure.

#### US-503
**Storico e pregressi dell'azienda** · Must · 3 punti · R1 · 🎉 Done (Sprint 4)

Come **operatore Call Center / ADMIN** voglio vedere nella scheda dell'azienda lo storico immodificabile e i pregressi
(segnalazioni passate ed esiti) per valutare l'azienda prima di proporle un beneficiario. Aggiornata con la nota operativa
del PO (24/10): anticipata a R1 e mostrata anche durante l'abbinamento (US-604).

Criteri di accettazione:
- Riepilogo in testo: proposte, accettate, appuntamenti falliti, tirocini, assunzioni, esiti negativi.
- Elenco cronologico in sola lettura: segnalazione collegata, evento ed esito, autore, data; esclusioni con motivo.
- Visibile solo a Call Center e ADMIN.
- Le voci del riepilogo compaiono sempre, a zero finché i relativi eventi non esistono (arriveranno con R2 e R3), così la
  scheda non cambia forma (review dello Sprint 3, 24/10).

#### US-504
**Disattivazione impedita con mansioni bloccate** · Must · 1 punti · R1 · 🎉 Done (Sprint 3)

Come **operatore Call Center** voglio che non si possa disattivare un'azienda con mansioni bloccate da proposte in corso
per non far sparire dalle ricerche un'azienda che sta ancora valutando un beneficiario. Decisione del PO nella review
dello Sprint 2 (05/10).

Criteri di accettazione:
- La disattivazione è rifiutata (409) finché l'azienda ha mansioni bloccate; il messaggio indica mansione e numero della
  segnalazione (es. "la mansione «Magazziniere» è bloccata dalla segnalazione n. 30").

#### US-505
**Diario delle note dell'azienda** · Must · 2 punti · R1 · 🎉 Done (Sprint 4)

Come **operatore Call Center** voglio annotare informazioni utili sull'azienda in un diario di note datate per
condividerle con i colleghi e ritrovarle negli abbinamenti futuri. Nota operativa del PO, decisa il 24/10.

Criteri di accettazione:
- Nella scheda azienda, sezione "Note": elenco dal più recente con data, ora e autore; "Aggiungi nota" (testo
  obbligatorio, fino a 2000 caratteri). Le note si aggiungono, non si sovrascrivono né si cancellano.
- Visibili solo a Call Center e ADMIN.
- Audit: evento "nota aggiunta" sull'azienda, **senza il testo** (può contenere dati personali, come EN-4).

#### US-506
**Legale rappresentante e codici ATECO dell'azienda** · Must · 3 punti · R3 · 🎉 Done (Sprint 7)

Come **operatore Call Center** voglio registrare nella scheda dell'azienda il legale rappresentante e i codici ATECO
per avere i dati pronti per i documenti dei tirocini. Richiesta del PO, 29/10.

Criteri di accettazione:
- Legale rappresentante: nome, cognome, codice fiscale (con controllo formale), data e luogo di nascita, residenza.
  Può non coincidere con il referente.
- Codici ATECO: uno o più per azienda, con descrizione facoltativa; si aggiungono e si tolgono.
- Sono dati personali: visibili a Call Center e ADMIN e, per i propri tirocini, al Tutor; mai nei log; nell'audit solo
  che cosa è cambiato, senza i valori del legale rappresentante.

Dipendenze: US-501

#### US-507
**Richiesta di contatto di un'azienda dal Tutor** · Should · 5 punti · release da decidere · 🎉 Done (Sprint 19)

Come **Tutor** voglio chiedere al Call Center di contattare un'azienda che conosco, così che la richiesta non si perda
e un operatore la prenda in carico (PO, 15/11). Oggi passa tutto a voce o per email, senza traccia (analisi con il PO,
23/11).

Criteri di accettazione:
- La richiesta è **generale**: non riguarda un beneficiario né una segnalazione.
- **Solo aziende non ancora in anagrafica** (PO, 27/11): per un'azienda già in NEXUS il contatto non si chiede. Il
  Tutor scrive il nome e sceglie la zona del catalogo (US-106), tutti e due obbligatori; il settore (categoria
  merceologica, US-509) è facoltativo. Se ci sono aziende con un nome simile, NEXUS le mostra prima dell'invio, con la
  loro scheda: se è una di quelle, la richiesta non serve.
- Il Call Center ha l'elenco **«Richieste di contatto»**, dalla più vecchia, con il numero di quelle aperte nel menu.
  Nessuna email agli operatori.
- Un **operatore qualsiasi** la prende in carico; la richiesta mostra chi ce l'ha.
- Il Tutor vede le sue richieste in «Le mie richieste», con lo stato: aperta, in carico, chiusa.
- Invio e presa in carico nell'audit (EN-2), con autore e istante.

Dipendenze: US-511

#### US-508
**Partita IVA e nome da completare** · Must · 3 punti · R4 · 🎉 Done (Sprint 15)

Come **Call Center** voglio riconoscere le aziende arrivate dal database attuale senza partita IVA o senza nome, e
doverle completare, perché il database attuale non ha la partita IVA (PO, 19/11;
[analisi](../analisi/database-attuale.md)).

Criteri di accettazione:
- L'importazione (US-1309) mette **«00000000000»** come partita IVA mancante e **«Azienda senza nome n. ‹numero di
  Access›»** come nome mancante (PO, 19/11). Nel database l'unicità della partita IVA esclude «00000000000».
- Nessuno può salvare un'azienda con quei valori: il modulo li rifiuta e chiede quelli veri, così la prima modifica li
  corregge (PO, 19/11).
- Nell'elenco e nella scheda dell'azienda compare «Da completare» con il dato che manca; l'elenco si filtra sulle
  aziende da completare.
- Nei documenti, al posto di «00000000000», c'è la riga da completare.
- Fatto il 19/11: l'unicità della partita IVA è un indice univoco parziale che esclude «00000000000»; anche il nome
  segnaposto, nei documenti, diventa la riga da completare; nella demo due aziende da completare (T-25.1).

Dipendenze: US-501

#### US-509
**Categoria merceologica e attività dell'azienda** · Must · 3 punti · R4 · 🎉 Done (Sprint 15)

Come **Call Center** voglio indicare la categoria merceologica e l'attività di un'azienda, e cercare le aziende per
categoria, per non perdere la classificazione del database attuale (PO, 19/11).

Criteri di accettazione:
- Catalogo dell'ADMIN **«Categorie merceologiche»** con le 55 voci del database attuale (Albergo, Ristorante /
  Trattoria / Bistrot, Pulizie e facchinaggio…): si aggiungono, rinominano e disattivano come gli altri cataloghi.
- Nella scheda dell'azienda: categoria merceologica (facoltativa, dal catalogo) e descrizione dell'attività (testo
  libero, es. «Pizzeria»).
- Nell'elenco delle aziende la categoria si vede e si filtra.
- Le modifiche entrano nell'audit dell'azienda.
- Fatto il 19/11: 53 categorie, cioè le 55 righe di Access meno due vuote e mai usate, con l'id fisso che
  l'importazione ritrova anche dopo una rinomina; categoria e attività anche nel dettaglio dell'abbinamento.

Dipendenze: US-501, US-106

#### US-510
**Referenti e recapiti dell'azienda** · Must · 5 punti · R4 · 🎉 Done (Sprint 15)

Come **Call Center** voglio registrare più referenti di un'azienda, ognuno con il ruolo e i suoi recapiti, e gli altri
recapiti dell'azienda, per non perdere i contatti del database attuale (PO, 19/11).

Criteri di accettazione:
- Un'azienda ha **più referenti**: nome, ruolo, telefono, cellulare, email. Il referente di oggi (US-501) diventa il
  primo.
- I ruoli sono un catalogo dell'ADMIN, con le voci del database attuale ripulite: Titolare, Referente, Responsabile
  del personale, Legale rappresentante, Presidente, Direttore…
- L'azienda ha anche **cellulare, fax, seconda email** e una **sede operativa** (indirizzo e comune, US-1007).
- I dati dei referenti entrano nell'audit solo come «cambiati»: sono dati personali.
- Fatto il 19/11: fino a 10 referenti, ognuno con almeno il nome o il ruolo (in Access 1.129 referenti hanno il solo
  ruolo); 12 ruoli iniziali; il referente di oggi entra come primo, senza ruolo.

Dipendenze: US-501, US-1007


#### US-511
**Zona dell'azienda e aziende per il Tutor** · Must · 5 punti · R4 · 🎉 Done (Sprint 18)

Come **Tutor** voglio vedere le aziende del database con pochi dati essenziali, per sapere quali conosce già il Call
Center prima di chiedere un contatto (analisi con il PO, 23/11). Anticipata nello Sprint 18 dal PO il 26/11: il Tutor
deve vedere le aziende subito.

Criteri di accettazione:
- **Zona dell'azienda**: una zona del catalogo (US-106), facoltativa, che il Call Center sceglie nella scheda; nel suo
  elenco delle aziende è una colonna e un filtro. Le aziende importate (US-1309) partono senza: in Access il campo non
  è mai stato usato. Il collegamento tra zone e comuni verrà in un secondo momento, non in questa storia (PO, 23/11).
- **Aziende per il Tutor**: la voce «Aziende» nel menu del Tutor, in sola lettura, con le sole aziende attive. Per
  ognuna: nome, settore, zona, indirizzo con il comune (sede operativa, altrimenti legale). Si cerca per nome e si
  filtra per settore e zona.
- Il Tutor non vede altro: niente partita IVA, recapiti, referenti, diario, mansioni o storico. L'API per il Tutor
  restituisce solo quei campi (minimizzazione), e il Tutor non crea né modifica aziende.
- Vede anche **stelle e pollici** (US-514) (PO, 26/11).
- Nella stessa lista arriveranno il simbolo **🚢** della nave scuola, con US-515, e le **valutazioni dei tirocini**,
  con US-1104: la faccina media nella lista e, nella scheda in sola lettura, l'elenco a pagine con data, faccina, nota
  e nome del Tutor che l'ha data (PO, 25 e 26/11).
- **«Azzera i filtri»** nei due elenchi delle aziende (PO, 26/11, dal collaudo).
- Fatto il 26/11 (V53, deploy `3a64364`). Il catalogo delle categorie merceologiche si legge anche dal Tutor, per il
  filtro.

Dipendenze: US-106, US-509, US-1007, US-514

#### US-512
**Tentativi di contatto ed esito della richiesta** · Should · 5 punti · release da decidere · 🎉 Done (Sprint 19)

Come **Call Center** voglio registrare ogni tentativo di contatto con l'azienda e chiudere la richiesta con l'esito,
così che il Tutor sappia com'è andata (analisi con il PO, 23/11).

Criteri di accettazione:
- Per ogni **tentativo** l'operatore segna data, esito e nota. Gli esiti sono fissi: «Disponibile a ospitare
  tirocini», «Non interessata», «Non raggiungibile». La nota è facoltativa ed è per il Tutor: niente dati personali.
- I tentativi non chiudono la richiesta: la **chiude a mano** l'operatore, quando decide, con l'esito finale e una
  nota (PO, 23/11). Alla chiusura collega la richiesta all'azienda del database, se c'è o se l'ha appena creata.
- Il Tutor vede **tutti i tentativi**, con data, esito e nota, in «Le mie richieste» (PO, 23/11).
- Alla chiusura il Tutor riceve l'**avviso nell'app e per email**, con l'esito e la nota. I testi si cambiano da
  «Testi dei messaggi» (US-1204). Email con oggetto «PORTALE NEXUS - Richiesta di contatto n. N - …» e firma «Portale
  Nexus».
- Tentativi e chiusura nell'audit (EN-2).

Dipendenze: US-507, US-1204

#### US-513
**Elenco delle aziende a pagine** · Must · 3 punti · R4 · 🎉 Done (Sprint 17)

Come **operatore del Call Center** voglio sfogliare l'elenco delle aziende una pagina alla volta, per non aspettare che
arrivino tutte (PO, 24/11, collaudo T-27.2). Dal passaggio in produzione le aziende sono 13.799, e l'elenco le carica
tutte insieme.

Criteri di accettazione:
- L'elenco mostra una pagina alla volta, in ordine di ragione sociale, con i filtri di oggi: ricerca, disattivate, da
  completare, categoria.
- **10, 25, 50 o 100 aziende per pagina**, da un menu a tendina (PO, 24/11); 25 se non si sceglie.
- Pulsanti Prima, Precedente, Successiva e Ultima, con «Pagina 3 di 552»; sopra la tabella quante aziende in tutto e
  quali si vedono.
- Pagina e aziende per pagina restano nell'indirizzo, come i filtri; un filtro nuovo riparte dalla prima pagina.
- Accessibile (WCAG 2.2 AA): etichette visibili, navigazione con un nome, focus all'inizio della tabella dopo un cambio
  di pagina.

Dipendenze: US-501, US-1309

#### US-514
**Affidabilità e interesse al progetto dell'azienda** · Must · 5 punti · R4 · 🎉 Done (Sprint 18)

Come **operatore del Call Center** voglio segnare nella scheda dell'azienda quanto è affidabile e quanto è interessata
al progetto, per capire a colpo d'occhio chi chiamare (PO, 25/11). Nel database attuale lo si scrive con dei simboli
all'inizio del nome: `$` per l'affidabilità, `£` per l'interesse.

Criteri di accettazione:
- **Affidabilità**: da 1 a 4 stelle, facoltativa. L'operatore vede 4 stelle vuote, bianche, e clicca quella che vuole:
  si riempiono fino a lì. Si può togliere.
- **Interesse al progetto**: uno o due pollici alzati, facoltativo, nello stesso modo.
- Icone disegnate da NEXUS, non emoji: le stelle vuote sono davvero bianche e si vedono uguali su ogni PC. Si usano da
  tastiera, e il lettore di schermo legge per esempio «Affidabilità: 3 stelle su 4».
- Le cambiano gli operatori e l'ADMIN; ogni cambio entra nell'audit (EN-2), con prima e dopo.
- **Elenco delle aziende** (US-513): una colonna per le stelle e una per i pollici, e i filtri «almeno N stelle» e
  «interessata al progetto» (PO, 25/11).
- **Nomi ripuliti, senza perdere il dato** (PO, 25/11). I simboli all'inizio del nome passano nei campi nuovi:
  - ogni `$` è una stella; i cinque `$` di un'azienda valgono 4 stelle;
  - ogni `£` è un pollice, al massimo due;
  - `&` e `^` sono refusi e si tolgono. La `&` dentro il nome resta, come in «Rossi & C.».

  Lo fa una migrazione sulle aziende già in NEXUS, e la stessa regola entra nell'importazione (US-1309) per quando si
  azzera la pre-produzione. Nel database attuale: 271 aziende con le stelle, 90 con i pollici, 4 con la `&` e 1 con il
  `^` all'inizio; nessun nome resta vuoto.
- Un nome nuovo o corretto non può iniziare con `$`, `£`, `&` o `^`: NEXUS lo dice e indica stelle e pollici. Così
  l'abitudine del database attuale non sporca di nuovo i nomi.
- Il Tutor vede stelle e pollici nella sua lista delle aziende, con US-511 (PO, 26/11).
- Subito, anche nel collaudo (PO, 26/11): i dati finti del collaudo (EN-11) hanno alcune aziende con stelle e pollici,
  come dopo la conversione.
- Fatto il 26/11 (V52, deploy `1603fcc`). La conversione, provata prima sui nomi veri del file Access con i soli
  conteggi, ha dato 143 aziende con 1 stella, 107 con 2, 20 con 3 e 1 con 4; 89 con un pollice e 1 con due; 343 nomi
  ripuliti, ognuno con la sua voce di audit. In produzione i conteggi tornano (T-35.6).

Dipendenze: US-513, US-1309

#### US-515
**Azienda «nave scuola»** · Must · 5 punti · R4 · 🎉 Done (Sprint 18)

Come **operatore del Call Center** voglio sapere quali aziende sono adatte come «nave scuola», per vederle subito
quando scelgo dove proporre un beneficiario (PO, 25/11).

Criteri di accettazione:
- Nel report di restituzione (US-1101) il Tutor può indicare, se vuole, che l'azienda è adatta come nave scuola.
- Se lo indica, l'**operatore della segnalazione** riceve l'avviso nell'app e per email, con il collegamento alla
  scheda dell'azienda. I testi si cambiano da «Testi dei messaggi» (US-1204); email con oggetto «PORTALE NEXUS - …» e
  firma «Portale Nexus». La proposta resta anche nel diario dell'azienda.
- Nella **scheda dell'azienda** operatori e ADMIN segnano o tolgono «Nave scuola»: decidono loro, anche senza una
  proposta del Tutor. Il cambio entra nell'audit (EN-2).
- Il simbolo 🚢, un'icona disegnata da NEXUS con il testo «Nave scuola» per il lettore di schermo, sta accanto al nome
  dell'azienda **ovunque la si sceglie**: elenco delle aziende (con un filtro), abbinamento, proposta, bacheca del Call
  Center. Non nella bacheca dei Tutor, che è anonima (E9).
- Il Tutor vede il simbolo nella sua lista delle aziende, con US-511 (PO, 26/11).

Dipendenze: US-1101, US-1204, US-513

#### US-516
**Partita IVA dal Registro Imprese** · Must · 5 punti · — · 🎉 Done (Sprint 25)

Come **PO** voglio che NEXUS trovi nel Registro Imprese la partita IVA delle aziende arrivate dal database attuale, che
non ce l'hanno, per non doverle cercare una per una (PO, 11/12; [analisi, §6.1](../analisi/database-attuale.md)).

Criteri di accettazione:
- **La fonte** è il portale gratuito dei dati ad elevato valore delle imprese (InfoCamere per le Camere di Commercio,
  <https://hvdataset.infocamere.it>, licenza CC BY 4.0): ragione sociale, forma giuridica, codice fiscale e sede legale
  delle società, che il PO scarica in file CSV (il portale ha un CAPTCHA). Ci sono solo le società, non le ditte
  individuali. Per una società il codice fiscale è la partita IVA, salvo un cambio di provincia del domicilio fiscale.
- **Due dati nuovi nell'azienda da completare** (US-508): la partita IVA e il nome trovati nel Registro Imprese (PO,
  11/12).
- **Abbinamento esatto: la partita IVA si trascrive in automatico** (PO, 11/12). Esatto vuol dire: stesso nome, a meno
  di maiuscole, accenti, punteggiatura e forma giuridica abbreviata o per esteso; stesso comune della sede legale; una
  sola società così nel Registro; partita IVA che nessun'altra azienda di NEXUS ha già (proposta del team). La
  trascrizione entra nell'audit come fatta «dal Registro Imprese» (EN-2). Si trascrive anche da una società cancellata,
  e la scheda mostra «Cancellata nel Registro Imprese» (PO, 14/12).
- **Altrimenti si valuta a mano** (PO, 11/12): NEXUS propone la società più simile dello stesso comune, con partita IVA
  e nome; se non c'è, l'unica società con lo stesso nome in un altro comune, anche per le aziende senza comune (PO,
  14/12). Nella scheda dell'azienda «Usa questa partita IVA» la trascrive e «Non è lei» toglie la proposta;
  nell'elenco delle aziende il filtro «Da valutare» (proposta del team). Valuta il Call Center, come per la modifica
  dell'azienda: un ADMIN solo se ha anche quel ruolo (US-118).
- Il nome dell'azienda in NEXUS non cambia: quello del Registro serve per il confronto (proposta del team).
- Accanto ai dati del Registro c'è la fonte, come chiede la licenza: «Fonte: Registro Imprese, dati ad elevato valore
  (CC BY 4.0)».
- **L'importazione** si lancia sul server con i file del PO, come quella del database attuale (US-1309): i dati non
  entrano nel repository, i log non hanno nomi e alla fine c'è un resoconto (trascritte, da valutare, senza proposta).
  Si può ripetere con file nuovi; una partita IVA già inserita non si tocca. Prima si prova in locale sui file veri.
- Change `add-company-registry-vat`, migrazione V72. Prova in locale sui file veri e sulle 13.799 aziende del file
  Access: 1.338 trascritte (270 da società cancellate), 1.235 da valutare. Collaudo T-67.1 … T-67.5 sul PC del PO il
  14/12; unita con la PR #291 (`1a8afce`). In produzione dal 14/12 (`dae118d`); l'importazione dello stesso giorno:
  1.338 trascritte (270 da società cancellate), 1.235 da valutare, 9.636 senza proposta.

Dipendenze: US-508, US-1309

### E6 — Abbinamento (fase 4)

_Il Call Center abbina il beneficiario a una mansione libera e la blocca._

#### US-601
**Ricerca mansioni compatibili** · Must · 5 punti · R1 · 🎉 Done (Sprint 2)

Come **operatore Call Center** voglio trovare le mansioni libere compatibili con il beneficiario (zona, tipologia) escludendo le aziende in blacklist per abbinare velocemente.

Criteri di accettazione:
- Sono proposte solo mansioni LIBERE di aziende attive e non escluse per quel ticket.

Dipendenze: US-502

#### US-602
**Abbinamento e proposta** · Must · 5 punti · R1 · 🎉 Done (Sprint 2)

Come **operatore Call Center** voglio assegnare una mansione al ticket per proporre il beneficiario all'azienda.

Criteri di accettazione:
- La mansione diventa BLOCCATA dal ticket e il ticket passa in PROPOSTA_AZIENDA.
- Se la mansione è stata appena bloccata da un altro ticket, l'abbinamento fallisce con un messaggio chiaro.

Dipendenze: EN-1, US-601

#### US-603
**Esclusione di un'azienda** · Should · 2 punti · R2 · 🎉 Done (Sprint 5)

Come **operatore Call Center** voglio escludere un'azienda per un ticket, con motivo per non riproporla allo stesso beneficiario.

Criteri di accettazione:
- Un'azienda esclusa non compare più nella ricerca per quel ticket.

#### US-604
**Dettagli di azienda e mansione durante l'abbinamento** · Must · 5 punti · R1 · 🎉 Done (Sprint 4)

Come **operatore Call Center** voglio aprire, dalla ricerca delle mansioni compatibili, una finestra con la scheda
dell'azienda, la scheda della mansione, le note e i pregressi dell'azienda per scegliere la proposta con tutte le
informazioni. Nota operativa del PO, decisa il 24/10.

Criteri di accettazione:
- Pulsante "Dettagli" accanto a "Proponi" per ogni mansione compatibile; la finestra mostra: scheda azienda (ragione
  sociale, sede, referente e contatti, stato), scheda mansione (titolo, tipologia, zona, descrizione), note più recenti
  (US-505) e pregressi con riepilogo (US-503); da qui si può proporre con la stessa conferma.
- Dialogo modale accessibile: focus nella finestra e intrappolato finché è aperta, chiusura con Esc o "Chiudi", ritorno
  del focus sul pulsante di partenza; a schermo intero sui dispositivi piccoli.

Dipendenze: US-503, US-505

#### US-605
**Una mansione per più segnalazioni, una per tipo di tirocinio** · Must · 8 punti · R4 · 🎉 Done (Sprint 15)

Come **Call Center** voglio proporre la stessa mansione a più segnalazioni, una per ogni tipo di tirocinio, sapendo
sempre se la mansione è già assegnata, per non perdere un posto che l'azienda offre anche per un altro tipo (PO,
15/11). Esempio: la mansione «Cameriere» dell'azienda Alfa può avere un tirocinio Extracurriculare (cioè non
curriculare) e uno Di inclusione.

Criteri di accettazione:
- Il Tutor indica il **tipo di tirocinio** quando crea la segnalazione, anche dalla bacheca: obbligatorio, tra i tipi
  attivi ammessi dal progetto (US-115); «Di inclusione» solo con l'ente e il case manager del beneficiario (US-206).
  La scheda del tirocinio parte da quel tipo (PO, 15/11).
- Una mansione può essere assegnata a più segnalazioni aperte, **al massimo una per tipo di tirocinio**: la proposta
  di una mansione che ha già una segnalazione aperta dello stesso tipo è rifiutata.
- Una mansione già assegnata a una segnalazione di un altro tipo compare tra quelle proponibili, con un **avviso ben
  visibile** («Già assegnata alla segnalazione n. … (tipo)»), anche nei dettagli e nella conferma della proposta (PO,
  15/11).
- Il tipo si corregge fino all'avvio del tirocinio, solo verso un tipo che sulla mansione non ha già una segnalazione
  aperta.
- Rifiuto, scadenza del timer, appuntamento fallito e report di restituzione liberano la mansione solo per quella
  segnalazione.
- La bacheca resta com'è: l'annuncio si archivia alla prima assegnazione (PO, 15/11).
- Le segnalazioni già aperte prendono il tipo dalla scheda del tirocinio, se c'è; altrimenti il Call Center vede «tipo
  non indicato» finché il Tutor non lo indica (PO, 15/11).
- Fatto il 20/11: l'assegnazione sta sulla segnalazione, con un indice univoco per mansione e tipo; lo stato BLOCCATA
  della mansione resta come riassunto («assegnata ad almeno una segnalazione»), così la release precedente la legge
  come prima (A16). Con il report e la mansione non più disponibile l'assegnazione resta per quel tipo.

Dipendenze: US-301, US-602, US-115, US-206

#### US-606
**Togliere l'esclusione di un'azienda per una segnalazione** · Must · 3 punti · R4 · 🎉 Done (Sprint 20)

Come **Call Center** voglio togliere l'esclusione di un'azienda per una segnalazione, quando è stata messa per sbaglio
o le cose sono cambiate, perché l'azienda torni tra le mansioni compatibili (ricerca A42, review dello Sprint 19).

Criteri di accettazione:
- **Call Center e ADMIN** tolgono un'esclusione dall'elenco delle aziende escluse della segnalazione, con un motivo
  obbligatorio. Vale anche per l'esclusione nata dal rifiuto della proposta da parte del Tutor (US-702).
- L'azienda torna tra le mansioni compatibili della segnalazione.
- L'esclusione non si cancella: resta nello storico della segnalazione come tolta, con chi, quando e il motivo.
- La rimozione entra nell'audit (EN-2).
- Fatto il 30/11: si toglie alle stesse condizioni dell'esclusione (segnalazione presa in carico, in lavorazione o
  riaperta); l'azienda si può escludere di nuovo; le esclusioni tolte stanno in un elenco a parte, con i due motivi, e
  nello storico dell'azienda (V58, tabella in sola aggiunta).

Dipendenze: US-603, US-702

### E7 — Proposta e timer (fase 5)

_Il Tutor valuta la proposta; i tempi di risposta sono presidiati da un timer di 7 giorni lavorativi._

#### US-701
**Accettazione della proposta** · Must · 3 punti · R2 · 🎉 Done (Sprint 4)

Come **Tutor** voglio accettare la proposta per il mio beneficiario per far partire il contatto con l'azienda.

Criteri di accettazione:
- Il ticket passa in PROPOSTA_ACCOLTA e parte il timer di 7 giorni lavorativi, con scadenza visibile.
- Accetta solo il Tutor della segnalazione: i tutor, di norma, non sono intercambiabili come gli operatori del Call
  Center (PO, 27/10).

Dipendenze: US-703

#### US-702
**Rifiuto della proposta** · Should · 3 punti · R2 · 🎉 Done (Sprint 5)

Come **Tutor** voglio rifiutare la proposta con motivo per tornare alla ricerca di un'altra mansione.

Criteri di accettazione:
- Il motivo è obbligatorio; la mansione torna LIBERA, il ticket torna al Call Center in RIAPERTO e l'azienda è esclusa per quel ticket.
- L'operatore riceve la notifica (in app e via email).

#### US-703
**Calendario dei giorni lavorativi** · Must · 3 punti · R2 · 🎉 Done (Sprint 4)

Come **team di sviluppo** voglio calcolare le scadenze escludendo sabati, domeniche e festività per avere timer corretti.

Criteri di accettazione:
- La scadenza di 7 giorni lavorativi salta sabati, domeniche, festività nazionali, il patrono e le chiusure del calendario
  unico (US-107).
- Festività nazionali calcolate nel codice: 1/1, 6/1, 25/4, 1/5, 2/6, 15/8, 1/11, 8/12, 25/12, 26/12, Pasqua e
  Pasquetta. Il 4 ottobre **non** è considerato festivo (PO, 24/10).

Dipendenze: US-107

#### US-704
**Promemoria al 4° giorno** · Must · 3 punti · R2 · 🎉 Done (Sprint 5)

Come **Tutor** voglio ricevere un solo promemoria al 4° giorno lavorativo senza azioni per non far scadere la proposta.

Criteri di accettazione:
- Il promemoria parte una sola volta anche se il job gira più volte (idempotenza).
- Il controllo gira ogni ora: il promemoria arriva entro un'ora dall'inizio del 4° giorno lavorativo (planning dello
  Sprint 5).

Dipendenze: US-1201

#### US-705
**Scadenza del timer** · Must · 3 punti · R2 · 🎉 Done (Sprint 5)

Come **Call Center** voglio che allo scadere del 7° giorno lavorativo la mansione torni libera per non tenere bloccate posizioni inattive.

Criteri di accettazione:
- Allo scadere: mansione LIBERA, ticket in RIAPERTO, evento nello storico e nell'audit; notifica al Tutor e all'operatore.
- Il timer scade alla fine del 7° giorno lavorativo (mezzanotte di Roma); il controllo gira ogni ora (planning dello
  Sprint 5).

### E8 — Appuntamento e rilancio (fase 6)

_Il Tutor registra l'esito dell'appuntamento; se fallisce, la mansione può essere rilanciata in bacheca._

#### US-801
**Appuntamento preso** · Must · 2 punti · R2 · 🎉 Done (Sprint 5)

Come **Tutor** voglio registrare che l'appuntamento con l'azienda è fissato per avanzare il percorso.

Criteri di accettazione:
- Il ticket passa in APPUNTAMENTO e il timer si ferma.

#### US-802
**Appuntamento fallito** · Must · 3 punti · R2 · 🎉 Done (Sprint 5)

Come **Tutor** voglio registrare che l'appuntamento non è andato a buon fine per riaprire la ricerca.

Criteri di accettazione:
- Il ticket passa in RIAPERTO e la mansione torna LIBERA; l'evento entra nell'audit trail dell'azienda.
- Il Tutor indica il motivo: causa da un menu ("L'azienda non ha confermato il tirocinio", "Il beneficiario ha
  rinunciato", "Il beneficiario non si è presentato", "Altro"; voci provvisorie) e nota, obbligatoria con "Altro"; il
  motivo va in cronologia e nello storico dell'azienda. Nessuna esclusione automatica dell'azienda: decide l'operatore
  (review dello Sprint 4, §8.2).
- La segnalazione riaperta resta in carico allo stesso operatore, in cima a "In carico a me" con l'evidenza "Riaperta",
  e si può abbinare di nuovo (review dello Sprint 4, §8.2). Stima portata da 2 a 3 punti nel planning dello Sprint 5.

#### US-803
**Rilancio in bacheca** · Must · 5 punti · R2 · 🎉 Done (Sprint 6)

Come **Tutor** voglio chiedere il rilancio della mansione in bacheca dopo un appuntamento fallito per offrirla ad altri beneficiari.

Criteri di accettazione:
- Nel modulo dell'appuntamento fallito (US-802) il Tutor trova la casella "Chiedi il rilancio in bacheca" (review Sprint 5, §8.1).
- Si crea una bozza di post precompilata dalla mansione, riservata al progetto del ticket, collegata al ticket.
- La bozza non è visibile ai Tutor finché il Call Center non la pubblica (US-902).
- Il Call Center riceve una notifica.

Dipendenze: US-802, US-1201

#### US-804
**Correzione dell'appuntamento registrato** · Must · 2 punti · R4 · 🎉 Done (Sprint 20)

Come **Tutor** voglio correggere la nota dell'appuntamento fissato con l'azienda, per esempio data e ora, se l'ho
scritta male o l'appuntamento è stato spostato (ricerca A42, review dello Sprint 19).

Criteri di accettazione:
- Il **Tutor della segnalazione** corregge la nota finché la segnalazione è in «Appuntamento», cioè prima dell'avvio
  del tirocinio. La nota corretta è obbligatoria (PO, 30/11).
- Con la segnalazione in «Appuntamento», i dati della proposta mostrano la nota in vigore (PO, 30/11).
- La correzione compare nello storico della segnalazione, con l'autore e l'istante, e la vede anche l'operatore.
  Nessun avviso nuovo.
- La correzione entra nell'audit (EN-2): la nota è testo libero, quindi solo «cambiata».

Dipendenze: US-801

### E9 — Bacheca opportunità

_Le mansioni disponibili sono visibili ai Tutor in forma anonima e gestite dal Call Center._

#### US-901
**Bacheca per il Tutor** · Must · 3 punti · R2 · 🎉 Done (Sprint 6)

Come **Tutor** voglio consultare gli annunci pubblici e quelli dei miei progetti, senza il nome dell'azienda per proporre beneficiari adatti.

Criteri di accettazione:
- Il nome dell'azienda non arriva mai al browser del tutor (filtrato dall'API).
- Il Tutor non vede né il titolo né le note dell'annuncio (possono contenere il nome dell'azienda): solo numero (#N), tipologia, zona, fascia d'età, orario, durata e l'indicazione "solo per il tuo progetto" per i post riservati (review Sprint 5, §8.2).
- Un annuncio vive solo finché la sua mansione è disponibile: abbinamento, ritiro della mansione o disattivazione dell'azienda lo archiviano, con il motivo nell'audit (decisione del PO, 28/10).
- Annunci filtrabili per zona e tipologia; consultabili da smartphone.

#### US-902
**Gestione della bacheca** · Must · 5 punti · R2 · 🎉 Done (Sprint 6)

Come **operatore Call Center** voglio vedere le bozze, modificarle, pubblicarle e archiviarle per controllare cosa è visibile ai tutor.

Criteri di accettazione:
- Solo Call Center e ADMIN modificano i post; la pubblicazione registra la data.

#### US-903
**Sblocco a tutti dopo 7 giorni** · Must · 2 punti · R2 · 🎉 Done (Sprint 6)

Come **operatore Call Center** voglio rendere pubblico un post riservato a un progetto per allargare la platea se nessuno risponde.

Criteri di accettazione:
- Il comando è disponibile solo dopo 7 giorni solari dalla pubblicazione; registra la data dello sblocco.

#### US-904
**Annuncio da una mansione libera** · Should · 3 punti · R2 · 🎉 Done (Sprint 6)

Come **operatore Call Center** voglio creare un annuncio partendo da una mansione libera per promuovere le posizioni aperte.

Criteri di accettazione:
- Una mansione può avere un solo annuncio attivo (bozza o pubblicato).

### E10 — Tirocinio e documenti (fase 7)

_I dati amministrativi del tirocinio producono Convenzione e Progetto Formativo in Word._

#### US-1001
**Scheda amministrativa del tirocinio** · Must · 8 punti · R3 · 🎉 Done (Sprint 7)

Come **Tutor** voglio compilare i dati del tirocinio (date, monte ore, dati anagrafici necessari come il codice fiscale) per preparare i documenti.

Criteri di accettazione:
- I campi e le validazioni seguono i moduli ufficiali della cooperativa.
- Fino ai moduli reali (Q5) si usano campi segnaposto, sostituibili senza cambiare il flusso (review dello Sprint 6, §8.3).
- La compila il Tutor della segnalazione dopo l'appuntamento fissato e la corregge in qualunque momento, anche a
  tirocinio avviato (PO, 29/10). Scheda e documenti sono competenza del Tutor: il Call Center non la vede (PO, 29/10).
- Campi (PO, 28–29/10):
  - tipo di tirocinio (US-108), data di inizio, data di fine prevista, sede del tirocinio; l'orario è la griglia di
    US-1002, che ha sostituito le ore settimanali;
  - uno o più tutor aziendali (nome e recapito);
  - il codice ATECO giusto, scelto tra quelli dell'azienda (US-506). Se manca, il Tutor lo aggiunge da qui e va nella
    scheda dell'azienda;
  - il legale rappresentante dell'azienda (US-506). Se manca, il Tutor lo inserisce da qui; correggerlo resta al Call
    Center;
  - dati del beneficiario per i documenti: codice fiscale, data e luogo di nascita, residenza. Sono solo nella scheda
    del tirocinio, non nell'anagrafica (minimizzazione), e rientrano nell'anonimizzazione (US-1303);
  - periodi di sospensione previsti (dal–al, più righe, senza sovrapposizioni), anticipati da US-1002;
  - note.

Dipendenze: US-108, US-506 · Domande aperte: Q5

#### US-1002
**Griglia oraria e monte ore** · Must · 5 punti · R3 · 🎉 Done (Sprint 7)

Come **Tutor** voglio definire l'orario settimanale per calcolare correttamente il monte ore.

Criteri di accettazione:
- Il monte ore si calcola da griglia oraria, date e periodi di sospensione, e si ricalcola quando cambiano.
- I periodi di sospensione si inseriscono nella scheda del tirocinio (US-1001, dal 29/10); qui si usano per il calcolo.
- Griglia (PO, 29/10): due fasce per tirocinio, precompilate 9–13 e 14–18 e modificabili; ogni giorno usa una o
  entrambe le fasce. Le ore si indicano **per giorno**: se mancano valgono le fasce intere (es. 9–13 e 14–18, ma 3 ore).
- Le festività nazionali si escludono dal monte ore con una scelta nella scheda, attiva di default; il patrono no
  (dipende dalla sede: se serve si inserisce come sospensione).
- Totale settimanale al massimo di 40 ore (PO, 29/10).
- Stima portata da 3 a 5 punti (PO, 29/10).

Domande aperte: Q5

#### US-1003
**Avvio del tirocinio** · Must · 1 punti · R3 · 🎉 Done (Sprint 8)

Come **Tutor** voglio confermare l'avvio del tirocinio per tracciarne l'inizio.

Criteri di accettazione:
- Il ticket passa in IN_TIROCINIO solo con scheda completa (review dello Sprint 7, §8.2):
  - tipo di tirocinio, data di inizio, data di fine prevista, sede, codice ATECO;
  - almeno un tutor aziendale e la griglia oraria con almeno un giorno;
  - codice fiscale, data e luogo di nascita e residenza del beneficiario;
  - legale rappresentante dell'azienda con codice fiscale, nascita e residenza.

  Sospensioni e note sono facoltative. Se manca qualcosa, la pagina dice cosa e porta al campo.
- L'avvio non blocca la scheda: il Tutor la corregge anche a tirocinio avviato (PO, 29/10).

#### US-1004
**Convenzione in Word** · Must · 5 punti · R3 · 🎉 Done (Sprint 8)

Come **Tutor** voglio generare e scaricare la Convenzione compilata per evitare la compilazione manuale. I documenti
sono competenza del Tutor (PO, 29/10).

Criteri di accettazione:
- I segnaposto del template (es. {NOME_TIROCINANTE}, {MONTE_ORE_TOTALE}, {GRIGLIA_ORARIA}) sono sostituiti; il file si apre in Word senza errori.
- Per ora modelli segnaposto, **uno per tipo di tirocinio**, nel codice; il Tutor li scarica compilati dalla scheda
  (review dello Sprint 7, §8.3). La modifica dei modelli sarà una storia a parte, quando il PO avrà deciso come.
- Il modello dipende dal tipo di tirocinio (US-108, PO 29/10); altri parametri da definire.

Domande aperte: Q5

#### US-1005
**Progetto Formativo in Word** · Must · 3 punti · R3 · 🎉 Done (Sprint 8)

Come **Tutor** voglio generare e scaricare il Progetto Formativo per completare la documentazione.

Criteri di accettazione:
- Stesse regole della Convenzione, con il proprio template.

Dipendenze: US-1004 · Domande aperte: Q5

#### US-1006
**Integrazione dei modelli Word reali** · Must · — · R4 · ↪️ Sostituita

Come **Tutor** voglio scaricare Convenzione e Progetto Formativo sui modelli reali della cooperativa, al posto dei
segnaposto, per usarli senza ritoccarli (Q5). Decisione del PO dell'08/11: si farà in **uno sprint dedicato**, come la
revisione UX/UI (US-1305).

↪️ **Sostituita il 09/11** (planning dello Sprint 12): con i modelli reali arrivati, la storia è divisa in US-1007,
US-1008, US-1009, US-1010, US-1011 ed EN-8.

#### US-1007
**Indirizzi con il comune** · Must · 3 punti · R4 · 🎉 Done (Sprint 13)

Come **Tutor** voglio che sede legale dell'azienda, sede del tirocinio e residenza del beneficiario abbiano il comune
dall'elenco ufficiale (US-114), per avere città e provincia corrette nei documenti (planning del 09/11).

Criteri di accettazione:
- Sede legale dell'azienda: indirizzo e comune. Sede del tirocinio: indirizzo e comune; la provincia del soggetto
  promotore nella convenzione è quella della sede del tirocinio.
- Residenza del beneficiario (nella scheda del tirocinio, come oggi): comune, via, numero civico (PO, 09/11).
- I dati già inseriti come testo libero si ripassano a mano (nella demo si rigenerano).

Dipendenze: US-114

#### US-1008
**Convenzione e progetti formativi** · Must · 8 punti · R4 · 🎉 Done (Sprint 13)

Come **Tutor** voglio registrare la convenzione del tirocinio e uno o più progetti formativi, per riformulare il
progetto quando serve senza rifare la convenzione (planning del 09/11).

Criteri di accettazione:
- Una segnalazione ha **un** tirocinio e **una** convenzione: numero, data e data di stipula, inseriti dal Tutor. La
  durata della convenzione coincide con le date del tirocinio; la convenzione è per «n. 1 tirocini».
- La convenzione ha **uno o più progetti formativi**, numerati 1, 2, 3… al suo interno. Ognuno prende tutti i dati
  dalla convenzione e dal tirocinio tranne: data di inizio, data di fine, mansione e dettaglio della mansione (testo).
  L'orario è sempre quello del tirocinio (PO, 09/11).
- Le date di un progetto formativo stanno dentro quelle del tirocinio; i progetti della stessa convenzione non si
  sovrappongono, neanche di un giorno. Altrimenti il salvataggio è rifiutato con la spiegazione.
- Durata del progetto formativo in mesi e monte ore calcolati sulle sue date.
- Il motivo della riformulazione non si registra e non compare nei documenti (PO, 09/11).
- Ogni modifica nell'audit (EN-2).
- Per avviare il tirocinio servono la convenzione completa (numero, data e data di stipula) e almeno un progetto
  formativo (PO, 11/11).

#### US-1009
**Fine effettiva del tirocinio e ruolo del tutor aziendale** · Must · 2 punti · R4 · 🎉 Done (Sprint 13)

Come **Tutor** voglio indicare quando il tirocinio è finito davvero e il ruolo del tutor aziendale, per la relazione
finale e il progetto formativo (planning del 09/11).

Criteri di accettazione:
- Nel report di restituzione (US-1101) la **data di fine effettiva**, obbligatoria, precompilata con la fine prevista,
  non prima dell'inizio. Vale solo per la relazione finale: i progetti formativi restano com'erano (PO, 09/11).
- Per ogni tutor aziendale, la **funzione/ruolo** come testo libero facoltativo.

#### US-1010
**Modelli dei documenti caricati dall'ADMIN** · Must · 8 punti · R4 · 🎉 Done (Sprint 13)

Come **ADMIN** voglio caricare i modelli Word con le condizioni in cui valgono, per aggiungerli e cambiarli senza un
rilascio (planning del 09/11).

Criteri di accettazione:
- Pagina «Modelli dei documenti»: caricamento di un file Word con documento (convenzione, progetto formativo,
  relazione finale), progetto, tipo di tirocinio e, facoltativo, ente di presa in carico. Il file è salvato nel
  database (come il CV, US-205), quindi è nel backup e fuori dal repository.
- Al caricamento NEXUS controlla che il file sia un Word valido e che usi solo segnaposto noti: altrimenti lo rifiuta
  con l'elenco dei segnaposto sconosciuti.
- Scelta del modello al momento della generazione: tra i modelli attivi che soddisfano le condizioni (quello con l'ente
  vale più di quello senza); **uno** → si usa; **più di uno** → l'utente sceglie da un elenco; **nessuno** → il modello
  generico di ripiego, che resta nel codice (PO, 09/11).
- Disattivare o sostituire un modello non cambia i documenti già scaricati. Ogni operazione nell'audit.
- Segnaposto noti = quelli che NEXUS sa compilare: i nuovi arrivano con US-1011, quindi i modelli reali di GOL (EN-8)
  si caricano nello Sprint 14 (PO, review dello Sprint 12, 10/11).

Dipendenze: US-115

#### US-1011
**Documenti sui modelli reali (GOL)** · Must · 8 punti · R4 · 🎉 Done (Sprint 14)

Come **Tutor** voglio scaricare convenzione, progetto formativo e relazione finale compilati sui modelli reali della
cooperativa, per usarli senza ritoccarli (Q5, planning del 09/11).

Criteri di accettazione:
- Due pulsanti come oggi (convenzione, progetto formativo: uno per ogni progetto formativo) più **relazione finale**,
  attiva solo a tirocinio chiuso. Con le proroghe (US-1012) una convenzione per ogni convenzione, con lo stesso
  modello (PO, 15/11).
- Dati del soggetto promotore (denominazione, sede, codice fiscale, legale rappresentante con nascita, contatti,
  posizione INAIL, polizza RC con scadenza) nel `.env` del server, non nei modelli (PO, 09/11). **Cambiato il 16/11:**
  nel database, per progetto, con le variabili libere (US-1013).
- Per ogni progetto, modificabili dall'ADMIN: riferimento all'avviso (con un testo predefinito) e riga di intestazione
  con codice e CUP (es. «Firenze in Rete 2 – Codice 9014358 – CUP B81D24000440006»).
- Nuovi segnaposto: dati dell'ente e del case manager, contatti e titolo di studio e cittadinanza del beneficiario,
  cognome e nome separati, sesso (M/F, altrimenti caselle vuote), comune e provincia, numero e date della convenzione,
  numero e date del progetto formativo, mansione, contatti dell'azienda, ATECO, orario (giorni, fasce, ore), tutor
  aziendale con ruolo, sede di competenza, date effettive, mesi arrotondati al mese più vicino (da 15 giorni per
  eccesso, sospensioni comprese).
- Relazione finale: «Al» = fine effettiva; luogo = sede di competenza; data = data di chiusura; motivo di chiusura
  (US-1103).
- Restano da compilare a mano: CCNL, numero di dipendenti, ADA/ISTAT, obiettivi, attività, permesso di soggiorno.

Dipendenze: US-1007, US-1008, US-1009, US-1010, US-1012, US-1103, US-206, US-308

#### US-1012
**Proroga del tirocinio** · Must · 8 punti · R4 · 🎉 Done (Sprint 14)

Come **Tutor** voglio prorogare un tirocinio con una nuova convenzione, per continuarlo senza rifare la segnalazione
né la scheda (PO, 15/11).

Criteri di accettazione:
- Dalla scheda di un tirocinio avviato e non ancora chiuso il Tutor registra una **proroga**: numero, data e data di
  stipula di una nuova convenzione, data di inizio e data di fine. Le proroghe possono essere più di una.
- La proroga è una **convenzione in tutto e per tutto**: tutti gli altri dati sono comuni e i documenti usano gli
  stessi modelli (PO, 15/11).
- La data di inizio è **successiva** alla fine della convenzione precedente, non per forza il giorno dopo (PO, 15/11).
  La fine prevista del tirocinio diventa quella dell'ultima convenzione.
- Ogni convenzione ha i suoi progetti formativi, numerati al suo interno e dentro le sue date: un progetto non passa da
  una convenzione all'altra (PO, 15/11). Monte ore e mesi contano solo i giorni coperti da una convenzione (PO,
  15/11).
- Ogni proroga nell'audit (EN-2).
- Cambia così il criterio di US-1008 «una segnalazione ha una convenzione»: una convenzione iniziale più le proroghe.

Dipendenze: US-1008

#### US-1013
**Dati del promotore e variabili per progetto** · Must · 8 punti · R4 · 🎉 Done (Sprint 14)

Come **ADMIN** voglio indicare per ogni progetto i dati del soggetto promotore e altre variabili per i modelli, perché
possono cambiare da un progetto all'altro (PO, 16/11).

Criteri di accettazione:
- I **dati del soggetto promotore** (i 14 di US-1011: denominazione, sede, codice fiscale, legale rappresentante con
  ruolo, luogo e data di nascita, telefono, mail, PEC, posizione INAIL, polizza RC con compagnia, numero e scadenza)
  stanno nel database, **per progetto**, e l'ADMIN li modifica in «Cataloghi». Sostituiscono le variabili
  `NEXUS_PROMOTER_*` del `.env`, che non servono più (PO, 16/11).
- Per ogni progetto l'ADMIN aggiunge anche **variabili libere**: nome, valore e descrizione facoltativa. Il nome
  (maiuscole, cifre e trattino basso, es. `SEDE_OPERATIVA`) diventa il segnaposto `{SEDE_OPERATIVA}` dei modelli di quel
  progetto e non può essere quello di un segnaposto di NEXUS (PO, 16/11).
- Un modello che usa una variabile di un altro progetto è rifiutato; la pagina «Modelli dei documenti» elenca le
  variabili di ogni progetto.
- Una variabile usata da un modello attivo non si può togliere: il messaggio dice quale modello la usa. Un modello
  disattivato si riattiva solo se i suoi segnaposto sono ancora tutti noti.
- Un dato che manca resta, nei documenti, una riga da completare a mano.
- Ogni modifica nell'audit (EN-2); per nome, luogo e data di nascita del legale rappresentante solo che sono cambiati.

Dipendenze: US-1011

#### EN-8
**Preparazione dei modelli reali** · Must · 3 punti · R4 · 🎉 Done (Sprint 14)

Il team prepara i 6 modelli di GOL partendo dai file della cooperativa: 3 per l'Extracurriculare e 3 per l'Inclusione,
uno solo per tutti e quattro gli enti perché i testi sono identici (PO, 09/11).

Criteri di accettazione:
- Segnaposto in tutti i campi che NEXUS conosce, anche dove il file originale aveva solo righe vuote; dati del
  promotore e degli enti sostituiti dai segnaposto; bollo tolto; firma «Il Tirocinante» in tutti i progetti
  personalizzati; «Legale rappresentante» per l'ospitante; polizza RC con scadenza 22/07/2027 (PO, 09/11).
- I modelli restano **fuori dal repository** (`documenti_base/` è in `.gitignore`); li carica l'ADMIN (US-1010). Nei
  test si usano modelli finti con gli stessi segnaposto.

### E11 — Chiusura e restituzione

_Il percorso si chiude con un report e la traccia immodificabile nell'audit trail dell'azienda._

#### US-1101
**Report di restituzione** · Must · 5 punti · R3 · 🎉 Done (Sprint 8)

Come **Tutor** voglio compilare il report finale (gradimenti 1–5, assunzione sì/no, mansione ancora disponibile sì/no) per chiudere il percorso.

Criteri di accettazione:
- Campi: soddisfazione dell'azienda (1–5), soddisfazione del beneficiario (1–5), obiettivi raggiunti (testo), difficoltà riscontrate (testo), mansione ancora disponibile sì/no.
- Assunto sì → formula da menu (tempo determinato 3/6/12 mesi, tempo indeterminato, contratto a chiamata, prestazione occasionale); no → motivo da menu (l'azienda non ha risorse; giudica il tirocinante non idoneo; non aveva mai espresso l'intenzione di assumere). Le voci dei menu sono provvisorie: devono poter cambiare senza rilascio, quindi vengono dai cataloghi dell'ADMIN
  (US-109).
- Il ticket passa in FORM_RESTITUZIONE; il report non è più modificabile dopo l'invio.

#### US-1102
**Esito sulla mansione e audit trail** · Must · 2 punti · R3 · 🎉 Done (Sprint 8)

Come **Call Center** voglio che la chiusura aggiorni mansione e storico dell'azienda per avere dati affidabili per i prossimi abbinamenti.

Criteri di accettazione:
- Se la mansione è ancora disponibile torna LIBERA; l'esito entra nell'audit trail immodificabile dell'azienda.

Dipendenze: US-1101

#### US-1103
**Motivo di chiusura del tirocinio** · Must · 2 punti · R4 · 🎉 Done (Sprint 14)

Come **Tutor** voglio indicare perché un tirocinio è finito prima del previsto, per la relazione finale e le
statistiche (PO, 15/11).

Criteri di accettazione:
- Catalogo dell'ADMIN «Motivi di chiusura del tirocinio», con le voci iniziali «Chiusura regolare», «Interruzione
  anticipata per volontà dell'azienda» e «Interruzione anticipata per volontà del destinatario» (PO, 15/11). Le voci
  si aggiungono, rinominano e disattivano come gli altri cataloghi; «Chiusura regolare» non si disattiva, perché è
  quella automatica.
- Nel report di restituzione, se la fine effettiva (US-1009) precede la fine prevista, il Tutor sceglie il motivo tra
  le voci attive di interruzione, obbligatorio; altrimenti il motivo è «Chiusura regolare», automatico.
- Il motivo compare nel report inviato e nella cronologia, entra nell'audit e serve alla relazione finale (US-1011).
- Con un'interruzione anticipata il Tutor scrive anche una **descrizione** dell'interruzione, obbligatoria insieme al
  motivo. Compare nel report e nella relazione finale; come testo libero non entra nell'audit (PO, 16/11).

Dipendenze: US-1009, US-109

#### US-1104
**Valutazione dell'azienda alla fine del tirocinio** · Must · 5 punti · R4 · 🎉 Done (Sprint 18)

Come **Tutor** voglio valutare l'azienda alla fine del tirocinio, così che chi propone di nuovo quell'azienda conosca
la valutazione dei Tutor che hanno seguito i tirocini fatti lì (PO, 25/11).

Criteri di accettazione:
- Nel report di restituzione (US-1101) **tre voti da 1 a 5**, obbligatori, ognuno con cinque faccine da 😞 a 😄:
  1. soddisfazione nell'interazione con l'azienda;
  2. capacità dell'azienda di accogliere il beneficiario;
  3. capacità formativa dell'azienda e del tutor aziendale (PO, 26/11).

  Sono una cosa nuova: la «Soddisfazione dell'azienda» del report resta com'è (PO, 25/11).
- Mentre il Tutor sceglie, NEXUS mostra la **media** dei tre voti come faccina: quella del numero intero più vicino,
  per esempio 4,33 → 🙂 e 4,67 → 😄.
- La **nota**: una sola per le tre domande, al massimo 500 caratteri, senza dati personali (PO, 25/11), sempre
  facoltativa (PO, 26/11). C'è sempre, anche con 😄 (PO, 26/11, dal collaudo).
- Nella **scheda dell'azienda** la media delle medie, come faccina con il numero di tirocini valutati, e l'elenco **a
  pagine** delle valutazioni, dalla più recente: data di fine del tirocinio, faccina, nota e **nome del Tutor** che
  l'ha data, perché chi ricontatta l'azienda possa chiedergli che cosa non è andato (PO, 26/11). Senza il nome del
  beneficiario.
- Le valutazioni le vedono operatori, ADMIN e Tutor (PO, 25/11); il Tutor nella sua lista delle aziende (US-511).
- Faccine disegnate da NEXUS, con il testo per il lettore di schermo, per esempio «Media 4,3 su 5».
- Dopo l'invio del report la valutazione non si modifica. I voti entrano nell'audit; la nota, testo libero, no. I report
  già inviati restano senza valutazione.

Dipendenze: US-1101, US-513

### E12 — Notifiche

_Le persone giuste sono avvisate al momento giusto, in app e via email._

#### US-1201
**Notifiche in app** · Must · 5 punti · R2 · 🎉 Done (Sprint 5)

Come **Tutor / Call Center** voglio vedere le notifiche che mi riguardano (promemoria, rilanci, esiti) per non perdere scadenze e richieste.

Criteri di accettazione:
- Contatore di non lette nell'intestazione, annunciato agli screen reader; segna come letta.
- Ogni evento è notificato alla controparte del passaggio (Tutor ↔ operatore).
- Elenco dalla più recente con link alla segnalazione; segna come letta una o tutte; nessun dato personale oltre al
  numero della segnalazione. Sostituisce l'avviso provvisorio di US-302. Solo in app: l'email è US-1202 (review dello
  Sprint 4, §8.3).

#### US-1202
**Email transazionali** · Must · 5 punti · R3 · 🎉 Done (Sprint 8)

Come **Tutor / Call Center** voglio ricevere per email le notifiche importanti per essere avvisato anche fuori dall'app.

Criteri di accettazione:
- Ogni notifica in app arriva anche via email alla stessa controparte.
- Invio tramite SMTP IONOS da un indirizzo del dominio; nessun dato personale sensibile nel testo dell'email.
- Dati SMTP dal PO (review dello Sprint 7): la password solo nel `.env` del server, mai nel repository.

#### US-1203
**Avvisi di fine tirocinio e blocco delle nuove segnalazioni** · Must · 5 punti · R4 · 🎉 Done (Sprint 16)

Come **Tutor** voglio essere avvisato quando la convenzione di un tirocinio sta per scadere e quando un tirocinio finito
va chiuso, e come **cooperativa** vogliamo che chi ha tirocini finiti e non chiusi non apra nuove segnalazioni. Chiesta
dal PO il 22/11, prima del passaggio in produzione.

Criteri di accettazione:
- **Prima della fine**: 7 e 3 giorni prima della fine prevista, il Tutor riceve una notifica in app e un'email: «la
  convenzione è in chiusura: se serve prorogalo, altrimenti ricordati di chiuderlo» (solo al Tutor, PO 22/11).
- **Dopo la fine**: 3 e 7 giorni dopo, se il tirocinio non è chiuso, il Tutor riceve «chiudilo con il report di
  restituzione o prorogalo; finché non chiudi i tirocini finiti non puoi aprire nuove segnalazioni».
- **Giorni di calendario** (PO, 22/11); il controllo gira alle 8. La fine prevista tiene conto delle proroghe: dopo
  una proroga gli avvisi ripartono dalla nuova fine. Ogni avviso parte una volta sola; dopo un giorno saltato parte
  solo il più recente. Ogni avviso entra nella cronologia.
- **Blocco** (PO, 22/11): dal giorno dopo la fine prevista, finché il tirocinio non è chiuso o prorogato, il Tutor non
  apre segnalazioni, né dal modulo né dalla bacheca. Le pagine mostrano l'elenco dei tirocini da chiudere con il
  collegamento; il backend rifiuta comunque. Gli altri Tutor lavorano normalmente.
- Il controllo delle 8 non fa fallire il salvataggio di un Tutor che ha la scheda aperta.
- Fatto il 22/11: controllo alle 8; le fasi degli avvisi stanno sulla scheda (V50) e si scrivono senza toccarne la
  versione; il blocco vale anche per la candidatura dalla bacheca. Sulla demo dal 22/11 (`2432f49`).

Dipendenze: US-1003, US-1012, US-1101, US-1201, US-1202

#### US-1204
**Testi delle notifiche e delle email modificabili dall'ADMIN** · Must · 8 punti · R4 · 🎉 Done (Sprint 16)

Come **ADMIN** voglio cambiare i testi delle notifiche e delle email di NEXUS da una pagina, senza aspettare una modifica
del codice e un deploy. Chiesta dal PO il 22/11.

Criteri di accettazione:
- **Pagina «Testi dei messaggi»**, solo per l'ADMIN.
  - Per ogni tipo di notifica, separatamente: il testo nell'app, la parte distintiva dell'oggetto e il testo
    dell'email (PO, 22/11).
  - Per le due email del cambio di indirizzo: oggetto e testo.
  - Per ogni messaggio: a chi va e quando parte, i segnaposto ammessi e l'anteprima composta.
- **Oggetto delle notifiche** (PO, 22/11): resta «PORTALE NEXUS - Segnalazione n. N», più una parte distintiva per
  ogni tipo, con un predefinito, modificabile.
- **Restano fissi**: l'inizio dell'oggetto, il collegamento alla segnalazione, l'avvertenza e la firma «Portale Nexus».
- **Controlli**: testo vuoto, troppo lungo, con un segnaposto sconosciuto o con graffe spaiate rifiutati, con il motivo
  sul campo.
- **Ripristino del testo predefinito**. Finché nessuno li cambia valgono i predefiniti, quelli di oggi.
- **Audit** di modifiche e ripristini.
- **Fuori**: le email di Keycloak, che restano nel tema e si ridefiniscono dalla console di Keycloak (provato il
  23/11). Il README dice come.
- Fatto il 23/11: pagina «Testi dei messaggi»; i predefiniti restano nel codice e nel database ci sono solo i testi
  cambiati (V51); le notifiche nell'app prendono il testo dal backend. Le email di Keycloak si ridefiniscono dalla
  console di Keycloak, provato il 23/11. Sulla demo dal 23/11 (`e8223da`).

Dipendenze: US-1201, US-1202, US-110

### E13 — Trasversali e produzione

_Qualità, sicurezza, GDPR e passaggio dalla demo alla produzione._

#### EN-2
**Audit di ogni cambio di stato e scelta** · Must · 5 punti · R1 · 🎉 Done (Sprint 2)

Come **PO / ADMIN** voglio che ogni cambio di stato e ogni scelta (presa in carico, abbinamento, approvazioni, rifiuti e
motivi, configurazioni) sia registrato in modo immodificabile per poter ricostruire chi ha fatto cosa e quando.

Criteri di accettazione:
- Per ogni evento: autore, istante, entità, azione, valori prima/dopo e motivo; il registro accetta solo aggiunte.
- Le storie che cambiano stati o registrano scelte scrivono nell'audit (regola della Definition of Done).
- L'ADMIN consulta l'audit filtrando per entità, autore e periodo.

#### EN-4
**Contatti dei referenti aziendali nell'audit senza valori** · Must · 1 punti · R1 · 🎉 Done (Sprint 3)

Come **responsabile della privacy** voglio che nome, telefono ed email del referente di un'azienda non finiscano nell'audit
(che non si può cancellare) per rispettare la minimizzazione GDPR. Decisione del PO nella review dello Sprint 2 (04/10).

Criteri di accettazione:
- Creando o modificando un'azienda, l'audit registra per referente, telefono ed email solo che il campo è stato
  impostato o modificato, mai il valore; gli altri campi restano con prima/dopo.

#### EN-5
**Controllo della numerazione delle migrazioni nella CI** · Must · 1 punti · R1 · 🎉 Done (Sprint 3)

Come **PO** voglio che una PR con una migrazione numerata male venga segnalata dalla CI per non scoprirlo durante un
deploy (caso V11/V12 dello Sprint 2). Decisione del PO nella review dello Sprint 2 (24/10).

Criteri di accettazione:
- Il controllo fallisce se la PR aggiunge una migrazione `V<n>__…` con `n` non superiore alla più alta già su `main`, o
  con un numero duplicato, e il messaggio indica il numero da usare.
- Le PR senza migrazioni non sono toccate dal controllo.


#### EN-6
**Dipendenze aggiornate e senza vulnerabilità note** · Must · 8 punti · R4 · 🎉 Done (Sprint 11)

Come **PO** voglio che NEXUS usi sempre le versioni più aggiornate delle sue dipendenze per non portare in produzione
vulnerabilità note. Decisione del PO dell'08/11, dopo i primi 32 avvisi di Dependabot: aggiornarle tutte come prima cosa
dello Sprint 11 e non congelare più le versioni.

Criteri di accettazione:
- Nessun avviso di Dependabot aperto.
- Frontend, backend, immagini (Keycloak, PostgreSQL, Caddy) e action della CI all'ultima versione stabile; per Java e
  Node l'ultima LTS (review dello Sprint 10, §8.2).
- Dependabot configurato per aprire le PR di aggiornamento (npm, Maven, Docker, Actions), raggruppate; le unisce il PO.
- Le versioni principali in PR separate; CI verde e demo deployata e controllata dopo ognuna.
- La regola è in `CLAUDE.md` («Versioni sempre aggiornate»).

#### EN-7
**Password comuni rifiutate** · Must · 2 punti · R4 · 🎉 Done (Sprint 11)

Come **responsabile della sicurezza** voglio che Keycloak rifiuti le password comuni per chiudere la lacuna L1 della
revisione ASVS (2.1.7).

Criteri di accettazione:
- Una password tra le più usate (es. `Password1234`) è rifiutata con un messaggio in italiano, anche se lunga 12
  caratteri.
- L'elenco è nell'immagine di Keycloak; uno script la attiva sul server già installato.

#### EN-9
**Test del frontend stabili** · Must · 1 punti · R4 · 🎉 Done (Sprint 13)

Come **team** voglio che i test del frontend falliscano solo per un difetto vero, per non dover rilanciare la CI e
indagare sui falsi rossi. Decisione del PO nella review dello Sprint 12 (10/11).

Criteri di accettazione:
- `UserProjectsPage` (il focus sul messaggio dopo un errore) e `MunicipalitiesSection`, falliti una volta ciascuno
  senza un difetto, passano sempre: la causa è trovata e corretta, non nascosta da un timeout più lungo o da
  ripetizioni automatiche.
- L'intera suite del frontend passa 10 volte di seguito in locale; la CI è verde.
- Gli altri test con la stessa causa sono corretti allo stesso modo.
#### EN-10
**Aggiornamento a PostgreSQL 19** · Must · 5 punti · R4 · 🎉 Done (Sprint 17)

Come **team** voglio passare a PostgreSQL 19, l'ultima versione principale, senza perdere dati, per restare sulle
versioni aggiornate (regola dell'08/11). Decisa nella review dello Sprint 16 (§8.3, PO 23/11): le tre PR di Dependabot
#182–#184 non si uniscono, perché l'immagine nuova partirebbe con un database vuoto.

Criteri di accettazione:
- **PostgreSQL 19 ovunque**, in una sola PR: compose del server e di sviluppo, immagine del backup, test
  (Testcontainers), ripristino di prova. Il controllo delle immagini (EN-6) resta verde; le PR di Dependabot si
  chiudono.
- **Dati spostati con backup e ripristino**: prima un backup su IONOS e una copia dei due database sul server, poi
  PostgreSQL 19 su un volume nuovo, perché la 19 non parte sul volume della 18 (prova del 23/11), poi il ripristino.
  Uno script con i passi, lanciato dal PO con sudo, come quello del passaggio in produzione.
- **Si può tornare indietro**: i dati della 18 restano sul server finché il PO non decide di toglierli; il deploy del
  commit precedente riparte dalla 18.
- **Provato prima in locale** sul backup vero, con lo script di ripristino su PostgreSQL 19: stesse righe, stessi
  trigger, backend e Keycloak che ripartono.
- **Dopo**: il backup della notte e il controllo del mattino riescono con la 19.

Dipendenze: US-1302

#### EN-11
**Ambiente di collaudo sul PC del PO** · Must · 5 punti · R4 · 🎉 Done (Sprint 17)

Come **PO** voglio collaudare le storie nuove sul mio PC, con lo stack della produzione e dati finti, per provarle prima
del merge senza toccare i dati veri. Decisa dal PO il 24/11, dopo il passaggio in produzione. Tra quattro strade (PC,
prova sullo stesso server, secondo server, produzione) sceglie il PC; il collaudo si fa **prima del merge**, dal branch
della PR.

Criteri di accettazione:
- **Un comando** avvia il collaudo di una PR, di un branch o di un commit: lo stack della produzione, con immagini
  costruite in locale dai sorgenti di quel commit e i dati e gli utenti finti del seed. Il lavoro in corso nel
  repository non cambia.
- **Come la produzione**: stessa pagina di accesso, stessa policy delle password, stesse durate di sessione, stesse
  regole del proxy (`/realms/master` bloccato).
- **Email in una casella finta**, leggibile nel browser: nessuna email esce dal PC.
- **Porte solo sul PC**, mai la 8081 del tunnel verso la produzione.
- Ogni avvio **riparte dai dati finti**; si può fermare e riprendere; `cancella` non lascia container, volumi né
  immagini (A37).
- **La CI lo prova** a ogni PR: accesso dalla pagina di Keycloak, email del backend e di Keycloak nella casella finta.
- Definition of Done e collaudo descrivono il processo nuovo: collaudo sul PC prima del merge, poi deploy e controllo
  veloce in produzione.

Dipendenze: US-1306

#### US-1301
**Verifica della PWA online** · Must · 2 punti · R1 · 🎉 Done (Sprint 25)

Come **PO** voglio verificare installazione e service worker su smartphone per confermare il requisito PWA.

Criteri di accettazione:
- L'app si installa su Android e iOS; offline si apre la shell con l'avviso.
- Verificato il 22/12 sul sito online: manifest, icone e service worker sono a posto per l'installazione. Dal codice,
  aperta senza rete NEXUS va subito alla pagina di accesso di Keycloak e il browser mostra il suo errore.
- Deciso dal PO il 22/12 (da 1 a 2 punti): senza rete all'avvio NEXUS mostra la sua pagina «Sei offline», senza
  dati, con «Riprova», e riparte da sola quando la rete torna; con l'app aperta resta l'avviso della shell.
- Verificato il 22/12 con Playwright sul collaudo e sul sito online: il service worker si attiva ma non salva
  niente, perché il precache ha `manifest.webmanifest` due volte con revisioni diverse e Workbox si ferma.
  Corretto nella storia, con un controllo nuovo nella CI.
- Change `fix-offline-start`, nessuna migrazione. Collaudo T-74.1 sul PC il 23/12, fatto dal PO e prima dal team con
  Playwright. Unita con la PR #311 (`72577b1`). Done il 23/12 (PO); T-10.1 sul telefono dopo il deploy.

#### US-1302
**Backup del database** · Must · 5 punti · R4 · 🎉 Done (Sprint 16)

Come **ADMIN** voglio backup automatici giornalieri fuori dal server, con prova di ripristino per non perdere dati.
Rinviato dal PO l'11/11 (review dello Sprint 13, §8.2); destinazione decisa il 20/11 (review dello Sprint 15, §8.3).

Criteri di accettazione:
- **Ogni notte** parte da solo un backup dei due database: NEXUS e Keycloak (utenti e impostazioni dell'accesso). Il
  servizio non si ferma.
- **Cifrato sul server**, prima di uscire, con una chiave pubblica. La chiave che lo apre la tiene solo il PO, fuori
  dal server: IONOS non può leggere i backup.
- **Fuori dal server**: Object Storage di IONOS, con i dati in Germania (0,008 € per GiB ogni 30 giorni, PO, 20/11).
  Restano le ultime 30 copie; le più vecchie si cancellano da sole.
- **Le chiavi di IONOS e la chiave pubblica** stanno solo nel `.env` del server e le mette il PO: mai nel repository né
  nei log.
- **Avviso** (PO, 20/11): ogni mattina alle 9, se manca un backup riuscito nelle ultime 26 ore, il controllo fallisce
  e GitHub manda un'email al PO, come per il controllo della demo (US-1307). Lo stato si legge anche da «Stato del
  server», senza dati personali.
- **Protezione** (PO, 20/11 e 21/11): un backup caricato non si può cancellare con una richiesta normale per 30
  giorni, nemmeno con le chiavi del server: blocco degli oggetti di IONOS in modalità *Governance*, che il PO può
  scavalcare a mano dalla console, se serve.
- **Il ripristino di prova su un ambiente pulito riesce ed è documentato**: scaricare, decifrare, ripristinare, avviare
  NEXUS e ritrovare i dati. La procedura è nel README.
- Privacy: un dato cancellato o anonimizzato (US-1303) resta nei backup fino a 30 giorni. Va scritto nel registro dei
  trattamenti (PO e DPO).
- Fatto il 21/11: servizio `backup` nel compose, archivio cifrato con age sul server e caricato su IONOS (Berlino,
  `eu-central-3`), blocco *Governance* di 30 giorni e regola di conservazione accettata da IONOS; controllo delle 9:07.
  Ripristino di prova riuscito sul PC del PO con l'archivio vero, il 21/11 e di nuovo il 23/11.

Dipendenze: US-1307

#### US-1303
**Anonimizzazione a scadenza** · Must · 8 punti · R4 · 🎉 Done (Sprint 10)

Come **responsabile della privacy** voglio che i dati identificativi dei beneficiari siano anonimizzati alla scadenza della conservazione per rispettare il GDPR.

Criteri di accettazione (aggiornati con le decisioni del PO del 07/11; stima da 5 a 8 punti):
- La durata di conservazione è un parametro: per ora 2 anni dall'**ultima attività** sul beneficiario o sulle sue
  segnalazioni, così nessuno resta per sempre.
- Ogni notte un controllo segna «Da anonimizzare» chi è scaduto; una nuova attività toglie il segno.
- Il Tutor (nei suoi beneficiari) e l'ADMIN (in una pagina con tutti) li vedono evidenziati, li filtrano e decidono:
  - **anonimizzare**, con conferma: di nome e cognome restano le iniziali (Mauro Bernardi → M B); si cancellano CV,
    vincoli e, dalle schede dei tirocini, codice fiscale, data e luogo di nascita, residenza e note; restano anno di
    nascita, genere, cittadinanza, zona, titolo di studio, patente, lingue ed esiti;
  - **tenere i dati per sempre**, con un motivo obbligatorio.
- Ogni passaggio è registrato nell'audit, senza valori personali.

#### US-1304
**Tema di Keycloak** · Should · 3 punti · R4 · 🎉 Done (Sprint 7, fuori piano)

Come **utente** voglio una pagina di login con l'identità visiva di NEXUS per riconoscere l'app e fidarmi.

Criteri di accettazione:
- Login con la palette NEXUS, 0 violazioni WCAG, in italiano.
- Anticipata il 29/10 su richiesta del PO: aspetto del sito (intestazione, colori chiari e scuri, piè di pagina);
  localizzazione attiva ma con il **solo italiano**, senza selettore della lingua.

#### US-1305
**Revisione UX/UI** · Should · 8 punti · R4 · 📋 Backlog

Come **utente** voglio un'interfaccia studiata sui flussi reali di Tutor e Call Center per lavorare più velocemente.

Criteri di accettazione:
- Da raffinare con il PO in una sessione dedicata (probabile suddivisione in più storie).
- Decisione del PO dell'08/11: si farà in **uno sprint dedicato**, perché non sarà semplice.

#### US-1306
**Passaggio in produzione** · Must · 8 punti · R4 · 🎉 Done (Sprint 17)

Come **PO** voglio passare dalla demo alla produzione per usare NEXUS con dati reali.

Criteri di accettazione:
- **Stesso server, con i dati della demo** (PO, 20/11): si riporta tutto dalla demo, tranne segnalazioni, utenti e
  beneficiari. Restano la configurazione e i cataloghi (comuni, progetti, tipologie di mansione, sedi di competenza,
  tipi di tirocinio per progetto, enti, promotore e variabili, modelli dei documenti, calendario e gli altri elenchi)
  e le impostazioni di Keycloak (criteri delle password, blocco dopo i tentativi falliti, email, tema, registro degli
  accessi).
- **Pulizia della demo**, con uno script che gira una volta sola, in una transazione. Toglie:
  - le segnalazioni con quello che hanno attaccato: bacheca, schede del tirocinio, report di chiusura, storico degli
    stati, notifiche;
  - i beneficiari, con i curriculum;
  - gli utenti, in NEXUS e in Keycloak; resta l'account tecnico del backend;
  - le aziende della demo, con referenti, diario, storico e mansioni;
  - le voci dell'audit su tutto quello che si toglie (PO, 20/11). Restano quelle sulla configurazione che si tiene.

  Storico dell'azienda, diario, report di chiusura e audit rifiutano le cancellazioni (EN-2): lo script sospende queste
  regole solo dentro la sua transazione. È l'unica volta che si toccano, prima che ci siano dati veri. Si prova in
  locale su una copia del backup della demo, che ha solo dati dimostrativi.
- **Le aziende vengono dal database attuale** (PO, 20/11): importazione sul server dopo la pulizia (US-1309,
  [analisi §9.2](../analisi/database-attuale.md)). Si controlla il resoconto, poi il file Access si cancella dal
  server.
- **Mai più dati dimostrativi**: il backend parte senza il profilo `seed`, e Keycloak importa un realm senza utenti di
  prova. Se il suo database ripartisse vuoto, gli account dimostrativi con le password note non tornerebbero.
- **Solo l'ADMIN** (PO, 20/11): al primo avvio, se non c'è un ADMIN, NEXUS lo crea dall'email indicata nel `.env` e gli
  manda l'invito, come US-103. Gli altri account li crea il PO.
- **Si può tornare indietro**: prima del passaggio un backup della demo (US-1302); se il passaggio non riesce, si
  ripristina la demo. Dopo il passaggio il backup giornaliero gira sui dati veri dal primo giorno.
- **Procedura passo per passo** nel README. I comandi che chiedono i permessi di amministratore del server li esegue il
  PO; i segreti li mette solo lui nel `.env`.
- **Controllo di sicurezza** della produzione (ASVS livello 1, [docs/security/asvs-l1.md](../security/asvs-l1.md)),
  con l'esito scritto.
- **Nomi**: «demo» diventa «produzione» nei workflow, nel README e nel collaudo. Le prove delle storie future si fanno
  in locale (review dello Sprint 15, §8.4).
- Stima portata da 5 a 8 punti al planning del 20/11: il criterio unico di prima nascondeva la pulizia della demo, il
  realm senza utenti, la creazione dell'ADMIN, la procedura, l'importazione sul server e il cambio di nome.
- Stato al 23/11: preparazione unita (#177) e provata sul backup vero della demo (pulizia, importazione, backend senza
  `seed` con l'ADMIN, utenti di Keycloak). Restano il passaggio sul server, nel giorno scelto dal PO, e la seconda PR
  (profilo predefinito, realm e password demo, nomi «produzione», ASVS): Sprint 17.
- Fatto il 24/11: passaggio sul server (release `433f234`), aziende importate dal database attuale, invito all'ADMIN;
  seconda PR (#194) con la console di Keycloak solo dal tunnel, dopo il controllo ASVS. Il 25/11 il primo backup
  notturno della produzione è riuscito (T-27.3). Dal 24/11 le storie nuove si collaudano sul PC del PO (EN-11).

Dipendenze: US-102..105, US-1302, US-1307, US-1309

#### US-1307
**Monitoraggio e revisione di sicurezza** · Must · 5 punti · R4 · 🎉 Done (Sprint 10)

Come **ADMIN** voglio essere avvisato se l'app non risponde e avere una revisione di sicurezza prima della produzione per reagire ai problemi prima degli utenti.

Criteri di accettazione:
- Controllo di disponibilità esterno con avviso; checklist OWASP ASVS di livello 1 verificata.
- Il controllo gira dalla CI di GitHub ogni 10 minuti, solo dalle 8 alle 20, con un'email al PO se fallisce (review
  dello Sprint 9, §8.7).

#### US-1308
**Recupero password** · Should · 2 punti · R4 · 🎉 Done (Sprint 10)

Come **utente** voglio reimpostare la password dimenticata per non dipendere dall'amministratore.

Criteri di accettazione:
- Il link di recupero arriva per email ed è valido per un tempo limitato.
- Fatto il 07/11: collegamento valido 30 minuti; email di sicurezza a ogni cambio di password (username, data, ora
  italiana e IP); su richiesta del PO, oggetto «PORTALE NEXUS - …» e firma «Portale Nexus» in **tutte** le email.

Dipendenze: US-1202. Lo fa Keycloak con l'SMTP di IONOS (review dello Sprint 8, §8.7)

#### US-1309
**Importazione dal database attuale** · Must · 8 punti · R4 · 🎉 Done (Sprint 15)

Come **PO** voglio portare in NEXUS le aziende e le chiamate del database Access, per usare NEXUS al posto del
database attuale, che NEXUS sostituisce in tutto (PO, 19/11; [analisi](../analisi/database-attuale.md)).

Criteri di accettazione:
- Si importano **tutte le aziende** (13.799), con:
  - nome, oppure «Azienda senza nome n. …», e partita IVA «00000000000» (US-508);
  - indirizzo e comune abbinato all'elenco ufficiale, con una tabella di alias per frazioni, abbreviazioni e comuni
    fusi;
  - telefono, email ripulite, referenti con il ruolo, cellulare, fax, seconda email e sede operativa (US-510);
  - categoria e attività (US-509);
  - note nel diario con la data originale.
- Le **chiamate** (38.789) vanno in una **tabella di archivio** con tutti i loro dati, collegate all'azienda quando
  esiste: non compaiono nell'interfaccia, ma restano disponibili (PO, 19/11). I beneficiari sono già indicati con le
  iniziali; prima dell'importazione il PO controlla le 7 note con nome e cognome indicate nell'analisi.
- I dati non entrano mai nel repository: l'importazione legge il file sul server, e i log non riportano dati personali.
- Alla fine un **resoconto**: quante righe sono entrate e quali vanno riviste (duplicati, comuni non trovati, aziende
  senza nome).
- Si prova su una copia in locale; sulla demo restano i dati dimostrativi. L'importazione vera si fa con il passaggio
  in produzione (US-1306) (PO, 19/11).
- Fatto il 20/11: l'importazione è un'istanza del backend che legge il file e si chiude, senza endpoint. Provata sul
  file del PO: 13.799 aziende, 38.789 chiamate, comune della sede legale abbinato nel 92% dei casi
  ([analisi, §9.3](../analisi/database-attuale.md)). Il comando sul server si prova con US-1306.

Dipendenze: US-508, US-509, US-510, US-114

#### US-1310
**Sessione attiva finché NEXUS è aperto** · Must · 3 punti · R4 · 🎉 Done (Sprint 17)

Come **operatore del Call Center** voglio che NEXUS resti collegato finché la pagina è aperta, anche se per un po' non
la uso, per non dover rientrare con la password più volte al giorno (PO, 24/11). Oggi la sessione scade dopo 30 minuti
senza richieste al server, e con la scheda in secondo piano o lo schermo bloccato le richieste si fermano.

Criteri di accettazione:
- Finché la pagina di NEXUS è aperta, anche in secondo piano o con lo schermo bloccato, la sessione si rinnova da sola:
  si accede una volta al giorno. Il limite resta di **10 ore** (ASVS 3.3.2).
- Con il browser chiuso, o il PC in sospensione, per più di 30 minuti la sessione scade come oggi. Al ritorno, se la
  sessione è scaduta, NEXUS torna alla pagina di accesso senza lasciare dati sullo schermo.
- **Avviso prima delle 10 ore** (WCAG 2.2.1): pochi minuti prima NEXUS dice a che ora scade la sessione e offre
  «Accedi di nuovo adesso», che apre una sessione nuova. L'avviso si chiude e non copre il contenuto.
- La sicurezza dei PC lasciati soli si affida al blocco automatico dello schermo: lo verifica il PO con chi gestisce i
  PC della cooperativa.
- Decisione del PO del 24/11, tra tre strade presentate con le conseguenze (A40): 10 ore di inattività in Keycloak,
  oppure 30 minuti con il solo avviso.

Dipendenze: US-1307

#### US-1311
**Avvisi affidabili su sito e backup** · Must · 3 punti · R4 · 🎉 Done (Sprint 25)

Tolta dallo Sprint 19 e rimessa nel backlog dal PO il 27/11: la riprende quando lo dice lui. È già Ready: i servizi
sono scelti (UptimeRobot e Healthchecks.io) e restano i criteri qui sotto.

Come **PO** voglio un avviso in pochi minuti se il sito non risponde, e entro le 9 se manca il backup della notte, per
saperlo prima di chi usa NEXUS. I controlli pianificati di GitHub non bastano: dall'8/11 il controllo del sito parte 2
o 3 volte al giorno invece di 72, e quello del backup delle 9:07 parte tra le 16 e le 21 (review dello Sprint 17,
§8.2).

Criteri di accettazione:
- **UptimeRobot** controlla il sito ogni 5 minuti, giorno e notte: la PWA risponde, Keycloak risponde, il backend
  risponde. Il piano gratuito non controlla la risposta 401 dell'API, quindi NEXUS ha un indirizzo pubblico che dice
  solo «attivo», senza dati e senza accesso. Se un controllo fallisce, il PO riceve un'email.
- Dopo ogni backup riuscito il server manda un **segnale** a **Healthchecks.io**. Se il segnale non arriva entro le 9,
  ora italiana, il PO riceve un'email. Se il backup fallisce, l'avviso parte subito.
- Al servizio arrivano solo gli indirizzi pubblici del sito e il segnale, senza dati. L'account lo crea il PO;
  l'indirizzo del segnale va solo nel `.env` del server, mai nel repository.
- I controlli di GitHub (US-1307, US-1302) restano come seconda rete. T-26.3 si riscrive con il servizio scelto.
- Servizi scelti dal PO il 27/11 (review dello Sprint 18, §8.2): UptimeRobot per il sito e Healthchecks.io per il
  backup, con i piani gratuiti. Se la cooperativa è una non profit, il PO chiede a Healthchecks.io il piano per le non
  profit.
- Verificato il 21/12 (A61): dai termini del 26/05/2026 il piano gratuito di UptimeRobot si usa anche per lavoro; dalla
  fine del 2024 era solo per uso personale.
- L'indirizzo pubblico è `/api/v1/status`: «attivo», oppure «non attivo» con `503` se il backend o il database non
  rispondono. Il backup manda a Healthchecks.io i segnali di partenza, riuscita e fallimento; Healthchecks.io aspetta
  quello di riuscita entro le 9 (pianificazione `30 3 * * *`, fuso `Europe/Rome`, tolleranza di 5 ore e 30 minuti).
- Change `add-external-alerts`, nessuna migrazione. Collaudo T-73.1 sul PC del PO il 21/12; T-73.2 e T-73.3 dopo il
  deploy, con gli account creati dal PO: fatte il 24/12 e il 26/12. Unita con la PR #308 (`f0e0018`).

Dipendenze: US-1302, US-1307

#### US-1312
**Tema chiaro o scuro a scelta e intestazione fissa delle schede** · Must · 3 punti · R4 · 🎉 Done (Sprint 18)

Come **utente** voglio scegliere io il tema chiaro o scuro, e tornare all'elenco anche dall'inizio di una scheda lunga,
senza scorrerla tutta (PO, 26/11, dal collaudo di US-514). Oggi il tema segue solo l'impostazione del sistema
operativo, e il collegamento per tornare all'elenco sta solo in fondo alla scheda.

Criteri di accettazione:
- **Tema**: nella barra in alto, accanto all'utente, un pulsante 🌙/☀️: con il tema chiaro mostra la luna e passa al
  tema scuro, con quello scuro mostra il sole e passa al chiaro. La scelta resta nel browser, anche dopo la chiusura;
  finché non si sceglie vale il tema del sistema operativo. Il pulsante ha un nome per il lettore di schermo («Passa al
  tema scuro»), e la pagina non lampeggia nel tema sbagliato all'apertura.
- **Intestazione fissa delle schede** (PO, 26/11, dopo la prima prova): nelle schede che avevano il ritorno in fondo
  (aziende, segnalazioni, beneficiari, annunci della bacheca, tirocinio, report di restituzione, pagine degli utenti)
  ritorno all'elenco e titolo stanno in cima e restano fermi sotto la barra in alto mentre la scheda scorre. Il ritorno
  in fondo non c'è più: nelle pagine degli utenti stava accanto al pulsante del modulo e si vedeva male.
- Sugli schermi bassi l'intestazione scorre con la pagina; barra e intestazione non coprono l'elemento con il focus
  (WCAG 2.4.11). Soglia confermata dal PO dopo il collaudo: sotto circa 512 px di altezza (26/11).
- Fatto il 26/11 (deploy `1603fcc`). Sotto i 375 px di larghezza la barra in alto mostra solo il logo, senza la
  scritta: a 320 px i pulsanti si sovrapponevano.

#### US-1313
**Azzeramento della pre-produzione** · Must · 5 punti · R4 · 🎉 Done (Sprint 25)

Come **PO** voglio azzerare la pre-produzione quando lo decido, e ripartire con i dati veri del database attuale, per
far lavorare Tutor e Call Center su un NEXUS pulito (review dello Sprint 18, §8.3). Dal 25/11 portalenexus.it è una
pre-produzione: i dati inseriti per prova non devono arrivare agli utenti.

Criteri di accettazione:
- **Restano le aziende del database attuale e gli utenti** (PO, 13/12, dopo i conteggi in produzione: «Sono solo dati
  di prova, quelli presenti ora sul DB. Manteniamo SOLO gli utenti registrati, che stanno su keycloak, e sono già
  stati condivisi»). I conteggi del 13/12, in sola lettura: 13.799 aziende dal database attuale, con stelle e pollici
  come dopo la conversione (V52), nessuna zona, nave scuola o richiesta di contatto; a mano 1 azienda creata e 3
  modificate (la partita IVA), 1 mansione, 1 annuncio, 1 beneficiario, 1 segnalazione.
- Uno **script una tantum**, come quello del passaggio in produzione (US-1306), lanciato dal PO sul server:
  - prima fa un backup;
  - poi toglie tutto quello che è stato inserito per prova: segnalazioni, beneficiari, prese in carico, tirocini,
    annunci, mansioni, richieste di contatto, avvisi e tutto quello che ne dipende, e le aziende create a mano;
  - le aziende del database attuale tornano come dopo l'importazione: le modifiche fatte a mano si annullano, per
    esempio le 3 partite IVA tornano «da completare» (PO, 13/12);
  - infine stampa solo conteggi.
  Restano gli utenti, le aziende del database attuale con referenti, note e chiamate, la configurazione e i cataloghi.
  Non serve più il file Access sul server.
- **Le partite IVA trascritte dal Registro Imprese** (US-516) restano: non sono modifiche a mano. Le valutazioni a mano
  delle proposte si fanno dopo l'azzeramento, che le toglierebbe (proposta del team).
- **Tutti i contatori ripartono da 1**: il numero delle segnalazioni, quello degli annunci della bacheca e quelli
  aggiunti nel frattempo (per esempio le richieste di contatto di US-507). Lo script li trova da solo nel database e
  controlla che il prossimo numero sia 1. Il passaggio del 24/11 non li aveva azzerati (PO, 27/11).
- **Gli utenti restano**, in NEXUS e in Keycloak, con ruoli e progetti: gli account sono già stati dati (PO, 13/12).
  Prende il posto della decisione del 09/12, che toglieva tutti tranne l'ADMIN (review dello Sprint 23, §8.5).
- Tutto in una transazione: se un controllo non torna, non cambia niente. Lo script si prova nella CI, su un server
  finto, come quello del passaggio.
- La data la decide il PO; l'azzeramento si concorda con chi usa già la pre-produzione.
- Change `add-preprod-reset`, nessuna migrazione. Recapiti e referenti cambiati a mano restano e si contano (proposta
  del team, 14/12). Nella CI: `PreprodResetIT` sullo schema vero, lo script su un server finto e l'azzeramento sul
  collaudo. Collaudo T-68.1 … T-68.4 sul PC del PO il 15/12, con due passi coperti dalle prove automatiche (decisione
  del PO); unita con la PR #294 (`a0bb9cd`). Azzeramento in produzione il 28/12 (T-68.5): da lì i dati sono veri.

Dipendenze: US-1306, US-1309

#### US-1314
**Conservazione per 10 anni dall'ultimo incontro o dall'ultima segnalazione** · Must · 3 punti · R5 · 🎉 Done (Sprint 22)

Come **responsabile della privacy** voglio conservare i dati dei beneficiari per 10 anni, perché con il tutoraggio il
beneficiario è seguito nel tempo e la sua storia deve restare disponibile più a lungo (PO, 30/11).

Criteri di accettazione:
- La durata di conservazione passa da 2 a **10 anni**, per tutti i beneficiari (PO, 30/11).
- Si conta dall'**ultimo incontro registrato** nel diario (US-1404) **o dall'ultima attività di una segnalazione**,
  quale delle due è più recente. La sola modifica della scheda del beneficiario non fa più ripartire il conteggio.
- Restano come oggi il controllo notturno, la scelta tra anonimizzare e tenere per sempre, e cosa si cancella (US-1303).
- La regola è scritta nella documentazione della privacy, con il motivo dei 10 anni indicato dal PO.
- Motivo (PO, 01/12): **cautelativo**, «occorre poter risalire all'indietro ai dati per un po' di tempo»; per ora 10
  anni, poi si valuta se ridurli.
- Fatto il 01/12:
  - `RETENTION_PERIOD` predefinito `P10Y`, nessuna migrazione;
  - senza segnalazioni si conta dalla registrazione; gli incontri del diario entreranno nel conteggio con US-1404;
  - chi era segnato con i 2 anni e non è fermo da 10 perde il segno alla prima notte, con l'audit;
  - regola e motivo in `docs/security/conservazione-dati.md`; nel collaudo sul PC il controllo gira ogni 2 minuti.
- Collaudo T-50.1 … T-50.5 sul PC del PO il 02/12; unita con la PR #244 (`5736f70`).

Dipendenze: US-1303

#### US-1315
**Home con le funzioni principali di ogni ruolo** · Should · 5 punti · R5 · 🎉 Done (Sprint 22)

Come **utente** voglio trovare nella Home grandi pulsanti per le funzioni principali dei miei ruoli, per arrivare subito
a quello che devo fare (PO, 30/11).

Criteri di accettazione:
- La Home mostra **grandi pulsanti (CTA)** per le funzioni principali, raggruppati per ruolo quando la persona ne ha più
  d'uno (US-117).
- Elenco per ruolo, confermato dal PO il 01/12 (Q18): «vediamo come torna, al massimo ristrutturiamo». Quattro pulsanti
  grandi e qualche collegamento più piccolo sotto:
  - **Tutor**: Nuova segnalazione · I miei beneficiari (con «Nuovo beneficiario») · I miei tutoraggi (solo nei
    progetti con il tutoraggio) · Bacheca. Più piccoli: Aziende, Le mie richieste di contatto, Coordinamento (solo
    per i coordinatori);
  - **Operatore**: Coda delle segnalazioni (con quante sono da prendere in carico) · Segnalazioni in carico a me ·
    Richieste di contatto (con quante sono da prendere in carico) · Aziende (con «Nuova azienda»). Più piccolo:
    Bacheca;
  - **Admin**: Utenti (con «Nuovo utente») · Progetti e cataloghi · Beneficiari da anonimizzare (con quanti sono) ·
    Modelli dei documenti. Più piccoli: Testi dei messaggi, Calendario, Accessi falliti.
- Sotto i pulsanti restano gli elenchi di oggi (le mie segnalazioni, la coda), più compatti.
- Accessibile come il resto: pulsanti con nome chiaro, ordine di lettura logico, smartphone e tema scuro.
- Fatto il 02/12:
  - la pagina e la prima voce del menu si chiamano «Home»; sotto le funzioni, l'elenco delle segnalazioni di prima con
    il titolo «Segnalazioni»;
  - con più ruoli ogni funzione compare una volta sola, grande se lo è in uno dei ruoli;
  - «I miei tutoraggi» arriverà con le storie del tutoraggio (US-1403 e seguenti), quando la pagina esisterà;
  - nuovo `GET /beneficiaries/to-anonymize-count` per il numero dell'ADMIN, nessuna migrazione.

Dipendenze: US-117. Collegata a US-1305 (revisione UX/UI).

#### US-1316
**reCAPTCHA sull'accesso e su «Password dimenticata»** · Should · 8 punti · R4 · 🎉 Done (Sprint 26)

Come **PO** voglio che la pagina di accesso e quella della password dimenticata riconoscano i programmi automatici, per
fermare chi prova le password in serie o blocca apposta gli account degli utenti (PO, 26/12).

Oggi, verificato il 26/12 (A61):
- dopo 5 password sbagliate l'account si blocca per un tempo che cresce fino a 15 minuti;
- le password hanno almeno 12 caratteri, diverse da username ed email e non tra quelle comuni (EN-7);
- nessuna registrazione libera: gli account si creano su invito;
- il registro degli accessi mostra all'ADMIN i tentativi falliti (US-113).

Il blocco però non distingue un programma da una persona: chi sbaglia apposta 5 volte blocca l'utente vero. Keycloak ha
reCAPTCHA solo per la registrazione, che in NEXUS è spenta (documentazione verificata il 26/12): per l'accesso serve
un'estensione nostra nell'immagine `nexus-keycloak`.

Criteri di accettazione:
- **reCAPTCHA invisibile (v3)** di Google (PO, 26/12): nessuna casella e nessuna immagine. Google dà un punteggio e,
  sotto la soglia, la richiesta è rifiutata con un messaggio che dice di riprovare e, se succede ancora, di scrivere
  all'ADMIN. Scelta consapevole del PO: chi ha un punteggio basso non ha un modo per passare da solo.
- **Soglia iniziale 0,4**, modificabile (PO, 26/12): il rifiuto è attivo da subito, senza un periodo in cui si
  registrano solo i punteggi; la soglia si rivede con l'uso. Google indica 0,5 come punto di partenza.
- **Sulla pagina di accesso e su «Password dimenticata»** (PO, 26/12). Le altre pagine di Keycloak (invito, cambio
  password, aggiornamento del profilo) si aprono da un link nell'email o dopo l'accesso, e restano senza captcha.
- **Se il server non riesce a verificare con Google si entra lo stesso** (PO, 26/12): quando Google non risponde o sono
  finite le 10.000 verifiche gratuite del mese, resta il blocco dopo 5 password sbagliate e il fatto finisce nel log di
  Keycloak. Un modulo arrivato senza il segno di Google, invece, è rifiutato: altrimenti un programma salterebbe il
  captcha non mandandolo (proposta del team, confermata dal PO il 26/12).
- **Un rifiuto del captcha non conta per il blocco** dopo 5 tentativi, così un programma non può bloccare l'utente
  vero; compare nella pagina dei tentativi falliti dell'ADMIN (US-113) con un motivo riconoscibile (proposta del team,
  confermata dal PO il 26/12).
- **Privacy** (PO, 26/12): Google riceve l'indirizzo IP e i dati del browser di chi apre le due pagine. Il captcha
  si accende in produzione con il deploy; il parere del DPO della cooperativa e l'informativa aggiornata arrivano
  dopo, per scelta del PO. Sulle pagine c'è il simbolo di reCAPTCHA in basso a destra, come lo mostra Google (PO,
  27/12, al posto del testo «Questo sito è protetto da reCAPTCHA.» della prima versione).
  Decisioni del PO del 29/12:
  - reCAPTCHA è uno strumento tecnico di sicurezza: niente consenso e niente banner;
  - il progetto Google Cloud, e con lui l'accordo con Google, resta del PO;
  - l'informativa è US-1317.
  Dal 02/04/2026 Google tratta i dati di reCAPTCHA come responsabile del trattamento, con il «Cloud Data Processing
  Addendum» (FAQ di Google, letta il 29/12).
- **Accessibilità**: nessuna azione in più per l'utente; le due pagine restano conformi alla WCAG 2.2 AA (axe,
  tastiera, 390 px, tema scuro), e il simbolo di Google non copre i campi né il piè di pagina.
- **Chiavi**: create dal PO il 27/12 in Google Cloud, sul piano gratuito: 10.000 verifiche al mese per
  organizzazione, senza metodo di pagamento (verificato il 26/12). Sono tre:
  - una per la produzione, per `auth.portalenexus.it`;
  - due di prova per `localhost`, con un punteggio fisso di 0,9 e di 0,1, per provare sul PC l'accesso riuscito e
    il rifiuto. Google non permette di cambiare il punteggio di una chiave di prova dopo la creazione.
  Le chiavi stanno solo nel `.env` del server e nel password manager, mai nel repository. Senza chiavi il captcha è
  spento: la CI e gli ambienti senza chiavi funzionano come oggi.
- **In produzione**: Keycloak importa il realm solo al primo avvio, quindi le impostazioni sul server le mette uno
  script una tantum lanciato dal PO, come `keycloak-realm-roles.sh`. Tra le impostazioni c'è la Content-Security-Policy
  delle pagine di Keycloak, da aprire a Google come chiede la documentazione di Keycloak per reCAPTCHA.
- L'estensione è provata nella CI con un Google finto (punteggio alto, basso, nessuna risposta, segno mancante) e si
  riprova a ogni aggiornamento di Keycloak (EN-6).
- Change `add-login-recaptcha`, nessuna migrazione. Collaudo T-75.1 e T-75.2 sul PC il 27/12, fatto dal PO con le
  chiavi di prova; i passi 7 e 8 di T-75.2 il PO non li ha fatti e li considera riusciti. Unita con la PR #320
  (`0405bbe`). Done il 27/12. In produzione dal 27/12 con `b677792`: script della CSP e chiavi nel `.env` messe dal PO,
  T-75.3 riuscita per il PO.

Dipendenze: US-113 (registro degli accessi), US-1308 (tema ed email di Keycloak). Prima del collaudo: le chiavi di
Google, create dal PO.

#### US-1317
**Informativa privacy e cookie** · Must · 3 punti · R4 · 📋 Backlog

Come **utente** voglio leggere come NEXUS tratta i miei dati e quali cookie usa, anche prima di accedere, perché il
GDPR (art. 13) chiede l'informativa anche quando i cookie sono solo tecnici (linee guida del Garante sui cookie del
10/06/2021) (PO, 29/12).

Oggi, verificato il 29/12 (A61):
- `portalenexus.it` non imposta cookie e non carica nulla da altri siti: la CSP ammette solo il sito e la pagina di
  accesso;
- nel browser (`localStorage`) restano il tema chiaro o scuro scelto e, solo in sviluppo, l'utente di prova;
- la pagina di accesso di Keycloak imposta `AUTH_SESSION_ID`, `KC_AUTH_SESSION_HASH` e `KC_RESTART`, poi i cookie
  della sessione;
- reCAPTCHA (US-1316), sull'accesso e su «Password dimenticata», carica lo script di Google e imposta il cookie
  `_GRECAPTCHA`, che Google dichiara necessario;
- nessuna pagina dice come sono trattati i dati.

Criteri di accettazione:
- **Una pagina «Informativa privacy»**, con una sezione sui cookie e sugli altri dati salvati nel browser; niente cookie
  policy separata.
- **Raggiungibile anche senza accesso**: un link nel piè di pagina delle pagine di Keycloak e del portale. Il portale
  apre subito la pagina di accesso (`login-required`), quindi la pagina sta fuori dall'app; come, si sceglie nella
  change.
- **Niente banner né consenso** (PO, 29/12): i cookie sono tecnici e reCAPTCHA è uno strumento tecnico di sicurezza.
- **Contenuto**, per gli operatori che usano il portale (PO, 29/12):
  - gli accessi e il registro degli accessi (US-113);
  - l'audit (EN-2);
  - reCAPTCHA, con Google responsabile del trattamento e la finalità «sicurezza, prevenzione di frodi e abusi»;
  - la conservazione: 10 anni dall'ultima attività (US-1314), i backup per 30 giorni (US-1302);
  - i fornitori dei servizi usati: server, email, backup, reCAPTCHA (proposta del team).
- **Il testo**: la parte sui fatti tecnici la prepara il team, il testo finale lo approva il DPO della cooperativa
  (proposta del team, confermata dal PO il 29/12).
- Fuori da questa storia: l'informativa ai beneficiari e ai referenti delle aziende, che non usano il portale.
- **Accessibilità**: WCAG 2.2 AA, un solo `h1`, axe, tastiera, 390 px e tema scuro.

Dipendenze: US-1316. Prima della *Definition of Ready*: la risposta a Q25.

#### US-1318
**reCAPTCHA da `www.recaptcha.net`** · Should · 2 punti · R4 · 👀 In review

Come **utente** voglio che le pagine di Keycloak carichino reCAPTCHA da `www.recaptcha.net`, perché il browser non
mandi a Google i cookie di `google.com` di chi è collegato a un account Google (PO, 29/12).

Oggi, verificato il 29/12 (A61): lo script arriva da `https://www.google.com/recaptcha/api.js` e la CSP delle pagine di
Keycloak apre `frame-src` a `https://www.google.com`. La FAQ di Google indica `www.recaptcha.net` come alternativa,
perché su `www.google.com` il browser può avere altri cookie.

Criteri di accettazione:
- Lo script e il riquadro di reCAPTCHA arrivano da `www.recaptcha.net`, sull'accesso e su «Password dimenticata».
- Per l'utente non cambia nulla: stesso simbolo, stessa soglia, stesse chiavi. La verifica dal server non porta i
  cookie dell'utente.
- **Il passaggio non ferma l'accesso**: un riquadro bloccato dalla CSP vuol dire un modulo senza il segno di Google,
  quindi rifiutato. In produzione prima lo script della CSP, che ammette entrambi gli indirizzi, poi il deploy. Lo
  script lo lancia il PO con `sudo bash` (A67).
- **Collaudo**: sul PC con le chiavi di prova; in produzione un accesso e il controllo del log come in T-75.4, senza
  «controllo saltato» (A68).
- Nessuna migrazione.
- Change `recaptcha-net`, cominciata il 29/12 su richiesta del PO, senza uno sprint aperto. Collaudo T-76.1 sul PC
  prima del merge, T-76.2 in produzione.

Dipendenze: US-1316.

### E14 — Presa in carico e tutoraggio

_Il Tutor segue il beneficiario nel tempo, con un diario degli incontri, nei progetti che lo prevedono. Il beneficiario
diventa il centro di NEXUS (raccolta dello Sprint 20, PO 30/11)._

Parole scelte con il PO (30/11): **tutoraggio** per il processo («Avvia il tutoraggio», «Chiudi il tutoraggio»),
**diario degli incontri** per il registro, **incontro** e **tipologia di incontro**. «Presa in carico» resta l'azione
del Call Center sulla segnalazione.

Dal 09/12 (PO): la **presa in carico** del beneficiario da parte del Tutor è la base di tutto, del diario e delle
segnalazioni (Q22). Il tutoraggio diventa la presa in carico, in tutti i progetti; il diario resta nei progetti con il
tutoraggio. «Presa in carico» resta solo del Tutor: il Call Center «acquisisce» la segnalazione e la richiesta di
contatto (PO, 10/12; US-406).

#### US-1401
**Tutoraggio e segnalazioni come funzionalità del progetto** · Must · 3 punti · R5 · 🎉 Done (Sprint 22)

Come **ADMIN** voglio accendere per ogni progetto il tutoraggio e le segnalazioni, perché non tutti i progetti seguono il
beneficiario con un diario degli incontri (PO, 30/11).

Criteri di accettazione:
- Nella pagina del progetto due interruttori: «**Tutoraggio con diario**» e «**Segnalazioni**».
- I progetti di oggi restano con le segnalazioni accese e il tutoraggio spento: per loro non cambia nulla (PO, 30/11).
- Spegnere una funzionalità impedisce di avviarne di nuove; quelle aperte proseguono fino alla fine.
- Nei progetti senza segnalazioni non si può inviare una segnalazione; in quelli senza tutoraggio non si può avviare un
  tutoraggio. Il server lo controlla.
- Ogni cambio è nell'audit.
- Fatto il 01/12:
  - migrazione V61, `project.referrals_enabled` (vero) e `project.tutoring_enabled` (falso);
  - i due interruttori sono nella sezione «Funzionalità dei progetti» dei «Cataloghi», perché non c'è una pagina del
    singolo progetto;
  - il server rifiuta segnalazione, candidatura dalla bacheca e correzione del progetto verso un progetto con le
    segnalazioni spente; nella correzione si può tenere il progetto di oggi;
  - il controllo sull'avvio del tutoraggio arriva con US-1403.
- Collaudo T-48.1 … T-48.5 sul PC del PO il 01/12; unita con la PR #240 (`91b5cea`).

Dipendenze: US-102

#### US-1402
**Tipologie di incontro per progetto** · Must · 3 punti · R5 · 🎉 Done (Sprint 22)

Come **ADMIN** voglio un catalogo delle tipologie di incontro e scegliere quali valgono in ogni progetto, perché ogni
progetto ha le sue (PO, 30/11).

Criteri di accettazione:
- Catalogo unico delle tipologie, gestito come gli altri cataloghi (US-106): nome, attiva o no.
- Per ogni progetto con il tutoraggio, le tipologie ammesse, come i tipi di tirocinio per progetto (US-115). Esempi del
  PO: **ALISEO** con Orientamento e Verifica; **GOL** con A3, B3 e B4. Le inserisce l'ADMIN in produzione.
- La tipologia **«Pregresso»** c'è sempre, in tutti i progetti con il tutoraggio: serve a riassumere in una voce, con
  una nota, gli incontri fatti prima di NEXUS (PO, 30/11).
- Una tipologia già usata non si cancella: si disattiva, e gli incontri registrati la conservano.
- Per ora nessuna durata nella tipologia né nell'incontro (PO, 30/11).
- Fatto il 01/12:
  - migrazione V62, tabelle `meeting_type` (con «Pregresso», codice `PREGRESSO`) e `project_meeting_type`;
  - due sezioni nei «Cataloghi», dopo «Funzionalità dei progetti»: il catalogo e le tipologie per progetto, che
    mostra solo i progetti con il tutoraggio acceso;
  - «Pregresso» non si disattiva e non è tra le caselle del progetto: c'è sempre;
  - gli esempi del PO sono solo nei dati finti (GOL con A3, B3 e B4; Orientamento e Verifica da assegnare).
- Collaudo T-49.1 … T-49.5 sul PC del PO il 01/12; unita con la PR #242 (`e663118`).

Dipendenze: US-1401

#### US-1403
**Avvio del tutoraggio** · Must · 5 punti · R5 · 🎉 Done (Sprint 23)

Come **Tutor** voglio avviare il tutoraggio di un beneficiario in un mio progetto, per seguirlo e registrarne gli
incontri (PO, 30/11).

Criteri di accettazione:
- Si avvia dalla scheda del beneficiario, in un progetto del Tutor con il tutoraggio acceso (US-1401).
- Un beneficiario seguito prima da altri si trova **solo con il codice fiscale esatto**, senza sfogliare l'elenco di
  tutti (PO, 30/11). Senza codice fiscale il tutoraggio non si avvia (US-207).
- **Un solo tutoraggio aperto alla volta** per beneficiario (PO, 30/11). Se è già in tutoraggio, l'avvio è **bloccato**
  con un avviso:
  - nello stesso progetto: «In tutoraggio con Mario Rossi»;
  - in un altro progetto: solo il nome del progetto.
- Anche con la **segnalazione aperta di un altro Tutor** il tutoraggio non si avvia (Q15, PO 30/11). L'avviso dice il
  Tutor se la segnalazione è nello stesso progetto, solo il progetto se è un altro. Con la **propria** segnalazione
  aperta il Tutor avvia il tutoraggio e la segnalazione prosegue: sullo stesso Tutor convivono (PO, 02/12).
- Ogni avvio di tutoraggio è nuovo: un tutoraggio chiuso non si riapre (PO, 30/11).
- Da aperto, il beneficiario compare tra quelli del Tutor e il Tutor ne può modificare la scheda; senza tutoraggio
  aperto la modifica resta al proprietario di oggi (Q14, PO 30/11).
- Avvio nell'audit e nella cronologia del beneficiario.
- Fatto il 02/12:
  - migrazione V64, tabella `tutoring` con `uq_tutoring_open_beneficiary` (un solo tutoraggio aperto, anche con due
    avvii insieme) e `ck_tutoring_dates`; la chiusura con l'esito arriva con US-1405;
  - la ricerca è il riquadro «Trova con il codice fiscale» in «I miei beneficiari»; il codice viaggia nel corpo della
    richiesta, mai nell'indirizzo; mostra nome, cognome e anno di nascita per riconoscere la persona;
  - la scheda ha una sezione «Tutoraggio»: quello in corso, oppure il pulsante o il motivo per cui non si avvia. Il
    nome del Tutor e la data li vede chi è dello stesso progetto (e Call Center e ADMIN); gli altri solo il progetto;
  - nell'audit del beneficiario l'evento `TUTORING_STARTED` con progetto e tutoraggio;
  - l'avvio conta come attività per i 10 anni della conservazione, come una segnalazione nuova, e toglie il segno «Da
    anonimizzare»;
  - nei dati finti «Demo Dieci» e «Demo Undici» di `tutor2`, mai segnalati, per le prove.
- Collaudo T-53.1 … T-53.7 sul PC del PO il 02/12, con due correzioni chieste durante le prove (la propria segnalazione
  aperta non blocca; avvisi solo con i fatti); unita con la PR #252 (`e06b8f6`).
- Modifica del PO (03/12): la **data di avvio** la sceglie chi avvia, proposta a oggi; non futura e non prima della
  chiusura del tutoraggio precedente (migrazione V67). Per la conservazione conta il giorno in cui l'avvio è registrato.

Dipendenze: US-207, US-1401

#### US-1404
**Diario degli incontri** · Must · 5 punti · R5 · 🎉 Done (Sprint 23)

Come **Tutor** voglio registrare gli incontri con il beneficiario nel diario del tutoraggio, per tenere traccia del
percorso fatto insieme (PO, 30/11).

Criteri di accettazione:
- Ogni incontro ha **data**, **tipologia** (tra quelle del progetto, US-1402) e **note**. Solo incontri già fatti: la data
  non può essere futura (PO, 30/11).
- Il diario si scrive finché il tutoraggio è aperto, dal suo Tutor. Un incontro si **corregge** finché il tutoraggio è
  aperto, con la correzione nell'audit; **non si cancella** (Q17, PO 30/11).
- Le **note** le vedono **solo il Tutor e il Coordinatore** del progetto (PO, 30/11). Possono contenere dati delicati:
  mai nei log né nell'audit (solo «cambiate»).
- Gli altri Tutor dello stesso progetto vedono **date, tipologie e il nome del Tutor**, senza note: tra colleghi deve
  essere possibile sentirsi (Q20, PO 30/11).
- Il Call Center non vede gli incontri (PO, 30/11).
- In «I miei tutoraggi» (US-1408) la data dell'ultimo incontro e il numero di incontri: US-1408 viene prima del diario
  (planning dello Sprint 23).
- Fatto il 02/12:
  - migrazione V65, tabella `tutoring_meeting` con `ck_tutoring_meeting_notes` (note scritte, al più 4000 caratteri);
  - data, tipologia e note obbligatorie; la data non futura in ora italiana, anche prima dell'avvio (per «Pregresso» e
    gli incontri già fatti); le tipologie sono quelle attive del progetto più «Pregresso», in fondo; una tipologia
    disattivata dopo resta all'incontro che la usa;
  - il diario è nella sezione «Tutoraggio» della scheda, dal più recente; il Coordinatore legge le note ma non scrive;
    l'ADMIN, come il Call Center, non vede il diario;
  - nell'audit del beneficiario `MEETING_ADDED` e `MEETING_CORRECTED`, delle note solo che sono cambiate;
  - un incontro registrato o corretto conta per i 10 anni della conservazione e toglie il segno «Da anonimizzare»;
    l'anonimizzazione cancella le note degli incontri, data e tipologia restano;
  - in «I miei tutoraggi» le colonne «Ultimo incontro» e «Incontri».
- Collaudo T-55.1 … T-55.8 sul PC del PO il 02/12; unita con la PR #257 (`a5725e6`).

Dipendenze: US-1402, US-1403

#### US-1405
**Chiusura del tutoraggio** · Must · 2 punti · R5 · 🎉 Done (Sprint 23)

Come **Tutor** voglio chiudere il tutoraggio con un esito, perché il beneficiario possa essere seguito in seguito da un
altro Tutor o in un altro progetto (PO, 30/11).

Criteri di accettazione:
- Chiude il **Tutor**; può chiudere anche il **Coordinatore** del progetto, per esempio se il Tutor non c'è più (PO,
  30/11).
- Esito obbligatorio, uguale per tutti i progetti: **Concluso**, **Abbandono**, **Inserito al lavoro** (PO, 30/11).
- Dopo la chiusura il diario è in sola lettura e il beneficiario si può avviare a un nuovo tutoraggio.
- Si chiude anche con una segnalazione collegata aperta: la segnalazione prosegue e resta collegata (Q16, PO 30/11).
- Chiusura nell'audit e nella cronologia del beneficiario.
- Fatto il 02/12:
  - migrazione V66, colonna `outcome` di `tutoring`: chiuso se e solo se ha l'esito (`ck_tutoring_closed_outcome`);
  - «Chiudi il tutoraggio» nella sezione «Tutoraggio» della scheda, per il Tutor e il Coordinatore, con l'esito da
    scegliere nella finestra; un tutoraggio chiuso non si richiude;
  - dopo la chiusura la scheda torna al proprietario (Q14) e il beneficiario esce da «I miei tutoraggi»; il diario
    chiuso si rivede con lo storico (US-1406);
  - nell'audit del beneficiario `TUTORING_CLOSED` con l'esito.
- Collaudo T-56.1 … T-56.5 sul PC del PO il 03/12; unita con la PR #259 (`d549103`).
- Modifica del PO (03/12): la **data di chiusura** la sceglie chi chiude, proposta a oggi; non futura, non prima
  dell'avvio né dell'ultimo incontro (migrazione V67).

Dipendenze: US-1403

#### US-1406
**Storico dei tutoraggi nella scheda del beneficiario** · Must · 3 punti · R5 · 🎉 Done (Sprint 23)

Come **Tutor** voglio vedere nella scheda del beneficiario i tutoraggi precedenti, per sapere cosa è già stato fatto con
lui, anche in altri progetti (PO, 30/11).

Criteri di accettazione:
- Elenco dei tutoraggi: progetto, Tutor, date di avvio e chiusura, esito.
- Dei tutoraggi di altri, il nuovo Tutor vede **date e tipologie** degli incontri e il **nome del Tutor**, senza note
  (PO, 30/11; Q20).
- Tutor e Coordinatore del tutoraggio vedono anche le note (US-1404).
- Il Call Center non vede gli incontri (PO, 30/11).
- Fatto il 03/12:
  - «Tutoraggi precedenti» nella sezione «Tutoraggio» della scheda, dal più recente, a chi vede la scheda; «Mostra gli
    incontri» apre il diario in sola lettura;
  - il «nuovo Tutor» è ogni Tutor che vede la scheda: date e tipologie degli incontri dei tutoraggi chiusi, anche di
    altri progetti; il diario di un tutoraggio aperto in un altro progetto resta nascosto (US-1404);
  - Call Center e ADMIN vedono l'elenco senza gli incontri; la ricerca per codice fiscale non ha lo storico;
  - nessuna migrazione.
- Collaudo T-57.1 … T-57.5 sul PC del PO il 03/12; unita con la PR #261 (`faee131`).

Dipendenze: US-1404, US-1405

#### US-1407
**Segnalazione collegata al tutoraggio** · Must · 3 punti · R5 · 🎉 Done (Sprint 23)

Come **Tutor** voglio che, nei progetti con tutoraggio e segnalazioni, la segnalazione nasca dal tutoraggio aperto, per
avere tutto il percorso del beneficiario in un posto (PO, 30/11).

Criteri di accettazione:
- Tutoraggio e segnalazioni restano **due circuiti distinti**, ma **collegabili** quando il progetto ha entrambe le
  funzionalità (PO, 30/11).
- In quei progetti la nuova segnalazione si invia dal tutoraggio aperto del beneficiario, nello stesso progetto, e resta
  collegata: dalla segnalazione si apre il tutoraggio e viceversa.
- Nei progetti con le sole segnalazioni non cambia nulla.
- I dati restano separati: il Call Center vede la segnalazione, non il diario.
- Il tutoraggio si chiude anche con la segnalazione collegata aperta, che prosegue (Q16, PO 30/11).
- Al contrario, un beneficiario in tutoraggio con un Tutor non riceve una segnalazione da un altro Tutor: l'invio è
  bloccato con lo stesso avviso dell'avvio (Q21, PO 01/12).
- Se il Tutor avvia il tutoraggio con una sua segnalazione già aperta nello stesso progetto, la segnalazione si collega
  da sola al tutoraggio (PO, 02/12).
- Fatto il 03/12:
  - nella sezione «Tutoraggio» il Tutor del tutoraggio aperto preme «Inserisci una segnalazione»: il modulo arriva con
    beneficiario e progetto già scelti, anche per un beneficiario registrato da un collega (Q14); la segnalazione del
    Tutor del tutoraggio nello stesso progetto nasce collegata;
  - senza tutoraggio aperto la segnalazione si invia come prima: si collega se poi lo stesso Tutor avvia il tutoraggio
    nello stesso progetto; quella di un altro progetto resta separata;
  - nella scheda «Segnalazione collegata» con numero e stato, anche nei tutoraggi precedenti; nel dettaglio della
    segnalazione «Tutoraggio collegato» con Tutor e date, che apre la scheda; il Call Center li vede, il diario no;
  - nel modulo, e nella candidatura dalla bacheca, il beneficiario in tutoraggio con un altro Tutor resta nell'elenco
    con il motivo, senza potersi scegliere;
  - correggendo il progetto della segnalazione il collegamento segue il progetto;
  - migrazione V68 (`ticket.tutoring_id`, stesso beneficiario e stesso progetto anche nel database).
- Collaudo del 04/12 (PO): i pulsanti che creano la segnalazione dicono «Inserisci», non «Invia»: «Inserisci una
  segnalazione» nel tutoraggio, «Inserisci segnalazione» nel modulo, «Inserisci un'altra segnalazione» dopo l'invio;
  le conferme e la cronologia restano «inviata».

Dipendenze: US-1401, US-1403

#### US-1408
**I miei tutoraggi** · Must · 3 punti · R5 · 🎉 Done (Sprint 23)

Come **Tutor** voglio l'elenco dei miei tutoraggi aperti, con la data dell'ultimo incontro, per sapere chi sto seguendo e
chi non vedo da tempo.

Criteri di accettazione:
- Elenco dei tutoraggi aperti del Tutor: beneficiario, progetto, avvio, ultimo incontro, numero di incontri.
- Il **Coordinatore** vede anche quelli dei Tutor del suo progetto.
- Ricerca per nome e cognome, filtro per progetto; a pagine come le aziende (US-513).
- Collegato alla Home (US-1315).
- Fatto il 02/12:
  - la pagina `/tutoraggi`, in ordine di cognome; dal nome si apre la scheda del beneficiario; il Coordinatore ha in più
    la colonna «Tutor»;
  - la ricerca trova le parole del nome e del cognome in qualsiasi ordine, senza badare a maiuscole e accenti; il
    filtro per progetto compare con più di un progetto;
  - nella Home il pulsante grande «I miei tutoraggi», prima di «Bacheca», per il Tutor con un progetto con il
    tutoraggio o con un tutoraggio aperto; nel menu no, perché con sei voci il menu del Tutor non sta più in riga;
  - ultimo incontro e numero di incontri arrivano con il diario (US-1404);
  - nuovo `GET /tutorings` e `tutoring` in `/me`, nessuna migrazione.
- Collaudo T-54.1 … T-54.6 sul PC del PO il 02/12; unita con la PR #255 (`a11d611`).

Dipendenze: US-1403

#### US-1409
**Spostamento della presa in carico tra Tutor** · Should · 5 punti · R5 · 🎉 Done (Sprint 25)

Come **Coordinatore** o **ADMIN** voglio spostare la presa in carico di un beneficiario (fino al 09/12: il tutoraggio)
a un altro Tutor dello stesso progetto, quando chi lo segue non può più farlo (PO, 30/11; Q22).

Criteri di accettazione:
- D'accordo sull'idea, ma non è semplice: con un diario già scritto il tutoraggio va **chiuso e riaperto sul nuovo
  Tutor** (PO, 30/11; Q19).
- Dettagli decisi dal PO il 09/12 (review dello Sprint 23, §8.6):
  - il tutoraggio si chiude con un esito nuovo, **«Spostato a un altro Tutor»**, alla data scelta da chi lo sposta
    (A59); quello nuovo parte dalla stessa data;
  - il nuovo Tutor legge anche le **note** del diario del tutoraggio spostato, perché continua lo stesso lavoro: non è
    un Tutor qualsiasi, che vede solo date e tipologie (Q20);
  - la **segnalazione collegata** aperta passa al nuovo Tutor e si collega al nuovo tutoraggio, come nello
    spostamento delle segnalazioni (US-111).
- Come lo spostamento delle segnalazioni (US-111): audit, cronologia e notifica al nuovo Tutor.
- Decisioni del PO del 18/12, sulle proposte del team:
  - **sempre chiusa e riaperta**, anche nei progetti senza diario: lo storico dice chi lo ha seguito e quando;
  - **dalla scheda del beneficiario**, una persona alla volta, con il pulsante «Sposta a un altro Tutor» per il
    Coordinatore del progetto, anche verso sé stesso, e per l'ADMIN; dalle pagine dello spostamento delle segnalazioni
    (US-111, US-112) la presa in carico collegata si sposta con la data di oggi;
  - la **disattivazione di un Tutor** con beneficiari in carico resta com'è.
- L'avviso al nuovo Tutor dice il progetto e la data, mai il nome, e porta alla scheda; dalle pagine delle segnalazioni
  resta l'avviso della segnalazione, uno per azione. Gli spostamenti non contano negli «Esiti» del report (US-1412).
- Change `add-tutoring-transfer`, migrazione V74. Collaudo T-72.1 … T-72.8 sul PC del PO il 21/12; T-72.6 l'ha segnata
  come fatta il PO, senza traccia nel DB del collaudo. Unita con la PR #302 (`bd4f51e`).

Dipendenze: US-111, US-1405, US-1414

#### US-1410
**Il ruolo Supervisore** · Must · 3 punti · R5 · 🎉 Done (Sprint 25)

Come **ADMIN** voglio dare a un utente il ruolo **Supervisore** su uno o più progetti, perché scarichi i report
quantitativi dei suoi progetti (PO, 09/12). Sostituisce in toto il Controllore, proposto lo stesso giorno, che non serve
più.

Criteri di accettazione:
- **Un ruolo nuovo, «Supervisore»**, assegnato a uno o più progetti con le stesse regole degli altri ruoli (US-104,
  US-117) (PO, 09/12). Si combina con gli altri ruoli.
- **Non vede le persone né il diario** (PO, 09/12): nessuna scheda, nessun nome, nessuna riga di diario, nessuna
  segnalazione. Solo i report (US-1411, US-1412).
- Nella Home e nel menu solo «Report».
- **Keycloak**: il ruolo nuovo nei realm di produzione, di sviluppo e del collaudo; la CI verifica il realm. In
  produzione lo aggiunge uno script una tantum lanciato dal PO, come `keycloak-user-profile.sh`.
- Change `add-supervisor-role`, migrazione V73. I progetti del Supervisore sono a parte da quelli del Tutor: essere
  Supervisore di un progetto non fa vedere le sue segnalazioni. Collaudo T-69.1 … T-69.3 sul PC del PO il 15/12; unita
  con la PR #296 (`8ceb15c`). Lo script in produzione (`keycloak-realm-roles.sh`) si lancia una volta, prima o dopo il
  deploy (T-69.4): lanciato dal PO il 24/12, dopo il deploy di `7d08a34`.

Dipendenze: US-104, US-117

#### US-1411
**Report dei numeri del progetto** · Must · 5 punti · R5 · 🎉 Done (Sprint 25)

Come **Supervisore** o **Coordinatore** voglio scaricare in Excel i numeri di un mio progetto a una data, per
controllarne l'andamento (PO, 09/12).

Criteri di accettazione:
- **Pagina «Report»** per il Supervisore, sui suoi progetti, e per il Coordinatore, sui progetti che coordina (PO,
  09/12). Si scelgono il progetto, la data X e, facoltativo, «dal» (Q24).
- **Un file Excel** (`.xlsx`) con un foglio per report (proposta del team):
  - **beneficiari attivi** alla data X: presi in carico da un Tutor sul progetto, cioè con la presa in carico aperta
    quel giorno (PO, 09/12);
  - **tirocini attivi** alla data X sul progetto: avviati e non ancora conclusi quel giorno;
  - **segnalazioni inserite** dal … alla data X (senza «dal», dall'inizio), anche per stato (proposta del team).
- **Come si conta** (PO, 17/12):
  - il giorno della chiusura della presa in carico e l'ultimo giorno del tirocinio contano; ogni persona una volta;
  - per la fine del tirocinio vale quella effettiva del report di restituzione, non quella prevista: un tirocinio
    oltre la fine prevista senza report resta attivo;
  - i tirocini sospesi quel giorno contano tra gli attivi, con la riga «di cui sospesi»;
  - lo stato delle segnalazioni è quello che avevano alla data X, non quello di oggi.
- Solo numeri: mai nomi né dati che riconoscano una persona.
- Change `add-project-report`, nessuna migrazione. Collaudo T-70.1 … T-70.4 sul PC del PO il 17/12; unita con la PR
  #298 (`1b8745d`).

Dipendenze: US-1410, US-1413

#### US-1412
**Statistiche sui beneficiari** · Must · 5 punti · R5 · 🎉 Done (Sprint 25)

Come **Supervisore** o **Coordinatore** voglio le statistiche dei beneficiari di un mio progetto, nello stesso Excel dei
report (PO, 09/12).

Criteri di accettazione:
- Sui beneficiari presi in carico sul progetto dal … alla data X (proposta del team), un foglio per tema, con numeri e
  percentuali:
  - **chieste dal PO**: sesso, nazionalità, zona di residenza, mansione più richiesta nelle segnalazioni, fasce d'età
    (proposta: fino a 24 anni, 25–34, 35–44, 45–54, 55 e oltre);
  - **caratteristiche**: titolo di studio, patente e mezzo proprio, iscritti alla L. 68/99, ente che li ha in carico
    (PO, 09/12);
  - **esiti**: prese in carico chiuse per esito; tirocini conclusi e assunzioni, dal report di restituzione (PO, 09/12);
  - **tempi**: giorni medi dalla segnalazione alla proposta dell'azienda e all'avvio del tirocinio (PO, 09/12).
- I dati facoltativi non inseriti (US-208) compaiono come «Non indicato».
- **Come si conta** (PO, 17/12):
  - contano le persone in carico almeno un giorno tra «Dal» e la data X, anche se prese in carico prima; ognuna una
    volta, con i dati che ha oggi nella scheda;
  - l'età è quella compiuta alla data X con la data di nascita; se c'è solo l'anno, la differenza tra gli anni;
  - le mansioni sono quelle delle segnalazioni inserite nel periodo, solo del catalogo: una mansione scritta a mano
    conta quando il Call Center la conferma;
  - esiti e tempi sono dei fatti avvenuti nel periodo, anche se cominciati prima; i giorni sono di calendario e la
    proposta è la prima;
  - i numeri si riportano sempre, anche con pochissime persone: «Sempre tutto».
- Nel modulo «Dal» viene prima di «Al» (PO, 17/12, nel collaudo).
- Change `add-project-statistics`, nessuna migrazione. Collaudo T-71.1 … T-71.3 sul PC del PO il 17/12; di T-71.4 solo
  l'approvazione della mansione: la chiusura della presa in carico è coperta dalle prove automatiche (decisione del
  PO). Unita con la PR #300 (`59a1b9a`).

Dipendenze: US-1411

#### US-1413
**La presa in carico in tutti i progetti** · Must · 5 punti · R5 · 🎉 Done (Sprint 24)

Come **Tutor** voglio prendere in carico un beneficiario in un mio progetto, con o senza tutoraggio, perché la presa in
carico è la base del diario e delle segnalazioni (PO, 09/12: «deve avere priorità su tutto»).

Criteri di accettazione:
- **Un'unica presa in carico** (PO, 09/12; Q22): il tutoraggio di oggi diventa la presa in carico del beneficiario, in
  tutti i progetti attivi del Tutor e non solo in quelli con il tutoraggio acceso. Restano le regole del tutoraggio:
  una sola presa in carico aperta per beneficiario; Tutor, progetto e data di avvio; chiusura con data ed esito
  (US-1403, US-1405, A59).
- **L'ente che lo ha in carico è obbligatorio per la presa in carico** (PO, 10/12). Se nella scheda manca, il Tutor
  lo sceglie insieme alla presa in carico; finché la presa in carico è aperta l'ente si può cambiare, non togliere.
- Il **diario degli incontri** resta solo nei progetti con il tutoraggio acceso (US-1401, US-1404). Accendendo il
  tutoraggio, il diario arriva anche alle prese in carico già aperte: «le funzionalità aggiunte valgono anche per il
  pregresso» (PO, 10/12, collaudo T-61.4).
- **Le parole**: «presa in carico» è solo del Tutor sul beneficiario (PO, 10/12); il Call Center «acquisisce»
  (US-406). «Prendi in carico», «Chiudi la presa in carico», «Prese in carico precedenti»; la pagina si chiama «I miei
  beneficiari in carico», con «N beneficiari in carico» (PO, 10/12, collaudo). La sezione «Presa in carico» della scheda
  di oggi, con l'ente e il case manager (US-206), diventa «Ente e case manager».
- **«Torna alla Home»** sopra il titolo delle pagine che si aprono dalla Home e dal menu (PO, 10/12, collaudo).
- **La scheda** la modifica il Tutor della presa in carico aperta (Q14); senza presa in carico aperta, ancora il
  proprietario, che sparisce con US-1414. Chi vede la scheda non cambia (US-204, Q11, US-1406).
- I tutoraggi di oggi diventano prese in carico, con il loro diario; per la conservazione dei 10 anni conta anche la
  presa in carico (US-1314).
- Fatto il 10/12:
  - «Prendi in carico» in ogni progetto attivo del Tutor; la presa in carico ha il diario se all'avvio il progetto ha il
    tutoraggio acceso, o quando l'ADMIN lo accende dopo, e lo tiene fino alla chiusura (migrazione V69,
    `tutoring.with_diary`);
  - senza diario non si registrano incontri, nella scheda non c'è il diario e in «I miei beneficiari in carico» la riga
    dice «Senza diario»;
  - l'ente, se manca, si sceglie nella finestra «Prendi in carico» ed entra nella scheda; con la presa in carico aperta
    non si toglie;
  - le parole nuove nella scheda, nella pagina «I miei beneficiari in carico» (`/beneficiari-in-carico`, `/tutoraggi`
    porta lì), nella Home, nei messaggi e nelle spec; nel codice, nelle API e nel database resta `tutoring`;
  - «Torna alla Home» nelle pagine che si aprono dalla Home e dal menu.
- Collaudo T-61.1 … T-61.6 sul PC del PO il 10/12, dopo gli appunti del primo collaudo; unita con la PR #276
  (`2ececd9`).

Dipendenze: US-1403 … US-1408, US-406

#### US-1414
**Le segnalazioni partono dalla presa in carico** · Must · 5 punti · R5 · 🎉 Done (Sprint 24)

Come **Tutor** voglio inserire la segnalazione di un beneficiario che ho in carico, perché ogni segnalazione nasca da
una presa in carico (PO, 09/12).

Criteri di accettazione:
- **Solo il Tutor della presa in carico aperta** inserisce la segnalazione del beneficiario, nel progetto della presa
  in carico, se il progetto ha le segnalazioni accese (PO, 09/12). Senza presa in carico aperta la segnalazione non
  si inserisce.
- **Ogni segnalazione è collegata alla sua presa in carico**, in tutti i progetti (US-1407). Il progetto della
  segnalazione è quello della presa in carico e non si cambia (proposta del team).
- «Inserisci segnalazione» propone solo i beneficiari che il Tutor ha in carico.
- **Q15 e Q21 si semplificano**: con una sola presa in carico aperta, un altro Tutor non può né prendere in carico il
  beneficiario né segnalarlo. L'avviso dice chi lo ha in carico e in quale progetto, solo i fatti.
- **Il proprietario della scheda** (chi l'ha registrata, US-201) non serve più: al suo posto c'è il Tutor della presa
  in carico. Senza presa in carico aperta nessun Tutor modifica la scheda, finché qualcuno non prende in carico il
  beneficiario (proposta del team). Lo spostamento delle segnalazioni tra Tutor (US-111) sposta insieme la presa in
  carico; con il diario lo fa US-1409.
- **I dati di oggi**: ogni segnalazione aperta senza presa in carico ne riceve una, con Tutor e progetto della
  segnalazione e la sua data. È pre-produzione: i dati di prova si azzerano con US-1313.
- Decisioni del PO del 10/12: il progetto della segnalazione **non si cambia**; i beneficiari registrati dal Tutor ma
  non in carico **restano in «I miei beneficiari», in sola lettura** (chi registra dà la visibilità, non diritti); lo
  spostamento tra Tutor sposta anche la presa in carico; l'**anonimizzazione** (US-1303) resta a chi ha registrato il
  beneficiario e all'ADMIN; il codice fiscale mancante si chiede in «Prendi in carico» con US-208.
- Fatto il 10/12:
  - la segnalazione, normale o dalla bacheca, nasce solo dalla presa in carico del Tutor, nel suo progetto, collegata;
    per chi non è in carico «Prima prendilo in carico, poi inserisci la segnalazione»;
  - nel modulo e nella candidatura il progetto si legge («Il progetto della presa in carico: …») e i beneficiari che non
    si segnalano dicono perché («da prendere in carico», «in carico a te nel progetto …»); un annuncio riservato vale
    solo per chi è in carico nel suo progetto;
  - la correzione della segnalazione corregge solo la mansione: il progetto non si cambia;
  - scheda, CV, ente e case manager li modifica solo il Tutor della presa in carico; «I miei beneficiari» ha la colonna
    «Presa in carico»; dopo il censimento «Apri la scheda» al posto di «Inserisci segnalazione»;
  - lo spostamento tra Tutor (US-111) sposta la presa in carico collegata alla segnalazione;
  - migrazione V70 (solo dati) per le segnalazioni aperte di oggi; lo stesso per i dati finti del seed.
- Collaudo T-62.1 … T-62.5 sul PC del PO l'11/12; unita con la PR #278 (`85edfce`).

Dipendenze: US-1413, US-1407, US-111
