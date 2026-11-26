package it.keystone.arcade.gestione;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import it.keystone.arcade.commerciale.RegolePagamenti;
import it.keystone.arcade.errori.ErroreApi;
import it.keystone.arcade.listino.Listino.Destinatari;
import it.keystone.arcade.listino.RepositoryListino;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * I parametri che il cliente cambia da solo dalla pagina Gestione: i destinatari dei messaggi automatici (i flussi li
 * leggono da {@code GET /api/listino}) e le date di un'edizione, che ricalcolano la data limite delle vendite e le
 * scadenze dei saldi non ancora pagati. La scadenza della prelazione è una data a sé. Solo l'amministratore.
 */
@RestController
class ControllerGestioneImpostazioni {

	private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
	/** Le vendite chiudono questi giorni prima dell'apertura (risposta del cliente del 5/11). */
	private static final int GIORNI_FINE_VENDITE_PRIMA_DELL_APERTURA = 15;
	private static final int PRIMA_EDIZIONE = 2026;

	private final JdbcClient jdbc;
	private final RepositoryListino listini;

	ControllerGestioneImpostazioni(JdbcClient jdbc, RepositoryListino listini) {
		this.jdbc = jdbc;
		this.listini = listini;
	}

	record Edizione(int anno, LocalDate primoGiorno, LocalDate ultimoGiorno, boolean dateConfermate,
			LocalDate dataLimiteVendite, LocalDate scadenzaPrelazione) {
	}

	record NuoveDate(String primoGiorno, String ultimoGiorno, Boolean dateConfermate) {
	}

	@GetMapping("/web/gestione/destinatari")
	Destinatari destinatari() {
		return listini.destinatari();
	}

	@PutMapping("/web/gestione/destinatari")
	@Transactional
	Destinatari scriviDestinatari(@RequestBody Destinatari corpo) {
		Map<String, String> chiesti = new LinkedHashMap<>();
		chiesti.put("amministrazione", pulito(corpo.amministrazione()));
		chiesti.put("ufficio_commerciale", pulito(corpo.ufficioCommerciale()));
		chiesti.put("direttore_commerciale", pulito(corpo.direttoreCommerciale()));
		chiesti.forEach((codice, email) -> {
			if (email == null) {
				jdbc.sql("DELETE FROM commerciale.destinatario WHERE codice = :codice").param("codice", codice).update();
				return;
			}
			jdbc.sql("""
					INSERT INTO commerciale.destinatario (codice, email) VALUES (:codice, :email)
					ON CONFLICT (codice) DO UPDATE SET email = EXCLUDED.email
					""").param("codice", codice).param("email", email).update();
		});
		return listini.destinatari();
	}

	@GetMapping("/web/gestione/edizioni")
	List<Edizione> edizioni() {
		return jdbc.sql("""
				SELECT anno, primo_giorno, ultimo_giorno, date_confermate, data_limite_vendite, scadenza_prelazione
				  FROM pulito.edizione
				 WHERE anno >= :prima
				 ORDER BY anno
				""").param("prima", PRIMA_EDIZIONE).query(ControllerGestioneImpostazioni::edizione).list();
	}

	@PutMapping("/web/gestione/edizioni/{anno}")
	@Transactional
	Edizione cambiaDate(@PathVariable("anno") int anno, @RequestBody NuoveDate corpo) {
		if (anno < PRIMA_EDIZIONE) {
			throw ErroreApi.datiNonValidi("Le date si cambiano dal " + PRIMA_EDIZIONE + " in poi.");
		}
		LocalDate primo = leggiData(corpo.primoGiorno());
		LocalDate ultimo = leggiData(corpo.ultimoGiorno());
		if (ultimo.isBefore(primo)) {
			throw ErroreApi.datiNonValidi("L'ultimo giorno non può essere prima del primo.");
		}
		if (primo.getYear() != anno || ultimo.getYear() != anno) {
			throw ErroreApi.datiNonValidi("Le date devono essere del " + anno + ".");
		}
		int cambiate = jdbc.sql("""
				UPDATE pulito.edizione
				   SET primo_giorno = :primo, ultimo_giorno = :ultimo,
				       date_confermate = coalesce(:confermate, date_confermate), data_limite_vendite = :limite
				 WHERE anno = :anno
				""")
				.param("primo", primo)
				.param("ultimo", ultimo)
				.param("confermate", corpo.dateConfermate(), java.sql.Types.BOOLEAN)
				.param("limite", primo.minusDays(GIORNI_FINE_VENDITE_PRIMA_DELL_APERTURA))
				.param("anno", anno)
				.update();
		if (cambiate == 0) {
			throw ErroreApi.nonTrovato("Edizione " + anno + " non trovata.");
		}
		ricalcolaISaldi(anno, primo);
		return jdbc.sql("""
				SELECT anno, primo_giorno, ultimo_giorno, date_confermate, data_limite_vendite, scadenza_prelazione
				  FROM pulito.edizione WHERE anno = :anno
				""").param("anno", anno).query(ControllerGestioneImpostazioni::edizione).single();
	}

	/** I saldi non pagati dei contratti firmati, con la stessa regola della firma. */
	private void ricalcolaISaldi(int anno, LocalDate primoGiorno) {
		jdbc.sql("""
				SELECT c.id_contratto, c.data_firma
				  FROM commerciale.contratto c
				  JOIN commerciale.pagamento p ON p.id_contratto = c.id_contratto AND p.tipo = 'saldo' AND p.pagato_il IS NULL
				 WHERE c.edizione = :anno AND c.stato = 'firmato'
				""").param("anno", anno)
				.query((riga, numero) -> Map.entry(riga.getString("id_contratto"),
						riga.getObject("data_firma", LocalDate.class)))
				.list()
				.forEach(contratto -> jdbc
						.sql("UPDATE commerciale.pagamento SET scadenza = :scadenza WHERE id_contratto = :id AND tipo = 'saldo'")
						.param("scadenza", RegolePagamenti.scadenze(contratto.getValue(), primoGiorno).saldo())
						.param("id", contratto.getKey())
						.update());
	}

	private static String pulito(String indirizzo) {
		if (indirizzo == null || indirizzo.isBlank()) {
			return null;
		}
		String email = indirizzo.strip();
		if (email.length() > 200 || !EMAIL.matcher(email).matches()) {
			throw ErroreApi.datiNonValidi("Indirizzo non valido: " + email);
		}
		return email;
	}

	private static LocalDate leggiData(String testo) {
		try {
			return LocalDate.parse(testo == null ? "" : testo.strip());
		} catch (DateTimeParseException nonValida) {
			throw ErroreApi.datiNonValidi("Date non valide.");
		}
	}

	private static Edizione edizione(java.sql.ResultSet riga, int numero) throws java.sql.SQLException {
		return new Edizione(riga.getInt("anno"), riga.getObject("primo_giorno", LocalDate.class),
				riga.getObject("ultimo_giorno", LocalDate.class), riga.getBoolean("date_confermate"),
				riga.getObject("data_limite_vendite", LocalDate.class),
				riga.getObject("scadenza_prelazione", LocalDate.class));
	}
}
