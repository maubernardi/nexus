## 1. Backend

- [x] 1.1 `ReportSheet` e `ProjectReportWorkbook` con più colonne (numero, percentuale, media); i tre fogli di US-1411
  non cambiano
- [x] 1.2 Le persone in carico nel periodo e gli otto fogli sulle persone; test su chi conta, età, dati mancanti e
  percentuali
- [x] 1.3 Mansioni richieste, esiti e tempi; test sui giorni di confine, sulla prima proposta e sui casi senza dati

## 2. Frontend

- [x] 2.1 Testi della pagina «Report» (frase iniziale, «Dal» prima di «Al», elenco dei fogli); test

## 3. CI e collaudo

- [x] 3.1 `tools/ci/collaudo-e2e.py`: i quattordici fogli nel container vero, con un Paese in italiano
- [x] 3.2 Prova in Chrome con i dati dimostrativi e il file aperto e controllato

## 4. Chiusura

- [x] 4.1 Collaudo: sezione in `docs/test/collaudo.md`
- [x] 4.2 Backlog e sprint aggiornati; verifiche (`./mvnw verify`, lint, format, test, build del frontend)
- [ ] 4.3 Collaudo del PO sul PC prima del merge
