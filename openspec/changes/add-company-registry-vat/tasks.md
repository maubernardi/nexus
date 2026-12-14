## 1. Database

- [x] 1.1 V72: `registry_vat_code`, `registry_name`, `registry_town`, `registry_cancelled`, `registry_outcome` in
      `company` con
      `ck_company_registry_complete`, `ck_company_registry_vat_code`, `ck_company_registry_outcome` (verifica:
      `DomainConstraintsIT` per nome, e due aziende con la stessa proposta accettate)
- [x] 1.2 Release precedente sullo schema nuovo: colonne nuove facoltative (verifica: `FlywayRollbackIT` verde)

## 2. Backend: importazione

- [x] 2.1 `RegistryCsvReader`: riga letta dal codice fiscale seguito dallo stato, virgole non quotate nel nome e
      nell'indirizzo, comune dall'indirizzo, righe illeggibili contate (verifica: `RegistryCsvReaderTest` con righe
      inventate)
- [x] 2.2 `RegistryNames`: nome normalizzato senza accenti, punteggiatura e forma giuridica, per esteso e abbreviata
      (verifica: `RegistryNamesTest`)
- [x] 2.3 `RegistryMatcher`: abbinamento esatto (stesso nome e comune, una sola società, partita IVA libera anche
      nell'importazione), proposta con Dice ≥ 0,8 nello stesso comune, pari merito risolto dall'unica «Registrata»,
      poi l'unica società con lo stesso nome in un altro comune o per l'azienda senza comune (verifica:
      `RegistryMatcherTest` sugli scenari della spec)
- [x] 2.4 `RegistryImportService`: aziende con il segnaposto e il nome, scrittura nell'entità con la versione, audit
      `REGISTRY_APPLY`/`REGISTRY_PROPOSE`/`REGISTRY_CLEAR`, una transazione, nessuna scrittura se il risultato non
      cambia, resoconto con soli conteggi (verifica: `RegistryImportIT` con Testcontainers: trascrizione, cancellata,
      proposta, due aziende per una società, seconda esecuzione senza eventi nuovi, partita IVA a mano intatta)
- [x] 2.5 `RegistryImportRunner`, `RegistryImportProperties`, `application-registry-import.yml`: autore tecnico
      `registro-imprese`, cartella mancante o vuota fermata senza scrivere, log senza nomi, uscita 0/1 (verifica:
      `RegistryImportIT` sul runner e sul messaggio della cartella vuota)
- [x] 2.6 `UserDisplayNameServiceImpl`: `registro-imprese` diventa «Registro Imprese» (verifica:
      `UserDisplayNameServiceTest` o l'IT esistente)

## 3. Backend: scheda ed elenco

- [x] 3.1 `Company` con i dati del Registro, `CompanyRegistryDTO` in `CompanyDTO` (assente se non c'è), mapper
      (verifica: `CompanyResourceIT`, JSON senza `registry` per un'azienda senza dati)
- [x] 3.2 Filtro `toEvaluate` in `CompanySearch`, `CompanyRepository.search` e `GET /companies` (verifica:
      `CompanyResourceIT`: solo le aziende `PROPOSED` con il segnaposto)
- [x] 3.3 `POST /companies/{id}/registry/accept` e `/reject` con `VersionDTO`, `@PreAuthorize` del Call Center, `409`
      per versione, proposta non più da valutare e partita IVA di un'altra azienda, audit `REGISTRY_ACCEPT` e
      `REGISTRY_REJECT`, nome invariato (verifica: `CompanyRegistryIT`, `403` per il Tutor)

## 4. Frontend

- [x] 4.1 `companyApi`: tipo `CompanyRegistry` facoltativo in `Company`, parametro `toEvaluate`, `acceptRegistry` e
      `rejectRegistry`; hook delle due mutazioni che aggiornano scheda ed elenco (verifica: test degli hook o della
      pagina con le risposte finte)
- [x] 4.2 `CompanyRegistrySection`: titolo, nome e partita IVA, «Cancellata nel Registro Imprese», fonte, «Usa questa
      partita IVA» e «Non è lei»; esiti nel riquadro della scheda con il focus; `409` con il messaggio del server
      (verifica: `CompanyRegistrySection.test.tsx` con `expectNoAxeViolations`, `CompanyEditPage.test.tsx`)
- [x] 4.3 Riga della partita IVA nella scheda: «dal Registro Imprese» con il nome, «Cancellata nel Registro Imprese» e
      la fonte solo se la partita IVA è quella trascritta (verifica: `CompanyEditPage.test.tsx`, anche dopo un cambio a
      mano)
- [x] 4.4 Elenco: «Da valutare» nella colonna della partita IVA, casella «Solo le aziende da valutare» con
      `daValutare=1`, tolta da «Azzera i filtri» (verifica: `CompaniesPage.test.tsx` con axe)
- [x] 4.5 Testi in `it.ts` (verifica: `pnpm lint`, `pnpm test --run`, `pnpm build`)

## 5. Dati finti ed esercizio

- [x] 5.1 `R__seed_03`: proposte a «Demo Bar del Centro» e alla nuova «Demo Pizzeria da Gino», partita IVA trascritta
      da una società cancellata a «Demo Commercio al Dettaglio S.p.A.», con `WHERE registry_outcome IS NULL` (verifica:
      avvio del collaudo e filtro «Solo le aziende da valutare»)
- [x] 5.2 `infra/deploy/importa-registro-imprese.sh`: controlli, backup, `compose run` con la cartella in sola lettura
      e il profilo `keycloak,registry-import`, riepilogo; sezione nel README del deploy (verifica: `bash -n`;
      shellcheck non è installato in locale né nella CI)
- [x] 5.3 Prova in locale sui file veri: database con le aziende importate dal file Access, poi l'importazione dal
      Registro; solo conteggi; database e copie cancellati dopo (verifica: conteggi confrontati con la simulazione del
      14/12, 1.214 trascritte e 1.317 da valutare, con le differenze spiegate)

## 6. Verifica e consegna

- [x] 6.1 `./mvnw verify` e `pnpm lint && pnpm format:check && pnpm test --run && pnpm build` verdi
- [x] 6.2 Controllo in Chrome sul collaudo: proposta, le due scelte, filtro, «Cancellata nel Registro Imprese», tema
      scuro e axe (fatto in locale, con backend e seed su un database usa e getta: il collaudo del PC era della #290)
- [x] 6.3 Collaudo in `docs/test/collaudo.md` (§67), backlog e sprint aggiornati, PR con V72 nella descrizione (#291)
