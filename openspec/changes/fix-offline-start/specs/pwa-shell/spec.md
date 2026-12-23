## MODIFIED Requirements

### Requirement: Funzionamento offline della shell
L'applicazione SHALL mettere in cache la shell (HTML, JS, CSS, icone) e SHALL mostrare la shell con un
avviso di stato offline quando la rete non è disponibile, invece dell'errore del browser. Se all'avvio la rete non
c'è, l'applicazione SHALL mostrare una pagina propria «Sei offline», senza andare alla pagina di accesso e senza dati,
e SHALL proseguire con l'accesso appena la rete torna.

#### Scenario: Apertura senza rete
- **WHEN** un utente che ha già visitato l'app la riapre senza connessione
- **THEN** l'app si carica e mostra la pagina «Sei offline» con il pulsante «Riprova», senza andare alla pagina di
  accesso e senza dati
- **AND** il titolo della pagina riceve il focus, così uno screen reader annuncia l'assenza di connessione

#### Scenario: Ritorno della rete
- **WHEN** la connessione torna mentre è aperta la pagina «Sei offline», oppure l'utente sceglie «Riprova» con la
  connessione
- **THEN** l'app si ricarica e prosegue con l'accesso

#### Scenario: Rete persa con l'app aperta
- **WHEN** la connessione cade mentre l'utente usa l'app
- **THEN** la shell resta e mostra un avviso accessibile che segnala l'assenza di connessione
