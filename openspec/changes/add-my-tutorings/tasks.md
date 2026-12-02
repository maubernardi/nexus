## 1. Backend

- [x] 1.1 `GET /tutorings`: tutoraggi aperti del Tutor e dei progetti che coordina, ricerca, progetto, pagine (verifica:
      `MyTutoringsIT`)
- [x] 1.2 `tutoring` in `/me`: progetto con il tutoraggio o tutoraggio aperto (verifica: `MyTutoringsIT`,
      `CurrentUserServiceTest`)

## 2. Frontend

- [x] 2.1 Pagina «I miei tutoraggi» con ricerca, filtro e pagine nell'indirizzo (verifica: test con axe)
- [x] 2.2 Pulsante «I miei tutoraggi» nella Home del Tutor con il tutoraggio (verifica: test)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-54 in `docs/test/collaudo.md`, con i nomi dello schermo (A57)
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
