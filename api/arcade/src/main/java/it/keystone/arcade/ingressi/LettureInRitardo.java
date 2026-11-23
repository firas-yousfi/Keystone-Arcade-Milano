package it.keystone.arcade.ingressi;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Le letture arrivate in ritardo (per esempio un blocco rinviato dopo quello successivo). Le regole guardano tutte le
 * letture del biglietto in ordine di tempo, e una lettura in ritardo può cambiare il tipo di una che è già nel pulito:
 * alle 10:00:05 c'era l'{@code ingresso}, arriva quella delle 10:00:00 e quella delle 10:00:05 diventa doppia. L'API può
 * aggiungere righe al pulito ma non cambiarle (permessi di V007): la lettura in ritardo prende allora il tipo che
 * l'altra lascerebbe, così la persona non si conta due volte.
 *
 * Non è una regola in più: i tipi da distribuire sono quelli che le regole hanno dato al gruppo (stesso biglietto, stesso
 * giorno, stessa origine). Limite noto: se la lettura in ritardo rende doppia una già contata come persona in più, e
 * nessun'altra lettura nuova compensa, quella persona resta contata.
 */
final class LettureInRitardo {

	/** Quando c'è da scegliere, prima il tipo che non porta una persona: a un gruppo già contato non se ne aggiungono. */
	private static final List<String> DAL_PIU_PRUDENTE = List.of("doppia_lettura", "rientro", "componente_gruppo",
			"ingresso");

	private LettureInRitardo() {
	}

	/**
	 * Una lettura accettata del gruppo.
	 *
	 * @param tipoSalvato il tipo che ha già nel pulito; vuoto se è una lettura nuova
	 * @param tipoRegole  il tipo che le danno le regole adesso; vuoto se le regole l'hanno mandata in quarantena
	 */
	record Riga(int numeroRiga, String tipoSalvato, String tipoRegole) {

		boolean nuova() {
			return tipoSalvato == null;
		}
	}

	/**
	 * @param gruppo le letture di un biglietto in un giorno, in ordine di tempo
	 * @return il tipo da scrivere per ogni lettura nuova del gruppo, per numero di riga
	 */
	static Map<Integer, String> distribuisci(List<Riga> gruppo) {
		Map<String, Integer> daDare = new HashMap<>();
		for (Riga riga : gruppo) {
			if (riga.tipoRegole() != null) {
				daDare.merge(riga.tipoRegole(), 1, Integer::sum);
			}
		}
		for (Riga riga : gruppo) {
			if (!riga.nuova()) {
				prendi(daDare, riga.tipoSalvato());
			}
		}
		Map<Integer, String> tipi = new LinkedHashMap<>();
		List<Riga> senzaTipo = new ArrayList<>();
		for (Riga riga : gruppo) {
			if (riga.nuova() && riga.tipoRegole() != null) {
				if (prendi(daDare, riga.tipoRegole())) {
					tipi.put(riga.numeroRiga(), riga.tipoRegole());
				} else {
					senzaTipo.add(riga);
				}
			}
		}
		for (Riga riga : senzaTipo) {
			String tipo = riga.tipoRegole();
			for (String candidato : DAL_PIU_PRUDENTE) {
				if (prendi(daDare, candidato)) {
					tipo = candidato;
					break;
				}
			}
			tipi.put(riga.numeroRiga(), tipo);
		}
		return tipi;
	}

	private static boolean prendi(Map<String, Integer> daDare, String tipo) {
		int rimasti = daDare.getOrDefault(tipo, 0);
		if (rimasti == 0) {
			return false;
		}
		daDare.put(tipo, rimasti - 1);
		return true;
	}
}
