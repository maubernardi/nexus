## Context

Dopo US-208 la zona di residenza può mancare; il mezzo di trasporto abituale era facoltativo da sempre (`null` nel
database, assenti nelle API). La segnalazione nasce in due punti del backend, `TicketServiceImpl.submit` (normale) e
`submitSpecial` (dalla bacheca), e nel frontend da due moduli, `TicketForm` e `CandidaturePage`, che scelgono il
beneficiario dall'elenco del Tutor (`BeneficiarySummaryDTO`, con `inChargeProject` solo lì). Le regole su chi si può
segnalare stanno nel frontend in `lib/reportableBeneficiaries.ts`. L'elenco dei dati per l'inclusione sta in
`InternshipTypeRules.inclusionMissing`, usato dalla segnalazione e dalla scheda del tirocinio. Motivazione e ambito:
vedi proposal.md.

## Goals / Non-Goals

**Goals:**
- Una sola regola per i dati della segnalazione, nel backend, usata dal controllo e dall'elenco del Tutor: il frontend
  non la ricalcola.
- Lo stesso avviso, con gli stessi testi, nei due moduli.

**Non-Goals:**
- Nessuna migrazione: i dati mancanti li completa il Tutor dalla scheda, quando inserisce la segnalazione.
- Nessun cambiamento alla scheda del beneficiario: i dati si completano con la modifica che c'è.

## Decisions

1. **`ReferralDataRules` nel package `services`** (come `TutoringRules`, `InternshipTypeRules`): `missing(Beneficiary)`
   restituisce i codici nell'ordine del modulo (`residenceZone`, `transportMode`) e `requireComplete(Beneficiary)`
   lancia `FieldValidationException` su `beneficiaryId` con i nomi italiani («Per inserire la segnalazione completa
   nella scheda del beneficiario: la zona di residenza, il mezzo di trasporto abituale»). Un elenco di codici, non due
   controlli sparsi, perché il PO può cambiare i dati richiesti (è già successo il 13/12).
   *Alternativa scartata*: calcolare i mancanti nel frontend dai campi del beneficiario. Il riassunto dell'elenco non
   li ha, e la regola sarebbe in due posti.
2. **Ordine dei controlli**: in `submit` e `submitSpecial` dopo i controlli su chi si segnala (in carico, segnalazione
   aperta) e prima di bloccare l'annuncio o creare il ticket. Così una candidatura rifiutata non blocca l'annuncio, e
   chi non è segnalabile per altri motivi riceve quel messaggio, non l'elenco dei dati.
3. **`BeneficiarySummaryDTO.referralMissing`**: lista di codici, solo nell'elenco del Tutor (dove c'è già
   `inChargeProject`), assente se vuota (l'API omette i `null` e le liste vuote si mandano come assenti, come gli
   altri campi del riassunto). Non serve nella scheda del beneficiario: lì i dati «Non indicato» si vedono già.
4. **Frontend, molecola `ReferralMissingNotice`**: riceve beneficiario e codici, mostra «Mancano: …» con i nomi da
   `it.ts` e il collegamento «Completa i dati nella scheda del beneficiario» a `/beneficiari/:id/modifica`. Ha un `id`
   che il `select` del beneficiario aggiunge al suo `aria-describedby`; è in una regione `role="status"` così la
   comparsa si annuncia. Il nome del collegamento è il testo visibile (WCAG 2.5.3).
5. **Invio bloccato nel modulo**: `validate` sul campo `beneficiaryId` restituisce «Completa i dati nella scheda del
   beneficiario» se il beneficiario scelto ha dati mancanti: l'errore va nel riepilogo come gli altri, il focus va lì
   e nessuna richiesta parte. `isReportable` resta com'è (il beneficiario si sceglie); `beneficiaryOption` aggiunge
   «dati da completare» quando la lista non è vuota.
6. **Inclusione**: `inclusionMissing` e `INCLUSION_LABELS` senza `careAgency`; nel frontend `INCLUSION_ITEMS` senza
   l'ente e via la voce `internship.inclusionItems.careAgency`. Il blocco dell'ente durante un tirocinio di inclusione
   aperto (US-206) resta: riguarda la modifica della scheda, non la scelta del tipo.

## Risks / Trade-offs

- [Un beneficiario cambia tra il caricamento del modulo e l'invio] → il server ricontrolla: l'errore sul campo arriva
  nel riepilogo come gli altri errori del server.
- [Beneficiari in carico senza ente dalle segnalazioni (V70) scelgono «Di inclusione»] → il tipo si sceglie senza
  ente; la modifica della scheda chiede l'ente dalla #282, e nei documenti l'ente mancante si completa a mano come gli
  altri dati.
- [Dopo aver completato la scheda il Tutor deve tornare alla segnalazione da solo] → accettato (proposal, non-goals):
  dalla scheda c'è «Inserisci una segnalazione».

- [Beneficiari registrati prima senza mezzo di trasporto abituale] → alla prima segnalazione il Tutor lo completa
  dalla scheda (la produzione è una pre-produzione da azzerare). I dati finti del seed lo hanno per tutti, così le
  altre prove del collaudo non cambiano.

## Migration Plan

Nessuna migrazione del database. Rilascio normale; per tornare indietro basta la release precedente.
