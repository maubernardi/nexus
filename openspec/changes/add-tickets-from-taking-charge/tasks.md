## 1. Database

- [x] 1.1 V70: le segnalazioni aperte si collegano alla presa in carico del loro Tutor o ne ricevono una (verifica:
      `TicketTakingChargeMigrationIT`)
- [x] 1.2 Seed `R__seed_09_taking_charge.sql` con la stessa regola per i dati demo (verifica: avvio del collaudo con il
      seed, segnalazioni demo collegate)

## 2. Backend

- [x] 2.1 Segnalazione normale solo dal beneficiario in carico, nel progetto della presa in carico, collegata
      (verifica: `TicketResourceIT`)
- [x] 2.2 Candidatura dalla bacheca solo dal beneficiario in carico; annuncio riservato a un altro progetto rifiutato
      (verifica: `SpecialTicketIT`)
- [x] 2.3 Progetto della segnalazione non correggibile, `canCorrectProject` sempre falso (verifica:
      `TicketRequestCorrectionIT`, `TutoringTicketIT`)
- [x] 2.4 Scheda, CV, ente e case manager modificabili solo dal Tutor della presa in carico; anonimizzato detto prima
      dei diritti (verifica: `BeneficiaryResourceIT`, `BeneficiaryCvIT`, `BeneficiaryCareIT`, `TutoringCloseIT`)
- [x] 2.5 `inChargeProject` nell'elenco dei beneficiari del Tutor (verifica: `TicketResourceIT`)
- [x] 2.6 Lo spostamento tra Tutor sposta la presa in carico collegata (verifica: `TicketTransferIT`)
- [x] 2.7 Test esistenti adattati alla presa in carico (`WorkflowScenarios.inCharge`, `beneficiaryInCharge`)

## 3. Frontend

- [x] 3.1 Modulo della segnalazione: progetto della presa in carico in sola lettura, motivi dei beneficiari non
      selezionabili, tipo di tirocinio dopo il beneficiario (verifica: `TicketForm.test.tsx` con axe)
- [x] 3.2 Candidatura: progetto della presa in carico, annuncio riservato solo per chi è in carico lì (verifica:
      `CandidaturePage.test.tsx` con axe)
- [x] 3.3 «Inserisci una segnalazione» dalla presa in carico senza progetto nell'indirizzo (verifica:
      `BeneficiaryTutoringSection.test.tsx`, `TicketNewPage.test.tsx`)
- [x] 3.4 Correzione: testo «il progetto non si cambia» (verifica: `TicketPage.test.tsx`)
- [x] 3.5 Dopo il censimento «Apri la scheda»; colonna «Presa in carico» in «I miei beneficiari» (verifica:
      `BeneficiaryNewPage.test.tsx`, `BeneficiariesPage.test.tsx`)

## 4. Prove e verifiche

- [ ] 4.1 Prova in Chrome in locale (A26)
- [x] 4.2 Collaudo T-62 in `docs/test/collaudo.md`, con i nomi dello schermo (A57)
- [x] 4.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
- [ ] 4.4 All'archiviazione: aggiornare il Purpose di `ticket-submission` e `tutoring` (la segnalazione nasce dalla
      presa in carico)
