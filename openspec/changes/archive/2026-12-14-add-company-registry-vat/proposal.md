## Why

Le 13.799 aziende arrivate dal database attuale non hanno la partita IVA: hanno il segnaposto «00000000000» e sono
«Da completare» (US-508). Cercarle una per una non è possibile. Il Registro Imprese pubblica gratis ragione sociale,
codice fiscale e sede legale delle società: NEXUS può trascrivere le partite IVA sicure e proporre le altre (US-516, PO
11/12; [analisi, §6.1](../../../docs/analisi/database-attuale.md)).

## What Changes

- **Importazione dal Registro Imprese** con un profilo dedicato, lanciata dal PO sul server come quella del database
  attuale (US-1309):
  - legge i file CSV del portale dei dati ad elevato valore delle imprese (InfoCamere, CC BY 4.0) da una cartella fuori
    dal repository;
  - guarda solo le aziende ancora senza partita IVA; una partita IVA già inserita non si tocca;
  - si può ripetere con file nuovi;
  - alla fine scrive un resoconto con soli conteggi: trascritte, di cui cancellate nel Registro, da valutare, senza
    proposta. Il log non ha nomi.
- **Abbinamento esatto: la partita IVA si trascrive da sola.**
  - Esatto vuol dire stesso nome (a meno di maiuscole, accenti, punteggiatura e forma giuridica), stesso comune della
    sede legale, una sola società così nel Registro e una partita IVA che nessun'altra azienda di NEXUS ha già.
  - L'audit registra la trascrizione con l'autore «registro-imprese» (EN-2).
  - **Anche le società cancellate nel Registro** si trascrivono, e la scheda mostra «Cancellata nel Registro Imprese»
    (PO, 14/12).
- **Altrimenti una proposta, da valutare a mano**:
  - la società più simile dello stesso comune. «Più simile» vuol dire più parole del nome in comune: almeno l'80%, con
    una sola società in testa. A pari merito vince l'unica non cancellata, se c'è (proposta del team);
  - se nello stesso comune non c'è, l'unica società del Registro con lo stesso nome, anche in un altro comune o per
    un'azienda senza comune (PO, 14/12): spesso in Access la «Sede Legale» è la sede operativa.
  - Nella scheda dell'azienda la proposta mostra nome, partita IVA e comune della sede dal Registro e, se è il caso,
    «Cancellata nel Registro Imprese».
  - «Usa questa partita IVA» la trascrive. «Non è lei» toglie la proposta, e una nuova importazione non la ripropone.
  - Valuta il Call Center, come per la modifica dell'azienda: un ADMIN solo se ha anche quel ruolo (US-118). Ogni
    scelta va nell'audit.
- **Filtro «Solo le aziende da valutare»** nell'elenco delle aziende. Nella colonna della partita IVA «Da valutare»
  prende il posto di «Da completare».
- **Il nome dell'azienda in NEXUS non cambia**: quello del Registro serve solo per il confronto e si vede accanto alla
  partita IVA.
- **La fonte accanto ai dati del Registro**, come chiede la licenza: «Fonte: Registro Imprese, dati ad elevato valore
  (CC BY 4.0)».
- Nei dati finti del collaudo, un'azienda con la proposta da valutare e una con la partita IVA trascritta da una
  società cancellata.

## Capabilities

### New Capabilities

- `registry-import`: l'importazione dal Registro Imprese. Copre i file e il loro formato, le regole dell'abbinamento
  esatto e della proposta, la ripetibilità, l'audit, il resoconto e i log senza dati.

### Modified Capabilities

- `company-registry`:
  - nella scheda la proposta del Registro con «Usa questa partita IVA» e «Non è lei»;
  - la partita IVA trascritta dal Registro, con il nome nel Registro, lo stato «Cancellata» e la fonte;
  - nell'elenco il filtro e la colonna «Da valutare».
- `domain-model`: i dati del Registro nell'azienda (partita IVA, nome e comune dal Registro, società cancellata, esito)
  con i loro vincoli nel database.
- `dev-seed-data`: le due aziende con i dati del Registro per il collaudo.

## Non-goals

- **Cambiare il nome dell'azienda** con quello del Registro, o importare dal Registro indirizzo, forma giuridica o
  codice ATECO.
- **Le ditte individuali**: il portale ha solo le società, e chi non è nel Registro resta «Da completare».
- **Scaricare i file dal portale in automatico**: il portale ha un CAPTCHA, i file li scarica il PO.
- **Rifare le valutazioni** dopo l'azzeramento dei dati di prova (US-1313): l'azzeramento tiene le partite IVA del
  Registro, e le valutazioni a mano si fanno dopo.
- **Un elenco di tutte le proposte** in una pagina a parte: si lavora dall'elenco delle aziende con il filtro.

## Impact

- **Database**: migrazione V72 con le colonne del Registro nella tabella `company` e i loro vincoli `CHECK` con nome.
- **Backend**:
  - nuovo pacchetto `it.nexus.registry` (lettura dei CSV, abbinamento, servizio, runner, resoconto) con il profilo
    `registry-import`;
  - in `Company`, `CompanyDTO`, `CompanySearch` e `CompanyRepository` i dati e il filtro del Registro;
  - due endpoint nuovi, `POST /api/v1/companies/{id}/registry/accept` e `/registry/reject`, con
    `hasRole(@requestsAuthorizer.CALL_CENTER)` e la versione per i conflitti;
  - il nome «Registro Imprese» per l'autore `registro-imprese`.
- **Frontend**:
  - nella scheda dell'azienda la sezione della proposta e la riga della partita IVA trascritta;
  - nell'elenco il filtro e la colonna «Da valutare»;
  - i testi in `it.ts`.
- **Accessibilità (WCAG 2.2 AA)**: la sezione nuova ha un titolo `h2`, i pulsanti hanno testi propri e l'esito è
  annunciato portandovi il focus, come gli altri esiti della scheda. «Cancellata nel Registro Imprese» è scritto e non
  affidato al solo colore. Test `expectNoAxeViolations` per i componenti nuovi.
- **PWA**: nessun impatto. Le API nuove non vanno nella cache del service worker, come tutte.
- **Esercizio**: una sezione nella documentazione del deploy su come lanciare l'importazione sul server. In produzione
  si lancia appena la PR è unita. Prima la prova in locale sui file veri, con soli conteggi. La simulazione del 14/12
  dà 1.214 trascritte (254 cancellate) e 1.317 da valutare: 622 nello stesso comune, 695 in un altro comune o senza
  comune. La prova in locale con l'importazione vera dà 1.338 trascritte (270 cancellate) e 1.235 da valutare, di cui
  581 in un altro comune o senza comune (design, «Migration Plan»).
