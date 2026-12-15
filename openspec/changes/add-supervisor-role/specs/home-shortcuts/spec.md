## ADDED Requirements

### Requirement: Home del Supervisore
La Home del Supervisore SHALL avere, sotto il titolo «Home», il solo pulsante grande «Report», che apre la pagina
«Report». Chi ha solo il ruolo Supervisore MUST NOT vedere l'elenco delle segnalazioni, e la Home MUST NOT chiedere
segnalazioni né progetti per l'elenco. Con altri ruoli il gruppo «Supervisore» SHALL venire dopo quelli degli altri
ruoli, e l'elenco delle segnalazioni SHALL restare quello degli altri ruoli.

#### Scenario: Solo Supervisore
- **WHEN** un utente con il solo ruolo Supervisore apre la Home
- **THEN** vede il pulsante «Report» e nessun elenco delle segnalazioni, e la Home non riceve errori `403`

#### Scenario: Tutor e Supervisore
- **WHEN** una persona Tutor e Supervisore apre la Home
- **THEN** vede il gruppo «Tutor territoriale», poi il gruppo «Supervisore» con «Report», e sotto l'elenco delle
  segnalazioni del Tutor
