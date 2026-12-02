## Why

Storia **US-119** (Sprint 22), dalla raccolta dello Sprint 20 (PO, 30/11). Con i ruoli sommati (US-117) una persona può
essere insieme Tutor e Operatore: il solo nome nell'audit non basta più a capire con quale ruolo ha agito.

## What Changes

- **Ruolo nell'audit**: ogni evento nuovo registra i ruoli con cui l'azione è stata autorizzata, cioè i ruoli
  dell'utente ammessi dall'endpoint. Se l'azione è permessa a più ruoli dell'utente, li registra tutti.
  - Vale per il registro di audit, per lo storico delle aziende e per le esclusioni delle aziende (messe e tolte).
  - Le azioni senza utente (controlli notturni, importazione) restano senza ruolo.
- **Cronologia della segnalazione** e **storico dell'azienda**: il ruolo accanto al nome, «Mario Rossi (Operatore)»;
  con più ruoli, «Mario Rossi (Tutor, Operatore)».
- **Eventi già registrati**: restano come sono, senza ruolo.

## Capabilities

### New Capabilities
<!-- nessuna -->

### Modified Capabilities
- `audit-log`: il registro registra anche i ruoli dell'autore.
- `ticket-detail`: la cronologia mostra il ruolo accanto al nome.
- `company-audit-trail`: lo storico mostra il ruolo accanto al nome.

## Non-goals

- Ricostruire il ruolo degli eventi già registrati.
- Mostrare il ruolo nelle note delle aziende e nell'elenco delle esclusioni della segnalazione.

## Impact

- **Database**: migrazione **V63**, colonna `actor_roles` (elenco di ruoli, facoltativo) in `audit_event`,
  `company_audit_event`, `ticket_company_blacklist` e `removed_company_exclusion` (qui anche `excluded_by_roles`), con
  vincoli `ck_*_actor_roles`.
- **Backend**: i ruoli si ricavano dal `@PreAuthorize` dell'endpoint della richiesta e dai ruoli dell'utente; si
  scrivono al salvataggio dell'evento. `authorRoles` in `TicketEventDTO` e negli eventi di `CompanyHistoryDTO`.
- **Frontend**: ruolo accanto al nome nella cronologia della segnalazione e nello storico dell'azienda.
- **Collaudo**: prove T-51 sul PC del PO prima del merge (EN-11).
