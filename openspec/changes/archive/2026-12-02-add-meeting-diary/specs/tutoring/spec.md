## ADDED Requirements

### Requirement: Diario degli incontri
Il Tutor del tutoraggio SHALL registrare gli incontri con il beneficiario finché il tutoraggio è aperto: data, tipologia
e note, tutte obbligatorie. La data MUST NOT essere futura, in ora italiana; la tipologia MUST essere tra quelle attive
del progetto del tutoraggio o «Pregresso». Un incontro SHALL potersi correggere finché il tutoraggio è aperto e MUST NOT
potersi cancellare. Le note SHALL vederle solo il Tutor del tutoraggio e il Coordinatore del progetto; gli altri Tutor
del progetto SHALL vedere date e tipologie; gli altri utenti MUST NOT vedere il diario. L'aggiunta e la correzione
SHALL essere nell'audit del beneficiario senza il testo delle note. In «I miei tutoraggi» SHALL comparire la data
dell'ultimo incontro e il numero di incontri.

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
- **WHEN** un Tutor di un altro progetto, un operatore del Call Center o l'ADMIN chiede il diario
- **THEN** la risposta è `404` per il Tutor e `403` per gli altri, e nella scheda non c'è il diario

#### Scenario: Ultimo incontro nei miei tutoraggi
- **WHEN** il Tutor ha registrato due incontri, l'ultimo ieri
- **THEN** in «I miei tutoraggi» il tutoraggio ha come ultimo incontro ieri e 2 incontri
