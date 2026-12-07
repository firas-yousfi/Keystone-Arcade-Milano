package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * {@code GET /api/affollamento} (M9 - T22): il livello di affollamento di ogni padiglione per la pagina pubblica, senza
 * accesso e senza numeri. Non è nella specifica (non passa dal connector): le risposte non si controllano contro la
 * specifica.
 *
 * Le letture si scrivono direttamente in {@code pulito.ingresso} del database di prova: quelle di «oggi» con il giorno
 * dell'orologio del database (le letture inviate a {@code POST /api/ingressi} passerebbero dalle regole dei biglietti,
 * che per oggi non hanno un biglietto valido), quelle del giorno passato tutte alle 10:00, così l'istante mostrato è
 * il picco delle 10:00.
 */
class AffollamentoTest extends ProvaFiera {

	private static final String AFFOLLAMENTO = "/api/affollamento";
	private static final String GIORNO = "2025-12-20";
	private static final String ALLE_10 = GIORNO + " 10:00 Europe/Rome";
	private static final String UN_GIORNO_PASSATO = AFFOLLAMENTO + "?giorno=" + GIORNO;
	private static final String ANTEPRIMA = AFFOLLAMENTO + "?giorno=" + GIORNO + "&origine=simulatore";
	private static final List<String> LIVELLI = List.of("regolare", "affollato", "soglia_superata", "non_disponibile");

	private int prossimaRiga = 900_000;

	/** Capienza 10 in tutti e tre i padiglioni: le persone sono decimi della capienza. */
	@BeforeEach
	void capienzeDaDieci() {
		fixture.esegui("UPDATE pulito.padiglione SET capienza = 10");
	}

	/** Scrive in pulito.ingresso {@code persone} ingressi da un varco del padiglione, in quell'istante. */
	private void entrano(int persone, String padiglione, String istante, String origine) {
		fixture.esegui("""
				INSERT INTO pulito.ingresso (fonte, riga_grezza, id_evento, codice_biglietto, codice_varco,
				                             codice_padiglione, istante, giorno, accettato, tipo_passaggio,
				                             persone_contate, origine)
				SELECT 'api', ? + n, 'AFF-' || (? + n), 'T-ABB',
				       (SELECT min(codice) FROM pulito.varco WHERE codice_padiglione = ?), ?,
				       ?::timestamptz, (?::timestamptz AT TIME ZONE 'Europe/Rome')::date, true, 'ingresso', 1, ?
				  FROM generate_series(1, ?) AS n
				""", prossimaRiga, prossimaRiga, padiglione, padiglione, istante, istante, origine, persone);
		prossimaRiga += persone;
	}

	/** Il giorno di oggi a Milano, per l'orologio del database (lo stesso che usa l'API). */
	private String oggi() {
		return fixture.valore("SELECT to_char(now() AT TIME ZONE 'Europe/Rome', 'YYYY-MM-DD')", String.class);
	}

	/**
	 * Tre persone entrano oggi alle 9:00 in P1. C'è anche l'edizione dell'anno di oggi, se lo scenario non la ha: la
	 * soglia si legge da lì. Con capienza 10, a qualunque ora si lanci la prova il livello di P1 è «regolare»: alle
	 * 9:00–13:00 3 su 10, prima delle 9 il primo istante della griglia (le 9:00), dopo l'uscita e la chiusura zero.
	 */
	private String datiDiOggi() {
		fixture.esegui("""
				INSERT INTO pulito.edizione (anno, primo_giorno, ultimo_giorno, date_confermate)
				SELECT extract(year FROM d)::int, d, d, true FROM (SELECT (now() AT TIME ZONE 'Europe/Rome')::date AS d) AS o
				ON CONFLICT (anno) DO NOTHING
				""");
		String oggi = oggi();
		entrano(3, "P1", oggi + " 09:00 Europe/Rome", "reale");
		return oggi;
	}

	private MvcResult senzaAccesso(String indirizzo) throws Exception {
		return mvc.perform(get(indirizzo)).andReturn();
	}

	private static JsonNode leggiOk(MvcResult esito) throws Exception {
		assertThat(esito.getResponse().getStatus()).as(corpo(esito)).isEqualTo(200);
		return albero(corpo(esito));
	}

	private static String livello(JsonNode risposta, String codice) {
		for (JsonNode p : risposta.path("per_padiglione")) {
			if (p.path("padiglione").asString().equals(codice)) {
				return p.path("livello").asString();
			}
		}
		throw new AssertionError("manca il padiglione " + codice + ": " + risposta);
	}

	private static List<String> livelli(JsonNode risposta) {
		List<String> livelli = new ArrayList<>();
		risposta.path("per_padiglione").forEach(p -> livelli.add(p.path("livello").asString()));
		return livelli;
	}

	@Test
	void senzaAccesso_iLivelliDiOggi() throws Exception {
		String oggi = datiDiOggi();
		fixture.esegui("UPDATE pulito.padiglione SET capienza = NULL WHERE codice = 'P2'");
		JsonNode r = leggiOk(senzaAccesso(AFFOLLAMENTO));

		assertThat(r.path("giorno").asString()).isEqualTo(oggi);
		assertThat(r.path("origine").asString()).isEqualTo("reale");
		assertThat(r.path("ora_dati").asString()).startsWith(oggi + "T");
		assertThat(r.path("per_padiglione").size()).isEqualTo(3);
		JsonNode p1 = r.path("per_padiglione").get(0);
		assertThat(p1.path("padiglione").asString()).isEqualTo("P1");
		assertThat(p1.path("nome").asString()).isEqualTo("Padiglione di prova 1");
		assertThat(livelli(r)).containsExactly("regolare", "non_disponibile", "regolare");
	}

	@Test
	void senzaAccesso_giornoEOrigineSiIgnorano_ancheSeNonSonoValidi() throws Exception {
		datiDiOggi();
		entrano(9, "P3", ALLE_10, "simulatore");
		JsonNode oggi = leggiOk(senzaAccesso(AFFOLLAMENTO));

		assertThat(leggiOk(senzaAccesso(ANTEPRIMA))).as("anteprima senza accesso").isEqualTo(oggi);
		assertThat(leggiOk(senzaAccesso(UN_GIORNO_PASSATO))).isEqualTo(oggi);
		assertThat(leggiOk(senzaAccesso(AFFOLLAMENTO + "?giorno=abc&origine=finta"))).as("mai 422").isEqualTo(oggi);
	}

	@Test
	void laRispostaNonHaNumeri() throws Exception {
		datiDiOggi();
		JsonNode r = leggiOk(senzaAccesso(AFFOLLAMENTO));
		assertThat(r.propertyNames()).containsExactlyInAnyOrder("giorno", "ora_dati", "origine", "per_padiglione");
		for (JsonNode p : r.path("per_padiglione")) {
			assertThat(p.propertyNames()).containsExactlyInAnyOrder("padiglione", "nome", "livello");
			assertThat(LIVELLI).contains(p.path("livello").asString());
		}
		assertThat(corpo(senzaAccesso(AFFOLLAMENTO))).doesNotContain("presenti", "capienza", "percentuale", "soglia_pct",
				"picco");
		// M9 - T24: la home pubblica dice di non usare cookie; anche la chiamata non ne scrive a chi non ha l'accesso.
		assertThat(senzaAccesso(AFFOLLAMENTO).getResponse().getHeaders("Set-Cookie")).isEmpty();
	}

	@Test
	void loStaffDalWeb_eLAmministratoreColConnector_vedonoLAnteprimaDelSimulatore() throws Exception {
		String oggi = datiDiOggi();
		entrano(9, "P3", ALLE_10, "simulatore");
		SessioneWeb staff = accedi(STAFF);

		JsonNode anteprima = leggiOk(staff.get(ANTEPRIMA));
		assertThat(anteprima.path("giorno").asString()).isEqualTo(GIORNO);
		assertThat(anteprima.path("origine").asString()).isEqualTo("simulatore");
		assertThat(anteprima.path("ora_dati").asString()).isEqualTo("2025-12-20T10:00:00+01:00");
		assertThat(livelli(anteprima)).containsExactly("regolare", "regolare", "soglia_superata");
		assertThat(leggiOk(chiamaConLaChiave(get(ANTEPRIMA), AMMINISTRATORE))).as("amministratore").isEqualTo(anteprima);

		JsonNode senzaParametri = leggiOk(staff.get(AFFOLLAMENTO));
		assertThat(senzaParametri.path("giorno").asString()).as("staff senza giorno: oggi").isEqualTo(oggi);
		assertThat(senzaParametri.path("origine").asString()).isEqualTo("reale");
		assertThat(senzaParametri).isEqualTo(leggiOk(senzaAccesso(AFFOLLAMENTO)));
	}

	@Test
	void commercialeEspositoreEPasswordDaCambiare_comeChiNonHaLAccesso() throws Exception {
		datiDiOggi();
		entrano(9, "P3", ALLE_10, "simulatore");
		JsonNode oggi = leggiOk(senzaAccesso(AFFOLLAMENTO));

		assertThat(leggiOk(chiamaConLaChiave(get(ANTEPRIMA), COMMERCIALE))).as("commerciale, connector").isEqualTo(oggi);
		assertThat(leggiOk(accedi(ESPOSITORE).get(ANTEPRIMA))).as("espositore, web").isEqualTo(oggi);
		assertThat(leggiOk(accedi(STAFF_NUOVO).get(ANTEPRIMA))).as("staff con la password da cambiare").isEqualTo(oggi);
	}

	@Test
	void iLivelliAiConfini_sotto70_70Esatto_sogliaRaggiunta_senzaCapienza() throws Exception {
		entrano(7, "P1", ALLE_10, "reale");
		entrano(6, "P2", ALLE_10, "reale");
		entrano(9, "P3", ALLE_10, "reale");
		SessioneWeb staff = accedi(STAFF);

		JsonNode r = leggiOk(staff.get(UN_GIORNO_PASSATO));
		assertThat(livello(r, "P1")).as("7 su 10: 70% esatto").isEqualTo("affollato");
		assertThat(livello(r, "P2")).as("6 su 10").isEqualTo("regolare");
		assertThat(livello(r, "P3")).as("9 su 10: soglia del 90% raggiunta").isEqualTo("soglia_superata");

		fixture.esegui("UPDATE pulito.padiglione SET capienza = NULL WHERE codice = 'P2'");
		assertThat(livello(leggiOk(staff.get(UN_GIORNO_PASSATO)), "P2")).isEqualTo("non_disponibile");
	}

	@Test
	void conLaSogliaDellEdizioneSottoIl70_affollatoNonCompare() throws Exception {
		entrano(7, "P1", ALLE_10, "reale");
		entrano(5, "P2", ALLE_10, "reale");
		entrano(4, "P3", ALLE_10, "reale");
		fixture.esegui("UPDATE pulito.edizione SET soglia_avviso_presenze = 0.5 WHERE anno = 2025");

		JsonNode r = leggiOk(accedi(STAFF).get(UN_GIORNO_PASSATO));
		assertThat(livelli(r)).containsExactly("soglia_superata", "soglia_superata", "regolare");
	}

	@Test
	void ilLivelloSegueGetPresenze_conLaRegolaDelCruscotto() throws Exception {
		entrano(7, "P1", ALLE_10, "reale");
		entrano(6, "P2", ALLE_10, "reale");
		entrano(9, "P3", ALLE_10, "reale");
		fixture.esegui("UPDATE pulito.padiglione SET capienza = 11 WHERE codice = 'P2'");
		JsonNode presenze = albero(chiama("/api/presenze?giorno=" + GIORNO, AMMINISTRATORE, 200));
		JsonNode affollamento = leggiOk(chiamaConLaChiave(get(UN_GIORNO_PASSATO), AMMINISTRATORE));

		assertThat(affollamento.path("ora_dati").asString()).isEqualTo(presenze.path("picco").path("istante").asString());
		for (JsonNode p : presenze.path("per_padiglione")) {
			// statoDi di cruscotto.js: prima la soglia, poi il 70%; senza capienza nessun livello.
			String atteso = !p.has("capienza") ? "non_disponibile"
					: p.path("soglia_superata").asBoolean() ? "soglia_superata"
							: p.path("percentuale").asDouble() >= 0.7 ? "affollato" : "regolare";
			assertThat(livello(affollamento, p.path("padiglione").asString())).as(p.toString()).isEqualTo(atteso);
		}
	}

	@Test
	void loStaffConGiornoOOrigineNonValidi_422_comeGetPresenze() throws Exception {
		SessioneWeb staff = accedi(STAFF);
		MvcResult giorno = staff.get(AFFOLLAMENTO + "?giorno=abc");
		assertThat(giorno.getResponse().getStatus()).isEqualTo(422);
		assertThat(albero(corpo(giorno)).path("errore").asString()).isEqualTo("Giorno non valido.");
		MvcResult origine = staff.get(UN_GIORNO_PASSATO + "&origine=finta");
		assertThat(origine.getResponse().getStatus()).isEqualTo(422);
		assertThat(albero(corpo(origine)).path("errore").asString()).isEqualTo("Origine non valida: reale o simulatore.");
	}

	@Test
	void nessunDatoOggi_404_maiPadiglioniAZero() throws Exception {
		MvcResult esito = senzaAccesso(AFFOLLAMENTO);
		assertThat(esito.getResponse().getStatus()).isEqualTo(404);
		assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo("Nessun dato per il giorno richiesto.");
		assertThat(accedi(STAFF).get(UN_GIORNO_PASSATO).getResponse().getStatus()).as("staff, giorno senza letture")
				.isEqualTo(404);
	}

	@Test
	void laRegolaNuovaNonApreNientAltro() throws Exception {
		datiDiOggi();
		assertThat(senzaAccesso("/api/presenze?giorno=" + GIORNO).getResponse().getStatus()).isEqualTo(401);
		assertThat(senzaAccesso("/api/presenze/andamento?giorno=" + GIORNO).getResponse().getStatus()).isEqualTo(401);
		assertThat(mvc.perform(post(AFFOLLAMENTO)).andReturn().getResponse().getStatus()).as("solo la GET è pubblica")
				.isEqualTo(401);
	}
}
