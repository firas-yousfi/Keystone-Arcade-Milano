// La pagina pubblica dell'affollamento (index.html, M9 - T24): la variante F di M9 - T23 con i dati veri. Chiama
// GET /api/affollamento (M9 - T22) all'apertura e poi ogni minuto, e disegna stato, avviso, «Dove andare ora», la mappa
// con i tre pulsanti e il dettaglio. Viene da mockup/sito/variante-f.js senza la barra delle prove e i dati d'esempio.
//
// La pagina è pubblica: nessuna risposta, nemmeno un 401, manda alla pagina di accesso (AccessoTest lo controlla). Di
// api.js si usano solo chiama, che non cambia mai pagina, e messaggioDi.
import { chiama, messaggioDi } from './api.js';

const INTERVALLO_MS = 60_000;
// Dati reali più vecchi di così, rispetto all'ora del browser, non dicono più dove andare: dopo la chiusura delle 19:00
// GET /api/affollamento dà le presenze azzerate delle 19:00, e la pagina non deve consigliare un padiglione a fiera
// chiusa. Con l'anteprima del simulatore (staff) la regola non vale.
const VECCHI_DOPO_MS = 15 * 60_000;

// I livelli come nella decisione del 7/12 (docs/decisioni/2026-12-07-livelli-di-affollamento.md), con le parole della
// variante F: «Pieno» è soglia_superata dell'API e «soglia superata» del cruscotto. Mai solo il colore: c'è sempre il
// testo. «ordine» sceglie dove andare, «alto» è l'altezza del blocco nella mappa.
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

// Giorno e origine dell'indirizzo della pagina, se ci sono: l'API li usa solo per amministratore e staff (anteprima con
// il simulatore); per tutti gli altri risponde sempre con i dati reali di oggi.
const indirizzo = new URLSearchParams(location.search);
const domanda = new URLSearchParams();
for (const nome of ['giorno', 'origine']) {
  if (indirizzo.get(nome)) domanda.set(nome, indirizzo.get(nome));
}
const PERCORSO = domanda.size > 0 ? `/api/affollamento?${domanda}` : '/api/affollamento';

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

let dati = null; // l'ultima risposta 200: resta a schermo, con la sua ora, se le chiamate dopo non riescono
let scelto = null;
let timer;

function scegli(codice) {
  scelto = codice;
  disegnaPadiglioni();
}

// La mappa (solo per gli occhi), i tre pulsanti e il dettaglio del padiglione scelto.
function disegnaPadiglioni() {
  const padiglioni = dati.per_padiglione;
  if (!padiglioni.some((p) => p.padiglione === scelto)) scelto = padiglioni[0]?.padiglione ?? null;
  if (scelto === null) return;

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

// Con i livelli si vedono «Dove andare ora» e la mappa; senza, il riquadro con il messaggio. Mai padiglioni a zero.
function mostraLivelli(conLivelli) {
  elemento('schede').dataset.stato = conLivelli ? 'con' : 'senza';
  elemento('dove-andare').hidden = !conLivelli;
  elemento('padiglioni').hidden = !conLivelli;
  elemento('senza-dati').hidden = conLivelli;
  elemento('stato').classList.toggle('attesa', !conLivelli);
}

function mostraDati(corpo) {
  if (corpo.origine === 'reale' && Date.now() - new Date(corpo.ora_dati).getTime() > VECCHI_DOPO_MS) {
    // Né mappa né livelli né «Dove andare ora»: la prossima chiamata con dati freschi li rimette.
    mostraMessaggio('La fiera ora è chiusa o i dati non sono aggiornati.',
      `Ultimo aggiornamento alle ${ora(corpo.ora_dati)}.`, `ULTIMI DATI DELLE ${ora(corpo.ora_dati)}`);
    return;
  }
  dati = corpo;
  mostraLivelli(true);
  const simulato = dati.origine === 'simulatore';
  elemento('avviso').hidden = !simulato;
  elemento('stato').textContent = `${simulato ? 'SIMULATO' : 'LIVE'} · DATI DELLE ${ora(dati.ora_dati)}`;

  const dove = doveAndare(dati.per_padiglione);
  elemento('dove-nome').textContent = dove.nome;
  elemento('dove-sotto').textContent = dove.sotto;
  elemento('dove-sotto').hidden = dove.sotto === '';
  elemento('dove-frase').textContent = dove.frase;
  disegnaPadiglioni();
}

function mostraMessaggio(titolo, testo, stato = 'IN ATTESA DEI DATI') {
  dati = null;
  mostraLivelli(false);
  elemento('avviso').hidden = true;
  elemento('stato').textContent = stato;
  elemento('titolo-senza').textContent = titolo;
  elemento('testo-senza').textContent = testo;
}

async function aggiorna() {
  clearTimeout(timer);
  const risposta = await chiama(PERCORSO);
  if (risposta.stato === 200) {
    mostraDati(risposta.corpo);
  } else if (risposta.stato === 404) {
    // Un giorno senza letture non ha padiglioni vuoti: non ha il dato.
    mostraMessaggio(domanda.has('giorno') ? 'Per questo giorno non ci sono dati sull\'affollamento'
      : 'Oggi non ci sono ancora dati sull\'affollamento',
    'Quando la fiera è aperta qui vedi come sono i padiglioni, aggiornati ogni minuto.');
  } else if (dati) {
    // I livelli di prima restano, ma la riga di stato dice di quando sono, che non si aggiornano e perché.
    const stato = elemento('stato');
    stato.textContent = `DATI DELLE ${ora(dati.ora_dati)}, NON AGGIORNATI · ${messaggioDi(risposta)}`;
    stato.classList.add('attesa');
  } else {
    mostraMessaggio('Adesso non riusciamo a leggere l\'affollamento', `${messaggioDi(risposta)} La pagina riprova da sola ogni minuto.`);
  }
  timer = setTimeout(aggiorna, INTERVALLO_MS);
}

// Ferma e riattiva tutte le animazioni. Con «riduci il movimento» del sistema si parte fermi; .muovi dice che chi guarda
// le ha riattivate apposta (affollamento.css). Il testo «Ferma animazioni» non cambia: lo stato lo dice aria-pressed, e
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

preparaAnimazioni();
aggiorna();
