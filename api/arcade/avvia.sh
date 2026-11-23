#!/usr/bin/env bash
# Avvia l'API in Docker sul database di sviluppo (arcade) di db/, su http://localhost:8080 (solo da questo computer).
# Serve Docker e db/.env; sul computer non servono Java né Maven. Si ferma con Ctrl+C.
#
# La chiave dell'API la prende da ARCADE_CHIAVE_API e quella dei varchi da ARCADE_CHIAVE_VARCHI se le hai esportate;
# se no ne inventa una e la scrive qui. Per usare un altro database: ARCADE_DB_BASE=nome bash avvia.sh
set -euo pipefail
cd "$(dirname "$0")"
export MSYS_NO_PATHCONV=1   # Git Bash su Windows non deve riscrivere i percorsi dentro i comandi docker

[ -f ../../db/.env ] || { echo "Manca db/.env: copia db/.env.example e cambia le password (vedi db/LEGGIMI.md)." >&2; exit 1; }
set -a; . ../../db/.env; set +a

( cd ../../db && docker compose up -d --wait )
RETE="$(docker inspect arcade-db --format '{{range $nome, $_ := .NetworkSettings.Networks}}{{$nome}}{{end}}')"

if [ -z "${ARCADE_CHIAVE_API:-}" ]; then
  ARCADE_CHIAVE_API="$(head -c 24 /dev/urandom | od -An -tx1 | tr -d ' \n')"
  echo "Chiave di questa esecuzione (header X-Api-Key): $ARCADE_CHIAVE_API"
fi
export ARCADE_CHIAVE_API
if [ -z "${ARCADE_CHIAVE_VARCHI:-}" ]; then
  ARCADE_CHIAVE_VARCHI="$(head -c 24 /dev/urandom | od -An -tx1 | tr -d ' \n')"
  echo "Chiave dei varchi di questa esecuzione (X-Api-Key di POST /api/ingressi): $ARCADE_CHIAVE_VARCHI"
fi
export ARCADE_CHIAVE_VARCHI
export ARCADE_DB_URL="jdbc:postgresql://db:5432/${ARCADE_DB_BASE:-$DB_NOME}"
export ARCADE_DB_UTENTE="ruolo_api"
export ARCADE_DB_PASSWORD="$DB_PASSWORD_API"

# caricamento/tornelli/sql si monta in sola lettura: le regole dei tornelli dell'API sono quelle dell'adattatore.
# arcade-m2 è un volume di Docker con le librerie scaricate: si cancella con `docker volume rm arcade-m2`.
exec docker run --rm --name arcade-api --network "$RETE" -p 127.0.0.1:8080:8080 \
  -v "$(pwd -W 2>/dev/null || pwd):/lavoro/api/arcade" -v arcade-m2:/root/.m2 -w /lavoro/api/arcade \
  -v "$(cd ../../caricamento/tornelli/sql && (pwd -W 2>/dev/null || pwd)):/lavoro/caricamento/tornelli/sql:ro" \
  -e ARCADE_DB_URL -e ARCADE_DB_UTENTE -e ARCADE_DB_PASSWORD -e ARCADE_CHIAVE_API -e ARCADE_CHIAVE_VARCHI \
  -e ARCADE_COOKIE_SICURO -e ARCADE_PASSWORD_COSTO -e ARCADE_SESSIONE_DURATA \
  -e ARCADE_FINESTRA_DOPPIE_SECONDI -e ARCADE_CAPIENZE_PROVVISORIE \
  eclipse-temurin:25-jdk ./mvnw -B spring-boot:run
