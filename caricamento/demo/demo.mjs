// Utenti e dati di prova per la demo (M8 - T11): li crea e li toglie con un comando, senza toccare i dati veri.
//
//   node demo/demo.mjs            crea utenti, espositori, stand, contratti e visite di prova (rilanciato non duplica)
//   node demo/demo.mjs --togli    toglie tutto quello che ha creato (e i contratti firmati dagli utenti di prova)
//   node demo/demo.mjs --stato    conta i dati di prova e i dati veri, senza cambiare niente
//   --senza-salvare               fa tutto e annulla alla fine (per provare)
//
// Tutto in una sola transazione: se qualcosa non torna non resta niente a metà. Tutti gli utenti di prova hanno la
// password scelta in ARCADE_PASSWORD_UTENTE (se manca, se ne inventa una e si stampa una volta sola): amministratori e
// commerciale la usano per la pagina Gestione, e nell'app entrano comunque con il connector.
// Un utente per ruolo del cliente (risposta del 26/11): commerciale, direttore commerciale, amministrazione, staff in
// fiera ed espositori. La direzione guarda il report Power BI e non ha un utente.
// Nessuna password o impronta sta nel repository. L'impronta bcrypt la calcola il database con pgcrypto, la stessa
// forma ({bcrypt}$2a$12$…) che l'API si aspetta e controlla con Spring Security; l'estensione si accende e si spegne dentro la
// transazione se non c'era già.
import { randomBytes } from 'node:crypto';
import { fileURLToPath } from 'node:url';
import { collega } from '../comune/database.mjs';

// ------------------------------------------------------------------ cosa si crea (tutto inventato)

const EDIZIONE = 2026;
const DOMINIO = 'esempio.test';

// Le email dei referenti degli espositori di prova sono del team (mai quelle dell'anagrafica): si scelgono con
// ARCADE_EMAIL_TEAM_1 e ARCADE_EMAIL_TEAM_2; senza, restano indirizzi finti che non arrivano a nessuno.
export const UTENTI = [
  { email: `demo.commerciale@${DOMINIO}`, nome: 'Demo Commerciale', ruolo: 'commerciale', password: true },
  { email: `demo.approvatore@${DOMINIO}`, nome: 'Demo Approvatore (direttore commerciale)', ruolo: 'amministratore', password: true },
  { email: `demo.amministrazione@${DOMINIO}`, nome: 'Demo Amministrazione', ruolo: 'amministratore', password: true },
  { email: `demo.staff@${DOMINIO}`, nome: 'Demo Staff', ruolo: 'staff', password: true },
  { email: `demo.espositore1@${DOMINIO}`, nome: 'Demo Espositore 1', ruolo: 'espositore', espositore: 'ESP9001', password: true },
  { email: `demo.espositore2@${DOMINIO}`, nome: 'Demo Espositore 2', ruolo: 'espositore', espositore: 'ESP9002', password: true },
];

export const ESPOSITORI = [
  { id: 'ESP9001', ragione: 'Demo Uno S.r.l.', settore: 'Demo', citta: 'Milano', referente: 'Referente Demo Uno', email: () => process.env.ARCADE_EMAIL_TEAM_1 ?? `demo.referente1@${DOMINIO}` },
  { id: 'ESP9002', ragione: 'Demo Due S.r.l.', settore: 'Demo', citta: 'Milano', referente: 'Referente Demo Due', email: () => process.env.ARCADE_EMAIL_TEAM_2 ?? `demo.referente2@${DOMINIO}` },
];

// Stand di prova (codici che nei dati veri non esistono) e contratto firmato di ciascuno.
export const STAND = [
  { codice: 'P1-Z91', padiglione: 'P1', mq: 12, posizione: 'linea', contratto: 'C2026-9001', espositore: 'ESP9001', forma: [12, 20, 34, 52, 61, 48, 40, 30, 18] },
  { codice: 'P1-Z92', padiglione: 'P1', mq: 16, posizione: 'angolo', contratto: 'C2026-9002', espositore: 'ESP9002', forma: [8, 15, 22, 30, 41, 35, 27, 19, 11] },
];
const FATTORE_GIORNO = [1.0, 1.4, 1.1]; // venerdì, sabato, domenica
const ORE = [9, 10, 11, 12, 13, 14, 15, 16, 17]; // dentro l'orario degli stand (09–18)
const PRIMA_RIGA = 9_000_001; // numero_riga delle visite di prova: lontano dalle righe del file vero (1–2.450)
const IMPONIBILE = 1000; // contratto di prova: 1.000,00 €, senza sconto

export function visiteDiProva(stand) {
  const giorni = ['2026-12-18', '2026-12-19', '2026-12-20'];
  const righe = [];
  giorni.forEach((data, g) => ORE.forEach((ora, o) => {
    righe.push({ data, ora: `${String(ora).padStart(2, '0')}:00`, scansioni: Math.round(stand.forma[o] * FATTORE_GIORNO[g]) });
  }));
  return righe;
}

// ------------------------------------------------------------------ database

async function conta(c) {
  const una = async (sql, ...p) => Number((await c.query(sql, p)).rows[0].n);
  const emailDemo = UTENTI.map((u) => u.email);
  const standDemo = STAND.map((s) => s.codice);
  const espDemo = ESPOSITORI.map((e) => e.id);
  return {
    demo: {
      utenti: await una('SELECT count(*) n FROM accesso.utente WHERE email = ANY($1)', emailDemo),
      espositori: await una('SELECT count(*) n FROM commerciale.espositore WHERE id_espositore = ANY($1)', espDemo),
      stand: await una('SELECT count(*) n FROM commerciale.stand WHERE codice_stand = ANY($1)', standDemo),
      contratti: await una('SELECT count(*) n FROM commerciale.contratto WHERE id_espositore = ANY($1) OR codice_stand = ANY($2)', espDemo, standDemo),
      visite_orarie: await una('SELECT count(*) n FROM pulito.visita_oraria WHERE codice_stand = ANY($1)', standDemo),
    },
    veri: {
      utenti: await una('SELECT count(*) n FROM accesso.utente WHERE NOT (email = ANY($1))', emailDemo),
      espositori: await una('SELECT count(*) n FROM commerciale.espositore WHERE NOT (id_espositore = ANY($1))', espDemo),
      stand: await una('SELECT count(*) n FROM commerciale.stand WHERE NOT (codice_stand = ANY($1))', standDemo),
      contratti_2024_25: await una('SELECT count(*) n FROM commerciale.contratto WHERE edizione <= 2025'),
      pagamenti_2024_25: await una("SELECT count(*) n FROM commerciale.pagamento p JOIN commerciale.contratto c USING (id_contratto) WHERE c.edizione <= 2025"),
      visite_orarie: await una('SELECT count(*) n FROM pulito.visita_oraria WHERE NOT (codice_stand = ANY($1))', standDemo),
      quarantena: await una('SELECT count(*) n FROM quarantena.riga_quarantena'),
    },
  };
}

async function crea(c, passwordIniziale) {
  const nuove = [];
  const preesisteva = (await c.query("SELECT 1 FROM pg_extension WHERE extname = 'pgcrypto'")).rowCount > 0;
  let calcolaImpronta = null; // se pgcrypto non si può accendere (Azure) l'impronta si calcola qui, con bcryptjs
  if (!preesisteva) {
    await c.query('SAVEPOINT pgcrypto');
    try {
      await c.query('CREATE EXTENSION pgcrypto');
      await c.query('RELEASE SAVEPOINT pgcrypto');
    } catch (errore) {
      await c.query('ROLLBACK TO SAVEPOINT pgcrypto');
      let bcrypt;
      try {
        const modulo = await import('bcryptjs');
        bcrypt = modulo.default ?? modulo;
      } catch {
        throw new Error(`Non riesco ad accendere pgcrypto (${errore.message}) e bcryptjs non è installato: lancia «npm install bcryptjs» e riprova. In alternativa: bash api/arcade/crea-utente.sh per staff ed espositori.`);
      }
      // stessa forma di pgcrypto e di crea-utente.sh: {bcrypt}$2a$12$…
      calcolaImpronta = (password) => `{bcrypt}${bcrypt.hashSync(password, 12).replace(/^\$2b\$/, () => '$2a$')}`;
    }
  }
  try {
    for (const e of ESPOSITORI) {
      await c.query(
        `INSERT INTO commerciale.espositore (id_espositore, ragione_sociale, settore, citta, referente, email_referente)
         VALUES ($1, $2, $3, $4, $5, $6) ON CONFLICT (id_espositore) DO NOTHING`,
        [e.id, e.ragione, e.settore, e.citta, e.referente, e.email()]);
    }
    for (const s of STAND) {
      await c.query(
        `INSERT INTO commerciale.stand (codice_stand, codice_padiglione, mq, posizione, attivo_dal)
         VALUES ($1, $2, $3, $4, $5) ON CONFLICT (codice_stand) DO NOTHING`,
        [s.codice, s.padiglione, s.mq, s.posizione, EDIZIONE]);
    }
    for (const u of UTENTI) {
      const esito = await c.query(
        `INSERT INTO accesso.utente (email, nome, codice_ruolo, id_espositore, password_hash, deve_cambiare_password)
         VALUES ($1, $2, $3, $4, ${calcolaImpronta ? '$5::text' : "CASE WHEN $5::text IS NULL THEN NULL ELSE '{bcrypt}' || crypt($5::text, gen_salt('bf', 12)) END"}, false)
         ON CONFLICT (email) DO NOTHING RETURNING id_utente`,
        [u.email, u.nome, u.ruolo, u.espositore ?? null, u.password ? (calcolaImpronta ? calcolaImpronta(passwordIniziale) : passwordIniziale) : null]);
      if (esito.rowCount === 1) nuove.push(u.email);
    }
    const commerciale = (await c.query('SELECT id_utente FROM accesso.utente WHERE email = $1', [UTENTI[0].email])).rows[0].id_utente;
    for (const s of STAND) {
      await c.query(
        `INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma, imponibile_listino_eur,
                                            sconto_pct, imponibile_eur, rinnovo, stato, chiusore, creato_il)
         VALUES ($1, $2, $3, $4, '2026-11-01', $5, 0, $5, false, 'firmato', $6, now())
         ON CONFLICT (id_contratto) DO NOTHING`,
        [s.contratto, EDIZIONE, s.espositore, s.codice, IMPONIBILE, commerciale]);
    }
    let riga = PRIMA_RIGA;
    for (const s of STAND) {
      for (const v of visiteDiProva(s)) {
        await c.query(
          `INSERT INTO pulito.visita_oraria (codice_stand, data, ora, origine, edizione, scansioni, numero_riga)
           VALUES ($1, $2, $3, 'simulatore', $4, $5, $6)
           ON CONFLICT (codice_stand, data, ora, origine) DO UPDATE SET scansioni = EXCLUDED.scansioni`,
          [s.codice, v.data, v.ora, EDIZIONE, v.scansioni, riga++]);
      }
    }
  } finally {
    if (!preesisteva && !calcolaImpronta) await c.query('DROP EXTENSION IF EXISTS pgcrypto');
  }
  return nuove;
}

async function togli(c) {
  const emailDemo = UTENTI.map((u) => u.email);
  const standDemo = STAND.map((s) => s.codice);
  const espDemo = ESPOSITORI.map((e) => e.id);
  const utenti = (await c.query('SELECT id_utente FROM accesso.utente WHERE email = ANY($1)', [emailDemo])).rows.map((r) => r.id_utente);
  // I contratti di prova: quelli degli espositori e degli stand di prova, e quelli firmati dagli utenti di prova
  // (per esempio il contratto 2026 della prova «prima»). I pagamenti e le righe vanno con il contratto.
  const contratti = (await c.query(
    'SELECT id_contratto FROM commerciale.contratto WHERE id_espositore = ANY($1) OR codice_stand = ANY($2) OR chiusore = ANY($3)',
    [espDemo, standDemo, utenti])).rows.map((r) => r.id_contratto);
  await c.query('DELETE FROM commerciale.pagamento WHERE id_contratto = ANY($1)', [contratti]);
  await c.query('DELETE FROM commerciale.riga_contratto WHERE id_contratto = ANY($1)', [contratti]);
  await c.query('DELETE FROM commerciale.contratto WHERE id_contratto = ANY($1)', [contratti]);
  await c.query('DELETE FROM pulito.visita_oraria WHERE codice_stand = ANY($1)', [standDemo]);
  await c.query('DELETE FROM pulito.visita WHERE codice_stand = ANY($1)', [standDemo]);
  // Un utente che ha gestito un'anomalia resta: la riga di quarantena non si cancella e deve poter dire chi l'ha gestita.
  const restano = [];
  for (const email of emailDemo) {
    await c.query('SAVEPOINT utente');
    try {
      await c.query('DELETE FROM accesso.utente WHERE email = $1', [email]);
      await c.query('RELEASE SAVEPOINT utente');
    } catch (errore) {
      if (errore.code !== '23503') throw errore;
      await c.query('ROLLBACK TO SAVEPOINT utente');
      restano.push(email);
    }
  }
  // Gli utenti degli espositori vanno via prima degli espositori (chiave esterna), i contratti prima degli utenti che li hanno firmati.
  await c.query('DELETE FROM commerciale.stand WHERE codice_stand = ANY($1)', [standDemo]);
  await c.query('DELETE FROM commerciale.espositore WHERE id_espositore = ANY($1)', [espDemo]);
  return { contratti: contratti.length, restano };
}

function stampa(titolo, s) {
  console.log(titolo);
  console.log('  di prova:', JSON.stringify(s.demo));
  console.log('  veri    :', JSON.stringify(s.veri));
}

// ------------------------------------------------------------------ comando

export async function lancia(argomenti, client) {
  const senzaSalvare = argomenti.includes('--senza-salvare');
  const modo = argomenti.includes('--togli') ? 'togli' : argomenti.includes('--stato') ? 'stato' : 'crea';
  const c = client ?? (await collega());
  const risultato = { modo };
  try {
    await c.query('BEGIN');
    risultato.prima = await conta(c);
    if (modo === 'crea') {
      const password = process.env.ARCADE_PASSWORD_UTENTE ?? `Demo-${randomBytes(10).toString('hex')}`;
      risultato.nuovi = await crea(c, password);
      if (risultato.nuovi.some((e) => UTENTI.find((u) => u.email === e)?.password) && !process.env.ARCADE_PASSWORD_UTENTE) {
        risultato.passwordInventata = password;
      }
    } else if (modo === 'togli') {
      Object.assign(risultato, await togli(c));
    }
    risultato.dopo = await conta(c);
    await c.query(modo === 'stato' || senzaSalvare ? 'ROLLBACK' : 'COMMIT');
  } catch (errore) {
    await c.query('ROLLBACK').catch(() => {});
    throw errore;
  } finally {
    if (!client) await c.end();
  }
  return risultato;
}

if (process.argv[1] === fileURLToPath(import.meta.url)) {
  const r = await lancia(process.argv.slice(2));
  stampa('Prima:', r.prima);
  if (r.modo !== 'stato') stampa('Dopo:', r.dopo);
  if (r.modo === 'crea') {
    console.log(r.nuovi.length ? `Utenti nuovi: ${r.nuovi.join(', ')}` : 'Nessun utente nuovo: c\'erano già (le password non si cambiano).');
    if (r.passwordInventata) console.log(`Password degli utenti di prova (si vede solo adesso): ${r.passwordInventata}`);
  }
  if (r.modo === 'togli') {
    console.log(`Contratti di prova tolti: ${r.contratti}.`);
    if (r.restano.length) console.log(`Restano, perché hanno gestito righe di quarantena: ${r.restano.join(', ')}`);
  }
  if (process.argv.includes('--senza-salvare')) console.log('(--senza-salvare: annullato, non è cambiato niente)');
}
