#!/usr/bin/env bash
# NEXUS — azzeramento della pre-produzione (US-1313), sul server, una volta sola: dopo, i dati sono veri.
# Decisione del PO del 13/12: via i dati di prova; restano gli utenti (in NEXUS e in Keycloak), la configurazione, i
# cataloghi e le aziende del database attuale, riportate a dopo l'importazione.
#   curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/<commit>/infra/deploy/azzeramento-preproduzione.sh
#   curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/<commit>/infra/deploy/azzeramento-preproduzione.sql
#   sudo bash azzeramento-preproduzione.sh
# Prima (README, «Azzeramento della pre-produzione»): il deploy di un commit con US-1313 e la data concordata con chi
# usa la pre-produzione.
# Passi; si ferma al primo errore e chiede conferma prima di toccare i dati:
#   1. controlli;
#   2. backup su IONOS: è il punto a cui tornare;
#   3. ferma backend e sito: durante l'azzeramento nessuno lavora;
#   4. prova a vuoto: l'azzeramento in una transazione annullata, con i conteggi; poi la conferma;
#   5. azzeramento, in una sola transazione;
#   6. riavvio;
#   7. backup dopo l'azzeramento.
# Se si ferma tra il passo 3 e il 5 il database non è cambiato, e backend e sito ripartono da soli.
# Nel terminale vanno solo conteggi, numeri delle aziende e nomi dei cataloghi: nessun dato personale.
set -euo pipefail

# NEXUS_BASE solo per la prova della CI (tools/ci/azzeramento-preproduzione-e2e.sh)
readonly BASE="${NEXUS_BASE:-/opt/nexus}"
readonly ENV_FILE="$BASE/.env"
readonly DONE_FILE="$BASE/.azzeramento-preproduzione"
SQL="$(cd "$(dirname "$0")" && pwd)/azzeramento-preproduzione.sql"
readonly SQL

step() { printf '\n\033[1m==> %s\033[0m\n' "$*"; }
fail() { echo "ERRORE: $*" >&2; exit 1; }
# la risposta si legge dal canale 3 (il terminale): i comandi di docker non leggono l'input e non possono «mangiarla»
exec 3<&0 </dev/null
confirm() {
  local answer=""
  read -rp "$1 Scrivi SI per continuare: " answer <&3 || true
  [[ $answer == SI ]] || fail "interrotto da te: il database non è cambiato"
}

[[ $EUID -eq 0 || -n ${NEXUS_BASE:-} ]] || fail "eseguire con sudo"
[[ -f $ENV_FILE ]] || fail "$ENV_FILE non trovato"
[[ ! -f $DONE_FILE ]] || fail "l'azzeramento è già stato fatto il $(cat "$DONE_FILE"): da allora i dati sono veri"
release="$(readlink -f "$BASE/current" 2>/dev/null || true)"
[[ -n $release && -f $release/compose.yaml ]] || fail "nessuna release in esecuzione in $BASE/current"

compose() {
  docker compose --project-directory "$release" -f "$release/compose.yaml" --env-file "$ENV_FILE" \
    --env-file "$release/release.env" "$@"
}
# l'azzeramento: conferma=0 prova a vuoto (ROLLBACK), conferma=1 azzeramento (COMMIT)
reset_db() {
  compose exec -T postgres psql -X -v ON_ERROR_STOP=1 -v conferma="$1" -U nexus_owner -d nexus <"$SQL"
}

# passo in corso: se lo script si ferma dopo aver fermato il sito, lo riavvia o dice cosa fare
current_step=0
on_exit() {
  local rc=$?
  ((rc == 0 || current_step < 3)) && return
  echo >&2
  if ((current_step <= 5)); then
    echo "Il database non è cambiato (l'azzeramento è una transazione). Riavvio backend e sito." >&2
    compose up -d backend web >&2 || echo "Riavvio non riuscito: cd $release && sudo docker compose up -d" >&2
  else
    echo "L'azzeramento è fatto, ma il riavvio non è riuscito: guarda i log del backend e riavvia con" >&2
    echo "  cd $release && sudo docker compose --env-file $ENV_FILE --env-file release.env up -d" >&2
  fi
}
trap on_exit EXIT
step_n() { current_step=$1; step "$1. $2"; }

step_n 1 "Controlli"
[[ -f $SQL ]] || fail "manca azzeramento-preproduzione.sql accanto allo script (secondo curl del README)"
compose exec -T backend true 2>/dev/null || fail "il backend non è in esecuzione"
columns=$(compose exec -T postgres psql -X -tA -U nexus_owner -d nexus -c "SELECT count(*) FROM
  information_schema.columns WHERE table_schema = 'nexus' AND table_name = 'company' AND column_name =
  'registry_outcome'") || fail "lettura del database non riuscita"
[[ $columns == 1 ]] || fail "il database non ha i dati del Registro Imprese (V72): fai prima il deploy"
echo "Release $(basename "$release")"

step_n 2 "Backup su IONOS (il punto a cui tornare)"
compose exec -T backup nexus-backup backup || fail "backup non riuscito: niente è cambiato"
compose exec -T backup nexus-backup stato | grep -E "^Ultimo backup riuscito|^Blocco"

step_n 3 "Fermo il backend e il sito"
compose stop backend web

step_n 4 "Prova a vuoto (la transazione si annulla: niente cambia)"
reset_db 0 || fail "prova a vuoto non riuscita: il database non è cambiato"
echo
echo "Questi sono i numeri dell'azzeramento. Si tolgono i dati di prova; le aziende del database attuale tornano come"
echo "dopo l'importazione; restano utenti, configurazione e cataloghi. Dopo non si torna indietro, se non con il"
echo "backup del passo 2."
confirm "Procedo con l'azzeramento?"

step_n 5 "Azzeramento (una transazione: o tutto o niente)"
reset_db 1 || fail "azzeramento non riuscito: la transazione è annullata e il database è come prima"
date '+%d/%m/%Y %H:%M' >"$DONE_FILE"

step_n 6 "Riavvio"
compose up -d --wait --wait-timeout 420 || fail "backend o sito non ripartono"
echo "NEXUS è di nuovo in linea."

current_step=7
step "7. Backup dopo l'azzeramento"
compose exec -T backup nexus-backup backup || echo "ATTENZIONE: backup non riuscito, rilancialo dalle Actions"

echo
echo "Fatto. Gli utenti entrano come prima. Se il resoconto ha aziende «di nuovo da completare», rilancia"
echo "l'importazione dal Registro Imprese con la stessa cartella (README, «Partita IVA dal Registro Imprese»)."
