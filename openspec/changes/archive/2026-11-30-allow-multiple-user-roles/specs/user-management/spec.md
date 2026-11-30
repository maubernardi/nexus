## MODIFIED Requirements

### Requirement: Creazione degli utenti
L'ADMIN SHALL creare un utente da NEXUS indicando nome, cognome, username, email, telefono facoltativo e uno o più ruoli
tra Tutor, Operatore del Call Center e Admin. L'utente MUST esistere in Keycloak e in NEXUS con lo stesso
identificativo e i ruoli scelti. Username ed email MUST essere unici, senza distinguere maiuscole e minuscole. Se
l'account Keycloak viene creato ma NEXUS non salva l'utente, l'account MUST essere cancellato. La creazione SHALL essere
registrata nell'audit senza i valori dei dati personali.

#### Scenario: Nuovo utente
- **WHEN** l'ADMIN crea «Mario Rossi», username `mario.rossi`, con i ruoli Tutor e Operatore
- **THEN** l'utente esiste in NEXUS e in Keycloak con lo stesso identificativo e i due ruoli, compare nell'elenco degli
  utenti e la creazione è nell'audit

#### Scenario: Nessun ruolo
- **WHEN** l'ADMIN non spunta nessun ruolo
- **THEN** il campo dei ruoli segnala che ne serve almeno uno e nessun utente viene creato

#### Scenario: Username proposto
- **WHEN** l'ADMIN scrive nome e cognome e lo username è vuoto
- **THEN** lo username proposto è `nome.cognome`, senza accenti né spazi, e si può cambiare

#### Scenario: Dati già usati
- **WHEN** lo username o l'email sono già usati da un altro utente, in NEXUS o in Keycloak
- **THEN** il campo segnala il problema e nessun utente viene creato

#### Scenario: Salvataggio in NEXUS non riuscito
- **WHEN** Keycloak crea l'account ma NEXUS non riesce a salvare l'utente
- **THEN** l'account Keycloak viene cancellato e l'ADMIN vede l'errore

#### Scenario: Solo l'ADMIN
- **WHEN** un Tutor o un operatore chiede l'elenco o la creazione degli utenti
- **THEN** la risposta è `403`

### Requirement: Disattivazione e cambio di ruolo
L'ADMIN SHALL disattivare, riattivare e cambiare i ruoli di un utente da NEXUS; ogni cambio MUST valere sia in NEXUS
sia in Keycloak, e se Keycloak non risponde nulla cambia. Un utente disattivato MUST NOT accedere e le sue sessioni si
chiudono; i suoi ticket restano consultabili. I nuovi ruoli SHALL valere dal login successivo. A un Tutor con
segnalazioni aperte MUST NOT essere tolto il ruolo Tutor, né può essere disattivato, finché non sono spostate. I ticket
in carico a un utente disattivato, o che non ha più né il ruolo Operatore né il ruolo Admin, MUST tornare liberi nella
coda del Call Center; togliendo il ruolo Tutor cade il coordinamento dei progetti. L'ADMIN MUST NOT disattivare se
stesso né togliersi il ruolo Admin; SHALL poter aggiungere o togliere a se stesso i ruoli Tutor e Operatore. In NEXUS
MUST restare sempre almeno un ADMIN attivo. Ogni cambio SHALL essere registrato nell'audit, con i ruoli prima e dopo.

#### Scenario: Operatore disattivato
- **WHEN** l'ADMIN disattiva un operatore con due ticket in carico, dopo l'avviso
- **THEN** l'operatore non accede più a NEXUS né a Keycloak, i due ticket sono liberi nella coda e la cronologia
  mostra «Tornata in coda»

#### Scenario: Riattivazione
- **WHEN** l'ADMIN riattiva un utente disattivato
- **THEN** l'utente accede di nuovo con la sua password

#### Scenario: Tutor con segnalazioni aperte
- **WHEN** l'ADMIN prova a disattivare un Tutor, o a togliergli il ruolo Tutor, mentre ha segnalazioni aperte
- **THEN** l'operazione è rifiutata e la pagina rimanda allo spostamento delle segnalazioni

#### Scenario: Cambio di ruolo
- **WHEN** l'ADMIN aggiunge il ruolo Tutor a un operatore
- **THEN** l'utente ha i due ruoli in NEXUS e in Keycloak, le sue sessioni si chiudono e al login successivo vede le
  funzioni di tutti e due; un token emesso prima del cambio non riporta indietro i ruoli in NEXUS

#### Scenario: Ruolo Operatore tolto
- **WHEN** l'ADMIN toglie il ruolo Operatore a un utente che resta solo Tutor e ha due ticket in carico
- **THEN** i due ticket tornano liberi nella coda

#### Scenario: L'ADMIN stesso
- **WHEN** l'ADMIN prova a disattivare il proprio utente o a togliersi il ruolo Admin
- **THEN** l'operazione è rifiutata

#### Scenario: L'ADMIN si aggiunge un ruolo
- **WHEN** l'ADMIN si aggiunge il ruolo Tutor
- **THEN** il ruolo vale in NEXUS e in Keycloak dal suo prossimo accesso, e la sua sessione resta aperta

#### Scenario: Keycloak non raggiungibile
- **WHEN** Keycloak non risponde durante la disattivazione o il cambio dei ruoli
- **THEN** la risposta è `503` e in NEXUS non cambia nulla

## ADDED Requirements

### Requirement: Più ruoli per lo stesso utente
Un utente con più ruoli SHALL vedere in un unico menu le funzioni di tutti i suoi ruoli, senza scegliere ogni volta il
ruolo con cui lavorare, e senza voci doppie. L'elenco delle segnalazioni SHALL offrire le viste di ogni suo ruolo. Un
utente che è insieme Tutor e Operatore SHALL poter prendere in carico e lavorare anche le segnalazioni che ha inviato
come Tutor.

#### Scenario: Tutor e Operatore
- **WHEN** un utente con i ruoli Tutor e Operatore entra in NEXUS
- **THEN** il menu ha le voci di tutti e due i ruoli una sola volta, e l'elenco delle segnalazioni offre «Le mie» e
  «Del progetto» insieme alle viste della coda

#### Scenario: Le proprie segnalazioni
- **WHEN** un utente con i ruoli Tutor e Operatore prende in carico una segnalazione che ha inviato lui
- **THEN** la presa in carico riesce, e da lì può lavorarla come ogni altro operatore
