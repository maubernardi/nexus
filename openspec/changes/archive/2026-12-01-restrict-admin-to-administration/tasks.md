## 1. Backend

- [x] 1.1 API del Call Center solo per `CALL_CENTER`, transizioni e viste della coda; l'Admin in sola lettura su «Tutte»,
      dettaglio e cronologia (verifica: test d'integrazione)
- [x] 1.2 Chi perde il ruolo Operatore lascia i ticket in carico (verifica: `UserLifecycleIT`)

## 2. Frontend

- [x] 2.1 «Lavora la coda» e «vede tutto» distinti in pagine, route e menu; Home dell'Admin con «Tutte» (verifica: test
      con axe)
- [x] 2.2 «Inserisci segnalazione» dopo la registrazione del beneficiario (verifica: test)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-46 in `docs/test/collaudo.md`
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
