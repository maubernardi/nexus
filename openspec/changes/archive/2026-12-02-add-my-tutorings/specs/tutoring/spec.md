## ADDED Requirements

### Requirement: I miei tutoraggi
Un Tutor SHALL vedere l'elenco dei suoi tutoraggi aperti, con beneficiario, progetto e data di avvio, in ordine di
cognome e nome; dal nome SHALL aprirsi la scheda del beneficiario. Il Coordinatore di un progetto SHALL vedere anche i
tutoraggi aperti dei Tutor di quel progetto, con il nome del Tutor. L'elenco SHALL avere la ricerca per nome e cognome,
il filtro per progetto e le pagine come l'elenco delle aziende. I tutoraggi chiusi MUST NOT comparire. Solo il Tutor
SHALL poter chiedere l'elenco.

#### Scenario: I tutoraggi del Tutor
- **WHEN** Mario Rossi, Tutor di GOL, apre «I miei tutoraggi» con due tutoraggi aperti e uno chiuso
- **THEN** vede i due tutoraggi aperti, in ordine di cognome, con progetto e data di avvio

#### Scenario: Il Coordinatore
- **WHEN** Mario Rossi coordina GOL e Lucia Verdi ha un tutoraggio aperto in GOL e uno in POLIS
- **THEN** in «I miei tutoraggi» Mario Rossi vede anche quello di Lucia Verdi in GOL, con il suo nome, e non quello in
  POLIS

#### Scenario: Ricerca e filtro
- **WHEN** il Tutor cerca «santis nicolo» e sceglie il progetto GOL
- **THEN** vede solo i tutoraggi di GOL con un beneficiario che si chiama Nicolò De Santis

#### Scenario: Pagine
- **WHEN** il Tutor ha 11 tutoraggi aperti e sceglie 10 righe per pagina
- **THEN** la prima pagina ne mostra 10 e la seconda uno; un numero di righe diverso da 10, 25, 50 e 100 è rifiutato

#### Scenario: Solo il Tutor
- **WHEN** un operatore del Call Center o l'ADMIN senza il ruolo Tutor chiede l'elenco
- **THEN** la risposta è `403`
