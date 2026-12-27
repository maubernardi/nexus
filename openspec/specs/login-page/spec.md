# login-page Specification

## Purpose
Pagina di accesso di Keycloak con l'aspetto di NEXUS (tema `nexus`), solo in italiano e conforme a WCAG 2.2 AA,
come il resto dell'app.
## Requirements
### Requirement: Pagina di accesso con l'aspetto del sito
La pagina di accesso di Keycloak per il realm `nexus` SHALL usare il tema `nexus`, con:
- l'intestazione del sito (fondo verde, filetto oro, logo e nome);
- il titolo "Accedi a NEXUS";
- i colori, i font e il piè di pagina del sito.

Il tema SHALL seguire la preferenza chiaro/scuro del sistema e MUST rispettare WCAG 2.2 AA: contrasti, focus visibile,
controlli alti almeno 44 px, nessuno scorrimento orizzontale su schermi stretti.

#### Scenario: Accesso alla PWA
- **WHEN** un utente apre NEXUS senza una sessione
- **THEN** Keycloak mostra "Accedi a NEXUS" con l'intestazione e i colori del sito

#### Scenario: Credenziali errate
- **WHEN** l'utente invia credenziali non valide
- **THEN** il campo è evidenziato con il rosso del sito e il messaggio d'errore è in italiano

### Requirement: Solo italiano
Il realm `nexus` SHALL offrire la sola lingua italiana, che è anche quella predefinita. La pagina di accesso MUST NOT
mostrare il selettore della lingua.

#### Scenario: Browser in inglese
- **WHEN** l'utente apre la pagina di accesso con un browser che preferisce l'inglese
- **THEN** la pagina è in italiano

### Requirement: Tema distribuito con l'immagine di Keycloak
Il tema SHALL far parte dell'immagine `nexus-keycloak` pubblicata a ogni deploy. La CI SHALL verificare che la pagina
di accesso del realm di sviluppo usi il tema, sia in italiano e non abbia il selettore della lingua.

#### Scenario: Deploy successivo
- **WHEN** si pubblica un nuovo commit sulla demo
- **THEN** Keycloak parte dall'immagine con il tema, senza file da copiare sul server

### Requirement: Recupero della password
La pagina di accesso SHALL offrire il collegamento «Password dimenticata?». Indicando username o email, l'utente SHALL
ricevere per email, dal mittente di NEXUS, un collegamento per impostare una nuova password, valido 30 minuti. La pagina
di recupero SHALL usare il tema di NEXUS, in italiano. Quando la password cambia, l'utente SHALL ricevere un'email di
sicurezza; le password sbagliate MUST NOT generare email (richiesta del PO del 07/11).

#### Scenario: Collegamento per email
- **WHEN** un utente sceglie «Password dimenticata?» e scrive la sua email
- **THEN** riceve un'email con il collegamento; aprendolo entro 30 minuti imposta una nuova password ed entra in NEXUS

#### Scenario: Collegamento scaduto
- **WHEN** l'utente apre il collegamento dopo 30 minuti
- **THEN** Keycloak lo rifiuta e propone di chiederne uno nuovo

#### Scenario: Email di sicurezza
- **WHEN** un utente imposta una nuova password con il collegamento
- **THEN** riceve una sola email che lo avvisa del cambio; una password sbagliata all'accesso non manda email

#### Scenario: Pagina con il tema
- **WHEN** si apre la pagina di recupero dalla pagina di accesso
- **THEN** la pagina ha l'intestazione e lo stile di NEXUS

### Requirement: Password comuni rifiutate
Quando un utente imposta o cambia la password, Keycloak SHALL rifiutare una password che compare nell'elenco delle
password più usate, senza distinguere maiuscole e minuscole, con un messaggio in italiano che inviti a sceglierne
un'altra. La regola si aggiunge a quelle esistenti (almeno 12 caratteri, diversa da username ed email) e MUST valere per
la prima password dell'invito, il recupero e ogni aggiornamento.

#### Scenario: Password comune
- **WHEN** un utente sceglie `Password1234` come nuova password
- **THEN** la password è rifiutata con «Password troppo comune» e l'utente resta nella pagina per sceglierne un'altra

#### Scenario: Password non comune
- **WHEN** l'utente sceglie una password lunga che non è nell'elenco
- **THEN** la password è accettata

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

