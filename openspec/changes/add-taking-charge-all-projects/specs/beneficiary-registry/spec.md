## MODIFIED Requirements

### Requirement: Contatti e presa in carico
Il Tutor proprietario SHALL poter indicare per il beneficiario, nella sezione «Ente e case manager» della scheda, tutti
facoltativi: mail e telefono, l'ente che lo ha in carico (dal catalogo degli enti attivi) e il case manager (nome, sede
operativa, telefono, mail). L'ente MUST NOT cambiare mentre il beneficiario ha un tirocinio aperto, cioè una
segnalazione non in FORM_RESTITUZIONE con la scheda del tirocinio. Mentre il beneficiario è preso in carico l'ente MUST
NOT potersi togliere, perché è obbligatorio per la presa in carico (PO, 10/12; US-1413). Il case manager SHALL potersi
sostituire anche durante il tirocinio, ma durante un tirocinio di inclusione aperto nome, mail e telefono MUST NOT
essere svuotati. Nell'audit SHALL comparire solo quali campi sono cambiati; l'anonimizzazione MUST cancellare contatti,
ente e case manager.

#### Scenario: Ente e case manager
- **WHEN** il Tutor indica l'ente «Comune di Firenze» e il case manager con nome, mail e telefono
- **THEN** la sezione «Ente e case manager» della scheda li mostra e l'audit registra i campi cambiati senza i valori

#### Scenario: Ente bloccato
- **WHEN** il Tutor cambia l'ente di un beneficiario con un tirocinio aperto, oppure toglie l'ente a un beneficiario
  preso in carico
- **THEN** il campo segnala che l'ente non si può cambiare durante il tirocinio, o togliere durante la presa in carico,
  e nulla è salvato

#### Scenario: Case manager durante l'inclusione
- **WHEN** il Tutor svuota la mail del case manager durante un tirocinio di inclusione aperto
- **THEN** il campo segnala che è obbligatoria durante il tirocinio di inclusione

#### Scenario: Anonimizzazione
- **WHEN** un beneficiario con contatti, ente e case manager viene anonimizzato
- **THEN** questi dati sono cancellati
