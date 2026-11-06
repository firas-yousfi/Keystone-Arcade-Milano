package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/** {@code GET /api/io}: chi sono io, per ognuno dei quattro ruoli (due dal connector, due dal login web). */
class IoTest extends ProvaBase {

	@Test
	void amministratore_dalConnector() throws Exception {
		JsonNode utente = albero(chiama("/api/io", AMMINISTRATORE, 200));
		assertThat(utente.path("nome").asString()).isEqualTo("Amministratore di prova");
		assertThat(utente.path("email").asString()).isEqualTo(AMMINISTRATORE);
		assertThat(utente.path("ruolo").asString()).isEqualTo("amministratore");
		assertThat(utente.has("id_espositore")).isFalse();
	}

	@Test
	void commerciale_dalConnector() throws Exception {
		JsonNode utente = albero(chiama("/api/io", COMMERCIALE, 200));
		assertThat(utente.path("ruolo").asString()).isEqualTo("commerciale");
		assertThat(utente.has("id_espositore")).isFalse();
	}

	@Test
	void staff_dalSessioneWeb_ancheSeNonPuoLeggereIlListino() throws Exception {
		JsonNode utente = albero(accedi(STAFF).chiama("/api/io", 200));
		assertThat(utente.path("ruolo").asString()).isEqualTo("staff");
		assertThat(utente.has("id_espositore")).isFalse();
	}

	@Test
	void espositore_dalSessioneWeb_haIlSuoEspositore() throws Exception {
		JsonNode utente = albero(accedi(ESPOSITORE).chiama("/api/io", 200));
		assertThat(utente.path("nome").asString()).isEqualTo("Espositore di prova A");
		assertThat(utente.path("ruolo").asString()).isEqualTo("espositore");
		assertThat(utente.path("id_espositore").asString()).isEqualTo("ESP001");
	}

	@Test
	void ognunoVedeSoloSeStesso() throws Exception {
		assertThat(albero(accedi(ESPOSITORE_B).chiama("/api/io", 200)).path("id_espositore").asString())
				.isEqualTo("ESP002");
	}

	@Test
	void larispostaNonContieneLaPasswordNeAltriCampi() throws Exception {
		String corpo = accedi(ESPOSITORE).chiama("/api/io", 200);
		assertThat(albero(corpo).propertyNames()).containsExactlyInAnyOrder("nome", "email", "ruolo", "id_espositore");
		assertThat(corpo).doesNotContain("password").doesNotContain("bcrypt").doesNotContain("deve_cambiare");
	}
}
