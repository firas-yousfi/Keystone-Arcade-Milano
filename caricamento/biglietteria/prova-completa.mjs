// La prova del giro di fine giornata (sql/05-completa.sql, risposta del cliente del 26/11).
//
//   node biglietteria/prova-completa.mjs            lancia i controlli
//
// Tutto dentro una transazione che si annulla: inventa una giornata 2026 con un Family comprato in giornata, un codice
// che il file non porterà mai e uno del simulatore, esegue il completamento e controlla il risultato. Serve un
// database con le migrazioni V001–V020 (le credenziali di db/.env; un altro database con DB_NOME=…).
import { readFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { collega } from '../comune/database.mjs';

const SQL = readFileSync(join(dirname(fileURLToPath(import.meta.url)), 'sql', '05-completa.sql'), 'utf8');
const esiti = [];
const prova = (nome, ok, dettaglio = '') => esiti.push({ nome, ok, dettaglio });

const client = await collega();
const righe = async (testo, valori = []) => (await client.query(testo, valori)).rows;

// Una lettura accettata dell'API: la riga del grezzo e quella del pulito, come le scrive l'API quando il biglietto non
// è ancora in elenco (la prima del giorno è l'ingresso, le altre rientri).
async function lettura(evento, codice, ora, tipo, origine = 'reale') {
  const istante = `2026-12-18T${ora}:00+01:00`;
  const [g] = await righe(
    `INSERT INTO grezzo.ingressi_api (id_evento, codice_biglietto, varco, istante, esito, origine)
     VALUES ($1, $2, 'P1-ProvaFine', $3, 'OK', $4) RETURNING id_ricezione`, [evento, codice, istante, origine]);
  await righe(
    `INSERT INTO pulito.ingresso (fonte, riga_grezza, id_evento, codice_biglietto, codice_varco, codice_padiglione, istante,
                                  giorno, accettato, tipo_passaggio, persone_contate, origine)
     VALUES ('api', $1, $2, $3, 'P1-ProvaFine', 'P1', $4, '2026-12-18', true, $5, $6, $7)`,
    [g.id_ricezione, evento, codice, istante, tipo, tipo === 'ingresso' ? 1 : 0, origine]);
}

const tipi = async (codice) => (await righe(
  `SELECT string_agg(tipo_passaggio || ':' || persone_contate, ' ' ORDER BY istante) AS t
     FROM pulito.ingresso WHERE codice_biglietto = $1`, [codice]))[0].t;
const anomalie = async () => (await righe(
  `SELECT split_part(contenuto_grezzo, ',', 2) AS codice, stato FROM quarantena.riga_quarantena
    WHERE codice_regola = 'Q-ING-01' AND contenuto_grezzo LIKE 'PF-%' ORDER BY 1`));

async function completa() {
  await client.query("SELECT set_config('arcade.anno', '2026', true)");
  await client.query('DROP TABLE IF EXISTS t_senza_biglietto');
  await client.query(SQL);
}

try {
  await client.query('BEGIN');
  await righe(`INSERT INTO pulito.edizione (anno, primo_giorno, ultimo_giorno) VALUES (2026, '2026-12-18', '2026-12-20') ON CONFLICT (anno) DO NOTHING`);
  await righe(`INSERT INTO pulito.padiglione (codice, nome) VALUES ('P1', 'Padiglione di prova') ON CONFLICT (codice) DO NOTHING`);
  await righe(`INSERT INTO pulito.varco (codice, nome_2024, codice_padiglione) VALUES ('P1-ProvaFine', 'P1 Prova fine giornata', 'P1')`);
  await righe(`INSERT INTO pulito.tipo_biglietto (codice, nome, nome_2024, persone, validita, titolare_adulto)
               VALUES ('family', 'Family (prova)', 'Family (prova 2024)', 4, 'giorno', false) ON CONFLICT (codice) DO NOTHING`);
  await righe(`INSERT INTO qualita.regola (codice, fonte, condizione, trattamento, motivo, stato, domanda)
               VALUES ('Q-ING-01', 'prova', 'prova', 'regola_segnala', NULL, 'ASSUNZIONE', NULL) ON CONFLICT (codice) DO NOTHING`);

  // Sei persone passano con lo stesso codice di un Family, una volta sola con un codice mai venduto, due volte col simulatore.
  await lettura('PF-1', 'PROVA-FAM', '10:00', 'ingresso');
  for (let n = 2; n <= 5; n++) await lettura(`PF-${n}`, 'PROVA-FAM', `10:0${n}`, 'rientro');
  await lettura('PF-6', 'PROVA-MAI', '11:00', 'ingresso');
  await lettura('PF-7', 'PROVA-MAI', '12:00', 'rientro');
  await lettura('PF-8', 'PROVA-SIM', '11:00', 'ingresso', 'simulatore');

  await completa();
  prova('prima del file: il Family resta com\'era', await tipi('PROVA-FAM') === 'ingresso:1 rientro:0 rientro:0 rientro:0 rientro:0', await tipi('PROVA-FAM'));
  let a = await anomalie();
  prova('prima del file: un\'anomalia per ogni codice reale senza biglietto, nessuna per il simulatore',
    JSON.stringify(a.map((x) => x.codice)) === '["PROVA-FAM","PROVA-MAI"]', JSON.stringify(a));

  // Arriva il file della biglietteria: porta il Family, non porta PROVA-MAI.
  await righe(`INSERT INTO pulito.ordine (id_ordine, edizione, data_acquisto, canale) VALUES ('O-PROVA-FINE', 2026, '2026-12-18T09:00:00+01:00', 'Cassa')`);
  await righe(`INSERT INTO pulito.biglietto (id_biglietto, id_ordine, codice_tipo, giorno_valido, prezzo_eur, persone, fascia_eta, provincia, trattato_come_minore)
               VALUES ('PROVA-FAM', 'O-PROVA-FINE', 'family', '2026-12-18', 60.00, 4, 'famiglia', 'MI', false)`);
  await completa();
  prova('col file: il Family conta quattro persone, la quinta è un rientro',
    await tipi('PROVA-FAM') === 'ingresso:1 componente_gruppo:1 componente_gruppo:1 componente_gruppo:1 rientro:0', await tipi('PROVA-FAM'));
  a = await anomalie();
  prova('col file: resta solo l\'anomalia del codice che nel file non c\'è', JSON.stringify(a.map((x) => x.codice)) === '["PROVA-MAI"]', JSON.stringify(a));
  prova('il codice mai venduto continua a contare', await tipi('PROVA-MAI') === 'ingresso:1 rientro:0', await tipi('PROVA-MAI'));

  await completa();
  a = await anomalie();
  prova('rilanciato non duplica niente', a.length === 1 && await tipi('PROVA-FAM') === 'ingresso:1 componente_gruppo:1 componente_gruppo:1 componente_gruppo:1 rientro:0', JSON.stringify(a));
} finally {
  await client.query('ROLLBACK');
  await client.end();
}

for (const e of esiti) console.log(`${e.ok ? 'ok  ' : 'NO  '} ${e.nome}${e.ok ? '' : `: ${e.dettaglio}`}`);
const sbagliati = esiti.filter((e) => !e.ok).length;
console.log(`${esiti.length} controlli, ${sbagliati} sbagliati`);
if (sbagliati > 0 || esiti.length !== 6) process.exitCode = 1;
