#!/usr/bin/env bash
# US-1301: il precache del service worker non deve avere due voci con lo stesso indirizzo. Con revisioni diverse
# Workbox si ferma («add-to-cache-list-conflicting-entries») dentro sw.js, senza errori visibili: il service worker si
# attiva ma non salva né serve niente, e NEXUS senza rete mostra l'errore del browser (fino al 22/12 succedeva con
# manifest.webmanifest, preso sia dal plugin sia da globPatterns). Si lancia dopo `pnpm build`.
set -euo pipefail
cd "$(dirname "$0")/../../frontend"

sw=dist/sw.js
[[ -f $sw ]] || { echo "::error::$sw mancante: prima pnpm build"; exit 1; }
mapfile -t urls < <(grep -oE '"?url"?:"[^"]+"' "$sw" | sed -E 's/^"?url"?:"//; s/"$//')
((${#urls[@]} > 0)) || { echo "::error file=frontend/$sw::voci del precache non trovate"; exit 1; }
printf '%s\n' "${urls[@]}" | grep -qx 'index.html' \
  || { echo "::error file=frontend/$sw::index.html non è nel precache"; exit 1; }
dup=$(printf '%s\n' "${urls[@]}" | sort | uniq -d)
if [[ -n $dup ]]; then
  echo "::error file=frontend/$sw::voci doppie nel precache: $(echo "$dup" | paste -sd ' ')"; exit 1
fi
echo "Precache: ${#urls[@]} voci, nessuna doppia"
