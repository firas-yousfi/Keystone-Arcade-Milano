// La parte comune alle pagine web: le chiamate all'API con la sessione e il token CSRF, come descritte in
// api/arcade/LEGGIMI.md («Il login web»). Nessun dato sta nelle pagine: arriva tutto da qui.

export const PAGINA_DI_ACCESSO = 'accedi.html';

// La pagina di ogni ruolo. Un ruolo che non c'è qui non ha ancora una pagina.
export const PAGINE_DEL_RUOLO = {
  espositore: 'portale.html', staff: 'cruscotto.html', amministratore: 'gestione.html', commerciale: 'gestione.html',
};

const SERVER_IRRAGGIUNGIBILE = 'Non riesco a contattare il server. Controlla la rete e riprova.';

function leggiCookie(nome) {
  const trovato = document.cookie.split('; ').find((voce) => voce.startsWith(`${nome}=`));
  return trovato ? decodeURIComponent(trovato.slice(nome.length + 1)) : null;
}

/** Chiama l'API. Restituisce lo stato HTTP e il corpo JSON (o null); stato 0 se il server non risponde. */
export async function chiama(percorso, { method = 'GET', headers = {}, body } = {}) {
  const intestazioni = { Accept: 'application/json', ...headers };
  const token = leggiCookie('XSRF-TOKEN');
  if (method !== 'GET' && token) intestazioni['X-XSRF-TOKEN'] = token;
  try {
    const risposta = await fetch(percorso, { method, headers: intestazioni, body, credentials: 'same-origin', cache: 'no-store' });
    const corpo = risposta.status === 204 ? null : await risposta.json().catch(() => null);
    return { stato: risposta.status, corpo };
  } catch {
    return { stato: 0, corpo: null };
  }
}

/** Il testo da mostrare per una risposta che non è andata a buon fine. */
export function messaggioDi({ stato, corpo }) {
  if (stato === 0) return SERVER_IRRAGGIUNGIBILE;
  return corpo?.errore ?? `Il server ha risposto con un errore (${stato}). Riprova.`;
}

export async function esci() {
  await chiama('/web/logout', { method: 'POST' });
  location.replace(PAGINA_DI_ACCESSO);
}
