# Sprint 22 — 2 – 4 dicembre 2026

**Stato:** 🔨 in corso dal 01/12 (US-207 iniziata subito dopo il planning).
**Planning:** 01/12, dalla [review dello Sprint 21](sprint-21-review.md) (§8, §9).

## Obiettivo

> Ogni beneficiario si riconosce dal codice fiscale, ogni progetto dice se fa tutoraggio e con quali incontri, e
> ognuno trova nella Home le funzioni dei suoi ruoli.

## Impegno (22 punti)

| ID | Storia | Punti | Stato | Change OpenSpec | PR |
|---|---|---|---|---|---|
| US-207 | Codice fiscale del beneficiario | 5 | 🔨 In corso | `add-beneficiary-fiscal-code` | — |
| US-1401 | Tutoraggio e segnalazioni come funzionalità del progetto | 3 | ✅ Ready | — | — |
| US-1402 | Tipologie di incontro per progetto | 3 | ✅ Ready | — | — |
| US-1314 | Conservazione per 10 anni dall'ultimo incontro o dall'ultima segnalazione | 3 | ✅ Ready | — | — |
| US-119 | Il ruolo con cui si è agito, nello storico | 3 | ✅ Ready | — | — |
| US-1315 | Home con le funzioni principali di ogni ruolo | 5 | ✅ Ready | — | — |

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

- [ ] Se non l'hai già fatto: aggiungerti il ruolo Operatore Call Center da «Accesso e ruoli».
- [ ] Per US-1314: il motivo dei 10 anni, da scrivere nella documentazione della privacy.
- [ ] Collaudo di ogni storia sul PC prima del merge.

## Burndown

| Momento | Punti residui |
|---|---|
| Inizio (02/12) | 22 |
