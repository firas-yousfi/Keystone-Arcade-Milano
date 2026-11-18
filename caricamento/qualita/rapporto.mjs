// Rapporto di qualità dei dati (M2 - T16): rigenera docs/lavoro-svolto/M2/rapporto-qualita.md dalle viste
// qualita.riepilogo_fonti, qualita.rapporto e kpi.rinnovi (V013).
//
// Lo script riscrive solo il blocco fra i due segni INIZIO e FINE nel file: il testo scritto a mano (cosa ho fatto,
// come l'ho provato, cosa resta aperto) resta com'è. Il blocco dipende solo dai dati: niente date di calcolo, niente
// nomi, e-mail o contenuto delle righe (solo conteggi, codici di regola, motivi e proposte). Due lanci di fila danno
// lo stesso file.
//
//   node qualita/rapporto.mjs                      rigenera il file
//   node qualita/rapporto.mjs --controlla          non scrive: esce con 1 se il file non è aggiornato
import { readFileSync, writeFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { RADICE, collega } from '../comune/database.mjs';

export const FILE_RAPPORTO = resolve(RADICE, 'docs', 'lavoro-svolto', 'M2', 'rapporto-qualita.md');
export const INIZIO = '<!-- INIZIO RAPPORTO GENERATO: non modificare a mano, si rigenera con `npm run rapporto` (cartella caricamento/) -->';
export const FINE = '<!-- FINE RAPPORTO GENERATO -->';

const TRATTAMENTO = {
  correggi: 'si corregge', regola: 'regola', regola_segnala: 'si segnala', quarantena: 'quarantena', esclusione: 'esclusione',
};

const n = (v) => String(v).replace(/\B(?=(\d{3})+(?!\d))/g, '.');
const euro = (v) => `${n(Math.round(Number(v)))} €`;
const cella = (t) => String(t ?? '').replace(/\|/g, '\\|').replace(/\s+/g, ' ').trim();
const tabella = (intestazione, righe) => [
  `| ${intestazione.join(' | ')} |`,
  `|${intestazione.map(() => '---').join('|')}|`,
  ...righe.map((r) => `| ${r.map(cella).join(' | ')} |`),
].join('\n');

// Il blocco del rapporto, dal database a cui è collegato `client`.
export async function generaBlocco(client) {
  const tutte = async (sql) => (await client.query(sql)).rows;
  const fonti = await tutte('SELECT * FROM qualita.riepilogo_fonti ORDER BY ordine');
  const regole = await tutte('SELECT r.*, f.ordine FROM qualita.rapporto r JOIN qualita.riepilogo_fonti f ON f.fonte = r.fonte AND f.principale ORDER BY f.ordine, r.codice_regola');
  const daGestire = await tutte(`
    SELECT q.fonte, q.codice_regola, r.motivo, count(*)::int AS voci, count(DISTINCT (q.riga_grezza, coalesce(q.parte, '')))::int AS righe,
           string_agg(DISTINCT q.proposta, ' / ') AS proposta
      FROM quarantena.riga_quarantena q JOIN qualita.regola r ON r.codice = q.codice_regola
     WHERE q.stato = 'da_gestire' GROUP BY q.fonte, q.codice_regola, r.motivo ORDER BY q.fonte, q.codice_regola`);
  const rinnovi = await tutte(`
    SELECT edizione, edizione_precedente,
           count(*) FILTER (WHERE stato = 'tornato')::int AS tornati,
           count(contratto_precedente)::int AS precedenti,
           count(*) FILTER (WHERE stato = 'perso')::int AS persi,
           coalesce(sum(valore_precedente_eur) FILTER (WHERE stato = 'perso'), 0) AS valore_persi,
           count(*) FILTER (WHERE stato = 'nuovo')::int AS nuovi,
           coalesce(sum(valore_eur) FILTER (WHERE stato = 'nuovo'), 0) AS valore_nuovi,
           count(*) FILTER (WHERE NOT rinnovo_coerente)::int AS incoerenti
      FROM kpi.rinnovi GROUP BY edizione, edizione_precedente ORDER BY edizione`);

  const out = [INIZIO, ''];
  out.push('### Riepilogo per fonte', '');
  out.push('Prima = righe del file del cliente (grezzo); dopo = righe nel pulito. Una riga in quarantena conta una volta anche se più regole la riguardano. Le escluse sono righe della quarantena che l\'ufficio ha escluso.', '');
  out.push(tabella(
    ['Fonte', 'Che cosa', 'Prima (grezzo)', 'Dopo (pulito)', 'In quarantena', 'Escluse', 'Voci da gestire', 'Grezzo = pulito + quarantena'],
    fonti.map((f) => [f.fonte, f.oggetto, n(f.righe_grezze), n(f.righe_pulite), n(f.righe_in_quarantena), n(f.righe_escluse), n(f.voci_da_gestire),
      f.torna ? 'sì' : `**NO** (${n(f.righe_grezze)} ≠ ${n(f.righe_pulite)} + ${n(f.righe_in_quarantena)})`]),
  ), '');
  const nonTorna = fonti.filter((f) => !f.torna);
  out.push(nonTorna.length === 0
    ? `**Nessuna riga si perde**: per tutte le ${fonti.length} righe del riepilogo grezzo = pulito + quarantena.`
    : `**ATTENZIONE: ${nonTorna.length} righe del riepilogo non tornano** (${nonTorna.map((f) => `${f.fonte}, ${f.oggetto}`).join('; ')}).`, '');

  out.push('### Per fonte e regola', '');
  out.push('Viste = righe a cui la regola si applica; corrette = righe in cui la regola ha cambiato un valore o scritto una decisione nel pulito; in quarantena = righe che la regola ha messo da parte (i contatori li scrive ogni adattatore). «non contata»: l\'adattatore non scrive il contatore di quella regola.', '');
  for (const f of fonti.filter((x) => x.principale)) {
    const proprie = regole.filter((r) => r.fonte === f.fonte);
    out.push(`#### ${f.fonte} · ${f.oggetto}: prima ${n(f.righe_grezze)}, dopo ${n(f.righe_pulite)}`, '');
    out.push(tabella(
      ['Regola', 'Che cosa controlla', 'Trattamento', 'Viste', 'Corrette', 'In quarantena', 'Da gestire', 'Escluse'],
      proprie.map((r) => [
        `${r.codice_regola}${r.attiva ? '' : ' (non vale più)'}`, r.descrizione, TRATTAMENTO[r.trattamento] ?? r.trattamento,
        r.contata ? n(r.righe_viste) : 'non contata', r.contata ? n(r.righe_corrette) : '—', r.contata ? n(r.righe_in_quarantena) : '—',
        n(r.voci_da_gestire), n(r.voci_escluse)]),
    ), '');
  }

  out.push('### Contate a parte: segnalazioni che non sono quarantena', '');
  const segnalate = regole.filter((r) => r.trattamento === 'regola_segnala' && r.contata && r.righe_viste > 0);
  out.push(segnalate.length === 0 ? 'Nessuna.' : tabella(
    ['Fonte', 'Regola', 'Che cosa', 'Righe'],
    segnalate.map((r) => [r.fonte, r.codice_regola, r.descrizione, n(r.righe_viste)]),
  ), '');

  out.push('### Anomalie ancora da gestire', '');
  out.push('Le voci di quarantena con stato `da_gestire`, per fonte e regola, con il motivo e la proposta per l\'ufficio. Qui non c\'è il contenuto delle righe: si legge nella coda delle anomalie (`quarantena.righe_da_gestire`).', '');
  out.push(daGestire.length === 0 ? 'Nessuna.' : tabella(
    ['Fonte', 'Regola', 'Voci', 'Righe', 'Motivo', 'Proposta'],
    daGestire.map((q) => [q.fonte, q.codice_regola, n(q.voci), n(q.righe), q.motivo, q.proposta]),
  ), '');
  out.push(`Totale: ${n(daGestire.reduce((s, q) => s + q.voci, 0))} voci da gestire.`, '');

  out.push('### Rinnovi (`kpi.rinnovi`)', '');
  out.push(rinnovi.length === 0 ? 'Nessuna coppia di edizioni concluse.' : tabella(
    ['Edizione', 'Tornati', 'Persi', 'Nuovi', 'Rinnovo dichiarato diverso dallo stato'],
    rinnovi.map((r) => [`${r.edizione_precedente} → ${r.edizione}`,
      `${n(r.tornati)} su ${n(r.precedenti)} (${(100 * r.tornati / r.precedenti).toFixed(1).replace('.', ',')}%)`,
      `${n(r.persi)} per ${euro(r.valore_persi)}`, `${n(r.nuovi)} per ${euro(r.valore_nuovi)}`,
      r.incoerenti === 0 ? 'nessuno' : `**${n(r.incoerenti)}**`]),
  ), '');
  out.push(FINE);
  return out.join('\n');
}

// Mette il blocco nel testo del file, fra INIZIO e FINE.
export function conBlocco(testo, blocco) {
  const a = testo.indexOf(INIZIO);
  const b = testo.indexOf(FINE);
  if (a < 0 || b < a) throw new Error(`Nel file mancano i due segni del blocco generato (${INIZIO.slice(0, 40)}…).`);
  return testo.slice(0, a) + blocco + testo.slice(b + FINE.length);
}

async function main() {
  const controlla = process.argv.includes('--controlla');
  const client = await collega();
  try {
    const blocco = await generaBlocco(client);
    const prima = readFileSync(FILE_RAPPORTO, 'utf8').replace(/\r\n/g, '\n');
    const dopo = conBlocco(prima, blocco);
    if (controlla) {
      console.log(prima === dopo ? 'Il rapporto è aggiornato.' : 'Il rapporto NON è aggiornato: lancia npm run rapporto.');
      process.exitCode = prima === dopo ? 0 : 1;
    } else {
      writeFileSync(FILE_RAPPORTO, dopo, 'utf8');
      console.log(prima === dopo ? 'Rapporto rigenerato: nessuna differenza.' : 'Rapporto rigenerato: il file è cambiato.');
    }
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
