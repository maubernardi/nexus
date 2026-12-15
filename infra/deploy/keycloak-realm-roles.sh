#!/usr/bin/env bash
# NEXUS — una tantum, sul server già installato (US-1410): aggiunge al realm "nexus" i ruoli di NEXUS che mancano, con
# la loro descrizione. Il realm si importa solo al primo avvio di Keycloak: un ruolo nuovo nel file del realm
# (infra/deploy/keycloak/nexus-realm.json) non arriva da solo sul server. Il primo è il Supervisore.
# Non tocca i ruoli che ci sono già, gli utenti né i loro ruoli. Idempotente: si può rieseguire. Vale con qualunque
# versione di NEXUS: si può lanciare prima o dopo il deploy.
#   curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/<ref>/infra/deploy/keycloak-realm-roles.sh
#   sudo bash keycloak-realm-roles.sh
# Nessun segreto: usa la password della console già presente nel container Keycloak. Mostra solo nomi di ruoli e
# conteggi, nessun dato personale.
set -euo pipefail

# NEXUS_BASE solo per la prova della CI (tools/ci/keycloak-realm-roles-e2e.sh)
readonly BASE="${NEXUS_BASE:-/opt/nexus}"
readonly ENV_FILE="$BASE/.env"
readonly KCADM="/opt/keycloak/bin/kcadm.sh"
readonly KCCONFIG="/tmp/kcadm-nexus-ruoli.config"
# i ruoli di NEXUS con la descrizione, come nel realm di produzione (lo verifica KeycloakRealmRolesTest)
readonly ROLES=(
  "TUTOR=Tutor territoriale"
  "CALL_CENTER=Operatore Call Center"
  "ADMIN=Amministratore"
  "SUPERVISOR=Supervisore"
)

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

# i nomi dei ruoli del realm, uno per riga
realm_roles() {
  local out
  # prima tutta la risposta, poi il filtro: con pipefail, `kcadm … | grep` può fallire a caso per SIGPIPE
  out="$(kcadm get roles -r nexus --fields name --format csv --noquotes)"
  tr -d '\r' <<<"$out"
}

step "Accesso alla API di amministrazione di Keycloak"
compose exec -T keycloak bash -c "$KCADM config credentials --config $KCCONFIG --server http://localhost:8080 \
  --realm master --user admin --password \"\$KC_BOOTSTRAP_ADMIN_PASSWORD\" >/dev/null" \
  || fail "accesso come admin non riuscito: la password della console è ancora quella di KEYCLOAK_ADMIN_PASSWORD?"

step "Ruoli di NEXUS nel realm"
present="$(realm_roles)"
added=0
for entry in "${ROLES[@]}"; do
  name="${entry%%=*}"
  description="${entry#*=}"
  if grep -qx -- "$name" <<<"$present"; then
    echo "$name: c'è già"
  else
    kcadm create roles -r nexus -s "name=$name" -s "description=$description" >/dev/null \
      || fail "il ruolo $name non si è potuto aggiungere"
    echo "$name: aggiunto ($description)"
    added=$((added + 1))
  fi
done

step "Controllo"
present="$(realm_roles)"
for entry in "${ROLES[@]}"; do
  name="${entry%%=*}"
  grep -qx -- "$name" <<<"$present" || fail "il ruolo $name manca ancora nel realm"
done
echo "${#ROLES[@]} ruoli di NEXUS nel realm, $added aggiunti ora"

echo
if ((added > 0)); then
  echo "Fatto: da ora l'ADMIN può dare i ruoli aggiunti dalla pagina «Utenti» di NEXUS."
else
  echo "Nessun ruolo da aggiungere: il realm era già a posto."
fi
