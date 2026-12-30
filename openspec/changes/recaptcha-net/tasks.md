## 1. Tema e Content-Security-Policy

- [x] 1.1 `template.ftl`: script da `https://www.recaptcha.net/recaptcha/api.js`
- [x] 1.2 CSP con `www.recaptcha.net` e `www.google.com` nel realm di produzione, in quello di sviluppo e in
  `keycloak-recaptcha-csp.sh`

## 2. Prove

- [x] 2.1 `KeycloakRealmCspTest`: policy uguale nei realm e nello script; indirizzo del tema ammesso dalla policy
- [x] 2.2 `keycloak-recaptcha-e2e`: indirizzo dello script, nessun `google.com` nelle pagine, CSP mandata da Keycloak
- [x] 2.3 `keycloak-recaptcha-csp-e2e`: partenza dalla policy di US-1316

## 3. Documenti e chiusura

- [x] 3.1 README con l'ordine del passaggio, collaudo (T-76.1, T-76.2) e backlog
- [ ] 3.2 Controllo nel browser sul collaudo del PC, con le chiavi di prova
- [ ] 3.3 Collaudo del PO sul PC prima del merge (T-76.1)
