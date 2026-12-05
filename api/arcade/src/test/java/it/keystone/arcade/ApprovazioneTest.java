package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * {@code POST /api/contratti/{id}/approvazione}: l'esito dell'approvazione di uno sconto oltre il 10%. Solo
 * l'amministratore. Il commento è sempre obbligatorio (decisione del 6/11). Un preventivo rifiutato si annulla: lo
 * stand torna libero e l'app riapre il preventivo come bozza e ne crea uno nuovo (decisione di Firas, 10/11).
 */
class ApprovazioneTest extends ProvaVendita {

	@Test
	void approvato_unPreventivoAl15PassaDaInApprovazioneADaFirmare_eSiPuoFirmare() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		assertThat(firma(id, COMMERCIALE, null, 409)).contains("in approvazione");

		JsonNode c = albero(approva(id, AMMINISTRATORE, esito("approvato", "Sconto concordato con la direzione."), 200));
		assertThat(c.path("id_contratto").asString()).isEqualTo(id);
		assertThat(c.path("stato").asString()).isEqualTo("da firmare");
		assertThat(c.path("imponibile_eur").decimalValue()).isEqualByComparingTo("28998.60");
		assertThat(statoNelDatabase(id)).isEqualTo("da firmare");

		JsonNode firmato = albero(firma(id, COMMERCIALE, "{\"data_firma\":\"2026-11-12\"}", 200));
		assertThat(firmato.path("stato").asString()).isEqualTo("firmato");
	}

	@Test
	void l_esitoRegistraChiHaApprovatoEIlCommento() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		approva(id, AMMINISTRATORE, esito("approvato", "Va bene."), 200);
		assertThat(fixture.valore("SELECT approvato_da FROM commerciale.contratto WHERE id_contratto = ?", String.class, id))
				.as("se non lo dice il corpo, è l'utente che chiama").isEqualTo(AMMINISTRATORE);
		assertThat(fixture.valore("SELECT commento_approvazione FROM commerciale.contratto WHERE id_contratto = ?",
				String.class, id)).isEqualTo("Va bene.");
	}

	@Test
	void l_approvatoreIndicatoNelCorpoSiRegistra() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		approva(id, AMMINISTRATORE,
				"{\"esito\":\"approvato\",\"commento\":\"Ok.\",\"approvato_da\":\"direttore.commerciale@esempio.test\"}", 200);
		assertThat(fixture.valore("SELECT approvato_da FROM commerciale.contratto WHERE id_contratto = ?", String.class, id))
				.isEqualTo("direttore.commerciale@esempio.test");
	}

	@Test
	void unIndirizzoDelDirettoreCheNonEUnIndirizzo_422() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		String corpo = approva(id, AMMINISTRATORE,
				"{\"esito\":\"approvato\",\"commento\":\"Ok.\",\"approvato_da\":\"non un indirizzo\"}", 422);
		assertThat(errore(corpo)).isEqualTo("Indirizzo dell'approvatore non valido.");
		assertThat(statoNelDatabase(id)).isEqualTo("in approvazione");
	}

	@Test
	void rifiutato_ilPreventivoSiAnnulla_loStandTornaLibero_eSiPuoCrearneUnoNuovo() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		assertThat(statoDelloStand("P1-A07")).isEqualTo("in preventivo");

		JsonNode c = albero(approva(id, AMMINISTRATORE, esito("rifiutato", "Sconto troppo alto, proporre il 10%."), 200));
		assertThat(c.path("stato").asString()).isEqualTo("annullato");
		assertThat(statoNelDatabase(id)).isEqualTo("annullato");
		assertThat(fixture.valore("SELECT commento_approvazione FROM commerciale.contratto WHERE id_contratto = ?",
				String.class, id)).isEqualTo("Sconto troppo alto, proporre il 10%.");
		assertThat(statoDelloStand("P1-A07")).isEqualTo("libero");

		// l'app lo riapre come bozza e lo rimanda con uno sconto che non richiede approvazione
		JsonNode nuovo = albero(creaPreventivo(COMMERCIALE, corpoDiControllo("0.10"), 201));
		assertThat(nuovo.path("stato").asString()).isEqualTo("da firmare");
		assertThat(nuovo.path("id_contratto").asString()).isNotEqualTo(id);
	}

	@Test
	void unPreventivoRifiutatoNonSiPuoFirmare() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		approva(id, AMMINISTRATORE, esito("rifiutato", "No."), 200);
		assertThat(errore(firma(id, COMMERCIALE, null, 409))).isEqualTo("Il contratto è annullato: non si può firmare.");
	}

	@Test
	void senzaCommento_422_siaConApprovatoSiaConRifiutato() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		for (String esito : new String[] { "approvato", "rifiutato" }) {
			assertThat(errore(approva(id, AMMINISTRATORE, esito(esito, null), 422))).as(esito).isEqualTo("Il commento è obbligatorio.");
			assertThat(errore(approva(id, AMMINISTRATORE, esito(esito, ""), 422))).as(esito + " vuoto").isEqualTo("Il commento è obbligatorio.");
			assertThat(errore(approva(id, AMMINISTRATORE, esito(esito, "   "), 422))).as(esito + " di spazi")
					.isEqualTo("Il commento è obbligatorio.");
		}
		assertThat(statoNelDatabase(id)).as("non è cambiato niente").isEqualTo("in approvazione");
	}

	@Test
	void esitoMancanteONonValido_422() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		assertThat(errore(approva(id, AMMINISTRATORE, "{\"commento\":\"Ok.\"}", 422)))
				.isEqualTo("Esito non valido: approvato o rifiutato.");
		assertThat(errore(approva(id, AMMINISTRATORE, esito("forse", "Ok."), 422)))
				.isEqualTo("Esito non valido: approvato o rifiutato.");
		assertThat(statoNelDatabase(id)).isEqualTo("in approvazione");
	}

	@Test
	void unPreventivoCheNonEInApprovazione_409() throws Exception {
		// da firmare (sconto 5%), firmato (C2026-0001), annullato (C2026-0004), bozza (C2026-0005)
		String daFirmare = preventivoDiControllo("0.05").path("id_contratto").asString();
		for (String id : new String[] { daFirmare, "C2026-0001", "C2026-0004", "C2026-0005" }) {
			assertThat(errore(approva(id, AMMINISTRATORE, esito("approvato", "Ok."), 409))).as(id)
					.isEqualTo("Il preventivo non è in approvazione.");
		}
		assertThat(statoNelDatabase(daFirmare)).isEqualTo("da firmare");
	}

	@Test
	void l_esitoSiRegistraUnaVoltaSola_laSecondaVolta409() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		approva(id, AMMINISTRATORE, esito("approvato", "Ok."), 200);
		assertThat(errore(approva(id, AMMINISTRATORE, esito("rifiutato", "Ripensamento."), 409)))
				.isEqualTo("Il preventivo non è in approvazione.");
		assertThat(statoNelDatabase(id)).isEqualTo("da firmare");
	}

	@Test
	void unPreventivoScaduto_nonSiApprova_409() throws Exception {
		// C2026-0003: «in approvazione», creato 40 giorni fa
		assertThat(errore(approva("C2026-0003", AMMINISTRATORE, esito("approvato", "Ok."), 409))).isEqualTo("Preventivo scaduto");
		assertThat(statoNelDatabase("C2026-0003")).isEqualTo("in approvazione");
	}

	@Test
	void contrattoInesistente_404() throws Exception {
		assertThat(errore(approva("C2026-9999", AMMINISTRATORE, esito("approvato", "Ok."), 404))).isEqualTo("Contratto non trovato.");
	}

	@Test
	void soloL_amministratore_ilCommerciale403_eNonCambiaNiente() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		assertThat(errore(approva(id, COMMERCIALE, esito("approvato", "Ok."), 403))).isEqualTo(MSG_RUOLO_NON_AMMESSO);
		MvcResult esitoStaff = accedi(STAFF).postJson("/api/contratti/" + id + "/approvazione", esito("approvato", "Ok."));
		assertThat(esitoStaff.getResponse().getStatus()).isEqualTo(403);
		assertThat(statoNelDatabase(id)).isEqualTo("in approvazione");
	}
}
