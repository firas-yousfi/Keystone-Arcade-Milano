// Adattatore dei tornelli (M2 - T7): porta tornelli_2024.csv e tornelli_2025.csv nel database.
//
//   grezzo       copia fedele del file, ognuno nella sua tabella (grezzo.tornelli_2024, grezzo.tornelli_2025): tutte
//                le colonne come testo, con il nome del file e il numero di riga
//   regole       le regole Q-TOR-… sono nella tabella qualita.regola; si applicano in sql/03-regole.sql
//   pulito       pulito.ingresso, un solo formato per i due anni (i varchi e i padiglioni: pulito.varco e pulito.padiglione)
//   quarantena   quarantena.riga_quarantena, con il motivo; i contatori per regola: qualita.conteggio_regola
//
// Si può rilanciare quando si vuole: ogni file si riscrive dentro una sola transazione, e se qualcosa non torna non
// resta niente a metà. La biglietteria dello stesso anno deve essere già caricata (M2 - T6): i codici si controllano lì.
//
//   node tornelli/carica.mjs                         i due file di dati/originali
//   node tornelli/carica.mjs percorso/file.csv …     altri file, chiamati tornelli_2024.csv o tornelli_2025.csv
//   --finestra=10                                    la finestra delle doppie letture in secondi (Q-TOR-09)
//   --senza-salvare                                  fa tutto e annulla alla fine (per provare)
import { readFileSync } from 'node:fs';
import { basename, dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { RADICE, collega } from '../comune/database.mjs';

const CARTELLA = dirname(fileURLToPath(import.meta.url));

// La finestra delle doppie letture (Q-TOR-09): 10 secondi riproducono i 924 e 1.117 dell'analisi (§9.3); con 6
// secondi sarebbero 918 e 1.115. È un parametro: si cambia con --finestra=N, senza toccare il codice.
export const FINESTRA_SECONDI = 10;

// I due formati (Q-TOR-01). Il formato lo dice l'anno nel nome del file. Le colonne del grezzo sono quelle del
// dizionario dati (docs/lavoro-svolto/M2/dizionario-dati.md).
export const FORMATI = {
  2024: { separatore: ';', intestazione: ['data', 'ora', 'varco', 'codice', 'esito'], colonne: ['data', 'ora', 'varco', 'codice', 'esito'] },
  2025: { separatore: ',', intestazione: ['timestamp_utc', 'ticket_code', 'gate_id', 'result'], colonne: ['istante_utc', 'codice_biglietto', 'codice_varco', 'esito'] },
};

const DIMENSIONE_GRUPPO = 5000;

// ------------------------------------------------------------------ lettura dei file

// Legge un CSV dei tornelli senza cambiare niente: nessuna conversione, i vuoti restano vuoti.
export function leggiFile(percorso) {
  const file = basename(percorso);
  const trovato = /^tornelli_(\d{4})\.csv$/.exec(file);
  if (!trovato) throw new Error(`${file}: il nome deve essere tornelli_2024.csv o tornelli_2025.csv.`);
  const anno = Number(trovato[1]);
  const formato = FORMATI[anno];
  // Il grezzo ha una tabella per anno e `pulito.ingresso.fonte` ammette solo tornelli_2024, tornelli_2025 e api: le
  // letture del 2026 arrivano dall'API (M7), non da un file.
  if (!formato) throw new Error(`${file}: questo adattatore carica solo i file del 2024 e del 2025; le letture del 2026 arrivano dall'API.`);

  let testo;
  try {
    testo = new TextDecoder('utf-8', { fatal: true }).decode(readFileSync(percorso));
  } catch {
    throw new Error(`${file}: non è UTF-8. Non lo converto di nascosto: dimmi in che codifica è.`);
  }
  if (testo.includes('"')) throw new Error(`${file}: ci sono virgolette. Questo lettore non le gestisce e leggerebbe male le colonne.`);

  // Q-TOR-01: le righe finiscono con CRLF; si legge anche il solo LF.
  const linee = testo.split('\n');
  if (linee.at(-1) === '') linee.pop();
  const righe = linee.map((linea) => (linea.endsWith('\r') ? linea.slice(0, -1) : linea));

  const intestazione = righe.shift();
  if (intestazione !== formato.intestazione.join(formato.separatore)) {
    throw new Error(`${file}: l'intestazione non è quella attesa (${formato.intestazione.join(formato.separatore)}).`);
  }
  const campi = righe.map((riga, i) => {
    const colonne = riga.split(formato.separatore);
    if (colonne.length !== formato.intestazione.length) {
      throw new Error(`${file}, riga ${i + 1}: ${colonne.length} colonne invece di ${formato.intestazione.length}.`);
    }
    return colonne;
  });
  return { file, anno, formato, righe: campi };
}

// Varchi e padiglioni (varco;nome_2024;padiglione;nome_padiglione) sono un dato, non codice: stanno in varchi.csv,
// copiati dal foglio `Planimetria` di ARCADE_Commerciale.xlsx (vedi LEGGIMI.md).
export function leggiVarchi() {
  const [intestazione, ...righe] = readFileSync(join(CARTELLA, 'varchi.csv'), 'utf8').split('\n').map((r) => r.replace(/\r$/, '')).filter((r) => r !== '');
  if (intestazione !== 'varco;nome_2024;padiglione;nome_padiglione') throw new Error('varchi.csv: intestazione inattesa.');
  const varchi = righe.map((r) => r.split(';'));
  for (const v of varchi) {
    const [varco, nome2024, padiglione, nome] = v;
    if (v.length !== 4 || !/^P[0-9]+$/.test(padiglione) || !varco.startsWith(`${padiglione}-`)
        || nome2024 !== varco.replace('-', ' ') || nome === '') {
      throw new Error(`varchi.csv: riga non valida (${v.join(';')}).`);
    }
  }
  return varchi;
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

async function scriviGrezzo(client, anno, file, formato, righe) {
  const tabella = `grezzo.tornelli_${anno}`;
  await client.query(`DELETE FROM ${tabella} WHERE file_origine = $1`, [file]);
  const n = formato.colonne.length;
  const segnaposti = formato.colonne.map((_, c) => `$${c + 3}::text[]`).join(', ');
  for (let inizio = 0; inizio < righe.length; inizio += DIMENSIONE_GRUPPO) {
    const gruppo = righe.slice(inizio, inizio + DIMENSIONE_GRUPPO);
    const colonne = [gruppo.map((_, i) => inizio + i + 1)];
    for (let c = 0; c < n; c++) colonne.push(gruppo.map((riga) => riga[c]));
    await client.query(
      `INSERT INTO ${tabella} (file_origine, numero_riga, ${formato.colonne.join(', ')})
       SELECT $1::text, * FROM unnest($2::int[], ${segnaposti})`,
      [file, ...colonne],
    );
  }
}

async function controllaBiglietteria(client, anno) {
  const { rows: [r] } = await client.query('SELECT count(*)::int AS n FROM pulito.biglietto b JOIN pulito.ordine o USING (id_ordine) WHERE o.edizione = $1', [anno]);
  // Senza biglietti tutte le letture finirebbero in quarantena (Q-TOR-06): meglio fermarsi.
  if (r.n === 0) throw new Error(`Nel pulito non ci sono biglietti del ${anno}: carica prima la biglietteria (npm run biglietteria).`);
}

async function controlla(client, anno, file, fonte, nelFile) {
  const { rows: [n] } = await client.query(
    `SELECT (SELECT count(*) FROM grezzo.tornelli_${anno} WHERE file_origine = $1)::int AS nel_grezzo,
            (SELECT count(*) FROM t_lettura)::int AS lette,
            (SELECT count(*) FROM t_pulita)::int AS pulite,
            (SELECT count(DISTINCT numero_riga) FROM t_esito WHERE in_quarantena)::int AS in_quarantena,
            (SELECT count(*) FROM pulito.ingresso WHERE fonte = $2)::int AS nel_pulito,
            (SELECT count(*) FROM t_pulita WHERE tipo_passaggio IS NULL)::int AS senza_passaggio`,
    [file, fonte],
  );
  const problemi = [];
  if (n.nel_grezzo !== nelFile) problemi.push(`nel grezzo ci sono ${n.nel_grezzo} righe, nel file ${nelFile}`);
  if (n.lette !== nelFile) problemi.push(`le regole hanno letto ${n.lette} righe, nel file ${nelFile}`);
  if (n.pulite + n.in_quarantena !== n.lette) problemi.push(`righe lette ${n.lette} ≠ pulite ${n.pulite} + in quarantena ${n.in_quarantena}`);
  if (n.nel_pulito !== n.pulite) problemi.push(`nel pulito ci sono ${n.nel_pulito} letture, le regole ne hanno date ${n.pulite}`);
  if (n.senza_passaggio !== 0) problemi.push(`${n.senza_passaggio} letture senza tipo di passaggio`);
  if (problemi.length > 0) throw new Error(`${file}: nessuna riga si deve perdere, e invece ${problemi.join('; ')}.`);

  const { rows: passaggi } = await client.query(
    `SELECT tipo_passaggio, count(*)::int AS n, sum(persone_contate)::int AS persone
       FROM pulito.ingresso WHERE fonte = $1 GROUP BY tipo_passaggio ORDER BY tipo_passaggio`, [fonte]);
  return { ...n, passaggi };
}

export async function caricaFile(client, percorso, { senzaSalvare = false, finestra = FINESTRA_SECONDI } = {}) {
  const { file, anno, formato, righe } = leggiFile(percorso);
  const fonte = `tornelli_${anno}`;
  const varchi = leggiVarchi();
  if (!Number.isInteger(finestra) || finestra < 0 || finestra > 600) throw new Error(`La finestra delle doppie letture deve essere un numero intero di secondi fra 0 e 600 (è ${finestra}).`);

  await client.query('BEGIN');
  try {
    // Un solo caricamento dei tornelli alla volta.
    await client.query('SELECT pg_advisory_xact_lock(hashtext($1))', ['caricamento.tornelli']);
    await client.query(
      `SELECT set_config('arcade.file', $1, true), set_config('arcade.anno', $2, true), set_config('arcade.fonte', $3, true),
              set_config('arcade.finestra_secondi', $4, true)`,
      [file, String(anno), fonte, String(finestra)],
    );
    await controllaBiglietteria(client, anno);
    await client.query('CREATE TEMP TABLE t_varchi (varco text PRIMARY KEY, nome_2024 text NOT NULL, padiglione text NOT NULL, nome_padiglione text NOT NULL) ON COMMIT DROP');
    await client.query('INSERT INTO t_varchi SELECT * FROM unnest($1::text[], $2::text[], $3::text[], $4::text[])', [0, 1, 2, 3].map((c) => varchi.map((v) => v[c])));
    await eseguiSql(client, '01-regole-e-varchi.sql');
    await scriviGrezzo(client, anno, file, formato, righe);
    await eseguiSql(client, '02-prepara.sql');
    await eseguiSql(client, '03-regole.sql');
    await eseguiSql(client, '04-scrivi.sql');
    const numeri = await controlla(client, anno, file, fonte, righe.length);
    const { rows: regole } = await client.query(
      'SELECT codice_regola, righe_viste, righe_corrette, righe_in_quarantena FROM qualita.conteggio_regola WHERE fonte = $1 ORDER BY codice_regola',
      [fonte],
    );
    await client.query(senzaSalvare ? 'ROLLBACK' : 'COMMIT');
    return { file, anno, fonte, finestra, numeri, regole, salvato: !senzaSalvare };
  } catch (errore) {
    await client.query('ROLLBACK');
    throw errore;
  }
}

// ------------------------------------------------------------------ riga di comando

// Il punto ogni tre cifre anche per i numeri a quattro cifre (toLocaleString('it-IT') li lascia attaccati).
const n = (v) => String(v).replace(/\B(?=(\d{3})+(?!\d))/g, '.');

function stampa({ file, finestra, numeri, regole, salvato }) {
  console.log(`\n${file}${salvato ? '' : '  (PROVA: annullato alla fine)'}  ·  finestra delle doppie letture ${finestra} s`);
  console.log(`  righe nel grezzo ${n(numeri.nel_grezzo)} = pulite ${n(numeri.pulite)} + in quarantena ${n(numeri.in_quarantena)}`);
  console.log(`  nel pulito: ${numeri.passaggi.map((p) => `${p.tipo_passaggio} ${n(p.n)}`).join(', ')}; presenze ${n(numeri.passaggi.reduce((s, p) => s + p.persone, 0))}`);
  console.log('  regola      viste   corrette  in quarantena');
  for (const r of regole) {
    console.log(`  ${r.codice_regola}  ${n(r.righe_viste).padStart(8)} ${n(r.righe_corrette).padStart(9)} ${n(r.righe_in_quarantena).padStart(14)}`);
  }
}

async function main() {
  const argomenti = process.argv.slice(2);
  const senzaSalvare = argomenti.includes('--senza-salvare');
  const opzioneFinestra = argomenti.find((a) => a.startsWith('--finestra='));
  const finestra = opzioneFinestra ? Number(opzioneFinestra.split('=')[1]) : FINESTRA_SECONDI;
  const file = argomenti.filter((a) => !a.startsWith('--'));
  const daCaricare = file.length > 0
    ? file.map((f) => resolve(f))
    : [2024, 2025].map((anno) => resolve(RADICE, 'dati', 'originali', `tornelli_${anno}.csv`));

  const client = await collega();
  try {
    for (const percorso of daCaricare) stampa(await caricaFile(client, percorso, { senzaSalvare, finestra }));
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
