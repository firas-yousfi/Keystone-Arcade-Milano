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
 * Le password degli utenti web si inventano a ogni esecuzione (vedi {@link FixtureDatabase}). Il costo di bcrypt è
 * il minimo, 4, per tenere veloci le prove.
 */
@SpringBootTest(properties = "arcade.password-costo=4")
@AutoConfigureMockMvc
abstract class ProvaBase {

	// Utenti del connector (chiave più email).
	static final String AMMINISTRATORE = "amministratore@esempio.test";
	static final String COMMERCIALE = "commerciale@esempio.test";
	static final String DISATTIVATO = "disattivato@esempio.test";
	// Utenti del login web (email e password).
	static final String STAFF = "staff@esempio.test";
	static final String ESPOSITORE = "espositore@esempio.test";
	static final String ESPOSITORE_B = "espositore2@esempio.test";
	static final String STAFF_NUOVO = "staff.nuovo@esempio.test";
	static final String STAFF_DISATTIVATO = "staff.disattivato@esempio.test";
	static final String STAFF_IN_CHIARO = "staff.inchiaro@esempio.test";

	static final String MSG_NON_AUTENTICATO = "Non autenticato: manca la chiave o l'utente.";
	static final String MSG_UTENTE_SCONOSCIUTO = "Utente non riconosciuto: non ha un ruolo.";
	static final String MSG_RUOLO_NON_AMMESSO = "Il tuo ruolo non può fare questa operazione.";
	static final String MSG_CREDENZIALI = "Email o password sbagliate.";
	static final String MSG_RICHIESTA_NON_VALIDA = "Richiesta non valida: ricarica la pagina e riprova.";
	static final String MSG_PASSWORD_DA_CAMBIARE = "Devi cambiare la password prima di continuare.";

	static final ValidatoreSpecifica SPECIFICA = new ValidatoreSpecifica();
	private static final JsonMapper JSON = JsonMapper.builder().build();
	static FixtureDatabase fixture;

	@Autowired
	MockMvc mvc;

	@Value("${arcade.chiave-api}")
	String chiaveGiusta;

	/** Il conto delle password sbagliate sta in memoria: ogni prova parte da zero. */
	@Autowired
	it.keystone.arcade.accesso.TentativiDiAccesso tentativi;

	@BeforeEach
	void scenarioDiProva() {
		tentativi.azzera();
		if (fixture == null) {
			fixture = new FixtureDatabase();
		}
		fixture.ripristinaScenario();
	}

	/**
	 * Chiama l'API con la chiave giusta e l'email data (un utente del connector); controlla il codice e che la
	 * risposta sia conforme alla specifica.
	 */
	String chiama(String indirizzo, String email, int statoAtteso) throws Exception {
		return chiama(indirizzo, chiaveGiusta, email, statoAtteso);
	}

	/** Come sopra, con la chiave scelta dalla prova (vuota = nessuna intestazione) e l'email (vuota = nessuna). */
	String chiama(String indirizzo, String chiave, String email, int statoAtteso) throws Exception {
		MvcResult esito = mvc.perform(richiesta(indirizzo, chiave, email)).andReturn();
		return controlla(esito, "GET", indirizzo, statoAtteso);
	}

	/** Una chiamata libera, per i percorsi e i metodi che la specifica non descrive (nessun controllo di conformità). */
	MvcResult chiamaLibera(MockHttpServletRequestBuilder richiesta) throws Exception {
		return mvc.perform(richiesta.header("X-Api-Key", chiaveGiusta).header("X-Utente-Email", COMMERCIALE))
				.andReturn();
	}

	/** Una chiamata del connector con un metodo qualsiasi: serve a provare i ruoli delle operazioni che arrivano dopo. */
	MvcResult chiamaConLaChiave(MockHttpServletRequestBuilder richiesta, String email) throws Exception {
		return mvc.perform(richiesta.header("X-Api-Key", chiaveGiusta).header("X-Utente-Email", email)).andReturn();
	}

	/** Entra dal web come questo utente, con la sua password di prova. */
	SessioneWeb accedi(String email) throws Exception {
		SessioneWeb sessione = new SessioneWeb(mvc);
		MvcResult esito = sessione.accedi(email, FixtureDatabase.passwordDi(email));
		assertThat(esito.getResponse().getStatus()).as("login di %s: %s", email, corpo(esito)).isEqualTo(200);
		return sessione;
	}

	/** Controlla il codice di una risposta e che sia conforme alla specifica; restituisce il corpo. */
	static String controlla(MvcResult esito, String metodo, String indirizzo, int statoAtteso) throws Exception {
		String corpo = corpo(esito);
		assertThat(esito.getResponse().getStatus()).as("codice della risposta a %s %s: %s", metodo, indirizzo, corpo)
				.isEqualTo(statoAtteso);
		String percorso = indirizzo.contains("?") ? indirizzo.substring(0, indirizzo.indexOf('?')) : indirizzo;
		List<String> errori = SPECIFICA.controlla(metodo.toLowerCase(), percorso, statoAtteso, corpo);
		assertThat(errori).as("la risposta %d di %s %s non è conforme alla specifica: %s", statoAtteso, metodo,
				percorso, corpo).isEmpty();
		return corpo;
	}

	static String corpo(MvcResult esito) throws Exception {
		return esito.getResponse().getContentAsString(StandardCharsets.UTF_8);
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
