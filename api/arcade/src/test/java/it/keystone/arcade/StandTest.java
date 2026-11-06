package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/** {@code GET /api/stand}: gli stand dell'edizione con il loro stato, che non è una colonna ma si ricava dal contratto. */
class StandTest extends ProvaBase {

	@Test
	void statoDiOgniStand_nel2026() throws Exception {
		JsonNode elenco = albero(chiama("/api/stand", COMMERCIALE, 200));
		assertThat(codici(elenco)).as("ordinati per padiglione e codice")
				.containsExactly("P1-A01", "P1-A02", "P1-B01", "P2-A01", "P3-A01");

		// venduto: contratto firmato
		JsonNode venduto = stand(elenco, "P1-A01");
		assertThat(venduto.path("stato").asString()).isEqualTo("venduto");
		assertThat(venduto.path("id_contratto").asString()).isEqualTo("C2026-0001");
		assertThat(venduto.path("padiglione").asString()).isEqualTo("P1");
		assertThat(venduto.path("nome_padiglione").asString()).isEqualTo("Padiglione di prova 1");
		assertThat(venduto.path("mq").decimalValue()).isEqualByComparingTo("36");
		assertThat(venduto.path("posizione").asString()).isEqualTo("linea");
		assertThat(venduto.path("attivo_dal").asInt()).isEqualTo(2024);

		// in preventivo: preventivo non firmato e ancora valido
		JsonNode inPreventivo = stand(elenco, "P1-A02");
		assertThat(inPreventivo.path("stato").asString()).isEqualTo("in preventivo");
		assertThat(inPreventivo.path("id_contratto").asString()).isEqualTo("C2026-0002");

		// libero: preventivo scaduto dopo 30 giorni, contratto annullato, bozza
		for (String codice : new String[] { "P1-B01", "P2-A01", "P3-A01" }) {
			JsonNode libero = stand(elenco, codice);
			assertThat(libero.path("stato").asString()).as("stato di %s", codice).isEqualTo("libero");
			assertThat(libero.has("id_contratto")).as("%s libero non ha un contratto", codice).isFalse();
		}
	}

	@Test
	void unPreventivoNonFirmatoDopo30GiorniLasciaLoStandLibero() throws Exception {
		// C2026-0003 è "in approvazione", creato 40 giorni fa e quindi scaduto (risposta del cliente del 5/11).
		JsonNode scaduto = stand(albero(chiama("/api/stand", AMMINISTRATORE, 200)), "P1-B01");
		assertThat(scaduto.path("stato").asString()).isEqualTo("libero");
	}

	@Test
	void filtroPerPadiglione() throws Exception {
		assertThat(codici(albero(chiama("/api/stand?padiglione=P1", COMMERCIALE, 200))))
				.containsExactly("P1-A01", "P1-A02", "P1-B01");
		assertThat(codici(albero(chiama("/api/stand?padiglione=P3", COMMERCIALE, 200)))).containsExactly("P3-A01");
	}

	@Test
	void padiglioneCheNonEsiste_404() throws Exception {
		String corpo = chiama("/api/stand?padiglione=P9", COMMERCIALE, 404);
		assertThat(albero(corpo).path("errore").asString()).isEqualTo("Padiglione non trovato.");
	}

	@Test
	void edizione2024_soloGliStandGiaAttivi_tuttiLiberi() throws Exception {
		JsonNode elenco = albero(chiama("/api/stand?edizione=2024", COMMERCIALE, 200));
		assertThat(codici(elenco)).as("P3-A01 è attivo dal 2025").containsExactly("P1-A01", "P1-A02", "P1-B01", "P2-A01");
		for (JsonNode stand : elenco) {
			assertThat(stand.path("stato").asString()).isEqualTo("libero");
		}
	}

	@Test
	void edizioneCheNonEsiste_404() throws Exception {
		assertThat(albero(chiama("/api/stand?edizione=2030", COMMERCIALE, 404)).path("errore").asString())
				.isEqualTo("Edizione non trovata.");
		assertThat(albero(chiama("/api/stand?edizione=abc", COMMERCIALE, 404)).path("errore").asString())
				.isEqualTo("Edizione non trovata.");
	}

	private static List<String> codici(JsonNode elenco) {
		List<String> codici = new ArrayList<>();
		for (JsonNode stand : elenco) {
			codici.add(stand.path("codice_stand").asString());
		}
		return codici;
	}

	private static JsonNode stand(JsonNode elenco, String codice) {
		for (JsonNode stand : elenco) {
			if (codice.equals(stand.path("codice_stand").asString())) {
				return stand;
			}
		}
		throw new AssertionError("manca lo stand " + codice);
	}
}
