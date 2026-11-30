## 1. Backend

- [x] 1.1 V59: `app_user.roles` con `ck_app_user_roles` e copia dei ruoli di oggi (verifica: `DomainConstraintsIT`,
      prova della migrazione)
- [x] 1.2 Creazione con più ruoli e `PUT /users/{id}/roles` con le regole (Tutor con segnalazioni aperte, coda, coordinamento,
      Admin), audit e Keycloak (verifica: `UserLifecycleIT`, test di Keycloak)
- [x] 1.3 Riallineamento dal token, viste e visibilità con più ruoli, utente finto `tutor.operatore` (verifica: test)

## 2. Frontend

- [x] 2.1 Caselle dei ruoli in «Nuovo utente» e «Utenti», con le regole spiegate (verifica: test con axe)
- [x] 2.2 Menu senza doppioni, Home con le viste di tutti i ruoli, bacheca e richieste per chi ha più ruoli, ruoli in alto
      (verifica: test con axe)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-45 in `docs/test/collaudo.md`
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
