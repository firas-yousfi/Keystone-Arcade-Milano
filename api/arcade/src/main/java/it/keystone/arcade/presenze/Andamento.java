package it.keystone.arcade.presenze;

import java.util.List;
import java.util.Map;

/**
 * La risposta di {@code GET /api/presenze/andamento}: la curva delle presenze stimate di un giorno, per il cruscotto
 * dello staff. Non è nella specifica OpenAPI, come le altre chiamate che non passano dal connector.
 *
 * @param oraDati  l'istante a cui si riferisce {@code GET /api/presenze} per lo stesso giorno e la stessa origine
 * @param chiusura l'ora di chiusura di {@code kpi.parametro} («19:00»), dove finisce l'asse del grafico
 */
record Andamento(String giorno, String origine, String oraDati, String chiusura, List<NomePadiglione> padiglioni,
		List<Punto> punti) {

	record NomePadiglione(String padiglione, String nome) {
	}

	/** Le presenze stimate in un istante della griglia di 5 minuti; le chiavi sono i codici dei padiglioni. */
	record Punto(String istante, int totale, Map<String, Integer> perPadiglione) {
	}
}
