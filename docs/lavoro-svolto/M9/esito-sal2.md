# M9 - T14 · Esito del SAL 2

Autore: Firas Yousfi (BID) · scritta il 7/12/2026 · ramo `m9-t14-esito-del-sal-2`

L'esito del SAL 2 del 4/12: cosa ha risposto il cliente alle quattro domande che gli abbiamo mandato dopo l'incontro (`SAL 2/domande-al-cliente-sal2.md`). La task era di Albert Buche Spinu (BAD): l'ha scritta Firas il 7/12 perché il cliente non ha risposto per iscritto e la tabella si compila con quello che sappiamo. Nel file non ci sono nomi né email di persone del cliente: dove serve si dice «il referente di Factory Studios».

## Cosa ho fatto

- Ho cercato nel repository una risposta del cliente arrivata dopo il 4/12: non c'è. Dopo il SAL 2 non è entrato nessun file nuovo in `docs/cliente/` né in `SAL 2/`, e Firas ha detto il 7/12 che il cliente non ha scritto.
- Ho scritto la tabella sulle stesse quattro domande del file mandato al cliente: codici dei biglietti 2026, date 2027, listino 2027, uscite. Dove il cliente non ha risposto c'è scritto «non risposto» e vale il valore che l'email dice di usare in quel caso.
- Per la domanda sulle uscite ho guardato i nostri file dei varchi, perché la domanda 4a chiede se nel 2024 e nel 2025 si distingue un'entrata da un'uscita.

## Come cambia il sistema

| Domanda o tema | Cosa ha risposto il cliente | Cosa cambia | Chi lo fa |
|---|---|---|---|
| 1 · Codici dei biglietti 2026 | **Non risposto** (la risposta era chiesta entro sabato 5/12) | Niente: si resta con una T seguita da cifre, come nel 2024 e nel 2025. La pagina di scansione accetta una T con da 6 a 12 cifre (`FORMA_BIGLIETTO` in `js/scansione.js`), quindi copre anche una T e otto cifre | Nessuno |
| 2 · Date ufficiali dell'edizione 2027 | **Non risposto** | Niente: restano venerdì 17, sabato 18 e domenica 19 dicembre 2027, segnate come non confermate (`date_confermate` falso), con la data limite delle vendite al 2/12/2027. Quando il cliente le conferma le cambia l'amministratore dalla pagina Gestione («Date dell'edizione») e le scadenze si ricalcolano | Nessuno ora; poi l'amministratore del cliente |
| 3 · Listino 2027 | **Non risposto** | Niente: restano le 20 voci con i prezzi del 2026, provvisorie. Non blocca la consegna: il listino vero lo carica l'ufficio commerciale del cliente dalla pagina Gestione («Listino») quando è pronto | Ufficio commerciale del cliente |
| 4 · Uscite | **Detto a voce al SAL 2:** il QR del biglietto viene letto all'entrata e all'uscita dalla fiera. Su quali varchi, per quali edizioni e se i dati delle uscite ci arrivano e in che forma: **non risposto** | Si resta su quello che ha detto il cliente (letture all'entrata e all'uscita) **senza cambiare il sistema**: decisione di Firas del 7/12. Oggi ogni lettura valida conta come ingresso e le persone presenti restano una stima con permanenza di 4 ore. Vedi «Cosa resta aperto» | Firas (decide se e cosa cambia) |

**La domanda 4a, con i nostri dati.** Nei file dei varchi che il cliente ci ha consegnato non c'è nessun campo che distingua un'entrata da un'uscita:

- `tornelli_2024.csv` (46.824 righe) ha le colonne `data;ora;varco;codice;esito`: quattro varchi (P1 Nord, P1 Sud, P2 Ovest, P3 Est) ed esito 1 o 0;
- `tornelli_2025.csv` (55.992 righe) ha le colonne `timestamp_utc,ticket_code,gate_id,result`: quattro varchi (P1-Nord, P1-Sud, P2-Ovest, P3-Est) e risultato OK o KO.

Un varco è un lato di un padiglione, non «entrata» o «uscita». Per il 2026 non abbiamo ancora né i dati né il loro formato.

## Come l'ho provato

- **Le colonne e i valori dei varchi** li ho letti dai due file in `dati/originali/` (solo intestazioni e valori distinti, senza modificarli); le righe sommano esattamente: 46.594 + 230 nel 2024 e 55.736 + 256 nel 2025.
- **I valori provvisori** sono quelli dell'email del 4/12 («Se non riceviamo risposta, restano validi…») e di `docs/lavoro-svolto/M8/edizione-2027.md`; la forma dei codici è quella di `api/arcade/src/main/resources/static/js/scansione.js`.
- **Prova a mano:** ogni riga della tabella sta accanto alla domanda che porta lo stesso numero in `SAL 2/domande-al-cliente-sal2.md`.
- Nel file non ci sono email né nomi di persone del cliente.

## Cosa ho deciso

- **Il cliente non ha risposto: non invento risposte.** Per codici, date e listino valgono i valori provvisori che gli abbiamo scritto.
- **Uscite: si resta su quanto detto dal cliente.** Il QR è letto all'entrata e all'uscita (Firas, 7/12): lo prendiamo come detto, ma il sistema non cambia finché non arrivano i dati delle uscite. La decisione dell'8/11 (`docs/decisioni/2026-11-08-presenze-permanenza-capienze.md`) escludeva «ingressi meno uscite» perché il cliente aveva detto che le uscite non esistono: quella ragione non vale più, ma l'opzione si riapre solo con dati veri.
- **M9 - T10 non serve.** Non cambia né la forma dei codici né le date del 2027, quindi non scrivo a Vincenzo. La task è scartata il 7/12 in `README-STATO.md` e nel suo file.

## Cosa resta aperto

- **Uscite nel 2026.** Se le uscite sono letture come le altre, oggi conterebbero come ingressi e gonfierebbero presenze e picco: lo dice la domanda 4 mandata al cliente. Va chiesto al cliente, e deciso da Firas, se e in che forma ci arriveranno i dati prima del 18–20/12, e cosa fare dei file 2024 e 2025 se anche lì c'erano letture in uscita.
- **Risposte a voce su codici, date e listino.** Non ce ne sono: Firas lo ha confermato il 7/12 al posto di Albert, che presentava la slide 7 e non è stato interpellato. Se Albert avesse note diverse, la tabella si corregge.
- **Le tre domande senza risposta** restano valori provvisori: li conferma il cliente quando vuole; il sistema li cambia da Gestione senza toccare il codice.
- **Firas lo sa:** la scelta sulle uscite è sua (7/12), e anche quella di scartare M9 - T10, già fatta.
