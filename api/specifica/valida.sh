#!/usr/bin/env bash
# Valida la specifica OpenAPI 2.0 con openapi-generator-cli, dentro Docker: sul computer non si installa niente.
# Uso, dalla cartella api/specifica:   bash valida.sh                      (valida arcade-openapi-2.0.json)
#                                      bash valida.sh percorso/altro.json  (valida un altro file)
# Finisce con 0 solo se lo strumento dice «No validation issues detected.»: un riferimento $ref rotto lo strumento
# lo segnala come semplice avviso («Unused model») e finirebbe comunque con 0, quindi l'uscita da sola non basta.
set -u

IMMAGINE="openapitools/openapi-generator-cli:v7.21.0"
FILE="${1:-$(dirname "$0")/arcade-openapi-2.0.json}"

if [ ! -f "$FILE" ]; then
  echo "ERRORE: il file $FILE non esiste." >&2
  exit 2
fi
if ! docker info > /dev/null 2>&1; then
  echo "ERRORE: Docker non risponde. Se è spento: docker desktop start" >&2
  exit 2
fi

CARTELLA="$(cd "$(dirname "$FILE")" && (pwd -W 2>/dev/null || pwd))"
NOME="$(basename "$FILE")"

USCITA="$(MSYS_NO_PATHCONV=1 docker run --rm -v "$CARTELLA:/spec:ro" "$IMMAGINE" validate -i "/spec/$NOME" --recommend 2>&1)"
echo "$USCITA"

if echo "$USCITA" | grep -q 'No validation issues detected.'; then
  echo "ok: la specifica è valida"
  exit 0
fi
echo "ERRORE: lo strumento ha trovato errori o avvisi: vedi sopra." >&2
exit 1
