## Context

- L'immagine `nexus-keycloak` è Keycloak 26.8.4 con il tema `nexus` (`keycloak/Dockerfile`) e nessuna estensione Java.
  Gira su Java 21 (verificato il 27/12 nell'immagine). In produzione parte con `start --import-realm`: il realm si
  importa solo al primo avvio, quindi una modifica del file del realm non arriva da sola sul server.
- Keycloak 26.8.4 ha reCAPTCHA solo nella registrazione (`AbstractRegistrationRecaptcha`, una `FormAction`); per la
  pagina di accesso (`UsernamePasswordForm`, id `auth-username-password-form`) e per «Password dimenticata»
  (`ResetCredentialChooseUser`, id `reset-credentials-choose-user`) non c'è niente (verificato il 27/12 nei jar
  dell'immagine).
- La pagina di accesso manda oggi `Content-Security-Policy: frame-src 'self'; frame-ancestors 'self'; object-src
  'none';` (verificato il 27/12): `script-src` non è limitato, ma il riquadro invisibile di reCAPTCHA, servito da
  `https://www.google.com`, sarebbe bloccato.
- Il registro degli accessi (US-113) legge da Keycloak gli eventi `LOGIN` e `LOGIN_ERROR` e mostra il codice
  dell'errore con un testo (`AccessLogTable`); i codici senza testo diventano «Non riuscito».
- Il tema sovrascrive già `template.ftl` (copia di `keycloak.v2`), che vale per tutte le pagine; `login.ftl` e
  `login-reset-password.ftl` sono quelli di Keycloak, con i moduli `kc-form-login` e `kc-reset-password-form`.

## Goals / Non-Goals

**Goals:**
- Il controllo sulle due pagine del realm `nexus`, con le scelte del PO (v3, soglia 0,4, si entra se Google non
  risponde, segno mancante rifiutato, rifiuto che non conta per il blocco).
- Nessun cambio dei flussi di autenticazione del realm: in produzione basta il deploy, le variabili e la CSP.
- Spento senza chiavi, così la CI, lo sviluppo e chi non ha le chiavi lavorano come oggi.
- Provato nella CI senza Google: le prove non devono dipendere da un servizio esterno né consumare verifiche.

**Non-Goals:**
- Le altre pagine di Keycloak, la console di amministrazione e il realm `master`.
- L'API Enterprise di Google (`CreateAssessment` con progetto e chiave API): basta la verifica classica.
- Un'interfaccia per cambiare la soglia da NEXUS: si cambia nel `.env` del server.

## Decisions

### 1. Sostituire i due autenticatori di Keycloak, non i flussi

Due fabbriche nostre con lo **stesso id** di quelle di Keycloak (`auth-username-password-form` e
`reset-credentials-choose-user`) e un `order()` più alto: Keycloak usa la nostra al posto della sua (`ProviderFactory
.order()`, verificato nei jar). I nostri autenticatori estendono `UsernamePasswordForm` e `ResetCredentialChooseUser`:
prima fanno il controllo, poi chiamano il comportamento di Keycloak. Fuori dal realm `nexus`, o senza chiavi, chiamano
solo quello di Keycloak.

*Alternativa scartata:* copiare i flussi `browser` e `reset credentials` nel realm con i nostri autenticatori. Servono
uno script per il server, i flussi nel file del realm (che sostituiscono tutti quelli predefiniti all'importazione) e un
ricordo in più a ogni aggiornamento. La sostituzione per id non tocca il realm, e il realm `master` resta come oggi.

*Rischio:* a un aggiornamento di Keycloak le classi di base possono cambiare. Le prove della CI (punto 6) partono
dall'immagine vera, quindi un cambio che rompe il controllo fa fallire la CI della PR di Dependabot.

### 2. Il controllo prima della password e dell'utente

- Pagina di accesso: in `action`, prima di `super.action`. Rifiuto: evento `LOGIN_ERROR` con l'errore
  `recaptcha_rejected` e lo username scritto (`Details.USERNAME`), poi `context.challenge` con la pagina di accesso, il
  messaggio e lo username già scritto (senza la password). `challenge`, a differenza di `failureChallenge`, non passa
  dal conteggio dei tentativi falliti: il rifiuto non conta per il blocco. Lo verifica la prova del punto 6.
- «Password dimenticata»: in `action`, prima di `super.action`. Rifiuto: la stessa pagina con il messaggio, nessuna
  email. L'evento è un errore di `RESET_PASSWORD`, che il realm non conserva (salva solo `LOGIN` e `LOGIN_ERROR`): resta
  la riga nel log di Keycloak.
- Il messaggio: `nexusRecaptchaRejected` nei messaggi del tema.

### 3. La verifica con Google

`POST https://www.google.com/recaptcha/api/siteverify` con la chiave segreta e il segno, attraverso il client HTTP di
Keycloak, con un tempo massimo di 3 secondi. Google risponde `success`, `score`, `action`, `hostname`, `error-codes`
(verificato il 26/12).

| Risposta | Esito |
|---|---|
| segno mancante nel modulo | rifiuto |
| `success: true`, azione giusta, `score` ≥ soglia | si prosegue |
| `success: true` con `score` < soglia o un'azione diversa | rifiuto |
| `success: false` con `invalid-input-response`, `timeout-or-duplicate` o `missing-input-response` | rifiuto |
| `success: false` con altri errori (per esempio `invalid-input-secret`), errore HTTP, tempo scaduto, rete | si prosegue, con un `WARN` nel log |

Le azioni sono `login` e `reset_password`. Nel log vanno solo l'esito, il punteggio e il codice d'errore: mai il segno,
la chiave, lo username o l'IP.

*Alternativa scartata:* l'API Enterprise. Chiede un progetto, una chiave API e un'altra chiamata; la verifica classica
funziona con le chiavi create nella console di Google Cloud (chiave segreta «legacy»), dentro le stesse 10.000
verifiche gratuite.

### 4. Chiavi e soglia dall'ambiente

`NEXUS_RECAPTCHA_SITE_KEY`, `NEXUS_RECAPTCHA_SECRET_KEY`, `NEXUS_RECAPTCHA_THRESHOLD` (0,4 se manca) e, solo per le
prove, `NEXUS_RECAPTCHA_VERIFY_URL`. Si leggono all'avvio di Keycloak; con una delle due chiavi vuota il controllo è
spento e il log lo dice una volta. Una soglia non valida (fuori da 0–1 o non un numero) ferma l'avvio di Keycloak con un
errore chiaro, invece di spegnere il controllo in silenzio.

In produzione: tre righe nel `compose.yaml` (`${NEXUS_RECAPTCHA_…:-}`) e nel `.env` del PO. Per cambiare la soglia si
cambia il `.env` e si riavvia Keycloak.

*Alternativa scartata:* la configurazione dell'autenticatore nel realm. Finirebbe nel database di Keycloak e
nell'esportazione del realm, e la chiave segreta va tenuta fuori.

### 5. La pagina: lo script di Google al momento dell'invio

- Gli autenticatori mettono nel modulo `nexusRecaptchaSiteKey` e `nexusRecaptchaAction`; senza chiavi non mettono
  niente.
- `template.ftl` (parte «NEXUS»), se c'è la chiave, carica lo script di Google
  (`https://www.google.com/recaptcha/api.js?render=<chiave>&hl=it`) e `js/nexus-recaptcha.js` del tema. Il simbolo
  di reCAPTCHA resta visibile, fisso in basso a destra (PO, 27/12: al posto del testo «Questo sito è protetto da
  reCAPTCHA.», che la FAQ permetteva in alternativa). La pagina ha la classe `nexus-recaptcha`: sugli schermi stretti
  dà spazio in più sotto il piè di pagina, il cui testo arriva fino al bordo, perché il simbolo non lo copra.
- `nexus-recaptcha.js` intercetta l'invio di `kc-form-login` o `kc-reset-password-form`. Chiede il segno a Google
  (`grecaptcha.execute` con l'azione) solo in quel momento, perché un segno vale 2 minuti. Lo mette nel campo nascosto
  `g-recaptcha-response` e invia il modulo. Se lo script di Google non si carica, il modulo parte senza segno e il
  server lo rifiuta con il messaggio: è la scelta del PO.
- Nessuna copia di `login.ftl` né di `login-reset-password.ftl`: meno parti da riallineare a ogni aggiornamento.

### 6. Prove

- **Unitarie** (JUnit, nel modulo `keycloak/extension`): la tabella del punto 3 contro un Google finto (`HttpServer`
  del JDK), la lettura delle variabili, nessun dato personale nel log.
- **Sull'immagine vera** (`tools/ci/keycloak-recaptcha-e2e.sh`, nel job «Tema di Keycloak»): Keycloak con il realm di
  sviluppo e un Google finto in Python. Il Google finto dà il punteggio scritto nel segno (`punteggio-0.9`), «non
  risponde» con un segno apposito, e conta le chiamate. La prova verifica:
  - accesso con 0,9 → reindirizzamento con il codice;
  - 0,1 → pagina con il messaggio;
  - segno mancante → rifiuto;
  - Google muto → si entra;
  - 6 rifiuti e poi 0,9 → si entra (niente blocco);
  - «Password dimenticata» con 0,1 → nessuna email in Mailpit, con 0,9 → email;
  - realm `master` → nessuna chiamata al Google finto;
  - senza le variabili → pagina senza lo script di Google.
- **Frontend:** il testo del nuovo motivo nel registro degli accessi.
- **Collaudo sul PC** con le due chiavi di prova del PO, sulla vera pagina di Google.

### 7. Costruzione dell'immagine

Il `Dockerfile` diventa a più fasi: `javac` di Java 25 (`eclipse-temurin`) compila i sorgenti di
`keycloak/extension` con `--release 21` **contro i jar della stessa immagine di Keycloak** (`/opt/keycloak/lib/lib/`),
e il jar va in `/opt/keycloak/providers/`. Così la build dell'immagine non scarica nulla da Maven Central (che a volte
risponde 429) e l'estensione è compilata esattamente contro il Keycloak su cui gira.

Il `pom.xml` del modulo serve alle prove e all'IDE: dipendenze di Keycloak `provided`; la CI fa girare le prove
unitarie con `-Dkeycloak.version` letto dal `FROM` del `Dockerfile`, quindi sempre con la versione dell'immagine.
Dependabot aggiorna il `pom.xml` (JUnit, AssertJ, plugin; Keycloak no, lo decide l'immagine) e l'immagine di
`eclipse-temurin` del `Dockerfile`.

### 8. CSP del realm

`browserSecurityHeaders.contentSecurityPolicy` = `frame-src 'self' https://www.google.com; frame-ancestors 'self';
object-src 'none';` nel realm di produzione e in quello di sviluppo, per le nuove importazioni. Per il server già
installato c'è `infra/deploy/keycloak-recaptcha-csp.sh`, una tantum e idempotente, come `keycloak-realm-roles.sh`, con
la sua prova nella CI. Resta valida anche senza chiavi: permette solo un riquadro di Google, che senza chiavi nessuna
pagina carica.

## Risks / Trade-offs

- **Una persona con un punteggio basso resta fuori** (VPN, browser che blocca Google, rete aziendale). Il PO lo ha
  scelto consapevolmente: il messaggio dice di scrivere all'ADMIN, e la soglia si abbassa nel `.env`.
- **Le 10.000 verifiche gratuite**: un programma che apre la pagina e invia moduli le consuma. Finite quelle, Google
  risponde con un errore e si entra lo stesso, con il blocco dopo 5 password sbagliate (scelta del PO).
- **Sostituzione per id**: dipende dal comportamento di `order()`. Se Keycloak lo cambia, le prove sull'immagine
  falliscono prima del deploy.
- **Script esterno sulla pagina di accesso**: lo script di Google gira nella pagina in cui si scrive la password. È il
  modo in cui reCAPTCHA funziona; la CSP limita i riquadri a Google, gli script non sono limitati già oggi.
- **Privacy**: l'IP e i dati del browser vanno a Google. Il parere del DPO arriva dopo l'accensione (PO, 26/12).

## Migration Plan

1. Deploy con l'immagine nuova: senza le variabili il controllo è spento.
2. Il PO lancia `keycloak-recaptcha-csp.sh` sul server.
3. Il PO mette nel `.env` la chiave del sito e quella segreta di produzione, e rifà il deploy.
4. Prova in produzione: accesso e «Password dimenticata» con il suo account.

Per tornare indietro basta svuotare le due chiavi nel `.env` e rifare il deploy: le pagine tornano come prima.

## Open Questions

Nessuna: le scelte sono del PO (26/12 e 27/12).
