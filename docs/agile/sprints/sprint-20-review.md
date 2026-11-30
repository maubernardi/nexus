# Sprint 20 — Review, retrospettiva e planning

**Sprint:** 28 – 30 novembre 2026, concluso il 30/11 · **Review:** 30/11/2026 · **Partecipanti:** Mauro Bernardi
(Product Owner), team di sviluppo (Claude Code) · **Produzione:** https://portalenexus.it, versione `0cd6ed1`, ancora
pre-produzione · **Collaudo:** [docs/test/collaudo.md](../../test/collaudo.md): tutte le prove dello sprint riuscite
(T-42, T-43, T-44: 13 prove).

> Documento unico e asincrono: review (§1–§6), retrospettiva (§7), decisioni (§8) e planning dello Sprint 21 (§9). Le
> storie sono già chiuse e le change archiviate nelle PR di chiusura (#226, #228, #230). Le decisioni di §8 le hai già
> prese in chat il 30/11; resta da confermare l'elenco della Home (§8.3), che non blocca lo Sprint 21.

---

## 1. Sintesi

| | |
|---|---|
| **Obiettivo dello sprint** | I dati inseriti per sbaglio si correggono dall'app, senza chiedere a nessuno di intervenire sul database. |
| **Esito** | ✅ **Raggiunto.** Le tre correzioni della ricerca A42 sono in produzione dal 30/11. La raccolta delle novità (C) è fatta: 15 storie nuove nel backlog. |
| **Impegno / completato** | 8 punti al planning; completati **8** (3 storie su 3) |
| **Extra** | Raccolta delle novità: ruoli sovrapponibili e tutoraggio, 15 storie e 59 punti nella nuova release R5 (#231) |
| **Velocity** | Sprint 1: 21 · 2: 25 · 3: 21 · 4: 24 · 5: 21 · 6: 20 · 7: 31 · 8: 23 · 9: 25 · 10: 22 · 11: 15 · 12: 21 · 13: 22 · 14: 29 · 15: 27 · 16: 18 · 17: 29 · 18: 23 · 19: 10 · 20: **8** · media 21,8 |
| **PR unite** | 8: #224 (review dello Sprint 19), #225 e #226 (US-309), #227 e #228 (US-804), #229 e #230 (US-606), #231 (raccolta). Aperte: nessuna |
| **Migrazioni del database** | 1: **V58** (esclusioni tolte, in sola aggiunta). La prossima è **V59** |
| **Deploy** | 3, il 30/11: `8ca5674` (US-309), `5b6c2ce` (US-804), `0cd6ed1` (US-606, con V58) |
| **CI** | Verde in tutte le PR unite; un rilancio per un limite di Maven Central (429) sulla #227 |

## 2. Cosa è stato consegnato

| ID | Storia | Punti | PR | In una frase |
|---|---|---|---|---|
| US-309 | Correzione del progetto e della mansione richiesta di una segnalazione | 3 | [#225](https://github.com/maubernardi/nexus/pull/225), [#226](https://github.com/maubernardi/nexus/pull/226) | Il Tutor corregge progetto e mansione fino alla proposta all'azienda; nella segnalazione riaperta solo la mansione. |
| US-804 | Correzione dell'appuntamento registrato | 2 | [#227](https://github.com/maubernardi/nexus/pull/227), [#228](https://github.com/maubernardi/nexus/pull/228) | Il Tutor corregge la nota dell'appuntamento finché è in «Appuntamento»; la nota in vigore si vede nella proposta. |
| US-606 | Togliere l'esclusione di un'azienda per una segnalazione | 3 | [#229](https://github.com/maubernardi/nexus/pull/229), [#230](https://github.com/maubernardi/nexus/pull/230) | Il Call Center toglie un'esclusione con il motivo: l'azienda torna tra le compatibili e l'esclusione resta tra le tolte. |

## 3. Cosa vedi in produzione

Le tre storie le hai collaudate sul PC con i dati finti. In produzione, ancora pre-produzione, non c'è stato un controllo
manuale.

- **T-42** correzione di progetto e mansione, sul PC. ✅
- **T-43** correzione della nota dell'appuntamento, sul PC. ✅
- **T-44** togliere l'esclusione, sul PC. ✅

Le prove sono 203, e ne sono spuntate 99.

## 4. Qualità

| | Fine Sprint 19 | Fine Sprint 20 |
|---|---|---|
| Backend – unit | 258 | 258 |
| Backend – integrazione (PostgreSQL e Keycloak veri) | 620 | 646 |
| Frontend – componenti (tutti con controllo axe) | 390 | 399 |
| Prove da capo a fondo nella CI, a ogni PR | backup e ripristino, aggiornamento di PostgreSQL, ambiente di collaudo, profilo utente di Keycloak | uguali |

Da segnalare:
- **Le esclusioni tolte non si perdono** (V58): passano in una tabella in sola aggiunta, come il diario delle note. La
  pulizia della demo la svuota, e il suo test la riempie prima, per provarlo davvero.
- **Due operatori che tolgono insieme la stessa esclusione**: la riga è bloccata finché il primo non finisce, e il
  secondo riceve un avviso. Lo hai provato con due schede (T-44.3).
- **Smartphone**: in US-804 la prova a 390 pixel ha trovato uno sconfinamento di 19 pixel che c'era già, sul pulsante
  dell'appuntamento fallito. Ora il testo va a capo.

## 5. Decisioni prese durante lo sprint

- **US-309** (28/11): una volta inviata, la segnalazione la corregge solo il Tutor fino alla proposta; Call Center e
  Admin no. Nella segnalazione riaperta si corregge solo la mansione, il progetto resta.
- **US-804** (30/11): la nota corretta è obbligatoria e quella in vigore si vede nei dati della proposta.
- **Raccolta (C)** (30/11): ruoli sovrapponibili e tutoraggio, con le risposte alle domande R1–R5, P1–P14 e Q14–Q20 nel
  [backlog](../product-backlog.md). Il processo si chiama **tutoraggio**, come aveva già scelto la cooperativa.

## 6. Stato del prodotto rispetto alla roadmap

- **R4 (produzione)**: restano US-1301 (prova della PWA, a cura tua), US-1305 (revisione UX/UI, sprint dedicato),
  US-1311 (avvisi su sito e backup, la riprendi tu) e US-1313 (azzeramento, senza data).
- **R5 (ruoli sovrapponibili e tutoraggio)**, nuova: 15 storie, 59 punti. Pronte: i ruoli (US-117, US-118, US-119), il
  codice fiscale (US-207), la conservazione a 10 anni (US-1314) e sette storie del tutoraggio. Restano in attesa la
  Home (US-1315, §8.3), la segnalazione collegata (US-1407, Q21) e lo spostamento del tutoraggio (US-1409).

## 7. Retrospettiva

**Cosa ha funzionato**
- **Tre storie in tre giorni**, ognuna collaudata al primo colpo sul tuo PC, con tre deploy nello stesso giorno.
- **Il controllo dei conflitti (A46) ha funzionato**: la #228 e la #229 toccavano righe vicine dello sprint. L'ho visto
  prima di aprire la PR e ho spostato quella modifica nella chiusura.
- **La raccolta**: tre giri di domande e risposte in chat, e il backlog è ripartito con 15 storie e le parole giuste.

**Cosa non ha funzionato**
- **Ho cancellato il branch di una PR non ancora unita** (#227, 30/11). Avevo messo la verifica dello stato e la pulizia
  nello stesso comando. La PR risultava aperta, ma la pulizia è partita lo stesso, e GitHub ha chiuso la PR. Ho
  ripristinato branch e PR, senza perdere nulla. Era la terza volta: ora verifico lo stato in un comando a sé e pulisco
  solo dopo averlo letto, e da allora è andata bene su #228…#231.
- **La sessione si è chiusa all'improvviso** e Docker Desktop si è spento con lei: me ne sono accorto solo quando
  servivano i test d'integrazione.

**Azioni**

| # | Azione | Chi |
|---|---|---|
| A51 | Dopo «PR unita»: lo stato MERGED si verifica in un comando a sé; branch e pulizia solo dopo averlo letto. Se è OPEN, lo dico e non tocco nulla | Team |
| A52 | Dopo una ripartenza della sessione, prima di tutto controllo Docker, l'ambiente di collaudo e i processi rimasti aperti | Team |
| A45 … A50 | (confermate) | Team |

## 8. Decisioni

### 8.1 Chiusura dello Sprint 20
> ✅ **Deciso (PO, 30/11):** Sprint 20 chiuso con velocity **8**: le tre storie sono fatte, collaudate e in produzione,
> e la raccolta è fatta.

### 8.2 Che cosa fare nello Sprint 21
> ✅ **Deciso (PO, 30/11):** si comincia con i **ruoli**: US-117 e US-118, 11 punti (§9). Le basi del tutoraggio
> (US-207, US-1401, US-1402) vengono dopo.

### 8.3 La Home con i pulsanti principali (US-1315, Q18)
Mi hai chiesto l'elenco per ruolo: quattro pulsanti grandi e qualche collegamento più piccolo sotto.

| Ruolo | Pulsanti grandi | Più piccoli |
|---|---|---|
| **Tutor** | Nuova segnalazione · I miei beneficiari (con «Nuovo beneficiario») · I miei tutoraggi (solo nei progetti con il tutoraggio) · Bacheca | Aziende · Le mie richieste di contatto · Coordinamento (solo per i coordinatori) |
| **Operatore** | Coda delle segnalazioni (con quante sono da prendere in carico) · Segnalazioni in carico a me · Richieste di contatto (con quante sono da prendere in carico) · Aziende (con «Nuova azienda») | Bacheca |
| **Admin** | Utenti (con «Nuovo utente») · Progetti e cataloghi · Beneficiari da anonimizzare (con quanti sono) · Modelli dei documenti | Testi dei messaggi · Calendario · Accessi falliti |

Chi ha più ruoli vede un gruppo per ruolo, nell'ordine Tutor, Operatore, Admin. Sotto i pulsanti restano gli elenchi di
oggi, più compatti.

> ⏳ **Da confermare.**

### 8.4 Una domanda nuova sul tutoraggio (Q21)
Nel riscrivere US-1407 è emerso il caso opposto a Q15: un beneficiario in tutoraggio con un Tutor può ricevere una
segnalazione da un altro Tutor, in un altro progetto? *Proposta:* no, come in Q15, con lo stesso avviso.

> ⏳ **Da confermare.** Blocca solo US-1407.

## 9. Sprint 21

**Date:** 1 – 3 dicembre 2026. **Obiettivo:** *una persona può avere più ruoli insieme, e l'Admin serve solo
all'amministrazione.*

| Ordine | ID | Storia | Punti |
|---|---|---|---|
| 1 | US-117 | Più ruoli per lo stesso utente | 8 |
| 2 | US-118 | L'Admin solo per l'amministrazione | 3 |
| | | **Totale** | **11** |

Dettagli in [sprint-21](sprint-21.md).

## 10. Azioni a carico del PO

- [x] Decidere i punti §8.1 e §8.2 (30/11).
- [ ] Confermare l'elenco della Home (§8.3) e Q21 (§8.4).
- [ ] Unire questa PR.
- [ ] (dagli sprint precedenti) Gli account degli utenti, dopo l'azzeramento; il blocco dello schermo dei PC del Call
  Center; i 30 giorni dei backup nel registro dei trattamenti; la prova T-10.1 della PWA sullo smartphone.
