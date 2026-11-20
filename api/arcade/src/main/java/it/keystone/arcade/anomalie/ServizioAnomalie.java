package it.keystone.arcade.anomalie;

import java.util.List;
import java.util.Set;

import it.keystone.arcade.errori.ErroreApi;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Le regole della coda delle anomalie (M7 - T8). Gli errori hanno l'ordine di sempre: prima la riga non c'è (404),
 * poi i dati non sono validi (422), poi la richiesta contrasta con lo stato della riga (409). Una riga già gestita
 * non si riapre e non si ricambia (assunzione del contratto: decide l'ufficio una volta sola).
 */
@Service
public class ServizioAnomalie {

	static final String STATO_NON_VALIDO = "Stato non valido.";

	private static final Set<String> STATI = Set.of("da_gestire", "corretta", "esclusa");
	private static final Set<String> STATI_DI_GESTIONE = Set.of("corretta", "esclusa");

	private final RepositoryAnomalie anomalie;

	public ServizioAnomalie(RepositoryAnomalie anomalie) {
		this.anomalie = anomalie;
	}

	public List<Anomalia> elenca(String stato, String fonte) {
		if (stato != null && !STATI.contains(stato)) {
			throw ErroreApi.datiNonValidi(STATO_NON_VALIDO);
		}
		return anomalie.elenca(stato, fonte);
	}

	@Transactional
	public Anomalia aggiorna(String idTesto, AggiornamentoAnomalia corpo, String emailUtente) {
		long id = numeroDi(idTesto);
		Anomalia attuale = anomalie.trova(id).orElseThrow(ServizioAnomalie::nonTrovata);
		String stato = corpo == null || corpo.stato() == null ? null : corpo.stato().strip();
		if (stato == null || !STATI_DI_GESTIONE.contains(stato)) {
			throw ErroreApi.datiNonValidi(STATO_NON_VALIDO);
		}
		if (!"da_gestire".equals(attuale.stato())
				|| !anomalie.segnaGestita(id, stato, notaOppureNull(corpo.nota()), emailUtente)) {
			throw ErroreApi.conflitto("La riga è già stata gestita.");
		}
		return anomalie.trova(id).orElseThrow();
	}

	/** Un numero che non è un numero non può essere di nessuna anomalia: 404 come per un'anomalia che non c'è. */
	private static long numeroDi(String testo) {
		try {
			return Long.parseLong(testo);
		} catch (NumberFormatException errore) {
			throw nonTrovata();
		}
	}

	private static ErroreApi nonTrovata() {
		return ErroreApi.nonTrovato("Anomalia non trovata.");
	}

	private static String notaOppureNull(String nota) {
		return nota == null || nota.isBlank() ? null : nota.strip();
	}
}
