package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * Il login di staff ed espositori (decisione del 3/11, M7 - T1): email e password, una sessione con un cookie, la
 * protezione dalla CSRF, l'uscita. E il contrario: chi non deve entrare, e le richieste che non devono creare
 * una sessione.
 */
class LoginWebTest extends ProvaBase {

	@Autowired
	Environment ambiente;

	@Test
	void loginGiusto_staff_rispondeConIlRuoloELaSessione() throws Exception {
		SessioneWeb sessione = new SessioneWeb(mvc);
		MvcResult esito = sessione.accedi(STAFF, FixtureDatabase.passwordDi(STAFF));

		assertThat(esito.getResponse().getStatus()).isEqualTo(200);
		JsonNode utente = albero(corpo(esito));
		assertThat(utente.path("nome").asString()).isEqualTo("Staff di prova");
		assertThat(utente.path("email").asString()).isEqualTo(STAFF);
		assertThat(utente.path("ruolo").asString()).isEqualTo("staff");
		assertThat(utente.path("deve_cambiare_password").asBoolean()).isFalse();
		assertThat(utente.has("id_espositore")).isFalse();
		assertThat(sessione.haUnaSessione()).as("il login apre una sessione").isTrue();
		assertThat(corpo(esito)).doesNotContain("bcrypt").doesNotContain("password_hash");
	}

	@Test
	void loginGiusto_espositore_haIlSuoEspositore() throws Exception {
		MvcResult esito = new SessioneWeb(mvc).accedi(ESPOSITORE, FixtureDatabase.passwordDi(ESPOSITORE));
		assertThat(esito.getResponse().getStatus()).isEqualTo(200);
		assertThat(albero(corpo(esito)).path("id_espositore").asString()).isEqualTo("ESP001");
	}

	@Test
	void dopoIlLogin_laPaginaPuoSubitoCambiareQualcosa_ilTokenCsrfEGiaNuovo() throws Exception {
		SessioneWeb sessione = accedi(ESPOSITORE);
		// Una richiesta che cambia qualcosa subito dopo il login, senza altre richieste prima: il login ha
		// già scritto il cookie del token nuovo. Qui non cambia niente (password sbagliata): basta che non sia 403 CSRF.
		MvcResult esito = sessione.postJson("/web/password", "{\"password_attuale\":\"x\",\"password_nuova\":\"y\"}");
		assertThat(esito.getResponse().getStatus()).isEqualTo(422);
	}

	@Test
	void passwordSbagliata_401_senzaSessione() throws Exception {
		SessioneWeb sessione = new SessioneWeb(mvc);
		MvcResult esito = sessione.accedi(STAFF, "una password sbagliata");
		assertThat(esito.getResponse().getStatus()).isEqualTo(401);
		assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo(MSG_CREDENZIALI);
		assertThat(sessione.haUnaSessione()).as("un login fallito non apre nessuna sessione").isFalse();
		// ... e infatti dopo non si entra
		assertThat(sessione.get("/api/io").getResponse().getStatus()).isEqualTo(401);
	}

	@Test
	void utenteSconosciuto_haLaStessaRispostaDellaPasswordSbagliata() throws Exception {
		MvcResult sbagliata = new SessioneWeb(mvc).accedi(STAFF, "una password sbagliata");
		MvcResult sconosciuto = new SessioneWeb(mvc).accedi("nessuno@esempio.test", "una password qualunque");
		assertThat(sconosciuto.getResponse().getStatus()).isEqualTo(401);
		assertThat(corpo(sconosciuto)).as("non si scopre quali email esistono").isEqualTo(corpo(sbagliata));
	}

	@Test
	void chiNonDeveEntrareDalWebHaSempreLaStessaRisposta_401() throws Exception {
		// disattivato, password in chiaro nel database, amministratore e commerciale (non hanno password)
		for (String email : List.of(STAFF_DISATTIVATO, STAFF_IN_CHIARO, AMMINISTRATORE, COMMERCIALE, DISATTIVATO)) {
			// la password giusta di chi la ha, una a caso per gli altri
			String password = email.equals(STAFF_DISATTIVATO) ? FixtureDatabase.passwordDi(email)
					: "in-chiaro-di-prova";
			MvcResult esito = new SessioneWeb(mvc).accedi(email, password);
			assertThat(esito.getResponse().getStatus()).as("login di %s", email).isEqualTo(401);
			assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo(MSG_CREDENZIALI);
		}
	}

	@Test
	void unaPasswordSalvataSenzaBcrypt_nonVieneMaiAccettata() throws Exception {
		// Nel database c'è «{noop}in-chiaro-di-prova»: Spring Security la accetterebbe, noi no (solo bcrypt).
		MvcResult esito = new SessioneWeb(mvc).accedi(STAFF_IN_CHIARO, "in-chiaro-di-prova");
		assertThat(esito.getResponse().getStatus()).isEqualTo(401);
	}

	@Test
	void loginSenzaTokenCsrf_403() throws Exception {
		SessioneWeb sessione = new SessioneWeb(mvc);
		MvcResult esito = sessione.postModuloSenzaToken("/web/login", "email", STAFF, "password",
				FixtureDatabase.passwordDi(STAFF));
		assertThat(esito.getResponse().getStatus()).isEqualTo(403);
		assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo(MSG_RICHIESTA_NON_VALIDA);
		assertThat(sessione.haUnaSessione()).isFalse();
	}

	@Test
	void loginConUnTokenCsrfSbagliato_403() throws Exception {
		MvcResult esito = mvc.perform(post("/web/login").param("email", STAFF)
				.param("password", FixtureDatabase.passwordDi(STAFF)).header("X-XSRF-TOKEN", "inventato")
				.cookie(new jakarta.servlet.http.Cookie("XSRF-TOKEN", "un-altro-token"))).andReturn();
		assertThat(esito.getResponse().getStatus()).isEqualTo(403);
	}

	@Test
	void ilLoginCambiaL_identificatoreDellaSessione() throws Exception {
		// Un attaccante prepara una sessione e la fa usare alla vittima: dopo il login quell'identificatore non vale più.
		MockHttpSession dellAttaccante = new MockHttpSession();
		String idPrima = dellAttaccante.getId();
		SessioneWeb sessione = new SessioneWeb(mvc);
		sessione.usaSessione(dellAttaccante);
		MvcResult esito = sessione.accedi(STAFF, FixtureDatabase.passwordDi(STAFF));
		assertThat(esito.getResponse().getStatus()).isEqualTo(200);
		assertThat(sessione.idSessione()).isNotEqualTo(idPrima);
	}

	@Test
	void sessione_senzaLogin_401_epreparaIlCookieDelToken() throws Exception {
		MvcResult esito = mvc.perform(get("/web/sessione")).andReturn();
		assertThat(esito.getResponse().getStatus()).isEqualTo(401);
		assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo(MSG_NON_AUTENTICATO);
		List<String> cookieScritti = esito.getResponse().getHeaders("Set-Cookie");
		String cookieCsrf = cookieScritti.stream().filter(c -> c.startsWith("XSRF-TOKEN=")).findFirst().orElseThrow();
		assertThat(cookieCsrf).contains("Secure").doesNotContain("HttpOnly");
		jakarta.servlet.http.Cookie cookie = esito.getResponse().getCookie("XSRF-TOKEN");
		assertThat(cookie.getAttribute("SameSite")).isEqualTo("Strict");
		assertThat(cookie.getSecure()).isTrue();
		assertThat(cookie.isHttpOnly()).as("JavaScript deve poterlo leggere").isFalse();
		assertThat(esito.getRequest().getSession(false)).as("nemmeno una sessione").isNull();
	}

	@Test
	void sessione_dopoIlLogin_200_conLoStatoDelCambioPassword() throws Exception {
		JsonNode utente = albero(accediEChiedi(ESPOSITORE, "/web/sessione"));
		assertThat(utente.path("email").asString()).isEqualTo(ESPOSITORE);
		assertThat(utente.path("deve_cambiare_password").asBoolean()).isFalse();
	}

	@Test
	void logout_204_epoiNonSiEntraPiu() throws Exception {
		SessioneWeb sessione = accedi(ESPOSITORE);
		assertThat(sessione.get("/api/io").getResponse().getStatus()).isEqualTo(200);

		MvcResult uscita = sessione.postModulo("/web/logout");
		assertThat(uscita.getResponse().getStatus()).isEqualTo(204);
		assertThat(sessione.haUnaSessione()).as("la sessione è chiusa").isFalse();
		assertThat(sessione.get("/api/io").getResponse().getStatus()).isEqualTo(401);
	}

	@Test
	void logoutSenzaTokenCsrf_403() throws Exception {
		SessioneWeb sessione = accedi(ESPOSITORE);
		MvcResult uscita = sessione.postModuloSenzaToken("/web/logout");
		assertThat(uscita.getResponse().getStatus()).isEqualTo(403);
		assertThat(sessione.get("/api/io").getResponse().getStatus()).as("ancora dentro").isEqualTo(200);
	}

	@Test
	void unaChiamataDelConnectorNonCreaSessioneNeCookie() throws Exception {
		MvcResult esito = mvc.perform(get("/api/io").header("X-Api-Key", chiaveGiusta).header("X-Utente-Email", COMMERCIALE))
				.andReturn();
		assertThat(esito.getResponse().getStatus()).isEqualTo(200);
		assertThat(esito.getRequest().getSession(false)).as("nessuna sessione").isNull();
		assertThat(esito.getResponse().getHeaders("Set-Cookie")).as("nessun cookie").isEmpty();
	}

	@Test
	void unaRispostaNonAutenticataNonCreaSessioneNeCookie() throws Exception {
		MvcResult esito = mvc.perform(get("/api/io")).andReturn();
		assertThat(esito.getResponse().getStatus()).isEqualTo(401);
		assertThat(esito.getRequest().getSession(false)).isNull();
		assertThat(esito.getResponse().getHeaders("Set-Cookie")).isEmpty();
	}

	@Test
	void ilConnectorNonHaBisognoDelTokenCsrf() throws Exception {
		// POST con la chiave e senza cookie né token: la CSRF non si applica. Arriva all'autorizzazione e al percorso,
		// che risponde per il corpo vuoto (422: manca l'edizione) e non scrive niente; non è fermata con 403.
		MvcResult esito = chiamaConLaChiave(post("/api/preventivi").contentType("application/json").content("{}"),
				COMMERCIALE);
		assertThat(esito.getResponse().getStatus()).isEqualTo(422);
	}

	@Test
	void ilCookieDiSessioneEsoloHttpsNonLeggibileDaJavaScriptSoloStessoSito() {
		assertThat(ambiente.getProperty("server.servlet.session.cookie.name")).isEqualTo("ARCADE_SESSIONE");
		assertThat(ambiente.getProperty("server.servlet.session.cookie.http-only")).isEqualTo("true");
		assertThat(ambiente.getProperty("server.servlet.session.cookie.secure")).isEqualTo("true");
		assertThat(ambiente.getProperty("server.servlet.session.cookie.same-site")).isEqualToIgnoringCase("strict");
		assertThat(ambiente.getProperty("server.servlet.session.tracking-modes")).isEqualTo("cookie");
	}

	private String accediEChiedi(String email, String indirizzo) throws Exception {
		return corpo(accedi(email).get(indirizzo));
	}
}
