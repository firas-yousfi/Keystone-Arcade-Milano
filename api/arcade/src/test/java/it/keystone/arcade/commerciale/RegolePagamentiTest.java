package it.keystone.arcade.commerciale;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import it.keystone.arcade.commerciale.RegolePagamenti.Importi;
import it.keystone.arcade.commerciale.RegolePagamenti.Scadenze;

import org.junit.jupiter.api.Test;

/**
 * Importi e scadenze di acconto e saldo (risposta C8 del cliente, 5/11), senza database. Il primo giorno di fiera del
 * 2026 è il 18/12: il saldo scade il 18/11.
 */
class RegolePagamentiTest {

	private static final LocalDate PRIMO_GIORNO = LocalDate.of(2026, 12, 18);

	@Test
	void l_accontoScadeAFirmaPiu15Giorni_ilSaldoTrentaGiorniPrimaDellApertura() {
		Scadenze scadenze = RegolePagamenti.scadenze(LocalDate.of(2026, 10, 1), PRIMO_GIORNO);
		assertThat(scadenze.acconto()).isEqualTo(LocalDate.of(2026, 10, 16));
		assertThat(scadenze.saldo()).isEqualTo(LocalDate.of(2026, 11, 18));
	}

	@Test
	void seL_accontoCadrebbeDopoIlSaldo_scadonoEntrambiQuindiciGiorniDopoLaFirma() {
		// firma 5/11: acconto 20/11, saldo 18/11 → entrambi 20/11 (non più «acconto tagliato al saldo»)
		assertThat(RegolePagamenti.scadenze(LocalDate.of(2026, 11, 5), PRIMO_GIORNO))
				.isEqualTo(new Scadenze(LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 20)));
		// firma 13/11 (il giorno del SAL 2): entrambi 28/11
		assertThat(RegolePagamenti.scadenze(LocalDate.of(2026, 11, 13), PRIMO_GIORNO))
				.isEqualTo(new Scadenze(LocalDate.of(2026, 11, 28), LocalDate.of(2026, 11, 28)));
		// firma 20/11: il saldo era già scaduto alla firma; entrambi 5/12
		assertThat(RegolePagamenti.scadenze(LocalDate.of(2026, 11, 20), PRIMO_GIORNO))
				.isEqualTo(new Scadenze(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 5)));
	}

	@Test
	void ilGiornoEsattoInCuiLeDueScadenzeCoincidono_restaIlSaldo() {
		// firma 3/11 (la data limite che dava la formula vecchia): acconto 18/11 = saldo 18/11
		assertThat(RegolePagamenti.scadenze(LocalDate.of(2026, 11, 3), PRIMO_GIORNO))
				.isEqualTo(new Scadenze(LocalDate.of(2026, 11, 18), LocalDate.of(2026, 11, 18)));
		// firma 2/11: acconto 17/11, prima del saldo, che resta 18/11
		assertThat(RegolePagamenti.scadenze(LocalDate.of(2026, 11, 2), PRIMO_GIORNO))
				.isEqualTo(new Scadenze(LocalDate.of(2026, 11, 17), LocalDate.of(2026, 11, 18)));
	}

	@Test
	void l_accontoEIl30PerCentoDell_imponibile_ilSaldoPerDifferenza() {
		// imponibile della prova di controllo (sconto 10%), di quella al 5% e di quella al 15%: ricalcolati con awk
		assertThat(RegolePagamenti.importi(new BigDecimal("30704.40"), new BigDecimal("0.30")))
				.isEqualTo(new Importi(new BigDecimal("9211.32"), new BigDecimal("21493.08")));
		assertThat(RegolePagamenti.importi(new BigDecimal("32410.20"), new BigDecimal("0.30")))
				.isEqualTo(new Importi(new BigDecimal("9723.06"), new BigDecimal("22687.14")));
		assertThat(RegolePagamenti.importi(new BigDecimal("28998.60"), new BigDecimal("0.30")))
				.isEqualTo(new Importi(new BigDecimal("8699.58"), new BigDecimal("20299.02")));
	}

	@Test
	void l_accontoSiArrotondaAlCentesimo_eLaSommaTornaSempreAll_imponibile() {
		// 33,35 × 0,30 = 10,005 → 10,01 (metà verso l'alto); il saldo è il resto: 23,34
		Importi importi = RegolePagamenti.importi(new BigDecimal("33.35"), new BigDecimal("0.30"));
		assertThat(importi.acconto()).isEqualByComparingTo("10.01");
		assertThat(importi.saldo()).isEqualByComparingTo("23.34");
		assertThat(importi.acconto().add(importi.saldo())).isEqualByComparingTo("33.35");
	}

	@Test
	void laPercentualeDell_accontoViene_dalListino() {
		assertThat(RegolePagamenti.importi(new BigDecimal("1000.00"), new BigDecimal("0.50")).acconto())
				.isEqualByComparingTo("500.00");
	}
}
