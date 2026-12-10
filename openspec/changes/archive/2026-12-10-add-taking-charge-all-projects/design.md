## Context

Il PO ha deciso il 09/12 che il tutoraggio diventa la presa in carico del beneficiario, in tutti i progetti (Q22), e il
10/12 che l'ente che lo ha in carico è obbligatorio per prenderlo in carico. Oggi il tutoraggio (US-1403 … US-1408)
esiste solo nei progetti con la funzionalità «Tutoraggio con diario» accesa (US-1401).

## Goals / Non-Goals

**Goals:** presa in carico in tutti i progetti, diario solo con il tutoraggio, ente obbligatorio, parole nuove.

**Non-Goals:** segnalazioni legate alla presa in carico (US-1414), censimento (US-208), rinomina nel codice.

## Decisions

- **Nel codice resta `tutoring`.** Entità, tabella, API (`/tutorings`) e nomi delle classi restano: `tutoring` vuol dire
  ormai «presa in carico del beneficiario». Rinominare tabella, API e circa cinquanta classi è un rischio senza valore
  per chi usa NEXUS; le parole contano nell'interfaccia, nei messaggi e nelle spec. Nelle spec i nomi dei requisiti e
  degli scenari restano quelli di prima, come vuole OpenSpec per le modifiche.
- **Il diario sta sulla presa in carico** (`tutoring.with_diary`, V69). Se dipendesse solo dalla funzionalità del
  progetto in quel momento, spegnendo il tutoraggio sparirebbe il diario delle prese in carico aperte, contro la regola
  di US-1401 («quelle già aperte proseguono fino alla fine»). Il diario c'è se il tutoraggio è acceso all'avvio; quando
  l'ADMIN lo accende dopo, un solo aggiornamento lo dà alle prese in carico aperte del progetto (PO, 10/12: «le
  funzionalità aggiunte valgono anche per il pregresso»), e l'audit del progetto dice quante; spegnendolo resta.
- **«Torna alla Home»** è un componente unico (`HomeBackLink`) sopra il titolo delle pagine-sezione: elenchi, pannelli
  e moduli di inserimento che si aprono dalla Home o dal menu. Le schede hanno già il loro ritorno (`PageHeader`).
- **L'ente si sceglie nella finestra della presa in carico**, solo se manca: chi prende in carico un beneficiario di un
  collega (US-1403) non può modificarne la scheda prima di averlo in carico. L'ente scelto entra nella scheda e
  nell'audit della presa in carico compare solo che è cambiato, come nelle modifiche della scheda (GDPR).
- **Chi modifica la scheda non cambia** in questa storia (Q14: il Tutor della presa in carico aperta, senza il
  proprietario). Togliere il proprietario è di US-1414, insieme alle segnalazioni.

## Risks / Trade-offs

- **Pre-produzione**: le prese in carico di oggi diventano prese in carico con il diario (V69, vero per tutte); i dati
  di prova si azzerano con US-1313.
- **«Tutoraggio» nelle spec non toccate**: in alcuni requisiti di altre capability resta la parola «tutoraggio»; ora
  vuol dire presa in carico. Lo scopo delle spec lo dice all'archiviazione.
