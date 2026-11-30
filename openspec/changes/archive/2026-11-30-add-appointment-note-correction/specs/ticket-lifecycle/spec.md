## ADDED Requirements

### Requirement: Correzione della nota dell'appuntamento
Il Tutor della segnalazione SHALL poter correggere la nota dell'appuntamento finché la segnalazione è in `APPUNTAMENTO`.
La nota corretta MUST NOT essere vuota. La nota scritta all'inizio SHALL restare nella cronologia; la correzione SHALL
comparire come voce nuova, con la nota nuova, l'autore e l'istante, visibile anche all'operatore, senza avvisi. Con la
segnalazione in `APPUNTAMENTO` il dettaglio SHALL mostrare la nota in vigore. L'audit SHALL registrare che la nota è
cambiata, senza i valori prima e dopo. Altri utenti e altri stati MUST NOT poterla correggere.

#### Scenario: Appuntamento spostato
- **WHEN** il Tutor corregge la nota "Giovedì alle 10" in "Venerdì alle 11"
- **THEN** il dettaglio mostra "Venerdì alle 11" e la cronologia mostra sia l'appuntamento fissato con "Giovedì alle 10"
  sia la correzione con "Venerdì alle 11"

#### Scenario: Nota vuota
- **WHEN** il Tutor salva la correzione senza scrivere la nota
- **THEN** il sistema chiede la nota

#### Scenario: Altri stati
- **WHEN** il tirocinio è avviato o l'appuntamento non è andato a buon fine
- **THEN** la nota non si corregge più

#### Scenario: Altri utenti
- **WHEN** un operatore del Call Center, l'ADMIN o un collega di progetto prova a correggere la nota
- **THEN** riceve un rifiuto
