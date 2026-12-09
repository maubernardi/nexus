## 1. Backend

- [x] 1.1 V68: `ticket.tutoring_id` con `fk_ticket_tutoring` (stesso beneficiario e stesso progetto) e
      `uq_tutoring_beneficiary_project` (verifica: `DomainConstraintsIT`)
- [x] 1.2 Collegamento all'invio, normale e dalla bacheca, all'avvio e alla correzione del progetto; audit (verifica:
      `TutoringTicketIT`)
- [x] 1.3 Il Tutor del tutoraggio aperto segnala il beneficiario; un altro Tutor no, con l'avviso dell'avvio (Q21)
      (verifica: `TutoringTicketIT`, `TicketResourceIT`, `SpecialTicketIT`)
- [x] 1.4 Segnalazioni collegate e invio nel tutoraggio della scheda; tutoraggio nel dettaglio; `blockingTutoring`
      nell'elenco del Tutor (verifica: `TutoringTicketIT`)

## 2. Frontend

- [x] 2.1 «Inserisci una segnalazione» e «Segnalazione collegata» nella sezione «Tutoraggio» (verifica: test con axe)
- [x] 2.2 Il parametro `progetto` della nuova segnalazione; i beneficiari in tutoraggio con un altro Tutor non si
      scelgono, anche nella candidatura (verifica: test)
- [x] 2.3 «Tutoraggio collegato» nel dettaglio della segnalazione (verifica: test con axe)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-59 in `docs/test/collaudo.md`, con i nomi dello schermo (A57)
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
