## Why

Decisione del PO del 10/12, nel planning dello Sprint 24: «Teniamo il concetto di "Presa in Carico" per il Tutor.
Usiamo "Acquisizione" per il Call Center». Dallo Sprint 24 la presa in carico del beneficiario da parte del Tutor diventa
la base del diario e delle segnalazioni (US-1413). Il Call Center oggi «prende in carico» segnalazioni e richieste di
contatto con le stesse parole, e nel collaudo le due cose si confonderebbero. Storia **US-406**.

## What Changes

- Nei testi del Call Center **«presa in carico» diventa «acquisizione»**:
  - nella Home, «Coda delle segnalazioni (3 da acquisire)», «Segnalazioni acquisite da me», «Richieste di contatto (1 da
    acquisire)»;
  - nelle viste «Da acquisire» e «Acquisite da me», nel pulsante «Acquisisci», nell'esito «Segnalazione n. 3 acquisita.»
    e nella colonna «Acquisita da»;
  - nel dettaglio, «acquisita da te», «acquisita da …», «non ancora acquisita», «Acquisiscila tu»; nella cronologia
    l'evento «Acquisizione»;
  - nelle richieste di contatto lo stato «Acquisita», «Acquisisci», «Hai acquisito la richiesta di contatto n. …» e
    l'avviso «Acquisita da …»;
  - nell'avviso della disattivazione di un operatore, «Ha 2 ticket acquisiti come operatore».
- Lo stesso nei **messaggi di errore** del backend e nelle descrizioni delle API.
- Gli indirizzi delle viste diventano `?vista=da-acquisire` e `?vista=acquisite`. «/coda» e «/lavorazioni» portano lì
  come prima.
- «Presa in carico» resta solo per il Tutor sul beneficiario (US-1413) e per l'ente («Ente che lo ha in carico», «Enti
  di presa in carico», US-206).

## Capabilities

### New Capabilities

### Modified Capabilities
- `cc-queue`: coda, acquisizione e «Acquisite da me».
- `contact-requests`: acquisizione delle richieste di contatto e stato «Acquisita».
- `ticket-list`: viste «Da acquisire» e «Acquisite da me».
- `home-shortcuts`: pulsanti dell'Operatore.
- `job-matching`: abbinamento ed esclusioni sulle segnalazioni acquisite; «Acquisiscila tu».
- `job-board`: corsia veloce delle segnalazioni speciali acquisite.
- `ticket-detail`: «Acquisizione» nella cronologia.
- `ticket-lifecycle`: segnalazione riaperta allo stesso operatore; notifica all'operatore che l'ha acquisita.
- `notifications`: notifica all'operatore che ha acquisito la segnalazione.
- `user-management`: ticket acquisiti di un operatore disattivato.
- `dev-seed-data`: richiesta di contatto dimostrativa già acquisita.

## Non-goals

- Il comportamento: nessuna regola cambia, solo le parole.
- I nomi dei requisiti e degli scenari delle spec, il codice dell'evento (`TAKE_CHARGE`) e quello dello stato della
  richiesta (`IN_CARICO`): restano, perché non si vedono.
- I testi che l'ADMIN ha già cambiato in «Testi dei messaggi» (US-1204): non cambiano da soli. Nessuno parla di presa in
  carico.

## Impact

- **Frontend**: `it.ts`, gli indirizzi delle due viste, i test.
- **Backend**: messaggi di `ConflictException`, `@Operation` e commenti; nessuna migrazione, nessun cambio di API.
- **Collaudo**: prove T-60 sul PC del PO prima del merge (EN-11).
