// Prova dell'adattatore della biglietteria (M2 - T6).
//
// Ricalcola dai due CSV, con un codice che non usa quello di carica.mjs né il suo SQL, quello che deve esserci
// nel database, e lo confronta con quello che c'è. Poi:
//   - rimette dei difetti (in una transazione che si annulla) e controlla che la prova se ne accorga;
//   - rilancia il caricamento e controlla che il database risulti identico;
//   - prova una riga inventata, e alcune righe sbagliate, su una COPIA del file fuori da dati/originali/.
// Alla fine ricarica i file veri: il database resta com'era.
//
//   node biglietteria/prova.mjs                solo i controlli sui dati caricati (sola lettura)
//   node biglietteria/prova.mjs --tutto        controlli, difetti, rilancio e righe inventate
//
// Le cifre «attese dalla task» sono scritte qui sotto e confrontate due volte: con il CSV e con il database.
import { mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';
import { RADICE, collega } from '../comune/database.mjs';
import { caricaFile, leggiFile } from './carica.mjs';

// ------------------------------------------------------------------ cosa dice la task (Fatto quando)
const DALLA_TASK = {
  2024: { righe: 35719, ordini: 21500, persone: 42979, family: 2420, treGiorni: 5602, giorni: ['2024-12-20', '2024-12-21', '2024-12-22'] },
  2025: { righe: 42556, ordini: 25500, persone: 51259, family: 2901, treGiorni: 6815, giorni: ['2025-12-19', '2025-12-20', '2025-12-21'] },
};
const FILE = (anno) => `biglietteria_${anno}.csv`;
const PERCORSO = (anno) => resolve(RADICE, 'dati', 'originali', FILE(anno));

// ------------------------------------------------------------------ le tabelle di M1 (le leggo dal documento)
function leggiDocumentoM1() {
  const testo = readFileSync(resolve(RADICE, 'docs', 'lavoro-svolto', 'M1', 'regole-di-qualita.md'), 'utf8').split('\n');
  const celle = (riga) => riga.split('|').slice(1, -1).map((c) => c.trim());
  const senzaApici = (s) => s.replace(/`/g, '');

  const regole = new Map();
  for (const riga of testo.filter((r) => r.startsWith('| Q-BIG-'))) {
    const [codice, , , trattamento, motivo, osservate, stato] = celle(riga);
    const parola = /^(correggi|regola|quarantena|esclusione)/.exec(trattamento)[1];
    const mS = /^(ASSUNZIONE|IN ATTESA)(?: \((.*)\))?$/.exec(stato);
    const numeri = (anno) => {
      const parte = new RegExp(`${anno}: ([^·]*)`).exec(osservate)[1];
      // Q-BIG-06 scrive anche le fasce («8-13»): lì si contano solo i numeri col punto delle migliaia.
      const forma = codice === 'Q-BIG-06' ? /\d{1,3}(?:\.\d{3})+/g : /\d{1,3}(?:\.\d{3})*/g;
      return (parte.match(forma) ?? []).map((x) => Number(x.replace(/\./g, '')));
    };
    // Q-BIG-06 è la somma di due numeri (interi 8-13 e ridotti 14-17); per le altre conta il primo.
    const viste = (anno) => (codice === 'Q-BIG-06' ? numeri(anno)[0] + numeri(anno)[1] : numeri(anno)[0]);
    regole.set(codice, {
      trattamento: parola, motivo: motivo.startsWith('Non va in quarantena') ? null : motivo,
      stato: mS[1], domanda: mS[2] ?? null, viste: { 2024: viste(2024), 2025: viste(2025) },
    });
  }

  const dopo = (titolo) => {
    const i = testo.findIndex((r) => r.startsWith(titolo));
    const righe = [];
    for (let k = i + 1; k < testo.length; k++) {
      if (testo[k].startsWith('|')) righe.push(testo[k]);
      else if (righe.length > 0) break;
    }
    return righe.slice(2); // senza intestazione e riga di separazione
  };
  const tipi = new Map(dopo('**Tipi di biglietto**').map((r) => celle(r).map(senzaApici)).map(([n2024, n2025]) => [n2024, n2025]));
  const nomiProvincia = new Map(); // NOME MAIUSCOLO → sigla
  const sigle = new Set();
  for (const r of dopo('**Province.**')) {
    const [sigla, grafie] = celle(r).map(senzaApici);
    sigle.add(sigla);
    for (const g of grafie.split(',').map((x) => x.trim())) nomiProvincia.set(g.toUpperCase(), sigla);
  }
  return { regole, tipi, nomiProvincia, sigle };
}

// I tipi del 2025 e quello che le regole di M1 dicono di ognuno (Q-BIG-05, Q-BIG-10, Q-BIG-17).
const PERSONE_FAMILY = 4;
const NOME_FAMILY = 'Family 2 adulti + 2 ragazzi';
const NOME_ABBONAMENTO = 'Abbonamento 3 giorni';
const TIPI_ADULTI = new Set(['Business Day (venerdì mattina)', 'Accredito stampa']);
const CANALI = new Set(['Online', 'Cassa', 'Rivenditore partner']);
const FASCE = new Set(['0-7', '8-13', '14-17', '18-24', '25-34', '35-44', '45+', 'famiglia']);
const FASCE_MINORI = new Set(['0-7', '8-13', '14-17', 'famiglia']);

// ------------------------------------------------------------------ l'ora italiana, con la tabella dei fusi di Node
const FORMATO_ROMA = new Intl.DateTimeFormat('en-US', {
  timeZone: 'Europe/Rome', hourCycle: 'h23', year: 'numeric', month: '2-digit', day: '2-digit',
  hour: '2-digit', minute: '2-digit', second: '2-digit',
});
function scostamentoRoma(ms) {
  const p = Object.fromEntries(FORMATO_ROMA.formatToParts(new Date(ms)).map((x) => [x.type, x.value]));
  return Date.UTC(+p.year, +p.month - 1, +p.day, +p.hour, +p.minute, +p.second) - ms;
}
function istanteRoma(a, m, g, o, mi) {
  const locale = Date.UTC(a, m - 1, g, o, mi);
  return locale - scostamentoRoma(locale - scostamentoRoma(locale));
}
function dataEsiste(a, m, g) {
  const d = new Date(Date.UTC(a, m - 1, g));
  return a >= 1 && d.getUTCFullYear() === a && d.getUTCMonth() === m - 1 && d.getUTCDate() === g;
}

// ------------------------------------------------------------------ cosa deve uscire da un file (secondo calcolo)
// Per ogni riga: le regole che la riguardano ([codice, corretta, in quarantena, dettaglio]) e, se nessuna la
// manda in quarantena, il biglietto e l'ordine che devono esserci nel pulito.
function valuta(righe, m1) {
  const nome2025 = (tipo) => m1.tipi.get(tipo) ?? tipo;
  const nomiNoti = new Set(m1.tipi.values());
  const conteggioBiglietti = new Map();
  const variantiOrdine = new Map();
  for (const r of righe) {
    conteggioBiglietti.set(r[1], (conteggioBiglietti.get(r[1]) ?? 0) + 1);
    if (!variantiOrdine.has(r[0])) variantiOrdine.set(r[0], new Set());
    variantiOrdine.get(r[0]).add([r[2], r[3], r[10]].join('\u0001'));
  }

  return righe.map((r) => {
    const [idOrdine, idBiglietto, dataAcq, canale, tipo, giornoValido, prezzo, persone, fascia, prov, sconto] = r;
    const esiti = [];
    const metti = (codice, corretta, quarantena = false, dettaglio = null) => esiti.push([codice, corretta, quarantena, dettaglio]);

    const nome = nome2025(tipo);
    const noto = nomiNoti.has(nome);
    const adulto = noto && TIPI_ADULTI.has(nome);
    const personeTipo = nome === NOME_FAMILY ? PERSONE_FAMILY : 1;

    // letture
    const mData = /^(\d{2})\/(\d{2})\/(\d{4}) (\d{2}):(\d{2})$/.exec(dataAcq);
    const dataOk = mData && dataEsiste(+mData[3], +mData[2], +mData[1]) && +mData[4] < 24 && +mData[5] < 60;
    const mGiorno = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(giornoValido);
    const giornoOk = mGiorno && dataEsiste(+mGiorno[3], +mGiorno[2], +mGiorno[1]);
    const prezzoOk = /^\d{1,10}(,\d{1,2})?$/.test(prezzo);
    const personeN = /^[1-9]\d{0,3}$/.test(persone) ? Number(persone) : null;
    const sigla = prov === '' ? null
      : (/^[A-Z]{2}$/.test(prov) && m1.sigle.has(prov)) ? prov
      : (m1.nomiProvincia.get(prov.toUpperCase()) ?? null);

    if (m1.tipi.has(tipo)) metti('Q-BIG-01', true);
    if (!noto && tipo.trim() !== '') metti('Q-BIG-02', false, true, `Tipo biglietto «${tipo.slice(0, 40)}»`);
    if (fascia === '') metti('Q-BIG-03', !adulto);
    if (fascia === 'famiglia') metti('Q-BIG-04', true);
    if (fascia === '' && adulto) metti('Q-BIG-05', true);
    if ((nome === 'Giornaliero intero' && fascia === '8-13') || (nome === 'Giornaliero ridotto 8-14 anni' && fascia === '14-17')) metti('Q-BIG-06', false);
    if (prov !== '' && !/^[A-Z]{2}$/.test(prov)) metti('Q-BIG-07', sigla !== null);
    if (prov !== '' && sigla === null) metti('Q-BIG-08', false, true, `Provincia «${prov.slice(0, 40)}»`);
    if (prov === '') metti('Q-BIG-09', true);
    if (giornoValido === '3 giorni') metti('Q-BIG-10', true);
    if (mGiorno) metti('Q-BIG-11', !!giornoOk);
    if (mData) metti('Q-BIG-12', !!dataOk);
    if (prezzo.includes(',')) metti('Q-BIG-13', prezzoOk);
    if (sconto === 'EARLY10') metti('Q-BIG-14', false);
    if (sconto === 'SCUOLA' || sconto === 'STUDENTI') metti('Q-BIG-15', false);
    if (prezzoOk && Number(prezzo.replace(',', '.')) === 0 && sconto !== '') metti('Q-BIG-16', false);
    if (nome === NOME_FAMILY && personeN === PERSONE_FAMILY) metti('Q-BIG-17', false);
    metti('Q-BIG-18', /[^\x01-\x7F]/.test(r.join(';')));
    if (prov === 'NA') metti('Q-BIG-19', false);

    const vuoti = [['ID ordine', idOrdine], ['ID biglietto', idBiglietto], ['Data acquisto', dataAcq], ['Canale', canale],
      ['Tipo biglietto', tipo], ['Giorno valido', giornoValido], ['Prezzo', prezzo], ['Persone', persone]]
      .filter(([, v]) => v.trim() === '').map(([n]) => n);
    if (vuoti.length > 0) metti('Q-BIG-20', false, true, `manca: ${vuoti.join(', ')}`);

    const p21 = [];
    if (dataAcq.trim() !== '' && !dataOk) p21.push('Data acquisto');
    if (giornoValido.trim() !== '' && giornoValido !== '3 giorni' && !giornoOk) p21.push('Giorno valido');
    if (noto && ((nome === NOME_ABBONAMENTO && giornoOk) || (nome !== NOME_ABBONAMENTO && giornoValido === '3 giorni'))) p21.push('Giorno valido non adatto al tipo');
    if (prezzo.trim() !== '' && !prezzoOk) p21.push('Prezzo');
    if (persone.trim() !== '' && personeN === null) p21.push('Persone');
    if (personeN !== null && noto && personeN !== personeTipo) p21.push('Persone diverse da quelle del tipo');
    if (canale.trim() !== '' && !CANALI.has(canale)) p21.push('Canale');
    if (fascia !== '' && !FASCE.has(fascia)) p21.push('Fascia eta titolare');
    if (p21.length > 0) metti('Q-BIG-21', false, true, p21.join('; '));

    const p22 = [];
    if (idBiglietto.trim() !== '' && conteggioBiglietti.get(idBiglietto) > 1) p22.push('ID biglietto ripetuto');
    if (idOrdine.trim() !== '' && variantiOrdine.get(idOrdine).size > 1) p22.push('ordine incoerente');
    if (p22.length > 0) metti('Q-BIG-22', false, true, p22.join('; '));

    const inQuarantena = esiti.some((e) => e[2]);
    let pulito = null;
    if (!inQuarantena) {
      pulito = {
        biglietto: {
          id: idBiglietto, ordine: idOrdine, tipo: nome,
          giorno: nome === NOME_ABBONAMENTO ? null : `${mGiorno[3]}-${mGiorno[2]}-${mGiorno[1]}`,
          prezzo: Number(prezzo.replace(',', '.')).toFixed(2), persone: personeN,
          fascia: fascia === '' ? 'non indicata' : fascia, provincia: sigla,
          minore: FASCE_MINORI.has(fascia) ? true : fascia === '' ? !adulto : false,
        },
        ordine: {
          id: idOrdine, canale, sconto: sconto === '' ? null : sconto,
          istante: istanteRoma(+mData[3], +mData[2], +mData[1], +mData[4], +mData[5]),
        },
      };
    }
    return { esiti, pulito };
  });
}

function riepilogo(valutate) {
  const regole = new Map();
  for (const { esiti } of valutate) {
    for (const [codice, corretta, quarantena] of esiti) {
      const r = regole.get(codice) ?? { viste: 0, corrette: 0, quarantena: 0 };
      r.viste++; if (corretta) r.corrette++; if (quarantena) r.quarantena++;
      regole.set(codice, r);
    }
  }
  return regole;
}

// ------------------------------------------------------------------ i controlli sul database
// Restituisce l'elenco dei controlli: { nome, ok, dettaglio }. Non lancia errori per un controllo fallito.
async function controlli(client, ctx) {
  const esiti = [];
  const prova = (nome, ok, dettaglio = '') => esiti.push({ nome, ok: Boolean(ok), dettaglio: ok ? '' : dettaglio });
  const uno = async (sql, valori = []) => (await client.query(sql, valori)).rows[0];
  const n = (v) => String(v).replace(/\B(?=(\d{3})+(?!\d))/g, '.');

  for (const anno of [2024, 2025]) {
    const c = ctx.anni[anno];
    const attesa = DALLA_TASK[anno];
    const fonte = `biglietteria_${anno}`;
    const quando = `${anno}:`;

    // le cifre della task, ricalcolate dal CSV (primo confronto)
    prova(`${quando} il CSV ha ${n(attesa.righe)} righe, ${n(attesa.ordini)} ordini, biglietti tutti distinti`,
      c.righe.length === attesa.righe && new Set(c.righe.map((r) => r[0])).size === attesa.ordini && new Set(c.righe.map((r) => r[1])).size === attesa.righe,
      `righe ${c.righe.length}, ordini ${new Set(c.righe.map((r) => r[0])).size}, biglietti ${new Set(c.righe.map((r) => r[1])).size}`);

    // grezzo: copia fedele
    const { rows: grezzo } = await client.query(
      `SELECT numero_riga, concat_ws(';', id_ordine, id_biglietto, data_acquisto, canale, tipo_biglietto, giorno_valido, prezzo, persone,
                                    fascia_eta_titolare, provincia, codice_sconto) AS riga
         FROM grezzo.biglietteria WHERE file_origine = $1 ORDER BY numero_riga`, [FILE(anno)]);
    const primaDiversa = grezzo.findIndex((g, i) => g.numero_riga !== i + 1 || g.riga !== c.linee[i]);
    prova(`${quando} grezzo: ${n(attesa.righe)} righe, ognuna uguale alla riga del file (numero e testo)`,
      grezzo.length === attesa.righe && primaDiversa === -1,
      grezzo.length !== attesa.righe ? `nel grezzo ${grezzo.length} righe` : `la prima riga diversa è la ${primaDiversa + 1}`);

    // pulito: i numeri della task (secondo confronto, sul database)
    const pul = await uno(
      `SELECT count(*)::int AS biglietti, count(DISTINCT b.id_ordine)::int AS ordini, coalesce(sum(b.persone), 0)::int AS persone,
              count(*) FILTER (WHERE b.persone = 4)::int AS con_quattro,
              count(*) FILTER (WHERE b.persone = 4 AND t.codice = 'family')::int AS family,
              count(*) FILTER (WHERE b.giorno_valido IS NULL)::int AS senza_giorno,
              count(*) FILTER (WHERE t.codice = 'abbonamento_3g')::int AS abbonamenti,
              count(*) FILTER (WHERE b.giorno_valido IS NULL AND t.codice = 'abbonamento_3g')::int AS abbonamenti_senza_giorno
         FROM pulito.biglietto b JOIN pulito.ordine o USING (id_ordine) JOIN pulito.tipo_biglietto t ON t.codice = b.codice_tipo
        WHERE o.edizione = $1`, [anno]);
    const inQuar = await uno(
      `SELECT count(DISTINCT riga_grezza)::int AS righe, count(*)::int AS anomalie FROM quarantena.riga_quarantena
        WHERE fonte = $1 AND tabella_grezza = 'grezzo.biglietteria'`, [fonte]);
    const personeCsv = c.righe.reduce((s, r) => s + Number(r[7]), 0);
    prova(`${quando} somma di Persone nel pulito = ${n(attesa.persone)} (e nel CSV)`,
      pul.persone === attesa.persone && personeCsv === attesa.persone, `pulito ${pul.persone}, CSV ${personeCsv}`);
    prova(`${quando} Persone = 4 solo sul Family (${n(attesa.family)} righe)`,
      pul.con_quattro === attesa.family && pul.family === attesa.family, `con 4: ${pul.con_quattro}, di cui Family ${pul.family}`);
    prova(`${quando} giorno valido «3 giorni»: ${n(attesa.treGiorni)} righe, tutte e sole gli abbonamenti, senza data nel pulito`,
      pul.senza_giorno === attesa.treGiorni && pul.abbonamenti === attesa.treGiorni && pul.abbonamenti_senza_giorno === attesa.treGiorni
      && c.righe.filter((r) => r[5] === '3 giorni').length === attesa.treGiorni,
      `senza giorno ${pul.senza_giorno}, abbonamenti ${pul.abbonamenti}`);
    prova(`${quando} nessuna riga si perde: grezze ${n(attesa.righe)} = pulite + in quarantena`,
      grezzo.length === pul.biglietti + inQuar.righe, `grezze ${grezzo.length}, pulite ${pul.biglietti}, in quarantena ${inQuar.righe}`);
    prova(`${quando} ordini nel pulito = ordini con almeno un biglietto pulito`,
      pul.ordini === new Set(c.valutate.filter((v) => v.pulito).map((v) => v.pulito.ordine.id)).size, `ordini nel pulito ${pul.ordini}`);

    // pulito: ogni biglietto e ogni ordine come li calcola il secondo codice
    const { rows: bigDb } = await client.query(
      `SELECT b.id_biglietto AS id, b.id_ordine AS ordine, t.nome AS tipo, to_char(b.giorno_valido, 'YYYY-MM-DD') AS giorno,
              b.prezzo_eur::text AS prezzo, b.persone::int AS persone, b.fascia_eta AS fascia, b.provincia, b.trattato_come_minore AS minore
         FROM pulito.biglietto b JOIN pulito.ordine o USING (id_ordine) JOIN pulito.tipo_biglietto t ON t.codice = b.codice_tipo
        WHERE o.edizione = $1 ORDER BY b.id_biglietto`, [anno]);
    const bigAtt = new Map(c.valutate.filter((v) => v.pulito).map((v) => [v.pulito.biglietto.id, v.pulito.biglietto]));
    const campi = ['ordine', 'tipo', 'giorno', 'prezzo', 'persone', 'fascia', 'provincia', 'minore'];
    const bigDiversi = bigDb.filter((b) => { const a = bigAtt.get(b.id); return !a || campi.some((k) => a[k] !== b[k]); });
    prova(`${quando} pulito.biglietto: ${n(bigAtt.size)} biglietti, ognuno con tipo 2025, giorno, prezzo, persone, fascia, provincia e minore attesi`,
      bigDb.length === bigAtt.size && bigDiversi.length === 0,
      `nel database ${bigDb.length}, attesi ${bigAtt.size}, diversi ${bigDiversi.length}`);
    const { rows: ordDb } = await client.query(
      `SELECT id_ordine AS id, canale, codice_sconto AS sconto, (extract(epoch FROM data_acquisto) * 1000)::bigint::text AS istante
         FROM pulito.ordine WHERE edizione = $1 ORDER BY id_ordine`, [anno]);
    const ordAtt = new Map(c.valutate.filter((v) => v.pulito).map((v) => [v.pulito.ordine.id, v.pulito.ordine]));
    const ordDiversi = ordDb.filter((o) => { const a = ordAtt.get(o.id); return !a || a.canale !== o.canale || a.sconto !== o.sconto || String(a.istante) !== o.istante; });
    prova(`${quando} pulito.ordine: ${n(ordAtt.size)} ordini, ognuno con canale, sconto e istante d'acquisto in ora italiana attesi`,
      ordDb.length === ordAtt.size && ordDiversi.length === 0,
      `nel database ${ordDb.length}, attesi ${ordAtt.size}, diversi ${ordDiversi.length}`);

    // i giorni validi stanno nei giorni dell'edizione
    const gg = (await client.query(
      `SELECT DISTINCT to_char(b.giorno_valido, 'YYYY-MM-DD') AS g FROM pulito.biglietto b JOIN pulito.ordine o USING (id_ordine)
        WHERE o.edizione = $1 AND b.giorno_valido IS NOT NULL ORDER BY 1`, [anno])).rows.map((r) => r.g);
    const ed = await uno(`SELECT to_char(primo_giorno, 'YYYY-MM-DD') AS primo, to_char(ultimo_giorno, 'YYYY-MM-DD') AS ultimo FROM pulito.edizione WHERE anno = $1`, [anno]);
    prova(`${quando} i giorni validi sono i tre giorni dell'edizione (${attesa.giorni[0]} … ${attesa.giorni[2]})`,
      JSON.stringify(gg) === JSON.stringify(attesa.giorni) && ed?.primo === attesa.giorni[0] && ed?.ultimo === attesa.giorni[2],
      `giorni nel pulito ${gg.join(', ')}; edizione ${ed?.primo} … ${ed?.ultimo}`);

    // quarantena: le righe e le regole attese, e un motivo scritto per ognuna
    const quarAtt = c.valutate.flatMap((v, i) => v.esiti.filter((e) => e[2]).map((e) => `${i + 1}|${e[0]}`)).sort();
    const { rows: quarDb } = await client.query(
      `SELECT riga_grezza, codice_regola, motivo, contenuto_grezzo FROM quarantena.riga_quarantena
        WHERE fonte = $1 AND tabella_grezza = 'grezzo.biglietteria' ORDER BY riga_grezza, codice_regola`, [fonte]);
    const quarDbChiavi = quarDb.map((q) => `${q.riga_grezza}|${q.codice_regola}`).sort();
    prova(`${quando} quarantena: le stesse righe e le stesse regole attese (${quarAtt.length})`,
      JSON.stringify(quarDbChiavi) === JSON.stringify(quarAtt), `nel database ${quarDbChiavi.length}, attese ${quarAtt.length}`);
    prova(`${quando} ogni riga in quarantena ha il motivo in italiano e la riga com'era nel file`,
      quarDb.every((q) => q.motivo.trim() !== '' && q.contenuto_grezzo === c.linee[q.riga_grezza - 1]), 'un motivo vuoto o una riga diversa dal file');

    // contatori per regola: database = secondo codice = documento di M1 (le «righe osservate»)
    const att = riepilogo(c.valutate);
    const { rows: contDb } = await client.query(
      'SELECT codice_regola, righe_viste, righe_corrette, righe_in_quarantena FROM qualita.conteggio_regola WHERE fonte = $1 ORDER BY codice_regola', [fonte]);
    const diversi = [];
    if (contDb.length !== 22) diversi.push(`regole ${contDb.length} invece di 22`);
    for (const r of contDb) {
      const a = att.get(r.codice_regola) ?? { viste: 0, corrette: 0, quarantena: 0 };
      if (a.viste !== r.righe_viste || a.corrette !== r.righe_corrette || a.quarantena !== r.righe_in_quarantena) {
        diversi.push(`${r.codice_regola}: database ${r.righe_viste}/${r.righe_corrette}/${r.righe_in_quarantena}, atteso ${a.viste}/${a.corrette}/${a.quarantena}`);
      }
    }
    prova(`${quando} contatori: 22 regole, viste/corrette/in quarantena uguali al secondo calcolo dal CSV`, diversi.length === 0, diversi.slice(0, 3).join(' · '));
    if (ctx.originali) {
      const m1diversi = contDb.filter((r) => ctx.m1.regole.has(r.codice_regola) && ctx.m1.regole.get(r.codice_regola).viste[anno] !== r.righe_viste)
        .map((r) => `${r.codice_regola}: ${r.righe_viste} invece di ${ctx.m1.regole.get(r.codice_regola).viste[anno]}`);
      prova(`${quando} contatori «viste» uguali alla colonna «Righe osservate» di M1 - T4 per Q-BIG-01 … Q-BIG-19`, m1diversi.length === 0, m1diversi.slice(0, 3).join(' · '));
      prova(`${quando} nessuna riga in quarantena (nessuna regola di quarantena scatta sui file del cliente)`, inQuar.anomalie === 0, `${inQuar.anomalie} anomalie`);
    }
  }

  // le due edizioni insieme: ID unici anche fra le edizioni
  const tot = await uno(`SELECT (SELECT count(*) FROM pulito.biglietto)::int AS biglietti, (SELECT count(*) FROM pulito.ordine)::int AS ordini`);
  const attesiBig = Object.keys(ctx.anni).reduce((s, a) => s + ctx.anni[a].valutate.filter((v) => v.pulito).length, 0);
  prova('2024 e 2025 insieme: gli ID biglietto sono unici e sono tutti quelli puliti', tot.biglietti === attesiBig, `nel pulito ${tot.biglietti}, attesi ${attesiBig}`);

  // le regole e i tipi in tabella sono quelli di M1
  const { rows: regoleDb } = await client.query(`SELECT codice, trattamento, motivo, stato, domanda FROM qualita.regola WHERE codice LIKE 'Q-BIG-%' ORDER BY codice`);
  const regDiverse = [];
  for (const [codice, r] of ctx.m1.regole) {
    const d = regoleDb.find((x) => x.codice === codice);
    if (!d) { regDiverse.push(`${codice} manca`); continue; }
    if (d.trattamento !== r.trattamento || d.motivo !== r.motivo || d.stato !== r.stato || d.domanda !== r.domanda) {
      regDiverse.push(`${codice}: database ${d.trattamento}/${d.stato}/${d.domanda}, M1 ${r.trattamento}/${r.stato}/${r.domanda}`);
    }
  }
  const nuove = ['Q-BIG-20', 'Q-BIG-21', 'Q-BIG-22'].filter((c) => !regoleDb.some((x) => x.codice === c && x.trattamento === 'quarantena' && x.motivo));
  prova('qualita.regola: le 19 regole Q-BIG di M1 (trattamento, motivo, stato, domanda) e le 3 nuove di quarantena', regDiverse.length === 0 && nuove.length === 0 && regoleDb.length === 22,
    [...regDiverse, ...nuove.map((c) => `${c} manca`)].slice(0, 3).join(' · ') || `regole ${regoleDb.length}`);
  const { rows: tipiDb } = await client.query('SELECT nome_2024, nome FROM pulito.tipo_biglietto ORDER BY nome_2024');
  const tipiAtt = [...ctx.m1.tipi.entries()].sort((a, b) => a[0].localeCompare(b[0]));
  prova('pulito.tipo_biglietto: le 8 coppie della tabella «Tipi di biglietto» di M1',
    tipiDb.length === 8 && JSON.stringify(tipiDb.map((t) => [t.nome_2024, t.nome]).sort()) === JSON.stringify(tipiAtt.map((t) => [t[0], t[1]]).sort()), `tipi ${tipiDb.length}`);
  return esiti;
}

// Un'impronta di tutto quello che l'adattatore scrive, senza le date di lavoro (`caricato_il`, `calcolato_il`).
async function impronta(client) {
  const { rows: [r] } = await client.query(`
    SELECT md5(string_agg(x, E'\\n' ORDER BY x)) AS md5, count(*)::int AS righe FROM (
      SELECT 'g|' || file_origine || '|' || numero_riga || '|' || concat_ws(';', id_ordine, id_biglietto, data_acquisto, canale, tipo_biglietto,
             giorno_valido, prezzo, persone, fascia_eta_titolare, provincia, codice_sconto) AS x FROM grezzo.biglietteria
      UNION ALL SELECT 'o|' || concat_ws('|', id_ordine, edizione, extract(epoch FROM data_acquisto), canale, coalesce(codice_sconto, '-')) FROM pulito.ordine
      UNION ALL SELECT 'b|' || concat_ws('|', id_biglietto, id_ordine, codice_tipo, coalesce(giorno_valido::text, '-'), prezzo_eur, persone, fascia_eta,
             coalesce(provincia, '-'), trattato_come_minore) FROM pulito.biglietto
      UNION ALL SELECT 't|' || concat_ws('|', codice, nome, nome_2024, persone, validita, titolare_adulto) FROM pulito.tipo_biglietto
      UNION ALL SELECT 'e|' || concat_ws('|', anno, primo_giorno, ultimo_giorno, date_confermate) FROM pulito.edizione
      UNION ALL SELECT 'q|' || concat_ws('|', id, fonte, riga_grezza, codice_regola, motivo, proposta, stato, extract(epoch FROM rilevata_il)) FROM quarantena.riga_quarantena
      UNION ALL SELECT 'c|' || concat_ws('|', fonte, codice_regola, righe_viste, righe_corrette, righe_in_quarantena) FROM qualita.conteggio_regola
      UNION ALL SELECT 'r|' || concat_ws('|', codice, fonte, condizione, trattamento, coalesce(motivo, '-'), stato, coalesce(domanda, '-'), attiva) FROM qualita.regola
    ) s`);
  return r;
}

// ------------------------------------------------------------------ difetti da rimettere
// Ogni difetto si applica dentro una transazione che si annulla; i controlli devono accorgersene.
const DIFETTI = [
  // Il biglietto tolto non deve essere richiamato da un ingresso o da una visita (M2 - T7, M2 - T12): con i tornelli caricati
  // la cancellazione del primo biglietto sbatteva contro fk_ingresso_biglietto e la prova si interrompeva.
  ['manca un biglietto nel pulito', `DELETE FROM pulito.biglietto WHERE id_biglietto = (SELECT min(b.id_biglietto) FROM pulito.biglietto b
    WHERE NOT EXISTS (SELECT 1 FROM pulito.ingresso i WHERE i.codice_biglietto = b.id_biglietto)
      AND NOT EXISTS (SELECT 1 FROM pulito.visita v WHERE v.codice_biglietto = b.id_biglietto))`, 'nessuna riga si perde'],
  ['un Family con una persona sola', `UPDATE pulito.biglietto SET persone = 1 WHERE id_biglietto = (SELECT min(id_biglietto) FROM pulito.biglietto WHERE codice_tipo = 'family')`, 'somma di Persone'],
  ['il grezzo non è più una copia fedele (un prezzo cambiato)', `UPDATE grezzo.biglietteria SET prezzo = '99,99' WHERE file_origine = 'biglietteria_2025.csv' AND numero_riga = 10`, 'grezzo:'],
  ['un acquisto spostato di un\'ora (ora italiana dimenticata)', `UPDATE pulito.ordine SET data_acquisto = data_acquisto + interval '1 hour' WHERE id_ordine = (SELECT min(id_ordine) FROM pulito.ordine)`, 'pulito.ordine'],
  ['le province di Monza scritte come Milano', `UPDATE pulito.biglietto SET provincia = 'MI' WHERE provincia = 'MB'`, 'pulito.biglietto'],
  ['un abbonamento con la data', `UPDATE pulito.biglietto SET giorno_valido = '2025-12-19' WHERE id_biglietto = (SELECT min(b.id_biglietto) FROM pulito.biglietto b WHERE codice_tipo = 'abbonamento_3g' AND id_biglietto LIKE 'T25%')`, 'giorno valido «3 giorni»'],
  ['un titolare senza fascia non più trattato come minore', `UPDATE pulito.biglietto SET trattato_come_minore = false WHERE id_biglietto = (SELECT min(id_biglietto) FROM pulito.biglietto WHERE fascia_eta = 'non indicata' AND codice_tipo = 'intero')`, 'pulito.biglietto'],
  ['un contatore sbagliato', `UPDATE qualita.conteggio_regola SET righe_viste = righe_viste + 1 WHERE fonte = 'biglietteria_2024' AND codice_regola = 'Q-BIG-07'`, 'contatori: 22 regole'],
  ['una regola con un altro trattamento', `UPDATE qualita.regola SET trattamento = 'correggi' WHERE codice = 'Q-BIG-04'`, 'qualita.regola'],
  ['una riga in quarantena che il file non giustifica', null, 'quarantena'],
];

// ------------------------------------------------------------------ righe sbagliate su una copia del file
const RIGA_BASE = (ordine, biglietto, resto) => `${ordine};${biglietto};21/12/2025 10:00;Cassa;${resto}`;
const RIGHE_PROVA = {
  tipoInventato: [RIGA_BASE('O25990001', 'T25990001', 'Tipo Inventato;21/12/2025;20,00;1;25-34;MI;')],
  // `idRipetuto` è l'identificativo di un biglietto vero che la riga inventata ripete (vedi `bigliettoDaRipetere`).
  varie: (idRipetuto) => [
    RIGA_BASE('O25990001', 'T25990001', 'Tipo Inventato;21/12/2025;20,00;1;25-34;MI;'),
    RIGA_BASE('O25990002', 'T25990002', 'Giornaliero intero;21/12/2025;22,00;1;25-34;Atlantide;'),
    RIGA_BASE('O25990003', 'T25990003', 'Giornaliero intero;21/12/2025;;1;25-34;MI;'),
    RIGA_BASE('O25990004', 'T25990004', 'Giornaliero intero;21/12/2025;abc;x;25-34;MI;'),
    RIGA_BASE('O25990005', idRipetuto, 'Giornaliero intero;21/12/2025;22,00;1;25-34;MI;'),
    RIGA_BASE('O25990006', 'T25990006', 'Giornaliero intero;21/12/2025;22,00;1;25-34;MI;'),
    `O25990006;T25990007;21/12/2025 10:00;Online;Giornaliero intero;21/12/2025;22,00;1;25-34;MI;`,
  ],
};

// Il biglietto che una riga inventata ripete: il primo del file 2025 che nessun ingresso e nessuna visita richiama.
// Ripetere un identificativo manda in quarantena anche la riga vera (Q-BIG-22) e la toglie dal pulito: se un ingresso
// punta a quel biglietto la chiave esterna ferma il caricamento, com'è giusto (nessun ingresso perde il suo biglietto
// di nascosto). Con la sola biglietteria caricata è la riga 2 (T25000002), come prima; con i tornelli caricati è il
// primo biglietto che non è mai entrato (M2 - T7).
async function bigliettoDaRipetere(client) {
  const riga = (await client.query(`
    SELECT g.id_biglietto AS id, g.numero_riga AS riga FROM grezzo.biglietteria g
     WHERE g.file_origine = 'biglietteria_2025.csv'
       AND NOT EXISTS (SELECT 1 FROM pulito.ingresso i WHERE i.codice_biglietto = g.id_biglietto)
       AND NOT EXISTS (SELECT 1 FROM pulito.visita v WHERE v.codice_biglietto = g.id_biglietto)
     ORDER BY g.numero_riga LIMIT 1`)).rows[0];
  if (!riga) throw new Error('Tutti i biglietti del 2025 sono richiamati da un ingresso o da una visita: non so quale ripetere.');
  return { id: riga.id, riga: Number(riga.riga) };
}

async function provaConCopia(client, nome, righeInPiu, dopo, stampa) {
  const cartella = mkdtempSync(join(tmpdir(), 'biglietteria-prova-'));
  try {
    const originale = readFileSync(PERCORSO(2025), 'utf8');
    const copia = join(cartella, FILE(2025)); // stesso nome del file vero: la copia lo sostituisce nel grezzo
    writeFileSync(copia, originale + righeInPiu.join('\n') + '\n', 'utf8');
    try {
      await caricaFile(client, copia);
    } catch (errore) {
      // Il caricamento non deve cadere per una riga sbagliata: deve mandarla in quarantena. Cadendo, annulla tutto.
      stampa([{ nome: `${nome}: il caricamento arriva in fondo e manda le righe sbagliate in quarantena`, ok: false, dettaglio: errore.message.slice(0, 200) }]);
      return;
    }
    await dopo();
  } finally {
    rmSync(cartella, { recursive: true, force: true });
  }
}

// ------------------------------------------------------------------ riga di comando
async function main() {
  const tutto = process.argv.includes('--tutto');
  const m1 = leggiDocumentoM1();
  const anni = {};
  for (const anno of [2024, 2025]) {
    const { righe } = leggiFile(PERCORSO(anno));
    const linee = readFileSync(PERCORSO(anno), 'utf8').split('\n').slice(1).filter((l) => l !== '');
    anni[anno] = { righe, linee, valutate: valuta(righe, m1) };
  }
  const ctx = { anni, m1, originali: true };

  // La data di acquisto non cade nell'ora del cambio d'ora (02:xx dell'ultima domenica di ottobre o di marzo).
  const ambigue = [2024, 2025].flatMap((a) => anni[a].righe.filter((r) => /^(31\/03\/2024|27\/10\/2024|30\/03\/2025|26\/10\/2025) 0[23]:/.test(r[2])));

  const client = await collega();
  let fallite = 0;
  let finita = false; // resta falso se un errore interrompe la prova: allora non si dice mai «riusciti»
  const stampa = (lista, etichetta = '') => {
    for (const e of lista) {
      if (!e.ok) fallite++;
      console.log(`${e.ok ? 'ok     ' : 'ERRORE '} ${etichetta}${e.nome}${e.ok ? '' : `  →  ${e.dettaglio}`}`);
    }
  };
  try {
    console.log('== Controlli sui dati caricati');
    // Un confronto con una tabella vuota passerebbe sempre: prima controllo che M1 sia stato letto davvero.
    stampa([{ nome: 'il documento di M1 è stato letto: 19 regole Q-BIG, 8 tipi, 21 province (21 sigle)',
      ok: m1.regole.size === 19 && m1.tipi.size === 8 && m1.sigle.size === 21 && m1.nomiProvincia.size === 21
        && [...m1.regole.values()].every((r) => r.viste[2024] >= 0 && r.viste[2025] >= 0),
      dettaglio: `regole ${m1.regole.size}, tipi ${m1.tipi.size}, sigle ${m1.sigle.size}, nomi ${m1.nomiProvincia.size}` }]);
    stampa([{ nome: 'nessun acquisto cade nell\'ora ambigua del cambio d\'ora: la conversione in ora italiana è sicura', ok: ambigue.length === 0, dettaglio: `${ambigue.length} acquisti` }]);
    const base = await controlli(client, ctx);
    stampa(base);
    if (fallite > 0 || !tutto) { finita = true; return; }

    console.log('\n== Rimetto i difetti: la prova se ne deve accorgere');
    for (const [nome, sql, atteso] of DIFETTI) {
      await client.query('BEGIN');
      try {
        if (sql) await client.query(sql);
        else {
          // Una riga di quarantena che il file non giustifica: i controlli devono vedere che non è attesa.
          await client.query(`INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, contenuto_grezzo, codice_regola, motivo)
                              VALUES ('biglietteria_2024', 'grezzo.biglietteria', 5, 'x', 'Q-BIG-02', 'difetto di prova')`);
        }
        const esiti = await controlli(client, ctx);
        const viste = esiti.filter((e) => !e.ok && e.nome.includes(atteso));
        const ok = viste.length > 0;
        if (!ok) fallite++;
        console.log(`${ok ? 'ok     ' : 'ERRORE '} difetto «${nome}»: ${ok ? `la prova si è accorta («${viste[0].nome.slice(0, 70)}…»)` : 'la prova NON se ne è accorta'}`);
      } finally {
        await client.query('ROLLBACK');
      }
    }
    const dopoRollback = (await controlli(client, ctx)).filter((e) => !e.ok);
    stampa([{ nome: 'annullati i difetti, i controlli tornano tutti verdi', ok: dopoRollback.length === 0, dettaglio: dopoRollback[0]?.nome }]);

    console.log('\n== Rilancio: lo stesso risultato');
    const prima = await impronta(client);
    for (const anno of [2024, 2025]) await caricaFile(client, PERCORSO(anno));
    const dopo = await impronta(client);
    stampa([{ nome: `due lanci di fila: ${prima.righe.toLocaleString('it-IT')} righe scritte, impronta ${prima.md5.slice(0, 12)}… identica`, ok: prima.md5 === dopo.md5 && prima.righe === dopo.righe, dettaglio: `prima ${prima.md5}, dopo ${dopo.md5}` }]);

    console.log('\n== Riga inventata (copia di biglietteria_2025.csv fuori da dati/originali/)');
    await provaConCopia(client, 'tipo inventato', RIGHE_PROVA.tipoInventato, async () => {
      const q = (await client.query(`SELECT riga_grezza, codice_regola, motivo FROM quarantena.riga_quarantena WHERE fonte = 'biglietteria_2025'`)).rows;
      const g = (await client.query(`SELECT count(*)::int AS n FROM grezzo.biglietteria WHERE file_origine = $1`, [FILE(2025)])).rows[0].n;
      const p = (await client.query(`SELECT count(*)::int AS n FROM pulito.biglietto b JOIN pulito.ordine o USING (id_ordine) WHERE o.edizione = 2025`)).rows[0].n;
      stampa([
        { nome: 'la quarantena della biglietteria 2025 passa da 0 a 1 riga, regola Q-BIG-02', ok: q.length === 1 && q[0].codice_regola === 'Q-BIG-02' && Number(q[0].riga_grezza) === DALLA_TASK[2025].righe + 1, dettaglio: JSON.stringify(q.map((x) => x.codice_regola)) },
        { nome: 'il motivo è leggibile: «' + (q[0]?.motivo ?? '') + '»', ok: /^Tipo di biglietto sconosciuto: .*«Tipo Inventato»$/.test(q[0]?.motivo ?? ''), dettaglio: q[0]?.motivo },
        { nome: `nel grezzo c'è anche la riga inventata (${g}) e il pulito non cambia (${p})`, ok: g === DALLA_TASK[2025].righe + 1 && p === DALLA_TASK[2025].righe, dettaglio: `grezzo ${g}, pulito ${p}` },
      ]);
    }, stampa);
    console.log('\n== Righe sbagliate di ogni tipo (copia di biglietteria_2025.csv)');
    const base2025 = DALLA_TASK[2025].righe;
    const ripetuto = await bigliettoDaRipetere(client);
    await provaConCopia(client, 'varie', RIGHE_PROVA.varie(ripetuto.id), async () => {
      const q = (await client.query(`SELECT riga_grezza, codice_regola, motivo FROM quarantena.riga_quarantena WHERE fonte = 'biglietteria_2025' ORDER BY riga_grezza, codice_regola`)).rows;
      const chiavi = q.map((x) => `${x.riga_grezza}|${x.codice_regola}`);
      const attese = [`${ripetuto.riga}|Q-BIG-22`, `${base2025 + 1}|Q-BIG-02`, `${base2025 + 2}|Q-BIG-08`, `${base2025 + 3}|Q-BIG-20`, `${base2025 + 4}|Q-BIG-21`, `${base2025 + 5}|Q-BIG-22`, `${base2025 + 6}|Q-BIG-22`, `${base2025 + 7}|Q-BIG-22`];
      const pul = (await client.query(`SELECT count(*)::int AS n FROM pulito.biglietto b JOIN pulito.ordine o USING (id_ordine) WHERE o.edizione = 2025`)).rows[0].n;
      const motivo = (riga) => q.find((x) => Number(x.riga_grezza) === riga)?.motivo ?? '';
      stampa([
        { nome: 'quarantena: tipo (Q-BIG-02), provincia (Q-BIG-08), campo vuoto (Q-BIG-20), valori illeggibili (Q-BIG-21) e identificativi ripetuti o ordine incoerente (Q-BIG-22, tutte le righe coinvolte)', ok: JSON.stringify(chiavi) === JSON.stringify(attese.sort((a, b) => Number(a.split('|')[0]) - Number(b.split('|')[0]) || a.localeCompare(b))), dettaglio: chiavi.join(' ') },
        { nome: 'i motivi dicono quale campo e quale valore', ok: motivo(base2025 + 2).includes('«Atlantide»') && motivo(base2025 + 3).includes('manca: Prezzo') && motivo(base2025 + 4).includes('Prezzo «abc»') && motivo(base2025 + 4).includes('Persone «x»'), dettaglio: [base2025 + 2, base2025 + 3, base2025 + 4].map(motivo).join(' | ') },
        { nome: `nessuna riga si perde: ${(base2025 + 7).toLocaleString('it-IT')} lette = ${(pul).toLocaleString('it-IT')} pulite + 8 in quarantena`, ok: pul === base2025 + 7 - 8, dettaglio: `pulite ${pul}` },
      ]);
    }, stampa);

    console.log('\n== Ricarico i file veri: il database torna com\'era');
    for (const anno of [2024, 2025]) await caricaFile(client, PERCORSO(anno));
    const finale = await impronta(client);
    stampa([{ nome: 'dopo le prove l\'impronta del database è quella di prima', ok: finale.md5 === prima.md5, dettaglio: `prima ${prima.md5}, ora ${finale.md5}` }]);
    stampa(await controlli(client, ctx), 'finale · ');
    finita = true;
  } finally {
    await client.end();
    if (!finita) {
      console.log('\nLa prova si è interrotta prima della fine: i controlli non sono riusciti.');
      process.exitCode = 1;
    } else if (fallite > 0) {
      console.log(`\n${fallite} controlli falliti.`);
      process.exitCode = 1;
    } else {
      console.log('\nTutti i controlli sono riusciti.');
    }
  }
}

main().catch((errore) => {
  console.error(`\nERRORE: ${errore.stack ?? errore.message}`);
  process.exitCode = 1;
});
