# dev-seed-data Specification

## Purpose
Fornisce dati dimostrativi coerenti per lo sviluppo e la prova manuale delle funzionalità, senza mai raggiungere
ambienti diversi da quello locale.
## Requirements
### Requirement: Dati dimostrativi solo in locale
Con il profilo di sviluppo locale il sistema SHALL caricare dati dimostrativi. Con qualunque altro profilo, test
automatici inclusi, MUST NOT caricarli.

#### Scenario: Avvio locale
- **WHEN** il backend si avvia con il profilo `local` su un database vuoto
- **THEN** sono presenti progetti, utenti, zone, tipologie di mansione, aziende, mansioni, beneficiari, ticket e post dimostrativi

#### Scenario: Avvio in altri profili
- **WHEN** il backend si avvia con un profilo diverso da `local`
- **THEN** il database non contiene dati dimostrativi

### Requirement: Scenari del seed
I dati dimostrativi SHALL comprendere:
- i progetti `GOL` e `POLIS`;
- gli utenti tutor1 (assegnato a `GOL`), tutor2 (assegnato a `GOL` e `POLIS`), un operatore Call Center e un amministratore,
  con gli stessi identificativi usati dall'autenticazione di sviluppo;
- ticket in più stati, tra cui almeno una segnalazione speciale;
- un post pubblico, uno riservato a un progetto e uno in bozza.

I beneficiari MUST avere dati palesemente fittizi.

#### Scenario: Visibilità incrociata provabile
- **WHEN** si consultano i dati dimostrativi
- **THEN** esiste almeno un ticket `GOL` di tutor1 e almeno un ticket `POLIS` di tutor2

#### Scenario: Riavvio
- **WHEN** il backend locale viene riavviato più volte
- **THEN** i dati dimostrativi non vengono duplicati

### Requirement: Comune delle aziende dimostrative
Quando l'elenco dei comuni è caricato, le aziende dimostrative SHALL avere la sede legale con indirizzo e comune, senza
toccare le aziende modificate a mano.

#### Scenario: Demo con l'elenco dei comuni
- **WHEN** il backend locale si avvia con l'elenco dei comuni caricato
- **THEN** le aziende dimostrative hanno la sede legale con un comune dell'elenco

#### Scenario: Azienda già corretta a mano
- **WHEN** un'azienda dimostrativa ha già un comune scelto a mano
- **THEN** l'avvio non lo cambia

### Requirement: Aziende dimostrative da completare
I dati dimostrativi SHALL comprendere due aziende arrivate come dal database attuale:
- una con il nome e senza partita IVA;
- una senza nome e senza partita IVA.

Servono a provare l'etichetta «Da completare», il filtro e il completamento dalla scheda.

#### Scenario: Elenco filtrato
- **WHEN** nella demo l'operatore filtra le aziende da completare
- **THEN** l'elenco mostra le due aziende dimostrative da completare

### Requirement: Categoria delle aziende dimostrative
Le aziende dimostrative SHALL avere una categoria merceologica e una descrizione dell'attività. Le aziende dimostrative
già modificate a mano MUST NOT cambiare.

#### Scenario: Elenco con le categorie
- **WHEN** il backend locale si avvia con i dati dimostrativi
- **THEN** l'elenco delle aziende mostra una categoria per ogni azienda dimostrativa

#### Scenario: Categoria già scelta a mano
- **WHEN** un'azienda dimostrativa ha già una categoria o un'attività scelta a mano
- **THEN** il riavvio non la cambia

### Requirement: Referenti delle aziende dimostrative
Le aziende dimostrative senza referenti SHALL ricevere referenti con il ruolo, e una di loro SHALL avere anche la sede
operativa quando l'elenco dei comuni è caricato. Le aziende dimostrative che hanno già referenti o una sede operativa
MUST NOT cambiare.

#### Scenario: Demo nuova
- **WHEN** il backend locale si avvia su un database vuoto con i dati dimostrativi
- **THEN** ogni azienda dimostrativa ha almeno un referente con il ruolo, e una ne ha due

#### Scenario: Referenti già presenti
- **WHEN** un'azienda dimostrativa ha già dei referenti
- **THEN** l'avvio non li cambia

### Requirement: Affidabilità e interesse delle aziende dimostrative
Alcune aziende dimostrative SHALL avere affidabilità e interesse al progetto, come le aziende convertite dal database
attuale: almeno una con stelle e pollici, una con le sole stelle e una senza valutazioni. Servono a provare nel
collaudo la scheda, le colonne e i filtri. Le aziende dimostrative già valutate a mano MUST NOT cambiare.

#### Scenario: Collaudo nuovo
- **WHEN** il collaudo parte dai dati dimostrativi
- **THEN** nell'elenco delle aziende ce n'è almeno una con stelle e pollici, una con le sole stelle e una senza
  valutazioni

#### Scenario: Valutazione già scelta a mano
- **WHEN** un'azienda dimostrativa ha già affidabilità o interesse scelti a mano
- **THEN** il riavvio non li cambia

### Requirement: Zona delle aziende dimostrative
Alcune aziende dimostrative SHALL avere una zona del catalogo, e almeno una SHALL restare senza, per provare nel
collaudo la colonna, il filtro e l'elenco del Tutor. Le aziende dimostrative con una zona scelta a mano MUST NOT
cambiare.

#### Scenario: Collaudo nuovo
- **WHEN** il collaudo parte dai dati dimostrativi
- **THEN** nell'elenco delle aziende alcune hanno una zona e almeno una no

#### Scenario: Zona già scelta a mano
- **WHEN** un'azienda dimostrativa ha già una zona scelta a mano
- **THEN** il riavvio non la cambia

### Requirement: Tirocini dimostrativi con le valutazioni
I dati dimostrativi SHALL comprendere due tirocini già chiusi con la valutazione dell'azienda, su «Demo Logistica
S.r.l.», di due Tutor diversi, e una segnalazione in tirocinio del Tutor `tutor1`, con il report di restituzione da
compilare. I tre tirocini SHALL avere la scheda con le date, coerente con la fine effettiva, e lo storico degli stati;
quello in corso SHALL essere sospeso il giorno in cui partono i dati dimostrativi. Servono a provare nel collaudo il
report con le faccine, la sezione delle valutazioni e i report del progetto (US-1411).

#### Scenario: Collaudo nuovo
- **WHEN** il collaudo parte dai dati dimostrativi
- **THEN** «Demo Logistica S.r.l.» ha due valutazioni, e `tutor1` ha una segnalazione in tirocinio con il report da
  compilare

#### Scenario: Report del progetto
- **WHEN** il collaudo parte dai dati dimostrativi e si scarica il report di GOL alla data di oggi
- **THEN** i beneficiari attivi sono 6, i tirocini attivi 1, di cui sospesi 1, e le segnalazioni 8

### Requirement: Nave scuola tra le aziende dimostrative
Un'azienda dimostrativa SHALL essere già nave scuola, per provare nel collaudo il simbolo e il filtro. Un'azienda
dimostrativa cambiata a mano MUST NOT cambiare al riavvio.

#### Scenario: Collaudo nuovo
- **WHEN** il collaudo parte dai dati dimostrativi
- **THEN** «Demo Ristorazione S.n.c.» è nave scuola e ha il 🚢 accanto al nome

### Requirement: Richieste di contatto dimostrative
I dati dimostrativi SHALL avere due richieste di contatto di `tutor1` per aziende non ancora in anagrafica, per il
collaudo: una aperta e una già acquisita dall'operatore. Le richieste dimostrative cambiate a mano MUST NOT cambiare
al riavvio.

#### Scenario: Collaudo nuovo
- **WHEN** il collaudo parte dai dati dimostrativi
- **THEN** l'operatore vede due richieste di contatto, una aperta e una acquisita, e nel menu il numero 1

### Requirement: Prese in carico dimostrative
Le segnalazioni dimostrative aperte SHALL avere la loro presa in carico, come quelle reali dopo la migrazione V70
(US-1414): con il Tutor, il progetto e il giorno della segnalazione, con il diario se il progetto ha il tutoraggio
acceso, e collegata alla segnalazione. Lo script SHALL essere ripetibile e toccare solo le segnalazioni aperte ancora
senza presa in carico.

#### Scenario: Avvio locale
- **WHEN** il backend si avvia con i dati dimostrativi
- **THEN** ogni segnalazione dimostrativa aperta è collegata a una presa in carico aperta del suo Tutor nel suo
  progetto, e il Tutor può modificare la scheda di quel beneficiario

### Requirement: Aziende dimostrative con i dati del Registro Imprese
I dati dimostrativi SHALL comprendere i casi del Registro Imprese, con società e partite IVA fittizie:
- «Demo Bar del Centro», senza partita IVA, con la proposta da valutare di una società registrata in un altro comune;
- «Demo Pizzeria da Gino», un'azienda nuova senza partita IVA, con la proposta da valutare di una società cancellata;
- «Demo Commercio al Dettaglio S.p.A.», con la partita IVA trascritta dal Registro da una società cancellata.

Servono a provare nel collaudo la proposta, le due scelte, il filtro «Solo le aziende da valutare» e «Cancellata nel
Registro Imprese». Un'azienda dimostrativa valutata a mano MUST NOT cambiare al riavvio.

#### Scenario: Collaudo nuovo
- **WHEN** il collaudo parte dai dati dimostrativi e l'operatore sceglie «Solo le aziende da valutare»
- **THEN** l'elenco mostra «Demo Bar del Centro», «Demo Pizzeria da Gino» e «Demo Lavanderia Verdi», l'azienda
  dimostrativa del database attuale

#### Scenario: Valutata a mano
- **WHEN** l'operatore ha scelto «Non è lei» per «Demo Bar del Centro» e il backend riparte
- **THEN** l'azienda non è di nuovo da valutare

### Requirement: Aziende dimostrative del database attuale
I dati dimostrativi SHALL comprendere due aziende inventate «del database attuale», con gli id, l'autore e le voci che
lascia l'importazione (US-1309): l'audit dell'importazione, un referente, la nota e una chiamata del database attuale.
- «Demo Officina Bianchi», con la partita IVA trascritta dall'importazione del Registro Imprese;
- «Demo Lavanderia Verdi», senza partita IVA, con la proposta da valutare di una società del Registro.

I loro numeri MUST NOT esistere nel database attuale. Servono a provare nel collaudo che l'azzeramento della
pre-produzione le riporta a dopo l'importazione. Un'azienda dimostrativa modificata a mano MUST NOT cambiare al
riavvio.

#### Scenario: Collaudo nuovo
- **WHEN** il collaudo parte dai dati dimostrativi
- **THEN** «Demo Officina Bianchi» ha la partita IVA dal Registro Imprese e «Demo Lavanderia Verdi» è da valutare
- **AND** nella scheda di ognuna ci sono il referente, la nota e la chiamata del database attuale

#### Scenario: Dopo l'azzeramento
- **WHEN** l'azzeramento gira sull'ambiente di collaudo
- **THEN** delle aziende dimostrative restano solo queste due, come all'avvio del collaudo

### Requirement: Supervisore dimostrativo
I dati dimostrativi SHALL avere l'utente finto `supervisore`, con il solo ruolo Supervisore, Supervisore di POLIS, con
lo stesso identificativo nel seed di NEXUS, nel realm di sviluppo (quindi nel collaudo) e tra gli utenti del profilo
mock. Lo script SHALL essere ripetibile senza duplicare l'utente né il progetto.

#### Scenario: Accesso in locale o sul collaudo
- **WHEN** si entra come `supervisore`
- **THEN** la Home ha solo «Report», e la pagina «Report» elenca POLIS

