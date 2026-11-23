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
		Set<ConstraintViolation<ProprietaArcade>> errori = validatore.validate(proprieta("", "", "", 12));
		assertThat(errori.stream().map(ConstraintViolation::getMessage).collect(Collectors.toSet())).containsExactlyInAnyOrder(
				"manca la variabile d'ambiente ARCADE_CHIAVE_API (la chiave dell'API)",
				"manca la variabile d'ambiente ARCADE_DB_PASSWORD (la password di ruolo_api)",
				"manca la variabile d'ambiente ARCADE_CHIAVE_VARCHI (la chiave dei varchi)");
	}

	@Test
	void chiaveEPasswordNulleSonoRifiutate() {
		assertThat(validatore.validate(proprieta(null, null, null, 12))).hasSize(3);
	}

	@Test
	void chiaveEPasswordPresentiSonoAccettate() {
		assertThat(validatore.validate(proprieta("una-chiave", "una-password", "un-altra-chiave", 12))).isEmpty();
	}

	@Test
	void laChiaveDeiVarchiDeveEssereDiversaDaQuellaDelConnector() {
		assertThat(validatore.validate(proprieta("uguale", "p", "uguale", 12)).stream()
				.map(ConstraintViolation::getMessage)).containsExactly("ARCADE_CHIAVE_VARCHI deve essere diversa da ARCADE_CHIAVE_API");
	}

	@Test
	void laFinestraDelleDoppieLettureDeveStareFra0E600() {
		assertThat(validatore.validate(new ProprietaArcade("k", "p", 12, true, "v", -1, true))).hasSize(1);
		assertThat(validatore.validate(new ProprietaArcade("k", "p", 12, true, "v", 601, true))).hasSize(1);
	}

	private static ProprietaArcade proprieta(String chiaveApi, String password, String chiaveVarchi, int costo) {
		return new ProprietaArcade(chiaveApi, password, costo, true, chiaveVarchi, 10, true);
	}

	@Test
	void ilCostoDiBcryptDeveStareFra4E16() {
		assertThat(validatore.validate(proprieta("k", "p", "v", 3))).hasSize(1);
		assertThat(validatore.validate(proprieta("k", "p", "v", 17))).hasSize(1);
		assertThat(validatore.validate(proprieta("k", "p", "v", 4))).isEmpty();
		assertThat(validatore.validate(proprieta("k", "p", "v", 16))).isEmpty();
	}
}
