#!/usr/bin/env bash
# NEXUS — una tantum, sul server già installato (US-1316, US-1318): permette alle pagine di Keycloak del realm "nexus"
# il riquadro invisibile di reCAPTCHA, servito da https://www.recaptcha.net. Ammette anche https://www.google.com, da
# cui lo caricano le versioni di NEXUS prima di US-1318: così si lancia PRIMA del deploy di US-1318 e si può tornare
# indietro. Al contrario, il riquadro bloccato fa rifiutare ogni accesso. Il realm si importa solo al primo avvio di
# Keycloak: la Content-Security-Policy nuova del file del realm (infra/deploy/keycloak/nexus-realm.json) non arriva da
# sola sul server. Cambia solo la direttiva frame-src; le altre intestazioni di sicurezza restano come sono.
# Idempotente: si può rieseguire. Vale con qualunque versione di NEXUS: senza le chiavi di reCAPTCHA nessuna pagina
# carica il riquadro.
#   curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/<ref>/infra/deploy/keycloak-recaptcha-csp.sh
#   sudo bash keycloak-recaptcha-csp.sh
# Nessun segreto: usa la password della console già presente nel container Keycloak. Mostra solo la policy.
set -euo pipefail
# NEXUS_BASE solo per la prova della CI (tools/ci/keycloak-recaptcha-csp-e2e.sh)
readonly BASE="${NEXUS_BASE:-/opt/nexus}"
readonly ENV_FILE="$BASE/.env"
readonly KCADM="/opt/keycloak/bin/kcadm.sh"
readonly KCCONFIG="/tmp/kcadm-nexus-csp.config"
# la policy del realm di produzione (lo verifica KeycloakRealmCspTest), cioè quella di Keycloak con i due
# indirizzi di Google in frame-src
readonly CSP="frame-src 'self' https://www.recaptcha.net https://www.google.com; frame-ancestors 'self'; object-src 'none';"

step() { printf '\n\033[1m==> %s\033[0m\n' "$*"; }
fail() { echo "ERRORE: $*" >&2; exit 1; }

[[ $EUID -eq 0 || -n ${NEXUS_BASE:-} ]] || fail "eseguire con sudo"
[[ -f $ENV_FILE ]] || fail "$ENV_FILE non trovato"
release="$(readlink -f "$BASE/current" 2>/dev/null || true)"
[[ -n $release && -f $release/compose.yaml ]] || fail "nessuna release in esecuzione in $BASE/current"

compose() {
  docker compose --project-directory "$release" -f "$release/compose.yaml" --env-file "$ENV_FILE" \
    --env-file "$release/release.env" "$@"
}
kcadm() { compose exec -T keycloak "$KCADM" "$@" --config "$KCCONFIG"; }
trap 'compose exec -T keycloak rm -f "$KCCONFIG" >/dev/null 2>&1 || true' EXIT

# la Content-Security-Policy del realm, come la manda Keycloak
realm_csp() {
  local out
  out="$(kcadm get realms/nexus)"
  python3 -I -c '
import json, sys
print(json.load(sys.stdin).get("browserSecurityHeaders", {}).get("contentSecurityPolicy", ""))' <<<"$out"
}

step "Accesso alla API di amministrazione di Keycloak"
compose exec -T keycloak bash -c "$KCADM config credentials --config $KCCONFIG --server http://localhost:8080 \
  --realm master --user admin --password \"\$KC_BOOTSTRAP_ADMIN_PASSWORD\" >/dev/null" \
  || fail "accesso come admin non riuscito: la password della console è ancora quella di KEYCLOAK_ADMIN_PASSWORD?"

step "Content-Security-Policy delle pagine di Keycloak"
before="$(realm_csp)"
echo "Prima: $before"
if [[ $before == "$CSP" ]]; then
  echo
  echo "Niente da cambiare: la policy permette già il riquadro di reCAPTCHA."
  exit 0
fi
kcadm update realms/nexus -s "browserSecurityHeaders.contentSecurityPolicy=$CSP" \
  || fail "la policy non si è potuta cambiare"
after="$(realm_csp)"
[[ $after == "$CSP" ]] || fail "dopo la modifica la policy è «$after»"
echo "Dopo:  $after"
echo
echo "Fatto: con le chiavi nel .env, le pagine di accesso e «Password dimenticata» possono usare reCAPTCHA."
