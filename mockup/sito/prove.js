// Le parti uguali delle varianti A, B e C della pagina pubblica (M9 - T23): legge i dati d'esempio
// (esempio-affollamento.js), li fa scegliere con la barra delle prove, mostra l'avviso dei dati simulati, l'ora dei dati
// e il messaggio del 404. Ogni variante passa ad avvia() solo la funzione che disegna i padiglioni. Script normale, non
// modulo: un modulo non si carica da un file aperto con un doppio clic. Solo prove: la pagina vera è M9 - T24.
window.PROVE = (() => {
  // I livelli come nella decisione del 7/12 (docs/decisioni/2026-12-07-livelli-di-affollamento.md): mai solo il colore,
  // sempre il testo con il suo segno. «passo» serve alle barre della variante C, «ordine» al riquadro «dove andare».
  const LIVELLI = {
    regolare: { segno: '●', testo: 'regolare', passo: 1, ordine: 0 },
    affollato: { segno: '▲', testo: 'affollato', passo: 2, ordine: 1 },
    soglia_superata: { segno: '!', testo: 'soglia superata', passo: 3, ordine: 2 },
    non_disponibile: { segno: '○', testo: 'livello non disponibile', passo: 0, ordine: 9 },
  };

  const elemento = (id) => document.getElementById(id);

  function crea(tag, testo, classe) {
    const nodo = document.createElement(tag);
    if (testo !== undefined) nodo.textContent = testo;
    if (classe) nodo.className = classe;
    return nodo;
  }

  // L'etichetta del livello: segno più testo, con data-livello per il colore (comune.css).
  function etichetta(livello) {
    const noto = livello in LIVELLI ? livello : 'non_disponibile';
    const nodo = crea('span', undefined, 'etichetta');
    nodo.dataset.livello = noto;
    nodo.append(crea('b', LIVELLI[noto].segno, 'segno'), document.createTextNode(LIVELLI[noto].testo));
    return nodo;
  }

  const giornoInParole = (giorno) => new Intl.DateTimeFormat('it-IT',
    { weekday: 'long', day: 'numeric', month: 'long', timeZone: 'Europe/Rome' }).format(new Date(`${giorno}T12:00:00Z`));
  const oraInParole = (istante) => new Intl.DateTimeFormat('it-IT',
    { hour: '2-digit', minute: '2-digit', timeZone: 'Europe/Rome' }).format(new Date(istante));

  function mostra(scenario, disegna) {
    const { stato, corpo } = scenario;
    const conDati = stato === 200;
    elemento('nessun-dato').hidden = conDati;
    elemento('con-dati').hidden = !conDati;
    elemento('simulato').hidden = !conDati || corpo.origine !== 'simulatore';
    if (!conDati) return;
    elemento('quando').textContent =
      `${giornoInParole(corpo.giorno)} · dati delle ${oraInParole(corpo.ora_dati)} · si aggiorna ogni minuto`;
    disegna(corpo, elemento('padiglioni'));
  }

  // La barra delle prove: un elenco per lo scenario e un interruttore per l'anteprima con il simulatore. La scelta resta
  // nell'indirizzo (#reale, #simulatore…), così una schermata si rifà uguale.
  function avvia(disegna) {
    const scenari = window.ESEMPIO_AFFOLLAMENTO.scenari;
    const scelta = elemento('scenario');
    const simulato = elemento('interruttore-simulato');
    elemento('prove-scelte').hidden = false;
    for (const [chiave, s] of Object.entries(scenari)) {
      if (chiave !== 'simulatore') scelta.append(new Option(s.titolo, chiave));
    }

    const aggiorna = () => {
      scelta.disabled = simulato.checked;
      const chiave = simulato.checked ? 'simulatore' : scelta.value;
      history.replaceState(null, '', `#${chiave}`);
      mostra(scenari[chiave], disegna);
    };

    const iniziale = location.hash.slice(1);
    if (iniziale === 'simulatore') simulato.checked = true;
    else if (iniziale in scenari) scelta.value = iniziale;
    scelta.addEventListener('change', aggiorna);
    simulato.addEventListener('change', aggiorna);
    aggiorna();
  }

  return { LIVELLI, crea, etichetta, avvia };
})();
