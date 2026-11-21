// Prova l'API finta contro la specifica: le dodici operazioni, i campi nuovi, gli errori.
//
// Uso (dalla cartella api/finta/, serve solo Node):
//   node prova.mjs                 avvia l'API finta su una porta libera, la prova, la spegne
//   node prova.mjs <indirizzo>     prova un'API già in funzione, per esempio quella pubblicata su Azure:
//                                  node prova.mjs https://<nome>-finta.azurewebsites.net
//   node prova.mjs --difetti       rimette dei difetti uno alla volta (in una copia della specifica, mai nel
//                                  repository) e controlla che la prova se ne accorga
//
// Si confronta sempre con api/specifica/arcade-openapi-2.0.json, mai con una copia. Esce con 0 se tutto
// passa, con 1 altrimenti. Non usa nessuna libreria oltre a Node.
import { execFileSync, spawn } from 'node:child_process';
import { mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import net from 'node:net';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const qui = path.dirname(fileURLToPath(import.meta.url));
const specifica = JSON.parse(
  readFileSync(path.join(qui, '..', 'specifica', 'arcade-openapi-2.0.json'), 'utf8'),
);

// Valori inventati: l'API finta controlla che le due intestazioni ci siano, non cosa contengono.
const INTESTAZIONI = { 'X-Api-Key': 'chiave-di-prova', 'X-Utente-Email': 'prova@example.invalid' };
const ID_CONTRATTO = 'C-2026-001';

// Una richiesta valida per ognuna delle dodici operazioni, con il suo operationId. Se la specifica
// ne ha una in più o in meno, il primo controllo lo dice.
const CHIAMATE = {
  chiSonoIo: { metodo: 'GET', percorso: '/api/io' },
  leggiListino: { metodo: 'GET', percorso: '/api/listino?edizione=2026' },
  elencoStand: { metodo: 'GET', percorso: '/api/stand?edizione=2026&padiglione=P1' },
  elencoEspositori: { metodo: 'GET', percorso: '/api/espositori' },
  creaPreventivo: {
    metodo: 'POST',
    percorso: '/api/preventivi',
    corpo: {
      edizione: 2026,
      codice_stand: 'P1-01',
      id_espositore: 'E-0001',
      sconto_pct: 0.05,
      righe: [{ codice_voce: 'AREA-BASE', quantita: 1 }],
    },
  },
  elencoContratti: { metodo: 'GET', percorso: '/api/contratti?edizione=2026&stato=firmato' },
  registraEsitoApprovazione: {
    metodo: 'POST',
    percorso: `/api/contratti/${ID_CONTRATTO}/approvazione`,
    corpo: { esito: 'approvato', commento: 'Sconto approvato per la prova', approvato_da: 'prova@example.invalid' },
  },
  firmaContratto: {
    metodo: 'POST',
    percorso: `/api/contratti/${ID_CONTRATTO}/firma`,
    corpo: { data_firma: '2026-11-08' },
  },
  registraPagamento: {
    metodo: 'POST',
    percorso: `/api/contratti/${ID_CONTRATTO}/pagamenti`,
    corpo: { tipo: 'acconto', pagato_il: '2026-11-08', importo_eur: 1000 },
  },
  elencoAnomalie: { metodo: 'GET', percorso: '/api/anomalie?stato=da_gestire' },
  aggiornaAnomalia: {
    metodo: 'PATCH',
    percorso: '/api/anomalie/1',
    corpo: { stato: 'corretta', nota: 'Prova' },
  },
  leggiPresenze: { metodo: 'GET', percorso: '/api/presenze?giorno=2026-12-18&origine=reale' },
};

// ---------------------------------------------------------------------------------------------
// Confronto di un valore con uno schema della specifica (il sottoinsieme di JSON Schema che la
// specifica usa: object, array, string, integer, number, boolean, enum, format, minimum, minLength).
// ---------------------------------------------------------------------------------------------

function risolvi(nodo) {
  while (nodo && nodo.$ref) {
    nodo = nodo.$ref.slice(2).split('/').reduce((radice, chiave) => radice[chiave], specifica);
  }
  return nodo;
}

function descrivi(valore) {
  if (valore === null) return 'null';
  if (Array.isArray(valore)) return 'un elenco';
  return typeof valore === 'object' ? 'un oggetto' : `${typeof valore} ${JSON.stringify(valore)}`;
}

// Aggiunge a `errori` una riga per ogni differenza. `rigido`: un campo non dichiarato è un errore
// (per le risposte buone; Prism aggiunge invece campi casuali al corpo degli errori).
function confronta(valore, schemaGrezzo, percorso, errori, rigido) {
  const schema = risolvi(schemaGrezzo);
  if (!schema) return;
  const dice = (messaggio) => errori.push(`${percorso}: ${messaggio}`);
  const tipo = schema.type ?? (schema.properties ? 'object' : undefined);

  if (tipo === 'object') {
    if (valore === null || typeof valore !== 'object' || Array.isArray(valore)) {
      return dice(`atteso un oggetto, trovato ${descrivi(valore)}`);
    }
    const dichiarate = schema.properties ?? {};
    for (const campo of schema.required ?? []) {
      if (!(campo in valore)) dice(`manca il campo obbligatorio «${campo}»`);
    }
    for (const [campo, contenuto] of Object.entries(valore)) {
      if (campo in dichiarate) confronta(contenuto, dichiarate[campo], `${percorso}.${campo}`, errori, rigido);
      else if (rigido && schema.properties) dice(`campo «${campo}» non dichiarato dalla specifica`);
    }
    return;
  }
  if (tipo === 'array') {
    if (!Array.isArray(valore)) return dice(`atteso un elenco, trovato ${descrivi(valore)}`);
    valore.forEach((elemento, i) => confronta(elemento, schema.items, `${percorso}[${i}]`, errori, rigido));
    return;
  }
  if (tipo === 'string') {
    if (typeof valore !== 'string') return dice(`attesa una stringa, trovato ${descrivi(valore)}`);
    if (schema.minLength !== undefined && valore.length < schema.minLength) dice('stringa troppo corta');
    if (schema.format === 'date' && !(/^\d{4}-\d{2}-\d{2}$/.test(valore) && !Number.isNaN(Date.parse(valore)))) {
      dice(`«${valore}» non è una data AAAA-MM-GG`);
    }
    if (schema.format === 'date-time' && !(/^\d{4}-\d{2}-\d{2}T/.test(valore) && !Number.isNaN(Date.parse(valore)))) {
      dice(`«${valore}» non è una data con ora`);
    }
    if (schema.format === 'email' && !/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(valore)) dice(`«${valore}» non è un'email`);
  } else if (tipo === 'integer') {
    if (!Number.isInteger(valore)) return dice(`atteso un intero, trovato ${descrivi(valore)}`);
  } else if (tipo === 'number') {
    if (typeof valore !== 'number' || !Number.isFinite(valore)) return dice(`atteso un numero, trovato ${descrivi(valore)}`);
  } else if (tipo === 'boolean') {
    if (typeof valore !== 'boolean') return dice(`atteso vero o falso, trovato ${descrivi(valore)}`);
  }
  if (schema.enum && !schema.enum.includes(valore)) dice(`«${valore}» non è fra i valori ammessi (${schema.enum.join(', ')})`);
  if (schema.minimum !== undefined && valore < schema.minimum) dice(`sotto il minimo ${schema.minimum}`);
}

// ---------------------------------------------------------------------------------------------
// Le operazioni della specifica e le chiamate
// ---------------------------------------------------------------------------------------------

const operazioni = [];
for (const [percorso, metodi] of Object.entries(specifica.paths)) {
  for (const [metodo, operazione] of Object.entries(metodi)) {
    operazioni.push({ percorso, metodo: metodo.toUpperCase(), ...operazione });
  }
}

// La risposta buona di un'operazione: il primo codice 2xx dichiarato, con il suo schema.
function rispostaBuona(operazione) {
  const codice = Object.keys(operazione.responses).find((c) => c.startsWith('2'));
  return { codice: Number(codice), schema: risolvi(operazione.responses[codice]).schema };
}

async function chiama(base, chiamata, { intestazioni = INTESTAZIONI, extra = {}, corpo = chiamata.corpo } = {}) {
  const risposta = await fetch(base + chiamata.percorso, {
    method: chiamata.metodo,
    headers: { ...intestazioni, ...(corpo !== undefined ? { 'Content-Type': 'application/json' } : {}), ...extra },
    body: corpo !== undefined ? JSON.stringify(corpo) : undefined,
    signal: AbortSignal.timeout(60_000),
  });
  const testo = await risposta.text();
  let json = null;
  try {
    json = JSON.parse(testo);
  } catch {
    // Il corpo non è JSON: lo dicono i controlli che lo leggono.
  }
  return { stato: risposta.status, tipo: risposta.headers.get('content-type') ?? '', json, testo };
}

// Ripete una chiamata finché la risposta soddisfa la condizione. Serve perché Prism, in modalità
// dinamica, genera elenchi di lunghezza casuale e circa una volta su sei sono vuoti.
async function finoA(provaUnaVolta, condizione, tentativi = 40) {
  let ultima;
  for (let i = 0; i < tentativi; i++) {
    ultima = await provaUnaVolta();
    if (condizione(ultima)) return { trovata: true, risposta: ultima };
  }
  return { trovata: false, risposta: ultima };
}

// ---------------------------------------------------------------------------------------------
// I controlli
// ---------------------------------------------------------------------------------------------

async function eseguiProve(base) {
  const esiti = [];
  const controllo = (nome, errori) => esiti.push({ nome, ok: errori.length === 0, dettaglio: errori.slice(0, 4) });

  // 1. La specifica e la prova parlano delle stesse dodici operazioni.
  {
    const dellaSpecifica = operazioni.map((o) => o.operationId).sort();
    const dellaProva = Object.keys(CHIAMATE).sort();
    const errori = [];
    if (dellaSpecifica.length !== 12) errori.push(`la specifica ha ${dellaSpecifica.length} operazioni, non 12`);
    for (const id of dellaSpecifica) if (!dellaProva.includes(id)) errori.push(`la prova non conosce ${id}`);
    for (const id of dellaProva) if (!dellaSpecifica.includes(id)) errori.push(`la specifica non ha ${id}`);
    controllo(`la specifica ha le dodici operazioni (versione ${specifica.info.version}) e la prova le conosce tutte`, errori);
  }

  // 2. Le richieste della prova sono valide per la specifica (altrimenti Prism risponderebbe 422).
  {
    const errori = [];
    for (const operazione of operazioni) {
      const corpo = CHIAMATE[operazione.operationId]?.corpo;
      const parametro = (operazione.parameters ?? []).find((p) => p.in === 'body');
      if (parametro && corpo !== undefined) confronta(corpo, parametro.schema, operazione.operationId, errori, true);
    }
    controllo('le richieste della prova rispettano gli schemi delle richieste', errori);
  }

  // 3. Ogni operazione risponde con il codice giusto e con i campi della specifica.
  for (const operazione of operazioni) {
    const chiamata = CHIAMATE[operazione.operationId];
    if (!chiamata) continue;
    const { codice, schema } = rispostaBuona(operazione);
    const errori = [];
    try {
      const risposta = await chiama(base, chiamata);
      if (risposta.stato !== codice) errori.push(`codice ${risposta.stato}, atteso ${codice}`);
      else if (!risposta.tipo.includes('application/json')) errori.push(`tipo «${risposta.tipo}», atteso application/json`);
      else confronta(risposta.json, schema, 'risposta', errori, true);
    } catch (errore) {
      errori.push(`nessuna risposta: ${errore.message}`);
    }
    controllo(`${operazione.operationId}: ${chiamata.metodo} ${chiamata.percorso.split('?')[0]} risponde ${codice} come la specifica`, errori);
  }

  // 4. I campi nuovi (risposte del cliente del 5/11, contratto 1.1.0 e 1.2.0) arrivano davvero.
  const campoPresente = (oggetto, campo, tipo) =>
    oggetto && campo in oggetto && typeof oggetto[campo] === tipo ? [] : [`manca «${campo}» (${tipo})`];
  {
    const prova = await finoA(() => chiama(base, CHIAMATE.leggiListino), (r) => r.json?.parametri_edizione);
    const errori = [];
    const parametri = prova.risposta.json?.parametri_edizione;
    errori.push(...campoPresente(parametri, 'validita_preventivo_giorni', 'number'));
    errori.push(...campoPresente(parametri, 'soglia_sconto_senza_approvazione', 'number'));
    errori.push(...campoPresente(parametri, 'aliquota_iva', 'number'));
    controllo('listino: i parametri dell\'edizione (validità del preventivo, soglia dello sconto, aliquota IVA)', errori);
  }
  {
    const prova = await finoA(
      () => chiama(base, CHIAMATE.leggiListino),
      (r) => r.json?.voci?.some((voce) => 'percentuale' in voce),
    );
    controllo(
      'listino: le voci hanno il campo «percentuale» (contratto 1.1.0), in almeno una di 40 chiamate',
      prova.trovata ? [] : ['«percentuale» non compare mai nelle voci'],
    );
  }
  {
    const risposta = await chiama(base, CHIAMATE.creaPreventivo);
    const errori = [
      ...campoPresente(risposta.json, 'valido_fino_al', 'string'),
      ...campoPresente(risposta.json, 'iva_eur', 'number'),
      ...campoPresente(risposta.json, 'totale_con_iva_eur', 'number'),
    ];
    controllo('creaPreventivo: valido_fino_al, iva_eur e totale_con_iva_eur', errori);
  }
  {
    // 1.2.0: il contratto dice chi ha deciso lo sconto e con quale commento (anche dopo un rifiuto).
    const risposta = await chiama(base, CHIAMATE.registraEsitoApprovazione);
    const errori = [
      ...campoPresente(risposta.json, 'approvato_da', 'string'),
      ...campoPresente(risposta.json, 'commento_approvazione', 'string'),
    ];
    controllo('registraEsitoApprovazione: il contratto ha approvato_da e commento_approvazione (1.2.0)', errori);
  }

  // 5. Senza le intestazioni nessuna operazione risponde. La chiave è una definizione di sicurezza: 401.
  //    Dalla 1.2.0 l'email dell'utente è un parametro obbligatorio di ogni operazione: Prism lo controlla come
  //    ogni altro parametro e risponde 422 (l'API vera risponde 401: lo dice api/finta/LEGGIMI.md).
  for (const [nome, intestazione, atteso] of [['X-Api-Key', 'X-Api-Key', 401], ['X-Utente-Email', 'X-Utente-Email', 422]]) {
    const senza = { ...INTESTAZIONI };
    delete senza[intestazione];
    const errori = [];
    for (const operazione of operazioni) {
      const risposta = await chiama(base, CHIAMATE[operazione.operationId], { intestazioni: senza });
      if (risposta.stato !== atteso) errori.push(`${operazione.operationId}: codice ${risposta.stato}, atteso ${atteso}`);
    }
    controllo(`senza ${nome} tutte le dodici operazioni rispondono ${atteso}`, errori);
  }

  // 6. Gli errori della specifica si raggiungono. 422: richiesta non valida, la genera Prism da sola
  //    controllando la richiesta contro la specifica. 409: Prism lo dà solo se glielo si chiede con
  //    l'intestazione «Prefer: code=409».
  const casi422 = [
    ['registraEsitoApprovazione senza il commento', 'registraEsitoApprovazione', { esito: 'approvato' }],
    ['registraEsitoApprovazione con il commento vuoto', 'registraEsitoApprovazione', { esito: 'approvato', commento: '' }],
    ['creaPreventivo senza id_espositore', 'creaPreventivo', { edizione: 2026, codice_stand: 'P1-01' }],
    ['registraPagamento con un tipo che non esiste', 'registraPagamento', { tipo: 'boh', pagato_il: '2026-11-08' }],
  ];
  for (const [nome, id, corpo] of casi422) {
    const risposta = await chiama(base, CHIAMATE[id], { corpo });
    const errori = [];
    if (risposta.stato !== 422) errori.push(`codice ${risposta.stato}, atteso 422`);
    else if (typeof risposta.json?.errore !== 'string') errori.push('il corpo non ha «errore» (testo)');
    controllo(`422: ${nome}`, errori);
  }
  {
    const errori = [];
    const senzaGiorno = await chiama(base, { metodo: 'GET', percorso: '/api/presenze' });
    if (senzaGiorno.stato !== 422) errori.push(`leggiPresenze senza «giorno»: codice ${senzaGiorno.stato}, atteso 422`);
    const statoSbagliato = await chiama(base, { metodo: 'GET', percorso: '/api/anomalie?stato=boh' });
    if (statoSbagliato.stato !== 422) errori.push(`elencoAnomalie con stato «boh»: codice ${statoSbagliato.stato}, atteso 422`);
    controllo('422: un parametro mancante o fuori elenco (leggiPresenze, elencoAnomalie)', errori);
  }
  {
    const risposta = await chiama(base, CHIAMATE.firmaContratto, { extra: { Prefer: 'code=409' } });
    const errori = [];
    if (risposta.stato !== 409) errori.push(`codice ${risposta.stato}, atteso 409`);
    else if (typeof risposta.json?.errore !== 'string') errori.push('il corpo non ha «errore» (testo)');
    controllo('409: firmaContratto con «Prefer: code=409»', errori);
  }
  {
    const descrizione = specifica.paths['/api/contratti/{id_contratto}/firma'].post.responses['409'].description;
    controllo('la specifica descrive il 409 «Preventivo scaduto» alla firma', descrizione.includes('Preventivo scaduto') ? [] : ['manca nella descrizione del 409']);
  }

  // 7. L'indirizzo pubblicato è in HTTPS: fetch rifiuta un certificato non valido, quindi arrivare qui
  //    vuol dire che il certificato lo è. Su localhost non si chiede.
  if (!/^http:\/\/(127\.0\.0\.1|localhost)/.test(base)) {
    controllo('l\'indirizzo è in HTTPS (con certificato valido)', base.startsWith('https://') ? [] : ['l\'indirizzo non è https://']);
  }
  return esiti;
}

// ---------------------------------------------------------------------------------------------
// Avvio e arresto dell'API finta
// ---------------------------------------------------------------------------------------------

const pausa = (ms) => new Promise((ok) => setTimeout(ok, ms));

function portaLibera() {
  return new Promise((ok, no) => {
    const server = net.createServer();
    server.on('error', no);
    server.listen(0, '127.0.0.1', () => {
      const { port } = server.address();
      server.close(() => ok(port));
    });
  });
}

// Avvia avvia.mjs (lo stesso comando del servizio) su una porta libera, con la specifica di api/specifica/
// oppure con un'altra se serve (solo per --difetti).
async function avviaFinta(fileSpecifica) {
  const porta = await portaLibera();
  const ambiente = { ...process.env, PORT: String(porta), HOST: '127.0.0.1' };
  delete ambiente.SPECIFICA;
  if (fileSpecifica) ambiente.SPECIFICA = fileSpecifica;
  const figlio = spawn(process.execPath, [path.join(qui, 'avvia.mjs')], { env: ambiente, stdio: ['ignore', 'pipe', 'pipe'] });
  let uscita = '';
  for (const flusso of [figlio.stdout, figlio.stderr]) flusso.on('data', (pezzo) => (uscita += pezzo));
  const base = `http://127.0.0.1:${porta}`;
  const limite = Date.now() + 60_000;
  for (;;) {
    try {
      await fetch(base + '/', { signal: AbortSignal.timeout(2_000) });
      break;
    } catch {
      if (figlio.exitCode !== null || Date.now() > limite) throw new Error(`l'API finta non parte:\n${uscita}`);
      await pausa(300);
    }
  }
  return { base, ferma: () => fermaFiglio(figlio) };
}

// Su Windows kill() non arriva a Prism (figlio di avvia.mjs): si chiude tutto l'albero dei processi.
function fermaFiglio(figlio) {
  if (process.platform === 'win32') {
    try {
      execFileSync('taskkill', ['/pid', String(figlio.pid), '/T', '/F'], { stdio: 'ignore' });
    } catch {
      // Già chiuso.
    }
  } else {
    figlio.kill('SIGTERM');
  }
}

// Un servizio appena creato (o addormentato, sul livello gratuito) può metterci un minuto a svegliarsi.
async function aspettaIndirizzo(base) {
  const limite = Date.now() + 180_000;
  let avvisato = false;
  for (;;) {
    try {
      await fetch(base + '/api/io', { headers: INTESTAZIONI, signal: AbortSignal.timeout(30_000) });
      return;
    } catch (errore) {
      if (Date.now() > limite) throw new Error(`${base} non risponde: ${errore.message}`);
      if (!avvisato) {
        console.log(`Non risponde ancora (${errore.cause?.code ?? errore.message}): aspetto fino a tre minuti che si svegli…\n`);
        avvisato = true;
      }
      await pausa(3_000);
    }
  }
}

// ---------------------------------------------------------------------------------------------
// I difetti da rimettere (solo con --difetti). Ognuno cambia una copia della specifica; la prova
// continua a confrontarsi con quella vera, quindi deve fallire.
// ---------------------------------------------------------------------------------------------

const DIFETTI = [
  ['manca valido_fino_al nel contratto', (s) => delete s.definitions.Contratto.properties.valido_fino_al],
  ['manca iva_eur nel contratto', (s) => delete s.definitions.Contratto.properties.iva_eur],
  ['manca totale_con_iva_eur nel contratto', (s) => delete s.definitions.Contratto.properties.totale_con_iva_eur],
  ['manca percentuale nelle voci del listino', (s) => delete s.definitions.VoceListino.properties.percentuale],
  ['manca aliquota_iva nei parametri dell\'edizione', (s) => delete s.definitions.Listino.properties.parametri_edizione.properties.aliquota_iva],
  ['valido_fino_al diventa un intero', (s) => (s.definitions.Contratto.properties.valido_fino_al = { type: 'integer' })],
  ['il commento dell\'approvazione non è più obbligatorio', (s) => (s.definitions.EsitoApprovazione.required = ['esito'])],
  ['la firma non dichiara più il 409', (s) => delete s.paths['/api/contratti/{id_contratto}/firma'].post.responses['409']],
  ['X-Utente-Email non è più obbligatoria', (s) => (s.parameters.UtenteEmail.required = false)],
  ['manca approvato_da nel contratto', (s) => delete s.definitions.Contratto.properties.approvato_da],
  ['commento_approvazione diventa un intero', (s) => (s.definitions.Contratto.properties.commento_approvazione = { type: 'integer' })],
  ['sparisce un\'operazione (elencoAnomalie)', (s) => delete s.paths['/api/anomalie'].get],
];

// ---------------------------------------------------------------------------------------------

function stampa(esiti) {
  for (const esito of esiti) {
    console.log(`  ${esito.ok ? 'ok' : 'KO'}  ${esito.nome}`);
    for (const riga of esito.ok ? [] : esito.dettaglio) console.log(`        ${riga}`);
  }
  const passati = esiti.filter((e) => e.ok).length;
  console.log(`\n${passati} controlli su ${esiti.length} passano.`);
  return passati === esiti.length;
}

const argomento = process.argv[2];

if (argomento === '--difetti') {
  const cartella = mkdtempSync(path.join(os.tmpdir(), 'finta-difetti-'));
  const istanze = [];
  try {
    console.log('Prima la prova sulla specifica vera: deve essere verde.');
    const normale = await avviaFinta();
    istanze.push(normale);
    const esitiNormali = await eseguiProve(normale.base);
    const verde = stampa(esitiNormali);
    normale.ferma();
    if (!verde) {
      console.error('\nLa prova non è verde: inutile rimettere i difetti.');
      process.exit(1);
    }

    console.log('\nOra rimetto un difetto alla volta: la prova deve fallire ogni volta.\n');
    let nonRilevati = 0;
    for (const [indice, [nome, rovina]] of DIFETTI.entries()) {
      const copia = structuredClone(specifica);
      rovina(copia);
      const file = path.join(cartella, `difetto-${indice + 1}.json`);
      writeFileSync(file, JSON.stringify(copia));
      const istanza = await avviaFinta(file);
      istanze.push(istanza);
      const esiti = await eseguiProve(istanza.base);
      istanza.ferma();
      const falliti = esiti.filter((e) => !e.ok);
      if (falliti.length === 0) {
        nonRilevati++;
        console.log(`  NON RILEVATO  ${nome}`);
      } else {
        console.log(`  rilevato (${falliti.length})  ${nome}\n        → ${falliti[0].nome}`);
      }
    }
    console.log(nonRilevati === 0 ? `\nTutti i ${DIFETTI.length} difetti sono stati rilevati.` : `\n${nonRilevati} difetti NON rilevati: la prova non basta.`);
    process.exitCode = nonRilevati === 0 ? 0 : 1;
  } finally {
    istanze.forEach((istanza) => istanza.ferma());
    rmSync(cartella, { recursive: true, force: true });
  }
} else if (argomento) {
  const base = argomento.replace(/\/+$/, '');
  console.log(`Provo ${base}\n`);
  await aspettaIndirizzo(base);
  process.exitCode = stampa(await eseguiProve(base)) ? 0 : 1;
} else {
  const finta = await avviaFinta();
  try {
    console.log(`Provo l'API finta avviata da avvia.mjs su ${finta.base}\n`);
    process.exitCode = stampa(await eseguiProve(finta.base)) ? 0 : 1;
  } finally {
    finta.ferma();
  }
}
