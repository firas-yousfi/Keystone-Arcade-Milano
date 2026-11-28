// Prova del simulatore (M7 - T5). Non serve l'API: controlla quello che il simulatore manderebbe e, su una COPIA del
// database poi cancellata, l'azzeramento e il blocco delle visite.
//
//   node simulatore/prova.mjs            le opzioni, le letture e le visite che si manderebbero (sola lettura)
//   node simulatore/prova.mjs --tutto    più l'azzeramento su una copia: toglie solo gli eventi del simulatore, lascia i
//                                        conteggi demo di pulito.visita_oraria, e si ferma se una DELETE prende troppo
//
// La copia si fa con CREATE DATABASE … TEMPLATE: nessuno deve essere collegato al database di partenza (l'API, per
// esempio, va fatta girare su un'altra copia o fermata).
import { collega } from '../comune/database.mjs';
import {
  AZZERAMENTO, MESSAGGIO_VISITE_PRESENTI, azzera, distribuisci, inOraItaliana, istanteMs, leggiConteggiVisite,
  leggiIngressi, leggiOpzioni, visiteSimulateDiOggi,
} from './simula.mjs';

const n = (v) => String(v).replace(/\B(?=(\d{3})+(?!\d))/g, '.');
const GIORNO = '2025-12-20';

// ------------------------------------------------------------------ senza database
function controlliSenzaDatabase() {
  const rifiuta = (argv) => { try { leggiOpzioni(argv); return false; } catch { return true; } };
  const ok = leggiOpzioni(['--giorno=2025-12-20', '--velocita=5', '--da=13:00', '--a=13:30']);
  const ora = distribuisci([{ codice_stand: 'X', ora: '12:00:00', scansioni: 90 }], GIORNO, istanteMs(GIORNO, '12:00'), istanteMs(GIORNO, '13:00'));
  const meta = distribuisci([{ codice_stand: 'X', ora: '12:00:00', scansioni: 90 }], GIORNO, istanteMs(GIORNO, '12:00'), istanteMs(GIORNO, '12:30'));
  return [
    { nome: 'le opzioni della task si leggono', ok: ok.giorno === GIORNO && ok.velocita === 5 && ok.da === '13:00' && ok.a === '13:30' },
    { nome: 'si rifiutano un giorno fuori dalla fiera 2025, la velocità 3, un\'ora storta, --a prima di --da', ok: rifiuta(['--giorno=2025-12-22']) && rifiuta(['--giorno=2025-12-20', '--velocita=3']) && rifiuta(['--giorno=2025-12-20', '--da=9:00']) && rifiuta(['--giorno=2025-12-20', '--da=14:00', '--a=13:00']) },
    { nome: '--senza-salvare vale solo con --azzera', ok: rifiuta(['--giorno=2025-12-20', '--senza-salvare']) && leggiOpzioni(['--azzera', '--senza-salvare']).salva === false },
    { nome: 'un\'ora della fiera a 5× dura 12 minuti veri', ok: (istanteMs(GIORNO, '13:00') - istanteMs(GIORNO, '12:00')) / 5 / 60_000 === 12 },
    { nome: 'gli istanti si mandano in ora italiana con il fuso', ok: inOraItaliana(Date.parse('2025-12-20T12:00:05Z')) === '2025-12-20T13:00:05.000+01:00' },
    { nome: '90 scansioni delle 12:00 → 90 visite dentro l\'ora, tutte diverse, in ordine', ok: ora.length === 90 && new Set(ora.map((v) => v.ms)).size === 90 && ora[0].ms >= istanteMs(GIORNO, '12:00') && ora.at(-1).ms < istanteMs(GIORNO, '13:00') },
    { nome: 'fermandosi alle 12:30 se ne mandano 45', ok: meta.length === 45, dettaglio: `${meta.length}` },
  ];
}

// ------------------------------------------------------------------ sola lettura sul database
async function controlliSulPulito(c) {
  const giorno = await leggiIngressi(c, GIORNO, istanteMs(GIORNO, '00:00'), istanteMs('2025-12-21', '00:00'));
  const ancora = await leggiIngressi(c, GIORNO, istanteMs(GIORNO, '00:00'), istanteMs('2025-12-21', '00:00'));
  const mezzOra = await leggiIngressi(c, GIORNO, istanteMs(GIORNO, '13:00'), istanteMs(GIORNO, '13:30'));
  const { rows: [pulito] } = await c.query(
    `SELECT count(*)::int AS letture, count(*) FILTER (WHERE istante >= $2 AND istante < $3)::int AS mezz_ora,
            count(*) FILTER (WHERE NOT accettato)::int AS rifiutate
       FROM pulito.ingresso WHERE fonte = 'tornelli_2025' AND origine = 'reale' AND giorno = $1`,
    [GIORNO, new Date(istanteMs(GIORNO, '13:00')), new Date(istanteMs(GIORNO, '13:30'))]);
  const ids = giorno.map((x) => x.evento.id_evento);
  const ordinate = giorno.every((x, i) => i === 0 || giorno[i - 1].ms <= x.ms);
  const fuoriOrario = giorno.filter((x) => x.ms < istanteMs(GIORNO, '09:00') || x.ms >= istanteMs(GIORNO, '19:00')).length;

  const conteggiA12 = await leggiConteggiVisite(c, GIORNO, 'P1-A12');
  const a12alle12 = distribuisci(conteggiA12, GIORNO, istanteMs(GIORNO, '12:00'), istanteMs(GIORNO, '13:00'));
  const a12giorno = distribuisci(conteggiA12, GIORNO, istanteMs(GIORNO, '09:00'), istanteMs(GIORNO, '19:00'));
  const { rows: [vis] } = await c.query(
    `SELECT coalesce(sum(scansioni), 0)::int AS scansioni, coalesce(max(scansioni), 0)::int AS massimo,
            count(*) FILTER (WHERE origine = 'simulatore')::int AS demo
       FROM pulito.visita_oraria WHERE edizione = 2025 AND origine = 'reale'`);
  let tutteLe2025 = 0;
  for (const g of ['2025-12-19', '2025-12-20', '2025-12-21']) {
    tutteLe2025 += distribuisci(await leggiConteggiVisite(c, g, null), g, istanteMs(g, '00:00'), istanteMs(g, '23:59')).length;
  }
  return [
    { nome: `le letture del 20/12 sono quelle del pulito: ${n(pulito.letture)}, di cui ${n(pulito.rifiutate)} rifiutate (mandate come KO)`, ok: giorno.length === pulito.letture && giorno.filter((x) => x.evento.esito === 'KO').length === pulito.rifiutate, dettaglio: `${giorno.length}` },
    { nome: 'in ordine di tempo, tutte con origine simulatore', ok: ordinate && giorno.every((x) => x.evento.origine === 'simulatore') },
    { nome: 'id_evento S-T25-<riga> unici e uguali a ogni lettura (un rilancio finisce in «già viste»)', ok: new Set(ids).size === ids.length && ids.every((id, i) => /^S-T25-\d+$/.test(id) && id === ancora[i].evento.id_evento) },
    { nome: `13:00–13:30: ${n(pulito.mezz_ora)} letture`, ok: mezzOra.length === pulito.mezz_ora && pulito.mezz_ora > 0, dettaglio: `${mezzOra.length}` },
    { nome: 'nessuna lettura fuori dalle 09:00–19:00 (l\'intervallo predefinito prende il giorno intero)', ok: fuoriOrario === 0, dettaglio: `${fuoriOrario}` },
    { nome: 'P1-A12: 90 visite per le 12:00 del 20/12', ok: a12alle12.length === 90, dettaglio: `${a12alle12.length}` },
    { nome: 'P1-A12: 412 visite nel 20/12 intero', ok: a12giorno.length === 412, dettaglio: `${a12giorno.length}` },
    { nome: `le visite si leggono dal pulito: ${n(vis.scansioni)} nel 2025, la riga da 912 non c'è (massimo ${vis.massimo})`, ok: vis.scansioni === 35301 && vis.massimo < 912 && tutteLe2025 === 35301, dettaglio: `${vis.scansioni}, ${tutteLe2025}` },
  ];
}

// ------------------------------------------------------------------ azzeramento, su una copia
const valore1 = async (c, sql) => Object.values((await c.query(sql)).rows[0])[0];
const conta1 = async (c, sql) => Number(await valore1(c, sql));

// Mette nella copia quello che lascerebbero il simulatore e i dati demo: 50 letture S- (grezzo e pulito), una lettura
// simulata senza S- (come le prove a mano di M7 - T4), una riga di quarantena di una lettura S-, 3 visite simulate di
// oggi, una riga di quarantena di una visita simulata, e un conteggio demo in pulito.visita_oraria.
async function preparaCopia(c) {
  await c.query(`
    WITH fonte AS (
      SELECT riga_grezza, codice_biglietto, codice_varco, istante, accettato FROM pulito.ingresso
       WHERE fonte = 'tornelli_2025' AND origine = 'reale' AND giorno = '${GIORNO}' AND tipo_passaggio = 'ingresso'
       ORDER BY istante LIMIT 50
    ), grezzo AS (
      INSERT INTO grezzo.ingressi_api (id_evento, codice_biglietto, varco, istante, esito, origine)
      SELECT 'S-T25-' || riga_grezza, codice_biglietto, codice_varco, istante::text, 'OK', 'simulatore' FROM fonte
      RETURNING id_ricezione, id_evento, codice_biglietto, varco, istante
    )
    INSERT INTO pulito.ingresso (fonte, riga_grezza, id_evento, codice_biglietto, codice_varco, codice_padiglione, istante,
                                 giorno, accettato, tipo_passaggio, persone_contate, origine)
    SELECT 'api', g.id_ricezione, g.id_evento, g.codice_biglietto, g.varco, left(g.varco, 2), g.istante::timestamptz,
           (g.istante::timestamptz AT TIME ZONE 'Europe/Rome')::date, true, 'ingresso', 1, 'simulatore'
      FROM grezzo AS g`);
  await c.query(`
    WITH g AS (
      INSERT INTO grezzo.ingressi_api (id_evento, codice_biglietto, varco, istante, esito, origine)
      SELECT 'M-PROVA-1', codice_biglietto, codice_varco, istante::text, 'OK', 'simulatore' FROM pulito.ingresso
       WHERE fonte = 'tornelli_2025' AND tipo_passaggio = 'ingresso' ORDER BY istante DESC LIMIT 1
      RETURNING id_ricezione, id_evento, codice_biglietto, varco, istante
    )
    INSERT INTO pulito.ingresso (fonte, riga_grezza, id_evento, codice_biglietto, codice_varco, codice_padiglione, istante,
                                 giorno, accettato, tipo_passaggio, persone_contate, origine)
    SELECT 'api', id_ricezione, id_evento, codice_biglietto, varco, left(varco, 2), istante::timestamptz,
           (istante::timestamptz AT TIME ZONE 'Europe/Rome')::date, true, 'rientro', 0, 'simulatore' FROM g`);
  await c.query(`
    INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, contenuto_grezzo, codice_regola, motivo)
    SELECT 'api', 'grezzo.ingressi_api', min(id_ricezione), 'prova del simulatore', 'Q-TOR-06', 'prova del simulatore'
      FROM grezzo.ingressi_api WHERE id_evento LIKE 'S-%'`);
  await c.query(`
    WITH g AS (
      INSERT INTO grezzo.visite_api (codice_stand, scansionato_da, origine)
      SELECT 'P1-A12', 'stand', 'simulatore' FROM generate_series(1, 4) RETURNING id_ricezione
    ), primi AS (SELECT id_ricezione FROM g ORDER BY id_ricezione LIMIT 3)
    INSERT INTO pulito.visita (id_ricezione, codice_stand, edizione, istante, giorno, codice_biglietto, scansionato_da, origine)
    SELECT id_ricezione, 'P1-A12', (SELECT max(anno) FILTER (WHERE anno <= 2026) FROM pulito.edizione), now(),
           (now() AT TIME ZONE 'Europe/Rome')::date, NULL, 'stand', 'simulatore' FROM primi`);
  await c.query(`
    INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, contenuto_grezzo, codice_regola, motivo)
    SELECT 'api', 'grezzo.visite_api', max(id_ricezione), 'prova del simulatore', 'Q-API-01', 'prova del simulatore'
      FROM grezzo.visite_api WHERE origine = 'simulatore'`);
  // Due eventi veri dall'API che l'azzeramento deve lasciare: una lettura con origine vuota (= reale) e un id_evento che
  // comincia per S- (la condizione è doppia: prefisso E origine), e una visita vera di oggi con il suo biglietto.
  await c.query(`
    WITH g AS (
      INSERT INTO grezzo.ingressi_api (id_evento, codice_biglietto, varco, istante, esito, origine)
      SELECT 'S-REALE-1', codice_biglietto, codice_varco, istante::text, 'OK', NULL FROM pulito.ingresso
       WHERE fonte = 'tornelli_2025' AND tipo_passaggio = 'ingresso' ORDER BY istante LIMIT 1
      RETURNING id_ricezione, id_evento, codice_biglietto, varco, istante
    )
    INSERT INTO pulito.ingresso (fonte, riga_grezza, id_evento, codice_biglietto, codice_varco, codice_padiglione, istante,
                                 giorno, accettato, tipo_passaggio, persone_contate, origine)
    SELECT 'api', id_ricezione, id_evento, codice_biglietto, varco, left(varco, 2), istante::timestamptz,
           (istante::timestamptz AT TIME ZONE 'Europe/Rome')::date, true, 'rientro', 0, 'reale' FROM g`);
  await c.query(`
    WITH b AS (SELECT id_biglietto FROM pulito.biglietto ORDER BY id_biglietto LIMIT 1),
    g AS (
      INSERT INTO grezzo.visite_api (codice_stand, codice_biglietto, scansionato_da, origine)
      SELECT 'P1-A12', id_biglietto, 'visitatore', NULL FROM b RETURNING id_ricezione, codice_biglietto
    )
    INSERT INTO pulito.visita (id_ricezione, codice_stand, edizione, istante, giorno, codice_biglietto, scansionato_da, origine)
    SELECT id_ricezione, 'P1-A12', (SELECT max(anno) FILTER (WHERE anno <= 2026) FROM pulito.edizione), now(),
           (now() AT TIME ZONE 'Europe/Rome')::date, codice_biglietto, 'visitatore', 'reale' FROM g`);
  await c.query(`
    INSERT INTO pulito.visita_oraria (codice_stand, data, ora, origine, edizione, scansioni, numero_riga)
    VALUES ('P1-A12', '2026-12-18', '10:00', 'simulatore', (SELECT max(anno) FILTER (WHERE anno <= 2026) FROM pulito.edizione), 7,
            (SELECT coalesce(max(numero_riga), 0) + 1 FROM pulito.visita_oraria))`);
}

async function istantanea(c) {
  return {
    simulateS: await conta1(c, `SELECT count(*) FROM pulito.ingresso WHERE origine = 'simulatore' AND id_evento LIKE 'S-%'`),
    grezzoS: await conta1(c, `SELECT count(*) FROM grezzo.ingressi_api WHERE origine = 'simulatore' AND id_evento LIKE 'S-%'`),
    senzaS: await conta1(c, `SELECT count(*) FROM pulito.ingresso WHERE id_evento = 'M-PROVA-1'`),
    visite: await conta1(c, `SELECT count(*) FROM pulito.visita WHERE origine = 'simulatore'`),
    grezzoVisite: await conta1(c, `SELECT count(*) FROM grezzo.visite_api WHERE origine = 'simulatore'`),
    quarantena: await conta1(c, `SELECT count(*) FROM quarantena.riga_quarantena WHERE contenuto_grezzo = 'prova del simulatore'`),
    orarie: await valore1(c, `SELECT count(*) || '/' || sum(scansioni) || '/' || count(*) FILTER (WHERE origine = 'simulatore') FROM pulito.visita_oraria`),
    reali: await conta1(c, `SELECT count(*) FROM pulito.ingresso WHERE origine = 'reale'`),
    veriApi: await valore1(c, `SELECT (SELECT count(*) FROM grezzo.ingressi_api WHERE id_evento = 'S-REALE-1') || '/' ||
                                      (SELECT count(*) FROM pulito.ingresso WHERE id_evento = 'S-REALE-1') || '/' ||
                                      (SELECT count(*) FROM pulito.visita WHERE origine = 'reale') || '/' ||
                                      (SELECT count(*) FROM grezzo.visite_api WHERE origine IS NULL)`),
    presenze: await conta1(c, `SELECT sum(presenze) FROM kpi.presenze_giornaliere WHERE edizione = 2025`),
  };
}

async function provaAzzeramento(stampa) {
  const base = process.env.DB_NOME;
  const copia = `${base}_prova_simulatore`;
  const amministrazione = await collegaA('postgres');
  try {
    await amministrazione.query(`DROP DATABASE IF EXISTS ${copia}`);
    await amministrazione.query(`CREATE DATABASE ${copia} TEMPLATE ${base}`);
  } finally {
    await amministrazione.end();
  }
  const c = await collegaA(copia);
  try {
    const all_inizio = await istantanea(c);
    await preparaCopia(c);
    const preparata = await istantanea(c);
    stampa([
      { nome: `copia «${copia}» con 50 letture S-, 1 simulata senza S-, 3 visite simulate di oggi (+1 rifiutata), 2 righe di quarantena, 1 lettura e 1 visita vere dall'API, 1 conteggio demo in visita_oraria`, ok: preparata.simulateS === all_inizio.simulateS + 50 && preparata.visite === all_inizio.visite + 3 && preparata.quarantena === 2, dettaglio: JSON.stringify(preparata) },
      { nome: `blocco del rilancio: con visite simulate di oggi il simulatore salta le visite («${MESSAGGIO_VISITE_PRESENTI}»)`, ok: (await visiteSimulateDiOggi(c)) >= 3 },
    ]);

    const conta = await azzera(c, { salva: false });
    const dopoConta = await istantanea(c);
    stampa([{ nome: '--azzera --senza-salvare conta e non cancella niente', ok: JSON.stringify(dopoConta) === JSON.stringify(preparata) && conta.tolte['pulito.ingresso'] === preparata.simulateS, dettaglio: JSON.stringify(conta.tolte) }]);

    const difetti = [
      ['una DELETE anche su pulito.visita_oraria (i dati demo)', [...AZZERAMENTO, ['visita_oraria', `DELETE FROM pulito.visita_oraria WHERE origine = 'simulatore'`]], 'pulito.visita_oraria'],
      ['la DELETE delle letture senza la condizione S-', AZZERAMENTO.map(([k, sql]) => [k, k === 'pulito.ingresso' ? `DELETE FROM pulito.ingresso WHERE fonte = 'api' AND origine = 'simulatore'` : sql]), 'pulito.ingresso simulati senza S-'],
      ['una DELETE che prende anche le letture vere del 20/12', AZZERAMENTO.map(([k, sql]) => [k, k === 'pulito.ingresso' ? `DELETE FROM pulito.ingresso WHERE (fonte = 'api' AND origine = 'simulatore' AND id_evento LIKE 'S-%') OR giorno = '${GIORNO}'` : sql]), 'pulito.ingresso reali'],
      ['la DELETE del grezzo delle letture solo con il prefisso S-, senza l\'origine', AZZERAMENTO.map(([k, sql]) => [k, k === 'grezzo.ingressi_api' ? `DELETE FROM grezzo.ingressi_api WHERE id_evento LIKE 'S-%'` : sql]), 'grezzo.ingressi_api non simulati'],
      ['manca la DELETE di grezzo.ingressi_api (un rilancio darebbe «già viste»)', AZZERAMENTO.filter(([k]) => k !== 'grezzo.ingressi_api'), 'grezzo.ingressi_api simulati con S-'],
    ];
    for (const [nome, istruzioni, atteso] of difetti) {
      let messaggio = '';
      try { await azzera(c, { istruzioni }); } catch (e) { messaggio = e.message; }
      const intatta = JSON.stringify(await istantanea(c)) === JSON.stringify(preparata);
      stampa([{ nome: `difetto «${nome}»: l'azzeramento si ferma, nomina ${atteso} e annulla tutto`, ok: messaggio.includes(atteso) && intatta, dettaglio: messaggio || 'non si è fermato' }]);
    }

    const esito = await azzera(c);
    const fine = await istantanea(c);
    stampa([
      { nome: `azzeramento: tolte ${preparata.simulateS} letture S- (pulito e grezzo), ${preparata.visite} visite, ${preparata.grezzoVisite} chiamate di visita, 2 righe di quarantena`, ok: esito.tolte['pulito.ingresso'] === preparata.simulateS && esito.tolte['grezzo.ingressi_api'] === preparata.grezzoS && esito.tolte['pulito.visita'] === preparata.visite && esito.tolte['grezzo.visite_api'] === preparata.grezzoVisite && fine.quarantena === 0, dettaglio: JSON.stringify(esito.tolte) },
      { nome: 'dopo: nessuna lettura S-, nessuna visita simulata', ok: fine.simulateS === 0 && fine.grezzoS === 0 && fine.visite === 0 && fine.grezzoVisite === 0, dettaglio: JSON.stringify(fine) },
      { nome: `pulito.visita_oraria intatta (righe/scansioni/demo: ${preparata.orarie})`, ok: fine.orarie === preparata.orarie, dettaglio: `${preparata.orarie} → ${fine.orarie}` },
      { nome: 'la lettura simulata senza S- resta', ok: fine.senzaS === 1 },
      { nome: 'restano la lettura vera dall\'API con id S-REALE-1 (grezzo e pulito) e la visita vera (pulito e grezzo)', ok: fine.veriApi === preparata.veriApi && preparata.veriApi.startsWith('1/1/'), dettaglio: `${preparata.veriApi} → ${fine.veriApi}` },
      { nome: `letture reali e presenze 2025 (${n(preparata.presenze)}) invariate`, ok: fine.reali === preparata.reali && fine.presenze === preparata.presenze },
      { nome: 'dopo l\'azzeramento le visite si possono rimandare (nessuna visita simulata oggi)', ok: (await visiteSimulateDiOggi(c)) === 0 },
    ]);
  } finally {
    await c.end();
    const pulizia = await collegaA('postgres');
    try { await pulizia.query(`DROP DATABASE IF EXISTS ${copia}`); } finally { await pulizia.end(); }
  }
}

async function collegaA(nome) {
  const prima = process.env.DB_NOME;
  process.env.DB_NOME = nome;
  try { return await collega(); } finally { process.env.DB_NOME = prima; }
}

// ------------------------------------------------------------------ riga di comando
async function main() {
  const tutto = process.argv.includes('--tutto');
  let fallite = 0;
  let finita = false; // resta falso se un errore interrompe la prova: allora non si dice mai «riusciti»
  const stampa = (lista) => {
    for (const e of lista) {
      if (!e.ok) fallite++;
      console.log(`${e.ok ? 'ok     ' : 'ERRORE '} ${e.nome}${e.ok ? '' : `  →  ${e.dettaglio ?? ''}`}`);
    }
  };
  try {
    console.log('== Opzioni e tempi');
    stampa(controlliSenzaDatabase());
    console.log('\n== Cosa si manderebbe (dal pulito, sola lettura)');
    const c = await collega();
    try { stampa(await controlliSulPulito(c)); } finally { await c.end(); }
    if (tutto) {
      console.log('\n== Azzeramento, su una copia del database');
      await provaAzzeramento(stampa);
    }
    finita = true;
  } finally {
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
  console.error(errore.message);
  process.exitCode = 1;
});
