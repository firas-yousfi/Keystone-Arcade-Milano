// M2 - T8 Â· Aggancio dei contratti 2024 all'anagrafica degli espositori.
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


// I numeri che la task chiede di ritrovare (Â«Fatto quandoÂ»). Se i dati ne danno altri, ci si ferma.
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

// Apre lo zip e restituisce i file che contiene (nome â†’ contenuto). Legge l'elenco dei file
// che sta in fondo all'archivio, con la posizione e il tipo di compressione di ognuno.
function leggiZip(percorso) {
  const buf = readFileSync(percorso);
  let fine = buf.length - 22;
  while (fine >= 0 && buf.readUInt32LE(fine) !== 0x06054b50) fine--; // firma di fine elenco
  if (fine < 0) throw new Error(`${percorso} non Ã¨ un file xlsx (zip) leggibile`);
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

// Il valore di un attributo XML, per esempio r="B2" â†’ B2.
function attributo(attributi, nome) {
  const m = attributi.match(new RegExp(`(?:^|\\s)${nome}="([^"]*)"`));
  return m ? m[1] : undefined;
}

// Il testo dentro uno o piÃ¹ <t>â€¦</t>, senza le indicazioni di pronuncia (<rPh>).
function testoDi(xml) {
  return [...xml.replace(/<rPh\b[\s\S]*?<\/rPh>/g, '').matchAll(/<t(?:\s[^>]*)?>([\s\S]*?)<\/t>/g)]
    .map((t) => decodifica(t[1])).join('');
}

// Â«AB7Â» â†’ 27: il numero della colonna di una cella, contato da zero.
function numeroColonna(riferimento) {
  let n = 0;
  for (const lettera of riferimento.replace(/\d+$/, '')) n = n * 26 + (lettera.charCodeAt(0) - 64);
  return n - 1;
}

// Apre l'xlsx e restituisce una funzione che dÃ  le righe di un foglio come oggetti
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
  // Da nome del foglio (Â«ContrattiÂ») al file XML che lo contiene.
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


const { mkdirSync } = await import('node:fs');

const planimetria = righe('Planimetria', [
  'codice_stand', 'padiglione', 'mq', 'posizione', 'attivo_dal'
]);
const listino = righe('Listino_2026', [
  'codice', 'voce', 'unita', 'prezzo_unitario_eur', 'disponibilita', 'note'
]);
const righeContratto = righe('Righe_contratto', [
  'id_contratto', 'riga', 'codice_voce', 'descrizione',
  'quantita', 'prezzo_unitario_eur', 'importo_eur'
]);

const cartellaOutput = fileURLToPath(new URL('./output/', import.meta.url));
mkdirSync(cartellaOutput, { recursive: true });

console.log('Lettura completata:', {
  espositori: espositori.length,
  stand: planimetria.length,
  listino: listino.length,
  contratti: contratti.length,
  righeContratto: righeContratto.length
});

const fs = await import('node:fs');

const parseCsv = (s) => {
  const out = [];
  let row = [], cell = '', quoted = false;
  for (let i = 0; i < s.length; i++) {
    const c = s[i];
    if (c === '"' && quoted && s[i + 1] === '"') { cell += '"'; i++; }
    else if (c === '"') quoted = !quoted;
    else if (c === ',' && !quoted) { row.push(cell); cell = ''; }
    else if ((c === '\n' || c === '\r') && !quoted) {
      if (c === '\r' && s[i + 1] === '\n') i++;
      row.push(cell); cell = '';
      if (row.some(x => x !== '')) out.push(row);
      row = [];
    } else cell += c;
  }
  if (cell || row.length) { row.push(cell); out.push(row); }
  const [head, ...body] = out;
  return body.map(r => Object.fromEntries(head.map((h, i) => [h, r[i] ?? ''])));
};

const csv = (rows, columns) => {
  const esc = v => {
    if (v === null || v === undefined) return '';
    const s = String(v);
    return /[",\r\n]/.test(s) ? '"' + s.replace(/"/g, '""') + '"' : s;
  };
  return [columns.join(','), ...rows.map(r => columns.map(c => esc(r[c])).join(','))].join('\r\n') + '\r\n';
};

const salva = (nome, rows, columns) => {
  fs.writeFileSync(
    new URL(`./output/${nome}.csv`, import.meta.url),
    csv(rows, columns),
    'utf8'
  );
};

const data = v => {
  if (!v) return null;
  const n = Number(v);
  if (!Number.isFinite(n)) throw new Error(`Data Excel non valida: ${v}`);
  return new Date(Date.UTC(1899, 11, 30) + n * 86400000).toISOString().slice(0, 10);
};
const numero = v => v === '' || v == null ? null : Number(v);
const arrotonda = n => Math.round((n + Number.EPSILON) * 100) / 100;

const espositoriMap = new Map(espositori.map(e => [e.id_espositore, e]));
const standMap = new Map(planimetria.map(s => [s.codice_stand, s]));
const agganciRaw = parseCsv(fs.readFileSync(FILE_CSV, 'utf8'));
const agganciMap = new Map(agganciRaw.map(a => [a.id_contratto, a]));

const espositoriPuliti = espositori.map(e => ({ ...e }));
const standPuliti = planimetria.map(s => ({
  codice_stand: s.codice_stand,
  codice_padiglione: s.padiglione,
  mq: numero(s.mq),
  posizione: s.posizione.toLowerCase(),
  attivo_dal: numero(s.attivo_dal)
}));

const listinoPulito = listino.map(v => {
  const codice = v.codice;
  const categoria = codice.startsWith('SPAZIO') ? 'area'
    : codice.startsWith('MAGG') ? 'maggiorazione'
    : codice.startsWith('EX') ? 'extra'
    : codice.startsWith('SP') ? 'sponsorizzazione'
    : codice.startsWith('COND') ? 'condizione' : null;
  if (!categoria) throw new Error(`Categoria listino sconosciuta: ${codice}`);
  const percentuale = categoria === 'maggiorazione' ||
    codice === 'COND-ACCONTO' ? numero(v.prezzo_unitario_eur) : null;
  return {
    edizione: 2026,
    codice,
    voce: v.voce,
    unita: v.unita,
    prezzo_unitario_eur: percentuale === null ? numero(v.prezzo_unitario_eur) : null,
    disponibilita: v.disponibilita || null,
    note: v.note || null,
    categoria,
    percentuale
  };
});

const contrattiPuliti = contratti.map(c => {
  const aggancio = c.edizione === '2024' ? agganciMap.get(c.id_contratto) : null;
  const idEspositore = c.edizione === '2024'
    ? aggancio?.id_espositore
    : c.id_espositore;
  if (!idEspositore || !espositoriMap.has(idEspositore))
    throw new Error(`Espositore non collegato: ${c.id_contratto}`);
  const espositore = espositoriMap.get(idEspositore);
  if (!standMap.has(c.codice_stand))
    throw new Error(`Stand inesistente: ${c.id_contratto} / ${c.codice_stand}`);
  return {
    id_contratto: c.id_contratto,
    edizione: numero(c.edizione),
    id_espositore: idEspositore,
    partita_iva: c.partita_iva || espositore.partita_iva || null,
    codice_stand: c.codice_stand,
    data_firma: data(c.data_firma),
    imponibile_listino_eur: numero(c.imponibile_listino_eur),
    sconto_pct: numero(c.sconto_pct),
    imponibile_eur: numero(c.imponibile_eur),
    rinnovo: c.rinnovo === '1',
    stato: 'firmato',
    chiusore: null,
    approvato_da: null,
    commento_approvazione: null
  };
});

const righePulite = righeContratto.map(r => {
  const contratto = contratti.find(c => c.id_contratto === r.id_contratto);
  if (!contratto) throw new Error(`Contratto mancante per riga ${r.id_contratto}`);
  let codice = r.codice_voce;
  if (codice === 'SPAZIO') {
    const stand = standMap.get(contratto.codice_stand);
    codice = `SPAZIO-${stand.padiglione}`;
  }
  if (codice === 'MAGG') {
    const stand = standMap.get(contratto.codice_stand);
    codice = `MAGG-${stand.posizione.toUpperCase()}`;
  }
  return {
    id_contratto: r.id_contratto,
    riga: numero(r.riga),
    codice_voce: codice,
    descrizione: r.descrizione,
    quantita: numero(r.quantita),
    prezzo_unitario_eur: numero(r.prezzo_unitario_eur),
    importo_eur: numero(r.importo_eur)
  };
});

const quarantenaPagamenti = [];
const pagamentiPuliti = [];

for (const c of contratti) {
  const imponibile = Number(c.imponibile_eur);
  const acconto = arrotonda(imponibile * 0.30);
  const saldo = arrotonda(imponibile - acconto);
  const dataAcconto = data(c.acconto_pagato_il);
  const dataSaldo = data(c.saldo_pagato_il);

  let anomaliaAcconto = null;
  if (!dataAcconto && dataSaldo) anomaliaAcconto = 'Q-COM-10';
  else if (dataAcconto && dataSaldo && dataAcconto > dataSaldo)
    anomaliaAcconto = 'Q-COM-12';

  if (anomaliaAcconto) {
    quarantenaPagamenti.push({
      id_contratto: c.id_contratto,
      tipo: 'acconto',
      codice_regola: anomaliaAcconto,
      scadenza: data(c.acconto_scadenza),
      pagato_il: dataAcconto,
      motivo: anomaliaAcconto === 'Q-COM-10'
        ? 'Acconto senza data di pagamento mentre il saldo risulta pagato'
        : 'Acconto pagato dopo il saldo'
    });
  }

  if (!anomaliaAcconto) pagamentiPuliti.push({
    id_contratto: c.id_contratto,
    tipo: 'acconto',
    scadenza: data(c.acconto_scadenza),
    importo_previsto_eur: acconto,
    pagato_il: dataAcconto,
    importo_eur: null
  });
  pagamentiPuliti.push({
    id_contratto: c.id_contratto,
    tipo: 'saldo',
    scadenza: data(c.saldo_scadenza),
    importo_previsto_eur: saldo,
    pagato_il: dataSaldo,
    importo_eur: null
  });
}

salva('espositori', espositoriPuliti,
  ['id_espositore','ragione_sociale','partita_iva','settore','citta','referente','email_referente']);
salva('stand', standPuliti,
  ['codice_stand','codice_padiglione','mq','posizione','attivo_dal']);
salva('listino', listinoPulito,
  ['edizione','codice','voce','unita','prezzo_unitario_eur','disponibilita','note','categoria','percentuale']);
salva('contratti', contrattiPuliti,
  ['id_contratto','edizione','id_espositore','partita_iva','codice_stand','data_firma','imponibile_listino_eur','sconto_pct','imponibile_eur','rinnovo','stato','chiusore','approvato_da','commento_approvazione']);
salva('righe_contratto', righePulite,
  ['id_contratto','riga','codice_voce','descrizione','quantita','prezzo_unitario_eur','importo_eur']);
salva('pagamenti', pagamentiPuliti,
  ['id_contratto','tipo','scadenza','importo_previsto_eur','pagato_il','importo_eur']);
salva('quarantena_pagamenti', quarantenaPagamenti,
  ['id_contratto','tipo','codice_regola','scadenza','pagato_il','motivo']);

console.log('FILE GENERATI');
console.log({
  espositori: espositoriPuliti.length,
  stand: standPuliti.length,
  listino: listinoPulito.length,
  contratti: contrattiPuliti.length,
  righeContratto: righePulite.length,
  pagamenti: pagamentiPuliti.length,
  quarantene: quarantenaPagamenti.length
});

const idAccontiInQuarantena = new Set(
  quarantenaPagamenti.map(q => q.id_contratto)
);

const pagamentiSenzaAnomalie = pagamentiPuliti.filter(p =>
  !(p.tipo === 'acconto' && idAccontiInQuarantena.has(p.id_contratto))
);

const saldiTardivi = contratti
  .filter(c => {
    const apertura = c.edizione === '2024' ? '2024-12-20' : '2025-12-19';
    const saldoPagato = data(c.saldo_pagato_il);
    return saldoPagato && saldoPagato > apertura;
  })
  .map(c => ({
    id_contratto: c.id_contratto,
    edizione: c.edizione,
    saldo_pagato_il: data(c.saldo_pagato_il)
  }));

salva('pagamenti', pagamentiSenzaAnomalie,
  ['id_contratto','tipo','scadenza','importo_previsto_eur','pagato_il','importo_eur']);

salva('controllo_saldi_tardivi', saldiTardivi,
  ['id_contratto','edizione','saldo_pagato_il']);

console.log('RIEPILOGO CORRETTO', {
  pagamentiPuliti: pagamentiSenzaAnomalie.length,
  pagamentiInQuarantena: quarantenaPagamenti.length,
  saldiTardivi: saldiTardivi.length,
  saldiTardivi2024: saldiTardivi.filter(x => x.edizione === '2024').length,
  saldiTardivi2025: saldiTardivi.filter(x => x.edizione === '2025').length
});


const metodiAggancio = {
  nome: 'nome_uguale',
  'nome-senza-forma': 'senza_forma_giuridica',
  'a-mano': 'stesso_stand_2025',
  cliente: 'conferma_cliente'
};

const agganciPuliti = agganciRaw.map(a => ({
  id_contratto: a.id_contratto,
  id_espositore: a.id_espositore,
  metodo: metodiAggancio[a.metodo],
  codice_regola: a.metodo === 'nome' ? 'Q-COM-04'
    : a.metodo === 'nome-senza-forma' ? 'Q-COM-05' : '',
  verificato: a.verifica === 'ok'
}));

salva('agganci_contratti_2024',
  agganciPuliti,
  ['id_contratto','id_espositore','metodo','codice_regola','verificato']);

console.log('AGGANCI 2024:', agganciPuliti.length);
