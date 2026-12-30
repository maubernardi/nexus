## MODIFIED Requirements

### Requirement: Controllo anti-robot sull'accesso e sul recupero della password
La pagina di accesso e la pagina «Password dimenticata» del realm `nexus` SHALL verificare con reCAPTCHA invisibile
(v3) di Google che il modulo arrivi da una persona, senza chiederle caselle, immagini o altre azioni (US-1316). Il
controllo MUST avvenire prima della verifica della password o della ricerca dell'utente. Google dà un punteggio da 0,0
a 1,0: con un punteggio pari o superiore alla soglia la richiesta SHALL proseguire come oggi; sotto la soglia, o con un
segno di Google mancante, scaduto o di un'altra pagina, la richiesta MUST essere rifiutata con il messaggio «Non siamo
riusciti a verificare che sei una persona. Riprova; se succede ancora, scrivi all'amministratore di NEXUS.». La soglia
iniziale SHALL essere 0,4 e MUST potersi cambiare sul server senza un nuovo rilascio (PO, 26/12).

Se il server non riesce a verificare il segno con Google (Google non risponde, risponde con un errore o ha esaurito le
verifiche del mese), la richiesta SHALL proseguire come se il controllo fosse riuscito, e il fatto MUST finire nel log
di Keycloak (PO, 26/12). Un rifiuto del controllo MUST NOT contare per il blocco dopo i tentativi falliti. Le pagine
SHALL mostrare in basso a destra il simbolo di reCAPTCHA di Google (PO, 27/12), senza che copra il modulo o il testo
del piè di pagina.

Le due pagine SHALL caricare lo script e il riquadro di reCAPTCHA da `www.recaptcha.net` e MUST NOT mandare richieste
a `google.com`, così il browser non manda a Google i cookie di quel dominio (US-1318, PO 29/12). La
Content-Security-Policy delle pagine MUST ammettere il riquadro da `www.recaptcha.net` e da `www.google.com`, perché
il passaggio da una versione all'altra non fermi l'accesso.

Senza le chiavi di Google sul server il controllo SHALL essere spento e le due pagine MUST restare come prima. Il
controllo MUST NOT valere nella console di amministrazione di Keycloak né nelle altre pagine (invito, cambio della
password, profilo). Le chiavi MUST stare solo nell'ambiente del server, mai nel repository né nei log.

#### Scenario: Una persona entra senza accorgersene
- **WHEN** un utente scrive username e password giusti e Google dà un punteggio di 0,9
- **THEN** entra in NEXUS come oggi, senza caselle né immagini

#### Scenario: Punteggio sotto la soglia
- **WHEN** il modulo di accesso arriva con un punteggio di 0,1 e la password giusta
- **THEN** l'accesso è rifiutato con il messaggio del controllo anti-robot, la password non viene verificata e la
  pagina resta quella di accesso con lo username già scritto

#### Scenario: Modulo senza il segno di Google
- **WHEN** un programma manda il modulo di accesso senza il segno di Google
- **THEN** l'accesso è rifiutato con il messaggio del controllo anti-robot

#### Scenario: Google non risponde
- **WHEN** il server non riceve risposta da Google entro pochi secondi
- **THEN** la richiesta prosegue: con la password giusta l'utente entra, e il log di Keycloak registra che il controllo
  è stato saltato

#### Scenario: Il rifiuto non blocca l'utente vero
- **WHEN** il modulo con lo username di un utente arriva 6 volte con un punteggio di 0,1, e poi l'utente entra con
  un punteggio di 0,9 e la password giusta
- **THEN** l'utente entra: i rifiuti del controllo non hanno contato per il blocco dopo 5 tentativi

#### Scenario: Password dimenticata da un programma
- **WHEN** «Password dimenticata» riceve l'email di un utente con un punteggio di 0,1
- **THEN** la richiesta è rifiutata con il messaggio del controllo anti-robot e l'utente non riceve nessuna email

#### Scenario: Password dimenticata da una persona
- **WHEN** «Password dimenticata» riceve l'email di un utente con un punteggio di 0,9
- **THEN** l'utente riceve l'email con il collegamento, come oggi

#### Scenario: Soglia cambiata sul server
- **WHEN** sul server la soglia passa da 0,4 a 0,6 e Keycloak riparte
- **THEN** un punteggio di 0,5 viene rifiutato, senza un nuovo rilascio

#### Scenario: Senza chiavi
- **WHEN** il server non ha le chiavi di Google
- **THEN** le due pagine non caricano nulla da Google, non mostrano l'avviso e funzionano come prima

#### Scenario: Console di amministrazione
- **WHEN** un amministratore di Keycloak accede alla console
- **THEN** la pagina non carica nulla da Google e non fa il controllo

#### Scenario: Simbolo di reCAPTCHA
- **WHEN** si apre la pagina di accesso con le chiavi di Google
- **THEN** in basso a destra c'è il simbolo di reCAPTCHA, che non copre il modulo né il testo del piè di pagina, e la
  pagina è conforme alla WCAG 2.2 AA in tema chiaro e scuro e a 390 px

#### Scenario: reCAPTCHA senza i cookie di google.com
- **WHEN** un utente collegato a un account Google apre la pagina di accesso o «Password dimenticata» con le chiavi di
  Google sul server
- **THEN** lo script e il riquadro di reCAPTCHA arrivano da `www.recaptcha.net` e il browser non manda nessuna richiesta
  a `google.com`

#### Scenario: Passaggio sul server già installato
- **WHEN** sul server con la versione di prima si lancia lo script della Content-Security-Policy
- **THEN** la policy ammette i due indirizzi, le altre intestazioni di sicurezza non cambiano e si entra sia con la
  versione di prima sia con quella nuova
