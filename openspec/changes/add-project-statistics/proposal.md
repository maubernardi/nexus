## Why

Il report del progetto (US-1411) dice quante persone, tirocini e segnalazioni ci sono, ma non chi sono le persone
seguite né come va a finire. Il Supervisore e il Coordinatore hanno bisogno delle statistiche sui beneficiari nello
stesso file, per controllare il progetto e renderne conto (US-1412, PO 09/12).

## What Changes

- **Undici fogli in più nello stesso Excel**, uno per tema, dopo i tre di US-1411. Pagina, pulsante e nome del file non
  cambiano. Regole di conteggio confermate dal PO il 17/12.
- **Le persone**, con numero e percentuale: sesso, fasce d'età, nazionalità, zona di residenza, titolo di studio,
  patente e veicolo proprio, L. 68/99, ente di presa in carico. Contano le persone in carico almeno un giorno tra «Dal»
  e la data, una volta ciascuna; i dati mancanti sono «Non indicato».
- **Mansioni richieste**: le segnalazioni inserite nel periodo per mansione del catalogo, dalla più richiesta. Una
  mansione scritta a mano conta quando il Call Center la conferma, perché da lì è nel catalogo.
- **Esiti**: prese in carico chiuse nel periodo, per esito; tirocini conclusi nel periodo, con e senza assunzione.
- **Tempi**: giorni medi dalla segnalazione alla prima proposta dell'azienda e all'inizio del tirocinio, con il numero
  di segnalazioni su cui è fatta la media.
- **«Dal»** vale ora anche per le statistiche: la pagina lo dice, e descrive i fogli nuovi.
- I numeri si riportano sempre, anche con pochissime persone (PO, 17/12). La frase della pagina «mai nomi o dati che
  riconoscano una persona» diventa «mai i nomi delle persone»: in un progetto con due persone un numero può bastare a
  capire di chi si parla.

## Capabilities

### New Capabilities

Nessuna.

### Modified Capabilities

- `project-reports`: il file ha anche i fogli delle statistiche; «Dal» vale anche per quelli.

## Non-goals

- Incroci tra temi (per esempio l'età per zona), grafici, confronti tra periodi.
- Soglie sotto cui nascondere i numeri (PO, 17/12: «sempre tutto»).
- Lo storico dei dati della persona: valgono quelli che ha oggi nella scheda.

## Impact

- Backend: query in più nei repository delle prese in carico, delle segnalazioni e dei report di restituzione;
  `ReportSheet` e `ProjectReportWorkbook` con più colonne. Stessa API, nessuna migrazione.
- Frontend: solo i testi della pagina «Report» e l'elenco dei fogli.
- **Accessibilità (WCAG 2.2 AA):** nella pagina un elenco di definizioni con i titoli, come oggi. Nel file ogni foglio
  ha titolo e intestazioni di colonna, senza celle unite; le voci si leggono da sole, senza guardare il gruppo.
- **PWA:** nulla di nuovo: il file non passa dalla cache.
- Collaudo automatico: `tools/ci/collaudo-e2e.py` controlla i quattordici fogli nel container vero.
