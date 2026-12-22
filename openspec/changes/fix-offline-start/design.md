## Context

`main.tsx` chiama `await initAuth()` prima di `createRoot(...).render(<App />)`. In modalità `keycloak`,
`initAuth()` crea il client di `keycloak-js` 26.2.5 e chiama `init({ onLoad: 'login-required', … })`. Con la
configurazione a oggetto (`url`, `realm`, `clientId`), senza DPoP né iframe, `init` non fa richieste di rete: senza
callback nell'indirizzo chiama subito `login()`, cioè `window.location.assign` verso
`<keycloak>/realms/nexus/protocol/openid-connect/auth`. È una navigazione su un altro dominio, fuori dallo scope del
service worker: senza rete compare l'errore del browser. Il service worker si registra in `UpdatePrompt`, dentro
`<App />`, quindi c'è solo dopo il primo accesso riuscito; da lì serve `index.html` e i file dell'app dalla cache.

## Goals / Non-Goals

**Goals:**
- Aperta senza rete, NEXUS mostra una sua pagina con l'avviso e nessun dato.
- Appena torna la rete, NEXUS prosegue da solo con l'accesso; «Riprova» fa lo stesso a mano.

**Non-Goals:**
- Un uso offline con dati: le API restano `NetworkOnly` e senza token non si chiama niente.
- Controllare se Keycloak risponde prima dell'accesso: costerebbe una richiesta a ogni avvio e, con Keycloak fermo,
  «Sei offline» sarebbe falso.

## Decisions

- **Il controllo è `navigator.onLine`, solo in modalità `keycloak`**: in modalità aereo è falso su Android e iPhone.
  In sviluppo (`mock`) l'app non va su Keycloak e la shell mostra già l'avviso.
- **Funzione `canStartAuth()` in `authService`** (vera se l'accesso può partire): `main.tsx` sceglie tra la pagina
  «Sei offline» e il flusso di oggi. La logica sta vicino a `initAuth()`, che è il motivo per cui serve la rete.
- **Pagina fuori dalla shell, come «Account non abilitato»**: senza utente non ci sono menu né dati. Un solo `h1`
  con il focus, titolo della pagina impostato a mano (non c'è il router), il nome completo dell'app sopra.
- **Ripresa con `window.location.reload()`**: sull'evento `online` e con «Riprova». Il ricaricamento passa dal service
  worker, quindi senza rete ricompare la stessa pagina; con la rete `main.tsx` riparte con l'accesso. La funzione è
  una prop con valore predefinito, per le prove.

## Risks / Trade-offs

- Rete presente ma inutilizzabile (Wi-Fi senza Internet): `navigator.onLine` è vero, NEXUS va su Keycloak e resta
  l'errore del browser → fuori dallo scopo, scritto nei non-goals.
- Il primo accesso richiede comunque la rete: senza visita precedente il service worker non c'è e il telefono mostra
  il suo errore → atteso, la spec parla di un utente che ha già visitato l'app.
