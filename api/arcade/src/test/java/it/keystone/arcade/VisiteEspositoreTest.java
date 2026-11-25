package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * {@code GET /api/espositori/me/visite} (M7 - T7): le visite del proprio stand. Dati in {@code scenario-visite.sql}:
 * ESP001 ha {@code P1-A12} nel 2025 (1.005 visite), ESP002 ha {@code P1-A13} (1.000), e ESP001 ha anche uno stand con
 * contratto annullato ({@code P1-A10}, 500 visite) che non deve comparire.
 */
class VisiteEspositoreTest extends ProvaBase {

	private static final String VISITE = "/api/espositori/me/visite";

	@BeforeEach
	void scenarioDelleVisite() {
		fixture.eseguiScript("scenario-visite.sql");
	}

	private JsonNode leggi(String email, String indirizzo, int statoAtteso) throws Exception {
		MvcResult esito = accedi(email).get(indirizzo);
		assertThat(esito.getResponse().getStatus()).as(corpo(esito)).isEqualTo(statoAtteso);
		return albero(corpo(esito));
	}

	@Test
	void p1A12_2025_1005Visite_268_412_325_eOraDiPuntaSabatoAlle12() throws Exception {
		JsonNode r = leggi(ESPOSITORE, VISITE + "?edizione=2025", 200);
		assertThat(r.path("codice_stand").asString()).isEqualTo("P1-A12");
		assertThat(r.path("edizione").asInt()).isEqualTo(2025);
		assertThat(r.path("granularita").asString()).isEqualTo("ora");
		assertThat(r.path("nessun_dato").asBoolean()).isFalse();
		assertThat(r.path("totale").asInt()).isEqualTo(1005);
		JsonNode giorni = r.path("per_giorno");
		assertThat(giorni).hasSize(3);
		assertThat(giorni.get(0).path("data").asString()).isEqualTo("2025-12-19");
		assertThat(giorni.get(0).path("visite").asInt()).isEqualTo(268);
		assertThat(giorni.get(1).path("data").asString()).isEqualTo("2025-12-20");
		assertThat(giorni.get(1).path("visite").asInt()).isEqualTo(412);
		assertThat(giorni.get(2).path("data").asString()).isEqualTo("2025-12-21");
		assertThat(giorni.get(2).path("visite").asInt()).isEqualTo(325);
		JsonNode punta = r.path("ora_di_punta");
		assertThat(punta.path("data").asString()).isEqualTo("2025-12-20");
		assertThat(punta.path("ora").asString()).isEqualTo("12:00");
		assertThat(punta.path("visite").asInt()).isEqualTo(90);
		assertThat(r.path("per_ora")).hasSize(30);
		assertThat(r.path("per_ora").get(0).path("ora").asString()).isEqualTo("09:00");
	}

	@Test
	void laRispostaDescriveIlProprioStand() throws Exception {
		JsonNode a = leggi(ESPOSITORE, VISITE + "?edizione=2025", 200);
		assertThat(a.path("padiglione").asString()).isEqualTo("P1");
		assertThat(a.path("mq").asInt()).isEqualTo(48);
		assertThat(a.path("posizione").asString()).isEqualTo("penisola");
		JsonNode b = leggi(ESPOSITORE_B, VISITE + "?edizione=2025", 200);
		assertThat(b.path("mq").asInt()).isEqualTo(64);
		assertThat(b.path("posizione").asString()).isEqualTo("linea");
	}

	@Test
	void senzaEdizione_siUsaL_ultimaConDati() throws Exception {
		JsonNode r = leggi(ESPOSITORE, VISITE, 200);
		assertThat(r.path("edizione").asInt()).isEqualTo(2025);
		assertThat(r.path("totale").asInt()).isEqualTo(1005);
	}

	@Test
	void unEspositoreNonVedeLoStandDiUnAltro() throws Exception {
		JsonNode a = leggi(ESPOSITORE, VISITE + "?edizione=2025", 200);
		JsonNode b = leggi(ESPOSITORE_B, VISITE + "?edizione=2025", 200);
		assertThat(a.path("codice_stand").asString()).isEqualTo("P1-A12");
		assertThat(b.path("codice_stand").asString()).isEqualTo("P1-A13");
		assertThat(b.path("totale").asInt()).isEqualTo(1000);
		assertThat(a.toString()).doesNotContain("P1-A13").doesNotContain("777").doesNotContain("1000");
		assertThat(b.toString()).doesNotContain("P1-A12").doesNotContain("P1-A10").doesNotContain("1005");
	}

	@Test
	void nessunParametroSceglieLoStand() throws Exception {
		// L'espositore è quello del login: uno stand o un espositore nell'indirizzo si ignorano.
		JsonNode r = leggi(ESPOSITORE, VISITE + "?edizione=2025&codice_stand=P1-A13&id_espositore=ESP002&espositore=ESP002", 200);
		assertThat(r.path("codice_stand").asString()).isEqualTo("P1-A12");
		assertThat(r.path("totale").asInt()).isEqualTo(1005);
	}

	@Test
	void unContrattoAnnullatoNonSiVede() throws Exception {
		// P1-A10 (annullato) viene prima di P1-A12 in ordine di codice: se il filtro mancasse uscirebbe lui, con 500.
		JsonNode r = leggi(ESPOSITORE, VISITE + "?edizione=2025", 200);
		assertThat(r.path("codice_stand").asString()).isNotEqualTo("P1-A10");
		assertThat(r.toString()).doesNotContain("P1-A10");
	}

	@Test
	void standVendutoSenzaDati_nessunDato_senzaTotale() throws Exception {
		JsonNode r = leggi(ESPOSITORE, VISITE + "?edizione=2026", 200);
		assertThat(r.path("codice_stand").asString()).isEqualTo("P1-A01");
		assertThat(r.path("nessun_dato").asBoolean()).isTrue();
		assertThat(r.has("totale")).as("mai zero: senza dati il totale manca").isFalse();
		assertThat(r.has("ora_di_punta")).isFalse();
		assertThat(r.path("per_giorno")).isEmpty();
		assertThat(r.path("per_ora")).isEmpty();
		// Senza visite lo stand si descrive lo stesso.
		assertThat(r.path("mq").asInt()).isEqualTo(36);
		assertThat(r.path("posizione").asString()).isEqualTo("linea");
	}

	@Test
	void dalDuemilaVentisei_unaRigaPerScansione_siContaPerOra() throws Exception {
		fixture.esegui("""
				WITH g AS (
				  INSERT INTO grezzo.visite_api (ricevuto_il, codice_stand, scansionato_da, origine)
				  SELECT t, 'P1-A01', 'stand', 'simulatore'
				    FROM unnest(ARRAY['2026-12-18 10:05+01', '2026-12-18 10:40+01', '2026-12-18 11:10+01']::timestamptz[]) AS t
				  RETURNING id_ricezione, ricevuto_il)
				INSERT INTO pulito.visita (id_ricezione, codice_stand, edizione, istante, giorno, codice_biglietto, scansionato_da, origine)
				SELECT id_ricezione, 'P1-A01', 2026, ricevuto_il, (ricevuto_il AT TIME ZONE 'Europe/Rome')::date, NULL, 'stand', 'simulatore'
				  FROM g
				""");
		JsonNode r = leggi(ESPOSITORE, VISITE + "?edizione=2026", 200);
		assertThat(r.path("nessun_dato").asBoolean()).isFalse();
		assertThat(r.path("totale").asInt()).isEqualTo(3);
		assertThat(r.path("per_ora")).hasSize(2);
		assertThat(r.path("per_ora").get(0).path("ora").asString()).isEqualTo("10:00");
		assertThat(r.path("per_ora").get(0).path("visite").asInt()).isEqualTo(2);
		assertThat(r.path("ora_di_punta").path("ora").asString()).isEqualTo("10:00");
	}

	@Test
	void edizioneSenzaContratto_404() throws Exception {
		JsonNode r = leggi(ESPOSITORE, VISITE + "?edizione=2024", 404);
		assertThat(r.path("errore").asString()).isEqualTo("Lo stand non ha un contratto in questa edizione.");
	}

	@Test
	void edizioneCheNonEUnNumero_404() throws Exception {
		leggi(ESPOSITORE, VISITE + "?edizione=abc", 404);
	}

	@Test
	void chiNonEUnEspositore_403_conIlMessaggioDellaSpecifica() throws Exception {
		assertThat(leggi(STAFF, VISITE, 403).path("errore").asString())
				.isEqualTo("Questa pagina è solo per gli espositori.");
		MvcResult connector = chiamaConLaChiave(get(VISITE), AMMINISTRATORE);
		assertThat(connector.getResponse().getStatus()).isEqualTo(403);
		assertThat(albero(corpo(connector)).path("errore").asString())
				.isEqualTo("Questa pagina è solo per gli espositori.");
	}

	@Test
	void senzaLogin_401() throws Exception {
		assertThat(mvc.perform(get(VISITE)).andReturn().getResponse().getStatus()).isEqualTo(401);
	}
}
