#!/usr/bin/env bash
# US-1302: prova completa del backup, dal database al servizio S3 e poi al ripristino, con l'immagine nexus-backup,
# PostgreSQL della produzione, VersityGW (S3 compatibile, con il blocco degli oggetti) e una chiave age generata al
# momento. Gira nella CI (job «Backup») e in locale: richiede Docker; age sul PC oppure, se manca, quello dell'immagine.
# US-1311: un ricevitore finto, al posto di Healthchecks.io, raccoglie i segnali di partenza, riuscita e fallimento.
set -euo pipefail
cd "$(dirname "$0")/../.."

readonly NET=nexus-backup-e2e PG=nexus-backup-e2e-pg S3=nexus-backup-e2e-s3 STATE=nexus-backup-e2e-stato
readonly HC=nexus-backup-e2e-hc
readonly IMAGE=nexus-backup:e2e S3_IMAGE=versity/versitygw:v1.11.0 BUCKET=nexus-backup-prova
readonly S3_KEY=provakey S3_SECRET=provasecret-0123456789
PG_IMAGE=$(grep -oE 'postgres:[0-9.]+-alpine' infra/deploy/compose.yaml | head -n1)
readonly PG_IMAGE
export NEXUS_RIPRISTINO_PORT=54330

tmp=$(mktemp -d)
chmod 700 "$tmp"
cleanup() {
  docker rm -f -v "$PG" "$S3" "$HC" nexus-ripristino >/dev/null 2>&1 || true
  docker volume rm "$STATE" >/dev/null 2>&1 || true
  docker network rm "$NET" >/dev/null 2>&1 || true
  rm -rf -- "$tmp"
}
trap cleanup EXIT
cleanup_start() { docker rm -f -v "$PG" "$S3" "$HC" nexus-ripristino >/dev/null 2>&1 || true; }

step() { printf '\n==> %s\n' "$*"; }
ok() { echo "OK: $*"; }
ko() { echo "::error::Prova del backup: $*"; exit 1; }

cleanup_start
# A37: i volumi che esistono già; alla fine non ne deve restare nessuno della prova (dati in chiaro)
volumes_before=$(docker volume ls -q | sort)
step "Immagine $IMAGE"
docker build -q -t "$IMAGE" backup >/dev/null
docker network create "$NET" >/dev/null

step "PostgreSQL ($PG_IMAGE) con i ruoli del server e dati di prova"
pw="prova-$(head -c 16 /dev/urandom | base64 | tr -dc 'A-Za-z0-9')"
docker run -d --name "$PG" --network "$NET" -e POSTGRES_PASSWORD="$pw" -e NEXUS_OWNER_PASSWORD="$pw" \
  -e NEXUS_APP_PASSWORD="$pw" -e KEYCLOAK_DB_PASSWORD="$pw" \
  -v "$PWD/infra/deploy/postgres/init:/docker-entrypoint-initdb.d:ro" "$PG_IMAGE" >/dev/null
for i in $(seq 1 60); do
  docker exec "$PG" pg_isready -q -h 127.0.0.1 -U postgres -d nexus 2>/dev/null && break
  [[ $i -eq 60 ]] && ko "PostgreSQL non parte"
  sleep 1
done
docker exec -i "$PG" psql -X -q -v ON_ERROR_STOP=1 -U nexus_owner -d nexus <<'SQL'
CREATE TABLE nexus.prova (id bigint PRIMARY KEY, testo text NOT NULL, dati bytea NOT NULL);
INSERT INTO nexus.prova SELECT g, 'DATO-IN-CHIARO-' || g, decode(md5(g::text), 'hex') FROM generate_series(1, 5000) g;
-- in sola aggiunta, come l'audit: il trigger deve tornare con il ripristino
CREATE TABLE nexus.registro (id bigint PRIMARY KEY);
CREATE FUNCTION nexus.registro_rifiuta() RETURNS trigger LANGUAGE plpgsql AS
$$ BEGIN RAISE EXCEPTION 'registro in sola aggiunta'; END $$;
CREATE TRIGGER trg_registro_sola_aggiunta BEFORE UPDATE OR DELETE ON nexus.registro
    FOR EACH ROW EXECUTE FUNCTION nexus.registro_rifiuta();
INSERT INTO nexus.registro SELECT generate_series(1, 10);
SQL
docker exec -i "$PG" psql -X -q -v ON_ERROR_STOP=1 -U keycloak -d keycloak <<'SQL'
CREATE TABLE realm (id text PRIMARY KEY, name text NOT NULL);
CREATE TABLE user_entity (id text PRIMARY KEY, realm_id text NOT NULL REFERENCES realm (id));
INSERT INTO realm VALUES ('r1', 'nexus'), ('r2', 'master');
INSERT INTO user_entity VALUES ('u1', 'r1'), ('u2', 'r1'), ('u3', 'r1'), ('u4', 'r2');
SQL
ok "database di prova pronti"

step "S3 di prova ($S3_IMAGE) con il blocco degli oggetti"
docker run -d --name "$S3" --network "$NET" -e ROOT_ACCESS_KEY="$S3_KEY" -e ROOT_SECRET_KEY="$S3_SECRET" \
  --entrypoint sh "$S3_IMAGE" -c 'mkdir -p /s3/dati /s3/versioni /s3/meta &&
    exec versitygw posix --versioning-dir /s3/versioni --sidecar /s3/meta /s3/dati' >/dev/null
aws() {
  docker run --rm --network "$NET" -u "$(id -u):$(id -g)" -e HOME=/tmp \
    -e AWS_ACCESS_KEY_ID="$S3_KEY" -e AWS_SECRET_ACCESS_KEY="$S3_SECRET" \
    -e AWS_REQUEST_CHECKSUM_CALCULATION=when_required -e AWS_RESPONSE_CHECKSUM_VALIDATION=when_required \
    -e AWS_EC2_METADATA_DISABLED=true -v "$tmp:/prova" --entrypoint aws "$IMAGE" \
    --endpoint-url "http://$S3:7070" --region us-east-1 --output json "$@"
}
for i in $(seq 1 30); do
  aws s3api list-buckets >/dev/null 2>&1 && break
  [[ $i -eq 30 ]] && ko "il servizio S3 di prova non parte"
  sleep 1
done
aws s3api create-bucket --bucket "$BUCKET" --object-lock-enabled-for-bucket >/dev/null
aws s3api put-object-lock-configuration --bucket "$BUCKET" --object-lock-configuration \
  '{"ObjectLockEnabled":"Enabled","Rule":{"DefaultRetention":{"Mode":"GOVERNANCE","Days":1}}}' >/dev/null
ok "contenitore $BUCKET con blocco GOVERNANCE di 1 giorno, come su IONOS"

step "Chiavi age di prova"
# il backup completo usa la chiave classica (age1…), come quella creata sul PC con l'age di Ubuntu (README), che apre
# solo queste; l'age-keygen dell'immagine (age 1.4) la crea con -pq=false
docker run --rm --entrypoint age-keygen "$IMAGE" -pq=false >"$tmp/chiave.txt" 2>/dev/null
recipient=$(docker run --rm -i --entrypoint age-keygen "$IMAGE" -y <"$tmp/chiave.txt")
[[ $recipient == age1* && ${#recipient} -eq 62 ]] || ko "chiave pubblica classica non valida: ${recipient:0:12}…"
ok "chiave pubblica classica ${recipient:0:12}…"
# la chiave post-quantistica (age1pq1…), il default da age 1.4, è accettata e cifra (passo del caricamento rifiutato)
pq=$(docker run --rm --entrypoint age-keygen "$IMAGE" 2>/dev/null \
  | docker run --rm -i --entrypoint age-keygen "$IMAGE" -y)
[[ $pq == age1pq1* ]] || ko "chiave pubblica post-quantistica non valida: ${pq:0:12}…"
ok "chiave pubblica post-quantistica ${pq:0:12}…"

base_env=(-e PGHOST="$PG" -e NEXUS_VERSION=e2e -e NEXUS_OWNER_PASSWORD="$pw" -e KEYCLOAK_DB_PASSWORD="$pw")
s3_env=(-e NEXUS_BACKUP_S3_ENDPOINT="http://$S3:7070" -e NEXUS_BACKUP_ALLOW_HTTP=true
  -e NEXUS_BACKUP_S3_REGION=us-east-1 -e NEXUS_BACKUP_S3_BUCKET="$BUCKET" -e NEXUS_BACKUP_S3_ACCESS_KEY="$S3_KEY"
  -e NEXUS_BACKUP_AGE_RECIPIENT="$recipient")
nb() { # $@: opzioni di docker run, poi -- e il comando di nexus-backup
  local opts=()
  while [[ $1 != -- ]]; do opts+=("$1"); shift; done
  shift
  docker run --rm --network "$NET" -v "$STATE:/var/lib/postgresql" "${opts[@]}" "$IMAGE" "$@"
}

step "Ricevitore finto dei segnali di Healthchecks.io (US-1311)"
# la chiave del controllo sta nell'indirizzo, come su Healthchecks.io: non deve comparire nei log né nello stato
readonly PING_KEY=chiave-segreta-del-controllo
readonly PING_URL="http://$HC:8000/ping/$PING_KEY"
docker run -d --name "$HC" --network "$NET" --entrypoint python3 "$IMAGE" -I -u -c '
import http.server
class Ricevitore(http.server.BaseHTTPRequestHandler):
    def do_GET(self):
        print(self.path)
        self.send_response(200)
        self.send_header("Content-Length", "2")
        self.end_headers()
        self.wfile.write(b"OK")
    def log_message(self, *args):
        pass
http.server.ThreadingHTTPServer(("", 8000), Ricevitore).serve_forever()' >/dev/null
for i in $(seq 1 30); do
  docker run --rm --network "$NET" --entrypoint curl "$IMAGE" -fsS -o /dev/null "http://$HC:8000/pronto" 2>/dev/null \
    && break
  [[ $i -eq 30 ]] && ko "il ricevitore finto non parte"
  sleep 1
done
seen=0
read_signals() { # mette in $got i segnali arrivati dall'ultima lettura, in ordine e separati da spazi
  local all
  all=$(docker logs "$HC" 2>/dev/null)
  got=$(tail -n +"$((seen + 1))" <<<"$all" | sed -e "s|^/ping/$PING_KEY/start$|partenza|" \
    -e "s|^/ping/$PING_KEY/fail$|fallimento|" -e "s|^/ping/$PING_KEY$|riuscita|" | grep . | paste -sd ' ' || true)
  seen=$(grep -c . <<<"$all" || true)
}
read_signals
[[ $got == /pronto ]] || ko "ricevitore finto: $got"
# il ricevitore finto è in HTTP: lo permette la stessa variabile di S3; un -e messo dopo lo toglie
ping_env=(-e NEXUS_BACKUP_PING_URL="$PING_URL" -e NEXUS_BACKUP_ALLOW_HTTP=true)
ok "ricevitore finto pronto"

step "Stato prima del primo backup"
if out=$(nb -- stato); then ko "lo stato deve fallire senza backup"; fi
grep -q "nessun backup riuscito" <<<"$out" || ko "stato senza backup: $out"
grep -q "Segnale a Healthchecks.io: non configurato" <<<"$out" || ko "stato senza segnale: $out"
ok "stato 1: nessun backup riuscito, segnale non configurato"

step "Backup senza configurazione"
if nb "${base_env[@]}" -- backup >"$tmp/log" 2>&1; then ko "senza configurazione il backup deve fallire"; fi
out=$(nb "${base_env[@]}" -- stato || true)
grep -q "non configurato, manca NEXUS_BACKUP_S3_ENDPOINT" <<<"$out" || ko "esito senza configurazione: $out"
read_signals
[[ -z $got ]] || ko "senza indirizzo non devono partire segnali: $got"
ok "non configurato, con la variabile mancante, e nessun segnale"
if nb "${base_env[@]}" "${ping_env[@]}" -- backup >"$tmp/log" 2>&1; then
  ko "senza configurazione il backup deve fallire anche con il segnale"
fi
read_signals
[[ $got == "partenza fallimento" ]] || ko "segnali del backup non configurato: «$got»"
grep -q "$PING_KEY" "$tmp/log" && ko "il log contiene l'indirizzo del segnale"
ok "non configurato: segnali di partenza e di fallimento"
if nb "${base_env[@]}" "${s3_env[@]}" "${ping_env[@]}" -e NEXUS_BACKUP_ALLOW_HTTP=false \
  -e NEXUS_BACKUP_S3_SECRET_KEY="$S3_SECRET" -- backup >"$tmp/log" 2>&1; then
  ko "un endpoint HTTP deve essere rifiutato"
fi
grep -q "NEXUS_BACKUP_S3_ENDPOINT deve cominciare con https://" "$tmp/log" || ko "endpoint HTTP: $(cat "$tmp/log")"
grep -q "segnale «partenza» a Healthchecks.io non inviato: NEXUS_BACKUP_PING_URL deve cominciare con https://" \
  "$tmp/log" || ko "segnale in HTTP: $(cat "$tmp/log")"
grep -q "$PING_KEY" "$tmp/log" && ko "il log contiene l'indirizzo del segnale"
read_signals
[[ -z $got ]] || ko "un segnale in HTTP non deve partire: $got"
out=$(nb "${ping_env[@]}" -e NEXUS_BACKUP_ALLOW_HTTP=false -- stato || true)
grep -q "Segnale a Healthchecks.io: non inviato: NEXUS_BACKUP_PING_URL deve cominciare con https://" <<<"$out" \
  || ko "stato con il segnale in HTTP: $out"
grep -q "$PING_KEY" <<<"$out" && ko "lo stato contiene l'indirizzo del segnale"
ok "endpoint e segnale senza HTTPS rifiutati"
if nb "${base_env[@]}" "${s3_env[@]}" -e NEXUS_BACKUP_AGE_RECIPIENT="${pq:0:100}" \
  -e NEXUS_BACKUP_S3_SECRET_KEY="$S3_SECRET" -- backup >"$tmp/log" 2>&1; then
  ko "una chiave pubblica troncata deve essere rifiutata"
fi
grep -q "non è una chiave pubblica age" "$tmp/log" || ko "chiave troncata: $(cat "$tmp/log")"
ok "chiave pubblica troncata rifiutata"

step "Caricamento rifiutato (chiave segreta sbagliata)"
# con la chiave age post-quantistica: la cifratura riesce, il caricamento no
if nb "${base_env[@]}" "${s3_env[@]}" "${ping_env[@]}" -e NEXUS_BACKUP_AGE_RECIPIENT="$pq" \
  -e NEXUS_BACKUP_S3_SECRET_KEY=sbagliata -- backup >"$tmp/log" 2>&1; then
  ko "con la chiave sbagliata il backup deve fallire"
fi
out=$(nb "${ping_env[@]}" -- stato || true)
grep -q "errore, passo «caricamento»" <<<"$out" || ko "esito del caricamento fallito: $out"
read_signals
[[ $got == "partenza fallimento" ]] || ko "segnali del caricamento fallito: «$got»"
grep -q "Segnale a Healthchecks.io: inviato" <<<"$out" || ko "stato del segnale di fallimento: $out"
ok "errore al passo «caricamento», con il segnale di fallimento"

step "Backup"
nb "${base_env[@]}" "${s3_env[@]}" "${ping_env[@]}" -e NEXUS_BACKUP_S3_SECRET_KEY="$S3_SECRET" -- backup \
  | tee "$tmp/log"
out=$(nb "${ping_env[@]}" -- stato) || ko "stato dopo il backup: $out"
echo "$out"
grep -q "^OK$" <<<"$out" || ko "stato senza OK"
grep -q "Blocco: GOVERNANCE fino al" <<<"$out" || ko "il backup risulta senza blocco"
grep -qi "DATO-IN-CHIARO\|$pw" "$tmp/log" && ko "il log contiene dati o password"
read_signals
[[ $got == "partenza riuscita" ]] || ko "segnali del backup riuscito: «$got»"
grep -q "Segnale a Healthchecks.io: inviato" <<<"$out" || ko "stato del segnale di riuscita: $out"
grep -qi "segnale" <<<"$(grep '^Avvisi:' <<<"$out")" && ko "avviso sul segnale con il segnale arrivato: $out"
{ cat "$tmp/log"; echo "$out"; } | grep -q "$PING_KEY" && ko "l'indirizzo del segnale è nel log o nello stato"
# VersityGW non gestisce il ciclo di vita: si prova così l'avviso che chiede la regola dalla console
grep -q "regola di conservazione non impostata" <<<"$out" || ko "manca l'avviso sulla regola di conservazione"
ok "backup riuscito e protetto"

step "Un backup alla volta"
docker run -d --name nexus-backup-e2e-lock --network "$NET" -v "$STATE:/var/lib/postgresql" --entrypoint flock \
  "$IMAGE" /var/lib/postgresql/nexus-backup/.lock sleep 20 >/dev/null
sleep 2
out=$(nb "${base_env[@]}" "${s3_env[@]}" "${ping_env[@]}" -e NEXUS_BACKUP_S3_SECRET_KEY="$S3_SECRET" -- backup 2>&1) \
  || ko "il secondo backup deve uscire senza errore"
docker rm -f -v nexus-backup-e2e-lock >/dev/null
grep -q "già in corso" <<<"$out" || ko "backup concorrente: $out"
read_signals
[[ -z $got ]] || ko "il secondo backup non deve mandare segnali: $got"
ok "il secondo backup non parte e non manda segnali"

step "Archivio su S3: cifrato e non cancellabile"
key=$(aws s3api list-objects-v2 --bucket "$BUCKET" --query 'Contents[0].Key' --output text)
[[ $key =~ ^nexus/[0-9]{4}/[0-9]{2}/nexus-[0-9]{8}-[0-9]{6}Z\.tar\.age$ ]] || ko "nome dell'oggetto inatteso: $key"
aws s3api get-object --bucket "$BUCKET" --key "$key" /prova/archivio.tar.age >/dev/null
head -c 21 "$tmp/archivio.tar.age" | grep -q "age-encryption.org/v1" || ko "l'archivio non è un file age"
grep -qa "DATO-IN-CHIARO" "$tmp/archivio.tar.age" && ko "l'archivio contiene dati in chiaro"
version=$(aws s3api list-object-versions --bucket "$BUCKET" --prefix "$key" --query 'Versions[0].VersionId' \
  --output text)
if aws s3api delete-object --bucket "$BUCKET" --key "$key" --version-id "$version" >/dev/null 2>&1; then
  ko "una versione bloccata è stata cancellata"
fi
ok "$key: cifrato, e la versione bloccata non si cancella"

step "Ripristino di prova"
if ! command -v age >/dev/null; then
  # in locale, senza age installato: quello dell'immagine, con /tmp condivisa (archivio, chiave e cartella di lavoro)
  printf '#!/bin/sh\nexec docker run --rm -i -u "%s" -v /tmp:/tmp --entrypoint age %s "$@"\n' "$(id -u)" "$IMAGE" \
    >"$tmp/age"
  chmod 755 "$tmp/age"
  export AGE="$tmp/age"
fi
backup/ripristino-di-prova.sh --tieni "$tmp/archivio.tar.age" "$tmp/chiave.txt" | tee "$tmp/ripristino.log"
counts() { docker exec -i "$1" psql -X -q -U postgres -d nexus -At -F ': ' <backup/conteggi.sql; }
diff <(counts "$PG") <(counts nexus-ripristino) || ko "righe diverse tra origine e ripristino"
grep -q "nexus: 3" "$tmp/ripristino.log" || ko "utenti di Keycloak non ritrovati"
grep -q "Trigger dello schema nexus: 1" "$tmp/ripristino.log" || ko "trigger non ripristinato"
if docker exec nexus-ripristino psql -X -q -U nexus_app -d nexus -c 'DELETE FROM nexus.registro' 2>/dev/null; then
  ko "il trigger di sola aggiunta non funziona dopo il ripristino"
fi
[[ $(docker exec nexus-ripristino psql -X -U nexus_app -d nexus -At -c 'SELECT count(*) FROM nexus.prova') == 5000 ]] \
  || ko "l'utente dell'app non legge i dati ripristinati"
docker rm -f -v nexus-ripristino >/dev/null
ok "righe uguali, trigger e permessi dell'app ripristinati"

step "Archivio alterato e chiave sbagliata"
cp "$tmp/archivio.tar.age" "$tmp/alterato.tar.age"
# Si invertono i bit del byte centrale: scrivendo un byte fisso, una volta su 256 era già quello e il file non cambiava
pos=$(($(stat -c %s "$tmp/alterato.tar.age") / 2))
byte=$(od -An -tu1 -j "$pos" -N1 "$tmp/alterato.tar.age" | tr -d ' ')
printf "\\$(printf '%03o' $((byte ^ 0xFF)))" | dd of="$tmp/alterato.tar.age" bs=1 seek="$pos" conv=notrunc status=none
cmp -s "$tmp/archivio.tar.age" "$tmp/alterato.tar.age" && ko "l'archivio alterato è uguale all'originale"
if backup/ripristino-di-prova.sh "$tmp/alterato.tar.age" "$tmp/chiave.txt" >"$tmp/log" 2>&1; then
  ko "un archivio alterato è stato ripristinato"
fi
grep -q "non riesco a decifrare" "$tmp/log" || ko "archivio alterato: $(cat "$tmp/log")"
docker run --rm --entrypoint age-keygen "$IMAGE" -pq=false >"$tmp/altra-chiave.txt" 2>/dev/null
if backup/ripristino-di-prova.sh "$tmp/archivio.tar.age" "$tmp/altra-chiave.txt" >"$tmp/log" 2>&1; then
  ko "l'archivio è stato aperto con un'altra chiave"
fi
grep -q "non riesco a decifrare" "$tmp/log" || ko "chiave sbagliata: $(cat "$tmp/log")"
ok "archivio alterato e chiave sbagliata rifiutati"

step "Healthchecks.io irraggiungibile (US-1311)"
# con -v: l'immagine dichiara un volume, e la prova non deve lasciarne (A37)
docker rm -f -v "$HC" >/dev/null
nb "${base_env[@]}" "${s3_env[@]}" "${ping_env[@]}" -e NEXUS_BACKUP_S3_SECRET_KEY="$S3_SECRET" -- backup \
  >"$tmp/log" 2>&1 || ko "senza Healthchecks.io il backup deve riuscire: $(cat "$tmp/log")"
grep -q "segnale «riuscita» non arrivato a Healthchecks.io" "$tmp/log" || ko "avviso nel log: $(cat "$tmp/log")"
out=$(nb "${ping_env[@]}" -- stato) || ko "stato senza Healthchecks.io: $out"
grep -q "^OK$" <<<"$out" || ko "stato senza OK"
grep -q "Segnale a Healthchecks.io: non inviato" <<<"$out" || ko "stato del segnale non arrivato: $out"
grep -q "Avvisi:.*segnale di riuscita a Healthchecks.io non inviato" <<<"$out" || ko "avviso nello stato: $out"
grep -q "$PING_KEY" "$tmp/log" && ko "il log contiene l'indirizzo del segnale"
ok "backup riuscito, con l'avviso del segnale non arrivato"

step "Nessun volume lasciato sul disco (A37)"
docker rm -f -v "$PG" "$S3" "$HC" nexus-ripristino >/dev/null 2>&1 || true
docker volume rm "$STATE" >/dev/null 2>&1 || true
left=$(comm -13 <(printf '%s\n' "$volumes_before") <(docker volume ls -q | sort))
[[ -z $left ]] || ko "restano volumi della prova, che possono contenere dati in chiaro: $(tr '\n' ' ' <<<"$left")"
ok "nessun volume della prova è rimasto"

printf '\nProva del backup riuscita.\n'
