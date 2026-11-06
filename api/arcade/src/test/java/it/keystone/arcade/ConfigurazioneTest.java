package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;

/** I segreti dell'API non hanno un valore predefinito: se mancano o sono vuoti l'applicazione non parte. */
class ConfigurazioneTest {

	private final Validator validatore = Validation.buildDefaultValidatorFactory().getValidator();

	@Test
	void chiaveEPasswordVuoteSonoRifiutate() {
		Set<ConstraintViolation<ProprietaArcade>> errori = validatore.validate(new ProprietaArcade("", "", 12, true));
		assertThat(errori.stream().map(ConstraintViolation::getMessage).collect(Collectors.toSet())).containsExactlyInAnyOrder(
				"manca la variabile d'ambiente ARCADE_CHIAVE_API (la chiave dell'API)",
				"manca la variabile d'ambiente ARCADE_DB_PASSWORD (la password di ruolo_api)");
	}

	@Test
	void chiaveEPasswordNulleSonoRifiutate() {
		assertThat(validatore.validate(new ProprietaArcade(null, null, 12, true))).hasSize(2);
	}

	@Test
	void chiaveEPasswordPresentiSonoAccettate() {
		assertThat(validatore.validate(new ProprietaArcade("una-chiave", "una-password", 12, true))).isEmpty();
	}

	@Test
	void ilCostoDiBcryptDeveStareFra4E16() {
		assertThat(validatore.validate(new ProprietaArcade("k", "p", 3, true))).hasSize(1);
		assertThat(validatore.validate(new ProprietaArcade("k", "p", 17, true))).hasSize(1);
		assertThat(validatore.validate(new ProprietaArcade("k", "p", 4, true))).isEmpty();
		assertThat(validatore.validate(new ProprietaArcade("k", "p", 16, true))).isEmpty();
	}
}
