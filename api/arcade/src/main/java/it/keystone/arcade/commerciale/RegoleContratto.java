package it.keystone.arcade.commerciale;

/**
 * Quando un contratto tiene occupato uno stand o un pacchetto di sponsorizzazione. Le query lo usano con
 * l'alias {@code c} per {@code commerciale.contratto} e {@code e} per la sua edizione ({@code pulito.edizione}).
 *
 * <ul>
 * <li>{@code firmato}: occupa sempre (l'acconto e il saldo si ricavano dai pagamenti, non cambiano lo stato).</li>
 * <li>{@code in approvazione} e {@code da firmare}: occupano finché il preventivo è valido, cioè per
 * {@code validita_preventivo_giorni} dalla creazione (risposta del cliente del 5/11). Dopo, lo stand o il
 * pacchetto tornano liberi. Un preventivo senza data di creazione non si può far scadere: resta occupato.</li>
 * <li>{@code bozza} e {@code annullato}: non occupano niente.</li>
 * </ul>
 */
public final class RegoleContratto {

	public static final String OCCUPA = """
			(c.stato = 'firmato'
			 OR (c.stato IN ('in approvazione', 'da firmare')
			     AND (c.creato_il IS NULL
			          OR c.creato_il + make_interval(days => e.validita_preventivo_giorni) > now())))
			""";

	/**
	 * Un preventivo {@code in approvazione} o {@code da firmare} è scaduto quando sono passati
	 * {@code validita_preventivo_giorni} dalla creazione: è il contrario di {@link #OCCUPA} per i preventivi, con
	 * gli stessi alias. Un preventivo senza data di creazione non scade. Un preventivo scaduto non si approva e non
	 * si firma (409 «Preventivo scaduto»).
	 */
	public static final String SCADUTO = """
			(c.stato IN ('in approvazione', 'da firmare')
			 AND c.creato_il IS NOT NULL
			 AND c.creato_il + make_interval(days => e.validita_preventivo_giorni) <= now())
			""";

	private RegoleContratto() {
	}
}
