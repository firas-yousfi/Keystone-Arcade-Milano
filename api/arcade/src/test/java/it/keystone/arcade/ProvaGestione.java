package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * La base delle prove della pagina «Gestione»: lo scenario di vendita più un amministratore e un commerciale che hanno
 * anche una password, ed entrano dal web.
 */
abstract class ProvaGestione extends ProvaVendita {

	/** Dà a questo utente la sua password di prova (senza obbligo di cambiarla) ed entra dal web. */
	SessioneWeb entra(String email) throws Exception {
		darePassword(email);
		return accedi(email);
	}

	void darePassword(String email) {
		fixture.esegui("UPDATE accesso.utente SET password_hash = ?, deve_cambiare_password = false WHERE email = ?",
				"{bcrypt}" + new BCryptPasswordEncoder(4).encode(FixtureDatabase.passwordDi(email)), email);
	}

	static MvcResult inviaPost(SessioneWeb sessione, String indirizzo, String json) throws Exception {
		return sessione.postJson(indirizzo, json);
	}

	static MvcResult inviaPut(SessioneWeb sessione, String indirizzo, String json) throws Exception {
		return sessione.esegui(put(indirizzo).contentType(MediaType.APPLICATION_JSON).content(json));
	}

	static MvcResult inviaPatch(SessioneWeb sessione, String indirizzo, String json) throws Exception {
		return sessione.esegui(patch(indirizzo).contentType(MediaType.APPLICATION_JSON).content(json));
	}

	static MvcResult inviaCsv(SessioneWeb sessione, String indirizzo, byte[] contenuto) throws Exception {
		return sessione.esegui(post(indirizzo).contentType("text/csv").content(contenuto));
	}

	/** Controlla il codice e restituisce il corpo come albero. */
	static JsonNode attesa(MvcResult esito, int stato) throws Exception {
		String corpo = corpo(esito);
		assertThat(esito.getResponse().getStatus()).as(corpo).isEqualTo(stato);
		return corpo.isBlank() ? null : albero(corpo);
	}
}
