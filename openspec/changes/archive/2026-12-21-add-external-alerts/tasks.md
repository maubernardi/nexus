## 1. Backend

- [x] 1.1 `GET /api/v1/status` pubblico: «attivo» o «non attivo» dallo stato di salute, `text/plain`, senza cache;
  prova unitaria e d'integrazione

## 2. Backup

- [x] 2.1 `nexus-backup`: segnali di partenza, riuscita e fallimento a `NEXUS_BACKUP_PING_URL`, solo HTTPS, mai nei log;
  riga `segnale` nell'esito; `curl` nell'immagine; variabile nel `compose.yaml` del server
- [x] 2.2 `tools/ci/backup-e2e.sh`: ricevitore finto e controlli dei segnali

## 3. Documenti

- [x] 3.1 README: account e controlli di UptimeRobot e Healthchecks.io, la variabile nel `.env`
- [x] 3.2 Collaudo: sezione nuova in `docs/test/collaudo.md` e T-26.3 riscritta

## 4. Chiusura

- [x] 4.1 Backlog e sprint aggiornati; verifiche (`./mvnw verify`, prova del backup, `openspec validate`)
- [x] 4.2 Collaudo del PO sul PC prima del merge (T-73.1, 21/12); i controlli sul server dopo il deploy restano in
  `docs/test/collaudo.md` (T-73.2, T-73.3)
