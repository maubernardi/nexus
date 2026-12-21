## Why

Il PO deve sapere che il sito non risponde, o che manca il backup della notte, prima di chi usa NEXUS. Oggi lo dicono i
controlli pianificati di GitHub, che non bastano: dall'8/11 il controllo del sito parte 2 o 3 volte al giorno invece
di 72, e quello del backup delle 9:07 parte tra le 16 e le 21 (review dello Sprint 17, §8.2). Il PO ha scelto
UptimeRobot per il sito e Healthchecks.io per il backup, con i piani gratuiti (review dello Sprint 18, §8.2; US-1311).

## What Changes

- **Un indirizzo pubblico di stato**, `/api/v1/status`, che risponde solo «attivo» se il backend e il suo database
  rispondono, e «non attivo» altrimenti: senza accesso, senza dati, senza versione. Serve perché il piano gratuito di
  UptimeRobot non controlla la risposta 401 dell'API.
- **UptimeRobot**, configurato dal PO con le istruzioni del README: ogni 5 minuti, giorno e notte, controlla la PWA,
  Keycloak e l'indirizzo di stato; se un controllo fallisce manda un'email al PO.
- **Il segnale del backup**: il servizio di backup manda a Healthchecks.io un segnale quando parte, uno quando riesce e
  uno quando fallisce. Healthchecks.io, configurato dal PO, aspetta il segnale di riuscita entro le 9, ora italiana:
  se non arriva, o se arriva quello di fallimento, manda un'email al PO.
- L'indirizzo del segnale sta solo nel `.env` del server e non compare nei log. Senza indirizzo il backup funziona come
  oggi e lo stato lo dice.
- I controlli di GitHub (US-1307, US-1302) restano come seconda rete. T-26.3 si riscrive con Healthchecks.io.

## Capabilities

### New Capabilities

Nessuna.

### Modified Capabilities

- `deployment`: indirizzo pubblico di stato, controllo continuo del sito, segnale del backup.

## Non-goals

- Creare gli account o configurare i controlli al posto del PO: gli account sono suoi (US-1311).
- Togliere i controlli di GitHub.
- Avvisi via SMS, chat o telefonate: basta l'email.
- Una pagina pubblica con lo stato del servizio per gli utenti.

## Impact

- **Nessuna migrazione.**
- Backend: una risorsa pubblica nuova, aggiunta ai percorsi senza accesso; usa lo stato di salute che già decide se il
  backend è pronto (database e disco; l'SMTP è escluso).
- Immagine `nexus-backup`: `curl` e i tre segnali; una variabile nuova nel `.env` e nel `compose.yaml` del server.
- CI: la prova del backup riceve i segnali con un servizio finto e controlla l'ordine, il fallimento e i log.
- README: istruzioni per gli account e i controlli; collaudo nuovo e T-26.3 riscritta.
- Servizi esterni: ricevono solo gli indirizzi pubblici del sito e i segnali, senza dati (US-1311).
- Frontend: nulla. **PWA:** l'indirizzo di stato è sotto `/api`, quindi non passa dalla cache.
