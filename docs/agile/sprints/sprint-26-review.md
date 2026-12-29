# Sprint 26 — Review, retrospettiva e planning

**Sprint:** 27 – 29 dicembre 2026, finito il 27/12 · **Review:** 27/12/2026 · **Partecipanti:** Mauro Bernardi
(Product Owner), team di sviluppo (Claude Code) · **Produzione:** https://portalenexus.it, versione `b677792` (27/12,
fino a V74), ancora pre-produzione, con reCAPTCHA acceso · **Collaudo:**
[docs/test/collaudo.md](../../test/collaudo.md): T-75, 3 prove, tutte riuscite; in più T-26.3, aperta dal 22/11.

> Documento unico e asincrono: review (§1–§6), retrospettiva (§7), decisioni da prendere (§8) e proposta per il dopo
> (§9). La storia è chiusa e la change archiviata nella PR di chiusura (#324); T-75.3 è nella #325.

---

## 1. Sintesi

| | |
|---|---|
| **Obiettivo dello sprint** | La pagina di accesso e «Password dimenticata» riconoscono i programmi automatici con reCAPTCHA, senza un passo in più per le persone. |
| **Esito** | ✅ **Raggiunto.** US-1316 è fatta, collaudata sul PC e in produzione dal 27/12. Resta da controllare che la chiave segreta di produzione sia quella giusta (§8.3). |
| **Impegno / completato** | 8 punti al planning; completati **8** (1 storia su 1) |
| **Durata** | Pianificato per tre giorni (27 – 29/12), finito il primo giorno: planning, collaudo sul PC, merge e accensione in produzione il 27/12 |
| **Extra** | Senza punti: niente `interest-cohort` nella Permissions-Policy (#321, l'avviso l'hai trovato tu nel collaudo); `backend/mvnw.cmd` salvato con i fine riga giusti (#327); T-26.3 chiusa dopo più di un mese (#326) |
| **Velocity** | Sprint 1: 21 · 2: 25 · 3: 21 · 4: 24 · 5: 21 · 6: 20 · 7: 31 · 8: 23 · 9: 25 · 10: 22 · 11: 15 · 12: 21 · 13: 22 · 14: 29 · 15: 27 · 16: 18 · 17: 29 · 18: 23 · 19: 10 · 20: 8 · 21: 11 · 22: 22 · 23: 21 · 24: 23 · 25: 33 · 26: **8** · media 21,3 |
| **PR unite** | 9: #319 (il planning), #320 (la storia), #324 (la chiusura), #325 (T-75.3), #326 (T-26.3), #321 (`interest-cohort`), #327 (`mvnw.cmd`), #322 e #323 (Dependabot). Prima dello sprint, il 26/12: #317 (T-73.2 e T-73.3) e #318 (la storia nel backlog). Aperta: questa |
| **Migrazioni del database** | Nessuna. La prossima è **V75** |
| **Deploy** | Due, il 27/12, dello stesso `b677792`: il primo ha portato l'immagine di Keycloak con l'estensione, con reCAPTCHA spento; il secondo, dopo lo script della CSP e le chiavi nel `.env`, lo ha acceso |
| **CI** | 25 run dal 27/12, tutti verdi. Un guasto venuto da fuori: Maven Central ha risposto «429, troppe richieste» nel job Backend della #321, rilanciato. Il controllo dei backup (2 su 2) e il controllo del sito (1 su 1) verdi |

## 2. Cosa è stato consegnato

| ID | Storia | Punti | PR | In una frase |
|---|---|---|---|---|
| US-1316 | reCAPTCHA sull'accesso e su «Password dimenticata» | 8 | [#320](https://github.com/maubernardi/nexus/pull/320), [#324](https://github.com/maubernardi/nexus/pull/324), [#325](https://github.com/maubernardi/nexus/pull/325) | Google dà un punteggio a chi invia il modulo: sotto 0,4 la richiesta è rifiutata con un messaggio; le persone non hanno caselle né immagini, e il simbolo di reCAPTCHA è in basso a destra. |
| — | Niente `interest-cohort` (senza punti) | — | [#321](https://github.com/maubernardi/nexus/pull/321) | La Permissions-Policy del sito non nomina più una funzione che Chrome non riconosce: l'avviso in console sparisce. |
| — | `mvnw.cmd` con i fine riga giusti (senza punti) | — | [#327](https://github.com/maubernardi/nexus/pull/327) | Il file è salvato come vuole `.gitattributes` e non risulta più modificato appena estratto. |
| — | T-26.3, il controllo del mattino (senza punti) | — | [#326](https://github.com/maubernardi/nexus/pull/326) | Il segnale del backup arriva a Healthchecks.io e GitHub resta la seconda rete. |

## 3. Cosa vedrai in produzione

Hai collaudato la storia sul PC, con le chiavi di prova di Google, prima del merge, e poi in produzione.

- **T-75.1** l'accesso con reCAPTCHA. ✅
- **T-75.2** il rifiuto. ✅ I passi 7 e 8 li consideri fatti.
- **T-75.3** in produzione. ✅ Manca il controllo della chiave segreta (§8.3).

Da sapere:
- **Dove c'è reCAPTCHA**: sulla pagina di accesso e su «Password dimenticata». Le altre pagine di Keycloak (l'invito,
  il cambio della password) si aprono da un link nell'email o dopo l'accesso, e restano senza.
- **Chi viene rifiutato** vede «Non siamo riusciti a verificare che sei una persona. Riprova; se succede ancora, scrivi
  all'amministratore di NEXUS.». Nella pagina «Accessi non riusciti» e negli accessi dell'utente il rifiuto compare
  come «Non riuscito: controllo anti-robot». Un rifiuto non conta per il blocco dopo 5 password sbagliate.
- **Il rifiuto su «Password dimenticata»** finisce solo nel log di Keycloak, non nel registro degli accessi (§8.2).
- **Se Google non risponde, o la chiave segreta è sbagliata**, si entra lo stesso: il log di Keycloak lo dice con
  «controllo saltato» (§8.3).
- **La soglia** si cambia con `NEXUS_RECAPTCHA_THRESHOLD` nel `.env`, poi un deploy dello stesso commit. Per spegnere
  reCAPTCHA si svuotano le due chiavi e si rifà il deploy.
- **Le verifiche gratuite** sono 10.000 al mese; finite quelle si entra lo stesso, come quando Google non risponde.
- **La privacy**: il parere del DPO della cooperativa e l'informativa aggiornata sono ancora da fare (tua scelta del
  26/12).

Le prove sono 349, e ne sono spuntate 244.

## 4. Qualità

| | Fine Sprint 25 | Fine Sprint 26 |
|---|---|---|
| Backend – unit | 322 | 324 |
| Backend – integrazione (PostgreSQL e Keycloak veri) | 931 | 931 |
| Frontend – componenti (tutti con controllo axe) | 541 | 541 |
| Estensione di Keycloak – unit | — | 18 |
| Prove da capo a fondo nella CI, a ogni PR | backup e ripristino, aggiornamento di PostgreSQL, ambiente di collaudo, profilo utente di Keycloak, azzeramento, ruoli del realm, precache del service worker | in più: reCAPTCHA sull'immagine vera di Keycloak con un Google finto (10 scenari, e il log senza chiavi, segni, username né IP) e lo script della CSP su un server finto |

Da segnalare:
- **Un'estensione nostra dentro Keycloak**: Keycloak ha reCAPTCHA solo nella registrazione, che in NEXUS è spenta.
  L'estensione sostituisce i due autenticatori con lo stesso nome. Se un aggiornamento di Keycloak cambia questo
  comportamento, le prove sull'immagine falliscono prima del deploy (EN-6).
- **Un controllo che lascia passare in caso di errore è difficile da provare in produzione**: con una chiave segreta
  sbagliata si entra come con quella giusta. T-75.3 non lo distingue (§7, §8.3).

## 5. Decisioni prese durante lo sprint

- **Le scelte della storia** (26/12, prima del planning):
  - reCAPTCHA invisibile (v3), sull'accesso e su «Password dimenticata»;
  - si entra lo stesso se il server non riesce a verificare con Google;
  - acceso subito, con il parere del DPO dopo;
  - soglia 0,4, con il rifiuto attivo da subito;
  - un modulo senza il segno di Google è rifiutato, e un rifiuto non conta per il blocco.
- **US-1316 anticipata** nello Sprint 26, da sola (27/12).
- **Il simbolo di reCAPTCHA** in basso a destra, al posto del testo «Questo sito è protetto da reCAPTCHA.» (27/12,
  nel collaudo della #320).
- **Via l'avviso `interest-cohort`** dalla console (27/12, #321).
- **I passi 7 e 8 di T-75.2** considerati fatti (27/12).
- **reCAPTCHA in produzione lo stesso giorno** (27/12): deploy, script della CSP, chiavi nel `.env` e secondo deploy.
- **I fine riga di `mvnw.cmd`** sistemati nel repository (27/12, #327).

## 6. Stato del prodotto rispetto alla roadmap

- **R1, R2, R3 e R5 sono complete.**
- **R4 (produzione)**: 53 storie su 54, 261 punti su 269. Resta la revisione UX/UI (US-1305, 8 punti), che non è
  Ready: il 20/11 hai deciso di farla dopo le prime settimane d'uso reale.
- **Nel backlog non ci sono storie Ready**: il dopo si decide con te (§8.4).
- **L'uso vero non è ancora cominciato**: la produzione resta pre-produzione fino all'azzeramento (T-68.5), nella data
  che scegli tu.

## 7. Retrospettiva

**Cosa ha funzionato**
- **Una storia da 8 punti in un giorno**: planning, implementazione, collaudo sul PC, merge e accensione in produzione
  il 27/12.
- **Il collaudo con le chiavi di prova vere**: hai visto sul PC sia l'accesso riuscito (0,9) sia il rifiuto (0,1),
  con Google vero, prima del merge.
- **I ritocchi del collaudo nello stesso giorno**: il simbolo al posto del testo, e l'avviso `interest-cohort` tolto.
- **Il Google finto nella CI**: dieci scenari sull'immagine vera di Keycloak, compresi Google che non risponde e il
  modulo senza segno; a ogni aggiornamento di Keycloak si riprovano da soli.
- **T-26.3 chiusa**, aperta dal 22/11: il controllo del mattino ora non dipende dagli orari di GitHub.

**Cosa non ha funzionato**
- **T-75.3 non dimostra che la chiave segreta sia giusta**: l'accesso riesce anche con una chiave sbagliata, perché
  in caso di errore si entra lo stesso. La prova andava pensata con un passo che distingue «funziona» da «saltato».
- **Il comando incompleto nel passo 1 di T-75.3**: c'era solo il nome dello script, e `./keycloak-recaptcha-csp.sh`
  ha dato «Permission denied». Corretto nella #325.
- **Le chiavi nella console di Google**: ti ho indicato due strade, e quella con «Reveal» era disattivata. La finestra
  della scheda Integration funzionava, ma il suo avviso faceva pensare di sbagliare. Andava detto prima che l'avviso
  è previsto e che la nostra verifica è proprio quella «precedente».
- **Il checkout fermo su `mvnw.cmd`**: un file con i fine riga sbagliati nel repository bloccava i cambi di branch, e
  ci sono voluti più tentativi. Ora è corretto alla radice (#327).

**Azioni**

| # | Azione | Chi |
|---|---|---|
| A67 | Nel collaudo, ogni comando da lanciare sul server è completo e si copia così com'è (`sudo bash …`, la cartella) | Team |
| A68 | Per un controllo che lascia passare in caso di errore, la prova in produzione ha un passo che distingue «riuscito» da «saltato» | Team |
| A69 | Quando ti guido in una console esterna, dico prima quale strada è documentata e quali avvisi vedrai | Team |
| A45 … A66 | (confermate) | Team |

## 8. Da decidere

### 8.1 Chiusura dello Sprint 26
*Proposta:* Sprint 26 chiuso con velocity **8**: l'impegno del planning, tutto fatto. La media scende a 21,3: lo
sprint era piccolo per tua scelta.

> ✅ **Deciso (PO, 27/12):** Sprint 26 chiuso con velocity 8.

### 8.2 Le scelte fatte nella storia
Le hai viste nel collaudo, ma non me le hai confermate esplicitamente:
- **Il testo del rifiuto**: «Non siamo riusciti a verificare che sei una persona. Riprova; se succede ancora, scrivi
  all'amministratore di NEXUS.».
- **Una chiave segreta sbagliata vale come Google che non risponde**: si entra lo stesso, con «controllo saltato» nel
  log di Keycloak. Un segno di Google mancante, scaduto o di un'altra pagina è invece rifiutato.
- **Nessun avviso quando il controllo viene saltato**: lo dice solo il log di Keycloak.
- **I rifiuti su «Password dimenticata»** finiscono solo nel log di Keycloak: il registro degli accessi raccoglie gli
  accessi, non le richieste di una password nuova.
- **La soglia** si cambia nel `.env` e vale dopo un deploy dello stesso commit, senza un rilascio nuovo.

*Proposta:* confermarle tutte. Quella che non va diventa una storia nuova.

> ✅ **Deciso (PO, 27/12):** confermate tutte.

### 8.3 Il controllo della chiave segreta di produzione
Con la chiave segreta giusta, Google risponde e il log di Keycloak non scrive niente: le verifiche riuscite non vanno
nel log, per non riempirlo. Con una chiave sbagliata, a ogni accesso il log scrive «controllo saltato» con il codice
di Google (per esempio `invalid-input-secret`). Il passo 2 di T-75.3 guardava il log prima del tuo accesso,
quindi non poteva vederlo.

*Proposta:* un passo in più, T-75.4. Dopo un tuo accesso, sul server:

```bash
cd /opt/nexus/current && sudo docker compose --env-file /opt/nexus/.env --env-file release.env \
  logs keycloak | grep reCAPTCHA
```

**Atteso:** la riga «reCAPTCHA acceso nel realm nexus, soglia 0.40» e nessuna riga «controllo saltato». Le righe
«rifiutato», se ci sono, sono richieste respinte e vanno bene. Se compare «controllo saltato», la riga dice il
motivo: con `invalid-input-secret` la chiave segreta nel `.env` è sbagliata, si corregge e si rifà il deploy. Scrivo
T-75.4 nel collaudo con la decisione.

> ✅ **Deciso (PO, 27/12):** T-75.4 nel collaudo, da fare dopo un tuo accesso.

### 8.4 Che cosa fare dopo
Nel backlog non ci sono storie Ready. Resta la revisione UX/UI (US-1305), che hai deciso di fare dopo le prime
settimane d'uso reale. Il 26/12 hai chiesto più controlli sull'accesso, e reCAPTCHA era il primo.

| | Cosa | Punti | A favore | Contro |
|---|---|---|---|---|
| **A** | **Prima l'uso vero**: l'azzeramento (T-68.5) nella data che scegli, poi le prime settimane d'uso danno il materiale per US-1305 | — | È la tua decisione del 20/11; ci sono le feste | Niente di nuovo finché gli utenti non cominciano |
| **B** | **Altri controlli sull'accesso**: una sessione di raccolta con te, per esempio un secondo fattore per l'ADMIN o un avviso per email quando si entra da un dispositivo nuovo. Cosa offre già Keycloak lo verifico prima della sessione | da stimare | Continua quello che hai cominciato con reCAPTCHA, prima dell'uso vero | Altre storie prima di aver visto come va reCAPTCHA |
| **C** | **Storie nuove dalla cooperativa**: una sessione di raccolta, come quella del 30/11 sul tutoraggio | da stimare | Il backlog torna a riempirsi | Serve prima il confronto con il committente |

*Proposta:* **A**, con la sessione B quando hai tempo, senza impegno di sprint: le storie che ne escono restano nel
backlog finché non le scegli.

> ✅ **Deciso (PO, 27/12):** **A**, prima l'uso vero; la sessione B quando hai tempo.

## 9. Dopo lo Sprint 26 (proposta)

> ✅ **Deciso (PO, 27/12)** con la proposta A (§8.4): nessuno sprint con punti finché non comincia l'uso vero.

Con la proposta A non c'è uno sprint con punti finché non comincia l'uso vero. Intanto, senza punti: T-75.4 (§8.3), le
PR di Dependabot e l'aiuto per i passi sul server (T-68.5, T-10.1). Lo Sprint 27 lo pianifichiamo insieme, partendo da
US-1305 o dalle storie della sessione B.

## 10. Azioni a carico del PO

- [x] Unire le PR dello sprint, fino alla #327 (27/12).
- [x] Decidere i punti §8.1 … §8.4 (27/12: tutte le proposte).
- [x] Il controllo della chiave segreta di produzione, dopo un tuo accesso (§8.3, T-75.4): fatto il 27/12.
- [ ] Unire questa PR dopo le decisioni.
- [ ] Cancellare su GitHub i branch già uniti: `docs/sprint-26-planning`, `feat/us-1316`, `docs/us-1316-chiusura`,
  `docs/t-75-3-produzione`, `docs/t-26-3-healthchecks`, `fix/permissions-policy-interest-cohort`,
  `fix/mvnw-cmd-line-endings`, e quelli rimasti dagli sprint precedenti: `docs/us-1316-recaptcha`,
  `docs/review-sprint-25`, `docs/avvisi-produzione`, `docs/t-69-4-produzione`, `fix/ci-cache-maven`,
  `fix/ci-backup-archivio-alterato` e quattro di Dependabot.
- [ ] (US-1316) L'informativa: ora è US-1317, in attesa della risposta a Q25. Il 29/12 hai deciso che reCAPTCHA è
  uno strumento tecnico, senza consenso né banner, e che il progetto Google Cloud resta tuo.
- [x] L'azzeramento (T-68.5, 28/12): da lì i dati in produzione sono veri.
- [ ] (dagli sprint precedenti) Le valutazioni a mano delle partite IVA; la PWA sul telefono (T-10.1); gli enti in
  «Cataloghi»; i 10 anni della conservazione e i 30 giorni dei backup nel registro dei trattamenti, con il DPO; il
  blocco dello schermo dei PC del Call Center; il tutoraggio da accendere nei progetti che lo fanno e le tipologie di
  incontro vere.
