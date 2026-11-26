package it.keystone.arcade.gestione;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * La disdetta di un contratto firmato (risposta del cliente del 26/11): fino a 90 giorni prima dell'apertura compresi si
 * trattiene l'acconto, dopo è dovuto l'intero imponibile. Per il 2026 il termine è il 19 settembre.
 */
final class RegoleDisdetta {

	static final int GIORNI_PRIMA_DELL_APERTURA = 90;

	private RegoleDisdetta() {
	}

	static boolean soloAcconto(LocalDate disdetta, LocalDate primoGiorno) {
		return !disdetta.isAfter(primoGiorno.minusDays(GIORNI_PRIMA_DELL_APERTURA));
	}

	static BigDecimal dovuto(LocalDate disdetta, LocalDate primoGiorno, BigDecimal imponibile, BigDecimal acconto) {
		return soloAcconto(disdetta, primoGiorno) ? acconto : imponibile;
	}
}
