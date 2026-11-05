# Il mockup con foto e logo entra nel repository

Deciso il 5/11/2026 da Firas Yousfi. Stato: `[DECISO]`. Persone, ore e date delle task non cambiano.

## Cosa cambia

- Il file `mockup/keystone-arcade-milano-con-foto.html` è nel repository, accanto a `keystone-arcade-milano.html`. Ha le sette foto del team e i due logo dentro il file, in base64 (2,6 MB), e si apre su qualsiasi computer senza le cartelle `TEAM/` e `LOGO/`. Firas lo scarica da GitHub quando deve mostrare il mockup da un altro computer.
- Questa decisione sostituisce la sezione 1 della nota del 4/11 (`2026-11-04-mockup-per-il-sal-1.md`) solo nel punto «foto e logo restano fuori dal repository»: quella nota aveva scartato questa scelta per il peso nella storia di Git e indicava come cambiare idea. Il resto di quella nota vale ancora.
- Di conseguenza sono aggiornati `AGENTS.md`, `README.md` e la riga di `M1 - T9` che dicevano il contrario.

## Cosa non cambia

- I file delle foto e del logo (`mockup/TEAM/`, `mockup/LOGO/`) restano ignorati da Git e non vanno su GitHub. Le immagini stanno solo dentro il file HTML.
- `mockup/keystone-arcade-milano.html` (senza foto) resta il file che si modifica e da cui si fa il PowerPoint.
- Il PowerPoint con foto e logo (`_fuori-repository/keystone-arcade-milano-con-foto.pptx`) resta fuori dal repository.

## Come si tiene aggiornato

La copia con foto si rifà con `node _fuori-repository/strumenti-mockup/incorpora-foto.mjs`, che ora scrive in `mockup/`. Va rifatta e committata ogni volta che cambia `keystone-arcade-milano.html`: se no, le due pagine dicono cose diverse.

## Il costo, già scritto il 4/11

Ogni versione committata aggiunge circa 2,6 MB alla storia di Git, per sempre, perché le immagini sono già compresse. Le foto di sette persone entrano nel repository `firas-yousfi/Keystone-Arcade-Milano`, che è privato (M0 - T1): chi ha accesso al repository le vede.
