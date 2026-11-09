// M2 - T8 · Aggancio dei contratti 2024 all'anagrafica degli espositori.
// Legge in sola lettura dati/originali/ARCADE_Commerciale.xlsx (fogli Contratti ed Espositori)
// e scrive caricamento/commerciale/aggancio_contratti_2024.csv.
// Uso, dalla cartella caricamento:  node commerciale/aggancio-contratti-2024.mjs

import { readFileSync, writeFileSync } from 'node:fs';
import { inflateRawSync } from 'node:zlib';
import { fileURLToPath } from 'node:url';

// La radice del repository: due cartelle sopra questo file.
const RADICE = fileURLToPath(new URL('../../', import.meta.url));
const FILE_XLSX = RADICE + 'dati/originali/ARCADE_Commerciale.xlsx';
const FILE_CSV = RADICE + 'caricamento/commerciale/aggancio_contratti_2024.csv';


// Passo 3. I nove contratti che non si agganciano con i passi 1 e 2, ognuno con l'unico espositore
// a una lettera di distanza (analisi, Appendice A). Lo script controlla che il candidato sia davvero
// l'unico a una lettera e cerca la prova nel 2025: non si fida della tabella.
const CANDIDATI = {
  'C2024-0001': 'ESP013',
  'C2024-0028': 'ESP011',
  'C2024-0037': 'ESP095',
  'C2024-0046': 'ESP006',
  'C2024-0056': 'ESP036',
  'C2024-0064': 'ESP056',
  'C2024-0081': 'ESP035',
  'C2024-0082': 'ESP055',
  'C2024-0084': 'ESP104',
};

// I tre contratti senza prova nel 2025 che il cliente ha collegato lui il 5/11 (domanda C11, n. 18;
// docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md). Valgono solo se manca la prova.
const CONFERMATI_DAL_CLIENTE = new Set(['C2024-0028', 'C2024-0037', 'C2024-0056']);


// I numeri che la task chiede di ritrovare («Fatto quando»). Se i dati ne danno altri, ci si ferma.
const ATTESI = {
  contratti2024: 88,
  nome: 65,
  maiuscolo: 25,
  nomeSenzaForma: 14,
  aMano: 6,
  cliente: 3,
  daCollegare: 0,
  tornati: 70,
  persi: 18,
  persiEuro: 131210,
  nuovi: 40,
  nuoviEuro: 195684,
};

// ---------------------------------------------------------------------------------------------
// Lettura dell'xlsx (un archivio zip di file XML)

// Apre lo zip e restituisce i file che contiene (nome → contenuto). Legge l'elenco dei file
// che sta in fondo all'archivio, con la posizione e il tipo di compressione di ognuno.
function leggiZip(percorso) {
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

// Apre l'xlsx e restituisce una funzione che dà le righe di un foglio come oggetti
// { intestazione: valore }. I valori restano testo, come nel file.
function apriXlsx(percorso) {
  const zip = leggiZip(percorso);
  const testo = (nome) => {
    if (!zip.has(nome)) throw new Error(`nell'xlsx manca ${nome}`);
    return zip.get(nome).toString('utf8');
  };
  // Excel salva i testi una volta sola in sharedStrings.xml; le celle hanno solo il numero.
  const condivise = zip.has('xl/sharedStrings.xml')
    ? [...testo('xl/sharedStrings.xml').matchAll(/<si>([\s\S]*?)<\/si>/g)].map((m) => testoDi(m[1]))
    : [];
  // Da nome del foglio («Contratti») al file XML che lo contiene.
  const relazioni = new Map([...testo('xl/_rels/workbook.xml.rels').matchAll(/<Relationship\b([^>]*)>/g)]
    .map((m) => [attributo(m[1], 'Id'), attributo(m[1], 'Target')]));
  const fogli = new Map([...testo('xl/workbook.xml').matchAll(/<sheet\b([^>]*)>/g)].map((m) => {
    const destinazione = relazioni.get(attributo(m[1], 'r:id'));
    return [decodifica(attributo(m[1], 'name')),
      destinazione.startsWith('/') ? destinazione.slice(1) : 'xl/' + destinazione];
  }));

  return function righe(nomeFoglio, colonneNecessarie) {
    if (!fogli.has(nomeFoglio)) throw new Error(`nell'xlsx manca il foglio ${nomeFoglio}`);
    const tabella = [];
    for (const r of testo(fogli.get(nomeFoglio)).matchAll(/<row\b[^>]*?(?<!\/)>([\s\S]*?)<\/row>/g)) {
      const celle = [];
      let prossima = 0;
      for (const c of r[1].matchAll(/<c\b([^>]*?)(?:\/>|>([\s\S]*?)<\/c>)/g)) {
        const riferimento = attributo(c[1], 'r');
        const colonna = riferimento ? numeroColonna(riferimento) : prossima;
        const tipo = attributo(c[1], 't');
        const dentro = c[2] ?? '';
        const v = (dentro.match(/<v>([\s\S]*?)<\/v>/) || [])[1];
        if (tipo === 's') celle[colonna] = condivise[Number(v)]; // testo condiviso
        else if (tipo === 'inlineStr') celle[colonna] = testoDi(dentro); // testo nella cella
        else celle[colonna] = v === undefined ? '' : decodifica(v); // numero, VERO/FALSO (1/0)
        prossima = colonna + 1;
      }
      tabella.push(celle);
    }
    const [intestazioni = [], ...dati] = tabella;
    const nomi = intestazioni.map((x) => (x ?? '').trim());
    for (const colonna of colonneNecessarie) {
      if (!nomi.includes(colonna)) throw new Error(`nel foglio ${nomeFoglio} manca la colonna ${colonna}`);
    }
    return dati
      .filter((celle) => celle.some((x) => x !== undefined && x !== ''))
      .map((celle) => Object.fromEntries(nomi.map((nome, i) => [nome, (celle[i] ?? '').trim()])));
  };
}

// ---------------------------------------------------------------------------------------------
// Prova del pezzo 1: leggo i due fogli e conto le righe

const righe = apriXlsx(FILE_XLSX);
const espositori = righe('Espositori', ['id_espositore', 'ragione_sociale']);
const contratti = righe('Contratti',
  ['id_contratto', 'edizione', 'id_espositore', 'ragione_sociale', 'codice_stand', 'rinnovo', 'imponibile_eur']);
const contratti2024 = contratti.filter((c) => c.edizione === '2024')
  .sort((a, b) => a.id_contratto.localeCompare(b.id_contratto));
const contratti2025 = contratti.filter((c) => c.edizione === '2025');

// ---------------------------------------------------------------------------------------------
// Confronto dei nomi

// Passo 1 (Q-COM-04): minuscole, senza punti, spazi e altra punteggiatura.
// [^\p{L}\p{N}] vuol dire «ogni carattere che non è una lettera o una cifra»; g = tutti; u = Unicode.
const chiaveNome = (s) => s.toLowerCase().replace(/[^\p{L}\p{N}]/gu, '');

// Vero se il nome è scritto tutto in maiuscolo (e ha almeno una lettera).
const tuttoMaiuscolo = (s) => s === s.toUpperCase() && s !== s.toLowerCase();

// Costruisce l'indice dell'anagrafica: chiave → elenco degli espositori con quella chiave.
// È un elenco perché due espositori potrebbero avere la stessa chiave: in quel caso non si aggancia.
function indice(espositori, chiave) {
  const mappa = new Map();
  for (const e of espositori) {
    const k = chiave(e.ragione_sociale);
    mappa.set(k, [...(mappa.get(k) ?? []), e.id_espositore]);
  }
  return mappa;
}

// L'espositore della chiave, solo se è uno solo; altrimenti undefined (nessun aggancio).
const unico = (mappa, k) => (mappa.get(k)?.length === 1 ? mappa.get(k)[0] : undefined);

// ---------------------------------------------------------------------------------------------
// Aggancio

const perNome = indice(espositori, chiaveNome);
const esiti = new Map(); // id_contratto → { id_espositore, metodo, verifica }
let maiuscoliAgganciati = 0;

// Passo 1: nome uguale senza maiuscole, punti e spazi.
for (const c of contratti2024) {
  const id = unico(perNome, chiaveNome(c.ragione_sociale));
  if (!id) continue; // non trovato: ci pensa il passo 2
  esiti.set(c.id_contratto, { id_espositore: id, metodo: 'nome', verifica: 'ok' });
  if (tuttoMaiuscolo(c.ragione_sociale)) maiuscoliAgganciati++;
}

// Passo 2 (Q-COM-05): come il passo 1, dopo aver tolto in fondo al nome la forma giuridica.
// La regola, pezzo per pezzo:
//   (^|[\s,])            prima della forma c'è uno spazio o una virgola (o l'inizio del nome):
//                        così «Pegasas» non perde «sas»
//   s\.?\s*r\.?\s*l\.?\s*s   S.r.l.s. con o senza punti e spazi (anche srls); poi, allo stesso modo,
//                        S.r.l., S.p.A., APS, S.a.s., S.n.c.
//   \.?\s*$              eventuale punto finale e spazi, poi la fine del nome ($)
//   i                    maiuscole e minuscole uguali
const FORMA_GIURIDICA =
  /(^|[\s,])(s\.?\s*r\.?\s*l\.?\s*s|s\.?\s*r\.?\s*l|s\.?\s*p\.?\s*a|a\.?\s*p\.?\s*s|s\.?\s*a\.?\s*s|s\.?\s*n\.?\s*c)\.?\s*$/i;
const chiaveSenzaForma = (s) => chiaveNome(s.trim().replace(FORMA_GIURIDICA, ''));

const perNomeSenzaForma = indice(espositori, chiaveSenzaForma);

// Passo 2: solo sui contratti che il passo 1 non ha agganciato.
for (const c of contratti2024) {
  if (esiti.has(c.id_contratto)) continue; // già agganciato al passo 1
  const id = unico(perNomeSenzaForma, chiaveSenzaForma(c.ragione_sociale));
  if (id) esiti.set(c.id_contratto, { id_espositore: id, metodo: 'nome-senza-forma', verifica: 'ok' });
}

const conta = (metodo) => [...esiti.values()].filter((e) => e.metodo === metodo).length;

// Quante lettere bisogna aggiungere, togliere o cambiare per passare da a a b
// (distanza di Levenshtein). Esempio: «gear» → «gears» = 1 (una lettera aggiunta).
function distanza(a, b) {
  let prima = Array.from({ length: b.length + 1 }, (_, j) => j);
  for (let i = 1; i <= a.length; i++) {
    const riga = [i];
    for (let j = 1; j <= b.length; j++) {
      riga[j] = Math.min(
        prima[j] + 1, // tolgo una lettera
        riga[j - 1] + 1, // aggiungo una lettera
        prima[j - 1] + (a[i - 1] === b[j - 1] ? 0 : 1), // tengo o cambio una lettera
      );
    }
    prima = riga;
  }
  return prima[b.length];
}

// `rinnovo` nel foglio è VERO/FALSO di Excel (letto come 1/0) o testo 1/0 (Q-COM-15).
const vero = (valore) => ['1', 'true', 'vero'].includes(String(valore).toLowerCase());

// Passo 3: i residui. Si collega solo con la prova (stesso stand nel 2025 con rinnovo = 1) o con la
// conferma del cliente; altrimenti «da-collegare», senza espositore (quarantena del collegamento, Q-COM-06).
const residui = [];
for (const c of contratti2024) {
  if (esiti.has(c.id_contratto)) continue;
  const candidato = CANDIDATI[c.id_contratto];
  // Gli espositori a una lettera di distanza, con o senza forma giuridica.
  const vicini = espositori
    .filter((e) => Math.min(
      distanza(chiaveNome(c.ragione_sociale), chiaveNome(e.ragione_sociale)),
      distanza(chiaveSenzaForma(c.ragione_sociale), chiaveSenzaForma(e.ragione_sociale))) === 1)
    .map((e) => e.id_espositore);
  // La prova: un contratto 2025 del candidato, sullo stesso stand, con rinnovo = 1.
  const prova = candidato !== undefined && contratti2025.some((k) =>
    k.id_espositore === candidato && vero(k.rinnovo) && k.codice_stand === c.codice_stand);
  let esito;
  if (candidato && prova) esito = { id_espositore: candidato, metodo: 'a-mano', verifica: 'ok' };
  else if (candidato && CONFERMATI_DAL_CLIENTE.has(c.id_contratto)) {
    esito = { id_espositore: candidato, metodo: 'cliente', verifica: 'ok' };
  } else esito = { id_espositore: '', metodo: 'nessuno', verifica: 'da-collegare' };
  esiti.set(c.id_contratto, esito);
  residui.push({ contratto: c, candidato, vicini, prova, esito });
}

console.log('I residui dei passi 1 e 2:');
for (const r of residui) {
  console.log(`  ${r.contratto.id_contratto}  stand ${r.contratto.codice_stand}  candidato ${r.candidato ?? '-'}` +
    `  a una lettera: ${r.vicini.join(', ') || 'nessuno'}  prova 2025: ${r.prova ? 'sì' : 'no'}` +
    `  →  ${r.esito.metodo}, ${r.esito.verifica}`);
}

// ---------------------------------------------------------------------------------------------
// Controlli

const controlli = [];
const controlla = (riuscito, descrizione) => controlli.push({ riuscito, descrizione });

// I conteggi per passo.
controlla(contratti2024.length === ATTESI.contratti2024,
  `contratti 2024: ${contratti2024.length} (attesi ${ATTESI.contratti2024})`);
controlla(contratti2024.every((c) => c.id_espositore === ''),
  'nessun contratto 2024 ha già un id_espositore nel foglio');
controlla(conta('nome') === ATTESI.nome, `passo 1, per nome: ${conta('nome')} (attesi ${ATTESI.nome})`);
controlla(maiuscoliAgganciati === ATTESI.maiuscolo,
  `passo 1, di cui scritti tutti in maiuscolo: ${maiuscoliAgganciati} (attesi ${ATTESI.maiuscolo})`);
controlla(conta('nome-senza-forma') === ATTESI.nomeSenzaForma,
  `passo 2, senza forma giuridica: ${conta('nome-senza-forma')} (attesi ${ATTESI.nomeSenzaForma})`);
controlla(conta('a-mano') === ATTESI.aMano, `passo 3, a mano con la prova: ${conta('a-mano')} (attesi ${ATTESI.aMano})`);
controlla(conta('cliente') === ATTESI.cliente,
  `passo 3, confermati dal cliente: ${conta('cliente')} (attesi ${ATTESI.cliente})`);
controlla(conta('nessuno') === ATTESI.daCollegare,
  `da collegare: ${conta('nessuno')} (attesi ${ATTESI.daCollegare})`);

// Ogni residuo ha un solo espositore a una lettera, ed è il candidato dell'analisi.
for (const r of residui) {
  controlla(r.candidato !== undefined && r.vicini.length === 1 && r.vicini[0] === r.candidato,
    `${r.contratto.id_contratto}: l'unico espositore a una lettera è ${r.candidato ?? '(nessun candidato)'}` +
    ` (trovati: ${r.vicini.join(', ') || 'nessuno'})`);
}

// Passo 5 della task: nessun espositore su due contratti 2024, e tutti esistono in Espositori.
const agganciati = [...esiti.values()].filter((e) => e.id_espositore !== '').map((e) => e.id_espositore);
const ripetuti = [...new Set(agganciati.filter((id, i) => agganciati.indexOf(id) !== i))];
controlla(ripetuti.length === 0, `nessun id_espositore su due contratti 2024 (ripetuti: ${ripetuti.join(', ') || 'nessuno'})`);
const anagrafica = new Set(espositori.map((e) => e.id_espositore));
const sconosciuti = agganciati.filter((id) => !anagrafica.has(id));
controlla(sconosciuti.length === 0,
  `ogni id_espositore esiste nel foglio Espositori (mancanti: ${sconosciuti.join(', ') || 'nessuno'})`);

// Passo 6 della task: prova incrociata con il 2025, nei due sensi.
const espositori2024 = new Set(agganciati);
const espositori2025 = new Set(contratti2025.map((c) => c.id_espositore));
const rinnovi = contratti2025.filter((c) => vero(c.rinnovo));
const rinnoviSenza2024 = rinnovi.filter((c) => !espositori2024.has(c.id_espositore));
controlla(rinnoviSenza2024.length === 0,
  `ogni contratto 2025 con rinnovo = 1 ha l'espositore agganciato nel 2024` +
  ` (senza: ${rinnoviSenza2024.map((c) => c.id_contratto).join(', ') || 'nessuno'})`);
const tornatiSenzaRinnovo = contratti2025.filter((c) => espositori2024.has(c.id_espositore) && !vero(c.rinnovo));
controlla(tornatiSenzaRinnovo.length === 0,
  `ogni espositore del 2024 che torna nel 2025 ha rinnovo = 1` +
  ` (senza: ${tornatiSenzaRinnovo.map((c) => c.id_contratto).join(', ') || 'nessuno'})`);
const tornati = [...espositori2024].filter((id) => espositori2025.has(id)).length;
controlla(tornati === ATTESI.tornati && rinnovi.length === ATTESI.tornati,
  `espositori nel 2024 e nel 2025: ${tornati}; contratti 2025 con rinnovo = 1: ${rinnovi.length} (attesi ${ATTESI.tornati})`);

// Chi non è tornato e chi è nuovo, con il valore (imponibile_eur).
const euro = (n) => Math.round(n).toLocaleString('it-IT') + ' €';
const somma = (lista) => lista.reduce((s, c) => s + Number(c.imponibile_eur), 0);
const persi = contratti2024.filter((c) => !espositori2025.has(esiti.get(c.id_contratto).id_espositore));
const nuovi = contratti2025.filter((c) => !espositori2024.has(c.id_espositore));
controlla(persi.length === ATTESI.persi && Math.round(somma(persi)) === ATTESI.persiEuro,
  `contratti 2024 senza un 2025: ${persi.length}, ${euro(somma(persi))} (attesi ${ATTESI.persi}, ${euro(ATTESI.persiEuro)})`);
controlla(nuovi.length === ATTESI.nuovi && Math.round(somma(nuovi)) === ATTESI.nuoviEuro,
  `contratti 2025 di espositori nuovi: ${nuovi.length}, ${euro(somma(nuovi))} (attesi ${ATTESI.nuovi}, ${euro(ATTESI.nuoviEuro)})`);

console.log('\nControlli:');
for (const c of controlli) console.log(`  ${c.riuscito ? 'ok' : 'NO'}  ${c.descrizione}`);

// Con --campione stampa dieci contratti da verificare a mano nell'xlsx (passo 7 della task):
// per ogni metodo i primi in ordine di codice; fra quelli per nome uno in maiuscolo e due no.
if (process.argv.includes('--campione')) {
  const perMetodo = (metodo) => contratti2024.filter((c) => esiti.get(c.id_contratto).metodo === metodo);
  const campione = [
    ...perMetodo('nome').filter((c) => tuttoMaiuscolo(c.ragione_sociale)).slice(0, 1),
    ...perMetodo('nome').filter((c) => !tuttoMaiuscolo(c.ragione_sociale)).slice(0, 2),
    ...perMetodo('nome-senza-forma').slice(0, 3),
    ...perMetodo('a-mano').slice(0, 2),
    ...perMetodo('cliente').slice(0, 2),
  ];
  console.log('\nCampione da verificare a mano:');
  for (const c of campione) {
    const e = esiti.get(c.id_contratto);
    console.log(`  ${c.id_contratto} → ${e.id_espositore}  (${e.metodo}, stand ${c.codice_stand}` +
      `${tuttoMaiuscolo(c.ragione_sociale) ? ', nome in maiuscolo' : ''})`);
  }
}

// ---------------------------------------------------------------------------------------------
// Scrittura del CSV, solo se tutti i controlli tornano

if (controlli.some((c) => !c.riuscito)) {
  console.log('\nQualche controllo non torna: il CSV non è stato scritto.');
  process.exit(1);
}

const csv = ['id_contratto,id_espositore,metodo,verifica',
  ...contratti2024.map((c) => {
    const e = esiti.get(c.id_contratto);
    return [c.id_contratto, e.id_espositore, e.metodo, e.verifica].join(',');
  })].join('\n') + '\n';
writeFileSync(FILE_CSV, csv);
console.log(`\nScritto caricamento/commerciale/aggancio_contratti_2024.csv (${contratti2024.length} righe).`);