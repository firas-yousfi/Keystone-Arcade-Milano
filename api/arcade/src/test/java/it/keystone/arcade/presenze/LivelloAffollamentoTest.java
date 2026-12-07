package it.keystone.arcade.presenze;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import it.keystone.arcade.presenze.RepositoryPresenze.Padiglione;

import org.junit.jupiter.api.Test;

/**
 * La regola dei livelli di M9 - T21 ai confini, senza database. I padiglioni si costruiscono con
 * {@link ServizioPresenze#perPadiglione}, come per {@code GET /api/presenze}: percentuale arrotondata e soglia sulle
 * persone sono quelle vere.
 */
class LivelloAffollamentoTest {

	private static final BigDecimal SOGLIA = new BigDecimal("0.90");
	private static final Padiglione DIECIMILA = new Padiglione("P1", 10_000);

	private static String livello(Padiglione padiglione, int presenti, BigDecimal soglia) {
		return LivelloAffollamento.di(ServizioPresenze.perPadiglione(padiglione, presenti, soglia));
	}

	@Test
	void sottoIl70_regolare_dal70InSu_affollato() {
		assertThat(livello(DIECIMILA, 0, SOGLIA)).isEqualTo("regolare");
		assertThat(livello(DIECIMILA, 6_999, SOGLIA)).as("0,6999").isEqualTo("regolare");
		assertThat(livello(DIECIMILA, 7_000, SOGLIA)).as("0,7000 esatto").isEqualTo("affollato");
		assertThat(livello(DIECIMILA, 8_999, SOGLIA)).as("0,8999").isEqualTo("affollato");
	}

	@Test
	void laSogliaRaggiuntaEGiaSuperata() {
		assertThat(livello(DIECIMILA, 9_000, SOGLIA)).as("0,9000 esatto").isEqualTo("soglia_superata");
		assertThat(livello(DIECIMILA, 12_000, SOGLIA)).as("oltre la capienza").isEqualTo("soglia_superata");
	}

	@Test
	void ilSettantaSiConfrontaConLaPercentualeArrotondataComeNelCruscotto() {
		Padiglione centomila = new Padiglione("P1", 100_000);
		assertThat(livello(centomila, 69_994, SOGLIA)).as("0,69994 diventa 0,6999").isEqualTo("regolare");
		assertThat(livello(centomila, 69_995, SOGLIA)).as("0,69995 diventa 0,7000").isEqualTo("affollato");
	}

	@Test
	void conUnaSogliaSottoIl70_affollatoNonCompare() {
		BigDecimal bassa = new BigDecimal("0.50");
		assertThat(livello(DIECIMILA, 4_999, bassa)).isEqualTo("regolare");
		assertThat(livello(DIECIMILA, 5_000, bassa)).isEqualTo("soglia_superata");
		assertThat(livello(DIECIMILA, 7_000, bassa)).isEqualTo("soglia_superata");
	}

	@Test
	void senzaCapienza_nonDisponibile() {
		assertThat(livello(new Padiglione("P2", null), 50, SOGLIA)).isEqualTo("non_disponibile");
		assertThat(livello(new Padiglione("P2", 0), 50, SOGLIA)).as("capienza zero: come senza").isEqualTo("non_disponibile");
	}
}
