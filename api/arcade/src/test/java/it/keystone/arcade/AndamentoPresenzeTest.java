package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * {@code GET /api/presenze/andamento} (M7 - T6): la curva della giornata per il cruscotto dello staff. Non è nella
 * specifica (non passa dal connector). Le letture sono le stesse di {@code PresenzeTest}: P1 alle 10:02, 10:07 e 14:30;
 * P2 alle 10:30 e 11:00. A 4 ore il picco è 4, alle 11:00.
 */
class AndamentoPresenzeTest extends ProvaFiera {

	private static final String GIORNO = "2025-12-20";
	private static final String ANDAMENTO = "/api/presenze/andamento?giorno=" + GIORNO;

	@BeforeEach
	void treLettureAP1EDueAP2() throws Exception {
		leggiUnGiorno("reale", "V");
	}

	private void leggiUnGiorno(String origine, String prefisso) throws Exception {
		manda(lettura(prefisso + "-1", "T-INT-1", "P1-Nord", GIORNO + "T10:02:00+01:00", "OK", origine),
				lettura(prefisso + "-2", "T-INT-2", "P1-Sud", GIORNO + "T10:07:00+01:00", "OK", origine),
				lettura(prefisso + "-3", "T-INT-3", "P2-Ovest", GIORNO + "T10:30:00+01:00", "OK", origine),
				lettura(prefisso + "-4", "T-INT-4", "P2-Ovest", GIORNO + "T11:00:00+01:00", "OK", origine),
				lettura(prefisso + "-5", "T-INT-5", "P1-Nord", GIORNO + "T14:30:00+01:00", "OK", origine));
	}

	private JsonNode leggi(String indirizzo, int statoAtteso) throws Exception {
		MvcResult esito = accedi(STAFF).get(indirizzo);
		assertThat(esito.getResponse().getStatus()).as(corpo(esito)).isEqualTo(statoAtteso);
		return albero(corpo(esito));
	}

	private static JsonNode punto(JsonNode risposta, String ora) {
		for (JsonNode p : risposta.path("punti")) {
			if (p.path("istante").asString().equals(GIORNO + "T" + ora + ":00+01:00")) {
				return p;
			}
		}
		throw new AssertionError("manca il punto delle " + ora);
	}

	@Test
	void unGiornoPassato_tuttaLaGiornata_unPuntoOgniCinqueMinuti() throws Exception {
		JsonNode r = leggi(ANDAMENTO, 200);
		assertThat(r.path("giorno").asString()).isEqualTo(GIORNO);
		assertThat(r.path("origine").asString()).isEqualTo("reale");
		assertThat(r.path("ora_dati").asString()).as("per un giorno passato è il picco")
				.isEqualTo(GIORNO + "T11:00:00+01:00");
		assertThat(r.path("padiglioni")).hasSize(3);
		assertThat(r.path("padiglioni").get(0).path("padiglione").asString()).isEqualTo("P1");
		assertThat(r.path("padiglioni").get(0).path("nome").asString()).isEqualTo("Padiglione di prova 1");
		assertThat(r.path("chiusura").asString()).as("da kpi.parametro, per l'asse del grafico").isEqualTo("19:00");
		// Dalle 10:00 alle 19:00, ogni 5 minuti.
		assertThat(r.path("punti")).hasSize(109);
		assertThat(r.path("punti").get(0).path("istante").asString()).isEqualTo(GIORNO + "T10:00:00+01:00");
		assertThat(punto(r, "10:05").path("totale").asInt()).isEqualTo(1);
		JsonNode picco = punto(r, "11:00");
		assertThat(picco.path("totale").asInt()).isEqualTo(4);
		assertThat(picco.path("per_padiglione").path("P1").asInt()).isEqualTo(2);
		assertThat(picco.path("per_padiglione").path("P2").asInt()).isEqualTo(2);
		assertThat(picco.path("per_padiglione").path("P3").asInt()).as("nessuna lettura: zero").isZero();
		assertThat(punto(r, "19:00").path("totale").asInt()).as("alla chiusura").isZero();
	}

	@Test
	void ilMassimoDellaCurva_eIlPiccoDellePresenze() throws Exception {
		JsonNode andamento = leggi(ANDAMENTO, 200);
		JsonNode presenze = leggi("/api/presenze?giorno=" + GIORNO, 200);
		int massimo = 0;
		for (JsonNode p : andamento.path("punti")) {
			massimo = Math.max(massimo, p.path("totale").asInt());
		}
		assertThat(massimo).isEqualTo(presenze.path("picco").path("presenti").asInt());
		assertThat(andamento.path("ora_dati").asString()).isEqualTo(presenze.path("picco").path("istante").asString());
	}

	@Test
	void colSimulatore_laCurvaSiFermaAllUltimaLettura() throws Exception {
		JsonNode reale = leggi(ANDAMENTO, 200);
		leggiUnGiorno("simulatore", "S");
		assertThat(leggi(ANDAMENTO, 200)).as("i dati reali non cambiano").isEqualTo(reale);

		JsonNode simulato = leggi(ANDAMENTO + "&origine=simulatore", 200);
		assertThat(simulato.path("ora_dati").asString()).isEqualTo(GIORNO + "T14:30:00+01:00");
		// Dopo l'ultima lettura non si disegna niente: sarebbe una previsione.
		JsonNode punti = simulato.path("punti");
		assertThat(punti).hasSize(55);
		assertThat(punti.get(54).path("istante").asString()).isEqualTo(GIORNO + "T14:30:00+01:00");
	}

	@Test
	void gliErroriSonoQuelliDellePresenze() throws Exception {
		assertThat(leggi("/api/presenze/andamento?giorno=2026-12-18", 404).path("errore").asString())
				.isEqualTo("Nessun dato per il giorno richiesto.");
		assertThat(leggi("/api/presenze/andamento?giorno=ieri", 422).path("errore").asString())
				.isEqualTo("Giorno non valido.");
		assertThat(leggi(ANDAMENTO + "&origine=finta", 422).path("errore").asString())
				.isEqualTo("Origine non valida: reale o simulatore.");
	}

	@Test
	void soloStaffEAmministratore() throws Exception {
		assertThat(accedi(ESPOSITORE).get(ANDAMENTO).getResponse().getStatus()).as("espositore").isEqualTo(403);
		assertThat(chiamaConLaChiave(get(ANDAMENTO), COMMERCIALE).getResponse().getStatus()).as("commerciale")
				.isEqualTo(403);
		assertThat(chiamaConLaChiave(get(ANDAMENTO), AMMINISTRATORE).getResponse().getStatus()).as("amministratore")
				.isEqualTo(200);
		assertThat(mvc.perform(get(ANDAMENTO)).andReturn().getResponse().getStatus()).as("senza login").isEqualTo(401);
	}
}
