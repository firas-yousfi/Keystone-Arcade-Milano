package it.keystone.arcade.presenze;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import it.keystone.arcade.presenze.Andamento.NomePadiglione;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Le letture di {@code GET /api/presenze}. Le presenze stimate vengono dalla vista {@code kpi.presenze_stimate}
 * (M2 - T13); permanenza, capienze e soglia sono dati del database, mai del codice.
 */
@Repository
class RepositoryPresenze {

	private final JdbcClient jdbc;

	RepositoryPresenze(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** Le presenze stimate di un padiglione in un istante della griglia di 5 minuti. */
	record Stima(int edizione, Instant istante, String padiglione, int presenze) {
	}

	record Padiglione(String codice, Integer capienza) {
	}

	record Ora(Instant inizio, int persone) {
	}

	/** L'ora del database e il giorno che è a Milano in questo momento. */
	record Adesso(Instant istante, LocalDate giorno) {
	}

	List<Stima> stime(LocalDate giorno, String origine) {
		return jdbc.sql("""
				SELECT edizione, istante, codice_padiglione, presenze
				  FROM kpi.presenze_stimate
				 WHERE giorno = :giorno AND origine = :origine
				 ORDER BY istante, codice_padiglione
				""").param("giorno", giorno).param("origine", origine)
				.query((riga, numero) -> new Stima(riga.getInt("edizione"),
						riga.getObject("istante", OffsetDateTime.class).toInstant(), riga.getString("codice_padiglione"),
						riga.getInt("presenze")))
				.list();
	}

	/**
	 * L'ora con più persone entrate, con la stessa definizione di {@code kpi.picco_presenza}
	 * ({@code entrati_in_un_ora}: ora piena dell'orologio; a parità, la prima). Non si legge da quella vista perché
	 * ricalcola ogni volta tutte le edizioni (circa 2,5 secondi sui dati veri) e il cruscotto chiama ogni pochi
	 * secondi; {@code PresenzeTest} controlla che i due valori siano uguali.
	 */
	Optional<Ora> oraDiPunta(LocalDate giorno, String origine) {
		return jdbc.sql("""
				SELECT date_trunc('hour', istante AT TIME ZONE 'Europe/Rome') AT TIME ZONE 'Europe/Rome' AS inizio,
				       sum(persone_contate)::int AS persone
				  FROM pulito.ingresso
				 WHERE giorno = :giorno AND origine = :origine
				 GROUP BY 1
				 ORDER BY persone DESC, inizio
				 LIMIT 1
				""").param("giorno", giorno).param("origine", origine)
				.query((riga, numero) -> new Ora(riga.getObject("inizio", OffsetDateTime.class).toInstant(),
						riga.getInt("persone")))
				.optional();
	}

	/** L'istante dell'ultima lettura valida del giorno: per il simulatore è «adesso». */
	Instant ultimaLettura(LocalDate giorno, String origine) {
		return jdbc.sql("""
				SELECT max(istante) AS ultima FROM pulito.ingresso
				 WHERE giorno = :giorno AND origine = :origine AND persone_contate > 0
				""").param("giorno", giorno).param("origine", origine)
				.query((riga, numero) -> riga.getObject("ultima", OffsetDateTime.class).toInstant()).single();
	}

	Adesso adesso() {
		return jdbc.sql("SELECT now() AS istante, (now() AT TIME ZONE 'Europe/Rome')::date AS giorno")
				.query((riga, numero) -> new Adesso(riga.getObject("istante", OffsetDateTime.class).toInstant(),
						riga.getObject("giorno", LocalDate.class)))
				.single();
	}

	List<Padiglione> padiglioni() {
		return jdbc.sql("SELECT codice, capienza FROM pulito.padiglione ORDER BY codice")
				.query((riga, numero) -> new Padiglione(riga.getString("codice"),
						riga.getObject("capienza", Integer.class)))
				.list();
	}

	List<NomePadiglione> nomiPadiglioni() {
		return jdbc.sql("SELECT codice, nome FROM pulito.padiglione ORDER BY codice")
				.query((riga, numero) -> new NomePadiglione(riga.getString("codice"), riga.getString("nome")))
				.list();
	}

	/** L'ora di chiusura, come «19:00»: da lì in poi la vista dà zero. */
	String chiusura() {
		return jdbc.sql("SELECT to_char(chiusura, 'HH24:MI') FROM kpi.parametro").query(String.class).single();
	}

	int permanenzaMinuti() {
		return jdbc.sql("SELECT permanenza_minuti FROM kpi.parametro").query(Integer.class).single();
	}

	BigDecimal soglia(int edizione) {
		return jdbc.sql("SELECT soglia_avviso_presenze FROM pulito.edizione WHERE anno = :edizione")
				.param("edizione", edizione).query(BigDecimal.class).single();
	}
}
