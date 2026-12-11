## 1. Backend

- [x] 1.1 V69 `tutoring.with_diary`, deciso all'avvio dal tutoraggio del progetto (verifica: `TutoringIT`,
      `DomainConstraintsIT`)
- [x] 1.2 Presa in carico in tutti i progetti attivi del Tutor; «I miei beneficiari in carico» per ogni Tutor con un
      progetto attivo (verifica: `TutoringIT`, `MyTutoringsIT`, `CurrentUserServiceTest`)
- [x] 1.3 Diario rifiutato senza tutoraggio; `diary` nella scheda, nello storico e nell'elenco (verifica: `TutoringIT`)
- [x] 1.4 Ente obbligatorio alla presa in carico, scelto se manca; non si toglie con la presa in carico aperta
      (verifica: `TutoringIT`, `BeneficiaryCareIT`)
- [x] 1.5 Messaggi e descrizioni delle API con «presa in carico»
- [x] 1.6 Accendendo il tutoraggio, il diario arriva alle prese in carico aperte del progetto (PO, 10/12); spegnendolo
      resta (verifica: `TutoringIT`)

## 2. Frontend

- [x] 2.1 Testi della presa in carico, «Ente e case manager», «I miei beneficiari in carico» e indirizzo
      `/beneficiari-in-carico`
- [x] 2.2 Ente nella finestra «Prendi in carico»; diario e «Mostra gli incontri» solo con `diary`; «Senza diario»
      nell'elenco (verifica: test dei componenti con axe)
- [x] 2.3 Dopo il collaudo del PO (10/12): «I miei beneficiari in carico» con «N beneficiari in carico», «Torna alla
      Home» nelle sezioni (verifica: `HomeBackLink.test.tsx`, `MyTutoringsPage.test.tsx`)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-61 in `docs/test/collaudo.md`, con i nomi dello schermo (A57)
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
