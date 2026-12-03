# Conservazione dei dati dei beneficiari

**Storie:** US-1303 (Sprint 10), US-1314 (Sprint 22), US-1403 (Sprint 23) · **Aggiornato il:** 02/12/2026 · **Per:** il
registro dei trattamenti, da rivedere con il DPO della cooperativa.

## Regola

I dati dei beneficiari si conservano per **10 anni** dall'ultima attività (PO, 30/11/2026). Vale per tutti i
beneficiari, in tutti i progetti.

L'ultima attività è la più recente tra:

- l'ultimo cambiamento di una sua **segnalazione** (stato, presa in carico, proposta, correzione…);
- l'ultimo cambiamento di una **scheda del tirocinio** nata da una sua segnalazione;
- l'ultimo **avvio di un tutoraggio**, quando è registrato (US-1403): la data di avvio la sceglie il Tutor e può
  essere passata;
- l'ultimo **incontro del diario** registrato o corretto (US-1404);
- per chi non ha mai avuto né segnalazioni né tutoraggi, la **registrazione** del beneficiario.

La sola modifica della scheda del beneficiario (per esempio un recapito corretto) **non conta**: non fa ripartire i
10 anni.

## Motivo dei 10 anni

Motivo **cautelativo** (PO, 01/12/2026): «occorre poter risalire all'indietro ai dati per un po' di tempo». Con il
tutoraggio il beneficiario è seguito nel tempo, e la sua storia deve restare disponibile più a lungo. Per ora 10 anni;
si valuterà se ridurli.

Fino al 30/11/2026 il periodo era di 2 anni dall'ultima attività, scheda compresa (US-1303).

## Come funziona

1. **Ogni notte** (alle 2:30, ora italiana) NEXUS segna «Da anonimizzare» chi non ha attività da più di 10 anni. Il segno
   non cancella nulla e non conta come attività.
2. Il **Tutor** che ha il beneficiario, oppure l'**ADMIN**, decide:
   - **anonimizzare**, dopo una conferma;
   - oppure **tenere i dati per sempre**, con un motivo obbligatorio.
3. Una nuova attività sulle segnalazioni, l'avvio di un tutoraggio o un incontro del diario toglie il segno. Lo toglie
   anche il controllo della notte quando il periodo si allunga: chi era stato segnato con i 2 anni e non è fermo da 10
   non è più da anonimizzare.
4. Ogni passaggio (segno, segno tolto, anonimizzazione, dati tenuti con il motivo) è nell'audit, senza valori
   personali.

## Cosa si cancella con l'anonimizzazione

- **Beneficiario**: di nome e cognome restano le iniziali (Mario Rossi → M R). Si cancellano codice fiscale, email,
  telefono, vincoli, CV, ente di presa in carico e dati del case manager.
- **Schede dei tirocini**: si cancellano codice fiscale, data e luogo di nascita, residenza e note.
- **Diario degli incontri** (US-1404): si cancellano le note; restano data e tipologia di ogni incontro.
- **Restano**, per le statistiche: anno di nascita, genere, cittadinanza, zona, titolo di studio, patente, lingue ed
  esiti delle segnalazioni.

Un beneficiario anonimizzato non si modifica più e non si segnala più. Non si torna indietro.

## Backup

Un dato cancellato o anonimizzato resta nei backup cifrati fino a **30 giorni**, poi sparisce con la loro rotazione
(vedi README, «Backup del database»).

## Parametri

| Parametro | Valore | Dove |
|---|---|---|
| `RETENTION_PERIOD` | `P10Y` (predefinito) | variabile d'ambiente del backend |
| `RETENTION_CRON` | `0 30 2 * * *`, ora di Roma | variabile d'ambiente del backend; nel collaudo sul PC ogni 2 minuti |
