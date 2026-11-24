// Edizione 2027 e listino 2027, provvisori (M8 - T8, nota del 21/11): servono al rinnovo (M4 - T5, M5 - T3).
//
//   node edizione-2027/carica.mjs            scrive l'edizione 2027 e le voci del listino 2027
//   node edizione-2027/carica.mjs --stato    mostra cosa c'è nel database, senza cambiare niente
//   --senza-salvare                          fa tutto e annulla alla fine (per provare)
//
// Nessuna modifica allo schema: scrive solo in pulito.edizione (una riga) e in commerciale.voce_listino.
// Una sola transazione e rilanciabile: la seconda volta non cambia niente. Non sovrascrive mai quello che c'è già
// (un'edizione 2027 con le date confermate, una voce 2027 con un prezzo cambiato dopo).
//
// ASSUNZIONI (provvisorie, da confermare con il cliente):
//   - date: venerdì 17, sabato 18 e domenica 19 dicembre 2027 (venerdì–domenica come il 2026), date_confermate falso;
//   - data_limite_vendite: quindici giorni prima dell'apertura (come il 2026: 3/12 per l'apertura del 18/12), cioè 2/12/2027;
//   - scadenza_prelazione: 31/3/2027, provvisoria (la domanda al cliente sulla prelazione è ancora aperta); l'API la dà in
//     leggiListino e l'app e il flusso del rinnovo la leggono da lì;
//   - validità del preventivo, soglie e aliquota IVA: quelle dell'edizione 2026;
//   - listino: le voci del 2026 con edizione = 2027, con i prezzi del 2026.
import { fileURLToPath } from 'node:url';
import { collega } from '../comune/database.mjs';

export const ANNO = 2027;
export const ANNO_BASE = 2026;
export const PRIMO_GIORNO = '2027-12-17';
export const ULTIMO_GIORNO = '2027-12-19';
export const GIORNI_LIMITE_VENDITE = 15;
export const SCADENZA_PRELAZIONE = '2027-03-31';

async function fotografia(c) {
  const una = async (sql, ...p) => (await c.query(sql, p)).rows[0];
  return {
    edizione_2027: await una(
      `SELECT anno, primo_giorno::text, ultimo_giorno::text, date_confermate, data_limite_vendite::text, scadenza_prelazione::text,
              validita_preventivo_giorni, soglia_sconto_senza_approvazione::text, soglia_avviso_presenze::text, aliquota_iva::text
         FROM pulito.edizione WHERE anno = $1`, ANNO),
    voci_2027: Number((await una('SELECT count(*) n FROM commerciale.voce_listino WHERE edizione = $1', ANNO)).n),
    voci_2026: Number((await una('SELECT count(*) n FROM commerciale.voce_listino WHERE edizione = $1', ANNO_BASE)).n),
  };
}

export async function lancia(argomenti = [], clienteEsterno = null) {
  const soloStato = argomenti.includes('--stato');
  const senzaSalvare = argomenti.includes('--senza-salvare');
  const c = clienteEsterno ?? (await collega());
  const messaggi = [];
  try {
    await c.query('BEGIN');
    const prima = await fotografia(c);
    if (!soloStato) {
      const base = (await c.query('SELECT * FROM pulito.edizione WHERE anno = $1', [ANNO_BASE])).rows[0];
      if (!base) throw new Error(`Non c'è l'edizione ${ANNO_BASE} nel database: non so da dove copiare i parametri.`);
      if (prima.voci_2026 === 0) throw new Error(`Non ci sono voci del listino ${ANNO_BASE} da copiare.`);

      if (prima.edizione_2027?.date_confermate) {
        messaggi.push(`Edizione ${ANNO}: ha le date confermate, non la tocco.`);
      } else {
        await c.query(
          `INSERT INTO pulito.edizione (anno, primo_giorno, ultimo_giorno, date_confermate, data_limite_vendite, scadenza_prelazione,
                                        validita_preventivo_giorni, soglia_sconto_senza_approvazione, soglia_avviso_presenze, aliquota_iva)
           VALUES ($1, $2::date, $3::date, false, $2::date - $4::int, $5::date, $6, $7, $8, $9)
           ON CONFLICT (anno) DO UPDATE SET
             primo_giorno = EXCLUDED.primo_giorno, ultimo_giorno = EXCLUDED.ultimo_giorno, date_confermate = false,
             data_limite_vendite = EXCLUDED.data_limite_vendite, scadenza_prelazione = EXCLUDED.scadenza_prelazione,
             validita_preventivo_giorni = EXCLUDED.validita_preventivo_giorni,
             soglia_sconto_senza_approvazione = EXCLUDED.soglia_sconto_senza_approvazione,
             soglia_avviso_presenze = EXCLUDED.soglia_avviso_presenze, aliquota_iva = EXCLUDED.aliquota_iva`,
          [ANNO, PRIMO_GIORNO, ULTIMO_GIORNO, GIORNI_LIMITE_VENDITE, SCADENZA_PRELAZIONE, base.validita_preventivo_giorni,
            base.soglia_sconto_senza_approvazione, base.soglia_avviso_presenze, base.aliquota_iva]);
      }

      // Le voci già presenti nel 2027 non si toccano: se qualcuno ha cambiato un prezzo, resta com'è.
      const nuove = await c.query(
        `INSERT INTO commerciale.voce_listino (edizione, codice, voce, unita, prezzo_unitario_eur, disponibilita, note, categoria, percentuale)
         SELECT $1, codice, voce, unita, prezzo_unitario_eur, disponibilita, note, categoria, percentuale
           FROM commerciale.voce_listino WHERE edizione = $2
         ON CONFLICT (edizione, codice) DO NOTHING`, [ANNO, ANNO_BASE]);
      messaggi.push(`Voci del listino ${ANNO} nuove: ${nuove.rowCount}.`);
    }
    const dopo = await fotografia(c);
    await c.query(soloStato || senzaSalvare ? 'ROLLBACK' : 'COMMIT');
    return { prima, dopo, messaggi, salvato: !soloStato && !senzaSalvare };
  } catch (errore) {
    await c.query('ROLLBACK').catch(() => {});
    throw errore;
  } finally {
    if (!clienteEsterno) await c.end();
  }
}

if (process.argv[1] === fileURLToPath(import.meta.url)) {
  try {
    const r = await lancia(process.argv.slice(2));
    console.log('Prima:', JSON.stringify(r.prima));
    r.messaggi.forEach((m) => console.log(m));
    console.log('Dopo :', JSON.stringify(r.dopo));
    if (process.argv.includes('--senza-salvare')) console.log('(--senza-salvare: annullato, non è cambiato niente)');
  } catch (errore) {
    console.error(`ERRORE: ${errore.message}`);
    process.exitCode = 1;
  }
}
