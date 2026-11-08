#!/usr/bin/env bash
# Costruisce il pacchetto dell'API finta e lo pubblica su Azure App Service (Linux). Tutto gira dentro
# Docker: sul computer non si installa né l'Azure CLI né niente altro.
#
# Uso (dalla cartella api/finta/):
#   bash pubblica.sh pacchetto                      costruisce dist/finta.zip (non tocca Azure)
#   bash pubblica.sh accedi [<directory>]           accesso ad Azure con un codice da scrivere nel browser
#   bash pubblica.sh pubblica <gruppo> <app> [<sottoscrizione>]
#                                                   imposta l'app e carica dist/finta.zip
#   bash pubblica.sh esci                           chiude l'accesso e cancella il volume con il token
#
# Le credenziali di Azure le scrivi tu nel browser: lo script non le vede e non le salva in nessun file
# del repository. Il token resta nel volume di Docker «arcade-azure», che «esci» cancella.
set -euo pipefail
cd "$(dirname "$0")"
export MSYS_NO_PATHCONV=1   # Git Bash su Windows non deve riscrivere i percorsi dentro i comandi docker

IMMAGINE_NODE="node:24"                     # lo stesso Node del servizio (stack «Node 24 LTS»)
IMMAGINE_AZURE="mcr.microsoft.com/azure-cli"
VOLUME_AZURE="arcade-azure"
percorso_docker() { (cd "$1" && (pwd -W 2>/dev/null || pwd)); }
API="$(percorso_docker ..)"                 # api/, perché serve anche api/specifica/
DIST="$(mkdir -p dist && percorso_docker dist)"

az() { docker run --rm -v "$VOLUME_AZURE:/root/.azure" "$@"; }

case "${1:-}" in
  pacchetto)
    # Il pacchetto ha già node_modules dentro, costruito su Linux con "npm ci" dal package-lock.json:
    # lo zip di App Service non compila niente da solo. Dentro c'è anche una copia della specifica
    # (specifica/), perché su Azure api/specifica/ non c'è; la copia nasce qui e non si salva nel repository.
    docker run --rm -i -v "$API:/sorgente:ro" -v "$DIST:/uscita" "$IMMAGINE_NODE" sh -c '
      set -e
      mkdir -p /pacchetto/specifica
      cp /sorgente/finta/package.json /sorgente/finta/package-lock.json /sorgente/finta/avvia.mjs /pacchetto/
      cp /sorgente/specifica/arcade-openapi-2.0.json /pacchetto/specifica/
      cd /pacchetto
      npm ci --no-audit --no-fund
      rm -f /uscita/finta.zip
      python3 -
    ' <<'PYTHON'
import os, zipfile
# Python scrive i percorsi con la barra «/», come vuole Linux.
with zipfile.ZipFile('/uscita/finta.zip', 'w', zipfile.ZIP_DEFLATED) as zip_:
    for radice in ['package.json', 'package-lock.json', 'avvia.mjs', 'specifica', 'node_modules']:
        if os.path.isdir(radice):
            for cartella, _, file_ in os.walk(radice):
                for nome in file_:
                    zip_.write(os.path.join(cartella, nome))
        else:
            zip_.write(radice)
PYTHON
    echo "Pacchetto pronto: dist/finta.zip ($(du -h dist/finta.zip | cut -f1))"
    ;;

  accedi)
    # Con un account ospite (invitato nella directory di un'altra persona) serve l'ID o il dominio
    # della directory: lo trovi nel portale, in Microsoft Entra ID, «Panoramica», «ID tenant».
    if [ -n "${2:-}" ]; then
      az "$IMMAGINE_AZURE" az login --use-device-code --tenant "$2"
    else
      az "$IMMAGINE_AZURE" az login --use-device-code
    fi
    az "$IMMAGINE_AZURE" az account list --query "[].{sottoscrizione:name, id:id, directory:tenantId}" -o table
    ;;

  pubblica)
    GRUPPO="${2:?Manca il gruppo di risorse: bash pubblica.sh pubblica <gruppo> <app>}"
    APP="${3:?Manca il nome della app web (quello prima di .azurewebsites.net)}"
    [ -f dist/finta.zip ] || { echo "Manca dist/finta.zip: lancia prima «bash pubblica.sh pacchetto»." >&2; exit 1; }
    if [ -n "${4:-}" ]; then az "$IMMAGINE_AZURE" az account set --subscription "$4"; fi
    echo "1/3 Comando di avvio: node avvia.mjs"
    az "$IMMAGINE_AZURE" az webapp config set --resource-group "$GRUPPO" --name "$APP" --startup-file "node avvia.mjs" --query "appCommandLine" -o tsv
    echo "2/3 Solo HTTPS (chi chiama in http viene mandato su https)"
    az "$IMMAGINE_AZURE" az webapp update --resource-group "$GRUPPO" --name "$APP" --https-only true --query "httpsOnly" -o tsv
    echo "3/3 Carico dist/finta.zip"
    az -v "$DIST:/uscita:ro" "$IMMAGINE_AZURE" az webapp deploy --resource-group "$GRUPPO" --name "$APP" --src-path /uscita/finta.zip --type zip
    echo
    echo "Fatto. La prima chiamata dopo la pubblicazione può metterci un minuto. Poi, da api/finta/:"
    echo "  node prova.mjs https://$APP.azurewebsites.net"
    ;;

  esci)
    az "$IMMAGINE_AZURE" az logout || true
    docker volume rm "$VOLUME_AZURE" >/dev/null && echo "Accesso chiuso e volume $VOLUME_AZURE cancellato."
    ;;

  *)
    sed -n '2,/^set -euo/{/^#/p}' "$0" | sed 's/^# \{0,1\}//'
    exit 1
    ;;
esac
