package it.keystone.arcade;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Un browser finto per le prove del login web. MockMvc non tiene i cookie né la sessione fra una richiesta e l'altra:
 * questa classe lo fa al posto suo, come farebbe una pagina.
 *
 * <ul>
 * <li>La sessione del server (l'oggetto {@link MockHttpSession}) e un cookie {@code ARCADE_SESSIONE} con lo stesso
 * identificatore: la sessione serve a MockMvc, il cookie serve al controllo della CSRF, che guarda il cookie.</li>
 * <li>Il cookie {@code XSRF-TOKEN} che il server scrive, rimandato nell'intestazione {@code X-XSRF-TOKEN} come
 * farebbe il JavaScript della pagina.</li>
 * </ul>
 */
final class SessioneWeb {

	static final String COOKIE_SESSIONE = "ARCADE_SESSIONE";
	static final String COOKIE_CSRF = "XSRF-TOKEN";

	private final MockMvc mvc;
	private final Map<String, Cookie> cookie = new LinkedHashMap<>();
	private MockHttpSession sessione;

	SessioneWeb(MockMvc mvc) {
		this.mvc = mvc;
	}

	/** Come la pagina: prima chiede chi è (e riceve il cookie del token CSRF), poi manda email e password. */
	MvcResult accedi(String email, String password) throws Exception {
		get("/web/sessione");
		return postModulo("/web/login", "email", email, "password", password);
	}

	MvcResult get(String indirizzo) throws Exception {
		return esegui(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(indirizzo), true);
	}

	/** Una GET all'API, controllata contro la specifica. */
	String chiama(String indirizzo, int statoAtteso) throws Exception {
		return ProvaBase.controlla(get(indirizzo), "GET", indirizzo, statoAtteso);
	}

	MvcResult postJson(String indirizzo, String json) throws Exception {
		return esegui(post(indirizzo).contentType(MediaType.APPLICATION_JSON).content(json), true);
	}

	/** Come {@link #postJson} ma senza il token CSRF: una richiesta fatta da un'altra pagina. */
	MvcResult postJsonSenzaToken(String indirizzo, String json) throws Exception {
		return esegui(post(indirizzo).contentType(MediaType.APPLICATION_JSON).content(json), false);
	}

	MvcResult postModulo(String indirizzo, String... coppie) throws Exception {
		MockHttpServletRequestBuilder richiesta = post(indirizzo).contentType(MediaType.APPLICATION_FORM_URLENCODED);
		for (int i = 0; i < coppie.length; i += 2) {
			richiesta.param(coppie[i], coppie[i + 1]);
		}
		return esegui(richiesta, true);
	}

	MvcResult postModuloSenzaToken(String indirizzo, String... coppie) throws Exception {
		MockHttpServletRequestBuilder richiesta = post(indirizzo).contentType(MediaType.APPLICATION_FORM_URLENCODED);
		for (int i = 0; i < coppie.length; i += 2) {
			richiesta.param(coppie[i], coppie[i + 1]);
		}
		return esegui(richiesta, false);
	}

	/** Una richiesta qualsiasi (metodo a scelta) con la sessione e il token CSRF. */
	MvcResult esegui(MockHttpServletRequestBuilder richiesta) throws Exception {
		return esegui(richiesta, true);
	}

	/** Parte con una sessione già esistente, per provare la protezione dal furto di sessione. */
	void usaSessione(MockHttpSession esistente) {
		this.sessione = esistente;
	}

	String idSessione() {
		return sessione == null ? null : sessione.getId();
	}

	boolean haUnaSessione() {
		return sessione != null;
	}

	private MvcResult esegui(MockHttpServletRequestBuilder richiesta, boolean conToken) throws Exception {
		if (sessione != null) {
			richiesta.session(sessione);
			richiesta.cookie(new Cookie(COOKIE_SESSIONE, sessione.getId()));
			// In un browser vero il cookie c'è e il server lo riconosce; il mock deve saperlo, altrimenti Spring Security
			// pensa che l'identificatore richiesto non sia valido e non lo cambia al login.
			final String idDellaSessione = sessione.getId();
			richiesta.with(r -> {
				r.setRequestedSessionId(idDellaSessione);
				return r;
			});
		}
		Cookie csrf = cookie.get(COOKIE_CSRF);
		if (csrf != null) {
			richiesta.cookie(csrf);
			if (conToken) {
				richiesta.header("X-XSRF-TOKEN", csrf.getValue());
			}
		}
		MvcResult esito = mvc.perform(richiesta).andReturn();
		assimila(esito);
		return esito;
	}

	/** Quello che farebbe il browser: tiene i cookie nuovi, butta quelli scaduti, segue la sessione. */
	private void assimila(MvcResult esito) {
		for (Cookie c : esito.getResponse().getCookies()) {
			if (c.getMaxAge() == 0) {
				cookie.remove(c.getName());
			} else {
				cookie.put(c.getName(), c);
			}
		}
		HttpSession usata = esito.getRequest().getSession(false);
		this.sessione = (usata instanceof MockHttpSession mock) ? mock : null;
	}
}
