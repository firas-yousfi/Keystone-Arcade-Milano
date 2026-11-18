// Prova del rapporto di qualità e di kpi.rinnovi (M2 - T16).
//
// Controlla sul database i numeri del «Fatto quando» (aggiornati con la Novità del 5/11, il #170 e la Novità del
// 16/11), che per ogni fonte grezzo = pulito + quarantena, i rinnovi, che il rapporto nel repository sia quello che
// esce dai dati, che due generazioni diano lo stesso testo e che nel rapporto non ci siano e-mail o nomi. Poi, con
// --tutto e solo sul Docker locale:
//   - fa una COPIA del database (CREATE DATABASE … TEMPLATE) e ci rimette due difetti, ognuno in una transazione
//     annullata: una riga tolta dalla quarantena e un `rinnovo` cambiato. Il rapporto e la prova se ne devono accorgere;
//   - cancella la copia e controlla che il database vero non sia cambiato.
//
//   node qualita/prova.mjs                solo i controlli (sola lettura)
//   node qualita/prova.mjs --tutto        più i difetti sulla copia (solo Docker locale: mai sul database condiviso)
import { readFileSync } from 'node:fs';
import { collega } from '../comune/database.mjs';
import { FILE_RAPPORTO, conBlocco, generaBlocco } from './rapporto.mjs';

// ------------------------------------------------------------------ cosa deve tornare
// [fonte, oggetto, grezzo, pulito, in quarantena]
const FONTI = [
  ['biglietteria_2024', 'biglietti venduti', 35719, 35719, 0],
  ['biglietteria_2025', 'biglietti venduti', 42556, 42556, 0],
  ['tornelli_2024', 'letture ai varchi', 46824, 46789, 35],
  ['tornelli_2025', 'letture ai varchi', 55992, 55957, 35],
  ['visite_stand_2025', 'conteggi orari agli stand', 2451, 2450, 1],
  ['contatti_2025', 'contatti agli stand', 1707, 1684, 23],
  ['commerciale', 'contratti', 198, 198, 0],
  ['commerciale', 'pagamenti (acconto e saldo di ogni contratto)', 396, 386, 10],
  ['commerciale', 'righe di contratto', 950, 950, 0],
  ['commerciale', 'espositori', 135, 135, 0],
  ['commerciale', 'stand (planimetria)', 130, 130, 0],
  ['commerciale', 'voci del listino 2026', 20, 20, 0],
];
// Le righe in quarantena note, per fonte e regola: [fonte, regola, voci]. Q-COM-06 è a zero (Novità del 5/11 e #170:
// 88 contratti 2024 su 88 collegati) e i saldi senza data non sono quarantena ma crediti aperti (Q-COM-11, sotto).
const QUARANTENA = [
  ['commerciale', 'Q-COM-10', 8], ['commerciale', 'Q-COM-12', 2],
  ['contatti_2025', 'Q-CON-02', 9], ['contatti_2025', 'Q-CON-03', 14],
  ['tornelli_2024', 'Q-TOR-06', 35], ['tornelli_2025', 'Q-TOR-06', 35],
  ['visite_stand_2025', 'Q-VIS-01', 1], ['visite_stand_2025', 'Q-VIS-02', 1],
];
// Contate a parte, senza quarantena: [fonte, regola, viste, corrette].
const SEGNALATE = [
  ['commerciale', 'Q-COM-06', 9, 9], ['commerciale', 'Q-COM-11', 8, 0], ['commerciale', 'Q-COM-13', 25, 0],
  ['contatti_2025', 'Q-CON-04', 38, 18],
];
const RINNOVI = { edizione: 2025, tornati: 70, precedenti: 88, persi: 18, valorePersi: 131210, nuovi: 40, valoreNuovi: 195684.45 };
const COPIA = 'arcade_prova_rapporto';

const n = (v) => String(v).replace(/\B(?=(\d{3})+(?!\d))/g, '.');

// ------------------------------------------------------------------ i controlli
async function controlli(client) {
  const esiti = [];
  const prova = (nome, ok, dettaglio = '') => esiti.push({ nome, ok: Boolean(ok), dettaglio: ok ? '' : dettaglio });
  const tutte = async (sql) => (await client.query(sql)).rows;

  const fonti = await tutte('SELECT fonte, oggetto, righe_grezze, righe_pulite, righe_in_quarantena, torna FROM qualita.riepilogo_fonti ORDER BY ordine');
  const diverse = FONTI.filter(([f, o, g, p, q], i) => {
    const x = fonti[i];
    return !x || x.fonte !== f || x.oggetto !== o || x.righe_grezze !== g || x.righe_pulite !== p || x.righe_in_quarantena !== q;
  });
  prova('riepilogo per fonte: biglietteria 35.719 e 42.556, tornelli 46.824 e 55.992, visite 2.451, contatti 1.707, contratti 198, righe di contratto 950 (grezzo, pulito e quarantena attesi)',
    fonti.length === FONTI.length && diverse.length === 0, `${fonti.length} righe; diverse: ${diverse.map((d) => `${d[0]} ${d[1]}`).join(', ')}`);
  const nonTorna = fonti.filter((x) => !x.torna || x.righe_grezze !== x.righe_pulite + x.righe_in_quarantena);
  prova('nessuna riga si perde: per ogni fonte grezzo = pulito + quarantena', nonTorna.length === 0, nonTorna.map((x) => `${x.fonte} ${x.oggetto}`).join(', '));

  const voci = await tutte("SELECT fonte, codice_regola, count(*)::int AS n FROM quarantena.riga_quarantena GROUP BY 1, 2 ORDER BY 1, 2");
  prova('quarantena: Q-COM-10 8 e Q-COM-12 2, Q-CON-02 9 e Q-CON-03 14, Q-TOR-06 35 + 35, la riga da 912 con Q-VIS-01 e Q-VIS-02; nient\'altro',
    JSON.stringify(voci.map((v) => [v.fonte, v.codice_regola, v.n])) === JSON.stringify(QUARANTENA), JSON.stringify(voci));

  const rapporto = await tutte('SELECT fonte, codice_regola, contata, righe_viste, righe_corrette, righe_in_quarantena, voci_da_gestire FROM qualita.rapporto');
  const trova = (f, c) => rapporto.find((r) => r.fonte === f && r.codice_regola === c);
  const segnDiverse = SEGNALATE.filter(([f, c, v, k]) => { const r = trova(f, c); return !r || !r.contata || r.righe_viste !== v || r.righe_corrette !== k || r.righe_in_quarantena !== 0; });
  prova('contate a parte: Q-COM-06 a zero in quarantena (9 collegati), 8 crediti aperti (Q-COM-11), 25 saldi dopo l\'apertura (Q-COM-13), Q-CON-04 38 righe e 18 con primo_contatto_in_fiera = no',
    segnDiverse.length === 0, segnDiverse.map((s) => s[1]).join(', '));
  const qDiverse = QUARANTENA.filter(([f, c, v]) => { const r = trova(f, c); return !r || r.righe_in_quarantena !== v || r.voci_da_gestire !== v; });
  prova('qualita.rapporto: per ogni regola di quarantena, contatore = voci da gestire', qDiverse.length === 0, qDiverse.map((s) => `${s[0]} ${s[1]}`).join(', '));
  const { rows: [regole] } = await client.query(`SELECT count(*)::int AS n FROM qualita.regola r JOIN qualita.riepilogo_fonti f ON f.principale AND r.codice LIKE f.prefisso_regole || '%'`);
  prova(`qualita.rapporto: ogni regola compare per la sua fonte (${regole.n} righe), anche quelle senza contatore`, rapporto.length === regole.n, `${rapporto.length} invece di ${regole.n}`);

  const [r] = await tutte(`
    SELECT count(*) FILTER (WHERE stato = 'tornato')::int AS tornati, count(contratto_precedente)::int AS precedenti,
           count(*) FILTER (WHERE stato = 'perso')::int AS persi, coalesce(sum(valore_precedente_eur) FILTER (WHERE stato = 'perso'), 0)::float AS valore_persi,
           count(*) FILTER (WHERE stato = 'nuovo')::int AS nuovi, coalesce(sum(valore_eur) FILTER (WHERE stato = 'nuovo'), 0)::float AS valore_nuovi,
           count(*) FILTER (WHERE NOT rinnovo_coerente)::int AS incoerenti
      FROM kpi.rinnovi WHERE edizione = ${RINNOVI.edizione}`);
  prova(`kpi.rinnovi 2025: tornati ${RINNOVI.tornati} su ${RINNOVI.precedenti} (79,5%), persi ${RINNOVI.persi} per 131.210 €, nuovi ${RINNOVI.nuovi} per 195.684 €`,
    r.tornati === RINNOVI.tornati && r.precedenti === RINNOVI.precedenti && r.persi === RINNOVI.persi && r.valore_persi === RINNOVI.valorePersi
      && r.nuovi === RINNOVI.nuovi && r.valore_nuovi === RINNOVI.valoreNuovi && (100 * r.tornati / r.precedenti).toFixed(1) === '79.5', JSON.stringify(r));
  prova('kpi.rinnovi 2025: il rinnovo dichiarato sui contratti corrisponde sempre allo stato', r.incoerenti === 0, `${r.incoerenti} contratti`);

  // il rapporto: aggiornato, ripetibile, senza e-mail né nomi
  const blocco = await generaBlocco(client);
  const blocco2 = await generaBlocco(client);
  prova('due generazioni di fila danno lo stesso rapporto', blocco === blocco2);
  const nelFile = readFileSync(FILE_RAPPORTO, 'utf8').replace(/\r\n/g, '\n');
  prova('il rapporto nel repository è quello che esce dai dati (npm run rapporto non cambia niente)', conBlocco(nelFile, blocco) === nelFile, 'lancia npm run rapporto');
  const nomi = (await tutte(`SELECT ragione_sociale AS v FROM commerciale.espositore UNION SELECT referente FROM commerciale.espositore WHERE referente IS NOT NULL
                              UNION SELECT email_referente FROM commerciale.espositore WHERE email_referente IS NOT NULL`)).map((x) => x.v).filter((v) => v.length > 3);
  const trovati = nomi.filter((v) => blocco.includes(v)).length;
  prova(`nel rapporto non c'è nessuna e-mail e nessuno dei ${nomi.length} nomi ed e-mail di espositori e referenti dell'anagrafica`, !/@/.test(blocco) && trovati === 0, `«@»: ${/@/.test(blocco)}, nomi trovati: ${trovati}`);
  return { esiti, blocco };
}

// ------------------------------------------------------------------ i difetti, su una copia del database
const DIFETTI = [
  ['una riga tolta dalla quarantena (tornelli 2025, Q-TOR-06)',
    "DELETE FROM quarantena.riga_quarantena WHERE id = (SELECT min(id) FROM quarantena.riga_quarantena WHERE fonte = 'tornelli_2025' AND codice_regola = 'Q-TOR-06')",
    'nessuna riga si perde', '| tornelli_2025 | letture ai varchi | 55.992 | 55.957 | 34 | 0 | 34 | **NO** (55.992 ≠ 55.957 + 34) |'],
  ['un rinnovo cambiato (un contratto 2025 «tornato» con rinnovo = 0)',
    "UPDATE commerciale.contratto SET rinnovo = false WHERE id_contratto = (SELECT min(id_contratto) FROM commerciale.contratto WHERE edizione = 2025 AND rinnovo)",
    'rinnovo dichiarato', '| 2024 → 2025 | 70 su 88 (79,5%) | 18 per 131.210 € | 40 per 195.684 € | **1** |'],
];

async function provaSuCopia(stampa, bloccoVero) {
  process.env.DB_NOME_VERO ??= process.env.DB_NOME;
  const vero = process.env.DB_NOME_VERO;
  process.env.DB_NOME = 'postgres';
  const servizio = await collega();
  try {
    await servizio.query(`DROP DATABASE IF EXISTS ${COPIA} WITH (FORCE)`);
    await servizio.query(`CREATE DATABASE ${COPIA} TEMPLATE ${servizio.escapeIdentifier(vero)}`);
    process.env.DB_NOME = COPIA;
    const copia = await collega();
    try {
      const blocco = await generaBlocco(copia);
      stampa([{ nome: `la copia «${COPIA}» dà lo stesso rapporto del database vero`, ok: blocco === bloccoVero, dettaglio: 'diverso' }]);
      for (const [nome, sql, atteso, rigaAttesa] of DIFETTI) {
        await copia.query('BEGIN');
        try {
          await copia.query(sql);
          const { esiti, blocco: conDifetto } = await controlli(copia);
          const visti = esiti.filter((e) => !e.ok && e.nome.includes(atteso));
          const differenze = conDifetto.split('\n').filter((l) => !bloccoVero.split('\n').includes(l));
          stampa([
            { nome: `difetto «${nome}»: la prova se ne accorge${visti[0] ? ` («${visti[0].nome.slice(0, 60)}…»)` : ''}`, ok: visti.length > 0, dettaglio: 'la prova NON se ne è accorta' },
            { nome: `difetto «${nome}»: il rapporto mostra la differenza: ${rigaAttesa}`, ok: differenze.includes(rigaAttesa), dettaglio: differenze.join(' / ') || 'nessuna differenza' },
          ]);
        } finally {
          await copia.query('ROLLBACK');
        }
      }
    } finally {
      await copia.end();
    }
  } finally {
    await servizio.query(`DROP DATABASE IF EXISTS ${COPIA} WITH (FORCE)`);
    const { rows: [r] } = await servizio.query('SELECT count(*)::int AS n FROM pg_database WHERE datname = $1', [COPIA]);
    stampa([{ nome: `la copia «${COPIA}» è stata cancellata`, ok: r.n === 0, dettaglio: 'c\'è ancora' }]);
    await servizio.end();
    process.env.DB_NOME = vero;
  }
}

// ------------------------------------------------------------------ riga di comando
async function main() {
  const tutto = process.argv.includes('--tutto');
  let fallite = 0;
  let finita = false;
  const stampa = (lista, etichetta = '') => {
    for (const e of lista) {
      if (!e.ok) fallite++;
      console.log(`${e.ok ? 'ok     ' : 'ERRORE '} ${etichetta}${e.nome}${e.ok ? '' : `  →  ${e.dettaglio}`}`);
    }
  };
  try {
    const client = await collega();
    let bloccoVero;
    try {
      console.log('== Controlli sul database');
      const { esiti, blocco } = await controlli(client);
      stampa(esiti);
      bloccoVero = blocco;
    } finally {
      await client.end();
    }
    if (fallite > 0 || !tutto) { finita = true; return; }

    // La copia si fa solo sul Docker locale: sul database condiviso non si creano database e non si rimettono difetti.
    const host = process.env.DB_HOST ?? '127.0.0.1';
    if (!['127.0.0.1', 'localhost'].includes(host)) throw new Error(`--tutto si lancia solo sul Docker locale, e db/.env punta a ${host}.`);
    console.log('\n== Difetti rimessi su una copia del database');
    await provaSuCopia(stampa, bloccoVero);

    console.log('\n== Il database vero non è cambiato');
    const dopo = await collega();
    try {
      const { esiti, blocco } = await controlli(dopo);
      stampa([{ nome: 'dopo la prova il rapporto del database vero è identico', ok: blocco === bloccoVero, dettaglio: 'diverso' }]);
      stampa(esiti, 'finale · ');
    } finally {
      await dopo.end();
    }
    finita = true;
  } finally {
    if (!finita) {
      console.log('\nLa prova si è interrotta prima della fine: i controlli non sono riusciti.');
      process.exitCode = 1;
    } else if (fallite > 0) {
      console.log(`\n${fallite} controlli NON riusciti.`);
      process.exitCode = 1;
    } else {
      console.log('\nTutti i controlli sono riusciti.');
    }
  }
}

main().catch((errore) => {
  console.error(`\nERRORE: ${errore.message}`);
  process.exit(1);
});
