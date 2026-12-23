## 1. Frontend

- [x] 1.1 `canStartAuth()` in `authService`: falso solo con Keycloak e senza rete; prova unitaria
- [x] 1.2 Pagina `OfflineStartPage`: «Sei offline», spiegazione, «Riprova», ricarica sull'evento `online`; focus sul
  titolo, titolo della pagina; prove con axe
- [x] 1.3 `main.tsx`: senza rete la pagina «Sei offline», altrimenti l'accesso e `<App />` come oggi
- [x] 1.4 Precache: `webmanifest` fuori da `globPatterns` (voce doppia, service worker fermo); controllo
  `tools/ci/check-sw-precache.sh` nella CI

## 2. Documenti

- [x] 2.1 Collaudo: T-10.1 riscritta per il sito online e sezione nuova con la prova sul PC
- [x] 2.2 Backlog e sprint: US-1301 a 2 punti (PO, 22/12), stato e decisione

## 3. Chiusura

- [x] 3.1 Verifiche: `pnpm lint`, `pnpm format:check`, `pnpm test --run`, `pnpm build`; `openspec validate`
- [x] 3.2 Prova sul collaudo con la rete staccata (app aperta e app riaperta)
- [x] 3.3 Collaudo del PO sul PC prima del merge (T-74.1, 23/12); T-10.1 sul telefono dopo il deploy resta in
  `docs/test/collaudo.md`
