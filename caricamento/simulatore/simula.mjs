// Simulatore (M7 - T5): rilegge una giornata del 2025 dal pulito e la manda all'API come se arrivasse in diretta.
//
//   ingressi   pulito.ingresso (fonte tornelli_2025, origine reale) → POST /api/ingressi, in ordine di tempo, a blocchi
//              di al massimo 1.000, con origine = simulatore e id_evento S-T25-<riga del file>: un rilancio finisce in
//              «già viste» e non conta due volte
//   visite     pulito.visita_oraria (edizione 2025, origine reale: la riga da 912 è in quarantena e qui non c'è) →
//              ogni conteggio orario diventa altrettante scansioni distribuite dentro l'ora, a POST /api/visite,
//              anonime e con origine = simulatore. L'API non accetta un'ora: la visita prende l'ora del server
//   azzera     toglie gli eventi del simulatore (vedi AZZERAMENTO), e niente altro
//
//   node simulatore/simula.mjs --giorno=2025-12-20 --velocita=5 --da=13:00 --a=13:30
//   --stand=P1-A12        solo le visite di uno stand          --senza-visite / --senza-ingressi
//   --azzera              cancella gli eventi simulati          --azzera --senza-salvare: conta e annulla
//   --non-locale          serve se l'API o il database non sono su questo computer (Azure)
//
// Dall'ambiente: ARCADE_API_URL (predefinito http://localhost:8080), ARCADE_CHIAVE_VARCHI (la chiave di
// POST /api/ingressi). Il database (per leggere il pulito e per azzerare) è quello di comune/database.mjs.
import { pathToFileURL } from 'node:url';
import { collega } from '../comune/database.mjs';

export const GIORNI = ['2025-12-19', '2025-12-20', '2025-12-21'];
export const VELOCITA = [1, 2, 5];
export const DIMENSIONE_BLOCCO = 1000;
// I tre giorni sono a dicembre: l'ora italiana è sempre quella solare, +01:00.
const FUSO = '+01:00';
const UN_ORA = 3_600_000;
const PASSO_MS = 1000;
const VISITE_IN_PARALLELO = 8;

export const MESSAGGIO_VISITE_PRESENTI = 'visite simulate già presenti oggi: lancia --azzera prima di rimandarle';

// ------------------------------------------------------------------ opzioni

export function leggiOpzioni(argv) {
  const o = { giorno: null, velocita: 1, da: '09:00', a: '19:00', stand: null, visite: true, ingressi: true,
    azzera: false, salva: true, nonLocale: false };
  for (const arg of argv) {
    const [nome, valore] = arg.split('=', 2);
    switch (nome) {
      case '--giorno': o.giorno = valore; break;
      case '--velocita': o.velocita = Number(valore); break;
      case '--da': o.da = valore; break;
      case '--a': o.a = valore; break;
      case '--stand': o.stand = valore; break;
      case '--senza-visite': o.visite = false; break;
      case '--senza-ingressi': o.ingressi = false; break;
      case '--azzera': o.azzera = true; break;
      case '--senza-salvare': o.salva = false; break;
      case '--non-locale': o.nonLocale = true; break;
      default: throw new Error(`Opzione sconosciuta: ${arg}. Le opzioni sono in simulatore/LEGGIMI.md.`);
    }
  }
  if (o.azzera) return o;
  if (!o.salva) throw new Error('--senza-salvare vale solo con --azzera.');
  if (!GIORNI.includes(o.giorno)) throw new Error(`--giorno deve essere uno di ${GIORNI.join(', ')}.`);
  if (!VELOCITA.includes(o.velocita)) throw new Error(`--velocita deve essere ${VELOCITA.join(', ')}.`);
  for (const ora of [o.da, o.a]) {
    if (!/^([01]\d|2[0-3]):[0-5]\d$/.test(ora ?? '')) throw new Error(`Ora non valida: ${ora}. Si scrive HH:MM, per esempio 13:00.`);
  }
  if (o.a <= o.da) throw new Error("L'ora di arrivo (--a) deve venire dopo quella di partenza (--da).");
  if (!o.visite && !o.ingressi) throw new Error('Con --senza-visite e --senza-ingressi non resta niente da mandare.');
  if (o.stand && !o.visite) throw new Error('--stand sceglie le visite: non va con --senza-visite.');
  return o;
}

export function istanteMs(giorno, ora) {
  return Date.parse(`${giorno}T${ora}:00${FUSO}`);
}

// Un istante in ISO 8601 con il fuso italiano, come lo manderebbe un varco: 2025-12-20T13:00:05.000+01:00.
export function inOraItaliana(ms) {
  return new Date(ms + UN_ORA).toISOString().replace('Z', FUSO);
}

// ------------------------------------------------------------------ cosa si manda

// Le letture del giorno nell'intervallo [da, a), in ordine di tempo. Si rimandano anche le rifiutate (esito KO) e le
// doppie letture: le regole dell'API le riconoscono di nuovo, come con il file. L'esito del varco è `accettato`.
export async function leggiIngressi(c, giorno, daMs, aMs) {
  const { rows } = await c.query(
    `SELECT riga_grezza, codice_biglietto, codice_varco, istante, accettato
       FROM pulito.ingresso
      WHERE fonte = 'tornelli_2025' AND origine = 'reale' AND giorno = $1 AND istante >= $2 AND istante < $3
      ORDER BY istante, riga_grezza`,
    [giorno, new Date(daMs), new Date(aMs)]);
  return rows.map((r) => ({
    ms: r.istante.getTime(),
    evento: {
      id_evento: `S-T25-${r.riga_grezza}`,
      codice_biglietto: r.codice_biglietto,
      varco: r.codice_varco,
      istante: inOraItaliana(r.istante.getTime()),
      esito: r.accettato ? 'OK' : 'KO',
      origine: 'simulatore',
    },
  }));
}

// Ogni conteggio orario diventa `scansioni` visite distribuite in parti uguali dentro l'ora (la i-esima a metà del suo
// spicchio): lo stesso conteggio dà sempre gli stessi istanti. Si tengono solo quelle dentro [da, a).
export function distribuisci(conteggi, giorno, daMs, aMs) {
  const visite = [];
  for (const { codice_stand, ora, scansioni } of conteggi) {
    const inizio = istanteMs(giorno, ora.slice(0, 5));
    for (let i = 0; i < scansioni; i++) {
      const ms = inizio + Math.floor(((i + 0.5) * UN_ORA) / scansioni);
      if (ms >= daMs && ms < aMs) visite.push({ ms, codice_stand });
    }
  }
  return visite.sort((x, y) => x.ms - y.ms || x.codice_stand.localeCompare(y.codice_stand));
}

export async function leggiConteggiVisite(c, giorno, stand) {
  const { rows } = await c.query(
    `SELECT codice_stand, ora::text AS ora, scansioni
       FROM pulito.visita_oraria
      WHERE origine = 'reale' AND edizione = 2025 AND data = $1 AND ($2::text IS NULL OR codice_stand = $2)
      ORDER BY ora, codice_stand`,
    [giorno, stand]);
  return rows;
}

// Il blocco del rilancio: le visite non hanno un identificatore e prendono l'ora del server, quindi rimandarle le
// conterebbe due volte. Se oggi (ora italiana del database, la stessa dell'API) c'è già una visita simulata, si saltano.
export async function visiteSimulateDiOggi(c) {
  const { rows } = await c.query(
    `SELECT count(*)::int AS n FROM pulito.visita
      WHERE origine = 'simulatore' AND giorno = (now() AT TIME ZONE 'Europe/Rome')::date`);
  return rows[0].n;
}

// ------------------------------------------------------------------ invio

async function chiama(api, percorso, corpo, chiave) {
  const intestazioni = { 'Content-Type': 'application/json' };
  if (chiave) intestazioni['X-Api-Key'] = chiave;
  const risposta = await fetch(`${api}${percorso}`, { method: 'POST', headers: intestazioni, body: JSON.stringify(corpo) });
  const testo = await risposta.text();
  let json = null;
  try { json = JSON.parse(testo); } catch { /* il testo resta per il messaggio */ }
  return { stato: risposta.status, json, testo };
}

async function mandaBlocco(api, chiave, eventi, conti) {
  const r = await chiama(api, '/api/ingressi', { eventi }, chiave);
  if (r.stato !== 200) throw new Error(`POST /api/ingressi ha risposto ${r.stato}: ${r.testo.slice(0, 300)}`);
  conti.blocchi++;
  conti.mandate += r.json.ricevute;
  conti.accettate += r.json.accettate;
  conti.giaViste += r.json.gia_viste;
  conti.scartate += r.json.scartate.length;
}

async function mandaVisite(api, visite, conti) {
  let prossima = 0;
  const lavora = async () => {
    while (prossima < visite.length) {
      const v = visite[prossima++];
      const r = await chiama(api, '/api/visite', { codice_stand: v.codice_stand, scansionato_da: 'stand', origine: 'simulatore' });
      if (r.stato === 201 || r.stato === 200) conti.registrate++;
      else if (r.stato === 422) { conti.rifiutate++; conti.ultimoRifiuto = r.json?.messaggio ?? r.testo.slice(0, 200); }
      else throw new Error(`POST /api/visite ha risposto ${r.stato}: ${r.testo.slice(0, 300)}`);
    }
  };
  await Promise.all(Array.from({ length: Math.min(VISITE_IN_PARALLELO, visite.length) }, lavora));
}

const attendi = (ms) => new Promise((fatto) => setTimeout(fatto, ms));
const ora = (ms) => inOraItaliana(ms).slice(11, 16);

// Il tempo della fiera corre `velocita` volte più veloce di quello vero, a partire da `da`. A ogni passo (un secondo
// vero) si manda quello che nel tempo della fiera è già successo; si finisce quando il tempo della fiera arriva ad `a`.
export async function simula({ api, chiave, ingressi, visite, daMs, aMs, velocita, scrivi = console.log }) {
  const conti = { blocchi: 0, mandate: 0, accettate: 0, giaViste: 0, scartate: 0, registrate: 0, rifiutate: 0, ultimoRifiuto: null };
  const partenza = performance.now();
  let iI = 0;
  let iV = 0;
  let prossimoAvviso = daMs + 10 * 60_000;
  for (;;) {
    const fiera = Math.min(daMs + (performance.now() - partenza) * velocita, aMs);
    while (iI < ingressi.length && ingressi[iI].ms < fiera) {
      const blocco = [];
      while (iI < ingressi.length && ingressi[iI].ms < fiera && blocco.length < DIMENSIONE_BLOCCO) blocco.push(ingressi[iI++].evento);
      await mandaBlocco(api, chiave, blocco, conti);
    }
    const dovute = [];
    while (iV < visite.length && visite[iV].ms < fiera) dovute.push(visite[iV++]);
    if (dovute.length > 0) await mandaVisite(api, dovute, conti);
    if (fiera >= prossimoAvviso || fiera >= aMs) {
      scrivi(`  ${ora(fiera)}  letture ${conti.mandate} (accettate ${conti.accettate}, già viste ${conti.giaViste}, scartate ${conti.scartate}) · visite ${conti.registrate}`);
      while (prossimoAvviso <= fiera) prossimoAvviso += 10 * 60_000;
    }
    if (fiera >= aMs) break;
    const prossimoPasso = PASSO_MS - ((performance.now() - partenza) % PASSO_MS);
    await attendi(prossimoPasso);
  }
  conti.secondi = Math.round((performance.now() - partenza) / 1000);
  return conti;
}

// ------------------------------------------------------------------ azzeramento

// Le uniche istruzioni che cancellano. Ognuna nomina la sua tabella e ha la condizione del simulatore:
// - letture: origine = 'simulatore' E id_evento che comincia con S- (le letture simulate mandate a mano, per esempio
//   nelle prove di M7 - T4, restano);
// - visite: origine = 'simulatore' in grezzo.visite_api, e in pulito.visita solo le righe nate da quelle chiamate.
// pulito.visita_oraria non c'è: i suoi conteggi con origine = 'simulatore' sono i dati demo di M8 - T11.
const LETTURE_SIMULATE = `SELECT id_ricezione FROM grezzo.ingressi_api WHERE origine = 'simulatore' AND id_evento LIKE 'S-%'`;
const VISITE_SIMULATE = `SELECT id_ricezione FROM grezzo.visite_api WHERE origine = 'simulatore'`;
export const AZZERAMENTO = [
  ['quarantena delle letture simulate', `DELETE FROM quarantena.riga_quarantena WHERE tabella_grezza = 'grezzo.ingressi_api' AND riga_grezza IN (${LETTURE_SIMULATE})`],
  ['quarantena delle visite simulate', `DELETE FROM quarantena.riga_quarantena WHERE tabella_grezza = 'grezzo.visite_api' AND riga_grezza IN (${VISITE_SIMULATE})`],
  ['pulito.ingresso', `DELETE FROM pulito.ingresso WHERE fonte = 'api' AND origine = 'simulatore' AND id_evento LIKE 'S-%'`],
  ['grezzo.ingressi_api', `DELETE FROM grezzo.ingressi_api WHERE origine = 'simulatore' AND id_evento LIKE 'S-%'`],
  ['pulito.visita', `DELETE FROM pulito.visita WHERE origine = 'simulatore' AND id_ricezione IN (${VISITE_SIMULATE})`],
  ['grezzo.visite_api', `DELETE FROM grezzo.visite_api WHERE origine = 'simulatore'`],
];

// Quello che l'azzeramento non deve toccare, contato prima e dopo nella stessa transazione. Le condizioni sono scritte
// a parte, non copiate dalle DELETE: se una DELETE prende una riga di troppo, un conto cambia e si annulla tutto.
export const NON_SI_TOCCA = [
  ['pulito.visita_oraria, righe', `SELECT count(*) FROM pulito.visita_oraria`],
  ['pulito.visita_oraria, scansioni', `SELECT coalesce(sum(scansioni), 0) FROM pulito.visita_oraria`],
  ['pulito.visita_oraria con origine simulatore (dati demo)', `SELECT count(*) FROM pulito.visita_oraria WHERE origine = 'simulatore'`],
  ['pulito.ingresso reali', `SELECT count(*) FROM pulito.ingresso WHERE origine = 'reale'`],
  ['pulito.ingresso simulati senza S-', `SELECT count(*) FROM pulito.ingresso WHERE origine = 'simulatore' AND id_evento NOT LIKE 'S-%'`],
  ['grezzo.ingressi_api non simulati', `SELECT count(*) FROM grezzo.ingressi_api WHERE coalesce(origine, '') <> 'simulatore'`],
  ['grezzo.ingressi_api simulati senza S-', `SELECT count(*) FROM grezzo.ingressi_api WHERE origine = 'simulatore' AND id_evento NOT LIKE 'S-%'`],
  ['pulito.visita reali', `SELECT count(*) FROM pulito.visita WHERE origine = 'reale'`],
  ['grezzo.visite_api non simulate', `SELECT count(*) FROM grezzo.visite_api WHERE coalesce(origine, '') <> 'simulatore'`],
  ['quarantena delle altre fonti', `SELECT count(*) FROM quarantena.riga_quarantena WHERE tabella_grezza NOT IN ('grezzo.ingressi_api', 'grezzo.visite_api')`],
];

const RESTA_ZERO = [
  ['pulito.ingresso simulati con S-', `SELECT count(*) FROM pulito.ingresso WHERE origine = 'simulatore' AND id_evento LIKE 'S-%'`],
  ['grezzo.ingressi_api simulati con S-', `SELECT count(*) FROM grezzo.ingressi_api WHERE origine = 'simulatore' AND id_evento LIKE 'S-%'`],
  ['pulito.visita simulate', `SELECT count(*) FROM pulito.visita WHERE origine = 'simulatore'`],
  ['grezzo.visite_api simulate', `SELECT count(*) FROM grezzo.visite_api WHERE origine = 'simulatore'`],
];

async function conta(c, elenco) {
  const conti = {};
  for (const [nome, sql] of elenco) conti[nome] = Number(Object.values((await c.query(sql)).rows[0])[0]);
  return conti;
}

// Tutto in una transazione, con lo stesso avviso che l'API prende per ogni blocco di letture: mentre si azzera non entra
// nessun blocco. `istruzioni` si cambia solo nella prova, per rimettere un difetto e vedere che il controllo lo ferma.
export async function azzera(c, { salva = true, istruzioni = AZZERAMENTO } = {}) {
  await c.query('BEGIN');
  try {
    await c.query("SELECT pg_advisory_xact_lock(hashtext('caricamento.tornelli'))");
    const prima = await conta(c, NON_SI_TOCCA);
    const tolte = {};
    for (const [nome, sql] of istruzioni) tolte[nome] = (await c.query(sql)).rowCount;
    const dopo = await conta(c, NON_SI_TOCCA);
    const cambiati = Object.keys(prima).filter((k) => prima[k] !== dopo[k]);
    if (cambiati.length > 0) {
      throw new Error(`Azzeramento annullato: avrebbe cambiato ${cambiati.map((k) => `${k} (${prima[k]} → ${dopo[k]})`).join(', ')}.`);
    }
    const restano = Object.entries(await conta(c, RESTA_ZERO)).filter(([, n]) => n !== 0);
    if (restano.length > 0) throw new Error(`Azzeramento annullato: restano ${restano.map(([k, n]) => `${k} ${n}`).join(', ')}.`);
    await c.query(salva ? 'COMMIT' : 'ROLLBACK');
    return { tolte, prima };
  } catch (errore) {
    await c.query('ROLLBACK');
    throw errore;
  }
}

// ------------------------------------------------------------------ riga di comando

function locale(indirizzo) {
  return ['localhost', '127.0.0.1', '::1', '[::1]'].includes(indirizzo);
}

async function principale() {
  const o = leggiOpzioni(process.argv.slice(2));
  const api = (process.env.ARCADE_API_URL ?? 'http://localhost:8080').replace(/\/$/, '');
  const c = await collega();
  try {
    const dbHost = process.env.DB_HOST ?? '127.0.0.1';
    if (!o.nonLocale && !locale(dbHost)) throw new Error(`Il database (${dbHost}) non è su questo computer: se è voluto, aggiungi --non-locale.`);

    if (o.azzera) {
      const { tolte, prima } = await azzera(c, { salva: o.salva });
      console.log(o.salva ? 'Eventi del simulatore cancellati:' : 'Eventi del simulatore che si cancellerebbero (niente salvato):');
      for (const [nome, n] of Object.entries(tolte)) console.log(`  ${nome.padEnd(36)} ${n}`);
      console.log('Non toccati (uguali prima e dopo):');
      for (const [nome, n] of Object.entries(prima)) console.log(`  ${nome.padEnd(56)} ${n}`);
      return;
    }

    if (!o.nonLocale && !locale(new URL(api).hostname)) throw new Error(`L'API (${api}) non è su questo computer: se è voluto, aggiungi --non-locale.`);
    const chiave = process.env.ARCADE_CHIAVE_VARCHI;
    if (o.ingressi && !chiave) throw new Error('Manca ARCADE_CHIAVE_VARCHI nell\'ambiente: è la chiave di POST /api/ingressi.');

    const daMs = istanteMs(o.giorno, o.da);
    const aMs = istanteMs(o.giorno, o.a);
    const ingressi = o.ingressi ? await leggiIngressi(c, o.giorno, daMs, aMs) : [];
    let visite = [];
    if (o.visite) {
      const giaOggi = await visiteSimulateDiOggi(c);
      if (giaOggi > 0) console.log(`Le visite non partono: ${MESSAGGIO_VISITE_PRESENTI} (oggi ce ne sono ${giaOggi}).`);
      else visite = distribuisci(await leggiConteggiVisite(c, o.giorno, o.stand), o.giorno, daMs, aMs);
    }
    const durata = Math.round((aMs - daMs) / o.velocita / 1000);
    console.log(`Simulo il ${o.giorno} dalle ${o.da} alle ${o.a} a ${o.velocita}× verso ${api}: circa ${Math.floor(durata / 60)} min ${durata % 60} s.`);
    console.log(`  da mandare: ${ingressi.length} letture, ${visite.length} visite${o.stand ? ` (stand ${o.stand})` : ''}`);

    const conti = await simula({ api, chiave, ingressi, visite, daMs, aMs, velocita: o.velocita });
    console.log(`Fatto in ${Math.floor(conti.secondi / 60)} min ${conti.secondi % 60} s.`);
    console.log(`  letture: ${conti.mandate} in ${conti.blocchi} blocchi; accettate ${conti.accettate}, già viste ${conti.giaViste}, scartate ${conti.scartate}`);
    console.log(`  visite: ${conti.registrate} registrate, ${conti.rifiutate} rifiutate${conti.ultimoRifiuto ? ` (ultima: ${conti.ultimoRifiuto})` : ''}`);
  } finally {
    await c.end();
  }
}

if (import.meta.url === pathToFileURL(process.argv[1]).href) {
  principale().catch((errore) => {
    console.error(errore.message);
    process.exitCode = 1;
  });
}
