// Adattatore della biglietteria (M2 - T6): porta biglietteria_2024.csv e biglietteria_2025.csv nel database.
//
//   grezzo       copia fedele del file: tutte le colonne come testo, con il nome del file e il numero di riga
//   regole       le regole Q-BIG-… sono nella tabella qualita.regola; si applicano in sql/03-regole.sql
//   pulito       pulito.ordine e pulito.biglietto (i tipi: pulito.tipo_biglietto)
//   quarantena   quarantena.riga_quarantena, con il motivo; i contatori per regola: qualita.conteggio_regola
//
// Si può rilanciare quando si vuole (anche ogni sera, per i file del 2026): ogni file si riscrive dentro una
// sola transazione, e se qualcosa non torna non resta niente a metà.
//
//   node biglietteria/carica.mjs                       i due file di dati/originali
//   node biglietteria/carica.mjs percorso/file.csv …   altri file, chiamati biglietteria_AAAA.csv
//   --senza-salvare                                    fa tutto e annulla alla fine (per provare)
import { readFileSync } from 'node:fs';
import { basename, dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { RADICE, collega } from '../comune/database.mjs';

const CARTELLA = dirname(fileURLToPath(import.meta.url));

export const COLONNE = [
  'ID ordine', 'ID biglietto', 'Data acquisto', 'Canale', 'Tipo biglietto', 'Giorno valido',
  'Prezzo', 'Persone', 'Fascia eta titolare', 'Provincia', 'Codice sconto',
];

// I giorni delle due edizioni (M2 - T6; la conferma dei giorni veri è nei dati: tre `Giorno valido` per anno).
// Un'edizione che qui non c'è (il 2026) deve essere già in pulito.edizione, scritta da M2 - T9.
const EDIZIONI = {
  2024: { primoGiorno: '2024-12-20', ultimoGiorno: '2024-12-22' },
  2025: { primoGiorno: '2025-12-19', ultimoGiorno: '2025-12-21' },
};

const DIMENSIONE_GRUPPO = 2000;

// ------------------------------------------------------------------ lettura dei file

// Legge un CSV della biglietteria senza cambiare niente: nessuna conversione, i vuoti restano vuoti.
export function leggiFile(percorso) {
  const file = basename(percorso);
  const trovato = /^biglietteria_(\d{4})\.csv$/.exec(file);
  if (!trovato) throw new Error(`${file}: il nome deve essere biglietteria_AAAA.csv (per esempio biglietteria_2025.csv).`);

  // Q-BIG-18: il file si legge come UTF-8 (l'ASCII del 2024 ne è un caso). `fatal` ferma la lettura
  // se un byte non lo è, invece di sostituirlo di nascosto con un carattere di errore.
  let testo;
  try {
    testo = new TextDecoder('utf-8', { fatal: true }).decode(readFileSync(percorso));
  } catch {
    throw new Error(`${file}: non è UTF-8. Non lo converto di nascosto: dimmi in che codifica è.`);
  }
  if (testo.includes('"')) {
    throw new Error(`${file}: ci sono virgolette. Questo lettore non le gestisce e leggerebbe male le colonne.`);
  }

  const linee = testo.split('\n');
  if (linee.at(-1) === '') linee.pop();
  const righe = linee.map((linea) => (linea.endsWith('\r') ? linea.slice(0, -1) : linea));

  const intestazione = righe.shift();
  if (intestazione !== COLONNE.join(';')) {
    throw new Error(`${file}: l'intestazione non è quella attesa (${COLONNE.join(';')}).`);
  }
  const campi = righe.map((riga, i) => {
    const colonne = riga.split(';');
    if (colonne.length !== COLONNE.length) {
      throw new Error(`${file}, riga ${i + 1}: ${colonne.length} colonne invece di ${COLONNE.length}.`);
    }
    return colonne;
  });
  return { file, anno: Number(trovato[1]), righe: campi };
}

// L'elenco delle province (nome → sigla) è un dato, non codice: sta in province.csv.
function leggiProvince() {
  const [intestazione, ...righe] = readFileSync(join(CARTELLA, 'province.csv'), 'utf8').split('\n').filter((r) => r !== '');
  if (intestazione !== 'nome;sigla') throw new Error('province.csv: intestazione inattesa.');
  const province = righe.map((r) => r.split(';'));
  for (const [nome, sigla] of province) {
    if (nome !== nome.toUpperCase() || !/^[A-Z]{2}$/.test(sigla)) throw new Error(`province.csv: riga non valida (${nome};${sigla}).`);
  }
  return province;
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

async function scriviEdizione(client, anno) {
  const edizione = EDIZIONI[anno];
  if (edizione) {
    // Solo anno e giorni: gli altri campi restano al predefinito, così il risultato non dipende da chi
    // scrive per primo (questo adattatore o M2 - T9, che usa lo stesso `ON CONFLICT … DO NOTHING`).
    await client.query(
      'INSERT INTO pulito.edizione (anno, primo_giorno, ultimo_giorno) VALUES ($1, $2, $3) ON CONFLICT (anno) DO NOTHING',
      [anno, edizione.primoGiorno, edizione.ultimoGiorno],
    );
  } else {
    const { rowCount } = await client.query('SELECT 1 FROM pulito.edizione WHERE anno = $1', [anno]);
    if (rowCount === 0) throw new Error(`L'edizione ${anno} non è in pulito.edizione: la scrive prima M2 - T9.`);
  }
}

async function scriviGrezzo(client, file, righe) {
  await client.query('DELETE FROM grezzo.biglietteria WHERE file_origine = $1', [file]);
  for (let inizio = 0; inizio < righe.length; inizio += DIMENSIONE_GRUPPO) {
    const gruppo = righe.slice(inizio, inizio + DIMENSIONE_GRUPPO);
    const colonne = [gruppo.map((_, i) => inizio + i + 1)];
    for (let c = 0; c < COLONNE.length; c++) colonne.push(gruppo.map((riga) => riga[c]));
    await client.query(
      `INSERT INTO grezzo.biglietteria (file_origine, numero_riga, id_ordine, id_biglietto, data_acquisto, canale,
                                        tipo_biglietto, giorno_valido, prezzo, persone, fascia_eta_titolare, provincia, codice_sconto)
       SELECT $1::text, * FROM unnest($2::int[], $3::text[], $4::text[], $5::text[], $6::text[], $7::text[], $8::text[],
                                $9::text[], $10::text[], $11::text[], $12::text[], $13::text[])`,
      [file, ...colonne],
    );
  }
}

async function controlla(client, anno, file, nelFile) {
  const { rows: [n] } = await client.query(
    `SELECT (SELECT count(*) FROM grezzo.biglietteria WHERE file_origine = $2)::int AS nel_grezzo,
            (SELECT count(*) FROM t_riga)::int AS lette,
            (SELECT count(*) FROM t_pulita)::int AS pulite,
            (SELECT count(DISTINCT numero_riga) FROM t_esito WHERE in_quarantena)::int AS in_quarantena,
            (SELECT count(*) FROM pulito.biglietto b JOIN pulito.ordine o USING (id_ordine) WHERE o.edizione = $1)::int AS nel_pulito`,
    [anno, file],
  );
  const problemi = [];
  if (n.nel_grezzo !== nelFile) problemi.push(`nel grezzo ci sono ${n.nel_grezzo} righe, nel file ${nelFile}`);
  if (n.lette !== nelFile) problemi.push(`le regole hanno letto ${n.lette} righe, nel file ${nelFile}`);
  if (n.pulite + n.in_quarantena !== n.lette) problemi.push(`righe lette ${n.lette} ≠ pulite ${n.pulite} + in quarantena ${n.in_quarantena}`);
  if (n.nel_pulito !== n.pulite) problemi.push(`nel pulito ci sono ${n.nel_pulito} biglietti, le regole ne hanno dati ${n.pulite}`);
  if (problemi.length > 0) throw new Error(`${file}: nessuna riga si deve perdere, e invece ${problemi.join('; ')}.`);
  return n;
}

export async function caricaFile(client, percorso, { senzaSalvare = false } = {}) {
  const { file, anno, righe } = leggiFile(percorso);
  const fonte = `biglietteria_${anno}`;
  const province = leggiProvince();

  await client.query('BEGIN');
  try {
    // Un solo caricamento della biglietteria alla volta.
    await client.query('SELECT pg_advisory_xact_lock(hashtext($1))', ['caricamento.biglietteria']);
    await client.query(
      "SELECT set_config('arcade.file', $1, true), set_config('arcade.anno', $2, true), set_config('arcade.fonte', $3, true)",
      [file, String(anno), fonte],
    );
    await eseguiSql(client, '01-regole-e-tipi.sql');
    await scriviEdizione(client, anno);
    await scriviGrezzo(client, file, righe);
    await client.query('CREATE TEMP TABLE t_province (nome text PRIMARY KEY, sigla text NOT NULL) ON COMMIT DROP');
    await client.query('INSERT INTO t_province SELECT * FROM unnest($1::text[], $2::text[])', [province.map((p) => p[0]), province.map((p) => p[1])]);
    await eseguiSql(client, '02-prepara.sql');
    await eseguiSql(client, '03-regole.sql');
    await eseguiSql(client, '04-scrivi.sql');
    const numeri = await controlla(client, anno, file, righe.length);
    // Fine giornata: i passaggi dell'API che aspettavano il biglietto si completano o si segnalano.
    await eseguiSql(client, '05-completa.sql');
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

function stampa({ file, numeri, regole, salvato }) {
  // Il punto ogni tre cifre anche per i numeri a quattro cifre (toLocaleString('it-IT') li lascia attaccati).
  const n = (v) => String(v).replace(/\B(?=(\d{3})+(?!\d))/g, '.');
  console.log(`\n${file}${salvato ? '' : '  (PROVA: annullato alla fine)'}`);
  console.log(`  righe nel grezzo ${n(numeri.nel_grezzo)} = pulite ${n(numeri.pulite)} + in quarantena ${n(numeri.in_quarantena)}`);
  console.log('  regola      viste   corrette  in quarantena');
  for (const r of regole) {
    console.log(`  ${r.codice_regola}  ${n(r.righe_viste).padStart(8)} ${n(r.righe_corrette).padStart(9)} ${n(r.righe_in_quarantena).padStart(14)}`);
  }
}

async function main() {
  const argomenti = process.argv.slice(2);
  const senzaSalvare = argomenti.includes('--senza-salvare');
  const file = argomenti.filter((a) => !a.startsWith('--'));
  const daCaricare = file.length > 0
    ? file.map((f) => resolve(f))
    : [2024, 2025].map((anno) => resolve(RADICE, 'dati', 'originali', `biglietteria_${anno}.csv`));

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
