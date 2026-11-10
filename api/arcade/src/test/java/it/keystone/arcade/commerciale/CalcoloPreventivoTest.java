package it.keystone.arcade.commerciale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import it.keystone.arcade.commerciale.CalcoloPreventivo.Esito;
import it.keystone.arcade.commerciale.CalcoloPreventivo.RigaRichiesta;
import it.keystone.arcade.commerciale.CalcoloPreventivo.StandDaVendere;
import it.keystone.arcade.commerciale.CalcoloPreventivo.Voce;
import it.keystone.arcade.errori.ErroreApi;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

/**
 * Il calcolo del preventivo da solo, senza database: area, maggiorazione sul solo costo dell'area, extra,
 * sponsorizzazioni, sconto sul totale intero, IVA a parte. Le cifre sono quelle della task (P1-A07) e quelle
 * ricalcolate a parte con awk.
 */
class CalcoloPreventivoTest {

	private static final BigDecimal IVA = new BigDecimal("0.22");

	private static final Map<String, Voce> LISTINO = Map.ofEntries(
			voce("SPAZIO-P1", "Area espositiva P1", "area", "190.00", null, null),
			voce("SPAZIO-P2", "Area espositiva P2", "area", "170.00", null, null),
			voce("SPAZIO-P3", "Area espositiva P3", "area", "125.00", null, null),
			voce("MAGG-ANGOLO", "Maggiorazione stand angolo", "maggiorazione", null, "0.10", null),
			voce("MAGG-PENISOLA", "Maggiorazione stand penisola", "maggiorazione", null, "0.15", null),
			voce("MAGG-ISOLA", "Maggiorazione stand isola", "maggiorazione", null, "0.25", null),
			voce("EX-EL3", "Allaccio elettrico 3 kW", "extra", "250.00", null, null),
			voce("EX-EL6", "Allaccio elettrico 6 kW", "extra", "420.00", null, null),
			voce("EX-ARR", "Arredo base", "extra", "25.00", null, null),
			voce("EX-PASS", "Pass espositore aggiuntivo", "extra", "20.00", null, null),
			voce("SP-STAGE", "Naming Main Stage", "sponsorizzazione", "40000.00", null, 1),
			voce("COND-ACCONTO", "Acconto", "condizione", null, "0.30", null));

	private static final StandDaVendere P1_A07 = new StandDaVendere("P1-A07", "P1", new BigDecimal("144.00"), "angolo");

	@Test
	void preventivoDiControllo_P1A07_arredoAllaccio6kWSconto10() {
		Esito esito = CalcoloPreventivo.calcola(P1_A07, LISTINO, List.of(richiesta("EX-ARR", "144"), richiesta("EX-EL6", "1")),
				new BigDecimal("0.10"), IVA);

		assertThat(esito.righe()).extracting(riga -> riga.codiceVoce())
				.containsExactly("SPAZIO-P1", "MAGG-ANGOLO", "EX-ARR", "EX-EL6");
		assertThat(esito.righe()).extracting(riga -> riga.riga()).containsExactly(1, 2, 3, 4);
		assertThat(esito.righe().get(0).descrizione()).isEqualTo("Area espositiva P1-A07");
		assertThat(esito.righe().get(0).quantita()).isEqualByComparingTo("144");
		assertThat(esito.righe().get(0).importoEur()).as("144 × 190").isEqualByComparingTo("27360.00");
		assertThat(esito.righe().get(1).importoEur()).as("10% dell'area").isEqualByComparingTo("2736.00");
		assertThat(esito.righe().get(1).quantita()).isEqualByComparingTo("1");
		assertThat(esito.righe().get(1).prezzoUnitarioEur()).as("per la maggiorazione il prezzo è l'importo").isEqualByComparingTo("2736.00");
		assertThat(esito.righe().get(2).importoEur()).as("144 × 25").isEqualByComparingTo("3600.00");
		assertThat(esito.righe().get(3).importoEur()).isEqualByComparingTo("420.00");
		assertThat(esito.imponibileListinoEur()).isEqualByComparingTo("34116.00");
		assertThat(esito.imponibileEur()).isEqualByComparingTo("30704.40");
		assertThat(esito.ivaEur()).as("30.704,40 × 0,22 = 6.754,968").isEqualByComparingTo("6754.97");
		assertThat(esito.totaleConIvaEur()).isEqualByComparingTo("37459.37");
	}

	@Test
	void laMaggiorazioneSiCalcolaSulSoloCostoDellArea_nonSuExtraESponsorizzazioni() {
		Esito esito = CalcoloPreventivo.calcola(P1_A07, LISTINO, List.of(richiesta("SP-STAGE", "1")), BigDecimal.ZERO, IVA);
		assertThat(esito.righe().get(1).importoEur()).isEqualByComparingTo("2736.00");
		assertThat(esito.imponibileListinoEur()).as("27.360 + 2.736 + 40.000").isEqualByComparingTo("70096.00");
	}

	@Test
	void unoStandInLineaNonHaLaMaggiorazione() {
		Esito esito = CalcoloPreventivo.calcola(new StandDaVendere("P1-A09", "P1", new BigDecimal("20"), "linea"), LISTINO,
				List.of(), BigDecimal.ZERO, IVA);
		assertThat(esito.righe()).extracting(riga -> riga.codiceVoce()).containsExactly("SPAZIO-P1");
		assertThat(esito.imponibileListinoEur()).isEqualByComparingTo("3800.00");
	}

	@Test
	void ognunaDelleTrePosizioniHaLaSuaPercentualeEIlSuoPadiglione() {
		Esito isola = CalcoloPreventivo.calcola(new StandDaVendere("P2-A01", "P2", new BigDecimal("144"), "isola"), LISTINO,
				List.of(), BigDecimal.ZERO, IVA);
		assertThat(isola.righe().get(0).importoEur()).as("144 × 170").isEqualByComparingTo("24480.00");
		assertThat(isola.righe().get(1).codiceVoce()).isEqualTo("MAGG-ISOLA");
		assertThat(isola.righe().get(1).importoEur()).as("25%").isEqualByComparingTo("6120.00");

		Esito penisola = CalcoloPreventivo.calcola(new StandDaVendere("P3-A01", "P3", new BigDecimal("20"), "penisola"),
				LISTINO, List.of(), BigDecimal.ZERO, IVA);
		assertThat(penisola.righe().get(0).importoEur()).as("20 × 125").isEqualByComparingTo("2500.00");
		assertThat(penisola.righe().get(1).codiceVoce()).isEqualTo("MAGG-PENISOLA");
		assertThat(penisola.righe().get(1).importoEur()).as("15%").isEqualByComparingTo("375.00");
	}

	@Test
	void laPercentualeVieneDalListino_nonDalCodice() {
		Map<String, Voce> listino = new java.util.HashMap<>(LISTINO);
		listino.put("MAGG-ANGOLO", voce("MAGG-ANGOLO", "Maggiorazione stand angolo", "maggiorazione", null, "0.20", null).getValue());
		Esito esito = CalcoloPreventivo.calcola(P1_A07, listino, List.of(), BigDecimal.ZERO, IVA);
		assertThat(esito.righe().get(1).importoEur()).as("20% di 27.360").isEqualByComparingTo("5472.00");
	}

	@Test
	void lImponibileSiArrotondaAlCentesimo_eLIvaAncheLei() {
		// 34.116 × (1 − 0,0333) = 32.979,9372 → 32.979,94
		Esito esito = CalcoloPreventivo.calcola(P1_A07, LISTINO, List.of(richiesta("EX-ARR", "144"), richiesta("EX-EL6", "1")),
				new BigDecimal("0.0333"), IVA);
		assertThat(esito.imponibileEur()).isEqualByComparingTo("32979.94");
		assertThat(esito.imponibileEur().scale()).isEqualTo(2);
		assertThat(esito.ivaEur().scale()).isEqualTo(2);
	}

	@Test
	void lAliquotaIvaVieneDalParametro() {
		Esito esito = CalcoloPreventivo.calcola(P1_A07, LISTINO, List.of(), BigDecimal.ZERO, new BigDecimal("0.10"));
		// 27.360 + 2.736 = 30.096; IVA 10% = 3.009,60
		assertThat(esito.ivaEur()).isEqualByComparingTo("3009.60");
		assertThat(esito.totaleConIvaEur()).isEqualByComparingTo("33105.60");
	}

	@Test
	void unCodiceDiAreaOMaggiorazioneMandatoDalClientNonVale() {
		for (String codice : List.of("SPAZIO-P1", "MAGG-ANGOLO", "COND-ACCONTO", "EX-NON-ESISTE", "XX")) {
			assertThatThrownBy(() -> CalcoloPreventivo.calcola(P1_A07, LISTINO, List.of(richiesta(codice, "1")),
					BigDecimal.ZERO, IVA)).as(codice).isInstanceOfSatisfying(ErroreApi.class, errore -> {
						assertThat(errore.stato()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
						assertThat(errore.getMessage()).isEqualTo("Codice voce non valido: " + codice + ".");
					});
		}
	}

	@Test
	void laQuantitaDeveEssereUnIntero_almenoUno() {
		for (String quantita : new String[] { "0", "-1", "1.5", null }) {
			assertThatThrownBy(() -> CalcoloPreventivo.calcola(P1_A07, LISTINO,
					List.of(new RigaRichiesta("EX-ARR", quantita == null ? null : new BigDecimal(quantita))),
					BigDecimal.ZERO, IVA)).as("quantità %s", quantita).isInstanceOfSatisfying(ErroreApi.class, errore -> {
						assertThat(errore.stato()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
						assertThat(errore.getMessage()).isEqualTo("Quantità non valida.");
					});
		}
		// 2.0 è un intero scritto con la virgola: si accetta
		assertThat(CalcoloPreventivo.calcola(P1_A07, LISTINO, List.of(richiesta("EX-PASS", "2.0")), BigDecimal.ZERO, IVA)
				.righe().get(2).importoEur()).isEqualByComparingTo("40.00");
	}

	@Test
	void unSoloAllaccioElettrico() {
		assertThat(erroreDi(richiesta("EX-EL3", "1"), richiesta("EX-EL6", "1"))).isEqualTo("Un solo allaccio elettrico per preventivo.");
		assertThat(erroreDi(richiesta("EX-EL6", "2"))).isEqualTo("Un solo allaccio elettrico per preventivo.");
	}

	@Test
	void unCodiceRipetutoNonVale() {
		assertThat(erroreDi(richiesta("EX-PASS", "2"), richiesta("EX-PASS", "3"))).isEqualTo("Codice voce ripetuto: EX-PASS.");
	}

	@Test
	void seIlListinoNonHaLAreaDelloStand_nonSiInventaUnPrezzo() {
		Map<String, Voce> senzaArea = new java.util.HashMap<>(LISTINO);
		senzaArea.remove("SPAZIO-P1");
		assertThatThrownBy(() -> CalcoloPreventivo.calcola(P1_A07, senzaArea, List.of(), BigDecimal.ZERO, IVA))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("SPAZIO-P1");
	}

	private static String erroreDi(RigaRichiesta... righe) {
		try {
			CalcoloPreventivo.calcola(P1_A07, LISTINO, List.of(righe), BigDecimal.ZERO, IVA);
			return "nessun errore";
		} catch (ErroreApi errore) {
			assertThat(errore.stato()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
			return errore.getMessage();
		}
	}

	private static RigaRichiesta richiesta(String codice, String quantita) {
		return new RigaRichiesta(codice, new BigDecimal(quantita));
	}

	private static Map.Entry<String, Voce> voce(String codice, String voce, String categoria, String prezzo, String percentuale,
			Integer disponibilita) {
		return Map.entry(codice, new Voce(codice, voce, categoria, prezzo == null ? null : new BigDecimal(prezzo),
				percentuale == null ? null : new BigDecimal(percentuale), disponibilita));
	}
}
