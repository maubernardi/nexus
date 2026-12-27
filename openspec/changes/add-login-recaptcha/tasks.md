## 1. Estensione di Keycloak

- [ ] 1.1 Modulo Maven `keycloak/extension` (Java 21 con `--release`, dipendenze di Keycloak `provided` alla versione
  dell'immagine); `./mvnw verify` del modulo verde
- [ ] 1.2 Impostazioni dall'ambiente (`NEXUS_RECAPTCHA_*`): spento senza chiavi, soglia 0,4 se manca, avvio fermato con
  una soglia non valida; prove unitarie
- [ ] 1.3 Verifica con Google (`siteverify`, 3 secondi) con la tabella degli esiti del design; prove unitarie contro un
  Google finto, log senza segno, chiave, username né IP
- [ ] 1.4 Autenticatore della pagina di accesso (id `auth-username-password-form`, `order()` più alto): attributi del
  modulo, controllo prima della password, evento `LOGIN_ERROR` `recaptcha_rejected` con lo username, `challenge` senza
  conteggio; fuori dal realm `nexus` o senza chiavi come Keycloak
- [ ] 1.5 Autenticatore di «Password dimenticata» (id `reset-credentials-choose-user`): controllo prima della ricerca
  dell'utente, nessuna email al rifiuto
- [ ] 1.6 `keycloak/Dockerfile` a due fasi: compila il modulo con le prove e copia il jar in `providers/`; Dependabot
  per il `pom.xml` del modulo e per l'immagine di Maven

## 2. Tema

- [ ] 2.1 `template.ftl`: script di Google e `js/nexus-recaptcha.js` solo con la chiave, testo «Questo sito è protetto
  da reCAPTCHA.», riquadro di Google nascosto; messaggio `nexusRecaptchaRejected` in `messages_it.properties`
- [ ] 2.2 `nexus-recaptcha.js`: segno chiesto all'invio di `kc-form-login` e `kc-reset-password-form`, campo
  `g-recaptcha-response`, invio anche se lo script di Google non c'è

## 3. Realm e server

- [ ] 3.1 CSP con `frame-src 'self' https://www.google.com` nel realm di produzione e in quello di sviluppo
- [ ] 3.2 `infra/deploy/keycloak-recaptcha-csp.sh`, una tantum e idempotente, con la prova nella CI
- [ ] 3.3 `NEXUS_RECAPTCHA_SITE_KEY`, `NEXUS_RECAPTCHA_SECRET_KEY` e `NEXUS_RECAPTCHA_THRESHOLD` nel `compose.yaml` del
  server, vuote se mancano; README con le chiavi, la soglia e il ritorno indietro
- [ ] 3.4 `infra/collaudo/collaudo.sh`: le chiavi di prova dall'ambiente del PO, mai nel repository; un modo per passare
  dalla chiave 0,9 alla 0,1

## 4. CI

- [ ] 4.1 `tools/ci/keycloak-recaptcha-e2e.sh` nel job «Tema di Keycloak», con il Google finto e gli scenari del
  design (0,9, 0,1, segno mancante, Google muto, 6 rifiuti, «Password dimenticata» con Mailpit, realm `master`, senza
  variabili)

## 5. Frontend

- [ ] 5.1 Motivo `recaptcha_rejected` nel registro degli accessi: «controllo anti-robot»; prova del componente con axe

## 6. Documenti e chiusura

- [ ] 6.1 Collaudo: sezione nuova in `docs/test/collaudo.md`, sul PC con le chiavi di prova e in produzione dopo il
  deploy
- [ ] 6.2 Backlog e sprint aggiornati; verifiche (`./mvnw verify`, frontend, prova sull'immagine, `openspec validate
  --strict`)
- [ ] 6.3 Collaudo del PO sul PC prima del merge
