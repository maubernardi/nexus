## Why

Oggi l'accesso a NEXUS si difende con il blocco dopo 5 password sbagliate, che però non distingue un programma da una
persona: chi sbaglia apposta 5 volte blocca l'utente vero, e «Password dimenticata» manda un'email a chiunque scriva un
indirizzo. Il PO ha chiesto più controlli sull'accesso, cominciando da reCAPTCHA (US-1316, 26/12), e ha anticipato la
storia nello Sprint 26 (27/12). Keycloak 26.8 ha reCAPTCHA solo nella registrazione, che in NEXUS è spenta.

## What Changes

- **reCAPTCHA invisibile (v3) sulla pagina di accesso e su «Password dimenticata»**: la pagina chiede a Google un
  segno al momento dell'invio, senza caselle né immagini; Keycloak lo verifica con Google prima di guardare la password
  o l'indirizzo. Sotto la soglia (0,4 all'inizio, modificabile) la richiesta è rifiutata con un messaggio che dice di
  riprovare e poi di scrivere all'ADMIN.
- **Un modulo senza il segno è rifiutato**; **se Google non risponde si entra lo stesso**, con una riga nel log di
  Keycloak.
- **Un rifiuto del captcha non conta per il blocco** dopo 5 tentativi; sulla pagina di accesso compare nel registro
  degli accessi come «Non riuscito: controllo anti-robot».
- **Un'estensione Java nell'immagine `nexus-keycloak`** prende il posto del modulo di accesso e della scelta
  dell'utente di «Password dimenticata», solo nel realm `nexus`; le chiavi arrivano dall'ambiente. Senza chiavi il
  captcha è spento e tutto funziona come oggi.
- **La Content-Security-Policy delle pagine di Keycloak** permette il riquadro di Google, nel realm e con uno script
  una tantum per il server.
- **L'avviso «Questo sito è protetto da reCAPTCHA.»** sotto il pulsante delle due pagine, al posto del riquadro che
  reCAPTCHA mostra in basso: Google lo permette se il testo c'è (FAQ di reCAPTCHA, verificata il 27/12).

## Capabilities

### New Capabilities

Nessuna.

### Modified Capabilities

- `login-page`: reCAPTCHA invisibile sulla pagina di accesso e su «Password dimenticata».
- `user-management`: il registro degli accessi mostra il rifiuto del controllo anti-robot.

## Non-goals

- reCAPTCHA sulle altre pagine di Keycloak (invito, cambio della password, profilo), che si aprono da un link
  nell'email o dopo l'accesso, e nella console di amministrazione.
- Una casella o una prova con le immagini per chi è rifiutato: è la scelta del PO del 26/12.
- Il secondo fattore, o un blocco per indirizzo IP.
- Il parere del DPO e l'informativa: arrivano dopo l'accensione, per scelta del PO.

## Impact

- **Nessuna migrazione.**
- Keycloak: un modulo Maven nuovo (`keycloak/extension`), compilato nel `Dockerfile` dell'immagine; il tema `nexus`
  carica lo script di Google e aggiunge l'avviso; il realm di produzione e quello di sviluppo hanno la CSP nuova; uno
  script una tantum per il server già installato.
- Server: tre variabili nuove nel `.env` e nel `compose.yaml` (chiave del sito, chiave segreta, soglia); con le chiavi
  vuote il captcha è spento.
- Collaudo sul PC: le chiavi di prova del PO (0,9 e 0,1) passano a `collaudo.sh` dall'ambiente, mai dal repository.
- CI: le prove dell'estensione con un Google finto; il job del tema controlla che senza chiavi la pagina sia come oggi.
- Frontend: un testo nuovo per il motivo del rifiuto nel registro degli accessi.
- **Accessibilità:** nessuna azione in più per l'utente; l'avviso è un testo semplice, nell'ordine di lettura dopo il
  pulsante, e niente copre i campi; le due pagine restano conformi alla WCAG 2.2 AA (tema chiaro e scuro,
  390 px, tastiera).
- **PWA:** nulla: le pagine di Keycloak non passano dal service worker.
- **Privacy:** Google riceve l'indirizzo IP e i dati del browser di chi apre le due pagine. Dal 2 aprile 2026 Google
  tratta questi dati come responsabile del trattamento per conto di chi usa reCAPTCHA (FAQ di reCAPTCHA, verificata
  il 27/12): lo valuta il DPO, dopo l'accensione (PO, 26/12).
