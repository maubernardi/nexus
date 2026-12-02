# Sprint 22 — Review, retrospettiva e planning

**Sprint:** 2 – 4 dicembre 2026, iniziato il pomeriggio del 01/12 e finito la mattina del 02/12 · **Review:**
02/12/2026 · **Partecipanti:** Mauro Bernardi (Product Owner), team di sviluppo (Claude Code) · **Produzione:**
https://portalenexus.it, versione `e6a3144`, ancora pre-produzione · **Collaudo:**
[docs/test/collaudo.md](../../test/collaudo.md): tutte le prove dello sprint riuscite (T-47 … T-52, 30 prove).

> Documento unico e asincrono: review (§1–§6), retrospettiva (§7), decisioni da prendere (§8) e proposta per lo
> Sprint 23 (§9). Le decisioni di §8 le hai prese il 02/12. Le storie sono chiuse e le change archiviate nelle PR di
> chiusura (#239, #241, #243, #245, #247, #249).

---

## 1. Sintesi

| | |
|---|---|
| **Obiettivo dello sprint** | Ogni beneficiario si riconosce dal codice fiscale, ogni progetto dice se fa tutoraggio e con quali incontri, e ognuno trova nella Home le funzioni dei suoi ruoli. |
| **Esito** | ✅ **Raggiunto.** Le sei storie sono in produzione dal 02/12, con un solo deploy alla fine. |
| **Impegno / completato** | 22 punti al planning; completati **22** (6 storie su 6) |
| **Extra** | Il documento della conservazione dei dati per il registro dei trattamenti; le due vulnerabilità segnalate da GitHub nelle librerie di sviluppo del frontend (#250, aperta) |
| **Velocity** | Sprint 1: 21 · 2: 25 · 3: 21 · 4: 24 · 5: 21 · 6: 20 · 7: 31 · 8: 23 · 9: 25 · 10: 22 · 11: 15 · 12: 21 · 13: 22 · 14: 29 · 15: 27 · 16: 18 · 17: 29 · 18: 23 · 19: 10 · 20: 8 · 21: 11 · 22: **22** · media 21,3 |
| **PR unite** | 13: #237 (review dello Sprint 21), #238 (US-207), #239, #240 (US-1401), #241, #242 (US-1402), #243, #244 (US-1314), #245, #246 (US-119), #247, #248 (US-1315), #249 (le chiusure). Aperte: #250 (vulnerabilità) e questa |
| **Migrazioni del database** | 4: **V60** (codice fiscale), **V61** (funzionalità del progetto), **V62** (tipologie di incontro), **V63** (ruolo nell'audit). La prossima è **V64** |
| **Deploy** | 1: `e6a3144` (02/12), con tutte e sei le storie e le quattro migrazioni |
| **CI** | Verde in tutte le PR unite. Una sola volta rossa, per il limite di richieste di Maven Central (429), su un commit di soli documenti di US-119: verde al commit dopo |

## 2. Cosa è stato consegnato

| ID | Storia | Punti | PR | In una frase |
|---|---|---|---|---|
| US-207 | Codice fiscale del beneficiario | 5 | [#238](https://github.com/maubernardi/nexus/pull/238), [#239](https://github.com/maubernardi/nexus/pull/239) | Ogni beneficiario ha il suo codice fiscale, controllato e unico: due schede non possono avere lo stesso. |
| US-1401 | Tutoraggio e segnalazioni come funzionalità del progetto | 3 | [#240](https://github.com/maubernardi/nexus/pull/240), [#241](https://github.com/maubernardi/nexus/pull/241) | Ogni progetto dice se fa segnalazioni e tutoraggio; un progetto con le segnalazioni spente non ne riceve. |
| US-1402 | Tipologie di incontro per progetto | 3 | [#242](https://github.com/maubernardi/nexus/pull/242), [#243](https://github.com/maubernardi/nexus/pull/243) | Il catalogo delle tipologie di incontro e, per ogni progetto con il tutoraggio, quelle che usa; «Pregresso» c'è sempre. |
| US-1314 | Conservazione per 10 anni dall'ultimo incontro o dall'ultima segnalazione | 3 | [#244](https://github.com/maubernardi/nexus/pull/244), [#245](https://github.com/maubernardi/nexus/pull/245) | I dati si conservano 10 anni dall'ultima attività sulle segnalazioni; la sola modifica della scheda non conta. |
| US-119 | Il ruolo con cui si è agito, nello storico | 3 | [#246](https://github.com/maubernardi/nexus/pull/246), [#247](https://github.com/maubernardi/nexus/pull/247) | Nella cronologia della segnalazione e nello storico dell'azienda, accanto al nome, il ruolo con cui la persona ha agito. |
| US-1315 | Home con le funzioni principali di ogni ruolo | 5 | [#248](https://github.com/maubernardi/nexus/pull/248), [#249](https://github.com/maubernardi/nexus/pull/249) | In cima alla Home i grandi pulsanti delle funzioni principali di ogni ruolo, con i numeri di quello che c'è da fare. |

## 3. Cosa vedi in produzione

Le sei storie le hai collaudate sul PC, prima di ogni merge. Sono in produzione dal deploy del 02/12.

- **T-47** codice fiscale del beneficiario. ✅
- **T-48** segnalazioni e tutoraggio come funzionalità del progetto. ✅
- **T-49** tipologie di incontro per progetto. ✅
- **T-50** conservazione per 10 anni. ✅
- **T-51** il ruolo nello storico. ✅
- **T-52** la Home con le funzioni principali. ✅

Da sapere:
- In produzione **tutti i progetti hanno il tutoraggio spento** e le segnalazioni accese, come prima. Il tutoraggio lo
  accendi in «Cataloghi», sezione «Funzionalità dei progetti», quando servirà (con US-1403).
- Tra le tipologie di incontro c'è solo «Pregresso»: gli esempi (A3, B3, B4…) sono solo nei dati finti. Le tipologie
  vere le aggiungi in «Cataloghi».
- Il controllo della conservazione usa i 10 anni da stanotte.
- Gli eventi registrati prima del deploy restano nello storico con il solo nome, senza ruolo.

Le prove sono 242, e ne sono spuntate 138.

## 4. Qualità

| | Fine Sprint 21 | Fine Sprint 22 |
|---|---|---|
| Backend – unit | 259 | 263 |
| Backend – integrazione (PostgreSQL e Keycloak veri) | 656 | 693 |
| Frontend – componenti (tutti con controllo axe) | 415 | 433 |
| Prove da capo a fondo nella CI, a ogni PR | backup e ripristino, aggiornamento di PostgreSQL, ambiente di collaudo, profilo utente di Keycloak | uguali |

Da segnalare:
- **Il ruolo nell'audit si scrive da solo**: lo calcola un unico punto (`ActingRoles`) dai ruoli dell'utente ammessi
  dall'endpoint. Un'API nuova registra il ruolo giusto senza codice in più; il database accetta solo ruoli noti
  (`ck_*_actor_roles`).
- **Una sola regola dell'«ultima attività»**: la stessa query decide chi segnare da anonimizzare e chi non lo è più.
  Un test prova il passaggio dai 2 ai 10 anni: chi era segnato e non è fermo da 10 anni perde il segno.
- **Codice fiscale nel database**: formato e unicità sono vincoli con il loro nome (`ck_beneficiary_fiscal_code`,
  `uq_beneficiary_fiscal_code`), provati come gli altri.
- **La Home con più ruoli**: un test controlla che ogni funzione compaia una volta sola; axe controlla la Home di ogni
  ruolo e quella di Tutor e Operatore insieme.

## 5. Decisioni prese durante lo sprint

- **Motivo dei 10 anni** (01/12): «cautelativo: occorre poter risalire all'indietro ai dati per un po' di tempo; per ora
  10 anni, poi vediamo se ridurlo». È in `docs/security/conservazione-dati.md`, per il registro dei trattamenti.
- **Il passo T-51.2** (02/12): «escludi un'azienda» non si capiva; l'ho riscritto con i pulsanti da premere (§7, A57).
- **Un solo deploy alla fine** (02/12): le sei storie insieme, dopo l'ultimo merge.
- **Le vulnerabilità di GitHub** (02/12): corrette in una PR a parte, la #250.
- **Nessun promemoria sui tuoi ruoli** (02/12): li gestisci tu; non li segnalo più.

Scelte fatte nelle storie, che hai visto nel collaudo:
- il codice fiscale per ora è solo quello di 16 caratteri, non quello provvisorio di 11 cifre;
- gli interruttori dei progetti e le tipologie di incontro sono in «Cataloghi», perché non c'è una pagina del singolo
  progetto;
- la Home si chiama «Home», anche nel menu; «I miei tutoraggi» arriva con US-1408, quando la pagina esisterà.

## 6. Stato del prodotto rispetto alla roadmap

- **R4 (produzione)**: restano US-1301, US-1305, US-1311 e US-1313, come nella review scorsa.
- **R5 (ruoli e tutoraggio)**: 33 punti su 59. Fatte le basi (US-117, US-118, US-119, US-207, US-1314, US-1315,
  US-1401, US-1402). Pronte: US-1403 … US-1408, il tutoraggio vero e proprio (21 punti). US-1409 (spostamento del
  tutoraggio tra Tutor) si definisce più avanti.

## 7. Retrospettiva

**Cosa ha funzionato**
- **22 punti in un giorno e mezzo**, sei storie, ognuna collaudata sul PC prima del merge.
- **Due PR alla volta senza conflitti**: la chiusura di una storia e la storia successiva, controllate con
  `git merge-tree` prima di consegnarle.
- **Un deploy con quattro migrazioni**, liscio, con i controlli dall'esterno subito dopo.
- **Nessuna ricaduta** negli errori della review scorsa (A53 … A56): niente push incompleti, script dimenticati,
  scenari rinominati o date dei test sbagliate.

**Cosa non ha funzionato**
- **Un passo del collaudo poco chiaro** (T-51.2): «escludi un'azienda» era il nome della funzione, non quello che vedi
  sullo schermo. Hai dovuto chiedere; l'ho riscritto con «Dettagli» → «Escludi questa azienda» → «Conferma esclusione».
- **Un test dei vincoli scritto male** (US-119): dopo una violazione PostgreSQL annulla la transazione, e il controllo
  successivo nello stesso test falliva. L'ho diviso in tre test.
- **Test legati alla vecchia regola dei 2 anni** (US-1314): due classi di test (`BeneficiaryCareIT`,
  `BeneficiaryCvIT`) invecchiavano solo la scheda. Le ho aggiornate alla regola nuova.

**Azioni**

| # | Azione | Chi |
|---|---|---|
| A57 | Ogni passo del collaudo dice cosa premere con i nomi che si vedono sullo schermo (pulsanti, campi, sezioni), non con il nome della funzione | Team |
| A58 | In `DomainConstraintsIT` una sola violazione per test: dopo un errore la transazione è annullata | Team |
| A45 … A56 | (confermate) | Team |

## 8. Da decidere

### 8.1 Chiusura dello Sprint 22
*Proposta:* Sprint 22 chiuso con velocity **22**: le sei storie sono fatte, collaudate e in produzione.

> ✅ **Deciso (PO, 02/12):** Sprint 22 chiuso con velocity 22.

### 8.2 Che cosa fare nello Sprint 23
Le storie pronte sono quelle del tutoraggio (raccolta dello Sprint 20).

| | Cosa | Punti | A favore | Contro |
|---|---|---|---|---|
| **A** | **Il tutoraggio completo**: avvio (US-1403), I miei tutoraggi (US-1408), diario degli incontri (US-1404), chiusura (US-1405), storico nella scheda del beneficiario (US-1406), segnalazione collegata (US-1407) | 21 | Chiude R5 tranne lo spostamento; il ritmo di questo sprint | Tante storie nuove insieme da collaudare |
| **B** | **Il ciclo del tutoraggio**: US-1403, US-1408, US-1404 e US-1405 | 15 | Il Tutor avvia, scrive il diario, vede i suoi tutoraggi e chiude | Storico e segnalazione collegata slittano |
| **C** | **B più l'azzeramento della pre-produzione** (US-1313) | 20 | Prepara il passaggio ai dati veri | L'azzeramento ha senso solo quando decidi la data |

*Proposta:* **A**, nell'ordine della tabella. Con il diario (US-1404) anche gli incontri contano per i 10 anni della
conservazione, come scritto in US-1314.

> ✅ **Deciso (PO, 02/12):** A, il tutoraggio completo (21 punti, §9).

### 8.3 La Home dopo il collaudo (Q18)
Avevi detto «vediamo come torna, al massimo ristrutturiamo». Va bene così o la cambiamo?

*Proposta:* tenerla così. «I miei tutoraggi» si aggiunge con US-1408; altri ritocchi con la revisione UX/UI (US-1305).

> ✅ **Deciso (PO, 02/12):** resta così.

## 9. Sprint 23

**Date:** 3 – 5 dicembre 2026. **Obiettivo:** *il Tutor avvia un tutoraggio, ne scrive il diario degli incontri, lo
chiude, e lo ritrova nei suoi tutoraggi e nella scheda del beneficiario.*

| Ordine | ID | Storia | Punti |
|---|---|---|---|
| 1 | US-1403 | Avvio del tutoraggio | 5 |
| 2 | US-1408 | I miei tutoraggi | 3 |
| 3 | US-1404 | Diario degli incontri | 5 |
| 4 | US-1405 | Chiusura del tutoraggio | 2 |
| 5 | US-1406 | Storico dei tutoraggi nella scheda del beneficiario | 3 |
| 6 | US-1407 | Segnalazione collegata al tutoraggio | 3 |
| | | **Totale** | **21** |

Prima l'avvio e l'elenco, così il pulsante «I miei tutoraggi» entra subito nella Home; poi diario, chiusura, storico e
segnalazione collegata. Migrazioni previste da **V64**; i numeri si fissano quando le PR arrivano su `main`. Dettagli
in [sprint-23](sprint-23.md).

## 10. Azioni a carico del PO

- [x] Unire le PR dello sprint, fino alla #249 (02/12).
- [x] Chiedere il deploy (02/12): fatto, `e6a3144`.
- [ ] Unire la #250 (vulnerabilità di `glob` e `minimatch`).
- [x] Decidere i punti §8.1 … §8.3 (02/12).
- [ ] Unire questa PR dopo le decisioni.
- [ ] I 10 anni della conservazione nel registro dei trattamenti, da rivedere con il DPO della cooperativa.
- [ ] (dagli sprint precedenti) Gli account degli utenti, dopo l'azzeramento; il blocco dello schermo dei PC del Call
  Center; i 30 giorni dei backup nel registro dei trattamenti; la prova T-10.1 della PWA sullo smartphone.
