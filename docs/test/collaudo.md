# NEXUS — Prove di collaudo

Elenco delle prove manuali, passo per passo. Ogni prova ha una casella: segnala `[x]` quando
l'esito è quello atteso. Se qualcosa non va, lascia la casella vuota e scrivi una nota sotto la prova
(`> Nota: …`): la raccolgo nella review dello sprint.

Il documento si aggiorna a ogni storia consegnata: le prove nuove sono segnate con lo sprint in cui sono arrivate.

| | |
|---|---|
| **Ambiente** | dal 24/11: le storie nuove sul **PC del PO**, prima del merge (`infra/collaudo/collaudo.sh`, EN-11); dopo il deploy, un controllo veloce in produzione su https://portalenexus.it, senza dati finti. Fino al 24/11: la demo su https://portalenexus.it |
| **Versione in produzione** | `dae118d` (14/12/2026), su **PostgreSQL 19**, con i dati veri dal passaggio del 24/11 (US-1306): Sprint 1–24 e, dello Sprint 25, la partita IVA dal Registro Imprese (US-516, V72), importata il 14/12, e il testo degli enti in «Cataloghi» (T-66). Prima, dal 13/12, `d20839f`. Dello Sprint 24 la presa in carico: «acquisizione» per il Call Center (US-406), la presa in carico in tutti i progetti (US-1413, V69), le segnalazioni che partono dalla presa in carico (US-1414, V70), il censimento del beneficiario (US-208, V71), il focus sulla scheda e l'ente durante la presa in carico (T-64) e i dati per la segnalazione (US-209). Prima, dal 09/12, `9291066`, con lo Sprint 23 e il tutoraggio: avvio (US-1403, V64), I miei tutoraggi (US-1408), diario degli incontri (US-1404, V65), chiusura (US-1405, V66), storico nella scheda (US-1406), date di avvio e di chiusura (V67) e segnalazione collegata (US-1407, V68); il tutoraggio è spento in tutti i progetti finché l'ADMIN non lo accende. Prima, dal 02/12, `e6a3144`; dal 01/12, `81f28de`; dal 30/11, `dfe398e`, `0cd6ed1`, `5b6c2ce` e `8ca5674`; dal 27/11 tardo pomeriggio, `16789ed`, con Sprint 1–18; dello Sprint 19 la richiesta di contatto di un'azienda dal Tutor (US-507, V56) e i tentativi di contatto con l'esito (US-512, V57). Dello Sprint 18, affidabilità e interesse al progetto delle aziende (US-514, V52), tema a scelta con l'intestazione fissa delle schede (US-1312), zona dell'azienda e aziende per il Tutor (US-511, V53), valutazione dell'azienda alla fine del tirocinio (US-1104, V54), azienda «nave scuola» e ragione sociale in evidenza negli elenchi (US-515, V55). Prima ancora, dal 27/11 pomeriggio, `6aa35c3`; dal 26/11 notte, `119cb88`; dal 26/11 sera, `5095004`; dal 26/11 pomeriggio, `3a64364`; dal 26/11 mattina, `1603fcc`; dal 24/11, `8139e84` |
| **Ultimo aggiornamento** | 14/12/2026 (T-66 e T-67: il testo degli enti e la partita IVA dal Registro Imprese, riuscite sul collaudo del PC prima del merge; deploy `dae118d` e importazione in produzione); 13/12/2026 (T-60 … T-65: la presa in carico, il censimento e i dati per la segnalazione, riuscite sul collaudo del PC prima del merge; deploy `d20839f`); 09/12/2026 (T-53 … T-59: il tutoraggio, riuscite sul collaudo del PC prima del merge; deploy `9291066`); 27/11/2026 (T-41.1 … T-41.4: tentativi di contatto ed esito della richiesta, riuscite sul collaudo prima del merge; deploy `16789ed`; T-40.1 … T-40.4: richiesta di contatto di un'azienda dal Tutor, riuscite sul collaudo prima del merge; deploy `6aa35c3`); 26/11/2026 (T-39.1 … T-39.7: azienda «nave scuola», bollino ben visibile e ragione sociale in evidenza negli elenchi, riuscite sul collaudo prima del merge; deploy `119cb88`; T-38.1 … T-38.4: valutazione dell'azienda alla fine del tirocinio, riuscite sul collaudo prima del merge; deploy `5095004`; T-37.1 … T-37.4: zona dell'azienda, aziende per il Tutor e «Azzera i filtri», riuscite sul collaudo prima del merge; deploy `3a64364`; T-35.6 riuscita in produzione dopo il deploy `1603fcc`; T-36.1 … T-36.3: tema a scelta e intestazione fissa delle schede, riuscite sul collaudo del PC prima del merge; T-35.1 … T-35.5: affidabilità e interesse al progetto delle aziende, riuscite sul collaudo del PC prima del merge; T-35.6 in produzione dopo il deploy); 25/11/2026 (T-27.3 riuscita: backup della notte dopo il passaggio, US-1306 chiusa); 24/11/2026 (T-34.1 … T-34.4: correzione dei dati di un utente, riuscite sul collaudo del PC prima del merge; T-34.5 riuscita in produzione dopo il deploy `8139e84`; T-33.1 … T-33.3 riuscite il 24/11); 23/11/2026 (collaudo prima del passaggio finito dal PO il 23/11: T-24, T-25, T-28, T-29 e T-30.1 … T-30.3 riusciti; restano T-30.4, il backup della notte sulla 19, e dopo il passaggio T-26.3 e T-27; T-30.1 … T-30.4: aggiornamento a PostgreSQL 19, fatto il 23/11 sulla demo `47fe414`; T-30.3 corretta: le aziende si provano come `operatore.cc`; T-29.1 … T-29.3: testi dei messaggi, sulla demo `e8223da`; T-28.1 … T-28.3: avvisi di fine tirocinio; T-27.1 … T-27.3: dopo il passaggio in produzione; T-26.1 e T-26.2: backup e ripristino fatti insieme il 21/11, da spuntare; T-26.3: il controllo delle 9 del 22/11; T-25.1 … T-25.3 e T-25.5 da provare sulla demo; T-25.4 in locale, sul PC del PO; T-24.1 … T-24.6, T-23.1 … T-23.4 e T-22.1 … T-22.4 da provare) |

> **Dopo il passaggio in produzione** (24/11) il sito ha i dati veri e gli utenti demo (`tutor1`, `operatore.cc`, …)
> non ci sono più: le prove fino alla sezione 32 restano come storico. Le storie nuove si collaudano sul PC del PO, dal
> branch della PR, prima del merge (decisione del PO del 24/11, EN-11): le prove dicono «sul collaudo», cioè su
> http://localhost:8090. Gli indirizzi https://portalenexus.it nelle prove vecchie valgono, nel collaudo, come
> http://localhost:8090.

## Come prepararsi

- **Collaudo sul PC** (dal 24/11): lo avvio io con `infra/collaudo/collaudo.sh avvia <PR>` e ti scrivo che è pronto;
  puoi avviarlo anche tu con lo stesso comando (README, «Collaudo sul PC»). Riparte sempre dai dati finti.

  | Cosa | Dove |
  |---|---|
  | NEXUS | http://localhost:8090 |
  | Email inviate, in una casella finta: nessuna esce dal PC | http://localhost:8025 |
  | Password di tutti gli utenti qui sotto | `collaudo-nexus-2026` |

- **Utenti finti** (sulla demo, fino al 24/11, la password era quella della configurazione del server):

  | Utente | Ruolo | Progetti |
  |---|---|---|
  | `tutor1` | Tutor | GOL |
  | `tutor2` | Tutor | GOL e POLIS |
  | `operatore.cc` | Call Center | — (vede tutto) |
  | `admin` | Amministratore | — (vede tutto, è anche il "secondo operatore") |

- **Più utenti insieme**: usa una finestra normale e una **finestra anonima/privata** (o due browser diversi), così
  restano collegati due utenti contemporaneamente.
- **Numeri delle segnalazioni**: quando una prova crea una segnalazione, annota il numero (es. n. 33): le prove
  successive lo chiamano **«la tua segnalazione»**.
- Le prove sono in ordine: alcune usano i dati creati da quelle precedenti.

---

## 1. Accesso e navigazione

- [ ] **T-1.1 Accesso**
  1. Apri https://portalenexus.it ed entra come `tutor1`.
  2. **Atteso:** si apre la Home "Segnalazioni"; in alto il nome "Tutor Uno" (su smartphone dentro il menu) e "Esci".

- [ ] **T-1.2 Menu per ruolo**
  1. Come `tutor1`: il menu ha **Segnalazioni**, **Beneficiari** e **Bacheca**, più la campanella delle notifiche.
  2. Esci ed entra come `operatore.cc`: il menu ha **Segnalazioni**, **Aziende** e **Bacheca**.
  3. Esci ed entra come `admin`: il menu ha **Segnalazioni**, **Aziende**, **Bacheca**, **Cataloghi** e
     **Calendario**.
  4. **Atteso:** ogni ruolo vede solo le sue voci; la voce della pagina aperta è evidenziata (sottolineata in oro).

- [ ] **T-1.3 Pagina non consentita**
  1. Come `operatore.cc` apri direttamente https://portalenexus.it/calendario.
  2. **Atteso:** "Accesso non consentito", non la pagina del calendario.

- [ ] **T-1.4 Pagina inesistente**
  1. Apri https://portalenexus.it/pagina-che-non-esiste.
  2. **Atteso:** "Pagina non trovata", con il link per tornare alla Home.

- [ ] **T-1.5 Uscita**
  1. Premi **Esci**.
  2. **Atteso:** torni alla pagina di accesso; per rientrare servono di nuovo utente e password.

## 2. Beneficiari (Tutor)

- [ ] **T-2.1 Nuovo beneficiario: campi obbligatori**
  1. Come `tutor1`: **Beneficiari** → **Nuovo beneficiario** → premi **Registra beneficiario** senza compilare.
  2. **Atteso:** in cima un riepilogo "Correggi 5 errori…" con il focus su di esso; ogni voce è un link al campo; i
     campi sbagliati sono evidenziati con il messaggio sotto.

- [ ] **T-2.2 Suggerimenti dei campi ("i")**
  1. Nello stesso modulo, accanto ad "Anno di nascita" c'è l'icona **i**: passaci sopra con il mouse, poi cliccala, poi
     raggiungila con il tasto Tab.
  2. **Atteso:** compare il suggerimento ("Solo l'anno, per esempio 1998"); si chiude con Esc; i campi restano allineati.

- [ ] **T-2.3 Nuovo beneficiario: registrazione**
  1. Compila: nome, cognome (annotali), anno 1998, genere, zona **Firenze Novoli**, una lingua con livello.
  2. Premi **Registra beneficiario**.
  3. **Atteso:** "Beneficiario registrato", con i pulsanti "Inserisci segnalazione", "Registra un altro
     beneficiario", "Torna alla Home".

- [ ] **T-2.4 I miei beneficiari: elenco e ricerca**
  1. **Beneficiari**: c'è il beneficiario appena creato, con zona e "Segnalazione aperta: Nessuna".
  2. Cerca scrivendo cognome e nome in ordine inverso, senza accenti → **Cerca**.
  3. **Atteso:** compare solo quel beneficiario; il numero dei risultati è indicato sopra la tabella.

- [ ] **T-2.5 Scheda e modifica**
  1. Apri il beneficiario → **Modifica** → cambia l'anno di nascita → **Salva modifiche**.
  2. **Atteso:** torni alla scheda con "Modifiche salvate." e il nuovo anno; la scheda indica "Inserito da Tutor Uno".

- [ ] **T-2.6 Visibilità per progetto**
  1. Come `tutor2` apri **Beneficiari**: il beneficiario di `tutor1` **non** c'è (l'elenco è solo dei propri).
  2. Come `tutor1`, in Home, vista **Del mio progetto**: compaiono anche le segnalazioni di `tutor2` del progetto GOL.
  3. Apri una segnalazione di `tutor2` del progetto GOL e clicca il nome del beneficiario.
  4. **Atteso:** la scheda del beneficiario si apre completa ma **senza "Modifica"**; "Torna alla segnalazione n. …"
     riporta indietro.

## 3. Segnalazioni (Tutor)

- [ ] **T-3.1 Nuova segnalazione**
  1. Come `tutor1`: Home → **Nuova segnalazione** (pulsante in cima all'elenco).
  2. Scegli il beneficiario di T-2.3, il progetto GOL, la mansione **Magazziniere** → **Inserisci segnalazione**.
  3. **Atteso:** "Segnalazione n. … inviata", stato «Nuova». Annota il numero: è **la tua segnalazione**.

- [ ] **T-3.2 Una sola segnalazione aperta per beneficiario**
  1. Apri di nuovo **Nuova segnalazione**.
  2. **Atteso:** lo stesso beneficiario compare come "segnalazione n. … aperta" e non è selezionabile.

- [ ] **T-3.3 Nuova tipologia di mansione**
  1. Registra un secondo beneficiario (come in T-2.3) e da **Inserisci segnalazione** apri il modulo.
  2. Spunta **"La mansione non è nell'elenco: la descrivo io"** e scrivi "Fonico per eventi" →
     **Inserisci segnalazione**.
  3. **Atteso:** l'esito dice «In attesa di approvazione» e che entrerà in coda dopo la decisione del Call Center.
     Annota il numero (**segnalazione con tipologia nuova**).

- [ ] **T-3.4 Tipologia già nel catalogo**
  1. Ripeti T-3.3 scrivendo "magazziniere" (minuscolo) come nuova tipologia.
  2. **Atteso:** errore "La tipologia «Magazziniere» è già nell'elenco: selezionala".

- [ ] **T-3.5 Home del Tutor: viste e filtri**
  1. Home: vista **Le mie segnalazioni** (dalla più recente), poi **Del mio progetto** (con la colonna Tutor).
  2. Filtra per stato «Nuova», poi togli il filtro.
  3. **Atteso:** l'elenco cambia; l'indirizzo della pagina contiene la vista e il filtro (copiandolo si ritrova la
     stessa vista).

- [ ] **T-3.6 Dettaglio e cronologia**
  1. Apri **la tua segnalazione** dalla Home (clic sul numero).
  2. **Atteso:** dati della segnalazione (beneficiario cliccabile, zona, progetto, mansione, tutor) e la **Cronologia**
     con "Segnalazione inviata", data e autore; nessuna azione del Call Center.

## 4. Call Center: dalla coda alla proposta

- [ ] **T-4.1 Home del Call Center**
  1. Come `operatore.cc`: la Home si apre su **Da prendere in carico** (fast-track in cima, poi dalla più vecchia).
  2. Prova le viste **Da approvare**, **In carico a me**, **Tutte** (con la colonna dell'operatore).
  3. **Atteso:** **la tua segnalazione** è in "Da prendere in carico"; quella con tipologia nuova è in "Da approvare"
     come "Fonico per eventi (nuova, da approvare)".

- [ ] **T-4.2 Approvare una tipologia nuova**
  1. Vista **Da approvare** → apri la segnalazione dei dati demo con «Tecnico del suono».
  2. Nella sezione "Nuova tipologia da approvare" correggi il nome in "Tecnico audio" → **Approva e aggiungi al catalogo**.
  3. **Atteso:** esito "Tipologia «Tecnico audio» approvata…"; stato «Nuova»; in cronologia "Nuova tipologia approvata".
     Nel modulo di nuova segnalazione del Tutor ora compare "Tecnico audio".

- [ ] **T-4.3 Respingere una tipologia nuova**
  1. Apri la **segnalazione con tipologia nuova** (T-3.3) → "Oppure usa una tipologia del catalogo": scegli una tipologia
     e scrivi un motivo → **Usa questa tipologia**.
  2. **Atteso:** esito "Tipologia cambiata in «…»…"; la cronologia mostra proposta → scelta e il motivo.
  3. Come `tutor1`: la campanella segna una notifica; aprila: "Il Call Center ha scelto una tipologia diversa…".

- [ ] **T-4.4 Presa in carico**
  1. Come `operatore.cc`, vista **Da prendere in carico** → **Prendi in carico** su **la tua segnalazione**.
  2. **Atteso:** esito con il link alla segnalazione; la segnalazione passa in **In carico a me**, stato «In lavorazione».

- [ ] **T-4.5 Lavorazione condivisa**
  1. Come `admin` apri **la tua segnalazione**: "in carico a Operatore Call Center", con la ricerca delle compatibili
     disponibile e il pulsante **Prendila in carico tu**.
  2. Premi **Prendila in carico tu**; poi, come `operatore.cc`, fai lo stesso per riprenderla.
  3. **Atteso:** l'assegnazione passa da uno all'altro; la cronologia registra ogni passaggio ("X → Y").

- [ ] **T-4.6 Mansioni compatibili e filtri**
  1. Come `operatore.cc`, nella tua segnalazione: la ricerca parte da zona del beneficiario e mansione richiesta.
  2. Cambia **Zona** in "Tutte le zone" e **Tipologia** in "Tutte le tipologie".
  3. **Atteso:** il numero di mansioni compatibili cambia ed è annunciato; compaiono solo mansioni libere di aziende
     attive.

- [ ] **T-4.7 Dettagli dell'azienda prima di proporre**
  1. Su una mansione premi **Dettagli**.
  2. **Atteso:** si apre una finestra con azienda (contatti, stato), mansione, note recenti e storico con il riepilogo;
     con **Esc** si chiude e il cursore torna su "Dettagli"; su smartphone occupa tutto lo schermo.

- [ ] **T-4.8 Proposta all'azienda**
  1. Nella finestra "Dettagli" (o nella tabella) premi **Proponi** → **Conferma proposta**.
  2. **Atteso:** esito "Proposta inviata: «…» presso …"; stato «Proposta all'azienda»; nella scheda dell'azienda la
     mansione risulta **Bloccata – segnalazione n. …**; `tutor1` riceve la notifica "C'è una proposta di tirocinio…".

## 5. Tutor: esito della proposta e appuntamento

- [ ] **T-5.1 Rifiuto della proposta**
  1. Come `tutor1` apri **la tua segnalazione** → **Rifiuta la proposta** → premi **Conferma rifiuto** senza motivo.
  2. **Atteso:** "Campo obbligatorio".
  3. Scrivi un motivo → **Conferma rifiuto**.
  4. **Atteso:** "Proposta rifiutata: la segnalazione è tornata all'operatore…"; stato «Riaperto»; in cronologia
     "«azienda» esclusa per questa segnalazione" con il motivo.
  5. Come `operatore.cc`: notifica del rifiuto; in **In carico a me** la segnalazione è **in cima** con "Riaperto" in
     evidenza; nelle compatibili **l'azienda rifiutata non compare più**.

- [ ] **T-5.2 Nuova proposta dopo la riapertura**
  1. Come `operatore.cc` proponi un'altra mansione (come T-4.8).
  2. **Atteso:** stato «Proposta all'azienda» di nuovo.

- [ ] **T-5.3 Accettazione della proposta**
  1. Come `tutor1` → **Accetta la proposta** → **Conferma accettazione**.
  2. **Atteso:** "Proposta accettata. Scadenza del timer: <giorno> <data>"; stato «Proposta accolta»; la scadenza è il
     7° giorno lavorativo dopo oggi (salta sabati, domeniche, festività, patrono e chiusure). La vede anche il Call
     Center, che riceve la notifica dell'accettazione.

- [ ] **T-5.4 Solo il Tutor della segnalazione decide**
  1. Come `tutor2` apri una segnalazione di `tutor1` del progetto GOL con una proposta in corso.
  2. **Atteso:** la vede, ma **senza** "Accetta"/"Rifiuta"/"Appuntamento".

- [ ] **T-5.5 Appuntamento fissato**
  1. Come `tutor1` → **Appuntamento fissato** → scrivi una nota (es. data e ora) → **Conferma appuntamento**.
  2. **Atteso:** "Appuntamento registrato: il timer è fermo."; stato «Appuntamento»; la scadenza non c'è più; in
     cronologia "Appuntamento fissato – Timer fermato" con la nota; il Call Center riceve la notifica.

- [ ] **T-5.6 Appuntamento non andato a buon fine**
  1. → **L'appuntamento non è andato a buon fine** → causa **Altro** senza nota → **Conferma**.
  2. **Atteso:** "Campo obbligatorio" sulla nota.
  3. Scegli la causa "L'azienda non ha confermato il tirocinio" → **Conferma**.
  4. **Atteso:** "Esito registrato…"; stato «Riaperto»; cronologia con la causa; la mansione torna **Libera**; l'azienda
     **resta** tra le compatibili (nessuna esclusione automatica); nello storico dell'azienda "Appuntamento fallito" con
     la causa.

- [ ] **T-5.7 Escludere un'azienda (Sprint 5)**
  1. Come `operatore.cc` apri una segnalazione riaperta e in carico (es. quella di T-5.6) → mansioni compatibili →
     **Dettagli** su una mansione → **Escludi questa azienda** → premi **Conferma esclusione** senza motivo.
  2. **Atteso:** "Campo obbligatorio".
  3. Scrivi un motivo → **Conferma esclusione**.
  4. **Atteso:** la finestra si chiude con l'esito "… esclusa per questa segnalazione"; l'azienda non compare più tra le
     compatibili; sotto, l'elenco **Aziende escluse** la mostra con motivo, autore e data; in cronologia "Azienda esclusa
     dal Call Center" con il motivo; nello storico dell'azienda compare l'esclusione.

## 6. Aziende (Call Center)

- [ ] **T-6.1 Ricerca e nuova azienda**
  1. Come `operatore.cc`: **Aziende** → cerca "Demo" → **Nuova azienda**.
  2. Prova una partita IVA di 10 cifre, poi una già usata, poi una nuova di 11 cifre.
  3. **Atteso:** errori chiari sui primi due casi; con l'ultima l'azienda è creata e si apre la scheda.

- [ ] **T-6.2 Modifica**
  1. Nella scheda cambia referente o telefono → **Salva modifiche**.
  2. **Atteso:** "Modifiche salvate."

- [ ] **T-6.3 Mansioni**
  1. **Aggiungi mansione** (titolo, tipologia, zona) → salva; poi modificane il titolo; poi **Ritira**.
  2. **Atteso:** la mansione compare "Libera", si modifica, poi risulta ritirata; una mansione **Bloccata** non si può
     ritirare.

- [ ] **T-6.4 Disattivazione impedita**
  1. Apri l'azienda con una mansione bloccata (es. quella proposta in T-5.2) → **Disattiva azienda**.
  2. **Atteso:** rifiuto con il motivo: la mansione «…» è bloccata dalla segnalazione n. …

- [ ] **T-6.5 Note dell'azienda**
  1. Sezione **Note** → **Aggiungi nota** vuota, poi con un testo.
  2. **Atteso:** la nota vuota è rifiutata; quella con testo compare in cima con data, ora e autore; non ci sono
     comandi per modificarla o cancellarla.

- [ ] **T-6.6 Storico e pregressi**
  1. Sezione **Storico e pregressi** dell'azienda usata nelle prove.
  2. **Atteso:** riepilogo (proposte, accettate, appuntamenti falliti, tirocini, assunzioni, esiti negativi) ed eventi
     dalla più recente, con il link alla segnalazione; anche le esclusioni con il motivo.

## 7. Notifiche

- [ ] **T-7.1 Campanella e pagina**
  1. Come un utente con notifiche (es. `operatore.cc` dopo la sezione 5): la campanella mostra il numero.
  2. Aprila: elenco dalla più recente, le non lette con "Nuova:".
  3. Apri una segnalazione dal link della notifica, poi torna alle notifiche.
  4. **Atteso:** quella notifica risulta letta; il numero sulla campanella scende.

- [ ] **T-7.2 Segna come lette**
  1. **Segna come letta** su una notifica, poi **Segna tutte come lette**.
  2. **Atteso:** "Tutte le notifiche sono state segnate come lette."; la campanella torna a "nessuna da leggere".

- [ ] **T-7.3 Notifiche nuove senza ricaricare**
  1. Tieni aperta la Home come `tutor1`; in un'altra finestra, come `operatore.cc`, fai una proposta a una
     segnalazione di `tutor1`.
  2. **Atteso:** entro un minuto il numero sulla campanella di `tutor1` sale, senza ricaricare la pagina.

## 8. Calendario (ADMIN)

- [ ] **T-8.1 Patrono**
  1. Come `admin`: **Calendario** → il patrono è 24 giugno; imposta 30 febbraio → **Salva patrono**.
  2. **Atteso:** errore (il giorno non esiste); poi rimetti 24 giugno e salva: "Patrono salvato: 24 giugno."

- [ ] **T-8.2 Chiusure**
  1. Aggiungi una chiusura di un giorno (solo "Dal") e una di un periodo ("Dal" e "Al"), con descrizione.
  2. Prova anche un periodo con "Al" prima di "Dal".
  3. **Atteso:** le chiusure compaiono ordinate; il periodo al contrario è rifiutato; **Rimuovi** le toglie.

- [ ] **T-8.3 Prova del calcolo**
  1. **Prova del calcolo** con la data di oggi → **Calcola**: annota promemoria e scadenza.
  2. Aggiungi una chiusura in un giorno lavorativo tra oggi e la scadenza, poi ricalcola.
  3. **Atteso:** la scadenza si sposta avanti di un giorno lavorativo. Rimuovi poi la chiusura di prova.

- [ ] **T-5.8 Scadenza nella Home del Tutor (Sprint 6)**
  1. Dopo T-5.3 (proposta accettata), come `tutor1` apri la Home: vista **Le mie segnalazioni**, poi **Del mio
     progetto**.
  2. **Atteso:** la colonna **Scadenza** mostra "entro <giorno> <gg/mm>" per **la tua segnalazione**, che è **in cima**;
     le segnalazioni senza timer hanno "—". Dal 4° giorno lavorativo (dopo il promemoria, T-9.1) la scadenza è in
     grassetto, preceduta da "in scadenza".
  3. Come `operatore.cc`: **Atteso:** le viste del Call Center non hanno la colonna.

- [ ] **T-5.9 Appuntamento fallito con rilancio in bacheca (Sprint 6)**
  1. Porta una segnalazione di `tutor1` fino all'appuntamento (T-4.8, T-5.3, T-5.5).
  2. → **L'appuntamento non è andato a buon fine** → scegli una causa e spunta **Chiedi il rilancio della mansione in
     bacheca** (sotto c'è la spiegazione: bozza riservata al progetto, la pubblica il Call Center) → **Conferma**.
  3. **Atteso:** "Esito registrato: … e il rilancio in bacheca è stato chiesto."; nella segnalazione la sezione
     **Rilancio in bacheca** dice "annuncio #N (bozza)", senza link; in cronologia la causa è seguita da "rilancio in
     bacheca richiesto".
  4. Come `operatore.cc`: notifica "Il Tutor chiede di rilanciare in bacheca la mansione…"; nella segnalazione il link
     **Annuncio #N · Stato: Bozza** apre la bozza, con il titolo della mansione e il progetto della segnalazione.
  5. Come `tutor1`: **Atteso:** la bozza **non** è in **Bacheca** finché il Call Center non la pubblica (T-11.3).

## 9. Timer: promemoria e scadenza (Sprint 5)

- [ ] **T-9.1 Promemoria al 4° giorno lavorativo**
  1. Accetta una proposta (T-5.3) e **non** registrare l'appuntamento.
  2. Il **4° giorno lavorativo** dopo l'accettazione (vedi "Prova del calcolo", T-8.3), entro un'ora dall'inizio della
     giornata, controlla le notifiche del Tutor.
  3. **Atteso:** una sola notifica "Promemoria: per la segnalazione n. … manca la registrazione dell'appuntamento…";
     in cronologia "Promemoria del timer" con autore "Sistema". Nelle ore successive il promemoria non si ripete.

- [ ] **T-9.2 Scadenza del timer**
  1. Accetta una proposta (T-5.3) e non registrare l'appuntamento fino alla scadenza mostrata nel dettaglio (7° giorno
     lavorativo).
  2. Il giorno dopo la scadenza, entro un'ora dalla mezzanotte, apri la segnalazione.
  3. **Atteso:** stato «Riaperto», la scadenza non c'è più, la mansione è di nuovo **Libera**; in cronologia "Scadenza del
     timer" con autore "Sistema"; il Tutor e l'operatore hanno la notifica "Il timer … è scaduto…"; la segnalazione è in
     cima a "In carico a me" dell'operatore; l'azienda resta tra le compatibili.
  4. Scorciatoia sulla demo: la segnalazione n. 6 dei dati demo (di `tutor2`, accettata a settembre) è scaduta al primo
     controllo dopo il deploy: verifica stato, cronologia e notifiche di `tutor2` e `operatore.cc`.

## 10. Prove trasversali

- [ ] **T-10.1 Smartphone e app (PWA, US-1301)**
  Sul sito online, dopo il deploy con US-1301, su un telefono Android (Chrome) e su un iPhone (Safari), con un tuo
  utente. La stessa prova sul PC, prima del merge, è T-74.1.
  1. Apri https://portalenexus.it ed entra. Poi installa NEXUS: su Android menu ⋮ → «Installa app» (in alcune versioni
     «Aggiungi a schermata Home»); su iPhone Condividi → «Aggiungi alla schermata Home». **Atteso:** sulla schermata
     Home compare l'icona di NEXUS.
  2. Apri NEXUS dall'icona. **Atteso:** si apre a tutto schermo, senza la barra degli indirizzi.
  3. Con NEXUS aperto attiva la modalità aereo. **Atteso:** in alto l'avviso «Sei offline. Alcune funzioni non sono
     disponibili finché la connessione non torna.»
  4. Chiudi NEXUS, anche dall'elenco delle app aperte, e riaprilo dall'icona, sempre in modalità aereo. **Atteso:** la
     pagina «Sei offline» con «Per entrare in NEXUS serve la connessione a Internet.» e il pulsante «Riprova»; nessun
     dato, nessun errore del browser.
  5. Togli la modalità aereo. **Atteso:** NEXUS riparte da solo: entra direttamente se la sessione è ancora aperta,
     altrimenti mostra la pagina di accesso. Se non riparte, «Riprova» fa lo stesso.

- [ ] **T-10.2 Solo tastiera**
  1. Su un computer, senza mouse, percorri con **Tab**, **Invio**, **Esc** una nuova segnalazione e una proposta
     (finestra "Dettagli" compresa).
  2. **Atteso:** ogni comando è raggiungibile, il punto in cui sei è sempre visibile (bordo evidente), nessuna
     trappola (tranne la finestra "Dettagli", da cui si esce con Esc).

- [ ] **T-10.3 Schermi piccoli e zoom**
  1. Sul telefono in verticale, oppure sul computer con lo zoom del browser al 200%, apri Home, dettaglio di una
     segnalazione, scheda azienda e calendario.
  2. **Atteso:** nessuno scorrimento orizzontale della pagina (le tabelle scorrono dentro il loro riquadro); testi e
     pulsanti leggibili.

- [ ] **T-10.4 Tema scuro**
  1. Imposta il tema scuro del sistema operativo e ricarica.
  2. **Atteso:** la demo passa al tema scuro con testi ben leggibili.

- [ ] **T-10.5 Screen reader (facoltativa)**
  1. Con NVDA (Windows), VoiceOver (Mac/iPhone) o TalkBack (Android), ascolta la Home e invia una segnalazione con un
     campo sbagliato.
  2. **Atteso:** titoli e campi sono annunciati con il loro nome; gli errori e gli esiti delle azioni sono letti
     subito.

## 11. Bacheca (Sprint 6)

Dati demo: l'annuncio **#1** è pubblicato e aperto a tutti, il **#2** è pubblicato e riservato a GOL, il **#3** è una
bozza nata da un rilancio.

- [ ] **T-11.1 Gestione della bacheca (Call Center)**
  1. Come `operatore.cc` → menu **Bacheca**.
  2. **Atteso:** viste **Bozze**, **Pubblicati**, **Archiviati**, con il numero di annunci annunciato; la tabella ha
     numero (#N), titolo, azienda, tipologia, zona, progetto ("Tutti i progetti" se aperto a tutti) e data di
     pubblicazione. La vista resta nell'indirizzo.

- [ ] **T-11.2 Modifica di una bozza**
  1. Apri la bozza **#3** → nei **Dati dell'annuncio** scrivi età minima 30 ed età massima 20 → **Salva le
     modifiche**.
  2. **Atteso:** riepilogo errori con "L'età massima non può essere minore della minima"; nulla è salvato.
  3. Correggi (es. 18 e 29), cambia il **Progetto** e le note → **Salva le modifiche**.
  4. **Atteso:** "Annuncio #3 salvato."; titolo e note riportano l'avviso "visibili solo a Call Center e ADMIN".

- [ ] **T-11.3 Pubblicazione**
  1. Sulla bozza **#3** → **Pubblica** → leggi la domanda → **Sì, pubblica**.
  2. **Atteso:** "Annuncio #3 pubblicato: ora è visibile ai Tutor."; stato «Pubblicato» con la data; "Pubblica" non c'è
     più; il **Progetto** non si cambia più ("si sceglie solo nella bozza").
  3. Se la mansione dell'annuncio è bloccata da una segnalazione o ritirata, **Atteso:** "Operazione non riuscita: …"
     con il motivo.

- [ ] **T-11.4 Annuncio da una mansione libera**
  1. Come `operatore.cc` apri un'azienda → nelle **Mansioni**, accanto a una mansione libera → **Crea annuncio**.
  2. **Atteso:** si apre la scheda **Annuncio #N** con "Bozza dell'annuncio #N creata…"; titolo della mansione,
     progetto "Tutti i progetti".
  3. Torna alla scheda dell'azienda. **Atteso:** accanto alla mansione c'è **Annuncio #N** (link) e non più "Crea
     annuncio"; le mansioni bloccate o ritirate non hanno "Crea annuncio".

- [ ] **T-11.5 Bacheca del Tutor**
  1. Come `tutor1` (solo GOL) → menu **Bacheca**.
  2. **Atteso:** schede degli annunci **pubblicati**: "Annuncio #N · tipologia", zona, "Riservato al tuo progetto GOL"
     oppure "Aperto a tutti i progetti", età, orario, durata, data. **Mai** il nome dell'azienda, il titolo o le note;
     niente bozze né archiviati.
  3. Filtra per zona e per tipologia, poi **Azzera i filtri**. **Atteso:** l'elenco cambia e i filtri restano
     nell'indirizzo.
  4. Sul telefono: **Atteso:** schede leggibili, nessuno scorrimento laterale.
  5. Come `tutor2` (GOL e POLIS) e, se c'è, un Tutor solo POLIS: gli annunci riservati a GOL li vede solo chi è in GOL.

- [ ] **T-11.6 Annuncio legato alla disponibilità della mansione (decisione del 28/10)**
  1. Come `operatore.cc` crea un annuncio da una mansione libera (T-11.4), poi nella scheda dell'azienda **Ritira**
     quella mansione.
  2. **Atteso:** "Mansione «…» ritirata: l'annuncio #N è stato archiviato."; l'annuncio è tra gli **Archiviati**.
  3. Rimetti a disposizione la mansione, crea un nuovo annuncio e pubblicalo; poi **abbina** quella mansione a una
     segnalazione (T-4.8).
  4. **Atteso:** l'annuncio passa tra gli **Archiviati** e il Tutor non lo vede più in bacheca.

- [ ] **T-11.7 Sblocco a tutti dopo 7 giorni**
  1. Come `operatore.cc` apri un annuncio **pubblicato da meno di 7 giorni** e riservato a un progetto (es. T-11.3).
  2. **Atteso:** nessun comando di sblocco; la riga "Riservato al progetto …: si potrà rendere visibile a tutti dal …".
  3. Apri l'annuncio **#2** (riservato a GOL, pubblicato da più di 7 giorni) → **Rendi visibile a tutti** → **Sì,
     rendi visibile a tutti**.
  4. **Atteso:** "Annuncio #2 visibile ai Tutor di tutti i progetti."; stato con "Visibile a tutti dal …"; progetto
     "Tutti i progetti"; un Tutor di un altro progetto ora lo vede come "Aperto a tutti i progetti".

- [ ] **T-11.8 Archiviazione**
  1. Su un annuncio → **Archivia** → **Annulla**. **Atteso:** il punto in cui sei torna sul pulsante "Archivia".
  2. → **Archivia** → **Sì, archivia**.
  3. **Atteso:** "Annuncio #N archiviato."; stato «Archiviato»; dati in sola lettura, nessun comando; il Tutor non lo
     vede più.

## 12. Candidature dalla bacheca e corsia veloce (Sprint 7)

- [ ] **T-12.1 Candidatura di un beneficiario (US-306)**
  1. Come `tutor1` → **Bacheca** → su un annuncio pubblicato → **Candida un beneficiario**.
  2. **Atteso:** pagina "Candidatura all'annuncio #N"; tra i beneficiari solo i tuoi **senza** una segnalazione aperta
     (gli altri compaiono disattivati con il numero della segnalazione aperta); se l'annuncio è riservato a un
     progetto, il progetto è fisso, altrimenti si sceglie ed è obbligatorio.
  3. Scegli il beneficiario → **Invia la candidatura**.
  4. **Atteso:** "Candidatura inviata: segnalazione n. N" con il link alla segnalazione; in **Bacheca** l'annuncio
     mostra «Candidatura in valutazione» e non si può più candidare.
  5. Come `tutor2` (se l'annuncio è visibile anche a lui): **Atteso:** «Candidatura in valutazione», nessun pulsante.

- [ ] **T-12.2 Corsia veloce approvata (US-403)**
  1. Come `operatore.cc` → **Segnalazioni** → **Da prendere in carico**. **Atteso:** la segnalazione della candidatura
     è in cima (speciale, con la corsia veloce).
  2. Apri la segnalazione. **Atteso:** sezione "Corsia veloce: candidatura all'annuncio #N" con mansione e azienda
     dell'annuncio; prima della presa in carico si vede ma non si decide.
  3. **Prendi in carico** → **Approva la corsia veloce** → leggi la domanda → **Sì, approva e proponi**.
  4. **Atteso:** "Corsia veloce approvata: proposta inviata a … per «…»"; la segnalazione è in «Proposta
     all'azienda»; l'annuncio è tra gli **Archiviati**; `tutor1` ha la notifica della proposta.

- [ ] **T-12.3 Corsia veloce rifiutata (US-404)**
  1. Ripeti T-12.1 con un altro annuncio e un altro beneficiario.
  2. Come `operatore.cc`, presa in carico la segnalazione → **Rifiuta la corsia veloce** → conferma senza motivo.
  3. **Atteso:** il motivo è obbligatorio.
  4. Scrivi il motivo → **Sì, rifiuta**.
  5. **Atteso:** "Corsia veloce rifiutata: la segnalazione continua in lavorazione normale e l'annuncio #N torna
     candidabile."; ora c'è la ricerca delle mansioni compatibili; `tutor1` ha la notifica e legge il motivo nella
     cronologia; in **Bacheca** l'annuncio è di nuovo candidabile.

- [ ] **T-12.4 Annuncio archiviato con una candidatura in attesa (decisione del 28/10)**
  1. Ripeti T-12.1; poi come `operatore.cc` apri l'annuncio → **Archivia**.
  2. **Atteso:** la domanda avvisa che la segnalazione n. N perde la corsia veloce e continua in lavorazione normale.
  3. **Sì, archivia**. **Atteso:** la segnalazione resta in lavorazione senza corsia veloce; `tutor1` riceve la notifica.

## 13. Cataloghi (ADMIN, Sprint 7)

- [ ] **T-13.1 Zone e tipologie di mansione (US-106)**
  1. Come `admin` → menu **Cataloghi**. **Atteso:** tre sezioni: Zone, Tipologie di mansione, Tipi di tirocinio.
  2. **Aggiungi zona** con un nome nuovo. **Atteso:** compare tra le attive, con il codice generato.
  3. Aggiungi una zona con lo stesso nome (anche con maiuscole diverse). **Atteso:** errore sul nome, nulla è salvato.
  4. Cambia il nome di una voce, poi **Disattiva**. **Atteso:** "«…» disattivata: non si può più scegliere, resta sui
     dati che la usano."; nel modulo del beneficiario o della mansione la voce non è più tra le scelte.
  5. **Riattiva**. **Atteso:** "«…» riattivata." e torna selezionabile.

- [ ] **T-13.2 Tipi di tirocinio (US-108)**
  1. Sempre in **Cataloghi** → **Tipi di tirocinio**. **Atteso:** Curriculare, Extracurriculare, Di inclusione, Di
     inserimento socio-terapeutico.
  2. Aggiungi un tipo, poi disattivalo. **Atteso:** nella scheda del tirocinio (sezione 14) non si può più scegliere.

- [ ] **T-13.3 Solo per l'ADMIN**
  1. Come `operatore.cc` e come `tutor1`. **Atteso:** nel menu non c'è **Cataloghi**; all'indirizzo
     `/cataloghi` compare "Accesso non consentito".

- [ ] **T-13.4 Voci del report di restituzione (US-109, Sprint 8)**
  1. Come `admin` → **Cataloghi**. **Atteso:** due sezioni in più, **Formule di assunzione** (tempo determinato 3, 6
     e 12 mesi, tempo indeterminato, contratto a chiamata, prestazione occasionale) e **Motivi della mancata
     assunzione** (tre voci).
  2. Disattiva un motivo. **Atteso:** nel report di restituzione (T-17.1) non si può più scegliere.

- [ ] **T-13.5 Progetti (US-102, Sprint 9)**
  1. Come `admin` → **Cataloghi**. **Atteso:** in cima la sezione **Progetti**, con GOL e POLIS.
  2. Aggiungi il progetto «Prova collaudo». **Atteso:** compare attivo, con il codice `PROVA_COLLAUDO`. Aggiungerlo
     una seconda volta, anche in minuscolo, è rifiutato: «è già nel catalogo».
  3. Disattiva **POLIS**. **Atteso:** come `tutor2` (GOL e POLIS), nella nuova segnalazione POLIS non c'è più; le
     segnalazioni POLIS già fatte si aprono ancora e mostrano il progetto.
  4. Riattiva **POLIS**. **Atteso:** torna sceglibile nella nuova segnalazione.

## 14. Dati dell'azienda e scheda del tirocinio (Sprint 7)

- [ ] **T-14.1 Legale rappresentante dell'azienda (US-506)**
  1. Come `operatore.cc` apri un'azienda. **Atteso:** sezione **Legale rappresentante** con "Non ancora indicato." e
     il pulsante **Indica il legale rappresentante**.
  2. Inserisci nome, cognome e il codice fiscale `RSSMRA85T10A562T` → **Salva**. **Atteso:** "Codice fiscale non
     valido" (il carattere finale è sbagliato).
  3. Correggi in `rssmra85t10a562s` (minuscolo) → **Salva**. **Atteso:** "Legale rappresentante salvato."; codice in
     maiuscolo; i dati mancanti compaiono come "Non indicato".

- [ ] **T-14.2 Codici ATECO dell'azienda (US-506)**
  1. Sulla stessa azienda → **Aggiungi codice** → `5610`. **Atteso:** errore "Formato: 56, 56.10 oppure 56.10.11".
  2. `56.10.11` con una descrizione. **Atteso:** "Codice 56.10.11 aggiunto."; di nuovo lo stesso codice → errore.
  3. Aggiungi un secondo codice e **Togli**. **Atteso:** "Codice … tolto."

- [ ] **T-14.3 Chi vede la scheda del tirocinio (US-1001)**
  1. Come `tutor1`, su una tua segnalazione con l'**appuntamento fissato** (T-5.x). **Atteso:** sezione **Scheda del
     tirocinio** con "la scheda la vedi solo tu" e **Apri la scheda del tirocinio**.
  2. Come `operatore.cc` e come `tutor2` sulla stessa segnalazione. **Atteso:** nessun collegamento alla scheda;
     all'indirizzo della scheda il Call Center ha "Accesso non consentito".
  3. Su una segnalazione **prima** dell'appuntamento fissato. **Atteso:** nessun collegamento.

- [ ] **T-14.4 Dati dell'azienda dalla scheda**
  1. Apri la scheda (T-14.3). **Atteso:** titolo "Scheda del tirocinio · segnalazione n. N", beneficiario e azienda; in
     alto **Dati dell'azienda per i documenti**.
  2. Se l'azienda non ha il legale rappresentante: **Inserisci il legale rappresentante** → salva. **Atteso:**
     "Legale rappresentante inserito nella scheda dell'azienda."; poi il pulsante non c'è più (correggerlo spetta al
     Call Center).
  3. **Aggiungi un codice ATECO** (es. `56.10`). **Atteso:** compare nell'elenco e tra le scelte del modulo; come
     `operatore.cc` è anche nella scheda dell'azienda.

- [ ] **T-14.5 Compilazione e controlli della scheda (US-1001)**
  1. Compila tipo di tirocinio, date (dal 01/12/2026 al 31/05/2027), sede, scegli il codice ATECO; aggiungi un tutor
     aziendale.
  2. Aggiungi due periodi di sospensione che si sovrappongono (es. 22/12–06/01 e 06/01–10/01) → **Salva la scheda**.
     **Atteso:** riepilogo "Periodo 2: dal: Si sovrappone al periodo 1".
  3. Correggi il secondo periodo (dal 07/01). Codice fiscale `RSSMRA85T10A562S` con nascita 11/12/1985 → salva.
     **Atteso:** "Il codice fiscale non corrisponde alla data di nascita".
  4. Nascita 10/12/1985 → salva. **Atteso:** "Scheda del tirocinio salvata."; ricaricando, i dati ci sono.
  5. Nella segnalazione → cronologia. **Atteso:** "Scheda del tirocinio aggiornata", senza dati (anche per il Call
     Center).
  6. Come `operatore.cc`, nell'azienda → **Togli** il codice ATECO scelto nella scheda. **Atteso:** "Il codice … è
     scelto nella scheda del tirocinio della segnalazione n. N", il codice resta.

- [ ] **T-14.6 Griglia oraria e monte ore (US-1002)**
  1. Nella scheda → **Griglia oraria e monte ore**. **Atteso:** fasce precompilate 09:00–13:00 e 14:00–18:00, casella
     "Escludi dal monte ore le festività nazionali" attiva.
  2. Spunta la prima fascia da lunedì a venerdì e, per il mercoledì, anche la seconda con **6** ore. **Atteso:**
     "Totale settimanale: 22 ore", aggiornato mentre spunti.
  3. Scrivi **5** nelle ore del lunedì → salva. **Atteso:** "Ore di lunedì: Al massimo 4 ore nelle fasce scelte".
  4. Svuota le ore del lunedì → salva. **Atteso:** "Monte ore complessivo: … ore", che tiene conto di date,
     sospensioni e festività (con 01/12/2026–31/05/2027 e le sospensioni di T-14.5: **502 ore**).
  5. Togli la spunta alle festività → salva. **Atteso:** il monte ore cresce.
  6. Cambia la prima fascia in 08:30–12:30 → **Atteso:** le intestazioni e il totale settimanale si aggiornano.

- [ ] **T-14.7 Appuntamento fallito dopo la scheda**
  1. Sulla segnalazione con la scheda compilata → **L'appuntamento non è andato a buon fine** (T-5.x). **Atteso:**
     il testo avvisa che della scheda restano solo i dati del beneficiario.
  2. Quando la segnalazione avrà un nuovo appuntamento fissato, apri la scheda. **Atteso:** codice fiscale, nascita e
     residenza ci sono; tipo, date, sede, ATECO, tutor, sospensioni, griglia e note sono vuoti.

## 15. Pagina di accesso (Sprint 7)

- [ ] **T-15.1 Aspetto del sito**
  1. Esci e apri https://portalenexus.it.
  2. **Atteso:** pagina "Accedi a NEXUS" con la barra verde e il filetto oro, il logo, "NEXUS · Area Lavoro e Call
     Center Sociale", il titolo con il filetto oro, il pulsante "Accedi" verde e il piè di pagina del sito.
  3. Con il telefono o il computer in **modalità scura**. **Atteso:** la pagina passa ai colori scuri del sito.
  4. Sul telefono. **Atteso:** nessuno scorrimento laterale, campi e pulsante comodi da toccare.

- [ ] **T-15.2 Solo italiano ed errore di accesso**
  1. **Atteso:** nessun selettore della lingua; anche con il browser in inglese la pagina resta in italiano.
  2. Entra con un utente esistente e una password sbagliata. **Atteso:** "Nome utente o password non validi." in
     rosso, con il campo evidenziato.
  3. Entra con le credenziali giuste. **Atteso:** si apre la Home di NEXUS.

## 16. Avvio del tirocinio e documenti (Sprint 8)

- [ ] **T-16.1 Scheda incompleta (US-1003)**
  1. Come `tutor1`, apri la scheda di una segnalazione con l'appuntamento fissato e la scheda non ancora compilata.
     **Atteso:** sezione **Avvio del tirocinio** con l'elenco di ciò che manca; ogni voce porta al campo.
  2. Se il legale rappresentante dell'azienda non ha codice fiscale, nascita e residenza. **Atteso:** la voce dice di
     chiedere al Call Center di completarli.

- [ ] **T-16.2 Avvio con la scheda completa (US-1003)**
  1. Completa la scheda (T-14.5, T-14.6) e salva. **Atteso:** "La scheda è completa: puoi avviare il tirocinio."
  2. **Avvia il tirocinio** → conferma. **Atteso:** la segnalazione è «In tirocinio»; la scheda resta modificabile.
  3. Come `operatore.cc`. **Atteso:** notifica dell'avvio; nell'azienda, **Storico e pregressi** con "Tirocinio
     avviato".

- [ ] **T-16.3 Convenzione e Progetto Formativo (US-1004, US-1005)**
  1. Nella scheda → **Documenti** → **Scarica la Convenzione (.docx)**. **Atteso:** si scarica
     `Convenzione-segnalazione-N.docx`, compilato con i dati della scheda (per ora un modello provvisorio).
  2. **Scarica il Progetto Formativo (.docx)**. **Atteso:** `Progetto-formativo-segnalazione-N.docx` con orari, monte
     ore e tutor aziendali.
  3. Con un dato mancante nella scheda. **Atteso:** l'avviso che i dati mancanti restano da completare a mano; nel
     documento al loro posto c'è una riga `____________`.
  4. Nella segnalazione → cronologia. **Atteso:** "Documento scaricato" con il nome del documento.

## 17. Report di restituzione e chiusura (Sprint 8)

- [ ] **T-17.1 Compilazione e invio (US-1101)**
  1. Come `tutor1`, su una segnalazione «In tirocinio» → **Compila il report di restituzione**. **Atteso:** pagina
     "Report di restituzione della segnalazione n. N" con le due soddisfazioni da 1 a 5, assunto sì/no, mansione ancora
     disponibile sì/no, obiettivi e difficoltà (facoltativi).
  2. **Invia il report** senza scegliere nulla. **Atteso:** riepilogo degli errori con i campi obbligatori.
  3. Rispondi **Sì** all'assunzione. **Atteso:** compare **Formula di assunzione**; con **No** compare invece **Motivo
     della mancata assunzione**.
  4. Compila e **Invia il report**. **Atteso:** "Confermi l'invio del report?" e i campi bloccati; **Torna al modulo**
     li riapre.
  5. **Sì, invia il report**. **Atteso:** "Report inviato: il percorso della segnalazione n. N è concluso." e il
     report in sola lettura.

- [ ] **T-17.2 Dopo l'invio (US-1101)**
  1. Nella segnalazione. **Atteso:** stato «Report di restituzione», riquadro del report, nessun collegamento per
     compilarlo di nuovo; in cronologia "Report di restituzione inviato" con l'esito.
  2. Come `tutor2` (stesso progetto) e come `operatore.cc`. **Atteso:** vedono il report; l'operatore ha la notifica.
  3. Come `tutor1`, crea una nuova segnalazione per lo stesso beneficiario. **Atteso:** è possibile, perché il
     percorso precedente è concluso.

- [ ] **T-17.3 Mansione e storico dell'azienda (US-1102)**
  1. In un report rispondi **Sì** a "La mansione è ancora disponibile?". **Atteso:** come `operatore.cc` la mansione
     è di nuovo **libera** e torna tra le compatibili; nell'azienda, **Storico e pregressi** con "Tirocinio concluso"
     e "Con assunzione: «…»; mansione di nuovo libera" (o "Senza assunzione: «…»").
  2. In un altro report rispondi **No**. **Atteso:** la mansione resta bloccata; lo storico dice "mansione non più
     disponibile".
  3. **Atteso:** il riepilogo dello storico conta assunzioni ed esiti negativi.

## 18. Email delle notifiche (Sprint 8)

Servono la password SMTP nel `.env` del server e un indirizzo vero per un utente demo (dal profilo, sezione 19).

- [x] **T-18.1 Email ricevuta (US-1202)**
  1. Dai il tuo indirizzo a `operatore.cc` dal suo profilo (T-19.1). Come `tutor1` fai un passaggio che lo notifica
     (per esempio accetta una proposta). **Atteso:** entro pochi secondi arriva un'email da `noreply@portalenexus.it` con oggetto
     «PORTALE NEXUS - Segnalazione n. N», lo stesso testo della notifica in app e il collegamento alla segnalazione.
  2. **Atteso:** nell'email non ci sono nomi né altri dati del beneficiario.
  3. Il collegamento apre la segnalazione (dopo l'accesso).

- [ ] **T-18.2 Email spente senza password**
  1. Prima di aggiungere la password. **Atteso:** l'app funziona normalmente, nessuna email; il log del backend
     segnala "Email delle notifiche spente: manca la password SMTP".

## 19. Il mio profilo e cambio dell'indirizzo email (Sprint 9)

Servono la password SMTP e il client tecnico di Keycloak sul server (README, «Demo online»). Usa un tuo indirizzo
vero; per l'avviso al vecchio indirizzo, parti da un utente che ha già un indirizzo vero.

- [x] **T-19.1 Cambio dell'indirizzo (US-110)**
  1. Accedi come `operatore.cc` e attiva il tuo nome nell'intestazione (su mobile: nel menu). **Atteso:** si apre
     «Il mio profilo» con nome, ruolo e indirizzo email attuale.
  2. Scrivi il tuo indirizzo in «Nuovo indirizzo email» e premi «Invia il codice». **Atteso:** arriva un'email da
     `noreply@portalenexus.it` con un codice di 6 cifre e l'ora di scadenza (30 minuti); la pagina chiede il codice.
  3. Scrivi il codice e premi «Conferma il nuovo indirizzo». **Atteso:** «Indirizzo email aggiornato» e il profilo
     mostra il nuovo indirizzo.
  4. Esci e accedi scrivendo il **nuovo indirizzo** al posto del nome utente. **Atteso:** l'accesso funziona (anche
     Keycloak è aggiornato).

- [ ] **T-19.2 Codice sbagliato, nuovo codice, annullamento**
  1. Chiedi un altro cambio e scrivi un codice sbagliato. **Atteso:** «Codice non valido: 4 tentativi rimasti»,
     l'indirizzo non cambia.
  2. Premi subito «Invia un nuovo codice». **Atteso:** messaggio di attesa (puoi chiederne un altro tra N secondi).
     Dopo un minuto riprova. **Atteso:** arriva un nuovo codice; il primo non vale più.
  3. Premi «Annulla il cambio». **Atteso:** «Cambio annullato», l'indirizzo resta quello di prima.

- [x] **T-19.3 Avviso al vecchio indirizzo**
  1. Cambia di nuovo l'indirizzo di un utente che ne ha già uno vero. **Atteso:** al vecchio indirizzo arriva
     «PORTALE NEXUS - Il tuo indirizzo email è stato cambiato», senza il nuovo indirizzo.

- [x] **T-19.4 Indirizzo già usato**
  1. Come `tutor1`, prova a passare all'indirizzo che hai dato a `operatore.cc`. **Atteso:** errore sul campo
     «Indirizzo già usato da un altro utente», nessun codice inviato.

## 20. Utenti (ADMIN, Sprint 9)

Serve la posta di Keycloak sul server (README, «Demo online», `keycloak-email.sh`). Usa un tuo indirizzo vero per il
nuovo utente, per esempio un alias.

- [x] **T-20.1 Nuovo utente (US-103)**
  1. Come `admin`: nel menu c'è **Utenti**. **Atteso:** l'elenco con gli utenti demo, ruolo e stato.
  2. **Nuovo utente**: scrivi nome e cognome. **Atteso:** lo username si propone da solo come `nome.cognome`.
  3. Completa email e ruolo **Tutor** e crea. **Atteso:** torni all'elenco con «Utente … creato» e il nuovo utente
     compare in elenco.
  4. **Atteso:** all'indirizzo arriva da Keycloak l'email per impostare la password. Apri il collegamento, imposta la
     password. **Atteso:** entri in NEXUS come Tutor.
  5. Nella console di Keycloak (tunnel) l'utente c'è con il ruolo TUTOR (facoltativo).

- [ ] **T-20.2 Dati già usati e campi obbligatori**
  1. Crea un utente con username `tutor1`. **Atteso:** errore sul campo «Username già usato da un altro utente».
  2. Crea un utente con l'email di un utente esistente. **Atteso:** errore sul campo Email.
  3. Invia il modulo vuoto. **Atteso:** riepilogo degli errori con i campi obbligatori.

- [ ] **T-20.3 Nuovo invito**
  1. Nell'elenco, **Invia di nuovo l'invito** sull'utente creato. **Atteso:** «Invito inviato a …» e una nuova
     email; il collegamento precedente non serve più.

- [ ] **T-20.4 Solo l'ADMIN**
  1. Come `operatore.cc` apri `/utenti`. **Atteso:** «Pagina non consentita»; la voce Utenti non è nel menu.

- [ ] **T-20.5 Progetti di un Tutor (US-104)**
  1. Come `admin`, in **Utenti**: la colonna **Progetti** mostra i progetti dei Tutor (`tutor2`: GOL, POLIS) e
     «Tutti» per Call Center e ADMIN; il pulsante **Progetti** c'è solo sui Tutor.
  2. **Progetti** sul Tutor creato in T-20.1 (o su `tutor1`): seleziona POLIS e salva. **Atteso:** torni all'elenco con
     «Progetti di … aggiornati» e POLIS nella colonna.
  3. Entra con quel Tutor. **Atteso:** in **Nuova segnalazione** il progetto POLIS è tra quelli scelti; nella vista
     dei ticket del progetto compaiono quelli di POLIS, in sola lettura.
  4. Togli POLIS e salva; il Tutor ricarica la pagina. **Atteso:** i ticket di POLIS degli altri Tutor non si vedono
     più; i suoi restano.
  5. Disattiva un progetto nei **Cataloghi** e apri i progetti di un Tutor che non lo ha. **Atteso:** il progetto
     disattivato non compare; su un Tutor che lo ha, compare come «disattivato» e si può solo togliere.

- [ ] **T-20.6 Spostamento delle segnalazioni (US-111)**
  1. Come `admin`, in **Utenti**, pulsante **Segnalazioni** su `tutor1`. **Atteso:** le sue segnalazioni aperte per
     progetto, tutte già selezionate; le chiuse non ci sono.
  2. Su GOL scegli `tutor2` come Tutor che le riceve, togli una segnalazione dalla selezione e sposta. **Atteso:**
     «1 segnalazione spostata a …» e la segnalazione sparisce dall'elenco.
  3. Entra come `tutor2`. **Atteso:** la notifica «Ti è stata affidata la segnalazione n. …», anche per email; la
     segnalazione è tra le sue, con il beneficiario tra i suoi; nella cronologia «Passata a un altro Tutor: … → …».
  4. Su un progetto senza altri Tutor assegnati. **Atteso:** il messaggio che invita ad assegnare il progetto a un
     collega, senza pulsante.

- [ ] **T-20.7 Disattivazione, riattivazione e cambio di ruolo (US-105)**
  1. Come `admin`, **Accesso e ruolo** su un Tutor con segnalazioni aperte (es. `tutor1`). **Atteso:** l'avviso «Ha
     N segnalazioni aperte…» con il collegamento **Sposta le segnalazioni**, senza pulsanti.
  2. **Accesso e ruolo** su `operatore.cc` con ticket in carico. **Atteso:** l'avviso «Ha N ticket in carico…».
     **Disattiva l'utente**. **Atteso:** torni all'elenco con «… è disattivato»; in un'altra finestra `operatore.cc`
     non riesce più a entrare.
  3. Come `admin`, vista **Da prendere in carico**. **Atteso:** i ticket di `operatore.cc` sono in coda, anche quelli
     più avanti (es. ad appuntamento fissato); prendine uno: resta nella sua fase. In cronologia «Tornata in coda».
  4. Riattiva `operatore.cc`. **Atteso:** entra di nuovo con la sua password.
  5. Cambia il ruolo del Tutor creato in T-20.1 in Call Center. **Atteso:** «Il ruolo … ora è Call Center»; al suo
     prossimo accesso vede la Home del Call Center. Poi riportalo a Tutor.
  6. **Accesso e ruolo** sul tuo utente `admin`. **Atteso:** il messaggio che lo cambia un altro ADMIN, senza pulsanti.

- [ ] **T-20.8 Coordinatore di progetto (US-112)**
  1. Come `admin`, **Progetti** di `tutor1`: accanto a GOL spunta **Coordinatore** e salva (lascia POLIS senza).
     **Atteso:** nell'elenco degli utenti «GOL (Coordinatore), POLIS»; la casella c'è solo per i progetti assegnati.
  2. Entra come `tutor1` (o ricarica la pagina). **Atteso:** nel menu la voce **Coordinamento**; la pagina mostra
     tutte le segnalazioni aperte di GOL, anche di `tutor2`, con il Tutor di ognuna, e nessuna già selezionata.
  3. Scegli una segnalazione di `tutor2` e come Tutor che la riceve te stesso; sposta. **Atteso:** «1 segnalazione
     spostata a …»; nella pagina la segnalazione ora è tua; `tutor2` vede in cronologia «Passata a un altro Tutor».
  4. Entra come `tutor2`. **Atteso:** nel menu non c'è **Coordinamento**.
  5. Come `admin`, togli la spunta **Coordinatore** a `tutor1`. **Atteso:** al prossimo accesso di `tutor1` la voce
     **Coordinamento** non c'è più.

## 21. Accesso e sicurezza (Sprint 10)

Serve la posta di Keycloak sul server (`keycloak-email.sh`) e, una volta, `keycloak-password-reset.sh` (README,
«Demo online»).

- [x] **T-21.1 Password dimenticata (US-1308)**
  1. Esci da NEXUS. Nella pagina di accesso **Atteso:** sotto il modulo c'è **Password dimenticata?**, con l'aspetto di
     NEXUS.
  2. Aprilo, scrivi l'email di un tuo utente (es. quello creato in T-20.1) e invia. **Atteso:** il messaggio che
     arriverà un'email; nella casella un'email di NEXUS (`noreply@portalenexus.it`) con il collegamento, che scade in
     30 minuti.
  3. Apri il collegamento e imposta una nuova password (almeno 12 caratteri). **Atteso:** entri in NEXUS; la vecchia
     password non funziona più.
  4. Nella casella **Atteso:** un'altra email di NEXUS: «<tuo username>, le tue credenziali sono state cambiate il
     <data> alle <ora italiana> da questo indirizzo IP: …», con l'invito a contattare l'amministratore. Una password
     sbagliata all'accesso invece non manda email.
  5. **Atteso:** tutte le email ricevute (collegamento, avviso, e anche le notifiche di NEXUS) hanno l'oggetto che inizia
     con «PORTALE NEXUS - » (es. «PORTALE NEXUS - Reimposta la password») e finiscono con la firma «Portale Nexus».
  6. Chiedi un altro collegamento e aprilo dopo più di 30 minuti. **Atteso:** Keycloak dice che è scaduto e propone di
     chiederne uno nuovo.

- [x] **T-21.2 Registro degli accessi (US-113)**

  Serve, una volta dopo il deploy, `keycloak-access-log.sh` (README). Gli accessi di prima non ci sono.
  1. Esci ed entra come un tuo utente; poi esci e prova con la password sbagliata. Entra di nuovo.
  2. In **Il mio profilo**, sezione **I miei accessi**. **Atteso:** dal più recente, «Riuscito» e «Non riuscito:
     password sbagliata», con data, ora italiana e il tuo indirizzo IP.
  3. Come `admin`, in **Utenti**, pulsante **Accessi** su quell'utente. **Atteso:** le stesse righe.
  4. Esci e prova ad accedere con uno username che non esiste (es. `nessuno.cosi`). Come `admin`, **Utenti** →
     **Accessi non riusciti**. **Atteso:** la riga con «Utente inesistente», `nessuno.cosi` nella colonna «Scritto nel
     modulo», data, ora e IP; anche la password sbagliata del punto 1, con il nome dell'utente.
  5. Come Tutor, apri l'indirizzo `/utenti/accessi-falliti`. **Atteso:** la pagina non è disponibile per il tuo ruolo.

- [x] **T-21.3 Anonimizzazione a scadenza (US-1303)**

  Nei dati demo c'è «Demo Otto Beneficiaria» di `tutor1`, fermo da 3 anni: la notte dopo il deploy (alle 2:30) il
  controllo lo segna «Da anonimizzare».
  1. Come `tutor1`, **Beneficiari**. **Atteso:** la riga di «Demo Otto» evidenziata con «Da anonimizzare»; la casella
     **Solo da anonimizzare (1)** lascia solo lei.
  2. **Tieni i dati** e conferma senza motivo. **Atteso:** «Scrivi il motivo…». Chiudi con **Annulla**.
  3. Come `admin`, menu **Beneficiari**. **Atteso:** tutti i beneficiari con il Tutor; «Demo Otto» evidenziata, «Dal
     …» con la data del segno.
  4. **Anonimizza** → **Anonimizza definitivamente**. **Atteso:** «… è stato anonimizzato»; la riga ora è «O B»
     (iniziali) con «Anonimizzato». Come `tutor1`: nella scheda non c'è più **Modifica** e in **Nuova segnalazione**
     non compare tra i beneficiari.
  5. (Facoltativo, se c'è un altro beneficiario da anonimizzare) **Tieni i dati** con un motivo. **Atteso:** «Dati
     tenuti» e, per l'ADMIN, «Motivo: …».

- [x] **T-21.4 Controllo della demo e revisione di sicurezza (US-1307)**
  1. Su GitHub, **Settings → Notifications → System → Actions**: le notifiche dei workflow falliti arrivano per email
     (impostazione dell'account).
  2. **Actions → Controllo della demo → Run workflow** su `main`. **Atteso:** run verde con «Demo online» e i giorni di
     validità dei certificati. Nelle ore 8–20 compare da solo ogni 10 minuti; fuori orario i run sono verdi e dicono
     «Fuori dalla fascia 8–20».
  3. Leggi `docs/security/asvs-l1.md`. Per L2: **Settings → Security → Code security → Dependabot alerts → Enable**
     (solo avvisi, nessuna PR automatica).

- [x] **T-21.5 Menu dell'ADMIN (08/11)**
  1. Come `admin`, su un computer. **Atteso:** in alto Segnalazioni, Beneficiari, Aziende, Bacheca e **Amministrazione
     ▾**; niente si sovrappone a campanella, nome ed Esci.
  2. Apri **Amministrazione**. **Atteso:** Utenti, Cataloghi e Calendario; Esc o un clic fuori lo chiudono. Su una
     pagina di Utenti, Cataloghi o Calendario la voce Amministrazione è evidenziata.
  3. Restringi la finestra sotto i 1024 px (o da tablet). **Atteso:** il menu passa al pulsante ☰, con il gruppo
     «Amministrazione» già aperto.

- [ ] **T-21.6 Dipendenze aggiornate (EN-6)**
  1. Su GitHub, **Security → Dependabot**. **Atteso:** nessun avviso aperto (`deepmerge` archiviato).
  2. Il lunedì dopo il merge, **Pull requests**. **Atteso:** le PR di Dependabot («chore(deps): …»), le versioni minori
     raggruppate per ecosistema; ognuna con la CI verde prima del merge.
  3. Dopo ogni merge di Dependabot: deploy e controllo della demo, come per le altre PR.

- [x] **T-21.7 Password comuni rifiutate (EN-7)**

  Dopo il deploy e `keycloak-password-policy.sh` (README).
  1. Esci; nella pagina di accesso **Password dimenticata?** per un tuo utente e apri il collegamento dell'email.
  2. Come nuova password scrivi `Password1234` (due volte). **Atteso:** «Password troppo comune: è tra quelle più
     usate e facili da indovinare. Scegline un'altra.» e la pagina resta aperta.
  3. Scegli una password tua, lunga e non banale. **Atteso:** accettata, entri in NEXUS e arriva l'email di sicurezza.

- [x] **T-21.8 Curriculum del beneficiario (US-205)**
  1. Come `tutor1`, apri un tuo beneficiario. **Atteso:** la sezione **Curriculum** con «Nessun CV caricato.» e
     **Carica il CV** (solo PDF, al massimo 5 MB).
  2. Prova con un file che non è un PDF (es. una foto). **Atteso:** «Il CV deve essere un file PDF.»
  3. Carica un PDF. **Atteso:** «CV caricato.», nome e dimensione del file; **Scarica il CV** scarica lo stesso file.
  4. Come `operatore.cc` (o `admin`) apri lo stesso beneficiario. **Atteso:** il CV si scarica, ma non si carica né si
     toglie.
  5. Come `tutor1`, **Sostituisci** con un altro PDF, poi **Togli il CV**. **Atteso:** «CV sostituito.», poi «CV
     tolto.» e di nuovo «Nessun CV caricato.»

## 22. Cataloghi per i documenti reali (Sprint 12)

- [ ] **T-22.1 Comuni e province (US-114)**
  1. Come `admin`, **Amministrazione → Cataloghi**, sezione **Comuni e province**. **Atteso:** nella demo l'elenco è
     già caricato: circa 7900 comuni e 107 province validi oggi, ultimo caricamento valido dal 01/01/2026.
  2. In **Cerca un comune** scrivi `sesto f`. **Atteso:** «Sesto Fiorentino (FI) — Firenze, codice ISTAT 048043, valido
     dal 01/01/2026».
  3. Scarica dal sito dell'ISTAT il file «Elenco dei comuni italiani» (CSV) con il collegamento della sezione. Sceglilo,
     lascia la data di oggi e premi **Controlla il file**. **Atteso:** l'anteprima con i comuni del file e le
     differenze (se l'ISTAT non ha pubblicato variazioni dal 09/11: «Nessuna differenza»).
  4. Prova con un altro file CSV (es. un elenco qualsiasi). **Atteso:** il motivo del rifiuto, per esempio «Il file non
     è l'elenco dei comuni dell'ISTAT: manca la colonna …»; l'elenco non cambia.
  5. Se l'anteprima mostra differenze, premi **Conferma il caricamento**. **Atteso:** «Elenco caricato, valido dal …» e
     lo stato aggiornato; i comuni cambiati compaiono nella ricerca con la versione vecchia («valido dal … al …») e
     quella nuova.

- [ ] **T-22.2 Sedi di competenza, tipi per progetto, enti di presa in carico (US-115)**
  1. Come `admin`, **Amministrazione → Cataloghi**. **Atteso:** le sezioni «Tipi di tirocinio per progetto» (GOL: «Di
     inclusione, Extracurriculare»; gli altri progetti: «Tutti i tipi»), «Sedi di competenza» (Firenze, Borgo San
     Lorenzo, Sesto Fiorentino, con GOL) ed «Enti di presa in carico» (i quattro enti con la tipologia).
  2. Nelle sedi, **Progetti** di «Firenze»: aggiungi POLIS e salva. **Atteso:** «Progetti di «Firenze» salvati.» e
     POLIS nella colonna Progetti. Aggiungi una sede nuova, poi disattivala.
  3. Negli enti, **Dati** di un ente: compila il referente con una mail sbagliata e salva. **Atteso:** l'errore sul
     campo. Correggi e salva. **Atteso:** «Dati di «…» salvati.»
  4. Come `tutor1`, apri la scheda del tirocinio di una segnalazione di GOL (ad esempio quella in tirocinio). **Atteso:**
     nel tipo di tirocinio solo «Di inclusione» ed «Extracurriculare», più il tipo già scelto se era un altro.

- [ ] **T-22.3 Contatti, ente di presa in carico e case manager (US-206)**
  1. Come `tutor1`, **Modifica** di un tuo beneficiario. **Atteso:** la sezione «Contatti» (mail, telefono) e, nelle
     informazioni riservate, «Presa in carico» con l'ente e i quattro dati del case manager, tutti facoltativi.
  2. Scrivi una mail sbagliata nel case manager e salva. **Atteso:** l'errore sul campo. Correggi, scegli «Comune di
     Firenze», compila nome, mail e telefono del case manager e salva. **Atteso:** la scheda li mostra.
  3. Apri la scheda del tirocinio di una segnalazione di GOL di un beneficiario **senza** ente. **Atteso:** «Di
     inclusione (non disponibile)» non si può scegliere e sotto c'è l'elenco dei dati mancanti. Facoltativo, con lo
     screen reader: sul campo «Tipo di tirocinio» si sente anche l'elenco dei dati mancanti.
  4. Con il beneficiario del punto 2, scegli «Di inclusione» nella scheda del tirocinio e salva. **Atteso:** salvata.
     Torna a modificare il beneficiario. **Atteso:** l'ente non si cambia («L'ente non si può cambiare mentre il
     beneficiario ha un tirocinio aperto.») e nome, mail e telefono del case manager sono obbligatori.

- [ ] **T-22.4 Sede di competenza della segnalazione (US-308)**
  1. Come `tutor1`, **Nuova segnalazione** con il progetto GOL. **Atteso:** il campo «Sede di competenza» (Firenze,
     Borgo San Lorenzo, Sesto Fiorentino), obbligatorio: senza sede la segnalazione non parte.
  2. Scegli una sede e invia. **Atteso:** nel dettaglio della segnalazione «Sede di competenza» con la sede scelta e
     nessun comando per cambiarla.
  3. Come `admin` apri la stessa segnalazione. **Atteso:** «Correggi la sede di competenza»; scegli un'altra sede e
     salva. **Atteso:** «Sede di competenza corretta: …» e nella cronologia «Sede di competenza corretta» con la sede
     prima e dopo.
  4. Facoltativo: rendi `tutor2` Coordinatore di GOL (Utenti → progetti) e prova anche come lui.
  5. In **Cataloghi → Sedi di competenza** togli POLIS da «Firenze» (l'avevi aggiunto in T-22.2), poi come `admin`
     apri una segnalazione di POLIS. **Atteso:** «Sede di competenza: Non indicata» e nessun comando per correggerla.

## 23. Indirizzi e documenti reali (Sprint 13)

- [ ] **T-23.1 Indirizzi con il comune (US-1007)**
  1. Come `operatore.cc` apri **Aziende** e modifica «Demo Logistica S.r.l.». **Atteso:** «Indirizzo della sede
     legale» con «Via dell'Esempio 1» (senza «Città Demo») e «Comune della sede legale» con «Sesto Fiorentino (FI)».
  2. Nel comune scrivi `pra`. **Atteso:** dalla seconda lettera compare l'elenco dei comuni e in fondo «Solo i primi
     20 comuni: scrivi altre lettere per trovare quello giusto.». Continua fino a `prato`: **Atteso:** «Prato (PO)» in
     cima. Con la **freccia giù** evidenzia un comune, con **Invio** sceglilo; prova anche **Esc** (chiude l'elenco,
     la seconda volta svuota la casella) e la scelta con il mouse. Facoltativo, con lo screen reader: si sente quanti
     comuni ci sono e quale è evidenziato.
  3. Scrivi un nome senza sceglierlo dall'elenco e salva. **Atteso:** «Comune della sede legale: Scegli il comune
     dall'elenco» e nulla è salvato. Scegli un comune e salva. **Atteso:** salvato; nella cronologia dell'azienda il
     comune prima e dopo.
  4. Come `tutor1` apri la scheda del tirocinio di una segnalazione con l'appuntamento fissato. **Atteso:** la sede ha
     «Indirizzo della sede del tirocinio» e «Comune della sede del tirocinio»; la residenza ha «Comune di residenza»,
     «Via di residenza» e «Numero civico». Una residenza scritta prima come testo libero è nella via, con comune e
     numero civico vuoti, e la residenza compare tra i dati che mancano per l'avvio.
  5. Compila comune, via e numero civico della residenza e il comune della sede, salva e scarica la Convenzione.
     **Atteso:** «residente in Via … 12, Comune (PR)» e la sede del tirocinio «Via …, Comune (PR)».

- [ ] **T-23.2 Fine effettiva del tirocinio e ruolo del tutor aziendale (US-1009)**
  1. Come `tutor1` apri la scheda del tirocinio di una segnalazione con l'appuntamento fissato e aggiungi un tutor
     aziendale. **Atteso:** tra nome e recapito c'è «Funzione o ruolo del tutor aziendale 1», facoltativo, con
     l'esempio «Responsabile di produzione». Scrivi un ruolo e salva. **Atteso:** salvato; riaprendo la scheda il ruolo
     c'è.
  2. Scarica la Convenzione. **Atteso:** «Tutor del soggetto ospitante: Nome, ruolo (recapito).»; senza il ruolo
     «Nome (recapito)».
  3. Avvia il tirocinio e apri **Compila il report di restituzione**. **Atteso:** il primo campo è «Fine effettiva del
     tirocinio», obbligatorio, già compilato con la fine prevista della scheda.
  4. Metti una data prima dell'inizio del tirocinio e invia. **Atteso:** «Fine effettiva del tirocinio: La fine
     effettiva non può precedere l'inizio del tirocinio (gg/mm/aaaa)» nel riepilogo degli errori. Svuota il campo e
     invia. **Atteso:** «Campo obbligatorio».
  5. Metti una data prima della fine prevista, compila il resto e invia. **Atteso:** il report inviato mostra per prima
     la «Fine effettiva del tirocinio» con quella data; la scheda del tirocinio ha ancora la fine prevista di prima.

- [ ] **T-23.3 Convenzione e progetti formativi (US-1008)**
  1. Come `tutor1` apri la scheda del tirocinio di una segnalazione con l'appuntamento fissato, con le date del
     tirocinio (per esempio dal 01/12/2026 al 31/05/2027) e una griglia oraria. **Atteso:** dopo le sospensioni ci sono
     le sezioni «Convenzione» e «Progetti formativi»; sotto la convenzione «Durata: dal 01/12/2026 al 31/05/2027, come
     il tirocinio. La convenzione è per n. 1 tirocinio.».
  2. Scrivi numero, data e data di stipula della convenzione. Premi **Aggiungi progetto formativo**. **Atteso:**
     «Progetto formativo 1» dal 01/12/2026 al 31/05/2027, con la mansione della segnalazione. Cambia la fine al
     28/02/2027, scrivi un dettaglio della mansione e salva. **Atteso:** salvato; sotto il progetto «Durata: 3 mesi.
     Monte ore: … ore.».
  3. Aggiungi un secondo progetto. **Atteso:** «Progetto formativo 2» dal 01/03/2027 al 31/05/2027 con la mansione del
     primo. Metti come inizio il 28/02/2027 e salva. **Atteso:** «Progetto formativo 2: dal: Deve iniziare dopo la fine
     del progetto formativo 1 (28/02/2027)» nel riepilogo degli errori. Rimetti il 01/03/2027, cambia la mansione e
     salva. **Atteso:** salvato, con i due progetti.
  4. Anticipa la fine prevista del tirocinio al 30/04/2027 e salva. **Atteso:** «Progetto formativo 2: al: Il progetto
     finisce dopo la fine prevista del tirocinio (30/04/2027)». Rimetti la data di prima.
  5. Apri la segnalazione. **Atteso:** nella cronologia «Scheda del tirocinio aggiornata» per ogni salvataggio. (L'audit
     con convenzione e progetti, e il dettaglio della mansione solo come «cambiato», è verificato dai test.)
  6. Su un'altra segnalazione con l'appuntamento fissato e la scheda senza convenzione né progetti formativi.
     **Atteso:** in «Avvio del tirocinio» tra i dati mancanti ci sono «La convenzione (numero, data e data di stipula)» e
     «Almeno un progetto formativo»; i collegamenti portano alle due sezioni (decisione del PO dell'11/11).

- [ ] **T-23.4 Modelli dei documenti caricati dall'ADMIN (US-1010)**
  Prepara due file Word di prova: una copia della convenzione scaricata da una scheda con `{NOME_TIROCINANTE}` e una
  riga di testo riconoscibile (per esempio «MODELLO DI PROVA»), e un'altra copia con anche `{CUP}`.
  1. Come `admin` apri **Modelli dei documenti** nel menu «Amministrazione». **Atteso:** la pagina con i segnaposto
     che si possono usare (elenco a scomparsa), il modulo «Carica un modello» e l'elenco «Modelli caricati», vuoto.
  2. Carica il file con `{CUP}` come convenzione del progetto e del tipo di tirocinio di una segnalazione di prova.
     **Atteso:** «File Word (.docx): Il modello usa segnaposto che NEXUS non conosce: {CUP}» e nulla è caricato. Prova
     anche un PDF: **Atteso:** «Il file deve essere un documento Word .docx…».
  3. Carica il file giusto con il nome «Convenzione di prova» e «Tutti gli enti». **Atteso:** «Modello «Convenzione di
     prova» caricato.» e il modello nell'elenco come «Attivo», con progetto, tipo e «Tutti gli enti»; il tipo si sceglie
     solo tra quelli ammessi dal progetto.
  4. Come `tutor1` scarica la convenzione della segnalazione. **Atteso:** il documento ha «MODELLO DI PROVA» e il nome
     del tirocinante.
  5. Come `admin` carica un secondo modello con le stesse condizioni («Convenzione di prova bis»). Come `tutor1`
     **Atteso:** sopra il pulsante della convenzione compare «Modello della convenzione»; senza scegliere, «Scegli
     prima il modello…»; scelto un modello, il download parte con quello.
  6. Come `admin` disattiva i due modelli. Come `tutor1` **Atteso:** la tendina sparisce e la convenzione torna al
     modello generico. Prova anche «Sostituisci il file» e «Scarica il file» su un modello.

## 24. Proroghe, motivi di chiusura e documenti reali (Sprint 14)

- [x] **T-24.1 Motivo di chiusura del tirocinio (US-1103)**
  1. Come `admin` apri **Cataloghi**. **Atteso:** la sezione «Motivi di chiusura del tirocinio» con «Chiusura
     regolare», «Interruzione anticipata per volontà dell'azienda» e «… del destinatario». Prova a disattivare
     «Chiusura regolare». **Atteso:** l'operazione è rifiutata con la spiegazione.
  2. Come `tutor1` apri il report di restituzione di un tirocinio avviato. Metti come fine effettiva una data
     **prima** della fine prevista. **Atteso:** compaiono «Motivo dell'interruzione anticipata», con le interruzioni del
     catalogo, e «Descrizione dell'interruzione», entrambi obbligatori; senza compilarli l'invio è rifiutato con il
     riepilogo degli errori.
  3. Rimetti la fine prevista. **Atteso:** i due campi spariscono. Torna a una data anticipata, scegli il motivo,
     scrivi la descrizione e invia. **Atteso:** il report inviato mostra il «Motivo di chiusura» e la «Descrizione
     dell'interruzione»; nella cronologia della segnalazione la chiusura comincia con il motivo.
  4. Su un altro tirocinio invia il report con la fine effettiva uguale alla prevista. **Atteso:** «Motivo di
     chiusura: Chiusura regolare», senza averlo scelto.

- [x] **T-24.2 Proroga del tirocinio (US-1012)**
  1. Come `tutor1` apri la scheda di una segnalazione con l'appuntamento fissato (tirocinio non ancora avviato).
     **Atteso:** dopo «Progetti formativi» non c'è la sezione «Proroghe».
  2. Apri la scheda di un tirocinio avviato. **Atteso:** la sezione «Proroghe» con «Nessuna proroga.» e il pulsante
     «Aggiungi proroga».
  3. Premi «Aggiungi proroga». **Atteso:** compare «Proroga 1» con la data di inizio già proposta al giorno dopo la
     fine prevista. Spostala di qualche giorno più avanti, compila numero, data della convenzione, data di stipula e
     data di fine; con «Aggiungi progetto formativo alla proroga 1» aggiungi un progetto. **Atteso:** il progetto parte
     con le date della proroga e la mansione della segnalazione; nella sezione «Convenzione» compare «Con le proroghe
     il tirocinio finisce il …».
  4. Prova a salvare con la proroga che inizia il giorno di fine della convenzione, oppure con il progetto della
     proroga che inizia prima della proroga. **Atteso:** il salvataggio è rifiutato e il riepilogo degli errori
     indica il campo, per esempio «Proroga 1: dal: Deve iniziare dopo la fine della convenzione (…)».
  5. Correggi e salva. **Atteso:** sotto il progetto della proroga compaiono durata e monte ore; il monte ore del
     tirocinio non conta i giorni tra la fine della convenzione e l'inizio della proroga. Nella cronologia della
     segnalazione c'è «Scheda del tirocinio aggiornata». (L'audit con la proroga e i suoi progetti è verificato dai
     test.)
  6. Sposta la «Data di fine prevista» dopo l'inizio della proroga e salva. **Atteso:** l'errore è sulla data di fine
     prevista: «Deve finire prima dell'inizio della proroga 1 (…)».
  7. Apri il report di restituzione dello stesso tirocinio. **Atteso:** la fine effettiva è precompilata con la fine
     della proroga; con la fine della convenzione iniziale compare il motivo dell'interruzione anticipata.
  8. Dopo l'invio del report riapri la scheda. **Atteso:** la proroga si legge ma non si modifica più.

- [x] **T-24.3 Intestazione e avviso dei documenti per progetto (US-1011)**
  1. Come `admin` apri **Cataloghi**. **Atteso:** la sezione «Dati dei documenti dei progetti», con ogni progetto,
     «Nessuna intestazione» e «Testo predefinito».
  2. Premi «Modifica» su GOL. **Atteso:** il modulo si apre con il focus sul titolo; il «Riferimento all'avviso» ha
     già il testo predefinito (Avviso pubblico n. 10). Scrivi l'intestazione «Firenze in Rete 2 – Codice 9014358 – CUP
     B81D24000440006» e salva. **Atteso:** l'esito «Dati dei documenti di «GOL» salvati.» e la riga aggiornata.
  3. Riapri GOL, svuota il riferimento all'avviso e salva. **Atteso:** la colonna «Avviso» torna a «Testo
     predefinito».
  4. Apri **Modelli dei documenti** e il riquadro «Segnaposto che i modelli possono usare». **Atteso:** i segnaposto
     sono divisi per gruppo (Segnalazione e progetto, Soggetto promotore, Ente di presa in carico, Soggetto ospitante,
     Tirocinante, Tirocinio e orario, Convenzione, Progetto formativo, Chiusura), ognuno con la sua descrizione.

- [x] **T-24.4 Documenti per convenzione e progetto, relazione finale (US-1011)**

  Prima della prova: i dati del soggetto promotore di GOL in «Cataloghi» (T-24.6). Senza modelli caricati i documenti
  usano il modello generico di NEXUS.
  1. Come `tutor1` apri la scheda di una segnalazione con la convenzione e due progetti formativi salvati.
     **Atteso:** la sezione «Documenti» ha tre gruppi: «Convenzione» con «Scarica la Convenzione (.docx)»,
     «Progetti formativi» con un pulsante per ogni progetto, «Relazione finale» con «Si scarica a tirocinio chiuso…»
     e nessun pulsante.
  2. Scarica la Convenzione. **Atteso:** il file `Convenzione-segnalazione-<n>.docx` riporta l'intestazione di GOL
     (T-24.3), numero e date della convenzione, il riferimento all'avviso e i dati del promotore di GOL (T-24.6).
  3. Scarica il Progetto Formativo 2. **Atteso:** il file `Progetto-formativo-2-segnalazione-<n>.docx` riporta il
     progetto 2 con le sue date, mesi, ore e mansione, e il numero della convenzione.
  4. Sul tirocinio con la proroga (T-24.2) scarica «Scarica la Convenzione della proroga 1» e «Proroga 1: scarica il
     Progetto Formativo 1». **Atteso:** numero e date sono quelli della proroga; nella cronologia della segnalazione
     «Documento scaricato» dice «Progetto Formativo 1, proroga 1».
  5. Dopo l'invio del report di restituzione riapri la scheda. **Atteso:** nel gruppo «Relazione finale» c'è
     «Scarica la Relazione finale (.docx)»; il documento riporta la fine effettiva, i mesi del tirocinio, il motivo di
     chiusura (con la descrizione, se l'interruzione è anticipata), la sede di competenza e la data di chiusura.
  6. Usa la tastiera: **Atteso:** ogni pulsante si raggiunge con Tab e l'esito del download si legge sotto i gruppi
     («Documento scaricato: …»), mentre il focus resta sul pulsante.

- [x] **T-24.5 Modelli reali di GOL (EN-8)**

  Prima della prova: i dati del promotore di GOL (T-24.6) e i 6 modelli preparati in `documenti_base/modelli-nexus/`
  (fuori dal repository).
  1. Come `admin` apri **Modelli dei documenti** e il riquadro dei segnaposto. **Atteso:** nel gruppo «Ente di presa
     in carico» ci sono le sette caselle della tipologia («Casella della tipologia «Comune»…», fino ad «Altro
     soggetto»).
  2. Carica i 6 modelli, ognuno con il suo documento, il progetto GOL, il tipo (Extracurriculare o Di inclusione) e
     nessun ente:
     - `GOL-Extracurriculare-Convenzione.docx`, `GOL-Extracurriculare-Progetto-formativo.docx`,
       `GOL-Extracurriculare-Relazione-finale.docx`;
     - `GOL-Inclusione-Convenzione.docx` (Allegato A), `GOL-Inclusione-Progetto-formativo.docx` (Allegato B),
       `GOL-Inclusione-Relazione-finale.docx` (Allegato C).

     **Atteso:** tutti accettati, senza segnaposto sconosciuti.
  3. Come `tutor1` scarica Convenzione e Progetto Formativo di un tirocinio Extracurriculare di GOL. **Atteso:** il
     modello della Regione con loghi, articoli e formattazione originali (grassetti, elenchi, piè di pagina con
     l'intestazione del progetto) e i dati compilati: promotore, ospitante, tirocinante, convenzione, progetto
     formativo, giorni a caselle, fasce per giorno su una riga, polizze INAIL e RC. Il bollo dice solo «non è
     soggetta».
  4. Scarica i documenti di un tirocinio Di inclusione. **Atteso:** nell'Allegato B il sesso e la tipologia dell'ente
     a caselle (☒ su «Comune» per il Comune di Firenze, su «Società della Salute» per una SdS), referente dell'ente e
     case manager, e in fondo la firma «Il Tirocinante» con il nome; nell'Allegato A l'ente con il suo rappresentante.
  5. A tirocinio chiuso scarica le due relazioni finali. **Atteso:** nell'Extracurriculare il motivo di chiusura (e la
     descrizione dell'interruzione) in testa alla «Valutazione complessiva», i mesi e la fine effettiva; nell'Allegato
     C la durata fino alla fine effettiva, con luogo (sede di competenza) e data di chiusura.
  6. Apri i documenti in Word. **Atteso:** si aprono senza avvisi di contenuto illeggibile.

- [x] **T-24.6 Dati del promotore e variabili per progetto (US-1013)**

  Da fare prima di T-24.4 e T-24.5: i dati del promotore servono ai documenti.
  1. Come `admin` apri **Cataloghi** → «Dati dei documenti dei progetti». **Atteso:** le colonne «Promotore» («Non
     indicato») e «Variabili» («Nessuna»).
  2. Premi «Modifica» su GOL. **Atteso:** oltre a intestazione e avviso, i gruppi «Soggetto promotore», «Legale
     rappresentante del promotore», «Assicurazioni» e «Variabili del progetto».
  3. Inserisci i dati del promotore dai modelli della cooperativa (denominazione, sede, codice fiscale, telefono, mail,
     PEC, legale rappresentante con ruolo, luogo e data di nascita, posizione INAIL, compagnia, numero e scadenza della
     polizza RC) e salva. **Atteso:** l'esito «Dati dei documenti di «GOL» salvati.» e la denominazione nella colonna
     «Promotore».
  4. Riapri GOL e scrivi una PEC sbagliata (`pec-sbagliata`). **Atteso:** il riepilogo degli errori con il link al
     campo PEC; correggila e salva.
  5. Premi «Aggiungi una variabile»: nome `prova`, valore «Valore di prova», e salva. **Atteso:** il nome diventa
     `PROVA` e la colonna «Variabili» lo riporta. Riapri: il nome non si modifica più. Prova anche il nome `PROMOTORE`.
     **Atteso:** l'errore «PROMOTORE è già un segnaposto di NEXUS».
  6. In **Modelli dei documenti** il riquadro dei segnaposto ha il gruppo «Variabili del progetto «GOL…»» con `PROVA`.
     Carica per GOL un .docx che contiene `{PROVA}`. **Atteso:** accettato; lo stesso file per un altro progetto è
     rifiutato perché `{PROVA}` è sconosciuto.
  7. Torna in Cataloghi e togli la variabile `PROVA`. **Atteso:** il salvataggio è rifiutato: la variabile è usata dal
     modello appena caricato.
  8. In Modelli dei documenti disattiva il modello di prova, poi togli `PROVA` dai Cataloghi. **Atteso:** ora si
     salva. Riattiva il modello. **Atteso:** rifiutato, perché `{PROVA}` non è più un segnaposto noto; il modello
     resta disattivato.

## 25. Database attuale e aziende (Sprint 15)

- [x] **T-25.1 Aziende da completare (US-508)**

  Le aziende del database attuale arriveranno con l'importazione (US-1309). Nella demo ce ne sono due dimostrative:
  «Demo Bar del Centro», senza partita IVA, e «Azienda senza nome n. 90001», senza nome né partita IVA.
  1. Come `operatore.cc` apri **Aziende**. **Atteso:** per le due aziende, nella colonna «Partita IVA» c'è «Da
     completare» al posto degli zeri; accanto ad «Azienda senza nome n. 90001» c'è anche «Da completare».
  2. Spunta «Solo le aziende da completare». **Atteso:** restano solo le due aziende e l'indirizzo della pagina
     contiene `daCompletare=1`; con il tasto Indietro torna l'elenco completo.
  3. Apri «Azienda senza nome n. 90001». **Atteso:** sotto il titolo «P.IVA da completare» e l'avviso «Da completare:
     mancano la ragione sociale e la partita IVA…»; nel modulo i due campi sono vuoti, con la spiegazione, e il
     telefono è quello salvato.
  4. Premi «Salva modifiche» senza compilarli. **Atteso:** il riepilogo degli errori con i due campi. Scrivi
     «Azienda senza nome n. 5» e «00000000000». **Atteso:** i messaggi «Inserisci la ragione sociale vera…» e
     «Inserisci la partita IVA vera…».
  5. Inserisci un nome e una partita IVA veri (11 cifre, non usata da altre aziende) e salva. **Atteso:** «Modifiche
     salvate.», il titolo diventa il nome nuovo, sotto c'è la partita IVA e l'avviso sparisce; l'azienda non compare
     più tra quelle da completare.
  6. Aggiungi a «Demo Bar del Centro» una mansione con la tipologia e la zona di una segnalazione da abbinare. Apri
     quella segnalazione e, tra le mansioni compatibili, premi «Dettagli» sulla mansione del bar. **Atteso:** «Partita
     IVA: Da completare».

- [x] **T-25.2 Categoria merceologica e attività (US-509)**
  1. Come `admin` apri **Cataloghi**. **Atteso:** dopo «Tipologie di mansione» la sezione «Categorie merceologiche»
     con 53 voci attive, tra cui «Albergo», «Ristorante / Trattoria / Bistrot» e «Pulizie e facchinaggio».
  2. Aggiungi «Agenzia immobiliare». **Atteso:** la voce compare attiva nell'elenco.
  3. Come `operatore.cc` apri **Aziende**. **Atteso:** la colonna «Categoria» dopo la partita IVA: le aziende
     dimostrative hanno una categoria (per esempio «Demo Ristorazione S.n.c.» → «Ristorante / Trattoria / Bistrot»).
  4. Nel menu «Categoria merceologica» scegli «Bar / Pub». **Atteso:** l'elenco si aggiorna subito, mostra solo «Demo
     Bar del Centro» e l'indirizzo contiene `categoria=`; torna a «Tutte le categorie».
  5. Apri «Demo Logistica S.r.l.». **Atteso:** nel modulo «Categoria merceologica» («Trasporto merci / Traslochi /
     Imballaggi») e «Attività» («Logistica e magazzino»). Scegli «Agenzia immobiliare», scrivi un'altra attività e
     salva. **Atteso:** «Modifiche salvate.» e la categoria nuova nell'elenco.
  6. Come `admin` disattiva «Agenzia immobiliare» nei Cataloghi. Come `operatore.cc` riapri «Demo Logistica S.r.l.».
     **Atteso:** la categoria resta «Agenzia immobiliare» e il salvataggio riesce; in un'altra azienda il menu non la
     propone più, né la propone il filtro dell'elenco.
  7. In una segnalazione da abbinare, premi «Dettagli» su una mansione di un'azienda dimostrativa. **Atteso:** tra i
     dati dell'azienda «Categoria merceologica» e «Attività».

- [x] **T-25.3 Referenti, recapiti e sede operativa (US-510)**

  Sulla demo il referente che le aziende avevano prima diventa il primo referente, senza ruolo. Le due aziende
  dimostrative senza referente ne ricevono uno con il ruolo.
  1. Come `admin` apri **Cataloghi**. **Atteso:** dopo «Categorie merceologiche» c'è la sezione «Ruoli dei referenti»
     con 12 voci attive, tra cui «Titolare», «Responsabile del personale» e «Legale rappresentante».
  2. Come `operatore.cc` apri **Aziende**. **Atteso:**
     - la colonna «Referente» mostra il primo referente: per esempio «Referente Bar» per «Demo Bar del Centro»;
     - per «Azienda senza nome n. 90001» mostra «Centralino», cioè il ruolo, perché il nome manca.
  3. Apri «Demo Logistica S.r.l.». **Atteso:**
     - il modulo è diviso in «Sede legale», «Sede operativa», «Recapiti dell'azienda» e «Referenti»;
     - la sede operativa è «Via del Magazzino 10», «Prato (PO)»;
     - tra i recapiti ci sono anche «Cellulare», «Fax» e «Seconda email»;
     - «Referente 1» è il referente di prima.
  4. Scegli per il referente 1 il ruolo «Titolare». Premi «Aggiungi referente». **Atteso:** compare «Referente 2» e il
     cursore è nel suo nome.
  5. Lascia vuoto il nome, scrivi solo il telefono del referente 2 e salva. **Atteso:** il riepilogo «Referente 2:
     nome: Inserisci il nome o scegli il ruolo»; il collegamento porta al campo.
  6. Scegli per il referente 2 il ruolo «Responsabile del personale», scrivi il cellulare e il fax dell'azienda e
     salva. **Atteso:**
     - «Modifiche salvate.»;
     - nell'elenco delle aziende «Referente Logistica e un altro» (o il nome del referente 1 seguito da «e un altro»).
  7. Riapri l'azienda e premi «Togli il referente 2». **Atteso:** il gruppo sparisce e il cursore è su «Aggiungi
     referente». Salva.
  8. In una segnalazione da abbinare, premi «Dettagli» su una mansione di «Demo Logistica S.r.l.». **Atteso:**
     - «Sede operativa: Via del Magazzino 10, Prato (PO)»;
     - cellulare e fax;
     - i referenti, ognuno con il ruolo e i recapiti.

- [x] **T-25.4 Importazione dal database attuale, in prova (US-1309)**

  Si fa sul PC, non sulla demo: il file Access ha dati personali e sulla demo restano i dati dimostrativi.
  L'importazione vera si fa con il passaggio in produzione (US-1306).
  1. Segui la procedura dell'[analisi](../analisi/database-attuale.md), §9.1. **Atteso:** il comando finisce da solo
     in pochi secondi; nel log c'è la riga «Importazione dal database attuale: aziende 13799 lette, 13799 nuove…».
  2. Apri `documenti_base/nexus.mdb-resoconto.txt`. **Atteso:**
     - i conteggi come nella tabella del §9.3;
     - le sezioni «Da rivedere» con i numeri di Access e i collegamenti `/aziende/…`;
     - nessun nome di azienda o di persona, recapito o nota.
  3. Tra le «Chiamate con possibili nomi di beneficiari» controlla in Access quelle che hanno davvero nome e cognome,
     insieme alle 7 dell'analisi (§7, 4b).
  4. Ripeti il comando. **Atteso:** «0 nuove» per aziende e chiamate.
  5. Facoltativo, con il frontend in locale (`pnpm dev`) e l'utente `operatore.cc`: apri un'azienda del resoconto.
     **Atteso:**
     - la partita IVA è da completare;
     - ci sono i referenti con il ruolo;
     - nel diario c'è la nota con la data di Access e l'autore «Database attuale».

- [x] **T-25.5 Una mansione per più segnalazioni, una per tipo di tirocinio (US-605)**

  Nella demo la segnalazione n. 4 (GOL, Extracurriculare) ha la proposta della mansione «Magazziniere reparto
  spedizioni». La n. 3 (POLIS, in lavorazione, in carico a `operatore.cc`) è Curriculare.
  1. Come `tutor1` apri **Nuova segnalazione**. **Atteso:**
     - c'è il menu «Tipo di tirocinio», obbligatorio, spento finché non scegli il progetto;
     - scelto GOL, propone solo i tipi ammessi dal progetto.
     Scegli «Di inclusione» per un beneficiario senza case manager e invia. **Atteso:** l'errore sul tipo dice che
     cosa manca nella scheda del beneficiario.
  2. Come `operatore.cc` apri la segnalazione n. 3. **Atteso:** nei dati c'è «Tipo di tirocinio: Curriculare».
  3. Tra le mansioni compatibili scegli «Tutte le zone» e «Tutte le tipologie». **Atteso:**
     - «Magazziniere reparto spedizioni» compare con l'avviso «Già assegnata alla segnalazione n. 4
       (Extracurriculare)»;
     - l'avviso c'è anche in «Dettagli»;
     - c'è anche nella conferma della proposta.
  4. Conferma la proposta. **Atteso:**
     - la proposta riesce;
     - nella scheda di «Demo Logistica S.r.l.», tra le mansioni, lo stato è «Assegnata – segnalazioni n. 3
       (Curriculare), n. 4 (Extracurriculare)».
  5. Come `tutor2`, sulla segnalazione n. 3 premi «Cambia il tipo», scegli «Extracurriculare» e salva. **Atteso:**
     l'errore dice che sulla mansione c'è già la segnalazione n. 4 (Extracurriculare). Premi «Annulla»: il focus
     torna su «Cambia il tipo».
  6. Come `tutor2` rifiuta la proposta della n. 3. **Atteso:** la mansione resta assegnata alla n. 4, e lo stato
     nelle mansioni dell'azienda torna «Assegnata – segnalazione n. 4 (Extracurriculare)».
  7. Se trovi una segnalazione senza tipo, aprila come `operatore.cc`. **Atteso:**
     - «Tipo di tirocinio: Non indicato»;
     - sopra le mansioni l'avviso che il tipo lo indica il Tutor;
     - i pulsanti «Proponi» spenti.

## 26. Backup del database (Sprint 16)

Si fanno dopo il deploy di US-1302 e la preparazione del README, «Backup del database», punti 1–5: contenitore su IONOS,
chiavi age, variabili nel `.env` e `nexus-deploy` aggiornato. Sulla demo ci sono solo dati dimostrativi.

- [x] **T-26.1 Backup subito e stato (US-1302)**
  1. Su GitHub apri Actions → «Backup del database» → *Run workflow*, scegli «backup adesso». **Atteso:**
     - il run è verde;
     - nel log ci sono i passi (salvataggio di nexus e keycloak, cifratura, caricamento, verifica) e la riga «OK: …»
       con il nome del file e la dimensione;
     - nessun nome, email o altro dato della demo.
  2. Rilancia il workflow con «stato». **Atteso:**
     - «Configurazione: completa»;
     - «Ultimo backup riuscito» con l'ora del punto 1;
     - «Blocco: GOVERNANCE fino al …», 30 giorni dopo;
     - nessun avviso, e in fondo «OK».
  3. Nella console di IONOS apri il contenitore. **Atteso:** c'è il file `nexus/AAAA/MM/nexus-….tar.age`.
  4. Apri le proprietà del file. **Atteso:** il blocco è *Governance*, fino a 30 giorni dopo il backup. Non serve
     provare a cancellarlo: con *Governance* tu puoi farlo, scavalcando il blocco, e il backup andrebbe perso.

- [x] **T-26.2 Ripristino di prova sul PC (US-1302)**
  1. Scarica dalla console di IONOS il file del punto T-26.1.
  2. Sul PC, in WSL, nella cartella del progetto: `backup/ripristino-di-prova.sh <file scaricato>
     ~/nexus-backup-chiave.txt`. **Atteso:**
     - «Impronte corrette.» e l'indice con la data e la versione;
     - le righe per tabella, simili a quelle della demo (per esempio `company` e `ticket` non a zero);
     - «Ultima migrazione: V49» (o la più recente);
     - gli utenti di Keycloak del realm `nexus`;
     - in fondo «Fatto: il ripristino riesce».
  3. Ripeti con una chiave diversa (`age-keygen -o /tmp/altra.txt`, poi `/tmp/altra.txt` al posto della tua).
     **Atteso:** «non riesco a decifrare l'archivio», e nessun database ripristinato.

- [x] **T-26.3 Controllo del mattino (US-1302, US-1311)**

  Riscritta con US-1311: il controllo delle 9 lo fa Healthchecks.io, GitHub resta come seconda rete. Si fa il giorno
  dopo T-73.3.
  1. Dopo le 9, su Healthchecks.io apri il controllo «Backup NEXUS». **Atteso:** i segnali di partenza e di riuscita
     della notte, verso le 3:30; il controllo risulta riuscito e non è arrivata nessuna email.
  2. Apri Actions → «Backup del database». **Atteso:** un run pianificato verde con l'esito del backup delle 3:30 e
     «Segnale a Healthchecks.io: inviato». GitHub può ritardarlo di ore: il 22/11 è partito alle 17:06.
  > Nota (27/12): riuscita.
  > - Passo 1, dal PO: su Healthchecks.io il controllo è verde, i segnali della notte sono arrivati e non è arrivata
  >   nessuna email.
  > - Passo 2, dal team: il controllo l'ha fatto il run pianificato 52128698810 delle 16:16, su `b677792`, con
  >   «Segnale a Healthchecks.io: inviato», «Ultimo backup riuscito: 27/12/2026 03:30», «Blocco: GOVERNANCE fino al
  >   26/01/2027 03:30» e «OK». L'indirizzo del segnale non compare nel log.
  > - L'altro run pianificato, delle 15:27, si è fermato al passo «Solo alle 9, ora italiana», come previsto con l'ora
  >   solare. GitHub ha fatto partire il run delle 9:07 con circa 7 ore di ritardo.

## 27. Passaggio in produzione (Sprint 16)

Si fanno subito dopo lo script del passaggio (README, «Passaggio in produzione»), sul sito vero, con i dati veri: nelle
note scrivi solo numeri e codici, mai nomi o recapiti.

- [x] **T-27.1 Primo accesso dell'ADMIN (US-1306)**
  1. Entro qualche minuto dal passo 7 dello script controlla la casella di `NEXUS_ADMIN_EMAIL`. **Atteso:** l'email
     di Keycloak per impostare la password. Se non arriva, usa «Password dimenticata?» nella pagina di accesso.
  2. Imposta la password e accedi. **Atteso:** sei dentro come ADMIN.
  3. Apri «Utenti». **Atteso:** ci sei solo tu, con il ruolo ADMIN.
  4. Prova ad accedere come `tutor1` con la password della demo. **Atteso:** l'accesso è rifiutato: l'utente non
     esiste più.
  > Nota (24/11): riuscita dal PO, subito dopo il passaggio.

- [x] **T-27.2 Dati della produzione (US-1306)**
  1. Apri la bacheca e l'elenco delle segnalazioni. **Atteso:** sono vuoti.
  2. Apri «Aziende». **Atteso:**
     - 13.799 aziende, quelle del database attuale; nessuna azienda «Demo»;
     - con «Solo le aziende da completare» restano quelle senza partita IVA o senza nome.
  > Nota (24/11): le aziende ci sono, ma l'elenco le carica tutte insieme ed è troppo lento. Il PO chiede le pagine:
  > US-513, prove T-32.
  3. Apri un'azienda con una nota di Access. **Atteso:** nel diario la nota ha la data di Access e l'autore «Database
     attuale».
  4. Apri i Cataloghi. **Atteso:** progetti, tipologie di mansione, sedi, enti, comuni e i 6 modelli dei documenti
     sono quelli della demo. Correggi o disattiva le voci che la pulizia ha elencato come dimostrative.
  > Nota (24/11): riuscita dal PO, con la nota di Access nel diario e i Cataloghi controllati. La velocità dell'elenco
  > delle aziende si prova con T-32, dopo il deploy di US-513.

- [x] **T-27.3 Backup della produzione (US-1302, US-1306)**
  1. Il giorno dopo il passaggio, alle 9, controlla Actions → «Backup del database». **Atteso:** verde, con il backup
     della notte.
  > Nota (25/11): riuscita, con il controllo «stato» lanciato a mano alle 9:25 (run 45576089761): backup delle 3:30,
  > 4,3 MB, cifrato, bloccato su IONOS fino al 25/12; release in esecuzione `8139e84`.

- [x] **T-27.4 Console di Keycloak solo dal tunnel (US-1306, controllo ASVS del 24/11)**
  1. Prima del deploy della seconda PR di US-1306, sul server: `sudo bash keycloak-admin-tunnel.sh` (README, «Console
     di Keycloak»). **Atteso:** «impostato: il realm master risponde come http://localhost:8081».
  2. Dopo il deploy, dal PC: `ssh -L 8081:127.0.0.1:8081 <server>`, poi apri `http://localhost:8081/admin` e accedi
     come `admin`. **Atteso:** la console si apre; in «Users» del realm nexus vedi gli utenti.
  3. Senza tunnel apri `https://auth.portalenexus.it/realms/master/account`. **Atteso:** «Accesso non consentito».
  4. Esci e rientra in NEXUS. **Atteso:** l'accesso funziona come prima.
  > Nota (24/11): riuscita dal PO, con lo script eseguito prima del deploy di `388e8c2`.

## 28. Avvisi di fine tirocinio (Sprint 16)

Si fanno sulla demo dopo il deploy di US-1203, come `tutor1`, con un tirocinio avviato. Se non ce n'è uno: porta una
segnalazione fino all'appuntamento, compila la scheda con inizio un mese fa e avvia il tirocinio (T-16.2).

- [x] **T-28.1 Blocco delle nuove segnalazioni (US-1203)**
  1. Nella scheda del tirocinio metti come fine prevista **ieri** e salva.
  2. Apri «Nuova segnalazione». **Atteso:**
     - al posto del modulo c'è «Prima chiudi i tirocini finiti»;
     - c'è il collegamento «Segnalazione n. …, fine prevista il …» con la data di ieri, e porta alla segnalazione.
  3. Dalla bacheca prova a candidare un beneficiario a un annuncio. **Atteso:** lo stesso avviso, niente modulo.
  4. Accedi come `tutor2` e apri «Nuova segnalazione». **Atteso:** il modulo c'è: il blocco vale solo per `tutor1`.
  5. Torna `tutor1` e metti come fine prevista **oggi**. **Atteso:** «Nuova segnalazione» mostra di nuovo il modulo.

- [x] **T-28.2 Proroga e chiusura (US-1203)**
  1. Rimetti la fine prevista a ieri. **Atteso:** «Nuova segnalazione» è di nuovo bloccata.
  2. Registra una proroga di un mese. **Atteso:** il modulo torna.
  3. Facoltativo: chiudi il tirocinio con il report di restituzione. **Atteso:** anche così il blocco non c'è.

- [x] **T-28.3 Avvisi del mattino (US-1203)**
  1. Su un tirocinio in corso metti come fine prevista il giorno fra **7 giorni** e salva.
  2. La mattina dopo, dalle 8, controlla le notifiche di `tutor1` e la sua casella. **Atteso:**
     - la notifica «Il tirocinio della segnalazione n. … sta per finire: la convenzione è in chiusura…»;
     - la stessa email, con oggetto «PORTALE NEXUS - Segnalazione n. …».

     Se `tutor1` ha un indirizzo finto, dagli prima un indirizzo vero dal suo profilo (README, US-110).
  3. Nella cronologia della segnalazione. **Atteso:** «Avviso di fine tirocinio al Tutor».
  4. Ricontrolla dopo le 8 del giorno dopo. **Atteso:** nessun altro avviso, perché il prossimo è a 3 giorni dalla
     fine.

## 29. Testi dei messaggi (Sprint 16)

Si fanno sulla demo dopo il deploy di US-1204, come `admin`. Alla fine ripristina i testi cambiati: la configurazione
passa in produzione così com'è.

- [x] **T-29.1 Pagina e testi distinti (US-1204)**
  1. Nel menu di amministrazione apri «Testi dei messaggi». **Atteso:** due gruppi, «Notifiche» ed «Email del cambio
     di indirizzo»; ogni messaggio dice a chi va e quando parte.
  2. Apri «Proposta di tirocinio». **Atteso:**
     - tre campi: testo nell'app, oggetto (parte distintiva), testo dell'email;
     - l'anteprima dell'oggetto è «PORTALE NEXUS - Segnalazione n. 12 - Nuova proposta di tirocinio»;
     - l'anteprima dell'email finisce con collegamento, avvertenza e «Portale Nexus».
  3. Cambia il testo nell'app in «Prova: proposta per la n. {numero}» e salva. **Atteso:** «Testo salvato.» e, nel
     sommario, «Testi cambiati».
  4. Come `operatore.cc` fai una proposta su una segnalazione di `tutor1`; come `tutor1` apri le notifiche. **Atteso:**
     la notifica dice «Prova: proposta per la n. …»; l'email, se `tutor1` ha un indirizzo vero, ha il testo di sempre e
     l'oggetto con «Nuova proposta di tirocinio».

- [x] **T-29.2 Controlli (US-1204)**
  1. Nel testo dell'email scrivi «Ciao {nome}» e salva. **Atteso:** il campo dice che si può usare solo {numero}.
  2. Scrivi «Proposta {numero» e salva. **Atteso:** il campo parla delle parentesi graffe.
  3. Svuota l'oggetto e salva. **Atteso:** «Scrivi il testo».
  4. Accedi come `tutor1` e apri `/testi`. **Atteso:** la pagina non c'è per il Tutor.

- [x] **T-29.3 Ripristino (US-1204)**
  1. Come `admin`, sul testo nell'app cambiato al T-29.1, premi «Ripristina il testo predefinito». **Atteso:**
     «Ripristinato il testo predefinito.», il campo torna al testo di prima e «Testi cambiati» sparisce.
  2. Apri «Codice per il nuovo indirizzo email». **Atteso:** due campi, oggetto e testo, con i segnaposto {codice} e
     {ora}; l'anteprima dell'oggetto non ha il numero della segnalazione.


## 30. Aggiornamento a PostgreSQL 19 (Sprint 17)

Si fanno con l'aggiornamento della demo (README, «Aggiornare PostgreSQL»). Nelle note solo numeri e codici.

- [x] **T-30.1 Prova sul backup vero, sul PC (EN-10)**
  1. Scarica dalla console di IONOS l'ultimo backup della demo.
  2. In WSL, nella cartella del progetto aggiornata a `main`: `backup/ripristino-di-prova.sh --tieni <file scaricato>
     ~/nexus-backup-chiave.txt`. **Atteso:**
     - «PostgreSQL temporaneo (postgres:19.0-alpine, …)»;
     - le righe per tabella, «Ultima migrazione: V51» e gli utenti di Keycloak, come nel ripristino del 23/11;
     - in fondo «Fatto: il ripristino riesce».
  3. Lascia il database acceso: lo uso per avviare backend e Keycloak sulla 19, poi lo spengo io.

- [x] **T-30.2 Aggiornamento sul server (EN-10)**
  1. `sudo bash aggiorna-postgresql.sh prepara`, con «SI». **Atteso:**
     - i passi da 1 a 7 senza errori;
     - al passo 7 «Stessi numeri:», con tabelle, righe, trigger, «ultima migrazione: V51» e utenti di Keycloak;
     - in fondo «Fatto: la PostgreSQL 19 è pronta».
  2. Deploy di `main` dalle Actions. **Atteso:** il run è verde e il sito risponde.
  3. `sudo bash aggiorna-postgresql.sh verifica`. **Atteso:** «Stessi numeri di prima dell'aggiornamento», il backup
     riuscito e «Blocco: GOVERNANCE fino al …».
  4. Si fa una volta sola. **Atteso:** rilanciato dopo, `prepara` si ferma al passo 1 con «PostgreSQL è già alla 19:
     niente da aggiornare», senza fermare il sito né toccare i dati.

- [x] **T-30.3 La demo sulla 19 (EN-10)**
  1. Accedi come `tutor1`. **Atteso:** le segnalazioni di prima, con lo stesso stato.
  2. Esci e rientra come `operatore.cc`: «Aziende» è del Call Center e dell'ADMIN, il Tutor non ce l'ha. Apri
     un'azienda e aggiungi una nota al diario. **Atteso:** la nota si salva e compare.
  3. Esci e rientra come `admin`, poi apri «Utenti». **Atteso:** gli utenti di prima.

- [x] **T-30.4 Backup della notte sulla 19 (EN-10)**
  1. Il giorno dopo l'aggiornamento, verso le 9:30, apri Actions → «Backup del database». **Atteso:** il run delle
     9:07 è verde, con il backup delle 3:30 (può partire in ritardo, come il 22/11).
  > Nota (24/11): backup delle 3:30 riuscito sulla 19 (1 MB, blocco fino al 24/12). Il controllo pianificato non era
  > ancora partito alle 9:40: lo stesso controllo, lanciato a mano alle 9:08 («stato»), è verde.

## 31. Sessione attiva finché NEXUS è aperto (Sprint 17)

Si fanno dopo il deploy di US-1310, con un utente qualsiasi.

- [x] **T-31.1 Pagina aperta in secondo piano (US-1310)**
  1. Accedi a NEXUS, poi passa a un'altra scheda o a un altro programma, oppure blocca lo schermo (Windows+L).
  2. Dopo almeno 45 minuti torna a NEXUS e apri una pagina qualsiasi. **Atteso:** sei ancora dentro, senza password.

- [x] **T-31.2 PC in sospensione (US-1310)**
  1. Con NEXUS aperto, metti il PC in sospensione (o chiudi il coperchio) per più di 40 minuti.
  2. Riaccendilo. **Atteso:** entro un minuto NEXUS mostra la pagina di accesso, senza i dati di prima sullo schermo.

- [x] **T-31.3 Avviso prima delle 10 ore (US-1310)**
  1. Facoltativo, a fine giornata: resta collegato quasi 10 ore. **Atteso:** 5 minuti prima sotto l'intestazione compare
     «La sessione scade alle …», con «Accedi di nuovo adesso» e «Ho capito».
  2. Premi «Accedi di nuovo adesso». **Atteso:** la pagina di accesso chiede la password; dopo l'accesso sei di nuovo
     dentro.
  > Nota (24/11): T-31.1 … T-31.3 riuscite dal PO in produzione.

## 32. Elenco delle aziende a pagine (Sprint 17)

Si fanno dopo il deploy di US-513, come ADMIN, in produzione: si consulta soltanto, senza modificare niente.

- [x] **T-32.1 Prima pagina (US-513)**
  1. Apri «Aziende». **Atteso:**
     - l'elenco compare in un paio di secondi;
     - sopra la tabella «13.799 aziende: dalla 1 alla 25», e 25 righe in ordine di ragione sociale;
     - sotto la tabella «Pagina 1 di 552», con «Prima» e «Precedente» disattivati e il menu «Aziende per pagina» su 25.

- [x] **T-32.2 Sfogliare (US-513)**
  1. Premi «Successiva». **Atteso:** «dalla 26 alla 50», «Pagina 2 di 552»; la pagina torna all'inizio della tabella.
  2. Premi «Ultima». **Atteso:** «Pagina 552 di 552», con «Successiva» e «Ultima» disattivati.
  3. Premi Indietro del browser. **Atteso:** torni alla pagina 2.

- [x] **T-32.3 Aziende per pagina (US-513)**
  1. Nel menu «Aziende per pagina» scegli 100. **Atteso:** 100 righe, «dalla 1 alla 100», «Pagina 1 di 138».
  2. Prova anche 10 e 50. **Atteso:** le righe e le pagine cambiano di conseguenza.

- [x] **T-32.4 Filtri e pagine (US-513)**
  1. Con 50 aziende per pagina vai alla pagina 3, poi spunta «Solo le aziende da completare». **Atteso:** sei alla
     pagina 1 delle aziende da completare, sempre con 50 per pagina.
  2. Cerca una ragione sociale che conosci. **Atteso:** la trovi; con pochi risultati i pulsanti delle pagine non ci
     sono.
  > Nota (24/11): T-32.1 … T-32.4 riuscite dal PO in produzione, dopo il deploy di `db4a4c5`.

## 33. Collaudo sul PC (Sprint 17)

Si fanno sul tuo PC, con il collaudo avviato da me (`infra/collaudo/collaudo.sh avvia <PR>`): dati e utenti finti, la
password è `collaudo-nexus-2026`. Nessun dato vero, nessuna email esce dal PC.

- [x] **T-33.1 Accesso al collaudo (EN-11)**
  1. Apri http://localhost:8090. **Atteso:** la pagina «Accedi a NEXUS», con il tema, su http://localhost:8091.
  2. Accedi come `operatore.cc`. **Atteso:** sei dentro; in «Segnalazioni» e in «Aziende» ci sono i dati finti del
     seed (per esempio «Demo Bar del Centro»), nessun dato vero.
  3. Esci ed entra come `tutor1`. **Atteso:** il menu del Tutor, con «Beneficiari».

- [x] **T-33.2 Email nella casella finta (EN-11)**
  1. Esci; nella pagina di accesso premi «Password dimenticata?» e scrivi `tutor2`.
  2. Apri http://localhost:8025. **Atteso:** c'è l'email «PORTALE NEXUS - Reimposta la password» per
     `tutor2@nexus.local`; nessuna email è arrivata davvero.

- [x] **T-33.3 Tunnel e produzione intatti (EN-11)**
  1. Con il collaudo avviato apri il tunnel verso la produzione (`ssh -L 8081:127.0.0.1:8081 <server>`). **Atteso:** si
     apre senza errori di porta occupata; la console della produzione funziona come prima.
  2. Apri https://portalenexus.it. **Atteso:** la produzione, con i dati veri, non è cambiata.
  > Nota (24/11): T-33.1 … T-33.3 riuscite dal PO sul suo PC, con il collaudo della PR #201 (`ff59f76`).

## 34. Correzione dei dati di un utente (Sprint 17)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`; email su
http://localhost:8025). Gli utenti qui sotto sono finti: in produzione, dopo il deploy, c'è solo T-34.5.

- [x] **T-34.1 Username di un utente mai entrato (US-116)**
  1. Entra come `admin`; in «Utenti» → «Nuovo utente» crea un Tutor: nome `Mario`, cognome `Rosi`, username
     `mario.rosi`, email `mario.rosi@nexus.local`. **Atteso:** l'utente è creato e l'invito è nella casella finta.
  2. Nella riga di Mario Rosi premi «Dati». **Atteso:** la pagina «Dati di Mario Rosi» dice che non è ancora entrato;
     tutti i campi, username compreso, si possono cambiare.
  3. Correggi cognome `Rossi`, username `mario.rossi` ed email `mario.rossi@nexus.local`, poi «Salva i dati».
     **Atteso:** torni a «Utenti» con «Dati di Mario Rossi salvati. Abbiamo inviato a mario.rossi@nexus.local un nuovo
     invito…»; nell'elenco c'è `mario.rossi`.
  4. Nella casella finta apri l'invito arrivato a `mario.rosi@nexus.local` e premi il collegamento. **Atteso:** Keycloak
     risponde «Indirizzo email non valido»: il vecchio invito non vale più.
  5. Apri l'invito arrivato a `mario.rossi@nexus.local`, imposta la password `collaudo-nexus-2026` ed entra come
     `mario.rossi`. **Atteso:** sei dentro, con il menu del Tutor.

- [x] **T-34.2 Username bloccato dopo il primo accesso (US-116)**
  1. Esci ed entra come `admin`; in «Utenti» premi «Dati» di Mario Rossi. **Atteso:** lo username è in sola lettura,
     con il motivo «È già entrato in NEXUS: lo username non si cambia più…»; gli altri campi si possono cambiare.
  2. Scrivi un telefono, per esempio `055 123456`, e salva. **Atteso:** «Dati di Mario Rossi salvati.»
  3. Prova lo stesso con «Dati» di `tutor1`. **Atteso:** anche qui lo username è in sola lettura.
  4. Restringi la finestra alla larghezza di uno smartphone (o F12 → vista dispositivo). **Atteso:** i campi stanno uno
     sotto l'altro, leggibili, senza scorrere di lato; in «Utenti» la tabella scorre di lato dentro il suo riquadro.

- [x] **T-34.3 Email di un utente già entrato (US-116)**
  1. In «Dati» di Mario Rossi scrivi l'email di un altro utente, `tutor2@nexus.local`, e salva. **Atteso:** errore sul
     campo, «Indirizzo già usato da un altro utente»; niente cambia.
  2. Scrivi `mario.rossi2@nexus.local` e salva. **Atteso:** «Dati di Mario Rossi salvati.»; nella casella finta il
     vecchio indirizzo `mario.rossi@nexus.local` riceve «PORTALE NEXUS - Il tuo indirizzo email è stato cambiato».

- [x] **T-34.4 Dati dell'account solo da NEXUS (US-116)**
  1. Esci ed entra come `mario.rossi`; poi apri http://localhost:8091/realms/nexus/account. **Atteso:** la pagina
     «il mio account» di Keycloak mostra username, email, nome e cognome, ma non li fa cambiare.
  > Nota (24/11): T-34.1 … T-34.4 riuscite dal PO sul suo PC, con il collaudo della PR #204 (`dc015d5`).

- [x] **T-34.5 In produzione, dopo il deploy (US-116)**
  1. Sul server, una volta: lo script `keycloak-user-profile.sh` (README, «Dati degli utenti solo da NEXUS»; ti scrivo
     io il comando). **Atteso:** finisce con «Fatto: l'ADMIN corregge i dati degli utenti dalla pagina «Dati» di
     NEXUS…».
  2. Su https://portalenexus.it, in «Utenti» premi «Dati» dell'utente creato con lo username sbagliato, correggilo e
     salva. **Atteso:** «Dati di … salvati.»; nell'elenco c'è lo username giusto. L'invito già inviato resta valido se
     l'email non cambia.
  > Nota (24/11, sera): deploy `8139e84`; lo script ha trovato 4 utenti, nessuno senza email, nome o cognome, e ha
  > applicato le regole; il PO ha corretto l'utente in produzione e l'ha riattivato.

## 35. Affidabilità e interesse al progetto delle aziende (Sprint 18)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`), come `operatore.cc`. Nei
dati finti tre aziende hanno già una valutazione, come le aziende convertite dal database attuale: «Demo Logistica
S.r.l.» con 3 stelle e 2 pollici, «Demo Ristorazione S.n.c.» con 2 stelle, «Demo Bar del Centro» con un pollice. In
produzione, dopo il deploy, c'è solo T-35.6.

- [x] **T-35.1 Stelle e pollici nell'elenco (US-514)**
  1. Apri «Aziende». **Atteso:** due colonne nuove, «Affidabilità» e «Interesse al progetto»:
     - «Demo Logistica S.r.l.»: tre stelle piene e una vuota, due pollici pieni;
     - «Demo Ristorazione S.n.c.»: due stelle piene e due vuote, un trattino per l'interesse;
     - «Demo Bar del Centro»: un trattino per l'affidabilità, un pollice pieno e uno vuoto;
     - le altre aziende: due trattini.

- [x] **T-35.2 Filtri (US-514)**
  1. Nel menu «Affidabilità» scegli «Almeno 2 stelle». **Atteso:** solo «Demo Logistica S.r.l.» e «Demo Ristorazione
     S.n.c.».
  2. Scegli «Almeno 3 stelle». **Atteso:** solo «Demo Logistica S.r.l.».
  3. Rimetti «Qualunque»; nel menu «Interesse al progetto» scegli «Almeno un pollice». **Atteso:** «Demo Logistica
     S.r.l.» e «Demo Bar del Centro». Con «Due pollici», solo «Demo Logistica S.r.l.».
  4. Premi Indietro del browser. **Atteso:** torni al filtro di prima.

- [x] **T-35.3 Stelle e pollici nella scheda (US-514)**
  1. Apri «Demo Servizi Pulizia Soc. Coop.». **Atteso:** nella sezione «Valutazione del Call Center» quattro stelle
     vuote, bianche con il contorno, e due pollici vuoti.
  2. Clicca la terza stella e il primo pollice, poi «Salva modifiche». **Atteso:** le prime tre stelle e il primo
     pollice si riempiono; dopo il salvataggio «Modifiche salvate.», e nell'elenco l'azienda ha tre stelle e un
     pollice.
  3. Riapri la scheda, premi «Togli» accanto ai pollici e salva. **Atteso:** i pollici tornano vuoti; nell'elenco
     l'interesse è un trattino.
  4. Passa al tema scuro con il pulsante 🌙 nella barra in alto (US-1312; prima di quella storia, con il tema scuro del
     PC). **Atteso:** stelle e pollici, pieni e vuoti, si vedono bene anche lì.

- [x] **T-35.4 Da tastiera (US-514)**
  1. Nella scheda di un'azienda arriva alle stelle con il tasto Tab. **Atteso:** un riquadro evidenzia la stella su cui
     sei.
  2. Premi le frecce a destra e a sinistra. **Atteso:** la scelta si sposta di una stella alla volta e le stelle si
     riempiono fino a lì.

- [x] **T-35.5 Nome senza i simboli del database attuale (US-514)**
  1. Nella scheda di un'azienda scrivi come ragione sociale `$$ Demo Servizi` e salva. **Atteso:** il modulo non salva
     e dice «La ragione sociale non può iniziare con $, £, & o ^: per affidabilità e interesse al progetto usa stelle e
     pollici».
  2. Prova anche con `& Demo Servizi`. **Atteso:** lo stesso messaggio. Una «&» dentro il nome, come `Rossi & C.`, va
     bene.
  > Nota (26/11): T-35.1 … T-35.5 riuscite dal PO sul suo PC, con il collaudo della PR #208 (`24e41e0`). Richieste dal
  > collaudo: sotto «Valutazione del Call Center» solo «Facoltativa.» (fatto nella stessa PR); «Torna all'elenco» in
  > cima e in fondo alle schede e il pulsante 🌙/☀️ nella barra in alto, perché F12 non cambia il tema (US-1312). Il
  > tema scuro di T-35.3 si riprova con il pulsante.

- [x] **T-35.6 In produzione, dopo il deploy (US-514)**
  Il deploy converte i nomi delle aziende importate: i simboli all'inizio diventano stelle e pollici. Si consulta
  soltanto, come ADMIN, senza modificare niente.
  1. In «Aziende», menu «Affidabilità». **Atteso**, se nel frattempo nessuno le ha cambiate:
     - «Almeno 1 stella»: 271 aziende;
     - «Almeno 2 stelle»: 128;
     - «Almeno 3 stelle»: 21.
  2. Rimetti «Qualunque»; nel menu «Interesse al progetto» scegli «Almeno un pollice», poi «Due pollici». **Atteso:** 90
     aziende, poi 1.
  3. Rimetti i menu su «Qualunque» e cerca `$`, poi `£`. **Atteso:** nessuna azienda trovata: nessun nome contiene più
     i simboli.
  4. Apri un'azienda che conosci e che nel database attuale aveva i simboli. **Atteso:** il nome è pulito, con le
     stelle e i pollici di prima.
  > Nota (26/11): T-35.6 riuscita dal PO in produzione, dopo il deploy `1603fcc`: i conteggi tornano.

## 36. Tema a scelta e intestazione fissa delle schede (Sprint 18)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`), come `operatore.cc`, con il
PC nel tema chiaro.

- [x] **T-36.1 Pulsante del tema (US-1312)**
  1. Guarda la barra in alto. **Atteso:** accanto all'utente c'è una luna 🌙.
  2. Premi la luna. **Atteso:** tutta l'interfaccia passa ai colori scuri, e al posto della luna c'è un sole ☀️.
  3. Apri «Aziende» e una scheda. **Atteso:** anche le altre pagine sono scure. Rifai T-35.3, passo 4: stelle e
     pollici si vedono bene.
  4. Premi il sole. **Atteso:** torna il tema chiaro, con la luna.

- [x] **T-36.2 Scelta ricordata (US-1312)**
  1. Passa al tema scuro, chiudi il browser e riapri http://localhost:8090. **Atteso:** NEXUS si apre già scuro,
     senza mostrare prima la pagina chiara.
  2. Rimetti il tema chiaro con il sole.

- [x] **T-36.3 Intestazione fissa delle schede (US-1312)**
  1. Apri la scheda di un'azienda. **Atteso:** sopra il titolo c'è «← Torna all'elenco delle aziende».
  2. Scorri la scheda fino in fondo. **Atteso:** il ritorno e il titolo restano fermi sotto la barra in alto; in fondo
     non c'è un secondo ritorno. Il ritorno riporta all'elenco.
  3. Con il tasto Tab scorri i campi del modulo. **Atteso:** il campo con il riquadro del focus non finisce mai sotto
     l'intestazione fissa.
  4. Apri una segnalazione e il beneficiario di una segnalazione. **Atteso:** anche lì l'intestazione è fissa
     («Torna alle segnalazioni», «Torna alla segnalazione n. …»).
  5. Come `admin`, apri «Utenti», poi «Nuovo utente» e la pagina «Dati» di un utente. **Atteso:** «Torna agli
     utenti» solo in cima, nell'intestazione fissa; in fondo c'è solo il pulsante del modulo.
  6. Restringi la finestra alla larghezza di uno smartphone. **Atteso:**
     - nella barra in alto logo, menu, campanella, luna ed «Esci» stanno su una riga senza sovrapporsi; sotto i 375 px
       resta solo il logo, senza la scritta;
     - l'intestazione della scheda resta fissa.
  7. Riduci molto l'altezza della finestra (o ingrandisci il testo a 200% e più). **Atteso:** con poco spazio in
     altezza l'intestazione della scheda scorre con la pagina, per non coprirla.
  > Nota (26/11): T-36.1 … T-36.3 riuscite dal PO sul suo PC, con il collaudo della PR #209 (`dbf6dae`), insieme al
  > passo 4 di T-35.3 con il pulsante del tema. Nella modalità mobile di Chrome, con la finestra ridotta, l'intestazione
  > scorreva: è voluto (finestra alta meno di circa 512 px), e il PO ha deciso di tenere questa soglia (scelta A).

## 37. Zona dell'azienda e aziende per il Tutor (Sprint 18)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Nei dati finti tre aziende
hanno già una zona: «Demo Logistica S.r.l.» Firenze Rifredi, «Demo Ristorazione S.n.c.» Firenze San Lorenzo, «Demo
Servizi Pulizia Soc. Coop.» Firenze Galluzzo.

- [x] **T-37.1 Zona nella scheda e nell'elenco del Call Center (US-511)**
  1. Entra come `operatore.cc` e apri «Aziende». **Atteso:** una colonna «Zona», con le tre zone dei dati finti e un
     trattino per le altre aziende.
  2. Nel menu «Zona» scegli «Firenze Rifredi». **Atteso:** solo «Demo Logistica S.r.l.».
  3. Rimetti «Tutte le zone», apri «Demo Commercio al Dettaglio S.p.A.», scegli la zona «Firenze Isolotto» e salva.
     **Atteso:** «Modifiche salvate.»; nell'elenco l'azienda ha la zona Firenze Isolotto.

- [x] **T-37.2 Aziende per il Tutor (US-511)**
  1. Esci ed entra come `tutor1`. **Atteso:** nel menu c'è «Aziende».
  2. Apri «Aziende». **Atteso:** l'elenco delle aziende attive, con ragione sociale, categoria, zona, indirizzo con il
     comune, stelle e pollici. Non ci sono partita IVA, telefoni, email, referenti né il pulsante «Nuova azienda», e i
     nomi non si aprono.
  3. Cerca «demo», poi scegli la categoria «Bar / Pub». **Atteso:** solo «Demo Bar del Centro».
  4. Rimetti «Tutte le categorie» e scegli la zona «Firenze Rifredi». **Atteso:** solo «Demo Logistica S.r.l.», con 3
     stelle e 2 pollici.
  5. Rimetti «Tutte le zone» e cerca la partita IVA `99000000001`. **Atteso:** «Nessuna azienda corrisponde alla
     ricerca.»: il Tutor non cerca per partita IVA.

- [x] **T-37.3 Aziende disattivate e sede operativa (US-511)**
  1. Come `operatore.cc` disattiva «Demo Commercio al Dettaglio S.p.A.» (in fondo alla scheda, «Disattiva azienda»).
  2. Come `tutor1` riapri «Aziende». **Atteso:** «Demo Commercio al Dettaglio S.p.A.» non c'è più.
  3. Guarda «Demo Logistica S.r.l.», che ha una sede operativa. **Atteso:** l'indirizzo è quello della sede operativa,
     «Via del Magazzino 10, Prato (PO)», non quello della sede legale. Le altre aziende mostrano la sede legale.
  > Nota (26/11): T-37.1 … T-37.3 riuscite dal PO sul suo PC, con il collaudo della PR #212 (`a6cbc78`). Richiesta dal
  > collaudo: un pulsante per azzerare i filtri, che sono parecchi (T-37.4).

- [x] **T-37.4 «Azzera i filtri» (US-511)**
  1. Come `operatore.cc`, in «Aziende» cerca «demo», scegli «Almeno 2 stelle», spunta «Mostra anche le aziende
     disattivate» e scegli 50 aziende per pagina. **Atteso:** sotto i filtri compare «Azzera i filtri».
  2. Premi «Azzera i filtri». **Atteso:** ricerca e filtri tornano vuoti, l'elenco riparte dalla prima pagina con tutte
     le aziende attive, sempre 50 per pagina; il cursore è nel campo di ricerca; il pulsante sparisce.
  3. Senza filtri. **Atteso:** «Azzera i filtri» non c'è.
  4. Come `tutor1`, in «Aziende» scegli una zona e una categoria, poi «Azzera i filtri». **Atteso:** lo stesso.
  > Nota (26/11): T-37.4 riuscita dal PO sul suo PC, con il collaudo della PR #212 (`5da6e36`); deploy `3a64364`.

## 38. Valutazione dell'azienda alla fine del tirocinio (Sprint 18)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Nei dati finti:
- «Demo Logistica S.r.l.» ha già due tirocini valutati: di `tutor1` (4, 5, 4, con una nota) e di `tutor2` (5, 5, 5);
- `tutor1` ha una segnalazione in tirocinio presso «Demo Servizi Pulizia Soc. Coop.» (beneficiaria «Demo Otto»), con il
  report di restituzione da compilare.

- [x] **T-38.1 Valutazioni nella scheda del Call Center (US-1104)**
  1. Entra come `operatore.cc` e apri «Demo Logistica S.r.l.». **Atteso:** la sezione «Valutazioni dei tirocini» con la
     faccina «Ottima · 4,7» e «Media di 2 tirocini valutati».
  2. Guarda l'elenco. **Atteso:** prima la valutazione più recente, «Ottima · 5,0», tirocinio finito il 31/10/2026, di
     Tutor Due, senza nota; poi «Buona · 4,3», finito il 30/09/2026, di Tutor Uno, con la nota. Nessun nome di
     beneficiario.
  3. Apri un'altra azienda. **Atteso:** «Nessun tirocinio valutato.»

- [x] **T-38.2 Valutazione nel report di restituzione (US-1104)**
  1. Esci ed entra come `tutor1`; apri la segnalazione di «Demo Otto», in tirocinio, e il report di restituzione.
     **Atteso:** la sezione «Valutazione dell'azienda» con tre domande, ognuna con cinque faccine e una parola, da
     «Pessima» a «Ottima».
  2. Scegli «Buona», «Ottima», «Buona». **Atteso:** compare «Media: Buona · 4,3»; sotto c'è il campo «Nota sulla
     valutazione», facoltativo.
  3. Scegli «Ottima», «Ottima», «Buona». **Atteso:** «Media: Ottima · 4,7»; la nota resta (dal 26/11, richiesta del PO
     dopo il collaudo).
  4. Torna a «Buona», «Ottima», «Buona», scrivi una nota (senza dati personali), compila il resto e invia. La «Fine
     effettiva del tirocinio» parte vuota, perché questo tirocinio dimostrativo non ha la scheda: scrivi una data
     (dal 17/12 la scheda c'è, con le date: la chiusura anticipata chiede anche il motivo).
     **Atteso:** il report inviato mostra le tre faccine, la media e la nota.
  5. Prova a inviare un report senza una delle tre faccine (puoi farlo prima del passo 4). **Atteso:** il riepilogo
     degli errori indica la domanda senza risposta.

- [x] **T-38.3 La valutazione nuova nella scheda dell'azienda (US-1104)**
  1. Come `operatore.cc` apri «Demo Servizi Pulizia Soc. Coop.». **Atteso:** «Valutazioni dei tirocini» con la tua
     valutazione, il tuo nome da Tutor (Tutor Uno) e la nota.

- [x] **T-38.4 Le valutazioni per il Tutor (US-1104)**
  1. Come `tutor2` apri «Aziende». **Atteso:** una colonna «Valutazioni dei tirocini» con la faccina e il numero di
     tirocini, per «Demo Logistica S.r.l.» e «Demo Servizi Pulizia Soc. Coop.»; un trattino per le altre.
  2. Premi il nome «Demo Logistica S.r.l.». **Atteso:** la scheda in sola lettura, con categoria, zona, indirizzo,
     stelle, pollici e le valutazioni con i nomi dei Tutor; niente partita IVA, recapiti o pulsanti per modificare.
  3. Restringi la finestra alla larghezza di uno smartphone. **Atteso:** faccine e testi leggibili, senza scorrere di
     lato.
  > Nota (26/11): T-38.1 … T-38.4 riuscite dal PO sul suo PC, con il collaudo della PR #214 (`e35941e`). Richieste dal
  > collaudo: un testo neutro sotto «Valutazioni dei tirocini» e la nota sempre presente nel report, anche con
  > «Ottima» (fatte nella stessa PR). Unita con la #214 (`5095004`) e in produzione con il deploy del 26/11 sera.

## 39. Azienda «nave scuola» (Sprint 18)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`; le email in Mailpit,
http://localhost:8025). Nei dati finti «Demo Ristorazione S.n.c.» è già una nave scuola, e `tutor1` ha una segnalazione
in tirocinio presso «Demo Servizi Pulizia Soc. Coop.» (beneficiaria «Demo Otto»), seguita da `operatore.cc`, con il
report di restituzione da compilare. La nave scuola è un bollino oro con la nave verde, dopo il nome dell'azienda:
passandoci sopra con il mouse compare «Nave scuola».

- [x] **T-39.1 Nave scuola nella scheda e nell'elenco delle aziende (US-515)**
  1. Entra come `operatore.cc` e apri «Aziende». **Atteso:** la nave accanto a «Demo Ristorazione S.n.c.», e a nessun
     altro nome.
  2. Spunta «Solo le navi scuola». **Atteso:** si vede solo «Demo Ristorazione S.n.c.»; compare «Azzera i filtri».
  3. Azzera i filtri, apri «Demo Logistica S.r.l.» e nella «Valutazione del Call Center» spunta «Nave scuola», con il
     suo aiuto sotto; salva. **Atteso:** la nave accanto al nome nel titolo della scheda e nell'elenco.
  4. Togli la spunta e salva. **Atteso:** la nave non c'è più.

- [x] **T-39.2 La nave dove si sceglie l'azienda (US-515)**
  1. Come `operatore.cc` apri la bacheca e scegli «Pubblicati». **Atteso:** l'annuncio «Tirocinio cameriere di sala»
     ha la nave accanto a «Demo Ristorazione S.n.c.», anche nel suo dettaglio.
  2. Apri una segnalazione in lavorazione e cerca le mansioni compatibili in tutte le zone e tipologie. **Atteso:** le
     mansioni di «Demo Ristorazione S.n.c.» hanno la nave accanto al nome dell'azienda.

- [x] **T-39.3 Proposta nel report di restituzione (US-515)**
  1. Esci ed entra come `tutor1`; apri la segnalazione di «Demo Otto» e il report di restituzione. **Atteso:** nella
     «Valutazione dell'azienda», dopo la nota, la domanda «L'azienda è adatta come nave scuola?», senza «obbligatorio»,
     con l'aiuto che spiega che cos'è una nave scuola e che decide il Call Center.
  2. Compila il report rispondendo «Sì» e invialo. La «Fine effettiva del tirocinio» parte vuota: scrivi una data.
     **Atteso:** il report inviato mostra «Proposta come nave scuola: Sì».

- [x] **T-39.4 L'avviso all'operatore e il diario dell'azienda (US-515)**
  1. Esci ed entra come `operatore.cc`; apri le notifiche. **Atteso:** «Nel report di restituzione della segnalazione
     n. … il Tutor propone l'azienda del tirocinio come nave scuola: decidi tu dalla scheda dell'azienda.», con il
     collegamento «Apri la scheda dell'azienda della segnalazione n. …».
  2. Premi il collegamento. **Atteso:** la scheda di «Demo Servizi Pulizia Soc. Coop.», ancora senza la nave: decidi
     tu. Nelle note c'è «Proposta come nave scuola dal Tutor, nel report di restituzione della segnalazione n. …», di
     Tutor Uno, con la data di oggi.
  3. Apri Mailpit. **Atteso:** l'email a `operatore.cc` con l'oggetto «PORTALE NEXUS - Segnalazione n. … - Proposta di
     nave scuola», il collegamento alla scheda dell'azienda (non alla segnalazione) e la firma «Portale Nexus».
  4. Come `admin`, apri «Testi dei messaggi». **Atteso:** c'è «Proposta di nave scuola», con il testo nell'app,
     l'oggetto e il testo dell'email, che si possono cambiare come gli altri.

- [x] **T-39.5 La nave per il Tutor (US-515)**
  1. Come `tutor2` apri «Aziende». **Atteso:** la nave accanto a «Demo Ristorazione S.n.c.»; apri la sua scheda: la
     nave anche nel titolo.
  2. Apri la bacheca dei Tutor. **Atteso:** nessuna nave e nessun nome di azienda: la bacheca resta anonima.
  3. Prova il tema scuro con il pulsante 🌙 in alto e restringi la finestra alla larghezza di uno smartphone.
     **Atteso:** la nave si vede bene e i nomi non escono dalla pagina.
  > Nota (26/11): T-39.1 … T-39.5 riuscite dal PO sul suo PC, con il collaudo della PR #216 (`874e48c`). Richiesta dal
  > collaudo: il simbolo era troppo poco evidente; ora è un bollino oro con la nave verde scura, più grande e staccato
  > dal nome, in tutti gli elenchi e nei titoli delle schede (fatto nella stessa PR, T-39.6).

- [x] **T-39.6 Il bollino della nave scuola ben visibile (US-515)**
  1. Come `operatore.cc`, guarda «Demo Ristorazione S.n.c.» in «Aziende», nella bacheca («Pubblicati») e nelle mansioni
     compatibili di una segnalazione in lavorazione. **Atteso:** dopo il nome, un po' staccato, un bollino rotondo oro
     con il bordo e la nave verde scuro, ben visibile; nel titolo della scheda dell'azienda è più grande.
  2. Come `tutor2`, in «Aziende» e nella scheda. **Atteso:** lo stesso bollino.
  3. Passa al tema scuro con il pulsante 🌙. **Atteso:** il bollino oro si vede bene anche sul fondo scuro.

- [x] **T-39.7 La ragione sociale in evidenza negli elenchi (US-515)**
  1. Come `operatore.cc`, in «Aziende» crea un'azienda finta con un nome lungo, per esempio «Prova Cooperativa Sociale
     Servizi Integrati» (43 caratteri), con la spunta «Nave scuola». **Atteso:** nell'elenco non ci sono più le colonne
     «Telefono» ed «Email»; la colonna «Ragione sociale» è la più larga e il nome sta su una riga, con il bollino.
  2. Crea un'altra azienda finta con un nome di 50 caratteri, il massimo del database attuale. **Atteso:** solo questo
     va a capo.
  3. Come `tutor2`, apri «Aziende». **Atteso:** anche qui la colonna «Ragione sociale» è la più larga e i nomi stanno su
     una riga.
  4. Restringi la finestra alla larghezza di uno smartphone. **Atteso:** come prima, la tabella scorre di lato e i nomi
     restano su una riga.
  > Nota (26/11): T-39.6 e T-39.7 riuscite dal PO sul suo PC, con il collaudo della PR #216 (`8c610e8`). Unita con la
  > #216 (`119cb88`) e in produzione con il deploy del 26/11 sera.

## 40. Richiesta di contatto di un'azienda dal Tutor (Sprint 19)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). La richiesta di contatto
si fa solo per un'azienda che non è ancora in NEXUS (PO, 27/11). Nei dati finti `tutor1` ha già due richieste: una
aperta, per «Officina Meccanica Demo del Ponte», e una in carico a `operatore.cc`, per «Bar Pasticceria Demo Stella».

- [x] **T-40.1 Le richieste per il Call Center (US-507)**
  1. Entra come `operatore.cc`. **Atteso:** nel menu la voce «Richieste di contatto» con il numero 1.
  2. Aprila. **Atteso:** in cima l'officina, aperta, da prendere in carico; sotto il bar, già in carico. Per ognuna il
     Tutor (Tutor Uno), la zona, lo stato e l'operatore. Dal 27/11, richiesta del PO: le richieste da prendere in carico
     stanno in cima.
  3. Premi «Prendi in carico» sull'officina. **Atteso:** «Hai preso in carico la richiesta di contatto n. …»; la
     richiesta mostra il tuo nome e il numero nel menu sparisce.

- [x] **T-40.2 Nessuna richiesta per le aziende già in NEXUS (US-507)**
  1. Esci ed entra come `tutor2`; apri «Aziende» e la scheda di «Demo Ristorazione S.n.c.». **Atteso:** nessun pulsante
     per chiedere di contattarla: è già in anagrafica.
  2. Come `tutor1`, apri «Richieste» nel menu. **Atteso:** la pagina «Le mie richieste» con le sue due richieste, tutte
     e due in carico all'operatore.

- [x] **T-40.3 Richiesta per un'azienda nuova, con i nomi simili (US-507)**
  1. Come `tutor2`, apri «Richieste», premi «Chiedi di contattare un'azienda nuova» e poi «Invia la richiesta» senza
     scrivere niente. **Atteso:** il riepilogo indica il nome e la zona; la categoria è facoltativa.
  2. Scrivi «Demo Ristorazioni», scegli una zona e invia. **Atteso:** prima dell'invio compare «Aziende con un nome
     simile», con «Demo Ristorazione S.n.c.», il suo bollino della nave scuola e il collegamento alla scheda. Il testo
     dice che, se è quella, è già in anagrafica e la richiesta non serve. Ci sono solo «No, è un'azienda nuova: invia
     la richiesta» e «Correggi il nome».
  3. Premi «Correggi il nome», scrivi un nome che non somiglia a nessuno, per esempio «Ferramenta Lunghi e Figli», e
     invia. **Atteso:** la richiesta parte subito e compare in «Le mie richieste», aperta.
  4. Come `operatore.cc`, apri «Richieste di contatto». **Atteso:** in cima la richiesta di `tutor2`, aperta, da
     prendere in carico, sopra le due già in carico; nel menu il numero 1.

- [x] **T-40.4 Menu, smartphone e tema scuro (US-507)**
  1. Come `admin`, apri «Amministrazione» nel menu. **Atteso:** in testa «Richieste di contatto», con il numero di
     quelle da prendere in carico; la riga del menu era piena.
  2. Con la finestra larga meno di 1280 pixel. **Atteso:** il menu è il pulsante ☰, con le voci, nome e ruolo dentro;
     prima, tra 1024 e 1279 pixel, le voci dell'ADMIN finivano sotto la campanella.
  3. Prova le due pagine delle richieste con la finestra stretta come uno smartphone e con il tema scuro (🌙).
     **Atteso:** tutto leggibile; la tabella scorre di lato e i nomi delle aziende restano su una riga.
  > Nota (27/11): dal collaudo della PR #219 (`d834151`) il PO ha trovato coerenti le prove. Ha chiesto che le richieste
  > da prendere in carico stiano in cima: per T-40.1 e T-40.3 resta da riprovare solo l'ordine dell'elenco (passi 2 e
  > 4). T-40.2 e T-40.4 riuscite.

## 41. Tentativi di contatto ed esito della richiesta (Sprint 19)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`; le email in Mailpit,
http://localhost:8025). Nei dati finti `tutor1` ha due richieste: «Officina Meccanica Demo del Ponte», aperta, e «Bar
Pasticceria Demo Stella», in carico a `operatore.cc`, con un tentativo «Non raggiungibile» di ieri.

- [x] **T-41.1 La pagina della richiesta (US-512)**
  1. Entra come `operatore.cc`, apri «Richieste di contatto» e premi il numero del bar. **Atteso:** la pagina «Richiesta
     di contatto n. …» con i dati, il tentativo di ieri con la nota e chi l'ha segnato, e sotto «Nuovo tentativo» e
     «Chiudi la richiesta».
  2. Torna all'elenco e apri l'officina, ancora aperta. **Atteso:** il pulsante «Prendi in carico» e nessun modulo;
     premilo. **Atteso:** «Hai preso in carico la richiesta di contatto n. …».

- [x] **T-41.2 Tentativi (US-512)**
  1. Nella pagina del bar premi «Segna il tentativo» senza scegliere l'esito. **Atteso:** il riepilogo indica l'esito.
  2. Scegli una data futura. **Atteso:** «La data non può essere futura».
  3. Segna un tentativo di oggi «Disponibile a ospitare tirocini» con una nota. **Atteso:** «Tentativo segnato.» e il
     tentativo in cima all'elenco; la richiesta resta in carico.
  4. Come `admin`, apri la stessa richiesta da «Amministrazione» → «Richieste di contatto». **Atteso:** «In carico a
     Operatore Call Center: …», senza moduli.

- [x] **T-41.3 Chiusura con l'esito e l'azienda (US-512)**
  1. Come `operatore.cc`, in «Aziende» crea l'azienda finta «Bar Pasticceria Demo Stella», con una partita IVA finta.
  2. Torna alla richiesta del bar e premi «Chiudi la richiesta» senza compilare. **Atteso:** il riepilogo indica
     l'esito finale e la nota.
  3. Scegli «Disponibile a ospitare tirocini», scrivi una nota, premi «Cerca» (parte dal nome della richiesta),
     scegli l'azienda appena creata e premi «Chiudi la richiesta». **Atteso:** «Confermi la chiusura?» con l'esito e
     il focus; «Torna al modulo» non chiude niente.
  4. Conferma. **Atteso:** «Richiesta chiusa: il Tutor riceve l'avviso con l'esito e la nota.»; la pagina mostra
     «Esito» con la nota e il collegamento all'azienda; la richiesta non è più in «Richieste di contatto».

- [x] **T-41.4 L'avviso e «Le mie richieste» del Tutor (US-512)**
  1. Esci ed entra come `tutor1`; apri le notifiche. **Atteso:** «Il Call Center ha chiuso la tua richiesta di
     contatto n. …: Disponibile a ospitare tirocini. Nota: …», con «Apri la richiesta di contatto n. …».
  2. Premi il collegamento. **Atteso:** la pagina della richiesta in sola lettura, con l'esito, la nota, l'azienda e
     tutti i tentativi.
  3. Apri «Richieste». **Atteso:** il bar risulta «Chiusa: Disponibile a ospitare tirocini»; il numero apre la pagina.
  4. Apri Mailpit. **Atteso:** l'email a `tutor1` con l'oggetto «PORTALE NEXUS - Richiesta di contatto n. … - Esito
     della richiesta di contatto», l'esito, la nota, il collegamento alla richiesta e la firma «Portale Nexus».
  5. Come `admin`, in «Testi dei messaggi» c'è «Esito della richiesta di contatto», con i segnaposto `{numero}`,
     `{esito}` e `{nota}`.
  > Nota (27/11): T-41.1 … T-41.4 riuscite dal PO sul suo PC, con il collaudo della PR #221 (`f7757f3`). Unita con la
  > #221 (`ee824c7`) e in produzione con il deploy `16789ed`.

## 42. Correzione di progetto e mansione della segnalazione (Sprint 20)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Li corregge solo il
Tutor della segnalazione, fino alla proposta all'azienda; nella segnalazione riaperta solo la mansione. Call Center e
ADMIN no (PO, 28/11). Nei dati finti `tutor2` è in GOL e POLIS, `tutor1` solo in GOL.

> Nota (30/11): T-42.1 … T-42.5 riuscite dal PO sul suo PC, con il collaudo della PR #225 (`b075449`). Unita con la
> #225 (`8ca5674`) e in produzione con il deploy `8ca5674`.

- [x] **T-42.1 Progetto, sede e mansione (US-309)**
  1. Entra come `tutor2` e apri la segnalazione di «Demo Quattro Beneficiaria» (POLIS, in lavorazione, Curriculare).
     **Atteso:** sotto i dati il pulsante «Correggi progetto e mansione».
  2. Premilo. **Atteso:** il modulo con POLIS e «Addetto alle pulizie» già scelti e il focus sul progetto; nessun
     campo per sede e tipo, che restano quelli della segnalazione.
  3. Scegli GOL e premi «Salva la correzione». **Atteso:** compaiono «Sede di competenza» e «Tipo di tirocinio»; il
     riepilogo li indica tutti e due (GOL non ammette il Curriculare).
  4. Scegli «Firenze», «Extracurriculare» e la mansione «Cameriere di sala»; salva. **Atteso:** «Correzione salvata:
     progetto GOL - Garanzia Occupabilità dei Lavoratori, mansione Cameriere di sala.» con il focus; i dati mostrano
     GOL, Firenze, Extracurriculare e Cameriere di sala.
  5. Guarda la cronologia. **Atteso:** «Correzione del Tutor», con «Progetto: POLIS - … → GOL - …;
     Mansione: Addetto alle pulizie → Cameriere di sala; Sede di competenza: — → Firenze; Tipo di tirocinio:
     Curriculare → Extracurriculare» e il tuo nome.
  6. Esci ed entra come `tutor1`, che ora vede la segnalazione perché è in GOL. **Atteso:** nessun «Correggi progetto e
     mansione»: la segnalazione non è sua.

- [x] **T-42.2 Nuova tipologia in attesa di approvazione (US-309)**
  1. Come `tutor1`, apri la segnalazione di «Demo Due Beneficiaria» (in attesa di approvazione, «Tecnico del suono») e
     premi «Correggi progetto e mansione». **Atteso:** il campo «Nuova tipologia di mansione» con «Tecnico del suono»;
     nel progetto solo GOL.
  2. Scrivi «Tecnico del suono e delle luci» e salva. **Atteso:** l'esito con il testo nuovo; la segnalazione resta in
     attesa di approvazione.
  3. Come `operatore.cc`, apri la stessa segnalazione. **Atteso:** «Nuova tipologia da approvare» propone «Tecnico del
     suono e delle luci».

- [x] **T-42.3 Quando non si corregge (US-309)**
  1. Come `tutor2`, apri la segnalazione di «Demo Cinque Beneficiario» (proposta all'azienda). **Atteso:** nessun
     «Correggi progetto e mansione».
  2. Come `tutor1`, apri la candidatura dalla bacheca di «Demo Tre Beneficiario». **Atteso:** nessun «Correggi
     progetto e mansione».
  3. Come `operatore.cc` e poi come `admin`, apri la segnalazione nuova di «Demo Uno Beneficiario». **Atteso:** nessun
     «Correggi progetto e mansione» (la sede la correggono ancora ADMIN e Coordinatore, come prima).
  4. Come `tutor1`, apri la segnalazione di «Demo Uno Beneficiario» in due schede e premi «Correggi progetto e
     mansione» in tutte e due. Nella prima scegli «Giardiniere» e salva; nella seconda scegli «Operaio generico» e
     salva. **Atteso:** nella seconda «La segnalazione n. … è cambiata nel frattempo: ricarica la pagina»; la mansione
     resta «Giardiniere».

- [x] **T-42.4 Segnalazione riaperta: solo la mansione (US-309)**
  1. Come `tutor1`, apri la segnalazione riaperta di «Demo Sei Beneficiaria» (Magazziniere). **Atteso:** il pulsante
     «Correggi la mansione», non «Correggi progetto e mansione».
  2. Premilo. **Atteso:** il modulo con la sola mansione e il focus lì; il testo dice che il progetto resta GOL - ….
  3. Scegli «Giardiniere» e salva. **Atteso:** «Correzione salvata: mansione Giardiniere.»; la segnalazione resta
     riaperta e in cronologia c'è «Correzione del Tutor» con «Mansione: Magazziniere → Giardiniere».
  4. Come `operatore.cc`, apri la stessa segnalazione. **Atteso:** la mansione richiesta è «Giardiniere», nessun comando
     di correzione; le mansioni compatibili partono da Giardiniere.

- [x] **T-42.5 Smartphone e tema scuro (US-309)**
  1. Apri il modulo con la finestra stretta come uno smartphone e con il tema scuro (🌙). **Atteso:** campi, suggerimenti
     ed esito leggibili, nessuno scorrimento di lato.

## 43. Correzione della nota dell'appuntamento (Sprint 20)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). La nota la corregge solo
il Tutor della segnalazione, finché è in «Appuntamento»; è obbligatoria (PO, 30/11). Nei dati finti la segnalazione di
«Demo Sette Beneficiario» (`tutor2`, POLIS) ha la proposta accolta.

> Nota (30/11): T-43.1 … T-43.4 riuscite dal PO sul suo PC, con il collaudo della PR #227 (`629a5b2`). Unita con la
> #227 (`5b6c2ce`) e in produzione con il deploy `5b6c2ce`.

- [x] **T-43.1 Nota in vigore e correzione (US-804)**
  1. Entra come `tutor2`, apri la segnalazione di «Demo Sette Beneficiario», premi «Appuntamento fissato», scrivi la nota
     «Giovedì alle 10» e conferma. **Atteso:** nella proposta all'azienda «Nota dell'appuntamento: Giovedì alle 10» e il
     pulsante «Correggi la nota dell'appuntamento».
  2. Premilo. **Atteso:** il campo con «Giovedì alle 10» e il focus lì.
  3. Cancella tutto e premi «Salva la nota». **Atteso:** «Campo obbligatorio» sul campo; nulla salvato.
  4. Scrivi «Venerdì alle 11, chiedere di Paola» e salva. **Atteso:** «Nota dell'appuntamento corretta.» con il focus; la
     proposta mostra la nota nuova.
  5. Guarda la cronologia. **Atteso:** «Appuntamento fissato» con la nota «Giovedì alle 10» e, dopo, «Nota
     dell'appuntamento corretta» con «Venerdì alle 11, chiedere di Paola» e il tuo nome.

- [x] **T-43.2 Chi la vede e chi no (US-804)**
  1. Come `operatore.cc`, apri la stessa segnalazione. **Atteso:** la nota nuova nella proposta e in cronologia; nessun
     «Correggi la nota dell'appuntamento»; nessuna notifica nuova per la correzione.
  2. Come `admin`, apri la stessa segnalazione. **Atteso:** la nota, senza il comando.

- [x] **T-43.3 Due schede (US-804)**
  1. Come `tutor2`, apri la segnalazione di «Demo Sette Beneficiario» in due schede e premi «Correggi la nota
     dell'appuntamento» in tutte e due. Nella prima salva «Lunedì alle 9»; nella seconda salva «Martedì alle 9».
     **Atteso:** nella seconda «La segnalazione n. … è cambiata nel frattempo: ricarica la pagina»; la nota resta
     «Lunedì alle 9».

- [x] **T-43.4 Smartphone e tema scuro (US-804)**
  1. Apri il modulo con la finestra stretta come uno smartphone e con il tema scuro (🌙). **Atteso:** nota, campo,
     suggerimento ed esito leggibili, nessuno scorrimento di lato.

## 44. Togliere l'esclusione di un'azienda (Sprint 20)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). L'esclusione la tolgono
Call Center e ADMIN, con un motivo obbligatorio, alle stesse condizioni dell'esclusione (segnalazione presa in carico,
in lavorazione o riaperta). Nei dati finti la segnalazione riaperta di «Demo Sei Beneficiaria» (`tutor1`, GOL, in carico
a `operatore.cc`) ha esclusa «Demo Logistica S.r.l.», che ha libera la mansione «Magazziniere carico e scarico».

> Nota (30/11): T-44.1 … T-44.4 riuscite dal PO sul suo PC, con il collaudo della PR #229 (`1f4c3ec`). Unita con la
> #229 (`0cd6ed1`) e in produzione con il deploy `0cd6ed1`.

- [x] **T-44.1 Togliere l'esclusione (US-606)**
  1. Entra come `operatore.cc`, apri la segnalazione di «Demo Sei Beneficiaria» e, nelle mansioni compatibili, scegli
     «Tutte le zone». **Atteso:** nessuna mansione di «Demo Logistica S.r.l.»; sotto, in «Aziende escluse», «Demo
     Logistica S.r.l.» con il motivo e il pulsante «Togli l'esclusione».
  2. Premilo. **Atteso:** il modulo con il campo «Perché togli l'esclusione» e il focus lì.
  3. Premi «Conferma» senza scrivere nulla. **Atteso:** «Campo obbligatorio» sul campo; nulla salvato.
  4. Scrivi «Ha ripreso ad assumere» e conferma. **Atteso:** «Demo Logistica S.r.l. non è più esclusa: torna tra le
     mansioni compatibili.» con il focus; tra le compatibili torna «Magazziniere carico e scarico» di Demo Logistica.
  5. Guarda sotto. **Atteso:** «Nessuna azienda esclusa per questa segnalazione.» e, in «Esclusioni tolte», Demo
     Logistica con «Esclusa il … da …» e «Tolta il … da Operatore …: Ha ripreso ad assumere».
  6. Guarda la cronologia. **Atteso:** la voce «Esclusione tolta» con «Demo Logistica S.r.l. di nuovo tra le compatibili
     di questa segnalazione» e la nota «Ha ripreso ad assumere».

- [x] **T-44.2 Storico dell'azienda ed esclusione di nuovo (US-606)**
  1. Premi «Dettagli» su «Magazziniere carico e scarico». **Atteso:** nello storico dell'azienda «Esclusione tolta –
     segnalazione n. …» con il motivo e, sotto, l'esclusione di prima, che resta.
  2. Nella stessa finestra premi «Escludi questa azienda», scrivi «Di nuovo senza posti» e conferma. **Atteso:** Demo
     Logistica di nuovo esclusa, sparisce dalle compatibili; in «Aziende escluse» con «Di nuovo senza posti» e in
     «Esclusioni tolte» resta quella di prima.

- [x] **T-44.3 Chi può e quando (US-606)**
  1. Come `admin`, apri la stessa segnalazione. **Atteso:** «Togli l'esclusione» c'è anche per l'ADMIN.
  2. Come `tutor1`, apri la stessa segnalazione. **Atteso:** nessun elenco delle escluse né «Togli l'esclusione».
  3. Come `operatore.cc` apri la segnalazione in due schede e in tutte e due premi «Togli l'esclusione» su Demo
     Logistica. Nella prima conferma con un motivo; nella seconda conferma con un altro. **Atteso:** nella seconda
     «Demo Logistica S.r.l. non è esclusa per la segnalazione n. …: ricarica la pagina»; tra le tolte una sola voce
     nuova.

- [x] **T-44.4 Smartphone e tema scuro (US-606)**
  1. Apri il modulo con la finestra stretta come uno smartphone e con il tema scuro (🌙). **Atteso:** elenchi, campo ed
     esito leggibili, nessuno scorrimento di lato.

## 45. Più ruoli per lo stesso utente (Sprint 21)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). L'ADMIN dà a una persona
uno o più ruoli tra Tutor, Operatore e Admin; chi ne ha più d'uno vede in un solo menu le funzioni di tutti (PO, 30/11).
Nei dati finti c'è un utente nuovo, `tutor.operatore`, che è Tutor (in GOL) e Operatore insieme. In questa storia
l'Admin fa ancora anche il lavoro del Call Center: lo perde con US-118.

> Nota (30/11): T-45.1 … T-45.5 riuscite dal PO sul suo PC, con il collaudo della PR #233 (`eca08f7`). Unita con la
> #233 (`dfe398e`) e in produzione con il deploy `dfe398e`.

- [x] **T-45.1 Nuovo utente con più ruoli (US-117)**
  1. Entra come `admin`, apri «Utenti» e premi «Nuovo utente». **Atteso:** al posto del menu «Ruolo» il gruppo «Ruoli»
     con tre caselle: Tutor territoriale, Operatore Call Center, Amministratore.
  2. Compila nome, cognome ed email e premi «Crea l'utente» senza spuntare nulla. **Atteso:** nel riepilogo «Ruoli:
     Scegli almeno un ruolo»; nessun utente creato.
  3. Spunta Tutor territoriale e Operatore Call Center e crea. **Atteso:** nell'elenco l'utente nuovo con «Tutor
     territoriale, Operatore Call Center» e il pulsante «Progetti»; in Mailpit (http://localhost:8025) l'invito.

- [x] **T-45.2 Tutor e Operatore insieme (US-117)**
  1. Esci ed entra come `tutor.operatore`. **Atteso:** in alto «Tutor · Operatore»; le voci sono tante, quindi il menu
     si apre dal pulsante accanto a NEXUS anche sullo schermo largo; dentro Segnalazioni, Beneficiari, Aziende,
     Richieste, Richieste di contatto (con il numero) e Bacheca, ognuna una volta.
  2. Guarda la Home. **Atteso:** le viste «Le mie segnalazioni», «Del mio progetto», «Da prendere in carico», «Da
     approvare», «In carico a me», «Tutte» e il pulsante «Nuova segnalazione».
  3. Registra un beneficiario e invia una segnalazione in GOL. Poi apri «Da prendere in carico» e premi «Prendi in
     carico» sulla tua segnalazione. **Atteso:** la presa in carico riesce; la segnalazione è in «In carico a me».
  4. Apri «Bacheca». **Atteso:** due pulsanti, «Gestione degli annunci» (aperto) e «Candida un beneficiario»; il
     secondo mostra la bacheca del Tutor, con le candidature.

- [x] **T-45.3 Cambio dei ruoli (US-117)**
  1. Come `admin`, in «Utenti» premi «Accesso e ruoli» su Operatore Call Center. **Atteso:** il gruppo «Ruoli di
     Operatore Call Center» con Operatore spuntato e «Salva i ruoli» disattivato.
  2. Spunta anche Tutor territoriale. **Atteso:** l'avviso «Come Tutor segnala solo nei progetti assegnati». Salva.
     **Atteso:** nell'elenco «I ruoli di Operatore Call Center ora sono: Tutor territoriale, Operatore Call Center.
     Valgono dal prossimo accesso.»
  3. Riapri «Accesso e ruoli» e togli Operatore Call Center. **Atteso:** l'avviso dei ticket in carico, che
     torneranno in coda. Salva, poi entra come `tutor.operatore` e apri «Da prendere in carico». **Atteso:** quei
     ticket sono lì.
  4. Come `admin`, apri «Accesso e ruoli» di Tutor Uno (ha segnalazioni aperte). **Atteso:** Tutor territoriale
     spuntato e bloccato, con «Resta finché ha … segnalazioni aperte: spostale prima.»; gli altri ruoli si possono
     aggiungere.

- [x] **T-45.4 L'Admin su se stesso (US-117)**
  1. Come `admin`, apri «Accesso e ruoli» del tuo utente. **Atteso:** niente «Disattiva l'utente»; Amministratore
     spuntato e bloccato, con «Non puoi toglierti il ruolo di amministratore…».
  2. Spunta Tutor territoriale e salva. **Atteso:** «I tuoi ruoli ora sono: Tutor territoriale, Amministratore.
     Valgono dal tuo prossimo accesso: esci e rientra.»; resti dentro.
  3. Esci e rientra. **Atteso:** in alto «Tutor · Amministratore»; nel menu, a tendina, «Beneficiari» (i tuoi) e «Tutti
     i beneficiari» (quelli da conservare), e una sola delle due evidenziata quando la apri.

- [x] **T-45.5 Smartphone e tema scuro (US-117)**
  1. Apri «Accesso e ruoli» e «Nuovo utente» con la finestra stretta come uno smartphone e con il tema scuro (🌙).
     **Atteso:** caselle, spiegazioni ed errori leggibili, nessuno scorrimento di lato.
  2. Come `admin`, da «Progetti» rendi Tutor Due coordinatore di GOL; poi entra come `tutor2`. **Atteso:** con sei voci
     il suo menu è a tendina anche sullo schermo largo; prima «Bacheca» finiva sotto le notifiche.

## 46. L'Admin solo per l'amministrazione (Sprint 21)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Il ruolo Admin serve
all'amministrazione; il lavoro del Call Center chiede il ruolo Operatore (PO, 30/11). Nei dati finti `admin` è solo
Admin, `operatore.cc` solo Operatore, `tutor.operatore` Tutor e Operatore. Insieme c'è la correzione del PO sul pulsante
dopo la registrazione del beneficiario.

> Nota (01/12): T-46.1 … T-46.4 riuscite dal PO sul suo PC, con il collaudo della PR #235 (`1132f88`). Unita con la
> #235 (`81f28de`) e in produzione con il deploy `81f28de`.

- [x] **T-46.1 L'Admin che non è Operatore (US-118)**
  1. Entra come `admin`. **Atteso:** nel menu Segnalazioni, Beneficiari e «Amministrazione» (Utenti, Cataloghi, Modelli
     dei documenti, Testi dei messaggi, Calendario); niente Aziende, Bacheca, Richieste di contatto.
  2. Guarda la Home. **Atteso:** la sola vista «Tutte», senza «Nuova segnalazione» né «Prendi in carico».
  3. Apri una segnalazione in lavorazione, per esempio quella di «Demo Sei Beneficiaria». **Atteso:** dati e cronologia,
     senza mansioni compatibili, esclusioni né altre azioni del Call Center.
  4. Scrivi nella barra dell'indirizzo http://localhost:8090/aziende. **Atteso:** «Accesso non consentito».

- [x] **T-46.2 L'Admin che è anche Operatore (US-118)**
  1. Come `admin`, apri «Accesso e ruoli» del tuo utente, spunta Operatore Call Center e salva; poi esci e rientra.
     **Atteso:** nel menu tornano Aziende, Bacheca e Richieste di contatto (il menu è a tendina, le voci sono tante);
     nella Home ci sono anche le viste della coda.
  2. Prendi in carico una segnalazione da «Da prendere in carico». **Atteso:** riesce, come per un operatore.
  3. Togliti di nuovo Operatore Call Center. **Atteso:** l'avviso che i ticket in carico torneranno in coda; salvato,
     esci e rientra: la segnalazione presa al passo 2 è di nuovo in «Da prendere in carico» per `operatore.cc`.

- [x] **T-46.3 «Inserisci segnalazione» (correzione del PO, 30/11)**
  1. Come `tutor1`, apri «Beneficiari», premi «Nuovo beneficiario», compila e registra. **Atteso:** «Beneficiario
     registrato» con il pulsante «Inserisci segnalazione» (non più «Segnala questo beneficiario»), che apre il modulo
     della segnalazione con il beneficiario già scelto.

- [x] **T-46.4 Smartphone e tema scuro (US-118)**
  1. Come `admin`, apri Home e una segnalazione con la finestra stretta come uno smartphone e con il tema scuro (🌙).
     **Atteso:** tutto leggibile, nessuno scorrimento di lato.

## 47. Codice fiscale del beneficiario (Sprint 22)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Il codice fiscale del
beneficiario è obbligatorio e unico; i beneficiari registrati prima ne sono senza e risultano «da completare» (PO, 30/11).
Nei dati finti hanno un codice fittizio valido Demo Uno, Due, Tre, Quattro, Sette e Otto; Demo Cinque e Demo Sei no.

> Nota (01/12): T-47.1 … T-47.5 riuscite dal PO sul suo PC, con il collaudo della PR #238 (`56c4f68`). Unita con la
> #238 (`c55867d`); in produzione con il prossimo deploy (migrazione V60).

- [x] **T-47.1 Nuovo beneficiario con il codice fiscale (US-207)**
  1. Entra come `tutor1`, apri «Beneficiari» e premi «Nuovo beneficiario». **Atteso:** il campo «Codice fiscale
     (obbligatorio)» dopo il cognome, con la spiegazione nella (i).
  2. Compila i campi obbligatori ma non il codice, e registra. **Atteso:** nel riepilogo «Codice fiscale: Campo
     obbligatorio».
  3. Scrivi `RSSMRA85T10A562T` (ultimo carattere sbagliato) e registra. **Atteso:** «Codice fiscale non valido: controlla
     le 16 lettere e cifre».
  4. Scrivi `rssmra85t10a562s`, in minuscolo, e registra. **Atteso:** registrato; nella scheda «Codice fiscale
     RSSMRA85T10A562S».

- [x] **T-47.2 Codice già registrato (US-207)**
  1. Come `tutor2`, registra un nuovo beneficiario con il codice di Demo Uno, `DMNBFC98A01D612F`. **Atteso:** sul campo
     «Questo codice fiscale è già registrato per un altro beneficiario», senza il nome di chi lo segue; nulla salvato.

- [x] **T-47.3 Beneficiario da completare (US-207)**
  1. Come `tutor1`, apri «Beneficiari». **Atteso:** sotto «Demo Sei Beneficiaria» l'avviso «Codice fiscale da
     inserire»; non sotto Demo Uno.
  2. Apri la scheda di Demo Sei. **Atteso:** alla voce «Codice fiscale» «Da inserire: usa «Modifica»».
  3. Premi «Modifica» e salva senza toccare nulla. **Atteso:** «Codice fiscale: Campo obbligatorio».
  4. Scrivi `DMSBFC94A41D612X` e salva. **Atteso:** salvato; nell'elenco l'avviso sparisce.

- [x] **T-47.4 Proposto nella scheda del tirocinio (US-207)**
  1. Come `tutor2`, apri la segnalazione di «Demo Sette Beneficiario», premi «Appuntamento fissato» e conferma; poi apri
     la scheda del tirocinio. **Atteso:** il codice fiscale `DMSBFC88A01D612V` già scritto, da salvare con la scheda.

- [x] **T-47.5 Smartphone e tema scuro (US-207)**
  1. Apri il modulo e l'elenco dei beneficiari con la finestra stretta come uno smartphone e con il tema scuro (🌙).
     **Atteso:** campo, avvisi ed errori leggibili, nessuno scorrimento di lato.

## 48. Segnalazioni e tutoraggio per progetto (Sprint 22)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Ogni progetto dice se fa
segnalazioni e se fa tutoraggio con il diario degli incontri; i progetti di oggi restano con le segnalazioni accese e il
tutoraggio spento (PO, 30/11). Il tutoraggio si avvia con US-1403: per ora il suo interruttore si salva soltanto. Nei dati
finti `tutor2` ha GOL e POLIS, e tutti i suoi beneficiari hanno già una segnalazione aperta.

> Nota (01/12): T-48.1 … T-48.5 riuscite dal PO sul suo PC, con il collaudo della PR #240 (`8e54b86`). Unita con la
> #240 (`91b5cea`); in produzione con il prossimo deploy (migrazione V61).

- [x] **T-48.1 Le funzionalità dei progetti (US-1401)**
  1. Entra come `admin` e apri «Cataloghi». **Atteso:** subito dopo «Progetti» la sezione «Funzionalità dei progetti»,
     con GOL e POLIS a «Sì» per le segnalazioni e «No» per il tutoraggio con diario.
  2. Premi «Modifica le funzionalità» di POLIS. **Atteso:** il modulo con il focus sul titolo, le caselle «Segnalazioni»
     (spuntata) e «Tutoraggio con diario», e la spiegazione che le segnalazioni già aperte proseguono.
  3. Togli «Segnalazioni», spunta «Tutoraggio con diario» e salva. **Atteso:** «Funzionalità di «POLIS …» salvate.» e in
     tabella POLIS a «No» e «Sì».

- [x] **T-48.2 Nuova segnalazione solo nei progetti che le hanno (US-1401)**
  1. Entra come `tutor2`, apri «Beneficiari» e registra un beneficiario nuovo, per esempio con il codice fiscale
     `RSSMRA85T10A562S`; poi premi «Inserisci segnalazione». **Atteso:** come progetto c'è solo GOL; POLIS non c'è.

- [x] **T-48.3 Le segnalazioni aperte proseguono (US-1401)**
  1. Sempre come `tutor2`, apri la segnalazione di «Demo Quattro Beneficiaria», che è di POLIS, e premi «Correggi
     progetto e mansione». **Atteso:** tra i progetti GOL e POLIS (quello di oggi resta).
  2. Cambia solo la mansione e salva. **Atteso:** la correzione si salva e la segnalazione resta di POLIS.

- [x] **T-48.4 Nessun progetto con le segnalazioni (US-1401)**
  1. Come `admin`, spegni le segnalazioni anche di GOL.
  2. Come `tutor2`, premi «Nuova segnalazione». **Atteso:** «Nessun progetto con le segnalazioni» con la spiegazione,
     senza il modulo.
  3. Come `admin`, riaccendi le segnalazioni di GOL e di POLIS. **Atteso:** `tutor2` ritrova i due progetti nel modulo.

- [x] **T-48.5 Smartphone e tema scuro (US-1401)**
  1. Come `admin`, apri «Cataloghi» con la finestra stretta come uno smartphone e con il tema scuro (🌙). **Atteso:** la
     sezione e il suo modulo leggibili; la tabella scorre dentro il suo riquadro, la pagina non scorre di lato.

## 49. Tipologie di incontro per progetto (Sprint 22)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Ogni incontro del diario
del tutoraggio (US-1404) avrà una tipologia tra quelle del suo progetto. «Pregresso» c'è sempre e riassume gli incontri
fatti prima di NEXUS (PO, 30/11). Nei dati finti il catalogo ha anche Orientamento, Verifica, A3, B3 e B4, e GOL ha già
A3, B3 e B4; GOL e POLIS hanno il tutoraggio spento. In produzione le tipologie le inserisci tu.

> Nota (01/12): T-49.1 … T-49.5 riuscite dal PO sul suo PC, con il collaudo della PR #242 (`77cf266`). Unita con la
> #242 (`e663118`); in produzione con il prossimo deploy (migrazione V62).

- [x] **T-49.1 Il catalogo delle tipologie di incontro (US-1402)**
  1. Entra come `admin` e apri «Cataloghi». **Atteso:** dopo «Funzionalità dei progetti» la sezione «Tipologie di
     incontro» con A3, B3, B4, Orientamento, Pregresso e Verifica, tutte attive.
  2. Premi «Disattiva» su «Pregresso». **Atteso:** «Operazione non possibile: «Pregresso» non si disattiva: c'è sempre
     nei progetti con il tutoraggio»; la voce resta attiva.
  3. Aggiungi «Colloquio di gruppo». **Atteso:** la voce compare tra le attive.

- [x] **T-49.2 Solo i progetti con il tutoraggio (US-1402)**
  1. Sempre in «Cataloghi», guarda la sezione «Tipologie di incontro per progetto». **Atteso:** «Nessun progetto ha il
     tutoraggio acceso», con il rimando a «Funzionalità dei progetti»; nessuna tabella.
  2. In «Funzionalità dei progetti» accendi «Tutoraggio con diario» per GOL. **Atteso:** nella sezione delle tipologie
     compare GOL con «Pregresso, A3, B3, B4».

- [x] **T-49.3 Le tipologie di un progetto (US-1402)**
  1. Premi «Modifica le tipologie» di GOL. **Atteso:** il modulo con il focus sul titolo e la spiegazione che
     «Pregresso» c'è sempre; tra le caselle A3, B3 e B4 spuntate, Orientamento, Verifica e Colloquio di gruppo no;
     «Pregresso» non è tra le caselle.
  2. Togli B4, spunta «Colloquio di gruppo» e salva. **Atteso:** «Tipologie di incontro di «GOL …» salvate.» e in
     tabella «Pregresso, A3, B3, Colloquio di gruppo».

- [x] **T-49.4 Una tipologia disattivata (US-1402)**
  1. Nel catalogo disattiva A3. **Atteso:** in «Tipologie di incontro per progetto» GOL la conserva.
  2. Riapri «Modifica le tipologie» di GOL. **Atteso:** A3 è ancora tra le caselle, spuntata (resta perché già scelta).
  3. Accendi il tutoraggio di POLIS e apri le sue tipologie. **Atteso:** A3 non c'è tra le caselle.

- [x] **T-49.5 Smartphone e tema scuro (US-1402)**
  1. Apri «Cataloghi» con la finestra stretta come uno smartphone e con il tema scuro (🌙). **Atteso:** le due sezioni e
     il modulo leggibili; le tabelle scorrono dentro il loro riquadro, la pagina non scorre di lato.

## 50. Conservazione per 10 anni (Sprint 22)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). I dati dei beneficiari si
conservano per 10 anni dall'ultima attività delle segnalazioni; senza segnalazioni, dalla registrazione. La sola modifica
della scheda non conta (PO, 30/11). Nel collaudo il controllo «della notte» gira **ogni 2 minuti**. Nei dati finti
«Demo Nove» di `tutor1` è registrata da 11 anni, mai segnalata, con la scheda modificata 2 giorni fa; «Demo Otto» è
registrata da 3 anni e ha una segnalazione recente.

> Nota (02/12): T-50.1 … T-50.5 riuscite dal PO sul suo PC, con il collaudo della PR #244 (`1af58fc`). Unita con la
> #244 (`5736f70`); in produzione con il prossimo deploy (nessuna migrazione).

- [x] **T-50.1 Il segno dopo 10 anni (US-1314)**
  1. Aspetta 2 minuti dall'avvio, poi entra come `tutor1` e apri «Beneficiari». **Atteso:** «Demo Nove» evidenziata con
     «Da anonimizzare»; «Solo da anonimizzare (1)» lascia solo lei. «Demo Otto» non è da anonimizzare.

- [x] **T-50.2 La modifica della scheda non conta (US-1314)**
  1. Apri «Demo Nove», premi «Modifica», cambia il telefono e salva. **Atteso:** la modifica si salva.
  2. Aspetta 2 minuti e ricarica «Beneficiari». **Atteso:** «Demo Nove» è ancora «Da anonimizzare».

- [x] **T-50.3 I testi con i 10 anni (US-1314)**
  1. Sempre come `tutor1`, premi «Anonimizza» su «Demo Nove». **Atteso:** la conferma dice «Nessuna attività sulle sue
     segnalazioni da più di 10 anni (senza segnalazioni: registrato da più di 10 anni)». Chiudi con «Annulla».
  2. Come `admin`, apri il menu «Beneficiari». **Atteso:** la spiegazione parla di 10 anni senza attività sulle
     segnalazioni e dice che la sola modifica della scheda non conta; «Demo Nove» evidenziata.

- [x] **T-50.4 Una segnalazione nuova toglie il segno (US-1314)**
  1. Come `tutor1`, «Nuova segnalazione» per «Demo Nove», progetto GOL, e invia. **Atteso:** la segnalazione è inviata.
  2. Apri «Beneficiari». **Atteso:** «Demo Nove» non è più da anonimizzare; dopo 2 minuti, ricaricando, ancora no.

- [x] **T-50.5 La regola scritta per la privacy (US-1314)**
  1. Apri [docs/security/conservazione-dati.md](../security/conservazione-dati.md). **Atteso:** la regola dei 10 anni,
     da quando si contano, il motivo cautelativo, cosa si cancella e i backup di 30 giorni: pronta per il registro dei
     trattamenti con il DPO.

## 51. Il ruolo nello storico (Sprint 22)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Con i ruoli sommati il
solo nome non basta: ogni evento nuovo registra il ruolo con cui la persona ha agito, e cronologia della segnalazione e
storico dell'azienda lo mostrano accanto al nome, per esempio «Mario Rossi (Operatore)» (PO, 30/11). Gli eventi
registrati prima, compresi quelli dei dati finti, restano con il solo nome. `tutor.operatore` è Tutor e Operatore.

> Nota (02/12): T-51.1 … T-51.4 riuscite dal PO sul suo PC, con il collaudo della PR #246 (`6e81c76`; T-51.2 riscritta
> in `a0f3dc5`). Unita con la #246 (`adba719`); in produzione con il prossimo deploy (migrazione V63).

- [x] **T-51.1 Presa in carico come Operatore (US-119)**
  1. Entra come `tutor.operatore` e prendi in carico una segnalazione dalla coda «Da prendere in carico».
  2. Apri la segnalazione, sezione «Cronologia». **Atteso:** «Presa in carico» con il tuo nome seguito da
     «(Operatore)», anche se sei pure Tutor; gli eventi dei dati finti con il solo nome.

- [x] **T-51.2 Esclusione e storico dell'azienda (US-119)**

  Escludere un'azienda vuol dire toglierla dalle mansioni proponibili di quella sola segnalazione (US-606).
  1. Nella stessa segnalazione, presa in carico, guarda la tabella delle mansioni proponibili. Se dice «Nessuna mansione
     proponibile», in «Filtri di compatibilità» scegli «Tutte le zone» e «Tutte le tipologie».
  2. Su una riga premi «Dettagli», poi «Escludi questa azienda»; scrivi il «Motivo dell'esclusione» (per esempio
     «Prova del ruolo») e premi «Conferma esclusione». **Atteso:** l'azienda compare in «Aziende escluse» e in
     «Cronologia» l'esclusione ha il tuo nome seguito da «(Operatore)».
  3. Apri la scheda di quell'azienda, sezione «Storico». **Atteso:** «Azienda esclusa» con il tuo nome e «(Operatore)».
  4. Torna alla segnalazione: in «Aziende escluse» premi «Togli l'esclusione», scrivi il motivo e premi «Conferma».
     **Atteso:** nello storico dell'azienda «Esclusione tolta» con «(Operatore)», e l'esclusione resta con
     «(Operatore)».

- [x] **T-51.3 Un'azione da Tutor (US-119)**
  1. Entra come `tutor2`, apri la segnalazione di «Demo Quattro Beneficiaria» e premi «Correggi progetto e mansione»;
     cambia la mansione e salva. **Atteso:** in «Cronologia» la correzione con il nome di `tutor2` seguito da «(Tutor)».

- [x] **T-51.4 Smartphone e tema scuro (US-119)**
  1. Ripeti la lettura della cronologia e dello storico con la finestra stretta come uno smartphone e con il tema scuro
     (🌙). **Atteso:** nome e ruolo leggibili, la pagina non scorre di lato.

## 52. La Home con le funzioni principali (Sprint 22)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). In cima alla Home ci sono i
grandi pulsanti delle funzioni principali di ogni ruolo e qualche collegamento più piccolo; con più ruoli sono divisi per
ruolo. Sotto resta l'elenco delle segnalazioni (PO, 01/12, Q18: «vediamo come torna, al massimo ristrutturiamo»). Nei
dati finti c'è 1 richiesta di contatto da prendere in carico; il controllo della conservazione gira ogni 2 minuti e segna
«Demo Nove» da anonimizzare.

> Nota (02/12): T-52.1 … T-52.6 riuscite dal PO sul suo PC, con il collaudo della PR #248 (`dc08956`). Unita con la
> #248 (`e6a3144`); in produzione con il deploy del 02/12, insieme a V60 … V63.

- [x] **T-52.1 Tutor (US-1315)**
  1. Entra come `tutor1`. **Atteso:** la pagina si chiama «Home», anche nel menu. In «Funzioni principali» i pulsanti
     grandi «Nuova segnalazione», «I miei beneficiari» con sotto «Nuovo beneficiario», e «Bacheca»; più piccoli
     «Aziende» e «Le mie richieste di contatto». Sotto, «Segnalazioni» con le viste e i filtri di prima.
  2. Prova i pulsanti. **Atteso:** ognuno apre la sua pagina.

- [x] **T-52.2 Coordinamento (US-1315)**
  1. Come `admin`, in «Utenti» apri i progetti di `tutor1` e nominalo Coordinatore di GOL.
  2. Come `tutor1`, apri la Home. **Atteso:** tra i collegamenti piccoli anche «Coordinamento».

- [x] **T-52.3 Operatore (US-1315)**
  1. Entra come `operatore.cc`. **Atteso:** i pulsanti grandi «Coda delle segnalazioni» con il numero di quelle da
     prendere in carico, «Segnalazioni in carico a me», «Richieste di contatto» con 1, «Aziende» con sotto «Nuova
     azienda»; più piccolo «Bacheca».
  2. Premi «Segnalazioni in carico a me». **Atteso:** l'elenco sotto passa alla vista «In carico a me».

- [x] **T-52.4 Amministratore (US-1315)**
  1. Entra come `admin` (almeno 2 minuti dopo l'avvio del collaudo). **Atteso:** i pulsanti grandi «Utenti» con sotto
     «Nuovo utente», «Progetti e cataloghi», «Beneficiari da anonimizzare» con 1, «Modelli dei documenti»; più
     piccoli «Testi dei messaggi», «Calendario» e «Accessi falliti».
  2. Premi «Beneficiari da anonimizzare». **Atteso:** l'elenco di tutti i beneficiari già filtrato su «Solo da
     anonimizzare», con «Demo Nove».

- [x] **T-52.5 Tutor e Operatore (US-1315)**
  1. Entra come `tutor.operatore`. **Atteso:** i gruppi «Tutor territoriale» e «Operatore Call Center», ciascuno con i
     suoi pulsanti; «Bacheca» compare una volta sola, grande, nel gruppo del Tutor, e «Aziende» una volta sola,
     grande, nel gruppo dell'Operatore.

- [x] **T-52.6 Smartphone e tema scuro (US-1315)**
  1. Ripeti T-52.5 con la finestra stretta come uno smartphone e con il tema scuro (🌙). **Atteso:** un pulsante per
     riga, leggibili, con i numeri visibili; la pagina non scorre di lato.

## 53. L'avvio del tutoraggio (Sprint 23)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Il Tutor avvia il
tutoraggio di un beneficiario in un suo progetto con il tutoraggio acceso: dalla scheda, oppure, per un beneficiario
seguito da altri, solo con il codice fiscale esatto in «I miei beneficiari». Un solo tutoraggio aperto per beneficiario
e nessuno con la segnalazione aperta di un altro Tutor (Q15); con la propria segnalazione aperta il Tutor lo avvia (PO,
02/12). Con il tutoraggio aperto la scheda la modifica il suo Tutor (Q14). Nei dati finti `tutor1` è in GOL, `tutor2`
in GOL e POLIS; «Demo Dieci» e «Demo Undici» sono di `tutor2` e mai segnalati, con i codici fiscali `DMDCBF92C15D612V`
e `DMNDBF95E52D612M`.

> Nota (02/12): T-53.1 … T-53.7 riuscite dal PO sul suo PC, con il collaudo della PR #252 (`b7e90bd`), dopo due
> correzioni chieste durante le prove: la propria segnalazione aperta non blocca l'avvio (solo quella di un altro Tutor,
> Q15) e gli avvisi dicono solo i fatti. Unita con la #252 (`e06b8f6`, V64); in produzione con il prossimo deploy.

- [x] **T-53.1 Il tutoraggio acceso in GOL e POLIS (US-1403)**
  1. Entra come `admin`, apri «Cataloghi» e nella sezione «Funzionalità dei progetti» premi «Modifica le
     funzionalità» di GOL; spunta «Tutoraggio con diario» e salva. Fai lo stesso per POLIS. **Atteso:** in tabella GOL e
     POLIS a «Sì» nella colonna «Tutoraggio con diario».

- [x] **T-53.2 Avvio dalla scheda (US-1403)**
  1. Entra come `tutor1`, apri «I miei beneficiari» e la scheda di «Demo Nove Beneficiaria». **Atteso:** la sezione
     «Tutoraggio» con «Non è in tutoraggio.» e il pulsante «Avvia il tutoraggio».
  2. Premi «Avvia il tutoraggio». **Atteso:** la finestra «Avvia il tutoraggio di Beneficiaria Demo Nove» con «Nel
     progetto GOL …» (l'unico progetto di `tutor1`). Premi «Avvia il tutoraggio» nella finestra. **Atteso:**
     «Tutoraggio avviato: ora segui tu Beneficiaria Demo Nove.» e «Lo segui tu, nel progetto GOL …, dal» la data di
     oggi.
  3. Torna a «I miei beneficiari» e aspetta 2 minuti (il controllo della conservazione del collaudo). **Atteso:** Demo
     Nove non è «Da anonimizzare»: l'avvio conta come attività.

- [x] **T-53.3 La segnalazione aperta di un altro Tutor blocca, la propria no (US-1403)**
  1. Sempre come `tutor1`, in «I miei beneficiari», nel riquadro «Trova con il codice fiscale», scrivi
     `DMQBFC85A41D612Q` (Demo Quattro, di `tutor2`, con una segnalazione aperta in POLIS) e premi «Trova». **Atteso:**
     «Beneficiario trovato: Beneficiaria Demo Quattro, Anno di nascita 1985» e in «Tutoraggio» «Ha una segnalazione
     aperta nel progetto POLIS ….», senza il nome del Tutor (`tutor1` non è in POLIS), e nessun pulsante.
  2. Apri la scheda di «Demo Otto Beneficiaria», che ha una segnalazione aperta di `tutor1` in GOL. **Atteso:** in
     «Tutoraggio» «Non è in tutoraggio.» e il pulsante «Avvia il tutoraggio».
  3. Premi «Avvia il tutoraggio» e poi «Avvia il tutoraggio» nella finestra. **Atteso:** «Tutoraggio avviato: ora segui
     tu Beneficiaria Demo Otto.» e «Lo segui tu, nel progetto GOL …, dal» la data di oggi. In «I miei beneficiari»,
     nella colonna «Segnalazione aperta», Demo Otto ha ancora il numero della sua segnalazione: la segnalazione
     prosegue.

- [x] **T-53.4 Un beneficiario di altri, solo con il codice fiscale (US-1403)**
  1. Come `tutor1`, in «I miei beneficiari» cerca «Dieci» nella ricerca per nome. **Atteso:** nessun beneficiario:
     Demo Dieci è di `tutor2`.
  2. In «Trova con il codice fiscale» scrivi solo `DMDCBF92` e premi «Trova». **Atteso:** «Codice fiscale non valido:
     controlla i 16 caratteri».
  3. Scrivi `dmdcbf92c15d612v` (le minuscole vanno bene) e premi «Trova». **Atteso:** «Beneficiario trovato:
     Beneficiario Demo Dieci, Anno di nascita 1992», nessun «Apri la scheda» e in «Tutoraggio» il pulsante «Avvia il
     tutoraggio».
  4. Premi «Avvia il tutoraggio» e poi «Avvia il tutoraggio» nella finestra. **Atteso:** si apre la scheda di Demo
     Dieci con «Tutoraggio avviato: ora segui tu Beneficiario Demo Dieci.», «Inserito da Tutor Due» e il pulsante
     «Modifica». In «I miei beneficiari» ora c'è anche «Demo Dieci Beneficiario».
  5. Entra come `tutor2` (chi l'ha inserito) e apri la scheda di Demo Dieci da «I miei beneficiari». **Atteso:** «In
     tutoraggio con Tutor Uno, nel progetto GOL …, dal» la data di oggi, e niente «Modifica»: la scheda la modifica chi
     lo segue (Q14).

- [x] **T-53.5 Due progetti, e un altro progetto (US-1403)**
  1. Come `tutor2`, apri la scheda di «Demo Undici Beneficiaria» e premi «Avvia il tutoraggio». **Atteso:** nella
     finestra la scelta «Progetto del tutoraggio» tra GOL e POLIS. Premi «Avvia il tutoraggio» senza scegliere.
     **Atteso:** «Scegli il progetto».
  2. Scegli POLIS e premi «Avvia il tutoraggio». **Atteso:** «Lo segui tu, nel progetto POLIS …, dal» la data di oggi.
  3. Entra come `tutor1` e in «Trova con il codice fiscale» cerca `DMNDBF95E52D612M`. **Atteso:** «In tutoraggio nel
     progetto POLIS ….», senza il nome del Tutor né la data, e nessun pulsante.
  4. Entra come `tutor2` e cerca `DMNVBF80A41D612J` (Demo Nove, in tutoraggio con `tutor1` in GOL, anche progetto di
     `tutor2`). **Atteso:** «In tutoraggio con Tutor Uno, nel progetto GOL …» e il collegamento «Apri la scheda».

- [x] **T-53.6 Chi non è Tutor (US-1403)**
  1. Entra come `admin`, apri «Tutti i beneficiari» e la scheda di Demo Dieci. **Atteso:** «In tutoraggio con Tutor
     Uno, nel progetto GOL …» e nessun pulsante «Avvia il tutoraggio».

- [x] **T-53.7 Smartphone e tema scuro (US-1403)**
  1. Come `tutor1`, ripeti la ricerca di T-53.5 passo 3 e apri la scheda di Demo Nove, con la finestra stretta come uno
     smartphone e con il tema scuro (🌙). **Atteso:** il riquadro della ricerca e la sezione «Tutoraggio» leggibili,
     la pagina non scorre di lato.

## 54. I miei tutoraggi (Sprint 23)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Il Tutor ritrova in «I
miei tutoraggi» i tutoraggi aperti che segue; il Coordinatore anche quelli dei Tutor del suo progetto. Nei dati finti
`tutor1` è in GOL, `tutor2` in GOL e POLIS; il tutoraggio è spento finché non lo accendi (T-54.1).

> Nota (02/12): T-54.1 … T-54.6 riuscite dal PO sul suo PC, con il collaudo della PR #255 (`523452f`). Unita con la
> #255 (`a11d611`, nessuna migrazione); in produzione con il prossimo deploy.

- [x] **T-54.1 Il pulsante nella Home (US-1408)**
  1. Entra come `tutor1`. **Atteso:** nella Home nessun pulsante «I miei tutoraggi»: il tutoraggio è spento in GOL.
  2. Entra come `admin`, apri «Cataloghi» e nella sezione «Funzionalità dei progetti» premi «Modifica le
     funzionalità» di GOL; spunta «Tutoraggio con diario» e salva. Fai lo stesso per POLIS.
  3. Entra come `tutor1`. **Atteso:** tra i pulsanti grandi della Home «I miei tutoraggi», prima di «Bacheca». Premilo.
     **Atteso:** la pagina «I miei tutoraggi» con «Nessun tutoraggio aperto.».

- [x] **T-54.2 I tutoraggi del Tutor (US-1408)**
  1. Sempre come `tutor1`, apri «I miei beneficiari» e la scheda di «Demo Nove Beneficiaria»; premi «Avvia il
     tutoraggio» e poi «Avvia il tutoraggio» nella finestra.
  2. In «I miei beneficiari», in «Trova con il codice fiscale», scrivi `DMDCBF92C15D612V` (Demo Dieci, di `tutor2`) e
     premi «Trova»; premi «Avvia il tutoraggio» e poi «Avvia il tutoraggio» nella finestra.
  3. Torna alla Home e premi «I miei tutoraggi». **Atteso:** «2 tutoraggi aperti», le colonne «Beneficiario»,
     «Progetto» e «Avviato il»; prima «Demo Dieci Beneficiario», poi «Demo Nove Beneficiaria», tutti e due in «GOL -
     Garanzia Occupabilità dei Lavoratori», avviati oggi.
  4. Premi «Demo Nove Beneficiaria». **Atteso:** si apre la sua scheda.

- [x] **T-54.3 La ricerca (US-1408)**
  1. In «I miei tutoraggi», in «Cerca per nome e cognome», scrivi `nove demo` e premi «Cerca». **Atteso:** «1
     tutoraggio aperto», solo Demo Nove, e il pulsante «Azzera i filtri».
  2. Scrivi `zeta` e premi «Cerca». **Atteso:** «Nessun tutoraggio corrisponde alla ricerca.».
  3. Premi «Azzera i filtri». **Atteso:** di nuovo i 2 tutoraggi.

- [x] **T-54.4 Due progetti e il filtro (US-1408)**
  1. Entra come `tutor2`, apri la scheda di «Demo Quattro Beneficiaria», che ha una segnalazione aperta di `tutor2` in
     POLIS; premi «Avvia il tutoraggio», scegli GOL e premi «Avvia il tutoraggio».
  2. Apri la scheda di «Demo Undici Beneficiaria», premi «Avvia il tutoraggio», scegli POLIS e premi «Avvia il
     tutoraggio».
  3. Apri «I miei tutoraggi» dalla Home. **Atteso:** «2 tutoraggi aperti», Demo Quattro in GOL e Demo Undici in POLIS;
     nessuna colonna «Tutor»; sopra l'elenco il menu «Progetto».
  4. In «Progetto» scegli «POLIS - Progetto di inclusione sociale». **Atteso:** solo Demo Undici.

- [x] **T-54.5 Il Coordinatore (US-1408)**
  1. Come `admin`, in «Utenti» apri i progetti di `tutor1` e nominalo Coordinatore di GOL.
  2. Entra come `tutor1` e apri «I miei tutoraggi». **Atteso:** il testo «I tutoraggi aperti che segui e quelli dei
     Tutor dei progetti che coordini.», la colonna «Tutor» e 3 tutoraggi: Demo Dieci e Demo Nove con «Tutor Uno», Demo
     Quattro con «Tutor Due». Demo Undici no: è in POLIS.
  3. Premi «Demo Quattro Beneficiaria». **Atteso:** si apre la sua scheda, con «In tutoraggio con Tutor Due».

- [x] **T-54.6 Smartphone e tema scuro (US-1408)**
  1. Come `tutor1`, apri «I miei tutoraggi» con la finestra stretta come uno smartphone e con il tema scuro (🌙).
     **Atteso:** ricerca ed elenco leggibili; l'elenco scorre di lato dentro il suo riquadro, la pagina no.

## 55. Il diario degli incontri (Sprint 23)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Il Tutor del tutoraggio
registra e corregge gli incontri nella sezione «Tutoraggio» della scheda; le note le leggono lui e il Coordinatore, gli
altri Tutor del progetto date e tipologie. Nei dati finti GOL ha le tipologie A3, B3 e B4; `tutor1` è in GOL, `tutor2`
in GOL e POLIS.

> Nota (02/12): T-55.1 … T-55.8 riuscite dal PO sul suo PC, con il collaudo della PR #257 (`09a1da8`). Unita con la
> #257 (`a5725e6`, V65); in produzione con il prossimo deploy.

- [x] **T-55.1 Il tutoraggio da cui partire (US-1404)**
  1. Entra come `admin`, apri «Cataloghi» e nella sezione «Funzionalità dei progetti» premi «Modifica le
     funzionalità» di GOL; spunta «Tutoraggio con diario» e salva.
  2. Entra come `tutor1`, apri «I miei beneficiari» e la scheda di «Demo Nove Beneficiaria»; premi «Avvia il
     tutoraggio» e poi «Avvia il tutoraggio» nella finestra. **Atteso:** sotto «Lo segui tu, nel progetto GOL …» il
     titolo «Diario degli incontri», «Nessun incontro registrato.» e il pulsante «Registra un incontro».

- [x] **T-55.2 Registrare un incontro (US-1404)**
  1. Premi «Registra un incontro». **Atteso:** la finestra «Registra un incontro» con «Data dell’incontro» (oggi),
     «Tipologia» con A3, B3, B4 e, in fondo, Pregresso, e «Note».
  2. Premi «Salva l’incontro» senza scegliere la tipologia né scrivere le note. **Atteso:** «Scegli la tipologia» e
     «Scrivi le note dell’incontro».
  3. Scegli A3, scrivi una nota, metti la data di domani e premi «Salva l’incontro». **Atteso:** «La data dell’incontro
     non può essere futura».
  4. Metti la data di ieri e premi «Salva l’incontro». **Atteso:** «Incontro registrato.» e nel diario la data di ieri,
     «A3» e la nota.

- [x] **T-55.3 Gli incontri fatti prima di NEXUS (US-1404)**
  1. Premi «Registra un incontro», metti la data 01/03/2025, scegli «Pregresso», scrivi «Incontri fatti prima di
     NEXUS» e salva. **Atteso:** nel diario prima l'incontro di ieri, poi «1 marzo 2025: Pregresso» con la nota.

- [x] **T-55.4 Correggere un incontro (US-1404)**
  1. Premi «Correggi» sotto l'incontro di ieri. **Atteso:** la finestra «Correggi l’incontro del» con la data di ieri,
     A3 e la nota.
  2. Scegli B3, cambia la nota e premi «Salva l’incontro». **Atteso:** «Incontro corretto.» e nel diario B3 con la nota
     nuova. Nessun pulsante per cancellare.

- [x] **T-55.5 L'ultimo incontro nei miei tutoraggi (US-1404)**
  1. Torna alla Home e premi «I miei tutoraggi». **Atteso:** Demo Nove con «Ultimo incontro» la data di ieri e
     «Incontri» 2.

- [x] **T-55.6 Un collega del progetto e il Coordinatore (US-1404)**
  1. Entra come `tutor2`; in «I miei beneficiari», in «Trova con il codice fiscale», scrivi `DMNVBF80A41D612J` (Demo
     Nove) e premi «Trova»; premi «Apri la scheda». **Atteso:** il «Diario degli incontri» con le date e le tipologie,
     senza le note, con «Le note le leggono solo il Tutor del tutoraggio e il Coordinatore del progetto.», e nessun
     pulsante.
  2. Come `admin`, in «Utenti» apri i progetti di `tutor2` e nominalo Coordinatore di GOL.
  3. Come `tutor2`, riapri la scheda di Demo Nove. **Atteso:** ora anche le note, e sempre nessun pulsante.

- [x] **T-55.7 Chi non vede il diario (US-1404)**
  1. Come `admin`, apri «Tutti i beneficiari» e la scheda di Demo Nove. **Atteso:** «In tutoraggio con Tutor Uno, nel
     progetto GOL …» e nessun «Diario degli incontri».

- [x] **T-55.8 Smartphone e tema scuro (US-1404)**
  1. Come `tutor1`, apri la scheda di Demo Nove e premi «Registra un incontro», con la finestra stretta come uno
     smartphone e con il tema scuro (🌙). **Atteso:** diario e finestra leggibili, i campi interi; la pagina non scorre
     di lato. Chiudi con «Annulla».

## 56. La chiusura del tutoraggio (Sprint 23)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Il Tutor del tutoraggio,
o il Coordinatore del progetto, lo chiude con l'esito; dopo, la scheda torna a chi l'ha inserita e il beneficiario si
può avviare a un nuovo tutoraggio. Nei dati finti `tutor1` è in GOL, `tutor2` in GOL e POLIS.

> Nota (03/12): T-56.1 … T-56.5 riuscite dal PO sul suo PC, con il collaudo della PR #259 (`b5a088a`). Unita con la
> #259 (`d549103`, V66); in produzione con il prossimo deploy.

- [x] **T-56.1 Due tutoraggi da chiudere (US-1405)**
  1. Entra come `admin`, apri «Cataloghi» e nella sezione «Funzionalità dei progetti» premi «Modifica le
     funzionalità» di GOL; spunta «Tutoraggio con diario» e salva.
  2. Entra come `tutor1`; in «I miei beneficiari», in «Trova con il codice fiscale», scrivi `DMDCBF92C15D612V` (Demo
     Dieci, di `tutor2`) e premi «Trova»; premi «Avvia il tutoraggio» e poi «Avvia il tutoraggio» nella finestra.
  3. Apri la scheda di «Demo Otto Beneficiaria», che ha una tua segnalazione aperta, e avvia il tutoraggio allo stesso
     modo. **Atteso:** in tutte e due le schede il pulsante «Chiudi il tutoraggio».

- [x] **T-56.2 L'esito è obbligatorio (US-1405)**
  1. Nella scheda di Demo Dieci premi «Chiudi il tutoraggio». **Atteso:** la finestra «Chiudi il tutoraggio di
     Beneficiario Demo Dieci» con «Esito»: Concluso, Abbandono, Inserito al lavoro.
  2. Premi «Chiudi il tutoraggio» nella finestra senza scegliere. **Atteso:** «Scegli l’esito».
  3. Scegli «Inserito al lavoro» e premi «Chiudi il tutoraggio». **Atteso:** «Tutoraggio chiuso con l’esito «Inserito
     al lavoro».», «Non è in tutoraggio.» con il pulsante «Avvia il tutoraggio», nessun diario e niente «Modifica»: la
     scheda è di nuovo di `tutor2`.
  4. Apri «I miei tutoraggi» dalla Home. **Atteso:** c'è solo Demo Otto.

- [x] **T-56.3 Dopo la chiusura (US-1405)**
  1. Entra come `tutor2` e apri la scheda di Demo Dieci. **Atteso:** «Non è in tutoraggio.», il pulsante «Modifica» e
     il pulsante «Avvia il tutoraggio»: si può avviare un tutoraggio nuovo.

- [x] **T-56.4 Il Coordinatore chiude (US-1405)**
  1. Sempre come `tutor2`, in «Trova con il codice fiscale» cerca `DMTBFC85A42D612D` (Demo Otto, in tutoraggio con
     `tutor1` in GOL) e premi «Apri la scheda». **Atteso:** «In tutoraggio con Tutor Uno …» e nessun «Chiudi il
     tutoraggio».
  2. Come `admin`, in «Utenti» apri i progetti di `tutor2` e nominalo Coordinatore di GOL.
  3. Come `tutor2`, riapri la scheda di Demo Otto. **Atteso:** «Chiudi il tutoraggio». Chiudilo con «Abbandono».
     **Atteso:** «Tutoraggio chiuso con l’esito «Abbandono».».
  4. Come `tutor1`, apri «I miei beneficiari». **Atteso:** Demo Otto ha ancora la sua segnalazione aperta nella colonna
     «Segnalazione aperta»: la segnalazione prosegue.

- [x] **T-56.5 Smartphone e tema scuro (US-1405)**
  1. Come `tutor2`, apri la scheda di Demo Dieci, avvia il tutoraggio in GOL e premi «Chiudi il tutoraggio», con la
     finestra stretta come uno smartphone e con il tema scuro (🌙). **Atteso:** la finestra leggibile, le tre scelte
     intere; la pagina non scorre di lato. Chiudi con «Annulla».

## 57. Lo storico dei tutoraggi nella scheda (Sprint 23)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). La scheda del beneficiario
elenca i tutoraggi chiusi con progetto, Tutor, date ed esito; i Tutor ne aprono gli incontri in sola lettura, con le
note solo per chi seguiva quel tutoraggio e per il Coordinatore. Nei dati finti `tutor1` è in GOL, `tutor2` in GOL e
POLIS; GOL ha le tipologie A3, B3 e B4.

> Nota (03/12): T-57.1 … T-57.5 riuscite dal PO sul suo PC, con il collaudo della PR #261 (`c8e1398`). Unita con la
> #261 (`faee131`, nessuna migrazione); in produzione con il prossimo deploy. Durante le prove il PO ha chiesto le date
> di avvio e di chiusura scelte da chi le registra: arrivano con la PR delle date (V67).

- [x] **T-57.1 Un tutoraggio chiuso in POLIS (US-1406)**
  1. Entra come `admin`, apri «Cataloghi» e nella sezione «Funzionalità dei progetti» accendi «Tutoraggio con diario»
     per GOL e per POLIS.
  2. Entra come `tutor2` e apri la scheda di «Demo Undici Beneficiaria»; premi «Avvia il tutoraggio», scegli POLIS e
     conferma.
  3. Premi «Registra un incontro», scegli «Pregresso», scrivi una nota e salva.
  4. Premi «Chiudi il tutoraggio», scegli «Concluso» e conferma. **Atteso:** sotto «Non è in tutoraggio.» il titolo
     «Tutoraggi precedenti» con «POLIS - Progetto di inclusione sociale», «Con Tutor Due, dal … al …» con la data di
     oggi due volte, ed «Esito: Concluso.».

- [x] **T-57.2 Il nuovo Tutor in un altro progetto (US-1406)**
  1. Entra come `tutor1`; in «I miei beneficiari», in «Trova con il codice fiscale», scrivi `DMNDBF95E52D612M` (Demo
     Undici) e premi «Trova». **Atteso:** nel risultato nessun «Tutoraggi precedenti».
  2. Premi «Avvia il tutoraggio» e poi «Avvia il tutoraggio» nella finestra. **Atteso:** la scheda di Demo Undici con il
     tuo tutoraggio in GOL e, sotto, «Tutoraggi precedenti» con quello di POLIS di Tutor Due.
  3. Premi «Mostra gli incontri». **Atteso:** il «Diario degli incontri» di POLIS con la data di oggi e «Pregresso»,
     senza la nota, con «Le note le leggono solo il Tutor del tutoraggio e il Coordinatore del progetto.» e nessun
     pulsante. Il pulsante ora si chiama «Nascondi gli incontri».

- [x] **T-57.3 Chi seguiva quel tutoraggio (US-1406)**
  1. Entra come `tutor2` e apri la scheda di Demo Undici da «I miei beneficiari». **Atteso:** «In tutoraggio con Tutor
     Uno …» e, in «Tutoraggi precedenti», «Mostra gli incontri»: il diario di POLIS con la nota, senza pulsanti per
     scrivere.

- [x] **T-57.4 Call Center e amministratore (US-1406)**
  1. Come `admin`, apri «Tutti i beneficiari» e la scheda di Demo Undici. **Atteso:** «Tutoraggi precedenti» con POLIS,
     Tutor Due, le date e «Esito: Concluso.», senza «Mostra gli incontri».

- [x] **T-57.5 Smartphone e tema scuro (US-1406)**
  1. Come `tutor1`, ripeti T-57.2 passo 3 con la finestra stretta come uno smartphone e con il tema scuro (🌙).
     **Atteso:** storico e diario leggibili; la pagina non scorre di lato.

## 58. Le date di avvio e di chiusura del tutoraggio (Sprint 23)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Richiesta del PO del
03/12: la data di avvio e quella di chiusura le sceglie chi avvia o chiude il tutoraggio, proposte a oggi. Nei dati
finti `tutor1` è in GOL; GOL ha le tipologie A3, B3 e B4.

> Nota (03/12): T-58.1 … T-58.4 riuscite dal PO sul suo PC, con il collaudo della PR #263 (`8117c9a`). Unita con la
> #263 (`72239f5`, V67); in produzione con il prossimo deploy.

- [x] **T-58.1 La data di avvio (US-1403)**
  1. Entra come `admin`, apri «Cataloghi» e nella sezione «Funzionalità dei progetti» accendi «Tutoraggio con diario»
     per GOL.
  2. Entra come `tutor1`, apri «I miei beneficiari» e la scheda di «Demo Nove Beneficiaria»; premi «Avvia il
     tutoraggio». **Atteso:** nella finestra «Data di avvio» con la data di oggi.
  3. Metti la data di domani e premi «Avvia il tutoraggio». **Atteso:** «La data di avvio non può essere futura».
  4. Metti 01/11/2026 e premi «Avvia il tutoraggio». **Atteso:** «Lo segui tu, nel progetto GOL …, dal 1 novembre
     2026.». In «I miei tutoraggi», nella colonna «Avviato il», «1 novembre 2026».

- [x] **T-58.2 La data di chiusura (US-1405)**
  1. Nella scheda di Demo Nove premi «Registra un incontro», metti 20/11/2026, scegli A3, scrivi una nota e salva.
  2. Premi «Chiudi il tutoraggio». **Atteso:** «Data di chiusura» con la data di oggi.
  3. Scegli «Concluso», metti 31/10/2026 e premi «Chiudi il tutoraggio». **Atteso:** «La data di chiusura non può essere
     prima dell’avvio (01/11/2026)».
  4. Metti 15/11/2026 e premi «Chiudi il tutoraggio». **Atteso:** «La data di chiusura non può essere prima
     dell'ultimo incontro (20/11/2026)».
  5. Metti 25/11/2026 e premi «Chiudi il tutoraggio». **Atteso:** «Tutoraggio chiuso con l’esito «Concluso».» e in
     «Tutoraggi precedenti» «Con Tutor Uno, dal 1 novembre 2026 al 25 novembre 2026. Esito: Concluso.».

- [x] **T-58.3 Un nuovo avvio dopo la chiusura (US-1403)**
  1. Premi «Avvia il tutoraggio», metti 20/11/2026 e conferma. **Atteso:** «La data di avvio non può essere prima della
     chiusura del tutoraggio precedente (25/11/2026)».
  2. Metti 25/11/2026 e conferma. **Atteso:** «Lo segui tu, nel progetto GOL …, dal 25 novembre 2026.».

- [x] **T-58.4 Smartphone e tema scuro**
  1. Come `tutor1`, nella scheda di Demo Nove premi «Chiudi il tutoraggio» con la finestra stretta come uno smartphone e
     con il tema scuro (🌙). **Atteso:** esito e data leggibili, il campo data intero; la pagina non scorre di lato.
     Chiudi con «Annulla».

## 59. La segnalazione collegata al tutoraggio (Sprint 23)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Nei progetti con
tutoraggio e segnalazioni la segnalazione nasce dal tutoraggio aperto e resta collegata; un altro Tutor non segnala il
beneficiario in tutoraggio. Nei dati finti `tutor1` è in GOL, `tutor2` in GOL e POLIS; Demo Uno (di `tutor1`) ha una
segnalazione «Nuova» in GOL, Demo Nove (di `tutor1`) e Demo Undici (di `tutor2`) nessuna.

> Nota (04/12): T-59.1 … T-59.6 riuscite dal PO sul suo PC, con il collaudo della PR #265 (`f7c6521`); su T-59.1 i
> pulsanti «Invia» sono diventati «Inserisci» (`fa08842`). Unita con la #265 (`f374c6b`, V68); in produzione con il
> prossimo deploy.

- [x] **T-59.1 Dal tutoraggio la segnalazione collegata (US-1407)**
  1. Entra come `admin`, apri «Cataloghi» e nella sezione «Funzionalità dei progetti» accendi «Tutoraggio con diario»
     per GOL.
  2. Entra come `tutor1`, apri «I miei beneficiari» e la scheda di «Demo Nove Beneficiaria»; premi «Avvia il
     tutoraggio» e poi «Avvia il tutoraggio» nella finestra. **Atteso:** nella sezione «Tutoraggio» il pulsante
     «Inserisci una segnalazione».
  3. Premi «Inserisci una segnalazione». **Atteso:** «Nuova segnalazione» con Beneficiario «Demo Nove Beneficiaria
     (1980)» e Progetto «GOL - Garanzia Occupabilità dei Lavoratori» già scelti.
  4. Scegli la Sede di competenza «Firenze», il Tipo di tirocinio «Extracurriculare» e la Mansione richiesta
     «Magazziniere»; premi «Inserisci segnalazione». **Atteso:** «Segnalazione n. … inviata».
  5. Torna alla scheda di Demo Nove. **Atteso:** sotto «Lo segui tu, nel progetto GOL …» la scritta «Segnalazione
     collegata» con «Segnalazione n. … (Nuova)»; «Inserisci una segnalazione» non c'è più.

- [x] **T-59.2 Dalla segnalazione al tutoraggio, e il Call Center (US-1407)**
  1. Nella scheda di Demo Nove premi «Segnalazione n. …». **Atteso:** nel dettaglio, in «Dati della segnalazione»,
     «Tutoraggio collegato» con «Con Tutor Uno, dal …» e la data di oggi; premendolo torni alla scheda.
  2. Entra come `operatore.cc`, apri «Tutti i beneficiari» e la scheda di Demo Nove. **Atteso:** nella sezione
     «Tutoraggio» «Segnalazione collegata» con il numero, senza il «Diario degli incontri».
  3. Premi «Segnalazione n. …». **Atteso:** il dettaglio con «Tutoraggio collegato».

- [x] **T-59.3 La segnalazione aperta si collega all'avvio (US-1407)**
  1. Entra come `tutor1` e apri la scheda di «Demo Uno Beneficiario»; premi «Avvia il tutoraggio» e poi «Avvia il
     tutoraggio» nella finestra. **Atteso:** «Segnalazione collegata» con la sua segnalazione «(Nuova)», e nessun
     «Inserisci una segnalazione».

- [x] **T-59.4 In tutoraggio con un altro Tutor (Q21)**
  1. Come `tutor1`, in «I miei beneficiari», in «Trova con il codice fiscale», scrivi `DMNDBF95E52D612M` (Demo Undici),
     premi «Trova», poi «Avvia il tutoraggio» e «Avvia il tutoraggio» nella finestra.
  2. Entra come `tutor2` e apri «Nuova segnalazione». **Atteso:** nell'elenco Beneficiario «Demo Undici Beneficiaria
     (1995) – in tutoraggio con Tutor Uno», che non si può scegliere.

- [x] **T-59.5 Chiusura con la segnalazione aperta (Q16)**
  1. Come `tutor1`, nella scheda di Demo Nove premi «Chiudi il tutoraggio», scegli «Concluso» e conferma. **Atteso:** in
     «Tutoraggi precedenti» il tutoraggio di GOL con «Segnalazione collegata» e «Segnalazione n. … (Nuova)».
  2. Premi «Segnalazione n. …». **Atteso:** la segnalazione prosegue «Nuova»; «Tutoraggio collegato» dice «Con Tutor
     Uno, dal … al … (chiuso)».

- [x] **T-59.6 Smartphone e tema scuro**
  1. Come `tutor1`, apri la scheda di Demo Uno con la finestra stretta come uno smartphone e con il tema scuro (🌙).
     **Atteso:** «Segnalazione collegata» e i pulsanti leggibili; la pagina non scorre di lato.

## 60. L'acquisizione del Call Center (Sprint 24)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Il Call Center non
«prende in carico» più: **acquisisce** le segnalazioni e le richieste di contatto (PO, 10/12); «presa in carico» resta
solo del Tutor sul beneficiario. Cambiano solo le parole. Nei dati finti la coda ha una segnalazione «Nuova» di GOL con
la mansione «Magazziniere»; `operatore.cc` ha già acquisito le altre e la richiesta di contatto per «Bar Pasticceria
Demo Stella»; `tutor.operatore` è Tutor e Operatore.

> Nota (10/12): T-60.1 … T-60.4 riuscite dal PO sul suo PC, con il collaudo della PR #274 (`10c4452`). Unita con la
> #274 (`fecc443`, nessuna migrazione); in produzione con il prossimo deploy.

- [x] **T-60.1 La coda e l'acquisizione (US-406)**
  1. Entra come `operatore.cc`. **Atteso:** nella Home, in «Funzioni principali», «Coda delle segnalazioni» con
     «1 da acquisire», «Segnalazioni acquisite da me» e «Richieste di contatto» con «1 da acquisire»; sotto, le viste
     «Da acquisire», «Da approvare», «Acquisite da me» e «Tutte».
  2. Nella vista «Da acquisire» premi «Acquisisci» sulla segnalazione «Nuova». **Atteso:** «Segnalazione n. …
     acquisita.» con «Lavora la segnalazione n. …»; nella vista «Da acquisire» «Nessuna segnalazione da acquisire.».
  3. Apri la vista «Acquisite da me». **Atteso:** c'è la segnalazione appena acquisita; la colonna dell'operatore, in
     «Tutte», si chiama «Acquisita da».

- [x] **T-60.2 Il dettaglio e la cronologia (US-406)**
  1. Come `operatore.cc`, premi «Lavora la segnalazione n. …» della segnalazione appena acquisita. **Atteso:** sotto
     il titolo «Stato: In lavorazione · acquisita da te».
  2. Guarda la cronologia. **Atteso:** l'evento «Acquisizione – da «Nuova» a «In lavorazione»» con il tuo nome.

- [x] **T-60.3 Una segnalazione acquisita da un collega (US-406)**
  1. Entra come `tutor.operatore`, apri la vista «Tutte» e la segnalazione «In lavorazione» di POLIS. **Atteso:**
     «acquisita da Operatore Call Center» e il pulsante «Acquisiscila tu».
  2. Premi «Acquisiscila tu». **Atteso:** «Ora la segnalazione è acquisita da te e compare nelle tue lavorazioni.».

- [x] **T-60.4 Le richieste di contatto (US-406)**
  1. Come `operatore.cc`, apri «Richieste di contatto». **Atteso:** in cima la richiesta per «Officina Meccanica Demo
     del Ponte» con lo stato «Aperta»; poi quella per «Bar Pasticceria Demo Stella» con lo stato «Acquisita».
  2. Premi «Acquisisci» sulla richiesta per l'officina. **Atteso:** «Hai acquisito la richiesta di contatto n. …»; il
     numero accanto a «Richieste di contatto» sparisce.
  3. Entra come `tutor1` e apri «Le mie richieste». **Atteso:** tutte e due le richieste con lo stato «Acquisita» e il
     nome dell'operatore.

## 61. La presa in carico in tutti i progetti (Sprint 24)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Il tutoraggio diventa la
**presa in carico** del beneficiario, in tutti i progetti (PO, 09/12); il diario degli incontri resta solo nei progetti
con il tutoraggio acceso, e l'ente che lo ha in carico è obbligatorio (PO, 10/12). Nei dati finti `tutor1` è in GOL, il
tutoraggio è spento in tutti i progetti e nessun beneficiario ha l'ente; Demo Uno (di `tutor1`) ha una segnalazione
«Nuova» in GOL.

> Nota (10/12): dopo il primo collaudo del PO, la pagina si chiama «I miei beneficiari in carico» e conta «N beneficiari
> in carico»; le pagine che si aprono dalla Home hanno «Torna alla Home»; accendendo il tutoraggio, le prese in carico
> già aperte ricevono il diario («le funzionalità aggiunte valgono anche per il pregresso»).

> Nota (10/12): T-61.1 … T-61.6 riuscite dal PO sul suo PC, con il collaudo della PR #276 (`2cc9ef6`). Unita con la
> #276 (`2ececd9`, V69); in produzione con il prossimo deploy.

- [x] **T-61.1 La presa in carico senza tutoraggio, con l'ente (US-1413)**
  1. Entra come `tutor1`. **Atteso:** nella Home, in «Funzioni principali», il pulsante «I miei beneficiari in carico»;
     la pagina ha sopra il titolo «Torna alla Home» e dice «Nessun beneficiario in carico.».
  2. Apri «I miei beneficiari» e la scheda di «Demo Nove Beneficiaria». **Atteso:** la sezione «Presa in carico» con
     «Non è preso in carico.» e il pulsante «Prendi in carico».
  3. Premi «Prendi in carico». **Atteso:** la finestra «Prendi in carico Beneficiaria Demo Nove» con «Nel progetto GOL -
     Garanzia Occupabilità dei Lavoratori.», la «Data di avvio» di oggi e «Ente che lo ha in carico», con sotto «Nella
     scheda non c'è: serve per prenderlo in carico.».
  4. Premi «Prendi in carico» nella finestra senza scegliere l'ente. **Atteso:** «Scegli l'ente che lo ha in carico».
  5. Scegli «Comune di Firenze» e premi «Prendi in carico». **Atteso:** «Preso in carico: ora segui tu Beneficiaria Demo
     Nove.», «Lo hai in carico tu, nel progetto GOL …, dal …» e «Chiudi la presa in carico»; nessun «Diario degli
     incontri» né «Registra un incontro»; in «Informazioni riservate» «Ente che lo ha in carico» è «Comune di Firenze».

- [x] **T-61.2 L'ente non si toglie (US-1413)**
  1. Nella scheda di Demo Nove premi «Modifica». **Atteso:** la parte con l'ente e il case manager si chiama «Ente e
     case manager».
  2. In «Ente che lo ha in carico» scegli «Seleziona…» e premi «Salva modifiche». **Atteso:** sul campo «L'ente non si
     può togliere mentre il beneficiario è preso in carico»; nulla è salvato.

- [x] **T-61.3 I miei beneficiari in carico (US-1413)**
  1. Apri «I miei beneficiari in carico» dalla Home. **Atteso:** «1 beneficiario in carico» con Demo Nove, GOL, la data
     di oggi e, al posto dell'ultimo incontro, «Senza diario».
  2. Premi «Torna alla Home». **Atteso:** la Home.

- [x] **T-61.4 Con il tutoraggio acceso, il diario (US-1413)**
  1. Entra come `admin`, apri «Cataloghi» e nella sezione «Funzionalità dei progetti» accendi «Tutoraggio con diario»
     per GOL.
  2. Entra come `tutor1`, apri la scheda di «Demo Uno Beneficiario», premi «Prendi in carico», scegli «Comune di
     Firenze» e premi «Prendi in carico». **Atteso:** «Lo hai in carico tu …», il «Diario degli incontri» con «Registra
     un incontro» e «Segnalazione collegata» con la sua segnalazione «(Nuova)».
  3. Torna alla scheda di Demo Nove. **Atteso:** ora c'è il «Diario degli incontri» con «Registra un incontro»: il
     tutoraggio acceso vale anche per le prese in carico già aperte.
  4. Apri «I miei beneficiari in carico». **Atteso:** «2 beneficiari in carico»; per Demo Nove, al posto di «Senza
     diario», «Nessuno» e 0 incontri.

- [x] **T-61.5 La chiusura e lo storico (US-1413)**
  1. Nella scheda di Demo Nove premi «Chiudi la presa in carico», scegli «Concluso» e premi «Chiudi la presa in
     carico». **Atteso:** «Presa in carico chiusa con l'esito «Concluso».», poi «Prese in carico precedenti» con GOL e
     «Mostra gli incontri».

- [x] **T-61.6 «Torna alla Home» nelle sezioni**
  1. Come `tutor1`, apri dalla Home «I miei beneficiari», «Bacheca», «Nuova segnalazione» e «Nuovo beneficiario».
     **Atteso:** sopra il titolo di ognuna «Torna alla Home», che riporta alla Home.
  2. Apri la scheda di un beneficiario. **Atteso:** in alto il suo ritorno («Torna ai miei beneficiari»), non «Torna
     alla Home».

## 62. Le segnalazioni dalla presa in carico (Sprint 24)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). La segnalazione nasce solo
dalla **presa in carico** del beneficiario, nel suo progetto (PO, 09/12); il progetto non si cambia, chi ha registrato
il beneficiario senza averlo in carico ne legge la scheda e basta, e lo spostamento tra Tutor sposta anche la presa in
carico (PO, 10/12). Nei dati finti le segnalazioni aperte hanno già la loro presa in carico (come farà la V70 in
produzione): `tutor1` ha in carico in GOL Demo Uno, Demo Due, Demo Tre, Demo Sei e Demo Otto, tutti con una
segnalazione aperta, e ha registrato Demo Nove, non in carico; `tutor2` ha registrato Demo Dieci e Demo Undici, non in
carico.

> Nota (11/12): T-62.1 … T-62.5 riuscite dal PO sul suo PC, con il collaudo della PR #278 (`7dc096d`). Unita con la
> #278 (`85edfce`, V70); in produzione con il prossimo deploy.

- [x] **T-62.1 Si segnala solo chi è in carico (US-1414)**
  1. Entra come `tutor1` e apri «I miei beneficiari in carico». **Atteso:** «5 beneficiari in carico»: Demo Uno, Demo
     Due, Demo Tre, Demo Sei e Demo Otto, in GOL.
  2. Apri «Nuova segnalazione». **Atteso:** al posto del modulo «Nessuno dei tuoi beneficiari si può segnalare ora», con
     «Si segnalano solo i beneficiari che hai in carico, senza una segnalazione aperta.».
  3. Apri «I miei beneficiari». **Atteso:** la colonna «Presa in carico» dice «In carico a te in GOL - Garanzia
     Occupabilità dei Lavoratori» per Demo Uno e «Non in carico» per Demo Nove.
  4. Apri la scheda di «Demo Nove Beneficiaria». **Atteso:** «Non è preso in carico.» con «Prendi in carico», e nessun
     «Modifica»: chi l'ha registrata la legge soltanto.
  5. Premi «Prendi in carico», scegli «Comune di Firenze» come «Ente che lo ha in carico» e premi «Prendi in carico».
     **Atteso:** «Lo hai in carico tu, nel progetto GOL - Garanzia Occupabilità dei Lavoratori, …», il pulsante
     «Modifica» e il pulsante «Inserisci una segnalazione».

- [x] **T-62.2 Il progetto è quello della presa in carico (US-1414)**
  1. Premi «Inserisci una segnalazione». **Atteso:** in «Beneficiario» «Demo Nove Beneficiaria (1980)»; sotto
     «Progetto», al posto del menu, «Il progetto della presa in carico: GOL - Garanzia Occupabilità dei Lavoratori.»;
     nell'elenco gli altri con «segnalazione n. … aperta», non selezionabili.
  2. Scegli «Firenze» in «Sede di competenza», «Extracurriculare» in «Tipo di tirocinio» e «Magazziniere» in «Mansione
     richiesta», poi premi «Inserisci segnalazione». **Atteso:** «Segnalazione n. … inviata»; nella scheda di Demo Nove,
     in «Segnalazione collegata», «Segnalazione n. … (Nuova)».
  3. Apri la segnalazione e premi «Correggi la mansione». **Atteso:** «Puoi correggere la mansione fino alla proposta
     all'azienda. Il progetto è quello della presa in carico, GOL - Garanzia Occupabilità dei Lavoratori, e non si
     cambia.», senza il campo «Progetto»; premi «Annulla».

- [x] **T-62.3 Dopo il censimento, la scheda (US-1414)**
  1. Apri «Nuovo beneficiario», compila i campi obbligatori e premi «Registra beneficiario». **Atteso:** «Beneficiario
     registrato» con «… è stato registrato. Per inserire una segnalazione prendilo prima in carico dalla sua scheda.» e
     il pulsante «Apri la scheda», che apre la sua scheda con «Prendi in carico».

- [x] **T-62.4 La candidatura dalla bacheca (US-1414)**
  1. Entra come `tutor2`. Apri la scheda di «Demo Dieci Beneficiario» e prendilo in carico nel progetto «GOL - Garanzia
     Occupabilità dei Lavoratori» con «Comune di Firenze»; poi apri la scheda di «Demo Undici Beneficiaria» e prendila
     in carico nel progetto «POLIS - Progetto di inclusione sociale» con «Comune di Firenze».
  2. Apri «Bacheca» e «Candida un beneficiario» su «Tirocinio cameriere di sala», riservato a GOL. **Atteso:** «Progetto
     della segnalazione: GOL - Garanzia Occupabilità dei Lavoratori (l'annuncio è riservato a questo progetto).»;
     nell'elenco «Demo Undici Beneficiaria (1995) – in carico a te nel progetto POLIS - Progetto di inclusione
     sociale», non selezionabile, e «Demo Dieci Beneficiario (1992)» già scelto.
  3. Scegli «Firenze» e «Extracurriculare» e premi «Invia la candidatura». **Atteso:** «Candidatura inviata:
     segnalazione n. …».

- [x] **T-62.5 Lo spostamento sposta anche la presa in carico (US-111, US-1414)**
  1. Entra come `admin`, apri «Utenti» e premi «Segnalazioni» su `tutor1`. **Atteso:** sotto il testo «… con ogni
     segnalazione passano anche il beneficiario e la sua presa in carico, con tirocinio e documenti.».
  2. Lascia selezionata solo la segnalazione di Demo Nove, scegli `tutor2` come «Tutor che le riceve» e sposta.
     **Atteso:** «1 segnalazione spostata a …, con il beneficiario.».
  3. Entra come `tutor2` e apri «I miei beneficiari in carico». **Atteso:** c'è Demo Nove, in GOL; nella sua scheda
     «Lo hai in carico tu …» e «Modifica».
  4. Entra come `tutor1` e apri «I miei beneficiari in carico». **Atteso:** Demo Nove non c'è più.

## 63. Il censimento del beneficiario (Sprint 24)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Il beneficiario si
**censisce** partendo dal codice fiscale e nasce **in carico** a chi lo censisce, in un suo progetto attivo; data e
luogo di nascita e residenza passano dalla scheda del tirocinio a quella del beneficiario (la V71 copia quelli già
scritti nelle schede dei tirocini); zona, patente, mezzo proprio e L. 68/99 diventano facoltativi (PO, 11/12). Nei dati
finti `tutor1` ha un solo progetto, GOL; Demo Dieci è di `tutor2` e non è in carico; Demo Sette (`tutor2`, POLIS) ha la
proposta accolta. Il caso «Prendi in carico» di un beneficiario senza codice fiscale nella scheda (il codice si scrive
nella finestra) non ha dati finti adatti, perché quelli senza codice sono già in carico: lo coprono le prove
automatiche.

> Nota (12/12): T-63.1 … T-63.5 riuscite dal PO sul suo PC, con il collaudo della PR #281 (`ae4c47b`). Unita con la
> #281 (`d94d774`, V71); in produzione con il prossimo deploy.

- [x] **T-63.1 Si parte dal codice fiscale: già censito (US-208)**
  1. Entra come `tutor1`. **Atteso:** nella Home, nella scheda «I miei beneficiari», il collegamento «Censisci un
     beneficiario».
  2. Premilo. **Atteso:** la pagina «Censimento del beneficiario» con la sezione «Codice fiscale del beneficiario», il
     campo «Codice fiscale» e il pulsante «Continua».
  3. Scrivi `dmdcbf92c15d612v` e premi «Continua». **Atteso:** «Beneficiario trovato: Beneficiario Demo Dieci, Anno di
     nascita 1992» con il pulsante «Prendi in carico» e nessun modulo da compilare.

- [x] **T-63.2 Codice nuovo: il modulo con il codice già scritto (US-208)**
  1. Nel campo «Codice fiscale» scrivi `DMDBFC96C60D612B` al posto del codice di prima e premi «Continua». **Atteso:**
     il titolo «Dati del beneficiario»; il codice fiscale già scritto, non modificabile, con il pulsante «Cambia il
     codice fiscale»; in fondo la sezione «Presa in carico» con «Progetto: GOL - Garanzia Occupabilità dei Lavoratori» e
     la «Data di avvio della presa in carico» di oggi.
  2. Premi «Cambia il codice fiscale». **Atteso:** di nuovo «Codice fiscale del beneficiario», con il codice di prima
     nel campo; premi «Continua».
  3. Premi «Censisci» senza compilare nulla. **Atteso:** «Correggi 5 errori»: Nome, Cognome, Anno di nascita, Genere ed
     «Ente che lo ha in carico: Scegli l'ente che lo ha in carico». Zona, patente, mezzo proprio e L. 68/99 non sono tra
     gli errori: sono «Non indicata» e «Non indicato».
  4. Scrivi «Beneficiaria» in «Nome» e «Demo Dodici» in «Cognome», scegli «Femmina» in «Genere», 21/03/1996 in «Data di
     nascita» e «Comune di Firenze» in «Ente che lo ha in carico». **Atteso:** al posto del campo «Anno di nascita» il
     testo «Anno di nascita: 1996, dalla data di nascita.».
  5. Premi «Censisci». **Atteso:** «Codice fiscale: Il codice fiscale non corrisponde alla data di nascita»; nulla
     salvato.
  6. Correggi la data in 20/03/1996, scrivi «Firenze» in «Luogo di nascita», scegli «Sesto Fiorentino (FI)» in «Comune
     di residenza», scrivi «Via Gramsci» e «12» in «Via o piazza di residenza» e «Numero civico», poi premi «Censisci».
     **Atteso:** «Beneficiario censito» con «Hai censito Beneficiaria Demo Dodici: è in carico a te nel progetto GOL -
     Garanzia Occupabilità dei Lavoratori.».

- [x] **T-63.3 La scheda del beneficiario censito (US-208)**
  1. Premi «Apri la scheda». **Atteso:** «Lo hai in carico tu, nel progetto GOL - Garanzia Occupabilità dei Lavoratori,
     …» con «Inserisci una segnalazione»; nella sezione «Nascita e residenza» «Data di nascita 20/03/1996», «Luogo di
     nascita Firenze», «Residenza Via Gramsci 12, Sesto Fiorentino (FI)» e «Zona di residenza Non indicata»; in
     «Mobilità» «Patente Non indicato».
  2. Premi «Modifica», scegli «Sì» in «Patente» e premi «Salva modifiche». **Atteso:** «Patente: Scegli almeno un tipo
     di patente»; nulla salvato.
  3. Spunta «B» in «Patenti possedute» e salva. **Atteso:** «Modifiche salvate.»; in «Mobilità» «Patente B».

- [x] **T-63.4 La scheda del tirocinio legge i dati del beneficiario (US-208)**
  1. Entra come `tutor2`, apri la segnalazione di «Demo Sette Beneficiario», premi «Appuntamento fissato» e conferma,
     poi «Apri la scheda del tirocinio». **Atteso:** nella sezione «Dati del beneficiario per i documenti» i dati in
     sola lettura (il codice fiscale `DMSBFC88A01D612V`, gli altri «Non indicato») e il collegamento «Completa o
     correggi i dati nella scheda del beneficiario»; nessun campo da compilare.
  2. Nell'avvio del tirocinio premi «Data di nascita del beneficiario» tra i dati che mancano. **Atteso:** il focus sul
     collegamento «Completa o correggi i dati nella scheda del beneficiario».
  3. Premilo, poi «Modifica»: scrivi 01/01/1988 in «Data di nascita» e «Firenze» in «Luogo di nascita»; nei dati finti
     Demo Sette è in carico senza ente, quindi scegli anche «Comune di Firenze» in «Ente che lo ha in carico», e salva.
     **Atteso:** «Modifiche salvate.»; tornando alla scheda del tirocinio, «Data di nascita 01/01/1988» e «Luogo di
     nascita Firenze».

- [x] **T-63.5 Smartphone e tema scuro (US-208)**
  1. Apri il censimento e la scheda del beneficiario con la finestra stretta come uno smartphone e con il tema scuro
     (🌙). **Atteso:** campi, scelte «Sì / No / Non indicato», avvisi ed errori leggibili, nessuno scorrimento di lato.

## 64. Il focus sulla scheda e l'ente durante la presa in carico (Sprint 24)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Due correzioni emerse
dalla prova in Chrome di US-208, senza punti: aprendo una scheda che carica i dati il focus andava in cima alla pagina
invece che sul titolo; modificando la scheda di un beneficiario in carico senza ente il messaggio diceva che l'ente
«non si può togliere», anche se non c'era. Nei dati finti Demo Dieci è di `tutor2`; Demo Sette (`tutor2`) è in carico
senza ente.

> Nota (13/12): T-64.1 e T-64.2 riuscite dal PO sul suo PC, con il collaudo della PR #282 (`9c290f2`). Unita con la
> #282 (`615b491`, nessuna migrazione); in produzione con il prossimo deploy.

- [x] **T-64.1 Aprendo una scheda il focus va sul titolo**
  1. Entra come `tutor2` e nella Home premi «I miei beneficiari». Con il tasto Tab arriva a «Demo Dieci Beneficiario»
     e premi Invio. **Atteso:** la scheda di «Beneficiario Demo Dieci»; premendo Tab una volta il focus va sul primo
     comando sotto il titolo, non su «Salta al contenuto principale» in cima alla pagina.

- [x] **T-64.2 Beneficiario in carico senza ente: l'ente è obbligatorio**
  1. Sempre come `tutor2`, nella Home premi «I miei beneficiari in carico», apri «Demo Sette Beneficiario» e premi
     «Modifica». **Atteso:** «Ente che lo ha in carico (obbligatorio)» con «Obbligatorio per la presa in carico.».
  2. Premi «Salva modifiche» senza scegliere l'ente. **Atteso:** «Correggi 1 errore prima di continuare» con «Ente che
     lo ha in carico: Scegli l’ente che lo ha in carico»; nulla è salvato.
  3. Scegli «Comune di Firenze» e premi «Salva modifiche». **Atteso:** «Modifiche salvate.» e nella scheda l'ente
     «Comune di Firenze».

## 65. I dati per la segnalazione (Sprint 24)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Per inserire la
segnalazione, e la candidatura dalla bacheca, servono la **zona di residenza** e il **mezzo di trasporto abituale**
(PO, 13/12); patente, veicolo proprio e L. 68/99 restano facoltativi. Se mancano, il modulo li elenca con il
collegamento alla scheda e la segnalazione non parte. Per il tirocinio di inclusione l'ente non si chiede più, perché
c'è dalla presa in carico: servono solo i dati del case manager. Nei dati finti tutti i beneficiari hanno zona e mezzo
di trasporto, quindi si censisce un beneficiario nuovo; Demo Sette (`tutor2`) è in carico senza ente.

> Nota (13/12): T-65.1 … T-65.5 riuscite dal PO sul suo PC, con il collaudo della PR #284 (`2fa547c`). Unita con la
> #284 (`7134320`, nessuna migrazione); in produzione con il prossimo deploy.

- [x] **T-65.1 Dati mancanti: la segnalazione non parte (US-209)**
  1. Entra come `tutor1`, premi «Censisci un beneficiario», scrivi `DMDBFC96C60D612B` e premi «Continua». Scrivi
     «Beneficiaria» in «Nome» e «Demo Dodici» in «Cognome», scegli «Femmina» in «Genere», 20/03/1996 in «Data di
     nascita» e «Comune di Firenze» in «Ente che lo ha in carico»; lascia «Zona di residenza» su «Non indicata» e
     «Mezzo di trasporto abituale» su «Seleziona…». Premi «Censisci». **Atteso:** «Beneficiario censito».
  2. Premi «Apri la scheda». **Atteso:** «Zona di residenza», «Patente», «Dispone di un veicolo proprio», «Mezzo di
     trasporto abituale» e «Iscritto al collocamento mirato (L. 68/99)» «Non indicato» (la zona «Non indicata»).
  3. Premi «Inserisci una segnalazione». **Atteso:** nella pagina «Nuova segnalazione», in «Beneficiario», «Demo Dodici
     Beneficiaria (1996) – dati da completare»; sotto il campo «Mancano: zona di residenza, mezzo di trasporto
     abituale.» con il collegamento «Completa i dati nella scheda del beneficiario».
  4. Scegli «Borgo San Lorenzo» in «Sede di competenza», «Extracurriculare» in «Tipo di tirocinio» e «Addetto alle
     pulizie» in «Mansione richiesta», poi premi «Inserisci segnalazione». **Atteso:** «Correggi 1 errore prima di
     continuare» con «Beneficiario: Mancano dati per inserire la segnalazione»; nessuna segnalazione inserita.

- [x] **T-65.2 Anche la candidatura dalla bacheca (US-209)**
  1. Apri «Bacheca» dal menu e, nell'«Annuncio #2 · Cameriere di sala», premi «Candida un beneficiario». Scegli «Demo
     Dodici Beneficiaria (1996) – dati da completare» in «Beneficiario». **Atteso:** lo stesso «Mancano: zona di
     residenza, mezzo di trasporto abituale.» con «Completa i dati nella scheda del beneficiario».
  2. Scegli «Borgo San Lorenzo» in «Sede di competenza» ed «Extracurriculare» in «Tipo di tirocinio», poi premi «Invia
     la candidatura». **Atteso:** «Correggi 1 errore prima di continuare» con «Beneficiario: Mancano dati per inserire
     la segnalazione»; nella «Bacheca» l'annuncio #2 ha ancora «Candida un beneficiario» (non è bloccato).

- [x] **T-65.3 Completati i dati, la segnalazione si inserisce (US-209)**
  1. Nella «Bacheca» premi di nuovo «Candida un beneficiario» nell'annuncio #2, scegli Demo Dodici e premi «Completa i
     dati nella scheda del beneficiario». **Atteso:** la pagina «Modifica di Beneficiaria Demo Dodici».
  2. Scegli «Bagno a Ripoli» in «Zona di residenza» e «Mezzi pubblici» in «Mezzo di trasporto abituale»; lascia patente,
     veicolo proprio e L. 68/99 «Non indicato». Premi «Salva modifiche». **Atteso:** «Modifiche salvate.».
  3. Premi «Inserisci una segnalazione». **Atteso:** in «Beneficiario» «Demo Dodici Beneficiaria (1996)», senza «dati
     da completare» e senza l'elenco «Mancano».
  4. Scegli sede, tipo e mansione come in T-65.1 e premi «Inserisci segnalazione». **Atteso:** «Segnalazione n. …
     inviata».

- [x] **T-65.4 Tirocinio di inclusione: l'ente non si chiede più (US-209)**
  1. Entra come `tutor2`, apri la segnalazione di «Demo Sette Beneficiario», premi «Appuntamento fissato» e conferma,
     poi «Apri la scheda del tirocinio». **Atteso:** in «Tipo di tirocinio» «Di inclusione (non disponibile)» e sotto
     «Per scegliere «Di inclusione» completa nella scheda del beneficiario: il nome del case manager, la mail del case
     manager, il telefono del case manager.»; l'ente non è tra i dati, anche se Demo Sette non lo ha.

- [x] **T-65.5 Smartphone e tema scuro (US-209)**
  1. Ripeti T-65.1 passo 3 e T-65.2 passo 1 con la finestra stretta come uno smartphone e con il tema scuro (🌙).
     **Atteso:** l'elenco «Mancano: …» e il collegamento leggibili sotto il campo, nessuno scorrimento di lato.

## 66. L'ente in «Cataloghi» (Sprint 25)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Correzione senza punti
decisa nella review dello Sprint 24 (§8.4): l'ente serve per ogni presa in carico, ma l'introduzione degli enti in
«Cataloghi» parlava solo dei tirocini di inclusione.

> Nota (14/12): T-66.1 riuscita dal PO sul suo PC, con il collaudo della PR #290 (`d5ac2dd`). Unita con la #290
> (`d8e5bb6`, nessuna migrazione); in produzione con il prossimo deploy.

- [x] **T-66.1 L'introduzione degli enti parla della presa in carico**
  1. Entra come `admin` e nel menu premi «Cataloghi». Scorri fino alla sezione «Enti di presa in carico». **Atteso:**
     «Gli enti che hanno in carico i beneficiari, scelti con la presa in carico. Nei tirocini di inclusione i loro
     dati compaiono nella convenzione e nel progetto personalizzato.»

## 67. La partita IVA dal Registro Imprese (Sprint 25)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Le aziende arrivate dal
database attuale senza partita IVA la prendono dal Registro Imprese (InfoCamere, CC BY 4.0). Con l'abbinamento esatto
si trascrive da sola, anche da una società cancellata. Altrimenti c'è una proposta da valutare: la società più simile
dello stesso comune, oppure l'unica con lo stesso nome in un altro comune (PO, 14/12). Nei dati finti, con società e
partite IVA inventate:
- «Demo Bar del Centro» ha la proposta di una società registrata a Sesto Fiorentino;
- la nuova «Demo Pizzeria da Gino» ha la proposta di una società cancellata;
- «Demo Commercio al Dettaglio S.p.A.» ha la partita IVA trascritta da una società cancellata.

> Nota (14/12, US-1313): dai dati finti della §68 c'è anche «Demo Lavanderia Verdi», da valutare. Nei collaudi
> successivi, in T-67.1 le aziende da valutare sono 3 e quelle da completare 4.

> Nota (14/12): T-67.1 … T-67.5 riuscite dal PO sul suo PC, con il collaudo della PR #291 (`e34dd8d`). Unita con
> la #291 (`1a8afce`, V72). T-67.6 in produzione il 14/12, dopo il deploy di `dae118d`: primo giro «aziende esaminate
> 13796; trascritte 1338 (cancellate 270); da valutare 1235; senza proposta 9636; aziende cambiate 2573», secondo
> giro «aziende cambiate 0»; con i due filtri 1235 aziende. Rispetto alla prova in locale mancano 3 aziende, quelle
> con la partita IVA completata a mano.

- [x] **T-67.1 Le aziende da valutare (US-516)**
  1. Entra come `operatore.cc` e nel menu premi «Aziende». **Atteso:** nella colonna «Partita IVA» c'è «Da valutare»
     per «Demo Bar del Centro» e «Demo Pizzeria da Gino», «Da completare» per «Azienda senza nome n. 90001».
  2. Spunta «Solo le aziende da valutare». **Atteso:** «2 aziende», il bar e la pizzeria; l'indirizzo della pagina
     contiene `daValutare=1`.
  3. Premi «Azzera i filtri» e spunta «Solo le aziende da completare». **Atteso:** le tre aziende senza partita IVA.

- [x] **T-67.2 «Usa questa partita IVA» (US-516)**
  1. Premi «Azzera i filtri» e apri «Demo Bar del Centro». **Atteso:** sotto l'avviso «Da completare: manca la
     partita IVA…» la sezione «Partita IVA dal Registro Imprese» con «Nome nel Registro» «DEMO BAR DEL CENTRO
     S.N.C.», «Partita IVA» «99000000095», «Comune della sede» «SESTO FIORENTINO», la fonte «Fonte: Registro
     Imprese, dati ad elevato valore (CC BY 4.0)» e i pulsanti «Usa questa partita IVA» e «Non è lei».
  2. Premi «Usa questa partita IVA». **Atteso:** «Partita IVA dal Registro Imprese inserita.»; sotto il titolo «P.IVA
     99000000095 dal Registro Imprese («DEMO BAR DEL CENTRO S.N.C.») · Attiva» e la fonte. La sezione e l'avviso «Da
     completare» non ci sono più, il campo «Partita IVA» ha 99000000095 e il nome resta «Demo Bar del Centro».
  3. Premi «Torna all'elenco delle aziende». **Atteso:** il bar ha la partita IVA 99000000095; con «Solo le aziende da
     valutare» resta solo la pizzeria.

- [x] **T-67.3 «Non è lei», smartphone e tema scuro (US-516)**
  1. Apri «Demo Pizzeria da Gino». **Atteso:** nella sezione «DEMO PIZZERIA DA GINO DI ROSSI & C. S.A.S.»,
     «99000000097», «FIRENZE» e, in grassetto, «Cancellata nel Registro Imprese».
  2. Restringi la finestra come uno smartphone e passa al tema scuro (🌙). **Atteso:** la sezione leggibile, i dati
     uno sotto l'altro, i pulsanti a capo se non ci stanno, nessuno scorrimento di lato. Torna alla finestra larga.
  3. Premi «Non è lei». **Atteso:** «Proposta tolta: l'azienda resta da completare.»; la sezione non c'è più, sotto
     il titolo restano «P.IVA da completare» e l'avviso. Nell'elenco la pizzeria ha «Da completare» e non compare con
     «Solo le aziende da valutare».

- [x] **T-67.4 La partita IVA trascritta da una società cancellata (US-516)**
  1. Apri «Demo Commercio al Dettaglio S.p.A.». **Atteso:** sotto il titolo «P.IVA 99000000004 dal Registro Imprese
     («DEMO COMMERCIO AL DETTAGLIO SOCIETA' PER AZIONI») · Cancellata nel Registro Imprese · Attiva» e la fonte;
     nessuna proposta.
  2. Nel campo «Partita IVA» scrivi 99000000099 e premi «Salva modifiche». **Atteso:** «Modifiche salvate.»; sotto il
     titolo solo «P.IVA 99000000099 · Attiva», senza il Registro Imprese, perché la partita IVA non è più la sua.
  3. Rimetti 99000000004 e salva. **Atteso:** torna la riga del punto 1.

- [x] **T-67.5 Le scelte sono del Call Center (US-516)**
  1. Entra come `tutor1` e apri «Demo Pizzeria da Gino» da «Aziende». **Atteso:** la scheda in sola lettura, senza
     la sezione del Registro Imprese né i pulsanti.

- [x] **T-67.6 L'importazione in produzione (US-516)**

  Dopo il merge e il deploy, sul server, come nel README («Partita IVA dal Registro Imprese»).
  1. Copia sul server la cartella `documenti_base/registro-imprese` e lancia `sudo bash importa-registro-imprese.sh`.
     Scrivi SI dopo il backup. **Atteso:** una riga «Importazione dal Registro Imprese: 16 file, 127455 righe (1 non
     lette); …» con i conteggi. Nella prova in locale del 14/12, sugli stessi file e sulle aziende del file Access,
     erano: trascritte 1338 (cancellate 270), da valutare 1235, senza proposta 9639. In produzione i numeri possono
     cambiare di poco, perché lì alcune partite IVA sono già state completate a mano.
  2. Entra come operatore del Call Center, apri «Aziende», spunta «Solo le aziende da valutare» e «Mostra anche le
     aziende disattivate». **Atteso:** tante aziende quante «da valutare» nel resoconto.
  3. Rilancia lo script con la stessa cartella. **Atteso:** «aziende cambiate 0».

## 68. L'azzeramento della pre-produzione (Sprint 25)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`), poi una volta in
produzione nella data concordata. Decisione del PO del 13/12: via i dati inseriti per prova; restano gli utenti, la
configurazione, i cataloghi e le aziende del database attuale, riportate a dopo l'importazione. Nei dati finti ci sono
due aziende inventate «del database attuale»:
- «Demo Officina Bianchi», con la partita IVA trascritta dal Registro Imprese;
- «Demo Lavanderia Verdi», con una proposta del Registro Imprese da valutare.

> Nota (15/12): T-68.1 … T-68.4 provate dal PO sul suo PC, con il collaudo della PR #294 (`0f2036e`). Unita con la
> #294 (`a0bb9cd`, nessuna migrazione). Due passi non sono stati fatti sul PC:
> - T-68.1 passo 4, «Usa questa partita IVA» sulla Lavanderia: per questo in T-68.2 la voce 12 era 0;
> - T-68.4 passo 3, la segnalazione n. 1 dopo l'azzeramento.
>
> Su decisione del PO (15/12) li coprono le prove automatiche:
> - `PreprodResetIT`, con la proposta usata e quella scartata a mano che tornano da valutare e i contatori che danno 1;
> - la prova dello script sul server finto (`tools/ci/azzeramento-preproduzione-e2e.sh`), con il contatore delle
>   segnalazioni che dà 1.
>
> T-68.5 in produzione, nella data che sceglie il PO.

- [x] **T-68.1 Le modifiche a mano prima dell'azzeramento (US-1313)**
  1. Entra come `operatore.cc`, nel menu premi «Aziende» e apri «Demo Officina Bianchi». In «Ragione sociale» scrivi
     «Officina Bianchi cambiata», in «Telefono» «+39 000 9999999» e premi «Salva modifiche». **Atteso:** «Modifiche
     salvate.»
  2. In «Note» scrivi una nota in «Nuova nota» e premi «Aggiungi nota». **Atteso:** «Nota aggiunta.»
  3. Premi «Disattiva azienda». **Atteso:** «Azienda disattivata.»
  4. Torna all'elenco, apri «Demo Lavanderia Verdi» e premi «Usa questa partita IVA». **Atteso:** «Partita IVA dal
     Registro Imprese inserita.»

- [x] **T-68.2 Prova a vuoto e conferma negata (US-1313)**
  1. Nel terminale: `infra/collaudo/collaudo.sh azzera`. **Atteso:** il resoconto con le voci da 10 a 56, tra cui
     «10 | aziende del database attuale riportate a dopo l'importazione | 2», «12 | di cui con la proposta del
     Registro Imprese di nuovo da valutare | 1», «13 | aziende con recapiti o referenti cambiati a mano: restano
     come sono | 1» e «51 | aziende del database attuale | 2»; poi «Prova a vuoto: transazione annullata, il
     database non è cambiato.» e la domanda «Procedo con l'azzeramento del collaudo?».
  2. Scrivi `no`. **Atteso:** «Interrotto da te: il database non è cambiato», poi il collaudo riparte. In NEXUS le
     aziende sono come dopo T-68.1, per esempio «Officina Bianchi cambiata» disattivata.

- [x] **T-68.3 Azzeramento (US-1313)**
  1. Di nuovo `infra/collaudo/collaudo.sh azzera` e, alla domanda, `SI`. **Atteso:** lo stesso resoconto,
     «Azzeramento fatto.» e il collaudo che riparte.
  2. Entra come `operatore.cc` e premi «Aziende». **Atteso:** «2 aziende»: «Demo Lavanderia Verdi» con «Da valutare»
     e «Demo Officina Bianchi» con la partita IVA 99000000091.
  3. Apri «Demo Officina Bianchi». **Atteso:** sotto il titolo «P.IVA 99000000091 dal Registro Imprese («DEMO
     OFFICINA BIANCHI S.N.C.») · Attiva»; «Ragione sociale» «Demo Officina Bianchi» e, in «Note», solo «Nota del
     database attuale: disponibili per un tirocinio in officina.». Il «Telefono» resta «+39 000 9999999»: i recapiti
     cambiati a mano restano.
  4. Apri «Demo Lavanderia Verdi». **Atteso:** la sezione «Partita IVA dal Registro Imprese» con «Usa questa partita
     IVA» e «Non è lei».

- [x] **T-68.4 Dati di prova via, utenti e cataloghi restano (US-1313)**
  1. Entra come `tutor1` e nel menu premi «Beneficiari». **Atteso:** «Non hai ancora censito beneficiari.»
  2. Entra come `admin` e nel menu premi «Utenti». **Atteso:** gli utenti di prima, compreso `tutor.operatore`; in
     «Cataloghi» le stesse voci di prima, per esempio gli «Enti di presa in carico».
  3. Come `tutor1` censisci un beneficiario e inserisci la segnalazione (come in T-63 e T-62). **Atteso:**
     «Segnalazione n. 1 inviata»: i contatori ripartono da 1.

- [x] **T-68.5 In produzione, nella data concordata (US-1313)**
  1. Dopo il deploy, sul server come nel README («Azzeramento della pre-produzione»). **Atteso:** backup, prova a
     vuoto con il resoconto e la domanda «Procedo con l'azzeramento?»; dopo `SI` «Azzeramento fatto.», «NEXUS è di
     nuovo in linea.» e il backup dopo l'azzeramento.
  2. Entra come ADMIN. **Atteso:** l'accesso funziona come prima; in «Aziende», con «Mostra anche le aziende
     disattivate», tante aziende quante la voce 51 del resoconto.
  3. Rilancia lo script. **Atteso:** si ferma subito con «l'azzeramento è già stato fatto il …».
  > Nota (28/12): riuscita per il PO, con `b677792`. Da qui i dati in produzione sono veri.
  > - Azzeramento dalle 14:22 alle 14:29, con la prova a vuoto e l'azzeramento sugli stessi numeri. Via 1
  >   segnalazione, 1 beneficiario, 1 presa in carico, 1 mansione, 1 annuncio, 1 azienda creata a mano e 12 voci
  >   dell'audit; 3 contatori ripartono da 1. Restano 5 utenti e le 13.799 aziende del database attuale, 1.338 con la
  >   partita IVA e 1.235 da valutare. Backup prima (`nexus-20261228-132254Z`) e dopo (`nexus-20261228-132936Z`).
  > - 3 aziende sono tornate «da completare», perché avevano la partita IVA inserita a mano in pre-produzione.
  >   L'importazione dal Registro Imprese, rilanciata alle 14:52, non ha trovato abbinamenti né proposte per loro:
  >   0 trascritte, 0 aziende cambiate, 9.639 senza proposta (il 14/12 erano 9.636).
  > - Passi 2 e 3: in «Aziende», con le disattivate, 13.799 aziende; lo script rilanciato si ferma subito.
  > - Durante il fermo UptimeRobot ha mandato l'avviso «down», come previsto. Dopo, dall'esterno: `/api/v1/status`
  >   risponde «attivo» e l'API senza accesso 401.

## 69. Il ruolo Supervisore (Sprint 25)

Utente finto `supervisore` («Sara Demo»), con il solo ruolo Supervisore, Supervisore di POLIS. I report
arrivano con US-1411 e US-1412: qui la pagina «Report» elenca i progetti (dalla sezione 70 li fa scegliere).

> Nota (15/12): T-69.1 … T-69.3 provate dal PO sul suo PC, con il collaudo della PR #296 (`be2b2a5`, V73). Durante la
> prova l'utente finto si chiamava «Supervisore Progetti» e il titolo «Progetti di Supervisore Progetti come
> Supervisore» non si capiva: ora si chiama «Sara Demo» (`1f6c61f`, cambia solo il nome), e i testi qui sotto hanno il
> nome nuovo. Unita con la #296 (`8ceb15c`). T-69.4 in produzione, dopo il deploy.
>
> Nota (24/12): T-69.4 fatta dal PO sul server, dopo il deploy di `7d08a34` del 23/12. Primo giro: «SUPERVISOR:
> aggiunto (Supervisore)» e «4 ruoli di NEXUS nel realm, 1 aggiunti ora»; gli altri tre ruoli «c'è già». Secondo
> giro: «SUPERVISOR: c'è già», «4 ruoli di NEXUS nel realm, 0 aggiunti ora» e «Nessun ruolo da aggiungere: il realm
> era già a posto.». Verificato dall'uscita dello script incollata dal PO: il database di Keycloak in produzione non
> lo leggo.

- [x] **T-69.1 Il Supervisore non vede le persone (US-1410)**
  1. Entra come `supervisore`. **Atteso:** nel menu solo «Home» e «Report»; nella Home, sotto «Funzioni principali»,
     il solo pulsante «Report» e nessun elenco «Segnalazioni».
  2. Premi «Report». **Atteso:** il titolo «Report», la frase «I report hanno solo numeri: mai nomi o dati che
     riconoscano una persona.» e, in «I tuoi progetti», POLIS.
  3. Nella barra degli indirizzi apri `http://localhost:8090/beneficiari`, poi `http://localhost:8090/aziende`.
     **Atteso:** tutte e due le volte «Accesso non consentito».
  4. In alto premi il tuo nome, «Sara Demo». **Atteso:** «Il mio profilo» con «Dati dell’account» (in
     «Ruolo» «Supervisore») e «I miei accessi», come per gli altri utenti.

- [x] **T-69.2 I progetti del Supervisore (US-1410)**
  1. Entra come `admin` e apri «Utenti». **Atteso:** nella riga di «Demo Sara», in «Ruoli» «Supervisore» e
     in «Progetti» «POLIS (Supervisore)»; tra i pulsanti «Progetti», ma non «Segnalazioni».
  2. Premi «Progetti» nella sua riga. **Atteso:** il titolo «Progetti di Sara Demo» e la sola sezione
     «Progetti di Sara Demo come Supervisore», con POLIS spuntato e nessun «Coordinatore».
  3. Spunta GOL e premi «Salva i progetti». **Atteso:** «Progetti di Sara Demo aggiornati.» e, in
     «Progetti», «GOL (Supervisore), POLIS (Supervisore)».
  4. Entra come `supervisore` e premi «Report». **Atteso:** in «I tuoi progetti» GOL e POLIS.

- [x] **T-69.3 Tutor e Supervisore insieme (US-1410)**
  1. Come `admin`, in «Utenti» premi «Accesso e ruoli» nella riga di «Uno Tutor», spunta «Supervisore» e premi «Salva
     i ruoli». **Atteso:** «I ruoli di Tutor Uno ora sono: Tutor territoriale, Supervisore. Valgono dal prossimo
     accesso.»
  2. Torna a «Utenti» e premi «Progetti» nella riga di «Uno Tutor». **Atteso:** due sezioni, «Progetti di Tutor Uno
     come Tutor» con GOL spuntato e «Progetti di Tutor Uno come Supervisore» senza nulla di spuntato.
  3. Nella sezione del Supervisore spunta POLIS e premi «Salva i progetti». **Atteso:** in «Progetti» «GOL, POLIS
     (Supervisore)».
  4. Entra come `tutor1`. **Atteso:** nella Home il gruppo «Tutor territoriale» e poi il gruppo «Supervisore» con
     «Report»; sotto, l'elenco «Segnalazioni» del Tutor e, nel filtro «Progetto», oltre a «Tutti i progetti» solo
     GOL: essere Supervisore di POLIS non fa vedere le segnalazioni di POLIS. In «Report», POLIS.

- [x] **T-69.4 In produzione, dopo il deploy (US-1410)**
  1. Sul server, lo script come nel README («Ruoli del realm»). **Atteso:** «SUPERVISOR: aggiunto (Supervisore)» e
     «4 ruoli di NEXUS nel realm, 1 aggiunti ora».
  2. Rilancialo. **Atteso:** «SUPERVISOR: c'è già» e «Nessun ruolo da aggiungere: il realm era già a posto.»

## 70. I report del progetto (Sprint 25)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). Il file si apre con Excel
o LibreOffice. I numeri attesi valgono con il collaudo appena avviato e avviato entro il 23/12: le date dei dati finti
si contano dal giorno dell'avvio.

> Nota (17/12): T-70.1 … T-70.4 provate dal PO sul suo PC, con il collaudo della PR #298 (`d541ff1`, nessuna
> migrazione). Unita con la #298 (`1b8745d`) alle 17:11; T-70.4 è stata fatta subito dopo, alle 17:31, sulla stessa
> versione.

- [x] **T-70.1 Il Supervisore scarica il report di oggi (US-1411)**
  1. Entra come `supervisore` e premi «Report». **Atteso:** in «Scarica un report», «Progetto» è già su «POLIS -
     Progetto di inclusione sociale», l'unico, e «Alla data» è oggi. Sotto, «Che cosa contiene il file» spiega i tre
     fogli.
  2. Premi «Scarica il report (.xlsx)». **Atteso:** il file si scarica e sotto il pulsante compare «Report scaricato:»
     con il suo nome, `report-POLIS-` e la data di oggi.
  3. Apri il file. **Atteso:** tre fogli, ognuno con il progetto, la data, i numeri e «Come si conta»; nessun nome di
     persona:
     - «Beneficiari attivi»: 2;
     - «Tirocini attivi»: 0, di cui sospesi 0;
     - «Segnalazioni inserite»: 2, cioè «In lavorazione» 1 e «Proposta accolta» 1; gli altri stati a 0.

- [x] **T-70.2 Una data passata e il periodo (US-1411)**
  1. Entra come `admin`, apri «Utenti», premi «Progetti» nella riga di «Demo Sara», spunta anche GOL e premi «Salva i
     progetti». Poi rientra come `supervisore` e apri «Report». **Atteso:** «Progetto» è su «Scegli il progetto», con
     GOL e POLIS.
  2. Scegli GOL e scarica il report di oggi. **Atteso:** beneficiari attivi 6; tirocini attivi 1, di cui sospesi 1;
     segnalazioni 8, di cui «Report di restituzione» 2.
  3. In «Dal» scrivi 01/10/2026 e scarica. **Atteso:** le segnalazioni sono 5 e il foglio riporta «Dal» 01/10/2026;
     beneficiari e tirocini non cambiano.
  4. Svuota «Dal», in «Alla data» scrivi 25/10/2026 e scarica. **Atteso:** i numeri di quel giorno, non di oggi:
     beneficiari attivi 1; tirocini attivi 1, di cui sospesi 0; segnalazioni 3, cioè «In lavorazione» 1, «In tirocinio»
     1 e «Report di restituzione» 1.
  5. In «Alla data» scrivi 31/10/2026 e scarica, poi 01/11/2026 e scarica. **Atteso:** tirocini attivi 1 nel primo
     file e 0 nel secondo: il tirocinio si è concluso il 31/10, e l'ultimo giorno conta.

- [x] **T-70.3 Le date sbagliate (US-1411)**
  1. Sempre in «Report», scegli GOL, in «Alla data» scrivi la data di domani e premi «Scarica il report (.xlsx)».
     **Atteso:** «Correggi 1 errore prima di continuare», «La data non può essere futura» sotto il campo, e nessun
     file.
  2. In «Alla data» scrivi 25/10/2026 e in «Dal» 26/10/2026, poi premi di nuovo. **Atteso:** «Non può essere dopo la
     data del report» sotto «Dal», e nessun file.

- [x] **T-70.4 Il Coordinatore (US-1411)**
  1. Entra come `tutor2`. **Atteso:** nessuna voce «Report», né nel menu né nella Home.
  2. Come `admin`, in «Utenti» premi «Progetti» nella riga di «Due Tutor», spunta «Coordinatore» accanto a GOL e premi
     «Salva i progetti».
  3. Rientra come `tutor2`. **Atteso:** «Report» nel menu e nella Home, accanto a «Coordinamento».
  4. Premi «Report». **Atteso:** «Progetto» è già su GOL, l'unico che coordina: POLIS, di cui è solo Tutor, non c'è. Il
     report di oggi ha gli stessi numeri di T-70.2, passo 2.
  5. Entra come `tutor1` e apri `http://localhost:8090/report`. **Atteso:** «Accesso non consentito».

## 71. Le statistiche sui beneficiari (Sprint 25)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`). I numeri attesi valgono
con il collaudo appena avviato e avviato entro il 23/12, con le prove in ordine. Le percentuali hanno la virgola o il
punto secondo la lingua di Excel.

> Nota (17/12): T-71.1 … T-71.3 riuscite dal PO sul suo PC, con il collaudo della PR #300 (`3251827`, nessuna
> migrazione). Di T-71.4 è fatto il passo 1 (l'approvazione, alle 22:58); la chiusura della presa in carico di Demo
> Tredici (passi 2 e 3) non risulta nel collaudo: il PO ha chiuso la storia così, la chiusura nei conteggi è coperta
> dalle prove automatiche. Nel collaudo il PO ha chiesto «Dal» prima di «Al» (`d0580f5`), non riprovato sul PC. Unita
> con la #300 (`59a1b9a`).

- [x] **T-71.1 I fogli nuovi nel report (US-1412)**
  1. Entra come `supervisore` e apri «Report». **Atteso:** sotto «Progetto» prima «Dal», vuoto, e poi «Al», con la data
     di oggi; in «Che cosa contiene il file» «Quattordici fogli» e, dopo i tre di prima, «Statistiche sui beneficiari»,
     «Mansioni richieste», «Esiti» e «Tempi».
  2. Scarica il report di POLIS di oggi e aprilo. **Atteso:** 14 fogli; da «Sesso» a «Ente di presa in carico» ognuno ha
     «Beneficiari» 2, 100%, e le voci con numero e percentuale: per esempio in «Nazionalità» Italia 1, 50%, e Romania 1,
     50%. Nessun nome di persona.

- [x] **T-71.2 Il periodo (US-1412)**
  1. Entra come `admin`, apri «Utenti», premi «Progetti» nella riga di «Demo Sara», spunta anche GOL e premi «Salva i
     progetti». Poi rientra come `supervisore`, apri «Report», scegli GOL e scarica il report di oggi. **Atteso:**
     - in «Sesso»: «Beneficiari» 6, «Femmina» 3, 50%;
     - in «Mansioni richieste»: «Segnalazioni» 7, «Magazziniere» 5, «Addetto alle pulizie» 2. «Tecnico del suono»,
       scritto a mano e ancora da approvare, non c'è;
     - in «Esiti»: «Prese in carico chiuse» 0, «Tirocini conclusi» 2, tutti senza assunzione;
     - in «Tempi»: 5 segnalazioni per la prima proposta e 3 per l'inizio del tirocinio.
  2. In «Dal» scrivi 01/12/2026 e scarica. **Atteso:** in «Sesso» ancora 6, perché conta anche chi era in carico da
     prima; in «Esiti» «Tirocini conclusi» 0; in «Tempi» 8,5 giorni su 2 segnalazioni per la proposta, e per l'inizio
     del tirocinio la media vuota e 0 segnalazioni.
  3. In «Dal» scrivi 01/10/2026 e in «Al» 31/10/2026, poi scarica. **Atteso:** in «Sesso» una sola persona,
     «Femmina» 1, 100%; in «Esiti» «Tirocini conclusi» 1.

- [x] **T-71.3 Una persona in più, con i dati che mancano (US-1412)**
  1. Entra come `tutor1`, premi «Censisci un beneficiario», scrivi `DMTBFC91T71D612M` e premi «Continua». Scrivi
     «Beneficiaria» in «Nome» e «Demo Tredici» in «Cognome», scegli «Femmina» in «Genere», 31/12/1991 in «Data di
     nascita» e «Comune di Firenze» in «Ente che lo ha in carico». Lascia il resto com'è e premi «Censisci».
     **Atteso:** «Beneficiario censito».
  2. Come `supervisore` scarica il report di GOL di oggi, senza «Dal». **Atteso:**
     - «Beneficiari» 7 in tutti i fogli sulle persone;
     - in «Fasce d'età» «Da 25 a 34 anni» 4 (prima 3): compie 35 anni il 31/12, e conta la data di nascita;
     - in «Ente di presa in carico» «Comune di Firenze» 1 e «Non indicato» 6: i dati finti non hanno l'ente;
     - in «Nazionalità», «Zona di residenza», «Titolo di studio» e «Legge 68 del 1999» «Non indicato» 1.

- [ ] **T-71.4 La mansione approvata e la presa in carico chiusa (US-1412)**
  1. Come `operatore.cc` apri la segnalazione con «Tecnico del suono» dalla vista «Da approvare» e premi «Approva e
     aggiungi al catalogo».
  2. Come `tutor1` apri la scheda di Demo Tredici, premi «Chiudi la presa in carico», scegli «Inserito al lavoro» e
     conferma con la data di oggi.
  3. Come `supervisore` scarica di nuovo il report di GOL di oggi. **Atteso:** in «Mansioni richieste» «Segnalazioni» 8,
     con «Tecnico del suono» 1; in «Esiti» «Prese in carico chiuse» 1 e «Inserito al lavoro» 1, 100%; in «Sesso»
     «Beneficiari» ancora 7, perché è stata in carico nel periodo.

## 72. Lo spostamento della presa in carico (Sprint 25)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`; le email in Mailpit,
http://localhost:8025). L'ADMIN, o il Coordinatore del progetto, sposta la presa in carico a un altro Tutor dello stesso
progetto dalla scheda del beneficiario: la presa in carico si chiude con l'esito «Spostato a un altro Tutor» e ne parte
una nuova dalla stessa data, con le segnalazioni aperte collegate (PO, 09/12 e 17/12). Nei dati finti GOL ha `tutor1`,
`tutor2` e `tutor.operatore`; `tutor1` ha in carico in GOL Demo Uno, Demo Due e Demo Tre, ognuno con una segnalazione
aperta.

> Nota (21/12): T-72.1 … T-72.8 riuscite dal PO sul suo PC, con il collaudo della PR #302 (`121e694`, V74). Nel DB
> del collaudo risultano il diario acceso in GOL e l'incontro con la nota, lo spostamento di Demo Uno fatto
> dall'ADMIN con l'avviso e l'email a `tutor2`, e lo spostamento di Demo Due fatto da `tutor2`, Coordinatore di GOL,
> a sé stesso, senza avvisi. T-72.6 l'ha segnata come fatta il PO: lo spostamento della segnalazione di Demo Tre non
> risulta nel DB del collaudo; il caso è coperto anche dalla prova automatica `TicketTransferIT`. Unita con la #302
> (`bd4f51e`).

- [x] **T-72.1 Chi vede il pulsante (US-1409)**
  1. Entra come `admin`, apri «Cataloghi» e nella sezione «Funzionalità dei progetti» accendi «Tutoraggio con diario»
     per GOL.
  2. Entra come `tutor1` e apri la scheda di «Demo Uno Beneficiario». Premi «Registra un incontro», scegli «Pregresso»,
     scrivi la nota «Prova dello spostamento» e salva. **Atteso:** «Chiudi la presa in carico», ma nessun «Sposta a un
     altro Tutor».
  3. Entra come `tutor2`; in «I miei beneficiari», in «Trova con il codice fiscale», scrivi `DMNBFC98A01D612F` (Demo
     Uno) e premi «Apri la scheda». **Atteso:** «In carico a Tutor Uno …» e nessun «Sposta a un altro Tutor».

- [x] **T-72.2 L'ADMIN sposta (US-1409)**
  1. Entra come `admin`, apri «Tutti i beneficiari» e la scheda di Demo Uno. **Atteso:** il pulsante «Sposta a un altro
     Tutor».
  2. Premi «Sposta a un altro Tutor». **Atteso:** la finestra «Sposta a un altro Tutor la presa in carico di
     Beneficiario Demo Uno»; in «Nuovo Tutor» «Tutor Due» e «Tutor Operatore», non Tutor Uno; «Data dello spostamento»
     con la data di oggi.
  3. Premi «Sposta la presa in carico» senza scegliere il Tutor. **Atteso:** «Scegli il Tutor».
  4. Scegli «Tutor Due», scrivi la data di domani e premi «Sposta la presa in carico». **Atteso:** «La data dello
     spostamento non può essere futura».
  5. Rimetti la data di oggi e premi «Sposta la presa in carico». **Atteso:** «Presa in carico spostata a Tutor Due dal
     …» con la data di oggi; sotto «Prese in carico precedenti» quella di GOL «Con Tutor Uno, dal … al …» ed «Esito:
     Spostato a un altro Tutor.».

- [x] **T-72.3 Il nuovo Tutor (US-1409)**
  1. Entra come `tutor2` e apri «Notifiche». **Atteso:** «Ti è stata affidata la presa in carico di un beneficiario nel
     progetto GOL - Garanzia Occupabilità dei Lavoratori, dal …: prima lo seguiva un altro Tutor.», con la data di
     oggi e il collegamento «Apri la scheda del beneficiario»; nessun nome. In Mailpit l'email a `tutor2` con l'oggetto
     «PORTALE NEXUS - Presa in carico - Beneficiario affidato a te».
  2. Premi «Apri la scheda del beneficiario». **Atteso:** la scheda di Demo Uno con «Lo hai in carico tu, nel progetto
     GOL …, dal …» con la data di oggi, «Modifica», il «Diario degli incontri» con «Registra un incontro» e la
     «Segnalazione collegata».
  3. In «Prese in carico precedenti» premi «Mostra gli incontri». **Atteso:** l'incontro «Pregresso» con la nota «Prova
     dello spostamento», senza pulsanti per correggerlo.
  4. Apri la segnalazione collegata. **Atteso:** nella cronologia «Passata a un altro Tutor» con «Tutor Uno → Tutor
     Due».

- [x] **T-72.4 Il Tutor di prima (US-1409)**
  1. Entra come `tutor1` e apri «I miei beneficiari in carico». **Atteso:** Demo Uno non c'è più.
  2. Apri la scheda di Demo Uno da «Trova con il codice fiscale» (`DMNBFC98A01D612F`). **Atteso:** «In carico a Tutor
     Due …», nessun «Modifica»; in «Prese in carico precedenti» la sua, con «Mostra gli incontri» e la nota.

- [x] **T-72.5 Il Coordinatore sposta, anche a sé (US-1409)**
  1. Come `admin`, in «Utenti» premi «Progetti» nella riga di «Due Tutor», spunta «Coordinatore» accanto a GOL e premi
     «Salva i progetti».
  2. Entra come `tutor2`; in «Trova con il codice fiscale» scrivi `DMDBFC01A41D612V` (Demo Due, di `tutor1`) e premi
     «Apri la scheda». Premi «Chiudi la presa in carico». **Atteso:** in «Esito» solo Concluso, Abbandono e Inserito al
     lavoro. Premi «Annulla».
  3. Premi «Sposta a un altro Tutor». **Atteso:** in «Nuovo Tutor» «Tutor Due», cioè tu, e «Tutor Operatore».
  4. Scegli «Tutor Due» e premi «Sposta la presa in carico». **Atteso:** «Presa in carico spostata a Tutor Due dal …»
     e «Lo hai in carico tu …»; in «Notifiche» nessun avviso nuovo: lo spostamento l'hai fatto tu.

- [x] **T-72.6 Dallo spostamento delle segnalazioni (US-111, US-1409)**
  1. Come `admin`, apri «Utenti» e premi «Segnalazioni» su `tutor1`.
  2. Lascia selezionata solo la segnalazione di Demo Tre, scegli `tutor2` come «Tutor che le riceve» e sposta.
     **Atteso:** «1 segnalazione spostata a Tutor Due, con il beneficiario.».
  3. Entra come `tutor2`. **Atteso:** in «Notifiche» «Ti è stata affidata la segnalazione n. …, con il suo
     beneficiario: prima la seguiva un altro Tutor.», senza l'avviso della presa in carico; nella scheda di Demo Tre
     «Lo hai in carico tu …» con la data di oggi e in «Prese in carico precedenti» quella di Tutor Uno con «Esito:
     Spostato a un altro Tutor.».

- [x] **T-72.7 Gli spostamenti non sono esiti (US-1409, US-1412)**
  1. Come `tutor2`, Coordinatore di GOL, apri «Report» e scarica il report di GOL di oggi. **Atteso:** in «Esiti»
     «Prese in carico chiuse» 0: i tre spostamenti non contano; in «Che cosa contiene il file», per «Esiti», «Lo
     spostamento a un altro Tutor non è un esito e non conta.».

- [x] **T-72.8 Smartphone e tema scuro (US-1409)**
  1. Come `admin`, apri la scheda di Demo Uno e premi «Sposta a un altro Tutor», con la finestra stretta come uno
     smartphone e con il tema scuro (🌙). **Atteso:** la finestra leggibile, «Nuovo Tutor» e la data interi; la pagina
     non scorre di lato. Chiudi con «Annulla».

## 73. Gli avvisi su sito e backup (Sprint 25)

T-73.1 sul collaudo del PC, prima del merge (http://localhost:8090). T-73.2 e T-73.3 dopo il deploy, con la
preparazione del README, «Avvisi: sito e backup»: gli account di UptimeRobot e Healthchecks.io li crei tu. Il collaudo
sul PC non fa partire il backup: i segnali a Healthchecks.io li prova la CI («Backup e ripristino») con un ricevitore
finto.

> Nota (21/12): T-73.1 riuscita dal PO sul suo PC, con il collaudo della PR #308 (`4fffc42`). Nel collaudo risultano
> il database fermato alle 18:34:20 e riacceso alle 18:40:27, e nel log del backend le connessioni perse alle
> 18:34:33; dopo la riaccensione l'indirizzo risponde di nuovo «attivo». T-73.2 e T-73.3 restano da fare dopo il
> deploy.
>
> Nota (24/12): T-73.2 fatta dal PO dopo il deploy di `7d08a34`. I tre controlli di UptimeRobot risultano attivi e su;
> gli indirizzi rispondono 200 anche dall'esterno. Con il controllo di prova su `/api/v1/inesistente` (401) è arrivata
> alle 20:50 l'email «Monitor is DOWN: NEXUS - Prova avviso».
>
> Nota (26/12): T-73.3 fatta dal PO con il team, dopo il deploy di `585fdc3` con l'indirizzo del segnale nel `.env`.
> - «backup adesso» alle 13:54: nel log i segnali «partenza» e «riuscita» inviati, senza l'indirizzo `hc-ping.com`;
>   su Healthchecks.io i due segnali e il controllo riuscito. «stato»: «Segnale a Healthchecks.io: inviato».
> - Prova dell'email: il segnale di fallimento delle 19:45 ha messo giù il controllo, ma l'email «down» non è
>   arrivata, e il dettaglio dell'evento non dice niente. Al ritorno su (backup delle 20:03) è arrivata l'email di
>   ripresa; al secondo segnale di fallimento l'email «DOWN | Backup NEXUS». Causa del primo avviso mancato non
>   accertata.
> - L'indirizzo del segnale è comparso in uno screenshot della conversazione con il team: come dice il README, il PO
>   ha creato un controllo nuovo, cambiato il `.env` e cancellato il vecchio. Dopo un altro deploy di `585fdc3`,
>   «backup adesso» alle 20:12 ha mandato i segnali al controllo nuovo, che risulta riuscito.
>
> T-26.3 si controlla la mattina dopo, con il backup della notte.

- [x] **T-73.1 L'indirizzo di stato (US-1311)**
  1. Senza entrare in NEXUS, apri http://localhost:8090/api/v1/status. **Atteso:** solo la parola «attivo».
  2. In WSL: `docker stop nexus-collaudo-postgres-1`, poi ricarica la pagina. **Atteso:** dopo circa 30 secondi
     «non attivo».
  3. In WSL: `docker start nexus-collaudo-postgres-1`, aspetta qualche secondo e ricarica. **Atteso:** di nuovo
     «attivo».

- [x] **T-73.2 UptimeRobot (US-1311)**
  1. Su UptimeRobot, dopo il deploy e il punto 1 della preparazione. **Atteso:** i controlli «NEXUS - sito», «NEXUS -
     accesso» e «NEXUS - backend» sono attivi e risultano su.
  2. Per provare l'email aggiungi un controllo di tipo HTTP(s), ogni 5 minuti, su
     `https://portalenexus.it/api/v1/inesistente`, che senza accesso risponde 401. **Atteso:** entro una decina di
     minuti il controllo risulta giù e arriva l'email di UptimeRobot. Poi cancella il controllo.

- [x] **T-73.3 Healthchecks.io (US-1311)**
  1. Dopo i punti 2–4 della preparazione, apri Actions → «Backup del database» → *Run workflow* → «backup adesso».
     **Atteso:** nel log «Segnale «partenza» inviato a Healthchecks.io», poi «Segnale «riuscita» inviato a
     Healthchecks.io»; l'indirizzo `hc-ping.com` non compare.
  2. Su Healthchecks.io apri il controllo «Backup NEXUS». **Atteso:** i segnali di partenza e di riuscita del punto 1;
     il controllo risulta riuscito.
  3. Per provare l'email, dal PC in WSL: `curl -fsS https://hc-ping.com/<chiave del controllo>/fail`. **Atteso:** il
     controllo risulta fallito e arriva l'email di Healthchecks.io. Poi rilancia «backup adesso»: il controllo torna
     riuscito.
  4. Rilancia il workflow con «stato». **Atteso:** «Segnale a Healthchecks.io: inviato».

## 74. NEXUS aperta senza rete (Sprint 25)

Sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`), in Chrome. La rete si
stacca con gli strumenti per sviluppatori: F12 → scheda «Rete» (Network) → menu della limitazione, «Nessuna
limitazione» (No throttling) → «Offline». Il collaudo resta raggiungibile: è Chrome a fare come se la rete non ci
fosse. La prova sul telefono è T-10.1, dopo il deploy.

> Nota (23/12): T-74.1 riuscita sul collaudo della PR #311 (`a5feb00`). L'ha fatta il PO sul suo PC; prima il team
> l'aveva fatta con Playwright (Chromium 161), con tutti i passi riusciti e nessuna violazione di axe sulla pagina
> «Sei offline». La prova non lascia tracce nel collaudo: la pagina non chiama le API. T-10.1 resta da fare dopo il
> deploy.

- [x] **T-74.1 La pagina «Sei offline» (US-1301)**
  1. Apri http://localhost:8090 ed entra come `tutor1`. Apri F12 → «Rete» e scegli «Offline». **Atteso:** in alto
     l'avviso «Sei offline. Alcune funzioni non sono disponibili finché la connessione non torna.»
  2. Sempre con «Offline», ricarica la pagina (F5). **Atteso:** la pagina «Sei offline» con «Per entrare in NEXUS serve
     la connessione a Internet.», «Quando la connessione torna, NEXUS si apre da solo.» e il pulsante «Riprova»;
     nessuna pagina di accesso, nessun errore del browser, nessun dato.
  3. Premi «Riprova» lasciando «Offline». **Atteso:** ricompare la stessa pagina.
  4. Rimetti «Nessuna limitazione». **Atteso:** NEXUS riparte da solo ed entra di nuovo come `tutor1`, perché la
     sessione è ancora aperta.

## 75. reCAPTCHA sull'accesso (Sprint 26)

T-75.1 e T-75.2 sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`, email in
http://localhost:8025), con le due chiavi di prova che hai creato il 27/12 per `localhost`: una dà sempre 0,9 e una
sempre 0,1. Le chiavi stanno solo sul tuo PC, nel file `~/.config/nexus-collaudo/recaptcha.env` (in WSL), con quattro
righe:

```bash
CHIAVE_09_SITO=<chiave del sito di quella che dà 0,9>
CHIAVE_09_SEGRETA=<sua chiave segreta>
CHIAVE_01_SITO=<chiave del sito di quella che dà 0,1>
CHIAVE_01_SEGRETA=<sua chiave segreta>
```

Poi `chmod 600 ~/.config/nexus-collaudo/recaptcha.env`. T-75.3 in produzione, dopo il deploy, con la preparazione del
README, «reCAPTCHA sull'accesso (US-1316)».

> Nota (27/12): T-75.1 e T-75.2 riuscite per il PO, sul collaudo della PR #320 (`cf01d54`) con le sue due chiavi di
> prova. Nel database del collaudo avviato alle 12:27 ci sono:
> - 5 rifiuti `recaptcha_rejected` di `tutor1`, con lo username, tra le 12:30:25 e le 12:30:46;
> - alle 12:37:50 l'accesso riuscito di `tutor1`, dopo il passaggio alla chiave 0,9.
>
> In Mailpit nessuna email (T-75.2, passo 4). Di T-75.1 (passi 4 e 5) in quel collaudo non ci sono tracce. I passi 7 e
> 8 di T-75.2 il PO non li ha fatti e li considera riusciti; la CI prova il rifiuto nel registro degli accessi e la
> pagina senza chiavi. T-75.3 resta da fare dopo il deploy.

- [x] **T-75.1 L'accesso con reCAPTCHA (US-1316)**
  1. In WSL: `infra/collaudo/collaudo.sh avvia <PR>`. **Atteso:** nel riepilogo finale «reCAPTCHA: acceso, chiave di
     prova 0,9: l'accesso passa».
  2. Apri http://localhost:8090. **Atteso:** la pagina di accesso come sempre e, in basso a destra, il simbolo di
     reCAPTCHA. Con F12 → «Console»: nessun errore «Content Security Policy».
  3. Con F12, la vista da telefono (icona del telefono, «Dimensioni: iPhone 12 Pro», 390 px) e la pagina scorsa fino in
     fondo. **Atteso:** il simbolo non copre il modulo, «Password dimenticata?» né il testo del piè di pagina.
  4. Entra come `tutor1`. **Atteso:** entri come sempre, senza domande né immagini da riconoscere.
  5. Esci; **Password dimenticata?** con `tutor1`. **Atteso:** anche qui il simbolo in basso a destra; l'email
     «PORTALE NEXUS - Reimposta la password» in http://localhost:8025.

- [x] **T-75.2 Il rifiuto (US-1316)**
  1. In WSL: `infra/collaudo/collaudo.sh recaptcha 0.1`. **Atteso:** Keycloak si riavvia e il riepilogo dice
     «reCAPTCHA: acceso, chiave di prova 0,1: l'accesso è rifiutato».
  2. Entra come `tutor1`, con la password giusta. **Atteso:** resti sulla pagina di accesso con il messaggio «Non
     siamo riusciti a verificare che sei una persona. Riprova; se succede ancora, scrivi all'amministratore di
     NEXUS.»; lo username è ancora scritto, la password no.
  3. Riprova altre 5 volte, sempre con la password giusta. **Atteso:** ogni volta lo stesso messaggio.
  4. **Password dimenticata?** con `tutor1`. **Atteso:** lo stesso messaggio; in http://localhost:8025 nessuna email
     nuova.
  5. In WSL: `infra/collaudo/collaudo.sh recaptcha 0.9`, poi entra come `tutor1`. **Atteso:** entri: i 6 rifiuti non
     hanno bloccato l'utente (il blocco scatta dopo 5 password sbagliate).
  6. In **Il mio profilo**, sezione **I miei accessi**. **Atteso:** i 6 tentativi dei punti 2 e 3 con «Non riuscito:
     controllo anti-robot», data, ora e IP.
  7. Esci ed entra come `admin`: **Utenti** → **Accessi non riusciti**. **Atteso:** gli stessi 6 tentativi, con il
     nome di `tutor1` e `tutor1` nella colonna «Scritto nel modulo».
  8. In WSL: `infra/collaudo/collaudo.sh recaptcha spento`, poi esci. **Atteso:** la pagina di accesso senza il simbolo
     di reCAPTCHA; entri come sempre.

> Nota (27/12): T-75.3 riuscita per il PO, in produzione con `b677792`:
> - primo deploy (run 52110205725), poi lo script della CSP e le chiavi di produzione nel `.env`, poi il secondo deploy
>   (run 52115292850);
> - dall'esterno il team ha visto la pagina di accesso di `auth.portalenexus.it` con la policy nuova
>   (`frame-src 'self' https://www.google.com`) e con lo script di reCAPTCHA;
> - lo script rilanciato dal PO ha risposto «Niente da cambiare».
>
> Al rilancio `./keycloak-recaptcha-csp.sh` ha dato «Permission denied»: `curl -O` salva il file senza il permesso di
> esecuzione. Il passo 1 ora riporta il comando completo, con `bash`.

- [x] **T-75.3 reCAPTCHA in produzione (US-1316)**
  1. Dopo il deploy, sul server, nella cartella dove hai scaricato lo script (README, punto 1):
     `sudo bash keycloak-recaptcha-csp.sh`. **Atteso:** «Fatto», con la policy nuova che contiene
     `https://www.google.com`. Rilancialo: **Atteso:** «Niente da cambiare».
  2. Le chiavi di produzione nel `.env` e un altro deploy (README, punti 2 e 3). Poi, sul server:
     `cd /opt/nexus/current && sudo docker compose --env-file /opt/nexus/.env --env-file release.env logs keycloak |
     grep reCAPTCHA`. **Atteso:** «reCAPTCHA acceso nel realm nexus, soglia 0.40».
  3. Apri https://portalenexus.it. **Atteso:** il simbolo di reCAPTCHA in basso a destra; con F12 → «Console» nessun
     errore «Content Security Policy».
  4. Entra con il tuo utente. **Atteso:** entri come sempre.

- [x] **T-75.4 La chiave segreta di produzione (US-1316)**

  Aggiunta con la [review dello Sprint 26](../agile/sprints/sprint-26-review.md) (§8.3, PO 27/12). T-75.3 non distingue
  una chiave segreta giusta da una sbagliata, perché in caso di errore si entra lo stesso. Con la chiave giusta il log
  di Keycloak non scrive niente; con una sbagliata, a ogni accesso scrive «controllo saltato».
  1. Entra in https://portalenexus.it con il tuo utente. **Atteso:** entri come sempre.
  2. Subito dopo, sul server:
     ```bash
     cd /opt/nexus/current && sudo docker compose --env-file /opt/nexus/.env --env-file release.env \
       logs keycloak | grep reCAPTCHA
     ```
     **Atteso:** la riga «reCAPTCHA acceso nel realm nexus, soglia 0.40» e nessuna riga «controllo saltato». Le righe
     «rifiutato», se ci sono, sono richieste respinte e vanno bene. Se compare «controllo saltato» con
     `invalid-input-secret`, la chiave segreta nel `.env` è sbagliata: si corregge e si rifà il deploy.
  > Nota (27/12): riuscita per il PO. Dopo il suo accesso, nel log di Keycloak c'è solo la riga dell'avvio dopo il
  > secondo deploy, «reCAPTCHA acceso nel realm nexus, soglia 0.40», e nessuna riga «controllo saltato»: Google ha
  > verificato il segno con la chiave segreta di produzione.

## 76. reCAPTCHA da www.recaptcha.net (US-1318)

T-76.1 sul collaudo del PC, prima del merge (http://localhost:8090, password `collaudo-nexus-2026`), con le chiavi di
prova della sezione 75. T-76.2 in produzione: **l'ordine dei passi conta**.

- [ ] **T-76.1 L'accesso con reCAPTCHA da www.recaptcha.net (US-1318)**
  1. In WSL: `infra/collaudo/collaudo.sh avvia <PR>`. **Atteso:** nel riepilogo finale «reCAPTCHA: acceso, chiave di
     prova 0,9: l'accesso passa».
  2. Apri una finestra in incognito, premi F12 → «Rete» («Network») e apri http://localhost:8090. **Atteso:** la pagina
     di accesso come sempre, con il simbolo di reCAPTCHA in basso a destra. Scrivi `recaptcha` nel filtro della rete:
     `api.js` e `anchor` arrivano da `www.recaptcha.net`. Con il filtro `google.com` non c'è nessuna richiesta.
  3. In «Console». **Atteso:** nessun errore «Content Security Policy».
  4. Entra come `tutor1`. **Atteso:** entri come sempre.
  5. Esci; **Password dimenticata?** con `tutor1`. **Atteso:** lo stesso simbolo; l'email «PORTALE NEXUS - Reimposta la
     password» in http://localhost:8025.

- [ ] **T-76.2 Il passaggio in produzione (US-1318)**
  1. Dopo il merge e **prima del deploy**, sul server:
     ```bash
     curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/<SHA del merge>/infra/deploy/keycloak-recaptcha-csp.sh
     sudo bash keycloak-recaptcha-csp.sh
     ```
     **Atteso:** «Fatto», e la policy «Dopo» contiene `https://www.recaptcha.net` e `https://www.google.com`. Se lo
     script dà un errore, non fare il deploy.
  2. Entra in https://portalenexus.it. **Atteso:** entri come sempre, ancora con la versione di prima.
  3. Fai il deploy di `main`. Poi esci e apri https://portalenexus.it con F12 → «Console». **Atteso:** il simbolo di
     reCAPTCHA e nessun errore «Content Security Policy».
  4. Entra con il tuo utente. **Atteso:** entri come sempre.
  5. Subito dopo, sul server:
     ```bash
     cd /opt/nexus/current && sudo docker compose --env-file /opt/nexus/.env --env-file release.env \
       logs keycloak | grep reCAPTCHA
     ```
     **Atteso:** «reCAPTCHA acceso nel realm nexus, soglia 0.40» e nessuna riga «controllo saltato».
  6. Se dopo il deploy l'accesso è rifiutato con «Non siamo riusciti a verificare che sei una persona…», ripubblica la
     versione di prima (`b677792`): la policy nuova va bene anche per quella.
