package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * La password temporanea e il suo cambio: chi entra con la password temporanea (decisione del 3/11) può solo
 * cambiarla, uscire e chiedere chi è; le password nel database sono impronte bcrypt, mai in chiaro.
 */
class PasswordWebTest extends ProvaBase {

	private static String corpoCambio(String attuale, String nuova) {
		return "{\"password_attuale\":\"" + attuale + "\",\"password_nuova\":\"" + nuova + "\"}";
	}

	@Test
	void conLaPasswordTemporanea_sipuSoloCambiarla() throws Exception {
		SessioneWeb sessione = accedi(STAFF_NUOVO);
		JsonNode chiSono = albero(corpo(sessione.get("/web/sessione")));
		assertThat(chiSono.path("deve_cambiare_password").asBoolean()).isTrue();
		assertThat(chiSono.path("ruolo").asString()).isEqualTo("staff");

		// chi sono, sì
		assertThat(albero(sessione.chiama("/api/io", 200)).path("ruolo").asString()).isEqualTo("staff");
		// tutto il resto, no, con un messaggio che dice cosa fare
		for (String percorso : new String[] { "/api/presenze", "/api/listino", "/api/stand", "/api/espositori" }) {
			MvcResult esito = sessione.get(percorso);
			assertThat(esito.getResponse().getStatus()).as(percorso).isEqualTo(403);
			assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo(MSG_PASSWORD_DA_CAMBIARE);
		}
	}

	@Test
	void cambioRiuscito_haIlRuoloDiNuovo_eLaPasswordVecchiaNonVale() throws Exception {
		String vecchia = FixtureDatabase.passwordDi(STAFF_NUOVO);
		String improntaPrima = fixture.improntaDi(STAFF_NUOVO);
		SessioneWeb sessione = accedi(STAFF_NUOVO);
		String idPrima = sessione.idSessione();
		String nuova = UUID.randomUUID().toString();

		MvcResult esito = sessione.postJson("/web/password", corpoCambio(vecchia, nuova));
		assertThat(esito.getResponse().getStatus()).as(corpo(esito)).isEqualTo(204);

		// nel database: una impronta nuova, bcrypt, e l'obbligo tolto
		String improntaDopo = fixture.improntaDi(STAFF_NUOVO);
		assertThat(improntaDopo).isNotEqualTo(improntaPrima).startsWith("{bcrypt}$2").doesNotContain(nuova);
		assertThat(fixture.deveCambiarePassword(STAFF_NUOVO)).isFalse();

		// nella sessione: l'identificatore è nuovo e lo staff ha di nuovo il suo ruolo (404 = ammesso, la chiamata
		// arriva con M7 - T4)
		assertThat(sessione.idSessione()).isNotEqualTo(idPrima);
		assertThat(sessione.get("/api/presenze").getResponse().getStatus()).isEqualTo(404);
		assertThat(albero(corpo(sessione.get("/web/sessione"))).path("deve_cambiare_password").asBoolean()).isFalse();

		// la password vecchia non entra più, la nuova sì
		assertThat(new SessioneWeb(mvc).accedi(STAFF_NUOVO, vecchia).getResponse().getStatus()).isEqualTo(401);
		assertThat(new SessioneWeb(mvc).accedi(STAFF_NUOVO, nuova).getResponse().getStatus()).isEqualTo(200);
	}

	@Test
	void ancheChiHaGiaLaPasswordDefinitivaLaPuoCambiare() throws Exception {
		SessioneWeb sessione = accedi(ESPOSITORE);
		String nuova = UUID.randomUUID().toString();
		assertThat(sessione.postJson("/web/password", corpoCambio(FixtureDatabase.passwordDi(ESPOSITORE), nuova))
				.getResponse().getStatus()).isEqualTo(204);
		assertThat(new SessioneWeb(mvc).accedi(ESPOSITORE, nuova).getResponse().getStatus()).isEqualTo(200);
	}

	@Test
	void passwordAttualeSbagliata_422_enonCambiaNiente() throws Exception {
		SessioneWeb sessione = accedi(STAFF_NUOVO);
		String improntaPrima = fixture.improntaDi(STAFF_NUOVO);
		MvcResult esito = sessione.postJson("/web/password", corpoCambio("non è questa", UUID.randomUUID().toString()));
		assertThat(esito.getResponse().getStatus()).isEqualTo(422);
		assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo("La password attuale non è giusta.");
		assertThat(fixture.improntaDi(STAFF_NUOVO)).isEqualTo(improntaPrima);
		assertThat(fixture.deveCambiarePassword(STAFF_NUOVO)).isTrue();
	}

	@Test
	void laPasswordNuovaHaLeSueRegole_422() throws Exception {
		SessioneWeb sessione = accedi(STAFF_NUOVO);
		String attuale = FixtureDatabase.passwordDi(STAFF_NUOVO);

		assertThat(errore(sessione.postJson("/web/password", corpoCambio(attuale, "corta1234"))))
				.isEqualTo("La nuova password deve avere almeno 10 caratteri.");
		assertThat(errore(sessione.postJson("/web/password", corpoCambio(attuale, "a".repeat(73)))))
				.isEqualTo("La nuova password è troppo lunga: al massimo 72 caratteri.");
		assertThat(errore(sessione.postJson("/web/password", corpoCambio(attuale, attuale))))
				.isEqualTo("La nuova password deve essere diversa dall'attuale.");
		assertThat(errore(sessione.postJson("/web/password", "{\"password_attuale\":\"" + attuale + "\"}")))
				.isEqualTo("Mancano la password attuale o la nuova.");
		assertThat(fixture.deveCambiarePassword(STAFF_NUOVO)).as("niente è cambiato").isTrue();
	}

	@Test
	void unaPasswordDi72ByteSiAccetta_unaDi73No() throws Exception {
		SessioneWeb sessione = accedi(STAFF_NUOVO);
		String attuale = FixtureDatabase.passwordDi(STAFF_NUOVO);
		assertThat(sessione.postJson("/web/password", corpoCambio(attuale, "b".repeat(72))).getResponse().getStatus())
				.isEqualTo(204);
	}

	@Test
	void corpoNonJson_400() throws Exception {
		MvcResult esito = accedi(STAFF_NUOVO).postJson("/web/password", "non è json");
		assertThat(esito.getResponse().getStatus()).isEqualTo(400);
		assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo("Richiesta non valida.");
	}

	@Test
	void senzaTokenCsrf_403() throws Exception {
		SessioneWeb sessione = accedi(STAFF_NUOVO);
		MvcResult esito = sessione.postJsonSenzaToken("/web/password",
				corpoCambio(FixtureDatabase.passwordDi(STAFF_NUOVO), UUID.randomUUID().toString()));
		assertThat(esito.getResponse().getStatus()).isEqualTo(403);
		assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo(MSG_RICHIESTA_NON_VALIDA);
		assertThat(fixture.deveCambiarePassword(STAFF_NUOVO)).isTrue();
	}

	@Test
	void senzaSessione_401() throws Exception {
		MvcResult esito = new SessioneWeb(mvc).postJson("/web/password", corpoCambio("x", "y"));
		assertThat(esito.getResponse().getStatus()).isEqualTo(401);
	}

	@Test
	void chiEntraDalConnectorNonHaUnaPasswordDaCambiare_403() throws Exception {
		// Un commerciale con la chiave chiama POST /web/password: non ha password, e non è questo il suo modo di entrare.
		MvcResult esito = chiamaConLaChiave(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
				.post("/web/password").contentType("application/json").content(corpoCambio("x", "yyyyyyyyyyyy")),
				COMMERCIALE);
		assertThat(esito.getResponse().getStatus()).isEqualTo(403);
	}

	@Test
	void leImprontePresentiSonoTutteBcrypt() {
		for (String email : new String[] { STAFF, ESPOSITORE, ESPOSITORE_B, STAFF_NUOVO, STAFF_DISATTIVATO }) {
			assertThat(fixture.improntaDi(email)).as("impronta di %s", email).startsWith("{bcrypt}$2")
					.doesNotContain(FixtureDatabase.passwordDi(email));
		}
	}

	private static String errore(MvcResult esito) throws Exception {
		return albero(corpo(esito)).path("errore").asString();
	}
}
