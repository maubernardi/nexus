## 1. Database e backend

- [x] 1.1 `V73__supervisor_role.sql`: vincoli dei ruoli con `SUPERVISOR`, tabella `supervisor_project`; test dei vincoli
  per nome in `DomainConstraintsIT`
- [x] 1.2 `Role.SUPERVISOR`, `RequestsAuthorizer`, entità `SupervisorProject` e repository
- [x] 1.3 Progetti del Supervisore in `PUT /users/{id}/projects` (elenchi facoltativi, audit `supervised`) e in
  `UserDTO`; test
- [x] 1.4 `GET /me/report-projects`; `/me`, email, notifiche e `/me/access-log` aperti al Supervisore; prova dei `403`
  delle API delle persone
- [x] 1.5 Seed e utenti del profilo mock: `supervisore`, Supervisore di POLIS
- [x] 1.6 Pulizia della demo e azzeramento: `supervisor_project` in `pulizia-demo.sql`, `DemoCleanupIT` e
  `PreprodResetIT`

## 2. Keycloak

- [x] 2.1 Realm di produzione e di sviluppo: ruolo `SUPERVISOR`, utente finto `supervisore`
- [x] 2.2 Test del backend sui ruoli dei realm e dello script
- [x] 2.3 `infra/deploy/keycloak-realm-roles.sh` e prova `tools/ci/keycloak-realm-roles-e2e.sh` nel job «Tema di
  Keycloak»; README
- [x] 2.4 Collaudo: `supervisore` nell'elenco degli utenti e prova del Supervisore in `collaudo-e2e.py`

## 3. Frontend

- [x] 3.1 Tipo `Role`, `ROLES`, testi dei ruoli; utente finto dell'accesso di sviluppo
- [x] 3.2 Menu «Report», gruppo del Supervisore nella Home, Home senza elenco per chi non ha viste
- [x] 3.3 Pagina «Report» con i progetti del Supervisore
- [x] 3.4 Pagina «Progetti» dell'utente con la sezione del Supervisore; colonna dei progetti in «Utenti»
- [x] 3.5 Test, compresi quelli di accessibilità delle pagine nuove o cambiate

## 4. Chiusura

- [x] 4.1 Collaudo: sezione in `docs/test/collaudo.md`
- [x] 4.2 Backlog e sprint aggiornati; verifiche (`./mvnw verify`, lint, format, test, build del frontend)
- [x] 4.3 Collaudo del PO sul PC prima del merge (T-69.1 … T-69.3, 15/12)
