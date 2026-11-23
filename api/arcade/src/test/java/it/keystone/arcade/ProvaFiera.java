package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * La base delle prove della fiera (M7 - T4): i dati di {@code scenario-ingressi.sql}, le regole e i varchi scritti dal
 * file SQL dell'adattatore dei tornelli, e le chiamate con la chiave dei varchi (dall'ambiente, come in esercizio).
 */
abstract class ProvaFiera extends ProvaBase {

	static final String INGRESSI = "/api/ingressi";

	@Value("${arcade.chiave-varchi}")
	String chiaveVarchi;

	@BeforeEach
	void scenarioDellaFiera() {
		fixture.eseguiScript("scenario-ingressi.sql");
		fixture.caricaRegoleDeiTornelli();
	}

	/** Una lettura accettata e reale. */
	static String lettura(String id, String biglietto, String varco, String istante) {
		return lettura(id, biglietto, varco, istante, "OK", null);
	}

	static String lettura(String id, String biglietto, String varco, String istante, String esito, String origine) {
		return "{\"id_evento\":\"" + id + "\",\"codice_biglietto\":\"" + biglietto + "\",\"varco\":\"" + varco
				+ "\",\"istante\":\"" + istante + "\",\"esito\":\"" + esito + "\""
				+ (origine == null ? "" : ",\"origine\":\"" + origine + "\"") + "}";
	}

	MvcResult invia(String chiave, String corpo) throws Exception {
		var richiesta = post(INGRESSI).contentType(MediaType.APPLICATION_JSON).content(corpo);
		if (chiave != null) {
			richiesta.header("X-Api-Key", chiave);
		}
		return mvc.perform(richiesta).andReturn();
	}

	/** Manda un blocco con la chiave dei varchi e controlla che sia accettato. */
	JsonNode manda(String... letture) throws Exception {
		MvcResult esito = invia(chiaveVarchi, "{\"eventi\":[" + String.join(",", letture) + "]}");
		assertThat(esito.getResponse().getStatus()).as(corpo(esito)).isEqualTo(200);
		return albero(corpo(esito));
	}

	static void numeri(JsonNode risposta, int ricevute, int accettate, int giaViste, int scartate) {
		assertThat(risposta.path("ricevute").asInt()).as("ricevute: %s", risposta).isEqualTo(ricevute);
		assertThat(risposta.path("accettate").asInt()).as("accettate: %s", risposta).isEqualTo(accettate);
		assertThat(risposta.path("gia_viste").asInt()).as("gia_viste: %s", risposta).isEqualTo(giaViste);
		assertThat(risposta.path("scartate").size()).as("scartate: %s", risposta).isEqualTo(scartate);
	}

	long righe(String tabella) {
		return fixture.valore("SELECT count(*) FROM " + tabella, Long.class);
	}

	String tipo(String idEvento) {
		return fixture.valore("SELECT tipo_passaggio FROM pulito.ingresso WHERE id_evento = ?", String.class, idEvento);
	}

	long persone(String origine) {
		return fixture.valore("SELECT coalesce(sum(persone_contate), 0) FROM pulito.ingresso WHERE origine = ?",
				Long.class, origine);
	}
}
