package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/**
 * {@code GET /api/contratti}: contratti e preventivi con righe, pagamenti, scadenze e l'etichetta «in ritardo», con i
 * filtri {@code edizione}, {@code stato}, {@code id_espositore}, {@code codice_stand} e {@code id_contratto}.
 * Ogni risposta si controlla contro la specifica.
 */
class ContrattiTest extends ProvaVendita {

	@Test
	void senzaFiltri_tuttiITreAnni_lBozzaNonCe_ordinatiPerCodice() throws Exception {
		JsonNode elenco = albero(chiama("/api/contratti", COMMERCIALE, 200));
		assertThat(ids(elenco)).as("la bozza C2026-0005 esiste solo nell'app: l'API non la mostra")
				.containsExactly("C2025-0001", "C2025-0002", "C2025-0003", "C2026-0001", "C2026-0002", "C2026-0003", "C2026-0004");
	}

	@Test
	void unContrattoSaldato_conRighePagamentiEdEspositore() throws Exception {
		JsonNode c = contratto("C2025-0001");
		assertThat(c.path("edizione").asInt()).isEqualTo(2025);
		assertThat(c.path("stato").asString()).as("saldo pagato: «saldato»").isEqualTo("saldato");
		assertThat(c.path("codice_stand").asString()).isEqualTo("P1-A01");
		assertThat(c.path("id_espositore").asString()).isEqualTo("ESP001");
		assertThat(c.path("espositore").path("ragione_sociale").asString()).isEqualTo("Azienda di prova 1");
		assertThat(c.path("espositore").path("email_referente").asString()).as("serve ai flussi di M5")
				.isEqualTo("referente1@esempio.test");
		assertThat(c.path("rinnovo").asBoolean()).isFalse();
		assertThat(c.path("sconto_pct").decimalValue()).isEqualByComparingTo("0");
		assertThat(c.path("imponibile_listino_eur").decimalValue()).isEqualByComparingTo("14040.00");
		assertThat(c.path("imponibile_eur").decimalValue()).isEqualByComparingTo("14040.00");
		assertThat(c.path("data_firma").asString()).isEqualTo("2025-09-12");
		assertThat(c.has("chiusore")).as("vuoto nei contratti storici").isFalse();

		assertThat(c.path("righe")).hasSize(2);
		assertThat(c.path("righe").get(0).path("codice_voce").asString()).isEqualTo("SPAZIO-P1");
		assertThat(c.path("righe").get(0).path("quantita").asInt()).isEqualTo(64);
		assertThat(c.path("righe").get(0).path("importo_eur").decimalValue()).isEqualByComparingTo("11520.00");
		assertThat(c.path("righe").get(1).path("riga").asInt()).isEqualTo(2);

		JsonNode acconto = c.path("pagamenti").get(0);
		assertThat(acconto.path("tipo").asString()).isEqualTo("acconto");
		assertThat(acconto.path("scadenza").asString()).isEqualTo("2025-09-27");
		assertThat(acconto.path("pagato_il").asString()).isEqualTo("2025-10-02");
		assertThat(acconto.path("importo_previsto_eur").decimalValue()).isEqualByComparingTo("4212.00");
		assertThat(acconto.path("in_ritardo").asBoolean()).as("pagato dopo la scadenza").isTrue();
		assertThat(acconto.path("giorni_di_ritardo").asInt()).isEqualTo(5);
		JsonNode saldo = c.path("pagamenti").get(1);
		assertThat(saldo.path("tipo").asString()).isEqualTo("saldo");
		assertThat(saldo.path("in_ritardo").asBoolean()).isTrue();
		assertThat(saldo.path("giorni_di_ritardo").asInt()).isEqualTo(10);
		assertThat(saldo.has("importo_eur")).as("nei file i pagamenti hanno solo le date").isFalse();
	}

	@Test
	void unSaldoNonPagatoEScaduto_inRitardoFinoAOggi_eLAccontoInTempoNo() throws Exception {
		JsonNode c = contratto("C2025-0002");
		assertThat(c.path("stato").asString()).isEqualTo("acconto pagato");
		JsonNode acconto = c.path("pagamenti").get(0);
		assertThat(acconto.path("in_ritardo").asBoolean()).as("pagato un giorno prima della scadenza").isFalse();
		assertThat(acconto.has("giorni_di_ritardo")).isFalse();
		JsonNode saldo = c.path("pagamenti").get(1);
		assertThat(saldo.has("pagato_il")).isFalse();
		assertThat(saldo.path("in_ritardo").asBoolean()).as("scaduto il 19/11/2025 e non pagato").isTrue();
		int giorni = fixture.valore("SELECT ((now() AT TIME ZONE 'Europe/Rome')::date - DATE '2025-11-19')", Integer.class);
		assertThat(saldo.path("giorni_di_ritardo").asInt()).isEqualTo(giorni);
	}

	@Test
	void unContrattoFirmatoConLeScadenzeLontane_firmato_nonInRitardo() throws Exception {
		JsonNode c = contratto("C2026-0001");
		assertThat(c.path("stato").asString()).isEqualTo("firmato");
		for (JsonNode pagamento : c.path("pagamenti")) {
			assertThat(pagamento.path("in_ritardo").asBoolean()).isFalse();
			assertThat(pagamento.has("giorni_di_ritardo")).isFalse();
		}
	}

	@Test
	void unPreventivo_haLeRigheEIPagamentiVuoti_conLaValidita_eLIvaAParte() throws Exception {
		JsonNode c = contratto("C2026-0002");
		assertThat(c.path("stato").asString()).isEqualTo("da firmare");
		assertThat(c.path("righe")).hasSize(1);
		assertThat(c.path("pagamenti")).isEmpty();
		assertThat(c.has("valido_fino_al")).as("dalla 1.2.0 anche nell'elenco, per ogni preventivo non firmato").isTrue();
		assertThat(c.path("aliquota_iva").decimalValue()).as("dalla 1.3.0 in ogni contratto").isEqualByComparingTo("0.22");
		assertThat(c.path("iva_eur").decimalValue()).isEqualByComparingTo("8800.00");
		assertThat(c.path("totale_con_iva_eur").decimalValue()).isEqualByComparingTo("48800.00");
	}

	@Test
	void unPreventivoCreatoOra_siLeggeComeGliAltri_conLeSueRighe() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		JsonNode c = contratto(id);
		assertThat(c.path("stato").asString()).isEqualTo("in approvazione");
		assertThat(c.path("righe")).hasSize(4);
		assertThat(c.path("imponibile_eur").decimalValue()).isEqualByComparingTo("28998.60");
	}

	@Test
	void filtroPerEdizione() throws Exception {
		assertThat(ids(albero(chiama("/api/contratti?edizione=2025", COMMERCIALE, 200))))
				.containsExactly("C2025-0001", "C2025-0002", "C2025-0003");
		assertThat(ids(albero(chiama("/api/contratti?edizione=2024", COMMERCIALE, 200)))).isEmpty();
	}

	@Test
	void filtroPerStato_ancheQuelliCheSiRicavanoDalleDate() throws Exception {
		assertThat(ids(albero(chiama("/api/contratti?stato=saldato", COMMERCIALE, 200)))).containsExactly("C2025-0001");
		assertThat(ids(albero(chiama("/api/contratti?stato=acconto pagato", COMMERCIALE, 200)))).containsExactly("C2025-0002");
		assertThat(ids(albero(chiama("/api/contratti?stato=firmato", COMMERCIALE, 200)))).containsExactly("C2026-0001");
		assertThat(ids(albero(chiama("/api/contratti?stato=da firmare", COMMERCIALE, 200)))).containsExactly("C2026-0002");
		assertThat(ids(albero(chiama("/api/contratti?stato=in approvazione", COMMERCIALE, 200)))).containsExactly("C2026-0003");
		assertThat(ids(albero(chiama("/api/contratti?stato=annullato", COMMERCIALE, 200))))
				.containsExactly("C2025-0003", "C2026-0004");
	}

	@Test
	void filtroPerEspositore_ePerStand() throws Exception {
		assertThat(ids(albero(chiama("/api/contratti?id_espositore=ESP002", COMMERCIALE, 200))))
				.containsExactly("C2025-0002", "C2026-0002", "C2026-0003");
		assertThat(ids(albero(chiama("/api/contratti?codice_stand=P1-A01", COMMERCIALE, 200))))
				.containsExactly("C2025-0001", "C2026-0001");
	}

	@Test
	void unSoloContrattoConId_eIFiltriSiCombinano() throws Exception {
		assertThat(ids(albero(chiama("/api/contratti?id_contratto=C2026-0002", COMMERCIALE, 200)))).containsExactly("C2026-0002");
		assertThat(ids(albero(chiama("/api/contratti?edizione=2026&id_espositore=ESP002", COMMERCIALE, 200))))
				.containsExactly("C2026-0002", "C2026-0003");
		assertThat(ids(albero(chiama("/api/contratti?edizione=2026&id_espositore=ESP002&stato=in approvazione", AMMINISTRATORE,
				200)))).containsExactly("C2026-0003");
	}

	@Test
	void unIdCheNonEsiste_404_glialtriFiltriSenzaRisultati_elencoVuoto() throws Exception {
		assertThat(errore(chiama("/api/contratti?id_contratto=C2026-9999", COMMERCIALE, 404))).isEqualTo("Contratto non trovato.");
		assertThat(ids(albero(chiama("/api/contratti?id_espositore=ESP999", COMMERCIALE, 200)))).isEmpty();
		assertThat(ids(albero(chiama("/api/contratti?stato=non-esiste", COMMERCIALE, 200)))).isEmpty();
	}

	@Test
	void unaEdizioneChePuoNonEsserci_nonNumerica_404() throws Exception {
		assertThat(errore(chiama("/api/contratti?edizione=abc", COMMERCIALE, 404))).isEqualTo("Edizione non trovata.");
	}

	@Test
	void ilContrattoDi2024SenzaEspositore_siLegge_senzaIdEEspositore() throws Exception {
		fixture.esegui("UPDATE commerciale.contratto SET id_espositore = NULL WHERE id_contratto = 'C2025-0002'");
		JsonNode c = contratto("C2025-0002");
		assertThat(c.has("id_espositore")).isFalse();
		assertThat(c.has("espositore")).isFalse();
	}

	private static List<String> ids(JsonNode elenco) {
		List<String> ids = new ArrayList<>();
		for (JsonNode contratto : elenco) {
			ids.add(contratto.path("id_contratto").asString());
		}
		return ids;
	}
}
