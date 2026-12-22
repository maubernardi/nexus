## Context

Il sito è controllato da `uptime.yml` (US-1307): ogni 10 minuti dalle 8 alle 20, con la PWA, la configurazione
pubblica di Keycloak e l'API che senza accesso risponde 401. Il backup (US-1302) gira nel servizio `backup` del server
(`backup/nexus-backup`), ogni notte alle 3:30, e scrive l'esito in un file di stato. `backup.yml` lo legge alle 9:07.
GitHub però ritarda i run pianificati di ore. Il PO ha scelto UptimeRobot per il sito e Healthchecks.io per il backup
(27/11); il piano gratuito di UptimeRobot non controlla una risposta 401.

## Goals / Non-Goals

**Goals:**
- Un avviso in pochi minuti, giorno e notte, se il sito non risponde.
- Un avviso entro le 9 se manca il backup della notte, e subito se il backup fallisce.
- Nessun dato e nessun segreto ai servizi esterni; nessun segreto nel repository.

**Non-Goals:**
- Creare gli account o configurare i servizi esterni: lo fa il PO.
- Togliere i controlli di GitHub: restano come seconda rete.

## Decisions

### L'indirizzo di stato
`GET /api/v1/status`, in una risorsa nuova (`StatusResource`), legge lo stato di salute del backend da
`HealthEndpoint`, lo stesso del controllo di salute del container. Ci sono il database e il disco; l'SMTP è già escluso
(`management.health.mail.enabled: false`). Se lo stato è `UP` risponde `200` con «attivo», altrimenti `503` con «non
attivo». La risposta è `text/plain` con `Cache-Control: no-store`.

L'indirizzo sta sotto `/api`, quindi passa dal Caddy di produzione e da quello del collaudo senza regole nuove. Gli
endpoint tecnici (`/actuator`) restano chiusi: esporre `/actuator/health` darebbe un JSON con i nomi dei componenti,
mentre la scelta del 27/11 è una sola parola. È nei percorsi pubblici (`RequestsAuthorizer.PUBLIC_PATHS`), con
`@PreAuthorize("permitAll()")` per dirlo anche sul metodo.

*Alternativa scartata:* una risposta che non tocca il database. Con il database giù NEXUS non funziona, e l'avviso deve
partire.

### I segnali del backup
`nexus-backup` legge `NEXUS_BACKUP_PING_URL`, l'indirizzo del controllo di Healthchecks.io, e manda:
- `<url>/start` appena prende il blocco «un backup alla volta» (un secondo backup che trova il blocco non manda nulla);
- `<url>/fail` a ogni uscita con errore, compreso «non configurato»;
- `<url>` dopo aver scritto l'esito riuscito.

Healthchecks.io accetta tutti e tre e, con il segnale di partenza, misura anche la durata. Ogni segnale è una
richiesta `GET` senza corpo, con `curl` (aggiunto all'immagine): 10 secondi per tentativo e fino a 3 nuovi tentativi.
L'uscita di `curl` non va nel log, perché contiene l'indirizzo. Se l'indirizzo non comincia con `https://` il segnale
non parte (in HTTP solo nella prova della CI, con la variabile che già lo permette per S3).

L'esito ha una riga nuova, `segnale`: «inviato», «non inviato» o «non configurato». `stato` la mostra come «Segnale a
Healthchecks.io: …». Un segnale non arrivato è un avviso, non un errore: il backup resta riuscito e il controllo delle
9 di GitHub non fallisce per questo.

### La configurazione dei servizi (README, fatta dal PO)
- **Healthchecks.io**: un controllo «Backup NEXUS» di tipo *Cron*, `30 3 * * *`, fuso `Europe/Rome`, tolleranza
  (*grace time*) 5 ore e 30 minuti. Senza segnale di riuscita lo stato passa a «down» alle 9:00, anche con l'ora
  legale. Un segnale di fallimento lo fa passare a «down» subito. Con il segnale di partenza, la tolleranza limita anche
  la durata del backup, che oggi dura pochi minuti. L'email arriva all'indirizzo dell'account.
- **UptimeRobot**: tre controlli *HTTP(s)* ogni 5 minuti (il minimo del piano gratuito): `https://portalenexus.it/`,
  `https://auth.portalenexus.it/realms/nexus/.well-known/openid-configuration` e
  `https://portalenexus.it/api/v1/status`, con l'email del PO come contatto di avviso. Una risposta `503` dell'indirizzo
  di stato è un fallimento.
- I termini di UptimeRobot, aggiornati il 26/05/2026, permettono il piano gratuito anche per un uso commerciale.
  Dalla fine del 2024 era solo per uso personale (verificato il 21/12).

### Le prove
- Backend: una prova unitaria della risorsa (UP, DOWN, OUT_OF_SERVICE) e una d'integrazione (senza accesso, testo,
  tipo, cache).
- Backup: `tools/ci/backup-e2e.sh` avvia un ricevitore finto (`python3` dell'immagine stessa) e controlla questi casi:
  - partenza e riuscita;
  - fallimento con «non configurato» e con il caricamento rifiutato;
  - nessun segnale dal secondo backup;
  - ricevitore spento: backup riuscito con l'avviso;
  - indirizzo HTTP rifiutato;
  - indirizzo assente dai log e dallo stato.

## Risks / Trade-offs

- [L'indirizzo del segnale finisce in mano ad altri] → chi lo ha può mandare segnali falsi, non leggere dati: sta solo
  nel `.env`, mai nei log, e il PO lo può rigenerare da Healthchecks.io.
- [Avvisi doppi con GitHub] → voluti: GitHub è la seconda rete, e i suoi avvisi arrivano più tardi.
- [Il piano gratuito cambia] → i limiti e i termini sono scritti nel README con la data della verifica.
- [Serve un deploy] → l'indirizzo di stato e il segnale arrivano con il prossimo deploy, che decide il PO; i controlli
  si configurano dopo.
