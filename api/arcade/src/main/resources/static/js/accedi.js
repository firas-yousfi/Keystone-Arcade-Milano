// L'accesso di staff ed espositori: email e password, il cambio della password temporanea, poi la pagina del ruolo.
import { chiama, esci, messaggioDi, PAGINE_DEL_RUOLO } from './api.js';

const avviso = document.getElementById('avviso');
const riquadri = ['entra', 'cambia', 'senza-pagina'].map((id) => document.getElementById(id));

function mostra(id) {
  for (const riquadro of riquadri) riquadro.hidden = riquadro.id !== id;
  document.querySelector(`#${id} input`)?.focus();
}

function segnala(testo) {
  avviso.textContent = testo ?? '';
  avviso.hidden = !testo;
}

function prosegui(sessione) {
  segnala();
  if (sessione.deve_cambiare_password) return mostra('cambia');
  const pagina = PAGINE_DEL_RUOLO[sessione.ruolo];
  if (pagina) return location.replace(pagina);
  mostra('senza-pagina');
}

/** Chiede chi è entrato. Serve anche a far nascere il cookie XSRF-TOKEN, che il login richiede. */
async function controllaSessione() {
  const risposta = await chiama('/web/sessione');
  if (risposta.stato === 200) return prosegui(risposta.corpo);
  mostra('entra');
  if (risposta.stato !== 401) segnala(messaggioDi(risposta));
}

async function invia(modulo, richiesta) {
  const pulsante = modulo.querySelector('[type=submit]');
  pulsante.disabled = true;
  segnala();
  try {
    return await richiesta();
  } finally {
    pulsante.disabled = false;
  }
}

document.getElementById('modulo-entra').addEventListener('submit', async (evento) => {
  evento.preventDefault();
  const modulo = evento.currentTarget;
  const dati = new URLSearchParams({ email: modulo.email.value.trim(), password: modulo.password.value });
  const risposta = await invia(modulo, () => chiama('/web/login', {
    method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body: dati.toString(),
  }));
  if (risposta.stato === 200) {
    modulo.reset();
    return prosegui(risposta.corpo);
  }
  modulo.password.value = '';
  modulo.password.focus();
  segnala(messaggioDi(risposta));
});

document.getElementById('modulo-cambia').addEventListener('submit', async (evento) => {
  evento.preventDefault();
  const modulo = evento.currentTarget;
  if (modulo.nuova.value !== modulo.ripetuta.value) return segnala('Le due password nuove sono diverse.');
  const risposta = await invia(modulo, () => chiama('/web/password', {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ password_attuale: modulo.attuale.value, password_nuova: modulo.nuova.value }),
  }));
  if (risposta.stato === 204) {
    modulo.reset();
    return controllaSessione();
  }
  if (risposta.stato === 401) mostra('entra');
  segnala(messaggioDi(risposta));
});

for (const pulsante of document.querySelectorAll('[data-esci]')) pulsante.addEventListener('click', esci);

controllaSessione();
