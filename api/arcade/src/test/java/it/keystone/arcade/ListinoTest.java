package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/** {@code GET /api/listino}: parametri dell'edizione, voci con le disponibilità, condizioni. */
class ListinoTest extends ProvaBase {

	@Test
	void parametriDellEdizione_vengonoDalDatabase() throws Exception {
		JsonNode listino = albero(chiama("/api/listino", COMMERCIALE, 200));
		JsonNode parametri = listino.path("parametri_edizione");
		assertThat(listino.path("edizione").asInt()).isEqualTo(2026);
		assertThat(parametri.path("primo_giorno").asString()).isEqualTo("2026-12-18");
		assertThat(parametri.path("scadenza_saldo").asString()).as("primo giorno meno 30 giorni").isEqualTo("2026-11-18");
		assertThat(parametri.path("data_limite_vendite").asString()).isEqualTo("2026-12-03");
		assertThat(parametri.path("scadenza_prelazione").asString()).isEqualTo("2026-03-31");
		assertThat(parametri.path("validita_preventivo_giorni").asInt()).isEqualTo(30);
		assertThat(parametri.path("soglia_sconto_senza_approvazione").decimalValue()).isEqualByComparingTo("0.10");
		assertThat(parametri.path("aliquota_iva").decimalValue()).isEqualByComparingTo("0.22");
	}

	@Test
	void voci_conTipoDiPrezzoECampiSoloPerLeSponsorizzazioni() throws Exception {
		JsonNode listino = albero(chiama("/api/listino", AMMINISTRATORE, 200));
		assertThat(listino.path("voci")).hasSize(5);
		assertThat(listino.path("condizioni")).hasSize(2);

		JsonNode area = voce(listino, "SPAZIO-P1");
		assertThat(area.path("voce").asString()).isEqualTo("Area espositiva di prova");
		assertThat(area.path("unita").asString()).isEqualTo("m²");
		assertThat(area.path("prezzo_unitario_eur").decimalValue()).isEqualByComparingTo("190.00");
		assertThat(area.has("disponibilita")).as("solo le sponsorizzazioni hanno la disponibilità").isFalse();
		assertThat(area.has("venduti")).isFalse();
		assertThat(area.has("disponibili")).isFalse();

		assertThat(area.has("percentuale")).as("la percentuale c'è solo per le maggiorazioni").isFalse();

		// La maggiorazione è una percentuale sull'area (specifica 1.1.0), non un prezzo in euro.
		JsonNode maggiorazione = voce(listino, "MAGG-ANGOLO");
		assertThat(maggiorazione.has("prezzo_unitario_eur")).as("una percentuale non è un prezzo in euro").isFalse();
		assertThat(maggiorazione.path("percentuale").decimalValue()).isEqualByComparingTo("0.10");
		assertThat(maggiorazione.path("unita").asString()).isEqualTo("% su area");
	}

	@Test
	void soloLeMaggiorazioniHannoLaPercentuale_leCondizioniHannoIlValore() throws Exception {
		JsonNode listino = albero(chiama("/api/listino", COMMERCIALE, 200));
		for (JsonNode voce : listino.path("voci")) {
			boolean maggiorazione = voce.path("codice").asString().startsWith("MAGG-");
			assertThat(voce.has("percentuale")).as("percentuale di %s", voce.path("codice").asString())
					.isEqualTo(maggiorazione);
		}
		for (JsonNode condizione : listino.path("condizioni")) {
			assertThat(condizione.has("percentuale")).isFalse();
		}
	}

	@Test
	void sponsorizzazioni_vendutiEDisponibili_nonContanoPreventiviScadutiAnnullatiEBozze() throws Exception {
		JsonNode listino = albero(chiama("/api/listino", COMMERCIALE, 200));

		// SP-STAGE (1 pacchetto): lo tiene un preventivo valido (C2026-0002, creato 10 giorni fa).
		JsonNode stage = voce(listino, "SP-STAGE");
		assertThat(stage.path("disponibilita").asInt()).isEqualTo(1);
		assertThat(stage.path("venduti").asInt()).isEqualTo(1);
		assertThat(stage.path("disponibili").asInt()).isEqualTo(0);

		// SP-TORNEO (2 pacchetti): conta solo il contratto firmato; il preventivo di 40 giorni fa è scaduto,
		// quello annullato e la bozza non tengono occupato niente.
		JsonNode torneo = voce(listino, "SP-TORNEO");
		assertThat(torneo.path("disponibilita").asInt()).isEqualTo(2);
		assertThat(torneo.path("venduti").asInt()).isEqualTo(1);
		assertThat(torneo.path("disponibili").asInt()).isEqualTo(1);
	}

	@Test
	void condizioni_acconto30PerCentoEPrelazioneSenzaValore() throws Exception {
		JsonNode listino = albero(chiama("/api/listino", COMMERCIALE, 200));
		JsonNode acconto = condizione(listino, "COND-ACCONTO");
		assertThat(acconto.path("valore").decimalValue()).isEqualByComparingTo("0.30");
		assertThat(acconto.path("nota").asString()).isEqualTo("saldo entro 30 giorni prima dell'apertura");
		JsonNode prelazione = condizione(listino, "COND-PRELAZ");
		assertThat(prelazione.has("valore")).as("la prelazione non ha un valore, solo la nota").isFalse();
		assertThat(prelazione.path("nota").asString()).isEqualTo("fino al 31 marzo 2026 sullo stesso stand");
	}

	@Test
	void edizioneEsplicita_2026_comeQuellaPredefinita() throws Exception {
		JsonNode listino = albero(chiama("/api/listino?edizione=2026", COMMERCIALE, 200));
		assertThat(listino.path("edizione").asInt()).isEqualTo(2026);
	}

	@Test
	void edizioneSenzaListino_404() throws Exception {
		// 2025: l'edizione c'è ma nei file esiste solo il Listino_2026.
		assertThat(errore(chiama("/api/listino?edizione=2025", COMMERCIALE, 404)))
				.isEqualTo("Non c'è un listino per l'edizione 2025.");
		assertThat(errore(chiama("/api/listino?edizione=2030", COMMERCIALE, 404)))
				.isEqualTo("Non c'è un listino per l'edizione 2030.");
	}

	@Test
	void edizioneCheNonEUnNumero_404() throws Exception {
		assertThat(errore(chiama("/api/listino?edizione=abc", COMMERCIALE, 404))).isEqualTo("Edizione non trovata.");
	}

	private static JsonNode voce(JsonNode listino, String codice) {
		for (JsonNode voce : listino.path("voci")) {
			if (codice.equals(voce.path("codice").asString())) {
				return voce;
			}
		}
		throw new AssertionError("manca la voce " + codice);
	}

	private static JsonNode condizione(JsonNode listino, String codice) {
		for (JsonNode condizione : listino.path("condizioni")) {
			if (codice.equals(condizione.path("codice").asString())) {
				return condizione;
			}
		}
		throw new AssertionError("manca la condizione " + codice);
	}

	private static String errore(String corpo) {
		return albero(corpo).path("errore").asString();
	}
}
