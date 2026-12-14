## ADDED Requirements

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

## MODIFIED Requirements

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
