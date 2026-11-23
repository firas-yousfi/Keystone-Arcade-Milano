package it.keystone.arcade.ingressi;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import it.keystone.arcade.ProprietaArcade;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Le regole di qualità dei tornelli (Q-TOR-…). Non sono scritte qui: sono quelle dell'adattatore di M2 - T7, lo stesso
 * file {@code caricamento/tornelli/sql/03-regole.sql}, che Maven copia nel pacchetto (vedi {@code pom.xml}). Un solo
 * codice per le regole: se cambia una regola, cambia per i file e per l'API.
 *
 * Il file legge la tabella temporanea {@code t_lettura}, riempie {@code t_esito} e crea {@code t_pulita}: le prepara
 * {@link RepositoryIngressi}, nella stessa transazione.
 */
@Component
class RegoleTornelli {

	static final String FILE = "regole-tornelli/03-regole.sql";

	private final JdbcTemplate jdbc;
	private final int finestraSecondi;
	private final String regole;

	RegoleTornelli(JdbcTemplate jdbc, ProprietaArcade proprieta) {
		this.jdbc = jdbc;
		this.finestraSecondi = proprieta.finestraDoppieSecondi();
		try {
			this.regole = new ClassPathResource(FILE).getContentAsString(StandardCharsets.UTF_8);
		} catch (IOException errore) {
			// Il pacchetto è stato costruito senza la cartella caricamento/: meglio non partire che non avere regole.
			throw new UncheckedIOException("Manca " + FILE + " (viene da caricamento/tornelli/sql, vedi pom.xml)", errore);
		}
	}

	/** Applica le regole alle letture che ci sono in {@code t_lettura}. */
	void applica() {
		jdbc.query("""
				SELECT set_config('arcade.fonte', 'api', true), set_config('arcade.finestra_secondi', ?, true)
				""", riga -> {
		}, String.valueOf(finestraSecondi));
		jdbc.execute(regole);
	}
}
