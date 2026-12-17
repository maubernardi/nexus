## Why

Il Supervisore (US-1410) ha il ruolo, i progetti e la pagina «Report», ma non ancora i numeri. Chi segue un progetto, e
chi lo coordina, deve poterne controllare l'andamento a una data con un file da tenere o da inoltrare, senza vedere le
persone (US-1411, PO 09/12).

## What Changes

- **La pagina «Report» scarica un file Excel** (`.xlsx`): si scelgono il progetto, «Alla data» (oggi, se non si cambia) e,
  facoltativo, «Dal». La pagina dice che cosa contiene il file e come si conta.
- **Tre fogli, solo numeri** (Q24; regole di conteggio confermate dal PO il 17/12):
  - **Beneficiari attivi**: le persone con una presa in carico aperta sul progetto alla data scelta, compreso il giorno
    della chiusura; ogni persona una volta;
  - **Tirocini attivi**: i tirocini già avviati e non conclusi alla data scelta, compreso l'ultimo giorno, con la fine
    effettiva del report di restituzione e non quella prevista; i sospesi quel giorno contano, con la riga «di cui
    sospesi»;
  - **Segnalazioni inserite** dal giorno «Dal» (o dall'inizio) alla data scelta, in tutto e per stato, con lo stato che
    avevano alla data scelta.
- **Anche il Coordinatore** ha la pagina, per i progetti che coordina: la voce «Report» nel menu e nella Home. Un Tutor
  che non coordina non la vede.
- **Dati dimostrativi**: le schede e lo storico degli stati dei tre tirocini finti, così i report hanno numeri veri da
  controllare nel collaudo.

## Capabilities

### New Capabilities

- `project-reports`: i report quantitativi di un progetto, chi li scarica, che cosa contengono e come si conta.

### Modified Capabilities

- `user-management`: la pagina «Report» del Supervisore non è più un elenco ma la scelta del progetto da scaricare.
- `home-shortcuts`: «Report» nella Home del Coordinatore.
- `dev-seed-data`: i tirocini dimostrativi hanno date, sospensione e storico degli stati.

## Non-goals

- Le statistiche sui beneficiari e sugli esiti (US-1412): si aggiungono come altri fogli dello stesso file.
- Altri formati (PDF, CSV), grafici e invio automatico dei report.
- Report su più progetti insieme.
- I report per l'Operatore del Call Center e per l'ADMIN.

## Impact

- Backend: `GET /api/v1/reports/projects/{projectId}` (Supervisore e Tutor, solo sui propri progetti dei report);
  `GET /api/v1/me/report-projects` aperto ai Tutor, con i progetti coordinati; conteggi nei repository delle prese in
  carico, dei tirocini e delle segnalazioni; scrittura del file con Apache POI, già tra le dipendenze. Nessuna
  migrazione.
- Frontend: pagina «Report» con il modulo, voce di menu e collegamento della Home per chi coordina.
- **Accessibilità (WCAG 2.2 AA):** modulo con etichette visibili, riepilogo degli errori con il focus, esito
  annunciato; nessun colore da solo. Nel file ogni foglio ha un titolo e una riga di intestazione, senza celle unite.
- **PWA:** il file non passa dalla cache del service worker, come tutte le API; senza rete la pagina lo dice.
- Dati finti e collaudo: `R__seed_07_company_reviews.sql`, `tools/ci/collaudo-e2e.py`.
