# Sprint 25 — 14 – 27 dicembre 2026

**Stato:** 🎉 concluso il 23/12: 33 punti su 33 (tutte e otto le storie, con la nuova stima di US-1301); pianificato
fino al 16/12 e prolungato fino al 19/12 (PO, 17/12) e al 27/12 (PO, 21/12). In produzione la partita IVA dal 14/12
(`dae118d`, V72), il resto dal 23/12 (`7d08a34`, V73 e V74); [review](sprint-25-review.md) del 23/12: chiuso con
velocity 33.
**Planning:** 13/12, dalla [review dello Sprint 24](sprint-24-review.md) (§8.5, §9): «Possiamo anche spingere un po'
come punti» (PO, 13/12).

## Obiettivo

> NEXUS è pronto per gli utenti veri: le aziende hanno la partita IVA dal Registro Imprese, il Supervisore e il
> Coordinatore scaricano i report, la presa in carico si sposta tra Tutor, la pre-produzione si azzera con un comando
> e gli avvisi arrivano in pochi minuti.

## Impegno (32 punti; 33 con la nuova stima di US-1301, PO 22/12)

| ID | Storia | Punti | Stato | Change OpenSpec | PR |
|---|---|---|---|---|---|
| US-516 | Partita IVA dal Registro Imprese | 5 | 🎉 Done | `add-company-registry-vat` | [#291](https://github.com/maubernardi/nexus/pull/291) |
| US-1313 | Azzeramento della pre-produzione | 5 | 🎉 Done | `add-preprod-reset` | [#294](https://github.com/maubernardi/nexus/pull/294) |
| US-1410 | Il ruolo Supervisore | 3 | 🎉 Done | `add-supervisor-role` | [#296](https://github.com/maubernardi/nexus/pull/296) |
| US-1411 | Report dei numeri del progetto | 5 | 🎉 Done | `add-project-report` | [#298](https://github.com/maubernardi/nexus/pull/298) |
| US-1412 | Statistiche sui beneficiari | 5 | 🎉 Done | `add-project-statistics` | [#300](https://github.com/maubernardi/nexus/pull/300) |
| US-1409 | Spostamento della presa in carico tra Tutor | 5 | 🎉 Done | `add-tutoring-transfer` | [#302](https://github.com/maubernardi/nexus/pull/302) |
| US-1311 | Avvisi affidabili su sito e backup | 3 | 🎉 Done | `add-external-alerts` | [#308](https://github.com/maubernardi/nexus/pull/308) |
| US-1301 | Verifica della PWA online | 2 | 🎉 Done | `fix-offline-start` | [#311](https://github.com/maubernardi/nexus/pull/311) |

**Ordine:** come in tabella.
- Prima la partita IVA (PO, 13/12).
- Subito dopo l'azzeramento (proposta del team, 13/12): così lo puoi lanciare presto, e il Call Center valuta a mano
  le partite IVA sui dati veri. Le storie che seguono non aggiungono tabelle con dati da svuotare.
- Poi il Supervisore: il ruolo, i report che usa, le statistiche.
- Poi lo spostamento, che completa la presa in carico.
- In fondo gli avvisi e la PWA. Al planning erano le prime a passare allo Sprint 26 se il tempo non bastava; il 17/12
  il PO ha deciso di tenerle qui.

All'inizio di ogni storia ti riassumo in tre righe i percorsi principali (A49).

**Perché 32 punti:** è la scelta del PO del 13/12. Sono sopra il record di 31 (Sprint 7) e una volta e mezzo la
velocity media (21,3). Con i 23 punti dello Sprint 24 abbiamo finito un giorno dopo.

**Restano nel backlog:** la revisione UX/UI (US-1305, 8 punti), da raffinare con te prima di diventare Ready.

## Decisioni del planning (13/12)

- **Sprint 24 chiuso** con velocity 23 (review, §8.1); scelte delle storie confermate (§8.2).
- **Deploy** di V69 … V71 subito dopo il merge della review (§8.3).
- **Testo degli enti in «Cataloghi»** corretto senza punti (A50) all'inizio dello sprint (§8.4).
- **32 punti, con la partita IVA per prima** (§8.5).
- **L'azzeramento tiene le aziende del database attuale e gli utenti** (PO, 13/12), dopo i conteggi in sola lettura
  sulla produzione: tutto il resto è di prova, comprese l'azienda creata a mano, le 3 partite IVA completate a mano e
  la mansione. Gli utenti restano, in NEXUS e in Keycloak, perché gli account sono già stati dati (US-1313).

## Decisioni durante lo sprint

- **Sprint prolungato, con tutte le storie** (PO, 17/12): «Prolunghiamo lo sprint, ma lasciamo tutto in questo sprint».
  Al 16/12 restavano 19 punti su 32; la nuova fine è il 19/12.
- **Come si contano i numeri dei report** (PO, 17/12, proposta del team): le regole sono nella US-1411 del backlog.
- **Le date del report** (PO, 17/12, nel collaudo della #300): sempre «Dal» prima e «Al» dopo. «Alla data» diventa «Al»
  nel modulo; nei fogli di un giorno solo resta «Alla data».
- **Come si contano le statistiche** (PO, 17/12): le regole sono nella US-1412 del backlog. Due scelte sono diverse
  dalla proposta del team: contano tutte le persone in carico nel periodo, non solo le nuove, e i numeri si riportano
  anche con pochissime persone.
- **Lo spostamento della presa in carico** (PO, 18/12, tre proposte del team): la presa in carico si chiude e si
  riapre sul nuovo Tutor sempre, anche senza diario; si sposta dalla scheda del beneficiario, una persona alla volta,
  per il Coordinatore del progetto e l'ADMIN; la disattivazione di un Tutor con beneficiari in carico resta com'è.
- **Sprint prolungato di nuovo** (PO, 21/12): al 21/12 restavano US-1311 e US-1301, 4 punti su 32; la nuova fine,
  scelta dal PO, è il 27/12.
- **US-1301 corregge l'apertura senza rete** (PO, 22/12, proposta del team): preparando la verifica è emerso che
  NEXUS, aperta senza rete, mostra l'errore del browser invece dell'avviso chiesto dalla spec `pwa-shell`, perché
  va subito alla pagina di accesso di Keycloak. Il PO ha scelto di correggerlo dentro US-1301, che passa da 1 a 2
  punti: senza rete NEXUS mostra la sua pagina «Sei offline» e riparte da sola quando la rete torna. Nella stessa
  storia (22/12): il service worker non salvava niente dal 27/09, per una voce doppia nel precache; corretto, con un
  controllo nuovo nella CI.

## Come li faccio

- Ogni storia: una change OpenSpec, una PR verso `main` (A45), il collaudo sul PC del PO prima del merge (EN-11).
- **La partita IVA si importa in produzione appena US-516 è unita**: l'azzeramento tiene le aziende e non tocca le
  partite IVA trascritte dal Registro. Le valutazioni a mano si fanno dopo l'azzeramento, che annulla le modifiche
  fatte a mano. Prima del lancio in produzione l'importazione si prova in locale sui file veri.
- **Migrazioni previste da V72:**
  - partita IVA e nome dal Registro Imprese nell'azienda, con la valutazione a mano (US-516);
  - il ruolo Supervisore tra i ruoli degli utenti (US-1410);
  - l'esito «Spostato a un altro Tutor» (US-1409).

  I numeri si fissano quando le PR arrivano su `main`: V72 per la partita IVA, V73 per il Supervisore, V74 per lo
  spostamento.
- Valgono A61 (i fatti sui dati controllati prima di scriverli) e A62 (i dati delle migrazioni provati anche sulle
  schermate); le date le sceglie chi le registra (A59); i testi nuovi li vedi nel collaudo (A57).

## Per il PO

- [x] Contenuto dello sprint: 32 punti, con la partita IVA per prima (13/12).
- [x] L'azzeramento tiene le aziende del database attuale e gli utenti (13/12).
- [x] Confermare l'ordine, con l'azzeramento subito dopo la partita IVA (13/12).
- [x] (US-516) Dopo il deploy, lanciare sul server l'importazione dal Registro Imprese (T-67.6, 14/12).
- [ ] (US-516, facoltativo) I quattro file di Prato che mancano: le s.a.s. del 591 e le s.r.l., s.n.c. e s.a.s. del
  590.
- [x] (US-1410) Dopo il suo deploy, lanciare sul server lo script che aggiunge il ruolo Supervisore a Keycloak
  (T-69.4, 24/12).
- [x] (US-1311) Creare gli account di UptimeRobot e Healthchecks.io (24/12 e 26/12; T-73.2, T-73.3).
- [x] (US-1313) Scegliere la data dell'azzeramento e concordarla con chi usa già la pre-produzione (28/12).
- [x] (US-1313) Dopo il deploy, nella data scelta, lanciare sul server l'azzeramento (T-68.5, 28/12).
- [ ] (US-1301) Provare la PWA sullo smartphone (T-10.1).
- [x] Collaudo di ogni storia sul PC prima del merge (14 – 23/12).

## Burndown

| Momento | Punti residui |
|---|---|
| Inizio (14/12) | 32 |
| Senza punti (A50): il testo degli enti in «Cataloghi»; collaudo T-66.1 sul PC, unita con la #290 (`d8e5bb6`, 14/12) | 32 |
| US-516 Done: collaudo T-67.1 … T-67.5 sul PC (14/12), unita con la #291 (`1a8afce`, V72); decisioni del PO del 14/12: si trascrive anche da una società cancellata e si propone anche l'unica società con lo stesso nome in un altro comune; l'importazione in produzione dopo il deploy | 27 |
| Senza punti: deploy `dae118d` (14/12): la partita IVA dal Registro Imprese in produzione (V72) e il testo degli enti; importazione: 1.338 trascritte (270 da società cancellate), 1.235 da valutare | 27 |
| US-1313 Done: collaudo T-68.1 … T-68.4 sul PC (15/12), con due passi coperti dalle prove automatiche (decisione del PO), unita con la #294 (`a0bb9cd`, nessuna migrazione); l'azzeramento in produzione dopo il deploy, nella data scelta dal PO | 22 |
| US-1410 Done: collaudo T-69.1 … T-69.3 sul PC (15/12), unita con la #296 (`8ceb15c`, V73); durante il collaudo l'utente finto è diventato «Sara Demo»; in produzione, con il deploy, lo script che aggiunge il ruolo a Keycloak | 19 |
| US-1411 Done: collaudo T-70.1 … T-70.4 sul PC (17/12), unita con la #298 (`1b8745d`, nessuna migrazione); le regole di conteggio confermate dal PO il 17/12 | 14 |
| US-1412 Done: collaudo T-71.1 … T-71.3 sul PC (17/12) e di T-71.4 l'approvazione della mansione; la chiusura della presa in carico coperta dalle prove automatiche (decisione del PO); unita con la #300 (`59a1b9a`, nessuna migrazione); nel collaudo il PO ha chiesto «Dal» prima di «Al» | 9 |
| US-1409 Done: collaudo T-72.1 … T-72.8 sul PC (21/12), con T-72.6 segnata come fatta dal PO senza traccia nel DB del collaudo; unita con la #302 (`bd4f51e`, V74) | 4 |
| US-1311 Done: collaudo T-73.1 sul PC (21/12), unita con la #308 (`f0e0018`, nessuna migrazione); T-73.2 e T-73.3 dopo il deploy, con gli account di UptimeRobot e Healthchecks.io creati dal PO | 1 |
| Senza punti: Keycloak 26.8.4 ovunque e Mailpit v1.35.1, unita con la #309 (`101471d`, 22/12) al posto delle due PR di Dependabot che il controllo EN-6 fermava | 1 |
| US-1301 da 1 a 2 punti (PO, 22/12): l'apertura senza rete si corregge nella storia | 2 |
| US-1301 Done: collaudo T-74.1 sul PC (23/12), fatta dal PO e prima dal team con Playwright; unita con la #311 (`72577b1`, nessuna migrazione), con la correzione del precache del service worker; T-10.1 sul telefono dopo il deploy (PO, 23/12) | 0 |
