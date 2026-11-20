package it.keystone.arcade.anomalie;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Le letture e l'unica scrittura sulla coda delle anomalie ({@code quarantena.riga_quarantena}). Le righe non si
 * cancellano mai e il grezzo non si tocca: si cambia solo lo stato, con chi e quando.
 */
@Repository
class RepositoryAnomalie {

	private static final String SELEZIONE = """
			SELECT q.id, q.fonte, q.contenuto_grezzo, q.codice_regola, q.motivo, q.proposta, q.stato, u.email AS gestita_da,
			       q.gestita_il
			  FROM quarantena.riga_quarantena AS q
			  LEFT JOIN accesso.utente AS u ON u.id_utente = q.gestita_da
			""";

	private final JdbcClient jdbc;

	RepositoryAnomalie(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** Le anomalie in ordine di numero, con i filtri che ci sono ({@code null} = nessun filtro). */
	List<Anomalia> elenca(String stato, String fonte) {
		return jdbc.sql(SELEZIONE + """
				 WHERE (CAST(:stato AS text) IS NULL OR q.stato = CAST(:stato AS text))
				   AND (CAST(:fonte AS text) IS NULL OR q.fonte = CAST(:fonte AS text))
				 ORDER BY q.id
				""").param("stato", stato, Types.VARCHAR).param("fonte", fonte, Types.VARCHAR)
				.query(RepositoryAnomalie::daRiga).list();
	}

	Optional<Anomalia> trova(long id) {
		return jdbc.sql(SELEZIONE + " WHERE q.id = :id").param("id", id).query(RepositoryAnomalie::daRiga)
				.optional();
	}

	/**
	 * Segna la riga come gestita da questo utente, adesso. Il {@code WHERE stato = 'da_gestire'} fa vincere una sola
	 * di due chiamate arrivate insieme: l'altra non trova più niente da cambiare.
	 *
	 * @return {@code true} se la riga era ancora da gestire e adesso non lo è più
	 */
	boolean segnaGestita(long id, String stato, String nota, String emailUtente) {
		return jdbc.sql("""
				UPDATE quarantena.riga_quarantena
				   SET stato = :stato, nota = :nota, gestita_il = now(),
				       gestita_da = (SELECT id_utente FROM accesso.utente WHERE email = :email)
				 WHERE id = :id AND stato = 'da_gestire'
				""").param("stato", stato).param("nota", nota, Types.VARCHAR).param("email", emailUtente)
				.param("id", id).update() == 1;
	}

	private static Anomalia daRiga(ResultSet riga, int numero) throws SQLException {
		OffsetDateTime gestitaIl = riga.getObject("gestita_il", OffsetDateTime.class);
		return new Anomalia(riga.getLong("id"), riga.getString("fonte"), riga.getString("contenuto_grezzo"),
				riga.getString("codice_regola"), riga.getString("motivo"), riga.getString("proposta"),
				riga.getString("stato"), riga.getString("gestita_da"),
				gestitaIl == null ? null : gestitaIl.toInstant().toString());
	}
}
