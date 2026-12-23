## Why

La spec `pwa-shell` chiede che NEXUS, riaperto senza connessione, mostri la shell con l'avviso offline invece
dell'errore del browser. Con Keycloak non succede: `main.tsx` aspetta `initAuth()` prima del primo render, e
`keycloak-js` con `login-required` va subito alla pagina di accesso (`window.location.assign`) senza token salvati.
Senza rete quella pagina non si carica e compare l'errore del browser. In più il service worker non ha mai salvato
niente: il precache ha `manifest.webmanifest` due volte, con revisioni diverse, e Workbox si ferma prima di
registrarsi. Emerso il 22/12 preparando la verifica sul
telefono (US-1301); il PO ha scelto di correggerlo dentro US-1301 (stima da 1 a 2 punti).

## What Changes

- All'avvio, con Keycloak e senza rete (`navigator.onLine` falso), NEXUS non va alla pagina di accesso: mostra una
  pagina propria «Sei offline», fuori dalla shell, senza dati, con «Riprova».
- Quando la rete torna (evento `online`) o con «Riprova», la pagina si ricarica e prosegue con l'accesso come oggi.
- Il precache del service worker torna a funzionare: `webmanifest` esce da `globPatterns`, perché il manifest lo
  aggiunge già il plugin; un controllo nuovo della CI ferma le voci doppie.
- Con l'app già aperta non cambia niente: se la rete cade resta l'avviso «Sei offline…» della shell.
- T-10.1 riscritta per il sito online, con Android e iPhone; una prova nuova sul PC con la rete staccata.

## Capabilities

### New Capabilities

Nessuna.

### Modified Capabilities

- `pwa-shell`: apertura senza rete con la pagina «Sei offline» e ripresa quando torna la rete.

## Non-goals

- Usare NEXUS senza rete: senza accesso non ci sono dati, e le API non vanno mai in cache (GDPR).
- Riconoscere una rete presente ma inutilizzabile (`navigator.onLine` vero): lì resta l'errore del browser.
- Cambiare l'accesso con Keycloak o salvare i token.

## Impact

- Frontend: `main.tsx`, `config/auth/authService.ts`, pagina nuova `pages/OfflineStartPage`, testi in `it.ts`,
  `vite.config.ts`.
- CI: `tools/ci/check-sw-precache.sh` nel job «Frontend», dopo la build.
- Nessuna modifica al backend, nessuna migrazione.
- Documenti: `docs/test/collaudo.md` (T-10.1 e la sezione nuova), backlog e sprint.
