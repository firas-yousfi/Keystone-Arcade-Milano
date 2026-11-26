package it.keystone.arcade.listino;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import it.keystone.arcade.commerciale.RegoleContratto;
import it.keystone.arcade.commerciale.RegolePagamenti;
import it.keystone.arcade.listino.Listino.CondizioneListino;
import it.keystone.arcade.listino.Listino.Destinatari;
import it.keystone.arcade.listino.Listino.ParametriEdizione;
import it.keystone.arcade.listino.Listino.VoceListino;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RepositoryListino {

	/** La scadenza del saldo è 30 giorni prima del primo giorno di fiera (M1 - T5): la stessa regola della firma. */
	private static final int GIORNI_SALDO_PRIMA_DELL_APERTURA = RegolePagamenti.GIORNI_SALDO_PRIMA_DELL_APERTURA;

	private final JdbcClient jdbc;

	public RepositoryListino(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** Il listino dell'edizione, oppure niente se l'edizione non esiste o non ha voci di listino. */
	public Optional<Listino> leggi(int anno) {
		Optional<ParametriEdizione> parametri = jdbc.sql("""
				SELECT primo_giorno, data_limite_vendite, scadenza_prelazione, validita_preventivo_giorni,
				       soglia_sconto_senza_approvazione, aliquota_iva
				  FROM pulito.edizione
				 WHERE anno = :anno
				""")
				.param("anno", anno)
				.query(RepositoryListino::parametri)
				.optional();
		if (parametri.isEmpty()) {
			return Optional.empty();
		}

		// `venduti` conta le quantità delle righe dei contratti che tengono occupato il pacchetto
		// (RegoleContratto.OCCUPA): i preventivi scaduti e quelli annullati non contano.
		List<VoceListino> voci = jdbc.sql("""
				SELECT v.codice, v.voce, v.unita, v.prezzo_unitario_eur, v.disponibilita,
				       CASE WHEN v.categoria = 'maggiorazione' THEN v.percentuale END AS percentuale,
				       CASE WHEN v.categoria = 'sponsorizzazione' THEN
				            COALESCE((SELECT sum(r.quantita)
				                        FROM commerciale.riga_contratto r
				                        JOIN commerciale.contratto c ON c.id_contratto = r.id_contratto
				                        JOIN pulito.edizione e ON e.anno = c.edizione
				                       WHERE c.edizione = v.edizione
				                         AND r.codice_voce = v.codice
				                         AND %s
				                      ), 0)
				       END AS venduti
				  FROM commerciale.voce_listino v
				 WHERE v.edizione = :anno AND v.categoria <> 'condizione'
				 ORDER BY CASE v.categoria WHEN 'area' THEN 1 WHEN 'maggiorazione' THEN 2 WHEN 'extra' THEN 3 ELSE 4 END,
				          v.codice
				""".formatted(RegoleContratto.OCCUPA))
				.param("anno", anno)
				.query(RepositoryListino::voce)
				.list();

		List<CondizioneListino> condizioni = jdbc.sql("""
				SELECT codice, percentuale, note
				  FROM commerciale.voce_listino
				 WHERE edizione = :anno AND categoria = 'condizione'
				 ORDER BY codice
				""")
				.param("anno", anno)
				.query((riga, numero) -> new CondizioneListino(riga.getString("codice"),
						riga.getBigDecimal("percentuale"), riga.getString("note")))
				.list();

		if (voci.isEmpty() && condizioni.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(new Listino(anno, parametri.get(), voci, condizioni, destinatari()));
	}

	/** I destinatari dei messaggi automatici ({@code commerciale.destinatario}). */
	public Destinatari destinatari() {
		Map<String, String> scritti = new HashMap<>();
		jdbc.sql("SELECT codice, email FROM commerciale.destinatario")
				.query(riga -> {
					scritti.put(riga.getString("codice"), riga.getString("email"));
				});
		return new Destinatari(scritti.get("amministrazione"), scritti.get("ufficio_commerciale"),
				scritti.get("direttore_commerciale"));
	}

	private static ParametriEdizione parametri(ResultSet riga, int numero) throws SQLException {
		LocalDate primoGiorno = riga.getObject("primo_giorno", LocalDate.class);
		return new ParametriEdizione(primoGiorno, primoGiorno.minusDays(GIORNI_SALDO_PRIMA_DELL_APERTURA),
				riga.getObject("data_limite_vendite", LocalDate.class),
				riga.getObject("scadenza_prelazione", LocalDate.class), riga.getInt("validita_preventivo_giorni"),
				riga.getBigDecimal("soglia_sconto_senza_approvazione"), riga.getBigDecimal("aliquota_iva"));
	}

	private static VoceListino voce(ResultSet riga, int numero) throws SQLException {
		Integer disponibilita = riga.getObject("disponibilita", Integer.class);
		BigDecimal vendutiTotale = riga.getBigDecimal("venduti");
		Integer venduti = vendutiTotale == null ? null : vendutiTotale.intValue();
		Integer disponibili = (disponibilita == null || venduti == null) ? null : disponibilita - venduti;
		return new VoceListino(riga.getString("codice"), riga.getString("voce"), riga.getString("unita"),
				riga.getBigDecimal("prezzo_unitario_eur"), riga.getBigDecimal("percentuale"), disponibilita, venduti,
				disponibili);
	}
}
