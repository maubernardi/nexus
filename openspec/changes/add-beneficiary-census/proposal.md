## Why

La presa in carico è diventata il punto da cui partono il diario e le segnalazioni (US-1413, US-1414), ma un
beneficiario si registra ancora da solo, e la presa in carico va avviata dopo dalla scheda. Il PO vuole che il
beneficiario nasca già in carico a chi lo inserisce, con tutti i dati della persona in un posto solo (US-208, PO 09/12:
«deve avere priorità su tutto»).

## What Changes

- **L'inserimento del beneficiario diventa «censimento»**: «Censisci un beneficiario», «Censimento del beneficiario»,
  «Beneficiario censito». «Inserisci» resta il verbo della segnalazione (A60).
- **Si comincia dal codice fiscale** (PO, 11/12):
  - se è già censito, NEXUS mostra la persona con «Apri la scheda» (se la si vede) o «Prendi in carico»;
  - altrimenti apre il modulo, con il codice già scritto.
- **La presa in carico è obbligatoria al censimento**: il progetto si sceglie tra i progetti attivi del Tutor, e la data
  di avvio la sceglie chi censisce (A59). L'ente che lo ha in carico è obbligatorio. Il beneficiario nasce in carico a
  chi lo censisce, con le stesse regole di «Prendi in carico».
- **Obbligatori al censimento**: nome, cognome, codice fiscale, sesso e anno di nascita. Tutti gli altri dati si possono
  inserire subito e sono facoltativi, anche zona di residenza, patente, mezzo proprio e L. 68/99 (PO, 11/12: già con
  questa storia). Diventano obbligatori solo quando servono, con US-209. Un dato non indicato si vede «Non indicato».
- **Tutti i dati della persona nella scheda del beneficiario**: data e luogo di nascita e residenza (comune, via, numero
  civico) passano dalla scheda del tirocinio a quella del beneficiario. Anche il codice fiscale sta solo lì. Con la data
  di nascita, l'anno viene da quella, e il codice fiscale deve corrispondere alla data di nascita.
- **La scheda del tirocinio e i documenti** leggono questi dati dalla scheda del beneficiario. La scheda li mostra in
  sola lettura e, se mancano, li elenca tra i dati per l'avvio con il collegamento alla scheda del beneficiario.
- **Migrazione dei dati già scritti**: dalla scheda del tirocinio più recente di ogni beneficiario si copiano nella sua
  scheda i dati che mancano. Il codice fiscale si copia solo se nessun altro beneficiario ce l'ha. Poi i dati si
  cancellano dalle schede dei tirocini. Le colonne restano vuote per la release precedente (A16) e si tolgono dopo il
  passaggio in produzione.
- **«Prendi in carico» chiede il codice fiscale se manca** (PO, 10/12), come già chiede l'ente: è il caso dei
  beneficiari registrati prima di US-207. Il codice entra nella scheda.
- L'anonimizzazione cancella anche data e luogo di nascita e residenza dalla scheda del beneficiario. L'anno di nascita
  resta per le statistiche.

## Capabilities

### New Capabilities

Nessuna.

### Modified Capabilities

- `beneficiary-registry`:
  - la registrazione diventa censimento con la presa in carico e parte dal codice fiscale;
  - obbligatori solo nome, cognome, codice fiscale, sesso e anno di nascita;
  - nella scheda anche data e luogo di nascita e residenza;
  - controlli su data di nascita, anno e codice fiscale;
  - l'anonimizzazione cancella i nuovi dati;
  - «Non indicato» per i dati facoltativi.
- `tutoring`: la presa in carico di un beneficiario senza codice fiscale chiede il codice nella finestra e lo mette
  nella scheda; il censimento apre la presa in carico con le stesse regole.
- `internship-record`: codice fiscale, nascita e residenza escono dalla scheda del tirocinio; la scheda li mostra dalla
  scheda del beneficiario e, se mancano, li elenca per l'avvio con il collegamento alla scheda del beneficiario.
- `internship-documents`: i documenti prendono i dati del tirocinante dalla scheda del beneficiario.
- `domain-model`: nuovi dati del beneficiario e loro vincoli; zona, patente, mezzo proprio e L. 68/99 possono mancare.
- `home-shortcuts`: «Nuovo beneficiario» diventa «Censisci un beneficiario».

## Non-goals

- Chiedere zona, patente, mezzo proprio e L. 68/99 per inserire la segnalazione, e l'elenco dei dati mancanti per la
  segnalazione e per la scheda del tirocinio: sono US-209. Fino ad allora una segnalazione può partire senza quei dati
  (decisione del PO, 11/12).
- Spostare la presa in carico da un Tutor a un altro (US-1409).
- Il codice fiscale provvisorio di 11 cifre: resta escluso, come in US-207.
- Togliere le colonne svuotate della scheda del tirocinio: dopo il passaggio in produzione (A16).
- Censire beneficiari dal Call Center o dall'ADMIN: il censimento resta del Tutor.

## Impact

- **Database**:
  - una migrazione (prevista **V71**) aggiunge alla scheda del beneficiario data e luogo di nascita, comune, via e
    numero civico della residenza, con i loro vincoli;
  - rende facoltativi zona, patente, mezzo proprio e L. 68/99;
  - copia i dati dalle schede dei tirocini e li cancella da lì.
- **Backend**:
  - `Beneficiary`, `BeneficiaryFormDTO` e `BeneficiaryDTO`;
  - `BeneficiaryServiceImpl`: il censimento con la presa in carico;
  - `TutoringServiceImpl`: avvio condiviso e codice fiscale nella finestra;
  - `Internship`, `InternshipFormDTO` e `InternshipServiceImpl`: dati letti dal beneficiario;
  - `DocumentValues` e `DocumentCatalogServiceImpl`;
  - anonimizzazione;
  - query con la zona facoltativa.
- **API**:
  - `POST /beneficiaries` riceve anche progetto e data di avvio;
  - `POST /tutorings` accetta il beneficiario indicato con il suo id;
  - la scheda del tirocinio non riceve più i dati della persona;
  - nei JSON i dati non indicati sono assenti.
- **Frontend**:
  - pagina «Censimento del beneficiario» (prima il codice fiscale, poi il modulo con la presa in carico);
  - `BeneficiaryForm` con nascita e residenza e i dati facoltativi;
  - scheda del beneficiario con «Non indicato»;
  - finestra «Prendi in carico» con il codice fiscale;
  - `InternshipForm` con i dati in sola lettura;
  - testi in `it.ts`.
- **Accessibilità (WCAG 2.2 AA)**:
  - il passaggio dal codice fiscale al modulo sposta il focus sul titolo del modulo e annuncia l'esito della ricerca;
  - i nuovi campi hanno etichette visibili ed errori collegati;
  - test `expectNoAxeViolations` per la pagina e per la finestra.
- **PWA**: nessun impatto; le API restano fuori dalla cache.
- **Audit**: censimento con `CREATE` e `TUTORING_STARTED`; il codice fiscale scritto in «Prendi in carico» compare solo
  come cambiato, come l'ente.
