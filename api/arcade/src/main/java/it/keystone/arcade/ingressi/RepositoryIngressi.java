package it.keystone.arcade.ingressi;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import it.keystone.arcade.ingressi.BloccoLetture.Lettura;
import it.keystone.arcade.ingressi.EsitoBlocco.Scartata;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Le scritture di {@code POST /api/ingressi}: dal grezzo alle regole e da lì al pulito o alla quarantena, dentro una
 * transazione sola. Le tabelle {@code t_…} sono temporanee e spariscono alla fine della transazione.
 */
@Repository
class RepositoryIngressi {

	private final JdbcTemplate jdbc;

	RepositoryIngressi(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	Set<String> varchi() {
		return Set.copyOf(jdbc.queryForList("SELECT codice FROM pulito.varco", String.class));
	}

	/**
	 * Un blocco alla volta: due blocchi insieme con lo stesso biglietto non vedrebbero le letture l'uno dell'altro. È lo
	 * stesso avviso dell'adattatore dei tornelli: l'API non scrive nemmeno mentre si caricano i file.
	 */
	void unBloccoAllaVolta() {
		jdbc.query("SELECT pg_advisory_xact_lock(hashtext('caricamento.tornelli'))::text", riga -> {
		});
	}

	/** Le letture così come sono arrivate, anche quelle rinviate. Restituisce i loro numeri di ricezione. */
	Long[] salvaNelGrezzo(List<Lettura> letture) {
		return jdbc.queryForList("""
				INSERT INTO grezzo.ingressi_api (id_evento, codice_biglietto, varco, istante, esito, origine)
				SELECT u.id_evento, u.codice, u.varco, u.istante, u.esito, u.origine
				  FROM unnest(?::text[], ?::text[], ?::text[], ?::text[], ?::text[], ?::text[])
				       WITH ORDINALITY AS u (id_evento, codice, varco, istante, esito, origine, numero)
				 ORDER BY u.numero
				RETURNING id_ricezione
				""", Long.class, colonna(letture, Lettura::idEvento), colonna(letture, Lettura::codiceBiglietto),
				colonna(letture, Lettura::varco), colonna(letture, Lettura::istante),
				colonna(letture, Lettura::esito), colonna(letture, Lettura::origine)).toArray(Long[]::new);
	}

	/**
	 * Le letture da contare: quelle di questo blocco, lette dal grezzo, il cui identificatore non era mai arrivato prima
	 * (nemmeno più su nello stesso blocco). Una lettura rinviata resta nel grezzo e si ferma qui.
	 */
	int preparaLeNuove(Long[] ricezioni) {
		jdbc.execute("""
				CREATE TEMP TABLE t_arrivata (id_ricezione bigint PRIMARY KEY, id_evento text NOT NULL, codice text NOT NULL,
				       varco text NOT NULL, istante timestamptz NOT NULL, accettato boolean NOT NULL, origine text NOT NULL,
				       contenuto text NOT NULL) ON COMMIT DROP
				""");
		return jdbc.update("""
				INSERT INTO t_arrivata
				SELECT g.id_ricezione, g.id_evento, g.codice_biglietto, g.varco, g.istante::timestamptz, g.esito = 'OK',
				       coalesce(g.origine, 'reale'),
				       concat_ws(',', g.id_evento, g.codice_biglietto, g.varco, g.istante, g.esito, coalesce(g.origine, ''))
				  FROM grezzo.ingressi_api AS g
				 WHERE g.id_ricezione = ANY (?::bigint[])
				   AND NOT EXISTS (SELECT 1 FROM grezzo.ingressi_api AS prima
				                    WHERE prima.id_evento = g.id_evento AND prima.id_ricezione < g.id_ricezione)
				""", (Object) ricezioni);
	}

	/** Le origini delle letture nuove: le regole si applicano a una per volta. */
	List<String> origini() {
		return jdbc.queryForList("SELECT DISTINCT origine FROM t_arrivata ORDER BY origine", String.class);
	}

	/**
	 * Prepara {@code t_lettura} per le regole: le letture nuove di questa origine (numeri di riga da 1) e, con un numero
	 * negativo, le letture accettate già nel pulito degli stessi biglietti e della stessa origine, dal giorno prima al
	 * giorno dopo. Così una doppia lettura o un rientro si riconoscono anche a cavallo di due blocchi. Il biglietto è
	 * quello dell'edizione dell'anno della lettura, come nell'adattatore.
	 */
	void preparaLeRegole(String origine) {
		jdbc.execute("DROP TABLE IF EXISTS t_lettura, t_esito, t_valida, t_passaggio, t_pulita");
		jdbc.execute("""
				CREATE TEMP TABLE t_lettura (numero_riga integer PRIMARY KEY, id_ricezione bigint, tipo_salvato text,
				       codice text NOT NULL, accettato boolean NOT NULL, istante timestamptz NOT NULL,
				       codice_varco text NOT NULL, codice_padiglione text NOT NULL, giorno date NOT NULL, ora time NOT NULL,
				       biglietto_trovato boolean NOT NULL, codice_tipo text, giorno_valido date, persone smallint,
				       data_acquisto timestamptz) ON COMMIT DROP
				""");
		jdbc.execute("""
				CREATE TEMP TABLE t_esito (numero_riga integer NOT NULL, codice_regola text NOT NULL,
				       corretta boolean NOT NULL, in_quarantena boolean NOT NULL, motivo text,
				       PRIMARY KEY (numero_riga, codice_regola)) ON COMMIT DROP
				""");
		jdbc.update("""
				WITH nuova AS (
				    SELECT row_number() OVER (ORDER BY id_ricezione)::int AS numero_riga, id_ricezione,
				           NULL::text AS tipo_salvato, codice, accettato, istante, varco
				      FROM t_arrivata WHERE origine = ?
				), giorno_nuovo AS (
				    SELECT DISTINCT codice, (istante AT TIME ZONE 'Europe/Rome')::date AS giorno FROM nuova WHERE accettato
				), salvata AS (
				    SELECT -(row_number() OVER (ORDER BY i.istante DESC, i.id_ingresso DESC))::int AS numero_riga,
				           NULL::bigint AS id_ricezione, i.tipo_passaggio AS tipo_salvato, i.codice_biglietto AS codice,
				           true AS accettato, i.istante, i.codice_varco AS varco
				      FROM pulito.ingresso AS i
				     WHERE i.origine = ? AND i.accettato
				       AND EXISTS (SELECT 1 FROM giorno_nuovo AS n
				                    WHERE n.codice = i.codice_biglietto AND i.giorno BETWEEN n.giorno - 1 AND n.giorno + 1)
				), tutte AS (
				    SELECT * FROM nuova UNION ALL SELECT * FROM salvata
				)
				INSERT INTO t_lettura
				SELECT t.numero_riga, t.id_ricezione, t.tipo_salvato, t.codice, t.accettato, t.istante, v.codice,
				       v.codice_padiglione, l.giorno, l.ora, o.id_ordine IS NOT NULL,
				       CASE WHEN o.id_ordine IS NOT NULL THEN b.codice_tipo END,
				       CASE WHEN o.id_ordine IS NOT NULL THEN b.giorno_valido END,
				       CASE WHEN o.id_ordine IS NOT NULL THEN b.persone END, o.data_acquisto
				  FROM tutte AS t
				  CROSS JOIN LATERAL (SELECT (t.istante AT TIME ZONE 'Europe/Rome')::date AS giorno,
				                             (t.istante AT TIME ZONE 'Europe/Rome')::time AS ora) AS l
				  JOIN pulito.varco AS v ON v.codice = t.varco
				  LEFT JOIN pulito.biglietto AS b ON b.id_biglietto = t.codice
				  LEFT JOIN pulito.ordine AS o ON o.id_ordine = b.id_ordine AND o.edizione = extract(year FROM l.giorno)
				""", origine, origine);
		jdbc.execute("ANALYZE t_lettura");
	}

	/**
	 * Se le regole cambierebbero una lettura che è già nel pulito (una lettura nuova è arrivata in ritardo), distribuisce
	 * i tipi del gruppo come dice {@link LettureInRitardo}.
	 */
	void sistemaLeLettureInRitardo() {
		Map<String, List<LettureInRitardo.Riga>> gruppi = new LinkedHashMap<>();
		jdbc.query("""
				SELECT l.codice, l.giorno, l.numero_riga, l.tipo_salvato, p.tipo_passaggio
				  FROM t_lettura AS l
				  LEFT JOIN t_pulita AS p USING (numero_riga)
				 WHERE l.accettato
				   AND (l.codice, l.giorno) IN (SELECT l2.codice, l2.giorno FROM t_lettura AS l2
				                                  LEFT JOIN t_pulita AS p2 USING (numero_riga)
				                                 WHERE l2.tipo_salvato IS NOT NULL
				                                   AND l2.tipo_salvato IS DISTINCT FROM p2.tipo_passaggio)
				 ORDER BY l.codice, l.giorno, l.istante, l.numero_riga
				""", riga -> {
			gruppi.computeIfAbsent(riga.getString("giorno") + " " + riga.getString("codice"), g -> new ArrayList<>())
					.add(new LettureInRitardo.Riga(riga.getInt("numero_riga"), riga.getString("tipo_salvato"),
							riga.getString("tipo_passaggio")));
		});
		for (List<LettureInRitardo.Riga> gruppo : gruppi.values()) {
			LettureInRitardo.distribuisci(gruppo).forEach((numeroRiga, tipo) -> jdbc
					.update("UPDATE t_pulita SET tipo_passaggio = ? WHERE numero_riga = ?", tipo, numeroRiga));
		}
	}

	/** Scrive nel pulito le letture nuove che nessuna regola ha mandato in quarantena. Restituisce quante sono. */
	int scriviNelPulito(String origine) {
		return jdbc.update("""
				INSERT INTO pulito.ingresso (fonte, riga_grezza, id_evento, codice_biglietto, codice_varco, codice_padiglione,
				                             istante, giorno, accettato, tipo_passaggio, persone_contate, origine)
				SELECT 'api', a.id_ricezione, a.id_evento, p.codice, p.codice_varco, p.codice_padiglione, p.istante, p.giorno,
				       p.accettato, p.tipo_passaggio,
				       CASE WHEN p.tipo_passaggio IN ('ingresso', 'componente_gruppo') THEN 1 ELSE 0 END, ?
				  FROM t_pulita AS p
				  JOIN t_lettura AS l USING (numero_riga)
				  JOIN t_arrivata AS a ON a.id_ricezione = l.id_ricezione
				 ORDER BY a.id_ricezione
				""", origine);
	}

	/** Mette in quarantena le letture nuove che una regola ha scartato, con il motivo della regola. */
	void scriviInQuarantena() {
		jdbc.update("""
				INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, contenuto_grezzo, codice_regola,
				                                        motivo, proposta)
				SELECT 'api', 'grezzo.ingressi_api', a.id_ricezione, a.contenuto, e.codice_regola, e.motivo,
				       CASE e.codice_regola
				            WHEN 'Q-TOR-06' THEN 'Se il biglietto è stato venduto in giornata, ricontrollare quando arriva il file della biglietteria; altrimenti escludere la riga.'
				            ELSE 'Controllare il biglietto con la biglietteria e l''orario con chi gestisce i varchi; se la lettura è giusta così, escludere la riga.'
				       END
				  FROM t_esito AS e
				  JOIN t_lettura AS l USING (numero_riga)
				  JOIN t_arrivata AS a ON a.id_ricezione = l.id_ricezione
				 WHERE e.in_quarantena
				 ORDER BY a.id_ricezione, e.codice_regola
				""");
	}

	/** Una riga per lettura scartata, con il motivo per chi l'ha mandata (per Q-TOR-06 il testo della scheda 13). */
	List<Scartata> scartate() {
		return jdbc.query("""
				SELECT a.id_evento,
				       string_agg(CASE e.codice_regola WHEN 'Q-TOR-06' THEN 'Codice biglietto sconosciuto' ELSE r.motivo END,
				                  '; ' ORDER BY e.codice_regola) || ': in quarantena.' AS motivo
				  FROM t_esito AS e
				  JOIN qualita.regola AS r ON r.codice = e.codice_regola
				  JOIN t_lettura AS l USING (numero_riga)
				  JOIN t_arrivata AS a ON a.id_ricezione = l.id_ricezione
				 WHERE e.in_quarantena
				 GROUP BY a.id_ricezione, a.id_evento
				 ORDER BY a.id_ricezione
				""", (riga, numero) -> new Scartata(riga.getString("id_evento"), riga.getString("motivo")));
	}

	private static String[] colonna(List<Lettura> letture, Function<Lettura, String> campo) {
		return letture.stream().map(campo).toArray(String[]::new);
	}
}
