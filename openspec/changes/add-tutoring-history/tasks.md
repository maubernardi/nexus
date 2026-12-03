## 1. Backend

- [x] 1.1 Storico dei tutoraggi chiusi nella scheda, l'id per il diario solo ai Tutor, niente nella ricerca (verifica:
      `TutoringHistoryIT`)
- [x] 1.2 Diario di un tutoraggio chiuso a chi vede la scheda, senza note; `BeneficiaryVisibility` (verifica:
      `TutoringHistoryIT`, `TutoringDiaryIT`, `BeneficiaryResourceIT`)

## 2. Frontend

- [x] 2.1 «Tutoraggi precedenti» con «Mostra gli incontri» nella sezione «Tutoraggio» (verifica: test con axe)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-57 in `docs/test/collaudo.md`, con i nomi dello schermo (A57)
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
