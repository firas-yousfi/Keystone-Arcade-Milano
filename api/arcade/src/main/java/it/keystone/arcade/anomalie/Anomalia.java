package it.keystone.arcade.anomalie;

/**
 * Una riga in quarantena, come la vede l'ufficio ({@code Anomalia} della specifica). {@code rigaGrezza} è la riga
 * com'era nel file o nella chiamata. {@code gestitaDa} (l'email) e {@code gestitaIl} (un istante in UTC) ci sono solo
 * dopo la gestione; {@code proposta} manca quando la regola non ne ha una.
 */
public record Anomalia(long id, String fonte, String rigaGrezza, String regola, String motivo, String proposta,
		String stato, String gestitaDa, String gestitaIl) {
}
