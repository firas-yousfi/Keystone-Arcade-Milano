package it.keystone.arcade.stand;

import java.util.List;

import it.keystone.arcade.commerciale.RegoleContratto;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RepositoryStand {

	private final JdbcClient jdbc;

	public RepositoryStand(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	public boolean esisteEdizione(int anno) {
		return jdbc.sql("SELECT count(*) FROM pulito.edizione WHERE anno = :anno")
				.param("anno", anno)
				.query(Integer.class)
				.single() > 0;
	}

	public boolean esistePadiglione(String codice) {
		return jdbc.sql("SELECT count(*) FROM pulito.padiglione WHERE codice = :codice")
				.param("codice", codice)
				.query(Integer.class)
				.single() > 0;
	}

	/**
	 * Gli stand disponibili nell'edizione (cioè con {@code attivo_dal} non dopo l'edizione), con lo stato che
	 * hanno in quell'edizione: venduto se c'è un contratto firmato, in preventivo se c'è un preventivo ancora
	 * valido, altrimenti libero (RegoleContratto.OCCUPA). Lo stato non è una colonna: si ricava dal contratto.
	 *
	 * @param padiglione se non è vuoto, solo gli stand di quel padiglione
	 */
	public List<Stand> elenca(int anno, String padiglione) {
		String filtroPadiglione = padiglione == null ? "" : "AND s.codice_padiglione = :padiglione";
		var interrogazione = jdbc.sql("""
				SELECT s.codice_stand,
				       s.codice_padiglione AS padiglione,
				       p.nome AS nome_padiglione,
				       s.mq,
				       s.posizione,
				       s.attivo_dal,
				       CASE WHEN o.id_contratto IS NULL THEN 'libero'
				            WHEN o.stato = 'firmato' THEN 'venduto'
				            ELSE 'in preventivo' END AS stato,
				       o.id_contratto
				  FROM commerciale.stand s
				  JOIN pulito.padiglione p ON p.codice = s.codice_padiglione
				  LEFT JOIN LATERAL (
				        SELECT c.id_contratto, c.stato
				          FROM commerciale.contratto c
				          JOIN pulito.edizione e ON e.anno = c.edizione
				         WHERE c.edizione = :anno
				           AND c.codice_stand = s.codice_stand
				           AND %s
				         ORDER BY (c.stato = 'firmato') DESC
				         LIMIT 1) o ON true
				 WHERE s.attivo_dal <= :anno
				   %s
				 ORDER BY s.codice_padiglione, s.codice_stand
				""".formatted(RegoleContratto.OCCUPA, filtroPadiglione))
				.param("anno", anno);
		if (padiglione != null) {
			interrogazione = interrogazione.param("padiglione", padiglione);
		}
		return interrogazione
				.query((riga, numero) -> new Stand(riga.getString("codice_stand"), riga.getString("padiglione"),
						riga.getString("nome_padiglione"), riga.getBigDecimal("mq"), riga.getString("posizione"),
						riga.getInt("attivo_dal"), riga.getString("stato"), riga.getString("id_contratto")))
				.list();
	}
}
