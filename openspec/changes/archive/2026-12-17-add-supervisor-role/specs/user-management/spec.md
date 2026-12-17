## MODIFIED Requirements

### Requirement: Creazione degli utenti
L'ADMIN SHALL creare un utente da NEXUS indicando nome, cognome, username, email, telefono facoltativo e uno o più ruoli
tra Tutor, Operatore del Call Center, Admin e Supervisore. L'utente MUST esistere in Keycloak e in NEXUS con lo stesso
identificativo e i ruoli scelti. Username ed email MUST essere unici, senza distinguere maiuscole e minuscole. Se
l'account Keycloak viene creato ma NEXUS non salva l'utente, l'account MUST essere cancellato. La creazione SHALL essere
registrata nell'audit senza i valori dei dati personali.

#### Scenario: Nuovo utente
- **WHEN** l'ADMIN crea «Mario Rossi», username `mario.rossi`, con i ruoli Tutor e Operatore
- **THEN** l'utente esiste in NEXUS e in Keycloak con lo stesso identificativo e i due ruoli, compare nell'elenco degli
  utenti e la creazione è nell'audit

#### Scenario: Nuovo Supervisore
- **WHEN** l'ADMIN crea un utente con il solo ruolo Supervisore
- **THEN** l'utente esiste in NEXUS e in Keycloak con il ruolo `SUPERVISOR`, e nell'elenco degli utenti il ruolo è
  «Supervisore»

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

### Requirement: Progetti assegnati ai Tutor
L'ADMIN SHALL assegnare e togliere i progetti di un Tutor da NEXUS. Il Tutor MUST vedere in sola lettura i ticket dei
progetti assegnati e poter segnalare solo su quelli, a partire dalla richiesta successiva. Solo i Tutor SHALL avere
progetti assegnati come Tutor: Call Center e ADMIN vedono già tutti i progetti, il Supervisore ha i suoi progetti a
parte (requisito «Progetti del Supervisore»). Un progetto disattivato MUST NOT essere assegnato, ma se è già assegnato
SHALL poter essere tolto. Ogni modifica SHALL essere registrata nell'audit con i progetti prima e dopo.

#### Scenario: Assegnazione di un progetto
- **WHEN** l'ADMIN assegna il progetto POLIS a un Tutor
- **THEN** il Tutor vede in sola lettura i ticket di POLIS, può scegliere POLIS in una nuova segnalazione e la
  modifica è nell'audit

#### Scenario: Progetto tolto
- **WHEN** l'ADMIN toglie il progetto POLIS a un Tutor
- **THEN** il Tutor non vede più i ticket di POLIS degli altri Tutor; i ticket che ha segnalato lui restano suoi

#### Scenario: Progetto disattivato
- **WHEN** l'ADMIN prova ad assegnare un progetto disattivato
- **THEN** l'assegnazione è rifiutata; un progetto disattivato già assegnato si può togliere

#### Scenario: Utente che non è Tutor
- **WHEN** l'ADMIN prova ad assegnare progetti come Tutor a un operatore del Call Center, a un ADMIN o a un
  Supervisore
- **THEN** l'assegnazione è rifiutata e l'elenco degli utenti indica «Tutti» per i progetti dell'operatore e
  dell'ADMIN

#### Scenario: Solo l'ADMIN
- **WHEN** un Tutor o un operatore prova a cambiare i progetti di un utente
- **THEN** la risposta è `403`

## ADDED Requirements

### Requirement: Il ruolo Supervisore
NEXUS SHALL avere il ruolo **Supervisore** (`SUPERVISOR`), che si somma agli altri ruoli con le regole di tutti i ruoli
(cambio dall'ADMIN, in NEXUS e in Keycloak insieme, dal login successivo, nell'audit). Il Supervisore MUST NOT vedere le
persone: le API delle segnalazioni, dei beneficiari, delle prese in carico e del diario, delle aziende e dei cataloghi
MUST rispondergli `403` se non ha anche un altro ruolo che le consente. Il Supervisore SHALL usare il suo utente, il
profilo, le notifiche e il registro dei suoi accessi. Nel menu SHALL avere solo «Home» e «Report». La pagina «Report»
SHALL elencare i progetti del Supervisore; un progetto disattivato SHALL comparire con l'indicazione «disattivato».

#### Scenario: Solo Supervisore
- **WHEN** un utente con il solo ruolo Supervisore chiede l'elenco delle segnalazioni, la scheda di un beneficiario o
  le aziende
- **THEN** la risposta è `403`, e il menu ha solo «Home» e «Report»

#### Scenario: Il suo profilo
- **WHEN** il Supervisore apre il profilo, le notifiche o i suoi accessi
- **THEN** li vede come ogni altro utente

#### Scenario: Pagina «Report»
- **WHEN** il Supervisore di GOL e POLIS apre «Report»
- **THEN** la pagina elenca GOL e POLIS, e nessun dato di persone

#### Scenario: Tutor e Supervisore
- **WHEN** un utente Tutor di GOL è anche Supervisore di POLIS
- **THEN** vede le funzioni del Tutor sui ticket di GOL e la pagina «Report» con POLIS, ma non i ticket né i beneficiari
  di POLIS

### Requirement: Progetti del Supervisore
L'ADMIN SHALL scegliere i progetti di un Supervisore nella pagina «Progetti» dell'utente, in una sezione separata da
quella dei progetti del Tutor. Solo i Supervisori SHALL avere progetti come Supervisore. Un progetto disattivato MUST
NOT essere assegnato, ma se è già assegnato SHALL poter essere tolto. Ogni modifica SHALL essere registrata nell'audit
con i progetti prima e dopo. Ogni progetto MUST comparire una sola volta tra quelli di un Supervisore, anche nel
database. I progetti di chi perde il ruolo Supervisore SHALL restare, come quelli del Tutor, e tornare validi se il
ruolo torna.

#### Scenario: Assegnazione
- **WHEN** l'ADMIN assegna GOL e POLIS a un Supervisore
- **THEN** la pagina «Report» del Supervisore elenca GOL e POLIS, l'elenco degli utenti li indica come «GOL
  (Supervisore)» e «POLIS (Supervisore)», e la modifica è nell'audit

#### Scenario: Utente che non è Supervisore
- **WHEN** l'ADMIN prova ad assegnare progetti come Supervisore a un utente senza il ruolo
- **THEN** l'assegnazione è rifiutata

#### Scenario: Progetto disattivato
- **WHEN** l'ADMIN prova ad assegnare a un Supervisore un progetto disattivato
- **THEN** l'assegnazione è rifiutata; un progetto disattivato già assegnato si può togliere

#### Scenario: Tutor e Supervisore
- **WHEN** l'ADMIN apre i progetti di un utente Tutor e Supervisore e cambia solo quelli del Supervisore
- **THEN** i progetti del Tutor e i coordinamenti restano come prima
