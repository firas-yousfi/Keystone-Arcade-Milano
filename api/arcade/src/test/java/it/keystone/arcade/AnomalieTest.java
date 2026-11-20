package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tools.jackson.databind.JsonNode;

/**
 * {@code GET /api/anomalie} e {@code PATCH /api/anomalie/{id}} (M7 - T8). Dati in {@code scenario-anomalie.sql}: cinque
 * righe in quarantena, l'ultima già corretta dal commerciale il 10/11/2026.
 */
class AnomalieTest extends ProvaBase {

	private static final String ANOMALIE = "/api/anomalie";
	private static final String SPEC_PATCH = "/api/anomalie/{id}";

	@BeforeEach
	void scenarioDelleAnomalie() {
		fixture.eseguiScript("scenario-anomalie.sql");
	}

	private String aggiorna(String id, String email, String json, int statoAtteso) throws Exception {
		MockHttpServletRequestBuilder richiesta = patch(ANOMALIE + "/" + id).header("X-Api-Key", chiaveGiusta)
				.header("X-Utente-Email", email);
		if (json != null) {
			richiesta.contentType(MediaType.APPLICATION_JSON).content(json);
		}
		return controlla(mvc.perform(richiesta).andReturn(), "PATCH", SPEC_PATCH, statoAtteso);
	}

	private String statoNelDatabase(int id) {
		return fixture.valore("SELECT stato FROM quarantena.riga_quarantena WHERE id = ?", String.class, id);
	}

	// ---- GET -----------------------------------------------------------------------------------------------------

	@Test
	void elenco_tutteLeRighe_inOrdineDiNumero_conLaRigaDaNovecentododici() throws Exception {
		JsonNode righe = albero(chiama(ANOMALIE, COMMERCIALE, 200));
		assertThat(righe).hasSize(5);
		for (int i = 0; i < 5; i++) {
			assertThat(righe.get(i).path("id").asInt()).isEqualTo(i + 1);
		}
		JsonNode prima = righe.get(0);
		assertThat(prima.path("fonte").asString()).isEqualTo("visite_stand_2025");
		assertThat(prima.path("riga_grezza").asString()).isEqualTo("P1-A02,2025-12-19,08:00,912");
		assertThat(prima.path("regola").asString()).isEqualTo("Q-VIS-01");
		assertThat(prima.path("motivo").asString()).contains("912 scansioni");
		assertThat(prima.path("proposta").asString()).contains("escludere la riga");
		assertThat(prima.path("stato").asString()).isEqualTo("da_gestire");
		assertThat(prima.has("gestita_da")).as("una riga da gestire non ha chi l'ha gestita").isFalse();
		assertThat(prima.has("gestita_il")).isFalse();
	}

	@Test
	void elenco_unaRigaGiaGestita_diceChiEQuando() throws Exception {
		JsonNode gestita = albero(chiama(ANOMALIE, AMMINISTRATORE, 200)).get(4);
		assertThat(gestita.path("stato").asString()).isEqualTo("corretta");
		assertThat(gestita.path("gestita_da").asString()).isEqualTo(COMMERCIALE);
		assertThat(gestita.path("gestita_il").asString()).isEqualTo("2026-11-10T08:30:00Z");
	}

	@Test
	void elenco_unaRigaSenzaProposta_nonHaIlCampo() throws Exception {
		JsonNode senzaProposta = albero(chiama(ANOMALIE, COMMERCIALE, 200)).get(3);
		assertThat(senzaProposta.path("regola").asString()).isEqualTo("Q-API-02");
		assertThat(senzaProposta.has("proposta")).isFalse();
	}

	@Test
	void elenco_filtroPerStato() throws Exception {
		assertThat(albero(chiama(ANOMALIE + "?stato=da_gestire", COMMERCIALE, 200))).hasSize(4);
		JsonNode corrette = albero(chiama(ANOMALIE + "?stato=corretta", COMMERCIALE, 200));
		assertThat(corrette).hasSize(1);
		assertThat(corrette.get(0).path("id").asInt()).isEqualTo(5);
		assertThat(albero(chiama(ANOMALIE + "?stato=esclusa", COMMERCIALE, 200))).isEmpty();
	}

	@Test
	void elenco_filtroPerFonte_ePerStatoEFonteInsieme() throws Exception {
		JsonNode visite = albero(chiama(ANOMALIE + "?fonte=visite_stand_2025", COMMERCIALE, 200));
		assertThat(visite).hasSize(2);
		assertThat(albero(chiama(ANOMALIE + "?fonte=commerciale", COMMERCIALE, 200))).hasSize(2);
		JsonNode daGestire = albero(chiama(ANOMALIE + "?fonte=commerciale&stato=da_gestire", COMMERCIALE, 200));
		assertThat(daGestire).hasSize(1);
		assertThat(daGestire.get(0).path("id").asInt()).isEqualTo(3);
		assertThat(albero(chiama(ANOMALIE + "?fonte=non_esiste", COMMERCIALE, 200))).isEmpty();
	}

	@Test
	void elenco_filtriVuoti_sonoComeNessunFiltro() throws Exception {
		assertThat(albero(chiama(ANOMALIE + "?stato=&fonte=", COMMERCIALE, 200))).hasSize(5);
	}

	@Test
	void elenco_statoNonValido_422() throws Exception {
		assertThat(errore(chiama(ANOMALIE + "?stato=chiusa", COMMERCIALE, 422))).isEqualTo("Stato non valido.");
	}

	// ---- PATCH ---------------------------------------------------------------------------------------------------

	@Test
	void escludere_registraStato_chiESuAnche_laNota() throws Exception {
		JsonNode r = albero(aggiorna("1", COMMERCIALE, "{\"stato\":\"esclusa\",\"nota\":\"Test del dispositivo\"}", 200));
		assertThat(r.path("id").asInt()).isEqualTo(1);
		assertThat(r.path("stato").asString()).isEqualTo("esclusa");
		assertThat(r.path("gestita_da").asString()).isEqualTo(COMMERCIALE);
		assertThat(r.path("gestita_il").asString()).isNotEmpty();
		assertThat(r.path("regola").asString()).isEqualTo("Q-VIS-01");
		assertThat(statoNelDatabase(1)).isEqualTo("esclusa");
		assertThat(fixture.valore("SELECT nota FROM quarantena.riga_quarantena WHERE id = 1", String.class))
				.isEqualTo("Test del dispositivo");
		assertThat(fixture.valore("SELECT u.email FROM quarantena.riga_quarantena q JOIN accesso.utente u ON u.id_utente = q.gestita_da WHERE q.id = 1",
				String.class)).isEqualTo(COMMERCIALE);
	}

	@Test
	void correggere_senzaNota_lAmministratore() throws Exception {
		JsonNode r = albero(aggiorna("3", AMMINISTRATORE, "{\"stato\":\"corretta\"}", 200));
		assertThat(r.path("stato").asString()).isEqualTo("corretta");
		assertThat(r.path("gestita_da").asString()).isEqualTo(AMMINISTRATORE);
		assertThat(fixture.valore("SELECT nota FROM quarantena.riga_quarantena WHERE id = 3", String.class)).isNull();
	}

	@Test
	void dopoLaGestione_laRigaNonCompareTraLeDaGestire_eNonSiCancellaNienteNeNelGrezzo() throws Exception {
		int righeDopo = fixture.valore("SELECT count(*)::int FROM quarantena.riga_quarantena", Integer.class);
		aggiorna("2", COMMERCIALE, "{\"stato\":\"esclusa\"}", 200);
		assertThat(albero(chiama(ANOMALIE + "?stato=da_gestire", COMMERCIALE, 200))).hasSize(3);
		assertThat(fixture.valore("SELECT count(*)::int FROM quarantena.riga_quarantena", Integer.class)).isEqualTo(righeDopo);
	}

	@Test
	void unaRigaGiaGestita_nonSiCambia_409_eRestaCom_era() throws Exception {
		assertThat(errore(aggiorna("5", COMMERCIALE, "{\"stato\":\"esclusa\"}", 409))).isEqualTo("La riga è già stata gestita.");
		assertThat(statoNelDatabase(5)).isEqualTo("corretta");
		assertThat(fixture.valore("SELECT nota FROM quarantena.riga_quarantena WHERE id = 5", String.class))
				.isEqualTo("Data trovata in contabilità");
	}

	@Test
	void gestireDueVolte_laSeconda_409_eLaPrimaResta() throws Exception {
		aggiorna("4", COMMERCIALE, "{\"stato\":\"esclusa\",\"nota\":\"prima\"}", 200);
		assertThat(errore(aggiorna("4", AMMINISTRATORE, "{\"stato\":\"corretta\",\"nota\":\"seconda\"}", 409)))
				.isEqualTo("La riga è già stata gestita.");
		assertThat(statoNelDatabase(4)).isEqualTo("esclusa");
		assertThat(fixture.valore("SELECT nota FROM quarantena.riga_quarantena WHERE id = 4", String.class)).isEqualTo("prima");
	}

	@Test
	void anomaliaCheNonEsiste_404() throws Exception {
		assertThat(errore(aggiorna("999", COMMERCIALE, "{\"stato\":\"esclusa\"}", 404))).isEqualTo("Anomalia non trovata.");
		assertThat(errore(aggiorna("abc", COMMERCIALE, "{\"stato\":\"esclusa\"}", 404))).isEqualTo("Anomalia non trovata.");
	}

	@Test
	void statoNonValido_422_eLaRigaNonCambia() throws Exception {
		for (String corpo : new String[] { "{\"stato\":\"da_gestire\"}", "{\"stato\":\"chiusa\"}", "{\"stato\":\"\"}", "{\"nota\":\"solo nota\"}", "{}" }) {
			assertThat(errore(aggiorna("1", COMMERCIALE, corpo, 422))).as(corpo).isEqualTo("Stato non valido.");
		}
		assertThat(statoNelDatabase(1)).isEqualTo("da_gestire");
	}

	@Test
	void corpoCheNonESonJson_422() throws Exception {
		aggiorna("1", COMMERCIALE, "non è json", 422);
		assertThat(statoNelDatabase(1)).isEqualTo("da_gestire");
	}

	@Test
	void ordineDegliErrori_primaIl404_poiIl422_poiIl409() throws Exception {
		assertThat(errore(aggiorna("999", COMMERCIALE, "{\"stato\":\"chiusa\"}", 404))).isEqualTo("Anomalia non trovata.");
		assertThat(errore(aggiorna("5", COMMERCIALE, "{\"stato\":\"chiusa\"}", 422))).isEqualTo("Stato non valido.");
	}

	// ---- Ruoli ---------------------------------------------------------------------------------------------------

	@Test
	void staffEdEspositore_403_inLetturaEInScrittura() throws Exception {
		for (String email : new String[] { STAFF, ESPOSITORE }) {
			MvcResult lettura = accedi(email).get(ANOMALIE);
			assertThat(lettura.getResponse().getStatus()).as("GET come " + email + ": " + corpo(lettura)).isEqualTo(403);
			assertThat(errore(corpo(lettura))).isEqualTo(MSG_RUOLO_NON_AMMESSO);
			MvcResult scrittura = accedi(email).esegui(patch(ANOMALIE + "/1").contentType(MediaType.APPLICATION_JSON).content("{\"stato\":\"esclusa\"}"));
			assertThat(scrittura.getResponse().getStatus()).as("PATCH come " + email + ": " + corpo(scrittura)).isEqualTo(403);
		}
		assertThat(statoNelDatabase(1)).as("nessuna modifica da chi non può").isEqualTo("da_gestire");
	}

	@Test
	void senzaChiaveNeUtente_401() throws Exception {
		chiama(ANOMALIE, "", "", 401);
	}

	private static String errore(String corpo) {
		return albero(corpo).path("errore").asString();
	}
}
