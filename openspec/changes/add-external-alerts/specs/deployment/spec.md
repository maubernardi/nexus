## ADDED Requirements

### Requirement: Indirizzo pubblico di stato
Il backend SHALL avere un indirizzo pubblico, `/api/v1/status`, raggiungibile senza accesso. Se il backend e il suo
database rispondono SHALL rispondere `200` con il solo testo «attivo»; altrimenti SHALL rispondere `503` con il solo
testo «non attivo». La risposta MUST NOT contenere dati, nomi, versioni o dettagli sui componenti, e MUST NOT essere
messa in cache. L'invio delle email non conta: un SMTP irraggiungibile non rende il backend «non attivo».

#### Scenario: Backend attivo
- **WHEN** da Internet, senza accesso, si apre `https://portalenexus.it/api/v1/status` e il database risponde
- **THEN** la risposta è `200` con il testo «attivo»

#### Scenario: Database giù
- **WHEN** il backend risponde ma il database no
- **THEN** la risposta è `503` con il testo «non attivo»

#### Scenario: Nessun dettaglio
- **WHEN** si legge la risposta, anche con l'utente di un ruolo qualsiasi
- **THEN** c'è solo la parola, senza componenti, versione o altri dati, e la risposta dice di non metterla in cache

### Requirement: Controllo continuo del sito
Un servizio esterno, UptimeRobot (scelta del PO, 27/11), SHALL controllare ogni 5 minuti, giorno e notte, che
rispondano la PWA, Keycloak (la configurazione pubblica del realm `nexus`) e l'indirizzo pubblico di stato. Se un
controllo fallisce, il servizio SHALL avvisare il PO per email. Al servizio SHALL arrivare solo gli indirizzi
pubblici, senza segreti. L'account e i controlli li SHALL creare il PO, con le istruzioni del README. Il controllo di
GitHub (Controllo della disponibilità) SHALL restare come seconda rete.

#### Scenario: Sito giù di notte
- **WHEN** alle 2 di notte il backend smette di rispondere
- **THEN** il controllo dell'indirizzo di stato fallisce entro pochi minuti e il PO riceve un'email

#### Scenario: Sito online
- **WHEN** la PWA, Keycloak e l'indirizzo di stato rispondono
- **THEN** nessuno viene avvisato

### Requirement: Segnale del backup
Il servizio di backup SHALL mandare a un servizio esterno, Healthchecks.io (scelta del PO, 27/11), un segnale quando
il backup parte, uno quando riesce e uno quando fallisce, compreso il caso «non configurato». Il servizio esterno,
configurato dal PO con le istruzioni del README, SHALL aspettare il segnale di riuscita del backup delle 3:30 entro le
9, ora italiana, anche con l'ora legale, e SHALL avvisare il PO per email se non arriva, o subito se arriva il segnale
di fallimento. L'indirizzo del segnale SHALL stare solo nel `.env` del server, MUST NOT comparire nei log o
nell'esito, e SHALL essere HTTPS. Il segnale MUST NOT portare dati. Un segnale non arrivato MUST NOT far fallire il
backup: l'esito lo SHALL riportare come avviso. Senza indirizzo il backup SHALL funzionare come prima e l'esito SHALL
dire che il segnale non è configurato. Il controllo del mattino di GitHub SHALL restare come seconda rete.

#### Scenario: Backup della notte riuscito
- **WHEN** il backup delle 3:30 riesce
- **THEN** Healthchecks.io riceve il segnale di partenza e quello di riuscita, e alle 9 nessuno viene avvisato

#### Scenario: Backup fallito
- **WHEN** il caricamento su IONOS fallisce, o il backup non è configurato
- **THEN** Healthchecks.io riceve il segnale di fallimento e il PO riceve un'email senza aspettare le 9

#### Scenario: Server spento
- **WHEN** alle 9 Healthchecks.io non ha ricevuto il segnale di riuscita della notte
- **THEN** il PO riceve un'email

#### Scenario: Healthchecks.io irraggiungibile
- **WHEN** il backup riesce ma il segnale non arriva a Healthchecks.io
- **THEN** il backup resta riuscito e l'esito riporta l'avviso del segnale non arrivato

#### Scenario: Segnale non configurato
- **WHEN** nel `.env` manca l'indirizzo del segnale
- **THEN** il backup funziona come prima e l'esito dice che il segnale non è configurato

#### Scenario: Indirizzo senza HTTPS
- **WHEN** l'indirizzo del segnale non comincia con `https://`
- **THEN** il segnale non parte e l'esito lo segnala, senza mostrare l'indirizzo

#### Scenario: Prova nella CI
- **WHEN** una PR cambia il servizio di backup
- **THEN** la CI riceve i segnali con un servizio finto e controlla la partenza, la riuscita, il fallimento e che
  l'indirizzo non compaia nei log
