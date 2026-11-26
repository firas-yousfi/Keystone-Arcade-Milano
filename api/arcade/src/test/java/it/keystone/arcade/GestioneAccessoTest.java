package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Chi entra nella pagina «Gestione»: amministratore e commerciale con la password, dal web; mai con la chiave del
 * connector. Dopo troppe password sbagliate si aspetta.
 */
class GestioneAccessoTest extends ProvaGestione {

	private static final String UTENTI = "/web/gestione/utenti";
	private static final String LISTINO = "/web/gestione/listino/2026";

	@Test
	void amministratoreECommercialeConLaPassword_entranoDalWeb() throws Exception {
		assertThat(attesa(entra(AMMINISTRATORE).get("/web/sessione"), 200).path("ruolo").asString())
				.isEqualTo("amministratore");
		assertThat(attesa(entra(COMMERCIALE).get("/web/sessione"), 200).path("ruolo").asString()).isEqualTo("commerciale");
	}

	@Test
	void senzaPassword_ilWebNonLiFaEntrare_ilConnectorSi() throws Exception {
		attesa(new SessioneWeb(mvc).accedi(AMMINISTRATORE, "qualunque cosa"), 401);
		chiama("/api/listino", AMMINISTRATORE, 200);
	}

	@Test
	void senzaSessione401() throws Exception {
		assertThat(mvc.perform(get(UTENTI)).andReturn().getResponse().getStatus()).isEqualTo(401);
		assertThat(mvc.perform(get(LISTINO)).andReturn().getResponse().getStatus()).isEqualTo(401);
	}

	// La chiave del connector sta in Power Apps e nei flussi: non deve bastare per amministrare utenti e listino.
	@Test
	void laChiaveDelConnectorNonApreLaGestione() throws Exception {
		// Anche quando l'amministratore ha una password e nel database potrebbe entrare.
		darePassword(AMMINISTRATORE);
		for (String percorso : new String[] { UTENTI, LISTINO, "/web/gestione/destinatari" }) {
			MvcResult esito = chiamaConLaChiave(get(percorso), AMMINISTRATORE);
			assertThat(esito.getResponse().getStatus()).as(percorso).isIn(401, 403);
			assertThat(esito.getResponse().getContentAsString()).doesNotContain("@esempio.test");
		}
	}

	@Test
	void ilCommercialeApreIlListino_maNonGliUtenti() throws Exception {
		SessioneWeb commerciale = entra(COMMERCIALE);
		assertThat(commerciale.get(LISTINO).getResponse().getStatus()).isEqualTo(200);
		attesa(commerciale.get(UTENTI), 403);
		attesa(commerciale.get("/web/gestione/destinatari"), 403);
		attesa(commerciale.get("/web/gestione/edizioni"), 403);
	}

	@Test
	void staffEdEspositoreNonApronoNiente() throws Exception {
		for (String email : new String[] { STAFF, ESPOSITORE }) {
			SessioneWeb sessione = accedi(email);
			attesa(sessione.get(UTENTI), 403);
			attesa(sessione.get(LISTINO), 403);
		}
	}

	@Test
	void chiVieneDisattivatoOCambiaRuolo_perdeSubitoLaGestione() throws Exception {
		SessioneWeb amministratore = entra(AMMINISTRATORE);
		attesa(amministratore.get(UTENTI), 200);
		fixture.esegui("UPDATE accesso.utente SET attivo = false WHERE email = ?", AMMINISTRATORE);
		attesa(amministratore.get(UTENTI), 403);
		fixture.esegui("UPDATE accesso.utente SET attivo = true, codice_ruolo = 'commerciale' WHERE email = ?",
				AMMINISTRATORE);
		attesa(amministratore.get(UTENTI), 403);
	}

	// Una sessione web dura ore: le operazioni di vendita non devono restare aperte a chi non è più in servizio.
	@Test
	void chiVieneDisattivato_perdeSubitoAncheLeOperazioniDiVendita() throws Exception {
		SessioneWeb commerciale = entra(COMMERCIALE);
		attesa(commerciale.get("/api/contratti"), 200);
		fixture.esegui("UPDATE accesso.utente SET attivo = false WHERE email = ?", COMMERCIALE);
		attesa(commerciale.get("/api/contratti"), 403);
		attesa(commerciale.get("/api/listino"), 403);
		attesa(commerciale.postJson("/api/preventivi", "{}"), 403);
	}

	@Test
	void conLaPasswordTemporanea_primaSiCambia() throws Exception {
		darePassword(AMMINISTRATORE);
		fixture.esegui("UPDATE accesso.utente SET deve_cambiare_password = true WHERE email = ?", AMMINISTRATORE);
		SessioneWeb sessione = accedi(AMMINISTRATORE);
		assertThat(attesa(sessione.get(UTENTI), 403).path("errore").asString()).isEqualTo(MSG_PASSWORD_DA_CAMBIARE);
		attesa(sessione.postJson("/web/password", "{\"password_attuale\":\"" + FixtureDatabase.passwordDi(AMMINISTRATORE)
				+ "\",\"password_nuova\":\"una password nuova lunga\"}"), 204);
		attesa(sessione.get(UTENTI), 200);
		// L'utente del connector con la password temporanea continua a usare l'app.
		fixture.esegui("UPDATE accesso.utente SET deve_cambiare_password = true WHERE email = ?", AMMINISTRATORE);
		chiama("/api/listino", AMMINISTRATORE, 200);
	}

	@Test
	void senzaTokenCsrfNonSiScrive() throws Exception {
		SessioneWeb amministratore = entra(AMMINISTRATORE);
		MvcResult esito = amministratore.postJsonSenzaToken(UTENTI,
				"{\"email\":\"x@esempio.test\",\"nome\":\"X\",\"ruolo\":\"staff\"}");
		assertThat(attesa(esito, 403).path("errore").asString()).isEqualTo(MSG_RICHIESTA_NON_VALIDA);
		assertThat(conta("accesso.utente WHERE email = 'x@esempio.test'")).isZero();
	}

	@Test
	void dopoCinquePasswordSbagliate_anchequellaGiustaAspetta() throws Exception {
		darePassword(AMMINISTRATORE);
		darePassword(COMMERCIALE);
		for (int i = 0; i < 5; i++) {
			attesa(new SessioneWeb(mvc).accedi(AMMINISTRATORE, "sbagliata " + i), 401);
		}
		MvcResult bloccato = new SessioneWeb(mvc).accedi(AMMINISTRATORE.toUpperCase(),
				FixtureDatabase.passwordDi(AMMINISTRATORE));
		assertThat(attesa(bloccato, 429).path("errore").asString()).isEqualTo("Troppi tentativi: riprova fra 15 minuti.");
		accedi(COMMERCIALE);
	}
}
