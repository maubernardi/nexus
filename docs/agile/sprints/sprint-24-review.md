# Sprint 24 — Review, retrospettiva e planning

**Sprint:** 10 – 12 dicembre 2026, iniziato il 10/12 e finito il 13/12, un giorno dopo · **Review:** 13/12/2026 ·
**Partecipanti:** Mauro Bernardi (Product Owner), team di sviluppo (Claude Code) · **Produzione:**
https://portalenexus.it, versione `9291066` (09/12), ancora pre-produzione e ancora senza la presa in carico ·
**Collaudo:** [docs/test/collaudo.md](../../test/collaudo.md): tutte le prove dello sprint riuscite sul PC (T-60 …
T-65, 27 prove).

> Documento unico e asincrono: review (§1–§6), retrospettiva (§7), decisioni da prendere (§8) e proposta per lo
> Sprint 25 (§9). Le storie sono chiuse e le change archiviate nelle PR di chiusura (#275, #277, #279, #283, #285).

---

## 1. Sintesi

| | |
|---|---|
| **Obiettivo dello sprint** | Ogni beneficiario nasce dal censimento già preso in carico da un Tutor, e diario e segnalazioni partono dalla presa in carico. |
| **Esito** | ✅ **Raggiunto.** Le cinque storie sono fatte e collaudate sul PC; in produzione arrivano con il prossimo deploy (§8.3). |
| **Impegno / completato** | 23 punti al planning; completati **23** (5 storie su 5) |
| **Extra** | Due difetti trovati dalla prova in Chrome di US-208 e corretti senza punti: il focus sul titolo della scheda e l'ente per chi è in carico senza ente (#282); la partita IVA dal Registro Imprese, US-516, scritta nel backlog (#280) |
| **Velocity** | Sprint 1: 21 · 2: 25 · 3: 21 · 4: 24 · 5: 21 · 6: 20 · 7: 31 · 8: 23 · 9: 25 · 10: 22 · 11: 15 · 12: 21 · 13: 22 · 14: 29 · 15: 27 · 16: 18 · 17: 29 · 18: 23 · 19: 10 · 20: 8 · 21: 11 · 22: 22 · 23: 21 · 24: **23** · media 21,3 |
| **PR unite** | 14: #272 e #273 (review dello Sprint 23 e planning), #274, #276, #278, #281, #284 (le storie), #282 (le correzioni), #280 (US-516 nel backlog), #275, #277, #279, #283, #285 (le chiusure). Nessuna di Dependabot. Aperta: questa |
| **Migrazioni del database** | 3: **V69** (presa in carico in tutti i progetti, con o senza diario), **V70** (le segnalazioni aperte collegate a una presa in carico), **V71** (censimento: i dati della persona nella scheda del beneficiario). La prossima è **V72** |
| **Deploy** | Nessuno durante lo sprint: la produzione è a `9291066` (09/12, fino a V68). Le tre migrazioni vanno insieme al prossimo deploy (§8.3) |
| **CI** | Verde in tutte le PR. Nessun guasto venuto da fuori; due run annullati perché superati da un push successivo sullo stesso branch. Il controllo giornaliero dei backup e il controllo del sito sempre verdi |

## 2. Cosa è stato consegnato

| ID | Storia | Punti | PR | In una frase |
|---|---|---|---|---|
| US-406 | «Acquisizione» per il Call Center | 2 | [#274](https://github.com/maubernardi/nexus/pull/274), [#275](https://github.com/maubernardi/nexus/pull/275) | Nei testi del Call Center «presa in carico» diventa «acquisizione»: «Acquisisci», «Acquisiscila tu», lo stato «Acquisita» della richiesta di contatto. |
| US-1413 | La presa in carico in tutti i progetti | 5 | [#276](https://github.com/maubernardi/nexus/pull/276), [#277](https://github.com/maubernardi/nexus/pull/277) | Il Tutor prende in carico un beneficiario in ogni suo progetto attivo, con l'ente obbligatorio; il diario c'è dove il tutoraggio è acceso, anche per le prese in carico già aperte. |
| US-1414 | Le segnalazioni partono dalla presa in carico | 5 | [#278](https://github.com/maubernardi/nexus/pull/278), [#279](https://github.com/maubernardi/nexus/pull/279) | Solo il Tutor della presa in carico aperta inserisce la segnalazione, nel progetto della presa in carico, e la segnalazione resta collegata. |
| US-208 | Censimento del beneficiario, con la presa in carico | 8 | [#281](https://github.com/maubernardi/nexus/pull/281), [#283](https://github.com/maubernardi/nexus/pull/283) | Si parte dal codice fiscale; il beneficiario nasce in carico a chi lo censisce, e tutti i dati della persona stanno nella sua scheda. |
| US-209 | Dati obbligatori quando servono | 3 | [#284](https://github.com/maubernardi/nexus/pull/284), [#285](https://github.com/maubernardi/nexus/pull/285) | Per inserire la segnalazione servono zona di residenza e mezzo di trasporto abituale; se mancano, NEXUS li elenca e porta alla scheda. |
| — | Focus ed ente durante la presa in carico (senza punti) | — | [#282](https://github.com/maubernardi/nexus/pull/282), [#283](https://github.com/maubernardi/nexus/pull/283) | Il focus va sul titolo della scheda quando i dati arrivano; chi è in carico senza ente lo sceglie salvando la scheda. |
| — | Partita IVA dal Registro Imprese (solo backlog) | — | [#280](https://github.com/maubernardi/nexus/pull/280) | US-516, Ready, 5 punti: le partite IVA delle aziende arrivate da Access, cercate nei dati gratuiti del Registro Imprese. |

## 3. Cosa vedrai in produzione

Le cinque storie e le correzioni le hai collaudate sul PC, prima di ogni merge. In produzione arrivano con il prossimo
deploy.

- **T-60** l'acquisizione del Call Center. ✅
- **T-61** la presa in carico in tutti i progetti. ✅
- **T-62** le segnalazioni dalla presa in carico. ✅
- **T-63** il censimento del beneficiario. ✅
- **T-64** il focus sulla scheda e l'ente durante la presa in carico. ✅
- **T-65** i dati per la segnalazione. ✅

Da sapere, per dopo il deploy:
- **I tutoraggi diventano prese in carico**, con il loro diario (V69). Da quel momento ogni Tutor prende in carico nei
  suoi progetti attivi; il diario c'è solo dove il tutoraggio è acceso in «Cataloghi», sezione «Funzionalità dei
  progetti».
- **Le segnalazioni aperte ricevono la loro presa in carico** (V70):
  - se il loro Tutor ha già in carico il beneficiario nello stesso progetto, si collegano a quella;
  - se nessuno lo ha in carico, ricevono una presa in carico nuova, con il Tutor, il progetto e il giorno della
    segnalazione;
  - negli altri casi (in carico a un altro Tutor o in un altro progetto) restano come sono.

  Le prese in carico nuove non hanno l'ente: il Tutor lo sceglie quando modifica la scheda (T-64.2).
- **I dati della persona passano nella scheda del beneficiario** (V71): data e luogo di nascita e residenza, finora
  nella scheda del tirocinio. Per ogni dato si prende quello della scheda del tirocinio più recente che lo ha, se la
  scheda del beneficiario non lo ha già.
- **Per prendere in carico serve l'ente**: conviene controllare in «Cataloghi», sezione «Enti di presa in carico», che
  ci siano tutti gli enti veri.
- **Per inserire una segnalazione** servono la presa in carico, la zona di residenza e il mezzo di trasporto abituale.

Le prove sono 310, e ne sono spuntate 206.

## 4. Qualità

| | Fine Sprint 23 | Fine Sprint 24 |
|---|---|---|
| Backend – unit | 264 | 276 |
| Backend – integrazione (PostgreSQL e Keycloak veri) | 760 | 792 |
| Frontend – componenti (tutti con controllo axe) | 473 | 498 |
| Prove da capo a fondo nella CI, a ogni PR | backup e ripristino, aggiornamento di PostgreSQL, ambiente di collaudo, profilo utente di Keycloak; il backup anche con le chiavi post-quantistiche | uguali |

Da segnalare:
- **Le migrazioni trasformano i dati e sono solo additive** (A16): le colonne della scheda del tirocinio svuotate da
  V71 restano, vuote, così la versione precedente riparte sullo stesso schema; si tolgono dopo il passaggio in
  produzione.
- **La regola dei dati per la segnalazione è in un posto solo** (`ReferralDataRules`): il server rifiuta la
  segnalazione senza zona o mezzo di trasporto, il modulo lo dice prima. Una candidatura rifiutata non blocca
  l'annuncio.
- **Il focus dopo il caricamento** (WCAG 2.4.3, #282): nelle pagine che mostrano il titolo solo dopo aver caricato i
  dati, il focus ci va appena il titolo compare. Prima restava sulla pagina.
- **La prova in Chrome senza l'estensione**: dal 12/12 l'estensione di Chrome non è utilizzabile. Le prove (axe, 390
  px, tema chiaro e scuro) le faccio con Chrome senza finestra, guidato da uno script, sull'ambiente di collaudo vero.

## 5. Decisioni prese durante lo sprint

- **L'ente è obbligatorio per la presa in carico** e il Call Center «acquisisce» (10/12, conferma del planning).
- **Le parole della presa in carico** (10/12, collaudo T-61): «I miei beneficiari in carico», «N beneficiari in
  carico», «Torna alla Home» nelle pagine che si aprono dalla Home e dal menu.
- **Le funzionalità accese valgono anche per il pregresso** (10/12): accendendo il tutoraggio, il diario arriva anche
  alle prese in carico già aperte. Spegnendolo, quelle aperte lo tengono.
- **Il codice fiscale mancante si chiede in «Prendi in carico»** (10/12), fatto con US-208. L'anonimizzazione resta a
  chi ha registrato il beneficiario e all'ADMIN.
- **Il censimento parte dal codice fiscale** (11/12). Zona, patente, mezzo proprio e L. 68/99 sono facoltativi già con
  US-208.
- **La partita IVA dal Registro Imprese** (11/12, US-516): l'abbinamento esatto si trascrive in automatico, gli altri
  si valutano a mano.
- **Per la segnalazione servono solo zona e mezzo di trasporto abituale** (13/12): «Non è obbligatoria la patente, ma
  come si muove».

## 6. Stato del prodotto rispetto alla roadmap

- **R4 (produzione)**: restano US-1301 (1), US-1305 (8), US-1311 (3) e US-1313 (5): 17 punti, come nella review
  scorsa.
- **R5 (ruoli, tutoraggio e presa in carico)**: 77 punti su 95. Presa in carico e censimento sono completi. Restano lo
  spostamento della presa in carico (US-1409, 5 punti) e il Supervisore con i report (US-1410, US-1411, US-1412, 13
  punti): 18 punti, tutti Ready.
- **Fuori dalle release**: US-516, la partita IVA dal Registro Imprese (5 punti), Ready.

## 7. Retrospettiva

**Cosa ha funzionato**
- **23 punti, cinque storie**, ognuna collaudata sul PC prima del merge, con l'ambiente di collaudo locale.
- **La domanda sulla patente prima del codice**: è arrivata prima di scrivere US-209, e la storia è partita già
  giusta, senza lavoro da rifare.
- **Le migrazioni che trasformano i dati** (V69 … V71) provate sui dati finti del collaudo prima del merge, con il
  risultato visibile nelle prove.
- **La prova in Chrome prima del collaudo** ha trovato due difetti che c'erano già su `main` (#282), corretti e
  collaudati prima della storia successiva.
- **Le chiusure in PR separate**, con la storia successiva in parallelo: nessuna PR impilata, nessun conflitto.

**Cosa non ha funzionato**
- **Un'informazione sbagliata sui dati finti**: ti avevo scritto che cinque beneficiari del collaudo non avevano il
  mezzo di trasporto. Non era vero: li hanno tutti. Non l'avevo controllato prima di scriverlo.
- **I dati creati da V70 non provati sulle schermate**: le prese in carico nate dalle segnalazioni non hanno l'ente, e
  salvare la scheda di quei beneficiari dava un errore. È emerso solo dopo, con la prova in Chrome di US-208 (#282).
- **Lo sprint è finito un giorno dopo** (13/12): 23 punti, sopra la media, con US-208 da 8 punti e la correzione #282.

**Azioni**

| # | Azione | Chi |
|---|---|---|
| A61 | Un fatto sui dati (finti, del collaudo o di produzione) lo scrivo al PO solo dopo averlo controllato con una query o nel file, e dico dove | Team |
| A62 | Una migrazione che crea o sposta dati (come V70 e V71) ha nei test e nel collaudo un caso con quei dati, provato anche sulle schermate che li modificano | Team |
| A45 … A60 | (confermate) | Team |

## 8. Da decidere

### 8.1 Chiusura dello Sprint 24
*Proposta:* Sprint 24 chiuso con velocity **23**: le cinque storie sono fatte e collaudate. In produzione arrivano con
il deploy (§8.3).

> ✅ **Deciso (PO, 13/12):** Sprint 24 chiuso con velocity 23.

### 8.2 Le scelte fatte nelle storie
Le hai viste nel collaudo, ma non me le hai mai confermate esplicitamente:
- **Il progetto della segnalazione** è quello della presa in carico e non si cambia (US-1414).
- **Una scheda senza presa in carico aperta** non la modifica nessun Tutor, finché qualcuno non prende in carico il
  beneficiario (US-1414).
- **Il censimento è solo del Tutor**: Call Center e ADMIN non censiscono (US-208).
- **Con la data di nascita l'anno viene da lì** (US-208).
- **I testi**: «Censisci un beneficiario», «Censimento del beneficiario», «Beneficiario censito» (US-208);
  «Acquisisci», «Acquisiscila tu», «acquisita da te», «Acquisita» (US-406).
- **I dati per la segnalazione** (US-209):
  - valgono per le segnalazioni nuove, non per quelle già aperte;
  - il beneficiario con dati mancanti resta nel modulo, con «– dati da completare», invece di sparire dall'elenco;
  - completata la scheda, alla segnalazione si torna con «Inserisci una segnalazione», non da soli;
  - i documenti del tirocinio restano scaricabili anche con dati mancanti, da completare a mano.

*Proposta:* confermarle tutte. Quella che non va diventa una storia nuova.

> ✅ **Deciso (PO, 13/12):** confermate tutte.

### 8.3 Il deploy della presa in carico
In produzione mancano le cinque storie e le correzioni della #282, con tre migrazioni (V69 … V71).

*Proposta:* un solo deploy, subito dopo il merge di questa PR, come nello Sprint 23. Dopo il deploy vale quello che è
in §3, «Da sapere».

> ✅ **Deciso (PO, 13/12):** un solo deploy, subito dopo il merge di questa PR.

### 8.4 L'ente in «Cataloghi» parla solo di inclusione
Ora l'ente serve per ogni presa in carico, ma in «Cataloghi», sezione «Enti di presa in carico», l'introduzione dice
ancora: «Gli enti che hanno in carico i beneficiari dei tirocini di inclusione. I loro dati compaiono nella convenzione
e nel progetto personalizzato.». Nel codice resta anche l'aiuto «Serve per i tirocini di inclusione.», che non compare
più: la scheda la modifica solo il Tutor della presa in carico aperta, e lì l'ente è obbligatorio.

*Proposta:* senza punti (A50), all'inizio dello Sprint 25: l'introduzione diventa «Gli enti che hanno in carico i
beneficiari, scelti con la presa in carico. Nei tirocini di inclusione i loro dati compaiono nella convenzione e nel
progetto personalizzato.», e l'aiuto che non compare si toglie.

> ✅ **Deciso (PO, 13/12):** d'accordo, senza punti all'inizio dello Sprint 25.

### 8.5 Che cosa fare nello Sprint 25
Il planning dello Sprint 24 aveva già indicato il Supervisore e i report, lo spostamento della presa in carico e la PWA.

| | Cosa | Punti | A favore | Contro |
|---|---|---|---|---|
| **A** | **Il Supervisore e i report** (US-1410, US-1411, US-1412), **lo spostamento della presa in carico** (US-1409) e **la PWA** (US-1301) | 19 | Chiude R5; è quello che avevamo indicato al planning dello Sprint 24 | La PWA la provi tu sullo smartphone; il ruolo nuovo in produzione lo aggiunge uno script che lanci tu |
| **B** | **Il Supervisore e i report**, **la partita IVA dal Registro Imprese** (US-516) e **la PWA** | 19 | Le partite IVA delle aziende di Access senza cercarle una per una | US-1409 aspetta; per le province oltre Firenze servono altri file, che scarichi tu dal portale (CAPTCHA); l'importazione la lanci tu sul server |
| **C** | **Pronti per gli utenti veri**: avvisi (US-1311), azzeramento (US-1313), PWA (US-1301), più lo spostamento (US-1409) | 14 | Tutto quello che serve prima di dare gli account | I report aspettano; gli account di UptimeRobot e Healthchecks.io li crei tu; l'azzeramento lo lanci tu, alla data che decidi |

*Proposta:* **A**. I report contano i beneficiari presi in carico, che ora ci sono in tutti i progetti, e con lo
spostamento la presa in carico è completa.

> ✅ **Deciso (PO, 13/12):** tutto, **32 punti**, con la partita IVA (US-516) per prima: «Possiamo anche spingere un
> po' come punti». In produzione la sua importazione si lancia dopo l'azzeramento (US-1313), che svuota le aziende.
>
> 🔄 **Aggiornato (PO, 13/12)**, dopo i conteggi in sola lettura sulla produzione: l'azzeramento tiene le aziende del
> database attuale e gli utenti, quindi la partita IVA si lancia appena unita. Dettagli in [sprint-25](sprint-25.md).

## 9. Sprint 25 (proposta)

> ✅ **Pianificato (PO, 13/12)** con 32 punti e la partita IVA per prima (§8.5): il piano è in
> [sprint-25](sprint-25.md). Qui sotto resta la proposta iniziale.

**Date:** 14 – 16 dicembre 2026. **Obiettivo:** *Il Supervisore e il Coordinatore scaricano in Excel i numeri e le
statistiche dei loro progetti, e la presa in carico si sposta da un Tutor a un altro.*

| Ordine | ID | Storia | Punti |
|---|---|---|---|
| 1 | US-1410 | Il ruolo Supervisore | 3 |
| 2 | US-1411 | Report dei numeri del progetto | 5 |
| 3 | US-1412 | Statistiche sui beneficiari | 5 |
| 4 | US-1409 | Spostamento della presa in carico tra Tutor | 5 |
| 5 | US-1301 | Verifica della PWA online | 1 |
| | | **Totale** | **19** |

Prima il ruolo, poi i report che usa; poi lo spostamento; la PWA la provi tu sullo smartphone (T-10.1). Prima di
tutto, se lo decidi, il testo dell'ente (§8.4). Migrazioni previste da **V72**: il ruolo Supervisore tra i ruoli
degli utenti e l'esito «Spostato a un altro Tutor».

## 10. Azioni a carico del PO

- [x] Unire le PR dello sprint, fino alla #285 (13/12).
- [x] Decidere i punti §8.1 … §8.5 (13/12).
- [x] Unire questa PR dopo le decisioni (13/12, #286).
- [x] Il deploy di V69 … V71 (§8.3): fatto il 13/12, `d20839f`.
- [ ] Dopo il deploy: controllare gli enti in «Cataloghi», sezione «Enti di presa in carico» (§3).
- [ ] (dagli sprint precedenti) I 10 anni della conservazione e i 30 giorni dei backup nel registro dei trattamenti,
  da rivedere con il DPO della cooperativa; gli account degli utenti, dopo l'azzeramento; il blocco dello schermo dei
  PC del Call Center; la prova T-10.1 della PWA sullo smartphone; il tutoraggio da accendere nei progetti che lo fanno
  e le tipologie di incontro vere, in «Cataloghi».
