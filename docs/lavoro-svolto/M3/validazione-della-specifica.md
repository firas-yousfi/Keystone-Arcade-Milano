# M3 - T4 · Validazione della specifica con uno strumento

Autore: Firas Yousfi (BID) · scritta l'8/11/2026 · ramo `m1-t11-raccolta-m1`

Completa `docs/lavoro-svolto/M3/specifica-openapi-2-0-12-operazioni.md`, che non si riscrive. «Fatto quando» di M3 - T4 chiede che lo strumento di validazione non segnali errori; quel documento dice che la validazione con uno strumento Swagger/OpenAPI non era stata fatta (c'era solo il controllo del JSON). Questa nota la chiude per la versione **1.1.0** del contratto.

## Cosa ho fatto

- Ho validato `api/specifica/arcade-openapi-2.0.json` con openapi-generator-cli, versione 7.21.0, comando `validate`, dentro Docker (immagine `openapitools/openapi-generator-cli:v7.21.0`, 446 MB): sul computer non si è installato niente. Esito: «No validation issues detected.»
- Ho scritto `api/specifica/valida.sh`, che lancia lo stesso controllo e finisce con 0 solo se lo strumento dice quella frase, e una sezione nel `LEGGIMI.md` della cartella.

## Come l'ho provato

- **Rimetti il difetto.** Su una copia ho tolto il parametro di percorso della firma del contratto: lo strumento dà **1 errore** («Declared path parameter id_contratto needs to be defined as a path parameter») e `valida.sh` finisce con 1.
- **Un limite dello strumento.** Su un'altra copia ho rotto un riferimento `$ref` (una definizione che non esiste): lo strumento non dà nessun errore, solo l'avviso «Unused model» e uscita 0. Per questo `valida.sh` non si fida dell'uscita e pretende la frase «No validation issues detected.»: con il riferimento rotto finisce con 1.
- Il controllo dei riferimenti e delle definizioni inutilizzate lo fa già lo strumento di M3 - T5 (fuori dal repository); i due controlli si completano.

## Cosa ho deciso

- Lo strumento è openapi-generator-cli e non un altro perché ha un comando solo, `validate`, e un'immagine ufficiale con versione fissata; la sua documentazione dice che si usa come `validate -i <file>`.
- La versione dell'immagine è fissata (`v7.21.0`): un controllo che cambia da solo con le versioni non si può ripetere.

## Cosa resta aperto

- **Non è l'importazione nel connector.** Lo strumento valida il file; che il connector lo importi senza lamentarsi lo prova Andrea Comin in M3 - T7. Finché non c'è quella prova, nessuno scrive che il connector «può importare» la specifica.
- Ogni volta che si cambia la versione del contratto (regola del 6/11) si rilancia `bash api/specifica/valida.sh`.
