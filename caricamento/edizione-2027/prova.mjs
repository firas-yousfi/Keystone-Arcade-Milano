// Prova dello script dell'edizione 2027 (M8 - T8). Scrive, rilancia, cambia un prezzo, conferma le date, controlla che
// il 2026 non cambi mai e alla fine toglie tutto quello che ha scritto: il database è com'era prima.
// Si ferma se il 2027 c'è già (non lo toglie al posto tuo). Va lanciata solo su un database di sviluppo.
//
//   node edizione-2027/prova.mjs
import { collega } from '../comune/database.mjs';
import { ANNO, ANNO_BASE, PRIMO_GIORNO, ULTIMO_GIORNO, SCADENZA_PRELAZIONE, lancia } from './carica.mjs';

let errori = 0;
function controlla(nome, ok, dettaglio = '') {
  console.log(`${ok ? 'OK ' : 'ERRORE'} ${nome}${dettaglio ? ` — ${dettaglio}` : ''}`);
  if (!ok) errori++;
}
const uguali = (a, b) => JSON.stringify(a) === JSON.stringify(b);

const c = await collega();
const q = async (sql, ...p) => (await c.query(sql, p)).rows;
const edizione = (anno) => q(`SELECT anno, primo_giorno::text, ultimo_giorno::text, date_confermate, data_limite_vendite::text, scadenza_prelazione::text,
  validita_preventivo_giorni, soglia_sconto_senza_approvazione::text, soglia_avviso_presenze::text, aliquota_iva::text FROM pulito.edizione WHERE anno = $1`, anno);
const voci = (anno) => q('SELECT codice, voce, unita, prezzo_unitario_eur::text, disponibilita, note, categoria, percentuale::text FROM commerciale.voce_listino WHERE edizione = $1 ORDER BY codice', anno);
const altro = async () => ({
  contratti: (await q('SELECT count(*)::int n FROM commerciale.contratto'))[0].n,
  stand: (await q('SELECT count(*)::int n FROM commerciale.stand'))[0].n,
  edizioni: (await q('SELECT count(*)::int n FROM pulito.edizione WHERE anno <> $1', ANNO))[0].n,
});

try {
  if ((await edizione(ANNO)).length > 0 || (await voci(ANNO)).length > 0) {
    throw new Error(`Nel database c'è già qualcosa del ${ANNO}: la prova non lo toglie. Usa un database di sviluppo senza il ${ANNO}.`);
  }
  const base = { edizione: await edizione(ANNO_BASE), voci: await voci(ANNO_BASE), altro: await altro() };
  controlla(`parto da un database con il ${ANNO_BASE} e senza il ${ANNO}`, base.edizione.length === 1 && base.voci.length > 0, `${base.voci.length} voci nel ${ANNO_BASE}`);
  controlla(`${PRIMO_GIORNO} è un venerdì e ${ULTIMO_GIORNO} una domenica`, new Date(`${PRIMO_GIORNO}T12:00:00Z`).getUTCDay() === 5 && new Date(`${ULTIMO_GIORNO}T12:00:00Z`).getUTCDay() === 0);

  // 1. a secco: non resta niente
  const secco = await lancia(['--senza-salvare'], c);
  controlla('--senza-salvare: dice cosa farebbe ma non scrive niente', !secco.salvato && secco.dopo.voci_2027 === base.voci.length && (await voci(ANNO)).length === 0 && (await edizione(ANNO)).length === 0);

  // 2. scrive
  const uno = await lancia([], c);
  const e = (await edizione(ANNO))[0];
  controlla('l\'edizione 2027 ha le date provvisorie e date_confermate falso', e.primo_giorno === PRIMO_GIORNO && e.ultimo_giorno === ULTIMO_GIORNO && e.date_confermate === false, JSON.stringify([e.primo_giorno, e.ultimo_giorno, e.date_confermate]));
  controlla('data_limite_vendite è quindici giorni prima dell\'apertura (2/12/2027)', e.data_limite_vendite === '2027-12-02', e.data_limite_vendite);
  const b = base.edizione[0];
  controlla('validità, soglie e aliquota sono quelle del 2026', ['validita_preventivo_giorni', 'soglia_sconto_senza_approvazione', 'soglia_avviso_presenze', 'aliquota_iva'].every((k) => e[k] === b[k]));
  controlla('la scadenza della prelazione è 31/3/2027 (provvisoria) e non quella del 2026', e.scadenza_prelazione === SCADENZA_PRELAZIONE && e.scadenza_prelazione !== b.scadenza_prelazione, String(e.scadenza_prelazione));
  controlla('le voci del 2027 sono tutte quelle del 2026, uguali in ogni colonna', uguali(await voci(ANNO), base.voci), `${uno.dopo.voci_2027} voci`);
  controlla('il 2026 non è cambiato (edizione e listino)', uguali(await edizione(ANNO_BASE), base.edizione) && uguali(await voci(ANNO_BASE), base.voci));
  controlla('nessun contratto, stand o altra edizione è cambiato', uguali(await altro(), base.altro));

  // 3. rilancio: stessi numeri
  const due = await lancia([], c);
  controlla('rilancio: stessi numeri e nessuna voce nuova', uguali(due.dopo, uno.dopo) && due.messaggi.some((m) => m.endsWith('nuove: 0.')), due.messaggi.join(' '));

  // 4. un prezzo cambiato nel 2027 resta com'è
  const [area] = await q(`SELECT codice, prezzo_unitario_eur::text p FROM commerciale.voce_listino WHERE edizione = $1 AND categoria = 'area' ORDER BY codice LIMIT 1`, ANNO);
  await q('UPDATE commerciale.voce_listino SET prezzo_unitario_eur = prezzo_unitario_eur + 1 WHERE edizione = $1 AND codice = $2', ANNO, area.codice);
  const cambiato = (await q('SELECT prezzo_unitario_eur::text p FROM commerciale.voce_listino WHERE edizione = $1 AND codice = $2', ANNO, area.codice))[0].p;
  await lancia([], c);
  const dopoRilancio = (await q('SELECT prezzo_unitario_eur::text p FROM commerciale.voce_listino WHERE edizione = $1 AND codice = $2', ANNO, area.codice))[0].p;
  controlla('un prezzo cambiato nel 2027 non viene sovrascritto dal rilancio', dopoRilancio === cambiato && cambiato !== area.p, `${area.codice}: ${area.p} → ${dopoRilancio}`);

  // 5. date confermate: l'edizione non si tocca
  await q("UPDATE pulito.edizione SET date_confermate = true, primo_giorno = '2027-12-10', ultimo_giorno = '2027-12-12', data_limite_vendite = '2027-11-25' WHERE anno = $1", ANNO);
  const tre = await lancia([], c);
  const dopoConferma = (await edizione(ANNO))[0];
  controlla('con le date confermate l\'edizione 2027 non si tocca', dopoConferma.primo_giorno === '2027-12-10' && dopoConferma.date_confermate === true && tre.messaggi.some((m) => m.includes('non la tocco')));

  // 6. --stato non cambia niente
  const prima = JSON.stringify(await voci(ANNO));
  const stato = await lancia(['--stato'], c);
  controlla('--stato non cambia niente', !stato.salvato && JSON.stringify(await voci(ANNO)) === prima);
} catch (errore) {
  console.error(`ERRORE: ${errore.message}`);
  errori++;
} finally {
  // toglie solo quello che ha scritto la prova (solo se il 2027 non c'era prima)
  if (errori === 0 || process.env.PROVA_TOGLI_SEMPRE === '1') {
    await c.query('DELETE FROM commerciale.voce_listino WHERE edizione = $1', [ANNO]).catch(() => {});
    await c.query('DELETE FROM pulito.edizione WHERE anno = $1', [ANNO]).catch(() => {});
  }
  const pulito = (await edizione(ANNO)).length === 0 && (await voci(ANNO)).length === 0;
  controlla('alla fine il database è com\'era prima (niente 2027)', pulito || errori > 0);
  await c.end();
}
console.log(errori === 0 ? '\nTUTTE LE PROVE SONO RIUSCITE' : `\n${errori} PROVE FALLITE`);
process.exitCode = errori === 0 ? 0 : 1;
