package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * {@code POST /api/contratti/{id}/pagamenti}: la data in cui l'acconto o il saldo è stato pagato. Si registrano solo
 * le date (l'importo è facoltativo). Il contratto passa a «acconto pagato» e poi a «saldato»: due stati che non si
 * salvano, si ricavano dalle date. Un pagamento dopo la scadenza si registra e risulta «in ritardo».
 */
class PagamentiTest extends ProvaVendita {

	/** Un contratto firmato il 10/1/2026: l'acconto scade il 25/1, il saldo il 18/11 (15 giorni dopo la firma, prima del saldo). */
	private String contrattoFirmato() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		firma(id, COMMERCIALE, "{\"data_firma\":\"2026-01-10\"}", 200);
		return id;
	}

	@Test
	void l_accontoPagatoInTempo_ilContrattoDiventaAccontoPagato() throws Exception {
		String id = contrattoFirmato();
		JsonNode esito = albero(paga(id, COMMERCIALE, "{\"tipo\":\"acconto\",\"pagato_il\":\"2026-01-20\"}", 201));

		JsonNode pagamento = esito.path("pagamento");
		assertThat(pagamento.path("tipo").asString()).isEqualTo("acconto");
		assertThat(pagamento.path("scadenza").asString()).isEqualTo("2026-01-25");
		assertThat(pagamento.path("pagato_il").asString()).isEqualTo("2026-01-20");
		assertThat(pagamento.path("importo_previsto_eur").decimalValue()).isEqualByComparingTo("9211.32");
		assertThat(pagamento.path("in_ritardo").asBoolean()).isFalse();
		assertThat(pagamento.has("giorni_di_ritardo")).isFalse();
		assertThat(pagamento.has("importo_eur")).as("bastano le date").isFalse();
		assertThat(esito.path("contratto").path("stato").asString()).isEqualTo("acconto pagato");
		assertThat(contratto(id).path("stato").asString()).as("l'elenco lo ricava dalle date").isEqualTo("acconto pagato");
		assertThat(statoNelDatabase(id)).as("nel database resta «firmato»: lo stato non si salva").isEqualTo("firmato");
	}

	@Test
	void ilSaldoPagato_ilContrattoDiventaSaldato() throws Exception {
		String id = contrattoFirmato();
		paga(id, COMMERCIALE, "{\"tipo\":\"acconto\",\"pagato_il\":\"2026-01-20\"}", 201);
		JsonNode esito = albero(paga(id, AMMINISTRATORE, "{\"tipo\":\"saldo\",\"pagato_il\":\"2026-11-10\"}", 201));
		assertThat(esito.path("pagamento").path("tipo").asString()).isEqualTo("saldo");
		assertThat(esito.path("pagamento").path("importo_previsto_eur").decimalValue()).isEqualByComparingTo("21493.08");
		assertThat(esito.path("contratto").path("stato").asString()).isEqualTo("saldato");
		assertThat(esito.path("contratto").path("pagamenti")).hasSize(2);
	}

	@Test
	void unPagamentoDopoLaScadenza_siRegistra_eHaInRitardoVero() throws Exception {
		String id = contrattoFirmato();
		// scadenza 25/1, pagato il 30/1: 5 giorni di ritardo
		JsonNode esito = albero(paga(id, COMMERCIALE, "{\"tipo\":\"acconto\",\"pagato_il\":\"2026-01-30\"}", 201));
		assertThat(esito.path("pagamento").path("in_ritardo").asBoolean()).isTrue();
		assertThat(esito.path("pagamento").path("giorni_di_ritardo").asInt()).isEqualTo(5);

		JsonNode acconto = contratto(id).path("pagamenti").get(0);
		assertThat(acconto.path("in_ritardo").asBoolean()).as("lo dice anche la lettura").isTrue();
		assertThat(acconto.path("giorni_di_ritardo").asInt()).isEqualTo(5);
	}

	@Test
	void unPagamentoNelGiornoDellaScadenza_nonEInRitardo() throws Exception {
		String id = contrattoFirmato();
		JsonNode esito = albero(paga(id, COMMERCIALE, "{\"tipo\":\"acconto\",\"pagato_il\":\"2026-01-25\"}", 201));
		assertThat(esito.path("pagamento").path("in_ritardo").asBoolean()).isFalse();
	}

	@Test
	void unAccontoNonPagatoEScadutoEInRitardo_finoAOggi() throws Exception {
		String id = contrattoFirmato();
		JsonNode acconto = contratto(id).path("pagamenti").get(0);
		assertThat(acconto.has("pagato_il")).isFalse();
		assertThat(acconto.path("in_ritardo").asBoolean()).isTrue();
		int giorni = fixture.valore("SELECT ((now() AT TIME ZONE 'Europe/Rome')::date - DATE '2026-01-25')", Integer.class);
		assertThat(acconto.path("giorni_di_ritardo").asInt()).as("i giorni dalla scadenza a oggi").isEqualTo(giorni);
	}

	@Test
	void l_importoPagatoSiRegistraSeLoMandano() throws Exception {
		String id = contrattoFirmato();
		JsonNode esito = albero(paga(id, COMMERCIALE,
				"{\"tipo\":\"acconto\",\"pagato_il\":\"2026-01-20\",\"importo_eur\":9211.32}", 201));
		assertThat(esito.path("pagamento").path("importo_eur").decimalValue()).isEqualByComparingTo("9211.32");
		assertThat(fixture.valore("SELECT importo_eur::text FROM commerciale.pagamento WHERE id_contratto = ? AND tipo = 'acconto'",
				String.class, id)).isEqualTo("9211.32");
	}

	@Test
	void unPagamentoGiaRegistrato_409() throws Exception {
		String id = contrattoFirmato();
		paga(id, COMMERCIALE, "{\"tipo\":\"acconto\",\"pagato_il\":\"2026-01-20\"}", 201);
		assertThat(errore(paga(id, COMMERCIALE, "{\"tipo\":\"acconto\",\"pagato_il\":\"2026-01-21\"}", 409)))
				.isEqualTo("Il pagamento di questo tipo è già registrato.");
		assertThat(fixture.valore("SELECT pagato_il::text FROM commerciale.pagamento WHERE id_contratto = ? AND tipo = 'acconto'",
				String.class, id)).as("la prima data resta").isEqualTo("2026-01-20");
	}

	@Test
	void unContrattoNonFirmato_409() throws Exception {
		String daFirmare = preventivoDiControllo("0.05").path("id_contratto").asString();
		for (String id : new String[] { daFirmare, "C2026-0003", "C2026-0004", "C2026-0005" }) {
			assertThat(errore(paga(id, COMMERCIALE, "{\"tipo\":\"acconto\",\"pagato_il\":\"2026-01-20\"}", 409))).as(id)
					.isEqualTo("Il contratto non è firmato.");
		}
	}

	@Test
	void senzaDataDiPagamento_422() throws Exception {
		String id = contrattoFirmato();
		assertThat(errore(paga(id, COMMERCIALE, "{\"tipo\":\"acconto\"}", 422))).isEqualTo("Manca la data di pagamento.");
		assertThat(errore(paga(id, COMMERCIALE, "{\"tipo\":\"acconto\",\"pagato_il\":\"\"}", 422)))
				.isEqualTo("Manca la data di pagamento.");
		assertThat(conta("commerciale.pagamento WHERE pagato_il IS NOT NULL AND id_contratto = '" + id + "'")).isZero();
	}

	@Test
	void dataDiPagamentoNonValida_422() throws Exception {
		String id = contrattoFirmato();
		for (String data : new String[] { "2026-02-30", "ieri", "20/01/2026" }) {
			assertThat(errore(paga(id, COMMERCIALE, "{\"tipo\":\"acconto\",\"pagato_il\":\"" + data + "\"}", 422))).as(data)
					.isEqualTo("Data di pagamento non valida.");
		}
	}

	@Test
	void tipoMancanteONonValido_422() throws Exception {
		String id = contrattoFirmato();
		assertThat(errore(paga(id, COMMERCIALE, "{\"pagato_il\":\"2026-01-20\"}", 422)))
				.isEqualTo("Tipo di pagamento non valido: acconto o saldo.");
		assertThat(errore(paga(id, COMMERCIALE, "{\"tipo\":\"caparra\",\"pagato_il\":\"2026-01-20\"}", 422)))
				.isEqualTo("Tipo di pagamento non valido: acconto o saldo.");
	}

	@Test
	void importoNegativo_422() throws Exception {
		String id = contrattoFirmato();
		assertThat(errore(paga(id, COMMERCIALE, "{\"tipo\":\"acconto\",\"pagato_il\":\"2026-01-20\",\"importo_eur\":-5}", 422)))
				.isEqualTo("Importo non valido.");
	}

	@Test
	void contrattoInesistente_404() throws Exception {
		assertThat(errore(paga("C2026-9999", COMMERCIALE, "{\"tipo\":\"acconto\",\"pagato_il\":\"2026-01-20\"}", 404)))
				.isEqualTo("Contratto non trovato.");
	}

	@Test
	void unContrattoFirmatoSenzaScadenze_409_nonSiInventano() throws Exception {
		// C2026-0001 dello scenario di base è firmato; qui gli tolgo i pagamenti che gli dà scenario-vendite.sql
		fixture.esegui("DELETE FROM commerciale.pagamento WHERE id_contratto = 'C2026-0001'");
		assertThat(errore(paga("C2026-0001", COMMERCIALE, "{\"tipo\":\"acconto\",\"pagato_il\":\"2026-01-20\"}", 409)))
				.isEqualTo("Il contratto non ha le scadenze dei pagamenti.");
	}

	@Test
	void staffEdEspositoreNonRegistranoPagamenti_403() throws Exception {
		String id = contrattoFirmato();
		for (String email : new String[] { STAFF, ESPOSITORE }) {
			MvcResult esito = accedi(email).postJson("/api/contratti/" + id + "/pagamenti",
					"{\"tipo\":\"acconto\",\"pagato_il\":\"2026-01-20\"}");
			assertThat(esito.getResponse().getStatus()).as(email).isEqualTo(403);
		}
	}
}
