package it.keystone.arcade.listino;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * La risposta di {@code GET /api/listino}, come la definizione {@code Listino} della specifica 1.0.0.
 * I campi vuoti non compaiono nel JSON (la specifica non li dichiara nulli).
 */
public record Listino(int edizione, ParametriEdizione parametriEdizione, List<VoceListino> voci,
		List<CondizioneListino> condizioni, Destinatari destinatari) {

	/**
	 * Chi riceve i messaggi automatici (1.3.0), in un posto solo: si scrivono dalla pagina Gestione e i flussi li leggono
	 * da qui. Non dipendono dall'edizione; quelli non scritti non compaiono.
	 */
	public record Destinatari(String amministrazione, String ufficioCommerciale, String direttoreCommerciale) {
	}

	/**
	 * I parametri dell'edizione: stanno in {@code pulito.edizione} e non nel codice.
	 *
	 * @param scadenzaSaldo {@code primo_giorno} meno 30 giorni: non si salva, si calcola
	 */
	public record ParametriEdizione(LocalDate primoGiorno, LocalDate scadenzaSaldo, LocalDate dataLimiteVendite,
			LocalDate scadenzaPrelazione, int validitaPreventivoGiorni, BigDecimal sogliaScontoSenzaApprovazione,
			BigDecimal aliquotaIva) {
	}

	/**
	 * Una voce vendibile. Le maggiorazioni sono una percentuale sull'area e non un prezzo in euro: hanno
	 * {@code percentuale} (come frazione, 0,10 = 10%, campo aggiunto nella specifica 1.1.0) e non hanno
	 * {@code prezzoUnitarioEur}. {@code disponibilita}, {@code venduti} e {@code disponibili} ci sono solo per
	 * le sponsorizzazioni.
	 */
	public record VoceListino(String codice, String voce, String unita, BigDecimal prezzoUnitarioEur,
			BigDecimal percentuale, Integer disponibilita, Integer venduti, Integer disponibili) {
	}

	/** Una condizione del listino (`COND-ACCONTO`: 0,30; `COND-PRELAZ`: nessun valore, solo la nota). */
	public record CondizioneListino(String codice, BigDecimal valore, String nota) {
	}
}
