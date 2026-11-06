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
		Set<ConstraintViolation<ProprietaArcade>> errori = validatore.validate(new ProprietaArcade("", ""));
		assertThat(errori.stream().map(ConstraintViolation::getMessage).collect(Collectors.toSet())).containsExactlyInAnyOrder(
				"manca la variabile d'ambiente ARCADE_CHIAVE_API (la chiave dell'API)",
				"manca la variabile d'ambiente ARCADE_DB_PASSWORD (la password di ruolo_api)");
	}

	@Test
	void chiaveEPasswordNulleSonoRifiutate() {
		assertThat(validatore.validate(new ProprietaArcade(null, null))).hasSize(2);
	}

	@Test
	void chiaveEPasswordPresentiSonoAccettate() {
		assertThat(validatore.validate(new ProprietaArcade("una-chiave", "una-password"))).isEmpty();
	}
}
