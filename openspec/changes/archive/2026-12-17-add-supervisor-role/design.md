## Context

I ruoli sono un enum (`Role`: `TUTOR`, `CALL_CENTER`, `ADMIN`) che corrisponde ai realm role di Keycloak omonimi,
salvato nell'array `app_user.roles` (V59) con un vincolo che elenca i ruoli noti; gli stessi ruoli sono elencati nei
vincoli di `actor_roles` dell'audit (V63). Ogni endpoint dichiara i ruoli ammessi con `@PreAuthorize`: un ruolo nuovo
non apre nulla finché non lo si aggiunge. I progetti assegnati sono in `user_project` e valgono solo per il Tutor: da lì
dipendono la visibilità delle segnalazioni, dei beneficiari (`BeneficiaryVisibility`) e il coordinamento. Sul server il
realm `nexus` è stato importato al primo avvio: un ruolo aggiunto al file del realm non arriva in produzione da solo.

## Goals / Non-Goals

**Goals:**
- Il ruolo Supervisore in NEXUS, in Keycloak e nel database, sommabile agli altri.
- I progetti del Supervisore, separati da quelli del Tutor, scelti dall'ADMIN.
- Il Supervisore non raggiunge nessun dato di persone; Home e menu con il solo «Report».
- Il ruolo in produzione con uno script una tantum provato dalla CI.

**Non-Goals:**
- I report e la loro pagina completa (US-1411, US-1412); il Coordinatore nella pagina «Report» (US-1411).
- Le notifiche per il Supervisore: non ce ne sono di nuove.

## Decisions

### Il ruolo in fondo all'enum
`SUPERVISOR` va dopo `ADMIN`: l'ordine dell'enum è l'ordine in cui i ruoli si salvano e si mostrano (US-117), e in fondo
non cambia quello dei ruoli di oggi né gli array già salvati. Nei testi è «Supervisore», anche nella forma breve.

### Una tabella a parte per i progetti del Supervisore
`supervisor_project (user_id, project_id)` con chiave composta, FK verso `app_user` e `project` e le colonne di
creazione, come `user_project`; entità `SupervisorProject` con `Persistable`. Alternativa scartata: una colonna in
`user_project`. Ogni query che oggi legge `user_project` (segnalazioni, beneficiari, Tutor del progetto, presa in
carico) andrebbe filtrata: basta dimenticarne una perché un Supervisore veda le persone. Con la tabella a parte nessuna
query di oggi cambia, e un Tutor che è anche Supervisore ha due elenchi indipendenti.

### Una sola API per i progetti dell'utente
`PUT /api/v1/users/{id}/projects` riceve anche `supervisedProjectIds`. I due elenchi diventano facoltativi: assente =
invariato. Così la pagina manda solo le sezioni dei ruoli dell'utente, e salvare i progetti del Supervisore non tocca
quelli del Tutor (né quelli rimasti a chi non è più Tutor). Un elenco mandato per un ruolo che l'utente non ha è un
errore del campo; se l'utente non è né Tutor né Supervisore resta il `400` di oggi. Le regole sono quelle del Tutor:
progetti esistenti, i disattivati non si aggiungono ma si tolgono, audit `PROJECTS_CHANGED` con il campo `supervised`
(codici prima e dopo) solo se cambia. Chi perde il ruolo tiene i progetti, come il Tutor: tornano validi se il ruolo
torna, e la pagina «Progetti» e l'elenco degli utenti li mostrano solo con il ruolo.

### Che cosa raggiunge il Supervisore
Gli endpoint che ammettono `TUTOR, CALL_CENTER, ADMIN` per «ogni utente» si aprono anche a `SUPERVISOR` solo dove
servono a lui: `GET /me`, email e cambio email (`/me/email…`), notifiche, `GET /me/access-log`. Restano chiusi
`GET /me/projects` (progetti del Tutor), segnalazioni, beneficiari, comuni e cataloghi. Nuovo
`GET /api/v1/me/report-projects`, solo `SUPERVISOR`: i suoi progetti con codice, nome e se sono attivi, per nome. Una
prova su un utente solo Supervisore verifica i `403` delle API delle persone e i `200` delle sue.

### Home e menu
Nel menu la voce «Report» (`/report`, solo `SUPERVISOR`). Nella Home il gruppo `SUPERVISOR` con il pulsante «Report»,
dopo gli altri ruoli. La Home mostra e carica l'elenco delle segnalazioni solo a chi ha delle viste (Tutor, o Operatore
e ADMIN): chi è solo Supervisore non riceve `403`. La pagina «Report» (`RoleRoute` `SUPERVISOR`) ha il titolo e l'elenco
dei progetti; US-1411 ci aggiunge la scelta del progetto e lo scaricamento.

### Keycloak
- Realm di produzione e di sviluppo: il ruolo `SUPERVISOR` («Supervisore»); nel realm di sviluppo l'utente finto
  `supervisore` (id `…0006`), quindi anche nel collaudo, che prende ruoli dalla produzione e utenti dallo sviluppo.
- Controllo nella CI: un test del backend legge i due realm e verifica che i ruoli siano tutti e soli quelli di `Role`,
  con la descrizione, che gli utenti finti usino solo quelli, e che lo script del server li elenchi tutti.
- Script `infra/deploy/keycloak-realm-roles.sh`, sullo stampo di `keycloak-user-profile.sh`: `kcadm` nel container di
  Keycloak con la password della console già presente; per ogni ruolo di NEXUS, se manca lo crea con la descrizione;
  alla fine controlla che ci siano tutti. Idempotente, nessun dato personale, si può lanciare prima o dopo il deploy.
  Finché non lo si lancia, solo dare il ruolo Supervisore non riesce: l'ADMIN vede l'errore dell'account di accesso e
  NEXUS non cambia (comportamento di oggi per un ruolo assente nel realm).
- Prova `tools/ci/keycloak-realm-roles-e2e.sh`, sullo stampo di `keycloak-user-profile-e2e.sh`: realm di produzione
  senza `SUPERVISOR` e un utente con un ruolo; script due volte; poi il ruolo c'è con la descrizione, gli altri ruoli
  e l'utente sono com'erano, e il ruolo si assegna.

### Database (V73)
`V73__supervisor_role.sql`: i vincoli `ck_app_user_roles` e i cinque `ck_*_roles` dell'audit si ricreano con
`SUPERVISOR` (stessi nomi); tabella `supervisor_project` con `pk_supervisor_project`, `fk_supervisor_project_user`,
`fk_supervisor_project_project` e l'indice sul progetto. Le righe esistenti rispettano già i vincoli nuovi.

### Script una tantum già esistenti
- Pulizia della demo (US-1306, `infra/deploy/pulizia-demo.sql`): svuota `app_user` con `TRUNCATE` senza `CASCADE`, che
  si fermerebbe per la FK nuova. La tabella entra nell'elenco, e `DemoCleanupIT` la controlla.
- Azzeramento della pre-produzione (US-1313): tiene gli utenti, quindi anche i progetti del Supervisore; la tabella
  entra in quelle che `PreprodResetIT` verifica invariate.

## Risks / Trade-offs

- [Il ruolo manca in Keycloak in produzione dopo il deploy] → l'ADMIN non riesce a dare il ruolo finché il PO non lancia
  lo script; nessun altro effetto. Lo script è tra le cose del PO nello sprint e nel README.
- [Un endpoint futuro aperto a «tutti» con l'elenco dei ruoli] → il Supervisore resta fuori finché non lo si aggiunge
  apposta: è la scelta sicura. La prova dei `403` copre gli endpoint delle persone di oggi.
- [La pagina «Report» è un elenco finché non arriva US-1411] → è la storia successiva dello sprint; la Home e il menu
  sono già quelli definitivi.
