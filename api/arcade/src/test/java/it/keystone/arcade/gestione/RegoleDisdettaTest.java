package it.keystone.arcade.gestione;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/** «Fino a 90 giorni dall'apertura tratteniamo l'acconto, dopo è dovuto l'intero importo.» */
class RegoleDisdettaTest {

	private static final LocalDate APERTURA_2026 = LocalDate.of(2026, 12, 18);
	private static final BigDecimal IMPONIBILE = new BigDecimal("14840.00");
	private static final BigDecimal ACCONTO = new BigDecimal("4452.00");

	private static BigDecimal dovuto(LocalDate disdetta) {
		return RegoleDisdetta.dovuto(disdetta, APERTURA_2026, IMPONIBILE, ACCONTO);
	}

	@Test
	void novantaGiorniPrimaCompresi_soloLAcconto() {
		assertThat(dovuto(LocalDate.of(2026, 9, 19))).isEqualByComparingTo(ACCONTO);
		assertThat(dovuto(LocalDate.of(2026, 3, 1))).isEqualByComparingTo(ACCONTO);
	}

	@Test
	void dalGiornoDopoTuttoLImponibile() {
		assertThat(dovuto(LocalDate.of(2026, 9, 20))).isEqualByComparingTo(IMPONIBILE);
		assertThat(dovuto(LocalDate.of(2026, 12, 17))).isEqualByComparingTo(IMPONIBILE);
	}
}
