#!/usr/bin/env bash
# Applica le migrazioni di db/migrazioni/ in ordine, ognuna in una sola transazione.
# Uso: bash applica.sh            (tutte le migrazioni)
#      bash applica.sh file.sql…  (solo i file indicati)
# Per provare senza Docker: ARCADE_PSQL="psql -h /tmp/pgsock -p 55416 -U postgres -d arcade"
set -euo pipefail
cd "$(dirname "$0")"

[ -f .env ] || { echo "Manca db/.env: copia .env.example e cambia le password." >&2; exit 1; }
set -a; . ./.env; set +a
for v in DB_NOME DB_AMMINISTRATORE DB_PASSWORD_ANALISI DB_PASSWORD_API; do
  [ -n "${!v:-}" ] || { echo "Manca $v in db/.env" >&2; exit 1; }
done

if [ $# -gt 0 ]; then files=("$@"); else files=(migrazioni/V*.sql); fi

for f in "${files[@]}"; do
  echo "Applico $f"
  if [ -n "${ARCADE_PSQL:-}" ]; then
    $ARCADE_PSQL -v ON_ERROR_STOP=1 --single-transaction -q -f "$f"
  else
    docker compose exec -T -e DB_PASSWORD_ANALISI -e DB_PASSWORD_API db \
      psql -v ON_ERROR_STOP=1 --single-transaction -q \
      -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < "$f"
  fi
done
echo "Fatto."
