## ADDED Requirements

### Requirement: Storico dei tutoraggi
La scheda del beneficiario SHALL elencare i suoi tutoraggi chiusi, dal più recente, con progetto, Tutor, date di avvio e
di chiusura ed esito, anche di altri progetti, a chi vede la scheda. Dal tutoraggio SHALL aprirsi il suo diario in sola
lettura per i Tutor; il Call Center e l'ADMIN SHALL vedere l'elenco senza gli incontri. La ricerca per codice fiscale
MUST NOT mostrare lo storico.

#### Scenario: Il nuovo Tutor
- **WHEN** Mario Rossi apre la scheda di un beneficiario seguito prima da Lucia Verdi in POLIS e poi in GOL
- **THEN** vede prima il tutoraggio di GOL e poi quello di POLIS, con Lucia Verdi, le date e l'esito, e ne apre il
  diario in sola lettura

#### Scenario: Call Center e ADMIN
- **WHEN** un operatore del Call Center o l'ADMIN apre la scheda
- **THEN** vede i tutoraggi precedenti con progetto, Tutor, date ed esito, senza gli incontri

#### Scenario: Ricerca per codice fiscale
- **WHEN** un Tutor cerca il beneficiario con il codice fiscale
- **THEN** il risultato non ha lo storico dei tutoraggi

## MODIFIED Requirements

### Requirement: Diario degli incontri
Il Tutor del tutoraggio SHALL registrare gli incontri con il beneficiario finché il tutoraggio è aperto: data, tipologia
e note, tutte obbligatorie. La data MUST NOT essere futura, in ora italiana; la tipologia MUST essere tra quelle attive
del progetto del tutoraggio o «Pregresso». Un incontro SHALL potersi correggere finché il tutoraggio è aperto e MUST NOT
potersi cancellare. Le note SHALL vederle solo il Tutor del tutoraggio e il Coordinatore del progetto; gli altri Tutor
del progetto SHALL vedere date e tipologie; gli altri utenti MUST NOT vedere il diario, tranne quello di un tutoraggio
chiuso: date e tipologie SHALL vederle anche i Tutor che vedono la scheda del beneficiario, di qualsiasi progetto.
L'aggiunta e la correzione SHALL essere nell'audit del beneficiario senza il testo delle note. In «I miei tutoraggi»
SHALL comparire la data dell'ultimo incontro e il numero di incontri.

#### Scenario: Registrazione
- **WHEN** Mario Rossi registra nel suo tutoraggio in GOL un incontro di ieri, tipologia A3, con le note
- **THEN** il diario lo mostra per primo con le note e l'audit registra `MEETING_ADDED` con data e tipologia, senza le
  note

#### Scenario: Data futura o tipologia di un altro progetto
- **WHEN** il Tutor registra un incontro con la data di domani, o con una tipologia che GOL non ha
- **THEN** la richiesta è rifiutata con l'errore sul campo

#### Scenario: Correzione
- **WHEN** il Tutor corregge data, tipologia e note di un incontro
- **THEN** il diario mostra i valori nuovi e l'audit registra `MEETING_CORRECTED` con data e tipologia prima e dopo, e
  delle note solo che sono cambiate

#### Scenario: Tutoraggio chiuso
- **WHEN** il tutoraggio è chiuso
- **THEN** il diario si legge ma non si aggiunge né si corregge nulla

#### Scenario: Colleghi e Coordinatore
- **WHEN** Lucia Verdi, Tutor di GOL, apre il diario del tutoraggio di Mario Rossi in GOL
- **THEN** vede date e tipologie senza le note; se coordina GOL vede anche le note, senza poter scrivere

#### Scenario: Chi non è del progetto
- **WHEN** un Tutor di un altro progetto, un operatore del Call Center o l'ADMIN chiede il diario di un tutoraggio
  aperto
- **THEN** la risposta è `404` per il Tutor e `403` per gli altri, e nella scheda non c'è il diario

#### Scenario: Tutoraggio chiuso di un altro progetto
- **WHEN** Mario Rossi, che segue ora in GOL un beneficiario seguito prima da Lucia Verdi in POLIS, apre il diario di
  quel tutoraggio chiuso
- **THEN** vede date e tipologie degli incontri e il nome di Lucia Verdi, senza le note e senza poter scrivere

#### Scenario: Ultimo incontro nei miei tutoraggi
- **WHEN** il Tutor ha registrato due incontri, l'ultimo ieri
- **THEN** in «I miei tutoraggi» il tutoraggio ha come ultimo incontro ieri e 2 incontri
