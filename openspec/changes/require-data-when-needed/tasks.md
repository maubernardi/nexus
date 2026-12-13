## 1. Backend

- [x] 1.1 `ReferralDataRules`: dati mancanti per la segnalazione (zona di residenza, mezzo di trasporto abituale) e
      controllo con l'errore su `beneficiaryId` che li elenca (verifica: `ReferralDataRulesTest`)
- [x] 1.2 `TicketServiceImpl.submit` e `submitSpecial`: controllo dopo quelli su chi si segnala, prima di creare il
      ticket o bloccare l'annuncio (verifica: `TicketResourceIT`, `SpecialTicketIT`)
- [x] 1.3 `BeneficiarySummaryDTO.referralMissing` nell'elenco del Tutor, assente se non manca nulla (verifica:
      `TicketResourceIT`)
- [x] 1.4 `TestEntities.beneficiary` con il mezzo di trasporto abituale, così le segnalazioni dei test restano valide;
      i beneficiari del seed hanno già zona e mezzo (verifica: i test esistenti verdi)
- [x] 1.5 Inclusione senza l'ente: `InternshipTypeRules.inclusionMissing` e i nomi dei dati (verifica:
      `BeneficiaryCareIT`, `SlotPerInternshipTypeIT`)

## 2. Frontend

- [x] 2.1 `BeneficiarySummary.referralMissing`; `beneficiaryOption` con «dati da completare» (verifica:
      `reportableBeneficiaries.test.ts`)
- [x] 2.2 Molecola `ReferralMissingNotice`: «Mancano: …», collegamento alla modifica della scheda, `role="status"`
      (verifica: `ReferralMissingNotice.test.tsx` con axe)
- [x] 2.3 `TicketForm`: avviso sotto il campo del beneficiario, `aria-describedby`, invio bloccato con l'errore nel
      riepilogo (verifica: `TicketForm.test.tsx`)
- [x] 2.4 `CandidaturePage`: come il modulo della segnalazione (verifica: `CandidaturePage.test.tsx`)
- [x] 2.5 Scheda del tirocinio: l'elenco per l'inclusione senza l'ente (verifica: `InternshipForm.test.tsx`)
- [x] 2.6 Testi in `it.ts`

## 3. Verifica e documenti

- [x] 3.1 Prova in Chrome in locale (A26): tastiera, axe, tema scuro, 390 px
- [x] 3.2 Collaudo in `docs/test/collaudo.md`: beneficiario censito senza i dati del Call Center, segnalazione e
      candidatura, inclusione senza ente
- [ ] 3.3 Backlog e Sprint 24: US-209 in corso, poi in review con la PR
- [x] 3.4 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
