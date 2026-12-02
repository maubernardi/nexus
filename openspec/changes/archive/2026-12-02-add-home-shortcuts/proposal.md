## Why

Storia **US-1315** (Sprint 22), dalla raccolta dello Sprint 20 (PO, 30/11). Oggi la Home è l'elenco delle segnalazioni:
per arrivare alle altre funzioni si passa dal menu. Con i ruoli sommati (US-117) le voci sono tante. Il PO vuole grandi
pulsanti per le funzioni principali di ogni ruolo (Q18, 01/12): «vediamo come torna, al massimo ristrutturiamo».

## What Changes

- **Funzioni principali in cima alla Home**: fino a quattro pulsanti grandi per ruolo e qualche collegamento più
  piccolo sotto, raggruppati per ruolo quando la persona ne ha più d'uno, nell'ordine Tutor, Operatore, Amministratore.
  - **Tutor**: Nuova segnalazione · I miei beneficiari (con «Nuovo beneficiario») · Bacheca. Più piccoli: Aziende,
    Le mie richieste di contatto, Coordinamento (solo per chi coordina).
  - **Operatore**: Coda delle segnalazioni (con quante sono da prendere in carico) · Segnalazioni in carico a me ·
    Richieste di contatto (con quante sono da prendere in carico) · Aziende (con «Nuova azienda»). Più piccolo:
    Bacheca.
  - **Amministratore**: Utenti (con «Nuovo utente») · Progetti e cataloghi · Beneficiari da anonimizzare (con quanti
    sono) · Modelli dei documenti. Più piccoli: Testi dei messaggi, Calendario, Accessi falliti.
  - Con più ruoli ogni funzione compare una volta sola, preferendo il pulsante grande.
- **Sotto**, l'elenco delle segnalazioni di oggi, con le sue viste e i filtri, sotto il titolo «Segnalazioni».
- La pagina si chiama **«Home»**, anche nel menu.
- **Conteggio dei beneficiari da anonimizzare** per l'ADMIN, senza scaricare l'elenco di tutti.

## Capabilities

### New Capabilities
- `home-shortcuts`: le funzioni principali di ogni ruolo nella Home.

### Modified Capabilities
<!-- nessuna -->

## Non-goals

- «I miei tutoraggi» del Tutor: arriva con le storie del tutoraggio (US-1403 e seguenti), quando la pagina esisterà.
- Cambiare il menu: resta com'è, tranne il nome della prima voce.

## Impact

- **Database**: nessuna migrazione.
- **Backend**: `GET /beneficiaries/to-anonymize-count` per l'ADMIN.
- **Frontend**: nuovo organismo `HomeShortcuts` in cima alla Home (`TicketsPage`); testi in `it.ts`.
- **Collaudo**: prove T-52 sul PC del PO prima del merge (EN-11).
