// Il contrasto del tema F delle pagine interne (M9 - T28). Legge i colori da src/main/resources/static/css/tema-f.css
// e calcola, con la formula delle WCAG 2.2, il rapporto di ogni coppia testo/fondo che le pagine usano davvero.
// Solo Node, senza librerie. Si lancia dalla cartella api/arcade:
//
//   node contrasto-tema-f.mjs
//
// Stampa una riga per coppia ed esce con 1 se una coppia è sotto il suo minimo: 4,5:1 per il testo normale, 3:1 per
// il testo grande (i numeri del cruscotto) e per i bordi dei campi (WCAG 1.4.11).
import { readFileSync } from 'node:fs';

const css = readFileSync(new URL('./src/main/resources/static/css/tema-f.css', import.meta.url), 'utf8');

// Le variabili «--nome: #RRGGBB;» del tema; le altre (caratteri, ombre) non sono colori e si saltano.
const colori = {};
for (const [, nome, valore] of css.matchAll(/--([a-z0-9-]+):\s*(#[0-9A-Fa-f]{6})\s*;/g)) colori[nome] = valore;

// Luminanza relativa di un colore #RRGGBB (WCAG 2.2, definizione di «relative luminance»).
function luminanza(esadecimale) {
  const [r, g, b] = [1, 3, 5].map((i) => parseInt(esadecimale.slice(i, i + 2), 16) / 255)
    .map((c) => (c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4));
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}
// Rapporto di contrasto: (chiaro + 0,05) / (scuro + 0,05), da 1:1 a 21:1.
function rapporto(a, b) {
  const [chiaro, scuro] = [luminanza(a), luminanza(b)].sort((x, y) => y - x);
  return (chiaro + 0.05) / (scuro + 0.05);
}

const TESTO = 4.5;
const GRANDE = 3;
// [testo o bordo, fondo, minimo, dove si vede]. Un nome è una variabile del tema; #FFFFFF è il bordo del focus.
const coppie = [
  ['ink', 'bg', TESTO, 'testo sul fondo della pagina e dentro i campi'],
  ['ink', 'surface', TESTO, 'testo nei riquadri'],
  ['ink', 'soft', TESTO, 'testo nei messaggi «fatto» della Gestione'],
  ['muted', 'bg', TESTO, 'note sul fondo della pagina'],
  ['muted', 'surface', TESTO, 'note, intestazioni delle tabelle, schede non scelte'],
  ['muted', 'soft', TESTO, 'note dentro i messaggi «fatto»'],
  ['surface', 'ink', TESTO, 'pulsanti, scelta attiva del cruscotto, fumetto del grafico'],
  ['accent', 'surface', TESTO, 'colonne del portale e linea della scheda scelta (grafica: qui si chiede di più del 3:1)'],
  ['crit', 'surface', TESTO, 'titolo «rifiutata» della scansione'],
  ['su-stato', 'crit', TESTO, 'avviso di soglia e stato «soglia superata» del cruscotto'],
  ['ok', 'surface', TESTO, 'stato «regolare» del cruscotto, titolo «registrata» della scansione'],
  ['warn', 'surface', TESTO, 'stato «affollato» del cruscotto'],
  ['p1', 'surface', GRANDE, 'riquadro e curva di P1 nel cruscotto'],
  ['p2', 'surface', GRANDE, 'riquadro e curva di P2 nel cruscotto'],
  ['p3', 'surface', GRANDE, 'riquadro e curva di P3 nel cruscotto'],
  ['line', 'bg', GRANDE, 'bordo dei campi sul fondo della pagina'],
  ['line', 'surface', GRANDE, 'bordo dei campi nei riquadri'],
  ['#FFFFFF', 'bg', GRANDE, 'bordo del focus sul fondo della pagina'],
  ['#FFFFFF', 'surface', GRANDE, 'bordo del focus nei riquadri'],
];

let sotto = 0;
for (const [davanti, dietro, minimo, dove] of coppie) {
  const a = davanti.startsWith('#') ? davanti : colori[davanti];
  const b = colori[dietro];
  if (!a || !b) {
    console.log(`MANCA  --${a ? dietro : davanti} in tema-f.css (${dove})`);
    sotto++;
    continue;
  }
  const r = rapporto(a, b);
  const esito = r >= minimo ? 'ok    ' : 'SOTTO ';
  if (r < minimo) sotto++;
  const nome = (x) => (x.startsWith('#') ? x : `--${x}`);
  console.log(`${esito}${r.toFixed(2).padStart(5)}:1 (minimo ${minimo}) ${nome(davanti)} su ${nome(dietro)}: ${dove}`);
}
console.log(sotto ? `${sotto} coppie sotto il minimo.` : `Tutte le ${coppie.length} coppie sono sopra il minimo.`);
process.exit(sotto ? 1 : 0);
