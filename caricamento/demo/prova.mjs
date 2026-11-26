// Prova dell'adattatore dei dati di prova (M8 - T11). Crea, rilancia, controlla, toglie e confronta i conteggi dei dati
// veri. Si ferma se nel database ci sono già dati di prova (non li toglie al posto tuo). Alla fine il database è
// com'era prima.
//
//   node demo/prova.mjs
import { collega } from '../comune/database.mjs';
import { ESPOSITORI, STAND, UTENTI, lancia, visiteDiProva } from './demo.mjs';

let errori = 0;
function controlla(nome, ok, dettaglio = '') {
  console.log(`${ok ? 'OK ' : 'ERRORE'} ${nome}${dettaglio ? ` — ${dettaglio}` : ''}`);
  if (!ok) errori++;
}
const uguali = (a, b) => JSON.stringify(a) === JSON.stringify(b);

const c = await collega();
process.env.ARCADE_PASSWORD_UTENTE = 'Finta-Password-1';
let creato = false; // vero da quando la prova ha creato i suoi dati: solo allora, se si ferma, li toglie
try {
  const prima = (await lancia(['--stato'], c)).prima;
  if (Object.values(prima.demo).some((n) => n > 0)) {
    throw new Error(`Ci sono già dati di prova (${JSON.stringify(prima.demo)}): toglili con «node demo/demo.mjs --togli» e rilancia.`);
  }
  creato = true;
  const estensioneDiPrima = (await c.query("SELECT count(*)::int n FROM pg_extension WHERE extname = 'pgcrypto'")).rows[0].n;

  // 1. crea
  const uno = await lancia([], c);
  controlla('crea: 6 utenti, 2 espositori, 2 stand, 2 contratti', uguali(uno.dopo.demo, { utenti: 6, espositori: 2, stand: 2, contratti: 2, visite_orarie: 54 }), JSON.stringify(uno.dopo.demo));
  controlla('crea: i dati veri non cambiano', uguali(uno.dopo.veri, prima.veri));

  // 2. rilanciato non duplica
  const due = await lancia([], c);
  controlla('rilancio: niente utenti nuovi e stessi conteggi', due.nuovi.length === 0 && uguali(due.dopo, uno.dopo), JSON.stringify(due.dopo.demo));

  // 3. ruoli, password e impronte
  const ruoli = Object.fromEntries((await c.query('SELECT email, codice_ruolo, id_espositore, password_hash, deve_cambiare_password FROM accesso.utente WHERE email = ANY($1)', [UTENTI.map((u) => u.email)])).rows.map((r) => [r.email, r]));
  controlla('ruoli giusti', UTENTI.every((u) => ruoli[u.email]?.codice_ruolo === u.ruolo && (ruoli[u.email].id_espositore ?? null) === (u.espositore ?? null)));
  controlla('un utente per ruolo del cliente: commerciale, direttore commerciale, amministrazione, staff ed espositore', ['commerciale', 'approvatore', 'amministrazione', 'staff', 'espositore1'].every((n) => ruoli[`demo.${n}@esempio.test`]));
  controlla('tutti con impronta {bcrypt}$2a$12$ (68 caratteri, come crea-utente.sh)', UTENTI.filter((u) => u.password).every((u) => /^\{bcrypt\}\$2a\$12\$/.test(ruoli[u.email].password_hash) && ruoli[u.email].password_hash.length === 68));
  await c.query('BEGIN'); await c.query('CREATE EXTENSION IF NOT EXISTS pgcrypto');
  const verifica = (await c.query("SELECT count(*)::int n FROM accesso.utente WHERE email = ANY($1) AND substr(password_hash, 9) = crypt('Finta-Password-1', substr(password_hash, 9))", [UTENTI.filter((u) => u.password).map((u) => u.email)])).rows[0].n;
  await c.query('ROLLBACK');
  controlla('la password scelta apre le sei impronte', verifica === 6, `${verifica}/6`);
  controlla('pgcrypto lasciato com\'era', (await c.query("SELECT count(*)::int n FROM pg_extension WHERE extname = 'pgcrypto'")).rows[0].n === estensioneDiPrima);
  controlla('nessuna password in chiaro nel database', (await c.query("SELECT count(*)::int n FROM accesso.utente WHERE password_hash LIKE '%Finta%'")).rows[0].n === 0);

  // 4. ogni espositore di prova ha un solo stand, e non vede quello dell'altro (la stessa regola dell'API:
  //    gli stand dei contratti non annullati dell'espositore)
  for (const e of ESPOSITORI) {
    const mio = STAND.find((s) => s.espositore === e.id);
    const stand = (await c.query("SELECT codice_stand FROM commerciale.contratto WHERE id_espositore = $1 AND stato <> 'annullato'", [e.id])).rows.map((r) => r.codice_stand);
    const totale = (await c.query('SELECT coalesce(sum(scansioni),0)::int n FROM pulito.visita_oraria WHERE codice_stand = ANY($1)', [stand])).rows[0].n;
    const atteso = visiteDiProva(mio).reduce((somma, v) => somma + v.scansioni, 0);
    controlla(`${e.id} vede solo ${mio.codice}`, uguali(stand, [mio.codice]) && totale === atteso, `${totale} visite`);
  }
  const A = visiteDiProva(STAND[0]).reduce((s, v) => s + v.scansioni, 0);
  const B = visiteDiProva(STAND[1]).reduce((s, v) => s + v.scansioni, 0);
  controlla('i due stand hanno visite diverse', A !== B, `${A} e ${B}`);

  // 5. il contratto firmato dall'utente di prova (per esempio quello della prova «prima») si toglie con gli altri;
  //    un utente che ha gestito una riga di quarantena resta
  const commerciale = ruoli['demo.commerciale@esempio.test'];
  const idCommerciale = (await c.query('SELECT id_utente FROM accesso.utente WHERE email = $1', [commerciale.email])).rows[0].id_utente;
  // Lo stand è uno vero, ma libero: l'ultimo del 2026 senza un contratto vivo. Non un codice scritto qui (per esempio P1-A07,
  // lo stand del preventivo di controllo): con un contratto già lì la prova si fermava con uq_contratto_edizione_stand.
  const standLibero = (await c.query("SELECT s.codice_stand FROM commerciale.stand s WHERE NOT EXISTS (SELECT 1 FROM commerciale.contratto k WHERE k.edizione = 2026 AND k.codice_stand = s.codice_stand AND k.stato <> 'annullato') ORDER BY s.codice_stand DESC LIMIT 1")).rows[0]?.codice_stand;
  if (!standLibero) throw new Error("Nel 2026 non c'è nessuno stand libero su cui provare il contratto firmato.");
  await c.query("INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma, imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato, chiusore, creato_il) VALUES ('C2026-9100', 2026, NULL, $2, '2026-11-12', 30704.40, 0, 30704.40, false, 'firmato', $1, now())", [idCommerciale, standLibero]);
  const tre = await lancia(['--togli', '--senza-salvare'], c);
  controlla('togli: prova a secco, contratti 2026 compresi quelli firmati dall\'utente di prova', tre.contratti === 3 && uguali(tre.dopo.demo, { utenti: 0, espositori: 0, stand: 0, contratti: 0, visite_orarie: 0 }), `contratti tolti ${tre.contratti}`);

  // 6. togli davvero (a secco non ha cambiato niente: il contratto firmato c'è ancora)
  const ancora = (await c.query("SELECT count(*)::int n FROM commerciale.contratto WHERE id_contratto = 'C2026-9100'")).rows[0].n;
  controlla('togli a secco non ha cambiato niente', ancora === 1);
  const fine = await lancia(['--togli'], c);
  controlla('togli: tutto di prova sparito', uguali(fine.dopo.demo, { utenti: 0, espositori: 0, stand: 0, contratti: 0, visite_orarie: 0 }));
  controlla('togli: i conteggi dei dati veri sono quelli di prima', uguali(fine.dopo.veri, prima.veri), JSON.stringify(fine.dopo.veri));
  const resto = (await c.query("SELECT count(*)::int n FROM commerciale.contratto WHERE id_contratto = 'C2026-9100'")).rows[0].n;
  controlla('togli: anche il contratto firmato dall\'utente di prova', resto === 0);

  // 7. un utente che ha gestito una riga di quarantena resta
  await lancia([], c);
  const cr = (await c.query('SELECT id_utente FROM accesso.utente WHERE email = $1', ['demo.commerciale@esempio.test'])).rows[0].id_utente;
  const riga = await c.query("INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, contenuto_grezzo, codice_regola, motivo, stato, gestita_da, gestita_il) VALUES ('api', 'grezzo.visite_api', 999999, 'prova', 'Q-API-02', 'prova', 'esclusa', $1, now()) RETURNING id", [cr]);
  const resta = await lancia(['--togli'], c);
  controlla('togli: chi ha gestito una riga di quarantena resta e viene detto', uguali(resta.restano, ['demo.commerciale@esempio.test']), JSON.stringify(resta.restano));
  await c.query('DELETE FROM quarantena.riga_quarantena WHERE id = $1', [riga.rows[0].id]);
  const pulito = await lancia(['--togli'], c);
  controlla('togli di nuovo, senza la riga: non resta niente', uguali(pulito.dopo.demo, { utenti: 0, espositori: 0, stand: 0, contratti: 0, visite_orarie: 0 }) && uguali(pulito.dopo.veri, prima.veri));
} catch (errore) {
  // Una prova interrotta non lascia dati di prova nel database: il rilancio ripartirebbe da «Ci sono già dati di prova».
  if (creato) {
    try { await lancia(['--togli'], c); console.error('La prova si è fermata: ho tolto i dati di prova che aveva creato.'); }
    catch (e) { console.error(`La prova si è fermata e non sono riuscito a togliere i dati di prova: ${e.message}`); }
  }
  throw errore;
} finally {
  await c.end();
}
console.log(errori === 0 ? '\nTUTTE LE PROVE SONO RIUSCITE' : `\n${errori} PROVE FALLITE`);
process.exit(errori === 0 ? 0 : 1);
