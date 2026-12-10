## Context

Con US-1413 la presa in carico (`tutoring` nel codice) vale in tutti i progetti, con l'ente obbligatorio, e una
segnalazione inviata dal Tutor della presa in carico aperta nello stesso progetto nasce già collegata (US-1407). Fino a
oggi però il Tutor poteva segnalare anche un beneficiario solo registrato da lui, scegliendo il progetto, e correggerlo
dopo l'invio; il proprietario della scheda (chi l'ha registrata) la modificava quando nessuno lo aveva in carico.

Il PO ha deciso il 09/12 che la presa in carico è il fondamento delle segnalazioni e il 10/12 che: il progetto non si
cambia; i beneficiari registrati ma non in carico restano in «I miei beneficiari» in sola lettura; lo spostamento tra
Tutor sposta anche la presa in carico; le segnalazioni aperte di oggi ricevono una presa in carico (V70).

## Goals / Non-Goals

**Goals:**
- Una segnalazione, normale o dalla bacheca, nasce solo dalla presa in carico del Tutor, nel suo progetto, collegata.
- Il progetto della segnalazione non si corregge più; la mansione sì.
- La scheda, il CV, ente e case manager li modifica solo il Tutor che ha in carico il beneficiario.
- Le segnalazioni aperte di oggi (e quelle demo) hanno la loro presa in carico.

**Non-Goals:**
- La presa in carico nel censimento (US-208).
- Togliere `owner_tutor_id`: resta per la visibilità («I miei beneficiari») e per l'anonimizzazione.
- Cambiare il progetto della presa in carico.

## Decisions

1. **Controllo nel servizio, non nel database.** `TicketServiceImpl.submit` e `submitSpecial` cercano la presa in carico
aperta del Tutor (`TutoringRules.inChargeOf`) e la collegano alla segnalazione; il progetto della richiesta deve essere
quello della presa in carico (`chargeProject`). Un vincolo del database (segnalazione aperta ⇒ presa in carico) non
regge le segnalazioni chiuse e quelle collegate a una presa in carico chiusa (Q16), quindi resta nel servizio. L'ordine
dei controlli tiene i messaggi di prima: beneficiario non valido (senza rivelare se esiste), in carico a un altro Tutor,
poi «Prima prendilo in carico, poi inserisci la segnalazione». 2. **`projectId` resta nell'API.** Il client lo manda
ancora (il modulo lo prende dalla presa in carico) e il server lo confronta: un client vecchio o una pagina aperta da
prima riceve un errore sul campo invece di una segnalazione in un progetto diverso. Nella candidatura a un annuncio
riservato il progetto è quello dell'annuncio, e il beneficiario in carico in un altro progetto è rifiutato sul campo
`beneficiaryId`. 3. **Correzione del progetto rifiutata, campo `canCorrectProject` sempre falso.** Il modulo di
correzione corregge già la sola mansione quando `canCorrectProject` è falso (segnalazione riaperta): basta tenerlo
falso, con un testo che dice che il progetto non si cambia. Il ramo del progetto nel modulo resta per compatibilità e si
toglierà con il campo. 4. **`inChargeProject` nell'elenco del Tutor.** `GET /beneficiaries` restituisce per ogni
beneficiario il progetto in cui chi chiede lo ha in carico: il modulo deriva il progetto senza una chiamata in più,
spiega perché un beneficiario non si sceglie e «I miei beneficiari» mostra la colonna «Presa in carico». 5. **Modifica
solo al Tutor della presa in carico.** `canEdit` = Tutor della presa in carico aperta; il controllo «anonimizzato» viene
prima dei diritti, così chi apre un anonimizzato legge il motivo vero. L'anonimizzazione resta decisione del
proprietario o dell'ADMIN (US-1303), fuori da questa storia (confermato dal PO il 10/12). 6. **Spostamento (US-111).**
`TicketTransferServiceImpl` passa al nuovo Tutor la presa in carico aperta collegata alla segnalazione, se è del Tutor
di prima (`Tutoring.transferTo`), e lo registra nell'audit del beneficiario (`tutoringTutorId`). 7. **V70 solo dati, id
riusato.** Per le segnalazioni aperte senza presa in carico: collegamento a quella del loro Tutor nello stesso progetto;
altrimenti, se nessuno ha in carico il beneficiario, una presa in carico nuova con id = id della segnalazione (TSID già
univoco, come V18), avvio = giorno della segnalazione in ora italiana, diario se il progetto ha il tutoraggio. Gli altri
casi (in carico a un altro Tutor o in un altro progetto) restano come sono: le regole valgono per le segnalazioni nuove.
Gli script del seed girano dopo le migrazioni: `R__seed_09_taking_charge` applica la stessa regola ai dati demo.

## Risks / Trade-offs

- [Beneficiari senza codice fiscale (prima di US-207) e non in carico: nessuno li modifica e la presa in carico vuole il
  codice fiscale] → in produzione (pre-produzione) i dati si azzerano con US-1313; deciso dal PO il 10/12: con US-208
  il codice fiscale mancante si chiede nella finestra «Prendi in carico», come l'ente.
- [Un Tutor con una pagina del modulo aperta da prima del rilascio manda il progetto scelto] → il server risponde con
  l'errore sul campo del progetto, nessuna segnalazione sbagliata.
- [Le segnalazioni aperte in carico a un altro Tutor restano senza collegamento] → sono casi di prova; le regole nuove
  valgono dalla prossima segnalazione.

## Migration Plan

V70 gira al rilascio, prima dell'avvio dell'applicazione; non cambia lo schema e non va annullata (pre-produzione). Il
test `TicketTakingChargeMigrationIT` porta il database a V69, inserisce i tre casi e controlla il risultato di V70.
