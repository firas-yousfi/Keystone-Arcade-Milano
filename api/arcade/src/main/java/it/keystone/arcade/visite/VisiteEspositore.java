package it.keystone.arcade.visite;

import java.util.List;

/**
 * La risposta di {@code GET /api/espositori/me/visite}. Per uno stand venduto senza nessuna visita registrata
 * {@code nessunDato} è vero e {@code totale} e {@code oraDiPunta} mancano: mai zero.
 */
public record VisiteEspositore(String codiceStand, int edizione, String granularita, boolean nessunDato,
		Integer totale, List<VisiteGiorno> perGiorno, VisiteOra oraDiPunta, List<VisiteOra> perOra) {

	public record VisiteGiorno(String data, int visite) {
	}

	/** {@code ora} come «12:00». */
	public record VisiteOra(String data, String ora, int visite) {
	}
}
