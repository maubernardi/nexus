# Sprint 24 — 10 – 12 dicembre 2026

**Stato:** 🎉 concluso il 13/12: 23 punti su 23 (tutte e cinque le storie); in produzione con il prossimo deploy
(V69 … V71, quando lo chiedi); [review](sprint-24-review.md) del 13/12, con le decisioni da prendere.
**Planning:** 09/12, dalla [review dello Sprint 23](sprint-23-review.md) (§8.4, §9) e dagli elementi nuovi del PO: la
presa in carico, il censimento e il Supervisore.

## Obiettivo

> Ogni beneficiario nasce dal censimento già preso in carico da un Tutor, e diario e segnalazioni partono dalla presa
> in carico.

## Impegno (23 punti)

| ID | Storia | Punti | Stato | Change OpenSpec | PR |
|---|---|---|---|---|---|
| US-406 | «Acquisizione» per il Call Center | 2 | 🎉 Done | `rename-call-center-acquisition` | [#274](https://github.com/maubernardi/nexus/pull/274) |
| US-1413 | La presa in carico in tutti i progetti | 5 | 🎉 Done | `add-taking-charge-all-projects` | [#276](https://github.com/maubernardi/nexus/pull/276) |
| US-1414 | Le segnalazioni partono dalla presa in carico | 5 | 🎉 Done | `add-tickets-from-taking-charge` | [#278](https://github.com/maubernardi/nexus/pull/278) |
| US-208 | Censimento del beneficiario, con la presa in carico | 8 | 🎉 Done | `add-beneficiary-census` | [#281](https://github.com/maubernardi/nexus/pull/281) |
| US-209 | Dati obbligatori quando servono | 3 | 🎉 Done | `require-data-when-needed` | [#284](https://github.com/maubernardi/nexus/pull/284) |

**Ordine:** come in tabella. Prima le parole del Call Center, così «presa in carico» resta solo del Tutor già dal primo
collaudo; poi la presa in carico in tutti i progetti, su cui si appoggia tutto il resto; poi le segnalazioni che
partono da lì; poi il censimento, che prende in carico subito; infine i dati obbligatori solo quando servono.
All'inizio di ogni storia ti riassumo in tre righe i percorsi principali (A49).

**Perché solo questo:** «Cambia una logica FONDAMENTALE, e deve avere priorità su tutto» (PO, 09/12). Le cinque storie
fanno 23 punti, poco sopra la velocity media (21,3).

**Dopo, nello Sprint 25 (da pianificare):** il Supervisore e i report (US-1410, US-1411, US-1412, 13 punti), che contano i
beneficiari presi in carico e quindi vengono dopo; lo spostamento della presa in carico (US-1409, 5 punti); la PWA
(US-1301, 1 punto). Restano nel backlog, Ready: gli avvisi (US-1311) e l'azzeramento (US-1313).

## Decisioni del planning (09/12)

- **Sprint 23 chiuso** con velocity 21 (review, §8.1); scelte delle storie confermate (§8.2); deploy fatto il 09/12
  (§8.3, `9291066`).
- **La presa in carico è fondamentale** per il diario e per le segnalazioni (PO, 09/12; Q22): un'unica presa in
  carico, che prende il posto del tutoraggio in tutti i progetti; una sola aperta per beneficiario.
- **Censimento** al posto di inserimento (PO, 09/12; Q23):
  - la presa in carico è obbligatoria già al censimento;
  - sono obbligatori nome, cognome, codice fiscale, sesso e anno di nascita;
  - tutti gli altri dati si possono inserire subito e diventano obbligatori solo quando servono.
- **Il Supervisore sostituisce in toto il Controllore** (PO, 09/12):
  - è abilitato su uno o più progetti come gli altri ruoli;
  - non vede né le persone né il diario;
  - scarica in Excel i report dei suoi progetti, e il Coordinatore gli stessi report;
  - nei report contano la data X e un «dal» facoltativo;
  - le statistiche comprendono anche caratteristiche, esiti e tempi (Q24).
- **L'ente che lo ha in carico è obbligatorio per la presa in carico** (PO, 10/12), quindi anche al censimento.
- **«Presa in carico» è solo del Tutor**; il Call Center «acquisisce» la segnalazione e la richiesta di contatto (PO,
  10/12; US-406).
- **US-1313**: si tiene l'ADMIN di oggi (review, §8.5). **US-1409**: diventa lo spostamento della presa in carico, con
  i dettagli decisi (review, §8.6).

## Come li faccio

- Ogni storia: una change OpenSpec, una PR verso `main` (A45), il collaudo sul PC del PO prima del merge (EN-11).
- Migrazioni previste da **V69**:
  - il tutoraggio diventa presa in carico, anche nei progetti senza tutoraggio;
  - le segnalazioni aperte ricevono la loro presa in carico;
  - data e luogo di nascita e residenza passano dalla scheda del tirocinio a quella del beneficiario;
  - i dati della persona diventano facoltativi al censimento.

  I numeri si fissano quando le PR arrivano su `main`.
- È pre-produzione: i dati di prova si trasformano con le migrazioni, poi si azzerano con US-1313.
- Le date le sceglie chi le registra (A59); i testi nuovi li vedi nel collaudo (A57).

## Per il PO

- [x] L'ente obbligatorio e «acquisizione» per il Call Center (10/12).
- [x] Confermare contenuto e ordine dello sprint (10/12).
- [x] Collaudo di ogni storia sul PC prima del merge (13/12).

## Burndown

| Momento | Punti residui |
|---|---|
| Inizio (10/12) | 23 |
| US-406 Done: collaudo T-60.1 … T-60.4 sul PC (10/12), unita con la #274 (`fecc443`, nessuna migrazione); deploy quando lo chiedi | 21 |
| US-1413 Done: collaudo T-61.1 … T-61.6 sul PC (10/12), dopo gli appunti del PO («I miei beneficiari in carico», «Torna alla Home», il diario anche per le prese in carico già aperte), unita con la #276 (`2ececd9`, V69); deploy quando lo chiedi | 16 |
| US-1414 Done: collaudo T-62.1 … T-62.5 sul PC (11/12), unita con la #278 (`85edfce`, V70); decisioni del PO del 10/12: il codice fiscale mancante si chiede in «Prendi in carico» con US-208, l'anonimizzazione resta a chi ha registrato e all'ADMIN; deploy quando lo chiedi | 11 |
| Senza punti (A50): US-516, la partita IVA dal Registro Imprese, nel backlog, unita con la #280 (`13a92d2`, 11/12) | 11 |
| US-208 Done: collaudo T-63.1 … T-63.5 sul PC (12/12), unita con la #281 (`d94d774`, V71); decisioni del PO dell'11/12: si parte dal codice fiscale, zona, patente, mezzo proprio e L. 68/99 facoltativi; deploy quando lo chiedi | 3 |
| Senza punti (A50): dalla prova in Chrome di US-208, il focus sul titolo della scheda e l'ente obbligatorio per chi è in carico senza ente; collaudo T-64.1 e T-64.2 sul PC, unita con la #282 (`615b491`, 13/12) | 3 |
| US-209 Done: collaudo T-65.1 … T-65.5 sul PC (13/12), unita con la #284 (`7134320`, nessuna migrazione); decisione del PO del 13/12: per la segnalazione servono solo zona di residenza e mezzo di trasporto abituale, non la patente; deploy quando lo chiedi | 0 |
