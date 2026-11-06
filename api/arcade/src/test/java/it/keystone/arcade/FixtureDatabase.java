package it.keystone.arcade;

import javax.sql.DataSource;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/**
 * Carica lo scenario di prova ({@code scenario.sql}) nel database di prova con l'utente amministratore del
 * database: l'API gira come {@code ruolo_api}, che non può scrivere questi dati.
 *
 * Lo scenario comincia cancellando le tabelle: per questo si rifiuta di lavorare su un database il cui nome non
 * finisce con {@code _test}.
 */
final class FixtureDatabase {

	private final DataSource amministratore;

	FixtureDatabase() {
		String url = variabile("ARCADE_TEST_ADMIN_URL", variabile("ARCADE_DB_URL", null));
		if (url == null || !url.endsWith("_test")) {
			throw new IllegalStateException("Le prove cancellano le tabelle: il database di prova deve avere un nome "
					+ "che finisce con _test (ARCADE_TEST_ADMIN_URL oppure ARCADE_DB_URL). Usa api/arcade/prova.sh.");
		}
		this.amministratore = new DriverManagerDataSource(url, variabile("ARCADE_TEST_ADMIN_UTENTE", null),
				variabile("ARCADE_TEST_ADMIN_PASSWORD", null));
	}

	/** Cancella e riscrive lo scenario: ogni prova parte dagli stessi dati. */
	void ripristinaScenario() {
		new ResourceDatabasePopulator(new ClassPathResource("scenario.sql")).execute(amministratore);
	}

	private static String variabile(String nome, String predefinito) {
		String valore = System.getenv(nome);
		return (valore == null || valore.isBlank()) ? predefinito : valore;
	}
}
