package it.keystone.arcade.presenze;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.TreeMap;

import it.keystone.arcade.presenze.RepositoryPresenze.Padiglione;

import org.junit.jupiter.api.Test;

/** L'istante da mostrare e il confronto con la soglia, senza database. */
class ServizioPresenzeTest {

	private static final Instant ALLE_10 = Instant.parse("2026-12-18T09:00:00Z");
	private static final Instant ALLE_10_05 = Instant.parse("2026-12-18T09:05:00Z");
	private static final Instant ALLE_19 = Instant.parse("2026-12-18T18:00:00Z");
	private static final TreeMap<Instant, Integer> TOTALI = new TreeMap<>(
			Map.of(ALLE_10, 7, ALLE_10_05, 7, ALLE_19, 0));

	@Test
	void ilPiccoAParitaEIlPrimo() {
		assertThat(ServizioPresenze.istanteDelPicco(TOTALI)).isEqualTo(ALLE_10);
	}

	@Test
	void adessoEIlPrimoIstanteDellaGrigliaNonPrima() {
		assertThat(ServizioPresenze.primoNonPrimaDi(TOTALI, ALLE_10.minusSeconds(3600))).isEqualTo(ALLE_10);
		assertThat(ServizioPresenze.primoNonPrimaDi(TOTALI, ALLE_10)).isEqualTo(ALLE_10);
		assertThat(ServizioPresenze.primoNonPrimaDi(TOTALI, ALLE_10.plusSeconds(120))).isEqualTo(ALLE_10_05);
		assertThat(ServizioPresenze.primoNonPrimaDi(TOTALI, ALLE_19.plusSeconds(60))).as("dopo la chiusura").isEqualTo(ALLE_19);
	}

	@Test
	void laSogliaRaggiuntaEGiaSuperata_senzaArrotondare() {
		BigDecimal soglia = new BigDecimal("0.9000");
		Padiglione p2 = new Padiglione("P2", 4200);
		assertThat(ServizioPresenze.perPadiglione(p2, 3780, soglia).sogliaSuperata()).isTrue();
		assertThat(ServizioPresenze.perPadiglione(p2, 3779, soglia).sogliaSuperata()).isFalse();
		// 8.999.960 su 10.000.000 si scrive 0,9000 ma non raggiunge la soglia
		var quasi = ServizioPresenze.perPadiglione(new Padiglione("PX", 10_000_000), 8_999_960, soglia);
		assertThat(quasi.percentuale()).isEqualByComparingTo("0.9");
		assertThat(quasi.sogliaSuperata()).isFalse();
	}
}
