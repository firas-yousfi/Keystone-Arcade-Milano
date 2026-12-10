# M9 - T6 · Controlli di isolamento e minori rimasti

Autore: Alessio Bonina (BID), con l'assistente AI. Data: 9/12/2026. Ramo: `m9-t6-controlli-di-isolamento-e-minori-rimasti`.

Il documento chiude i controlli che la prova «dopo» di M8 (`docs/lavoro-svolto/M8/prova-dopo.md`) aveva lasciato non verificati. I quattro controlli sono fatti: tre il 9/12 e il quarto, la prelazione dall'app, il 10/12 con Babacar.

## Tabella dei controlli

| # | Controllo | Come | Atteso | Ottenuto | Esito |
|---|---|---|---|---|---|
| 1 | Sessione chiusa | Il 9/12, sull'API di Azure: accesso come `demo.espositore1` dal browser, poi «Esci», poi `GET /api/espositori/me/visite` | 401 | Dopo l'uscita: 401, risposta «Non autenticato: manca la chiave o l'utente.», 57 caratteri, nessun dato. Prima del login (sessione assente) stessa risposta | Superato |
| 2a | Contenuto delle risposte: espositore | Con la sessione di `demo.espositore1` aperta, `GET /api/espositori/me/visite` letta per intero (200, 1.635 caratteri) | Nessun nome, email o fascia d'età di persone | Campi: codice_stand, padiglione, mq, posizione, edizione, granularita, nessun_dato, totale, per_giorno (data, visite, ora_di_punta), per_ora (ora, visite). Cercati nel testo, anche nei valori: chiocciola, «nome», «cognome», «email», «eta», «fascia», «nascita»: nessuna corrispondenza | Superato |
| 2b | Contenuto delle risposte: `ruolo_analisi` | Il 9/12, connessione a Azure come `ruolo_analisi` in sola lettura: elenco delle colonne visibili nello schema `kpi` e lettura di tutte le 10 viste | Nessuna colonna e nessun valore con dati di singole persone | 10 viste (costo_per_contatto, parametro, picco_presenza, presenze_giornaliere, presenze_stimate, ricavo_per_mq, rinnovi, saturazione, stand_senza_dati, visitatori_unici), 2.552 righe in tutto. Nessuna colonna con nome, cognome, mail, età, fascia, nascita, telefono o codice fiscale, tranne `nome_padiglione` (è il nome di un padiglione, non di una persona). Nessuna chiocciola nei valori. 0 tabelle fuori da `kpi` leggibili negli schemi commerciale, portale e grezzo | Superato |
| 3 | `portale.html` da disconnesso | Il 9/12, apertura dell'indirizzo del portale senza sessione | Solo la schermata di accesso | Rimanda a `accedi.html`: solo email, password e il pulsante «Entra», nessun dato | Superato |
| 4 | Prelazione dall'app | Da fare con il ruolo Commerciale, dalla planimetria 2027: vendere a ESP9002 lo stand P1-Z91 (firmato nel 2026 da ESP9001) | Stand non selezionabile oppure rifiuto 409 «Stand in prelazione fino al 31/03/2027…» | Provato il 10/12 con Babacar: la vendita di P1-Z91 a ESP9002 nel 2027 è stata impedita dalla prelazione, come atteso. Il testo preciso della schermata non è stato annotato. L'API era già provata (M8 - T8: 409). Durante la prova è stato creato un preventivo di prova, già tolto | Superato |

## Cosa ho fatto

- Controllo 1: ho aperto la pagina di accesso dell'app online, ho fatto il login come `demo.espositore1` (la password nuova l'ha data Firas in privato e non è scritta qui), ho letto le visite, poi ho premuto «Esci» e ho riletto le visite: 401.
- Controllo 2a: ho letto la risposta intera dell'API con la sessione aperta e l'ho analizzata per nomi di campo e per valori.
- Controllo 2b: da un terminale sul mio PC ho aperto una connessione di sola lettura come `ruolo_analisi`. Il comando ha stampato solo i nomi delle colonne e dei conteggi, non le righe.
- Controllo 3: ho aperto `portale.html` senza sessione.
- Controllo 4: il 10/12, con Babacar, dall'app con il ruolo Commerciale, dalla planimetria del 2027, ho provato a vendere a ESP9002 lo stand P1-Z91. Esito positivo. Il preventivo di prova creato durante la prova è già stato tolto.

## Come l'ho provato e cosa non copre

- Ho usato solo utenti di prova (`demo.espositore1`) e il ruolo `ruolo_analisi`; nessun dato personale vero.
- Per le risposte ho cercato i nomi dei campi e, nei valori, la chiocciola e alcune parole chiave. Non ho letto una per una le 2.552 righe delle viste: i valori sono righe di conteggi e codici.
- Per `ruolo_analisi` ho controllato gli schemi `kpi`, `commerciale`, `portale` e `grezzo`. Lo schema `pulito` non è nel conto di questa prova: resta valida la prova di M8 (`permission denied` su `pulito.visita`).
- Non ho fatto prove con password sbagliate, quindi nessuna email si è bloccata.

## Cosa ho deciso

- `nome_padiglione` non è un dato personale: non c'è nessuna segnalazione al team.
- Non scrivo nessuna password né chiave nel documento.
- Il controllo 4 lo segno superato: è stato provato dall'app il 10/12, come chiedeva `prova-dopo.md`.

## Cosa resta aperto

Niente: i quattro controlli hanno l'esito scritto qui e in `prova-dopo.md`. Resta una nota: del controllo 4 non è stato annotato il testo esatto della schermata, ma l'esito (vendita impedita dalla prelazione) è quello atteso.

## Righe di `prova-dopo.md` aggiornate

«Stato» (minori, `portale.html` da disconnesso, sessione chiusa), la riga «Senza sessione», la riga «Minori» e il punto 4 dei problemi aperti.
