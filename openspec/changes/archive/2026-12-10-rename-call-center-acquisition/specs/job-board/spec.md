## MODIFIED Requirements

### Requirement: Rilancio in bacheca dopo un appuntamento fallito
Registrando un appuntamento fallito, il Tutor della segnalazione SHALL poter chiedere il rilancio della mansione in
bacheca. Il sistema SHALL creare nella stessa operazione una bozza di annuncio con la mansione appena liberata,
riservata al progetto della segnalazione e collegata a essa, e SHALL notificare l'operatore che ha acquisito la
segnalazione. Pubblicarla resta una scelta del Call Center. La bozza MUST NOT essere visibile ai Tutor finché non è
pubblicata.

#### Scenario: Rilancio chiesto
- **WHEN** il Tutor registra l'appuntamento fallito spuntando "Chiedi il rilancio della mansione in bacheca"
- **THEN** nasce la bozza #N riservata al progetto della segnalazione, l'operatore riceve la notifica e la
  cronologia riporta "rilancio in bacheca richiesto"

#### Scenario: Link alla bozza
- **WHEN** l'operatore apre la segnalazione
- **THEN** la sezione "Rilancio in bacheca" porta alla scheda dell'annuncio #N; il Tutor vede solo numero e stato

#### Scenario: Senza rilancio
- **WHEN** il Tutor registra l'appuntamento fallito senza spuntare la casella
- **THEN** non nasce nessun annuncio

### Requirement: Approvazione della corsia veloce
Il Call Center e l'ADMIN SHALL poter approvare la corsia veloce di una segnalazione speciale acquisita. In
un'unica operazione la segnalazione passa a `PROPOSTA_AZIENDA` con la mansione dell'annuncio, la mansione si blocca,
l'annuncio si archivia e il Tutor riceve la notifica della proposta. La corsia veloce è consumata, il tipo SPECIAL
resta. Finché la corsia veloce aspetta la decisione, la segnalazione MUST NOT essere abbinata a un'altra mansione.

#### Scenario: Approvazione
- **WHEN** l'operatore che ha acquisito la segnalazione speciale approva la corsia veloce e conferma
- **THEN** la segnalazione è una proposta all'azienda dell'annuncio, la mansione è bloccata, l'annuncio è archiviato
  e il Tutor riceve la notifica

#### Scenario: Mansione non più disponibile
- **WHEN** la mansione dell'annuncio è stata ritirata o bloccata, oppure l'annuncio non è più in bacheca
- **THEN** l'approvazione è rifiutata con il motivo e nulla cambia

#### Scenario: Abbinamento con la corsia veloce in attesa
- **WHEN** l'operatore prova ad abbinare un'altra mansione prima di decidere sulla corsia veloce
- **THEN** l'abbinamento è rifiutato: prima si decide sulla corsia veloce

### Requirement: Rifiuto della corsia veloce
Il Call Center e l'ADMIN SHALL poter rifiutare, con un motivo obbligatorio, la corsia veloce di una segnalazione
speciale acquisita. La segnalazione resta SPECIAL e in lavorazione, senza corsia veloce, e si lavora come le altre;
l'annuncio resta pubblicato e torna candidabile; il Tutor riceve la notifica e il motivo è in cronologia.

#### Scenario: Rifiuto
- **WHEN** l'operatore rifiuta la corsia veloce scrivendo il motivo
- **THEN** la segnalazione continua in lavorazione normale, l'annuncio #N torna candidabile e il Tutor è avvisato

#### Scenario: Motivo mancante
- **WHEN** l'operatore conferma il rifiuto senza motivo
- **THEN** il motivo è segnalato come obbligatorio e nulla cambia
