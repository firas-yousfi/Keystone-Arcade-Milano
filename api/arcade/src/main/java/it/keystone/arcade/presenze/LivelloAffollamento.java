package it.keystone.arcade.presenze;

import java.math.BigDecimal;

import it.keystone.arcade.presenze.Presenze.PerPadiglione;

/**
 * Il livello di affollamento di un padiglione, come lo ha deciso il team in M9 - T21
 * ({@code docs/decisioni/2026-12-07-livelli-di-affollamento.md}, opzione B). Le regole si leggono nell'ordine:
 * <ol>
 * <li>padiglione senza capienza nel database: {@code non_disponibile};</li>
 * <li>soglia dell'edizione raggiunta ({@code soglia_superata} di {@code GET /api/presenze}): {@code soglia_superata};</li>
 * <li>percentuale (arrotondata a 4 decimali, come in {@code GET /api/presenze}) al 70% o più: {@code affollato};</li>
 * <li>altrimenti: {@code regolare}.</li>
 * </ol>
 * Con una soglia dell'edizione al 70% o sotto, {@code affollato} non compare mai: è voluto. La stessa regola è scritta
 * in {@code js/cruscotto.js} ({@code AFFOLLATO}, {@code statoDi}) e nell'app (M9 - T26): chi la cambia, la cambia in
 * tutti e tre i posti e nella decisione.
 */
final class LivelloAffollamento {

	static final String REGOLARE = "regolare";
	static final String AFFOLLATO = "affollato";
	static final String SOGLIA_SUPERATA = "soglia_superata";
	static final String NON_DISPONIBILE = "non_disponibile";

	/** Dal 70% della capienza in su, se la soglia dell'edizione non è già raggiunta. */
	static final BigDecimal QUOTA_AFFOLLATO = new BigDecimal("0.70");

	private LivelloAffollamento() {
	}

	static String di(PerPadiglione padiglione) {
		if (padiglione.capienza() == null) {
			return NON_DISPONIBILE;
		}
		if (Boolean.TRUE.equals(padiglione.sogliaSuperata())) {
			return SOGLIA_SUPERATA;
		}
		return padiglione.percentuale().compareTo(QUOTA_AFFOLLATO) >= 0 ? AFFOLLATO : REGOLARE;
	}
}
