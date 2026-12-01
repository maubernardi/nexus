# Sprint 21 — 1 – 3 dicembre 2026

**Stato:** 🎉 concluso il 01/12: 11 punti su 11 (US-117 e US-118), in produzione a `81f28de`. Chiuso dal PO il 01/12
con velocity 11; [review](sprint-21-review.md).
**Planning:** 30/11, dalla [review dello Sprint 20](sprint-20-review.md) (§8, §9).

## Obiettivo

> Una persona può avere più ruoli insieme, e l'Admin serve solo all'amministrazione.

## Impegno (11 punti)

| ID | Storia | Punti | Stato | Change OpenSpec | PR |
|---|---|---|---|---|---|
| US-117 | Più ruoli per lo stesso utente | 8 | 🎉 Done | `allow-multiple-user-roles` (archiviata) | [#233](https://github.com/maubernardi/nexus/pull/233) |
| US-118 | L'Admin solo per l'amministrazione | 3 | 🎉 Done | `restrict-admin-to-administration` (archiviata) | [#235](https://github.com/maubernardi/nexus/pull/235) |

Le due storie vengono dalla raccolta dello Sprint 20 (R5). US-119, il ruolo nello storico, viene dopo.

**Ordine:** US-117, poi US-118. All'inizio di ognuna ti riassumo in tre righe i percorsi principali (A49).

## Decisioni del planning (30/11)

- **Sprint 20 chiuso** con velocity 8 (review, §8.1).
- **Sprint 21 con i ruoli** (review, §8.2); le basi del tutoraggio vengono dopo.

## Come li faccio

- Ogni storia: una change OpenSpec, una PR verso `main` (A45), il collaudo sul PC del PO prima del merge (EN-11).
- Prossima migrazione: **V59**, per i ruoli dell'utente (più di uno per persona).
- In produzione oggi c'è un solo Admin, il PO: si aggiunge il ruolo Operatore da «Accesso e ruoli» (US-117), meglio
  prima del deploy di US-118, così non perde la coda.
- Dopo «PR unita» verifico lo stato in un comando a sé, prima di pulire (A51).

## Per il PO

- [ ] Confermare l'elenco della Home e Q21 (review, §8.3 e §8.4); non bloccano questo sprint.
- [ ] Collaudo di ogni storia sul PC prima del merge.

## Burndown

| Momento | Punti residui |
|---|---|
| Inizio (01/12) | 11 |
| US-117 Done: collaudo T-45.1 … T-45.5 sul PC e deploy `dfe398e` con V59 (30/11, iniziata la sera del planning); menu a tendina oltre 5 voci | 3 |
| US-118 Done: collaudo T-46.1 … T-46.4 sul PC e deploy `81f28de` (01/12); l'Admin consulta in sola lettura | 0 |
| Senza punti: «Inserisci segnalazione» al posto di «Segnala questo beneficiario» (PO, 30/11), fatto con US-118 | 0 |
