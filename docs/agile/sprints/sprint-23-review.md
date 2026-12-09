# Sprint 23 — Review, retrospettiva e planning

**Sprint:** 3 – 5 dicembre 2026, iniziato il pomeriggio del 02/12 e finito il pomeriggio del 04/12 · **Review:**
09/12/2026 · **Partecipanti:** Mauro Bernardi (Product Owner), team di sviluppo (Claude Code) · **Produzione:**
https://portalenexus.it, versione `e6a3144` (02/12), ancora pre-produzione e ancora senza il tutoraggio · **Collaudo:**
[docs/test/collaudo.md](../../test/collaudo.md): tutte le prove dello sprint riuscite sul PC (T-53 … T-59, 41 prove).

> Documento unico e asincrono: review (§1–§6), retrospettiva (§7), decisioni da prendere (§8) e proposta per lo
> Sprint 24 (§9). Le storie sono chiuse e le change archiviate nelle PR di chiusura (#254, #256, #258, #260, #262,
> #264, #270).

---

## 1. Sintesi

| | |
|---|---|
| **Obiettivo dello sprint** | Il Tutor avvia un tutoraggio, ne scrive il diario degli incontri, lo chiude, e lo ritrova nei suoi tutoraggi e nella scheda del beneficiario. |
| **Esito** | ✅ **Raggiunto.** Le sei storie sono fatte e collaudate sul PC; in produzione arrivano con il prossimo deploy (§8.3). |
| **Impegno / completato** | 21 punti al planning; completati **21** (6 storie su 6) |
| **Extra** | Le date di avvio e di chiusura scelte da chi le registra, chieste durante il collaudo (#263); due avvisi di sicurezza di GitHub nelle librerie di sviluppo del frontend, `cross-spawn` (critico, solo su Windows) e `terser` (#253); la prova del backup con le chiavi post-quantistiche di age 1.4 (#271); quattro aggiornamenti di Dependabot (#266 … #269) |
| **Velocity** | Sprint 1: 21 · 2: 25 · 3: 21 · 4: 24 · 5: 21 · 6: 20 · 7: 31 · 8: 23 · 9: 25 · 10: 22 · 11: 15 · 12: 21 · 13: 22 · 14: 29 · 15: 27 · 16: 18 · 17: 29 · 18: 23 · 19: 10 · 20: 8 · 21: 11 · 22: 22 · 23: **21** · media 21,3 |
| **PR unite** | 22: #250 e #251 (dallo sprint scorso), #252, #255, #257, #259, #261, #265 (le storie), #263 (le date), #254, #256, #258, #260, #262, #264, #270 (le chiusure), #253 e #271 (correzioni), #266 … #269 (Dependabot). Aperta: questa |
| **Migrazioni del database** | 5: **V64** (tutoraggio), **V65** (diario degli incontri), **V66** (esito della chiusura), **V67** (date di avvio e di chiusura), **V68** (segnalazione collegata). La prossima è **V69** |
| **Deploy** | Nessuno: la produzione è ferma a `e6a3144` (02/12). Le cinque migrazioni vanno insieme al prossimo deploy (§8.3) |
| **CI** | Verde in tutte le PR delle storie. Due guasti venuti da fuori, il 09/12: la prova del backup, per age 1.4 nell'immagine di PostgreSQL (corretta con la #271; la #270 è stata unita con quel controllo rosso), e di nuovo il limite di richieste di Maven Central (429) su `main` dopo la #269, verde rilanciando il job |

## 2. Cosa è stato consegnato

| ID | Storia | Punti | PR | In una frase |
|---|---|---|---|---|
| US-1403 | Avvio del tutoraggio | 5 | [#252](https://github.com/maubernardi/nexus/pull/252), [#254](https://github.com/maubernardi/nexus/pull/254) | Il Tutor trova il beneficiario con il codice fiscale, anche se l'ha registrato un altro, e avvia il tutoraggio in un suo progetto; un solo tutoraggio aperto alla volta. |
| US-1408 | I miei tutoraggi | 3 | [#255](https://github.com/maubernardi/nexus/pull/255), [#256](https://github.com/maubernardi/nexus/pull/256) | Il Tutor apre dalla Home l'elenco dei suoi tutoraggi aperti; il Coordinatore vede anche quelli dei Tutor del suo progetto. |
| US-1404 | Diario degli incontri | 5 | [#257](https://github.com/maubernardi/nexus/pull/257), [#258](https://github.com/maubernardi/nexus/pull/258) | Il Tutor registra gli incontri con data, tipologia e note, e li corregge finché il tutoraggio è aperto; le note le leggono solo lui e il Coordinatore. |
| US-1405 | Chiusura del tutoraggio | 2 | [#259](https://github.com/maubernardi/nexus/pull/259), [#260](https://github.com/maubernardi/nexus/pull/260) | Il Tutor chiude il tutoraggio con un esito: «Concluso», «Abbandono» o «Inserito al lavoro». |
| US-1406 | Storico dei tutoraggi nella scheda del beneficiario | 3 | [#261](https://github.com/maubernardi/nexus/pull/261), [#262](https://github.com/maubernardi/nexus/pull/262) | Nella scheda i tutoraggi chiusi, anche di altri progetti, con Tutor, date ed esito; i Tutor ne aprono il diario in sola lettura. |
| US-1407 | Segnalazione collegata al tutoraggio | 3 | [#265](https://github.com/maubernardi/nexus/pull/265), [#270](https://github.com/maubernardi/nexus/pull/270) | Dal tutoraggio il Tutor inserisce la segnalazione con beneficiario e progetto già scelti; il collegamento si vede dalla scheda e dalla segnalazione. |
| — | Date di avvio e di chiusura (senza punti) | — | [#263](https://github.com/maubernardi/nexus/pull/263), [#264](https://github.com/maubernardi/nexus/pull/264) | La data di avvio e quella di chiusura le sceglie chi le registra, non è più il giorno del clic. |

## 3. Cosa vedrai in produzione

Le sei storie e le date le hai collaudate sul PC, prima di ogni merge. In produzione arrivano con il prossimo deploy.

- **T-53** avvio del tutoraggio. ✅
- **T-54** i miei tutoraggi. ✅
- **T-55** diario degli incontri. ✅
- **T-56** chiusura del tutoraggio. ✅
- **T-57** storico dei tutoraggi nella scheda. ✅
- **T-58** date di avvio e di chiusura. ✅
- **T-59** segnalazione collegata al tutoraggio, con «Inserisci» nei pulsanti. ✅

Da sapere, per dopo il deploy:
- In produzione **tutti i progetti hanno il tutoraggio spento**. Finché resta spento, nessun Tutor può avviare un
  tutoraggio. Lo accendi in «Cataloghi», sezione «Funzionalità dei progetti», per i progetti che lo fanno.
- Tra le tipologie di incontro c'è solo «Pregresso». Le tipologie vere (A3, B3, B4… sono solo nei dati finti) le
  aggiungi in «Cataloghi» e le scegli per ogni progetto.
- Le segnalazioni che ci sono già non sono collegate a nessun tutoraggio. Una segnalazione aperta del Tutor nello stesso
  progetto si collega da sola quando lui avvia il tutoraggio.

Le prove sono 283, e ne sono spuntate 179.

## 4. Qualità

| | Fine Sprint 22 | Fine Sprint 23 |
|---|---|---|
| Backend – unit | 263 | 264 |
| Backend – integrazione (PostgreSQL e Keycloak veri) | 693 | 760 |
| Frontend – componenti (tutti con controllo axe) | 433 | 473 |
| Prove da capo a fondo nella CI, a ogni PR | backup e ripristino, aggiornamento di PostgreSQL, ambiente di collaudo, profilo utente di Keycloak | uguali; quella del backup prova anche le chiavi post-quantistiche |

Da segnalare:
- **Un solo tutoraggio aperto, nel database**: l'indice `uq_tutoring_open_beneficiary` vale solo per i tutoraggi
  aperti. `ck_tutoring_dates` vieta una chiusura prima dell'avvio, `ck_tutoring_closed_outcome` vuole l'esito con la
  chiusura e solo con quella.
- **La segnalazione collegata non sbaglia beneficiario**: la chiave `fk_ticket_tutoring` lega insieme tutoraggio,
  beneficiario e progetto. Il database rifiuta il collegamento a un tutoraggio di un altro beneficiario o di un altro
  progetto.
- **Il diario e la conservazione**: un incontro registrato o corretto conta per i 10 anni. L'anonimizzazione cancella le
  note e lascia data e tipologia.
- **La chiave dei backup**: la tua chiave è classica (`age1…`) e resta valida. Dalla #271 `nexus-backup` accetta anche
  la chiave post-quantistica (`age1pq1…`) che crea age 1.4. Quando l'immagine del backup sul server si ricostruirà con
  age 1.4, nel log comparirà un avviso: un backup cifrato con la chiave classica potrebbe essere aperto da un futuro
  computer quantistico. È solo un avviso, il backup riesce. Con la chiave post-quantistica i backup si aprono solo con
  age 1.4 o successivo, e l'age di Ubuntu (1.2) non li apre. Se vuoi passarci, è una storia a parte.

## 5. Decisioni prese durante lo sprint

- **La propria segnalazione non blocca l'avvio** (02/12): il tutoraggio lo blocca solo una segnalazione aperta di un
  altro Tutor (Q15). Con US-1407 quella dello stesso Tutor e dello stesso progetto si collega da sola all'avvio. Ho
  riscritto T-53.3.
- **Negli avvisi e nelle note solo i fatti** (02/12), per esempio «Ha una segnalazione aperta…», mai previsioni o
  supposizioni. Vale per tutte le note.
- **Date di avvio e di chiusura scelte da chi le registra** (03/12), non più il giorno del clic: V67, senza punti
  (T-58).
- **«Inserisci», non «Invia»** (04/12): «Valido per TUTTE le volte». I pulsanti che creano una segnalazione dicono
  «Inserisci…»; le conferme e la cronologia restano «inviata».

## 6. Stato del prodotto rispetto alla roadmap

- **R4 (produzione)**: restano US-1301 (1), US-1305 (8), US-1311 (3) e US-1313 (5): 17 punti, come nella review
  scorsa.
- **R5 (ruoli e tutoraggio)**: 54 punti su 59. Il tutoraggio è completo: avvio, diario, elenco, chiusura, storico e
  segnalazione collegata. Resta US-1409 (spostamento del tutoraggio tra Tutor, 5 punti), da definire (§8.6).

## 7. Retrospettiva

**Cosa ha funzionato**
- **21 punti in due giorni**, sei storie, ognuna collaudata sul PC prima del merge. Le date chieste durante il collaudo
  le ho fatte e le hai collaudate in giornata (T-58).
- **Le correzioni del collaudo prima del merge**: la propria segnalazione che non blocca l'avvio (T-53.3) e «Inserisci»
  (T-59.1) sono entrate nella PR della storia, senza una PR di correzione dopo.
- **Due PR alla volta senza conflitti**: la chiusura di una storia e la storia successiva, controllate con
  `git merge-tree` prima di consegnarle; nessuna PR impilata.
- **A57 e A58 rispettate**: nessun passo del collaudo da riscrivere perché poco chiaro; i vincoli nuovi provati uno per
  test.

**Cosa non ha funzionato**
- **Le date del tutoraggio**: nelle storie la data di avvio e quella di chiusura erano il giorno del clic. Nel collaudo
  hai chiesto di sceglierle, perché un tutoraggio iniziato la settimana scorsa si registra oggi. È servita una
  migrazione in più (V67) e una PR senza punti (A59).
- **«Invia» invece di «Inserisci»**: il verbo dei pulsanti l'avevo scelto io; il tuo è «Inserisci». L'ho corretto prima
  del merge e ora è una regola (A60).
- **La CI rotta da fuori**: l'immagine `postgres:19.0-alpine` è stata ricostruita su Alpine 3.25 con age 1.4, che crea
  chiavi post-quantistiche, e la prova del backup le rifiutava. Il backup in produzione non era toccato. Corretta con la
  #271.

**Azioni**

| # | Azione | Chi |
|---|---|---|
| A59 | Le date dei fatti (avvio, chiusura, incontro…) le sceglie chi le registra, con i controlli (non nel futuro, non prima dell'avvio); l'istante della registrazione resta nell'audit | Team |
| A60 | I pulsanti che creano una segnalazione dicono «Inserisci…», mai «Invia…» (PO, 04/12); conferme e cronologia restano «inviata» | Team |
| A45 … A58 | (confermate) | Team |

## 8. Da decidere

### 8.1 Chiusura dello Sprint 23
*Proposta:* Sprint 23 chiuso con velocity **21**: le sei storie sono fatte e collaudate. In produzione arrivano con il
deploy (§8.3).

> ✅ **Deciso (PO, 09/12):** Sprint 23 chiuso con velocity 21.

### 8.2 Le scelte fatte nelle storie
Le hai viste nel collaudo, ma non me le hai mai confermate esplicitamente:
- **Diario**: l'ADMIN non lo vede. Le note le leggono il Tutor del tutoraggio e il Coordinatore del progetto, e il
  Coordinatore non scrive. Gli altri Tutor del progetto vedono date e tipologie (Q20).
- **Note dell'incontro obbligatorie**, fino a 4.000 caratteri.
- **Un incontro può avere una data prima dell'avvio** (incontri già fatti, «Pregresso»), mai nel futuro.
- **L'anonimizzazione cancella le note degli incontri**; restano data e tipologia.
- **«I miei tutoraggi» si apre dalla Home**, non dal menu, che ha già sei voci.
- **Storico**: ogni Tutor che vede la scheda apre il diario dei tutoraggi chiusi, anche di un altro progetto, con date e
  tipologie. Le note le vedono solo chi seguiva quel tutoraggio e il Coordinatore. Call Center e ADMIN vedono l'elenco
  senza gli incontri.
- **Senza un tutoraggio aperto la segnalazione si inserisce come prima**, senza collegamento.

*Proposta:* confermarle tutte. Quella che non va diventa una storia nuova.

> ✅ **Deciso (PO, 09/12):** confermate tutte.

### 8.3 Il deploy del tutoraggio
In produzione mancano le sei storie e le date, con cinque migrazioni (V64 … V68).

*Proposta:* un solo deploy, subito dopo il merge di questa PR, come nello Sprint 22. Dopo il deploy i Tutor vedono in
«I miei beneficiari» il riquadro «Trova con il codice fiscale»; il resto del tutoraggio compare solo nei progetti dove
lo accendi (§3).

> ✅ **Deciso (PO, 09/12):** un solo deploy, dopo il merge di questa PR.

### 8.4 Che cosa fare nello Sprint 24
Restano 22 punti: R4 (17) e US-1409 (5).

| | Cosa | Punti | A favore | Contro |
|---|---|---|---|---|
| **A** | **Pronti per gli utenti veri**: avvisi affidabili su sito e backup (US-1311), azzeramento della pre-produzione (US-1313), PWA sullo smartphone (US-1301) | 9 | Tutto quello che serve prima di dare gli account | Sprint corto; US-1311 l'avevi tolta il 27/11; l'azzeramento lo lanci tu, alla data che decidi |
| **B** | **A più lo spostamento del tutoraggio** (US-1409) | 14 | Chiude anche R5 | Prima vanno decisi i dettagli di US-1409 (§8.6) |
| **C** | **La revisione UX/UI** (US-1305), in uno sprint dedicato | 8 o più | L'interfaccia rifatta sui flussi reali, prima degli utenti veri | Va prima raffinata con te in una sessione, e probabilmente divisa in più storie |

*Proposta:* **B**, e durante lo sprint una sessione con te per raffinare US-1305, così lo Sprint 25 è quello della
revisione UX/UI.

> ⏸️ **Rinviato (PO, 09/12):** «C'è un altro elemento da aggiungere, ne parliamo quando riapriamo il prossimo
> SPRINT». Lo Sprint 24 si pianifica alla sua apertura (§9).

### 8.5 L'ADMIN nell'azzeramento (US-1313)
È la domanda aperta della storia. L'azzeramento toglie gli utenti da NEXUS e da Keycloak: tenere l'ADMIN di oggi, con il
suo accesso, oppure ricrearlo con un invito nuovo, come nel passaggio in produzione?

*Proposta:* **tenerlo**. È il tuo account: niente invito da aspettare e nessun rischio di restare fuori da NEXUS.

> ✅ **Deciso (PO, 09/12):** si tiene l'ADMIN di oggi. US-1313 è Ready.

### 8.6 I dettagli dello spostamento del tutoraggio (US-1409, Q19)
Hai già deciso che un tutoraggio con il diario si chiude e si riapre sul nuovo Tutor (Q19). Restano tre punti:
- **Esito e date**: *proposta:* il tutoraggio si chiude con un esito nuovo, «Spostato a un altro Tutor», alla data
  scelta da chi lo sposta (A59). Quello nuovo parte dalla stessa data.
- **Le note del diario**: *proposta:* il nuovo Tutor legge anche le note del tutoraggio spostato, perché continua lo
  stesso lavoro. È diverso da un Tutor qualsiasi, che vede solo date e tipologie (Q20).
- **La segnalazione collegata aperta**: *proposta:* passa al nuovo Tutor e si collega al nuovo tutoraggio, come nello
  spostamento delle segnalazioni (US-111).

> ✅ **Deciso (PO, 09/12):** confermati tutti e tre. US-1409 è Ready.

## 9. Sprint 24 (proposta)

> ⏸️ **Da pianificare all'apertura dello sprint** (PO, 09/12): c'è un altro elemento da aggiungere. La proposta qui
> sotto resta come punto di partenza. Gli elementi nuovi (PO, 09/12) sono la **presa in carico** come base di diario
> e segnalazioni, il **censimento** e il **Supervisore**: il planning è in [sprint-24](sprint-24.md).

**Date:** 10 – 12 dicembre 2026. **Obiettivo:** *NEXUS è pronto per gli utenti veri: avvisi affidabili, pre-produzione
azzerabile, PWA verificata, e il tutoraggio si sposta tra Tutor.*

| Ordine | ID | Storia | Punti |
|---|---|---|---|
| 1 | US-1409 | Spostamento del tutoraggio tra Tutor | 5 |
| 2 | US-1311 | Avvisi affidabili su sito e backup | 3 |
| 3 | US-1313 | Azzeramento della pre-produzione | 5 |
| 4 | US-1301 | Verifica della PWA online | 1 |
| | | **Totale** | **14** |

Prima lo spostamento, che chiude il tutoraggio; poi gli avvisi, perché sorveglino il sito prima dell'azzeramento. Per
US-1311 crei tu gli account di UptimeRobot e Healthchecks.io. L'azzeramento lo lanci tu sul server alla data che
decidi. La PWA la provi tu sullo smartphone (T-10.1). Migrazioni previste da **V69** (esito «spostato»).

## 10. Azioni a carico del PO

- [x] Unire le PR dello sprint, fino alla #271, e le quattro di Dependabot (09/12).
- [x] Decidere i punti §8.1 … §8.6 (09/12); lo Sprint 24 si pianifica alla sua apertura.
- [ ] Unire questa PR dopo le decisioni.
- [ ] Chiedere il deploy (V64 … V68), se decidi così (§8.3).
- [ ] Dopo il deploy, quando servirà: accendere il tutoraggio nei progetti che lo fanno e aggiungere le tipologie di
  incontro vere, in «Cataloghi».
- [ ] I 10 anni della conservazione nel registro dei trattamenti, da rivedere con il DPO della cooperativa.
- [ ] (dagli sprint precedenti) Gli account degli utenti, dopo l'azzeramento; il blocco dello schermo dei PC del Call
  Center; i 30 giorni dei backup nel registro dei trattamenti; la prova T-10.1 della PWA sullo smartphone.
