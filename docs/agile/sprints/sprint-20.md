# Sprint 20 — 28 – 30 novembre 2026

**Stato:** 🎉 concluso il 30/11: 8 punti su 8 (US-309, US-804, US-606), in produzione a `0cd6ed1`; raccolta delle
novità fatta (15 storie, R5). Chiuso dal PO il 30/11 con velocity 8; [review](sprint-20-review.md).
**Planning:** 27/11, dalla [review dello Sprint 19](sprint-19-review.md) (§8, §9).

## Obiettivo

> I dati inseriti per sbaglio si correggono dall'app, senza chiedere a nessuno di intervenire sul database.

## Impegno (8 punti)

| ID | Storia | Punti | Stato | Change OpenSpec | PR |
|---|---|---|---|---|---|
| US-309 | Correzione del progetto e della mansione richiesta di una segnalazione | 3 | 🎉 Done | `add-ticket-request-correction` (archiviata) | [#225](https://github.com/maubernardi/nexus/pull/225) |
| US-804 | Correzione dell'appuntamento registrato | 2 | 🎉 Done | `add-appointment-note-correction` (archiviata) | [#227](https://github.com/maubernardi/nexus/pull/227) |
| US-606 | Togliere l'esclusione di un'azienda per una segnalazione | 3 | 🎉 Done | `remove-company-exclusion` (archiviata) | [#229](https://github.com/maubernardi/nexus/pull/229) |

Le tre storie vengono dalla ricerca A42 (appendice della review dello Sprint 19). La quarta correzione, i dati della
richiesta di contatto, si propone dopo, se serve.

**Ordine** (proposta della review, §9): US-309, US-804, US-606. All'inizio di ognuna ti riassumo in tre righe i
percorsi principali (A49).

## Decisioni del planning (27/11)

- **Sprint 19 chiuso** con velocity 10 (review, §8.1).
- **Sprint 20 con le correzioni di A42** (review, §8.2, A). Il PO ha molte cose nuove da aggiungere: la raccolta (C)
  si fa, e le storie nuove entrano nel backlog per gli sprint successivi.
- **Azzeramento della pre-produzione** (review, §8.3): siamo ancora nella fase di brainstorming, tutto resta com'è.
  US-1313 resta nel backlog, senza data.

## Come li faccio

- Ogni storia: una change OpenSpec, una PR verso `main` (A45), il collaudo sul PC del PO prima del merge (EN-11).
- Migrazione **V58** per US-606: le esclusioni tolte in una tabella in sola aggiunta.
- Le azioni senza punti stanno nel burndown (A50): qui la raccolta delle cose nuove (C).

## Per il PO

- [x] Raccontarmi le cose nuove da aggiungere (review, §8.2, C).
- [x] Collaudo di ogni storia sul PC prima del merge.

## Burndown

| Momento | Punti residui |
|---|---|
| Inizio (28/11) | 8 |
| US-309 Done: collaudo T-42.1 … T-42.5 sul PC e deploy `8ca5674` (30/11); nella riaperta solo la mansione (PO, 28/11) | 5 |
| US-804 Done: collaudo T-43.1 … T-43.4 sul PC e deploy `5b6c2ce` (30/11); nota obbligatoria e mostrata nella proposta (PO, 30/11) | 3 |
| US-606 Done: collaudo T-44.1 … T-44.4 sul PC e deploy `0cd6ed1` con V58 (30/11); le esclusioni tolte restano a parte | 0 |
| Senza punti: raccolta delle cose nuove (C), fatta il 30/11: ruoli sovrapponibili e tutoraggio, 15 storie e 59 punti nel backlog (R5, E14) | 0 |
