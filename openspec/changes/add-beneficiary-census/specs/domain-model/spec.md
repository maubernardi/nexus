## MODIFIED Requirements

### Requirement: Dati del beneficiario
Ogni beneficiario SHALL avere un tutor proprietario. Genere, nazionalità e cittadinanza (codici ISO 3166-1 alpha-2),
titolo di studio, mezzo di trasporto, tipi di patente e livello delle lingue (A1–C2 o madrelingua) MUST assumere solo
valori ammessi. Zona di residenza, possesso della patente, mezzo proprio e iscrizione alla L. 68/99 SHALL poter mancare
(US-208). Il possesso della patente MUST essere coerente con i tipi: con la patente almeno un tipo, senza patente o con
la patente non indicata nessun tipo. Con la data di nascita, l'anno di nascita MUST essere quello della data. Il numero
civico e il luogo di nascita, se ci sono, MUST NOT essere vuoti. Ogni lingua compare al massimo una volta per
beneficiario. Il beneficiario SHALL poter riferire un file di CV e registrare la data di un'eventuale anonimizzazione. I
vincoli SHALL essere anche nel database, con nomi espliciti.

#### Scenario: Patente incoerente
- **WHEN** si salva un beneficiario che dichiara la patente senza indicarne alcun tipo, oppure con la patente non
  indicata e un tipo
- **THEN** l'operazione viene rifiutata

#### Scenario: Livello linguistico non valido
- **WHEN** si registra una lingua con livello "B3"
- **THEN** l'operazione viene rifiutata

#### Scenario: Anno diverso dalla data di nascita
- **WHEN** si salva nel database un beneficiario nato il 10/12/1985 con l'anno 1990
- **THEN** il vincolo `ck_beneficiary_birth_year_date` rifiuta l'operazione
