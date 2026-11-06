#!/usr/bin/env bash
# Ricrea il database da zero due volte e confronta lo schema (pg_dump --schema-only).
# Deve risultare identico (le righe \restrict casuali di pg_dump si ignorano).
# Dopo ogni ricreazione controlla anche che accesso.ruolo abbia le quattro righe di V008:
# pg_dump --schema-only non le vede.
set -euo pipefail
cd "$(dirname "$0")/.."
set -a; . ./.env; set +a
tmp="$(mktemp -d)"
for giro in 1 2; do
  bash da-zero.sh
  docker compose exec -T db pg_dump --schema-only -U "$DB_AMMINISTRATORE" -d "$DB_NOME" \
    | grep -v -E '^\\(un)?restrict ' > "$tmp/schema$giro.sql"
  ruoli="$(docker compose exec -T db psql -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -tAc 'select count(*) from accesso.ruolo' | tr -d '[:space:]')"
  [ "$ruoli" = "4" ] || { echo "ERRORE: accesso.ruolo ha '$ruoli' righe invece di 4 (giro $giro)" >&2; exit 1; }
  echo "giro $giro: accesso.ruolo ha $ruoli righe"
done
if diff -u "$tmp/schema1.sql" "$tmp/schema2.sql"; then
  echo "ok: lo schema è identico"
else
  echo "ERRORE: gli schemi sono diversi" >&2; exit 1
fi
