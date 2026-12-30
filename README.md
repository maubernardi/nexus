# NEXUS

Progressive Web App multi-progetto per l'**Area Lavoro** e il **Call Center Sociale** di una Cooperativa
Sociale: segnalazioni dei tirocinanti, coda FIFO, matching con le aziende, bacheca opportunità, avvio dei
tirocini e generazione documentale.

- **Tutor territoriali**: uso mobile-first (PWA installabile).
- **Operatori Call Center**: uso da desktop.

Il brief funzionale completo è in [`CLAUDE_CODE_PROMPT.md`](CLAUDE_CODE_PROMPT.md). Le specifiche vive stanno in
[`openspec/`](openspec/).

## Architettura

```
nexus/
├── backend/    Spring Boot 4.1 · Java 25 LTS · PostgreSQL · Flyway · Spring Security 7 (Keycloak JWT)
├── frontend/   React 19.3 · React Router 8 · Vite 8 · TypeScript 6 · Tailwind v4 + shadcn/ui · PWA (Workbox)
├── infra/      docker-compose: PostgreSQL 19 + Keycloak 26.8 (realm "nexus" importato)
├── keycloak/   tema di accesso "nexus" (aspetto del sito, solo italiano) e immagine nexus-keycloak
└── openspec/   specifiche e change proposal (spec-driven development)
```

| Area | Scelte principali |
|---|---|
| API | REST `/api/v1`, OpenAPI su `/swagger-ui.html`, errori in formato uniforme (`timestamp, status, error, message, path, fieldErrors`) |
| Sicurezza | Deny by default, ruoli `TUTOR`, `CALL_CENTER`, `ADMIN`; JWT Keycloak oppure header `X-USER-ID` (solo sviluppo) |
| Dati | Schema gestito solo da Flyway (`ddl-auto: validate`) |
| PWA | Installabile, shell offline, aggiornamento su conferma dell'utente, **nessun dato personale in cache** |
| Accessibilità | WCAG 2.2 AA: eslint-plugin-jsx-a11y + axe-core nei test, token colore verificati, skip link, focus management |

## Prerequisiti

- **JDK 25** (LTS, es. Temurin 25.0.5). Il wrapper Maven (3.10.1) è incluso: la build accetta Maven 3.10.x e rifiuta
  altre versioni di JDK
- **Node.js 26.13.0** (LTS, vedi `.nvmrc`: `nvm use`) e **pnpm 12.18.0** (`npm i -g pnpm@12.18.0`); pnpm rifiuta altre versioni di Node
- Docker

## Avvio in locale

```bash
# 1. Infrastruttura
cd infra && docker compose up -d        # Postgres :5432, Keycloak :8180 (admin/admin)
#    con PostgreSQL 19 il database riparte vuoto, su un volume nuovo (EN-10). Quello della 18, solo di sviluppo:
#    docker volume rm nexus_postgres-data

# 2. Backend (profilo "local" = Postgres + sicurezza mock)
cd backend && ./mvnw spring-boot:run    # http://localhost:8080

# 3. Frontend
cd frontend && pnpm install && pnpm dev # http://localhost:5173
```

In modalità mock il frontend mostra la pagina **Accesso di sviluppo**, dove si sceglie l'utente.

Il profilo `local` carica anche i **dati dimostrativi** (`backend/src/main/resources/db/seed`): progetti GOL e POLIS,
gli utenti di test, zone e tipologie di mansione segnaposto, aziende e mansioni fittizie, beneficiari "Demo", 7 ticket
in stati diversi e 3 post di bacheca. Gli script sono idempotenti; per ripartire da zero:
`docker compose -f infra/docker-compose.yml exec postgres psql -U nexus -d nexus -c 'DROP SCHEMA nexus CASCADE'`.

### Usare Keycloak reale

```bash
cd backend && PROFILES_ACTIVE=keycloak,seed ./mvnw spring-boot:run
cd frontend && VITE_AUTH_MODE=keycloak pnpm dev
```

Il cambio dell'indirizzo email (US-110) aggiorna anche Keycloak tramite il client tecnico `nexus-backend-admin` del
realm di sviluppo: per provarlo con Keycloak reale avviare il backend con
`KEYCLOAK_ADMIN_CLIENT_SECRET=nexus-backend-admin-dev-secret`. Con gli utenti mock le email sono spente e il codice di
conferma compare nel log del backend.

La pagina di accesso usa il tema `keycloak/themes/nexus`, montato nel Keycloak di sviluppo: in `start-dev` la cache dei
temi è spenta, quindi le modifiche a template, CSS e testi si vedono ricaricando la pagina.

### Utenti di test

La password è la stessa per tutti in Keycloak: `password`. Per accedere un utente deve esistere anche in NEXUS
(tabella `app_user`, creata dal seed): gli utenti autenticati ma non censiti o disattivati ricevono 403.

| Username | Ruolo |
|---|---|
| `tutor1`, `tutor2` | TUTOR |
| `operatore.cc` | CALL_CENTER |
| `tutor.operatore` | TUTOR e CALL_CENTER |
| `admin` | ADMIN |
| `supervisore` | SUPERVISOR, Supervisore di POLIS |

## Collaudo sul PC

Dal passaggio in produzione (24/11) sul server ci sono solo dati veri. Le storie nuove si collaudano sul PC del PO,
**prima del merge**, con lo stack della produzione della PR e i dati finti del seed (EN-11):

```bash
infra/collaudo/collaudo.sh avvia 205      # numero della PR, oppure un branch o un commit
infra/collaudo/collaudo.sh ferma          # i dati restano; «riprendi» lo riavvia, per esempio dopo aver spento il PC
infra/collaudo/collaudo.sh stato
infra/collaudo/collaudo.sh azzera         # l'azzeramento della pre-produzione (US-1313) sul collaudo; si può rifare
infra/collaudo/collaudo.sh cancella       # toglie container, dati, immagini e sorgenti
```

| Cosa | Dove |
|---|---|
| NEXUS | http://localhost:8090 |
| Email inviate (casella finta, nessuna esce dal PC) | http://localhost:8025 |
| Console di Keycloak (utente `admin`) | http://localhost:8092/admin |
| Utenti | `tutor1`, `tutor2`, `operatore.cc`, `tutor.operatore`, `admin`, `supervisore`; password `collaudo-nexus-2026` |

- **Come la produzione**: compose, realm e immagini sono quelli della PR, costruiti in locale dai suoi sorgenti.
  Cambiano solo gli indirizzi (localhost, in HTTP) e la posta. Il Caddyfile del collaudo è `infra/collaudo/Caddyfile`:
  chi cambia le regole di `frontend/Caddyfile` le cambia anche lì.
- **Ogni avvio riparte dai dati finti**; il collaudo precedente si cancella.
- **Fuori dal checkout**: i sorgenti si estraggono in `~/.cache/nexus-collaudo`, il lavoro in corso non cambia.
- **Porte solo su 127.0.0.1**: 8090, 8091 (Keycloak), 8092 e 8025. La 8081 resta al tunnel verso la produzione.
- **Serve** quello dello sviluppo: Docker, JDK, Node e pnpm. La prima build impiega qualche minuto.
- La CI prova l'ambiente a ogni PR (job «Ambiente di collaudo»).

## Modello dati

Schema PostgreSQL `nexus`, gestito solo da migrazioni Flyway (`backend/src/main/resources/db/migration`).
Diagramma ER, tabelle e motivazioni: [`openspec/changes/archive/2026-09-28-add-domain-model/design.md`](openspec/changes/archive/2026-09-28-add-domain-model/design.md);
requisiti in `openspec/specs/domain-model`.

| Area | Tabelle |
|---|---|
| Riferimento | `project`, `zone`, `job_category`, `stored_file` |
| Utenti | `app_user` (censiti da NEXUS, ruolo in copia da Keycloak), `user_project` |
| Beneficiari | `beneficiary`, `beneficiary_language` |
| Aziende | `company`, `job_slot`, `company_audit_event` (in sola aggiunta, imposto da trigger) |
| Segnalazioni | `ticket`, `ticket_status_history`, `ticket_company_blacklist`, `board_post` |

- **Identificativi**: chiave primaria TSID (64 bit), esposta nelle API come stringa di 13 caratteri; ticket e post hanno
  anche un numero progressivo leggibile.
- **Integrità nel database**: vincoli `CHECK`, unicità, chiavi esterne e trigger, verificati da `DomainConstraintsIT`.
- **Audit e concorrenza**: `created/updated at/by` su tutte le tabelle; blocco ottimistico su ticket, mansioni e post.
- **GDPR**: i beneficiari contengono dati di categoria particolare. Accesso controllato, nessun dato personale nei log,
  anonimizzazione dopo 10 anni senza attività: regola e motivo in
  [docs/security/conservazione-dati.md](docs/security/conservazione-dati.md).

## Profili backend

| `PROFILES_ACTIVE` | Composizione | Autenticazione |
|---|---|---|
| `local` (default) | postgresql, security-mock, seed | header `X-USER-ID` |
| `keycloak` | postgresql, keycloak (in locale aggiungere `seed`) | JWT Keycloak |
| `test` | Testcontainers, security-mock (senza seed) | header `X-USER-ID` |

Variabili principali: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `KEYCLOAK_ISSUER_URI`, `KEYCLOAK_AUDIENCE`,
`CORS_ALLOWED_ORIGINS`, `OPENAPI_ENABLED`.

## Versioni congelate

Dall'08/11/2026 le versioni sono **sempre le più aggiornate possibile** (decisione del PO, EN-6): ultime stabili, LTS
per Java, Node e Ubuntu; versioni esatte in `pom.xml`, `package.json` e tag Docker; action della CI fissate per SHA.
Gli aggiornamenti arrivano con le PR di Dependabot, le versioni principali in PR separate. Il congelamento iniziale del
2026-09-27 è in
[`openspec/changes/archive/2026-09-27-upgrade-latest-versions/design.md`](openspec/changes/archive/2026-09-27-upgrade-latest-versions/design.md).

| Java | Spring Boot | Node | pnpm | React | Vite | TypeScript | PostgreSQL | Keycloak |
|---|---|---|---|---|---|---|---|---|
| 25.0.5 | 4.1.2 | 26.13.0 | 12.18.0 | 19.3.1 | 8.3.6 | 7.0.2 (API 6.0 per typescript-eslint) | 19.0 | 26.8.4 |

## Produzione online

NEXUS è in produzione su **https://portalenexus.it** (Keycloak su `https://auth.portalenexus.it`), con i dati veri,
dal passaggio in produzione (US-1306, sotto). Prima, sullo stesso server, c'era la demo con dati fittizi.
Architettura e decisioni: [`openspec/changes/archive/2026-09-28-add-demo-deployment/design.md`](openspec/changes/archive/2026-09-28-add-demo-deployment/design.md).

| Cosa | Dove |
|---|---|
| Stack (Caddy, backend, Keycloak, PostgreSQL) | `infra/deploy/compose.yaml` |
| Immagini | `backend/Dockerfile`, `frontend/Dockerfile` + `frontend/Caddyfile`, `keycloak/Dockerfile` (tema di accesso), `backup/Dockerfile` → `ghcr.io/maubernardi/nexus-{backend,web,keycloak,backup}` |
| Preparazione del server (una volta) | `infra/deploy/bootstrap.sh` |
| Deploy | GitHub → Actions → **Deploy** → *Run workflow* (`.github/workflows/deploy-demo.yml`) |
| Backup | ogni notte alle 3:30; esito e backup subito: Actions → **Backup del database** ([sotto](#backup-del-database)) |
| Avvisi | UptimeRobot per il sito, Healthchecks.io per il backup, con gli account del PO ([sotto](#avvisi-sito-e-backup)) |

- **Deploy su comando.** Il workflow costruisce le immagini del commit scelto, le pubblica su GHCR e le installa sul
  server con una chiave SSH che può solo eseguire `nexus-deploy`. Se l'avvio fallisce, torna alla release precedente.
- **Immagine nuova.** Il primo caricamento di un'immagine mai pubblicata può essere rifiutato da GHCR (`denied`): il
  pacchetto viene comunque creato e collegato al repository, quindi basta rilanciare il job fallito (successo con
  `nexus-keycloak` il 29/10). Il server non viene toccato finché il build non riesce.
- **Segreti** in `/opt/nexus/.env` sul server (generati da `bootstrap.sh`, mai in git); si rileggono con
  `sudo cat /opt/nexus/.env`.
- **Primo ADMIN (server nuovo).** Il realm di produzione non ha utenti di prova. `bootstrap.sh` lascia nel `.env` le
  righe vuote `NEXUS_ADMIN_USERNAME`, `NEXUS_ADMIN_FIRST_NAME`, `NEXUS_ADMIN_LAST_NAME` e `NEXUS_ADMIN_EMAIL`, da
  compilare prima del primo deploy. Al primo avvio il backend crea l'ADMIN e gli manda l'invito per email, valido 3
  giorni (poi «Password dimenticata?»). Con un ADMIN già presente il backend ignora questi dati.
- **Console di Keycloak** non esposta su Internet: `ssh -L 8081:127.0.0.1:8081 <server>`, poi
  `http://localhost:8081/admin` (utente `admin`, password `KEYCLOAK_ADMIN_PASSWORD` del `.env`). Da fuori Caddy
  blocca anche l'accesso degli amministratori (`/realms/master`, controllo ASVS del 24/11): per questo il realm `master`
  ha l'indirizzo del tunnel, `http://localhost:8081`, e la console fa accedere senza passare dal dominio pubblico. Lo
  imposta, **una volta**, lo script qui sotto: sul server già installato **prima** del deploy che porta il blocco,
  altrimenti la console si ferma con «Timeout when waiting for 3rd party check iframe message»; su un server nuovo
  dopo il primo deploy.
  ```bash
  curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/main/infra/deploy/keycloak-admin-tunnel.sh
  sudo bash keycloak-admin-tunnel.sh   # nessun segreto; il realm nexus non cambia
  ```
- **Tema e lingua del realm (una volta, dopo il primo deploy con il tema).** L'import all'avvio non modifica un realm
  già esistente: sulla demo tema `nexus` e sola lingua italiana si impostano con
  ```bash
  cd /opt/nexus/current && sudo docker compose --env-file /opt/nexus/.env --env-file release.env \
    exec -T keycloak bash -c \
    '/opt/keycloak/bin/kcadm.sh config credentials --server http://localhost:8080 --realm master --user admin \
       --password "$KC_BOOTSTRAP_ADMIN_PASSWORD" --config /tmp/kcadm.config \
     && /opt/keycloak/bin/kcadm.sh update realms/nexus --config /tmp/kcadm.config -s loginTheme=nexus \
       -s internationalizationEnabled=true -s "supportedLocales=[\"it\"]" -s defaultLocale=it; rm -f /tmp/kcadm.config'
  ```
  oppure dalla console: *Realm settings → Themes → Login theme* `nexus`; *Localization → Supported locales* solo
  Italiano. Utenti e client non cambiano.
- **Email delle notifiche (US-1202).** Ogni notifica in app arriva anche via email, inviata da
  `noreply@portalenexus.it` tramite `smtp.ionos.it:587` con l'utente `admin@portalenexus.it`. La password non sta nel
  repository: si aggiunge a mano nel `.env` del server, poi si rifà il deploy (o si riavvia il backend):
  ```bash
  sudo nano /opt/nexus/.env      # aggiungere la riga NEXUS_SMTP_PASSWORD=<password della casella admin@>
  ```
  Senza la password le email restano spente e il log del backend lo dice all'avvio. Le email vanno all'indirizzo
  dell'anagrafica utenti di NEXUS (`app_user.email`). In locale gli utenti di prova hanno indirizzi finti
  `@nexus.local`, che non le ricevono: l'errore resta nel log e l'app continua.
- **Cambio dell'indirizzo email (US-110).** Ogni utente lo cambia da «Il mio profilo» (il proprio nome
  nell'intestazione) con un codice inviato al nuovo indirizzo; l'indirizzo cambia in NEXUS e in Keycloak. Il backend
  usa il client tecnico `nexus-backend-admin` (solo `view-users` e `manage-users`), con il segreto
  `NEXUS_KEYCLOAK_ADMIN_CLIENT_SECRET` nel `.env`. Sulle nuove installazioni lo creano `bootstrap.sh` e l'import del
  realm; sul server già installato, **una volta, dopo il deploy di US-110**:
  ```bash
  curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/main/infra/deploy/keycloak-backend-client.sh
  sudo bash keycloak-backend-client.sh   # genera il segreto nel .env, crea il client, riavvia il backend
  ```
  Finché manca, il cambio risponde «non disponibile» e il log del backend lo segnala all'avvio; il resto funziona.
- **Utenti creati da NEXUS (US-103).** L'ADMIN crea gli utenti da «Utenti»; Keycloak invia loro l'email per
  impostare la password, con lo stesso SMTP IONOS delle notifiche. Sulle nuove installazioni il server di posta è nel
  realm importato (password da `NEXUS_SMTP_PASSWORD`); sul server già installato, **una volta, dopo il deploy di
  US-103** (e di nuovo se cambia la password SMTP):
  ```bash
  curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/main/infra/deploy/keycloak-email.sh
  sudo bash keycloak-email.sh   # legge NEXUS_SMTP_PASSWORD dal .env e imposta la posta del realm nexus
  ```
  Finché manca, gli utenti si creano ma l'invito non parte: l'elenco lo dice e propone «Invia di nuovo l'invito».
- **Recupero della password (US-1308).** «Password dimenticata?» nella pagina di accesso: Keycloak invia un
  collegamento valido 30 minuti, con la stessa posta. Sulle nuove installazioni è nel realm importato; sul server già
  installato, **una volta, dopo `keycloak-email.sh`**:
  ```bash
  curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/main/infra/deploy/keycloak-password-reset.sh
  sudo bash keycloak-password-reset.sh   # nessun segreto: recupero, validità di 30 minuti, email di sicurezza
  ```
  A ogni cambio di password Keycloak manda all'utente un'email di sicurezza; il filtro sugli eventi è nell'immagine
  `nexus-keycloak`, quindi lo script va eseguito **dopo** il deploy (prima scriverebbe anche a ogni password sbagliata).
- **Password comuni (EN-7).** Keycloak rifiuta le password tra le più usate (elenco in
  `keycloak/password-blacklists/`, rigenerato con `tools/keycloak/update-password-blacklist.sh`). Sulle nuove
  installazioni la policy è nel realm importato; sul server già installato, **una volta, dopo il deploy di EN-7**:
  ```bash
  curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/main/infra/deploy/keycloak-password-policy.sh
  sudo bash keycloak-password-policy.sh   # nessun segreto
  ```
- **Keycloak 26.8 (EN-6).** Da questa versione l'API di amministrazione accetta solo token con lo scope `kc-admin-api`,
  che va dato al client tecnico `nexus-backend-admin` (nei realm importati c'è già). Sul server già installato, **una
  volta, subito dopo il deploy di Keycloak 26.8**:
  ```bash
  curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/main/infra/deploy/keycloak-admin-api-scope.sh
  sudo bash keycloak-admin-api-scope.sh   # nessun segreto
  ```
  Finché manca, creazione degli utenti, cambio email, disattivazione e registro degli accessi sono «non disponibili».
- **Registro degli accessi (US-113).** Keycloak registra gli accessi riusciti e falliti (data, ora, IP) e li cancella
  dopo 12 mesi; NEXUS li mostra in «Utenti → Accessi», «Accessi non riusciti» e nel profilo. Il client tecnico
  `nexus-backend-admin` ha anche `view-events`. Sul server già installato, **una volta, dopo il deploy di US-113**:
  ```bash
  curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/main/infra/deploy/keycloak-access-log.sh
  sudo bash keycloak-access-log.sh   # nessun segreto: attiva il registro e il permesso di lettura
  ```
  Finché manca, le pagine dicono che il registro non è disponibile.
- **Dati degli utenti solo da NEXUS (US-116).** L'ADMIN corregge nome, cognome, username, email e telefono da
  «Utenti → Dati». Lo username si corregge solo finché l'utente non ha impostato la password. Nel realm:
  - «Edit username» è attivo, così NEXUS può correggere lo username;
  - username, email, nome e cognome li modifica solo l'amministrazione: dalla pagina «il mio account» di Keycloak
    l'utente li vede soltanto.

  Sulle nuove installazioni è già così nel realm importato. Sul server già installato, **una volta**, prima o dopo il
  deploy:
  ```bash
  curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/main/infra/deploy/keycloak-user-profile.sh
  sudo bash keycloak-user-profile.sh   # nessun segreto; mostra solo quanti utenti non hanno email, nome o cognome
  ```
  Finché manca, la correzione dello username risponde «non disponibile»; il resto funziona.
- **Ruoli del realm (US-1410).** Il realm si importa solo al primo avvio: un ruolo nuovo di NEXUS, come il
  **Supervisore**, sul server già installato lo aggiunge uno script, **una volta**, prima o dopo il deploy:
  ```bash
  curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/main/infra/deploy/keycloak-realm-roles.sh
  sudo bash keycloak-realm-roles.sh   # nessun segreto; aggiunge solo i ruoli che mancano, mostra nomi e conteggi
  ```
  Non tocca gli utenti né i loro ruoli e si può rilanciare. Finché manca, dare il ruolo Supervisore non riesce
  (l'ADMIN vede l'errore dell'account di accesso e NEXUS non cambia); il resto funziona.
- **reCAPTCHA sull'accesso (US-1316).** reCAPTCHA v3, invisibile, controlla l'accesso e «Password dimenticata» del
  realm `nexus` (la console di amministrazione no). Il controllo è un'estensione nell'immagine `nexus-keycloak`
  (`keycloak/extension/`) e si accende solo con le due chiavi nel `.env`. Sul server già installato, **una volta,
  dopo il deploy di US-1316**:
  1. lo script che lascia passare il riquadro di Google nella Content-Security-Policy del realm, da
     `www.recaptcha.net` e da `www.google.com`:
     ```bash
     curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/main/infra/deploy/keycloak-recaptcha-csp.sh
     sudo bash keycloak-recaptcha-csp.sh   # nessun segreto; cambia solo frame-src, si può rilanciare
     ```
  2. le chiavi della produzione (console di Google Cloud, «reCAPTCHA»): `sudo nano /opt/nexus/.env`, in fondo
     ```bash
     NEXUS_RECAPTCHA_SITE_KEY=<chiave del sito>
     NEXUS_RECAPTCHA_SECRET_KEY=<chiave segreta, dal password manager>
     ```
     La chiave segreta è come una password: solo nel password manager e nel `.env`, mai nel repository né in chat.
  3. **deploy** di `main` (Keycloak rilegge il `.env`): nel log di Keycloak c'è «reCAPTCHA acceso nel realm nexus,
     soglia 0.40».

  **reCAPTCHA da `www.recaptcha.net` (US-1318).** Le pagine lo caricano da lì, così il browser non manda a Google i
  cookie di `google.com`. Dove reCAPTCHA è già acceso, lo script del punto 1, scaricato di nuovo, va lanciato **prima
  del deploy** di US-1318: con la policy vecchia il riquadro è bloccato e ogni accesso è rifiutato. La policy nuova
  ammette i due indirizzi e va bene anche per la versione di prima.

  La **soglia** è 0,4: sotto, l'accesso è rifiutato con «Non siamo riusciti a verificare che sei una persona…» e il
  registro degli accessi mostra «Non riuscito: controllo anti-robot»; il rifiuto non conta per il blocco dopo 5
  tentativi. Si cambia con `NEXUS_RECAPTCHA_THRESHOLD=0,5` (da 0 a 1) nel `.env` e un deploy. Se Google non risponde
  entro 3 secondi, o risponde con un errore suo, si entra lo stesso e il log lo dice. **Per tornare indietro** si
  tolgono le due chiavi dal `.env` e si rifà il deploy: la pagina non carica più nulla da Google; la policy dello
  script può restare.
- **Soggetto promotore e variabili nei documenti (US-1013).** I dati della cooperativa che promuove i tirocini
  (denominazione, sede, codice fiscale, legale rappresentante, contatti, INAIL, polizza RC) stanno nel database, **per
  progetto**: li inserisce l'ADMIN in «Cataloghi» → «Dati dei documenti dei progetti», con intestazione e avviso. Lì
  si aggiungono anche le variabili libere del progetto (es. `SEDE_OPERATIVA`), che diventano segnaposto
  (`{SEDE_OPERATIVA}`) dei modelli di quel progetto. Nel `.env` non serve niente: le variabili `NEXUS_PROMOTER_*` di
  US-1011 non ci sono più. Un dato che manca resta, nei documenti, una riga da completare a mano.
- **Testi delle notifiche e delle email (US-1204).** I testi delle notifiche nell'app e delle email di NEXUS li cambia
  l'ADMIN da «Testi dei messaggi», con l'anteprima e il ritorno al testo predefinito. I predefiniti sono nel codice
  (`backend/.../services/messages/MessageDefaults.java`); nel database ci sono solo quelli cambiati.
- **Testi delle email di Keycloak** (invito, password dimenticata, password cambiata). I predefiniti sono nel tema:
  testi in `keycloak/themes/nexus/email/messages/messages_it.properties`, impaginazione nei file `.ftl`. Si possono
  ridefinire anche **dalla console**, senza deploy: *Realm settings → Localization → Realm overrides*, lingua
  Italiano, con la chiave del file (es. `executeActionsSubject` per l'oggetto dell'invito, `passwordResetSubject` per
  la password dimenticata) e il testo nuovo. L'oggetto deve restare «PORTALE NEXUS - …». La ridefinizione sta nel
  database di Keycloak (quindi nei backup) e vale finché non la si cancella; provata il 23/11 su Keycloak 26.8.2.
- **Modelli reali di GOL (EN-8).** I 6 modelli della Regione (Extracurriculare: convenzione, progetto formativo,
  relazione finale; Inclusione: Allegati A, B e C) non stanno nel repository: si preparano in
  `documenti_base/modelli-nexus/` dai file della cooperativa e li carica l'ADMIN da «Modelli dei documenti», con
  progetto GOL, tipo di tirocinio e nessun ente (un modello per tutti gli enti). Per cambiarli si modifica il `.docx`
  in Word e lo si ricarica: i segnaposto ammessi sono quelli elencati nella pagina.
- **Stato e log sul server** (al posto di `ps`, per esempio `logs -f backend`):
  `cd /opt/nexus/current && sudo docker compose --env-file /opt/nexus/.env --env-file release.env ps`.
- **DNS (IONOS):** A `@`, `auth`, `www` → IP del server; CAA `0 issue "letsencrypt.org"`; i record email restano.

### Backup del database

US-1302 ([design](openspec/changes/archive/2026-11-23-add-database-backup/design.md)). Il servizio `backup` del compose (`backup/`):
- ogni notte alle **3:30**, ora italiana, salva i database `nexus` e `keycloak`;
- li cifra sul server con la **chiave pubblica age del PO**: la chiave privata non è mai sul server, quindi né IONOS né
  chi entrasse nel server può leggere i backup;
- li carica su **IONOS Object Storage**, in Germania. Restano 30 giorni, protetti dal blocco degli oggetti.

Ogni mattina alle **9** il workflow «Backup del database» legge l'esito. Se manca un backup riuscito nelle ultime 26
ore, fallisce e GitHub manda un'email. Dallo stesso workflow, a mano: «stato» o «backup adesso». I log del servizio
sono in «Stato del server», servizio `backup`.

**Preparazione (una volta, il PO):**
1. **Contenitore su IONOS** (DCD → *Storage* → *Object Storage* → *Create bucket*):
   - regione in Germania;
   - **Object Lock attivo, modalità *Governance*, 30 giorni**: si può scegliere solo adesso, alla creazione, poi non
     si aggiunge più.

   Poi, in *Access keys*, una chiave nuova: chiave e segreto vanno nel password manager.
2. **Chiavi di cifratura**, sul PC (WSL):
   ```bash
   sudo apt install age
   age-keygen -o ~/nexus-backup-chiave.txt && chmod 600 ~/nexus-backup-chiave.txt   # stampa «Public key: age1…»
   ```
   L'age di Ubuntu crea la chiave classica (`age1…`). `nexus-backup` accetta anche quella post-quantistica che
   `age-keygen` crea da age 1.4 (`age1pq1…`, 1959 caratteri), ma i backup cifrati così si aprono solo con un age
   recente: l'age 1.2 di Ubuntu non li apre.
   Il contenuto del file è la **chiave privata**: va nel password manager e in una copia offline (chiavetta o carta).
   **Senza, i backup non si aprono più.** Sul server va solo la chiave pubblica `age1…`.
3. **Variabili sul server**: `sudo nano /opt/nexus/.env`, in fondo:
   ```bash
   NEXUS_BACKUP_S3_ENDPOINT=https://s3.<regione>.ionoscloud.com   # es. https://s3.eu-central-3.ionoscloud.com
   NEXUS_BACKUP_S3_REGION=<regione>                               # es. eu-central-3
   NEXUS_BACKUP_S3_BUCKET=<nome del contenitore>
   NEXUS_BACKUP_S3_ACCESS_KEY=<chiave di IONOS>
   NEXUS_BACKUP_S3_SECRET_KEY=<segreto di IONOS>
   NEXUS_BACKUP_AGE_RECIPIENT=age1...                             # la chiave PUBBLICA
   ```
4. **Script di deploy aggiornato** (non si aggiorna da solo: è il forced command della chiave di deploy):
   ```bash
   sudo curl -fsSL https://raw.githubusercontent.com/maubernardi/nexus/main/infra/deploy/nexus-deploy \
     -o /usr/local/bin/nexus-deploy && sudo chmod 755 /usr/local/bin/nexus-deploy
   ```
5. **Deploy** di `main` (il servizio rilegge il `.env`), poi Actions → «Backup del database» → **backup adesso**.
   - L'esito deve dire `OK` e «Blocco: GOVERNANCE fino al …».
   - Se compare l'avviso sulla **regola di conservazione**, IONOS non ha accettato quella del servizio. Va messa dalla
     console, nel contenitore, in *Lifecycle*: scadenza dopo 30 giorni, versioni non correnti cancellate dopo 1 giorno.

**Ripristino di prova** (sul PC; obbligatorio la prima volta, poi ogni tanto):
1. Scaricare l'ultimo archivio dalla console di IONOS (cartella `nexus/AAAA/MM/`).
2. Lanciare lo script (da WSL i download di Windows sono in `/mnt/c/Users/<utente>/Downloads/`):
   ```bash
   backup/ripristino-di-prova.sh <archivio scaricato>.tar.age ~/nexus-backup-chiave.txt
   ```
   Lo script decifra e controlla le impronte. Poi ripristina in un PostgreSQL temporaneo con la stessa procedura del
   server e stampa righe per tabella, ultima migrazione e utenti di Keycloak. Alla fine cancella tutto.
3. Con `--tieni` il database resta acceso per avviarci il backend in locale: lo script stampa il comando.

**Ripristino sul server** (dopo un guasto; su un server nuovo, prima `bootstrap.sh` e il deploy dello stesso commit
del backup, che è nel `MANIFEST.txt`):
```bash
# sul PC: decifrare (il file in chiaro passa solo dal canale SSH e resta sul server il tempo del ripristino)
age -d -i ~/nexus-backup-chiave.txt -o archivio.tar nexus-AAAAMMGG-HHMMSSZ.tar.age && scp archivio.tar <server>:
# sul server
mkdir -m 700 ~/ripristino && tar -xf ~/archivio.tar -C ~/ripristino && (cd ~/ripristino && sha256sum -c SHA256SUMS)
cd /opt/nexus/current && C="sudo docker compose --env-file /opt/nexus/.env --env-file release.env"
$C stop backend keycloak backup
curl -fsSL https://raw.githubusercontent.com/maubernardi/nexus/main/backup/ricrea-database.sql \
  | $C exec -T postgres psql -U postgres -d postgres
$C exec -T postgres pg_restore --exit-on-error -U postgres -d nexus <~/ripristino/nexus.dump
$C exec -T postgres pg_restore --exit-on-error -U postgres -d keycloak <~/ripristino/keycloak.dump
rm -rf ~/ripristino ~/archivio.tar && $C up -d
```

**Privacy:** un dato cancellato o anonimizzato (US-1303) resta nei backup fino a 30 giorni: va scritto nel registro
dei trattamenti, con il DPO, insieme alla regola di conservazione
([docs/security/conservazione-dati.md](docs/security/conservazione-dati.md)).

### Avvisi: sito e backup

US-1311 (spec `deployment`). Due servizi esterni avvisano il PO per email, giorno e notte. Gli account sono del PO, con
i piani gratuiti (scelta del 27/11), e ricevono solo gli indirizzi pubblici del sito e un segnale senza dati. I
controlli di GitHub restano come seconda rete: «Controllo del sito», ogni 10 minuti dalle 8 alle 20, e «Backup del
database», alle 9.
- **UptimeRobot**, per il sito: ogni 5 minuti controlla la PWA, Keycloak e `https://portalenexus.it/api/v1/status`.
  Quest'ultimo indirizzo è pubblico e risponde solo «attivo»; se il backend o il database non rispondono, «non attivo»
  con `503`. Serve perché il piano gratuito non controlla la risposta 401 dell'API.
- **Healthchecks.io**, per il backup: il servizio `backup` manda un segnale quando parte, quando riesce e quando
  fallisce. Se entro le 9 non arriva il segnale di riuscita, parte l'email; con il segnale di fallimento parte subito.
  Un segnale non arrivato non fa fallire il backup: «stato» lo riporta tra gli avvisi.

Piani gratuiti, verificati il 21/12/2026: UptimeRobot ha 50 controlli, ogni 5 minuti, e dai termini del 26/05/2026 si
usa anche per lavoro (dalla fine del 2024 era solo per uso personale); Healthchecks.io ha 20 controlli.

**Preparazione (una volta, il PO):**
1. **UptimeRobot** (`uptimerobot.com`): un account con la tua email, poi tre controlli di tipo **HTTP(s)**, ogni
   **5 minuti**, con l'avviso all'email dell'account:

   | Nome | Indirizzo |
   |---|---|
   | NEXUS - sito | `https://portalenexus.it/` |
   | NEXUS - accesso | `https://auth.portalenexus.it/realms/nexus/.well-known/openid-configuration` |
   | NEXUS - backend | `https://portalenexus.it/api/v1/status` |

   Il terzo risponde dopo il deploy di US-1311.
2. **Healthchecks.io** (`healthchecks.io`): un account con la tua email, poi un controllo «Backup NEXUS» con la
   pianificazione di tipo **Cron**:
   - espressione `30 3 * * *`, fuso `Europe/Rome`;
   - tolleranza (*grace time*) **5 ore e 30 minuti**: senza il segnale di riuscita, alle 9:00 il controllo fallisce e
     parte l'email, anche con l'ora legale.

   L'indirizzo del segnale del controllo (`https://hc-ping.com/…`) è come una password: va solo nel password manager e
   nel `.env`. Se finisce in mano ad altri, crea un controllo nuovo e cancella quello vecchio.
3. **Variabile sul server**: `sudo nano /opt/nexus/.env`, in fondo:
   ```bash
   NEXUS_BACKUP_PING_URL=https://hc-ping.com/<chiave del controllo>
   ```
4. **Deploy** di `main` (il servizio rilegge il `.env`), poi Actions → «Backup del database» → **backup adesso**. Nel
   log c'è «Segnale «riuscita» inviato a Healthchecks.io» e su Healthchecks.io il controllo risulta riuscito; «stato»
   dice «Segnale a Healthchecks.io: inviato».

**Quando arriva un avviso:** per il sito, Actions → «Stato del server»; per il backup, Actions → «Backup del database»
→ «stato», e i log del servizio `backup` in «Stato del server».

### Aggiornare PostgreSQL

EN-10 ([design](openspec/changes/archive/2026-11-24-upgrade-postgresql-19/design.md)). Le versioni minori (19.0 → 19.1)
arrivano con Dependabot, come le altre. Una **versione principale** nuova invece non legge i dati della precedente:
l'immagine si rifiuta di partire. I dati passano allora con un backup e un ripristino, in un volume nuovo con la
versione nel nome (`postgres19-data`). Lo fa `infra/deploy/aggiorna-postgresql.sh`, provato dalla CI a ogni PR
(`tools/ci/aggiorna-postgresql-e2e.sh`).

**Prima (il PO, sul PC):** il ripristino di prova dell'ultimo backup con la nuova versione (sezione precedente,
«Ripristino di prova»).

**Sul server:**
1. Script e file SQL del commit da pubblicare, poi lo script:
   ```bash
   mkdir -p ~/aggiornamento && cd ~/aggiornamento
   for f in infra/deploy/aggiorna-postgresql.sh backup/ricrea-database.sql backup/conteggi.sql; do
     curl -fsSLO "https://raw.githubusercontent.com/maubernardi/nexus/<commit>/$f"; done
   sudo bash aggiorna-postgresql.sh prepara
   ```
   Lo script chiede «SI» prima di fermare il sito. Poi, in ordine:
   - backup su IONOS;
   - copia dei due database;
   - ripristino nella nuova versione, sul volume nuovo;
   - confronto dei numeri: righe per tabella, trigger, ultima migrazione, utenti di Keycloak.

   Se un passo fallisce, toglie il volume nuovo e riavvia il sito com'era. Mentre lavora, nessun deploy può partire.
2. **Deploy** di `main` dalle Actions: parte la nuova versione sul volume già pronto. Il sito resta fermo dallo script
   alla fine del deploy.
3. `sudo bash aggiorna-postgresql.sh verifica`: rifà il confronto e un backup sulla nuova versione.
4. Quando non serve più tornare indietro: `sudo bash aggiorna-postgresql.sh pulisci` toglie il volume vecchio, dopo
   la tua conferma.

**Tornare indietro:** si fa il deploy del commit precedente dalle Actions, e la versione precedente riparte dal suo
volume. I dati però sono quelli di prima dell'aggiornamento: ha senso solo finché nessuno ha lavorato sulla nuova. Se
il deploy della nuova versione non parte, `nexus-deploy` torna da solo alla precedente.

**Per la prossima versione principale**, tutto nella stessa PR:
- l'immagine nuova in tutti i file;
- il volume `postgres<versione>-data` nei due compose;
- le costanti `NEW_IMAGE` e `NEW_VOLUME` dello script.

Il controllo delle immagini (EN-6) lo pretende. In locale il database di sviluppo riparte vuoto.

### Passaggio in produzione

US-1306 ([design](openspec/changes/archive/2026-11-25-prepare-production/design.md)). Decisione del PO del 20/11: si
riporta tutto dalla demo tranne segnalazioni, utenti e beneficiari; le aziende vengono dal database attuale (US-1309).
Lo fa lo script `infra/deploy/passaggio-in-produzione.sh`, provato in locale; il PO lo lancia sul server.

> **Fatto il 24/11/2026**, sulla release `433f234`, con il file Access del 4/11: aziende 13.799, referenti 7.786,
> note 6.980, chiamate 38.789, come nella prova. Il PO ha accettato di perdere le chiamate successive: il servizio è in
> ristrutturazione. Il resto della sezione resta come riferimento.

**Prima (il PO):**
1. Collaudo finito. Dai Cataloghi si tolgono le voci create solo per prova: la configurazione passa così com'è.
2. Prova generale sul backup vero della demo, insieme: ripristino con `backup/ripristino-di-prova.sh --tieni`, poi
   pulizia e importazione sul database ripristinato.
3. Dati dell'ADMIN in fondo al `.env` (`sudo nano /opt/nexus/.env`):
   ```bash
   NEXUS_ADMIN_USERNAME=<username, es. mario.rossi>
   NEXUS_ADMIN_FIRST_NAME=<nome>
   NEXUS_ADMIN_LAST_NAME=<cognome>
   NEXUS_ADMIN_EMAIL=<email: riceve l'invito per impostare la password>
   ```
4. Script di deploy aggiornato: scarica il realm di produzione, senza utenti di prova.
   ```bash
   sudo curl -fsSL https://raw.githubusercontent.com/maubernardi/nexus/<commit>/infra/deploy/nexus-deploy \
     -o /usr/local/bin/nexus-deploy && sudo chmod 755 /usr/local/bin/nexus-deploy
   ```
5. Deploy di `main` dalle Actions: il backend riceve i dati dell'ADMIN. Sulla demo non li usa, perché gli ADMIN ci
   sono già.
6. Il file Access sul server, dopo i controlli in Access delle chiamate con possibili nomi (analisi, §7 e §9.3):
   `/opt/nexus` è riservata all'utente `deploy` (`750`): il file passa dalla tua home e lo sposta `sudo`.
   ```bash
   scp documenti_base/nexus.mdb <server>:nexus.mdb                      # dal PC
   sudo install -d -o "$USER" -m 700 /opt/nexus/import                  # sul server
   sudo mv ~/nexus.mdb /opt/nexus/import/nexus.mdb && sudo chmod 600 /opt/nexus/import/nexus.mdb
   sudo sha256sum /opt/nexus/import/nexus.mdb                           # la stessa impronta del file sul PC
   ```

**Passaggio (sul server, una volta sola):**
```bash
curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/<commit>/infra/deploy/passaggio-in-produzione.sh
curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/<commit>/infra/deploy/pulizia-demo.sql
sudo bash passaggio-in-produzione.sh
```
Lo script si ferma al primo errore e chiede «SI» prima di fermare il sito e prima di cancellare il file Access. Passi:
1. controlli;
2. **backup della demo** su IONOS, il punto a cui tornare;
3. fermo del backend e del sito;
4. **pulizia** del database (`pulizia-demo.sql`), in una sola transazione. Alla fine elenca le voci rimaste come le
   aveva messe la demo: tipologie di mansione segnaposto, progetti, enti con dati inventati;
5. **utenti di Keycloak**: via tutti, resta l'account tecnico del backend;
6. **importazione** del database attuale, con il resoconto in `/opt/nexus/import/nexus.mdb-resoconto.txt`;
7. `.env` con `NEXUS_BACKEND_PROFILES=keycloak` (niente dati dimostrativi), poi il riavvio. Entro un paio di minuti il
   backend crea l'ADMIN e gli manda l'invito;
8. **primo backup della produzione**, poi la cancellazione del file Access, se confermi.

**Dopo (il PO):**
1. Dall'email di invito imposti la password e accedi come ADMIN. Se l'email non arriva: «Password dimenticata?» nella
   pagina di accesso, con lo stesso indirizzo.
2. Nei Cataloghi controlli le voci elencate al passo 4; nel resoconto dell'importazione, duplicati e comuni non trovati.
3. Da «Utenti» crei gli account.
4. Nel registro dei trattamenti: i 30 giorni dei backup, con il DPO.

**Se qualcosa va storto**, lo script dice cosa fare:
- fino alla pulizia, che è una transazione, i dati non cambiano e basta riavviare;
- dopo, si ripristina il backup del passo 2 (sezione precedente, «Ripristino sul server»), si toglie
  `NEXUS_BACKEND_PROFILES=keycloak` dal `.env` e si riavvia.

### Partita IVA dal Registro Imprese

US-516 ([design](openspec/changes/archive/2026-12-14-add-company-registry-vat/design.md)). Le aziende arrivate dal
database attuale senza partita IVA la prendono dai file CSV del portale dei dati ad elevato valore delle imprese
(InfoCamere, CC BY 4.0), che il PO scarica per provincia e forma giuridica (il portale ha un CAPTCHA). Lo script
`infra/deploy/importa-registro-imprese.sh` lancia un'istanza a parte del backend con il profilo `registry-import`:
- **abbinamento esatto** (stesso nome senza forma giuridica, stesso comune, una sola società): la partita IVA si
  trascrive, anche da una società cancellata;
- **altrimenti una proposta**: la società più simile dello stesso comune, oppure l'unica con lo stesso nome in un altro
  comune. Il Call Center la valuta dalla scheda, con «Usa questa partita IVA» o «Non è lei»; nell'elenco c'è «Solo
  le aziende da valutare».

Le partite IVA già inserite non cambiano, e una società scartata con «Non è lei» non torna. Si può ripetere con file
nuovi, ma la cartella deve avere **tutti** i file scaricati fino a quel momento: una proposta che non si trova più nei
file viene tolta.

**Prima:** il deploy di un commit con US-516 (V72), poi i file sul server. `/opt/nexus` è riservata all'utente
`deploy`: la cartella passa dalla tua home e la sposta `sudo`.
```bash
scp -r documenti_base/registro-imprese <server>:registro-imprese              # dal PC
sudo rm -rf /opt/nexus/import/registro-imprese                                # sul server: via i file vecchi
sudo mv ~/registro-imprese /opt/nexus/import/registro-imprese
```

**Importazione (sul server):**
```bash
curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/<commit>/infra/deploy/importa-registro-imprese.sh
sudo bash importa-registro-imprese.sh && rm importa-registro-imprese.sh
```
Lo script controlla, fa il **backup** su IONOS e chiede «SI» prima dell'importazione, che è una sola transazione: se si
ferma, nessun dato è scritto e si può rilanciare. Il sito resta acceso. Il resoconto, con soli conteggi, è in
`/opt/nexus/import/registro-imprese-resoconto.txt`; nel terminale vanno solo numeri. Per tornare indietro: il backup
del passo 2, oppure l'audit con l'autore `registro-imprese`, che dice quali aziende sono cambiate.

> **Fatta il 14/12/2026**, dopo il deploy di `dae118d`, con 16 file (127.455 righe, 1 non letta): su 13.796
> aziende esaminate, 1.338 trascritte (270 da società cancellate), 1.235 da valutare, 9.636 senza proposta.
> Il secondo giro, con la stessa cartella, non ha cambiato nessuna azienda.

### Azzeramento della pre-produzione

US-1313 ([design](openspec/changes/archive/2026-12-15-add-preprod-reset/design.md)). Decisione del PO del 13/12:
dal 25/11 la produzione è una pre-produzione, e una volta sola, nella data concordata con chi la usa, si tolgono i dati
inseriti per prova.
Restano gli utenti (in NEXUS e in Keycloak), la configurazione e i cataloghi. Restano anche le aziende del database
attuale, ma riportate a dopo l'importazione: con l'audit (EN-2) l'azzeramento annulla quello che è stato cambiato a
mano. Delle note restano solo quelle del database attuale; le chiamate restano tutte.
- **Via**: segnalazioni, beneficiari, prese in carico con il diario, tirocini, report di chiusura, mansioni, annunci,
  richieste di contatto, avvisi, curriculum, aziende create a mano, note aggiunte a mano, legali rappresentanti e
  codici ATECO, e le voci dell'audit di tutto questo.
- **Tornano come dopo l'importazione**: nome, partita IVA, indirizzi, comuni, categoria, zona, affidabilità, interesse,
  nave scuola, attività e stato attivo delle aziende del database attuale. Le proposte del Registro Imprese usate o
  scartate a mano tornano da valutare; le partite IVA trascritte dall'importazione del Registro restano.
- **Restano come sono**: recapiti e referenti cambiati a mano, perché l'audit non ne conserva i valori. Il resoconto
  li conta.
- **Contatori da 1**: la prossima segnalazione, il prossimo annuncio e la prossima richiesta di contatto hanno il
  numero 1.

**Prima:** il deploy di un commit con US-1313 e la data concordata. Su una copia si può provare con
`infra/collaudo/collaudo.sh azzera`, che fa lo stesso azzeramento sui dati finti del collaudo.

**Azzeramento (sul server, una volta sola):**
```bash
curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/<commit>/infra/deploy/azzeramento-preproduzione.sh
curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/<commit>/infra/deploy/azzeramento-preproduzione.sql
sudo bash azzeramento-preproduzione.sh && rm azzeramento-preproduzione.sh azzeramento-preproduzione.sql
```
Lo script si ferma al primo errore. Passi:
1. controlli: tra questi, che l'azzeramento non sia già stato fatto;
2. **backup** su IONOS, il punto a cui tornare;
3. fermo del backend e del sito;
4. **prova a vuoto**: l'azzeramento in una transazione annullata, con i conteggi di quello che toglierebbe e
   riporterebbe indietro. Poi chiede «SI»; se non lo scrivi, backend e sito ripartono e niente è cambiato;
5. **azzeramento**, in una sola transazione: se un passo o un controllo non va, il database resta com'era;
6. riavvio;
7. backup dopo l'azzeramento.

Nel terminale vanno solo conteggi. Alla fine lo script scrive la data in `/opt/nexus/.azzeramento-preproduzione` e
non riparte più: da lì i dati sono veri. Se il resoconto ha aziende «di nuovo da completare», cioè con la partita IVA
inserita a mano e senza proposta, si rilancia l'importazione dal Registro Imprese con la stessa cartella (sezione
precedente). Per tornare indietro: il backup del passo 2 («Ripristino sul server»).

> **Fatto il 28/12/2026**, con `b677792`: via i dati di prova (1 segnalazione, 1 beneficiario, 1 presa in carico,
> 1 mansione, 1 annuncio, 1 azienda creata a mano); restano 5 utenti e le 13.799 aziende del database attuale, 1.338
> con la partita IVA e 1.235 da valutare. Le 3 aziende tornate «da completare» non hanno abbinamenti nel Registro
> Imprese (importazione rilanciata lo stesso giorno). Da qui i dati sono veri.

## Comandi utili

| | Backend (`backend/`) | Frontend (`frontend/`) |
|---|---|---|
| Build + test | `./mvnw verify` | `pnpm build` · `pnpm test --run` |
| Lint | — | `pnpm lint` · `pnpm format:check` |

## Gestione del progetto (Agile)

Sprint di una settimana, con documenti versionati in [`docs/agile/`](docs/agile/README.md):
[Product Backlog](docs/agile/product-backlog.md) (epiche, storie, criteri di accettazione, domande aperte),
[Roadmap](docs/agile/roadmap.md) (release R1–R4) e un file per [sprint](docs/agile/sprints/).

## Workflow OpenSpec

Ogni funzionalità parte da una change proposal:

1. `/opsx:propose <idea>`: crea proposal, specs (delta), design e tasks in `openspec/changes/<nome>/`
2. `/opsx:apply`: implementa i task
3. `/opsx:verify` e poi `/opsx:archive`: le delta vengono consolidate in `openspec/specs/`

`openspec validate --all --strict` viene eseguito anche in CI.

## Regole Git

- Tutti i **merge** li esegue il maintainer; nessun agente o automazione fa merge.
- Nessun **push diretto su `main`** senza autorizzazione esplicita: si lavora su branch dedicati con Pull Request.

Le regole sono imposte su due livelli:

- **GitHub — branch protection su `main`** (vale per chiunque, admin inclusi):
  - modifiche solo tramite Pull Request;
  - check obbligatori `Backend (Java 25 LTS)`, `Frontend (React PWA)` e `OpenSpec`, verdi e con il branch aggiornato rispetto a `main`;
  - force push e cancellazione di `main` vietati;
  - conversazioni della PR risolte prima del merge.
- **Claude Code** — `.claude/hooks/guard-git.sh` e `.claude/settings.json`: i merge sono bloccati e ogni push verso `main`
  richiede conferma esplicita.

> I check obbligatori sono legati ai nomi dei job in `.github/workflows/ci.yml`: se un job viene rinominato, va aggiornata
> anche la branch protection (Settings → Branches), altrimenti le PR restano in attesa di un check che non arriva mai.
