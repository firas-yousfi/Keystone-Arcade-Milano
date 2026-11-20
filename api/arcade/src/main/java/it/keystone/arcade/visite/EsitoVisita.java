package it.keystone.arcade.visite;

/**
 * Come è andata una scansione. {@code motivo} c'è solo se è rifiutata. I tre numeri ci sono solo per le scansioni
 * del visitatore con un biglietto noto: il personale non timbra e il simulatore è anonimo.
 */
public record EsitoVisita(Esito esito, String motivo, Integer standTimbratiOggi, Integer padiglioniTimbrati,
		Integer padiglioniTotali) {

	public enum Esito {
		REGISTRATA("registrata"), GIA_TIMBRATA("già timbrata"), RIFIUTATA("rifiutata");

		private final String testo;

		Esito(String testo) {
			this.testo = testo;
		}

		public String testo() {
			return testo;
		}
	}

	static EsitoVisita rifiutata(String motivo) {
		return new EsitoVisita(Esito.RIFIUTATA, motivo, null, null, null);
	}
}
