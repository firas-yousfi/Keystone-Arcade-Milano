package it.keystone.arcade.ingressi;

import java.time.DateTimeException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import it.keystone.arcade.errori.ErroreApi;
import it.keystone.arcade.ingressi.BloccoLetture.Lettura;
import it.keystone.arcade.ingressi.EsitoBlocco.Scartata;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registra un blocco di letture dei varchi (M7 - T4): salva il grezzo, lascia fuori le letture già viste, applica le
 * regole dell'adattatore dei tornelli ({@link RegoleTornelli}) e scrive il pulito e la quarantena. Tutto il blocco è
 * una transazione: o resta tutto o non resta niente, e chi ha ricevuto un errore lo può rimandare uguale.
 *
 * Una lettura che non si legge (varco sconosciuto, istante senza fuso, esito diverso da OK e KO…) non ha una regola che
 * la tratti: il blocco si rifiuta con il 422 del contratto, che dice quale lettura è, come fa l'adattatore con i file.
 */
@Service
class ServizioIngressi {

	static final int LETTURE_MASSIME = 1000;

	private static final Set<String> ESITI = Set.of("OK", "KO");
	private static final Set<String> ORIGINI = Set.of("reale", "simulatore");
	/** Più lungo di così non è un identificatore né un codice: protegge il database da testi enormi. */
	private static final int LUNGHEZZA_MASSIMA = 200;

	private final RepositoryIngressi ingressi;
	private final RegoleTornelli regole;

	ServizioIngressi(RepositoryIngressi ingressi, RegoleTornelli regole) {
		this.ingressi = ingressi;
		this.regole = regole;
	}

	@Transactional
	public EsitoBlocco registra(BloccoLetture blocco) {
		List<Lettura> letture = blocco == null || blocco.eventi() == null ? List.of() : blocco.eventi();
		if (letture.isEmpty()) {
			throw ErroreApi.datiNonValidi("Lettura non valida: manca l'elenco «eventi» o è vuoto.");
		}
		if (letture.size() > LETTURE_MASSIME) {
			throw ErroreApi.datiNonValidi("Troppe letture in una chiamata: al massimo 1.000.");
		}
		Set<String> varchi = ingressi.varchi();
		for (int i = 0; i < letture.size(); i++) {
			String difetto = difettoDi(letture.get(i), varchi);
			if (difetto != null) {
				throw ErroreApi.datiNonValidi("Lettura non valida: la numero " + (i + 1) + " del blocco, " + difetto);
			}
		}

		ingressi.unBloccoAllaVolta();
		int nuove = ingressi.preparaLeNuove(ingressi.salvaNelGrezzo(letture));
		int accettate = 0;
		List<Scartata> scartate = new ArrayList<>();
		for (String origine : ingressi.origini()) {
			ingressi.preparaLeRegole(origine);
			regole.applica();
			ingressi.sistemaLeLettureInRitardo();
			accettate += ingressi.scriviNelPulito(origine);
			ingressi.scriviInQuarantena();
			scartate.addAll(ingressi.scartate());
		}
		if (accettate + scartate.size() != nuove) {
			throw new IllegalStateException("Nessuna lettura si deve perdere: nuove " + nuove + ", nel pulito " + accettate
					+ ", in quarantena " + scartate.size());
		}
		return new EsitoBlocco(letture.size(), accettate, letture.size() - nuove, scartate);
	}

	/** Cosa non va in questa lettura, per chi l'ha mandata; vuoto se si legge. */
	private static String difettoDi(Lettura lettura, Set<String> varchi) {
		if (lettura == null) {
			return "è vuota.";
		}
		if (!siLegge(lettura.idEvento())) {
			return "manca «id_evento» o non si legge.";
		}
		String quale = "«" + breve(lettura.idEvento()) + "»: ";
		if (!siLegge(lettura.codiceBiglietto())) {
			return quale + "manca «codice_biglietto» o non si legge.";
		}
		if (lettura.varco() == null || !varchi.contains(lettura.varco())) {
			return quale + "«varco» mancante o sconosciuto.";
		}
		if (!siLeggeIstante(lettura.istante())) {
			return quale + "«istante» mancante o senza fuso (ISO 8601, per esempio 2026-12-18T09:30:00+01:00).";
		}
		if (lettura.esito() == null || !ESITI.contains(lettura.esito())) {
			return quale + "«esito» deve essere OK oppure KO.";
		}
		if (lettura.origine() != null && !ORIGINI.contains(lettura.origine())) {
			return quale + "«origine» deve essere reale oppure simulatore.";
		}
		return null;
	}

	private static boolean siLegge(String testo) {
		return testo != null && !testo.isBlank() && testo.length() <= LUNGHEZZA_MASSIMA
				&& testo.chars().noneMatch(Character::isISOControl);
	}

	private static boolean siLeggeIstante(String testo) {
		if (!siLegge(testo)) {
			return false;
		}
		try {
			int anno = OffsetDateTime.parse(testo).getYear();
			return anno >= 2000 && anno < 9999;
		} catch (DateTimeException errore) {
			return false;
		}
	}

	private static String breve(String testo) {
		return testo.length() <= 40 ? testo : testo.substring(0, 40) + "…";
	}
}
