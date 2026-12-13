# Sprint 25 — 14 – 16 dicembre 2026

**Stato:** 📋 pianificato il 13/12; inizia il 14/12.
**Planning:** 13/12, dalla [review dello Sprint 24](sprint-24-review.md) (§8.5, §9): «Possiamo anche spingere un po'
come punti» (PO, 13/12).

## Obiettivo

> NEXUS è pronto per gli utenti veri: le aziende hanno la partita IVA dal Registro Imprese, il Supervisore e il
> Coordinatore scaricano i report, la presa in carico si sposta tra Tutor, la pre-produzione si azzera con un comando
> e gli avvisi arrivano in pochi minuti.

## Impegno (32 punti)

| ID | Storia | Punti | Stato | Change OpenSpec | PR |
|---|---|---|---|---|---|
| US-516 | Partita IVA dal Registro Imprese | 5 | ✅ Ready | | |
| US-1410 | Il ruolo Supervisore | 3 | ✅ Ready | | |
| US-1411 | Report dei numeri del progetto | 5 | ✅ Ready | | |
| US-1412 | Statistiche sui beneficiari | 5 | ✅ Ready | | |
| US-1409 | Spostamento della presa in carico tra Tutor | 5 | ✅ Ready | | |
| US-1313 | Azzeramento della pre-produzione | 5 | ✅ Ready | | |
| US-1311 | Avvisi affidabili su sito e backup | 3 | ✅ Ready | | |
| US-1301 | Verifica della PWA online | 1 | ✅ Ready | | |

**Ordine:** come in tabella.
- Prima la partita IVA (PO, 13/12).
- Poi il Supervisore: il ruolo, i report che usa, le statistiche.
- Poi lo spostamento, che completa la presa in carico.
- L'azzeramento viene dopo le storie che aggiungono tabelle, così le svuota tutte.
- In fondo gli avvisi e la PWA. Se il tempo non basta, sono queste due le prime a passare allo Sprint 26.

All'inizio di ogni storia ti riassumo in tre righe i percorsi principali (A49).

**Perché 32 punti:** è la scelta del PO del 13/12. Sono sopra il record di 31 (Sprint 7) e una volta e mezzo la
velocity media (21,3). Con i 23 punti dello Sprint 24 abbiamo finito un giorno dopo.

**Restano nel backlog:** la revisione UX/UI (US-1305, 8 punti), da raffinare con te prima di diventare Ready.

## Decisioni del planning (13/12)

- **Sprint 24 chiuso** con velocity 23 (review, §8.1); scelte delle storie confermate (§8.2).
- **Deploy** di V69 … V71 subito dopo il merge della review (§8.3).
- **Testo degli enti in «Cataloghi»** corretto senza punti (A50) all'inizio dello sprint (§8.4).
- **32 punti, con la partita IVA per prima** (§8.5).

## Come li faccio

- Ogni storia: una change OpenSpec, una PR verso `main` (A45), il collaudo sul PC del PO prima del merge (EN-11).
- **La partita IVA in produzione si importa dopo l'azzeramento.** L'azzeramento svuota le aziende e rifà l'importazione
  da Access, quindi le partite IVA trascritte e le valutazioni fatte prima andrebbero perse.
  - *Proposta:* lo script dell'azzeramento, dopo l'importazione da Access, lancia anche quella delle partite IVA, così
    basta un comando.
  - Fino all'azzeramento, l'importazione delle partite IVA si prova in locale sui file veri.
- **Migrazioni previste da V72:**
  - partita IVA e nome dal Registro Imprese nell'azienda, con la valutazione a mano (US-516);
  - il ruolo Supervisore tra i ruoli degli utenti (US-1410);
  - l'esito «Spostato a un altro Tutor» (US-1409).

  I numeri si fissano quando le PR arrivano su `main`.
- Valgono A61 (i fatti sui dati controllati prima di scriverli) e A62 (i dati delle migrazioni provati anche sulle
  schermate); le date le sceglie chi le registra (A59); i testi nuovi li vedi nel collaudo (A57).

## Per il PO

- [x] Contenuto dello sprint: 32 punti, con la partita IVA per prima (13/12).
- [ ] Confermare l'ordine e la proposta sull'importazione delle partite IVA dentro l'azzeramento.
- [ ] (US-516, facoltativo) I quattro file di Prato che mancano: le s.a.s. del 591 e le s.r.l., s.n.c. e s.a.s. del
  590.
- [ ] (US-1410) Dopo il deploy, lanciare sul server lo script che aggiunge il ruolo Supervisore a Keycloak.
- [ ] (US-1311) Creare gli account di UptimeRobot e Healthchecks.io.
- [ ] (US-1313) Scegliere la data dell'azzeramento e concordarla con chi usa già la pre-produzione.
- [ ] (US-1301) Provare la PWA sullo smartphone (T-10.1).
- [ ] Collaudo di ogni storia sul PC prima del merge.

## Burndown

| Momento | Punti residui |
|---|---|
| Inizio (14/12) | 32 |
