package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/** {@code GET /api/io}: chi sono io, per ognuno dei quattro ruoli. */
class IoTest extends ProvaBase {

	@Test
	void amministratore() throws Exception {
		JsonNode utente = albero(chiama("/api/io", AMMINISTRATORE, 200));
		assertThat(utente.path("nome").asString()).isEqualTo("Amministratore di prova");
		assertThat(utente.path("email").asString()).isEqualTo(AMMINISTRATORE);
		assertThat(utente.path("ruolo").asString()).isEqualTo("amministratore");
		assertThat(utente.has("id_espositore")).isFalse();
	}

	@Test
	void commerciale() throws Exception {
		JsonNode utente = albero(chiama("/api/io", COMMERCIALE, 200));
		assertThat(utente.path("ruolo").asString()).isEqualTo("commerciale");
		assertThat(utente.has("id_espositore")).isFalse();
	}

	@Test
	void staff_ancheSeNonPuoLeggereIlListino() throws Exception {
		JsonNode utente = albero(chiama("/api/io", STAFF, 200));
		assertThat(utente.path("ruolo").asString()).isEqualTo("staff");
		assertThat(utente.has("id_espositore")).isFalse();
	}

	@Test
	void espositore_haIlSuoEspositore() throws Exception {
		JsonNode utente = albero(chiama("/api/io", ESPOSITORE, 200));
		assertThat(utente.path("ruolo").asString()).isEqualTo("espositore");
		assertThat(utente.path("id_espositore").asString()).isEqualTo("ESP001");
	}

	@Test
	void larispostaNonContieneLaPasswordNeAltriCampi() throws Exception {
		String corpo = chiama("/api/io", ESPOSITORE, 200);
		assertThat(albero(corpo).propertyNames()).containsExactlyInAnyOrder("nome", "email", "ruolo", "id_espositore");
		assertThat(corpo).doesNotContain("password").doesNotContain("bcrypt");
	}
}
