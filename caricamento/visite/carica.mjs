// Adattatore delle visite agli stand 2025 (M2 - T12): porta visite_stand_2025.csv nel database.
//
//   grezzo       copia fedele del file (grezzo.visite_stand_2025): tutte le colonne come testo, con il nome del file e
//                il numero di riga
//   regole       le regole Q-VIS-… sono in qualita.regola (V010); si applicano in sql/02-regole.sql
//   pulito       pulito.visita_oraria, i conteggi orari con origine `reale` (la granularità «ora» è la tabella stessa:
//                le scansioni singole dal 2026 vanno in pulito.visita, e pulito.visite_per_ora le legge insieme)
//   quarantena   quarantena.riga_quarantena, con il motivo; i contatori per regola: qualita.conteggio_regola
//
// Un'ora senza riga resta senza riga: è «nessun dato», non zero (Q-VIS-04). Uno stand venduto senza nessuna riga è
// «nessun dato» nella vista kpi.stand_senza_dati (Q-VIS-03, V012).
//
// Si può rilanciare quando si vuole: tutto avviene in una sola transazione, e se qualcosa non torna non resta niente
// a metà. Il commerciale deve essere già caricato (npm run commerciale): stand e contratti 2025 si controllano lì.
//
//   node visite/carica.mjs                      il file di dati/originali
//   node visite/carica.mjs percorso/file.csv    un altro file, chiamato visite_stand_2025.csv
//   --senza-salvare                             fa tutto e annulla alla fine (per provare)
import { readFileSync } from 'node:fs';
import { basename, dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { RADICE, collega } from '../comune/database.mjs';

const CARTELLA = dirname(fileURLToPath(import.meta.url));

export const INTESTAZIONE = ['codice_stand', 'data', 'ora', 'scansioni'];

// La soglia del valore anomalo (Q-VIS-02): una riga con più di SOGLIA_ANOMALO volte la media delle altre righe dello
// stesso stand va in quarantena. 10 è il valore della regola di M1: la riga da 912 è 62,5 volte la media (14,6), e la
// seconda riga più alta del file, rispetto al suo stand, è 4,05 volte (P2-C14: 25 contro 6,2; vedi LEGGIMI.md).
export const SOGLIA_ANOMALO = 10;

// ------------------------------------------------------------------ lettura del file

// Legge il CSV senza cambiare niente: nessuna conversione, i vuoti restano vuoti.
export function leggiFile(percorso) {
  const file = basename(percorso);
  const trovato = /^visite_stand_(\d{4})\.csv$/.exec(file);
  if (!trovato) throw new Error(`${file}: il nome deve essere visite_stand_2025.csv.`);
  const anno = Number(trovato[1]);
  // Dal 2026 le visite arrivano una per scansione dall'API (pulito.visita), non da un file di conteggi orari.
  if (anno !== 2025) throw new Error(`${file}: questo adattatore carica solo i conteggi orari del 2025; dal 2026 le visite arrivano dall'API.`);

  let testo;
  try {
    testo = new TextDecoder('utf-8', { fatal: true }).decode(readFileSync(percorso));
  } catch {
    throw new Error(`${file}: non è UTF-8. Non lo converto di nascosto: dimmi in che codifica è.`);
  }
  if (testo.includes('"')) throw new Error(`${file}: ci sono virgolette. Questo lettore non le gestisce e leggerebbe male le colonne.`);

  const linee = testo.split('\n');
  if (linee.at(-1) === '') linee.pop();
  const righe = linee.map((linea) => (linea.endsWith('\r') ? linea.slice(0, -1) : linea));

  const intestazione = righe.shift();
  if (intestazione !== INTESTAZIONE.join(',')) throw new Error(`${file}: l'intestazione non è quella attesa (${INTESTAZIONE.join(',')}).`);
  const campi = righe.map((riga, i) => {
    const colonne = riga.split(',');
    if (colonne.length !== INTESTAZIONE.length) throw new Error(`${file}, riga ${i + 1}: ${colonne.length} colonne invece di ${INTESTAZIONE.length}.`);
    return colonne;
  });
  return { file, anno, righe: campi };
}

// ------------------------------------------------------------------ scrittura

async function eseguiSql(client, nomeFile) {
  const testo = readFileSync(join(CARTELLA, 'sql', nomeFile), 'utf8');
  try {
    await client.query(testo);
  } catch (errore) {
    errore.message = `${nomeFile}: ${errore.message}`;
    throw errore;
  }
}

async function scriviGrezzo(client, file, righe) {
  await client.query('DELETE FROM grezzo.visite_stand_2025 WHERE file_origine = $1', [file]);
  const colonne = [righe.map((_, i) => i + 1), ...INTESTAZIONE.map((_, c) => righe.map((r) => r[c]))];
  await client.query(
    `INSERT INTO grezzo.visite_stand_2025 (file_origine, numero_riga, ${INTESTAZIONE.join(', ')})
     SELECT $1::text, * FROM unnest($2::int[], $3::text[], $4::text[], $5::text[], $6::text[])`,
    [file, ...colonne],
  );
}

// Prima di cominciare: l'edizione, il commerciale e le regole devono esserci, altrimenti tutto finirebbe in
// quarantena (Q-VIS-07) o le regole non avrebbero un motivo.
async function controllaPrerequisiti(client, anno) {
  const { rows: [r] } = await client.query(
    `SELECT (SELECT count(*) FROM pulito.edizione WHERE anno = $1)::int AS edizione,
            (SELECT count(*) FROM commerciale.contratto WHERE edizione = $1 AND stato = 'firmato')::int AS contratti,
            (SELECT count(*) FROM qualita.regola WHERE codice LIKE 'Q-VIS-%')::int AS regole`, [anno]);
  if (r.edizione === 0) throw new Error(`L'edizione ${anno} non è in pulito.edizione: carica prima la biglietteria o il commerciale.`);
  if (r.contratti === 0) throw new Error(`Nel database non ci sono contratti firmati del ${anno}: carica prima il commerciale (npm run commerciale).`);
  if (r.regole !== 7) throw new Error(`In qualita.regola ci sono ${r.regole} regole Q-VIS invece di 7: applica le migrazioni (db/applica.sh, V010).`);
}

// Una riga che non si legge (stand, data, ora o scansioni fuori formato), un giorno fuori dall'edizione o due righe
// per lo stesso stand, giorno e ora: nessuna regola di M1 dice come trattarle (nel file del cliente non ce ne sono).
// Il caricamento si ferma e dice quale riga.
async function controllaFormato(client, file) {
  const { rows } = await client.query(
    `SELECT numero_riga, CASE WHEN NOT leggibile THEN 'non si legge'
                              WHEN NOT nell_edizione THEN 'il giorno non è uno dei giorni dell''edizione'
                              ELSE 'stesso stand, giorno e ora di un''altra riga' END AS problema
       FROM t_riga WHERE NOT leggibile OR NOT nell_edizione OR doppia ORDER BY numero_riga LIMIT 5`);
  if (rows.length > 0) {
    throw new Error(`${file}: ${rows.map((r) => `riga ${r.numero_riga}: ${r.problema}`).join('; ')}. Nessuna regola dice come trattarle: il caricamento si ferma.`);
  }
}

async function controlla(client, anno, file, nelFile) {
  const { rows: [n] } = await client.query(
    `SELECT (SELECT count(*) FROM grezzo.visite_stand_2025 WHERE file_origine = $1)::int AS nel_grezzo,
            (SELECT coalesce(sum(scansioni::int), 0) FROM grezzo.visite_stand_2025 WHERE file_origine = $1)::int AS scansioni_grezzo,
            (SELECT count(DISTINCT codice_stand) FROM grezzo.visite_stand_2025 WHERE file_origine = $1)::int AS stand_grezzo,
            (SELECT count(*) FROM t_riga)::int AS lette,
            (SELECT count(*) FROM t_pulita)::int AS pulite,
            (SELECT count(DISTINCT numero_riga) FROM t_esito WHERE in_quarantena)::int AS in_quarantena,
            (SELECT count(*) FROM quarantena.riga_quarantena WHERE fonte = current_setting('arcade.fonte'))::int AS voci_quarantena,
            (SELECT count(*) FROM pulito.visita_oraria WHERE edizione = $2 AND origine = 'reale')::int AS nel_pulito,
            (SELECT coalesce(sum(scansioni), 0) FROM pulito.visita_oraria WHERE edizione = $2 AND origine = 'reale')::int AS scansioni_pulito,
            (SELECT righe_viste FROM qualita.conteggio_regola WHERE fonte = current_setting('arcade.fonte') AND codice_regola = 'Q-VIS-04') AS fasce_mancanti`,
    [file, anno],
  );
  const problemi = [];
  if (n.nel_grezzo !== nelFile) problemi.push(`nel grezzo ci sono ${n.nel_grezzo} righe, nel file ${nelFile}`);
  if (n.lette !== nelFile) problemi.push(`le regole hanno letto ${n.lette} righe, nel file ${nelFile}`);
  if (n.pulite + n.in_quarantena !== n.lette) problemi.push(`righe lette ${n.lette} ≠ pulite ${n.pulite} + in quarantena ${n.in_quarantena}`);
  if (n.nel_pulito !== n.pulite) problemi.push(`nel pulito ci sono ${n.nel_pulito} righe, le regole ne hanno date ${n.pulite}`);
  if (problemi.length > 0) throw new Error(`${file}: nessuna riga si deve perdere, e invece ${problemi.join('; ')}.`);

  const { rows: senzaDati } = await client.query(
    'SELECT padiglione, count(*)::int AS n FROM kpi.stand_senza_dati WHERE edizione = $1 GROUP BY padiglione ORDER BY padiglione', [anno]);
  return { ...n, senzaDati };
}

export async function caricaFile(client, percorso, { senzaSalvare = false } = {}) {
  const { file, anno, righe } = leggiFile(percorso);
  const fonte = `visite_stand_${anno}`;

  await client.query('BEGIN');
  try {
    // Un solo caricamento delle visite alla volta.
    await client.query('SELECT pg_advisory_xact_lock(hashtext($1))', ['caricamento.visite']);
    await client.query(
      `SELECT set_config('arcade.file', $1, true), set_config('arcade.anno', $2, true), set_config('arcade.fonte', $3, true),
              set_config('arcade.soglia_anomalo', $4, true)`,
      [file, String(anno), fonte, String(SOGLIA_ANOMALO)],
    );
    await controllaPrerequisiti(client, anno);
    await scriviGrezzo(client, file, righe);
    await eseguiSql(client, '01-prepara.sql');
    await controllaFormato(client, file);
    await eseguiSql(client, '02-regole.sql');
    await eseguiSql(client, '03-scrivi.sql');
    const numeri = await controlla(client, anno, file, righe.length);
    const { rows: regole } = await client.query(
      'SELECT codice_regola, righe_viste, righe_corrette, righe_in_quarantena FROM qualita.conteggio_regola WHERE fonte = $1 ORDER BY codice_regola',
      [fonte],
    );
    await client.query(senzaSalvare ? 'ROLLBACK' : 'COMMIT');
    return { file, anno, fonte, numeri, regole, salvato: !senzaSalvare };
  } catch (errore) {
    await client.query('ROLLBACK');
    throw errore;
  }
}

// ------------------------------------------------------------------ riga di comando

// Il punto ogni tre cifre anche per i numeri a quattro cifre (toLocaleString('it-IT') li lascia attaccati).
const n = (v) => String(v).replace(/\B(?=(\d{3})+(?!\d))/g, '.');

function stampa({ file, numeri, regole, salvato }) {
  console.log(`\n${file}${salvato ? '' : '  (PROVA: annullato alla fine)'}  ·  soglia del valore anomalo ${SOGLIA_ANOMALO} volte la media dello stand`);
  console.log(`  righe nel grezzo ${n(numeri.nel_grezzo)} = pulite ${n(numeri.pulite)} + in quarantena ${n(numeri.in_quarantena)} (voci in quarantena ${numeri.voci_quarantena}, una per regola)`);
  console.log(`  stand nel file ${numeri.stand_grezzo}; scansioni nel grezzo ${n(numeri.scansioni_grezzo)}, nel pulito ${n(numeri.scansioni_pulito)}`);
  console.log(`  fasce mancanti («nessun dato», non zero) ${numeri.fasce_mancanti}; stand venduti senza dati ${numeri.senzaDati.reduce((s, p) => s + p.n, 0)} (${numeri.senzaDati.map((p) => `${p.padiglione} ${p.n}`).join(', ')})`);
  console.log('  regola      viste   corrette  in quarantena');
  for (const r of regole) {
    console.log(`  ${r.codice_regola}  ${n(r.righe_viste).padStart(8)} ${n(r.righe_corrette).padStart(9)} ${n(r.righe_in_quarantena).padStart(14)}`);
  }
}

async function main() {
  const argomenti = process.argv.slice(2);
  const senzaSalvare = argomenti.includes('--senza-salvare');
  const file = argomenti.filter((a) => !a.startsWith('--'));
  const daCaricare = file.length > 0 ? file.map((f) => resolve(f)) : [resolve(RADICE, 'dati', 'originali', 'visite_stand_2025.csv')];

  const client = await collega();
  try {
    for (const percorso of daCaricare) stampa(await caricaFile(client, percorso, { senzaSalvare }));
  } finally {
    await client.end();
  }
}

if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  main().catch((errore) => {
    console.error(`\nERRORE: ${errore.message}`);
    process.exit(1);
  });
}
