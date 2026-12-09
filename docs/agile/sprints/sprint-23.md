# Sprint 23 — 3 – 5 dicembre 2026

**Stato:** 🎉 concluso il 04/12: 21 punti su 21 (tutte e sei le storie); in produzione dal 09/12 (`9291066`, V64 …
V68); [review](sprint-23-review.md) del 09/12: chiuso con velocity 21.
**Planning:** 02/12, dalla [review dello Sprint 22](sprint-22-review.md) (§8, §9).

## Obiettivo

> Il Tutor avvia un tutoraggio, ne scrive il diario degli incontri, lo chiude, e lo ritrova nei suoi tutoraggi e nella
> scheda del beneficiario.

## Impegno (21 punti)

| ID | Storia | Punti | Stato | Change OpenSpec | PR |
|---|---|---|---|---|---|
| US-1403 | Avvio del tutoraggio | 5 | 🎉 Done | `add-tutoring-start` | [#252](https://github.com/maubernardi/nexus/pull/252) |
| US-1408 | I miei tutoraggi | 3 | 🎉 Done | `add-my-tutorings` | [#255](https://github.com/maubernardi/nexus/pull/255) |
| US-1404 | Diario degli incontri | 5 | 🎉 Done | `add-meeting-diary` | [#257](https://github.com/maubernardi/nexus/pull/257) |
| US-1405 | Chiusura del tutoraggio | 2 | 🎉 Done | `add-tutoring-close` | [#259](https://github.com/maubernardi/nexus/pull/259) |
| US-1406 | Storico dei tutoraggi nella scheda del beneficiario | 3 | 🎉 Done | `add-tutoring-history` | [#261](https://github.com/maubernardi/nexus/pull/261) |
| US-1407 | Segnalazione collegata al tutoraggio | 3 | 🎉 Done | `add-tutoring-ticket` | [#265](https://github.com/maubernardi/nexus/pull/265) |

Le storie vengono dalla raccolta dello Sprint 20 (R5). Resta fuori US-1409 (spostamento del tutoraggio tra Tutor), da
definire più avanti.

**Ordine:** come in tabella. All'inizio di ognuna ti riassumo in tre righe i percorsi principali (A49).

## Decisioni del planning (02/12)

- **Sprint 22 chiuso** con velocity 22 (review, §8.1).
- **Il tutoraggio completo** (A): le sei storie pronte, 21 punti, il ritmo dello Sprint 22 (review, §8.2).
- **La Home resta così** (review, §8.3); «I miei tutoraggi» entra nei pulsanti del Tutor con US-1408.

## Come li faccio

- Ogni storia: una change OpenSpec, una PR verso `main` (A45), il collaudo sul PC del PO prima del merge (EN-11).
- Migrazioni previste da **V64** (tutoraggio, diario degli incontri); i numeri si fissano quando le PR arrivano su
  `main`.
- Con il diario (US-1404) anche l'ultimo incontro conta per i 10 anni della conservazione (US-1314).
- Azioni nuove della retrospettiva: A57 e A58.

## Per il PO

- [x] Collaudo di ogni storia sul PC prima del merge.

## Burndown

| Momento | Punti residui |
|---|---|
| Inizio (03/12) | 21 |
| US-1403 Done: collaudo T-53.1 … T-53.7 sul PC (02/12), unita con la #252 (`e06b8f6`, V64); deploy quando lo chiedi | 16 |
| Senza punti: avvisi Dependabot di `cross-spawn` (critico, solo Windows) e `terser` chiusi con la #253 (`42a4c68`), solo il lockfile | 16 |
| US-1408 Done: collaudo T-54.1 … T-54.6 sul PC (02/12), unita con la #255 (`a11d611`, nessuna migrazione); deploy quando lo chiedi | 13 |
| US-1404 Done: collaudo T-55.1 … T-55.8 sul PC (02/12), unita con la #257 (`a5725e6`, V65); deploy quando lo chiedi | 8 |
| US-1405 Done: collaudo T-56.1 … T-56.5 sul PC (03/12), unita con la #259 (`d549103`, V66); deploy quando lo chiedi | 6 |
| US-1406 Done: collaudo T-57.1 … T-57.5 sul PC (03/12), unita con la #261 (`faee131`, nessuna migrazione); deploy quando lo chiedi | 3 |
| Senza punti: date di avvio e di chiusura scelte da chi le registra (PO, 03/12), collaudo T-58.1 … T-58.4 sul PC, unita con la #263 (`72239f5`, V67); deploy quando lo chiedi | 3 |
| US-1407 Done: collaudo T-59.1 … T-59.6 sul PC (04/12), con «Inserisci» al posto di «Invia» nei pulsanti, unita con la #265 (`f374c6b`, V68); deploy quando lo chiedi | 0 |
| Senza punti: la prova del backup accetta la chiave post-quantistica di age 1.4 (immagine di PostgreSQL su Alpine 3.25), corretta con la #271 (`3256918`, nessuna migrazione) | 0 |
| Senza punti: aggiornamenti di Dependabot (09/12): `setup-node` 7.2.0 (#266), Mailpit v1.34.1 (#267), 21 librerie del frontend (#268), `jest-dom` 8 (#269); `main` a `4d78cf0`, CI verde | 0 |
| Senza punti: deploy `9291066` (09/12, dopo la review): il tutoraggio in produzione, V64 … V68, tutoraggio spento in tutti i progetti | 0 |
