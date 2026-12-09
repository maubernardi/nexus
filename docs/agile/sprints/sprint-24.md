# Sprint 24 — 10 – 12 dicembre 2026

**Stato:** 📝 proposta del 09/12, da confermare dal PO.
**Planning:** 09/12, dalla [review dello Sprint 23](sprint-23-review.md) (§8.4, §9) e dagli elementi nuovi del PO: la
presa in carico, il censimento e il Supervisore.

## Obiettivo

> Ogni beneficiario nasce dal censimento già preso in carico da un Tutor, e diario e segnalazioni partono dalla presa
> in carico.

## Impegno (21 punti)

| ID | Storia | Punti | Stato | Change OpenSpec | PR |
|---|---|---|---|---|---|
| US-1413 | La presa in carico in tutti i progetti | 5 | ✅ Ready | | |
| US-1414 | Le segnalazioni partono dalla presa in carico | 5 | ✅ Ready | | |
| US-208 | Censimento del beneficiario, con la presa in carico | 8 | ✅ Ready | | |
| US-209 | Dati obbligatori quando servono | 3 | ✅ Ready | | |

**Ordine:** come in tabella. Prima la presa in carico in tutti i progetti, su cui si appoggia tutto il resto; poi le
segnalazioni che partono da lì; poi il censimento, che prende in carico subito; infine i dati obbligatori solo quando
servono. All'inizio di ogni storia ti riassumo in tre righe i percorsi principali (A49).

**Perché solo questo:** «Cambia una logica FONDAMENTALE, e deve avere priorità su tutto» (PO, 09/12). Le quattro storie
fanno 21 punti, la nostra velocity media.

**Dopo, nello Sprint 25 (proposta):** il Supervisore e i report (US-1410, US-1411, US-1412, 13 punti), che contano i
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
- **L'ente non diventa obbligatorio alla presa in carico**: la scelta valeva per il Controllore, che non c'è più, e
  vale la regola nuova dei dati obbligatori solo quando servono (US-209). Da confermare dal PO.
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

- [ ] Confermare contenuto e ordine dello sprint, e che l'ente resta facoltativo alla presa in carico.
- [ ] Collaudo di ogni storia sul PC prima del merge.

## Burndown

| Momento | Punti residui |
|---|---|
| Inizio (10/12) | 21 |
