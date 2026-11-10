package it.keystone.arcade.commerciale;

import it.keystone.arcade.errori.ErroreApi;

/** L'edizione richiesta in un parametro `edizione`: se manca vale il 2026, come nella specifica. */
public final class Edizioni {

	public static final int PREDEFINITA = 2026;

	private Edizioni() {
	}

	/** Il filtro {@code edizione} di un elenco: se manca non si filtra (vale {@code null}); se non è un numero, 404. */
	public static Integer interpretaFiltro(String valore) {
		return (valore == null || valore.isBlank()) ? null : interpreta(valore);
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
