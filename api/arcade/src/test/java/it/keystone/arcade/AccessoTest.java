package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Il controllo dell'accesso: senza chiave 401, con la chiave ma senza un utente noto 403, e ogni ruolo vede solo
 * le operazioni che la matrice ruolo × dato (M1 - T3) gli concede.
 */
class AccessoTest extends ProvaBase {

	@Test
	void senzaChiaveNeEmail_401() throws Exception {
		String corpo = chiama("/api/io", null, null, 401);
		assertThat(albero(corpo).path("errore").asString()).isEqualTo(MSG_NON_AUTENTICATO);
	}

	@Test
	void senzaChiaveMaConEmailGiusta_401() throws Exception {
		String corpo = chiama("/api/io", null, COMMERCIALE, 401);
		assertThat(albero(corpo).path("errore").asString()).isEqualTo(MSG_NON_AUTENTICATO);
	}

	@Test
	void conChiaveSbagliata_401_ancheConUnUtenteVero() throws Exception {
		String corpo = chiama("/api/io", chiaveGiusta + "x", COMMERCIALE, 401);
		assertThat(albero(corpo).path("errore").asString()).isEqualTo(MSG_NON_AUTENTICATO);
	}

	@Test
	void conChiaveSbagliata_laRispostaNonDiceSeLUtenteEsiste() throws Exception {
		// Con la chiave sbagliata un'email vera e una inventata hanno la stessa risposta: il database non si interroga.
		String conUtenteVero = chiama("/api/io", "chiave-sbagliata", COMMERCIALE, 401);
		String conUtenteFinto = chiama("/api/io", "chiave-sbagliata", "nessuno@esempio.test", 401);
		assertThat(conUtenteVero).isEqualTo(conUtenteFinto);
	}

	@Test
	void conChiaveGiustaSenzaEmail_401() throws Exception {
		String corpo = chiama("/api/io", chiaveGiusta, null, 401);
		assertThat(albero(corpo).path("errore").asString()).isEqualTo(MSG_NON_AUTENTICATO);
	}

	@Test
	void conChiaveGiustaEEmailSoloDiSpazi_401() throws Exception {
		chiama("/api/io", chiaveGiusta, "   ", 401);
	}

	@Test
	void utenteSconosciuto_403() throws Exception {
		String corpo = chiama("/api/io", "nessuno@esempio.test", 403);
		assertThat(albero(corpo).path("errore").asString()).isEqualTo(MSG_UTENTE_SCONOSCIUTO);
	}

	@Test
	void utenteDisattivato_403() throws Exception {
		String corpo = chiama("/api/io", DISATTIVATO, 403);
		assertThat(albero(corpo).path("errore").asString()).isEqualTo(MSG_UTENTE_SCONOSCIUTO);
	}

	@Test
	void l_emailSiRiconoscePurcheDifferisceSoloPerLeMaiuscole() throws Exception {
		String corpo = chiama("/api/io", "Commerciale@ESEMPIO.test", 200);
		assertThat(albero(corpo).path("email").asString()).isEqualTo(COMMERCIALE);
	}

	@Test
	void staffEdEspositoreNonEntranoConLaChiaveDelConnector_403() throws Exception {
		// La chiave vale solo per amministratore e commerciale: staff ed espositore entrano dal web con la password.
		// Con la loro email e la chiave ricevono lo stesso 403 di un'email sconosciuta, così chi ha la chiave non può
		// spacciarsi per un espositore né scoprire chi è staff.
		for (String email : new String[] { STAFF, ESPOSITORE, ESPOSITORE_B, STAFF_NUOVO }) {
			for (String percorso : new String[] { "/api/io", "/api/listino", "/api/stand", "/api/espositori" }) {
				String corpo = chiama(percorso, email, 403);
				assertThat(albero(corpo).path("errore").asString()).as("%s su %s", email, percorso)
						.isEqualTo(MSG_UTENTE_SCONOSCIUTO);
			}
		}
	}

	@Test
	void amministratoreECommercialeLeggonoLeTreOperazioni() throws Exception {
		for (String email : new String[] { AMMINISTRATORE, COMMERCIALE }) {
			for (String percorso : new String[] { "/api/listino", "/api/stand", "/api/espositori" }) {
				chiama(percorso, email, 200);
			}
		}
	}

	@Test
	void percorsoSconosciuto_404_conIlCorpoDellaSpecifica() throws Exception {
		MvcResult esito = chiamaLibera(get("/api/non-esiste"));
		assertThat(esito.getResponse().getStatus()).isEqualTo(404);
		assertThat(albero(esito.getResponse().getContentAsString(StandardCharsets.UTF_8)).path("errore").asString())
				.isEqualTo("Risorsa non trovata.");
	}

	@Test
	void indirizzoBase_mostraLaPaginaDIngresso_eL_apiSconosciutaResta404() throws Exception {
		// Senza chiave né sessione, come da una finestra privata. MockMvc non segue l'inoltro da «/» a index.html:
		// si controlla che «/» porti lì, e i link si leggono da /index.html.
		MvcResult base = mvc.perform(get("/")).andReturn();
		assertThat(base.getResponse().getStatus()).isEqualTo(200);
		assertThat(base.getResponse().getForwardedUrl()).isEqualTo("index.html");

		MvcResult pagina = mvc.perform(get("/index.html")).andReturn();
		assertThat(pagina.getResponse().getStatus()).isEqualTo(200);
		assertThat(pagina.getResponse().getContentAsString(StandardCharsets.UTF_8)).contains("href=\"accedi.html\"",
				"href=\"gestione.html\"", "href=\"portale.html\"", "href=\"cruscotto.html\"");

		MvcResult api = chiamaLibera(get("/api/non-esiste"));
		assertThat(api.getResponse().getStatus()).isEqualTo(404);
		assertThat(albero(api.getResponse().getContentAsString(StandardCharsets.UTF_8)).path("errore").asString())
				.isEqualTo("Risorsa non trovata.");
	}

	@Test
	void laPaginaDIngressoELaHomePubblicaDellAffollamento_senzaArcadeCss() throws Exception {
		// M9 - T24: la variante F, con il suo CSS e il suo script; arcade.css resta alle pagine interne.
		String pagina = mvc.perform(get("/index.html")).andReturn().getResponse()
				.getContentAsString(StandardCharsets.UTF_8);
		assertThat(pagina).contains("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">",
				"href=\"css/comune.css\"", "href=\"css/affollamento.css\"",
				"<script type=\"module\" src=\"js/affollamento.js\">",
				"Anteprima con dati simulati, non è la situazione reale")
				.doesNotContain("arcade.css", "href=\"#\"");
		for (String risorsa : new String[] { "/css/comune.css", "/css/affollamento.css", "/js/affollamento.js" }) {
			assertThat(mvc.perform(get(risorsa)).andReturn().getResponse().getStatus()).as(risorsa).isEqualTo(200);
		}
	}

	@Test
	void iCaratteriDellaHomeSonoPubbliciENonScrivonoCookie() throws Exception {
		// M9 - T27: i caratteri stanno sotto /css/ (pubblico come il CSS), con la loro licenza OFL; niente da internet.
		for (String carattere : new String[] { "orbitron-700", "orbitron-900", "chakra-petch-400", "chakra-petch-500",
				"chakra-petch-600", "chakra-petch-700", "press-start-2p-400" }) {
			String percorso = "/css/caratteri/" + carattere + ".woff2";
			MvcResult esito = mvc.perform(get(percorso)).andReturn();
			assertThat(esito.getResponse().getStatus()).as(percorso).isEqualTo(200);
			assertThat(esito.getResponse().getHeaders("Set-Cookie")).as(percorso).isEmpty();
		}
		assertThat(mvc.perform(get("/css/caratteri/OFL.txt")).andReturn().getResponse()
				.getContentAsString(StandardCharsets.UTF_8)).contains("SIL OPEN FONT LICENSE Version 1.1");
		// I caratteri li dichiara comune.css, che caricano tutte le pagine; affollamento.css non prende niente da fuori.
		assertThat(mvc.perform(get("/css/comune.css")).andReturn().getResponse()
				.getContentAsString(StandardCharsets.UTF_8)).contains("url(\"caratteri/orbitron-900.woff2\")")
				.doesNotContain("http://", "https://");
		assertThat(mvc.perform(get("/css/affollamento.css")).andReturn().getResponse()
				.getContentAsString(StandardCharsets.UTF_8)).doesNotContain("url(", "http://", "https://");
	}

	@Test
	void loScriptDellaHomeNonMandaMaiAllAccesso() throws Exception {
		// La home è pubblica: nessuna risposta dell'API, nemmeno un 401, porta su accedi.html.
		String script = mvc.perform(get("/js/affollamento.js")).andReturn().getResponse()
				.getContentAsString(StandardCharsets.UTF_8);
		assertThat(script).contains("/api/affollamento").doesNotContain("accedi.html", "PAGINA_DI_ACCESSO",
				"location.replace", "location.href", "location.assign");
	}

	@Test
	void laHomeSenzaAccessoNonScriveCookie() throws Exception {
		// Il piede dice «Questa pagina non usa cookie»: né la pagina né i suoi file ne scrivono a chi non ha l'accesso.
		for (String percorso : new String[] { "/", "/index.html", "/css/comune.css", "/css/affollamento.css",
				"/js/affollamento.js", "/js/api.js" }) {
			MvcResult esito = mvc.perform(get(percorso)).andReturn();
			assertThat(esito.getResponse().getHeaders("Set-Cookie")).as(percorso).isEmpty();
		}
	}

	@Test
	void metodoNonAmmesso_405_conIlCorpoDellaSpecifica() throws Exception {
		MvcResult esito = chiamaLibera(post("/api/io"));
		assertThat(esito.getResponse().getStatus()).isEqualTo(405);
		assertThat(albero(esito.getResponse().getContentAsString(StandardCharsets.UTF_8)).path("errore").asString())
				.isEqualTo("Metodo non consentito per questo percorso.");
	}

	@Test
	void unaChiamataSenzaChiaveNonDiceSeIlPercorsoEsiste_401() throws Exception {
		MvcResult esito = mvc.perform(get("/api/non-esiste")).andReturn();
		assertThat(esito.getResponse().getStatus()).isEqualTo(401);
	}
}
