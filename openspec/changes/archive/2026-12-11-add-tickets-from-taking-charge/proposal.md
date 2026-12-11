## Why

Decisione del PO del 09/12, con priorità su tutto: «La presa in carico di un beneficiario è FONDAMENTALE sia per il
diario CHE PER LE SEGNALAZIONI». Con US-1413 la presa in carico vale in tutti i progetti; questa storia (**US-1414**)
fa nascere le segnalazioni solo dalla presa in carico. Il 10/12 il PO ha deciso anche che il progetto della segnalazione
non si cambia, che i beneficiari registrati dal Tutor ma non in carico restano in «I miei beneficiari» in sola lettura e
che lo spostamento tra Tutor (US-111) sposta anche la presa in carico.

## What Changes

- **Solo dal beneficiario in carico**: il Tutor segnala, con la segnalazione normale o dalla bacheca, solo un
  beneficiario che ha in carico; prima lo prende in carico, poi inserisce la segnalazione. La segnalazione nasce
  collegata alla presa in carico.
- **Il progetto è quello della presa in carico**: nel modulo il progetto non si sceglie più, si legge; un annuncio
  riservato a un altro progetto non vale per il beneficiario. Dopo l'invio il progetto **non si cambia** (PO, 10/12): la
  correzione resta per la mansione.
- **Il proprietario non ha più diritti**: chi ha registrato il beneficiario lo vede ancora in «I miei beneficiari», in
  sola lettura; la scheda, il CV, ente e case manager li modifica solo il Tutor che lo ha in carico. Dopo la chiusura
  della presa in carico nessuno modifica la scheda finché qualcuno non lo riprende in carico.
- **Nel modulo** i beneficiari non in carico restano nell'elenco con il motivo («da prendere in carico», «in carico a
  te nel progetto …» se lì le segnalazioni sono spente), senza potersi scegliere.
- **Spostamento tra Tutor (US-111)**: con la segnalazione passa al nuovo Tutor anche la presa in carico collegata.
- **Segnalazioni aperte di oggi** (migrazione V70): si collegano alla presa in carico del loro Tutor nello stesso
  progetto; se nessuno ha in carico il beneficiario, ricevono una presa in carico con il Tutor, il progetto e il giorno
  della segnalazione (come per le funzionalità retroattive, PO 10/12).
- **Dopo il censimento** «Apri la scheda» al posto di «Inserisci segnalazione»: il beneficiario appena censito si
  prende in carico dalla scheda (la presa in carico nel censimento è US-208).

## Capabilities

### New Capabilities

### Modified Capabilities
- `ticket-submission`: la segnalazione nasce dalla presa in carico, nel suo progetto, che non si corregge più.
- `tutoring`: la segnalazione collegata nasce con la presa in carico; dopo la chiusura nessuno modifica la scheda.
- `beneficiary-registry`: la scheda, il CV, ente e case manager li modifica solo chi ha in carico il beneficiario; i
  beneficiari registrati restano in «I miei beneficiari» in sola lettura.
- `job-board`: la candidatura vale solo per un beneficiario in carico, nel progetto della presa in carico.
- `ticket-transfer`: lo spostamento della segnalazione sposta anche la presa in carico collegata.
- `dev-seed-data`: le segnalazioni demo aperte hanno la loro presa in carico.

## Non-goals

- La presa in carico obbligatoria nel censimento e i dati facoltativi del censimento: US-208.
- Togliere il proprietario dal modello dati: resta come «chi lo ha registrato», per la visibilità e l'anonimizzazione.
- Cambiare il progetto di una presa in carico: per un altro progetto si chiude e si riapre.
- Rinominare nel codice, nelle API e nel database `tutoring` in «presa in carico».

## Impact

- **Database**: migrazione **V70**, solo dati (prese in carico per le segnalazioni aperte e collegamenti); nessuno
  schema cambia. Script del seed `R__seed_09_taking_charge.sql` con la stessa regola per i dati demo.
- **Backend**: controlli di `POST /tickets` e `POST /tickets/special`; correzione del progetto rifiutata
  (`canCorrectProject` sempre falso); modifica della scheda e del CV solo al Tutor della presa in carico;
  `inChargeProject` nell'elenco dei beneficiari del Tutor; spostamento della presa in carico in US-111.
- **Frontend**: progetto in sola lettura nel modulo e nella candidatura; motivi nell'elenco dei beneficiari; testi della
  correzione e della conferma del censimento; collegamento «Inserisci una segnalazione» senza progetto.
- **Accessibilità (WCAG 2.2 AA)**: il progetto letto è testo sotto la sua etichetta, con l'errore del server collegato
  dal riepilogo; le opzioni non selezionabili dicono il motivo in testo; test `expectNoAxeViolations` sui moduli.
- **PWA**: nessun impatto (nessuna API in cache).
- **Collaudo**: prove T-62 sul PC del PO prima del merge (EN-11).
