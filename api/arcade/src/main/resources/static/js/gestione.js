// La pagina Gestione: listino, utenti, contratti (IVA e disdetta), indirizzi dei messaggi e date dell'edizione. Chi
// può fare cosa lo decide il server (/web/gestione/** e le operazioni dell'API); qui si nasconde solo quello che il
// ruolo non può usare. Nessun dato è scritto nella pagina: arriva tutto dalle chiamate.
import { chiama, esci, messaggioDi, PAGINA_DI_ACCESSO } from './api.js';

const RUOLI = ['amministratore', 'commerciale', 'staff', 'espositore'];
const FIRMATI = new Set(['firmato', 'acconto pagato', 'saldato']);
const elemento = (id) => document.getElementById(id);

let io = null; // chi è entrato
let espositori = []; // { id_espositore, ragione_sociale }
let contratti = [];

function crea(tag, testo, classe) {
  const nodo = document.createElement(tag);
  if (testo !== undefined && testo !== null) nodo.textContent = testo;
  if (classe) nodo.className = classe;
  return nodo;
}

function pulsante(testo, azione, secondario = true) {
  const b = crea('button', testo, secondario ? 'btn sec' : 'btn');
  b.type = 'button';
  b.addEventListener('click', async () => {
    b.disabled = true;
    try {
      await azione();
    } finally {
      b.disabled = false;
    }
  });
  return b;
}

const euro = (n) => `${Number(n).toLocaleString('it-IT', { minimumFractionDigits: 2, maximumFractionDigits: 2 })} €`;
const dataIt = (iso) => (iso ? iso.split('-').reverse().join('/') : '—');
const oggi = () => new Intl.DateTimeFormat('sv-SE', { timeZone: 'Europe/Rome' }).format(new Date());

function segnala(testo) {
  elemento('esito').hidden = true;
  elemento('avviso').textContent = testo ?? '';
  elemento('avviso').hidden = !testo;
  if (testo) elemento('avviso').scrollIntoView({ block: 'nearest' });
}

function conferma(testo) {
  segnala();
  elemento('esito').textContent = testo;
  elemento('esito').hidden = false;
  elemento('esito').scrollIntoView({ block: 'nearest' });
}

/** Chiama; se la sessione è finita torna all'accesso, se va male mostra il motivo e restituisce null. */
async function chiedi(percorso, opzioni) {
  const risposta = await chiama(percorso, opzioni);
  if (risposta.stato === 401) {
    location.replace(PAGINA_DI_ACCESSO);
    return null;
  }
  if (risposta.stato >= 200 && risposta.stato < 300) return risposta.corpo ?? {};
  segnala(messaggioDi(risposta));
  return null;
}

const conJson = (method, corpo) => ({ method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(corpo) });

// ------------------------------------------------------------------ listino

async function scaricaListino() {
  segnala();
  const edizione = elemento('listino-da').value;
  let risposta;
  try {
    risposta = await fetch(`/web/gestione/listino/${encodeURIComponent(edizione)}`, { credentials: 'same-origin', cache: 'no-store' });
  } catch {
    return segnala('Non riesco a contattare il server. Controlla la rete e riprova.');
  }
  if (risposta.status === 401) return location.replace(PAGINA_DI_ACCESSO);
  if (!risposta.ok) {
    const corpo = await risposta.json().catch(() => null);
    return segnala(messaggioDi({ stato: risposta.status, corpo }));
  }
  const collegamento = crea('a');
  collegamento.href = URL.createObjectURL(await risposta.blob());
  collegamento.download = `listino-${edizione}.csv`;
  document.body.append(collegamento);
  collegamento.click();
  collegamento.remove();
  setTimeout(() => URL.revokeObjectURL(collegamento.href), 1000);
  conferma(`Scaricato il listino del ${edizione}.`);
}

async function caricaListino(evento) {
  evento.preventDefault();
  const modulo = evento.currentTarget;
  const edizione = modulo.edizione.value;
  const file = modulo.file.files[0];
  if (!file) return;
  if (!confirm(`Il listino del ${edizione} viene sostituito con quello di «${file.name}». Continuo?`)) return;
  segnala();
  const esito = await chiedi(`/web/gestione/listino/${encodeURIComponent(edizione)}`,
    { method: 'POST', headers: { 'Content-Type': 'text/csv' }, body: file });
  if (esito) {
    modulo.file.value = '';
    conferma(`Listino ${edizione} caricato: ${esito.voci} voci.`);
  }
}

// ------------------------------------------------------------------ utenti

function opzioniEspositori(select, scelto) {
  select.replaceChildren(new Option('—', ''),
    ...espositori.map((e) => new Option(`${e.id_espositore} · ${e.ragione_sociale}`, e.id_espositore)));
  select.value = scelto ?? '';
}

function rigaUtente(utente) {
  const riga = crea('tr', undefined, utente.attivo ? undefined : 'spento');
  const chi = crea('td', utente.nome);
  chi.append(crea('span', utente.email, 'note'));

  const ruolo = crea('select');
  ruolo.setAttribute('aria-label', `Ruolo di ${utente.nome}`);
  ruolo.replaceChildren(...RUOLI.map((r) => new Option(r, r)));
  ruolo.value = utente.ruolo;
  const espositore = crea('select');
  espositore.setAttribute('aria-label', `Espositore di ${utente.nome}`);
  opzioniEspositori(espositore, utente.id_espositore);
  espositore.hidden = utente.ruolo !== 'espositore';
  ruolo.addEventListener('change', () => { espositore.hidden = ruolo.value !== 'espositore'; });
  const celleRuolo = crea('td');
  const nelRuolo = crea('div', undefined, 'azioni');
  nelRuolo.append(ruolo, espositore);
  celleRuolo.append(nelRuolo);

  const stato = crea('td', utente.attivo ? 'attivo' : 'disattivato');
  if (utente.deve_cambiare_password && utente.ha_password) stato.append(crea('span', 'password temporanea', 'note'));

  const azioni = crea('td');
  const gruppo = crea('div', undefined, 'azioni');
  const mio = utente.email === io.email;
  gruppo.append(pulsante('Salva ruolo', async () => {
    const corpo = { ruolo: ruolo.value };
    if (ruolo.value === 'espositore') corpo.id_espositore = espositore.value;
    const esito = await chiedi(`/web/gestione/utenti/${utente.id}`, conJson('PATCH', corpo));
    if (!esito) return;
    await mostraUtenti();
    conferma(esito.password_temporanea
      ? `Ruolo salvato. Password temporanea di ${esito.email}: ${esito.password_temporanea}\nSi vede solo adesso.`
      : `Ruolo di ${esito.email} salvato.`);
  }));
  if (!mio) {
    gruppo.append(pulsante(utente.attivo ? 'Disattiva' : 'Riattiva', async () => {
      const esito = await chiedi(`/web/gestione/utenti/${utente.id}`, conJson('PATCH', { attivo: !utente.attivo }));
      if (!esito) return;
      await mostraUtenti();
      conferma(`${esito.email}: ${esito.attivo ? 'riattivato' : 'disattivato'}.`);
    }), pulsante('Nuova password', async () => {
      if (!confirm(`La password attuale di ${utente.email} smette di funzionare. Continuo?`)) return;
      const esito = await chiedi(`/web/gestione/utenti/${utente.id}/password`, conJson('POST', {}));
      if (!esito) return;
      await mostraUtenti();
      conferma(`Password temporanea di ${utente.email}: ${esito.password_temporanea}\nSi vede solo adesso.`);
    }));
  }
  azioni.append(gruppo);
  riga.append(chi, celleRuolo, stato, azioni);
  return riga;
}

async function mostraUtenti() {
  if (espositori.length === 0) {
    const letti = await chiedi('/api/espositori');
    if (!letti) return;
    espositori = letti;
    opzioniEspositori(elemento('modulo-utente').espositore);
  }
  const utenti = await chiedi('/web/gestione/utenti');
  if (utenti) elemento('elenco-utenti').replaceChildren(...utenti.map(rigaUtente));
}

async function aggiungiUtente(evento) {
  evento.preventDefault();
  const modulo = evento.currentTarget;
  const corpo = { nome: modulo.nome.value, email: modulo.email.value, ruolo: modulo.ruolo.value };
  if (corpo.ruolo === 'espositore') corpo.id_espositore = modulo.espositore.value;
  segnala();
  const esito = await chiedi('/web/gestione/utenti', conJson('POST', corpo));
  if (!esito) return;
  modulo.reset();
  elemento('campo-espositore').hidden = true;
  await mostraUtenti();
  conferma(`Aggiunto ${esito.email}. Password temporanea: ${esito.password_temporanea}\nSi vede solo adesso: al primo accesso la cambia.`);
}

// ------------------------------------------------------------------ contratti

function rigaContratto(c) {
  const riga = crea('tr');
  const quale = crea('td', c.id_contratto);
  quale.append(crea('span', `${c.codice_stand} · ${c.espositore?.ragione_sociale ?? c.id_espositore ?? '—'}`, 'note'));

  const iva = crea('input');
  iva.type = 'number';
  iva.min = '0';
  iva.max = '100';
  iva.step = '0.01';
  iva.value = Math.round(c.aliquota_iva * 10000) / 100;
  iva.setAttribute('aria-label', `Aliquota IVA di ${c.id_contratto}, in percentuale`);
  const celleIva = crea('td');
  const nellIva = crea('div', undefined, 'azioni');
  if (c.stato === 'annullato') {
    nellIva.append(crea('span', `${iva.value}%`));
  } else {
    const salva = async (aliquota) => {
      const esito = await chiedi(`/web/gestione/contratti/${c.id_contratto}/iva`, conJson('PATCH', { aliquota_iva: aliquota }));
      if (!esito) return;
      await mostraContratti();
      conferma(`${c.id_contratto}: IVA al ${Math.round(esito.aliquota_iva * 10000) / 100}%, totale con IVA ${euro(esito.totale_con_iva_eur)}.`);
    };
    nellIva.append(iva,
      pulsante('Salva', () => {
        if (iva.value === '') return segnala('Scrivi l\'aliquota, oppure usa «Standard».');
        return salva(Math.round(Number(iva.value) * 100) / 10000);
      }),
      pulsante('Standard', () => salva(null)));
  }
  celleIva.append(nellIva);

  const disdetta = crea('td');
  if (c.stato === 'disdetto') {
    disdetta.append(crea('span', `il ${dataIt(c.disdetto_il)}`), crea('span', `dovuto ${euro(c.dovuto_disdetta_eur)}`, 'note'));
  } else if (FIRMATI.has(c.stato)) {
    const data = crea('input');
    data.type = 'date';
    data.value = oggi();
    data.max = oggi();
    data.setAttribute('aria-label', `Data della disdetta di ${c.id_contratto}`);
    const gruppo = crea('div', undefined, 'azioni');
    gruppo.append(data, pulsante('Disdici', async () => {
      if (!confirm(`Disdetta di ${c.id_contratto} (${c.codice_stand}) in data ${dataIt(data.value)}. Non si può annullare. Continuo?`)) return;
      const esito = await chiedi(`/web/gestione/contratti/${c.id_contratto}/disdetta`, conJson('POST', { data: data.value }));
      if (!esito) return;
      await mostraContratti();
      conferma([
        `${c.id_contratto} disdetto: ${esito.solo_acconto ? 'si trattiene l\'acconto' : 'è dovuto tutto l\'imponibile'}.`,
        `Dovuto ${euro(esito.dovuto_eur)}, già pagato ${euro(esito.pagato_eur)}.`,
        `Da incassare ${euro(esito.da_incassare_eur)}, da rimborsare ${euro(esito.da_rimborsare_eur)}.`,
      ].join('\n'));
    }));
    disdetta.append(gruppo);
  } else {
    disdetta.append(crea('span', '—'));
  }

  riga.append(quale, crea('td', c.stato), crea('td', euro(c.imponibile_eur), 'destra'), celleIva,
    crea('td', euro(c.totale_con_iva_eur), 'destra'), disdetta);
  return riga;
}

function filtraContratti() {
  const cerca = elemento('contratti-cerca').value.trim().toLowerCase();
  const scelti = contratti.filter((c) => !cerca
    || `${c.id_contratto} ${c.codice_stand} ${c.espositore?.ragione_sociale ?? ''}`.toLowerCase().includes(cerca));
  if (scelti.length === 0) {
    const vuota = crea('tr');
    const cella = crea('td', contratti.length === 0 ? 'Nessun contratto in questa edizione.' : 'Nessun contratto con questo testo.');
    cella.colSpan = 6;
    vuota.append(cella);
    return elemento('elenco-contratti').replaceChildren(vuota);
  }
  elemento('elenco-contratti').replaceChildren(...scelti.map(rigaContratto));
}

async function mostraContratti() {
  const letti = await chiedi(`/api/contratti?edizione=${encodeURIComponent(elemento('contratti-edizione').value)}`);
  if (!letti) return;
  contratti = letti;
  filtraContratti();
}

// ------------------------------------------------------------------ indirizzi

function scriviIndirizzi(destinatari) {
  const modulo = elemento('modulo-indirizzi');
  for (const nome of ['amministrazione', 'ufficio_commerciale', 'direttore_commerciale']) {
    modulo.elements[nome].value = destinatari[nome] ?? '';
  }
}

async function mostraIndirizzi() {
  const destinatari = await chiedi('/web/gestione/destinatari');
  if (destinatari) scriviIndirizzi(destinatari);
}

async function salvaIndirizzi(evento) {
  evento.preventDefault();
  const corpo = Object.fromEntries(new FormData(evento.currentTarget));
  segnala();
  const esito = await chiedi('/web/gestione/destinatari', conJson('PUT', corpo));
  if (!esito) return;
  scriviIndirizzi(esito);
  conferma('Indirizzi salvati.');
}

// ------------------------------------------------------------------ date

function campo(etichetta, tipo, valore) {
  const label = crea('label', etichetta);
  const input = crea('input');
  input.type = tipo;
  if (tipo === 'checkbox') {
    input.checked = valore;
    label.classList.add('spunta');
    label.prepend(input);
  } else {
    input.value = valore;
    label.append(input);
  }
  return [label, input];
}

function riquadroEdizione(e) {
  const riquadro = crea('div', undefined, 'edizione');
  const campi = crea('div', undefined, 'riga-campi');
  const [etichettaPrimo, primo] = campo('Primo giorno', 'date', e.primo_giorno);
  const [etichettaUltimo, ultimo] = campo('Ultimo giorno', 'date', e.ultimo_giorno);
  const [etichettaConfermate, confermate] = campo('Date confermate', 'checkbox', e.date_confermate);
  campi.append(etichettaPrimo, etichettaUltimo, etichettaConfermate, pulsante('Salva', async () => {
    if (!confirm(`Salvo le date del ${e.anno}? Cambiano la fine delle vendite e le scadenze dei saldi non pagati.`)) return;
    segnala();
    const esito = await chiedi(`/web/gestione/edizioni/${e.anno}`,
      conJson('PUT', { primo_giorno: primo.value, ultimo_giorno: ultimo.value, date_confermate: confermate.checked }));
    if (!esito) return;
    await mostraDate();
    conferma(`Date del ${e.anno} salvate. Le vendite chiudono il ${dataIt(esito.data_limite_vendite)}.`);
  }, false));
  riquadro.append(crea('h2', String(e.anno)), campi,
    crea('p', `Fine delle vendite: ${dataIt(e.data_limite_vendite)} · prelazione fino al ${dataIt(e.scadenza_prelazione)}`, 'note'));
  return riquadro;
}

async function mostraDate() {
  const edizioni = await chiedi('/web/gestione/edizioni');
  if (edizioni) elemento('elenco-edizioni').replaceChildren(...edizioni.map(riquadroEdizione));
}

// ------------------------------------------------------------------ sezioni e avvio

const APRI = { listino: () => {}, utenti: mostraUtenti, contratti: mostraContratti, indirizzi: mostraIndirizzi, date: mostraDate };

async function apri(nome) {
  segnala();
  for (const scheda of document.querySelectorAll('.scheda')) {
    const questa = scheda.dataset.sezione === nome;
    elemento(scheda.dataset.sezione).hidden = !questa;
    if (questa) scheda.setAttribute('aria-current', 'page');
    else scheda.removeAttribute('aria-current');
  }
  await APRI[nome]();
}

async function avvia() {
  const sessione = await chiama('/web/sessione');
  elemento('attesa').hidden = true;
  if (sessione.stato === 401 || sessione.corpo?.deve_cambiare_password) return location.replace(PAGINA_DI_ACCESSO);
  if (sessione.stato !== 200) return segnala(messaggioDi(sessione));
  io = sessione.corpo;
  elemento('nome').textContent = io.nome;
  elemento('chi').hidden = false;
  if (io.ruolo !== 'amministratore' && io.ruolo !== 'commerciale') {
    return segnala('Questa pagina è per amministratori e commerciali.');
  }
  if (io.ruolo !== 'amministratore') {
    for (const scheda of document.querySelectorAll('[data-solo-amministratore]')) scheda.remove();
  }
  const anno = Number(oggi().slice(0, 4));
  elemento('listino-da').value = anno;
  elemento('modulo-listino').edizione.value = anno + 1;
  elemento('contratti-edizione').value = anno;
  elemento('schede').hidden = false;
  await apri('listino');
}

const moduloUtente = elemento('modulo-utente');
// «commerciale» è la scelta anche dopo ogni reset del modulo: un amministratore si crea solo scegliendolo.
moduloUtente.ruolo.replaceChildren(...RUOLI.map((r) => new Option(r, r, r === 'commerciale', r === 'commerciale')));
moduloUtente.ruolo.addEventListener('change', () => { elemento('campo-espositore').hidden = moduloUtente.ruolo.value !== 'espositore'; });
moduloUtente.addEventListener('submit', aggiungiUtente);
for (const scheda of document.querySelectorAll('.scheda')) scheda.addEventListener('click', () => apri(scheda.dataset.sezione));
elemento('listino-scarica').addEventListener('click', scaricaListino);
elemento('modulo-listino').addEventListener('submit', caricaListino);
elemento('contratti-edizione').addEventListener('change', mostraContratti);
elemento('contratti-cerca').addEventListener('input', filtraContratti);
elemento('modulo-indirizzi').addEventListener('submit', salvaIndirizzi);
elemento('esci').addEventListener('click', esci);
avvia();
