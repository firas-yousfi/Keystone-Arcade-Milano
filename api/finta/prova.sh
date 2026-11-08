#!/usr/bin/env bash
# Prova l'API finta dentro Docker, su Linux con Node 24: lo stesso ambiente del servizio su Azure.
#
# Copia api/finta/ (senza node_modules) e api/specifica/ dentro il contenitore, fa "npm ci" da
# package-lock.json e lancia prova.mjs. Sul computer non si installa niente e node_modules di Windows
# non si tocca: il contenitore lavora su una copia e sparisce alla fine.
#
# Uso: bash prova.sh            (la prova normale)
#      bash prova.sh --difetti  (rimette i difetti e controlla che la prova se ne accorga)
set -euo pipefail
cd "$(dirname "$0")"
export MSYS_NO_PATHCONV=1   # Git Bash su Windows non deve riscrivere i percorsi dentro i comandi docker

IMMAGINE_NODE="node:24"

# Si monta api/ in sola lettura (non solo api/finta) perché la prova legge la specifica in api/specifica/.
docker run --rm -v "$(cd .. && (pwd -W 2>/dev/null || pwd)):/sorgente:ro" "$IMMAGINE_NODE" sh -c '
  set -e
  mkdir -p /lavoro/api
  cp -r /sorgente/finta /sorgente/specifica /lavoro/api/
  rm -rf /lavoro/api/finta/node_modules
  cd /lavoro/api/finta
  echo "Node $(node --version) su $(uname -s)"
  npm ci --no-audit --no-fund
  node prova.mjs "$@"
' sh "$@"
