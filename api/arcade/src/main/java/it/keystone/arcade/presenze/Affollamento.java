package it.keystone.arcade.presenze;

import java.util.List;

/**
 * La risposta di {@code GET /api/affollamento} (M9 - T22): il livello di affollamento di ogni padiglione, per la pagina
 * pubblica. Di proposito non ha numeri: né persone, né capienze, né percentuali, né la soglia o il picco. Non è nella
 * specifica OpenAPI e non passa dal connector.
 *
 * @param oraDati l'istante a cui si riferiscono i livelli: lo stesso di {@code GET /api/presenze} per quel giorno e
 *                quell'origine (oggi l'ultimo passo di 5 minuti, un giorno passato il picco, il simulatore l'ultima
 *                lettura)
 */
record Affollamento(String giorno, String oraDati, String origine, List<Livello> perPadiglione) {

	/** @param livello {@code regolare}, {@code affollato}, {@code soglia_superata} o {@code non_disponibile} */
	record Livello(String padiglione, String nome, String livello) {
	}
}
