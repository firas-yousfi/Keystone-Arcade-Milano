#!/usr/bin/env bash
# Lancia i test dell'API (./mvnw test) dentro Docker: sul computer non servono Java né Maven.
#
# Cosa fa: accende il database di db/ (se è spento), crea un database di prova arcade_test con tutte le
# migrazioni di db/migrazioni/ (V001 e seguenti), lancia i test con le chiavi dell'API e dei varchi casuali (non c'è
# nessuna chiave nel repository) e alla fine cancella arcade_test. Il database vero (arcade) non si tocca.
#
# Uso: bash prova.sh            (tutti i test)
#      bash prova.sh -Dtest=ListinoTest   (argomenti in più per Maven)
set -euo pipefail
cd "$(dirname "$0")"
export MSYS_NO_PATHCONV=1   # Git Bash su Windows non deve riscrivere i percorsi dentro i comandi docker

[ -f ../../db/.env ] || { echo "Manca db/.env: copia db/.env.example e cambia le password (vedi db/LEGGIMI.md)." >&2; exit 1; }
set -a; . ../../db/.env; set +a

IMMAGINE_JAVA="eclipse-temurin:25-jdk"
BASE_DI_PROVA="arcade_test"

( cd ../../db && docker compose up -d --wait )
RETE="$(docker inspect arcade-db --format '{{range $nome, $_ := .NetworkSettings.Networks}}{{$nome}}{{end}}')"

psql_admin() {
  ( cd ../../db && docker compose exec -T -e DB_PASSWORD_ANALISI -e DB_PASSWORD_API db \
      psql -v ON_ERROR_STOP=1 -q -U "$DB_AMMINISTRATORE" "$@" )
}
cancella_base_di_prova() { psql_admin -d "$DB_NOME" -c "DROP DATABASE IF EXISTS $BASE_DI_PROVA WITH (FORCE)" >/dev/null; }
trap cancella_base_di_prova EXIT

cancella_base_di_prova
psql_admin -d "$DB_NOME" -c "CREATE DATABASE $BASE_DI_PROVA" >/dev/null
for migrazione in ../../db/migrazioni/V*.sql; do
  echo "Applico $(basename "$migrazione") a $BASE_DI_PROVA"
  psql_admin --single-transaction -d "$BASE_DI_PROVA" -f - < "$migrazione"
done

# I valori passano per l'ambiente (-e NOME senza valore) e non sulla riga di comando.
export ARCADE_DB_URL="jdbc:postgresql://db:5432/$BASE_DI_PROVA"
export ARCADE_DB_UTENTE="ruolo_api"
export ARCADE_DB_PASSWORD="$DB_PASSWORD_API"
export ARCADE_CHIAVE_API="$(head -c 24 /dev/urandom | od -An -tx1 | tr -d ' \n')"
export ARCADE_CHIAVE_VARCHI="$(head -c 24 /dev/urandom | od -An -tx1 | tr -d ' \n')"
export ARCADE_TEST_ADMIN_URL="$ARCADE_DB_URL"
export ARCADE_TEST_ADMIN_UTENTE="$DB_AMMINISTRATORE"
export ARCADE_TEST_ADMIN_PASSWORD="$DB_PASSWORD_AMMINISTRATORE"

# Si monta api/ (non solo api/arcade) perché i test leggono la specifica in api/specifica/.
# caricamento/tornelli/ si monta in sola lettura: le regole dei tornelli dell'API sono quelle dell'adattatore.
# arcade-m2 è un volume di Docker con le librerie scaricate: si cancella con `docker volume rm arcade-m2`.
docker run --rm --network "$RETE" \
  -v "$(cd .. && (pwd -W 2>/dev/null || pwd)):/lavoro/api" -v arcade-m2:/root/.m2 -w /lavoro/api/arcade \
  -v "$(cd ../../caricamento/tornelli && (pwd -W 2>/dev/null || pwd)):/lavoro/caricamento/tornelli:ro" \
  -e ARCADE_DB_URL -e ARCADE_DB_UTENTE -e ARCADE_DB_PASSWORD -e ARCADE_CHIAVE_API -e ARCADE_CHIAVE_VARCHI \
  -e ARCADE_TEST_ADMIN_URL -e ARCADE_TEST_ADMIN_UTENTE -e ARCADE_TEST_ADMIN_PASSWORD \
  "$IMMAGINE_JAVA" ./mvnw -B test "$@"
