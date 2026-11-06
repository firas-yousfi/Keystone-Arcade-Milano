package it.keystone.arcade.espositori;

/**
 * L'anagrafica di un espositore, come la definizione {@code Espositore} della specifica 1.0.0. Non ha
 * il referente né l'email: sono dati personali e la matrice ruolo × dato (M1 - T3, riga 8) li dà solo ai flussi,
 * da {@code GET /api/contratti}.
 */
public record Espositore(String idEspositore, String ragioneSociale, String partitaIva, String settore,
		String citta) {
}
