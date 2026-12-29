## Context

- `template.ftl` carica `https://www.google.com/recaptcha/api.js`; la CSP del realm è `frame-src 'self'
  https://www.google.com; …`. In produzione c'è questa policy dal 27/12.
- Verificato il 29/12: `https://www.recaptcha.net/recaptcha/api.js` risponde con lo stesso script di `www.google.com`,
  tranne l'indirizzo di base (`__recaptcha_api`), che diventa `https://www.recaptcha.net/recaptcha/api2/`. Da lì
  arriva il riquadro. Il codice vero e proprio viene da `www.gstatic.com` in entrambi i casi.
- `script-src` non è limitato: conta solo `frame-src`.
- Un riquadro bloccato non dà il segno di Google, e un modulo senza segno è rifiutato (US-1316): con la policy vecchia e
  il tema nuovo **nessuno entra**.

## Goals / Non-Goals

**Goals:** nessuna richiesta del browser a `google.com` dalle due pagine; un passaggio in produzione senza interrompere
l'accesso e con il ritorno indietro possibile.

**Non-Goals:** cambiare la verifica dal server, la soglia o le chiavi.

## Decisions

### 1. Indirizzo fisso nel tema

`www.recaptcha.net` è scritto in `template.ftl`, come prima `www.google.com`. *Alternativa scartata:* una variabile
d'ambiente. Aggiungerebbe una combinazione in più da tenere allineata con la CSP, senza un uso previsto.

### 2. La CSP ammette i due indirizzi

`frame-src 'self' https://www.recaptcha.net https://www.google.com`. La policy nuova va bene per la versione di prima e
per quella nuova: si lancia lo script, si controlla l'accesso, poi si fa il deploy, e si può tornare alla versione di
prima senza toccare il realm. *Alternativa scartata:* solo `www.recaptcha.net`, che fermerebbe l'accesso tra lo script e
il deploy.

### 3. Prove

- `KeycloakRealmCspTest`: la stessa policy nei due realm e nello script, e l'indirizzo del tema ammesso dalla policy.
- `keycloak-recaptcha-e2e`: sull'immagine vera, le due pagine caricano lo script da `www.recaptcha.net`, non contengono
  `google.com` e la CSP mandata da Keycloak ammette il riquadro.
- `keycloak-recaptcha-csp-e2e`: lo script parte dalla policy di US-1316, cioè da com'è la produzione.
- Nel browser, sul collaudo del PC con le chiavi di prova: gli indirizzi delle richieste e nessun errore della CSP.

## Risks / Trade-offs

- **Deploy prima dello script**: ogni accesso è rifiutato. L'ordine è nel README e in T-76.2; per rimediare basta
  lanciare lo script o ripubblicare la versione di prima.
- **Una rete che blocca `www.recaptcha.net` ma non `www.google.com`**: chi la usa non entra. È lo stesso rischio
  accettato con US-1316 per `www.google.com`.

## Migration Plan

1. Il PO unisce la PR.
2. Il PO lancia `keycloak-recaptcha-csp.sh` sul server e controlla di entrare ancora.
3. Deploy di `main`; accesso e controllo del log (T-76.2).

Ritorno indietro: deploy della versione di prima; la policy può restare.

## Open Questions

Nessuna.
