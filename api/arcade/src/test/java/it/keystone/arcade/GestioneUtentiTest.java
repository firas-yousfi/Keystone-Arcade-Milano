package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/**
 * Le persone vere e i loro utenti li crea il cliente dopo la consegna: aggiungerli e assegnare un ruolo senza toccare
 * il sistema (risposta del 26/11).
 */
class GestioneUtentiTest extends ProvaGestione {

	private static final String UTENTI = "/web/gestione/utenti";

	private SessioneWeb amministratore;

	@BeforeEach
	void entraLAmministratore() throws Exception {
		amministratore = entra(AMMINISTRATORE);
	}

	private JsonNode crea(String email, String ruolo, String idEspositore, int stato) throws Exception {
		String corpo = "{\"email\":\"" + email + "\",\"nome\":\"Persona di prova\",\"ruolo\":\"" + ruolo + "\""
				+ (idEspositore == null ? "" : ",\"id_espositore\":\"" + idEspositore + "\"") + "}";
		return attesa(inviaPost(amministratore, UTENTI, corpo), stato);
	}

	private long idDi(String email) {
		return fixture.valore("SELECT id_utente FROM accesso.utente WHERE email = ?", Long.class, email);
	}

	private String campo(String email, String colonna) {
		return fixture.valore("SELECT " + colonna + "::text FROM accesso.utente WHERE email = ?", String.class, email);
	}

	@Test
	void lElencoDiceChiCe_senzaImpronte() throws Exception {
		JsonNode elenco = attesa(amministratore.get(UTENTI), 200);
		assertThat(elenco.size()).isEqualTo(conta("accesso.utente"));
		assertThat(elenco.toString()).doesNotContain("bcrypt").doesNotContain("password_hash");
		JsonNode espositore = elenco.valueStream().filter(u -> ESPOSITORE.equals(u.path("email").asString())).findFirst()
				.orElseThrow();
		assertThat(espositore.path("ruolo").asString()).isEqualTo("espositore");
		assertThat(espositore.path("id_espositore").asString()).isEqualTo("ESP001");
		assertThat(espositore.path("attivo").asBoolean()).isTrue();
		assertThat(espositore.path("ha_password").asBoolean()).isTrue();
	}

	@Test
	void unUtenteNuovoEntraConLaPasswordTemporanea_eLaCambia() throws Exception {
		JsonNode nuovo = crea("  Nuovo.Staff@Esempio.Test ", "staff", null, 201);
		assertThat(nuovo.path("email").asString()).isEqualTo("nuovo.staff@esempio.test");
		String temporanea = nuovo.path("password_temporanea").asString();
		assertThat(temporanea.length()).isGreaterThanOrEqualTo(16);
		assertThat(campo("nuovo.staff@esempio.test", "password_hash")).startsWith("{bcrypt}").doesNotContain(temporanea);
		SessioneWeb sessione = new SessioneWeb(mvc);
		assertThat(attesa(sessione.accedi("nuovo.staff@esempio.test", temporanea), 200).path("deve_cambiare_password")
				.asBoolean()).isTrue();
	}

	@Test
	void unCommercialeNuovoUsaSubitoLApp() throws Exception {
		crea("nuovo.commerciale@esempio.test", "commerciale", null, 201);
		chiama("/api/listino", "nuovo.commerciale@esempio.test", 200);
	}

	@Test
	void datiSbagliati_422_eEmailGiaUsata_409() throws Exception {
		assertThat(crea("senza-chiocciola", "staff", null, 422).path("errore").asString()).isEqualTo("Email non valida.");
		assertThat(crea("a@esempio.test", "capo", null, 422).path("errore").asString()).isEqualTo(
				"Il ruolo deve essere amministratore, commerciale, staff o espositore.");
		assertThat(crea("a@esempio.test", "espositore", null, 422).path("errore").asString())
				.isEqualTo("Un espositore va collegato al suo espositore.");
		assertThat(crea("a@esempio.test", "staff", "ESP001", 422).path("errore").asString())
				.isEqualTo("Solo un espositore si collega a un espositore.");
		assertThat(crea("a@esempio.test", "espositore", "ESP999", 422).path("errore").asString())
				.isEqualTo("Espositore ESP999 non trovato.");
		attesa(inviaPost(amministratore, UTENTI, "{\"email\":\"a@esempio.test\",\"nome\":\" \",\"ruolo\":\"staff\"}"), 422);
		assertThat(crea(STAFF.toUpperCase(), "staff", null, 409).path("errore").asString())
				.isEqualTo("C'è già un utente con questa email.");
	}

	@Test
	void siCambiaIlRuoloESiDisattiva() throws Exception {
		attesa(inviaPatch(amministratore, UTENTI + "/" + idDi(COMMERCIALE), "{\"ruolo\":\"amministratore\"}"), 200);
		assertThat(campo(COMMERCIALE, "codice_ruolo")).isEqualTo("amministratore");
		attesa(inviaPatch(amministratore, UTENTI + "/" + idDi(ESPOSITORE), "{\"attivo\":false}"), 200);
		assertThat(campo(ESPOSITORE, "attivo")).isEqualTo("false");
		assertThat(campo(ESPOSITORE, "id_espositore")).as("disattivare non tocca il resto").isEqualTo("ESP001");
		attesa(inviaPatch(amministratore, UTENTI + "/" + idDi(ESPOSITORE), "{\"ruolo\":\"staff\",\"attivo\":true}"), 200);
		assertThat(fixture.valore("SELECT id_espositore IS NULL FROM accesso.utente WHERE email = ?", Boolean.class,
				ESPOSITORE)).isTrue();
	}

	// Un utente del connector senza password che passa a un ruolo web ne riceve una, altrimenti non potrebbe entrare.
	@Test
	void chiPassaAUnRuoloWebSenzaPassword_neRiceveUna() throws Exception {
		JsonNode esito = attesa(inviaPatch(amministratore, UTENTI + "/" + idDi(COMMERCIALE), "{\"ruolo\":\"staff\"}"), 200);
		assertThat(esito.path("password_temporanea").asString()).isNotBlank();
		assertThat(campo(COMMERCIALE, "deve_cambiare_password")).isEqualTo("true");
	}

	@Test
	void nonSiPuoDisattivareNeDeclassareSeStessi() throws Exception {
		for (String corpo : new String[] { "{\"attivo\":false}", "{\"ruolo\":\"commerciale\"}" }) {
			assertThat(attesa(inviaPatch(amministratore, UTENTI + "/" + idDi(AMMINISTRATORE), corpo), 409).path("errore")
					.asString()).isEqualTo("Non puoi disattivare né cambiare il ruolo del tuo utente.");
		}
		assertThat(attesa(inviaPost(amministratore, UTENTI + "/" + idDi(AMMINISTRATORE) + "/password", "{}"), 409)
				.path("errore").asString()).isEqualTo("La tua password si cambia dalla pagina di accesso.");
		assertThat(campo(AMMINISTRATORE, "codice_ruolo")).isEqualTo("amministratore");
	}

	@Test
	void unaPasswordNuovaSostituisceLaVecchia() throws Exception {
		String vecchia = fixture.improntaDi(STAFF);
		String nuova = attesa(inviaPost(amministratore, UTENTI + "/" + idDi(STAFF) + "/password", "{}"), 200)
				.path("password_temporanea").asString();
		assertThat(fixture.improntaDi(STAFF)).isNotEqualTo(vecchia);
		assertThat(fixture.deveCambiarePassword(STAFF)).isTrue();
		attesa(new SessioneWeb(mvc).accedi(STAFF, nuova), 200);
		attesa(inviaPost(amministratore, UTENTI + "/999999/password", "{}"), 404);
		attesa(inviaPatch(amministratore, UTENTI + "/999999", "{\"attivo\":false}"), 404);
	}
}
