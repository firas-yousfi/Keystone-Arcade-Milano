// Prova dell'adattatore delle visite agli stand 2025 (M2 - T12).
//
// Ricalcola dal CSV, con un codice che non usa l'SQL di carica.mjs, quello che deve esserci nel database, riga per
// riga, e lo confronta con quello che c'è. Gli stand venduti si leggono dai contratti del commerciale (li carica un
// altro adattatore). Poi:
//   - rimette dei difetti (in una transazione che si annulla) e controlla che la prova se ne accorga;
//   - rilancia il caricamento e controlla che il database risulti identico;
//   - carica una COPIA del file, fuori da dati/originali/, con tre righe sbagliate (un'ora alle 07:00, uno stand
//     inventato, un valore anomalo): devono finire in quarantena.
// Alla fine ricarica il file vero: il database resta com'era.
//
//   node visite/prova.mjs                solo i controlli sui dati caricati (sola lettura)
//   node visite/prova.mjs --tutto        controlli, difetti, rilancio e righe sbagliate su una copia
//
// Le cifre «attese dalla task» sono scritte qui sotto e confrontate due volte: con il CSV e con il database.
import { mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';
import { RADICE, collega } from '../comune/database.mjs';
import { SOGLIA_ANOMALO, caricaFile } from './carica.mjs';

// ------------------------------------------------------------------ cosa dice la task (Fatto quando)
const DALLA_TASK = {
  righe: 2451, stand: 84, scansioni: 36213, scansioniPulito: 35301, righePulite: 2450, fasceMancanti: 70,
  senzaDati: { P1: 10, P2: 5, P3: 11 }, anomala: 'P1-A02,2025-12-19,08:00,912',
};
const PERCORSO = resolve(RADICE, 'dati', 'originali', 'visite_stand_2025.csv');
const GIORNI = ['2025-12-19', '2025-12-20', '2025-12-21'];
const ORE = Array.from({ length: 10 }, (_, i) => `${String(9 + i).padStart(2, '0')}:00`);
const n = (v) => String(v).replace(/\B(?=(\d{3})+(?!\d))/g, '.');

// ------------------------------------------------------------------ le regole Q-VIS di M1 (le leggo dal documento)
function leggiDocumentoM1() {
  const testo = readFileSync(resolve(RADICE, 'docs', 'lavoro-svolto', 'M1', 'regole-di-qualita.md'), 'utf8').split('\n');
  const celle = (riga) => riga.split('|').slice(1, -1).map((c) => c.trim());
  const regole = new Map();
  for (const riga of testo.filter((r) => r.startsWith('| Q-VIS-'))) {
    const [codice, , , trattamento, motivo, , stato] = celle(riga);
    regole.set(codice, {
      trattamento: /^(quarantena|regola)/.exec(trattamento)[1],
      motivo: motivo.startsWith('Non va in quarantena') ? null : motivo,
      stato: /^(ASSUNZIONE|IN ATTESA)/.exec(stato)[1],
      domanda: /\((C\d+)/.exec(stato)?.[1] ?? null,
    });
  }
  return regole;
}

// ------------------------------------------------------------------ cosa deve uscire dal file (secondo calcolo)
const lineeDi = (percorso) => readFileSync(percorso, 'utf8').split('\n').map((l) => l.replace(/\r$/, '')).filter((l) => l !== '');

// Per ogni riga: le regole che la riguardano ([codice, in quarantena]) e se va nel pulito.
function valuta(percorso, venduti) {
  const righe = lineeDi(percorso).slice(1).map((linea, i) => {
    const [stand, data, ora, s] = linea.split(',');
    return { riga: i + 1, linea, stand, data, ora, scansioni: Number(s), regole: [] };
  });
  const perStand = Map.groupBy(righe, (x) => x.stand);
  for (const x of righe) {
    const altre = perStand.get(x.stand).filter((y) => y !== x);
    const media = altre.length > 0 ? altre.reduce((s, y) => s + y.scansioni, 0) / altre.length : null;
    if (x.ora < '09:00' || x.ora > '18:00') x.regole.push(['Q-VIS-01', true]);
    if (media !== null && x.scansioni > SOGLIA_ANOMALO * media) { x.regole.push(['Q-VIS-02', true]); x.media = media; }
    if (!venduti.has(x.stand)) x.regole.push(['Q-VIS-07', true]);
    x.quarantena = x.regole.some((r) => r[1]);
    if (x.scansioni === 0 && !x.quarantena) x.regole.push(['Q-VIS-05', false]);
    x.regole.push(['Q-VIS-06', false]);
  }
  return righe;
}

function riepilogo(righe, venduti, padiglioni) {
  const pulite = righe.filter((x) => !x.quarantena);
  const standConDati = new Set(pulite.map((x) => x.stand));
  const presenti = new Set(pulite.map((x) => `${x.stand}|${x.data}|${x.ora}`));
  let mancanti = 0;
  for (const s of standConDati) for (const g of GIORNI) for (const o of ORE) if (!presenti.has(`${s}|${g}|${o}`)) mancanti++;
  const senzaDati = [...venduti].filter((s) => !standConDati.has(s)).sort();
  const regole = {};
  for (const x of righe) for (const [c, q] of x.regole) {
    regole[c] ??= { viste: 0, corrette: 0, quarantena: 0 };
    regole[c].viste++; regole[c].quarantena += q ? 1 : 0;
  }
  regole['Q-VIS-03'] = { viste: senzaDati.length, corrette: 0, quarantena: 0 };
  regole['Q-VIS-04'] = { viste: mancanti, corrette: 0, quarantena: 0 };
  const perPadiglione = {};
  for (const s of senzaDati) perPadiglione[padiglioni.get(s)] = (perPadiglione[padiglioni.get(s)] ?? 0) + 1;
  return {
    righe: righe.length, stand: new Set(righe.map((x) => x.stand)).size, scansioni: righe.reduce((s, x) => s + x.scansioni, 0),
    righePulite: pulite.length, scansioniPulito: pulite.reduce((s, x) => s + x.scansioni, 0),
    inQuarantena: righe.length - pulite.length, voci: righe.reduce((s, x) => s + x.regole.filter((r) => r[1]).length, 0),
    fasceMancanti: mancanti, senzaDati, perPadiglione, zeri: pulite.filter((x) => x.scansioni === 0).length, regole,
  };
}

// ------------------------------------------------------------------ i controlli sul database
async function controlli(client, ctx) {
  const esiti = [];
  const prova = (nome, ok, dettaglio = '') => esiti.push({ nome, ok: Boolean(ok), dettaglio: ok ? '' : dettaglio });
  const uno = async (sql, valori = []) => (await client.query(sql, valori)).rows[0];
  const { righe, r } = ctx;
  const a = DALLA_TASK;

  // le cifre della task, ricalcolate dal CSV (primo confronto)
  const anomale = righe.filter((x) => x.quarantena).map((x) => x.linea);
  prova(`dal CSV: ${n(a.righe)} righe, ${a.stand} stand, ${n(a.scansioni)} scansioni; ${n(a.scansioniPulito)} senza la riga da 912, l'unica in quarantena`,
    r.righe === a.righe && r.stand === a.stand && r.scansioni === a.scansioni && r.scansioniPulito === a.scansioniPulito
      && anomale.length === 1 && anomale[0] === a.anomala, JSON.stringify({ ...r, regole: undefined, senzaDati: undefined }));
  prova(`dal CSV: fasce mancanti ${a.fasceMancanti} = ${a.stand} × 30 − ${n(a.righePulite)}; stand venduti senza dati 26 (P1 10, P2 5, P3 11)`,
    r.fasceMancanti === a.fasceMancanti && a.stand * 30 - r.righePulite === a.fasceMancanti
      && JSON.stringify(r.perPadiglione) === JSON.stringify(a.senzaDati), `fasce ${r.fasceMancanti}, ${JSON.stringify(r.perPadiglione)}`);

  // grezzo: copia fedele
  const { rows: grezzo } = await client.query(
    "SELECT numero_riga, concat_ws(',', codice_stand, data, ora, scansioni) AS riga FROM grezzo.visite_stand_2025 WHERE file_origine = 'visite_stand_2025.csv' ORDER BY numero_riga");
  const primaDiversa = grezzo.findIndex((g, i) => g.numero_riga !== i + 1 || g.riga !== righe[i]?.linea);
  prova(`grezzo: ${n(a.righe)} righe, ognuna uguale alla riga del file (numero e testo)`, grezzo.length === a.righe && primaDiversa === -1,
    grezzo.length !== a.righe ? `nel grezzo ${grezzo.length} righe` : `la prima riga diversa è la ${primaDiversa + 1}`);
  const g = await uno("SELECT count(*)::int AS righe, sum(scansioni::int)::int AS scansioni FROM grezzo.visite_stand_2025");
  prova(`comando di prova: grezzo ${n(a.righe)} righe e ${n(a.scansioni)} scansioni`, g.righe === a.righe && g.scansioni === a.scansioni, JSON.stringify(g));

  // pulito: riga per riga
  const { rows: pulito } = await client.query(
    `SELECT codice_stand, data::text, to_char(ora, 'HH24:MI') AS ora, origine, edizione, scansioni, numero_riga
       FROM pulito.visita_oraria WHERE edizione = 2025 ORDER BY numero_riga`);
  const attese = righe.filter((x) => !x.quarantena);
  const riga = (x) => [x.stand, x.data, x.ora, 'reale', 2025, x.scansioni, x.riga].join('|');
  const rigaDb = (p) => [p.codice_stand, p.data, p.ora, p.origine, p.edizione, p.scansioni, p.numero_riga].join('|');
  const diversa = attese.findIndex((x, i) => !pulito[i] || riga(x) !== rigaDb(pulito[i]));
  prova(`pulito.visita_oraria: ${n(attese.length)} righe, ognuna con stand, giorno, ora, scansioni e origine «reale» attesi`,
    pulito.length === attese.length && diversa === -1,
    pulito.length !== attese.length ? `nel pulito ${pulito.length}, attese ${attese.length}` : diversa === -1 ? '' : `riga ${attese[diversa].riga}: attesa ${riga(attese[diversa])}, nel database ${rigaDb(pulito[diversa])}`);
  const p = await uno('SELECT count(*)::int AS righe, coalesce(sum(scansioni), 0)::int AS scansioni, count(*) FILTER (WHERE scansioni = 0)::int AS zeri FROM pulito.visita_oraria');
  prova(`comando di prova: nel pulito ${n(a.scansioniPulito)} scansioni in ${n(a.righePulite)} righe`, p.scansioni === a.scansioniPulito && p.righe === a.righePulite, JSON.stringify(p));
  prova(`nessuno zero inventato: gli zeri nel pulito sono ${r.zeri}, quelli del file (Q-VIS-05), e le ore mancanti non hanno riga`,
    p.zeri === r.zeri && p.righe === r.righePulite, JSON.stringify(p));
  const vpo = await uno("SELECT count(*)::int AS n FROM pulito.visite_per_ora WHERE edizione = 2025 AND granularita = 'ora' AND origine = 'reale'");
  prova(`granularità: pulito.visite_per_ora ha le ${n(a.righePulite)} righe del 2025 con granularità «ora» e origine «reale»`, vpo.n === a.righePulite, `${vpo.n}`);

  // quarantena e bilancio
  const { rows: q } = await client.query(
    "SELECT riga_grezza::int AS riga, codice_regola, contenuto_grezzo, motivo, tabella_grezza FROM quarantena.riga_quarantena WHERE fonte = 'visite_stand_2025' ORDER BY riga_grezza, codice_regola");
  const qAttese = righe.flatMap((x) => x.regole.filter((c) => c[1]).map((c) => `${x.riga}|${c[0]}|${x.linea}|grezzo.visite_stand_2025`));
  const qDb = q.map((x) => `${x.riga}|${x.codice_regola}|${x.contenuto_grezzo}|${x.tabella_grezza}`);
  prova(`quarantena: ${qAttese.length} voci, quelle attese (riga, regola, riga del file)`, JSON.stringify(qAttese) === JSON.stringify(qDb),
    `attese ${qAttese.length}, nel database ${qDb.length}; prima diversa: ${qDb.find((x, i) => x !== qAttese[i]) ?? qAttese[qDb.length]}`);
  const senzaMotivo = q.filter((x) => !x.motivo.startsWith(ctx.m1.get(x.codice_regola)?.motivo ?? '§') || !x.motivo.includes(`«${x.contenuto_grezzo.split(',')[0]}»`));
  prova('quarantena: ogni motivo è quello della regola di M1 con lo stand', senzaMotivo.length === 0, senzaMotivo[0]?.motivo);
  const righeInQ = new Set(q.map((x) => x.riga)).size;
  prova(`bilancio: grezzo ${n(a.righe)} = pulito ${n(p.righe)} + ${righeInQ} riga in quarantena (le voci sono ${q.length}, una per regola: la riga conta una volta)`,
    g.righe === p.righe + righeInQ && righeInQ === r.inQuarantena && q.length === r.voci, `grezzo ${g.righe}, pulito ${p.righe}, righe in quarantena ${righeInQ}, voci ${q.length}`);

  // stand venduti senza dati
  const { rows: sd } = await client.query('SELECT codice_stand, padiglione, visite FROM kpi.stand_senza_dati WHERE edizione = 2025 ORDER BY codice_stand');
  prova('kpi.stand_senza_dati: i 26 stand venduti senza nessuna riga, con il padiglione, tutti «nessun dato»',
    JSON.stringify(sd.map((x) => x.codice_stand)) === JSON.stringify(r.senzaDati) && sd.every((x) => x.visite === 'nessun dato' && x.padiglione === ctx.padiglioni.get(x.codice_stand)),
    `nel database ${sd.length}, attesi ${r.senzaDati.length}`);
  const { rows: perPad } = await client.query('SELECT padiglione, count(*)::int AS n FROM kpi.stand_senza_dati GROUP BY 1 ORDER BY 1');
  prova('comando di prova: kpi.stand_senza_dati per padiglione P1 10, P2 5, P3 11', JSON.stringify(Object.fromEntries(perPad.map((x) => [x.padiglione, x.n]))) === JSON.stringify(a.senzaDati), JSON.stringify(perPad));
  const zeriFinti = await uno('SELECT count(*)::int AS n FROM pulito.visita_oraria v JOIN kpi.stand_senza_dati s USING (codice_stand, edizione)');
  prova('nessuno stand senza dati ha una riga (né uno zero) nel pulito', zeriFinti.n === 0, `${zeriFinti.n}`);

  // contatori e regole
  const { rows: cont } = await client.query("SELECT codice_regola, righe_viste, righe_corrette, righe_in_quarantena FROM qualita.conteggio_regola WHERE fonte = 'visite_stand_2025' ORDER BY codice_regola");
  const contDiversi = [...ctx.m1.keys()].filter((c) => {
    const d = cont.find((x) => x.codice_regola === c);
    const e = r.regole[c] ?? { viste: 0, corrette: 0, quarantena: 0 };
    return !d || d.righe_viste !== e.viste || d.righe_corrette !== e.corrette || d.righe_in_quarantena !== e.quarantena;
  });
  prova('contatori: 7 regole Q-VIS, viste · corrette · in quarantena come ricalcolate', cont.length === 7 && contDiversi.length === 0, `righe ${cont.length}; diverse: ${contDiversi.join(', ')}`);
  const { rows: regoleDb } = await client.query("SELECT codice, trattamento, motivo, stato, domanda FROM qualita.regola WHERE codice LIKE 'Q-VIS-%' ORDER BY codice");
  const regDiverse = regoleDb.filter((x) => {
    const m = ctx.m1.get(x.codice);
    return !m || m.trattamento !== x.trattamento || m.motivo !== x.motivo || m.stato !== x.stato || m.domanda !== x.domanda;
  });
  prova('qualita.regola: le 7 regole Q-VIS di M1 (trattamento, motivo, stato, domanda)', ctx.m1.size === 7 && regoleDb.length === 7 && regDiverse.length === 0,
    `nel documento ${ctx.m1.size}, nel database ${regoleDb.length}; diverse: ${regDiverse.map((x) => x.codice).join(', ')}`);
  return esiti;
}

// Un'impronta di tutto quello che l'adattatore scrive, senza le date di lavoro (`caricato_il`, `calcolato_il`).
async function impronta(client) {
  const { rows: [r] } = await client.query(`
    SELECT md5(string_agg(x, E'\\n' ORDER BY x)) AS md5, count(*)::int AS righe FROM (
      SELECT 'g|' || concat_ws('|', file_origine, numero_riga, codice_stand, data, ora, scansioni) AS x FROM grezzo.visite_stand_2025
      UNION ALL SELECT 'p|' || concat_ws('|', codice_stand, data, ora, origine, edizione, scansioni, numero_riga) FROM pulito.visita_oraria
      UNION ALL SELECT 'q|' || concat_ws('|', id, fonte, riga_grezza, codice_regola, contenuto_grezzo, motivo, proposta, stato, extract(epoch FROM rilevata_il))
             FROM quarantena.riga_quarantena WHERE fonte = 'visite_stand_2025'
      UNION ALL SELECT 'c|' || concat_ws('|', fonte, codice_regola, righe_viste, righe_corrette, righe_in_quarantena) FROM qualita.conteggio_regola WHERE fonte = 'visite_stand_2025'
      UNION ALL SELECT 's|' || concat_ws('|', edizione, codice_stand, padiglione) FROM kpi.stand_senza_dati
    ) s`);
  return r;
}

// ------------------------------------------------------------------ difetti da rimettere
// Ogni difetto si applica dentro una transazione che si annulla; i controlli devono accorgersene.
const DIFETTI = [
  ['una riga persa dal pulito', 'DELETE FROM pulito.visita_oraria WHERE numero_riga = 100', 'pulito.visita_oraria'],
  ['uno zero inventato al posto di «nessun dato» (uno stand senza dati)',
    `INSERT INTO pulito.visita_oraria (codice_stand, data, ora, origine, edizione, scansioni, numero_riga)
     SELECT codice_stand, date '2025-12-19', time '10:00', 'reale', 2025, 0, 9999 FROM kpi.stand_senza_dati WHERE edizione = 2025 ORDER BY codice_stand LIMIT 1`,
    'nessuno zero inventato'],
  ['uno zero inventato in un\'ora mancante di uno stand con dati',
    `INSERT INTO pulito.visita_oraria (codice_stand, data, ora, origine, edizione, scansioni, numero_riga)
     SELECT s.codice_stand, g.giorno::date, make_time(o.ora, 0, 0), 'reale', 2025, 0, 9999
       FROM (SELECT DISTINCT codice_stand FROM pulito.visita_oraria) s CROSS JOIN generate_series(date '2025-12-19', date '2025-12-21', interval '1 day') g(giorno)
      CROSS JOIN generate_series(9, 18) o(ora)
      WHERE NOT EXISTS (SELECT 1 FROM pulito.visita_oraria v WHERE v.codice_stand = s.codice_stand AND v.data = g.giorno::date AND v.ora = make_time(o.ora, 0, 0))
      ORDER BY 1, 2, 3 LIMIT 1`, 'nessuno zero inventato'],
  ['la riga da 912 nel pulito', `INSERT INTO pulito.visita_oraria (codice_stand, data, ora, origine, edizione, scansioni, numero_riga) VALUES ('P1-A02', '2025-12-19', '08:00', 'reale', 2025, 912, 2451)`, 'comando di prova: nel pulito'],
  ['il grezzo non è più una copia fedele (scansioni cambiate)', "UPDATE grezzo.visite_stand_2025 SET scansioni = '4' WHERE numero_riga = 10", 'grezzo'],
  ['una riga che diventa del simulatore', "UPDATE pulito.visita_oraria SET origine = 'simulatore' WHERE numero_riga = 5", 'granularità'],
  ['la riga da 912 tolta dalla quarantena per una delle due regole', "DELETE FROM quarantena.riga_quarantena WHERE fonte = 'visite_stand_2025' AND codice_regola = 'Q-VIS-02'", 'quarantena'],
  ['un contatore sbagliato', "UPDATE qualita.conteggio_regola SET righe_viste = righe_viste + 1 WHERE fonte = 'visite_stand_2025' AND codice_regola = 'Q-VIS-04'", 'contatori'],
  ['una regola con un altro trattamento', "UPDATE qualita.regola SET trattamento = 'regola', motivo = NULL WHERE codice = 'Q-VIS-02'", 'qualita.regola'],
];

// ------------------------------------------------------------------ righe sbagliate su una copia del file
// Tre righe: un'ora alle 07:00 (Q-VIS-01), uno stand inventato (Q-VIS-07) e la prima riga del file con 500
// scansioni al posto del suo valore (Q-VIS-02): quella fascia diventa «nessun dato».
const RIGHE_AGGIUNTE = ['P2-C14,2025-12-20,07:00,5', 'P9-Z99,2025-12-20,10:00,3'];

async function provaConCopia(client, ctx, stampa) {
  const cartella = mkdtempSync(join(tmpdir(), 'visite-prova-'));
  try {
    const copia = join(cartella, 'visite_stand_2025.csv'); // stesso nome del file vero: la copia lo sostituisce nel grezzo
    const [intestazione, prima, ...resto] = lineeDi(PERCORSO);
    const primaAnomala = [...prima.split(',').slice(0, 3), '500'].join(',');
    writeFileSync(copia, [intestazione, primaAnomala, ...resto, ...RIGHE_AGGIUNTE].join('\n') + '\n', 'utf8');
    let esito;
    try {
      esito = await caricaFile(client, copia);
    } catch (errore) {
      stampa([{ nome: 'righe sbagliate: il caricamento arriva in fondo e le manda in quarantena', ok: false, dettaglio: errore.message.slice(0, 200) }]);
      return;
    }
    const { rows: q } = await client.query("SELECT riga_grezza::int AS riga, codice_regola FROM quarantena.riga_quarantena WHERE fonte = 'visite_stand_2025' ORDER BY riga_grezza, codice_regola");
    const voci = q.map((x) => `${x.riga} ${x.codice_regola}`).join(', ');
    const righe = DALLA_TASK.righe;
    const attese = `1 Q-VIS-02, ${righe} Q-VIS-01, ${righe} Q-VIS-02, ${righe + 1} Q-VIS-01, ${righe + 2} Q-VIS-07`;
    const mancanti = esito.regole.find((x) => x.codice_regola === 'Q-VIS-04')?.righe_viste;
    stampa([
      { nome: `quarantena: le voci di prima più le tre righe sbagliate (${attese})`, ok: voci === attese, dettaglio: voci },
      { nome: `bilancio: ${n(righe + 2)} righe = ${n(DALLA_TASK.righePulite - 1)} pulite + 4 in quarantena`,
        ok: esito.numeri.nel_grezzo === righe + 2 && esito.numeri.pulite === DALLA_TASK.righePulite - 1 && esito.numeri.in_quarantena === 4, dettaglio: JSON.stringify(esito.numeri) },
      { nome: `la fascia della riga anomala diventa «nessun dato», non zero: fasce mancanti ${DALLA_TASK.fasceMancanti + 1}`, ok: mancanti === DALLA_TASK.fasceMancanti + 1, dettaglio: `${mancanti}` },
    ]);
  } finally {
    rmSync(cartella, { recursive: true, force: true });
  }
}

// ------------------------------------------------------------------ riga di comando
async function main() {
  const tutto = process.argv.includes('--tutto');
  const m1 = leggiDocumentoM1();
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
    const { rows: contratti } = await client.query(
      "SELECT c.codice_stand, s.codice_padiglione FROM commerciale.contratto c JOIN commerciale.stand s USING (codice_stand) WHERE c.edizione = 2025 AND c.stato = 'firmato'");
    const venduti = new Set(contratti.map((x) => x.codice_stand));
    const padiglioni = new Map(contratti.map((x) => [x.codice_stand, x.codice_padiglione]));
    const righe = valuta(PERCORSO, venduti);
    const ctx = { m1, righe, padiglioni, r: riepilogo(righe, venduti, padiglioni) };

    console.log('== Controlli sui dati caricati');
    stampa([
      { nome: 'il documento di M1 è stato letto: 7 regole Q-VIS, 3 di quarantena con il motivo', ok: m1.size === 7 && [...m1.values()].filter((x) => x.motivo).length === 3, dettaglio: `regole ${m1.size}` },
      { nome: 'il commerciale è caricato: 110 stand venduti nel 2025', ok: venduti.size === 110, dettaglio: `${venduti.size}` },
    ]);
    stampa(await controlli(client, ctx));
    if (fallite > 0 || !tutto) { finita = true; return; }

    console.log('\n== Rimetto i difetti: la prova se ne deve accorgere');
    for (const [nome, sql, atteso] of DIFETTI) {
      await client.query('BEGIN');
      try {
        await client.query(sql);
        const viste = (await controlli(client, ctx)).filter((e) => !e.ok && e.nome.includes(atteso));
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

    console.log('\n== Righe sbagliate (copia di visite_stand_2025.csv fuori da dati/originali/)');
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
