## Why

Con US-208 il censimento chiede solo nome, cognome, codice fiscale, sesso e anno di nascita: la zona di residenza può
restare «Non indicata» e il mezzo di trasporto abituale era già facoltativo. Il Call Center però usa la zona per
cercare la mansione e deve sapere come si muove il beneficiario, e oggi una segnalazione può partire senza. Il PO
vuole che NEXUS chieda i dati solo quando servono e dica quali mancano (US-209, PO 09/12 e 13/12).

## What Changes

- **Per inserire la segnalazione servono la zona di residenza e il mezzo di trasporto abituale** (PO, 13/12: «non è
  obbligatoria la patente, ma come si muove»), sia la segnalazione normale sia la candidatura dalla bacheca.
  Patente, veicolo proprio e L. 68/99 restano facoltativi: nel criterio del 09/12 erano tra i dati richiesti, ma
  NEXUS non li usa per l'abbinamento.
- **Se mancano, NEXUS li elenca e porta alla scheda**: scegliendo il beneficiario nel modulo della segnalazione (o della
  candidatura) compare l'elenco dei dati mancanti con il collegamento «Completa i dati nella scheda del beneficiario»
  alla modifica della scheda; la segnalazione non si inserisce finché mancano. Il server rifiuta comunque la richiesta,
  con l'errore sul campo del beneficiario e l'elenco dei dati.
- **Nell'elenco dei beneficiari del modulo** chi ha dati mancanti resta sceglibile, così si vede l'elenco; l'opzione
  dice «dati da completare».
- **L'elenco dice solo i fatti** (PO, 02/12): «Mancano: zona di residenza, mezzo di trasporto abituale».
- **Tirocinio di inclusione: l'ente non si chiede più** (criterio 3). L'ente c'è dalla presa in carico (US-1413,
  obbligatorio anche nella modifica della scheda dalla #282): per scegliere «Di inclusione» servono solo nome, mail e
  telefono del case manager.
- **Scheda del tirocinio e documenti** (criterio 2): già fatto con US-208. La scheda legge codice fiscale, data e luogo
  di nascita e residenza dalla scheda del beneficiario e, se mancano, li elenca tra i dati per l'avvio con il
  collegamento alla scheda. Nessun cambiamento.

## Capabilities

### New Capabilities

Nessuna.

### Modified Capabilities

- `ticket-submission`:
  - nuovo requisito: per inserire la segnalazione, normale o dalla bacheca, servono la zona di residenza e il
    mezzo di trasporto abituale, con l'elenco di quelli che mancano e il collegamento alla scheda;
  - «Di inclusione» chiede solo il case manager, non più l'ente.
- `internship-record`: nella scheda del tirocinio «Di inclusione» non chiede più l'ente.

## Non-goals

- Bloccare i documenti del tirocinio quando mancano dati: restano scaricabili, con i dati mancanti da completare a mano
  (decisione già presa per i documenti).
- Chiedere i dati alle segnalazioni già aperte: valgono per le nuove.
- Rendere obbligatori patente, veicolo proprio e L. 68/99 (PO, 13/12).
- Riportare automaticamente il Tutor al modulo della segnalazione dopo aver completato la scheda: dalla scheda si torna
  con «Inserisci una segnalazione», come oggi.
- Togliere l'ente dai dati del case manager nella scheda del beneficiario: resta dov'è.

## Impact

- **Backend**: un elenco dei dati mancanti per la segnalazione, calcolato in un posto solo e usato da
  `TicketServiceImpl.submit` e `submitSpecial` (errore `400` sul campo `beneficiaryId`) e dall'elenco dei beneficiari
  del Tutor (campo nuovo, solo lì). `InternshipTypeRules.inclusionMissing` senza l'ente. Nessuna migrazione.
- **Frontend**: `BeneficiarySummary` con i dati mancanti; `TicketForm` e `CandidaturePage` mostrano l'elenco e il
  collegamento e non inviano finché mancano; l'opzione del beneficiario dice «dati da completare»; l'elenco per
  l'inclusione nella scheda del tirocinio senza l'ente. Testi in `it.ts`.
- **Accessibilità (WCAG 2.2 AA)**: l'elenco dei dati mancanti è collegato al campo del beneficiario
  (`aria-describedby`) e annunciato quando cambia la scelta; il collegamento ha come nome il testo visibile (2.5.3);
  test `expectNoAxeViolations`.
- **PWA**: nessun impatto (nessuna API in cache).
- **Collaudo**: nuova sezione in `docs/test/collaudo.md` (beneficiario censito senza i dati del Call Center).
