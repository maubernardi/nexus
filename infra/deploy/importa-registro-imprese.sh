#!/usr/bin/env bash
# NEXUS — partita IVA dal Registro Imprese (US-516), sul server. Si può ripetere: ogni volta con la cartella di TUTTI i
# file CSV scaricati dal portale fino a quel momento, non solo i nuovi.
#   curl -fsSLO https://raw.githubusercontent.com/maubernardi/nexus/<commit>/infra/deploy/importa-registro-imprese.sh
#   sudo bash importa-registro-imprese.sh
# Prima (README, «Partita IVA dal Registro Imprese»): il deploy di un commit con US-516 (V72) e i file CSV in
# /opt/nexus/import/registro-imprese.
# Passi; si ferma al primo errore e chiede conferma prima di toccare i dati:
#   1. controlli;
#   2. backup su IONOS: è il punto a cui tornare;
#   3. importazione in un'istanza a parte del backend, con la cartella in sola lettura: trascrive le partite IVA sicure
#      e propone le altre, in una sola transazione. Il sito resta acceso.
# Nel terminale vanno solo numeri: nessun nome di azienda, partita IVA o indirizzo.
set -euo pipefail

readonly BASE="/opt/nexus"
readonly ENV_FILE="$BASE/.env"
readonly IMPORT_DIR="$BASE/import"
readonly REGISTRY_DIR="$IMPORT_DIR/registro-imprese"
readonly REPORT="$IMPORT_DIR/registro-imprese-resoconto.txt"
readonly IMPORT_LOG="$IMPORT_DIR/registro-imprese.log"

step() { printf '\n\033[1m==> %s\033[0m\n' "$*"; }
fail() { echo "ERRORE: $*" >&2; exit 1; }
confirm() {
  local answer
  read -rp "$1 Scrivi SI per continuare: " answer
  [[ $answer == SI ]] || fail "interrotto da te, prima di questo passo"
}

[[ $EUID -eq 0 ]] || fail "eseguire con sudo"
[[ -f $ENV_FILE ]] || fail "$ENV_FILE non trovato"
release="$(readlink -f "$BASE/current" 2>/dev/null || true)"
[[ -n $release && -f $release/compose.yaml ]] || fail "nessuna release in esecuzione in $BASE/current"

compose() {
  docker compose --project-directory "$release" -f "$release/compose.yaml" --env-file "$ENV_FILE" \
    --env-file "$release/release.env" "$@"
}

step "1. Controlli"
[[ -d $REGISTRY_DIR ]] || fail "manca la cartella dei file: $REGISTRY_DIR (README: scp della cartella)"
files=$(find "$REGISTRY_DIR" -maxdepth 1 -type f -iname '*.csv' | wc -l)
((files > 0)) || fail "nessun file CSV in $REGISTRY_DIR"
compose exec -T backend true 2>/dev/null || fail "il backend non è in esecuzione"
columns=$(compose exec -T postgres psql -X -tA -U nexus_owner -d nexus -c "SELECT count(*) FROM
  information_schema.columns WHERE table_schema = 'nexus' AND table_name = 'company' AND column_name =
  'registry_outcome'") || fail "lettura del database non riuscita"
[[ $columns == 1 ]] || fail "il database non ha i dati del Registro (V72): fai prima il deploy di US-516"
echo "Release $(basename "$release"); $files file CSV in $REGISTRY_DIR"

step "2. Backup su IONOS (il punto a cui tornare)"
compose exec -T backup nexus-backup backup || fail "backup non riuscito: niente è cambiato"
compose exec -T backup nexus-backup stato | grep -E "^Ultimo backup riuscito|^Blocco"

echo
echo "Da qui le aziende senza partita IVA cambiano: quelle con un abbinamento esatto ricevono la partita IVA del"
echo "Registro Imprese, le altre possono avere una proposta da valutare. Le partite IVA già inserite non cambiano."
confirm "Procedo con l'importazione?"

step "3. Importazione dal Registro Imprese (US-516)"
# il log resta accanto alla cartella, leggibile solo con sudo: ha solo conteggi, ma non deve finire altrove
# -T: senza terminale il log non ha i colori, e le righe si leggono con grep
if ! compose run -T --rm --no-deps --user "$(stat -c %u:%g "$IMPORT_DIR")" -v "$IMPORT_DIR:/import" \
  -v "$REGISTRY_DIR:/registro-imprese:ro" -e PROFILES_ACTIVE=keycloak,registry-import \
  -e NEXUS_REGISTRY_IMPORT_DIR=/registro-imprese \
  -e NEXUS_REGISTRY_IMPORT_REPORT=/import/registro-imprese-resoconto.txt backend >"$IMPORT_LOG" 2>&1; then
  grep -E "Importazione (non eseguita|fallita)" "$IMPORT_LOG" | sed 's/^.* : //' >&2 || tail -n 30 "$IMPORT_LOG" >&2
  fail "importazione non riuscita, nessun dato scritto (log in $IMPORT_LOG). Si può rilanciare"
fi
grep -E "Importazione dal Registro Imprese" "$IMPORT_LOG" | sed 's/^.* : //'
echo "Resoconto: $REPORT"

echo
echo "Fatto. Le aziende da valutare si trovano nell'elenco delle aziende con «Solo le aziende da valutare»."
echo "Se qualcosa non torna: ripristina il backup del passo 2 (README, «Backup del database», ripristino sul server)."
