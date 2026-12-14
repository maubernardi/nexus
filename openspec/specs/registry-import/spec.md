# registry-import Specification

## Purpose
Trova nel Registro Imprese la partita IVA delle aziende arrivate dal database attuale senza partita IVA: la trascrive
quando l'abbinamento è sicuro e propone una società da valutare a mano, con un'importazione ripetibile e
senza dati nei log.
## Requirements
### Requirement: File del Registro Imprese
Con il profilo `registry-import` e il percorso di una cartella, il backend SHALL leggere tutti i file CSV della cartella
e poi chiudersi.
- I file sono quelli del portale dei dati ad elevato valore delle imprese (InfoCamere, licenza CC BY 4.0).
- Ogni riga ha ragione sociale, forma giuridica, codice fiscale, stato («Registrata» o «Cancellata»), data di
  registrazione, indirizzo della sede legale, codice NACE e due date.
- Nell'indirizzo il comune è la penultima parte separata da «_».
- Le virgole nella ragione sociale e nell'indirizzo non sono tra virgolette: la riga SHALL essere letta a partire dal
  codice fiscale di 11 cifre seguito dallo stato.
- Una riga che non si riesce a leggere così SHALL essere contata e saltata.

Per una società il codice fiscale è la partita IVA. Senza la cartella, o senza file CSV, l'importazione MUST NOT
partire e MUST NOT scrivere nulla. Un errore durante l'importazione MUST NOT lasciare dati scritti a metà.

#### Scenario: Ragione sociale con la virgola
- **WHEN** una riga ha la ragione sociale «ROSSI, BIANCHI E C. S.N.C.», il codice fiscale «01234567890», lo stato
  «Cancellata» e l'indirizzo «VIA ROMA_1_FI_FIRENZE_50100»
- **THEN** la società letta ha quel nome, la partita IVA «01234567890», il comune «FIRENZE» ed è cancellata

#### Scenario: Riga illeggibile
- **WHEN** una riga non ha un codice fiscale di 11 cifre seguito dallo stato
- **THEN** la riga è saltata e il resoconto la conta tra le righe non lette

#### Scenario: Cartella vuota
- **WHEN** si avvia l'importazione con una cartella senza file CSV
- **THEN** l'importazione si ferma con un messaggio e nessuna azienda cambia

### Requirement: Abbinamento esatto e trascrizione
L'importazione SHALL guardare solo le aziende con la partita IVA da completare e con il nome. Per ognuna SHALL cercare
la società con lo stesso nome. Il confronto dei nomi MUST NOT tenere conto di:
- maiuscole, accenti e punteggiatura;
- forma giuridica, abbreviata o per esteso («S.R.L.», «SOCIETA' A RESPONSABILITA' LIMITATA», «SNC», «SOC. COOP.»…).

L'abbinamento è esatto quando valgono tutte queste condizioni:
- la società ha lo stesso nome e lo stesso comune della sede legale dell'azienda;
- nel Registro è l'unica società con quel nome in quel comune;
- nessun'altra azienda di NEXUS ha già quella partita IVA o la riceve nella stessa importazione.

Con l'abbinamento esatto l'importazione SHALL trascrivere la partita IVA nell'azienda e ricordare il nome della società
nel Registro. Anche una società cancellata nel Registro SHALL essere trascritta, e l'azienda SHALL ricordare che è
cancellata (PO, 14/12).

L'audit SHALL registrare ogni trascrizione con l'autore `registro-imprese`, la partita IVA prima e dopo. Lo storico
SHALL mostrare l'autore come «Registro Imprese». La trascrizione MUST NOT cambiare il nome dell'azienda e SHALL far
cambiare versione all'azienda, così un collega con la scheda aperta riceve il conflitto al salvataggio.

#### Scenario: Stesso nome con la forma giuridica per esteso
- **WHEN** l'azienda «Rossi Costruzioni S.r.l.» di Firenze non ha la partita IVA e nel Registro c'è una sola «ROSSI
  COSTRUZIONI SOCIETA' A RESPONSABILITA' LIMITATA» di Firenze
- **THEN** l'azienda ha la partita IVA della società, il nome in NEXUS resta «Rossi Costruzioni S.r.l.» e l'audit
  registra la trascrizione con l'autore `registro-imprese`

#### Scenario: Società cancellata
- **WHEN** l'unica società con lo stesso nome nello stesso comune è «Cancellata» nel Registro
- **THEN** la partita IVA è trascritta e l'azienda risulta cancellata nel Registro Imprese

#### Scenario: Due aziende per la stessa società
- **WHEN** due aziende di NEXUS senza partita IVA hanno lo stesso nome e lo stesso comune di una sola società
- **THEN** nessuna delle due riceve la partita IVA in automatico: per entrambe la società è una proposta da valutare

#### Scenario: Partita IVA già di un'altra azienda
- **WHEN** l'abbinamento esatto porta a una partita IVA che un'altra azienda di NEXUS ha già
- **THEN** l'azienda non riceve quella partita IVA, né trascritta né proposta, e il resoconto la conta

### Requirement: Proposta da valutare
Per un'azienda senza abbinamento esatto l'importazione SHALL proporre una società, da valutare a mano.
- **Prima la società più simile dello stesso comune** della sede legale:
  - la somiglianza è la quota di parole del nome in comune, senza la forma giuridica: due volte le parole comuni divise
    per le parole dei due nomi;
  - la proposta SHALL avere una somiglianza di almeno 0,8;
  - la società più simile MUST essere una sola. A pari merito vince l'unica non cancellata nel Registro, se c'è.
- **Se nello stesso comune non c'è**, l'unica società del Registro con lo stesso nome dell'azienda, in un altro comune
  o per un'azienda senza il comune della sede legale (PO, 14/12). Con più società con quel nome non c'è proposta.
- Una società con la partita IVA di un'altra azienda di NEXUS MUST NOT essere proposta.

La proposta SHALL conservare la partita IVA, il nome e il comune della sede dal Registro, e se la società è cancellata.
Ogni proposta SHALL entrare nell'audit con l'autore `registro-imprese`.

#### Scenario: Una parola in più
- **WHEN** l'azienda «Bar Sport» di Prato non ha l'abbinamento esatto e nel Registro c'è solo «BAR SPORT 2 S.N.C.» di
  Prato
- **THEN** l'azienda ha la proposta di «BAR SPORT 2 S.N.C.» con la sua partita IVA, ed è da valutare

#### Scenario: Troppo diversa
- **WHEN** nel comune la società più simile ha in comune con l'azienda meno di 0,8 delle parole, e nel Registro non c'è
  una società con lo stesso nome dell'azienda
- **THEN** l'azienda resta senza proposta

#### Scenario: Pari merito
- **WHEN** due società dello stesso comune hanno la stessa somiglianza e una sola delle due è «Registrata»
- **THEN** la proposta è la società registrata

#### Scenario: Stesso nome in un altro comune
- **WHEN** l'azienda «Trattoria Da Gino» di Firenze non ha società simili a Firenze e nel Registro c'è una sola
  «TRATTORIA DA GINO S.R.L.», con la sede a Sesto Fiorentino
- **THEN** l'azienda ha la proposta di quella società, con il comune «SESTO FIORENTINO»

#### Scenario: Senza comune
- **WHEN** l'azienda non ha il comune della sede legale e nel Registro c'è una sola società con il suo nome
- **THEN** l'azienda ha la proposta di quella società

#### Scenario: Stesso nome in più comuni
- **WHEN** l'azienda non ha società simili nel suo comune e nel Registro ci sono due società con il suo nome, in due
  altri comuni
- **THEN** l'azienda resta senza proposta

### Requirement: Importazione ripetibile
L'importazione SHALL potersi ripetere con la cartella di tutti i file scaricati fino a quel momento.
- Un'azienda che ha già la partita IVA, inserita a mano o trascritta, MUST NOT cambiare.
- La proposta di un'azienda ancora da valutare SHALL essere rifatta con i file nuovi: un'importazione può trascrivere
  la partita IVA, cambiare la proposta o toglierla.
- Una società scartata con «Non è lei» MUST NOT essere riproposta alla stessa azienda.
- Due importazioni con gli stessi file SHALL lasciare i dati come sono e MUST NOT registrare nell'audit nulla di nuovo.

#### Scenario: Seconda esecuzione con gli stessi file
- **WHEN** si ripete l'importazione con la stessa cartella
- **THEN** nessuna azienda cambia e l'audit non ha eventi nuovi

#### Scenario: Società scartata
- **WHEN** l'operatore ha scartato la proposta con «Non è lei» e l'importazione si ripete
- **THEN** la stessa società non torna come proposta per quell'azienda

#### Scenario: Partita IVA inserita a mano
- **WHEN** l'operatore ha inserito a mano la partita IVA di un'azienda e l'importazione si ripete
- **THEN** la partita IVA resta quella inserita a mano

### Requirement: Resoconto senza dati
Alla fine l'importazione SHALL scrivere un resoconto accanto alla cartella e un riepilogo nel log. Contengono solo
conteggi:
- file e righe lette, righe non lette, società distinte;
- aziende senza partita IVA esaminate e aziende senza nome;
- partite IVA trascritte, di cui da società cancellate;
- aziende da valutare, di cui con una società cancellata e di cui con la società in un altro comune o senza comune;
- aziende senza proposta e aziende senza il comune della sede legale;
- abbinamenti esatti con la partita IVA di un'altra azienda.

Il resoconto e il log MUST NOT contenere nomi di aziende o di società, partite IVA o indirizzi.

#### Scenario: Resoconto
- **WHEN** l'importazione finisce
- **THEN** il resoconto ha i conteggi delle trascritte, delle cancellate, delle aziende da valutare e di quelle senza
  proposta, senza nomi, partite IVA o indirizzi

