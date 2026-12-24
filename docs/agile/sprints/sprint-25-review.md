# Sprint 25 — Review, retrospettiva e planning

**Sprint:** 14 – 16 dicembre 2026, prolungato due volte fino al 27/12 e finito il 23/12 · **Review:** 23/12/2026 ·
**Partecipanti:** Mauro Bernardi (Product Owner), team di sviluppo (Claude Code) · **Produzione:**
https://portalenexus.it, versione `dae118d` (14/12, fino a V72), ancora pre-produzione: c'è la partita IVA, il resto
dello sprint no · **Collaudo:** [docs/test/collaudo.md](../../test/collaudo.md): T-66 … T-74, 36 prove; 31 riuscite,
4 da fare dopo il deploy e T-71.4 lasciata aperta dal PO.

> Documento unico e asincrono: review (§1–§6), retrospettiva (§7), decisioni da prendere (§8) e proposta per lo
> Sprint 26 (§9). Le storie sono chiuse e le change archiviate nelle PR di chiusura (#292, #295, #297, #299, #301,
> #307, #310, #312).

---

## 1. Sintesi

| | |
|---|---|
| **Obiettivo dello sprint** | NEXUS è pronto per gli utenti veri: le aziende hanno la partita IVA dal Registro Imprese, il Supervisore e il Coordinatore scaricano i report, la presa in carico si sposta tra Tutor, la pre-produzione si azzera con un comando e gli avvisi arrivano in pochi minuti. |
| **Esito** | ✅ **Raggiunto.** Le otto storie sono fatte e collaudate sul PC. La partita IVA è in produzione dal 14/12; il resto arriva con il prossimo deploy (§8.3). |
| **Impegno / completato** | 32 punti al planning, 33 con la nuova stima di US-1301 (PO, 22/12); completati **33** (8 storie su 8) |
| **Durata** | Pianificato per tre giorni (14 – 16/12), prolungato al 19/12 (PO, 17/12) e al 27/12 (PO, 21/12); finito il 23/12, dopo dieci giorni. Collaudi sul PC il 14, 15, 17, 21 e 23/12 |
| **Extra** | Senza punti: il testo degli enti in «Cataloghi» (#290); Keycloak 26.8.4 ovunque e Mailpit v1.35.1 (#309), al posto delle PR di Dependabot fermate dal controllo EN-6; l'importazione dal Registro Imprese in produzione (T-67.6, #293) |
| **Velocity** | Sprint 1: 21 · 2: 25 · 3: 21 · 4: 24 · 5: 21 · 6: 20 · 7: 31 · 8: 23 · 9: 25 · 10: 22 · 11: 15 · 12: 21 · 13: 22 · 14: 29 · 15: 27 · 16: 18 · 17: 29 · 18: 23 · 19: 10 · 20: 8 · 21: 11 · 22: 22 · 23: 21 · 24: 23 · 25: **33** · media 21,8 |
| **PR unite** | 25: #287 e #293 (i deploy del 13/12 e del 14/12 nei documenti), #290 (gli enti), #291, #294, #296, #298, #300, #302, #308, #311 (le storie), #292, #295, #297, #299, #301, #307, #310, #312 (le chiusure), #309 (Keycloak 26.8.4), #288, #289, #303, #305, #306 (Dependabot). Chiusa da Dependabot: #304. Aperta: questa |
| **Migrazioni del database** | 3: **V72** (partita IVA e nome dal Registro Imprese, in produzione dal 14/12), **V73** (il ruolo Supervisore), **V74** (l'esito «Spostato a un altro Tutor»). La prossima è **V75** |
| **Deploy** | Uno: `dae118d` (14/12), con la partita IVA e il testo degli enti. L'importazione ha trascritto 1.338 partite IVA (270 da società cancellate) e ne ha lasciate 1.235 da valutare. V73, V74 e il resto vanno con il prossimo deploy (§8.3) |
| **CI** | Verde in tutte le PR delle storie. Tre guasti venuti da fuori, tutti nel job Backend: Maven Central ha risposto «429, troppe richieste» il 21/12 (CI di `main` dopo la #307, mai rilanciata), il 21/12 (#306, rilanciata) e il 23/12 (CI di `main` dopo la #311, rilanciata); la causa è in §8.4. Il controllo EN-6 ha fermato due PR di Dependabot su Keycloak (#303, #304), sostituite dalla #309. Otto run annullati perché superati da un push successivo. Il controllo giornaliero dei backup (18 su 18) e il controllo del sito (21 su 21) sempre verdi |

## 2. Cosa è stato consegnato

| ID | Storia | Punti | PR | In una frase |
|---|---|---|---|---|
| US-516 | Partita IVA dal Registro Imprese | 5 | [#291](https://github.com/maubernardi/nexus/pull/291), [#292](https://github.com/maubernardi/nexus/pull/292) | Con un abbinamento esatto la partita IVA si trascrive da sola; altrimenti NEXUS propone la società più simile, e il Call Center sceglie «Usa questa partita IVA» o «Non è lei». |
| US-1313 | Azzeramento della pre-produzione | 5 | [#294](https://github.com/maubernardi/nexus/pull/294), [#295](https://github.com/maubernardi/nexus/pull/295) | Uno script che lanci tu sul server fa un backup e toglie i dati di prova; restano gli utenti e le aziende del database attuale, e i numeri ripartono da 1. |
| US-1410 | Il ruolo Supervisore | 3 | [#296](https://github.com/maubernardi/nexus/pull/296), [#297](https://github.com/maubernardi/nexus/pull/297) | Un ruolo nuovo, per progetto, che vede solo i report: nessuna persona, nessun diario. |
| US-1411 | Report dei numeri del progetto | 5 | [#298](https://github.com/maubernardi/nexus/pull/298), [#299](https://github.com/maubernardi/nexus/pull/299) | Supervisore e Coordinatore scaricano un Excel con i beneficiari e i tirocini attivi alla data scelta e le segnalazioni inserite nel periodo. |
| US-1412 | Statistiche sui beneficiari | 5 | [#300](https://github.com/maubernardi/nexus/pull/300), [#301](https://github.com/maubernardi/nexus/pull/301) | Nello stesso Excel, sui beneficiari in carico nel periodo: sesso, età, nazionalità, zona, mansioni, caratteristiche, esiti e tempi. |
| US-1409 | Spostamento della presa in carico tra Tutor | 5 | [#302](https://github.com/maubernardi/nexus/pull/302), [#307](https://github.com/maubernardi/nexus/pull/307) | Dalla scheda del beneficiario il Coordinatore o l'ADMIN sposta la presa in carico: si chiude con «Spostato a un altro Tutor» e si riapre sul nuovo Tutor, che legge il diario. |
| US-1311 | Avvisi affidabili su sito e backup | 3 | [#308](https://github.com/maubernardi/nexus/pull/308), [#310](https://github.com/maubernardi/nexus/pull/310) | UptimeRobot controlla il sito ogni 5 minuti e Healthchecks.io aspetta il segnale del backup entro le 9: se qualcosa non va, ti arriva un'email. |
| US-1301 | Verifica della PWA online | 2 | [#311](https://github.com/maubernardi/nexus/pull/311), [#312](https://github.com/maubernardi/nexus/pull/312) | Senza rete NEXUS mostra la sua pagina «Sei offline» e riparte da solo quando la rete torna; il service worker torna a salvare l'app. |
| — | Il testo degli enti in «Cataloghi» (senza punti) | — | [#290](https://github.com/maubernardi/nexus/pull/290) | L'introduzione degli enti di presa in carico parla della presa in carico, non solo dei tirocini di inclusione. |
| — | Keycloak 26.8.4 e Mailpit v1.35.1 (senza punti) | — | [#309](https://github.com/maubernardi/nexus/pull/309) | La stessa versione di Keycloak nell'immagine, nel compose e nelle prove, come chiede il controllo EN-6. |

## 3. Cosa vedrai in produzione

Le storie le hai collaudate sul PC, prima di ogni merge. In produzione c'è già la partita IVA (14/12); il resto arriva
con il prossimo deploy.

- **T-66** il testo degli enti. ✅
- **T-67** la partita IVA dal Registro Imprese, con l'importazione in produzione (T-67.6). ✅
- **T-68** l'azzeramento: sul PC ✅; in produzione nella data che scegli (T-68.5).
- **T-69** il Supervisore: sul PC ✅; dopo il deploy, lo script che aggiunge il ruolo a Keycloak (T-69.4).
- **T-70** il report dei numeri. ✅
- **T-71** le statistiche: T-71.1 … T-71.3 ✅; di T-71.4 hai provato l'approvazione della mansione, e la chiusura della
  presa in carico è coperta dalle prove automatiche (tua decisione).
- **T-72** lo spostamento della presa in carico. ✅
- **T-73** gli avvisi: sul PC ✅; UptimeRobot e Healthchecks.io dopo il deploy, con i tuoi account (T-73.2, T-73.3).
- **T-74** la pagina «Sei offline». ✅ Sul telefono dopo il deploy (T-10.1).

Da sapere, per dopo il deploy:
- **Le migrazioni aggiungono solo valori nuovi**: V73 il ruolo Supervisore tra quelli ammessi, V74 l'esito «Spostato
  a un altro Tutor» e il collegamento tra la presa in carico chiusa e quella nuova.
- **Il ruolo Supervisore in Keycloak** lo aggiunge uno script che lanci tu sul server (T-69.4).
- **Gli avvisi** partono quando hai creato gli account e messo nel `.env` del server l'indirizzo del segnale
  (`NEXUS_BACKUP_PING_URL`). T-26.3 si controlla la mattina dopo.
- **Il service worker**: in produzione oggi non salva niente, per lo stesso difetto corretto in US-1301. Dopo il
  deploy NEXUS si apre anche senza rete e mostra «Sei offline».
- **Keycloak passa alla 26.8.4**: il deploy costruisce l'immagine nuova, con il nostro tema.
- **Dopo l'azzeramento** (T-68.5) si valutano a mano le 1.235 partite IVA proposte: l'azzeramento toglierebbe le
  valutazioni fatte prima.

Le prove sono 346, e ne sono spuntate 237.

## 4. Qualità

| | Fine Sprint 24 | Fine Sprint 25 |
|---|---|---|
| Backend – unit | 276 | 322 |
| Backend – integrazione (PostgreSQL e Keycloak veri) | 792 | 931 |
| Frontend – componenti (tutti con controllo axe) | 498 | 541 |
| Prove da capo a fondo nella CI, a ogni PR | backup e ripristino, aggiornamento di PostgreSQL, ambiente di collaudo, profilo utente di Keycloak; il backup anche con le chiavi post-quantistiche | in più: l'azzeramento su un server finto e sul collaudo (US-1313), lo script dei ruoli del realm (US-1410), il precache del service worker senza doppioni (US-1301) |

Da segnalare:
- **Il service worker non salvava niente dal 27/09**: nel precache c'era `manifest.webmanifest` due volte, con
  revisioni diverse, e Workbox si fermava senza errori visibili. Il service worker si attivava, ma la cache restava
  vuota. L'ha trovato la prova con la rete staccata fatta per US-1301; ora un controllo nella CI fallisce se il
  precache ha voci doppie o non ha `index.html`.
- **Le prove senza rete con Playwright**: l'estensione di Chrome non è utilizzabile dal 12/12. La rete staccata, il
  service worker e axe li ho provati con Playwright (Chromium 161) sull'ambiente di collaudo vero.
- **Keycloak e il controllo EN-6**: Dependabot aggiorna l'immagine e il compose in PR separate, a versioni diverse, e
  non aggiorna le prove in Java. Il controllo le ferma, come deve; la PR unica (#309) tiene allineati i tre punti.

## 5. Decisioni prese durante lo sprint

- **La partita IVA** (14/12): si trascrive anche da una società cancellata, e la scheda lo dice; si propone anche
  l'unica società con lo stesso nome in un altro comune.
- **Passi del collaudo coperti dalle prove automatiche** (15/12 e 17/12): due passi di T-68 e la chiusura della presa
  in carico di T-71.4.
- **Lo sprint prolungato, con tutte le storie**: al 19/12 (17/12) e al 27/12 (21/12).
- **Come si contano report e statistiche** (17/12): contano tutte le persone in carico nel periodo, non solo le nuove;
  i numeri si riportano sempre, anche con pochissime persone.
- **«Dal» prima di «Al»** in tutti gli intervalli di date (17/12, nel collaudo della #300).
- **Lo spostamento** (18/12): la presa in carico si chiude e si riapre sempre, anche senza diario; si sposta dalla
  scheda, una persona alla volta, per il Coordinatore del progetto e l'ADMIN; la disattivazione di un Tutor resta
  com'è.
- **T-72.6** (21/12): segnata come fatta da te, senza traccia nel database del collaudo.
- **US-1301** (22/12): da 1 a 2 punti, con la pagina «Sei offline»; Done il 23/12, con T-10.1 dopo il deploy.

## 6. Stato del prodotto rispetto alla roadmap

- **R1, R2, R3 e R5 sono complete.** R5 (ruoli, tutoraggio e presa in carico) si chiude con questo sprint: 95 punti
  su 95.
- **R4 (produzione)**: resta la revisione UX/UI (US-1305, 8 punti), che non è Ready. Il 20/11 hai deciso di farla
  dopo il passaggio in produzione, partendo dalle prime settimane d'uso reale di Tutor e Call Center.
- **Fuori dalle release**: US-516 è fatta.
- **Nel backlog non ci sono storie Ready**: lo Sprint 26 si decide con te (§8.5).
- **Tenute per tornare alla release precedente** (A16), da togliere quando non serve più: la colonna `contact_person`
  delle aziende, dal tempo del referente unico, e le colonne della scheda del tirocinio svuotate da V71.

## 7. Retrospettiva

**Cosa ha funzionato**
- **33 punti, otto storie**, ognuna collaudata sul PC prima del merge: è il record (prima era 31, nello Sprint 7).
- **Le proposte concrete prima del codice**: i conteggi dei report (17/12) e lo spostamento (18/12) li hai decisi su
  proposte del team. Nel collaudo c'è stata una sola correzione: «Dal» prima di «Al».
- **La partita IVA in produzione il giorno stesso** (14/12): provata in locale sui file veri, poi lanciata da te, con
  un resoconto di soli numeri.
- **La verifica vera prima di chiudere US-1301**: la prova con la rete staccata ha trovato due difetti. Uno era in
  produzione da quasi tre mesi.
- **Le prove automatiche al posto dei passi lunghi a mano** (T-68, T-71.4), decise da te, hanno accorciato i
  collaudi.

**Cosa non ha funzionato**
- **Tre giorni per 32 punti erano pochi**: lo sprint è durato dieci giorni, con due proroghe. Spingere sui punti è
  stata una tua scelta, consapevole; la data però andava proposta già al planning, in base ai punti e ai giorni in
  cui puoi collaudare.
- **Il service worker vuoto per quasi tre mesi** (27/09 – 22/12): le prove controllavano la configurazione, non che
  l'app venisse davvero salvata.
- **La CI di `main` rossa il 21/12, dopo la #307, senza che me ne accorgessi**: dopo un merge controllo che la PR
  sia unita, non la CI di `main`. Il 23/12 il guasto me l'hai segnalato tu.
- **Le PR di Dependabot su Keycloak** si sono fermate al controllo EN-6, e l'hai scoperto provando il merge. Andavano
  sostituite subito con una PR unica.

**Azioni**

| # | Azione | Chi |
|---|---|---|
| A63 | Al planning propongo la fine dello sprint in base ai punti e ai giorni in cui il PO può collaudare, invece di prolungare dopo | Team |
| A64 | Una funzione che lavora senza rete o da sola (service worker, avvisi, script pianificati) ha una prova automatica del risultato, non solo della configurazione | Team |
| A65 | Dopo ogni merge controllo anche la CI di `main`: se è rossa per un guasto esterno la rilancio, altrimenti lo dico subito al PO | Team |
| A66 | Quando Dependabot aggiorna Keycloak in più PR, preparo subito la PR unica che il controllo EN-6 accetta | Team |
| A45 … A62 | (confermate) | Team |

## 8. Da decidere

### 8.1 Chiusura dello Sprint 25
*Proposta:* Sprint 25 chiuso con velocity **33**: i 32 punti del planning più quello della nuova stima di US-1301. Le
otto storie sono fatte e collaudate sul PC. La media sale a 21,8.

> ✅ **Deciso (PO, 23/12):** Sprint 25 chiuso con velocity 33.

### 8.2 Le scelte fatte nelle storie
Le hai viste nel collaudo, ma non me le hai confermate esplicitamente:
- **La partita IVA** (US-516):
  - l'abbinamento è esatto solo se nessun'altra azienda di NEXUS ha già quella partita IVA;
  - nell'elenco delle aziende c'è il filtro «Da valutare»;
  - il nome dell'azienda in NEXUS non cambia: quello del Registro serve solo per il confronto.
- **L'azzeramento** (US-1313): le valutazioni a mano delle partite IVA si fanno dopo l'azzeramento; recapiti e
  referenti cambiati a mano restano.
- **Il report** (US-1411): un file Excel con un foglio per report; le segnalazioni inserite anche per stato.
- **Le statistiche** (US-1412): le fasce d'età (fino a 24 anni, 25–34, 35–44, 45–54, 55 e oltre); i dati non inseriti
  compaiono come «Non indicato».
- **Lo spostamento** (US-1409): l'avviso al nuovo Tutor dice il progetto e la data, mai il nome; gli spostamenti non
  contano negli «Esiti» delle statistiche.
- **Gli avvisi** (US-1311): l'indirizzo pubblico `/api/v1/status` dice solo «attivo» o «non attivo»; Healthchecks.io
  aspetta il segnale entro le 9 (backup alle 3:30, tolleranza di cinque ore e mezza).
- **La pagina «Sei offline»** (US-1301): i testi «Per entrare in NEXUS serve la connessione a Internet.» e «Quando la
  connessione torna, NEXUS si apre da solo.».

*Proposta:* confermarle tutte. Quella che non va diventa una storia nuova.

> ✅ **Deciso (PO, 23/12):** confermate tutte.

### 8.3 Il deploy dello Sprint 25
In produzione mancano sette storie, Keycloak 26.8.4 e due migrazioni (V73, V74).

*Proposta:* un solo deploy, quando lo chiedi, dopo il merge di questa PR. Poi, in quest'ordine:
1. lo script dei ruoli di Keycloak (T-69.4);
2. gli account di UptimeRobot e Healthchecks.io, con l'indirizzo del segnale nel `.env` (T-73.2, T-73.3; T-26.3 la
   mattina dopo);
3. T-10.1 sul telefono;
4. l'azzeramento, nella data che concordi con chi usa già la pre-produzione (T-68.5); dopo, le valutazioni a mano
   delle partite IVA.

> ✅ **Deciso (PO, 23/12):** un solo deploy, subito, con i passi sul server in quest'ordine. Il codice è quello di
> `main` prima del merge di questa PR, che ha solo documenti.
>
> 🚀 **Fatto il 23/12 alle 11:40**: `7d08a34`, con V73 e V74. Dall'esterno: l'API senza accesso risponde 401,
> `/api/v1/status` risponde «attivo», nel sito ci sono i testi nuovi e il precache ha 20 voci, senza doppioni.

### 8.4 La cache Maven della CI
I tre guasti della CI (§1) hanno la stessa causa, verificata nei log del 22/12:
- due job della CI usano la stessa cache delle librerie Maven;
- il job «Ambiente di collaudo» compila senza le prove, finisce prima e salva la cache per primo;
- il job Backend, che fa girare le prove, non può più salvarla.

Così nella cache manca il plugin che fa girare le prove (`surefire-junit-platform` 3.6.1), e ogni CI lo scarica da
Maven Central. A volte Maven Central risponde «429, troppe richieste» anche dopo quattro tentativi.

*Proposta:* senza punti (A50), il job di collaudo legge la cache ma non la salva: la salva solo il job Backend, che
scarica tutto. La cache giusta arriva con la prossima modifica del `pom.xml`, per esempio la prossima PR di
Dependabot.

> ✅ **Deciso (PO, 23/12):** d'accordo, senza punti, in una PR a parte.

### 8.5 Che cosa fare nello Sprint 26
Nel backlog non ci sono storie Ready: resta la revisione UX/UI (US-1305), che hai deciso di fare dopo le prime
settimane d'uso reale.

| | Cosa | Punti | A favore | Contro |
|---|---|---|---|---|
| **A** | **Prima l'uso vero**: deploy, azzeramento, account e avvisi; lo Sprint 26 parte quando le prime settimane d'uso danno il materiale per US-1305 | — | È la tua decisione del 20/11; ci sono le feste | Niente di nuovo finché gli utenti non cominciano |
| **B** | **Raffinare US-1305 adesso**, in una sessione con te sulle schermate di oggi, e farne storie | da stimare | Lo sprint dedicato è pronto quando arrivano gli utenti | Senza l'uso vero si rischia di rifare il lavoro dopo |
| **C** | **Storie nuove**: una sessione di raccolta, come quella del 30/11 sul tutoraggio, con quello che chiede la cooperativa | da stimare | Il backlog torna a riempirsi | Serve prima il confronto con il committente |

In tutti i casi, quando non serve più tornare alla release precedente, si possono togliere le colonne tenute per
questo (§6): una storia tecnica piccola, se la vuoi.

*Proposta:* **A**, con la correzione della cache Maven (§8.4) e la storia tecnica sulle colonne quando lo decidi.

> ✅ **Deciso (PO, 23/12):** **A**. Lo Sprint 26 si pianifica dopo le prime settimane d'uso vero.

## 9. Sprint 26 (proposta)

> ✅ **Deciso (PO, 23/12)** con la proposta A (§8.5): nessuno sprint con punti finché non comincia l'uso vero.

Con la proposta A non c'è uno sprint con punti finché non comincia l'uso vero. Intanto, senza punti: la cache Maven
(§8.4), le PR di Dependabot, il deploy e l'aiuto per i passi sul server (§8.3). Lo Sprint 26 lo pianifichiamo insieme
dopo le prime settimane d'uso, partendo da US-1305.

## 10. Azioni a carico del PO

- [x] Unire le PR dello sprint, fino alla #312 (23/12).
- [x] Decidere i punti §8.1 … §8.5 (23/12: tutte le proposte).
- [ ] Unire questa PR dopo le decisioni.
- [x] Chiedermi il deploy (§8.3): fatto il 23/12, `7d08a34`.
- [ ] Dopo il deploy, i passi sul server nell'ordine di §8.3.
- [ ] Cancellare su GitHub i branch già uniti: `chore/keycloak-26.8.4`, `docs/chiusura-us-1311`, `feat/us-1301` e
  `docs/chiusura-us-1301`.
- [ ] (US-516, facoltativo) I quattro file di Prato che mancano.
- [ ] (dagli sprint precedenti) Dopo il deploy, controllare gli enti in «Cataloghi», sezione «Enti di presa in
  carico»; i 10 anni della conservazione e i 30 giorni dei backup nel registro dei trattamenti, da rivedere con il
  DPO della cooperativa; il blocco dello schermo dei PC del Call Center; il tutoraggio da accendere nei progetti che
  lo fanno e le tipologie di incontro vere, in «Cataloghi».
