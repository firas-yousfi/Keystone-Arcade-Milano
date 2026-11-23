package it.keystone.arcade.ingressi;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import it.keystone.arcade.ingressi.LettureInRitardo.Riga;

import org.junit.jupiter.api.Test;

/** Come si distribuiscono i tipi quando una lettura arriva in ritardo, senza database. */
class LettureInRitardoTest {

	private static Riga salvata(int numero, String tipoSalvato, String tipoRegole) {
		return new Riga(numero, tipoSalvato, tipoRegole);
	}

	private static Riga nuova(int numero, String tipoRegole) {
		return new Riga(numero, null, tipoRegole);
	}

	@Test
	void seNienteCambia_valgonoLeRegole() {
		assertThat(LettureInRitardo.distribuisci(List.of(salvata(-1, "ingresso", "ingresso"), nuova(1, "rientro"))))
				.isEqualTo(Map.of(1, "rientro"));
	}

	@Test
	void laLetturaInRitardoPrendeIlTipoCheLAltraLascerebbe() {
		assertThat(LettureInRitardo.distribuisci(List.of(nuova(1, "ingresso"), salvata(-1, "ingresso", "doppia_lettura"))))
				.isEqualTo(Map.of(1, "doppia_lettura"));
		assertThat(LettureInRitardo.distribuisci(List.of(nuova(1, "ingresso"), salvata(-1, "ingresso", "rientro"))))
				.isEqualTo(Map.of(1, "rientro"));
	}

	@Test
	void chiEPuntualeTieneIlSuoTipo() {
		assertThat(LettureInRitardo.distribuisci(
				List.of(nuova(1, "ingresso"), salvata(-1, "ingresso", "doppia_lettura"), nuova(2, "rientro"))))
				.isEqualTo(Map.of(1, "doppia_lettura", 2, "rientro"));
	}

	@Test
	void unaLetturaInQuarantenaNonPrendeNessunTipo() {
		assertThat(LettureInRitardo.distribuisci(List.of(nuova(1, null), salvata(-1, "ingresso", "ingresso")))).isEmpty();
	}

	@Test
	void limiteNoto_unaPersonaInPiuGiaContataRestaContata() {
		// Family: salvate alle 0 e alle 12 secondi (due persone); arriva quella dei 6 secondi e le rende tutte una sola.
		assertThat(LettureInRitardo.distribuisci(List.of(salvata(-2, "ingresso", "ingresso"),
				nuova(1, "doppia_lettura"), salvata(-1, "componente_gruppo", "doppia_lettura"))))
				.isEqualTo(Map.of(1, "doppia_lettura"));
	}
}
