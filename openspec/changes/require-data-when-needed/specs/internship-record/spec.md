## MODIFIED Requirements

### Requirement: Tirocinio di inclusione
Il tipo di tirocinio «Di inclusione» (codice `INCLUSIONE`) SHALL potersi scegliere solo se il beneficiario della
segnalazione ha nome, mail e telefono del case manager. L'ente che lo ha in carico c'è dalla presa in carico e MUST
NOT essere chiesto (US-209). La scheda del tirocinio SHALL indicare cosa manca; il sistema MUST rifiutare la scelta
altrimenti. Un tipo di inclusione già scelto resta valido.

#### Scenario: Dati mancanti
- **WHEN** il Tutor sceglie «Di inclusione» per un beneficiario senza il telefono del case manager
- **THEN** il campo segnala che manca il telefono del case manager e nulla è salvato

#### Scenario: Dati completi
- **WHEN** il beneficiario ha il case manager con nome, mail e telefono
- **THEN** il Tutor sceglie «Di inclusione» e la scheda si salva

#### Scenario: L'ente non si chiede
- **WHEN** il Tutor sceglie «Di inclusione» e la scheda del beneficiario non ha l'ente
- **THEN** l'ente non è tra i dati mancanti
