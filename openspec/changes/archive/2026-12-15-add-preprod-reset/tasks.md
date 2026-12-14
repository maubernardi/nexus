## 1. Azzeramento (SQL)

- [x] 1.1 `infra/deploy/azzeramento-preproduzione.sql`: transazione con le regole di sola aggiunta sospese, conteggi in
  una tabella temporanea, `COMMIT` solo con `conferma=1`
- [x] 1.2 Aziende del database attuale riportate indietro dall'audit (prima voce a mano per dato), con comuni,
  categoria e zona dai cataloghi; proposte del Registro di nuovo da valutare; versione aumentata
- [x] 1.3 Via i dati di prova, le aziende create a mano, le note, gli ATECO e i legali rappresentanti a mano, i file
  senza modello, le voci dell'audit di quello che si toglie
- [x] 1.4 Contatori: tutte le sequenze dello schema da 1
- [x] 1.5 Controlli finali e resoconto con soli conteggi, compresi recapiti e referenti che restano

## 2. Script del server

- [x] 2.1 `infra/deploy/azzeramento-preproduzione.sh`: controlli, backup, fermo, prova a vuoto, «SI», azzeramento,
  riavvio, segno di fatto, backup dopo; trappola che riavvia se si ferma prima della fine
- [x] 2.2 README, sezione «Azzeramento della pre-produzione»

## 3. Collaudo

- [x] 3.1 Dati finti: «Demo Officina Bianchi» e «Demo Lavanderia Verdi» del database attuale (numeri 99001 e 99002)
- [x] 3.2 `infra/collaudo/collaudo.sh azzera`
- [x] 3.3 `docs/test/collaudo.md`: le prove dell'azzeramento sul PC e quella in produzione

## 4. Test e verifiche

- [x] 4.1 `PreprodResetIT` sullo schema vero con i dati finti: prova a vuoto senza cambiamenti, aziende riportate
  indietro campo per campo, dati di prova via, utenti e cataloghi uguali, audit, contatori, regole di sola aggiunta
  di nuovo attive, recapiti contati
- [x] 4.2 `./mvnw verify`, frontend invariato; `bash -n` degli script
- [x] 4.3 Prova di `collaudo.sh azzera` sul PC, con le modifiche a mano e le schermate dopo
- [x] 4.4 Prova dello script su un server finto nella CI (`tools/ci/azzeramento-preproduzione-e2e.sh`): risposta
  diversa da SI, prova a vuoto e azzeramento che falliscono, azzeramento, seconda volta
