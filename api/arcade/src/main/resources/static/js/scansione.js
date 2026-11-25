// La pagina di scansione: il personale dello stand inquadra il QR del biglietto del visitatore, o ne digita il codice, e
// la visita si registra con POST /api/visite. L'ora è quella del server: da qui non ne parte nessuna. Sul telefono resta
// solo il codice dello stand; il codice del biglietto si manda e si dimentica.
import { chiama, messaggioDi } from './api.js';

// La forma dei codici 2026 è un'ASSUNZIONE: nel 2024 e nel 2025 sono tutti T e 8 cifre. Se il cliente ne dà un'altra si
// cambia solo questa riga. Serve a non mandare al server un QR qualsiasi, che l'API salverebbe com'è.
const FORMA_BIGLIETTO = /^T\d{6,12}$/;
const FORMA_STAND = /^(P\d)-?([A-Z]\d{2})$/;

const MEMORIA = 'arcade-stand';
const ATTESA_SERVER_MS = 10000;
const PAUSA_LETTURE_MS = 150;
const LATO_IMMAGINE = 640;

const elemento = (id) => document.getElementById(id);
const video = elemento('video');
const tela = document.createElement('canvas');
const disegno = tela.getContext('2d', { willReadFrequently: true });

let stand = null;
let flusso = null;
let lettura = null;
let invioInCorso = false;

const pulisci = (testo) => testo.replace(/\s+/g, '').toUpperCase();

function segnala(testo) {
  elemento('avviso').textContent = testo ?? '';
  elemento('avviso').hidden = !testo;
}

// ---- Lo stand

/** Il codice scritto come nel database, con il trattino; null se non ha la forma di un codice di stand. */
function codiceStand(testo) {
  const parti = FORMA_STAND.exec(pulisci(testo ?? ''));
  return parti ? `${parti[1]}-${parti[2]}` : null;
}

// Con la memoria del browser bloccata (navigazione privata) la pagina funziona lo stesso: richiede lo stand ogni volta.
function ricorda(codice) {
  try {
    if (codice) localStorage.setItem(MEMORIA, codice);
    else localStorage.removeItem(MEMORIA);
  } catch { /* niente memoria */ }
}

function ricordato() {
  try {
    return codiceStand(localStorage.getItem(MEMORIA));
  } catch {
    return null;
  }
}

function usaStand(codice) {
  stand = codice;
  elemento('stand').textContent = codice;
  elemento('scelta').hidden = true;
  elemento('registra').hidden = false;
}

function chiediStand(motivo) {
  spegni();
  nascondiEsito();
  stand = null;
  segnala(motivo);
  elemento('registra').hidden = true;
  elemento('scelta').hidden = false;
  elemento('modulo-stand').reset();
  elemento('modulo-stand').stand.focus();
}

/** Lo stand non vale più: si dimentica e si toglie dall'indirizzo, così un aggiornamento della pagina non lo riprende. */
function lasciaStand(motivo) {
  ricorda(null);
  history.replaceState(null, '', location.pathname);
  chiediStand(motivo);
}

// ---- La visita

function leggiTokenCsrf() {
  const voce = document.cookie.split('; ').find((c) => c.startsWith('XSRF-TOKEN='));
  return voce ? decodeURIComponent(voce.slice('XSRF-TOKEN='.length)) : null;
}

/** Manda la visita. Non usa chiama() di api.js perché serve anche l'intestazione Date, cioè l'ora del server. */
async function mandaVisita(codiceDelloStand, codiceBiglietto) {
  const intestazioni = { Accept: 'application/json', 'Content-Type': 'application/json' };
  const token = leggiTokenCsrf();
  if (token) intestazioni['X-XSRF-TOKEN'] = token;
  const interruttore = new AbortController();
  const sveglia = setTimeout(() => interruttore.abort(), ATTESA_SERVER_MS);
  try {
    const risposta = await fetch('/api/visite', {
      method: 'POST', headers: intestazioni, credentials: 'same-origin', cache: 'no-store', signal: interruttore.signal,
      body: JSON.stringify({ codice_stand: codiceDelloStand, codice_biglietto: codiceBiglietto, scansionato_da: 'stand' }),
    });
    const corpo = await risposta.json().catch(() => null);
    return { stato: risposta.status, corpo, data: risposta.headers.get('Date') };
  } catch {
    return { stato: 0, corpo: null, data: null };
  } finally {
    clearTimeout(sveglia);
  }
}

/** «, alle 15:42 (ora del server)», dall'intestazione Date della risposta. Vuoto se manca: mai l'ora del telefono. */
function oraDelServer(intestazione) {
  const istante = new Date(intestazione ?? NaN);
  if (Number.isNaN(istante.getTime())) return '';
  const ora = new Intl.DateTimeFormat('it-IT', { timeZone: 'Europe/Rome', hour: '2-digit', minute: '2-digit' }).format(istante);
  return `, alle ${ora} (ora del server)`;
}

function mostraEsito(classe, titolo, testo) {
  elemento('esito').className = `esito ${classe}`;
  elemento('esito-titolo').textContent = titolo;
  elemento('esito-testo').textContent = testo;
  elemento('esito').hidden = false;
  elemento('esito').focus();
}

function nascondiEsito() {
  elemento('esito').hidden = true;
}

async function registra(biglietto) {
  if (invioInCorso) return;
  // Lo stand si fissa adesso: se mentre il server risponde qualcuno lo cambia, l'esito parla ancora di questo.
  const standDellaVisita = stand;
  invioInCorso = true;
  fermaLettura();
  segnala();
  nascondiEsito();
  const pulsanti = [elemento('modulo-codice').querySelector('[type=submit]'), elemento('cambia-stand')];
  for (const pulsante of pulsanti) pulsante.disabled = true;
  try {
    let risposta = await mandaVisita(standDellaVisita, biglietto);
    // Sul telefono c'è anche una sessione aperta (per esempio del cruscotto) ma non il suo token CSRF: GET /web/sessione
    // lo fa nascere, e si riprova una volta sola. Il 403 arriva prima dell'operazione: niente è stato registrato.
    if (risposta.stato === 403) {
      await chiama('/web/sessione');
      risposta = await mandaVisita(standDellaVisita, biglietto);
    }
    racconta(risposta, standDellaVisita, biglietto);
  } finally {
    invioInCorso = false;
    for (const pulsante of pulsanti) pulsante.disabled = false;
  }
}

function racconta(risposta, codiceDelloStand, biglietto) {
  const { stato, data } = risposta;
  if (stato === 404) return lasciaStand(`Lo stand ${codiceDelloStand} non esiste: la visita non è registrata. Controlla il codice.`);
  if (stato === 201 || stato === 200) elemento('modulo-codice').reset();
  if (stato === 201) {
    return mostraEsito('registrata', 'Visita registrata', `Stand ${codiceDelloStand}, biglietto ${biglietto}${oraDelServer(data)}.`);
  }
  if (stato === 200) {
    return mostraEsito('ripetuta', 'Già registrata oggi',
      `Il biglietto ${biglietto} ha già una visita allo stand ${codiceDelloStand} oggi: non si conta due volte. Un Family ha un codice solo per tutto il gruppo.`);
  }
  if (stato === 0) {
    return mostraEsito('rifiutata', 'Il server non ha risposto',
      `La visita del biglietto ${biglietto} potrebbe non essere registrata. Controlla la rete e riprova: lo stesso biglietto non si conta due volte.`);
  }
  mostraEsito('rifiutata', 'Visita non registrata', `Biglietto ${biglietto}. ${messaggioDi(risposta)}`);
}

// ---- La fotocamera

/** Perché la fotocamera non parte, in parole semplici. I nomi degli errori sono quelli di getUserMedia. */
function perche(errore) {
  switch (errore.name) {
    case 'NotAllowedError':
    case 'SecurityError':
      return 'Il permesso della fotocamera è negato. Per darlo apri le impostazioni del browser per questo sito, consenti la fotocamera e ricarica la pagina.';
    case 'NotFoundError':
    case 'OverconstrainedError':
      return 'Su questo dispositivo non trovo una fotocamera.';
    case 'NotReadableError':
    case 'AbortError':
      return "La fotocamera non si apre: forse la sta usando un'altra applicazione. Chiudila e riprova.";
    default:
      return 'La fotocamera non parte su questo browser.';
  }
}

function senzaFotocamera(motivo) {
  spegni();
  segnala(`${motivo} Intanto puoi digitare il codice del biglietto.`);
  elemento('modulo-codice').codice.focus();
}

async function accendi() {
  segnala();
  nascondiEsito();
  // Fuori da https (o localhost) il browser non mette proprio a disposizione la fotocamera.
  if (!window.isSecureContext) return senzaFotocamera('La fotocamera funziona solo se la pagina è aperta in https.');
  if (!navigator.mediaDevices?.getUserMedia) return senzaFotocamera('Questo browser non dà la fotocamera alle pagine.');
  if (typeof window.jsQR !== 'function') return senzaFotocamera('La lettura dei QR non si è caricata: ricarica la pagina.');

  elemento('accendi').disabled = true;
  try {
    flusso = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' }, audio: false });
    // Mentre il browser chiedeva il permesso si può aver cambiato stand o lasciato la pagina.
    if (!stand || document.hidden) return spegni();
    for (const traccia of flusso.getTracks()) traccia.addEventListener('ended', spegni);
    video.srcObject = flusso;
    await video.play();
    elemento('inquadratura').hidden = false;
    elemento('spegni').hidden = false;
    elemento('accendi').hidden = true;
    avviaLettura();
  } catch (errore) {
    senzaFotocamera(perche(errore));
  } finally {
    elemento('accendi').disabled = false;
  }
}

function spegni() {
  fermaLettura();
  for (const traccia of flusso?.getTracks() ?? []) traccia.stop();
  flusso = null;
  video.srcObject = null;
  elemento('inquadratura').hidden = true;
  elemento('spegni').hidden = true;
  elemento('accendi').hidden = false;
}

function suggerisci(testo) {
  elemento('suggerimento').textContent = testo ?? '';
  elemento('suggerimento').hidden = !testo;
}

function avviaLettura() {
  fermaLettura();
  suggerisci('Inquadra il QR del biglietto.');
  lettura = setInterval(leggi, PAUSA_LETTURE_MS);
}

function fermaLettura() {
  clearInterval(lettura);
  lettura = null;
  suggerisci();
}

/** Guarda un fotogramma: se dentro c'è il QR di un biglietto registra la visita. */
function leggi() {
  if (video.readyState < HTMLMediaElement.HAVE_ENOUGH_DATA || !video.videoWidth) return;
  // L'immagine si rimpicciolisce: un QR si legge lo stesso e il telefono fa molto meno lavoro.
  const scala = Math.min(1, LATO_IMMAGINE / Math.max(video.videoWidth, video.videoHeight));
  tela.width = Math.round(video.videoWidth * scala);
  tela.height = Math.round(video.videoHeight * scala);
  disegno.drawImage(video, 0, 0, tela.width, tela.height);
  const immagine = disegno.getImageData(0, 0, tela.width, tela.height);
  const qr = window.jsQR(immagine.data, immagine.width, immagine.height, { inversionAttempts: 'dontInvert' });
  if (!qr?.data) return;
  const codice = pulisci(qr.data);
  // Il contenuto di un QR che non è un biglietto non si mostra e non si manda: può essere qualsiasi cosa.
  if (!FORMA_BIGLIETTO.test(codice)) return suggerisci('Questo QR non è di un biglietto. Inquadra il QR del biglietto.');
  registra(codice);
}

// ---- I pulsanti

elemento('modulo-stand').addEventListener('submit', (evento) => {
  evento.preventDefault();
  const codice = codiceStand(evento.currentTarget.stand.value);
  if (!codice) return segnala('Non è un codice di stand: servono padiglione, trattino, fila e numero.');
  segnala();
  ricorda(codice);
  usaStand(codice);
});

elemento('modulo-codice').addEventListener('submit', (evento) => {
  evento.preventDefault();
  const codice = pulisci(evento.currentTarget.codice.value);
  if (!FORMA_BIGLIETTO.test(codice)) {
    return segnala('Non è il codice di un biglietto: è una T seguita da numeri, come stampato sul biglietto.');
  }
  registra(codice);
});

elemento('prossimo').addEventListener('click', () => {
  nascondiEsito();
  elemento('modulo-codice').reset();
  if (flusso) avviaLettura();
  else elemento('modulo-codice').codice.focus();
});

elemento('accendi').addEventListener('click', accendi);
elemento('spegni').addEventListener('click', spegni);
elemento('cambia-stand').addEventListener('click', () => lasciaStand());
// Con la pagina nascosta (telefono bloccato, altra scheda) la fotocamera non resta accesa.
document.addEventListener('visibilitychange', () => { if (document.hidden) spegni(); });

// ---- L'avvio: lo stand dell'indirizzo, se no quello ricordato, se no si chiede.

const richiesto = new URLSearchParams(location.search).get('stand');
const iniziale = richiesto === null ? ricordato() : codiceStand(richiesto);
if (iniziale) usaStand(iniziale);
else chiediStand(richiesto ? "Il codice dello stand nell'indirizzo non è valido: scrivilo qui." : undefined);
