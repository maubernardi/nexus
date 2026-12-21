## Context

Una presa in carico (`tutoring`) ha beneficiario, progetto, Tutor, avvio, chiusura con esito e, nei progetti con il
tutoraggio, il diario degli incontri. Il beneficiario ne ha una sola aperta (indice unico parziale). Oggi
`TicketTransferServiceImpl` sposta la segnalazione e, se la presa in carico collegata è dello stesso Tutor, ne cambia
solo il Tutor con `Tutoring.transferTo`. Le note del diario le leggono il Tutor della presa in carico e il Coordinatore
del progetto (`TutoringDiaryServiceImpl.access`).

## Goals / Non-Goals

**Goals:**
- Spostare una presa in carico dalla scheda, con o senza segnalazione aperta, chiudendola e riaprendola (PO, 17/12).
- Una sola regola per la scheda e per lo spostamento delle segnalazioni.
- Il nuovo Tutor continua il lavoro: legge le note di prima, non le corregge.

**Non-Goals:**
- Spostamenti multipli, blocco della disattivazione, cambio di progetto, annullamento.

## Decisions

### Chiudere e riaprire, sempre
`TutoringTransfer` (componente di servizio) fa lo spostamento in un'unica transazione:
1. chiude la presa in carico con `TRANSFERRED` alla data scelta e la salva subito (`saveAndFlush`), così l'indice
   unico sulla presa in carico aperta non scatta;
2. apre la nuova sul nuovo Tutor, stesso beneficiario e progetto, dalla stessa data, con `transferred_from_id` alla
   vecchia. Il diario è quello della vecchia (`with_diary` uguale): lo spostamento continua lo stesso percorso, e un
   tutoraggio spento nel frattempo non lo toglie (PO, 10/12: l'aperto prosegue);
3. sposta le segnalazioni aperte collegate alla vecchia: nuovo Tutor e nuova presa in carico, con le stesse tracce di
   US-111 (audit `TRANSFER`, il beneficiario segue la segnalazione);
4. registra nell'audit del beneficiario `TUTORING_TRANSFERRED` con la presa in carico vecchia e nuova, il Tutor prima e
   dopo e la data.

`Tutoring.transferTo` sparisce. Alternativa scartata dal PO (17/12): chiudere e riaprire solo con il diario.

### La data
Scelta da chi sposta (A59), oggi se non si cambia: non futura in ora italiana, non prima dell'avvio né dell'ultimo
incontro, come la chiusura. Dalla pagina delle segnalazioni la data è oggi: la pagina sposta più segnalazioni insieme e
non chiede date. Una presa in carico avviata oggi e spostata oggi si chiude e riparte lo stesso giorno.

### Chi sposta e verso chi
L'ADMIN in ogni progetto e il Coordinatore nei progetti che coordina, come in US-111 e US-112. Verso un Tutor attivo
assegnato al progetto, diverso da quello attuale; il Coordinatore anche verso sé. Il Tutor della presa in carico, se
non coordina, non sposta: chiede al Coordinatore. La scheda riceve `transferableId` in `BeneficiaryTutoringDTO`, l'id
della presa in carico solo a chi la può spostare: è a parte da `open.id`, che va solo a chi ne vede il diario, e
l'ADMIN il diario non lo vede. I Tutor possibili arrivano da `GET /api/v1/tutorings/{id}/transfer-targets` quando si
apre la finestra.

### Le note al nuovo Tutor
Nel diario di una presa in carico chiusa, `access` dà le note anche al Tutor di una presa in carico che discende da
quella per spostamenti (`transferred_from_id`, a catena: A → B → C, C legge A e B). Le catene sono corte: si
percorrono in Java. Chi ha spostato la presa in carico, se non è Coordinatore, non legge le note.

### L'esito non si sceglie
`TutoringCloseDTO` rifiuta `TRANSFERRED` sul campo dell'esito; la finestra di chiusura non lo propone. Il database
ammette il valore (`ck_tutoring_outcome`) e il collegamento `transferred_from_id` è unico
(`uq_tutoring_transferred_from`), con chiave esterna `fk_tutoring_transferred_from`.

### L'avviso
`NotificationType.TUTORING_TRANSFERRED` è legato alla presa in carico nuova: `notification.tutoring_id`
(`fk_notification_tutoring`). Da lì vengono la scheda del beneficiario, il progetto e la data, anche quando l'avviso
si rilegge dopo. Testi predefiniti senza nomi di persone, con `{progetto}` e `{data}`; email con
l'oggetto «PORTALE NEXUS - Presa in carico - …» e il collegamento alla scheda. Uno spostamento, un avviso: dalla
pagina delle segnalazioni resta l'avviso della segnalazione (`TICKET_TRANSFERRED`), che dice già che il beneficiario
passa con lei.

### Report
`countClosedByOutcome` esclude `TRANSFERRED`: lo spostamento non è un esito del percorso, che continua. Le persone in
carico si contano già una volta sola, anche con due prese in carico nel periodo.

## Risks / Trade-offs

- [Un Coordinatore sposta per sbaglio] → la finestra dice che cosa succede; si rimedia spostando di nuovo, e l'audit
  tiene tutto.
- [Più prese in carico chiuse nello storico] → è voluto (PO, 17/12): lo storico dice chi ha seguito la persona e fino a
  quando.
- [Dalla pagina delle segnalazioni la data è sempre oggi] → per un'altra data si sposta dalla scheda.

## Migration Plan

V74, solo additiva: nuovo valore nel controllo dell'esito, due colonne con vincoli nominati. Nessun dato da convertire:
gli spostamenti di prima hanno cambiato solo il Tutor e restano così.
