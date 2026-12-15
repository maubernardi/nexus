#!/usr/bin/env bash
# US-1410: prova dello script una tantum infra/deploy/keycloak-realm-roles.sh, su un server finto con il realm di
# produzione di prima di US-1410 (senza il ruolo Supervisore). Prova:
#   - prima dello script il ruolo SUPERVISOR non c'è e non si assegna;
#   - lo script, eseguito due volte, la prima aggiunge solo SUPERVISOR con la descrizione, la seconda non cambia nulla;
#   - dopo, gli altri ruoli e l'utente con i suoi ruoli sono com'erano, e il ruolo Supervisore si assegna.
# Gira nella CI (job «Tema di Keycloak», dopo la build dell'immagine) e in locale: richiede solo Docker e python3.
#   tools/ci/keycloak-realm-roles-e2e.sh [immagine di Keycloak con il tema, predefinita nexus-keycloak:ci]
set -euo pipefail
cd "$(dirname "$0")/../.."

readonly IMAGE="${1:-nexus-keycloak:ci}"
readonly PROJECT=nexus-e2e-kcruoli
readonly PORT=18181 # mai la 8081 (tunnel del PO), la 18180 dell'altra prova né le porte del collaudo
readonly ADMIN_PASSWORD="prova-e2e-admin"
readonly SCRIPT="$PWD/infra/deploy/keycloak-realm-roles.sh"

step() { printf '\n==> %s\n' "$*"; }
ok() { echo "OK: $*"; }
ko() { echo "::error::Prova di keycloak-realm-roles.sh: $*"; exit 1; }

tmp=$(mktemp -d)
export NEXUS_BASE="$tmp/nexus"
release="$NEXUS_BASE/releases/$PROJECT"
compose() {
  docker compose --project-directory "$release" -f "$release/compose.yaml" --env-file "$NEXUS_BASE/.env" \
    --env-file "$release/release.env" "$@"
}
cleanup() {
  local ids
  mapfile -t ids < <(docker ps -aq --filter "label=com.docker.compose.project=$PROJECT")
  ((${#ids[@]} == 0)) || docker rm -f -v "${ids[@]}" >/dev/null 2>&1 || true
  docker network rm "${PROJECT}_default" >/dev/null 2>&1 || true
  rm -rf -- "$tmp"
}
trap cleanup EXIT

step "Server finto: release in $NEXUS_BASE/current, realm di produzione di prima di US-1410"
mkdir -p "$release"
ln -s "$release" "$NEXUS_BASE/current"
printf 'KEYCLOAK_ADMIN_PASSWORD=%s\n' "$ADMIN_PASSWORD" >"$NEXUS_BASE/.env"
echo "NEXUS_VERSION=e2e" >"$release/release.env"
python3 -I - infra/deploy/keycloak/nexus-realm.json "$release/nexus-realm.json" <<'EOF'
import json, sys
realm = json.load(open(sys.argv[1], encoding="utf-8"))
roles = realm["roles"]["realm"]
if not any(r["name"] == "SUPERVISOR" for r in roles):
    sys.exit("il realm di produzione non ha il ruolo SUPERVISOR")
realm["roles"]["realm"] = [r for r in roles if r["name"] != "SUPERVISOR"]
json.dump(realm, open(sys.argv[2], "w", encoding="utf-8"), ensure_ascii=False)
EOF
cat >"$release/compose.yaml" <<EOF
services:
  keycloak:
    image: $IMAGE
    command: ["start-dev", "--import-realm"]
    environment:
      KC_BOOTSTRAP_ADMIN_USERNAME: admin
      KC_BOOTSTRAP_ADMIN_PASSWORD: \${KEYCLOAK_ADMIN_PASSWORD}
      KC_HEALTH_ENABLED: "true"
      NEXUS_DOMAIN: localhost
      NEXUS_KEYCLOAK_ADMIN_CLIENT_SECRET: prova
      NEXUS_SMTP_PASSWORD: ""
    ports:
      - "127.0.0.1:$PORT:8080"
    volumes:
      - ./nexus-realm.json:/opt/keycloak/data/import/nexus-realm.json:ro
    healthcheck:
      test: ["CMD-SHELL", "exec 3<>/dev/tcp/127.0.0.1/9000 && printf 'GET /health/ready HTTP/1.1\\\\r\\\\nHost: x\\\\r\\\\nConnection: close\\\\r\\\\n\\\\r\\\\n' >&3 && grep -q UP <&3"]
      interval: 5s
      retries: 60
EOF
compose up -d --wait --wait-timeout 240 keycloak >/dev/null || ko "Keycloak di prova non parte"
ok "Keycloak di prova avviato"

kcadm() { compose exec -T keycloak /opt/keycloak/bin/kcadm.sh "$@" --config /tmp/kc-e2e.config; }
kcadm config credentials --server http://localhost:8080 --realm master --user admin --password "$ADMIN_PASSWORD" \
  >/dev/null
# ruoli e descrizioni del realm, ordinati: «NOME=descrizione» per riga
roles() {
  local out
  out=$(kcadm get roles -r nexus --fields name,description)
  python3 -I -c '
import json, sys
for r in sorted(json.load(sys.stdin), key=lambda r: r["name"]):
    print(r["name"] + "=" + r.get("description", ""))' <<<"$out"
}
user_roles() {
  local out
  out=$(kcadm get-roles -r nexus --uusername utente.prova --effective=false --fields name --format csv --noquotes)
  tr -d '\r' <<<"$out" | grep -E '^(TUTOR|CALL_CENTER|ADMIN|SUPERVISOR)$' | sort | paste -sd, -
}
# un utente come quelli creati da NEXUS, con un ruolo
kcadm create users -r nexus -s username=utente.prova -s email=utente.prova@nexus.local -s firstName=Utente \
  -s lastName=Prova -s enabled=true >/dev/null
kcadm add-roles -r nexus --uusername utente.prova --rolename TUTOR

step "Prima dello script"
before=$(roles)
grep -q '^SUPERVISOR=' <<<"$before" && ko "il realm di prova ha già il ruolo Supervisore"
if kcadm add-roles -r nexus --uusername utente.prova --rolename SUPERVISOR >/dev/null 2>&1; then
  ko "il ruolo Supervisore si assegna anche senza lo script"
fi
[[ $(user_roles) == TUTOR ]] || ko "ruoli dell'utente di prova: $(user_roles)"
ok "nessun ruolo Supervisore, l'utente di prova è Tutor"

step "Script, due volte"
out=$(bash "$SCRIPT" 2>&1) || { echo "$out"; ko "prima esecuzione non riuscita"; }
grep -q "SUPERVISOR: aggiunto (Supervisore)" <<<"$out" || { echo "$out"; ko "il ruolo non risulta aggiunto"; }
grep -q "4 ruoli di NEXUS nel realm, 1 aggiunti ora" <<<"$out" \
  || { echo "$out"; ko "conteggio della prima esecuzione"; }
ok "prima esecuzione"
out=$(bash "$SCRIPT" 2>&1) || { echo "$out"; ko "seconda esecuzione non riuscita"; }
grep -q "SUPERVISOR: c'è già" <<<"$out" || { echo "$out"; ko "la seconda esecuzione non trova il ruolo"; }
grep -q "Nessun ruolo da aggiungere" <<<"$out" || { echo "$out"; ko "la seconda esecuzione ha cambiato qualcosa"; }
ok "seconda esecuzione"
echo "$out" | tail -n 9

step "Dopo lo script"
after=$(roles)
expected=$(printf '%s\nSUPERVISOR=Supervisore' "$before" | sort)
[[ $after == "$expected" ]] || { echo "$after"; ko "i ruoli del realm non sono quelli di prima più il Supervisore"; }
ok "gli altri ruoli sono com'erano, SUPERVISOR ha la descrizione «Supervisore»"
[[ $(user_roles) == TUTOR ]] || ko "lo script ha cambiato i ruoli dell'utente: $(user_roles)"
kcadm add-roles -r nexus --uusername utente.prova --rolename SUPERVISOR
[[ $(user_roles) == SUPERVISOR,TUTOR ]] || ko "il ruolo Supervisore non si assegna: $(user_roles)"
ok "il ruolo Supervisore si assegna"
echo
echo "Prova di keycloak-realm-roles.sh riuscita."
