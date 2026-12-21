## ADDED Requirements

### Requirement: Spostamento della presa in carico tra Tutor
L'ADMIN, in ogni progetto, e il Coordinatore, nei progetti che coordina, SHALL poter spostare dalla scheda del
beneficiario la sua presa in carico aperta a un altro Tutor attivo assegnato allo stesso progetto, il Coordinatore anche
a sé, con la data dello spostamento: oggi se non si cambia, MUST NOT essere futura né precedere l'avvio o l'ultimo
incontro del diario. La presa in carico SHALL chiudersi con l'esito «Spostato a un altro Tutor» in quella data e una
nuova SHALL partire sul nuovo Tutor dalla stessa data, nello stesso progetto, con il diario se ce l'aveva quella di
prima; vale anche senza diario. Le segnalazioni aperte collegate SHALL passare al nuovo Tutor e collegarsi alla nuova
presa in carico, con le tracce dello spostamento delle segnalazioni. Lo spostamento SHALL essere registrato nell'audit
del beneficiario con la presa in carico vecchia e nuova, i due Tutor e la data, e il nuovo Tutor SHALL ricevere un
avviso. Gli altri utenti, compreso il Tutor della presa in carico che non coordina il progetto, MUST NOT spostarla.

#### Scenario: Spostamento dalla scheda
- **WHEN** Lucia Verdi, Coordinatrice di GOL, sposta a Paolo Bianchi la presa in carico di Mario Rossi in GOL con la
  data di ieri
- **THEN** la presa in carico di Mario Rossi è chiusa ieri con «Spostato a un altro Tutor», Paolo Bianchi ha in carico
  il beneficiario da ieri, lo storico della scheda mostra la presa in carico di Mario Rossi, l'audit registra
  `TUTORING_TRANSFERRED` e Paolo Bianchi riceve l'avviso

#### Scenario: Con la segnalazione aperta
- **WHEN** il beneficiario ha una segnalazione aperta collegata alla presa in carico spostata
- **THEN** la segnalazione è di Paolo Bianchi, collegata alla nuova presa in carico, e la sua cronologia mostra «Passata
  a un altro Tutor»; le segnalazioni chiuse restano collegate alla presa in carico di prima

#### Scenario: Senza diario
- **WHEN** l'ADMIN sposta una presa in carico in un progetto con il tutoraggio spento
- **THEN** la presa in carico si chiude e riparte sul nuovo Tutor allo stesso modo, senza diario

#### Scenario: Data non valida
- **WHEN** chi sposta sceglie la data di domani, o una data prima dell'avvio o dell'ultimo incontro
- **THEN** la richiesta è rifiutata con l'errore sulla data e nulla cambia

#### Scenario: Tutor non valido
- **WHEN** il Tutor scelto è disattivato, non è assegnato al progetto o è già quello della presa in carico
- **THEN** la richiesta è rifiutata con l'errore sul Tutor e nulla cambia

#### Scenario: Chi non può spostare
- **WHEN** il Tutor della presa in carico che non coordina il progetto, un collega di GOL, il Coordinatore di un altro
  progetto o un operatore del Call Center prova a spostarla
- **THEN** la risposta è `403`, nulla cambia e nella scheda non c'è «Sposta a un altro Tutor»

#### Scenario: Presa in carico chiusa
- **WHEN** si prova a spostare una presa in carico già chiusa
- **THEN** la risposta è `409` e nulla cambia

## MODIFIED Requirements

### Requirement: Diario degli incontri
Il Tutor della presa in carico SHALL registrare gli incontri con il beneficiario finché la presa in carico è aperta, se
ha il diario (nei progetti con il tutoraggio, US-1413): data, tipologia e note, tutte obbligatorie. Senza il diario la
registrazione MUST essere rifiutata e il diario MUST NOT comparire. La data MUST NOT essere futura, in ora italiana; la
tipologia MUST essere tra quelle attive del progetto della presa in carico o «Pregresso». Un incontro SHALL potersi
correggere finché la presa in carico è aperta e MUST NOT potersi cancellare. Le note SHALL vederle solo il Tutor della
presa in carico, il Coordinatore del progetto e il Tutor di una presa in carico nata da quella per spostamento, anche a
catena (US-1409); gli altri Tutor del progetto SHALL vedere date e tipologie; gli altri
utenti MUST NOT vedere il diario, tranne quello di una presa in carico chiusa: date e tipologie SHALL vederle anche i
Tutor che vedono la scheda del beneficiario, di qualsiasi progetto. L'aggiunta e la correzione SHALL essere nell'audit
del beneficiario senza il testo delle note. In «I miei beneficiari in carico» SHALL comparire la data dell'ultimo
incontro e il numero di incontri; per una presa in carico senza diario, «Senza diario».

#### Scenario: Registrazione
- **WHEN** Mario Rossi registra nella sua presa in carico in GOL, con il tutoraggio, un incontro di ieri, tipologia A3,
  con le note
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
- **WHEN** la presa in carico è chiusa
- **THEN** il diario si legge ma non si aggiunge né si corregge nulla

#### Scenario: Colleghi e Coordinatore
- **WHEN** Lucia Verdi, Tutor di GOL, apre il diario della presa in carico di Mario Rossi in GOL
- **THEN** vede date e tipologie senza le note; se coordina GOL vede anche le note, senza poter scrivere

#### Scenario: Chi non è del progetto
- **WHEN** un Tutor di un altro progetto, un operatore del Call Center o l'ADMIN chiede il diario di una presa in carico
  aperta
- **THEN** la risposta è `404` per il Tutor e `403` per gli altri, e nella scheda non c'è il diario

#### Scenario: Tutoraggio chiuso di un altro progetto
- **WHEN** Mario Rossi, che segue ora in GOL un beneficiario seguito prima da Lucia Verdi in POLIS, apre il diario di
  quella presa in carico chiusa
- **THEN** vede date e tipologie degli incontri e il nome di Lucia Verdi, senza le note e senza poter scrivere

#### Scenario: Ultimo incontro nei miei tutoraggi
- **WHEN** il Tutor ha registrato due incontri, l'ultimo ieri
- **THEN** in «I miei beneficiari in carico» la presa in carico ha come ultimo incontro ieri e 2 incontri

#### Scenario: Presa in carico senza diario
- **WHEN** Mario Rossi ha in carico un beneficiario in un progetto con il tutoraggio spento e prova a registrare un
  incontro
- **THEN** la richiesta è rifiutata con `409`, la scheda non ha il diario né «Registra un incontro», e in «I miei
  beneficiari in carico» la riga dice «Senza diario»; quando l'ADMIN accende il tutoraggio del progetto, la stessa presa
  in carico ha il diario e l'incontro si registra

#### Scenario: Il nuovo Tutor dopo lo spostamento
- **WHEN** la presa in carico di Mario Rossi in GOL è stata spostata a Lucia Verdi, e Lucia Verdi apre il diario di
  quella chiusa
- **THEN** vede date, tipologie e note degli incontri di Mario Rossi, senza poterli correggere; nel diario della sua
  nuova presa in carico scrive lei

### Requirement: Chiusura del tutoraggio
Il Tutor della presa in carico o il Coordinatore del progetto SHALL poter chiudere una presa in carico aperta con un
esito obbligatorio, uguale per tutti i progetti: Concluso, Abbandono, Inserito al lavoro (l'esito «Spostato a un altro
Tutor» lo mette solo lo spostamento e MUST NOT potersi scegliere), e con la data di chiusura
scelta da chi chiude, che MUST NOT essere futura né precedere l'avvio o l'ultimo incontro del diario. Gli altri utenti
MUST NOT poterla chiudere. Una presa in carico chiusa MUST NOT riaprirsi né richiudersi; il suo diario MUST NOT
cambiare. Dopo la chiusura la scheda MUST NOT essere modificabile da nessuno finché un Tutor non riprende in carico il
beneficiario (US-1414), e il beneficiario SHALL potersi prendere in carico di nuovo. La chiusura SHALL essere possibile
anche con una segnalazione aperta e SHALL essere registrata nell'audit del beneficiario con l'esito. Il database MUST
avere l'esito se e solo se la presa in carico è chiusa.

#### Scenario: Chiusura del Tutor
- **WHEN** Mario Rossi chiude la sua presa in carico con l'esito «Inserito al lavoro»
- **THEN** la presa in carico è chiusa con l'esito, l'audit registra `TUTORING_CLOSED`, il beneficiario esce da «I miei
  beneficiari in carico» e la scheda non ha più «Modifica»; un Tutor può prenderlo di nuovo in carico

#### Scenario: Data di chiusura
- **WHEN** il Tutor chiude con la data di domani, o con una data prima dell'avvio o dell'ultimo incontro
- **THEN** la richiesta è rifiutata con l'errore sulla data; con il giorno dell'ultimo incontro la presa in carico è
  chiusa in quella data

#### Scenario: Chiusura del Coordinatore
- **WHEN** Lucia Verdi, Coordinatrice di GOL, chiude la presa in carico di Mario Rossi in GOL con l'esito «Abbandono»
- **THEN** la presa in carico è chiusa con l'esito «Abbandono»

#### Scenario: Chi non può chiudere
- **WHEN** un collega di GOL che non coordina, un operatore del Call Center o l'ADMIN prova a chiudere la presa in
  carico
- **THEN** la risposta è `403`, la presa in carico resta aperta e nella scheda non c'è «Chiudi la presa in carico»

#### Scenario: Esito mancante o tutoraggio già chiuso
- **WHEN** il Tutor chiude senza esito, o chiude una presa in carico già chiusa
- **THEN** la richiesta è rifiutata: senza esito con l'errore sul campo, già chiusa con `409`

#### Scenario: Con una segnalazione aperta
- **WHEN** il Tutor chiude la presa in carico di un beneficiario con una sua segnalazione aperta
- **THEN** la presa in carico è chiusa e la segnalazione resta aperta

#### Scenario: L'esito dello spostamento non si sceglie
- **WHEN** il Tutor chiude la presa in carico con l'esito «Spostato a un altro Tutor»
- **THEN** la richiesta è rifiutata con l'errore sull'esito, e la finestra di chiusura non lo propone
