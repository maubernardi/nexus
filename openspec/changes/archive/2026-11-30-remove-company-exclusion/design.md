## Context

Le esclusioni stanno in `ticket_company_blacklist`, con chiave (segnalazione, azienda): la query delle mansioni
compatibili e i controlli della proposta leggono quella tabella. Il PO vuole che un'esclusione tolta resti visibile,
con chi, quando e il motivo.

## Decisions

- **Tabella a parte per le esclusioni tolte** (`removed_company_exclusion`, in sola aggiunta). Togliere un'esclusione
  sposta la riga: la copia, con motivo, autore e istante dell'esclusione e il motivo della rimozione, va nella tabella
  nuova; la riga attiva si cancella nella stessa transazione. Così:
  - la chiave (segnalazione, azienda) resta valida e l'azienda si può escludere di nuovo;
  - la query delle compatibili e i controlli di oggi non cambiano;
  - lo storico delle rimozioni non si modifica né si cancella (trigger come `company_note`).
  Alternativa scartata: colonne «tolta il/da/motivo» in `ticket_company_blacklist`, che impedirebbero di escludere di
  nuovo la stessa azienda senza cambiare la chiave della tabella e tutte le query.
- **Concorrenza**: la riga attiva si legge con `PESSIMISTIC_WRITE`; se due operatori tolgono la stessa esclusione, il
  secondo non la trova più e riceve `409`.
- **Endpoint `POST …/exclusions/{companyId}/removal`** con il motivo nel corpo, invece di `DELETE` con un corpo.

## Risks / Trade-offs

- La cancellazione della riga attiva non è più un «non si cancella» letterale; il dato però resta, completo, nella
  tabella di sola aggiunta e nell'audit.
