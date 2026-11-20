package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * {@code POST /api/visite} (M7 - T7): la visita a uno stand, senza login, con l'ora del server. I dati sono in
 * {@code scenario-visite.sql}: due biglietti entrati oggi ai tornelli, uno che esiste ma non è entrato, uno che non
 * c'è nel database.
 */
class VisiteTest extends ProvaBase {

	@BeforeEach
	void scenarioDelleVisite() {
		fixture.eseguiScript("scenario-visite.sql");
	}

	private MvcResult visita(String json) throws Exception {
		return mvc.perform(post("/api/visite").contentType(MediaType.APPLICATION_JSON).content(json)).andReturn();
	}

	private static String corpo(String stand, String biglietto, String da) {
		return "{\"codice_stand\":\"" + stand + "\"" + (biglietto == null ? "" : ",\"codice_biglietto\":\"" + biglietto + "\"")
				+ ",\"scansionato_da\":\"" + da + "\"}";
	}

	private long righe(String tabella) {
		return fixture.valore("SELECT count(*) FROM " + tabella, Long.class);
	}

	@Test
	void visitatore_registrata_201_conITimbri() throws Exception {
		MvcResult esito = visita(corpo("P1-A01", "T-ENTRATO-1", "visitatore"));
		assertThat(esito.getResponse().getStatus()).isEqualTo(201);
		JsonNode risposta = albero(corpo(esito));
		assertThat(risposta.path("esito").asString()).isEqualTo("registrata");
		assertThat(risposta.path("stand_timbrati_oggi").asInt()).isEqualTo(1);
		assertThat(risposta.path("padiglioni_timbrati").asInt()).isEqualTo(1);
		assertThat(risposta.path("padiglioni_totali").asInt()).isEqualTo(3);
		assertThat(righe("pulito.visita")).isEqualTo(1);
		assertThat(righe("grezzo.visite_api")).isEqualTo(1);
		assertThat(righe("quarantena.riga_quarantena")).isZero();
	}

	@Test
	void unSecondoStandDiUnAltroPadiglione_aggiornaITimbri() throws Exception {
		visita(corpo("P1-A01", "T-ENTRATO-1", "visitatore"));
		JsonNode risposta = albero(corpo(visita(corpo("P2-A01", "T-ENTRATO-1", "visitatore"))));
		assertThat(risposta.path("stand_timbrati_oggi").asInt()).isEqualTo(2);
		assertThat(risposta.path("padiglioni_timbrati").asInt()).isEqualTo(2);
	}

	@Test
	void stessoBigliettoStessoStandStessoGiorno_giaTimbrata_200() throws Exception {
		visita(corpo("P1-A01", "T-ENTRATO-1", "visitatore"));
		MvcResult esito = visita(corpo("P1-A01", "T-ENTRATO-1", "visitatore"));
		assertThat(esito.getResponse().getStatus()).isEqualTo(200);
		assertThat(albero(corpo(esito)).path("esito").asString()).isEqualTo("già timbrata");
		assertThat(righe("pulito.visita")).as("una sola riga per biglietto, stand e giorno").isEqualTo(1);
	}

	@Test
	void l_oraEQuelladelServer_nonQuelladellaChiamata() throws Exception {
		// Il telefono può mandare l'ora che vuole: l'API la ignora.
		visita("{\"codice_stand\":\"P1-A01\",\"codice_biglietto\":\"T-ENTRATO-1\",\"scansionato_da\":\"visitatore\","
				+ "\"istante\":\"2000-01-01T00:00:00Z\",\"ora\":\"03:00\",\"giorno\":\"2000-01-01\"}");
		assertThat(fixture.valore("SELECT abs(extract(epoch FROM now() - istante)) < 60 FROM pulito.visita",
				Boolean.class)).as("istante vicino a quello del server").isTrue();
		assertThat(fixture.valore("SELECT giorno = (now() AT TIME ZONE 'Europe/Rome')::date FROM pulito.visita",
				Boolean.class)).isTrue();
		assertThat(fixture.valore("SELECT abs(extract(epoch FROM now() - ricevuto_il)) < 60 FROM grezzo.visite_api",
				Boolean.class)).isTrue();
	}

	@Test
	void standSconosciuto_404_enienteSalvato() throws Exception {
		MvcResult esito = visita(corpo("P9-Z99", "T-ENTRATO-1", "visitatore"));
		assertThat(esito.getResponse().getStatus()).isEqualTo(404);
		assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo("Stand sconosciuto.");
		assertThat(righe("grezzo.visite_api")).isZero();
	}

	@Test
	void bigliettoNonEntratoOggi_422_eInQuarantena() throws Exception {
		MvcResult esito = visita(corpo("P1-A01", "T-NONENTRATO", "visitatore"));
		assertThat(esito.getResponse().getStatus()).isEqualTo(422);
		assertThat(albero(corpo(esito)).path("errore").asString())
				.isEqualTo("Rifiutata: il biglietto non è entrato oggi.");
		assertThat(righe("pulito.visita")).isZero();
		assertThat(righe("grezzo.visite_api")).as("la chiamata resta nel grezzo").isEqualTo(1);
		assertThat(fixture.valore("SELECT codice_regola FROM quarantena.riga_quarantena", String.class))
				.isEqualTo("Q-API-01");
	}

	@Test
	void bigliettoNonAncoraNelDatabase_siAccettaEvaDaVerificare() throws Exception {
		// Decisione del 5/11: la biglietteria arriva a file a fine giornata, un biglietto di oggi può mancare.
		MvcResult esito = visita(corpo("P1-A01", "T-SCONOSCIUTO", "visitatore"));
		assertThat(esito.getResponse().getStatus()).isEqualTo(201);
		assertThat(albero(corpo(esito)).path("esito").asString()).isEqualTo("registrata");
		assertThat(righe("pulito.visita")).as("non conta finché il biglietto non arriva").isZero();
		assertThat(fixture.valore("SELECT codice_regola FROM quarantena.riga_quarantena", String.class))
				.isEqualTo("Q-API-02");
		assertThat(fixture.valore("SELECT stato FROM quarantena.riga_quarantena", String.class))
				.isEqualTo("da_gestire");
	}

	@Test
	void visitaVeraSenzaBiglietto_422() throws Exception {
		MvcResult esito = visita(corpo("P1-A01", null, "visitatore"));
		assertThat(esito.getResponse().getStatus()).isEqualTo(422);
		assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo("Rifiutata: manca il codice del biglietto.");
		assertThat(righe("pulito.visita")).isZero();
		assertThat(righe("quarantena.riga_quarantena")).isEqualTo(1);
	}

	@Test
	void simulatore_anonimo_201_senzaTimbri() throws Exception {
		MvcResult esito = visita("{\"codice_stand\":\"P1-A01\",\"scansionato_da\":\"visitatore\",\"origine\":\"simulatore\"}");
		assertThat(esito.getResponse().getStatus()).isEqualTo(201);
		JsonNode risposta = albero(corpo(esito));
		assertThat(risposta.path("esito").asString()).isEqualTo("registrata");
		assertThat(risposta.has("stand_timbrati_oggi")).isFalse();
		assertThat(fixture.valore("SELECT codice_biglietto IS NULL AND origine = 'simulatore' FROM pulito.visita",
				Boolean.class)).isTrue();
	}

	@Test
	void simulatoreConBiglietto_422() throws Exception {
		MvcResult esito = visita("{\"codice_stand\":\"P1-A01\",\"codice_biglietto\":\"T-ENTRATO-1\","
				+ "\"scansionato_da\":\"visitatore\",\"origine\":\"simulatore\"}");
		assertThat(esito.getResponse().getStatus()).isEqualTo(422);
		assertThat(righe("pulito.visita")).isZero();
	}

	@Test
	void scansioneDelPersonale_201_senzaTimbri() throws Exception {
		MvcResult esito = visita(corpo("P1-A01", "T-ENTRATO-2", "stand"));
		assertThat(esito.getResponse().getStatus()).isEqualTo(201);
		assertThat(albero(corpo(esito)).has("stand_timbrati_oggi")).isFalse();
		assertThat(fixture.valore("SELECT scansionato_da FROM pulito.visita", String.class)).isEqualTo("stand");
	}

	@Test
	void datiNonValidi_422_eNienteSalvato() throws Exception {
		assertThat(visita("{\"scansionato_da\":\"visitatore\"}").getResponse().getStatus()).isEqualTo(422);
		assertThat(visita("{\"codice_stand\":\"P1-A01\"}").getResponse().getStatus()).isEqualTo(422);
		assertThat(visita(corpo("P1-A01", "T-ENTRATO-1", "boh")).getResponse().getStatus()).isEqualTo(422);
		assertThat(visita("{\"codice_stand\":\"P1-A01\",\"codice_biglietto\":\"T-ENTRATO-1\","
				+ "\"scansionato_da\":\"stand\",\"origine\":\"altro\"}").getResponse().getStatus()).isEqualTo(422);
		assertThat(visita("non è json").getResponse().getStatus()).isEqualTo(422);
		assertThat(righe("grezzo.visite_api")).isZero();
	}

	@Test
	void nonSalvaDatiPersonali() throws Exception {
		// Un campo in più (un'email, un nome) si ignora: nel database non ci sono colonne per salvarlo.
		visita("{\"codice_stand\":\"P1-A01\",\"codice_biglietto\":\"T-ENTRATO-1\",\"scansionato_da\":\"visitatore\","
				+ "\"email\":\"persona@esempio.test\",\"nome\":\"Mario Rossi\"}");
		assertThat(fixture.valore("SELECT count(*) FROM grezzo.visite_api AS g WHERE g::text ~ '(persona@|Mario)'",
				Long.class)).isZero();
		assertThat(fixture.valore("SELECT count(*) FROM pulito.visita AS v WHERE v::text ~ '(persona@|Mario)'",
				Long.class)).isZero();
	}

	@Test
	void unaGetNonLaPuoFareNessunoSenzaLogin() throws Exception {
		assertThat(mvc.perform(get("/api/visite")).andReturn().getResponse().getStatus()).isEqualTo(401);
	}
}
