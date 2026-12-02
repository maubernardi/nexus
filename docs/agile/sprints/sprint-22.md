# Sprint 22 — 2 – 4 dicembre 2026

**Stato:** 🎉 concluso il 02/12: 22 punti su 22 (tutte e sei le storie), in produzione a `e6a3144` con V60 … V63;
chiuso dal PO il 02/12 con velocity 22; [review](sprint-22-review.md).
**Planning:** 01/12, dalla [review dello Sprint 21](sprint-21-review.md) (§8, §9).

## Obiettivo

> Ogni beneficiario si riconosce dal codice fiscale, ogni progetto dice se fa tutoraggio e con quali incontri, e
> ognuno trova nella Home le funzioni dei suoi ruoli.

## Impegno (22 punti)

| ID | Storia | Punti | Stato | Change OpenSpec | PR |
|---|---|---|---|---|---|
| US-207 | Codice fiscale del beneficiario | 5 | 🎉 Done | `add-beneficiary-fiscal-code` | [#238](https://github.com/maubernardi/nexus/pull/238) |
| US-1401 | Tutoraggio e segnalazioni come funzionalità del progetto | 3 | 🎉 Done | `add-project-features` | [#240](https://github.com/maubernardi/nexus/pull/240) |
| US-1402 | Tipologie di incontro per progetto | 3 | 🎉 Done | `add-meeting-types` | [#242](https://github.com/maubernardi/nexus/pull/242) |
| US-1314 | Conservazione per 10 anni dall'ultimo incontro o dall'ultima segnalazione | 3 | 🎉 Done | `extend-data-retention` | [#244](https://github.com/maubernardi/nexus/pull/244) |
| US-119 | Il ruolo con cui si è agito, nello storico | 3 | 🎉 Done | `add-audit-actor-roles` | [#246](https://github.com/maubernardi/nexus/pull/246) |
| US-1315 | Home con le funzioni principali di ogni ruolo | 5 | 🎉 Done | `add-home-shortcuts` | [#248](https://github.com/maubernardi/nexus/pull/248) |

Le storie vengono dalla raccolta dello Sprint 20 (R5).

**Ordine:** come in tabella. All'inizio di ognuna ti riassumo in tre righe i percorsi principali (A49).

## Decisioni del planning (01/12)

- **Sprint 21 chiuso** con velocity 11 (review, §8.1).
- **«Spingiamoci avanti, mettiamoci dentro tutte le cose»** (PO, 01/12): le tre proposte della review insieme, più la
  Home (review, §8.2).
- **Q18** confermata: la Home si prova e al massimo si ristruttura (review, §8.3). **Q21**: come la proposta (§8.4).

## Come li faccio

- Ogni storia: una change OpenSpec, una PR verso `main` (A45), il collaudo sul PC del PO prima del merge (EN-11).
- Migrazioni previste: **V60** (codice fiscale), **V61** (funzionalità del progetto), **V62** (tipologie di incontro),
  **V63** (ruolo nell'audit).
- Azioni nuove della retrospettiva: A53 … A56.

## Per il PO

- [x] Il ruolo Operatore Call Center: lo gestisci tu (02/12), non lo segnalo più.
- [x] Per US-1314: il motivo dei 10 anni (01/12): «cautelativo: occorre poter risalire all'indietro ai dati per un po'
  di tempo; per ora 10 anni, poi vediamo se ridurlo». Va nella documentazione della privacy con US-1314.
- [x] Collaudo di ogni storia sul PC prima del merge.

## Burndown

| Momento | Punti residui |
|---|---|
| Inizio (02/12) | 22 |
| US-207 Done: collaudo T-47.1 … T-47.5 sul PC (01/12), unita con la #238 (`c55867d`, V60); deploy quando lo chiedi | 17 |
| US-1401 Done: collaudo T-48.1 … T-48.5 sul PC (01/12), unita con la #240 (`91b5cea`, V61); deploy quando lo chiedi | 14 |
| US-1402 Done: collaudo T-49.1 … T-49.5 sul PC (01/12), unita con la #242 (`e663118`, V62); deploy quando lo chiedi | 11 |
| US-1314 Done: collaudo T-50.1 … T-50.5 sul PC (02/12), unita con la #244 (`5736f70`, nessuna migrazione); deploy quando lo chiedi | 8 |
| US-119 Done: collaudo T-51.1 … T-51.4 sul PC (02/12), unita con la #246 (`adba719`, V63); deploy quando lo chiedi | 5 |
| US-1315 Done: collaudo T-52.1 … T-52.6 sul PC (02/12), unita con la #248 (`e6a3144`, nessuna migrazione) | 0 |
| Senza punti: deploy `e6a3144` (02/12) con V60 … V63, la conservazione per 10 anni, le tipologie di incontro, il ruolo nello storico e la Home | 0 |
