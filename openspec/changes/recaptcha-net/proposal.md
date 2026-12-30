## Why

Le pagine di Keycloak caricano reCAPTCHA da `www.google.com` (US-1316). Chi è collegato a un account Google manda così a
Google anche i cookie di `google.com`, che al controllo non servono. Google indica `www.recaptcha.net` come alternativa
(FAQ di reCAPTCHA, letta il 29/12). Il PO ha chiesto il cambio il 29/12 (US-1318).

## What Changes

- **Lo script e il riquadro di reCAPTCHA arrivano da `www.recaptcha.net`**, sulla pagina di accesso e su «Password
  dimenticata». Simbolo, soglia, chiavi e messaggi non cambiano.
- **La Content-Security-Policy delle pagine di Keycloak ammette i due indirizzi**, `www.recaptcha.net` e
  `www.google.com`, nel realm e nello script una tantum per il server, che si lancia **prima** del deploy.

## Capabilities

### New Capabilities

Nessuna.

### Modified Capabilities

- `login-page`: le pagine caricano reCAPTCHA da `www.recaptcha.net` e non mandano richieste a `google.com`.

## Non-goals

- La verifica dal server (`siteverify`) resta su `www.google.com`: la fa Keycloak e non porta i cookie dell'utente.
- `www.gstatic.com`, da cui lo script di Google carica il suo codice, resta com'è: è un altro dominio e non riceve i
  cookie di `google.com`.
- L'informativa privacy (US-1317).

## Impact

- **Nessuna migrazione**, nessuna variabile nuova.
- Keycloak: `template.ftl` del tema; la CSP nei due file del realm e in `infra/deploy/keycloak-recaptcha-csp.sh`.
- Produzione: lo script della CSP prima del deploy, lanciato dal PO con `sudo bash`.
- CI: le prove sull'immagine controllano l'indirizzo dello script, la CSP e il passaggio dalla policy di US-1316.
- **Accessibilità e PWA:** nulla cambia; le pagine di Keycloak non passano dal service worker.
- **Privacy:** Google riceve ancora l'indirizzo IP e i dati del browser, ma non più i cookie di `google.com`.
