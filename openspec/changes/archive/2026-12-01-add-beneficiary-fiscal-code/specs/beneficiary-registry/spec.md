## ADDED Requirements

### Requirement: Codice fiscale del beneficiario
La scheda del beneficiario SHALL avere il codice fiscale, obbligatorio in registrazione e in modifica. Il codice SHALL
essere controllato nella struttura ufficiale e nel carattere di controllo, anche con le omocodie, e salvato in maiuscolo.
Due beneficiari MUST NOT avere lo stesso codice fiscale; il rifiuto MUST NOT dire chi segue l'altro beneficiario. Un
beneficiario senza codice fiscale SHALL risultare «da completare» nell'elenco e nella scheda. La scheda del tirocinio SHALL
proporre il codice del beneficiario quando il suo campo è vuoto. Il codice MUST NOT finire nei log né nei valori
dell'audit, e l'anonimizzazione SHALL cancellarlo.

#### Scenario: Registrazione con il codice fiscale
- **WHEN** il Tutor registra un beneficiario con il codice `rssmra85t10a562s`
- **THEN** il beneficiario è salvato con `RSSMRA85T10A562S`

#### Scenario: Codice non valido o mancante
- **WHEN** il Tutor scrive un codice con il carattere di controllo sbagliato, o lo lascia vuoto
- **THEN** il campo segnala l'errore e nulla viene salvato

#### Scenario: Codice già registrato
- **WHEN** il Tutor registra un beneficiario con il codice di un beneficiario che esiste già
- **THEN** il campo dice che il codice è già registrato, senza dire chi lo segue, e nulla viene salvato

#### Scenario: Beneficiario da completare
- **WHEN** un beneficiario registrato prima di questa regola non ha il codice fiscale
- **THEN** l'elenco e la scheda lo mostrano «da completare», e alla prima modifica il codice è richiesto

#### Scenario: Scheda del tirocinio
- **WHEN** il Tutor apre la scheda del tirocinio di un beneficiario con il codice fiscale, e il campo del tirocinio è vuoto
- **THEN** il campo propone il codice del beneficiario

#### Scenario: Anonimizzazione
- **WHEN** il beneficiario viene anonimizzato
- **THEN** il codice fiscale si cancella
