package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/**
 * I destinatari dei messaggi automatici in un posto solo (domanda 8) e le date dell'edizione, che ricalcolano le
 * scadenze (domanda 4).
 */
class GestioneImpostazioniTest extends ProvaGestione {

	private static final String DESTINATARI = "/web/gestione/destinatari";
	private static final String EDIZIONI = "/web/gestione/edizioni";

	private SessioneWeb amministratore;

	@BeforeEach
	void entraLAmministratore() throws Exception {
		amministratore = entra(AMMINISTRATORE);
	}

	// ------------------------------------------------------------------ destinatari

	@Test
	void iDestinatariSiScrivonoQui_eIFlussiLiLeggonoDalListino() throws Exception {
		assertThat(attesa(amministratore.get(DESTINATARI), 200).size()).isZero();
		attesa(inviaPut(amministratore, DESTINATARI, "{\"amministrazione\":\"a@esempio.test\","
				+ "\"ufficio_commerciale\":\" b@esempio.test \",\"direttore_commerciale\":\"c@esempio.test\"}"), 200);
		JsonNode letti = albero(chiama("/api/listino", COMMERCIALE, 200)).path("destinatari");
		assertThat(letti.path("amministrazione").asString()).isEqualTo("a@esempio.test");
		assertThat(letti.path("ufficio_commerciale").asString()).isEqualTo("b@esempio.test");
		assertThat(letti.path("direttore_commerciale").asString()).isEqualTo("c@esempio.test");

		attesa(inviaPut(amministratore, DESTINATARI, "{\"amministrazione\":\"z@esempio.test\",\"ufficio_commerciale\":\"\"}"),
				200);
		JsonNode dopo = attesa(amministratore.get(DESTINATARI), 200);
		assertThat(dopo.path("amministrazione").asString()).isEqualTo("z@esempio.test");
		assertThat(dopo.has("ufficio_commerciale")).as("vuoto: si toglie").isFalse();
		assertThat(dopo.has("direttore_commerciale")).isFalse();
	}

	@Test
	void unIndirizzoSbagliato422_eNonCambiaNiente() throws Exception {
		attesa(inviaPut(amministratore, DESTINATARI, "{\"amministrazione\":\"a@esempio.test\"}"), 200);
		assertThat(attesa(inviaPut(amministratore, DESTINATARI,
				"{\"amministrazione\":\"z@esempio.test\",\"ufficio_commerciale\":\"senza chiocciola\"}"), 422).path("errore")
				.asString()).isEqualTo("Indirizzo non valido: senza chiocciola");
		assertThat(attesa(amministratore.get(DESTINATARI), 200).path("amministrazione").asString())
				.isEqualTo("a@esempio.test");
	}

	// ------------------------------------------------------------------ date dell'edizione

	private String valore(String sql) {
		return fixture.valore(sql, String.class);
	}

	private String saldo(String idContratto) {
		return valore("SELECT scadenza::text FROM commerciale.pagamento WHERE id_contratto = '" + idContratto
				+ "' AND tipo = 'saldo'");
	}

	@Test
	void lElencoDelleEdizioniDalDuemilaventisei() throws Exception {
		JsonNode elenco = attesa(amministratore.get(EDIZIONI), 200);
		assertThat(elenco.size()).isEqualTo(1);
		assertThat(elenco.get(0).path("anno").asInt()).isEqualTo(2026);
		assertThat(elenco.get(0).path("primo_giorno").asString()).isEqualTo("2026-12-18");
		assertThat(elenco.get(0).path("data_limite_vendite").asString()).isEqualTo("2026-12-03");
	}

	@Test
	void cambiandoLeDateSiRicalcolanoLimiteVenditeESaldiNonPagati() throws Exception {
		fixture.esegui("UPDATE commerciale.pagamento SET pagato_il = '2026-09-20' WHERE id_contratto = 'C2026-0001' AND tipo = 'acconto'");
		fixture.esegui("INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma, "
				+ "imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato) VALUES "
				+ "('C2026-0006', 2026, 'ESP003', 'P1-A07', '2026-09-01', 100, 0, 100, false, 'firmato')");
		fixture.esegui("INSERT INTO commerciale.pagamento (id_contratto, tipo, scadenza, importo_previsto_eur, pagato_il) VALUES "
				+ "('C2026-0006', 'saldo', '2026-11-18', 70, '2026-09-15')");

		JsonNode esito = attesa(inviaPut(amministratore, EDIZIONI + "/2026",
				"{\"primo_giorno\":\"2026-12-11\",\"ultimo_giorno\":\"2026-12-13\",\"date_confermate\":true}"), 200);

		assertThat(esito.path("data_limite_vendite").asString()).as("15 giorni prima").isEqualTo("2026-11-26");
		assertThat(saldo("C2026-0001")).as("30 giorni prima dell'apertura nuova").isEqualTo("2026-11-11");
		assertThat(saldo("C2026-0006")).as("quello pagato non si muove").isEqualTo("2026-11-18");
		assertThat(valore("SELECT scadenza_prelazione::text FROM pulito.edizione WHERE anno = 2026"))
				.as("la prelazione è una data a sé").isEqualTo("2026-03-31");
		assertThat(albero(chiama("/api/listino", COMMERCIALE, 200)).path("parametri_edizione").path("primo_giorno")
				.asString()).isEqualTo("2026-12-11");
	}

	@Test
	void dateSbagliate422_edizioneSconosciuta404() throws Exception {
		assertThat(attesa(inviaPut(amministratore, EDIZIONI + "/2026",
				"{\"primo_giorno\":\"2026-12-20\",\"ultimo_giorno\":\"2026-12-18\"}"), 422).path("errore").asString())
				.isEqualTo("L'ultimo giorno non può essere prima del primo.");
		assertThat(attesa(inviaPut(amministratore, EDIZIONI + "/2026",
				"{\"primo_giorno\":\"2027-12-18\",\"ultimo_giorno\":\"2027-12-20\"}"), 422).path("errore").asString())
				.isEqualTo("Le date devono essere del 2026.");
		attesa(inviaPut(amministratore, EDIZIONI + "/2026", "{\"primo_giorno\":\"domani\"}"), 422);
		attesa(inviaPut(amministratore, EDIZIONI + "/2031",
				"{\"primo_giorno\":\"2031-12-18\",\"ultimo_giorno\":\"2031-12-20\"}"), 404);
		assertThat(valore("SELECT primo_giorno::text FROM pulito.edizione WHERE anno = 2026")).isEqualTo("2026-12-18");
	}
}
