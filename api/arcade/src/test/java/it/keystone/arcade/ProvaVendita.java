package it.keystone.arcade;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tools.jackson.databind.JsonNode;

/**
 * La base delle prove delle operazioni di vendita (M3 - T9): lo scenario di base più i dati di
 * {@code scenario-vendite.sql} (altri stand, il resto del listino, tre contratti 2025), e gli attrezzi per
 * chiamare le operazioni di scrittura con la chiave del connector e controllare ogni risposta contro la specifica.
 *
 * <p>Gli stand dello scenario e il loro stato:
 * <ul>
 * <li>{@code P1-A01} venduto (C2026-0001); {@code P1-A02} in preventivo valido (C2026-0002, ha l'unico pacchetto
 * {@code SP-STAGE});</li>
 * <li>{@code P1-B01} preventivo scaduto (C2026-0003, «in approvazione», creato 40 giorni fa);</li>
 * <li>{@code P2-A01} annullato (C2026-0004); {@code P3-A01} bozza (C2026-0005);</li>
 * <li>{@code P1-A07} (144 m², angolo) e {@code P1-A09} (20 m², in linea): liberi.</li>
 * </ul>
 */
abstract class ProvaVendita extends ProvaBase {

	static final String PREVENTIVI = "/api/preventivi";
	static final String SPEC_APPROVAZIONE = "/api/contratti/{id_contratto}/approvazione";
	static final String SPEC_FIRMA = "/api/contratti/{id_contratto}/firma";
	static final String SPEC_PAGAMENTI = "/api/contratti/{id_contratto}/pagamenti";

	@BeforeEach
	void scenarioDiVendita() {
		fixture.eseguiScript("scenario-vendite.sql");
	}

	/** Una POST con la chiave del connector e l'email data; controlla il codice e la conformità alla specifica. */
	String invia(String indirizzo, String percorsoSpecifica, String email, String json, int statoAtteso)
			throws Exception {
		MockHttpServletRequestBuilder richiesta = post(indirizzo).header("X-Api-Key", chiaveGiusta)
				.header("X-Utente-Email", email);
		if (json != null) {
			richiesta.contentType(MediaType.APPLICATION_JSON).content(json);
		}
		MvcResult esito = mvc.perform(richiesta).andReturn();
		return controlla(esito, "POST", percorsoSpecifica, statoAtteso);
	}

	String creaPreventivo(String email, String json, int statoAtteso) throws Exception {
		return invia(PREVENTIVI, PREVENTIVI, email, json, statoAtteso);
	}

	/** Il preventivo di prova su {@code P1-A07} (arredo base, allaccio 6 kW) con questo sconto: lo crea il commerciale. */
	JsonNode preventivoDiControllo(String sconto) throws Exception {
		return albero(creaPreventivo(COMMERCIALE, corpoDiControllo(sconto), 201));
	}

	static String corpoDiControllo(String sconto) {
		return corpoPreventivo("P1-A07", "ESP001", sconto, "EX-ARR:144", "EX-EL6:1");
	}

	/**
	 * Il corpo di {@code POST /api/preventivi} per il 2026.
	 *
	 * @param sconto frazione scritta come testo (per esempio {@code "0.10"}), o {@code null} per non mandarla
	 * @param righe  extra e sponsorizzazioni nella forma {@code "CODICE:quantità"}
	 */
	static String corpoPreventivo(String stand, String espositore, String sconto, String... righe) {
		StringBuilder corpo = new StringBuilder("{\"edizione\":2026,\"codice_stand\":\"").append(stand)
				.append("\",\"id_espositore\":\"").append(espositore).append('"');
		if (sconto != null) {
			corpo.append(",\"sconto_pct\":").append(sconto);
		}
		corpo.append(",\"righe\":[");
		for (int i = 0; i < righe.length; i++) {
			String[] parti = righe[i].split(":");
			corpo.append(i == 0 ? "" : ",").append("{\"codice_voce\":\"").append(parti[0]).append("\",\"quantita\":")
					.append(parti[1]).append('}');
		}
		return corpo.append("]}").toString();
	}

	String firma(String idContratto, String email, String json, int statoAtteso) throws Exception {
		return invia("/api/contratti/" + idContratto + "/firma", SPEC_FIRMA, email, json, statoAtteso);
	}

	String approva(String idContratto, String email, String json, int statoAtteso) throws Exception {
		return invia("/api/contratti/" + idContratto + "/approvazione", SPEC_APPROVAZIONE, email, json, statoAtteso);
	}

	String paga(String idContratto, String email, String json, int statoAtteso) throws Exception {
		return invia("/api/contratti/" + idContratto + "/pagamenti", SPEC_PAGAMENTI, email, json, statoAtteso);
	}

	/** Il contratto com'è per l'API (lo legge con la stessa chiamata di tutti). */
	JsonNode contratto(String idContratto) throws Exception {
		return albero(chiama("/api/contratti?id_contratto=" + idContratto, AMMINISTRATORE, 200)).get(0);
	}

	static String esito(String esito, String commento) {
		return commento == null ? "{\"esito\":\"" + esito + "\"}"
				: "{\"esito\":\"" + esito + "\",\"commento\":\"" + commento + "\"}";
	}

	static String errore(String corpo) {
		return albero(corpo).path("errore").asString();
	}

	// Cosa c'è scritto nel database, letto con l'utente amministratore della prova.

	String statoNelDatabase(String idContratto) {
		return fixture.valore("SELECT stato FROM commerciale.contratto WHERE id_contratto = ?", String.class, idContratto);
	}

	int conta(String tabella) {
		return fixture.valore("SELECT count(*) FROM " + tabella, Integer.class);
	}

	/** I contratti 2026 dello scenario sono cinque (C2026-0001…0005): i tre del 2025 non si contano. */
	int contrattiDel2026() {
		return fixture.valore("SELECT count(*) FROM commerciale.contratto WHERE edizione = 2026", Integer.class);
	}

	String statoDelloStand(String codiceStand) throws Exception {
		for (JsonNode stand : albero(chiama("/api/stand", COMMERCIALE, 200))) {
			if (codiceStand.equals(stand.path("codice_stand").asString())) {
				return stand.path("stato").asString();
			}
		}
		throw new AssertionError("manca lo stand " + codiceStand);
	}
}
