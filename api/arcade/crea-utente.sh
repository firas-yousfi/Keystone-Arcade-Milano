#!/usr/bin/env bash
# Crea un utente con la password per il login web nel database di sviluppo, con una password temporanea. Il primo
# amministratore si crea così: poi gli altri utenti si aggiungono dalla pagina Gestione.
#
# Uso: bash crea-utente.sh <email> "<nome>" amministratore|commerciale|staff
#      bash crea-utente.sh <email> "<nome>" espositore <id_espositore>
#
# La password temporanea si inventa qui, si scrive una volta sola sul terminale e nel database va solo come impronta
# bcrypt. L'utente la deve cambiare al primo accesso (deve_cambiare_password). Amministratore e commerciale entrano
# anche dal connector con la chiave, senza usare la password.
#
# Con ARCADE_PASSWORD_UTENTE=... la password iniziale è quella scelta invece di una casuale (per la demo).
# Serve Docker acceso, db/.env e che sia già girato almeno una volta `bash prova.sh` o `bash avvia.sh` (che scaricano
# le librerie nel volume arcade-m2). Per usare un altro database: ARCADE_DB_BASE=nome bash crea-utente.sh ...
# Gli utenti di prova usano indirizzi finti come staff@esempio.test: mai email vere.
set -euo pipefail
cd "$(dirname "$0")"
export MSYS_NO_PATHCONV=1   # Git Bash su Windows non deve riscrivere i percorsi dentro i comandi docker

uso() { echo "Uso: bash crea-utente.sh <email> \"<nome>\" amministratore|commerciale|staff   oppure   ... espositore <id_espositore>" >&2; exit 1; }
[ $# -ge 3 ] || uso
email="$1"; nome="$2"; ruolo="$3"; id_espositore="${4:-}"
case "$ruolo" in
  amministratore|commerciale|staff) [ -z "$id_espositore" ] || { echo "Solo un espositore ha un id_espositore." >&2; exit 1; } ;;
  espositore) [ -n "$id_espositore" ] || { echo "Un espositore ha bisogno del suo id_espositore (per esempio ESP001)." >&2; exit 1; } ;;
  *) echo "Il ruolo deve essere amministratore, commerciale, staff o espositore." >&2; exit 1 ;;
esac

[ -f ../../db/.env ] || { echo "Manca db/.env: copia db/.env.example e cambia le password (vedi db/LEGGIMI.md)." >&2; exit 1; }
set -a; . ../../db/.env; set +a
BASE="${ARCADE_DB_BASE:-$DB_NOME}"
COSTO="${ARCADE_PASSWORD_COSTO:-12}"

( cd ../../db && docker compose up -d --wait )

# La password temporanea: 20 caratteri casuali, oppure quella in ARCADE_PASSWORD_UTENTE (per i dati di demo, con valori
# finti: mai una password vera nel repository).
password="${ARCADE_PASSWORD_UTENTE:-Tmp-$(head -c 24 /dev/urandom | od -An -tx1 | tr -d ' \n' | head -c 20)}"

# L'impronta bcrypt si calcola con la libreria di Spring Security già scaricata, in un contenitore: sul computer non
# si installa niente. La password passa dall'input, non dalla riga di comando.
impronta="$(printf '%s\n' "$password" | docker run --rm -i -v "$PWD/strumenti:/strumenti:ro" -v arcade-m2:/root/.m2 \
  eclipse-temurin:25-jdk sh -c '
    crypto=$(find /root/.m2/repository/org/springframework/security/spring-security-crypto -name "spring-security-crypto-*.jar" 2>/dev/null | grep -v sources | head -1)
    logging=$(find /root/.m2/repository/commons-logging/commons-logging -name "commons-logging-1.3*.jar" 2>/dev/null | head -1)
    [ -n "$crypto" ] && [ -n "$logging" ] || { echo "Mancano le librerie: lancia prima bash prova.sh" >&2; exit 1; }
    java -cp "$crypto:$logging" /strumenti/Impronta.java '"$COSTO")"

( cd ../../db && docker compose exec -T db psql -v ON_ERROR_STOP=1 -q -U "$DB_AMMINISTRATORE" -d "$BASE" \
    -v email="$email" -v nome="$nome" -v ruolo="$ruolo" -v espositore="$id_espositore" -v impronta="$impronta" ) <<'SQL'
INSERT INTO accesso.utente (email, nome, codice_ruolo, id_espositore, password_hash, deve_cambiare_password)
VALUES (lower(:'email'), :'nome', :'ruolo', NULLIF(:'espositore', ''), :'impronta', true);
SQL

echo "Creato $(echo "$email" | tr '[:upper:]' '[:lower:]') ($ruolo${id_espositore:+, $id_espositore}) nel database $BASE."
echo "Password temporanea (si vede solo adesso): $password"
echo "Al primo accesso va cambiata con POST /web/password."
