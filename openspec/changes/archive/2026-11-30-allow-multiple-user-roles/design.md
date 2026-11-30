## Context

Il token di Keycloak porta già tutti i ruoli del realm e la sicurezza li trasforma tutti in authority: le API con
`hasRole`/`hasAnyRole` funzionano già con più ruoli. Il ruolo singolo sta in `app_user.role`, nel servizio degli utenti,
nell'allineamento a Keycloak e in alcune pagine del frontend che scelgono tra «Tutor» e «Call Center».

## Decisions

- **Array nella riga dell'utente** (`roles varchar(20)[]`), come `beneficiary.license_types`, invece di una tabella a
  parte: l'utente si legge spessissimo (a ogni richiesta e in quasi ogni pagina) e con l'array i ruoli arrivano con la
  riga, senza query in più. Il vincolo `ck_app_user_roles` impone da 1 a 3 ruoli distinti tra quelli noti, senza
  funzioni: `cardinality(roles)` uguale al numero dei ruoli noti presenti.
- **Ordine fisso** `TUTOR, CALL_CENTER, ADMIN` nell'array, nel DTO e nell'audit: due insiemi uguali sono uguali anche
  scritti.
- **Keycloak**: `setRoles` aggiunge i ruoli NEXUS che mancano e toglie quelli in più, lasciando gli altri ruoli del
  realm; se la rimozione non riesce ritira quelli appena aggiunti (o tutto o niente, come oggi).
- **Il proprio ruolo**: l'Admin può cambiarsi i ruoli tranne Admin. Le sessioni si chiudono solo per gli altri: per sé i
  ruoli nuovi valgono dal prossimo accesso, e il token vecchio non riporta indietro NEXUS (è più vecchio della modifica).
- **Almeno un Admin attivo**: segue dalle regole sul proprio utente (chi cambia i ruoli è sempre un Admin attivo), e il
  servizio lo controlla comunque prima di togliere Admin o di disattivare.
- **Frontend**: le pagine che oggi distinguono «solo Tutor» da «Call Center» usano due domande separate, «è Tutor?» e «vede
  tutto?» (Operatore o Admin). La Home unisce le viste; la bacheca di gestione, per chi è anche Tutor, offre la
  candidatura; il menu toglie i doppioni (stesso indirizzo) e distingue le due voci «Beneficiari».
- **Intestazione**: con più di 5 voci in riga (sottomenu «Amministrazione» compreso) il menu non ci sta accanto a
  notifiche, tema e utente: resta a tendina anche sullo schermo largo. Misurato a 1366 px il 30/11: sconfinava già il
  Tutor coordinatore (6 voci). Con più ruoli, accanto al nome, i ruoli in forma breve («Tutor · Operatore»).

## Risks / Trade-offs

- Il cambio dell'API dei ruoli (`roles` al posto di `role`) è incompatibile: frontend e backend vanno insieme nello
  stesso deploy, come sempre.
