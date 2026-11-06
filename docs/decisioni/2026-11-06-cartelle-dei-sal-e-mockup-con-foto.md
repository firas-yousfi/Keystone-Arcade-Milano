# Una cartella per ogni SAL, e il mockup è un solo file HTML con le foto dentro

Deciso il 6/11/2026 da Firas Yousfi. Stato: `[DECISO]`. Persone, ore e date delle task non cambiano.

## 1. Una cartella per ogni SAL

- La cartella `mockup/` non c'è più. Nella radice del repository c'è una cartella per ogni SAL: `SAL 1/` (venerdì 6/11) e `SAL 2/` (13/11, per ora vuota). Dentro ci va tutto quello che serve a presentare quel SAL e a ricostruire cosa si è detto: mockup o demo, testo della presentazione, domande al cliente e sue risposte.
- `SAL 1/` ha quattro file: `keystone-arcade-milano.html` (il mockup), `testo-presentazione-sal1.docx` (cosa dice ogni persona), `domande-al-cliente-sal1.md` e `risposte-del-cliente-sal1.md`.
- L'esito di ogni SAL resta una nota in `docs/decisioni/` (per il SAL 1 la scrive M1 - T10, `<data>-esito-sal1.md`): la cartella raccoglie i materiali, la nota dice cosa si è deciso.
- La presentazione finale del 4/12 non è un SAL: se servirà una cartella, avrà un nome suo.
- Nelle note scritte prima (decisioni, lavoro svolto, analisi) i file sono ancora citati come `mockup/…`: restano come erano il giorno in cui sono state scritte. Per trovarli oggi si cerca nel `SAL 1/`.

## 2. Il mockup è un solo file, con le foto dentro

- Il mockup è `SAL 1/keystone-arcade-milano.html` e ha le sette foto del team e i due logo dentro il file, in base64. Si apre su qualsiasi computer, anche scaricato da GitHub, senza altre cartelle.
- Non ci sono più la copia «con-foto» (era la stessa pagina in due file) e il PowerPoint. Il PowerPoint non è più nel repository: si rifà solo per Firas, in `_fuori-repository/keystone-arcade-milano-con-foto.pptx`.
- Le cartelle `LOGO/` e `TEAM/` sono in `_fuori-repository/`, che Git ignora. I file delle foto e del logo non sono nel repository: le immagini ci sono solo dentro l'HTML.
- Di conseguenza sono aggiornati `AGENTS.md`, `README.md`, il `.gitignore`, le task che citano il mockup e lo script di raccolta (`scripts/raccolta/`), che ora cerca il logo per i Word in `_fuori-repository/LOGO/`.

Questa decisione sostituisce quella del 5/11 sulla copia con foto (`2026-11-05-mockup-con-foto-nel-repository.md`, che teneva due file) e il punto «foto e logo restano fuori dal repository» di quella del 4/11 (`2026-11-04-mockup-per-il-sal-1.md`).

## Come si lavora d'ora in poi

- Il file da modificare è `SAL 1/keystone-arcade-milano.html`. Le immagini stanno in righe lunghissime (`FOTO_INCORPORATE` e i `src` del logo): non si riscrivono a mano, si modifica con uno script che cambia solo i testi.
- Lo script `_fuori-repository/strumenti-mockup/incorpora-foto.mjs` non serve più per il repository e lo riconosce: se l'HTML ha già le immagini, non fa niente.
- Il PowerPoint si rifà con `node _fuori-repository/strumenti-mockup/crea-pptx.mjs --con-foto`: legge i testi dall'HTML e le immagini da `_fuori-repository/`. Il Word del testo della presentazione con `node _fuori-repository/strumenti-mockup/crea-docx-testo.mjs`, che scrive in `SAL 1/`.

## Il costo, già scritto il 4/11

Ogni versione dell'HTML che si committa aggiunge circa 2,6 MB alla storia di Git, per sempre. Le foto di sette persone sono nel repository `firas-yousfi/Keystone-Arcade-Milano`, che è privato (M0 - T1).
