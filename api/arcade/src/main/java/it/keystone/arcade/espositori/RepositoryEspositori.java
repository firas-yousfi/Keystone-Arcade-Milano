package it.keystone.arcade.espositori;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RepositoryEspositori {

	private final JdbcClient jdbc;

	public RepositoryEspositori(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** Tutti gli espositori, senza `referente` né `email_referente`: la query non li legge nemmeno. */
	public List<Espositore> elenca() {
		return jdbc.sql("""
				SELECT id_espositore, ragione_sociale, partita_iva, settore, citta
				  FROM commerciale.espositore
				 ORDER BY id_espositore
				""")
				.query((riga, numero) -> new Espositore(riga.getString("id_espositore"),
						riga.getString("ragione_sociale"), riga.getString("partita_iva"), riga.getString("settore"),
						riga.getString("citta")))
				.list();
	}
}
