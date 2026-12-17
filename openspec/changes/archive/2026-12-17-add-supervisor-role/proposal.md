## Why

Chi finanzia o segue un progetto deve controllarne l'andamento con i numeri, senza vedere le persone: il PO ha chiesto
il 09/12 un ruolo **Supervisore**, assegnato a uno o più progetti, che scarica solo i report quantitativi dei suoi
progetti (US-1410, R5). Sostituisce il Controllore proposto lo stesso giorno. I report arrivano con US-1411 e US-1412:
questa change fa nascere il ruolo, i suoi progetti e la sua pagina.

## What Changes

- **Un ruolo nuovo, `SUPERVISOR` («Supervisore»)**, tra quelli che l'ADMIN spunta creando un utente o in «Accesso e
  ruoli». Si somma agli altri ruoli (US-117) e vale in NEXUS e in Keycloak in un'unica operazione, come gli altri.
- **I progetti del Supervisore**, scelti dall'ADMIN nella pagina «Progetti» dell'utente con le stesse regole di quelli
  del Tutor (US-104): un progetto disattivato non si assegna ma si toglie, ogni modifica è nell'audit con i progetti
  prima e dopo. Sono **separati da quelli del Tutor** (proposta del team): un Tutor che è anche Supervisore non vede le
  segnalazioni né i beneficiari dei progetti di cui guarda solo i numeri.
- **Il Supervisore non vede le persone** (PO, 09/12): nessuna segnalazione, scheda, nome o riga di diario. Le API delle
  segnalazioni, dei beneficiari, del diario, delle aziende e dei cataloghi gli rispondono `403`; restano il suo utente,
  il profilo, le notifiche e il registro dei suoi accessi.
- **Nella Home e nel menu solo «Report»**: la Home del Supervisore ha il solo pulsante «Report», senza l'elenco delle
  segnalazioni; la pagina «Report» elenca i suoi progetti. I report si aggiungono qui con US-1411 e US-1412.
- **Keycloak**: il ruolo nei realm di sviluppo, del collaudo e di produzione, con un utente finto `supervisore` per lo
  sviluppo e il collaudo. La CI verifica che i realm abbiano tutti e soli i ruoli di NEXUS. In produzione il realm
  esiste già e non si reimporta: lo script una tantum `infra/deploy/keycloak-realm-roles.sh`, lanciato dal PO con
  `sudo` come `keycloak-user-profile.sh`, aggiunge i ruoli che mancano; si può rilanciare e la CI lo prova su un server
  finto.
- **Database** (migrazione `V73`): il ruolo ammesso nei vincoli dei ruoli degli utenti e dell'audit, e la tabella dei
  progetti del Supervisore. L'azzeramento della pre-produzione (US-1313) la tiene, come i progetti dei Tutor.

## Capabilities

### New Capabilities

Nessuna.

### Modified Capabilities

- `user-management`: il ruolo Supervisore, i suoi progetti e quello che non vede.
- `home-shortcuts`: la Home del Supervisore.
- `deployment`: i ruoli di Keycloak in produzione.
- `dev-seed-data`: l'utente finto `supervisore`.

## Impact

- Backend: `Role`, `RequestsAuthorizer`, gli endpoint dell'utente corrente, delle notifiche e del registro degli
  accessi aperti anche al Supervisore; `UserAdminServiceImpl` e `UserProjectsDTO` per i progetti del Supervisore;
  `GET /api/v1/me/report-projects`; entità `SupervisorProject`; migrazione `V73__supervisor_role.sql`; seed e utenti
  finti del profilo mock.
- Frontend: tipo `Role`, testi, menu, scorciatoie della Home, Home senza elenco per il Supervisore, pagina «Report»,
  pagina «Progetti» e colonna dei progetti in «Utenti», utente finto dell'accesso di sviluppo.
- Keycloak e server: realm di sviluppo e di produzione, script `infra/deploy/keycloak-realm-roles.sh`, README.
- CI: controllo dei ruoli dei realm (test del backend), prova dello script su un server finto
  (`tools/ci/keycloak-realm-roles-e2e.sh`, job «Tema di Keycloak»), prova del Supervisore sul collaudo.
