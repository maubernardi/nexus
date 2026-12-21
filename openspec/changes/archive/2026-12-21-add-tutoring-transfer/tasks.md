## 1. Database

- [x] 1.1 V74: esito `TRANSFERRED`, `tutoring.transferred_from_id` (`fk_tutoring_transferred_from`,
  `uq_tutoring_transferred_from`), `notification.tutoring_id` (`fk_notification_tutoring`); vincoli provati per
  nome in `DomainConstraintsIT`

## 2. Backend

- [x] 2.1 `TutoringTransfer`: chiusura con `TRANSFERRED`, nuova presa in carico collegata, segnalazioni aperte
  spostate, audit `TUTORING_TRANSFERRED`; `TicketTransferServiceImpl` lo usa con la data di oggi; test
- [x] 2.2 API `GET /tutorings/{id}/transfer-targets` e `POST /tutorings/{id}/transfer` per ADMIN e Coordinatore;
  `transferableId` nella scheda; la chiusura rifiuta `TRANSFERRED`; test su date, Tutor, permessi e presa in carico chiusa
- [x] 2.3 Diario: le note al Tutor delle prese in carico nate per spostamento, anche a catena; test
- [x] 2.4 Avviso `TUTORING_TRANSFERRED` con la scheda del beneficiario: testi predefiniti, segnaposto, email; test
- [x] 2.5 Report: gli spostamenti esclusi dagli «Esiti», con la spiegazione nel foglio; test

## 3. Frontend

- [x] 3.1 «Sposta a un altro Tutor» nella sezione della presa in carico: finestra con Tutor e data, errori, esito
  annunciato; l'esito nuovo nello storico; test con axe
- [x] 3.2 L'avviso apre la scheda del beneficiario; il testo nuovo in «Testi dei messaggi»; spiegazione degli «Esiti»
  nella pagina «Report»; test

## 4. Chiusura

- [x] 4.1 Prova in Chrome in chiaro, scuro e a 320 px; collaudo in `docs/test/collaudo.md`
- [x] 4.2 Backlog e sprint aggiornati; verifiche (`./mvnw verify`, lint, format, test, build del frontend)
- [x] 4.3 Collaudo del PO sul PC prima del merge
