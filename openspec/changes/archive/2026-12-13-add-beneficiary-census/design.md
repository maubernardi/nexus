## Context

Oggi:
- `POST /beneficiaries` registra il beneficiario da solo: zona, patente, mezzo proprio e L. 68/99 sono obbligatori, e
  nel database `residence_zone_id`, `has_driving_license`, `has_vehicle` e `has_law68` sono `NOT NULL`.
- La presa in carico si avvia dopo, con `POST /tutorings`. Il beneficiario si indica con il codice fiscale, quindi un
  beneficiario senza codice fiscale non si prende in carico, e dopo US-1414 nessuno ne modifica la scheda: è bloccato.
- Codice fiscale, data e luogo di nascita e residenza (comune con la sua versione, via in `internship.residence`, numero
  civico) stanno nella scheda del tirocinio (`internship`, US-1007). Li leggono:
  - l'elenco dei dati mancanti per l'avvio (`InternshipServiceImpl`);
  - i documenti, tramite l'`InternshipDTO` e `DocumentValues`;
  - l'anonimizzazione (`Internship.anonymize()`).
- Il codice fiscale c'è due volte: nella scheda del beneficiario (US-207) e in quella del tirocinio, che propone il
  primo.
- La finestra «Prendi in carico» (`BeneficiaryTutoringSection`) chiede già l'ente quando manca (US-1413); la ricerca per
  codice fiscale (`FiscalCodeLookup`, `POST /beneficiaries/lookup`) mostra la persona e la sezione «Presa in carico».

## Goals / Non-Goals

**Goals:**
- Censimento e presa in carico in una sola transazione, con le stesse regole e lo stesso audit di «Prendi in carico».
- Un solo posto per i dati della persona, la scheda del beneficiario, con i dati già scritti spostati lì.
- Dati del Call Center facoltativi già ora (PO, 11/12), senza errori dove si leggono.
- La release precedente riparte sullo schema nuovo (A16).

**Non-Goals:**
- I controlli «servono per la segnalazione» e l'elenco dei dati mancanti per la segnalazione (US-209).
- Togliere le colonne svuotate di `internship` (dopo il passaggio in produzione).

## Decisions

### D1. Censimento: `POST /beneficiaries` con progetto e data di avvio

`BeneficiaryFormDTO` riceve due campi in più, `projectId` e `startDate`: servono solo al censimento, e la modifica
(`PUT`) li ignora, come `TutoringStartDTO.careAgencyId` quando la scheda ha già l'ente. Così gli errori arrivano sui
campi con gli stessi nomi del modulo, senza prefissi.

Alternativa scartata: un DTO a parte che contiene il modulo. Gli errori arriverebbero come `beneficiary.firstName`, e
il frontend dovrebbe tradurre i nomi dei campi.

`BeneficiaryServiceImpl.register` fa tutto in una transazione:
1. i controlli della scheda, come oggi;
2. l'ente obbligatorio («Scegli l'ente che lo ha in carico»);
3. il salvataggio del beneficiario e l'audit `CREATE`;
4. l'apertura della presa in carico con `TutoringService.startAtCensus(beneficiary, projectId, startDate)`.

Un errore della presa in carico (progetto non del Tutor, data futura) annulla anche il beneficiario. Il progetto e la
data si controllano prima di salvare, per dare l'errore sul campo senza scrivere nulla.

`TutoringServiceImpl` raccoglie in un metodo privato l'apertura comune a `start` e `startAtCensus`: controllo di
progetto e data, `Tutoring` nuovo, collegamento della segnalazione aperta, `clearAnonymizationDue`, audit
`TUTORING_STARTED`.

### D2. «Prendi in carico» con l'id del beneficiario

`TutoringStartDTO` riceve un `beneficiaryId` facoltativo, che la scheda manda sempre:
- **Con l'id**:
  - il beneficiario deve essere visibile all'utente (stesse regole della scheda, altrimenti 404) e non anonimizzato;
  - se la scheda ha il codice fiscale, quello nel corpo deve coincidere, altrimenti errore sul campo;
  - se non ce l'ha, il codice nel corpo deve essere libero (stesso messaggio di US-207). Entra nella scheda con
    l'audit `fiscalCode` redatto dentro `TUTORING_STARTED`, come l'ente.
- **Senza l'id**: come oggi, il codice fiscale trova il beneficiario (ricerca per codice fiscale).

Il vincolo `uq_beneficiary_fiscal_code` copre due salvataggi insieme.

La finestra mostra il campo «Codice fiscale» quando la scheda non ce l'ha, con il controllo locale di struttura e
carattere di controllo (`isValidFiscalCode`), come l'ente.

### D3. Il censimento comincia dal codice fiscale

`BeneficiaryNewPage` ha due passi:
1. **Il codice fiscale.** Il passo riusa `FiscalCodeLookup`, che riceve titolo, testo e pulsante del censimento
   («Continua») e una callback `onNotFound(code)`. Se il codice è già censito, mostra come oggi la persona con «Apri la
   scheda» e la sezione «Presa in carico».
2. **Il modulo `BeneficiaryForm` in modalità `census`.** Il codice è in sola lettura, con «Cambia il codice fiscale» che
   torna al primo passo. In fondo c'è la sezione «Presa in carico»:
   - il progetto tra quelli per l'avvio (`tutoring.startProjects`, già usati dalla finestra), preselezionato se è uno
     solo;
   - la data di avvio, oggi per default;
   - l'ente, che nel censimento sta qui e non in «Ente e case manager».

Al passaggio al modulo il focus va sul titolo del modulo, e l'esito della ricerca è annunciato con `aria-live`, come
oggi.

Senza progetti attivi la pagina dice che per censire serve un progetto attivo, e la Home e «I miei beneficiari» non
mostrano «Censisci un beneficiario».

### D4. Schema: dati nuovi nella scheda e dati del Call Center facoltativi (migrazione V71)

**Colonne nuove in `beneficiary`**, con i nomi di `internship`:

| Colonna | Tipo | Vincolo |
|---|---|---|
| `birth_date` | `date` | — |
| `birth_place` | `varchar(200)` | `ck_beneficiary_birth_place`: non vuoto |
| `residence_municipality_id` | `bigint` | `fk_beneficiary_residence_municipality`, con l'indice |
| `residence_street` | `varchar(300)` | `ck_beneficiary_residence_street`: non vuoto |
| `residence_street_number` | `varchar(20)` | `ck_beneficiary_residence_street_number`: non vuoto |

L'indice del comune è `ix_beneficiary_residence_municipality`. Il vincolo `ck_beneficiary_birth_year_date`: `birth_date
IS NULL OR birth_year = extract(year FROM birth_date)`.

**Dati del Call Center facoltativi:**
- `residence_zone_id`, `has_driving_license`, `has_vehicle` e `has_law68` perdono `NOT NULL`, e i booleani perdono il
  default;
- `ck_beneficiary_driving_license` diventa: `(has_driving_license IS NULL AND cardinality(license_types) = 0) OR
  has_driving_license = (cardinality(license_types) > 0)`.

Nel codice:
- l'entità passa a `Boolean` per i tre booleani;
- `setLicenseTypes` diventa `setDrivingLicense(Boolean has, LicenseType... types)`;
- nel modulo la patente è una scelta a tre: «Non indicato», «Nessuna», «Sì», con i tipi;
- mezzo proprio e L. 68/99 sono «Sì», «No» o «Non indicato»;
- la zona ha l'opzione vuota «Non indicata».

**Anno di nascita.** Con la data, il servizio prende l'anno dalla data, e il modulo nasconde il campo dell'anno
mostrando quello della data. Senza data l'anno resta obbligatorio («Scrivi l'anno di nascita»).

**Codice fiscale e data di nascita.** Il controllo `FiscalCodes.matchesBirthDate` passa dalla scheda del tirocinio a
quella del beneficiario.

**Comune della residenza.** Si sceglie con `MunicipalityService.forAddress`, come nella scheda del tirocinio: la
versione già scelta resta valida anche se il comune cambia.

### D5. Migrazione dei dati già scritti

Per ogni beneficiario non anonimizzato, ogni dato si prende dalla scheda del tirocinio più recente che lo ha:
- l'ordine è per data della segnalazione, poi per id;
- la residenza si prende intera (comune, via e numero) dalla scheda più recente che ne ha almeno una parte;
- si scrive solo dove la scheda del beneficiario non ha già il dato.

L'anno di nascita si allinea alla data.

Il codice fiscale si copia solo se:
- il beneficiario non lo ha;
- nessun altro beneficiario lo ha;
- il codice dei suoi tirocini porta a un solo beneficiario.

Così `uq_beneficiary_fiscal_code` non fallisce. Gli altri restano «da completare».

Poi la migrazione svuota le sei colonne in `internship`, anche nei beneficiari anonimizzati, dove sono già vuote. Le
colonne restano, così la release precedente (A16) riparte e mostra la scheda del tirocinio senza quei dati; si tolgono
dopo il passaggio in produzione. È pre-produzione: queste righe non hanno audit, come V70.

`Internship` non mappa più le sei colonne, e `InternshipFormDTO` perde i sei campi.

`InternshipDTO` tiene i campi, presi dalla scheda del beneficiario: la scheda del tirocinio li mostra in sola lettura e
`DocumentValues` non cambia.

L'elenco dei dati mancanti per l'avvio resta lo stesso, con i dati del beneficiario segnati come «della scheda del
beneficiario». Il frontend li collega a `/beneficiari/{id}` invece che al campo.

### D6. Anonimizzazione

`Beneficiary.anonymize` cancella anche data e luogo di nascita e la residenza; l'anno resta.

`Internship.anonymize` cancella solo le note.

`clearCompanyData` (appuntamento fallito) non tocca più i dati della persona, che non sono nella scheda.

### D7. Zona facoltativa nelle letture

- `TicketSpecifications` fa il `fetch` della zona in `LEFT` join: con l'`INNER` di oggi una segnalazione di un
  beneficiario senza zona sparirebbe dagli elenchi.
- L'elenco dell'ADMIN e il dettaglio della segnalazione accettano la zona assente.
- Nei DTO i booleani diventano `Boolean`, e l'API omette i `null`.
- Nel frontend `residenceZone`, `hasDrivingLicense`, `hasVehicle` e `hasLaw68` diventano facoltativi. Si mostra
  «Non indicato» (o «Non indicata» per la zona) con `?? t(...)`, mai con `=== null`, perché l'API omette i null.

### D8. Testi

| Prima | Dopo |
|---|---|
| «Nuovo beneficiario» | «Censisci un beneficiario» |
| titolo «Nuovo beneficiario» | titolo «Censimento del beneficiario» |
| «Registra beneficiario» | «Censisci» |
| «Beneficiario registrato» | «Beneficiario censito» |
| «Registra un altro beneficiario» | «Censisci un altro beneficiario» |
| «registra prima il beneficiario» nelle segnalazioni | «censisci prima il beneficiario» |

Sono testi proposti, da vedere nel collaudo (A57). Il messaggio dopo il censimento non dice più di prendere in carico
il beneficiario, perché è già in carico.

## Risks / Trade-offs

- **Segnalazioni senza zona fino a US-209.** Il PO lo ha deciso l'11/12. Il Call Center vedrà «Non indicata» nel
  dettaglio e cercherà le aziende senza la zona di partenza. US-209 chiede i dati prima della segnalazione.
- **La release precedente e i booleani nulli.** Un beneficiario censito con la release nuova senza mezzo proprio o
  senza L. 68/99 non si carica con la release precedente, che usa `boolean`. Il ripristino riparte, ma quelle schede
  darebbero errore finché non si torna alla release nuova. È accettabile per un ripristino d'emergenza: tutti gli altri
  dati restano leggibili.
- **Dati diversi tra più tirocini.** Si prende il più recente; i dati diversi delle schede vecchie si perdono, come
  deciso con la storia («passano nella scheda del beneficiario, con quelli già scritti»).
- **Codice fiscale e data di nascita incoerenti dopo la migrazione.** La migrazione non controlla il carattere di
  controllo né la coerenza: alla prima modifica il Tutor li corregge.
- **Documenti dei tirocini passati.** Leggono i dati attuali della scheda del beneficiario, non quelli del tempo del
  tirocinio: è quanto chiede la storia.
