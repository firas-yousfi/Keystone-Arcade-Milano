package it.keystone.arcade.contratti;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import it.keystone.arcade.commerciale.RegoleContratto;
import it.keystone.arcade.commerciale.RegolePagamenti.Importi;
import it.keystone.arcade.commerciale.RegolePagamenti.Scadenze;
import it.keystone.arcade.contratti.Contratto.EspositoreDelContratto;
import it.keystone.arcade.contratti.Contratto.Pagamento;
import it.keystone.arcade.contratti.Contratto.RigaDelContratto;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Le query di {@code commerciale.contratto} e delle sue righe e pagamenti: la lettura di
 * {@code GET /api/contratti} e le scritture di approvazione, firma e pagamenti. Lo fa con {@code ruolo_api}, che
 * può inserire e aggiornare queste tabelle ma non cancellare.
 */
@Repository
public class RepositoryContratti {

	/** I dati di un contratto che servono a decidere se si può approvare, firmare o pagare. */
	public record DatiContratto(String idContratto, int edizione, String stato, BigDecimal imponibileEur,
			boolean scaduto, LocalDate primoGiorno, LocalDate dataLimiteVendite, BigDecimal dovutoDisdettaEur) {
	}

	private final JdbcClient jdbc;

	public RepositoryContratti(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** Oggi, con la data del server nel fuso di Milano: la stessa «ora» per la firma, il ritardo e la scadenza. */
	public LocalDate oggi() {
		return jdbc.sql("SELECT (now() AT TIME ZONE 'Europe/Rome')::date")
				.query((riga, numero) -> riga.getObject(1, LocalDate.class))
				.single();
	}

	/**
	 * I contratti e i preventivi che rispondono ai filtri (quelli vuoti non si applicano), ognuno con righe e
	 * pagamenti, ordinati per edizione e codice. La bozza non c'è: esiste solo nell'app.
	 */
	public List<Contratto> elenca(Integer edizione, String stato, String idEspositore, String codiceStand,
			String idContratto) {
		Map<String, Object> parametri = new HashMap<>();
		StringBuilder dentro = new StringBuilder();
		if (edizione != null) {
			dentro.append(" AND c.edizione = :edizione");
			parametri.put("edizione", edizione);
		}
		if (idEspositore != null) {
			dentro.append(" AND c.id_espositore = :idEspositore");
			parametri.put("idEspositore", idEspositore);
		}
		if (codiceStand != null) {
			dentro.append(" AND c.codice_stand = :codiceStand");
			parametri.put("codiceStand", codiceStand);
		}
		if (idContratto != null) {
			dentro.append(" AND c.id_contratto = :idContratto");
			parametri.put("idContratto", idContratto);
		}
		String fuori = "";
		if (stato != null) {
			fuori = "WHERE t.stato = :stato";
			parametri.put("stato", stato);
		}

		// «acconto pagato» e «saldato» non sono salvati: si ricavano dalle date dei pagamenti.
		List<Contratto> intestazioni = jdbc.sql("""
				SELECT * FROM (
				  SELECT c.id_contratto, c.edizione, c.codice_stand, c.id_espositore, e.ragione_sociale, e.email_referente,
				         c.sconto_pct, c.imponibile_listino_eur, c.imponibile_eur, c.data_firma, u.email AS chiusore,
				         c.approvato_da, c.commento_approvazione, c.rinnovo,
				         coalesce(c.aliquota_iva, ed.aliquota_iva) AS aliquota_iva, c.disdetto_il, c.dovuto_disdetta_eur,
				         CASE WHEN c.stato IN ('in approvazione', 'da firmare') AND c.creato_il IS NOT NULL
				              THEN (c.creato_il AT TIME ZONE 'Europe/Rome')::date + ed.validita_preventivo_giorni END AS valido_fino_al,
				         CASE WHEN c.stato <> 'firmato' THEN c.stato
				              WHEN EXISTS (SELECT 1 FROM commerciale.pagamento p
				                            WHERE p.id_contratto = c.id_contratto AND p.tipo = 'saldo' AND p.pagato_il IS NOT NULL)
				                   THEN 'saldato'
				              WHEN EXISTS (SELECT 1 FROM commerciale.pagamento p
				                            WHERE p.id_contratto = c.id_contratto AND p.tipo = 'acconto' AND p.pagato_il IS NOT NULL)
				                   THEN 'acconto pagato'
				              ELSE 'firmato' END AS stato
				    FROM commerciale.contratto c
				    LEFT JOIN commerciale.espositore e ON e.id_espositore = c.id_espositore
				    LEFT JOIN accesso.utente u ON u.id_utente = c.chiusore
				    JOIN pulito.edizione ed ON ed.anno = c.edizione
				   WHERE c.stato <> 'bozza'%s
				) t %s
				ORDER BY t.edizione, t.id_contratto
				""".formatted(dentro, fuori))
				.params(parametri)
				.query(RepositoryContratti::intestazione)
				.list();
		if (intestazioni.isEmpty()) {
			return intestazioni;
		}

		List<String> ids = intestazioni.stream().map(Contratto::idContratto).toList();
		Map<String, List<RigaDelContratto>> righe = new LinkedHashMap<>();
		jdbc.sql("""
				SELECT id_contratto, riga, codice_voce, descrizione, quantita, prezzo_unitario_eur, importo_eur
				  FROM commerciale.riga_contratto
				 WHERE id_contratto IN (:ids)
				 ORDER BY id_contratto, riga
				""")
				.param("ids", ids)
				.query(riga -> {
					righe.computeIfAbsent(riga.getString("id_contratto"), k -> new ArrayList<>())
							.add(new RigaDelContratto(riga.getInt("riga"), riga.getString("codice_voce"),
									riga.getString("descrizione"), Contratto.quantitaIntera(riga.getBigDecimal("quantita")),
									riga.getBigDecimal("prezzo_unitario_eur"), riga.getBigDecimal("importo_eur")));
				});

		LocalDate oggi = oggi();
		Map<String, List<Pagamento>> pagamenti = new LinkedHashMap<>();
		jdbc.sql("""
				SELECT id_contratto, tipo, scadenza, importo_previsto_eur, pagato_il, importo_eur
				  FROM commerciale.pagamento
				 WHERE id_contratto IN (:ids)
				 ORDER BY id_contratto, CASE tipo WHEN 'acconto' THEN 1 ELSE 2 END
				""")
				.param("ids", ids)
				.query(riga -> {
					pagamenti.computeIfAbsent(riga.getString("id_contratto"), k -> new ArrayList<>())
							.add(Pagamento.calcola(riga.getString("tipo"), riga.getObject("scadenza", LocalDate.class),
									riga.getObject("pagato_il", LocalDate.class), riga.getBigDecimal("importo_eur"),
									riga.getBigDecimal("importo_previsto_eur"), oggi));
				});

		List<Contratto> completi = new ArrayList<>();
		for (Contratto c : intestazioni) {
			completi.add(new Contratto(c.idContratto(), c.edizione(), c.stato(), c.codiceStand(), c.idEspositore(),
					c.espositore(), c.scontoPct(), c.imponibileListinoEur(), c.imponibileEur(), c.aliquotaIva(), c.ivaEur(),
					c.totaleConIvaEur(), c.validoFinoAl(), c.dataFirma(), c.chiusore(), c.approvatoDa(),
					c.commentoApprovazione(), c.rinnovo(), c.disdettoIl(), c.dovutoDisdettaEur(),
					righe.getOrDefault(c.idContratto(), List.of()), pagamenti.getOrDefault(c.idContratto(), List.of())));
		}
		return completi;
	}

	public Optional<Contratto> trova(String idContratto) {
		return elenca(null, null, null, null, idContratto).stream().findFirst();
	}

	/**
	 * Il contratto com'è nel database, con la riga bloccata fino alla fine della transazione: chi firma o approva
	 * non trova lo stesso contratto cambiato da un altro nel frattempo. Qui la bozza esiste: la si trova per dire
	 * che non si firma.
	 */
	public Optional<DatiContratto> leggiPerAggiornare(String idContratto) {
		return jdbc.sql("""
				SELECT c.id_contratto, c.edizione, c.stato, c.imponibile_eur,
				       %s AS scaduto,
				       e.primo_giorno, e.data_limite_vendite, c.dovuto_disdetta_eur
				  FROM commerciale.contratto c
				  JOIN pulito.edizione e ON e.anno = c.edizione
				 WHERE c.id_contratto = :id
				   FOR UPDATE OF c
				""".formatted(RegoleContratto.SCADUTO))
				.param("id", idContratto)
				.query((riga, numero) -> new DatiContratto(riga.getString("id_contratto"), riga.getInt("edizione"),
						riga.getString("stato"), riga.getBigDecimal("imponibile_eur"), riga.getBoolean("scaduto"),
						riga.getObject("primo_giorno", LocalDate.class),
						riga.getObject("data_limite_vendite", LocalDate.class), riga.getBigDecimal("dovuto_disdetta_eur")))
				.optional();
	}

	/** Scrive l'esito dell'approvazione: il nuovo stato, chi ha approvato e il suo commento. */
	public void registraApprovazione(String idContratto, String nuovoStato, String approvatoDa, String commento) {
		jdbc.sql("""
				UPDATE commerciale.contratto
				   SET stato = :stato, approvato_da = :approvatoDa, commento_approvazione = :commento
				 WHERE id_contratto = :id
				""")
				.param("stato", nuovoStato)
				.param("approvatoDa", approvatoDa)
				.param("commento", commento)
				.param("id", idContratto)
				.update();
	}

	/** Scrive la firma: lo stato, la data e chi ha chiuso la vendita (l'utente, per la sua email). */
	public void registraFirma(String idContratto, LocalDate dataFirma, String emailChiusore) {
		jdbc.sql("""
				UPDATE commerciale.contratto
				   SET stato = 'firmato', data_firma = :dataFirma,
				       chiusore = (SELECT id_utente FROM accesso.utente WHERE email = :email)
				 WHERE id_contratto = :id
				""")
				.param("dataFirma", dataFirma)
				.param("email", emailChiusore)
				.param("id", idContratto)
				.update();
	}

	/** La percentuale dell'acconto: {@code COND-ACCONTO} del listino dell'edizione (0,30). */
	public BigDecimal percentualeAcconto(int edizione) {
		return jdbc.sql("SELECT percentuale FROM commerciale.voce_listino WHERE edizione = :edizione AND codice = 'COND-ACCONTO'")
				.param("edizione", edizione)
				.query(BigDecimal.class)
				.optional()
				.orElseThrow(() -> new IllegalStateException(
						"Il listino " + edizione + " non ha la condizione COND-ACCONTO: non si calcola l'acconto."));
	}

	/** Le due righe di {@code commerciale.pagamento} che nascono con la firma. */
	public void scriviLeScadenze(String idContratto, Scadenze scadenze, Importi importi) {
		inserisciPagamento(idContratto, "acconto", scadenze.acconto(), importi.acconto());
		inserisciPagamento(idContratto, "saldo", scadenze.saldo(), importi.saldo());
	}

	private void inserisciPagamento(String idContratto, String tipo, LocalDate scadenza, BigDecimal importoPrevisto) {
		jdbc.sql("""
				INSERT INTO commerciale.pagamento (id_contratto, tipo, scadenza, importo_previsto_eur)
				VALUES (:id, :tipo, :scadenza, :importo)
				""")
				.param("id", idContratto)
				.param("tipo", tipo)
				.param("scadenza", scadenza)
				.param("importo", importoPrevisto)
				.update();
	}

	/**
	 * Se il pagamento di questo tipo c'è e se è già stato pagato: {@code empty} se il contratto non ha la riga
	 * (non ha le scadenze), altrimenti {@code true} se ha già la data di pagamento. La riga si blocca.
	 */
	public Optional<Boolean> pagamentoGiaRegistrato(String idContratto, String tipo) {
		return jdbc.sql("""
				SELECT pagato_il IS NOT NULL
				  FROM commerciale.pagamento
				 WHERE id_contratto = :id AND tipo = :tipo
				   FOR UPDATE
				""")
				.param("id", idContratto)
				.param("tipo", tipo)
				.query(Boolean.class)
				.optional();
	}

	public void registraPagamento(String idContratto, String tipo, LocalDate pagatoIl, BigDecimal importoEur) {
		jdbc.sql("""
				UPDATE commerciale.pagamento
				   SET pagato_il = :pagatoIl, importo_eur = :importo
				 WHERE id_contratto = :id AND tipo = :tipo
				""")
				.param("pagatoIl", pagatoIl)
				.param("importo", importoEur, Types.NUMERIC)
				.param("id", idContratto)
				.param("tipo", tipo)
				.update();
	}

	private static Contratto intestazione(ResultSet riga, int numero) throws SQLException {
		String idEspositore = riga.getString("id_espositore");
		EspositoreDelContratto espositore = idEspositore == null ? null
				: new EspositoreDelContratto(idEspositore, riga.getString("ragione_sociale"),
						riga.getString("email_referente"));
		BigDecimal imponibile = riga.getBigDecimal("imponibile_eur");
		// La stessa aliquota e lo stesso arrotondamento del preventivo (CalcoloPreventivo).
		BigDecimal aliquota = riga.getBigDecimal("aliquota_iva");
		BigDecimal iva = imponibile.multiply(aliquota).setScale(2, RoundingMode.HALF_UP);
		return new Contratto(riga.getString("id_contratto"), riga.getInt("edizione"), riga.getString("stato"),
				riga.getString("codice_stand"), idEspositore, espositore, riga.getBigDecimal("sconto_pct"),
				riga.getBigDecimal("imponibile_listino_eur"), imponibile, aliquota, iva, imponibile.add(iva),
				riga.getObject("valido_fino_al", LocalDate.class), riga.getObject("data_firma", LocalDate.class),
				riga.getString("chiusore"), riga.getString("approvato_da"), riga.getString("commento_approvazione"),
				riga.getBoolean("rinnovo"), riga.getObject("disdetto_il", LocalDate.class),
				riga.getBigDecimal("dovuto_disdetta_eur"), List.of(), List.of());
	}
}
