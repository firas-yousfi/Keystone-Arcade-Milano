// Adattatore dei dati commerciali (M2 - T9): porta ARCADE_Commerciale.xlsx nel database.
//
//   grezzo       copia fedele dei cinque fogli (tutto testo, con il nome del file e il numero di riga)
//   pulito       pulito.edizione (2026) e pulito.padiglione (capienza provvisoria); commerciale.* dai file preparati
//                da trasforma-commerciale.mjs e aggancio-contratti-2024.mjs (cartella output/)
//   quarantena   i pagamenti anomali (Q-COM-10, Q-COM-12); gli agganci dei contratti 2024 sono tutti 88 su 88, nessuno in quarantena
//
// Prima si lanciano i due script che preparano i file, poi questo (`npm run commerciale` fa tutto in fila).
// Si può rilanciare quando si vuole: ogni tabella si riscrive dentro una sola transazione, e se un controllo
// non torna non resta niente a metà.
//
//   node commerciale/carica.mjs                 il file di dati/originali
//   node commerciale/carica.mjs --senza-salvare fa tutto e annulla alla fine (per provare)
import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { RADICE, collega } from '../comune/database.mjs';
import { apriXlsx } from './xlsx.mjs';

const CARTELLA = fileURLToPath(new URL('.', import.meta.url));
const FILE_XLSX = join(RADICE, 'dati', 'originali', 'ARCADE_Commerciale.xlsx');
const NOME_FILE = 'ARCADE_Commerciale.xlsx';
const FONTE = 'commerciale';

// Quello che deve risultare (analisi §9.2; sono i numeri del file del cliente).
export const ATTESI = {
  espositori: 135, stand: 130, voci_listino: 20, contratti: 198, contratti_2024: 88,
  righe_contratto: 950, pagamenti_in_quarantena: 10, agganci_2024: 88, agganci_con_espositore: 88, agganci_in_quarantena: 0,
};

// Valori che il cliente non ha ancora dato o ha dato come provvisori. Si scrivono solo se la tabella è vuota
// su quel punto: un valore già messo da altri non si tocca.
const EDIZIONE_2026 = { primo: '2026-12-18', ultimo: '2026-12-20', limiteVendite: '2026-12-03' }; // risposte del 5/11
const CAPIENZE_PROVVISORIE = { P1: 14000, P2: 4200, P3: 2300 }; // M2 - T5: valori del mockup, non del cliente

// ------------------------------------------------------------------ lettura dei file preparati

// CSV con virgolette (RFC 4180), come li scrive trasforma-commerciale.mjs. Restituisce oggetti di testo.
function leggiCsv(nome) {
  const testo = readFileSync(join(CARTELLA, 'output', nome), 'utf8').replace(/^﻿/, '');
  const righe = [];
  let riga = [], campo = '', tra = false;
  for (let i = 0; i < testo.length; i++) {
    const c = testo[i];
    if (tra) {
      if (c === '"' && testo[i + 1] === '"') { campo += '"'; i++; }
      else if (c === '"') tra = false;
      else campo += c;
    } else if (c === '"') tra = true;
    else if (c === ',') { riga.push(campo); campo = ''; }
    else if (c === '\n' || c === '\r') {
      if (c === '\r' && testo[i + 1] === '\n') i++;
      riga.push(campo); campo = '';
      if (riga.some((x) => x !== '')) righe.push(riga);
      riga = [];
    } else campo += c;
  }
  if (campo !== '' || riga.length > 0) { riga.push(campo); righe.push(riga); }
  const [intestazione, ...dati] = righe;
  return dati.map((r) => Object.fromEntries(intestazione.map((n, i) => [n, r[i] ?? ''])));
}

const nullo = (v) => (v === '' || v === undefined ? null : v);

// ------------------------------------------------------------------ scrittura

// Inserisce righe a gruppi con una sola istruzione per gruppo.
async function inserisci(db, tabella, colonne, righe, finale = '') {
  const GRUPPO = 500;
  for (let i = 0; i < righe.length; i += GRUPPO) {
    const pezzo = righe.slice(i, i + GRUPPO);
    const valori = [];
    const segnaposto = pezzo.map((r, k) => {
      valori.push(...r);
      return `(${r.map((_, j) => `$${k * colonne.length + j + 1}`).join(', ')})`;
    });
    await db.query(`INSERT INTO ${tabella} (${colonne.join(', ')}) VALUES ${segnaposto.join(', ')} ${finale}`, valori);
  }
}

const aggiorna = (colonne, chiave) =>
  `ON CONFLICT (${chiave.join(', ')}) DO UPDATE SET ` +
  colonne.filter((c) => !chiave.includes(c)).map((c) => `${c} = EXCLUDED.${c}`).join(', ');

async function scriviGrezzo(db, righe) {
  const fogli = [
    ['Espositori', 'grezzo.espositori', ['id_espositore', 'ragione_sociale', 'partita_iva', 'settore', 'citta', 'referente', 'email_referente']],
    ['Planimetria', 'grezzo.planimetria', ['codice_stand', 'padiglione', 'nome_padiglione', 'mq', 'posizione', 'attivo_dal']],
    ['Listino_2026', 'grezzo.listino_2026', ['codice', 'voce', 'unita', 'prezzo_unitario_eur', 'disponibilita', 'note']],
    ['Contratti', 'grezzo.contratti', ['id_contratto', 'edizione', 'id_espositore', 'ragione_sociale', 'partita_iva', 'codice_stand', 'data_firma', 'imponibile_listino_eur', 'sconto_pct', 'imponibile_eur', 'acconto_scadenza', 'acconto_pagato_il', 'saldo_scadenza', 'saldo_pagato_il', 'rinnovo']],
    ['Righe_contratto', 'grezzo.righe_contratto', ['id_contratto', 'riga', 'codice_voce', 'descrizione', 'quantita', 'prezzo_unitario_eur', 'importo_eur']],
  ];
  const conteggi = {};
  const lette = {};
  for (const [foglio, tabella, colonne] of fogli) {
    const r = righe(foglio, colonne);
    lette[foglio] = r;
    await db.query(`DELETE FROM ${tabella} WHERE file_origine = $1`, [NOME_FILE]);
    // numero_riga: 1 = prima riga di dati dopo l'intestazione (la riga 2 del foglio)
    await inserisci(db, tabella, ['file_origine', 'numero_riga', ...colonne],
      r.map((x) => [NOME_FILE, x.numero_riga - 1, ...colonne.map((c) => x.valori[c])]));
    conteggi[foglio] = r.length;
  }
  return { conteggi, lette };
}

async function scriviPulito(db) {
  // Edizione 2026: solo se manca. Le altre due le scrive l'adattatore della biglietteria.
  await db.query(
    `INSERT INTO pulito.edizione (anno, primo_giorno, ultimo_giorno, date_confermate, data_limite_vendite)
     VALUES (2026, $1, $2, true, $3) ON CONFLICT (anno) DO NOTHING`,
    [EDIZIONE_2026.primo, EDIZIONE_2026.ultimo, EDIZIONE_2026.limiteVendite]);
  // Padiglioni: già scritti dall'adattatore dei tornelli (in tempi diversi); la capienza si mette solo se vuota.
  // Se mancano, gli stand non si possono scrivere (fk_stand_padiglione): meglio dirlo con il rimedio, prima di fermarsi.
  const mancanti = (await db.query('SELECT p FROM unnest($1::text[]) AS p WHERE NOT EXISTS (SELECT 1 FROM pulito.padiglione WHERE codice = p) ORDER BY p',
    [Object.keys(CAPIENZE_PROVVISORIE)])).rows.map((r) => r.p);
  if (mancanti.length > 0) {
    throw new Error(`Mancano i padiglioni ${mancanti.join(', ')} in pulito.padiglione: li scrive l'adattatore dei tornelli (npm run tornelli). L'ordine è biglietteria, tornelli, commerciale.`);
  }
  for (const [codice, capienza] of Object.entries(CAPIENZE_PROVVISORIE)) {
    await db.query('UPDATE pulito.padiglione SET capienza = $2 WHERE codice = $1 AND capienza IS NULL', [codice, capienza]);
  }

  const espositori = leggiCsv('espositori.csv');
  const colE = ['id_espositore', 'ragione_sociale', 'partita_iva', 'settore', 'citta', 'referente', 'email_referente'];
  await inserisci(db, 'commerciale.espositore', colE, espositori.map((r) => colE.map((c) => nullo(r[c]))), aggiorna(colE, ['id_espositore']));

  const stand = leggiCsv('stand.csv');
  const colS = ['codice_stand', 'codice_padiglione', 'mq', 'posizione', 'attivo_dal'];
  await inserisci(db, 'commerciale.stand', colS, stand.map((r) => colS.map((c) => r[c])), aggiorna(colS, ['codice_stand']));

  const listino = leggiCsv('listino.csv');
  const colL = ['edizione', 'codice', 'voce', 'unita', 'prezzo_unitario_eur', 'disponibilita', 'note', 'categoria', 'percentuale'];
  // `disponibilita` nel file può essere «da planimetria»: nel database è un numero, e solo per le sponsorizzazioni.
  const disponibilita = (v) => (/^\d+$/.test(v) ? Number(v) : null);
  await inserisci(db, 'commerciale.voce_listino', colL,
    listino.map((r) => colL.map((c) => (c === 'disponibilita' ? disponibilita(r[c]) : nullo(r[c])))), aggiorna(colL, ['edizione', 'codice']));

  const agganci = leggiCsv('agganci_contratti_2024.csv');
  const contratti = leggiCsv('contratti.csv');
  const colC = ['id_contratto', 'edizione', 'id_espositore', 'partita_iva', 'codice_stand', 'data_firma', 'imponibile_listino_eur', 'sconto_pct', 'imponibile_eur', 'rinnovo', 'stato', 'chiusore', 'approvato_da', 'commento_approvazione'];
  await inserisci(db, 'commerciale.contratto', colC,
    contratti.map((r) => colC.map((c) => nullo(r[c]))),
    aggiorna(colC, ['id_contratto']));

  const righe = leggiCsv('righe_contratto.csv');
  const colR = ['id_contratto', 'riga', 'codice_voce', 'descrizione', 'quantita', 'prezzo_unitario_eur', 'importo_eur'];
  await inserisci(db, 'commerciale.riga_contratto', colR, righe.map((r) => colR.map((c) => nullo(r[c]))), aggiorna(colR, ['id_contratto', 'riga']));

  const pagamenti = leggiCsv('pagamenti.csv');
  const colP = ['id_contratto', 'tipo', 'scadenza', 'importo_previsto_eur', 'pagato_il', 'importo_eur'];
  await inserisci(db, 'commerciale.pagamento', colP, pagamenti.map((r) => colP.map((c) => nullo(r[c]))), aggiorna(colP, ['id_contratto', 'tipo']));

  // Aggancio dei contratti 2024, 88 su 88 (V008 ha aggiunto `conferma_cliente` ai metodi). La colonna
  // `codice_regola` è obbligatoria: per i nove contratti senza regola nel file (sei collegati per lo stesso stand
  // del 2025, tre confermati dal cliente) si scrive Q-COM-06, la proposta di aggancio-contratti-2024.md,
  // da confermare con Firas.
  const colA = ['id_contratto', 'id_espositore', 'metodo', 'codice_regola', 'verificato'];
  await inserisci(db, 'commerciale.aggancio_contratto_2024', colA,
    agganci.map((a) => [a.id_contratto, nullo(a.id_espositore), a.metodo, a.codice_regola || 'Q-COM-06', a.verificato === 'true']),
    aggiorna(colA, ['id_contratto']));

  return { agganci, contratti };
}

async function scriviQuarantena(db, lette, agganci) {
  // riga del grezzo di un contratto, e il suo contenuto come testo
  const perContratto = new Map(lette.Contratti.map((r) => [r.valori.id_contratto, r]));
  const trovate = [];
  const riga = (id) => {
    const r = perContratto.get(id);
    if (!r) throw new Error(`Il contratto ${id} non è nel foglio Contratti`);
    return r;
  };
  const testo = (r) => JSON.stringify(r.valori);

  for (const q of leggiCsv('quarantena_pagamenti.csv')) {
    const r = riga(q.id_contratto);
    trovate.push({ codice: q.codice_regola, parte: q.tipo, riga: r.numero_riga - 1, contenuto: testo(r), motivo: q.motivo,
      proposta: q.codice_regola === 'Q-COM-10' ? 'Chiedere all\'amministrazione la data in cui è stato pagato l\'acconto' : 'Controllare le date dei due pagamenti con l\'amministrazione' });
  }
  // Le righe ancora da gestire che le regole non trovano più si tolgono; quelle già gestite restano.
  await db.query(
    `DELETE FROM quarantena.riga_quarantena WHERE fonte = $1 AND stato = 'da_gestire'
       AND (tabella_grezza, riga_grezza, coalesce(parte, ''), codice_regola) NOT IN (
         SELECT 'grezzo.contratti', r, p, c FROM unnest($2::bigint[], $3::text[], $4::text[]) AS t(r, p, c))`,
    [FONTE, trovate.map((t) => t.riga), trovate.map((t) => t.parte), trovate.map((t) => t.codice)]);
  for (const t of trovate) {
    await db.query(
      `INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, parte, contenuto_grezzo, codice_regola, motivo, proposta)
       VALUES ($1, 'grezzo.contratti', $2, $3, $4, $5, $6, $7)
       ON CONFLICT (fonte, tabella_grezza, riga_grezza, parte, codice_regola)
       DO UPDATE SET contenuto_grezzo = EXCLUDED.contenuto_grezzo, motivo = EXCLUDED.motivo, proposta = EXCLUDED.proposta`,
      [FONTE, t.riga, t.parte, t.contenuto, t.codice, t.motivo, t.proposta]);
  }

  // Contatori delle regole che questo adattatore sa contare (le altre Q-COM non hanno ancora un controllo).
  const conta = (cod) => trovate.filter((t) => t.codice === cod).length;
  const per = (m) => agganci.filter((a) => a.metodo === m).length;
  // Le due segnalazioni sui saldi (M2 - T16): non vanno in quarantena e non cambiano cosa si carica, ma il rapporto di
  // qualità le deve contare. Q-COM-11: saldo senza data e acconto con la data, un credito aperto (risposta del cliente
  // del 5/11). Q-COM-13: saldo pagato dopo l'apertura, come lo conta trasforma-commerciale.mjs.
  const pagamenti = Map.groupBy(leggiCsv('pagamenti.csv'), (p) => p.id_contratto);
  const creditiAperti = [...pagamenti.values()].filter((p) =>
    p.some((x) => x.tipo === 'saldo' && x.pagato_il === '') && p.some((x) => x.tipo === 'acconto' && x.pagato_il !== '')).length;
  const saldiTardivi = leggiCsv('controllo_saldi_tardivi.csv').length;
  const contatori = [
    ['Q-COM-04', agganci.length, per('nome_uguale'), 0],
    ['Q-COM-05', agganci.length - per('nome_uguale'), per('senza_forma_giuridica'), 0],
    ['Q-COM-06', per('stesso_stand_2025') + per('conferma_cliente'), per('stesso_stand_2025') + per('conferma_cliente'), conta('Q-COM-06')],
    ['Q-COM-10', lette.Contratti.length, 0, conta('Q-COM-10')],
    ['Q-COM-11', creditiAperti, 0, 0],
    ['Q-COM-12', lette.Contratti.length, 0, conta('Q-COM-12')],
    ['Q-COM-13', saldiTardivi, 0, 0],
  ];
  for (const [codice, viste, corrette, quarantena] of contatori) {
    await db.query(
      `INSERT INTO qualita.conteggio_regola (fonte, codice_regola, righe_viste, righe_corrette, righe_in_quarantena)
       VALUES ($1, $2, $3, $4, $5)
       ON CONFLICT (fonte, codice_regola) DO UPDATE SET righe_viste = EXCLUDED.righe_viste,
         righe_corrette = EXCLUDED.righe_corrette, righe_in_quarantena = EXCLUDED.righe_in_quarantena, calcolato_il = now()`,
      [FONTE, codice, viste, corrette, quarantena]);
  }
  return trovate.length;
}

async function controlla(db, quarantena) {
  const n = async (sql) => Number((await db.query(sql)).rows[0].n);
  const trovati = {
    espositori: await n('SELECT count(*) AS n FROM commerciale.espositore'),
    stand: await n('SELECT count(*) AS n FROM commerciale.stand'),
    voci_listino: await n('SELECT count(*) AS n FROM commerciale.voce_listino'),
    contratti: await n('SELECT count(*) AS n FROM commerciale.contratto'),
    contratti_2024: await n('SELECT count(*) AS n FROM commerciale.contratto WHERE edizione = 2024'),
    righe_contratto: await n('SELECT count(*) AS n FROM commerciale.riga_contratto'),
    pagamenti_in_quarantena: await n(`SELECT count(*) AS n FROM quarantena.riga_quarantena WHERE fonte = '${FONTE}' AND parte IN ('acconto', 'saldo')`),
    agganci_2024: await n('SELECT count(*) AS n FROM commerciale.aggancio_contratto_2024'),
    agganci_con_espositore: await n('SELECT count(*) AS n FROM commerciale.aggancio_contratto_2024 WHERE id_espositore IS NOT NULL'),
    agganci_in_quarantena: await n(`SELECT count(*) AS n FROM quarantena.riga_quarantena WHERE fonte = '${FONTE}' AND parte = 'aggancio'`),
  };
  const sbagliati = Object.entries(ATTESI).filter(([k, v]) => trovati[k] !== v);
  return { trovati, sbagliati };
}

// ------------------------------------------------------------------ principale

const senzaSalvare = process.argv.includes('--senza-salvare');
const db = await collega();
try {
  const righe = apriXlsx(FILE_XLSX);
  await db.query('BEGIN');
  const { conteggi, lette } = await scriviGrezzo(db, righe);
  const { agganci } = await scriviPulito(db);
  const quarantena = await scriviQuarantena(db, lette, agganci);
  const { trovati, sbagliati } = await controlla(db, quarantena);

  console.log('Grezzo:', JSON.stringify(conteggi));
  console.log('Pulito:', JSON.stringify(trovati));
  console.log(`Quarantena: ${quarantena} righe (pagamenti ${trovati.pagamenti_in_quarantena}, agganci ${trovati.agganci_in_quarantena})`);
  if (sbagliati.length > 0) {
    await db.query('ROLLBACK');
    throw new Error(`Non torna e non ho salvato niente: ${sbagliati.map(([k, v]) => `${k} atteso ${v}, trovato ${trovati[k]}`).join('; ')}`);
  }
  await db.query(senzaSalvare ? 'ROLLBACK' : 'COMMIT');
  console.log(senzaSalvare ? 'Tutto torna. Annullato come richiesto (--senza-salvare).' : 'Tutto torna. Salvato.');
} catch (errore) {
  await db.query('ROLLBACK').catch(() => {});
  console.error(errore.message);
  process.exitCode = 1;
} finally {
  await db.end();
}
