## MODIFIED Requirements

### Requirement: Registro in sola aggiunta
Il sistema SHALL registrare ogni evento di audit con autore, ruoli dell'autore, istante, tipo e id dell'oggetto, azione,
modifiche e motivo facoltativo, e il database SHALL rifiutare modifica, cancellazione e svuotamento degli eventi
registrati. I ruoli dell'autore SHALL essere quelli con cui l'azione è stata autorizzata: i ruoli dell'utente ammessi
dall'operazione, tutti se sono più d'uno. Un evento senza utente (controllo notturno, importazione) e gli eventi
registrati prima di questa regola MUST restare senza ruoli.

#### Scenario: Tentativo di manomissione
- **WHEN** si tenta di modificare, cancellare o svuotare gli eventi di audit
- **THEN** il database rifiuta l'operazione

#### Scenario: Ruolo dell'autore
- **WHEN** un utente Tutor e Operatore prende in carico una segnalazione, azione permessa solo al Call Center
- **THEN** l'evento `TAKE_CHARGE` registra il solo ruolo di Operatore

#### Scenario: Più ruoli ammessi
- **WHEN** un utente Tutor e Operatore fa un'azione permessa sia al Tutor sia al Call Center
- **THEN** l'evento registra entrambi i ruoli

#### Scenario: Evento senza utente
- **WHEN** il controllo notturno della conservazione segna un beneficiario
- **THEN** l'evento non ha ruoli
