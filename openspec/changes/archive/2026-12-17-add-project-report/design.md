## Context

Con US-1410 il Supervisore ha i suoi progetti in `supervisor_project` e la pagina «Report» con il loro elenco; il
Coordinatore è un Tutor con `user_project.coordinator`. I numeri si ricavano da tre tabelle:

- `tutoring`: la presa in carico, con `started_at` e `closed_at` come giorni scelti da chi registra (V67);
- `internship`: la scheda del tirocinio, con `start_date`; la fine effettiva è in `closure_report.actual_end_date`, le
  sospensioni in `internship_suspension`;
- `ticket` con `ticket_status_history`: ogni cambio di stato con il suo istante, dalla creazione.

Apache POI (`poi-ooxml`) c'è già per i documenti Word. L'immagine di produzione è una JRE Alpine senza font.

## Goals / Non-Goals

**Goals:**
- Un file Excel con i numeri di un progetto a una data, per il Supervisore e per il Coordinatore.
- Numeri che si possono rifare: con la stessa data e gli stessi dati registrati, lo stesso report.
- Una struttura a fogli a cui US-1412 aggiunge i suoi.

**Non-Goals:**
- Le statistiche di US-1412; altri formati; report su più progetti.

## Decisions

### Di chi sono i report
`CurrentUserService.reportProjects()` resta l'unica regola: i progetti di cui si è Supervisore (solo con il ruolo
`SUPERVISOR`) più quelli che si coordinano (solo con il ruolo `TUTOR`), una volta ciascuno, per nome. Il controllo del
ruolo serve perché chi lo perde tiene i progetti (US-1410). `GET /me/report-projects` si apre ai Tutor: senza
coordinamenti l'elenco è vuoto. Il download cerca il progetto in quell'elenco: se non c'è, `404`, uguale per un progetto
che non esiste. I progetti disattivati restano scaricabili, finché l'ADMIN non li toglie.

### L'API del report
`GET /api/v1/reports/projects/{projectId}?date=aaaa-mm-gg&from=aaaa-mm-gg`, con `from` facoltativo. Errori sui campi:
data mancante, data futura, «dal» dopo la data. Risposta `attachment` con `Cache-Control: no-store`, nome
`report-<codice>-<data>.xlsx`. È una lettura senza dati di persone: non va nell'audit, come gli elenchi.

### Come si conta
Le date dei dati sono giorni; gli istanti si confrontano con le mezzanotti di Roma (`TimeConfig.ZONE`).

| Numero | Regola |
|---|---|
| Beneficiari attivi | `count(distinct beneficiary_id)` con `started_at <= X` e `closed_at` nullo o `>= X` |
| Tirocini attivi | segnalazioni in tirocinio o chiuse, inizio `<= X` e, se chiuse, fine effettiva `>= X` |
| di cui sospesi | tra quelli, con una sospensione che comprende X |
| Segnalazioni | create da «dal» alla fine del giorno X; stato = l'ultimo cambio entro la fine del giorno X |

- L'**inizio** è quello della scheda; se il Tutor l'ha svuotato dopo l'avvio, il giorno del passaggio a «In tirocinio».
  Un tirocinio avviato in NEXUS con l'inizio nel futuro non è ancora attivo.
- La **fine effettiva** manca solo nei report di restituzione inviati prima di US-1009: vale il giorno dell'invio.
- Un tirocinio oltre la fine prevista ma senza report di restituzione resta attivo: la fine prevista non si guarda.
- Lo **stato alla data**: se lo storico non ha nulla entro la data (solo dati importati o dimostrativi), vale il primo
  stato dello storico, altrimenti lo stato di oggi.
- Nel foglio delle segnalazioni ci sono tutti gli stati, anche con zero, nell'ordine del percorso e con i nomi delle
  schermate: così i file di date diverse si confrontano riga per riga.

Alternativa scartata per i tirocini: contare dallo storico degli stati, cioè da quando il Tutor preme «Avvia il
tirocinio». Un avvio registrato in ritardo sposterebbe i numeri; le date della scheda sono quelle vere.

I conteggi sono query native nei repository (`TutoringRepository`, `InternshipRepository`, `TicketRepository`): una per
foglio, senza caricare le entità delle persone.

### Il file
`ProjectReportWorkbook` riceve l'intestazione (progetto, «dal», data) e un elenco di `ReportSheet` (nome, come si conta,
righe «voce, numero»): US-1412 aggiunge fogli senza toccarlo. Ogni foglio ha il titolo, il progetto, le date come date
vere, la riga «Voce | Numero» e, sotto, come si conta. Larghezze fisse: `autoSizeColumn` misura i caratteri con i font
di sistema, che nell'immagine di produzione non ci sono. In stampa ogni foglio sta in una pagina in larghezza, e ogni
stile dichiara il carattere, perché LibreOffice altrimenti ne sceglie un altro. La prova sul collaudo scarica il file dal
container vero.

### La pagina
Un modulo con «Progetto», «Alla data» e «Dal», e «Scarica il report (.xlsx)». Con un solo progetto è già scelto. Errori
come negli altri moduli (riepilogo con il focus e messaggio sul campo), esito in una regione `status`. Il nome del file
lo compone la pagina, come per gli altri documenti. La rotta `/report` ammette il Supervisore e chi coordina: gli altri
Tutor vedono «Accesso non consentito». `RoleRoute`, la voce di menu e il collegamento della Home usano il campo
`coordinator` dell'utente corrente.

### Dati dimostrativi
I tre tirocini finti (t8 in corso, t9 e t10 chiusi) non avevano la scheda né lo storico: `R__seed_07` li aggiunge. t8 ha
una sospensione attorno al giorno del seed, così c'è un «di cui sospesi» da vedere. Le date della scheda di t9 e t10
sono fisse, come la loro fine effettiva.

## Risks / Trade-offs

- [Un dato corretto dopo cambia un report passato] → voluto: le date registrate sono quelle vere. Nel file c'è scritto
  come si conta.
- [In un progetto con pochissime persone un numero piccolo può dire qualcosa su una di loro] → i fogli di questa storia
  hanno solo totali; per le statistiche di US-1412 se ne decide lì.
- [Con molti dati la query sullo stato alla data legge lo storico di ogni segnalazione] → l'indice
  `ix_ticket_status_history_ticket (ticket_id, created_at)` c'è già; si lavora su un progetto per volta.
