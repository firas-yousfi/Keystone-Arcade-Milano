// Prova dell'adattatore dei contatti 2025 (M2 - T12, scelta B del 16/11).
//
// Ricalcola dal CSV, con un codice che non usa quello di carica.mjs, quello che deve esserci nel database, riga per
// riga, e lo confronta con quello che c'è. Controlla soprattutto che l'e-mail non sia entrata da nessuna parte:
// cerca le e-mail del file (solo in memoria, mai stampate) in tutte le colonne di testo di tutto il database. Poi:
//   - rimette dei difetti (in una transazione che si annulla) e controlla che la prova se ne accorga;
//   - rilancia il caricamento e controlla che il database risulti identico;
//   - carica una COPIA del file, fuori da dati/originali/, con due righe inventate della stessa persona inventata
//     (e-mail `@esempio.invalid`): una senza consenso, in quarantena, e una utilizzabile, che diventa il suo primo
//     contatto in fiera.
// Alla fine ricarica il file vero: il database resta com'era.
//
//   node contatti/prova.mjs                solo i controlli sui dati caricati (sola lettura)
//   node contatti/prova.mjs --tutto        controlli, difetti, rilancio e righe inventate su una copia
//
// Nei messaggi non c'è mai un'e-mail o un dato di una persona: solo numeri, codici di riga e nomi di colonne.
import { mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';
import { RADICE, collega } from '../comune/database.mjs';
import { caricaFile } from './carica.mjs';

// ------------------------------------------------------------------ cosa dice la task (Novità del 16/11)
const DALLA_TASK = { righe: 1707, pulito: 1684, persone: 1666, quarantena: 23, q02: 9, q03: 14, indirizziRipetuti: 19, righeRipetute: 38, altri: 18 };
const PERCORSO = resolve(RADICE, 'dati', 'originali', 'contatti_stand_2025.csv');
const n = (v) => String(v).replace(/\B(?=(\d{3})+(?!\d))/g, '.');

// ------------------------------------------------------------------ cosa deve uscire dal file (secondo calcolo)
const lineeDi = (percorso) => readFileSync(percorso, 'utf8').split('\n').map((l) => l.replace(/\r$/, '')).filter((l) => l !== '');

// I minuti dall'inizio del 2025, per ordinare nel tempo senza usare il testo come fa carica.mjs.
const minuti = (t) => {
  const [g, o] = t.split(' ');
  const [, m, d] = g.split('-').map(Number);
  const [hh, mm] = o.split(':').map(Number);
  return ((Date.UTC(2025, m - 1, d) - Date.UTC(2025, 0, 1)) / 60000) + hh * 60 + mm;
};

function valuta(percorso) {
  const [intestazione, ...linee] = lineeDi(percorso);
  const col = Object.fromEntries(intestazione.split(',').map((c, i) => [c, i]));
  const righe = linee.map((linea, i) => {
    const c = linea.split(',');
    const x = {
      riga: i + 1, id: c[col.id_contatto], stand: c[col.codice_stand], espositore: c[col.id_espositore], istante: c[col.timestamp],
      persona: c[col.email].toLowerCase(), fascia: c[col.fascia_eta], provincia: c[col.provincia], consenso: c[col.consenso_marketing],
      interesse: c[col.interesse], regole: [],
    };
    // la riga del file senza la colonna email, nell'ordine del grezzo
    x.senzaEmail = c.filter((_, j) => j !== col.email).join(',');
    return x;
  });
  const conta = new Map();
  for (const x of righe) conta.set(x.persona, (conta.get(x.persona) ?? 0) + 1);
  const primo = new Map();
  for (const x of righe) {
    if (x.consenso !== 'SI') x.regole.push(['Q-CON-02', false, true]);
    if (x.fascia === '14-17') x.regole.push(['Q-CON-03', false, true]);
    x.quarantena = x.regole.length > 0;
    if (!x.quarantena) {
      const p = primo.get(x.persona);
      if (!p || minuti(x.istante) < minuti(p.istante) || (minuti(x.istante) === minuti(p.istante) && x.riga < p.riga)) primo.set(x.persona, x);
    }
  }
  for (const x of righe) {
    x.primo = !x.quarantena && primo.get(x.persona) === x;
    if (conta.get(x.persona) > 1) x.regole.push(['Q-CON-04', !x.quarantena && !x.primo, false]);
  }
  // Q-CON-05: dello stesso indirizzo presso lo stesso espositore vale solo il primo contatto utilizzabile.
  const contati = new Set();
  for (const x of righe.filter((y) => !y.quarantena).sort((a, b) => minuti(a.istante) - minuti(b.istante) || a.riga - b.riga)) {
    const chiave = x.persona + '|' + x.espositore;
    if (contati.has(chiave)) {
      x.regole = [['Q-CON-05', false, true], ...x.regole.map((r) => (r[0] === 'Q-CON-04' ? [r[0], false, false] : r))];
      x.quarantena = true;
    }
    contati.add(chiave);
  }
  return righe;
}

function riepilogo(righe) {
  const pulite = righe.filter((x) => !x.quarantena);
  const ripetute = righe.filter((x) => x.regole.some((r) => r[0] === 'Q-CON-04'));
  const regole = { 'Q-CON-01': { viste: 0, corrette: 0, quarantena: 0 }, 'Q-CON-05': { viste: 0, corrette: 0, quarantena: 0 } };
  for (const x of righe) for (const [c, corr, q] of x.regole) {
    regole[c] ??= { viste: 0, corrette: 0, quarantena: 0 };
    regole[c].viste++; regole[c].corrette += corr ? 1 : 0; regole[c].quarantena += q ? 1 : 0;
  }
  return {
    righe: righe.length, pulito: pulite.length, persone: pulite.filter((x) => x.primo).length, quarantena: righe.length - pulite.length,
    q02: regole['Q-CON-02'].quarantena, q03: regole['Q-CON-03'].quarantena,
    indirizziRipetuti: new Set(ripetute.map((x) => x.persona)).size, righeRipetute: ripetute.length,
    altri: pulite.filter((x) => !x.primo).length, regole,
  };
}

// ------------------------------------------------------------------ nessuna e-mail del file nel database
// Tutte le colonne di testo di tutte le tabelle dei sette schemi: i valori con «@», confrontati in memoria con le
// e-mail del file. Restituisce solo dove (tabella.colonna) e quanti, mai il valore.
async function emailNelDatabase(client, emailDelFile) {
  const { rows: colonne } = await client.query(
    `SELECT c.table_schema, c.table_name, c.column_name FROM information_schema.columns c
       JOIN information_schema.tables t USING (table_schema, table_name)
      WHERE t.table_type = 'BASE TABLE' AND c.data_type IN ('text', 'character varying', 'character')
        AND c.table_schema IN ('grezzo', 'pulito', 'quarantena', 'qualita', 'commerciale', 'accesso', 'kpi')`);
  const trovate = [];
  for (const { table_schema: s, table_name: t, column_name: c } of colonne) {
    const { rows } = await client.query(`SELECT lower(${client.escapeIdentifier(c)}) AS v FROM ${client.escapeIdentifier(s)}.${client.escapeIdentifier(t)} WHERE ${client.escapeIdentifier(c)} LIKE '%@%'`);
    const quante = rows.filter((r) => [...emailDelFile].some((e) => r.v.includes(e))).length;
    if (quante > 0) trovate.push(`${s}.${t}.${c} (${quante})`);
  }
  return { colonne: colonne.length, trovate };
}

// ------------------------------------------------------------------ i controlli sul database
async function controlli(client, ctx) {
  const esiti = [];
  const prova = (nome, ok, dettaglio = '') => esiti.push({ nome, ok: Boolean(ok), dettaglio: ok ? '' : dettaglio });
  const uno = async (sql, valori = []) => (await client.query(sql, valori)).rows[0];
  const { righe, r } = ctx;
  const a = DALLA_TASK;

  // le cifre della task, ricalcolate dal CSV (primo confronto)
  const diversi = Object.keys(a).filter((k) => r[k] !== a[k]);
  prova(`dal CSV: ${n(a.righe)} righe = ${n(a.pulito)} utilizzabili + ${a.quarantena} (${a.q02} senza consenso, ${a.q03} della fascia 14–17); ${n(a.persone)} persone; ${a.indirizziRipetuti} indirizzi in ${a.righeRipetute} righe`,
    diversi.length === 0, diversi.map((k) => `${k} ${r[k]} invece di ${a[k]}`).join(', '));

  // nessuna colonna email nelle tabelle nuove, nessun «@» nelle righe dei contatti, nessuna e-mail del file nel database
  const { rows: colEmail } = await client.query(
    "SELECT table_schema || '.' || table_name AS t FROM information_schema.columns WHERE (table_schema, table_name) IN (('grezzo', 'contatti_2025'), ('pulito', 'contatto')) AND column_name ILIKE '%mail%'");
  prova('grezzo.contatti_2025 e pulito.contatto non hanno una colonna per l\'e-mail', colEmail.length === 0, colEmail.map((x) => x.t).join(', '));
  const chiocciole = await uno(
    `SELECT (SELECT count(*) FROM grezzo.contatti_2025 g WHERE g::text LIKE '%@%')::int AS grezzo,
            (SELECT count(*) FROM pulito.contatto p WHERE p::text LIKE '%@%')::int AS pulito,
            (SELECT count(*) FROM quarantena.riga_quarantena q WHERE fonte = 'contatti_2025' AND q::text LIKE '%@%')::int AS quarantena`);
  prova('nessun «@» nel grezzo, nel pulito e nella quarantena dei contatti', chiocciole.grezzo + chiocciole.pulito + chiocciole.quarantena === 0, JSON.stringify(chiocciole));
  const ricerca = await emailNelDatabase(client, ctx.emailDaCercare);
  prova(`nessuna e-mail del file in tutto il database (${ricerca.colonne} colonne di testo controllate)`, ricerca.trovate.length === 0, ricerca.trovate.join(', '));

  // grezzo: il file senza la colonna email
  const { rows: grezzo } = await client.query(
    `SELECT numero_riga, concat_ws(',', id_contatto, codice_stand, id_espositore, istante, fascia_eta, provincia, consenso_marketing, interesse) AS riga
       FROM grezzo.contatti_2025 WHERE file_origine = 'contatti_stand_2025.csv' ORDER BY numero_riga`);
  const primaDiversa = grezzo.findIndex((g, i) => g.numero_riga !== i + 1 || g.riga !== righe[i]?.senzaEmail);
  prova(`grezzo.contatti_2025: ${n(a.righe)} righe, ognuna uguale alla riga del file senza l'e-mail (numero e testo)`,
    grezzo.length === a.righe && primaDiversa === -1, grezzo.length !== a.righe ? `nel grezzo ${grezzo.length} righe` : `la prima riga diversa è la ${primaDiversa + 1}`);

  // pulito: riga per riga
  const { rows: pulito } = await client.query(
    `SELECT id_contatto, edizione, codice_stand, id_espositore, to_char(istante AT TIME ZONE 'Europe/Rome', 'YYYY-MM-DD HH24:MI') AS istante,
            fascia_eta, provincia, interesse, primo_contatto_in_fiera, numero_riga
       FROM pulito.contatto ORDER BY numero_riga`);
  const attese = righe.filter((x) => !x.quarantena);
  const riga = (x) => [x.id, 2025, x.stand, x.espositore, x.istante, x.fascia, x.provincia, x.interesse, x.primo, x.riga].join('|');
  const rigaDb = (p) => [p.id_contatto, p.edizione, p.codice_stand, p.id_espositore, p.istante, p.fascia_eta, p.provincia, p.interesse, p.primo_contatto_in_fiera, p.numero_riga].join('|');
  const diversa = attese.findIndex((x, i) => !pulito[i] || riga(x) !== rigaDb(pulito[i]));
  prova(`pulito.contatto: ${n(attese.length)} contatti, ognuno con stand, espositore, istante in ora italiana, fascia, provincia, interesse e primo contatto attesi`,
    pulito.length === attese.length && diversa === -1,
    pulito.length !== attese.length ? `nel pulito ${pulito.length}, attesi ${attese.length}` : diversa === -1 ? '' : `riga ${attese[diversa].riga} diversa`);
  const p = await uno(`SELECT count(*)::int AS righe, count(*) FILTER (WHERE primo_contatto_in_fiera)::int AS persone,
                              count(*) FILTER (WHERE fascia_eta = '14-17')::int AS minori FROM pulito.contatto`);
  prova(`nel pulito ${n(a.pulito)} contatti: ${n(a.persone)} con primo_contatto_in_fiera = sì e ${a.altri} no; nessuno della fascia 14–17`,
    p.righe === a.pulito && p.persone === a.persone && p.righe - p.persone === a.altri && p.minori === 0, JSON.stringify(p));

  // quarantena e bilancio
  const { rows: q } = await client.query(
    "SELECT riga_grezza::int AS riga, codice_regola, contenuto_grezzo, motivo, tabella_grezza FROM quarantena.riga_quarantena WHERE fonte = 'contatti_2025' ORDER BY riga_grezza, codice_regola");
  const qAttese = righe.flatMap((x) => x.regole.filter((g) => g[2]).map((g) => `${x.riga}|${g[0]}|${x.senzaEmail}|grezzo.contatti_2025`));
  const qDb = q.map((x) => `${x.riga}|${x.codice_regola}|${x.contenuto_grezzo}|${x.tabella_grezza}`);
  prova(`quarantena: ${a.quarantena} voci, quelle attese (riga, regola, riga del file senza e-mail)`, JSON.stringify(qAttese) === JSON.stringify(qDb),
    `attese ${qAttese.length}, nel database ${qDb.length}`);
  const perRegola = Object.fromEntries(['Q-CON-02', 'Q-CON-03'].map((c) => [c, q.filter((x) => x.codice_regola === c).length]));
  prova(`quarantena: ${a.q02} Q-CON-02 (senza consenso) e ${a.q03} Q-CON-03 (fascia 14–17), ogni motivo quello della regola`,
    perRegola['Q-CON-02'] === a.q02 && perRegola['Q-CON-03'] === a.q03 && q.every((x) => x.motivo.startsWith(ctx.regole.get(x.codice_regola).motivo)),
    JSON.stringify(perRegola));
  const g = await uno('SELECT count(*)::int AS n FROM grezzo.contatti_2025');
  const righeInQ = new Set(q.map((x) => x.riga)).size;
  prova(`bilancio: grezzo ${n(a.righe)} = pulito ${n(a.pulito)} + quarantena ${a.quarantena}`, g.n === p.righe + righeInQ && g.n === a.righe && righeInQ === a.quarantena,
    `grezzo ${g.n}, pulito ${p.righe}, quarantena ${righeInQ}`);

  // contatori e regole
  const { rows: cont } = await client.query("SELECT codice_regola, righe_viste, righe_corrette, righe_in_quarantena FROM qualita.conteggio_regola WHERE fonte = 'contatti_2025' ORDER BY codice_regola");
  const contDiversi = ['Q-CON-01', 'Q-CON-02', 'Q-CON-03', 'Q-CON-04', 'Q-CON-05'].filter((c) => {
    const d = cont.find((x) => x.codice_regola === c);
    const e = r.regole[c] ?? { viste: 0, corrette: 0, quarantena: 0 };
    return !d || d.righe_viste !== e.viste || d.righe_corrette !== e.corrette || d.righe_in_quarantena !== e.quarantena;
  });
  prova('contatori: 5 regole Q-CON, viste · corrette · in quarantena come ricalcolate', cont.length === 5 && contDiversi.length === 0, `righe ${cont.length}; diverse: ${contDiversi.join(', ')}`);
  const regoleOk = ctx.regole.get('Q-CON-01')?.attiva === false
    && ['Q-CON-02', 'Q-CON-03'].every((c) => ctx.regole.get(c)?.trattamento === 'quarantena' && ctx.regole.get(c)?.attiva)
    && ctx.regole.get('Q-CON-04')?.trattamento === 'regola'
    && ctx.regole.get('Q-CON-05')?.trattamento === 'quarantena';
  const regoleDb = (await client.query("SELECT codice, trattamento, motivo, attiva FROM qualita.regola WHERE codice LIKE 'Q-CON-%' ORDER BY codice")).rows;
  prova('qualita.regola come nella nota del 16/11: Q-CON-01 non più attiva, Q-CON-02 e Q-CON-03 in quarantena, Q-CON-04 regola',
    regoleOk && JSON.stringify(regoleDb) === JSON.stringify([...ctx.regole.entries()].map(([codice, x]) => ({ codice, ...x }))), JSON.stringify(regoleDb));
  return esiti;
}

// Un'impronta di tutto quello che l'adattatore scrive, senza le date di lavoro (`caricato_il`, `calcolato_il`).
async function impronta(client) {
  const { rows: [r] } = await client.query(`
    SELECT md5(string_agg(x, E'\\n' ORDER BY x)) AS md5, count(*)::int AS righe FROM (
      SELECT 'g|' || concat_ws('|', file_origine, numero_riga, id_contatto, codice_stand, id_espositore, istante, fascia_eta, provincia, consenso_marketing, interesse) AS x FROM grezzo.contatti_2025
      UNION ALL SELECT 'p|' || concat_ws('|', id_contatto, edizione, codice_stand, id_espositore, extract(epoch FROM istante), fascia_eta, provincia, interesse, primo_contatto_in_fiera, numero_riga) FROM pulito.contatto
      UNION ALL SELECT 'q|' || concat_ws('|', id, fonte, riga_grezza, codice_regola, contenuto_grezzo, motivo, proposta, stato, extract(epoch FROM rilevata_il))
             FROM quarantena.riga_quarantena WHERE fonte = 'contatti_2025'
      UNION ALL SELECT 'c|' || concat_ws('|', fonte, codice_regola, righe_viste, righe_corrette, righe_in_quarantena) FROM qualita.conteggio_regola WHERE fonte = 'contatti_2025'
    ) s`);
  return r;
}

// ------------------------------------------------------------------ difetti da rimettere
// Ogni difetto si applica dentro una transazione che si annulla; i controlli devono accorgersene. Il difetto «e-mail»
// usa un indirizzo inventato (`@esempio.invalid`), mai uno del file: lo aggiunge per un momento all'elenco da cercare.
const EMAIL_FINTA = 'difetto.prova@esempio.invalid';
const DIFETTI = [
  ['un contatto perso dal pulito', 'DELETE FROM pulito.contatto WHERE numero_riga = 100', 'pulito.contatto'],
  ['un secondo contatto segnato come primo della persona', 'UPDATE pulito.contatto SET primo_contatto_in_fiera = true WHERE numero_riga = (SELECT min(numero_riga) FROM pulito.contatto WHERE NOT primo_contatto_in_fiera)', 'primo_contatto_in_fiera = sì'],
  ['il grezzo non è più il file senza e-mail (una provincia cambiata)', "UPDATE grezzo.contatti_2025 SET provincia = 'XX' WHERE numero_riga = 10", 'grezzo.contatti_2025: 1.707'],
  ['un «@» nel pulito', `UPDATE pulito.contatto SET interesse = '${EMAIL_FINTA}' WHERE numero_riga = 1`, 'nessun «@»'],
  ['un\'e-mail in una tabella che non è dei contatti', `UPDATE commerciale.espositore SET citta = '${EMAIL_FINTA}' WHERE id_espositore = (SELECT min(id_espositore) FROM commerciale.espositore)`, 'nessuna e-mail del file'],
  ['un contatto in quarantena tolto', "DELETE FROM quarantena.riga_quarantena WHERE id = (SELECT min(id) FROM quarantena.riga_quarantena WHERE fonte = 'contatti_2025' AND codice_regola = 'Q-CON-03')", 'quarantena'],
  ['un contatore sbagliato', "UPDATE qualita.conteggio_regola SET righe_corrette = righe_corrette + 1 WHERE fonte = 'contatti_2025' AND codice_regola = 'Q-CON-04'", 'contatori'],
  ['Q-CON-01 di nuovo attiva', "UPDATE qualita.regola SET attiva = true WHERE codice = 'Q-CON-01'", 'qualita.regola'],
];

// ------------------------------------------------------------------ righe inventate su una copia del file
// La stessa persona inventata allo stesso stand tre volte: alle 09:00 senza consenso (quarantena), alle 10:00 con il
// consenso, alle 11:00 ancora con il consenso. Il primo contatto in fiera è quello delle 10:00, perché il primo non è
// utilizzabile; quello delle 11:00 è un doppione per lo stesso espositore (Q-CON-05).
const EMAIL_COPIA = 'persona.inventata@esempio.invalid';

async function provaConCopia(client, ctx, stampa) {
  const cartella = mkdtempSync(join(tmpdir(), 'contatti-prova-'));
  try {
    const copia = join(cartella, 'contatti_stand_2025.csv'); // stesso nome del file vero: la copia lo sostituisce
    const linee = lineeDi(PERCORSO);
    const [, stand, espositore] = linee[1].split(','); // uno stand e il suo espositore, presi dal file
    const id = (k) => `L99999${String(k).padStart(2, '0')}`;
    if (ctx.righe.some((x) => x.id === id(1) || x.id === id(2) || x.id === id(3))) throw new Error('i codici inventati esistono già nel file');
    const aggiunte = [
      [id(1), stand, espositore, '2025-12-20 09:00', EMAIL_COPIA, '25-34', 'MI', '', 'evento'].join(','),
      [id(2), stand, espositore, '2025-12-20 10:00', EMAIL_COPIA, '25-34', 'MI', 'SI', 'evento'].join(','),
      [id(3), stand, espositore, '2025-12-20 11:00', EMAIL_COPIA, '25-34', 'MI', 'SI', 'evento'].join(','),
    ];
    writeFileSync(copia, [...linee, ...aggiunte].join('\n') + '\n', 'utf8');
    let esito;
    try {
      esito = await caricaFile(client, copia);
    } catch (errore) {
      stampa([{ nome: 'righe inventate: il caricamento arriva in fondo', ok: false, dettaglio: errore.message.slice(0, 200) }]);
      return;
    }
    const a = DALLA_TASK;
    const nuove = (await client.query('SELECT id_contatto, primo_contatto_in_fiera FROM pulito.contatto WHERE id_contatto IN ($1, $2, $3)', [id(1), id(2), id(3)])).rows;
    const doppione = (await client.query("SELECT codice_regola FROM quarantena.riga_quarantena WHERE fonte = 'contatti_2025' AND riga_grezza = $1", [a.righe + 3])).rows;
    const q = (await client.query("SELECT codice_regola FROM quarantena.riga_quarantena WHERE fonte = 'contatti_2025' AND riga_grezza = $1", [a.righe + 1])).rows;
    const cerca = await emailNelDatabase(client, new Set([EMAIL_COPIA]));
    const q04 = esito.regole.find((x) => x.codice_regola === 'Q-CON-04');
    stampa([
      { nome: `bilancio: ${n(a.righe + 3)} righe = ${n(a.pulito + 1)} pulite + ${a.quarantena + 2} in quarantena; persone ${n(a.persone + 1)}`,
        ok: esito.numeri.nel_grezzo === a.righe + 3 && esito.numeri.pulite === a.pulito + 1 && esito.numeri.in_quarantena === a.quarantena + 2 && esito.numeri.persone === a.persone + 1,
        dettaglio: JSON.stringify(esito.numeri) },
      { nome: 'la riga senza consenso è in quarantena (Q-CON-02); quella con il consenso è nel pulito ed è il primo contatto della persona',
        ok: q.length === 1 && q[0].codice_regola === 'Q-CON-02' && nuove.length === 1 && nuove[0].id_contatto === id(2) && nuove[0].primo_contatto_in_fiera,
        dettaglio: JSON.stringify({ q, nuove }) },
      { nome: `Q-CON-04: le righe con l'e-mail ripetuta diventano ${a.righeRipetute + 3}`, ok: q04?.righe_viste === a.righeRipetute + 3, dettaglio: JSON.stringify(q04) },
      { nome: 'il secondo contatto con consenso presso lo stesso espositore è in quarantena (Q-CON-05)', ok: doppione.length === 1 && doppione[0].codice_regola === 'Q-CON-05', dettaglio: JSON.stringify(doppione) },
      { nome: 'l\'e-mail della copia non è entrata nel database', ok: cerca.trovate.length === 0, dettaglio: cerca.trovate.join(', ') },
    ]);
  } finally {
    rmSync(cartella, { recursive: true, force: true });
  }
}

// ------------------------------------------------------------------ riga di comando
async function main() {
  const tutto = process.argv.includes('--tutto');
  const righe = valuta(PERCORSO);
  const client = await collega();
  let fallite = 0;
  let finita = false; // resta falso se un errore interrompe la prova: allora non si dice mai «riusciti»
  const stampa = (lista, etichetta = '') => {
    for (const e of lista) {
      if (!e.ok) fallite++;
      console.log(`${e.ok ? 'ok     ' : 'ERRORE '} ${etichetta}${e.nome}${e.ok ? '' : `  →  ${e.dettaglio}`}`);
    }
  };
  try {
    // Il testo delle regole come lo scrive la V012 (la tabella di M1 è ancora quella del 2/11: vale la nota del 16/11).
    const regole = new Map([
      ['Q-CON-01', { trattamento: 'esclusione', motivo: 'File storico, non più usato per il KPI', attiva: false }],
      ['Q-CON-02', { trattamento: 'quarantena', motivo: 'Nessun consenso: il contatto non si usa', attiva: true }],
      ['Q-CON-03', { trattamento: 'quarantena', motivo: 'Fascia 14–17: il contatto di un minore non si usa', attiva: true }],
      ['Q-CON-04', { trattamento: 'regola', motivo: null, attiva: true }],
      ['Q-CON-05', { trattamento: 'quarantena', motivo: 'Stesso indirizzo già contato per questo espositore', attiva: true }],
    ]);
    const ctx = { righe, r: riepilogo(righe), regole, emailDaCercare: new Set(righe.map((x) => x.persona)) };

    console.log('== Controlli sui dati caricati');
    stampa(await controlli(client, ctx));
    if (fallite > 0 || !tutto) { finita = true; return; }

    console.log('\n== Rimetto i difetti: la prova se ne deve accorgere');
    for (const [nome, sql, atteso] of DIFETTI) {
      await client.query('BEGIN');
      try {
        await client.query(sql);
        const conFinta = { ...ctx, emailDaCercare: new Set([...ctx.emailDaCercare, EMAIL_FINTA]) };
        const viste = (await controlli(client, conFinta)).filter((e) => !e.ok && e.nome.includes(atteso));
        if (viste.length === 0) fallite++;
        console.log(`${viste.length > 0 ? 'ok     ' : 'ERRORE '} difetto «${nome}»: ${viste.length > 0 ? `la prova si è accorta («${viste[0].nome.slice(0, 70)}…»)` : 'la prova NON se ne è accorta'}`);
      } finally {
        await client.query('ROLLBACK');
      }
    }
    const dopoRollback = (await controlli(client, ctx)).filter((e) => !e.ok);
    stampa([{ nome: 'annullati i difetti, i controlli tornano tutti verdi', ok: dopoRollback.length === 0, dettaglio: dopoRollback[0]?.nome }]);

    console.log('\n== Rilancio: lo stesso risultato');
    const prima = await impronta(client);
    await caricaFile(client, PERCORSO);
    const dopo = await impronta(client);
    stampa([{ nome: `due lanci di fila: ${n(prima.righe)} righe scritte, impronta ${prima.md5.slice(0, 12)}… identica`, ok: prima.md5 === dopo.md5 && prima.righe === dopo.righe, dettaglio: `prima ${prima.md5}, dopo ${dopo.md5}` }]);

    console.log('\n== Righe inventate (copia di contatti_stand_2025.csv fuori da dati/originali/)');
    await provaConCopia(client, ctx, stampa);

    console.log('\n== Ricarico il file vero: il database torna com\'era');
    await caricaFile(client, PERCORSO);
    const finale = await impronta(client);
    stampa([{ nome: 'dopo le prove l\'impronta del database è quella di prima', ok: finale.md5 === prima.md5, dettaglio: `prima ${prima.md5}, ora ${finale.md5}` }]);
    stampa(await controlli(client, ctx), 'finale · ');
    finita = true;
  } finally {
    await client.end();
    if (!finita) {
      console.log('\nLa prova si è interrotta prima della fine: i controlli non sono riusciti.');
      process.exitCode = 1;
    } else if (fallite > 0) {
      console.log(`\n${fallite} controlli NON riusciti.`);
      process.exitCode = 1;
    } else {
      console.log('\nTutti i controlli sono riusciti.');
    }
  }
}

main().catch((errore) => {
  console.error(`\nERRORE: ${errore.message}`);
  process.exit(1);
});
