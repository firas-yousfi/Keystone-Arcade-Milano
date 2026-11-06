package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * La base delle prove delle operazioni: l'API vera (con il database di prova e il suo ruolo {@code ruolo_api})
 * chiamata senza rete, e lo scenario di {@code scenario.sql} rimesso a posto prima di ogni prova.
 *
 * La chiave dell'API viene dall'ambiente (ARCADE_CHIAVE_API) come in esercizio: nel repository non ce n'è nessuna.
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class ProvaBase {

	static final String AMMINISTRATORE = "amministratore@esempio.test";
	static final String COMMERCIALE = "commerciale@esempio.test";
	static final String STAFF = "staff@esempio.test";
	static final String ESPOSITORE = "espositore@esempio.test";
	static final String DISATTIVATO = "disattivato@esempio.test";

	static final String MSG_NON_AUTENTICATO = "Non autenticato: manca la chiave o l'utente.";
	static final String MSG_UTENTE_SCONOSCIUTO = "Utente non riconosciuto: non ha un ruolo.";
	static final String MSG_RUOLO_NON_AMMESSO = "Il tuo ruolo non può fare questa operazione.";

	private static final ValidatoreSpecifica SPECIFICA = new ValidatoreSpecifica();
	private static final JsonMapper JSON = JsonMapper.builder().build();
	private static FixtureDatabase fixture;

	@Autowired
	MockMvc mvc;

	@Value("${arcade.chiave-api}")
	String chiaveGiusta;

	@BeforeEach
	void scenarioDiProva() {
		if (fixture == null) {
			fixture = new FixtureDatabase();
		}
		fixture.ripristinaScenario();
	}

	/** Chiama l'API con la chiave giusta e l'email data; controlla il codice e che la risposta sia conforme alla specifica. */
	String chiama(String indirizzo, String email, int statoAtteso) throws Exception {
		return chiama(indirizzo, chiaveGiusta, email, statoAtteso);
	}

	/** Come sopra, con la chiave scelta dalla prova (vuota = nessuna intestazione) e l'email (vuota = nessuna). */
	String chiama(String indirizzo, String chiave, String email, int statoAtteso) throws Exception {
		MvcResult esito = mvc.perform(richiesta(indirizzo, chiave, email)).andReturn();
		String corpo = esito.getResponse().getContentAsString(StandardCharsets.UTF_8);
		assertThat(esito.getResponse().getStatus()).as("codice della risposta a GET %s: %s", indirizzo, corpo)
				.isEqualTo(statoAtteso);
		String percorso = indirizzo.contains("?") ? indirizzo.substring(0, indirizzo.indexOf('?')) : indirizzo;
		List<String> errori = SPECIFICA.controlla("get", percorso, statoAtteso, corpo);
		assertThat(errori).as("la risposta %d di GET %s non è conforme alla specifica 1.0.0: %s", statoAtteso, percorso,
				corpo).isEmpty();
		return corpo;
	}

	/** Una chiamata libera, per i percorsi e i metodi che la specifica non descrive (nessun controllo di conformità). */
	MvcResult chiamaLibera(MockHttpServletRequestBuilder richiesta) throws Exception {
		return mvc.perform(richiesta.header("X-Api-Key", chiaveGiusta).header("X-Utente-Email", COMMERCIALE))
				.andReturn();
	}

	private MockHttpServletRequestBuilder richiesta(String indirizzo, String chiave, String email) {
		MockHttpServletRequestBuilder richiesta = get(indirizzo);
		if (chiave != null && !chiave.isEmpty()) {
			richiesta.header("X-Api-Key", chiave);
		}
		if (email != null && !email.isEmpty()) {
			richiesta.header("X-Utente-Email", email);
		}
		return richiesta;
	}

	static JsonNode albero(String corpo) {
		return JSON.readTree(corpo);
	}
}
