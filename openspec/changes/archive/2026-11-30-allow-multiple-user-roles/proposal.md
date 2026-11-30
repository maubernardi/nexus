## Why

Storia **US-117** (Sprint 21), dalla raccolta dello Sprint 20 (PO, 30/11). Nella cooperativa la stessa persona fa più
lavori: un Operatore che è anche Tutor, un Tutor che è anche Admin. Oggi NEXUS dà a ogni utente un solo ruolo.

## What Changes

- **Più ruoli per utente**: l'ADMIN spunta uno o più ruoli tra Tutor, Operatore del Call Center e Admin, alla creazione
  e dopo. Valgono in NEXUS e in Keycloak insieme (o tutto o niente), dal login successivo.
- **Menu unico** (PO, 30/11): chi ha più ruoli vede insieme le funzioni di tutti i suoi ruoli, senza scegliere ogni volta
  il ruolo con cui lavorare. L'elenco delle segnalazioni offre le viste del Tutor e quelle del Call Center.
- **Un Operatore che è anche Tutor lavora anche le proprie segnalazioni** (PO, 30/11).
- **Regole per ruolo**:
  - il ruolo Tutor non si toglie a chi ha segnalazioni aperte;
  - chi non lavora più la coda (né Operatore né Admin) restituisce alla coda le segnalazioni in carico;
  - togliendo il ruolo Tutor cade anche il coordinamento dei progetti.
- **Admin**: non può togliersi il ruolo Admin né disattivarsi; può aggiungersi o togliersi Tutor e Operatore. Resta sempre
  almeno un Admin attivo.
- In questa storia l'Admin conserva le funzioni del Call Center: le perde con US-118.

## Capabilities

### New Capabilities
<!-- nessuna -->

### Modified Capabilities
- `user-management`: creazione con più ruoli, cambio dei ruoli, regole dell'Admin, menu unico.

## Non-goals

- Togliere all'Admin le funzioni del Call Center (US-118).
- Registrare nell'audit il ruolo con cui si è agito (US-119).
- La nuova Home con i pulsanti per ruolo (US-1315).

## Impact

- **Database**: migrazione **V59**, `app_user.role` diventa `app_user.roles` (array, da 1 a 3 ruoli distinti, vincolo
  `ck_app_user_roles`); i ruoli di oggi si copiano.
- **Backend**:
  - `POST /api/v1/users` con `roles`;
  - `PUT /api/v1/users/{id}/roles` al posto di `PUT …/role`;
  - `UserDTO.roles`;
  - Keycloak riceve tutti i ruoli NEXUS dell'account;
  - il riallineamento dal token copia l'insieme dei ruoli.
- **Frontend**:
  - «Nuovo utente» e «Utenti» con le caselle dei ruoli;
  - menu senza voci doppie;
  - Home e bacheca con le funzioni di tutti i ruoli;
  - nome e ruoli in alto.
- **Dati finti**: utente `tutor.operatore` (Tutor e Operatore) nel seed, negli utenti finti e nel realm di sviluppo e
  del collaudo.
- **Collaudo**: prove T-45 sul PC del PO prima del merge (EN-11).
