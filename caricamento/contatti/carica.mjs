// Adattatore dei contatti 2025 (M2 - T12, scelta B del 16/11): porta contatti_stand_2025.csv nel database
// SENZA l'e-mail.
//
//   e-mail       si legge solo qui, in memoria, per riconoscere la stessa persona (Q-CON-04): ne escono due sì/no per
//                riga, «e-mail ripetuta nel file» e «primo contatto della persona in fiera». L'e-mail non va mai al
//                database, né nel grezzo né nel pulito né in quarantena, nemmeno in una tabella di lavoro
//   grezzo       grezzo.contatti_2025: il file senza la colonna `email`, con il nome del file e il numero di riga
//                (la copia fedele intera resta il file in dati/originali/)
//   regole       Q-CON-02 … Q-CON-04 in qualita.regola (V010, testo aggiornato in V012); si applicano in sql/02-regole.sql
//   pulito       pulito.contatto: i contatti utilizzabili (consenso `SI`, fascia diversa da 14–17), con
//                `primo_contatto_in_fiera`
//   quarantena   quarantena.riga_quarantena: senza consenso (Q-CON-02) e fascia 14–17 (Q-CON-03), senza e-mail
//
// Si può rilanciare quando si vuole: tutto avviene in una sola transazione. Il commerciale deve essere già caricato
// (npm run commerciale): stand ed espositori si controllano lì.
//
//   node contatti/carica.mjs                      il file di dati/originali
//   node contatti/carica.mjs percorso/file.csv    un altro file, chiamato contatti_stand_2025.csv
//   --senza-salvare                               fa tutto e annulla alla fine (per provare)
import { readFileSync } from 'node:fs';
import { basename, dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { RADICE, collega } from '../comune/database.mjs';

const CARTELLA = dirname(fileURLToPath(import.meta.url));

export const INTESTAZIONE = ['id_contatto', 'codice_stand', 'id_espositore', 'timestamp', 'email', 'fascia_eta', 'provincia', 'consenso_marketing', 'interesse'];
const EMAIL = INTESTAZIONE.indexOf('email');
// Le colonne del grezzo: quelle del file senza `email`, con `timestamp` chiamata `istante` come nel resto dello schema.
export const COLONNE_GREZZO = ['id_contatto', 'codice_stand', 'id_espositore', 'istante', 'fascia_eta', 'provincia', 'consenso_marketing', 'interesse'];

// ------------------------------------------------------------------ lettura del file

// Utilizzabile: consenso `SI` e fascia diversa da 14–17 (Q-CON-02, Q-CON-03).
export const utilizzabile = (r) => r.consenso_marketing === 'SI' && r.fascia_eta !== '14-17';

// Legge il CSV e toglie l'e-mail. Restituisce le righe senza e-mail e, per ognuna, i due sì/no che servono a Q-CON-04.
// La stessa persona è la stessa e-mail senza differenze di maiuscole. Il primo contatto di una persona è il suo primo
// contatto utilizzabile in ordine di tempo; a parità di minuto, la riga che viene prima nel file.
export function leggiFile(percorso) {
  const file = basename(percorso);
  const trovato = /^contatti_stand_(\d{4})\.csv$/.exec(file);
  if (!trovato) throw new Error(`${file}: il nome deve essere contatti_stand_2025.csv.`);
  const anno = Number(trovato[1]);
  // Nel 2026 non si raccolgono contatti (risposta N7 del cliente): il file è solo quello del 2025.
  if (anno !== 2025) throw new Error(`${file}: questo adattatore carica solo i contatti del 2025.`);

  let testo;
  try {
    testo = new TextDecoder('utf-8', { fatal: true }).decode(readFileSync(percorso));
  } catch {
    throw new Error(`${file}: non è UTF-8. Non lo converto di nascosto: dimmi in che codifica è.`);
  }
  if (testo.includes('"')) throw new Error(`${file}: ci sono virgolette. Questo lettore non le gestisce e leggerebbe male le colonne.`);

  const linee = testo.split('\n');
  if (linee.at(-1) === '') linee.pop();
  const testi = linee.map((linea) => (linea.endsWith('\r') ? linea.slice(0, -1) : linea));
  const intestazione = testi.shift();
  if (intestazione !== INTESTAZIONE.join(',')) throw new Error(`${file}: l'intestazione non è quella attesa (${INTESTAZIONE.join(',')}).`);

  // Le persone: per ogni e-mail (in minuscolo) le righe che la portano. Nei messaggi d'errore mai l'e-mail, solo il
  // numero di riga.
  const persone = new Map();
  const righe = testi.map((testo, i) => {
    const colonne = testo.split(',');
    if (colonne.length !== INTESTAZIONE.length) throw new Error(`${file}, riga ${i + 1}: ${colonne.length} colonne invece di ${INTESTAZIONE.length}.`);
    const chiave = colonne[EMAIL].toLowerCase();
    if (chiave === '') throw new Error(`${file}, riga ${i + 1}: e-mail vuota. Nessuna regola dice come trattarla: il caricamento si ferma.`);
    const riga = { numero_riga: i + 1, ...Object.fromEntries(COLONNE_GREZZO.map((c) => [c, colonne[INTESTAZIONE.indexOf(c === 'istante' ? 'timestamp' : c)]])) };
    if (!persone.has(chiave)) persone.set(chiave, []);
    persone.get(chiave).push(riga);
    return riga;
  });

  for (const stesse of persone.values()) {
    for (const r of stesse) { r.email_ripetuta = stesse.length > 1; r.primo = false; r.doppione = false; }
    // `istante` è `aaaa-mm-gg hh:mm`: l'ordine dei testi è l'ordine del tempo (il formato lo controlla 01-prepara.sql).
    const prima = stesse.filter(utilizzabile).sort((a, b) => a.istante.localeCompare(b.istante) || a.numero_riga - b.numero_riga)[0];
    if (prima) prima.primo = true;
    // Una volta per espositore (risposta del cliente del 26/11): dopo il primo, lo stesso indirizzo presso lo stesso
    // espositore è un doppione (Q-CON-05). Presso espositori diversi valgono tutti.
    const visti = new Set();
    for (const r of stesse.filter(utilizzabile).sort((a, b) => a.istante.localeCompare(b.istante) || a.numero_riga - b.numero_riga)) {
      r.doppione = visti.has(r.id_espositore);
      visti.add(r.id_espositore);
    }
  }
  persone.clear();
  return { file, anno, righe };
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
  await client.query('DELETE FROM grezzo.contatti_2025 WHERE file_origine = $1', [file]);
  const segnaposti = COLONNE_GREZZO.map((_, c) => `$${c + 3}::text[]`).join(', ');
  await client.query(
    `INSERT INTO grezzo.contatti_2025 (file_origine, numero_riga, ${COLONNE_GREZZO.join(', ')})
     SELECT $1::text, * FROM unnest($2::int[], ${segnaposti})`,
    [file, righe.map((r) => r.numero_riga), ...COLONNE_GREZZO.map((c) => righe.map((r) => r[c]))],
  );
  // I due sì/no che vengono dall'e-mail, in una tabella di lavoro che sparisce alla fine della transazione.
  await client.query('CREATE TEMP TABLE t_persona (numero_riga integer PRIMARY KEY, email_ripetuta boolean NOT NULL, primo boolean NOT NULL, doppione boolean NOT NULL) ON COMMIT DROP');
  await client.query('INSERT INTO t_persona SELECT * FROM unnest($1::int[], $2::boolean[], $3::boolean[], $4::boolean[])',
    [righe.map((r) => r.numero_riga), righe.map((r) => r.email_ripetuta), righe.map((r) => r.primo), righe.map((r) => r.doppione)]);
}

async function controllaPrerequisiti(client, anno) {
  const { rows: [r] } = await client.query(
    `SELECT (SELECT count(*) FROM pulito.edizione WHERE anno = $1)::int AS edizione,
            (SELECT count(*) FROM commerciale.stand)::int AS stand,
            (SELECT count(*) FROM qualita.regola WHERE codice IN ('Q-CON-02', 'Q-CON-03') AND trattamento = 'quarantena')::int AS regole`, [anno]);
  if (r.edizione === 0) throw new Error(`L'edizione ${anno} non è in pulito.edizione: carica prima la biglietteria o il commerciale.`);
  if (r.stand === 0) throw new Error('Nel database non ci sono stand: carica prima il commerciale (npm run commerciale).');
  if (r.regole !== 2) throw new Error('Q-CON-02 e Q-CON-03 non mandano in quarantena: applica le migrazioni (db/applica.sh, V012).');
}

// Una riga che non si legge, fuori dall'edizione, con un codice ripetuto, uno stand o un espositore sconosciuti:
// nessuna regola Q-CON dice come trattarla (nel file del cliente non ce ne sono). Il caricamento si ferma.
async function controllaFormato(client, file) {
  const { rows } = await client.query(
    `SELECT numero_riga, CASE WHEN NOT leggibile THEN 'non si legge'
                              WHEN NOT nell_edizione THEN 'il giorno non è uno dei giorni dell''edizione'
                              WHEN doppio THEN 'id_contatto ripetuto'
                              WHEN NOT stand_noto THEN 'stand sconosciuto'
                              ELSE 'espositore sconosciuto' END AS problema
       FROM t_riga WHERE NOT leggibile OR NOT nell_edizione OR doppio OR NOT stand_noto OR NOT espositore_noto
      ORDER BY numero_riga LIMIT 5`);
  if (rows.length > 0) {
    throw new Error(`${file}: ${rows.map((r) => `riga ${r.numero_riga}: ${r.problema}`).join('; ')}. Nessuna regola dice come trattarle: il caricamento si ferma.`);
  }
}

async function controlla(client, anno, file, nelFile) {
  const { rows: [n] } = await client.query(
    `SELECT (SELECT count(*) FROM grezzo.contatti_2025 WHERE file_origine = $1)::int AS nel_grezzo,
            (SELECT count(*) FROM t_riga)::int AS lette,
            (SELECT count(*) FROM t_pulita)::int AS pulite,
            (SELECT count(DISTINCT numero_riga) FROM t_esito WHERE in_quarantena)::int AS in_quarantena,
            (SELECT count(*) FROM pulito.contatto WHERE edizione = $2)::int AS nel_pulito,
            (SELECT count(*) FROM pulito.contatto WHERE edizione = $2 AND primo_contatto_in_fiera)::int AS persone,
            -- Nessuna e-mail, in nessuno dei tre posti dove scrive l'adattatore: nessun valore contiene «@».
            (SELECT count(*) FROM grezzo.contatti_2025 g WHERE g::text LIKE '%@%')::int
              + (SELECT count(*) FROM pulito.contatto p WHERE p::text LIKE '%@%')::int
              + (SELECT count(*) FROM quarantena.riga_quarantena q WHERE q.fonte = current_setting('arcade.fonte') AND q::text LIKE '%@%')::int AS con_chiocciola`,
    [file, anno],
  );
  const problemi = [];
  if (n.nel_grezzo !== nelFile) problemi.push(`nel grezzo ci sono ${n.nel_grezzo} righe, nel file ${nelFile}`);
  if (n.lette !== nelFile) problemi.push(`le regole hanno letto ${n.lette} righe, nel file ${nelFile}`);
  if (n.pulite + n.in_quarantena !== n.lette) problemi.push(`righe lette ${n.lette} ≠ pulite ${n.pulite} + in quarantena ${n.in_quarantena}`);
  if (n.nel_pulito !== n.pulite) problemi.push(`nel pulito ci sono ${n.nel_pulito} righe, le regole ne hanno date ${n.pulite}`);
  if (problemi.length > 0) throw new Error(`${file}: nessuna riga si deve perdere, e invece ${problemi.join('; ')}.`);
  if (n.con_chiocciola !== 0) throw new Error(`${file}: ${n.con_chiocciola} righe scritte contengono «@». L'e-mail non deve entrare nel database: annullo.`);

  const { rows: quarantena } = await client.query(
    `SELECT codice_regola, count(*)::int AS n FROM quarantena.riga_quarantena
      WHERE fonte = current_setting('arcade.fonte') GROUP BY codice_regola ORDER BY codice_regola`);
  return { ...n, quarantena };
}

export async function caricaFile(client, percorso, { senzaSalvare = false } = {}) {
  const { file, anno, righe } = leggiFile(percorso);
  const fonte = `contatti_${anno}`;

  await client.query('BEGIN');
  try {
    // Un solo caricamento dei contatti alla volta.
    await client.query('SELECT pg_advisory_xact_lock(hashtext($1))', ['caricamento.contatti']);
    await client.query(
      "SELECT set_config('arcade.file', $1, true), set_config('arcade.anno', $2, true), set_config('arcade.fonte', $3, true)",
      [file, String(anno), fonte],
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

const n = (v) => String(v).replace(/\B(?=(\d{3})+(?!\d))/g, '.');

function stampa({ file, numeri, regole, salvato }) {
  console.log(`\n${file}${salvato ? '' : '  (PROVA: annullato alla fine)'}  ·  senza e-mail`);
  console.log(`  righe nel grezzo ${n(numeri.nel_grezzo)} = pulite ${n(numeri.pulite)} + in quarantena ${n(numeri.in_quarantena)} (${numeri.quarantena.map((q) => `${q.codice_regola} ${q.n}`).join(', ')})`);
  console.log(`  nel pulito: persone diverse (primo_contatto_in_fiera) ${n(numeri.persone)}, altri contatti della stessa persona ${n(numeri.pulite - numeri.persone)}`);
  console.log('  regola      viste   corrette  in quarantena');
  for (const r of regole) {
    console.log(`  ${r.codice_regola}  ${n(r.righe_viste).padStart(8)} ${n(r.righe_corrette).padStart(9)} ${n(r.righe_in_quarantena).padStart(14)}`);
  }
}

async function main() {
  const argomenti = process.argv.slice(2);
  const senzaSalvare = argomenti.includes('--senza-salvare');
  const file = argomenti.filter((a) => !a.startsWith('--'));
  const daCaricare = file.length > 0 ? file.map((f) => resolve(f)) : [resolve(RADICE, 'dati', 'originali', 'contatti_stand_2025.csv')];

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
