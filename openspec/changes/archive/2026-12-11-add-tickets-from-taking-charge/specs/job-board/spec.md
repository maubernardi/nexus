## MODIFIED Requirements

### Requirement: Candidatura a un annuncio
Il Tutor SHALL poter candidare dalla bacheca un beneficiario che ha in carico, senza segnalazioni aperte, a un annuncio
pubblicato, aperto a tutti o riservato a un suo progetto (US-1414). Nasce una segnalazione speciale con la corsia
veloce, in lavorazione, collegata all'annuncio, alla presa in carico e con la tipologia della mansione. Il progetto è
quello della presa in carico: un annuncio riservato SHALL valere solo per il beneficiario in carico nel progetto
dell'annuncio, e per un annuncio aperto a tutti il progetto MUST NOT essere un altro. Un annuncio MUST NOT avere più di
una candidatura in valutazione: la prima lo blocca finché il Call Center non decide, e in bacheca l'annuncio mostra
«Candidatura in valutazione», senza il comando.

#### Scenario: Candidatura
- **WHEN** il Tutor sceglie "Candida un beneficiario" su un annuncio libero e invia la candidatura di un beneficiario
  che ha in carico in GOL
- **THEN** nasce la segnalazione speciale n. N in GOL, in cima alla coda del Call Center con la corsia veloce, e la
  cronologia riporta "Candidatura all'annuncio #M della bacheca"

#### Scenario: Annuncio bloccato
- **WHEN** un altro beneficiario è già candidato all'annuncio
- **THEN** in bacheca l'annuncio mostra «Candidatura in valutazione» e una nuova candidatura è rifiutata con il motivo

#### Scenario: Annuncio non visibile
- **WHEN** l'annuncio è una bozza o è riservato a un progetto del quale il Tutor non fa parte
- **THEN** per il Tutor l'annuncio non esiste

#### Scenario: Gestione
- **WHEN** l'operatore apre un annuncio bloccato
- **THEN** vede quale segnalazione lo blocca, con il link

#### Scenario: Annuncio riservato a un altro progetto della presa in carico
- **WHEN** il Tutor candida a un annuncio riservato a GOL un beneficiario che ha in carico in POLIS
- **THEN** la candidatura non si salva, l'errore sul beneficiario dice che l'annuncio è riservato a GOL e il
  beneficiario è in carico in POLIS; nel modulo il beneficiario risulta «in carico a te nel progetto POLIS», non
  selezionabile

#### Scenario: Beneficiario da prendere in carico
- **WHEN** il Tutor apre la candidatura e un beneficiario che ha registrato non è in carico
- **THEN** il beneficiario risulta «da prendere in carico», non selezionabile, e la candidatura con lui è rifiutata
