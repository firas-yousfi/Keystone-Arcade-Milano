package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.List;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Chi può chiamare cosa: la matrice ruolo × dato (M1 - T3) e la colonna «Chi può chiamarla» di
 * {@code operazioni-api.md}. Le regole ci sono anche per le operazioni che arrivano con le task successive (per
 * ora rispondono 404): un 404 vuol dire «il ruolo può chiamarla, ma la chiamata non c'è ancora», un 403 «il ruolo non
 * può». Le operazioni di vendita (M3 - T9) ci sono: per loro «il ruolo può» vuol dire una risposta che non è né 401
 * né 403 (i loro risultati veri sono in {@code PreventiviTest}, {@code ApprovazioneTest}, {@code FirmaTest},
 * {@code PagamentiTest} e {@code ContrattiTest}).
 */
class RuoliWebTest extends ProvaBase {

	private static final List<String> OPERAZIONI_LETTE_DAL_COMMERCIALE = List.of("/api/listino", "/api/stand",
			"/api/espositori");

	/** Le operazioni del connector di vendita (M3 - T9) e quelle delle anomalie (M7 - T8): ogni volta una richiesta nuova. */
	private static final List<Supplier<MockHttpServletRequestBuilder>> OPERAZIONI_DEL_CONNECTOR = List.of(
			() -> post("/api/preventivi"), () -> get("/api/contratti"), () -> post("/api/contratti/C2026-0001/firma"),
			() -> post("/api/contratti/C2026-0001/pagamenti"), () -> get("/api/anomalie"),
			() -> patch("/api/anomalie/1"));

	private static MockHttpServletRequestBuilder conCorpo(MockHttpServletRequestBuilder richiesta) {
		return richiesta.contentType(MediaType.APPLICATION_JSON).content("{}");
	}

	@Test
	void staffEdEspositoreNonLeggonoListinoStandEdEspositori_403() throws Exception {
		for (String email : List.of(STAFF, ESPOSITORE, ESPOSITORE_B)) {
			SessioneWeb sessione = accedi(email);
			for (String percorso : OPERAZIONI_LETTE_DAL_COMMERCIALE) {
				String corpo = sessione.chiama(percorso, 403);
				assertThat(albero(corpo).path("errore").asString()).as("%s su %s", email, percorso)
						.isEqualTo(MSG_RUOLO_NON_AMMESSO);
			}
		}
	}

	@Test
	void espositoreA_chiedeLoStandDiB_403_enonVedeNiente() throws Exception {
		// Lo stand di B (P1-A02, ESP002) è nell'elenco degli stand: l'espositore A non può chiedere né l'elenco né il
		// padiglione. L'unica operazione che dà a un espositore i dati di uno stand è «le mie visite», che non ha
		// nessun parametro per scegliere lo stand (CA-42, M7 - T7).
		SessioneWeb a = accedi(ESPOSITORE);
		for (String indirizzo : List.of("/api/stand", "/api/stand?padiglione=P1", "/api/stand?edizione=2026&padiglione=P1")) {
			String corpo = a.chiama(indirizzo, 403);
			assertThat(corpo).doesNotContain("P1-A02").doesNotContain("C2026").doesNotContain("ESP002");
		}
		assertThat(a.chiama("/api/espositori", 403)).doesNotContain("ESP002").doesNotContain("Azienda di prova 2");
	}

	@Test
	void espositoreB_haLaStessaRegolaDiA() throws Exception {
		SessioneWeb b = accedi(ESPOSITORE_B);
		assertThat(b.chiama("/api/stand?padiglione=P1", 403)).doesNotContain("P1-A01").doesNotContain("ESP001");
	}

	@Test
	void presenze_staffEAmministratoreSi_commercialeEdEspositoreNo() throws Exception {
		// 404 = ruolo ammesso, ma in quel giorno non c'è nessuna lettura; 422 = ruolo ammesso, ma manca il giorno
		assertThat(accedi(STAFF).get("/api/presenze?giorno=2026-12-18").getResponse().getStatus()).isEqualTo(404);
		assertThat(chiamaConLaChiave(get("/api/presenze"), AMMINISTRATORE).getResponse().getStatus()).isEqualTo(422);
		assertThat(chiamaConLaChiave(get("/api/presenze"), COMMERCIALE).getResponse().getStatus()).isEqualTo(403);
		assertThat(accedi(ESPOSITORE).get("/api/presenze").getResponse().getStatus()).isEqualTo(403);
	}

	@Test
	void visiteDelMioStand_soloEspositore_ilResto403() throws Exception {
		// CA-42: con il ruolo staff la chiamata dà 403. L'espositore passa (200: la scrive M7 - T7).
		assertThat(accedi(ESPOSITORE).get("/api/espositori/me/visite").getResponse().getStatus()).isEqualTo(200);
		assertThat(accedi(STAFF).get("/api/espositori/me/visite").getResponse().getStatus()).isEqualTo(403);
		assertThat(chiamaConLaChiave(get("/api/espositori/me/visite"), AMMINISTRATORE).getResponse().getStatus())
				.isEqualTo(403);
		assertThat(chiamaConLaChiave(get("/api/espositori/me/visite"), COMMERCIALE).getResponse().getStatus())
				.isEqualTo(403);
	}

	@Test
	void leOperazioniDelConnector_adminECommercialePassano() throws Exception {
		// «Passano» vuol dire che il ruolo è ammesso: non 401 e non 403. Con il corpo vuoto le operazioni di vendita
		// (M3 - T9) rispondono 409 o 422 e non scrivono niente; "PATCH" delle anomalie 404 o 422 (nessuna riga o stato mancante).
		for (String ruolo : List.of(AMMINISTRATORE, COMMERCIALE)) {
			for (Supplier<MockHttpServletRequestBuilder> operazione : OPERAZIONI_DEL_CONNECTOR) {
				MvcResult esito = chiamaConLaChiave(conCorpo(operazione.get()), ruolo);
				assertThat(esito.getResponse().getStatus()).as("%s è ammesso", ruolo).isNotIn(401, 403);
			}
		}
	}

	@Test
	void leOperazioniDelConnector_staffEdEspositoreNo_403() throws Exception {
		for (String email : List.of(STAFF, ESPOSITORE)) {
			SessioneWeb sessione = accedi(email);
			for (Supplier<MockHttpServletRequestBuilder> operazione : OPERAZIONI_DEL_CONNECTOR) {
				MvcResult esito = sessione.esegui(conCorpo(operazione.get()));
				assertThat(esito.getResponse().getStatus()).as("%s non è ammesso", email).isEqualTo(403);
				assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo(MSG_RUOLO_NON_AMMESSO);
			}
		}
	}

	@Test
	void l_esitoDellApprovazioneLoScriveSoloL_amministratore() throws Exception {
		assertThat(chiamaConLaChiave(conCorpo(post("/api/contratti/C2026-0002/approvazione")), COMMERCIALE)
				.getResponse().getStatus()).isEqualTo(403);
		// l'amministratore passa: con il corpo vuoto manca l'esito, quindi 422 (e non cambia niente)
		assertThat(chiamaConLaChiave(conCorpo(post("/api/contratti/C2026-0002/approvazione")), AMMINISTRATORE)
				.getResponse().getStatus()).isEqualTo(422);
	}

	@Test
	void unPercorsoSconosciuto_unAutenticatoVede404_unAnonimo401() throws Exception {
		assertThat(accedi(ESPOSITORE).get("/api/non-esiste").getResponse().getStatus()).isEqualTo(404);
		assertThat(mvc.perform(get("/api/non-esiste")).andReturn().getResponse().getStatus()).isEqualTo(401);
	}

	@Test
	void laChiaveDelConnectorHaLaPrecedenzaSullaSessione() throws Exception {
		// Una richiesta che porta la chiave e l'email di un commerciale è una chiamata del connector, qualunque
		// sessione abbia: il cookie dello staff non conta. Senza la chiave resta lo staff, e lo staff non legge il listino.
		SessioneWeb staff = accedi(STAFF);
		MvcResult comeConnector = staff.esegui(
				get("/api/listino").header("X-Api-Key", chiaveGiusta).header("X-Utente-Email", COMMERCIALE));
		assertThat(comeConnector.getResponse().getStatus()).isEqualTo(200);
		assertThat(staff.get("/api/listino").getResponse().getStatus()).isEqualTo(403);
	}
}
