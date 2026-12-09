# Sprint 24 — 10 – 12 dicembre 2026

**Stato:** 📝 proposta del 09/12, da confermare dal PO.
**Planning:** 09/12, dalla [review dello Sprint 23](sprint-23-review.md) (§8.4, §9) e dall'elemento nuovo del PO: il
Controllore.

## Obiettivo

> Il Controllore di un Comune legge schede e diari dei tutoraggi dei suoi beneficiari; il tutoraggio si sposta tra
> Tutor; sito e backup avvisano in pochi minuti.

## Impegno (22 punti)

| ID | Storia | Punti | Stato | Change OpenSpec | PR |
|---|---|---|---|---|---|
| US-1410 | Il ruolo Controllore | 5 | ✅ Ready | | |
| US-1411 | Il Controllore legge schede e diari | 5 | ✅ Ready | | |
| US-1412 | Storico della scheda per il Controllore | 3 | ✅ Ready | | |
| US-1409 | Spostamento del tutoraggio tra Tutor | 5 | ✅ Ready | | |
| US-1311 | Avvisi affidabili su sito e backup | 3 | ✅ Ready | | |
| US-1301 | Verifica della PWA online | 1 | ✅ Ready | | |

**Ordine:** come in tabella. Prima il Controllore, l'elemento nuovo, nelle sue tre storie; poi lo spostamento, che
chiude il tutoraggio (R5); infine gli avvisi e la PWA. All'inizio di ogni storia ti riassumo in tre righe i percorsi
principali (A49).

**Fuori:** US-1313 (azzeramento della pre-produzione, 5 punti, Ready). Con 22 punti lo sprint è già sopra la media
(21,3), e l'azzeramento lo lanci tu alla data che decidi: conviene farlo quando il Controllore c'è già. Va allo Sprint
25, insieme al raffinamento della revisione UX/UI (US-1305).

## Decisioni del planning (09/12)

- **Sprint 23 chiuso** con velocity 21 (review, §8.1); scelte delle storie confermate (§8.2); deploy fatto il 09/12
  (§8.3, `9291066`).
- **L'elemento nuovo, il Controllore** (PO, 09/12): un ruolo che controlla i diari senza scriverli, di solito un
  utente di un Comune.
  - Si chiama **«Controllore»**.
  - Vede i tutoraggi dei suoi **progetti** e, insieme, dei beneficiari in carico ai suoi **enti**.
  - L'**ente diventa obbligatorio** per avviare un tutoraggio.
  - Legge la scheda completa, **CV** compreso, il **diario con le note**, le **segnalazioni collegate** (numero e
    stato) e lo **storico della scheda**.
- **US-1313**: si tiene l'ADMIN di oggi (review, §8.5). **US-1409**: esito «Spostato a un altro Tutor», il nuovo Tutor
  legge le note, la segnalazione collegata passa al nuovo Tutor (review, §8.6).

## Come li faccio

- Ogni storia: una change OpenSpec, una PR verso `main` (A45), il collaudo sul PC del PO prima del merge (EN-11).
- Migrazioni previste da **V69**: gli enti dell'utente (US-1410) e l'esito «spostato» (US-1409). I numeri si fissano
  quando le PR arrivano su `main`.
- Il ruolo nuovo va anche in Keycloak: realm di sviluppo e del collaudo nel repository, in produzione uno script una
  tantum che lanci tu sul server, prima del deploy di US-1410.
- Le date dello spostamento le sceglie chi lo fa (A59).

## Per il PO

- [ ] Confermare contenuto e ordine dello sprint.
- [ ] Collaudo di ogni storia sul PC prima del merge.
- [ ] Lo script del ruolo Controllore sul server, prima del deploy di US-1410.
- [ ] Gli account di UptimeRobot e Healthchecks.io (US-1311), e l'indirizzo del segnale nel `.env` del server.
- [ ] La prova della PWA sullo smartphone (US-1301, T-10.1).

## Burndown

| Momento | Punti residui |
|---|---|
| Inizio (10/12) | 22 |
