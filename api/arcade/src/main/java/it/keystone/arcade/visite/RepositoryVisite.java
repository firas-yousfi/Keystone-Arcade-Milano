package it.keystone.arcade.visite;

import java.time.LocalDate;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Le scritture e le letture di {@code POST /api/visite}. L'ora è sempre quella del server: la prende il database
 * ({@code ricevuto_il}, {@code now()}) e il resto si ricava da lì; il telefono non manda nessuna ora.
 */
@Repository
class RepositoryVisite {

	private final JdbcClient jdbc;

	RepositoryVisite(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	boolean standEsiste(String codiceStand) {
		return jdbc.sql("SELECT EXISTS (SELECT 1 FROM commerciale.stand WHERE codice_stand = :stand)")
				.param("stand", codiceStand).query(Boolean.class).single();
	}

	/** La chiamata così come è arrivata, con l'ora del server. Resta nel grezzo qualunque sia l'esito. */
	long salvaNelGrezzo(NuovaVisita visita) {
		return jdbc.sql("""
				INSERT INTO grezzo.visite_api (codice_stand, codice_biglietto, codice_giorno, scansionato_da, origine)
				VALUES (:stand, :biglietto, :giorno, :da, :origine)
				RETURNING id_ricezione
				""")
				.param("stand", visita.codiceStand()).param("biglietto", visita.codiceBiglietto())
				.param("giorno", visita.codiceGiorno()).param("da", visita.scansionatoDa())
				.param("origine", visita.origine()).query(Long.class).single();
	}

	/** Il giorno della chiamata, in ora italiana. */
	LocalDate giornoDi(long idRicezione) {
		return jdbc.sql("""
				SELECT (ricevuto_il AT TIME ZONE 'Europe/Rome')::date FROM grezzo.visite_api
				 WHERE id_ricezione = :id
				""").param("id", idRicezione).query(LocalDate.class).single();
	}

	/**
	 * L'edizione della visita: quella che comprende il giorno della chiamata; fuori dai giorni della fiera (prove,
	 * demo) la più vicina. Vuoto solo se non c'è nessuna edizione.
	 */
	Integer edizioneDi(LocalDate giorno) {
		return jdbc.sql("""
				SELECT anno FROM pulito.edizione
				 ORDER BY (:giorno BETWEEN primo_giorno AND ultimo_giorno) DESC,
				          abs(primo_giorno - :giorno), anno DESC
				 LIMIT 1
				""").param("giorno", giorno).query(Integer.class).optional().orElse(null);
	}

	boolean bigliettoEsiste(String codiceBiglietto) {
		return jdbc.sql("SELECT EXISTS (SELECT 1 FROM pulito.biglietto WHERE id_biglietto = :biglietto)")
				.param("biglietto", codiceBiglietto).query(Boolean.class).single();
	}

	/** Il biglietto ha un ingresso accettato ai tornelli in quel giorno. */
	boolean bigliettoEntratoIl(String codiceBiglietto, LocalDate giorno) {
		return jdbc.sql("""
				SELECT EXISTS (SELECT 1 FROM pulito.ingresso
				                WHERE codice_biglietto = :biglietto AND giorno = :giorno AND accettato)
				""").param("biglietto", codiceBiglietto).param("giorno", giorno).query(Boolean.class).single();
	}

	/**
	 * Scrive la visita nel pulito, con l'istante e il giorno presi dalla riga del grezzo. Restituisce falso se il
	 * biglietto ha già timbrato quello stand quel giorno (vincolo unico: vale anche con due chiamate insieme).
	 */
	boolean salvaNelPulito(long idRicezione, int edizione, String codiceBiglietto, String origine) {
		return jdbc.sql("""
				INSERT INTO pulito.visita (id_ricezione, codice_stand, edizione, istante, giorno, codice_biglietto,
				                           scansionato_da, origine)
				SELECT id_ricezione, codice_stand, :edizione, ricevuto_il,
				       (ricevuto_il AT TIME ZONE 'Europe/Rome')::date, :biglietto, scansionato_da, :origine
				  FROM grezzo.visite_api
				 WHERE id_ricezione = :id
				ON CONFLICT (codice_biglietto, codice_stand, giorno) DO NOTHING
				""").param("id", idRicezione).param("edizione", edizione).param("biglietto", codiceBiglietto)
				.param("origine", origine).update() == 1;
	}

	/** Una visita del simulatore: anonima, senza biglietto. */
	void salvaNelPulitoAnonima(long idRicezione, int edizione) {
		jdbc.sql("""
				INSERT INTO pulito.visita (id_ricezione, codice_stand, edizione, istante, giorno, codice_biglietto,
				                           scansionato_da, origine)
				SELECT id_ricezione, codice_stand, :edizione, ricevuto_il,
				       (ricevuto_il AT TIME ZONE 'Europe/Rome')::date, NULL, scansionato_da, 'simulatore'
				  FROM grezzo.visite_api
				 WHERE id_ricezione = :id
				""").param("id", idRicezione).param("edizione", edizione).update();
	}

	void mettiInQuarantena(long idRicezione, String codiceRegola, String motivo, String proposta, String contenuto) {
		jdbc.sql("""
				INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, contenuto_grezzo,
				                                        codice_regola, motivo, proposta)
				VALUES ('api', 'grezzo.visite_api', :id, :contenuto, :regola, :motivo, :proposta)
				""").param("id", idRicezione).param("contenuto", contenuto).param("regola", codiceRegola)
				.param("motivo", motivo).param("proposta", proposta).update();
	}

	/** Stand e padiglioni timbrati da quel biglietto in quel giorno, e i padiglioni della fiera. */
	int[] timbri(String codiceBiglietto, LocalDate giorno) {
		return jdbc.sql("""
				SELECT count(DISTINCT v.codice_stand)::int AS stand,
				       count(DISTINCT s.codice_padiglione)::int AS padiglioni,
				       (SELECT count(*)::int FROM pulito.padiglione) AS totali
				  FROM pulito.visita AS v
				  JOIN commerciale.stand AS s ON s.codice_stand = v.codice_stand
				 WHERE v.codice_biglietto = :biglietto AND v.giorno = :giorno
				""").param("biglietto", codiceBiglietto).param("giorno", giorno)
				.query((riga, numero) -> new int[] { riga.getInt("stand"), riga.getInt("padiglioni"),
						riga.getInt("totali") })
				.single();
	}
}
