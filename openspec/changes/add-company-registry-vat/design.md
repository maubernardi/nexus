## Context

Oggi:
- L'importazione dal database attuale (US-1309, pacchetto `it.nexus.legacy`) è un'istanza a parte con il profilo
  `legacy-import`. `LegacyImportRunner` legge il file, scrive il resoconto e chiude l'applicazione. Sul server la lancia
  `infra/deploy/passaggio-in-produzione.sh` con `compose run --rm --no-deps backend` e la cartella montata in `/import`.
- Le aziende senza partita IVA hanno `vat_code = '00000000000'` (`CompanyPlaceholders.VAT_CODE`). Il vincolo
  `uq_company_vat_code` è parziale e non conta il segnaposto.
- Il comune della sede legale dell'azienda è già abbinato all'elenco ISTAT (`legal_municipality_id`, US-1007).
- L'autore dell'audit viene da `AuditorAware`: l'utente autenticato, oppure `system`. `UserDisplayNameServiceImpl`
  mostra `database-attuale` come «Database attuale» e ogni altro autore senza utente come «Sistema».
- L'elenco delle aziende (`CompanyRepository.search`) ha i filtri come parametri della query JPQL. La scheda
  (`CompanyEditPage`) mostra gli esiti delle azioni in un riquadro che riceve il focus.
- I CSV del portale hanno le virgole non quotate nella ragione sociale e nell'indirizzo. La simulazione del 14/12 sui
  file veri (`match.py` e `sim.py`, solo conteggi) dà con le regole qui sotto 1.214 abbinamenti esatti (254 da società
  cancellate) e 1.317 proposte: 622 nello stesso comune, 695 con lo stesso nome in un altro comune o senza comune.

## Goals / Non-Goals

**Goals:**
- Un'importazione che si lancia come quella del database attuale, ripetibile e deterministica, in una sola
  transazione.
- La versione dell'azienda cambia a ogni trascrizione, così chi ha la scheda aperta riceve il `409`.
- Le stesse regole di abbinamento nella prova locale e in produzione: la prova è il codice vero sui file veri.

**Non-Goals:**
- Un abbinamento «fuzzy» sui caratteri (Levenshtein, trigrammi): bastano le parole, ed è più facile da spiegare.
- Tenere uno storico delle proposte: l'azienda ha l'ultima proposta, l'audit ha la storia.

## Decisions

### 1. I dati del Registro sono colonne di `company`
V72 aggiunge cinque colonne a `company`:
- `registry_vat_code varchar(11)`;
- `registry_name varchar(300)`;
- `registry_town varchar(100)`, il comune della sede come lo scrive il Registro («SESTO FIORENTINO»);
- `registry_cancelled boolean`;
- `registry_outcome varchar(10)`, con `PROPOSED`, `APPLIED` o `REJECTED`.

I vincoli con nome sono `ck_company_registry_complete` (tutte o nessuna), `ck_company_registry_vat_code`
(`^[0-9]{11}$`) e `ck_company_registry_outcome`. Nessun indice: 13.800 righe, e il filtro si aggiunge a una query che
ordina già per nome.

- **Perché:** il filtro «da valutare» è una condizione nella query dell'elenco che già c'è (`registry_outcome =
  'PROPOSED' and vat_code = segnaposto`). Le scelte fanno cambiare la versione dell'azienda senza un lock a parte.
- **Alternativa scartata:** una tabella `company_registry_match`. Servirebbe un join nell'elenco e un lock esplicito
  sull'azienda, per un dato che è uno solo per azienda.
- **`APPLIED` resta** anche quando la partita IVA cambia a mano. La scheda mostra «dal Registro Imprese» solo se
  `registry_vat_code = vat_code`, così non serve toccare i dati del Registro nella modifica dell'azienda.
- **La proposta conta solo** finché la partita IVA è il segnaposto. Se l'operatore inserisce a mano un'altra partita
  IVA, la proposta resta nel database ma non si vede più.

### 2. Pacchetto `it.nexus.registry`, come `it.nexus.legacy`
- `RegistryCsvReader`: legge una riga partendo dal codice fiscale. Prende la prima colonna di 11 cifre seguita da
  «Registrata» o «Cancellata». A sinistra ci sono forma giuridica e ragione sociale, a destra data di registrazione,
  indirizzo e le ultime tre colonne. Le colonne prima e dopo si ricompongono con la virgola.
- `RegistryNames`: normalizza i nomi.
  - Toglie accenti, maiuscole e punteggiatura, come `LegacyText.normalize`.
  - Toglie le forme giuridiche con un'espressione regolare, la stessa di `match.py`: per esteso, abbreviate, con
    «unico socio», «semplificata», «in liquidazione», «ONLUS»…
- `RegistryMatcher`: indicizza le società per nome normalizzato e per comune normalizzato. Per ogni azienda dà
  l'abbinamento esatto, la proposta (stesso comune o stesso nome altrove) o niente. È una funzione pura, con test
  unitari sui casi della spec.
- `RegistryImportService`: legge le aziende senza partita IVA, applica il matcher e scrive in una sola transazione.
  Restituisce il resoconto.
- `RegistryImportRunner` (`@Profile("registry-import")`) e `RegistryImportProperties`
  (`nexus.registry-import.dir`, `report`) sono come quelli dell'importazione dal database attuale.
- `application-registry-import.yml` ha `server.port: 0` e le attività pianificate spente, come
  `application-legacy-import.yml`.

### 3. La proposta: la più simile nello stesso comune, poi lo stesso nome altrove
Prima si cerca nello stesso comune con il coefficiente di Dice sulle parole: `2·|A∩B| / (|A|+|B|)` sugli insiemi delle
parole dei nomi normalizzati, senza la forma giuridica.
- 0,8 ammette una parola in più su un nome di due parole («BAR SPORT» e «BAR SPORT 2»), o una diversa su nomi di cinque.
- Con le soglie 0,5, 0,6 e 0,7 le proposte sarebbero 5.299, 2.592 e 907, con molti pari merito: più lavoro per il Call
  Center e più proposte sbagliate. Con 0,8 sono 610.
- A pari merito vince l'unica società «Registrata», altrimenti non c'è proposta. Così si risolvono 69 casi e ne restano
  senza proposta 92.
- Le società che hanno la partita IVA di un'altra azienda di NEXUS si tolgono prima di scegliere, anche per
  l'abbinamento esatto.

Se nello stesso comune non c'è una proposta, si propone l'unica società del Registro con lo stesso nome normalizzato,
qualunque sia il suo comune. Vale anche per le aziende senza comune (PO, 14/12).
- **Perché:** spesso in Access la «Sede Legale» è la sede operativa. Sono 695 aziende in più da valutare nella
  simulazione, 581 nella prova con l'importazione vera.
- Con due o più società con quel nome non c'è proposta: a differenza dello stesso comune, qui il pari merito non si
  risolve con lo stato, perché il comune non aiuta a scegliere.
- La sezione della scheda mostra il comune del Registro, così l'operatore lo confronta con quello dell'azienda.

### 4. Lo stesso comune si confronta per nome normalizzato
Il comune della società è testo nell'indirizzo («SESTO FIORENTINO»). L'azienda ha il comune ISTAT. Si confrontano i due
nomi normalizzati.
- **Alternativa scartata:** passare il testo del Registro da `MunicipalityMatcher`. Serve per i testi sporchi di
  Access, mentre quelli del Registro sono i nomi ufficiali.
- Con un nome uguale in due province (raro in Toscana) il confronto potrebbe sbagliare comune. I file però sono di
  Firenze e Prato, e la partita IVA trascritta finisce comunque nell'audit.

### 5. Autore `registro-imprese` con un utente tecnico per la durata dell'importazione
Il runner mette nel `SecurityContext` un'autenticazione tecnica con lo username `registro-imprese` e nessun ruolo.
- Così `AuditorAware` scrive quell'autore in `updated_by` dell'azienda e nell'`audit_event`, e le scritture passano
  dall'entità JPA: la versione cambia e il vincolo di unicità vale.
- `RegistryIds.AUTHOR = "registro-imprese"`. `UserDisplayNameServiceImpl` lo mostra come «Registro Imprese».
- **Alternativa scartata:** JDBC con l'autore esplicito, come `LegacyImportService`. Lì servivano gli id fissi e
  l'`ON CONFLICT`, qui si aggiornano righe che esistono già, e la versione andrebbe gestita a mano.

Azioni dell'audit:
- `REGISTRY_APPLY`: trascrizione automatica, con `vatCode` prima e dopo, `registryName` e `registryCancelled`;
- `REGISTRY_PROPOSE`: proposta nuova o cambiata, con `registryVatCode`, `registryTown` e `registryCancelled`;
- `REGISTRY_ACCEPT`: «Usa questa partita IVA», con `vatCode` prima e dopo;
- `REGISTRY_REJECT`: «Non è lei», con `registryVatCode`;
- `REGISTRY_CLEAR`: proposta tolta da un'importazione con i file nuovi.

Il nome della società nell'audit non è un dato personale da nascondere: è pubblico nel Registro e non va nei log.

### 6. Ripetibilità: la cartella intera è la verità
Ogni importazione legge tutti i file della cartella e rifà il calcolo per le aziende con la partita IVA segnaposto.
- `PROPOSED`, o nessun dato: il risultato nuovo sostituisce il vecchio. Una proposta uguale non scrive nulla, né dati né
  audit.
- `REJECTED`: se il risultato è la stessa società resta scartata, se è un'altra diventa la proposta nuova o la
  trascrizione.
- Le aziende con una partita IVA vera non si guardano.

Per questo il documento del deploy dice di mettere nella cartella tutti i file scaricati, non solo i nuovi.
- **Alternativa scartata:** un'importazione «solo aggiunte» con i file nuovi. Servirebbe salvare la somiglianza per
  confrontare le proposte di due esecuzioni diverse.

### 7. Due endpoint per le scelte, con la versione
- `POST /api/v1/companies/{id}/registry/accept` e `/registry/reject`, con il body `VersionDTO`. Rispondono con il
  `CompanyDTO` aggiornato.
- Hanno `@PreAuthorize("hasRole(@requestsAuthorizer.CALL_CENTER)")`, come la modifica dell'azienda.
- `409` (`ConflictException`) per versione superata, proposta non più da valutare o partita IVA già presente.
- Il controllo della partita IVA di un'altra azienda va prima del salvataggio. Il vincolo `uq_company_vat_code` resta la
  rete di sicurezza.
- `CompanyDTO` ha `registry: CompanyRegistryDTO(vatCode, name, town, cancelled, outcome)`, che manca quando non c'è.
- `CompanySearch` ha `toEvaluate`; l'API ha `toEvaluate=true`, l'indirizzo della pagina `daValutare=1`.

### 8. Frontend
- **`CompanyRegistrySection`** (organism) nella scheda, sopra i dati dell'azienda, quando `registry.outcome ===
  'PROPOSED'` e la partita IVA manca.
  - `h2` «Partita IVA dal Registro Imprese», un `dl` con nome, partita IVA e comune della sede, «Cancellata nel
    Registro Imprese» e la fonte;
  - i pulsanti «Usa questa partita IVA» e «Non è lei»;
  - l'esito va nel riquadro della pagina che riceve il focus («Partita IVA dal Registro Imprese inserita.», «Proposta
    tolta: l'azienda resta da completare.»).
- **La riga della partita IVA** sotto il titolo aggiunge «dal Registro Imprese («NOME»)», poi «Cancellata nel Registro
  Imprese» e la fonte, quando `registry.outcome === 'APPLIED'` e `registry.vatCode === vatCode`.
- **Nell'elenco** la colonna della partita IVA mostra «Da valutare» al posto di «Da completare». C'è la casella «Solo le
  aziende da valutare» accanto a «Solo le aziende da completare», azzerata da «Azzera i filtri».
- L'API omette i campi vuoti: i controlli usano `registry?.outcome`, mai `=== null`.

### 9. Dati finti del collaudo
`R__seed_03` aggiorna tre aziende dimostrative con `UPDATE … WHERE registry_outcome IS NULL`, così una valutazione a
mano non torna indietro al riavvio:
- «Demo Bar del Centro» ha la proposta di una società registrata con la sede in un altro comune (P.IVA fittizia
  `99000000095`);
- «Demo Pizzeria da Gino», un'azienda nuova senza partita IVA, ha la proposta di una società cancellata (`99000000097`):
  così nel collaudo si provano sia «Usa questa partita IVA» sia «Non è lei»;
- «Demo Commercio al Dettaglio S.p.A.» ha `APPLIED` con la sua partita IVA `99000000004` e `registry_cancelled = true`.

## Risks / Trade-offs

- **[Rischio] Un abbinamento esatto sbagliato**: due società con lo stesso nome nello stesso comune, di cui una sola nei
  file scaricati.
  - Mitigazione: i file coprono tutte le forme giuridiche delle due province. La trascrizione è nell'audit con l'autore
    `registro-imprese` e si corregge a mano dalla scheda.
- **[Rischio] Il codice fiscale non è la partita IVA** (società che ha cambiato provincia del domicilio fiscale).
  - Mitigazione: caso raro. La partita IVA si corregge dalla scheda. Il resoconto non può riconoscerlo.
- **[Rischio] Un collega salva la scheda durante l'importazione**: la transazione dell'importazione o il salvataggio
  ricevono un conflitto di versione.
  - Mitigazione: l'importazione si ferma senza scrivere nulla e si rilancia. Il PO la lancia in un momento tranquillo.
- **[Rischio] Lo stesso nome in un altro comune può essere un'altra società** (omonimia).
  - Mitigazione: è una proposta, non una trascrizione. La sezione mostra il comune del Registro, e «Non è lei» la toglie
    per sempre.
- **[Trade-off] Le forme giuridiche sono un elenco fisso**: una forma rara rimane nel nome e abbassa la somiglianza. Si
  aggiunge all'espressione regolare quando il resoconto lo fa notare.

## Migration Plan

1. **Merge con V72**, colonne vuote: la release precedente ignora le colonne nuove e riparte (A16).
2. **Prima del merge**, la prova in locale con il codice vero sui file veri, su una copia del database con le aziende
   importate dal file Access, solo conteggi nel resoconto: trascritte, cancellate, da valutare, senza proposta. I
   conteggi si confrontano con la simulazione del 14/12.
   - **Fatta il 14/12** sulle 13.799 aziende del file Access (16 file, 127.455 righe, 1 non letta): 1.338 trascritte
     (270 cancellate), 1.235 da valutare (581 in un altro comune o senza comune), 9.639 senza proposta, 1.587 senza
     nome. Nel database c'erano anche le due aziende del seed senza partita IVA, contate a parte. La seconda
     esecuzione non cambia nessuna azienda.
   - Rispetto alla simulazione ci sono più trascritte e meno proposte. La simulazione usava il comune scritto nel file
     Access; l'importazione usa il comune dell'elenco ISTAT, abbinato dall'importazione del database attuale.
3. **Dopo il deploy** il PO lancia `infra/deploy/importa-registro-imprese.sh` sul server, con sudo.
   - Lo script fa prima il backup, poi l'importazione con la cartella `/opt/nexus/import/registro-imprese` montata in
     sola lettura.
   - Stampa il riepilogo; il resoconto resta accanto alla cartella.
4. **Ritorno indietro**: il backup fatto dallo script, oppure le righe dell'audit con l'autore `registro-imprese`, che
   dicono quali aziende sono cambiate.
5. **L'azzeramento dei dati di prova** (US-1313) tiene le partite IVA trascritte dal Registro. Le valutazioni a mano si
   fanno dopo.
