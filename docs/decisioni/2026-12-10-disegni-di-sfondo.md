# I disegni di sfondo nel sito

Decisa da Firas Yousfi il 10/12/2026 (M9 - T32). Stato: `[DECISO]`.

Aggiorna una riga di `2026-12-08-home-pubblica-come-il-prototipo-di-alessio.md`, che resta com'è: «Non si prende: …
le immagini» non vale più. Il resto di quella decisione non cambia.

## La scelta

- **Il sito ha dei disegni di personaggi dietro le pagine**, a due a due, uno per lato: quindici immagini a un colore
  solo, in `api/arcade/src/main/resources/static/immagini/disegni/`. Sono quelle provate prima su una bozza della
  pagina, fuori dal repository.
- **Quali pagine:**

  | Pagina | A sinistra | A destra |
  |---|---|---|
  | Home | Nezuko | Kakashi |
  | Accedi | Charizard | Naruto con Kurama |
  | Gestione, Listino | Obito | sguardi |
  | Gestione, Utenti | Goku | Luffy |
  | Gestione, Contratti | Itachi | Kakashi |
  | Gestione, Indirizzi | Jiraiya | Gohan |
  | Gestione, Date | Nezuko | Naruto con Kurama |
  | Portale degli espositori | Gengar | Naruto che guarda il cielo |
  | Cruscotto dello staff | Conan | Conan nella serratura |
  | Scansione | nessuno | nessuno |

  La scansione resta senza: si usa dal telefono allo stand, e deve restare leggera.
- **Sono fermi** e sono solo decorazione (`aria-hidden`, testo alternativo vuoto). Sul computer vanno dalla testata al
  fondo della finestra; sul telefono sono piccoli, in basso e tenui.
- **Si pubblicano su Azure il 10/12**, con un'eccezione di Firas al congelamento
  (`2026-12-07-ordine-di-m9-dall-8-al-10-12.md`) valida solo per il pacchetto di questa task.

## Perché

- Firas li vuole nel sito prima della presentazione finale.
- **Le immagini sono nell'HTML e non nel CSS.** I test vogliono in `comune.css` solo i sette `url()` dei caratteri,
  nessun `url()` in `tema-f.css` e due soli fogli di stile nella home: con `<img>` non serve toccare nessun test. Le
  regole di aspetto stanno in `comune.css`, uguali per tutte le pagine.
- **La Gestione cambia coppia con la scheda senza toccare lo script:** `gestione.css` mostra i disegni della sezione
  aperta con `:has()`, e le immagini delle altre schede non vengono scaricate (`loading="lazy"`).
- Java, API, sicurezza (`/immagini/**` era già pubblica), JavaScript e test non cambiano.

## Rischi

- **Diritti d'autore.** I personaggi appartengono ai rispettivi titolari (Naruto, Demon Slayer, Pokémon, Dragon Ball,
  One Piece, Detective Conan) e il progetto non ha una licenza né conosce la provenienza di ogni immagine. Il sito è
  pubblico e si consegna a un cliente. Il rischio è stato detto a Firas prima di procedere. Prima di un uso vero vanno
  tolti o sostituiti con disegni di cui si hanno i diritti.
- **Pubblicazione a ridosso della demo.** La demo dell'11/12 apre il sito su Azure. Se dopo la pubblicazione qualcosa
  non va, si rimette il pacchetto che girava prima: chi pubblica ne tiene una copia. Il 10/12, controllando i file
  online, su Azure non c'era ancora la rifinitura di M9 - T31: quindi non è il pacchetto di quella task.

## Per toglierli

Si annulla la pull request di M9 - T32 e si ripubblica il pacchetto: i disegni non sono usati da nessun'altra parte.
