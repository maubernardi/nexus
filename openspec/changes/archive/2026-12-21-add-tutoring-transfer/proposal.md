## Why

Quando il Tutor che segue un beneficiario non può più farlo, la presa in carico deve passare a un collega dello stesso
progetto. Oggi si sposta solo insieme a una segnalazione aperta (US-111, US-1414), e cambia solo il Tutor: il nuovo
Tutor diventa l'autore del diario di prima e potrebbe correggere gli incontri scritti dal collega. Senza segnalazione
aperta non si sposta affatto (US-1409; PO 30/11, 09/12 e 17/12).

## What Changes

- **«Sposta a un altro Tutor» nella scheda del beneficiario**, per il Coordinatore del progetto e per l'ADMIN (PO,
  17/12): si sceglie un Tutor attivo del progetto e la data dello spostamento (oggi se non si cambia).
- **Sempre chiusa e riaperta** (PO, 17/12): la presa in carico si chiude con l'esito nuovo **«Spostato a un altro
  Tutor»** alla data scelta e ne parte una nuova sul nuovo Tutor dalla stessa data, con o senza diario (PO, 09/12).
  L'esito non si sceglie nella chiusura: lo mette solo lo spostamento.
- **La segnalazione aperta collegata passa con lei** al nuovo Tutor e si collega alla nuova presa in carico, come nello
  spostamento delle segnalazioni (PO, 09/12).
- **Il nuovo Tutor legge anche le note** del diario delle prese in carico da cui la sua è stata spostata, perché
  continua lo stesso lavoro (PO, 09/12; Q20).
- **Avviso al nuovo Tutor**, nell'app e per email, con il collegamento alla scheda; testo modificabile dall'ADMIN.
- **Lo spostamento delle segnalazioni** (pagine «Segnalazioni» e «Coordinamento») sposta la presa in carico allo stesso
  modo, chiudendola e riaprendola con la data di oggi.
- **Report**: «Spostato a un altro Tutor» non è un esito del percorso; nel foglio «Esiti» gli spostamenti non contano.
- Disattivare un Tutor con beneficiari in carico resta possibile come oggi (PO, 17/12): il Coordinatore li vede nei
  beneficiari in carico dei progetti che coordina e li sposta dalla scheda.

## Capabilities

### New Capabilities

Nessuna.

### Modified Capabilities

- `tutoring`: spostamento della presa in carico; il nuovo Tutor legge le note; l'esito «Spostato a un altro Tutor».
- `ticket-transfer`: la presa in carico collegata si chiude e si riapre sul nuovo Tutor.
- `notifications`: l'avviso dello spostamento della presa in carico.
- `project-reports`: gli spostamenti non contano negli «Esiti».

## Non-goals

- Spostare più prese in carico insieme da una pagina sola (PO, 17/12: scartato, circa 3 punti in più).
- Bloccare la disattivazione di un Tutor che ha beneficiari in carico (PO, 17/12).
- Spostare una presa in carico in un altro progetto: il progetto non cambia.
- Annullare uno spostamento: si sposta di nuovo.

## Impact

- **Migrazione V74**: l'esito `TRANSFERRED`, il collegamento alla presa in carico da cui è spostata
  (`transferred_from_id`, unico) e la presa in carico a cui è legato un avviso (`notification.tutoring_id`). Solo
  additiva; nessun dato da convertire.
- Backend: un servizio comune per spostare la presa in carico, usato dalla scheda e dallo spostamento delle
  segnalazioni; due API nuove (i Tutor che possono riceverla, lo spostamento); regole del diario; avviso e testi;
  conteggio degli esiti.
- Frontend: pulsante e finestra nella sezione della presa in carico, l'esito nuovo nello storico, l'avviso con il
  collegamento alla scheda, il testo nuovo in «Testi dei messaggi».
- **Accessibilità (WCAG 2.2 AA):** finestra con titolo, campi con etichetta, errori annunciati e collegati al campo,
  focus al messaggio di esito; test axe sulla finestra.
- **PWA:** nulla di nuovo: le API non passano dalla cache.
