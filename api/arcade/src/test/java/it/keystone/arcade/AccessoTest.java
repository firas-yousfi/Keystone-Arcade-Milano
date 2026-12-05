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
