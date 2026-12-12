## 1. Database

- [x] 1.1 V71: nascita e residenza nella scheda del beneficiario con i vincoli con nome; zona, patente, mezzo proprio
      e L. 68/99 facoltativi; `ck_beneficiary_driving_license` con la patente non indicata (verifica:
      `DomainConstraintsIT` per nome)
- [x] 1.2 V71: copia dalle schede dei tirocini (il dato più recente, la residenza intera, il codice fiscale solo se
      libero e di un solo beneficiario), anno allineato alla data, colonne del tirocinio svuotate (verifica:
      `BeneficiaryPersonDataMigrationIT`, applicando V70 con i dati e poi V71)
- [x] 1.3 Release precedente sullo schema nuovo: le colonne di `internship` restano (verifica: `FlywayRollbackIT`
      verde)

## 2. Backend

- [x] 2.1 `Beneficiary`: data e luogo di nascita, residenza, booleani facoltativi; anonimizzazione
      dei dati nuovi; `clearDrivingLicense` per la patente non indicata (verifica: `BeneficiaryRetentionIT`)
- [x] 2.2 `BeneficiaryFormDTO` e `BeneficiaryDTO`: campi nuovi, zona e booleani facoltativi, `projectId` e `startDate`
      per il censimento; anno dalla data, codice fiscale coerente con la data, comune con `forAddress` (verifica:
      `BeneficiaryResourceIT`)
- [x] 2.3 Censimento: beneficiario e presa in carico nella stessa transazione, ente obbligatorio, errori sui campi
      senza scrivere nulla, audit `CREATE` e `TUTORING_STARTED` (verifica: `BeneficiaryResourceIT`,
      `BeneficiaryServiceTest`)
- [x] 2.4 `POST /tutorings` con `beneficiaryId`: codice fiscale chiesto se manca, unico, audit redatto; codice diverso
      da quello della scheda rifiutato (verifica: `TutoringIT`)
- [x] 2.5 Scheda del tirocinio senza i dati della persona: `Internship` e `InternshipFormDTO` senza i sei campi,
      `InternshipDTO` dalla scheda del beneficiario, dati mancanti per l'avvio segnati «del beneficiario»,
      `clearCompanyData` e `Internship.anonymize` senza i dati della persona (verifica: `InternshipIT`,
      `InternshipStartIT`, `InternshipDocumentIT`)
- [x] 2.6 Zona facoltativa nelle letture: `TicketSpecifications` in `LEFT` join, elenco dell'ADMIN, dettaglio della
      segnalazione (verifica: `TicketResourceIT` con un beneficiario senza zona)
- [x] 2.7 Test esistenti adattati: registrazione con presa in carico, scheda del tirocinio senza i dati della persona

## 3. Frontend

- [x] 3.1 `beneficiaryApi`: tipi con i campi nuovi e facoltativi, censimento con progetto e data, avvio con
      `beneficiaryId` (verifica: `pnpm build`)
- [x] 3.2 «Censimento del beneficiario»: prima il codice fiscale (`FiscalCodeLookup` con `onNotFound`), poi il modulo
      con il codice in sola lettura e «Cambia il codice fiscale»; focus sul titolo; senza progetti attivi il messaggio
      (verifica: `BeneficiaryNewPage.test.tsx` con axe)
- [x] 3.3 `BeneficiaryForm`: nascita e residenza con il comune, anno dalla data, zona, patente, mezzo proprio e L. 68/99
      facoltativi a scelta; nel censimento la sezione «Presa in carico» con progetto, data ed ente (verifica:
      `BeneficiaryForm.test.tsx` con axe)
- [x] 3.4 Scheda del beneficiario, elenchi e dettaglio della segnalazione: nascita e residenza, «Non indicato» per i
      dati mancanti, «Nessuna» per la patente (verifica: `BeneficiaryPage.test.tsx`)
- [x] 3.5 Finestra «Prendi in carico» con il codice fiscale quando manca (verifica:
      `BeneficiaryTutoringSection.test.tsx` con axe)
- [x] 3.6 Scheda del tirocinio: dati della persona in sola lettura con il collegamento alla scheda del beneficiario,
      dati mancanti collegati alla scheda (verifica: `InternshipForm.test.tsx`, `InternshipPage.test.tsx`)
- [x] 3.7 Testi «Censisci un beneficiario», «Censimento del beneficiario», «Beneficiario censito»; Home e «I miei
      beneficiari» con «Censisci un beneficiario» solo a chi ha un progetto attivo (verifica: `HomeShortcuts.test.tsx`)

## 4. Prove e verifiche

- [x] 4.1 Prova in Chrome in locale (A26): tastiera, axe, tema scuro, 390 px
- [x] 4.2 Collaudo T-63 in `docs/test/collaudo.md`, con i nomi dello schermo (A57)
- [x] 4.3 Backlog (decisioni del PO dell'11/12) e `sprint-24.md` (US-208 in corso)
- [x] 4.4 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
- [ ] 4.5 All'archiviazione: aggiornare il Purpose di `beneficiary-registry` (censimento con la presa in carico)
