// Lettura del file xlsx dei dati commerciali, senza librerie (un xlsx è un archivio zip di file XML).
// Le funzioni di lettura dello zip e dell'XML sono quelle di trasforma-commerciale.mjs (M2 - T9, Andrea Comin);
// qui in più ogni riga porta il suo numero nel foglio, che serve al grezzo e alla quarantena.
import { readFileSync } from 'node:fs';
import { inflateRawSync } from 'node:zlib';

// ---------------------------------------------------------------------------------------------
// Lettura dell'xlsx (un archivio zip di file XML)

// Apre lo zip e restituisce i file che contiene (nome → contenuto). Legge l'elenco dei file
// che sta in fondo all'archivio, con la posizione e il tipo di compressione di ognuno.
export function leggiZip(percorso) {
  const buf = readFileSync(percorso);
  let fine = buf.length - 22;
  while (fine >= 0 && buf.readUInt32LE(fine) !== 0x06054b50) fine--; // firma di fine elenco
  if (fine < 0) throw new Error(`${percorso} non è un file xlsx (zip) leggibile`);
  const quanti = buf.readUInt16LE(fine + 10);
  let p = buf.readUInt32LE(fine + 16);
  const file = new Map();
  for (let i = 0; i < quanti; i++) {
    if (buf.readUInt32LE(p) !== 0x02014b50) throw new Error('elenco dello zip non valido');
    const metodo = buf.readUInt16LE(p + 10);
    const dimensione = buf.readUInt32LE(p + 20);
    const lunghezzaNome = buf.readUInt16LE(p + 28);
    const lunghezzaExtra = buf.readUInt16LE(p + 30);
    const lunghezzaCommento = buf.readUInt16LE(p + 32);
    const locale = buf.readUInt32LE(p + 42);
    const nome = buf.toString('utf8', p + 46, p + 46 + lunghezzaNome);
    const inizio = locale + 30 + buf.readUInt16LE(locale + 26) + buf.readUInt16LE(locale + 28);
    const dati = buf.subarray(inizio, inizio + dimensione);
    if (metodo === 0) file.set(nome, dati); // non compresso
    else if (metodo === 8) file.set(nome, inflateRawSync(dati)); // compresso (deflate)
    else throw new Error(`${nome}: compressione ${metodo} non prevista`);
    p += 46 + lunghezzaNome + lunghezzaExtra + lunghezzaCommento;
  }
  return file;
}

// Trasforma &amp; &lt; ecc. dell'XML nei caratteri veri.
const ENTITA = { amp: '&', lt: '<', gt: '>', quot: '"', apos: "'" };
function decodifica(s) {
  return s.replace(/&(#x[0-9a-f]+|#\d+|amp|lt|gt|quot|apos);/gi, (_, e) =>
    e[0] !== '#' ? ENTITA[e.toLowerCase()]
      : String.fromCodePoint(e[1] === 'x' || e[1] === 'X' ? parseInt(e.slice(2), 16) : Number(e.slice(1))));
}

// Il valore di un attributo XML, per esempio r="B2" → B2.
function attributo(attributi, nome) {
  const m = attributi.match(new RegExp(`(?:^|\\s)${nome}="([^"]*)"`));
  return m ? m[1] : undefined;
}

// Il testo dentro uno o più <t>…</t>, senza le indicazioni di pronuncia (<rPh>).
function testoDi(xml) {
  return [...xml.replace(/<rPh\b[\s\S]*?<\/rPh>/g, '').matchAll(/<t(?:\s[^>]*)?>([\s\S]*?)<\/t>/g)]
    .map((t) => decodifica(t[1])).join('');
}

// «AB7» → 27: il numero della colonna di una cella, contato da zero.
function numeroColonna(riferimento) {
  let n = 0;
  for (const lettera of riferimento.replace(/\d+$/, '')) n = n * 26 + (lettera.charCodeAt(0) - 64);
  return n - 1;
}

// Apre l'xlsx e restituisce una funzione che dà le righe di un foglio. Ogni riga è
// { numero_riga, valori: { intestazione: testo }, celle: [testo…] }: `numero_riga` è il numero della riga nel
// foglio (la 1 è l'intestazione), i valori restano testo come nel file, e le righe del tutto vuote si saltano.
export function apriXlsx(percorso) {
  const zip = leggiZip(percorso);
  const testo = (nome) => {
    if (!zip.has(nome)) throw new Error(`nell'xlsx manca ${nome}`);
    return zip.get(nome).toString('utf8');
  };
  const condivise = zip.has('xl/sharedStrings.xml')
    ? [...testo('xl/sharedStrings.xml').matchAll(/<si>([\s\S]*?)<\/si>/g)].map((m) => testoDi(m[1]))
    : [];
  const relazioni = new Map([...testo('xl/_rels/workbook.xml.rels').matchAll(/<Relationship\b([^>]*)>/g)]
    .map((m) => [attributo(m[1], 'Id'), attributo(m[1], 'Target')]));
  const fogli = new Map([...testo('xl/workbook.xml').matchAll(/<sheet\b([^>]*)>/g)].map((m) => {
    const destinazione = relazioni.get(attributo(m[1], 'r:id'));
    return [decodifica(attributo(m[1], 'name')),
      destinazione.startsWith('/') ? destinazione.slice(1) : 'xl/' + destinazione];
  }));

  return function righe(nomeFoglio, colonneNecessarie = []) {
    if (!fogli.has(nomeFoglio)) throw new Error(`nell'xlsx manca il foglio ${nomeFoglio}`);
    const tabella = [];
    let numero = 0;
    for (const r of testo(fogli.get(nomeFoglio)).matchAll(/<row\b([^>]*?)(?<!\/)>([\s\S]*?)<\/row>/g)) {
      numero = attributo(r[1], 'r') ? Number(attributo(r[1], 'r')) : numero + 1;
      const celle = [];
      let prossima = 0;
      for (const c of r[2].matchAll(/<c\b([^>]*?)(?:\/>|>([\s\S]*?)<\/c>)/g)) {
        const riferimento = attributo(c[1], 'r');
        const colonna = riferimento ? numeroColonna(riferimento) : prossima;
        const tipo = attributo(c[1], 't');
        const dentro = c[2] ?? '';
        const v = (dentro.match(/<v>([\s\S]*?)<\/v>/) || [])[1];
        if (tipo === 's') celle[colonna] = condivise[Number(v)];
        else if (tipo === 'inlineStr') celle[colonna] = testoDi(dentro);
        else celle[colonna] = v === undefined ? '' : decodifica(v);
        prossima = colonna + 1;
      }
      tabella.push({ numero, celle });
    }
    const [intestazione = { celle: [] }, ...dati] = tabella;
    const nomi = intestazione.celle.map((x) => (x ?? '').trim());
    for (const colonna of colonneNecessarie) {
      if (!nomi.includes(colonna)) throw new Error(`nel foglio ${nomeFoglio} manca la colonna ${colonna}`);
    }
    return dati
      .filter(({ celle }) => celle.some((x) => x !== undefined && x !== ''))
      .map(({ numero: n, celle }) => ({
        numero_riga: n,
        valori: Object.fromEntries(nomi.map((nome, i) => [nome, (celle[i] ?? '').trim()])),
        celle: nomi.map((_, i) => (celle[i] ?? '').trim()),
      }));
  };
}
