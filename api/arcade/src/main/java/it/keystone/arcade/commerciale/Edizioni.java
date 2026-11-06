package it.keystone.arcade.commerciale;

import it.keystone.arcade.errori.ErroreApi;

/** L'edizione richiesta in un parametro `edizione`: se manca vale il 2026, come nella specifica. */
public final class Edizioni {

	public static final int PREDEFINITA = 2026;

	private Edizioni() {
	}

	public static int interpreta(String valore) {
		if (valore == null || valore.isBlank()) {
			return PREDEFINITA;
		}
		try {
			return Integer.parseInt(valore.strip());
		} catch (NumberFormatException e) {
			throw ErroreApi.nonTrovato("Edizione non trovata.");
		}
	}
}
