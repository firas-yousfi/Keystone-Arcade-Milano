// Il cruscotto dello staff: le presenze stimate per padiglione, il picco, la soglia e la curva della giornata. I numeri
// vengono da GET /api/presenze e GET /api/presenze/andamento; si richiedono di nuovo ogni pochi secondi.
import { chiama, esci, messaggioDi, PAGINA_DI_ACCESSO } from './api.js';
import { disegnaCurva, oraDi } from './curve.js';

const INTERVALLO_MS = 5000;
// Il livello intermedio «affollato» è quello del mockup, solo per il colore: l'avviso vero lo decide il server con la
// soglia del database.
const AFFOLLATO = 0.7;
const STATI = { regolare: '● regolare', affollato: '▲ affollato', soglia: '! soglia superata' };

const elemento = (id) => document.getElementById(id);
const numero = (n) => String(n).replace(/\B(?=(\d{3})+(?!\d))/g, '.');
const percento = (frazione) => `${(frazione * 100).toLocaleString('it-IT', { maximumFractionDigits: 1 })}%`;
const giornoDiOggi = () => new Intl.DateTimeFormat('en-CA', { timeZone: 'Europe/Rome' }).format(new Date());
const oraAdesso = () => new Intl.DateTimeFormat('it-IT', { timeStyle: 'medium' }).format(new Date());

function crea(tag, testo, classe) {
  const nodo = document.createElement(tag);
  if (testo !== undefined) nodo.textContent = testo;
  if (classe) nodo.className = classe;
  return nodo;
}

// La scelta sta nell'indirizzo: lo schermo della fiera si apre già sul giorno giusto e resta lì se si ricarica.
const indirizzo = new URLSearchParams(location.search);
const scelta = {
  giorno: indirizzo.get('giorno') ?? giornoDiOggi(),
  origine: indirizzo.get('origine') === 'simulatore' ? 'simulatore' : 'reale',
};

let timer;
let giro = 0;
let ultimiDati;
let ultimoAggiornamento;

function avvisa(testo) {
  elemento('avviso').textContent = testo ?? '';
  elemento('avviso').hidden = !testo;
}

function mostraQuadro(visibile) {
  for (const id of ['numeri', 'padiglioni', 'totale']) elemento(id).hidden = !visibile;
  if (!visibile) elemento('soglia').hidden = true;
}

function scriviNumeri(presenze, andamento) {
  const totale = presenze.per_padiglione.reduce((somma, p) => somma + p.presenti, 0);
  const entrati = presenze.picco_persone_ora;
  const voci = [
    ['Presenti in fiera (stima)', numero(totale), `alle ${oraDi(andamento.ora_dati)}`],
    ['Picco del giorno (stima)', numero(presenze.picco.presenti), `alle ${oraDi(presenze.picco.istante)}`],
    ['Più persone entrate in un\'ora', entrati ? numero(entrati.persone) : '–', entrati ? `dalle ${oraDi(entrati.ora)}` : 'nessun dato'],
    ['Dati delle', oraDi(andamento.ora_dati), `schermo aggiornato alle ${ultimoAggiornamento}`],
  ];
  elemento('numeri').replaceChildren(...voci.map(([etichetta, valore, sotto]) => {
    const voce = crea('div');
    const dato = crea('dd', valore);
    voce.append(crea('dt', etichetta), dato, crea('small', sotto));
    return voce;
  }));
}

function statoDi(p) {
  if (p.soglia_superata) return 'soglia';
  return p.percentuale >= AFFOLLATO ? 'affollato' : 'regolare';
}

function riquadroDi(p, andamento, presenze) {
  const nome = andamento.padiglioni.find((a) => a.padiglione === p.padiglione)?.nome ?? '';
  const ore = presenze.permanenza_ore.toLocaleString('it-IT');
  const conCapienza = p.capienza !== undefined;
  const stato = conCapienza ? statoDi(p) : 'regolare';

  const riquadro = crea('article', undefined, 'pad');
  riquadro.dataset.stato = stato;
  riquadro.style.setProperty('--colore', `var(--${p.padiglione.toLowerCase()}, var(--ink))`);

  const titolo = crea('h2');
  titolo.append(crea('i'), document.createTextNode(`${p.padiglione} · ${nome}`));

  const valori = crea('div', undefined, 'pad-numero');
  valori.append(crea('b', numero(p.presenti)));
  if (conCapienza) {
    const etichetta = crea('span', STATI[stato], 'stato');
    etichetta.dataset.stato = stato;
    const quota = crea('div', undefined, 'quota');
    quota.append(crea('b', percento(p.percentuale)), etichetta);
    valori.append(quota);
  }

  const provvisoria = presenze.capienze_provvisorie ? ' provvisoria' : '';
  const spiegazione = crea('p', conCapienza
    ? `entrati da qui nelle ultime ${ore} ore (stima) · capienza${provvisoria} ${numero(p.capienza)}`
    : `entrati da qui nelle ultime ${ore} ore (stima) · capienza non indicata`, 'che-cosa');

  riquadro.append(titolo, valori, spiegazione);
  if (conCapienza) {
    const barra = crea('div', undefined, 'barra-capienza');
    barra.setAttribute('aria-hidden', 'true');
    const piena = crea('i');
    piena.style.width = `${Math.min(100, p.percentuale * 100)}%`;
    const segno = crea('em');
    segno.style.left = `${presenze.soglia_pct * 100}%`;
    barra.append(piena, segno);
    riquadro.append(barra);
  }
  const grafico = crea('div', undefined, 'grafico');
  grafico.dataset.padiglione = p.padiglione;
  riquadro.append(grafico);
  return riquadro;
}

function disegna({ presenze, andamento }) {
  for (const grafico of document.querySelectorAll('.pad .grafico')) {
    const codice = grafico.dataset.padiglione;
    const p = presenze.per_padiglione.find((v) => v.padiglione === codice);
    const punti = andamento.punti.map((v) => ({ ora: oraDi(v.istante), valore: v.per_padiglione[codice] }));
    const conCapienza = p.capienza !== undefined;
    disegnaCurva(grafico, punti, {
      chiusura: andamento.chiusura,
      // L'asse arriva alla capienza: la stessa altezza vuol dire la stessa quota in tutti e tre i riquadri.
      massimo: conCapienza ? Math.max(p.capienza, ...punti.map((v) => v.valore)) : undefined,
      limite: conCapienza
        ? { valore: p.capienza * presenze.soglia_pct, testo: `soglia ${percento(presenze.soglia_pct)}` }
        : undefined,
    });
  }
  const totali = andamento.punti.map((v) => ({ ora: oraDi(v.istante), valore: v.totale }));
  const picco = totali.findIndex((v) => v.ora === oraDi(presenze.picco.istante));
  disegnaCurva(elemento('curva-totale'), totali, { chiusura: andamento.chiusura, segno: picco >= 0 ? picco : undefined });
}

/** La stessa curva come tabella, un'ora per riga: per chi non vede il grafico. */
function scriviTabella(andamento) {
  const codici = andamento.padiglioni.map((p) => p.padiglione);
  const testa = crea('tr');
  testa.append(...['Ora', ...codici, 'Totale'].map((t) => crea('th', t)));
  const righe = andamento.punti.filter((p) => oraDi(p.istante).endsWith(':00')).map((p) => {
    const riga = crea('tr');
    riga.append(...[oraDi(p.istante), ...codici.map((c) => numero(p.per_padiglione[c])), numero(p.totale)]
      .map((t) => crea('td', t)));
    return riga;
  });
  elemento('tabella').replaceChildren(crea('caption', 'Presenze stimate per ora'), testa, ...righe);
}

function mostra(dati) {
  const { presenze, andamento } = dati;
  elemento('vuoto').hidden = true;
  scriviNumeri(presenze, andamento);

  const oltre = presenze.per_padiglione.filter((p) => p.soglia_superata);
  elemento('soglia').hidden = oltre.length === 0;
  const testo = `Soglia del ${percento(presenze.soglia_pct)} superata: ${oltre.map((p) => `${p.padiglione} al ${percento(p.percentuale)}`).join(' · ')}`;
  // Si riscrive solo se cambia: chi usa un lettore di schermo non sente lo stesso avviso ogni cinque secondi.
  if (elemento('soglia').textContent !== testo) elemento('soglia').textContent = testo;

  elemento('padiglioni').replaceChildren(...presenze.per_padiglione.map((p) => riquadroDi(p, andamento, presenze)));
  const provvisorie = presenze.capienze_provvisorie ? ' Capienze provvisorie, in attesa di quelle ufficiali.' : '';
  elemento('nota').textContent =
    `Stima: una persona conta per ${presenze.permanenza_ore.toLocaleString('it-IT')} ore dal varco da cui è entrata.${provvisorie}`;
  scriviTabella(andamento);
  mostraQuadro(true);
  disegna(dati);
}

async function aggiorna() {
  const questo = ++giro;
  clearTimeout(timer);
  const domanda = new URLSearchParams({ giorno: scelta.giorno, origine: scelta.origine });
  const risposte = await Promise.all([
    chiama(`/api/presenze?${domanda}`),
    chiama(`/api/presenze/andamento?${domanda}`),
  ]);
  if (questo !== giro) return; // nel frattempo è cambiato il giorno o l'origine
  if (risposte.some((r) => r.stato === 401)) return location.replace(PAGINA_DI_ACCESSO);

  const fallita = risposte.find((r) => r.stato !== 200);
  if (!fallita) {
    ultimoAggiornamento = oraAdesso();
    ultimiDati = { presenze: risposte[0].corpo, andamento: risposte[1].corpo };
    avvisa();
    mostra(ultimiDati);
  } else if (fallita.stato === 404 || fallita.stato === 422) {
    // Un giorno senza letture non ha zero presenti: non ha il dato.
    ultimiDati = undefined;
    avvisa();
    mostraQuadro(false);
    elemento('vuoto').textContent = messaggioDi(fallita);
    elemento('vuoto').hidden = false;
  } else if (fallita.stato === 403) {
    mostraQuadro(false);
    return avvisa(messaggioDi(fallita)); // non si riprova: il ruolo non cambia
  } else {
    avvisa(ultimiDati
      ? `Dati non aggiornati dalle ${ultimoAggiornamento}. ${messaggioDi(fallita)}`
      : messaggioDi(fallita));
  }
  timer = setTimeout(aggiorna, INTERVALLO_MS);
}

function cambia() {
  scelta.giorno = elemento('giorno').value || giornoDiOggi();
  scelta.origine = document.querySelector('[name=origine]:checked').value;
  history.replaceState(null, '', `?${new URLSearchParams(scelta)}`);
  ultimiDati = undefined;
  mostraQuadro(false);
  elemento('vuoto').hidden = true;
  aggiorna();
}

async function avvia() {
  elemento('giorno').value = scelta.giorno;
  document.querySelector(`[name=origine][value=${scelta.origine}]`).checked = true;

  const sessione = await chiama('/web/sessione');
  if (sessione.stato === 401 || sessione.corpo?.deve_cambiare_password) return location.replace(PAGINA_DI_ACCESSO);
  if (sessione.stato === 200) {
    elemento('nome').textContent = sessione.corpo.nome;
    elemento('chi').hidden = false;
  }
  elemento('scelte').addEventListener('change', cambia);
  elemento('scelte').addEventListener('submit', (evento) => evento.preventDefault());
  new ResizeObserver(() => ultimiDati && disegna(ultimiDati)).observe(elemento('curva-totale'));
  aggiorna();
}

elemento('esci').addEventListener('click', esci);
avvia();
