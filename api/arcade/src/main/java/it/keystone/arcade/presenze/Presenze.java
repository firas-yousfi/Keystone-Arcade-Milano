package it.keystone.arcade.presenze;

import java.math.BigDecimal;
import java.util.List;

/**
 * La risposta di {@code GET /api/presenze}, come nella specifica. Le presenze sono una stima: per padiglione sono le
 * persone entrate da lì, non quelle che ci sono dentro. {@code capienza}, {@code percentuale} e
 * {@code soglia_superata} mancano se il padiglione non ha una capienza nel database.
 */
record Presenze(String giorno, String origine, BigDecimal permanenzaOre, List<PerPadiglione> perPadiglione,
		boolean capienzeProvvisorie, BigDecimal sogliaPct, Picco picco, PiccoPersoneOra piccoPersoneOra) {

	record PerPadiglione(String padiglione, int presenti, Integer capienza, BigDecimal percentuale,
			Boolean sogliaSuperata) {
	}

	record Picco(String istante, int presenti) {
	}

	record PiccoPersoneOra(String ora, int persone) {
	}
}
