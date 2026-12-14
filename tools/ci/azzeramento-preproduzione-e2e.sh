#!/usr/bin/env bash
# US-1313: prova dello script dell'azzeramento della pre-produzione (infra/deploy/azzeramento-preproduzione.sh) su un
# server finto: il servizio postgres del server, con lo schema vero (le migrazioni di Flyway applicate con psql come
# nexus_owner), e servizi finti al posto di backend, sito e backup. Prova:
#   - i rifiuti: risposta diversa da SI, prova a vuoto che fallisce, azzeramento che fallisce. Ogni volta il database
#     resta com'era e backend e sito ripartono;
#   - l'azzeramento, con i due backup e il segno di fatto;
#   - la seconda volta, che si ferma subito.
# L'SQL lo prova nel dettaglio PreprodResetIT. Gira nella CI (job «Backup e ripristino») e in locale: richiede Docker.
set -euo pipefail
cd "$(dirname "$0")/../.."

readonly PROJECT=nexus-e2e-azzeramento
IMAGE=$(grep -oE 'postgres:[0-9.]+-alpine' infra/deploy/compose.yaml | head -n1)
readonly IMAGE
readonly SCRIPT="$PWD/infra/deploy/azzeramento-preproduzione.sh"
readonly LEGACY=893700000010000000
readonly LEGACY_AUDIT=893700000040000000

tmp=$(mktemp -d)
export NEXUS_BASE="$tmp/nexus"
readonly RELEASE="$NEXUS_BASE/releases/prova"
remove_stack() {
  local ids
  mapfile -t ids < <(docker ps -aq --filter "label=com.docker.compose.project=$PROJECT")
  ((${#ids[@]} == 0)) || docker rm -f -v "${ids[@]}" >/dev/null 2>&1 || true
  docker volume rm "${PROJECT}_postgres-data" >/dev/null 2>&1 || true
}
cleanup() {
  remove_stack
  docker network rm "${PROJECT}_default" >/dev/null 2>&1 || true
  rm -rf -- "$tmp"
}
trap cleanup EXIT

step() { printf '\n==> %s\n' "$*"; }
ok() { echo "OK: $*"; }
ko() { echo "::error::Prova dell'azzeramento della pre-produzione: $*"; exit 1; }

[[ -n $IMAGE ]] || ko "immagine di PostgreSQL non trovata in infra/deploy/compose.yaml"
remove_stack
# A37: i volumi che esistono già; alla fine non ne deve restare nessuno della prova
volumes_before=$(docker volume ls -q | sort)

step "Server finto in $NEXUS_BASE ($IMAGE)"
pw="prova-$(head -c 16 /dev/urandom | base64 | tr -dc 'A-Za-z0-9')"
mkdir -p "$tmp/registro" "$RELEASE/postgres/init"
chmod 777 "$tmp/registro"
cat >"$tmp/nexus-backup" <<'EOF'
#!/bin/sh
# nexus-backup finto: registra le chiamate
case "$1" in
  backup) echo backup >>/registro/chiamate; echo "backup finto riuscito" ;;
  stato) printf 'OK\nUltimo backup riuscito: adesso\nBlocco: GOVERNANCE fino al domani\n' ;;
esac
EOF
chmod 755 "$tmp/nexus-backup"
cp infra/deploy/postgres/init/10-create-roles.sh "$RELEASE/postgres/init/"
chmod 755 "$RELEASE/postgres/init" "$RELEASE/postgres/init/10-create-roles.sh"
echo "NEXUS_VERSION=prova" >"$RELEASE/release.env"
cat >"$RELEASE/compose.yaml" <<EOF
name: $PROJECT
x-finto: &finto
  image: $IMAGE
  entrypoint: ["tail", "-f", "/dev/null"]
  init: true
  healthcheck: { test: ["CMD", "true"], interval: 1s, retries: 3 }
services:
  postgres:
    image: $IMAGE
    environment:
      POSTGRES_PASSWORD: \${POSTGRES_SUPERUSER_PASSWORD:?}
      NEXUS_OWNER_PASSWORD: \${NEXUS_OWNER_PASSWORD:?}
      NEXUS_APP_PASSWORD: \${NEXUS_APP_PASSWORD:?}
      KEYCLOAK_DB_PASSWORD: \${KEYCLOAK_DB_PASSWORD:?}
    volumes:
      - postgres-data:/var/lib/postgresql
      - ./postgres/init:/docker-entrypoint-initdb.d:ro
    healthcheck: { test: ["CMD-SHELL", "pg_isready -U postgres -d nexus"], interval: 1s, retries: 60 }
  backend: { <<: *finto, depends_on: { postgres: { condition: service_healthy } } }
  web: { <<: *finto, depends_on: { backend: { condition: service_healthy } } }
  backup:
    <<: *finto
    volumes:
      - $tmp/nexus-backup:/usr/local/bin/nexus-backup:ro
      - $tmp/registro:/registro
    depends_on: { postgres: { condition: service_healthy } }
volumes:
  postgres-data:
EOF
cat >"$NEXUS_BASE/.env" <<EOF
POSTGRES_SUPERUSER_PASSWORD=$pw
NEXUS_OWNER_PASSWORD=$pw
NEXUS_APP_PASSWORD=$pw
KEYCLOAK_DB_PASSWORD=$pw
EOF
ln -sfn "$RELEASE" "$NEXUS_BASE/current"
dc() {
  docker compose --project-directory "$RELEASE" -f "$RELEASE/compose.yaml" --env-file "$NEXUS_BASE/.env" \
    --env-file "$RELEASE/release.env" "$@"
}
sql() { dc exec -T postgres psql -X -q -v ON_ERROR_STOP=1 -U nexus_owner -d nexus "$@"; }
running() { [[ -n $(dc ps -q --status running "$1") ]]; }
site_running() { running backend && running web; }
calls() { if [[ -f $tmp/registro/chiamate ]]; then wc -l <"$tmp/registro/chiamate"; else echo 0; fi; }
# lo stato che conta: aziende, audit e contatore delle segnalazioni (senza consumarlo)
state() {
  sql -At -c "SELECT id || ' ' || name FROM nexus.company ORDER BY id" \
    -c "SELECT count(*) FROM nexus.audit_event" \
    -c "SELECT last_value || ' ' || is_called FROM nexus.ticket_number_seq"
}
reset() { # $1 risposta, poi lo script
  local answer=$1; shift
  printf '%s\n' "$answer" | "$@" >"$tmp/log" 2>&1
}

dc up -d --wait --wait-timeout 180 >/dev/null 2>&1 || ko "il server finto non parte"
ok "postgres, backend, sito e backup finti in esecuzione"

step "Schema vero: le migrazioni di Flyway, come nexus_owner"
mapfile -t migrations < <(find backend/src/main/resources/db/migration -name 'V*__*.sql' | sort -V)
for f in "${migrations[@]}"; do
  { echo "SET search_path = nexus;"; cat "$f"; } | sql --single-transaction >/dev/null 2>"$tmp/log" \
    || { cat "$tmp/log"; ko "migrazione $(basename "$f") non riuscita"; }
done
# un'azienda del database attuale cambiata a mano, una creata a mano e due segnalazioni già numerate
sql <<SQL
SET search_path = nexus;
INSERT INTO company (id, name, vat_code, legal_address, active, version, created_at, created_by, updated_at,
                     updated_by)
VALUES ($((LEGACY + 7)), 'Prova Nome Cambiato', '00000000000', 'Via Uno 1', true, 1, now(), 'database-attuale',
        now(), 'operatore.cc'),
       (1001, 'Prova Creata A Mano', '12345678903', 'Via Due 2', true, 0, now(), 'operatore.cc', now(),
        'operatore.cc');
INSERT INTO audit_event (id, entity_type, entity_id, action, changes, created_at, created_by)
VALUES ($((LEGACY_AUDIT + 7)), 'COMPANY', $((LEGACY + 7)), 'IMPORT', '{"legacyNumber": 7}', now() - interval '1 day',
        'database-attuale'),
       (2001, 'COMPANY', $((LEGACY + 7)), 'UPDATE',
        '{"name": {"before": "Prova Nome Originale", "after": "Prova Nome Cambiato"}}', now(), 'operatore.cc'),
       (2002, 'COMPANY', 1001, 'CREATE', '{}', now(), 'operatore.cc');
SELECT nextval('ticket_number_seq'), nextval('ticket_number_seq');
SQL
state >"$tmp/stato-prima.txt"
ok "${#migrations[@]} migrazioni e i dati di prova"

step "Rifiuto: risposta diversa da SI"
if reset no "$SCRIPT"; then ko "senza SI lo script deve fermarsi"; fi
grep -q "interrotto da te" "$tmp/log" || ko "risposta no: $(cat "$tmp/log")"
grep -q "Prova a vuoto: transazione annullata" "$tmp/log" || ko "manca la prova a vuoto: $(cat "$tmp/log")"
diff "$tmp/stato-prima.txt" <(state) || ko "il database è cambiato"
site_running || ko "backend e sito non sono ripartiti"
[[ $(calls) == 1 ]] || ko "manca il backup prima della prova a vuoto"
[[ -e $NEXUS_BASE/.azzeramento-preproduzione ]] && ko "il segno di fatto non doveva esserci"
ok "database come prima, backend e sito ripartiti"

step "Rifiuto: prova a vuoto che fallisce (un'azione a mano che l'azzeramento non sa annullare)"
sql -c "INSERT INTO nexus.audit_event (id, entity_type, entity_id, action, changes, created_at, created_by)
        VALUES (2003, 'COMPANY', $((LEGACY + 7)), 'MERGE', '{}', now(), 'operatore.cc')"
state >"$tmp/stato-merge.txt"
if reset SI "$SCRIPT"; then ko "con la prova a vuoto fallita lo script deve fermarsi"; fi
grep -q "azione a mano MERGE non prevista" "$tmp/log" || ko "prova a vuoto fallita: $(cat "$tmp/log")"
grep -q "prova a vuoto non riuscita" "$tmp/log" || ko "manca il messaggio: $(cat "$tmp/log")"
diff "$tmp/stato-merge.txt" <(state) || ko "il database è cambiato"
site_running || ko "backend e sito non sono ripartiti"
sql -c "ALTER TABLE nexus.audit_event DISABLE TRIGGER USER" -c "DELETE FROM nexus.audit_event WHERE id = 2003" \
  -c "ALTER TABLE nexus.audit_event ENABLE TRIGGER USER"
diff "$tmp/stato-prima.txt" <(state) || ko "lo stato di partenza non torna"
ok "database come prima, backend e sito ripartiti"

step "Rifiuto: azzeramento che fallisce dopo la conferma"
mkdir -p "$tmp/rotto"
cp "$SCRIPT" "$tmp/rotto/"
# l'SQL vero, con un errore solo nell'azzeramento: la prova a vuoto passa
awk '/^\\if :conferma$/ && !done { print "\\if :conferma"; print "SELECT 1 / 0;"; print "\\endif"; done = 1 } 1' \
  infra/deploy/azzeramento-preproduzione.sql >"$tmp/rotto/azzeramento-preproduzione.sql"
if reset SI bash "$tmp/rotto/azzeramento-preproduzione.sh"; then ko "con l'azzeramento fallito deve fermarsi"; fi
grep -q "azzeramento non riuscito: la transazione è annullata" "$tmp/log" || ko "azzeramento fallito: $(cat "$tmp/log")"
diff "$tmp/stato-prima.txt" <(state) || ko "il database è cambiato"
site_running || ko "backend e sito non sono ripartiti"
[[ -e $NEXUS_BASE/.azzeramento-preproduzione ]] && ko "il segno di fatto non doveva esserci"
ok "database come prima, backend e sito ripartiti"

step "Azzeramento"
before=$(calls)
reset SI "$SCRIPT" || { cat "$tmp/log"; ko "azzeramento non riuscito"; }
cat "$tmp/log"
grep -q "Azzeramento fatto." "$tmp/log" || ko "manca «Azzeramento fatto.»"
grep -q "NEXUS è di nuovo in linea." "$tmp/log" || ko "manca il riavvio"
grep -q "Prova Nome" "$tmp/log" && ko "il resoconto contiene il nome di un'azienda"
grep -qF "$pw" "$tmp/log" && ko "il log contiene la password"
[[ $(sql -At -c "SELECT string_agg(name, ',') FROM nexus.company") == "Prova Nome Originale" ]] \
  || ko "aziende dopo l'azzeramento: $(sql -At -c "SELECT string_agg(name, ',') FROM nexus.company")"
[[ $(sql -At -c "SELECT nextval('nexus.ticket_number_seq')") == 1 ]] || ko "il contatore non riparte da 1"
[[ $(calls) == $((before + 2)) ]] || ko "mancano i backup prima e dopo l'azzeramento"
[[ -s $NEXUS_BASE/.azzeramento-preproduzione ]] || ko "manca il segno di fatto"
site_running || ko "backend e sito non sono in esecuzione"
ok "azienda riportata indietro, quella creata a mano via, contatore da 1, due backup, segno di fatto"

step "Seconda volta"
before=$(calls)
if reset SI "$SCRIPT"; then ko "la seconda volta lo script deve fermarsi"; fi
grep -q "l'azzeramento è già stato fatto il" "$tmp/log" || ko "seconda volta: $(cat "$tmp/log")"
[[ $(calls) == "$before" ]] || ko "la seconda volta non deve fare backup"
site_running || ko "backend e sito si sono fermati"
ok "si ferma subito, senza toccare niente"

step "Nessun volume lasciato sul disco (A37)"
remove_stack
left=$(comm -13 <(printf '%s\n' "$volumes_before") <(docker volume ls -q | sort))
[[ -z $left ]] || ko "restano volumi della prova: $(tr '\n' ' ' <<<"$left")"
ok "nessun volume della prova è rimasto"

printf "\nProva dell'azzeramento della pre-produzione riuscita.\n"
