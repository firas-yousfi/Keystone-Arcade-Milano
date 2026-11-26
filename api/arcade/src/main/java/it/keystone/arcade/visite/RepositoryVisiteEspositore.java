package it.keystone.arcade.visite;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Le visite del proprio stand. L'espositore arriva sempre dal login: ogni query parte dal suo {@code id_espositore}
 * e dai suoi contratti non annullati, mai da uno stand scelto da chi chiama. L'API legge con {@code ruolo_api}, che
 * vede tutto: il filtro per espositore sta qui, ed è questo che la prova «A non vede B» controlla.
 */
@Repository
class RepositoryVisiteEspositore {

	record VisitaOraria(LocalDate data, LocalTime ora, int visite) {
	}

	/** Lo stand di chi guarda, con quello che il portale scrive in testa alla pagina. */
	record StandProprio(String codiceStand, String padiglione, BigDecimal mq, String posizione) {
	}

	private final JdbcClient jdbc;

	RepositoryVisiteEspositore(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** L'ultima edizione in cui l'espositore ha visite; se non ne ha, l'ultima in cui ha un contratto. */
	Optional<Integer> edizionePredefinita(String idEspositore) {
		return jdbc.sql("""
				SELECT c.edizione
				  FROM commerciale.contratto AS c
				 WHERE c.id_espositore = :espositore AND c.stato NOT IN ('annullato', 'disdetto')
				 ORDER BY EXISTS (SELECT 1 FROM pulito.visite_per_ora AS v
				                   WHERE v.codice_stand = c.codice_stand AND v.edizione = c.edizione) DESC,
				          c.edizione DESC
				 LIMIT 1
				""").param("espositore", idEspositore).query(Integer.class).optional();
	}

	/** Lo stand dell'espositore in quell'edizione (contratto non annullato); vuoto se non ne ha. */
	Optional<StandProprio> standDi(String idEspositore, int edizione) {
		return jdbc.sql("""
				SELECT s.codice_stand, s.codice_padiglione, s.mq, s.posizione
				  FROM commerciale.contratto AS c
				  JOIN commerciale.stand AS s ON s.codice_stand = c.codice_stand
				 WHERE c.id_espositore = :espositore AND c.edizione = :edizione AND c.stato NOT IN ('annullato', 'disdetto')
				 ORDER BY s.codice_stand
				 LIMIT 1
				""").param("espositore", idEspositore).param("edizione", edizione)
				.query((riga, numero) -> new StandProprio(riga.getString("codice_stand"),
						riga.getString("codice_padiglione"), riga.getBigDecimal("mq"), riga.getString("posizione")))
				.optional();
	}

	List<VisitaOraria> perOra(String codiceStand, int edizione) {
		return jdbc.sql("""
				SELECT data, ora, sum(visite)::int AS visite
				  FROM pulito.visite_per_ora
				 WHERE codice_stand = :stand AND edizione = :edizione
				 GROUP BY data, ora
				 ORDER BY data, ora
				""").param("stand", codiceStand).param("edizione", edizione)
				.query((riga, numero) -> new VisitaOraria(riga.getObject("data", LocalDate.class),
						riga.getObject("ora", LocalTime.class), riga.getInt("visite")))
				.list();
	}
}
