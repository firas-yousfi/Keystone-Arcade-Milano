// Una curva di presenze in SVG, disegnata alla misura vera del riquadro (il testo resta nitido su ogni schermo), con
// il mirino che dice ora e valore al passaggio del mouse. Una serie per grafico, un solo asse.

// I valori arrivano da numeri e orari dell'API; nell'SVG non finisce nessun testo libero.
const migliaia = (n) => String(n).replace(/\B(?=(\d{3})+(?!\d))/g, '.');
const minuti = (ora) => Number(ora.slice(0, 2)) * 60 + Number(ora.slice(3, 5));
export const oraDi = (istante) => istante.slice(11, 16);

/** Il primo numero «tondo» non sotto il massimo: 1, 2, 2,5 o 5 per una potenza di dieci. */
function tondo(massimo) {
  if (massimo <= 0) return 1;
  const potenza = 10 ** Math.floor(Math.log10(massimo));
  return [1, 2, 2.5, 5, 10].map((m) => m * potenza).find((v) => v >= massimo);
}

/**
 * @param riquadro l'elemento che ospita il grafico (le sue misure decidono quelle del disegno)
 * @param punti    [{ ora: "13:30", valore: 123 }], in ordine di tempo
 * @param opzioni  chiusura "19:00"; massimo dell'asse (facoltativo); limite { valore, testo } (facoltativo);
 *                 segno: indice del punto da marcare con la sua etichetta (facoltativo)
 */
export function disegnaCurva(riquadro, punti, { chiusura, massimo, limite, segno } = {}) {
  const { width: larghezza, height: altezza } = riquadro.getBoundingClientRect();
  riquadro.replaceChildren();
  if (!punti.length || larghezza < 60 || altezza < 40) return;

  const sinistra = 56;
  const destra = 8;
  const alto = 20;
  const basso = 22;
  const inizio = minuti(punti[0].ora);
  const fine = Math.max(minuti(chiusura), minuti(punti.at(-1).ora), inizio + 60);
  const piu = massimo ?? tondo(Math.max(...punti.map((p) => p.valore)) * 1.08);
  const x = (ora) => sinistra + ((minuti(ora) - inizio) / (fine - inizio)) * (larghezza - sinistra - destra);
  const y = (valore) => alto + (1 - Math.min(valore, piu) / piu) * (altezza - alto - basso);
  const fondo = y(0);

  const parti = [];
  // In un riquadro basso l'etichetta di mezzo si sovrapporrebbe alle altre due.
  for (const quota of altezza - alto - basso < 70 ? [0, 1] : [0, 0.5, 1]) {
    const altezzaRiga = y(piu * quota);
    parti.push(`<line class="griglia" x1="${sinistra}" x2="${larghezza - destra}" y1="${altezzaRiga}" y2="${altezzaRiga}"/>`,
      `<text x="${sinistra - 8}" y="${altezzaRiga + 5}" text-anchor="end">${migliaia(Math.round(piu * quota))}</text>`);
  }
  const passoOre = larghezza < 700 ? 2 : 1;
  for (let ora = Math.ceil(inizio / 60); ora * 60 <= fine; ora += passoOre) {
    const dove = x(`${String(ora).padStart(2, '0')}:00`);
    parti.push(`<text x="${dove}" y="${altezza - 4}" text-anchor="middle">${ora}</text>`);
  }

  const traccia = punti.map((p) => `${x(p.ora).toFixed(1)},${y(p.valore).toFixed(1)}`).join(' L');
  parti.push(`<path class="area" d="M${x(punti[0].ora)},${fondo} L${traccia} L${x(punti.at(-1).ora)},${fondo} Z"/>`,
    `<path class="linea" d="M${traccia}"/>`);

  if (limite) {
    const altezzaRiga = y(limite.valore);
    parti.push(`<line class="limite" x1="${sinistra}" x2="${larghezza - destra}" y1="${altezzaRiga}" y2="${altezzaRiga}"/>`,
      `<text x="${larghezza - destra}" y="${altezzaRiga - 5}" text-anchor="end">${limite.testo}</text>`);
  }
  if (segno !== undefined && punti[segno]) {
    const p = punti[segno];
    const dove = x(p.ora);
    const ancora = dove > larghezza - 90 ? 'end' : dove < sinistra + 90 ? 'start' : 'middle';
    parti.push(`<circle class="segno" cx="${dove}" cy="${y(p.valore)}" r="6"/>`,
      `<text class="forte" x="${dove}" y="${Math.max(y(p.valore) - 11, 14)}" text-anchor="${ancora}">${p.ora} · ${migliaia(p.valore)}</text>`);
  }
  parti.push(`<line class="mirino" y1="${alto}" y2="${fondo}" visibility="hidden"/>`);

  riquadro.innerHTML = `<svg width="${larghezza}" height="${altezza}" aria-hidden="true">${parti.join('')}</svg>`;

  const mirino = riquadro.querySelector('.mirino');
  const fumetto = document.createElement('div');
  fumetto.className = 'fumetto';
  fumetto.hidden = true;
  riquadro.append(fumetto);

  riquadro.onpointermove = (evento) => {
    const dove = evento.clientX - riquadro.getBoundingClientRect().left;
    const vicino = punti.reduce((a, b) => (Math.abs(x(b.ora) - dove) < Math.abs(x(a.ora) - dove) ? b : a));
    mirino.setAttribute('x1', x(vicino.ora));
    mirino.setAttribute('x2', x(vicino.ora));
    mirino.setAttribute('visibility', 'visible');
    fumetto.textContent = `${vicino.ora} · ${migliaia(vicino.valore)}`;
    fumetto.style.left = `${Math.min(Math.max(x(vicino.ora), 60), larghezza - 60)}px`;
    fumetto.hidden = false;
  };
  riquadro.onpointerleave = () => {
    mirino.setAttribute('visibility', 'hidden');
    fumetto.hidden = true;
  };
}
