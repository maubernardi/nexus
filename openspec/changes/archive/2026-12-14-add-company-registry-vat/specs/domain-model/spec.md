## ADDED Requirements

### Requirement: Dati del Registro Imprese nell'azienda
L'azienda SHALL poter avere i dati di una società del Registro Imprese (US-516):
- la partita IVA, di 11 cifre;
- il nome nel Registro;
- il comune della sede nel Registro;
- se la società è cancellata nel Registro;
- l'esito: proposta da valutare, partita IVA trascritta oppure scartata con «Non è lei».

Questi dati SHALL esserci tutti insieme o mancare tutti. Il database MUST rifiutarli altrimenti, con vincoli `CHECK`
con nome:
- `ck_company_registry_complete`, che chiede tutti i dati o nessuno;
- `ck_company_registry_vat_code`, che chiede 11 cifre;
- `ck_company_registry_outcome`, che ammette solo i tre esiti.

I dati del Registro MUST NOT contare per l'unicità della partita IVA dell'azienda: due aziende possono avere la stessa
società proposta.

#### Scenario: Dati a metà
- **WHEN** si salva un'azienda con la partita IVA del Registro e senza l'esito
- **THEN** il database rifiuta la riga con il vincolo `ck_company_registry_complete`

#### Scenario: Partita IVA del Registro non valida
- **WHEN** si salva un'azienda con la partita IVA del Registro «1234»
- **THEN** il database rifiuta la riga con il vincolo `ck_company_registry_vat_code`

#### Scenario: Stessa proposta per due aziende
- **WHEN** due aziende hanno la proposta della stessa società
- **THEN** il database le accetta entrambe
