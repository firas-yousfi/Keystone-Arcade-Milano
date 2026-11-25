// Il portale dell'espositore: le visite del proprio stand per ora, per giorno e il riepilogo. La pagina non sceglie
// mai uno stand: GET /api/espositori/me/visite non ha un parametro per farlo, e qui non se ne manda nessuno.
import { chiama, esci, messaggioDi, PAGINA_DI_ACCESSO } from './api.js';

const TUTTI = 'tutti';
const elemento = (id) => document.getElementById(id);
// Come nel mockup: il punto delle migliaia anche a quattro cifre («1.005»).
const numero = (n) => String(n).replace(/\B(?=(\d{3})+(?!\d))/g, '.');
const data = (iso, formato) => new Intl.DateTimeFormat('it-IT', { timeZone: 'UTC', ...formato }).format(new Date(`${iso}T00:00:00Z`));
const giornoEsteso = (iso) => data(iso, { weekday: 'long', day: 'numeric', month: 'long' });
const giornoBreve = (iso) => data(iso, { weekday: 'long', day: 'numeric' });

function crea(tag, testo, classe) {
  const nodo = document.createElement(tag);
  if (testo !== undefined) nodo.textContent = testo;
  if (classe) nodo.className = classe;
  return nodo;
}

function segnala(testo) {
  elemento('attesa').hidden = true;
  elemento('avviso').textContent = testo;
  elemento('avviso').hidden = false;
}

function scriviStand(visite) {
  elemento('titolo-stand').textContent = `Il tuo stand: ${visite.codice_stand}`;
  elemento('descrizione').textContent = [
    `${Number(visite.mq).toLocaleString('it-IT')} m²`, visite.posizione, `padiglione ${visite.padiglione}`,
    `edizione ${visite.edizione}`,
  ].join(' · ');
}

function scriviRiepilogo(visite) {
  // A parità di visite vale il primo giorno, come per l'ora di punta calcolata dal server.
  const migliore = visite.per_giorno.reduce((a, b) => (b.visite > a.visite ? b : a));
  const punta = visite.ora_di_punta;
  const quanti = visite.per_giorno.length;
  const voci = [
    [numero(visite.totale), quanti === 1 ? 'visite in un giorno' : `visite in ${quanti} giorni`],
    [giornoBreve(migliore.data), `giorno di punta: ${numero(migliore.visite)} visite`],
    [`${giornoBreve(punta.data).split(' ')[0]} ${punta.ora}`, `ora di punta: ${giornoEsteso(punta.data)}`],
    [numero(punta.visite), "visite nell'ora di punta"],
  ];
  elemento('riepilogo').replaceChildren(...voci.map(([valore, etichetta]) => {
    const voce = crea('div');
    voce.append(crea('dt', etichetta), crea('dd', valore));
    return voce;
  }));
  elemento('riepilogo').hidden = false;
}

function scriviGiorni(visite) {
  const massimo = Math.max(...visite.per_giorno.map((g) => g.visite), 1);
  elemento('giorni').replaceChildren(...visite.per_giorno.map((g) => {
    const riga = crea('li');
    const barra = crea('div', undefined, 't');
    barra.setAttribute('aria-hidden', 'true');
    const piena = crea('i');
    piena.style.width = `${(g.visite / massimo) * 100}%`;
    barra.append(piena);
    riga.append(crea('span', giornoEsteso(g.data)), barra, crea('b', numero(g.visite)));
    return riga;
  }));
  elemento('per-giorno').hidden = false;
}

/** Le visite di ogni ora del giorno scelto; con «tutti» si sommano i giorni. Un'ora senza registrazioni manca. */
function perFascia(visite, scelta) {
  const somme = new Map();
  for (const riga of visite.per_ora) {
    if (scelta !== TUTTI && riga.data !== scelta) continue;
    const ora = Number(riga.ora.slice(0, 2));
    somme.set(ora, (somme.get(ora) ?? 0) + riga.visite);
  }
  return somme;
}

function disegnaOre(visite, scelta) {
  // L'asse è lo stesso per tutti i giorni, dalla prima all'ultima ora registrata nell'edizione.
  const registrate = visite.per_ora.map((riga) => Number(riga.ora.slice(0, 2)));
  const prima = Math.min(...registrate);
  const ore = Array.from({ length: Math.max(...registrate) - prima + 1 }, (_, i) => prima + i);
  const somme = perFascia(visite, scelta);
  const massimo = Math.max(...somme.values(), 1);
  elemento('ore').replaceChildren(...ore.map((ora) => {
    const quante = somme.get(ora);
    const voce = crea('li', undefined, quante === massimo ? 'punta' : undefined);
    voce.setAttribute('aria-label', quante === undefined ? `Ore ${ora}: nessun dato` : `Ore ${ora}: ${quante} visite`);
    const colonna = crea('div', undefined, 'colonna');
    colonna.setAttribute('aria-hidden', 'true');
    colonna.append(crea('em', quante === undefined ? '–' : numero(quante)));
    if (quante !== undefined) {
      const piena = crea('i');
      // 82%: il resto dell'altezza serve al numero sopra la barra.
      piena.style.height = `${(quante / massimo) * 82}%`;
      colonna.append(piena);
    }
    const etichetta = crea('span', String(ora));
    etichetta.setAttribute('aria-hidden', 'true');
    voce.append(colonna, etichetta);
    return voce;
  }));
}

function scriviOre(visite) {
  const selettore = elemento('giorno');
  selettore.replaceChildren(
    new Option('Tutti i giorni', TUTTI),
    ...visite.per_giorno.map((g) => new Option(giornoEsteso(g.data), g.data)),
  );
  selettore.addEventListener('change', () => disegnaOre(visite, selettore.value));
  disegnaOre(visite, selettore.value);
  elemento('per-ora').hidden = false;
}

function mostra(visite) {
  elemento('attesa').hidden = true;
  scriviStand(visite);
  elemento('stand').hidden = false;
  elemento('promessa').hidden = false;
  // Uno stand senza registrazioni non ha zero visite: non ha il dato.
  if (visite.nessun_dato) {
    elemento('nessun-dato-testo').textContent =
      `Per il tuo stand non ci sono visite registrate nell'edizione ${visite.edizione}.`;
    elemento('nessun-dato').hidden = false;
    return;
  }
  scriviRiepilogo(visite);
  scriviGiorni(visite);
  scriviOre(visite);
}

async function avvia() {
  const sessione = await chiama('/web/sessione');
  if (sessione.stato === 401 || sessione.corpo?.deve_cambiare_password) return location.replace(PAGINA_DI_ACCESSO);
  if (sessione.stato !== 200) return segnala(messaggioDi(sessione));
  elemento('nome').textContent = sessione.corpo.nome;
  elemento('chi').hidden = false;

  const risposta = await chiama('/api/espositori/me/visite');
  if (risposta.stato === 401) return location.replace(PAGINA_DI_ACCESSO);
  if (risposta.stato !== 200) return segnala(messaggioDi(risposta));
  mostra(risposta.corpo);
}

elemento('esci').addEventListener('click', esci);
avvia();
