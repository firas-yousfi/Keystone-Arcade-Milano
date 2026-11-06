package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/** {@code GET /api/espositori}: l'anagrafica senza referenti né email (matrice ruolo × dato, riga 8). */
class EspositoriTest extends ProvaBase {

	@Test
	void anagrafica_conSoloIcampiAmmessi() throws Exception {
		JsonNode elenco = albero(chiama("/api/espositori", COMMERCIALE, 200));
		assertThat(elenco).hasSize(3);

		JsonNode primo = elenco.get(0);
		assertThat(primo.path("id_espositore").asString()).isEqualTo("ESP001");
		assertThat(primo.path("ragione_sociale").asString()).isEqualTo("Azienda di prova 1");
		assertThat(primo.path("partita_iva").asString()).isEqualTo("00000000001");
		assertThat(primo.path("settore").asString()).isEqualTo("Hardware");
		assertThat(primo.path("citta").asString()).isEqualTo("Verona");
		assertThat(primo.propertyNames()).containsExactlyInAnyOrder("id_espositore", "ragione_sociale", "partita_iva",
				"settore", "citta");
	}

	@Test
	void ordinatiPerCodice() throws Exception {
		JsonNode elenco = albero(chiama("/api/espositori", AMMINISTRATORE, 200));
		assertThat(elenco.get(0).path("id_espositore").asString()).isEqualTo("ESP001");
		assertThat(elenco.get(1).path("id_espositore").asString()).isEqualTo("ESP002");
		assertThat(elenco.get(2).path("id_espositore").asString()).isEqualTo("ESP003");
	}

	@Test
	void unCampoVuotoSiOmette() throws Exception {
		JsonNode terzo = albero(chiama("/api/espositori", COMMERCIALE, 200)).get(2);
		assertThat(terzo.path("id_espositore").asString()).isEqualTo("ESP003");
		assertThat(terzo.has("partita_iva")).isFalse();
		assertThat(terzo.has("settore")).isFalse();
		assertThat(terzo.has("citta")).isFalse();
	}

	@Test
	void nonEsconoReferentiNeEmail() throws Exception {
		String corpo = chiama("/api/espositori", COMMERCIALE, 200);
		assertThat(corpo).doesNotContain("referente").doesNotContain("Referente di prova").doesNotContain("email")
				.doesNotContain("esempio.test");
	}
}
