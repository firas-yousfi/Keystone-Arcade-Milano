// Prova dell'adattatore dei tornelli (M2 - T7).
//
// Ricalcola dai CSV (tornelli e biglietteria), con un codice che non usa l'SQL di carica.mjs, quello che deve esserci
// nel database, lettura per lettura, e lo confronta con quello che c'è. Poi:
//   - rimette dei difetti (in una transazione che si annulla) e controlla che la prova se ne accorga;
//   - rilancia il caricamento e controlla che il database risulti identico;
//   - prova la finestra delle doppie letture a 6 secondi (senza salvare);
//   - aggiunge una lettura accettata con un codice inventato su una COPIA del file fuori da dati/originali/: deve finire
//     in quarantena.
// Alla fine ricarica i file veri: il database resta com'era.
//
//   node tornelli/prova.mjs                solo i controlli sui dati caricati (sola lettura)
//   node tornelli/prova.mjs --tutto        controlli, difetti, rilancio, finestra a 6 s e codice inventato
//
// Le cifre «attese dalla task» sono scritte qui sotto e confrontate due volte: con il CSV e con il database.
import { mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';
import { RADICE, collega } from '../comune/database.mjs';
import { FINESTRA_SECONDI, caricaFile, leggiVarchi } from './carica.mjs';

// ------------------------------------------------------------------ cosa dice la task (Fatto quando)
const DALLA_TASK = {
  2024: { righe: 46824, accettate: 46594, rifiutate: 230, assenti: 35, doppie: 924, doppie6: 918, ingressi: 39438, altre: 6232, presenze: 45670, persone: 41434 },
  2025: { righe: 55992, accettate: 55736, rifiutate: 256, assenti: 35, doppie: 1117, doppie6: 1115, ingressi: 47098, altre: 7521, presenze: 54619, persone: 49441 },
};
const PERCORSO = (nome) => resolve(RADICE, 'dati', 'originali', nome);
const n = (v) => String(v).replace(/\B(?=(\d{3})+(?!\d))/g, '.');

// ------------------------------------------------------------------ le regole Q-TOR di M1 (le leggo dal documento)
function leggiDocumentoM1() {
  const testo = readFileSync(resolve(RADICE, 'docs', 'lavoro-svolto', 'M1', 'regole-di-qualita.md'), 'utf8').split('\n');
  const celle = (riga) => riga.split('|').slice(1, -1).map((c) => c.trim());
  const regole = new Map();
  for (const riga of testo.filter((r) => r.startsWith('| Q-TOR-'))) {
    const [codice, , , trattamento, motivo, , stato] = celle(riga);
    const t = /^(correggi|regola \(segnala\)|regola|quarantena)/.exec(trattamento)[1];
    regole.set(codice, {
      trattamento: t === 'regola (segnala)' ? 'regola_segnala' : t,
      motivo: motivo.startsWith('Non va in quarantena') ? null : motivo,
      stato: /^(ASSUNZIONE|IN ATTESA)/.exec(stato)[1],
      domanda: /\((C\d+)/.exec(stato)?.[1] ?? null,
    });
  }
  return regole;
}

// ------------------------------------------------------------------ l'ora italiana, con la tabella dei fusi di Node
const FORMATO_ROMA = new Intl.DateTimeFormat('en-US', {
  timeZone: 'Europe/Rome', hourCycle: 'h23', year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', second: '2-digit',
});
const parti = (ms) => Object.fromEntries(FORMATO_ROMA.formatToParts(new Date(ms)).map((x) => [x.type, x.value]));
const scostamento = (ms) => { const p = parti(ms); return Date.UTC(+p.year, +p.month - 1, +p.day, +p.hour, +p.minute, +p.second) - ms; };
function daOraItaliana(a, m, g, o, mi, s) {
  const locale = Date.UTC(a, m - 1, g, o, mi, s);
  return locale - scostamento(locale - scostamento(locale));
}
const giornoOra = (ms) => { const p = parti(ms); return { giorno: `${p.year}-${p.month}-${p.day}`, ora: `${p.hour}:${p.minute}:${p.second}` }; };

// ------------------------------------------------------------------ cosa deve uscire da un file (secondo calcolo)
const lineeDi = (percorso) => readFileSync(percorso, 'utf8').split('\n').map((l) => l.replace(/\r$/, '')).filter((l) => l !== '');

function leggiBiglietti(anno) {
  const biglietti = new Map();
  for (const l of lineeDi(PERCORSO(`biglietteria_${anno}.csv`)).slice(1)) {
    const c = l.split(';');
    const [dd, mm, aaaa] = c[2].slice(0, 10).split('/').map(Number);
    const [hh, mi] = c[2].slice(11).split(':').map(Number);
    const giorno = c[5] === '3 giorni' ? null : c[5].split('/').reverse().join('-');
    biglietti.set(c[1], {
      family: c[4].startsWith('Family'), business: c[4].startsWith('Business'), abbonamento: c[5] === '3 giorni',
      giorno, persone: Number(c[7]), acquisto: daOraItaliana(aaaa, mm, dd, hh, mi, 0),
    });
  }
  return biglietti;
}

// Per ogni lettura: le regole che la riguardano ([codice, corretta, in quarantena]) e, se non è in quarantena, la riga
// che deve esserci in pulito.ingresso.
function valuta(anno, percorso, biglietti, varchi, finestra = FINESTRA_SECONDI) {
  const [, ...linee] = lineeDi(percorso);
  const letture = linee.map((linea, i) => {
    let ms, varco, codice, accettato;
    if (anno === 2024) {
      const [data, ora, v, c, e] = linea.split(';');
      const [g, m, a] = data.split('/').map(Number);
      const [o, mi, s] = ora.split(':').map(Number);
      ms = daOraItaliana(a, m, g, o, mi, s); varco = varchi.get(v).varco; codice = c; accettato = e === '1';
    } else {
      const [t, c, v, e] = linea.split(',');
      ms = Date.parse(t); varco = v; codice = c; accettato = e === 'OK';
    }
    return { riga: i + 1, linea, ms, ...giornoOra(ms), varco, padiglione: varchi.get(varco).padiglione, codice, accettato, b: biglietti.get(codice), regole: [] };
  });
  const segna = (x, codice, corretta, quarantena) => x.regole.push([codice, corretta, quarantena]);

  for (const x of letture) {
    segna(x, 'Q-TOR-01', true, false);
    if (anno === 2024) { segna(x, 'Q-TOR-02', true, false); segna(x, 'Q-TOR-03', true, false); } else segna(x, 'Q-TOR-04', true, false);
    if (!x.b) segna(x, 'Q-TOR-06', false, true);
    if (!x.accettato) segna(x, 'Q-TOR-05', Boolean(x.b), false);
    if (x.accettato && x.b && x.b.giorno && x.b.giorno !== x.giorno) segna(x, 'Q-TOR-07', false, true);
    const venerdi = new Date(`${x.giorno}T12:00:00Z`).getUTCDay() === 5;
    if (x.accettato && x.b && x.b.business && (!venerdi || x.ora > '12:00:59')) segna(x, 'Q-TOR-08', false, true);
    segna(x, 'Q-TOR-13', false, false);
    x.quarantena = x.regole.some((r) => r[2]);
  }
  const valide = letture.filter((x) => x.accettato && x.b && !x.quarantena);
  const ordina = (a, b) => a.ms - b.ms || a.riga - b.riga;
  for (const gruppo of Object.values(Object.groupBy(valide, (x) => `${x.codice}|${x.varco}`))) {
    gruppo.sort(ordina);
    gruppo.forEach((x, i) => { x.doppia = i > 0 && x.ms - gruppo[i - 1].ms <= finestra * 1000; });
  }
  for (const gruppo of Object.values(Object.groupBy(valide.filter((x) => !x.doppia), (x) => `${x.codice}|${x.giorno}`))) {
    gruppo.sort(ordina);
    gruppo.forEach((x, i) => { x.rango = i + 1; });
  }
  for (const x of valide) {
    if (x.doppia) { x.tipo = 'doppia_lettura'; segna(x, 'Q-TOR-09', true, false); }
    else if (x.rango === 1) x.tipo = 'ingresso';
    else if (x.b.family && x.rango <= x.b.persone) x.tipo = 'componente_gruppo';
    else x.tipo = 'rientro';
    if (!x.doppia && x.rango > 1) segna(x, x.b.family ? 'Q-TOR-11' : 'Q-TOR-10', true, false);
    if (!x.doppia && x.rango === 1 && x.b.abbonamento) segna(x, 'Q-TOR-12', false, false);
    if (x.ms < x.b.acquisto) segna(x, 'Q-TOR-14', false, false);
  }
  for (const x of letture) if (!x.accettato && !x.quarantena) x.tipo = 'rifiutato';
  return letture;
}

function riepilogo(letture) {
  const conta = (f) => letture.filter(f).length;
  const tipo = (t) => conta((x) => x.tipo === t);
  const entrati = new Map(letture.filter((x) => x.tipo === 'ingresso').map((x) => [x.codice, x.b.persone]));
  const regole = {};
  for (const x of letture) for (const [c, corr, q] of x.regole) {
    regole[c] ??= { viste: 0, corrette: 0, quarantena: 0 };
    regole[c].viste++; regole[c].corrette += corr ? 1 : 0; regole[c].quarantena += q ? 1 : 0;
  }
  return {
    righe: letture.length, accettate: conta((x) => x.accettato), rifiutate: conta((x) => !x.accettato),
    assenti: conta((x) => !x.b), assentiRifiutati: conta((x) => !x.b && !x.accettato),
    ingressi: tipo('ingresso'), doppie: tipo('doppia_lettura'), altre: tipo('componente_gruppo') + tipo('rientro'),
    componenti: tipo('componente_gruppo'), rientri: tipo('rientro'), rifiutatiPuliti: tipo('rifiutato'),
    presenze: tipo('ingresso') + tipo('componente_gruppo'),
    persone: [...entrati.values()].reduce((s, p) => s + p, 0),
    inQuarantena: conta((x) => x.quarantena), regole,
  };
}

// ------------------------------------------------------------------ i controlli sul database
async function controlli(client, ctx) {
  const esiti = [];
  const prova = (nome, ok, dettaglio = '') => esiti.push({ nome, ok: Boolean(ok), dettaglio: ok ? '' : dettaglio });
  const uno = async (sql, valori = []) => (await client.query(sql, valori)).rows[0];

  for (const anno of [2024, 2025]) {
    const { letture, r } = ctx.anni[anno];
    const a = DALLA_TASK[anno];
    const fonte = `tornelli_${anno}`;
    const quando = `${anno}:`;

    // le cifre della task, ricalcolate dal CSV (primo confronto)
    const dalCsv = { righe: r.righe, accettate: r.accettate, rifiutate: r.rifiutate, assenti: r.assenti, doppie: r.doppie, ingressi: r.ingressi, altre: r.altre, presenze: r.presenze, persone: r.persone };
    const diversi = Object.entries(dalCsv).filter(([k, v]) => v !== a[k]);
    prova(`${quando} dal CSV: righe ${n(a.righe)}, accettate ${n(a.accettate)}, rifiutate ${a.rifiutate}, assenti ${a.assenti} (tutti rifiutati), doppie ${n(a.doppie)}, ingressi ${n(a.ingressi)}, altre ${n(a.altre)}, presenze ${n(a.presenze)}, persone ${n(a.persone)}`,
      diversi.length === 0 && r.assentiRifiutati === a.assenti, diversi.map(([k, v]) => `${k} ${v} invece di ${a[k]}`).join(', ') || `assenti rifiutati ${r.assentiRifiutati}`);
    prova(`${quando} bilancio del CSV: ${n(a.ingressi)} + ${n(a.doppie)} + ${n(a.altre)} + ${a.rifiutate} = ${n(a.righe)}`,
      r.ingressi + r.doppie + r.altre + r.rifiutate === r.righe, `${r.ingressi + r.doppie + r.altre + r.rifiutate}`);

    // grezzo: copia fedele
    const colonne = anno === 2024 ? "concat_ws(';', data, ora, varco, codice, esito)" : "concat_ws(',', istante_utc, codice_biglietto, codice_varco, esito)";
    const { rows: grezzo } = await client.query(`SELECT numero_riga, ${colonne} AS riga FROM grezzo.tornelli_${anno} WHERE file_origine = $1 ORDER BY numero_riga`, [`${fonte}.csv`]);
    const primaDiversa = grezzo.findIndex((g, i) => g.numero_riga !== i + 1 || g.riga !== letture[i]?.linea);
    prova(`${quando} grezzo: ${n(a.righe)} righe, ognuna uguale alla riga del file (numero e testo)`,
      grezzo.length === a.righe && primaDiversa === -1, grezzo.length !== a.righe ? `nel grezzo ${grezzo.length} righe` : `la prima riga diversa è la ${primaDiversa + 1}`);

    // pulito: lettura per lettura
    const { rows: pulito } = await client.query(
      `SELECT riga_grezza::int AS riga, codice_biglietto, codice_varco, codice_padiglione, (extract(epoch FROM istante) * 1000)::bigint AS ms,
              giorno::text, accettato, tipo_passaggio, persone_contate, origine, id_evento
         FROM pulito.ingresso WHERE fonte = $1 ORDER BY riga_grezza`, [fonte]);
    const attese = letture.filter((x) => !x.quarantena);
    const riga = (x) => [x.riga, x.codice, x.varco, x.padiglione, x.ms, x.giorno, x.accettato, x.tipo, ['ingresso', 'componente_gruppo'].includes(x.tipo) ? 1 : 0, 'reale', null].join('|');
    const rigaDb = (p) => [p.riga, p.codice_biglietto, p.codice_varco, p.codice_padiglione, Number(p.ms), p.giorno, p.accettato, p.tipo_passaggio, p.persone_contate, p.origine, p.id_evento].join('|');
    const diversa = attese.findIndex((x, i) => !pulito[i] || riga(x) !== rigaDb(pulito[i]));
    prova(`${quando} pulito.ingresso: ${n(attese.length)} letture, ognuna con istante, giorno, varco, padiglione, esito, passaggio e persone attesi`,
      pulito.length === attese.length && diversa === -1,
      pulito.length !== attese.length ? `nel pulito ${pulito.length}, attese ${attese.length}` : diversa === -1 ? '' : `riga ${attese[diversa].riga}: attesa ${riga(attese[diversa])}, nel database ${rigaDb(pulito[diversa])}`);

    // i numeri della task sul database (secondo confronto)
    const db = await uno(
      `SELECT count(*) FILTER (WHERE accettato)::int AS accettate_pulito, count(*) FILTER (WHERE NOT accettato)::int AS rifiutate_pulito,
              count(*) FILTER (WHERE tipo_passaggio = 'ingresso')::int AS ingressi, count(*) FILTER (WHERE tipo_passaggio = 'doppia_lettura')::int AS doppie,
              count(*) FILTER (WHERE tipo_passaggio IN ('componente_gruppo', 'rientro'))::int AS altre, coalesce(sum(persone_contate), 0)::int AS presenze,
              (SELECT coalesce(sum(b.persone), 0)::int FROM pulito.biglietto b
                WHERE b.id_biglietto IN (SELECT codice_biglietto FROM pulito.ingresso WHERE fonte = $1 AND tipo_passaggio = 'ingresso')) AS persone,
              (SELECT count(*)::int FROM quarantena.riga_quarantena WHERE fonte = $1) AS quarantena,
              (SELECT count(*)::int FROM quarantena.riga_quarantena q WHERE fonte = $1 AND codice_regola = 'Q-TOR-06'
                  AND contenuto_grezzo ~ (CASE WHEN $1 = 'tornelli_2024' THEN ';0$' ELSE ',KO$' END)) AS assenti_rifiutati
         FROM pulito.ingresso WHERE fonte = $1`, [fonte]);
    prova(`${quando} nel database: accettate ${n(a.accettate)}; rifiutate ${a.rifiutate} = ${a.rifiutate - a.assenti} nel pulito + ${a.assenti} in quarantena (codice assente)`,
      db.accettate_pulito === a.accettate && db.rifiutate_pulito === a.rifiutate - a.assenti && db.quarantena === a.assenti && db.assenti_rifiutati === a.assenti,
      `accettate ${db.accettate_pulito}, rifiutate nel pulito ${db.rifiutate_pulito}, quarantena ${db.quarantena} (rifiutate ${db.assenti_rifiutati})`);
    prova(`${quando} nel database: ingressi ${n(a.ingressi)} + doppie ${n(a.doppie)} + altre ${n(a.altre)} + rifiutate ${a.rifiutate} = ${n(a.righe)}; presenze ${n(a.presenze)}; persone entrate ${n(a.persone)}`,
      db.ingressi === a.ingressi && db.doppie === a.doppie && db.altre === a.altre && db.presenze === a.presenze && db.persone === a.persone
        && db.ingressi + db.doppie + db.altre + db.rifiutate_pulito + db.quarantena === a.righe,
      JSON.stringify(db));

    // Q-TOR-04: le prime letture accettate cadono alle 09:00 del venerdì e alle 09:30 di sabato e domenica
    const { rows: aperture } = await client.query(
      `SELECT giorno, to_char(min(istante) AT TIME ZONE 'Europe/Rome', 'HH24:MI') AS prima FROM pulito.ingresso
        WHERE fonte = $1 AND accettato GROUP BY giorno ORDER BY giorno`, [fonte]);
    prova(`${quando} ora italiana: le prime letture accettate sono alle 09:00, 09:30, 09:30`,
      aperture.map((x) => x.prima).join(' ') === '09:00 09:30 09:30', aperture.map((x) => x.prima).join(' '));

    // quarantena
    const { rows: q } = await client.query(
      `SELECT riga_grezza::int AS riga, codice_regola, contenuto_grezzo, motivo, tabella_grezza FROM quarantena.riga_quarantena WHERE fonte = $1 ORDER BY riga_grezza, codice_regola`, [fonte]);
    const qAttese = letture.flatMap((x) => x.regole.filter((g) => g[2]).map((g) => `${x.riga}|${g[0]}|${x.linea}|grezzo.${fonte}`));
    const qDb = q.map((x) => `${x.riga}|${x.codice_regola}|${x.contenuto_grezzo}|${x.tabella_grezza}`);
    prova(`${quando} quarantena: ${qAttese.length} righe, quelle attese (riga, regola, riga del file)`,
      JSON.stringify(qAttese) === JSON.stringify(qDb), `attese ${qAttese.length}, nel database ${qDb.length}; prima diversa: ${qDb.find((x, i) => x !== qAttese[i]) ?? qAttese[qDb.length]}`);
    const senzaMotivo = q.filter((x) => !x.motivo.startsWith(ctx.m1.get(x.codice_regola)?.motivo ?? '§') || !x.motivo.includes(`«${x.contenuto_grezzo.split(anno === 2024 ? ';' : ',')[anno === 2024 ? 3 : 1]}»`));
    prova(`${quando} quarantena: ogni motivo è quello della regola di M1 con il codice letto`, senzaMotivo.length === 0, senzaMotivo[0]?.motivo);

    // contatori
    const { rows: cont } = await client.query(
      'SELECT codice_regola, righe_viste, righe_corrette, righe_in_quarantena FROM qualita.conteggio_regola WHERE fonte = $1 ORDER BY codice_regola', [fonte]);
    const contDiversi = [...ctx.m1.keys()].filter((c) => {
      const d = cont.find((x) => x.codice_regola === c);
      const e = r.regole[c] ?? { viste: 0, corrette: 0, quarantena: 0 };
      return !d || d.righe_viste !== e.viste || d.righe_corrette !== e.corrette || d.righe_in_quarantena !== e.quarantena;
    });
    prova(`${quando} contatori: 14 regole Q-TOR, viste · corrette · in quarantena come ricalcolate`, cont.length === 14 && contDiversi.length === 0,
      `righe ${cont.length}; diverse: ${contDiversi.join(', ')}`);
  }

  // regole, varchi, padiglioni, biglietteria
  const { rows: regoleDb } = await client.query("SELECT codice, trattamento, motivo, stato, domanda FROM qualita.regola WHERE codice LIKE 'Q-TOR-%' ORDER BY codice");
  const regDiverse = regoleDb.filter((x) => {
    const m = ctx.m1.get(x.codice);
    return !m || m.trattamento !== x.trattamento || m.motivo !== x.motivo || m.stato !== x.stato || m.domanda !== x.domanda;
  });
  prova('qualita.regola: le 14 regole Q-TOR di M1 (trattamento, motivo, stato, domanda)', ctx.m1.size === 14 && regoleDb.length === 14 && regDiverse.length === 0,
    `nel documento ${ctx.m1.size}, nel database ${regoleDb.length}; diverse: ${regDiverse.map((x) => x.codice).join(', ')}`);
  const { rows: varchiDb } = await client.query(
    'SELECT v.codice, v.nome_2024, v.codice_padiglione, p.nome FROM pulito.varco v JOIN pulito.padiglione p ON p.codice = v.codice_padiglione ORDER BY v.codice');
  prova('pulito.varco e pulito.padiglione: i 4 varchi di varchi.csv, con il loro padiglione e il suo nome',
    JSON.stringify(varchiDb.map((v) => [v.codice, v.nome_2024, v.codice_padiglione, v.nome])) === JSON.stringify([...ctx.varchiCsv].sort((x, y) => x[0].localeCompare(y[0]))),
    JSON.stringify(varchiDb));
  const big = await uno(`SELECT count(*) FILTER (WHERE o.edizione = 2024)::int AS a2024, count(*) FILTER (WHERE o.edizione = 2025)::int AS a2025
                           FROM pulito.biglietto b JOIN pulito.ordine o USING (id_ordine)`);
  prova('la biglietteria è caricata per intero (il secondo calcolo usa il CSV della biglietteria)',
    big.a2024 === ctx.anni[2024].biglietti.size && big.a2025 === ctx.anni[2025].biglietti.size, JSON.stringify(big));
  return esiti;
}

// Un'impronta di tutto quello che l'adattatore scrive, senza le date di lavoro (`caricato_il`, `calcolato_il`).
async function impronta(client) {
  const { rows: [r] } = await client.query(`
    SELECT md5(string_agg(x, E'\\n' ORDER BY x)) AS md5, count(*)::int AS righe FROM (
      SELECT 'g4|' || concat_ws('|', file_origine, numero_riga, data, ora, varco, codice, esito) AS x FROM grezzo.tornelli_2024
      UNION ALL SELECT 'g5|' || concat_ws('|', file_origine, numero_riga, istante_utc, codice_biglietto, codice_varco, esito) FROM grezzo.tornelli_2025
      UNION ALL SELECT 'i|' || concat_ws('|', id_ingresso, fonte, riga_grezza, coalesce(id_evento, '-'), codice_biglietto, codice_varco, codice_padiglione,
             extract(epoch FROM istante), giorno, accettato, tipo_passaggio, persone_contate, origine) FROM pulito.ingresso
      UNION ALL SELECT 'v|' || concat_ws('|', codice, nome_2024, codice_padiglione) FROM pulito.varco
      UNION ALL SELECT 'p|' || concat_ws('|', codice, nome, coalesce(capienza::text, '-')) FROM pulito.padiglione
      UNION ALL SELECT 'q|' || concat_ws('|', id, fonte, riga_grezza, codice_regola, contenuto_grezzo, motivo, proposta, stato, extract(epoch FROM rilevata_il))
             FROM quarantena.riga_quarantena WHERE fonte LIKE 'tornelli\\_%'
      UNION ALL SELECT 'c|' || concat_ws('|', fonte, codice_regola, righe_viste, righe_corrette, righe_in_quarantena) FROM qualita.conteggio_regola WHERE fonte LIKE 'tornelli\\_%'
      UNION ALL SELECT 'r|' || concat_ws('|', codice, fonte, condizione, trattamento, coalesce(motivo, '-'), stato, coalesce(domanda, '-'), attiva) FROM qualita.regola WHERE codice LIKE 'Q-TOR-%'
    ) s`);
  return r;
}

// ------------------------------------------------------------------ difetti da rimettere
// Ogni difetto si applica dentro una transazione che si annulla; i controlli devono accorgersene.
const DIFETTI = [
  ['una lettura persa dal pulito', `DELETE FROM pulito.ingresso WHERE fonte = 'tornelli_2025' AND riga_grezza = 100`, '2025: pulito.ingresso'],
  ['un «+1» fisso al posto del fuso (un\'ora in più sul 2025)', `UPDATE pulito.ingresso SET istante = istante + interval '1 hour', giorno = ((istante + interval '1 hour') AT TIME ZONE 'Europe/Rome')::date WHERE fonte = 'tornelli_2025'`, '2025: ora italiana'],
  ['una doppia lettura contata come componente del gruppo',
    `UPDATE pulito.ingresso SET tipo_passaggio = 'componente_gruppo', persone_contate = 1 WHERE id_ingresso = (SELECT min(id_ingresso) FROM pulito.ingresso WHERE fonte = 'tornelli_2024' AND tipo_passaggio = 'doppia_lettura')`, '2024: nel database: ingressi'],
  ['una lettura rifiutata diventata accettata',
    `UPDATE pulito.ingresso SET accettato = true, tipo_passaggio = 'rientro' WHERE id_ingresso = (SELECT min(id_ingresso) FROM pulito.ingresso WHERE fonte = 'tornelli_2025' AND NOT accettato)`, '2025: nel database: accettate'],
  ['il grezzo non è più una copia fedele (un esito cambiato)', `UPDATE grezzo.tornelli_2024 SET esito = '0' WHERE numero_riga = 10`, '2024: grezzo'],
  ['un varco nel padiglione sbagliato', `UPDATE pulito.ingresso SET codice_varco = 'P2-Ovest', codice_padiglione = 'P2' WHERE fonte = 'tornelli_2024' AND riga_grezza = 1`, '2024: pulito.ingresso'],
  ['una lettura in quarantena tolta', `DELETE FROM quarantena.riga_quarantena WHERE id = (SELECT min(id) FROM quarantena.riga_quarantena WHERE fonte = 'tornelli_2025')`, '2025: quarantena'],
  ['un contatore sbagliato', `UPDATE qualita.conteggio_regola SET righe_viste = righe_viste + 1 WHERE fonte = 'tornelli_2024' AND codice_regola = 'Q-TOR-09'`, '2024: contatori'],
  ['una regola con un altro trattamento', `UPDATE qualita.regola SET trattamento = 'regola', motivo = NULL WHERE codice = 'Q-TOR-06'`, 'qualita.regola'],
];

// ------------------------------------------------------------------ codice inventato su una copia del file
const LETTURA_INVENTATA = '2025-12-20T10:00:00Z,T25999999,P1-Nord,OK';

async function provaConCopia(client, ctx, stampa) {
  const cartella = mkdtempSync(join(tmpdir(), 'tornelli-prova-'));
  try {
    const copia = join(cartella, 'tornelli_2025.csv'); // stesso nome del file vero: la copia lo sostituisce nel grezzo
    writeFileSync(copia, readFileSync(PERCORSO('tornelli_2025.csv'), 'utf8') + LETTURA_INVENTATA + '\r\n', 'utf8');
    const prima = (await client.query("SELECT count(*)::int AS n FROM quarantena.riga_quarantena WHERE fonte = 'tornelli_2025'")).rows[0].n;
    const pulitoPrima = (await client.query("SELECT count(*)::int AS n FROM pulito.ingresso WHERE fonte = 'tornelli_2025'")).rows[0].n;
    try {
      await caricaFile(client, copia);
    } catch (errore) {
      stampa([{ nome: 'codice inventato: il caricamento arriva in fondo e manda la lettura in quarantena', ok: false, dettaglio: errore.message.slice(0, 200) }]);
      return;
    }
    const righe = DALLA_TASK[2025].righe;
    const q = (await client.query("SELECT riga_grezza::int AS riga, codice_regola, contenuto_grezzo, motivo FROM quarantena.riga_quarantena WHERE fonte = 'tornelli_2025' ORDER BY riga_grezza")).rows;
    const nuova = q.find((x) => x.riga === righe + 1);
    const g = (await client.query("SELECT count(*)::int AS n FROM grezzo.tornelli_2025 WHERE file_origine = 'tornelli_2025.csv'")).rows[0].n;
    const p = (await client.query("SELECT count(*)::int AS n FROM pulito.ingresso WHERE fonte = 'tornelli_2025'")).rows[0].n;
    stampa([
      { nome: `la quarantena dei tornelli 2025 cresce di uno: da ${prima} a ${q.length}, riga ${n(righe + 1)}, regola Q-TOR-06`,
        ok: q.length === prima + 1 && nuova?.codice_regola === 'Q-TOR-06' && nuova.contenuto_grezzo === LETTURA_INVENTATA, dettaglio: JSON.stringify(nuova) },
      { nome: `il motivo è leggibile: «${nuova?.motivo ?? ''}»`, ok: /«T25999999», lettura accettata dal varco$/.test(nuova?.motivo ?? ''), dettaglio: nuova?.motivo },
      { nome: `nel grezzo c'è anche la riga inventata (${n(g)}) e il pulito non cambia (${n(p)})`, ok: g === righe + 1 && p === pulitoPrima, dettaglio: `grezzo ${g}, pulito ${p}` },
    ]);
  } finally {
    rmSync(cartella, { recursive: true, force: true });
  }
}

// ------------------------------------------------------------------ riga di comando
async function main() {
  const tutto = process.argv.includes('--tutto');
  const m1 = leggiDocumentoM1();
  const varchiCsv = leggiVarchi();
  const varchi = new Map(varchiCsv.flatMap(([varco, nome2024, padiglione]) => [[varco, { varco, padiglione }], [nome2024, { varco, padiglione }]]));
  const anni = {};
  for (const anno of [2024, 2025]) {
    const biglietti = leggiBiglietti(anno);
    const letture = valuta(anno, PERCORSO(`tornelli_${anno}.csv`), biglietti, varchi);
    anni[anno] = { biglietti, letture, r: riepilogo(letture) };
  }
  const ctx = { anni, m1, varchiCsv };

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
    console.log('== Controlli sui dati caricati');
    stampa([{ nome: 'il documento di M1 è stato letto: 14 regole Q-TOR, 3 di quarantena con il motivo', ok: m1.size === 14 && [...m1.values()].filter((r) => r.motivo).length === 3, dettaglio: `regole ${m1.size}` }]);
    // A dicembre non c'è il cambio d'ora: nessuna lettura cade in un'ora ambigua.
    const fuoriDicembre = [2024, 2025].flatMap((a) => anni[a].letture.filter((x) => !x.giorno.slice(5).startsWith('12-')));
    stampa([{ nome: 'tutte le letture sono di dicembre: nessuna cade nel cambio d\'ora, la conversione in ora italiana è sicura', ok: fuoriDicembre.length === 0, dettaglio: `${fuoriDicembre.length} letture` }]);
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
    for (const anno of [2024, 2025]) await caricaFile(client, PERCORSO(`tornelli_${anno}.csv`));
    const dopo = await impronta(client);
    stampa([{ nome: `due lanci di fila: ${n(prima.righe)} righe scritte, impronta ${prima.md5.slice(0, 12)}… identica`, ok: prima.md5 === dopo.md5 && prima.righe === dopo.righe, dettaglio: `prima ${prima.md5}, dopo ${dopo.md5}` }]);

    console.log('\n== La finestra delle doppie letture è un parametro (6 secondi, senza salvare)');
    for (const anno of [2024, 2025]) {
      const esito = await caricaFile(client, PERCORSO(`tornelli_${anno}.csv`), { senzaSalvare: true, finestra: 6 });
      const viste = esito.regole.find((x) => x.codice_regola === 'Q-TOR-09')?.righe_viste;
      stampa([{ nome: `${anno}: con 6 secondi le doppie letture sono ${n(DALLA_TASK[anno].doppie6)}`, ok: viste === DALLA_TASK[anno].doppie6, dettaglio: `${viste}` }]);
    }
    const dopo6 = await impronta(client);
    stampa([{ nome: 'la prova a 6 secondi non ha lasciato niente nel database', ok: dopo6.md5 === prima.md5, dettaglio: dopo6.md5 }]);

    console.log('\n== Codice inventato (copia di tornelli_2025.csv fuori da dati/originali/)');
    await provaConCopia(client, ctx, stampa);

    console.log('\n== Ricarico i file veri: il database torna com\'era');
    for (const anno of [2024, 2025]) await caricaFile(client, PERCORSO(`tornelli_${anno}.csv`));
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
