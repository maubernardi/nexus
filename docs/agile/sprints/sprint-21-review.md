# Sprint 21 — Review, retrospettiva e planning

**Sprint:** 1 – 3 dicembre 2026, iniziato la sera del 30/11 e finito nella notte del 01/12 · **Review:** 01/12/2026 ·
**Partecipanti:** Mauro Bernardi (Product Owner), team di sviluppo (Claude Code) · **Produzione:**
https://portalenexus.it, versione `81f28de`, ancora pre-produzione · **Collaudo:**
[docs/test/collaudo.md](../../test/collaudo.md): tutte le prove dello sprint riuscite (T-45 e T-46, 9 prove).

> Documento unico e asincrono: review (§1–§6), retrospettiva (§7), decisioni da prendere (§8) e proposta per lo
> Sprint 22 (§9). Le decisioni di §8 le hai prese il 01/12. Le storie sono chiuse e le change archiviate nelle PR di
> chiusura (#234, #236).

---

## 1. Sintesi

| | |
|---|---|
| **Obiettivo dello sprint** | Una persona può avere più ruoli insieme, e l'Admin serve solo all'amministrazione. |
| **Esito** | ✅ **Raggiunto.** Le due storie sono in produzione dal 01/12. In più, la correzione che hai chiesto: «Inserisci segnalazione» dopo la registrazione del beneficiario. |
| **Impegno / completato** | 11 punti al planning; completati **11** (2 storie su 2) |
| **Extra** | Menu a tendina oltre 5 voci (sconfinava già quello del Tutor coordinatore); test che controlla tutte le API; test corretto che sbagliava tra mezzanotte e l'una |
| **Velocity** | Sprint 1: 21 · 2: 25 · 3: 21 · 4: 24 · 5: 21 · 6: 20 · 7: 31 · 8: 23 · 9: 25 · 10: 22 · 11: 15 · 12: 21 · 13: 22 · 14: 29 · 15: 27 · 16: 18 · 17: 29 · 18: 23 · 19: 10 · 20: 8 · 21: **11** · media 21,2 |
| **PR unite** | 5: #232 (review dello Sprint 20), #233 (US-117), #234 (chiusura US-117), #235 (US-118), #236 (chiusura US-118). Aperte: questa |
| **Migrazioni del database** | 1: **V59** (ruoli dell'utente in un array). La prossima è **V60** |
| **Deploy** | 2: `dfe398e` (30/11, US-117 con V59), `81f28de` (01/12, US-118) |
| **CI** | Verde in tutte le PR unite, dopo due correzioni: lo script di prova del collaudo (#233) e il test delle date (#235) |

## 2. Cosa è stato consegnato

| ID | Storia | Punti | PR | In una frase |
|---|---|---|---|---|
| US-117 | Più ruoli per lo stesso utente | 8 | [#233](https://github.com/maubernardi/nexus/pull/233), [#234](https://github.com/maubernardi/nexus/pull/234) | L'Admin spunta uno o più ruoli. Chi ne ha più d'uno vede in un menu unico le funzioni di tutti, e un Operatore che è anche Tutor lavora anche le proprie segnalazioni. |
| US-118 | L'Admin solo per l'amministrazione | 3 | [#235](https://github.com/maubernardi/nexus/pull/235), [#236](https://github.com/maubernardi/nexus/pull/236) | L'Admin tiene l'amministrazione e consulta le segnalazioni in sola lettura; il lavoro del Call Center chiede il ruolo Operatore. |

## 3. Cosa vedi in produzione

Le due storie le hai collaudate sul PC. In produzione l'unico Admin sei tu: per lavorare la coda ti serve anche il ruolo
Operatore, che ti aggiungi da «Accesso e ruoli» (§10).

- **T-45** più ruoli per lo stesso utente, sul PC. ✅
- **T-46** l'Admin solo per l'amministrazione, e «Inserisci segnalazione», sul PC. ✅

Le prove sono 212, e ne sono spuntate 108.

## 4. Qualità

| | Fine Sprint 20 | Fine Sprint 21 |
|---|---|---|
| Backend – unit | 258 | 259 |
| Backend – integrazione (PostgreSQL e Keycloak veri) | 646 | 656 |
| Frontend – componenti (tutti con controllo axe) | 399 | 415 |
| Prove da capo a fondo nella CI, a ogni PR | backup e ripristino, aggiornamento di PostgreSQL, ambiente di collaudo, profilo utente di Keycloak | uguali |

Da segnalare:
- **Un controllo su tutte le API** (`AdminNotCallCenterTest`): nessuna può restare riservata a «Call Center e Admin»,
  tranne l'elenco dei progetti usato nei filtri. Una API nuova deve scegliere.
- **Il vincolo dei ruoli nel database** (`ck_app_user_roles`): da 1 a 3 ruoli noti e senza ripetizioni, scritto senza
  funzioni. La migrazione V59 ha il suo test con i dati di prima.
- **Un test che sbagliava di notte**: tra mezzanotte e l'una italiane la CI (in UTC) è ancora al giorno prima. L'ho
  riprodotto in locale e corretto; la regola è nella memoria per i test nuovi.

## 5. Decisioni prese durante lo sprint

- **R1–R5** (30/11): l'Admin è solo amministrazione; un Operatore che è anche Tutor lavora le proprie segnalazioni; menu
  unico; il ruolo Tutor resta con segnalazioni aperte; nell'audit il ruolo con cui si è agito (US-119).
- **Admin su se stesso** (30/11): non si toglie il ruolo Admin; resta sempre almeno un Admin attivo; può aggiungersi o
  togliersi gli altri ruoli.
- **Correzione del pulsante** (30/11): «Inserisci segnalazione» al posto di «Segnala questo beneficiario», fatta con
  US-118.
- **Migrazione di US-118**: nessuno script; l'unico Admin, il PO, si aggiunge il ruolo Operatore dall'app.

## 6. Stato del prodotto rispetto alla roadmap

- **R4 (produzione)**: restano US-1301, US-1305, US-1311 e US-1313, come nella review scorsa.
- **R5 (ruoli e tutoraggio)**: 11 punti su 59, US-117 e US-118 fatte. Pronte: US-119, US-207, US-1314, US-1401…US-1406 e
  US-1408. In attesa di una tua risposta: US-1315 (Home, Q18) e US-1407 (Q21); US-1409 (spostamento del tutoraggio) si
  definisce più avanti.

## 7. Retrospettiva

**Cosa ha funzionato**
- **Due storie in una sera e una notte**, con il collaudo sul PC prima di ogni merge e due deploy.
- **Misurare prima di dire «fatto»**: misurando l'intestazione ho trovato lo sconfinamento del menu del Tutor
  coordinatore, che c'era da sprint.
- **Controlli che durano**: il test su tutte le API e quello del vincolo dei ruoli proteggono anche le storie future.

**Cosa non ha funzionato**
- **Un push incompleto** (US-117): `git add` si è fermato su un file già cancellato e il commit, separato da `;`, è
  partito con un solo file. L'ho rifatto su un branch nuovo, prima di aprire la PR.
- **Uno script di prova dimenticato**: cambiando l'API dei ruoli non ho cercato i chiamanti fuori da backend e frontend.
  Lo script del collaudo nella CI creava ancora gli utenti con `role`, e la CI è diventata rossa.
- **Uno scenario rinominato nella spec**: l'archiviazione di OpenSpec si è fermata, perché lo strumento non vuole
  perdere gli scenari dei requisiti modificati.
- **L'estensione di Chrome si è bloccata di nuovo**: ho usato Chrome senza finestra, che funziona ma è più lento.

**Azioni**

| # | Azione | Chi |
|---|---|---|
| A53 | `git add`, `commit` e `push` sempre concatenati con `&&`, senza ripassare a `git add` i file già cancellati; prima del push guardo `git show --stat` | Team |
| A54 | Quando cambia un'API cerco i chiamanti anche in `tools/` e `infra/` (script della CI, del collaudo e del deploy) | Team |
| A55 | Nelle spec modificate gli scenari esistenti tengono il nome; se cambia il contenuto, cambia il testo | Team |
| A56 | Nei test le date «di oggi» si calcolano con l'ora italiana (`TimeConfig.ZONE`), come il servizio | Team |
| A45 … A52 | (confermate) | Team |

## 8. Da decidere

### 8.1 Chiusura dello Sprint 21
*Proposta:* Sprint 21 chiuso con velocity **11**: le due storie sono fatte, collaudate e in produzione.

> ✅ **Deciso (PO, 01/12):** Sprint 21 chiuso con velocity 11.

### 8.2 Che cosa fare nello Sprint 22
Le storie pronte vengono tutte dalla raccolta dello Sprint 20.

| | Cosa | Punti | A favore | Contro |
|---|---|---|---|---|
| **A** | **Le basi del tutoraggio**: codice fiscale (US-207), funzionalità per progetto (US-1401), tipologie di incontro (US-1402) | 11 | Apre la strada al tutoraggio; nello sprint dopo si avvia il primo | Nessuna funzione nuova per il Tutor finché non arriva l'avvio |
| **B** | **A più la conservazione a 10 anni** (US-1314) | 14 | Chiude anche la regola della privacy | Più dei punti degli ultimi sprint |
| **C** | **Il ruolo nello storico** (US-119), la conservazione (US-1314) e il codice fiscale (US-207) | 11 | Completa i ruoli | Il tutoraggio slitta di uno sprint |

*Proposta:* **A**, e US-1314 se avanza tempo.

> ✅ **Deciso (PO, 01/12):** «Spingiamoci avanti, mettiamoci dentro tutte le cose»: A, B e C insieme, più la Home
> (US-1315), ora pronta con la conferma di Q18 (§8.3). Sono 22 punti, il ritmo dei primi sprint (§9).

### 8.3 La Home con i pulsanti principali (Q18)
L'elenco per ruolo della review scorsa (§8.3) è in US-1315. Lo confermi o lo cambi?

> ✅ **Deciso (PO, 01/12):** confermato: «vediamo come torna, al massimo ristrutturiamo». US-1315 è pronta.

### 8.4 Segnalazione per un beneficiario in tutoraggio con un altro Tutor (Q21)
*Proposta:* no, come in Q15. L'avviso dice il progetto se è un altro progetto, il Tutor se è lo stesso.

> ✅ **Deciso (PO, 01/12):** come la proposta. US-1407 è pronta.

## 9. Sprint 22

**Date:** 2 – 4 dicembre 2026. **Obiettivo:** *ogni beneficiario si riconosce dal codice fiscale, ogni progetto dice se
fa tutoraggio e con quali incontri, e ognuno trova nella Home le funzioni dei suoi ruoli.*

| Ordine | ID | Storia | Punti |
|---|---|---|---|
| 1 | US-207 | Codice fiscale del beneficiario | 5 |
| 2 | US-1401 | Tutoraggio e segnalazioni come funzionalità del progetto | 3 |
| 3 | US-1402 | Tipologie di incontro per progetto | 3 |
| 4 | US-1314 | Conservazione per 10 anni dall'ultimo incontro o dall'ultima segnalazione | 3 |
| 5 | US-119 | Il ruolo con cui si è agito, nello storico | 3 |
| 6 | US-1315 | Home con le funzioni principali di ogni ruolo | 5 |
| | | **Totale** | **22** |

Prima le basi del tutoraggio, poi la conservazione (che conta anche gli incontri), il ruolo nello storico e la Home.
Migrazioni previste: **V60** (codice fiscale), **V61** (funzionalità del progetto), **V62** (tipologie di incontro),
**V63** (ruolo nell'audit); i numeri si fissano quando le PR arrivano su `main`. Dettagli in [sprint-22](sprint-22.md).

## 10. Azioni a carico del PO

- [ ] Se non l'hai già fatto: aggiungerti il ruolo Operatore Call Center da «Accesso e ruoli», poi uscire e rientrare.
- [x] Unire la #236 (chiusura di US-118) (01/12).
- [x] Decidere i punti §8.1 … §8.4 (01/12).
- [ ] Unire questa PR dopo le decisioni.
- [ ] (dagli sprint precedenti) Gli account degli utenti, dopo l'azzeramento; il blocco dello schermo dei PC del Call
  Center; i 30 giorni dei backup nel registro dei trattamenti; la prova T-10.1 della PWA sullo smartphone.
