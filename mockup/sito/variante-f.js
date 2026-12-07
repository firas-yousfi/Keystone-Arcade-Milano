// Variante F della pagina pubblica (M9 - T23): disegna stato, avviso, «Dove andare ora», la mappa con i tre pulsanti e il
// dettaglio a partire da una risposta nella forma di GET /api/affollamento (M9 - T22). Qui i dati vengono da
// esempio-affollamento.js e dalla barra delle prove; nella pagina vera (M9 - T24) arriveranno dalla chiamata, ogni minuto.
(() => {
  // I livelli come nella decisione del 7/12 (docs/decisioni/2026-12-07-livelli-di-affollamento.md), con le parole della
  // variante F. Mai solo il colore: c'è sempre il testo. «ordine» sceglie dove andare, «alto» è l'altezza del blocco.
  const LIVELLI = {
    regolare: { segno: '●', testo: 'Regolare', breve: 'regolare', ordine: 0, alto: 7,
      consiglio: 'Si gira bene: è il momento giusto per andarci.' },
    affollato: { segno: '▲', testo: 'Affollato', breve: 'affollato', ordine: 1, alto: 15,
      consiglio: 'C\'è gente, ma si gira.' },
    soglia_superata: { segno: '!', testo: 'Pieno', breve: 'pieno', ordine: 2, alto: 26,
      consiglio: 'Molto pieno: meglio passare più tardi.' },
    non_disponibile: { segno: '', testo: 'Livello non disponibile', breve: 'non disponibile', ordine: 9, alto: 0,
      consiglio: 'Per questo padiglione il dato non c\'è: vale quello che vedi sul posto.' },
  };

  const elemento = (id) => document.getElementById(id);
  const livelloDi = (p) => (p.livello in LIVELLI ? p.livello : 'non_disponibile');
  const numero = (p) => p.padiglione.replace(/^P/, '');
  const ora = (istante) => new Intl.DateTimeFormat('it-IT',
    { hour: '2-digit', minute: '2-digit', timeZone: 'Europe/Rome' }).format(new Date(istante));
  const elenco = (parole) => (parole.length < 2 ? parole.join('') : `${parole.slice(0, -1).join(', ')} e ${parole.at(-1)}`);

  function crea(tag, testo, classe) {
    const nodo = document.createElement(tag);
    if (testo !== undefined) nodo.textContent = testo;
    if (classe) nodo.className = classe;
    return nodo;
  }

  // Il testo di un livello con il segno nascosto ai lettori di schermo, che altrimenti leggono «punto esclamativo».
  function conSegno(livello, testo) {
    const nodo = document.createDocumentFragment();
    if (LIVELLI[livello].segno) {
      const segno = crea('span', `${LIVELLI[livello].segno} `);
      segno.setAttribute('aria-hidden', 'true');
      nodo.append(segno);
    }
    nodo.append(testo);
    return nodo;
  }

  // Le ombre a strati che fanno sembrare il blocco alto: una per ogni «em» di altezza (1em scala con la mappa).
  function ombra(alto) {
    const strati = [];
    for (let i = 1; i <= alto; i++) strati.push(`${i}em ${i}em 0 var(--ombra)`);
    strati.push('0 0 30em var(--ombra)');
    return alto > 0 ? strati.join(', ') : 'none';
  }

  // Dove andare ora: i padiglioni con il livello più basso fra quelli che ne hanno uno, e quelli pieni da evitare.
  // Dipende solo dai dati: non cambia quando si sceglie un padiglione.
  function doveAndare(padiglioni) {
    const conLivello = padiglioni.filter((p) => livelloDi(p) !== 'non_disponibile');
    if (conLivello.length === 0) {
      return { nome: 'Nessun consiglio', sotto: '', frase: 'Adesso non abbiamo il livello dei padiglioni.' };
    }
    const minimo = Math.min(...conLivello.map((p) => LIVELLI[livelloDi(p)].ordine));
    if (minimo === LIVELLI.soglia_superata.ordine) {
      return { nome: 'Tutti pieni', sotto: '', frase: 'Tutti i padiglioni sono pieni: meglio passare più tardi.' };
    }
    const migliori = conLivello.filter((p) => LIVELLI[livelloDi(p)].ordine === minimo);
    const pieni = conLivello.filter((p) => livelloDi(p) === 'soglia_superata').map(numero);
    let frase = minimo === LIVELLI.regolare.ordine ? 'Si gira bene.' : 'C\'è gente ovunque: qui si gira meglio.';
    if (pieni.length === 1) frase += ` Il Padiglione ${pieni[0]} è pieno: passaci più tardi.`;
    if (pieni.length > 1) frase += ` I Padiglioni ${elenco(pieni)} sono pieni: passaci più tardi.`;
    return {
      nome: migliori.length === 1 ? `Padiglione ${numero(migliori[0])}` : `Padiglioni ${elenco(migliori.map(numero))}`,
      sotto: migliori.map((p) => p.nome).join(' · '),
      frase,
    };
  }

  let dati = null;
  let scelto = null;

  function scegli(codice) {
    scelto = codice;
    disegnaPadiglioni();
  }

  // La mappa (solo per gli occhi), i tre pulsanti e il dettaglio del padiglione scelto.
  function disegnaPadiglioni() {
    const padiglioni = dati.per_padiglione;
    if (!padiglioni.some((p) => p.padiglione === scelto)) scelto = padiglioni[0]?.padiglione ?? null;

    elemento('piano').replaceChildren(...padiglioni.map((p) => {
      const blocco = crea('div', undefined, p.padiglione === scelto ? 'blocco scelto' : 'blocco');
      blocco.dataset.pad = p.padiglione;
      blocco.dataset.livello = livelloDi(p);
      blocco.style.boxShadow = ombra(LIVELLI[livelloDi(p)].alto);
      blocco.addEventListener('click', () => scegli(p.padiglione));
      return blocco;
    }));

    elemento('scegli').replaceChildren(...padiglioni.map((p) => {
      const pulsante = crea('button');
      pulsante.type = 'button';
      pulsante.dataset.livello = livelloDi(p);
      pulsante.setAttribute('aria-pressed', String(p.padiglione === scelto));
      const breve = crea('span', undefined, 'breve');
      breve.append(conSegno(livelloDi(p), LIVELLI[livelloDi(p)].breve));
      pulsante.append(crea('span', p.padiglione, 'codice'), breve);
      pulsante.addEventListener('click', () => scegli(p.padiglione));
      return pulsante;
    }));

    const p = padiglioni.find((x) => x.padiglione === scelto);
    const livello = elemento('dettaglio-livello');
    livello.dataset.livello = livelloDi(p);
    livello.replaceChildren(conSegno(livelloDi(p), LIVELLI[livelloDi(p)].testo));
    elemento('dettaglio-nome').textContent = `Padiglione ${numero(p)} · ${p.nome}`;
    elemento('dettaglio-testo').textContent = LIVELLI[livelloDi(p)].consiglio;
  }

  // Una risposta intera: 200 con i livelli, oppure il 404 di un giorno senza dati.
  function mostra(scenario) {
    const conDati = scenario.stato === 200;
    const stato = elemento('stato');
    stato.classList.toggle('attesa', !conDati);
    elemento('schede').dataset.stato = conDati ? 'con' : 'senza';
    elemento('dove-andare').hidden = !conDati;
    elemento('padiglioni').hidden = !conDati;
    elemento('senza-dati').hidden = conDati;
    elemento('avviso').hidden = !conDati || scenario.corpo.origine !== 'simulatore';
    if (!conDati) {
      dati = null;
      stato.textContent = 'IN ATTESA DEI DATI';
      return;
    }
    dati = scenario.corpo;
    const prefisso = dati.origine === 'simulatore' ? 'SIMULATO' : 'LIVE';
    stato.textContent = `${prefisso} · DATI DELLE ${ora(dati.ora_dati)}`;

    const dove = doveAndare(dati.per_padiglione);
    elemento('dove-nome').textContent = dove.nome;
    elemento('dove-sotto').textContent = dove.sotto;
    elemento('dove-sotto').hidden = dove.sotto === '';
    elemento('dove-frase').textContent = dove.frase;
    disegnaPadiglioni();
  }

  // Ferma e riattiva tutte le animazioni. Con «riduci il movimento» del sistema si parte fermi; .muovi dice che chi guarda
  // le ha riattivate apposta (variante-f.css). Il testo «Ferma animazioni» non cambia: lo stato lo dice aria-pressed, e
  // cambia solo l'icona (❚❚ quando vanno, ▶ quando sono ferme), nascosta ai lettori di schermo.
  function preparaAnimazioni() {
    const radice = document.documentElement;
    const pulsante = elemento('animazioni');
    const imposta = (fermo) => {
      radice.classList.toggle('fermo', fermo);
      radice.classList.toggle('muovi', !fermo);
      pulsante.setAttribute('aria-pressed', String(fermo));
      elemento('icona-animazioni').textContent = fermo ? '▶' : '❚❚';
    };
    imposta(window.matchMedia('(prefers-reduced-motion: reduce)').matches);
    pulsante.addEventListener('click', () => imposta(!radice.classList.contains('fermo')));
  }

  // La barra delle prove, come nelle varianti A, B e C: uno scenario e l'interruttore dei dati simulati. La scelta resta
  // nell'indirizzo (#reale, #simulatore…), così una schermata si rifà uguale.
  function preparaProve() {
    const scenari = window.ESEMPIO_AFFOLLAMENTO.scenari;
    const scelta = elemento('scenario');
    const simulato = elemento('interruttore-simulato');
    for (const [chiave, s] of Object.entries(scenari)) {
      if (chiave !== 'simulatore') scelta.append(new Option(s.titolo, chiave));
    }
    const aggiorna = () => {
      scelta.disabled = simulato.checked;
      const chiave = simulato.checked ? 'simulatore' : scelta.value;
      history.replaceState(null, '', `#${chiave}`);
      mostra(scenari[chiave]);
    };
    const iniziale = location.hash.slice(1);
    if (iniziale === 'simulatore') simulato.checked = true;
    else if (iniziale in scenari) scelta.value = iniziale;
    scelta.addEventListener('change', aggiorna);
    simulato.addEventListener('change', aggiorna);
    aggiorna();
  }

  preparaAnimazioni();
  preparaProve();
})();
