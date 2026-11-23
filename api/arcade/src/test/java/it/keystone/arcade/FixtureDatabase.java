package it.keystone.arcade;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Carica lo scenario di prova ({@code scenario.sql}) nel database di prova con l'utente amministratore del
 * database: l'API gira come {@code ruolo_api}, che non può scrivere questi dati.
 *
 * Lo scenario comincia cancellando le tabelle: per questo si rifiuta di lavorare su un database il cui nome non
 * finisce con {@code _test}.
 *
 * Le password degli utenti web di prova non sono scritte da nessuna parte: ogni esecuzione dei test ne inventa di
 * nuove (un identificatore casuale) e scrive nel database solo le loro impronte bcrypt.
 */
final class FixtureDatabase {

	/** Gli utenti web di prova che hanno una password nota ai test. */
	private static final List<String> UTENTI_CON_PASSWORD = List.of("staff@esempio.test", "espositore@esempio.test",
			"espositore2@esempio.test", "staff.nuovo@esempio.test", "staff.disattivato@esempio.test");

	private static final Map<String, String> PASSWORD = new java.util.concurrent.ConcurrentHashMap<>();

	private final DataSource amministratore;
	private final JdbcTemplate jdbc;

	FixtureDatabase() {
		String url = variabile("ARCADE_TEST_ADMIN_URL", variabile("ARCADE_DB_URL", null));
		if (url == null || !url.endsWith("_test")) {
			throw new IllegalStateException("Le prove cancellano le tabelle: il database di prova deve avere un nome "
					+ "che finisce con _test (ARCADE_TEST_ADMIN_URL oppure ARCADE_DB_URL). Usa api/arcade/prova.sh.");
		}
		this.amministratore = new DriverManagerDataSource(url, variabile("ARCADE_TEST_ADMIN_UTENTE", null),
				variabile("ARCADE_TEST_ADMIN_PASSWORD", null));
		this.jdbc = new JdbcTemplate(amministratore);
	}

	/** Cancella e riscrive lo scenario: ogni prova parte dagli stessi dati e dalle stesse password. */
	void ripristinaScenario() {
		new ResourceDatabasePopulator(new ClassPathResource("scenario.sql")).execute(amministratore);
		// Costo 4, il minimo di bcrypt: le prove restano veloci. Il formato è quello di produzione.
		var codificatore = new BCryptPasswordEncoder(4);
		for (String email : UTENTI_CON_PASSWORD) {
			jdbc.update("UPDATE accesso.utente SET password_hash = ? WHERE email = ?",
					"{bcrypt}" + codificatore.encode(passwordDi(email)), email);
		}
	}

	/** Esegue un altro script di prova (in {@code src/test/resources}) sopra lo scenario di base. */
	void eseguiScript(String risorsa) {
		new ResourceDatabasePopulator(new ClassPathResource(risorsa)).execute(amministratore);
	}

	/**
	 * Scrive le regole {@code Q-TOR-…} e i varchi con il file SQL dell'adattatore dei tornelli (M2 - T7), così i testi
	 * delle regole non sono ripetuti nei test. I nomi dei padiglioni sono quelli dello scenario.
	 */
	void caricaRegoleDeiTornelli() {
		String regoleEVarchi;
		try {
			regoleEVarchi = Files.readString(Path.of("../../caricamento/tornelli/sql/01-regole-e-varchi.sql"),
					StandardCharsets.UTF_8);
		} catch (IOException errore) {
			throw new UncheckedIOException(errore);
		}
		jdbc.execute((ConnectionCallback<Void>) connessione -> {
			try (Statement istruzione = connessione.createStatement()) {
				istruzione.execute("""
						CREATE TEMP TABLE t_varchi AS
						SELECT v.varco, replace(v.varco, '-', ' ') AS nome_2024, p.codice AS padiglione, p.nome AS nome_padiglione
						  FROM unnest(ARRAY['P1-Nord', 'P1-Sud', 'P2-Ovest', 'P3-Est']) AS v (varco)
						  JOIN pulito.padiglione AS p ON p.codice = left(v.varco, 2)
						""");
				istruzione.execute(regoleEVarchi);
			}
			return null;
		});
	}

	/** Una sola cifra o un solo testo letto dal database, con l'utente amministratore: serve a controllare cosa è stato scritto. */
	<T> T valore(String sql, Class<T> tipo, Object... parametri) {
		return jdbc.queryForObject(sql, tipo, parametri);
	}

	/** Cambia i dati di prova (un parametro dell'edizione, la data di creazione di un preventivo). */
	int esegui(String sql, Object... parametri) {
		return jdbc.update(sql, parametri);
	}

	/** La password di prova di questo utente, inventata per questa esecuzione dei test. */
	static String passwordDi(String email) {
		return PASSWORD.computeIfAbsent(email, e -> UUID.randomUUID().toString());
	}

	/** L'impronta della password che c'è ora nel database. */
	String improntaDi(String email) {
		return jdbc.queryForObject("SELECT password_hash FROM accesso.utente WHERE email = ?", String.class, email);
	}

	boolean deveCambiarePassword(String email) {
		return Boolean.TRUE.equals(jdbc.queryForObject(
				"SELECT deve_cambiare_password FROM accesso.utente WHERE email = ?", Boolean.class, email));
	}

	private static String variabile(String nome, String predefinito) {
		String valore = System.getenv(nome);
		return (valore == null || valore.isBlank()) ? predefinito : valore;
	}
}
