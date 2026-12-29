#!/usr/bin/env bash
# US-1316, US-1318: prova dello script una tantum infra/deploy/keycloak-recaptcha-csp.sh, su un server finto con il
# realm com'è in produzione dal 27/12, cioè con la Content-Security-Policy di US-1316 (solo www.google.com). Prova:
#   - prima dello script la pagina di accesso manda la policy di US-1316, senza www.recaptcha.net;
#   - lo script, eseguito due volte, la prima cambia solo frame-src, la seconda non cambia nulla;
#   - dopo, la pagina manda la policy nuova e le altre intestazioni di sicurezza sono com'erano.
# Gira nella CI (job «Tema di Keycloak», dopo la build dell'immagine) e in locale: richiede solo Docker e python3.
#   tools/ci/keycloak-recaptcha-csp-e2e.sh [immagine di Keycloak con il tema, predefinita nexus-keycloak:ci]
set -euo pipefail
cd "$(dirname "$0")/../.."

readonly IMAGE="${1:-nexus-keycloak:ci}"
readonly PROJECT=nexus-e2e-kccsp
readonly PORT=18184 # mai la 8081 (tunnel del PO), le porte delle altre prove (18180…18182) né del collaudo
readonly ADMIN_PASSWORD="$(od -An -N12 -tx1 /dev/urandom | tr -d ' \n')" # nuova a ogni prova
readonly SCRIPT="$PWD/infra/deploy/keycloak-recaptcha-csp.sh"
readonly OLD="frame-src 'self' https://www.google.com; frame-ancestors 'self'; object-src 'none';"
readonly NEW="frame-src 'self' https://www.recaptcha.net https://www.google.com; frame-ancestors 'self'; object-src 'none';"

step() { printf '\n==> %s\n' "$*"; }
ok() { echo "OK: $*"; }
ko() { echo "::error::Prova di keycloak-recaptcha-csp.sh: $*"; exit 1; }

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

step "Server finto: release in $NEXUS_BASE/current, realm con la policy di US-1316"
mkdir -p "$release"
ln -s "$release" "$NEXUS_BASE/current"
printf 'KEYCLOAK_ADMIN_PASSWORD=%s\n' "$ADMIN_PASSWORD" >"$NEXUS_BASE/.env"
echo "NEXUS_VERSION=e2e" >"$release/release.env"
python3 -I - infra/deploy/keycloak/nexus-realm.json "$release/nexus-realm.json" "$OLD" <<'EOF'
import json, sys
realm = json.load(open(sys.argv[1], encoding="utf-8"))
if "https://www.recaptcha.net" not in realm["browserSecurityHeaders"]["contentSecurityPolicy"]:
    sys.exit("il realm di produzione non permette il riquadro di Google")
realm["browserSecurityHeaders"]["contentSecurityPolicy"] = sys.argv[3]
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

# le intestazioni di sicurezza della pagina di accesso, ordinate, senza la data e gli altri valori variabili
readonly LOGIN="http://localhost:$PORT/realms/nexus/protocol/openid-connect/auth?client_id=nexus-frontend\
&redirect_uri=https%3A%2F%2Flocalhost%2F&response_type=code&scope=openid\
&code_challenge=E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM&code_challenge_method=S256"
readonly HEADERS='^(content-security-policy|x-frame-options|x-content-type-options|referrer-policy|'\
'strict-transport-security|x-robots-tag):'
headers() {
  curl -fsS -D - -o /dev/null "$LOGIN" | tr -d '\r' | grep -iE "$HEADERS" | sort
}

step "Prima dello script"
before=$(headers)
grep -qixF "content-security-policy: $OLD" <<<"$before" \
  || { echo "$before"; ko "la policy di partenza non è quella di US-1316"; }
ok "la pagina di accesso manda la policy di US-1316, senza www.recaptcha.net"

step "Script, due volte"
out=$(bash "$SCRIPT" 2>&1) || { echo "$out"; ko "prima esecuzione non riuscita"; }
grep -qF "Dopo:  $NEW" <<<"$out" || { echo "$out"; ko "la prima esecuzione non mostra la policy nuova"; }
ok "prima esecuzione"
out=$(bash "$SCRIPT" 2>&1) || { echo "$out"; ko "seconda esecuzione non riuscita"; }
grep -q "Niente da cambiare" <<<"$out" || { echo "$out"; ko "la seconda esecuzione ha cambiato qualcosa"; }
ok "seconda esecuzione"
echo "$out" | tail -n 4

step "Dopo lo script"
after=$(headers)
expected=$(grep -viE '^content-security-policy:' <<<"$before"; echo "Content-Security-Policy: $NEW")
[[ $(sort -f <<<"$after") == $(sort -f <<<"$expected") ]] \
  || { printf 'Prima:\n%s\nDopo:\n%s\n' "$before" "$after"; ko "intestazioni diverse da prima più la policy nuova"; }
ok "la pagina manda la policy nuova; le altre intestazioni sono com'erano"
echo
echo "Prova di keycloak-recaptcha-csp.sh riuscita."
