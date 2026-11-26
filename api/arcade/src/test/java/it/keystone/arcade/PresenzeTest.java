package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import tools.jackson.databind.JsonNode;

/**
 * {@code GET /api/presenze} (M7 - T4). Le letture arrivano da {@code POST /api/ingressi}, quindi le prove passano per le
 * regole e per la vista {@code kpi.presenze_stimate}. Ogni risposta si controlla contro la specifica.
 */
class PresenzeTest extends ProvaFiera {

	private static final String GIORNO = "2025-12-20";
	private static final String PRESENZE = "/api/presenze?giorno=" + GIORNO;

	@BeforeEach
	void treLettureAP1EDueAP2() throws Exception {
		leggiUnGiorno("reale", "V");
	}

	@AfterEach
	void parametriDiPartenza() {
		fixture.esegui("UPDATE kpi.parametro SET permanenza_minuti = 240, chiusura = '19:00'");
	}

	/** P1: 10:02, 10:07 e 14:30; P2: 10:30 e 11:00 (ora di Milano). A 4 ore il picco è 4, alle 11:00. */
	private void leggiUnGiorno(String origine, String prefisso) throws Exception {
		manda(lettura(prefisso + "-1", "T-INT-1", "P1-Nord", GIORNO + "T10:02:00+01:00", "OK", origine),
				lettura(prefisso + "-2", "T-INT-2", "P1-Sud", GIORNO + "T10:07:00+01:00", "OK", origine),
				lettura(prefisso + "-3", "T-INT-3", "P2-Ovest", GIORNO + "T10:30:00+01:00", "OK", origine),
				lettura(prefisso + "-4", "T-INT-4", "P2-Ovest", GIORNO + "T11:00:00+01:00", "OK", origine),
				lettura(prefisso + "-5", "T-INT-5", "P1-Nord", GIORNO + "T14:30:00+01:00", "OK", origine));
	}

	private JsonNode leggi(String indirizzo) throws Exception {
		return albero(chiama(indirizzo, AMMINISTRATORE, 200));
	}

	private static JsonNode padiglione(JsonNode risposta, String codice) {
		for (JsonNode p : risposta.path("per_padiglione")) {
			if (p.path("padiglione").asString().equals(codice)) {
				return p;
			}
		}
		throw new AssertionError("manca il padiglione " + codice + ": " + risposta);
	}

	@Test
	void unGiornoPassato_alPicco_conIlConfrontoConLaSoglia() throws Exception {
		fixture.esegui("UPDATE pulito.padiglione SET capienza = 2 WHERE codice = 'P1'");
		fixture.esegui("UPDATE pulito.padiglione SET capienza = 3 WHERE codice = 'P2'");
		JsonNode r = leggi(PRESENZE);

		assertThat(r.path("giorno").asString()).isEqualTo(GIORNO);
		assertThat(r.path("origine").asString()).isEqualTo("reale");
		assertThat(r.path("permanenza_ore").asDouble()).isEqualTo(4);
		assertThat(r.path("soglia_pct").asDouble()).isEqualTo(0.9);
		assertThat(r.path("capienze_provvisorie").asBoolean()).as("ufficiali dal 26/11").isFalse();
		assertThat(r.path("picco").path("istante").asString()).isEqualTo("2025-12-20T11:00:00+01:00");
		assertThat(r.path("picco").path("presenti").asInt()).isEqualTo(4);
		assertThat(r.path("picco_persone_ora").path("ora").asString()).isEqualTo("2025-12-20T10:00:00+01:00");
		assertThat(r.path("picco_persone_ora").path("persone").asInt()).isEqualTo(3);

		assertThat(r.path("per_padiglione").size()).isEqualTo(3);
		assertThat(padiglione(r, "P1").path("presenti").asInt()).isEqualTo(2);
		assertThat(padiglione(r, "P1").path("percentuale").asDouble()).isEqualTo(1);
		assertThat(padiglione(r, "P1").path("soglia_superata").asBoolean()).isTrue();
		assertThat(padiglione(r, "P2").path("presenti").asInt()).isEqualTo(2);
		assertThat(padiglione(r, "P2").path("percentuale").asDouble()).isEqualTo(0.6667);
		assertThat(padiglione(r, "P2").path("soglia_superata").asBoolean()).isFalse();
		assertThat(padiglione(r, "P3").path("presenti").asInt()).as("nessuna lettura: zero").isZero();
	}

	@Test
	void ilPiccoELOraDiPunta_sonoQuelliDellaVistaPiccoPresenza() throws Exception {
		JsonNode r = leggi(PRESENZE);
		String vista = fixture.valore("""
				SELECT string_agg(misura || ' ' || valore || ' '
				                  || to_char(istante AT TIME ZONE 'Europe/Rome', 'YYYY-MM-DD"T"HH24:MI:SS'), ', ' ORDER BY misura)
				  FROM kpi.picco_presenza
				 WHERE ambito = 'giorno' AND giorno = '2025-12-20' AND origine = 'reale' AND codice_padiglione = 'TUTTI'
				""", String.class);
		assertThat(vista).isEqualTo("entrati_in_un_ora " + r.path("picco_persone_ora").path("persone").asInt() + " "
				+ r.path("picco_persone_ora").path("ora").asString().substring(0, 19) + ", presenze_stimate "
				+ r.path("picco").path("presenti").asInt() + " " + r.path("picco").path("istante").asString().substring(0, 19));
	}

	@Test
	void ilSimulatoreNonCambiaIDatiReali_eMostraLUltimaLettura() throws Exception {
		JsonNode prima = leggi(PRESENZE);
		leggiUnGiorno("simulatore", "S");
		assertThat(leggi(PRESENZE)).as("i dati reali non cambiano").isEqualTo(prima);
		assertThat(leggi(PRESENZE + "&origine=reale")).isEqualTo(prima);

		JsonNode simulato = leggi(PRESENZE + "&origine=simulatore");
		assertThat(simulato.path("origine").asString()).isEqualTo("simulatore");
		assertThat(simulato.path("picco")).isEqualTo(prima.path("picco"));
		assertThat(simulato.path("picco_persone_ora")).isEqualTo(prima.path("picco_persone_ora"));
		// alle 14:30 i due di P1 delle 10 sono usciti e c'è quello appena entrato; P2: resta quello delle 11
		assertThat(padiglione(simulato, "P1").path("presenti").asInt()).isEqualTo(1);
		assertThat(padiglione(simulato, "P2").path("presenti").asInt()).isEqualTo(1);
	}

	@Test
	void laLetturaRinviataNonCambiaLePresenze() throws Exception {
		JsonNode prima = leggi(PRESENZE);
		leggiUnGiorno("reale", "V");
		assertThat(leggi(PRESENZE)).isEqualTo(prima);
	}

	@Test
	void laPermanenzaEUnParametroDelDatabase() throws Exception {
		fixture.esegui("UPDATE kpi.parametro SET permanenza_minuti = 150");
		JsonNode r = leggi(PRESENZE);
		assertThat(r.path("permanenza_ore").asDouble()).isEqualTo(2.5);
		fixture.esegui("UPDATE kpi.parametro SET permanenza_minuti = 300");
		// a 5 ore alle 14:30 ci sono ancora tutti
		assertThat(leggi(PRESENZE).path("picco").path("presenti").asInt()).isEqualTo(5);
		assertThat(r.path("picco").path("presenti").asInt()).isEqualTo(4);
	}

	@Test
	void laSogliaVieneDallEdizione_eUnPadiglioneSenzaCapienzaNonHaPercentuale() throws Exception {
		fixture.esegui("UPDATE pulito.edizione SET soglia_avviso_presenze = 0.5 WHERE anno = 2025");
		fixture.esegui("UPDATE pulito.padiglione SET capienza = 4 WHERE codice = 'P1'");
		fixture.esegui("UPDATE pulito.padiglione SET capienza = NULL WHERE codice = 'P2'");
		JsonNode r = leggi(PRESENZE);
		assertThat(r.path("soglia_pct").asDouble()).isEqualTo(0.5);
		assertThat(padiglione(r, "P1").path("soglia_superata").asBoolean()).as("2 su 4 è la soglia").isTrue();
		assertThat(padiglione(r, "P2").has("capienza")).isFalse();
		assertThat(padiglione(r, "P2").has("percentuale")).isFalse();
		assertThat(padiglione(r, "P2").has("soglia_superata")).isFalse();
		assertThat(padiglione(r, "P2").path("presenti").asInt()).isEqualTo(2);
	}

	@Test
	void unGiornoSenzaLettureValide_404() throws Exception {
		manda(lettura("V-9", "T-ABB", "P1-Nord", "2025-12-21T10:00:00+01:00", "KO", null));
		for (String indirizzo : new String[] { "/api/presenze?giorno=2025-12-21", "/api/presenze?giorno=2026-12-18",
				PRESENZE + "&origine=simulatore" }) {
			assertThat(albero(chiama(indirizzo, AMMINISTRATORE, 404)).path("errore").asString())
					.isEqualTo("Nessun dato per il giorno richiesto.");
		}
	}

	@ParameterizedTest
	@ValueSource(strings = { "/api/presenze", "/api/presenze?giorno=", "/api/presenze?giorno=ieri",
			"/api/presenze?giorno=20/12/2025", "/api/presenze?giorno=2025-02-30", "/api/presenze?giorno=-999999999-01-01" })
	void unGiornoNonValido_422(String indirizzo) throws Exception {
		assertThat(albero(chiama(indirizzo, AMMINISTRATORE, 422)).path("errore").asString())
				.isEqualTo("Giorno non valido.");
	}

	@Test
	void unOrigineNonValida_422() throws Exception {
		assertThat(albero(chiama(PRESENZE + "&origine=finta", AMMINISTRATORE, 422)).path("errore").asString())
				.isEqualTo("Origine non valida: reale o simulatore.");
	}

	@Test
	void loStaffLeLeggeDalWeb_ilCommercialeNo_senzaEmail401() throws Exception {
		assertThat(albero(accedi(STAFF).chiama(PRESENZE, 200))).isEqualTo(leggi(PRESENZE));
		chiama(PRESENZE, COMMERCIALE, 403);
		chiama(PRESENZE, "", 401);
	}
}
