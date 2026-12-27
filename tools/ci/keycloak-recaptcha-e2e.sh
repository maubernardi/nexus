#!/usr/bin/env bash
# US-1316: prova di reCAPTCHA sull'immagine vera di Keycloak, con un Google finto (tools/ci/keycloak-recaptcha-e2e.py).
#   - Keycloak con il realm di sviluppo, le chiavi finte e il blocco dopo 5 tentativi: gli scenari della spec;
#   - Keycloak con la soglia 0,6: 0,5 rifiutato, 0,7 passa;
#   - Keycloak con una soglia non valida: non parte, e il log dice perché.
# Gira nella CI (job «Tema di Keycloak», dopo la build dell'immagine) e in locale: richiede solo Docker e python3.
#   tools/ci/keycloak-recaptcha-e2e.sh [immagine di Keycloak con il tema, predefinita nexus-keycloak:ci]
# Keycloak raggiunge il Google finto e il server di posta della prova su NEXUS_E2E_HOST (host.docker.internal). Con
# Docker Desktop su WSL quel nome porta a Windows: lì si usa l'IP di WSL, NEXUS_E2E_HOST=$(hostname -I | cut -d' ' -f1).
set -euo pipefail
cd "$(dirname "$0")/../.."

readonly IMAGE="${1:-nexus-keycloak:ci}"
readonly NAME=nexus-e2e-recaptcha
readonly PORT=18182 # mai la 8081 (tunnel del PO), le 18180 e 18181 delle altre prove né le porte del collaudo
readonly ADMIN_PASSWORD="$(od -An -N12 -tx1 /dev/urandom | tr -d ' \n')" # nuova a ogni prova
readonly BASE="http://localhost:$PORT"
readonly E2E_HOST="${NEXUS_E2E_HOST:-host.docker.internal}"

step() { printf '\n==> %s\n' "$*"; }
ok() { echo "OK: $*"; }
ko() {
  echo "::error::Prova di reCAPTCHA: $*"
  docker logs "$NAME" 2>&1 | tail -n 80 || true
  exit 1
}
cleanup() { docker rm -f -v "$NAME" >/dev/null 2>&1 || true; }
trap cleanup EXIT

# Keycloak con il realm di sviluppo e le variabili di reCAPTCHA; gli argomenti in più sono altre variabili
start() {
  cleanup
  docker run -d --name "$NAME" -p "127.0.0.1:$PORT:8080" --add-host=host.docker.internal:host-gateway \
    -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD="$ADMIN_PASSWORD" \
    -e NEXUS_RECAPTCHA_SITE_KEY=sito-e2e -e NEXUS_RECAPTCHA_SECRET_KEY=segreta-e2e \
    -e NEXUS_RECAPTCHA_VERIFY_URL="http://$E2E_HOST:8098/siteverify" "$@" \
    -v "$PWD/infra/keycloak:/opt/keycloak/data/import:ro" \
    "$IMAGE" start-dev --import-realm >/dev/null
}
wait_ready() {
  for _ in $(seq 1 80); do
    curl -fs -o /dev/null "$BASE/realms/nexus" && return 0
    [[ $(docker inspect -f '{{.State.Running}}' "$NAME" 2>/dev/null) == true ]] || return 1
    sleep 3
  done
  return 1
}
kcadm() { docker exec "$NAME" /opt/keycloak/bin/kcadm.sh "$@" --config /tmp/kc-e2e.config; }

step "Keycloak con le chiavi finte e la soglia predefinita"
start
wait_ready || ko "Keycloak non parte"
docker logs "$NAME" 2>&1 | grep -q "reCAPTCHA acceso nel realm nexus, soglia 0.40" \
  || ko "il log non dice che reCAPTCHA è acceso"
kcadm config credentials --server http://localhost:8080 --realm master --user admin --password "$ADMIN_PASSWORD" \
  >/dev/null
# la posta va al server SMTP finto della prova; il blocco dopo 5 tentativi come in produzione
kcadm update realms/nexus -s smtpServer.host="$E2E_HOST" -s smtpServer.port=2526 \
  -s smtpServer.from=noreply@nexus.local -s smtpServer.fromDisplayName=NEXUS \
  -s bruteForceProtected=true -s failureFactor=5 -s waitIncrementSeconds=60 -s maxFailureWaitSeconds=900
NEXUS_E2E_ADMIN_PASSWORD="$ADMIN_PASSWORD" python3 -I tools/ci/keycloak-recaptcha-e2e.py "$BASE" \
  || ko "scenari della spec"
# le righe dell'estensione (le altre sono gli eventi che Keycloak scrive già oggi, con lo username)
lines=$(docker logs "$NAME" 2>&1 | grep 'it.nexus.keycloak.recaptcha' || true)
grep -q 'rifiutato, punteggio 0.1 sotto la soglia 0.40' <<<"$lines" || ko "il log dell'estensione non dice i rifiuti"
if grep -qE 'segreta-e2e|punteggio-[0-9.]+-|tutor1|operatore\.cc|172\.|127\.0\.0\.1' <<<"$lines"; then
  ko "il log dell'estensione contiene la chiave segreta, un segno, uno username o un IP"
fi
ok "scenari della spec; nel log dell'estensione niente chiave, segni, username né IP"
# il rifiuto di «Password dimenticata» non va nel registro degli accessi (solo LOGIN e LOGIN_ERROR), ma nel log sì
docker logs "$NAME" 2>&1 | grep -q 'type="RESET_PASSWORD_ERROR".*error="recaptcha_rejected"' \
  || ko "il rifiuto di «Password dimenticata» non è nel log di Keycloak"
ok "rifiuto di «Password dimenticata» nel log di Keycloak"

step "Soglia cambiata sul server: 0,6"
start -e NEXUS_RECAPTCHA_THRESHOLD=0,6
wait_ready || ko "Keycloak non parte con la soglia 0,6"
NEXUS_E2E_ADMIN_PASSWORD="$ADMIN_PASSWORD" python3 -I tools/ci/keycloak-recaptcha-e2e.py "$BASE" soglia-0.6 \
  || ko "soglia 0,6"
ok "soglia 0,6"

step "Soglia non valida"
start -e NEXUS_RECAPTCHA_THRESHOLD=alta
if wait_ready; then
  ko "Keycloak parte con una soglia non valida"
fi
docker logs "$NAME" 2>&1 | grep -q "NEXUS_RECAPTCHA_THRESHOLD non è un numero: alta" \
  || ko "il log non spiega perché Keycloak non parte"
ok "con la soglia «alta» Keycloak non parte e il log dice perché"
echo
echo "Prova di reCAPTCHA riuscita."
