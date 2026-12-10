## MODIFIED Requirements

### Requirement: Disattivazione e cambio di ruolo
L'ADMIN SHALL disattivare, riattivare e cambiare i ruoli di un utente da NEXUS; ogni cambio MUST valere sia in NEXUS sia
in Keycloak, e se Keycloak non risponde nulla cambia. Un utente disattivato MUST NOT accedere e le sue sessioni si
chiudono; i suoi ticket restano consultabili. I nuovi ruoli SHALL valere dal login successivo. A un Tutor con
segnalazioni aperte MUST NOT essere tolto il ruolo Tutor, né può essere disattivato, finché non sono spostate. I ticket
acquisiti a un utente disattivato, o che non ha più né il ruolo Operatore né il ruolo Admin, MUST tornare liberi nella
coda del Call Center; togliendo il ruolo Tutor cade il coordinamento dei progetti. L'ADMIN MUST NOT disattivare se
stesso né togliersi il ruolo Admin; SHALL poter aggiungere o togliere a se stesso i ruoli Tutor e Operatore. In NEXUS
MUST restare sempre almeno un ADMIN attivo. Ogni cambio SHALL essere registrato nell'audit, con i ruoli prima e dopo.

#### Scenario: Operatore disattivato
- **WHEN** l'ADMIN disattiva un operatore con due ticket acquisiti, dopo l'avviso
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
- **WHEN** l'ADMIN toglie il ruolo Operatore a un utente che resta solo Tutor e ha due ticket acquisiti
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

### Requirement: Più ruoli per lo stesso utente
Un utente con più ruoli SHALL vedere in un unico menu le funzioni di tutti i suoi ruoli, senza scegliere ogni volta il
ruolo con cui lavorare, e senza voci doppie. L'elenco delle segnalazioni SHALL offrire le viste di ogni suo ruolo. Un
utente che è insieme Tutor e Operatore SHALL poter acquisire e lavorare anche le segnalazioni che ha inviato
come Tutor.

#### Scenario: Tutor e Operatore
- **WHEN** un utente con i ruoli Tutor e Operatore entra in NEXUS
- **THEN** il menu ha le voci di tutti e due i ruoli una sola volta, e l'elenco delle segnalazioni offre «Le mie» e
  «Del progetto» insieme alle viste della coda

#### Scenario: Le proprie segnalazioni
- **WHEN** un utente con i ruoli Tutor e Operatore acquisisce una segnalazione che ha inviato lui
- **THEN** l'acquisizione riesce, e da lì può lavorarla come ogni altro operatore

### Requirement: L'Admin solo per l'amministrazione
Il ruolo ADMIN SHALL dare l'amministrazione:
- utenti, progetti, cataloghi, calendario, modelli dei documenti e testi dei messaggi;
- registro degli accessi, beneficiari da anonimizzare, spostamento delle segnalazioni e sede di competenza;
- consultazione in sola lettura delle segnalazioni (vista «Tutte», dettaglio e cronologia) e dei beneficiari.

Il lavoro del Call Center MUST richiedere il ruolo CALL_CENTER:
- coda, acquisizione, subentro, abbinamento, mansioni compatibili ed esclusioni;
- fast-track e approvazione delle nuove tipologie;
- bacheca, aziende e mansioni, richieste di contatto.

Un utente che ha solo il ruolo ADMIN MUST ricevere `403` su queste API e non SHALL vederne le voci nel menu. I ticket
acquisiti a un utente che perde il ruolo CALL_CENTER MUST tornare liberi nella coda.

#### Scenario: Solo Admin
- **WHEN** un utente con il solo ruolo ADMIN prova a acquisire una segnalazione, ad aprire le aziende o la gestione
  della bacheca
- **THEN** la risposta è `403` e il menu non ha Aziende, Bacheca né Richieste di contatto

#### Scenario: Consultazione
- **WHEN** un utente con il solo ruolo ADMIN apre l'elenco delle segnalazioni
- **THEN** vede la vista «Tutte» e il dettaglio di ogni segnalazione, senza azioni del Call Center

#### Scenario: Admin e Operatore
- **WHEN** un utente con i ruoli ADMIN e CALL_CENTER lavora la coda
- **THEN** ha tutte le funzioni del Call Center e quelle dell'amministrazione

#### Scenario: Operatore tolto
- **WHEN** l'ADMIN toglie il ruolo CALL_CENTER a un utente che resta solo ADMIN e ha due ticket acquisiti
- **THEN** i due ticket tornano liberi nella coda
