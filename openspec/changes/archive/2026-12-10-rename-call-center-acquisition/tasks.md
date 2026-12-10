## 1. Frontend

- [x] 1.1 Testi del Call Center in `it.ts`: coda, viste, pulsanti, esiti, dettaglio, cronologia, richieste di contatto,
      avviso della disattivazione (verifica: test dei componenti con axe)
- [x] 1.2 Indirizzi delle viste `da-acquisire` e `acquisite`, anche per «/coda» e «/lavorazioni» (verifica:
      `TicketsPage.test.tsx`, `HomeShortcuts.test.tsx`)

## 2. Backend

- [x] 2.1 Messaggi di errore della coda e delle richieste di contatto (verifica: `TicketTakeChargeIT`,
      `ContactRequestResourceIT`, `FastTrackApproveIT`, `FastTrackRejectIT`, `TicketMatchingIT`)
- [x] 2.2 Descrizioni delle API e commenti

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-60 in `docs/test/collaudo.md`, con i nomi dello schermo (A57)
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
