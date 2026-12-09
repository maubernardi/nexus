# NEXUS — Roadmap

Release orientate a un **obiettivo verificabile online** su https://portalenexus.it. Le storie di ogni release sono nel
[Product Backlog](product-backlog.md); l'ordine dentro la release lo decide il Product Owner a ogni planning.
Con sprint corti di 3 giorni (dal 05/10), la durata delle release si stimerà dalla velocity misurata.

| Release | Obiettivo | Epiche principali | Punti | Esito atteso |
|---|---|---|---|---|
| **R0** ✅ | Fondamenta | infrastruttura, modello dati, deploy, restyle | — | demo online con login e shell (Sprint 0, completato) |
| **R1** | Flusso base: dalla segnalazione alla proposta | E2, E3, E4 (coda), E5, E6, audit (EN-2, EN-4), zone di Firenze (EN-3), CI (EN-5) | 78 | il tutor registra e segnala un beneficiario; il Call Center lo prende in carico e lo abbina a una mansione (PROPOSTA_AZIENDA) |
| **R2** ✅ | Proposta, timer, appuntamenti, bacheca, fast-track | E7, E8, E9, E4 (fast-track), E12 (in app), calendario unico (US-107), cataloghi (US-106) | 69 | ciclo completo fino all'appuntamento, con timer, rilancio in bacheca e segnalazioni speciali |
| **R3** ✅ | Tirocinio e chiusura | E10, E11, E12 (email), tipi di tirocinio (US-108), dati dell'azienda per i documenti (US-506), cataloghi del report (US-109) | 40 | Convenzione e Progetto Formativo in Word, report di restituzione, audit trail, email (completata nello Sprint 8, sulla demo dal 05/11; US-205 senza release) |
| **R4** | Produzione | E1, E13 | 86 | gestione utenti, backup, GDPR, UX, sicurezza; go-live con dati reali |
| **R5** | Ruoli sovrapponibili, presa in carico e tutoraggio | E1 (ruoli), E2 (codice fiscale, censimento), E4 (acquisizione), E13 (conservazione, Home), E14 | 95 | una persona con più ruoli; il Tutor segue il beneficiario nel tempo con il diario degli incontri, nei progetti che lo prevedono (raccolta dello Sprint 20, PO 30/11); ogni beneficiario censito è preso in carico da un Tutor, e da lì partono diario e segnalazioni; Supervisore e Coordinatore scaricano in Excel i numeri del progetto (PO, 09/12) |

## Prerequisiti da preparare in anticipo (lato cooperativa)

Servono prima delle release indicate (vedi le domande aperte nel backlog):
- **R2**: regole su rifiuti, scadenze, calendario e notifiche decise il 01/10 (Q1–Q4, Q8, Q9, Q13).
- **R3**: template Word reali, campi della scheda amministrativa e modalità di modifica dei modelli (Q5), voci definitive dei menu del report (Q6), casella email di invio.
- **R4**: tipologie di mansione reali (Q10), elenco utenti da creare. Conservazione dei dati: parametrica, 2 anni (Q7).
