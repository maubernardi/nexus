## 1. Backend

- [x] 1.1 `reportProjects()` con i progetti coordinati e il controllo dei ruoli; `GET /me/report-projects` aperto ai
  Tutor; test
- [x] 1.2 Conteggi nei repository delle prese in carico, dei tirocini e delle segnalazioni; test sui giorni di confine,
  sulle sospensioni e sullo stato alla data
- [x] 1.3 `ProjectReportService` e `ProjectReportWorkbook`: tre fogli; test che rilegge il file
- [x] 1.4 `GET /reports/projects/{projectId}`: permessi, errori sui campi, intestazioni della risposta; test
- [x] 1.5 Dati dimostrativi: schede, sospensione e storico di t8, t9 e t10

## 2. Frontend

- [x] 2.1 API, hook e pagina «Report» con il modulo; test, compresi quelli di accessibilità
- [x] 2.2 Rotta, voce di menu e collegamento della Home per chi coordina; test

## 3. CI e collaudo

- [x] 3.1 `tools/ci/collaudo-e2e.py`: il Supervisore scarica il report di POLIS dal container vero
- [x] 3.2 Prova in Chrome, chiaro e scuro, con il file aperto e controllato

## 4. Chiusura

- [x] 4.1 Collaudo: sezione in `docs/test/collaudo.md`
- [x] 4.2 Backlog e sprint aggiornati; verifiche (`./mvnw verify`, lint, format, test, build del frontend)
- [ ] 4.3 Collaudo del PO sul PC prima del merge
