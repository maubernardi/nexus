## MODIFIED Requirements

### Requirement: Richieste di contatto del Call Center
Il Call Center e l'ADMIN SHALL vedere la pagina «Richieste di contatto» con le richieste aperte e acquisite: in cima
quelle aperte, da acquisire, poi quelle acquisite, ognuna dalla più vecchia (PO, 27/11). Per ognuna: numero, data,
Tutor, azienda (nome, zona e categoria scritti dal Tutor), stato e operatore. Nel menu, accanto alla voce, SHALL
comparire il numero delle richieste aperte, cioè ancora da acquisire. Il numero MUST essere anche nel nome accessibile
della voce. Per una richiesta nuova MUST NOT partire nessuna email agli operatori.

#### Scenario: Elenco e numero nel menu
- **WHEN** ci sono due richieste aperte e una acquisita
- **THEN** l'operatore vede in cima le due aperte, dalla più vecchia, poi quella acquisita, e nel menu il numero 2

### Requirement: Presa in carico
Un operatore qualsiasi del Call Center SHALL poter acquisire una richiesta aperta: la richiesta passa «acquisita» e
mostra chi ce l'ha. Una richiesta già acquisita MUST NOT essere presa da un altro: chi ci prova riceve un avviso con il
nome di chi ce l'ha. L'acquisizione SHALL entrare nell'audit con autore e istante.

#### Scenario: Presa in carico
- **WHEN** l'operatore preme «Acquisisci» su una richiesta aperta
- **THEN** la richiesta è acquisita da lui, il numero nel menu scende di uno e l'audit registra l'acquisizione

#### Scenario: Già presa
- **WHEN** due operatori acquisiscono la stessa richiesta quasi insieme
- **THEN** la prende il primo, e il secondo riceve un avviso con il nome di chi ce l'ha

### Requirement: Le mie richieste
Il Tutor SHALL vedere in «Le mie richieste» le richieste che ha inviato, dalla più recente: numero, data, azienda,
stato (aperta, acquisita, chiusa) e operatore che ce l'ha. MUST NOT vedere le richieste degli altri Tutor.

#### Scenario: Stato visibile
- **WHEN** un operatore acquisisce la richiesta del Tutor
- **THEN** in «Le mie richieste» la richiesta risulta «Acquisita» con il nome dell'operatore

#### Scenario: Richieste degli altri
- **WHEN** un Tutor chiede una richiesta di un altro Tutor
- **THEN** non la vede

### Requirement: Tentativi di contatto
L'operatore che ha acquisito la richiesta SHALL poter segnare un tentativo di contatto: la data, che MUST NOT essere
futura, l'esito e una nota facoltativa per il Tutor. Gli esiti SHALL essere fissi: «Disponibile a ospitare tirocini»,
«Non interessata», «Non raggiungibile». Un tentativo MUST NOT chiudere la richiesta. Gli altri utenti MUST NOT poter
segnare tentativi, e una richiesta aperta o chiusa MUST NOT riceverne. Il tentativo SHALL entrare nell'audit con autore
e istante, senza la nota.

#### Scenario: Tentativo
- **WHEN** l'operatore che ha la richiesta segna un tentativo di oggi «Non raggiungibile» con una nota
- **THEN** il tentativo compare nella pagina della richiesta, anche per il Tutor, e la richiesta resta acquisita

#### Scenario: Data futura
- **WHEN** l'operatore segna un tentativo con la data di domani
- **THEN** il tentativo non si salva e la data è indicata

#### Scenario: Un altro operatore
- **WHEN** un operatore che non ha acquisito la richiesta prova a segnare un tentativo
- **THEN** riceve un avviso con il nome di chi ce l'ha

### Requirement: Chiusura con l'esito
L'operatore che ha acquisito la richiesta SHALL poterla chiudere a mano, quando decide, con l'esito finale, tra gli
stessi tre, e una nota per il Tutor, tutti e due obbligatori. Alla chiusura SHALL poter collegare la richiesta a
un'azienda attiva dell'anagrafica, cercandola per nome; il collegamento è facoltativo. Prima della chiusura il sistema
SHALL chiedere una conferma. Una richiesta chiusa MUST NOT riaprirsi né cambiare. La chiusura SHALL entrare nell'audit
con autore, istante, esito e azienda collegata, senza la nota.

#### Scenario: Chiusura con l'azienda collegata
- **WHEN** l'operatore chiude la richiesta con l'esito «Disponibile a ospitare tirocini», una nota e l'azienda appena
  creata in anagrafica, e conferma
- **THEN** la richiesta è chiusa, sparisce dall'elenco del Call Center e nella sua pagina il nome apre la scheda
  dell'azienda

#### Scenario: Esito o nota mancanti
- **WHEN** l'operatore prova a chiudere senza l'esito o senza la nota
- **THEN** la richiesta non si chiude e il campo mancante è indicato
