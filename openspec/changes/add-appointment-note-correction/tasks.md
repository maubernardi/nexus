## 1. Backend

- [x] 1.1 `PUT /tickets/{id}/appointment-note`: solo il Tutor, in `APPUNTAMENTO`, nota obbligatoria, versione (verifica:
      `AppointmentNoteCorrectionIT`)
- [x] 1.2 `appointmentNote` e `canCorrectAppointmentNote` nel dettaglio; audit `APPOINTMENT_NOTE_CORRECTED` con la
      nota solo «cambiata» e voce nella cronologia (verifica: test)

## 2. Frontend

- [x] 2.1 Nota in vigore e «Correggi la nota dell'appuntamento» nella proposta, con il modulo, l'esito annunciato e la
      voce nella cronologia (verifica: test con axe)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-43 in `docs/test/collaudo.md`
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
