## ADDED Requirements

### Requirement: Aziende dimostrative con i dati del Registro Imprese
I dati dimostrativi SHALL comprendere i casi del Registro Imprese, con società e partite IVA fittizie:
- «Demo Bar del Centro», senza partita IVA, con la proposta da valutare di una società registrata in un altro comune;
- «Demo Pizzeria da Gino», un'azienda nuova senza partita IVA, con la proposta da valutare di una società cancellata;
- «Demo Commercio al Dettaglio S.p.A.», con la partita IVA trascritta dal Registro da una società cancellata.

Servono a provare nel collaudo la proposta, le due scelte, il filtro «Solo le aziende da valutare» e «Cancellata nel
Registro Imprese». Un'azienda dimostrativa valutata a mano MUST NOT cambiare al riavvio.

#### Scenario: Collaudo nuovo
- **WHEN** il collaudo parte dai dati dimostrativi e l'operatore sceglie «Solo le aziende da valutare»
- **THEN** l'elenco mostra «Demo Bar del Centro» e «Demo Pizzeria da Gino»

#### Scenario: Valutata a mano
- **WHEN** l'operatore ha scelto «Non è lei» per «Demo Bar del Centro» e il backend riparte
- **THEN** l'azienda non è di nuovo da valutare
