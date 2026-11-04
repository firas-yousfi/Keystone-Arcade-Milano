#!/usr/bin/env bash
# Butta giù il database (e i suoi dati) e lo ricrea con le migrazioni.
set -euo pipefail
cd "$(dirname "$0")"
docker compose down -v
docker compose up -d --wait
bash applica.sh
