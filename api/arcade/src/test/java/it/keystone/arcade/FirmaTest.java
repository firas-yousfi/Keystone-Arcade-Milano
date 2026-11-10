package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * {@code POST /api/contratti/{id}/firma}: registra la data e chi ha chiuso la vendita, mette lo stand «venduto» e
 * scrive le scadenze di acconto e saldo. Il saldo del 2026 scade il 18/11; la data limite delle vendite è il 3/12.
 */
class FirmaTest extends ProvaVendita {

	@Test
	void firmaDelPreventivoDiControllo_registraDataEChiusore_eLeDueScadenze() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();

		JsonNode c = albero(firma(id, COMMERCIALE, "{\"data_firma\":\"2026-11-12\"}", 200));
		assertThat(c.path("stato").asString()).isEqualTo("firmato");
		assertThat(c.path("data_firma").asString()).isEqualTo("2026-11-12");
		assertThat(c.path("chiusore").asString()).as("chi ha chiuso la vendita: l'utente dell'email").isEqualTo(COMMERCIALE);
		assertThat(c.path("imponibile_eur").decimalValue()).isEqualByComparingTo("30704.40");

		// Acconto 30% di 30.704,40 = 9.211,32; saldo per differenza = 21.493,08. Firma + 15 giorni (27/11) cadrebbe dopo il
		// saldo (18/11): le scadenze sono entrambe 27/11 (risposta C8 del 5/11).
		JsonNode pagamenti = c.path("pagamenti");
		assertThat(pagamenti).hasSize(2);
		pagamento(pagamenti.get(0), "acconto", "2026-11-27", "9211.32");
		pagamento(pagamenti.get(1), "saldo", "2026-11-27", "21493.08");
		assertThat(c.path("righe")).hasSize(4);
	}

	@Test
	void conUnaFirmaPresto_l_accontoScadePrimaDelSaldo() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		JsonNode c = albero(firma(id, COMMERCIALE, "{\"data_firma\":\"2026-10-01\"}", 200));
		pagamento(c.path("pagamenti").get(0), "acconto", "2026-10-16", "9211.32");
		pagamento(c.path("pagamenti").get(1), "saldo", "2026-11-18", "21493.08");
	}

	@Test
	void laFirmaRegistraChiHaChiusoNelDatabase_eLoStandDiventaVenduto() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		firma(id, AMMINISTRATORE, "{\"data_firma\":\"2026-11-12\"}", 200);

		assertThat(statoNelDatabase(id)).isEqualTo("firmato");
		assertThat(fixture.valore("SELECT u.email FROM commerciale.contratto c JOIN accesso.utente u ON u.id_utente = c.chiusore "
				+ "WHERE c.id_contratto = ?", String.class, id)).isEqualTo(AMMINISTRATORE);
		assertThat(fixture.valore("SELECT data_firma::text FROM commerciale.contratto WHERE id_contratto = ?", String.class, id))
				.isEqualTo("2026-11-12");
		assertThat(statoDelloStand("P1-A07")).isEqualTo("venduto");
		assertThat(conta("commerciale.pagamento WHERE id_contratto = '" + id + "'")).isEqualTo(2);
	}

	@Test
	void senzaCorpo_laDataEOggi_conLaDataDelServer() throws Exception {
		fixture.esegui("UPDATE pulito.edizione SET data_limite_vendite = NULL WHERE anno = 2026");
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		JsonNode c = albero(firma(id, COMMERCIALE, null, 200));
		String oggi = fixture.valore("SELECT (now() AT TIME ZONE 'Europe/Rome')::date::text", String.class);
		assertThat(c.path("data_firma").asString()).isEqualTo(oggi);
	}

	@Test
	void dopoLaFirma_unSecondoPreventivoSulloStessoStand_409() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		firma(id, COMMERCIALE, "{\"data_firma\":\"2026-11-12\"}", 200);
		assertThat(errore(creaPreventivo(COMMERCIALE, corpoDiControllo("0.10"), 409)))
				.isEqualTo("Stand già venduto nell'edizione 2026.");
	}

	@Test
	void unContrattoGiaFirmato_409() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		firma(id, COMMERCIALE, "{\"data_firma\":\"2026-11-12\"}", 200);
		assertThat(errore(firma(id, COMMERCIALE, null, 409))).isEqualTo("Contratto già firmato.");
		assertThat(errore(firma("C2026-0001", COMMERCIALE, null, 409))).isEqualTo("Contratto già firmato.");
		assertThat(conta("commerciale.pagamento WHERE id_contratto = '" + id + "'")).as("le scadenze non si scrivono due volte")
				.isEqualTo(2);
	}

	@Test
	void unPreventivoInApprovazione_nonSiFirma_409() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		assertThat(errore(firma(id, COMMERCIALE, null, 409))).isEqualTo("Il preventivo è in approvazione: non si può firmare.");
		assertThat(statoNelDatabase(id)).isEqualTo("in approvazione");
		assertThat(conta("commerciale.pagamento WHERE id_contratto = '" + id + "'")).isZero();
	}

	@Test
	void unContrattoAnnullatoOUnaBozza_409() throws Exception {
		assertThat(errore(firma("C2026-0004", COMMERCIALE, null, 409))).isEqualTo("Il contratto è annullato: non si può firmare.");
		assertThat(errore(firma("C2026-0005", COMMERCIALE, null, 409))).isEqualTo("Il preventivo è una bozza: non si può firmare.");
	}

	@Test
	void unPreventivoScaduto_409() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		fixture.esegui("UPDATE commerciale.contratto SET creato_il = now() - interval '31 days' WHERE id_contratto = ?", id);
		assertThat(errore(firma(id, COMMERCIALE, "{\"data_firma\":\"2026-11-12\"}", 409))).isEqualTo("Preventivo scaduto");
		assertThat(statoNelDatabase(id)).as("non si firma").isEqualTo("da firmare");
		assertThat(statoDelloStand("P1-A07")).as("lo stand è tornato libero da solo").isEqualTo("libero");
	}

	@Test
	void unPreventivoDi29Giorni_siFirmaAncora_quelloDi31No() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		fixture.esegui("UPDATE commerciale.contratto SET creato_il = now() - interval '29 days' WHERE id_contratto = ?", id);
		firma(id, COMMERCIALE, "{\"data_firma\":\"2026-11-12\"}", 200);
	}

	@Test
	void dopoLaDataLimiteDelleVendite_409_venditeChiuse() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		// La data limite del 2026 è il 3/12 (parametro dell'edizione): il 4/12 le vendite sono chiuse.
		assertThat(errore(firma(id, COMMERCIALE, "{\"data_firma\":\"2026-12-04\"}", 409)))
				.isEqualTo("Vendite chiuse: la data limite è passata.");
		assertThat(statoNelDatabase(id)).as("il preventivo resta da firmare").isEqualTo("da firmare");
		assertThat(conta("commerciale.pagamento WHERE id_contratto = '" + id + "'")).isZero();
		// il 3/12, ultimo giorno, si firma ancora
		JsonNode c = albero(firma(id, COMMERCIALE, "{\"data_firma\":\"2026-12-03\"}", 200));
		pagamento(c.path("pagamenti").get(0), "acconto", "2026-12-18", "9211.32");
	}

	@Test
	void laDataLimiteVieneDalDatabase_nonDalCodice() throws Exception {
		fixture.esegui("UPDATE pulito.edizione SET data_limite_vendite = '2026-11-20' WHERE anno = 2026");
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		assertThat(errore(firma(id, COMMERCIALE, "{\"data_firma\":\"2026-11-21\"}", 409)))
				.isEqualTo("Vendite chiuse: la data limite è passata.");
		firma(id, COMMERCIALE, "{\"data_firma\":\"2026-11-20\"}", 200);
	}

	@Test
	void senzaDataLimite_nonCeNessunLimite() throws Exception {
		fixture.esegui("UPDATE pulito.edizione SET data_limite_vendite = NULL WHERE anno = 2026");
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		firma(id, COMMERCIALE, "{\"data_firma\":\"2026-12-10\"}", 200);
	}

	@Test
	void dataDiFirmaNonValida_422() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		for (String data : new String[] { "2026-13-45", "domani", "12/11/2026", "" }) {
			assertThat(errore(firma(id, COMMERCIALE, "{\"data_firma\":\"" + data + "\"}", 422))).as(data)
					.isEqualTo("Data di firma non valida.");
		}
		assertThat(statoNelDatabase(id)).isEqualTo("da firmare");
	}

	@Test
	void contrattoInesistente_404() throws Exception {
		assertThat(errore(firma("C2026-9999", COMMERCIALE, null, 404))).isEqualTo("Contratto non trovato.");
	}

	@Test
	void staffEdEspositoreNonFirmano_403() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		for (String email : new String[] { STAFF, ESPOSITORE }) {
			MvcResult esito = accedi(email).postJson("/api/contratti/" + id + "/firma", "{}");
			assertThat(esito.getResponse().getStatus()).as(email).isEqualTo(403);
		}
		assertThat(statoNelDatabase(id)).isEqualTo("da firmare");
	}

	private static void pagamento(JsonNode pagamento, String tipo, String scadenza, String importoPrevisto) {
		assertThat(pagamento.path("tipo").asString()).isEqualTo(tipo);
		assertThat(pagamento.path("scadenza").asString()).as("scadenza dell'%s", tipo).isEqualTo(scadenza);
		assertThat(pagamento.path("importo_previsto_eur").decimalValue()).as("importo previsto dell'%s", tipo)
				.isEqualByComparingTo(importoPrevisto);
		assertThat(pagamento.has("pagato_il")).isFalse();
		assertThat(pagamento.has("importo_eur")).isFalse();
	}
}
