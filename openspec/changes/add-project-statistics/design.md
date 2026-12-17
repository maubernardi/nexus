## Context

`ProjectReportServiceImpl` compone tre `ReportSheet` e `ProjectReportWorkbook` li scrive. Ogni riga ha un solo numero
intero. Le statistiche riguardano dati già in NEXUS: la scheda del beneficiario, le prese in carico, le segnalazioni con
il loro storico, le schede dei tirocini e i report di restituzione.

## Goals / Non-Goals

**Goals:**
- Undici fogli in più, con le regole confermate dal PO il 17/12, senza toccare l'API.
- Numeri coerenti tra i fogli: ogni foglio sulle persone ha lo stesso totale.

**Non-Goals:**
- Incroci, grafici, soglie per i numeri piccoli, dati storici della persona.

## Decisions

### Quali persone
Le persone con una presa in carico sul progetto aperta almeno un giorno nel periodo: `started_at <= X` e `closed_at`
nullo o `>= Dal` (PO, 17/12). Senza «Dal» sono tutte quelle prese in carico fino a X. Il giorno della chiusura conta,
come nei «Beneficiari attivi»: con «Dal» uguale alla data i due numeri coincidono. Alternativa proposta e scartata dal
PO: contare solo chi è stato preso in carico nel periodo.

### Una lettura sola per otto fogli
`TutoringRepository.findPeopleInCharge` restituisce una riga per persona con le sole caratteristiche (sesso, anno e data
di nascita, nazionalità, zona, patente, mezzo, L. 68/99, titolo di studio, ente): mai nomi, codici o identificativi. I
conteggi si fanno in Java. Otto query `group by` ripeterebbero la stessa condizione sulle persone, e basterebbe
cambiarne una per avere totali diversi.

### Come si conta

| Foglio | Regola |
|---|---|
| Fasce d'età | età compiuta alla data con la data di nascita; se c'è solo l'anno, anno della data meno anno di nascita |
| Mansioni richieste | segnalazioni create nel periodo con una mansione del catalogo, quella di oggi |
| Esiti, prese in carico | `closed_at` nel periodo, per esito |
| Esiti, tirocini | report di restituzione con la fine effettiva nel periodo, per assunzione |
| Tempi, proposta | primo passaggio a «Proposta all'azienda» nel periodo, meno il giorno della segnalazione |
| Tempi, tirocinio | inizio del tirocinio nel periodo, meno il giorno della segnalazione |

- **L'età** con il solo anno può essere di un anno in più per chi non ha ancora compiuto gli anni. Il foglio riporta la regola.
- **Le mansioni**: il testo libero c'è solo finché la segnalazione è «In attesa di approvazione». Quando il Call Center
  approva o sceglie un'altra voce, resta solo la mansione del catalogo. Basta quindi `requested_job_category_id` non
  nullo, e il testo libero, che può contenere dati personali, non arriva mai nel file.
- **La fine effettiva e l'inizio** seguono le regole dei «Tirocini attivi» di US-1411, con gli stessi ripieghi per i
  dati vecchi.
- **I tempi** sono giorni di calendario, secondo l'ora italiana. Si contano sulle segnalazioni di tutto il progetto,
  anche inserite prima di «Dal». Un tirocinio iniziato prima della segnalazione (registrato in ritardo) vale 0 giorni.
- **Esiti e mansioni contano fatti**, non persone: chi è stato preso in carico due volte può avere due esiti.

### Le voci
Gli elenchi chiusi (sesso, età, titolo di studio, sì/no, esiti) riportano sempre tutte le voci, anche con zero, così i
file di periodi diversi si confrontano riga per riga. Gli elenchi aperti (nazionalità, zone, enti, mansioni) riportano
solo le voci presenti, dalla più frequente, e «Non indicato» in fondo. Zone, enti e mansioni si raggruppano per nome:
una voce disattivata e una attiva con lo stesso nome sono la stessa riga. I Paesi e i titoli di studio hanno i nomi
italiani dei documenti (`ItalianNames`).

### Le colonne
`ReportSheet` dichiara le sue colonne (`Column`: intestazione e formato) e ogni riga ha un valore per colonna, anche
vuoto. Percentuali e medie sono numeri con il loro formato (`0,0%`, `0,0`), non testo. La percentuale su un totale zero
e la media di nessuna segnalazione restano vuote: uno zero direbbe una cosa falsa.

Il nome di un foglio Excel non ammette «/»: il foglio della L. 68/99 si chiama «Legge 68 del 1999». Per il mezzo proprio
si usa il nome della scheda, «veicolo proprio».

### La pagina
Con quattordici fogli l'elenco di uno per uno sarebbe lungo: i tre di US-1411 restano come sono, gli otto sulle persone
hanno una voce sola, «Statistiche sui beneficiari», che li nomina e dà la regola comune.

## Risks / Trade-offs

- [Con pochissime persone un numero può far capire di chi si parla, anche per la L. 68/99] → decisione del PO (17/12):
  i numeri si riportano sempre. Niente incroci tra temi; la pagina non promette più che i dati non riconoscano nessuno.
- [Chi è anonimizzato perde l'ente e la data di nascita] → l'ente diventa «Non indicato» e l'età torna a contarsi
  dall'anno: un report rifatto dopo l'anonimizzazione può cambiare di poco.
- [Un dato corretto dopo cambia un report passato] → come in US-1411: valgono i dati registrati oggi.
