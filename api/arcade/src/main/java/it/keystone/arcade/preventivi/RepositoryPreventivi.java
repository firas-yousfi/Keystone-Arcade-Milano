package it.keystone.arcade.preventivi;

import java.math.BigDecimal;
import java.sql.Types;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import it.keystone.arcade.commerciale.CalcoloPreventivo.Riga;
import it.keystone.arcade.commerciale.CalcoloPreventivo.StandDaVendere;
import it.keystone.arcade.commerciale.CalcoloPreventivo.Voce;
import it.keystone.arcade.commerciale.RegoleContratto;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Le query di {@code POST /api/preventivi}: quello che serve a calcolare il preventivo (parametri dell'edizione,
 * listino, stand, espositore) e le scritture di testata e righe. Le scritture le fa {@code ruolo_api}, che può
 * inserire e aggiornare {@code contratto} e {@code riga_contratto}. Tutte girano nella transazione di
 * {@link ServizioPreventivi}.
 */
@Repository
public class RepositoryPreventivi {

	/** I parametri dell'edizione che servono al preventivo: stanno in {@code pulito.edizione}, non nel codice. */
	public record ParametriEdizione(BigDecimal sogliaScontoSenzaApprovazione, BigDecimal aliquotaIva,
			int validitaPreventivoGiorni) {
	}

	/** L'espositore: serve la partita IVA, che il contratto copia dall'anagrafica. */
	public record EspositoDelPreventivo(String idEspositore, String partitaIva) {
	}

	/** Un contratto non annullato sullo stand; {@code occupa} dice se tiene occupato lo stand ({@link RegoleContratto#OCCUPA}). */
	public record ContrattoSulloStand(String idContratto, boolean occupa) {
	}

	/** Chiave dell'avviso che mette in fila le creazioni di preventivi (un solo preventivo alla volta). */
	private static final long CHIAVE_DELLE_VENDITE = 7_309_001L;

	private final JdbcClient jdbc;

	public RepositoryPreventivi(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/**
	 * Mette in fila chi crea preventivi: l'avviso dura fino alla fine della transazione. Così due preventivi
	 * sullo stesso stand, o due numeri di contratto uguali, non si incrociano.
	 */
	public void mettiInFila() {
		jdbc.sql("SELECT pg_advisory_xact_lock(:chiave)::text")
				.param("chiave", CHIAVE_DELLE_VENDITE)
				.query(String.class)
				.single();
	}

	public Optional<ParametriEdizione> parametri(int edizione) {
		return jdbc.sql("""
				SELECT soglia_sconto_senza_approvazione, aliquota_iva, validita_preventivo_giorni
				  FROM pulito.edizione
				 WHERE anno = :edizione
				""")
				.param("edizione", edizione)
				.query((riga, numero) -> new ParametriEdizione(riga.getBigDecimal("soglia_sconto_senza_approvazione"),
						riga.getBigDecimal("aliquota_iva"), riga.getInt("validita_preventivo_giorni")))
				.optional();
	}

	/** Le voci vendibili del listino dell'edizione (non le condizioni), per codice. */
	public Map<String, Voce> listino(int edizione) {
		Map<String, Voce> voci = new LinkedHashMap<>();
		jdbc.sql("""
				SELECT codice, voce, categoria, prezzo_unitario_eur, percentuale, disponibilita
				  FROM commerciale.voce_listino
				 WHERE edizione = :edizione AND categoria <> 'condizione'
				""")
				.param("edizione", edizione)
				.query(riga -> {
					voci.put(riga.getString("codice"),
							new Voce(riga.getString("codice"), riga.getString("voce"), riga.getString("categoria"),
									riga.getBigDecimal("prezzo_unitario_eur"), riga.getBigDecimal("percentuale"),
									riga.getObject("disponibilita", Integer.class)));
				});
		return voci;
	}

	/** Lo stand, se è nella planimetria ed è già attivo nell'edizione. */
	public Optional<StandDaVendere> stand(String codiceStand, int edizione) {
		return jdbc.sql("""
				SELECT codice_stand, codice_padiglione, mq, posizione
				  FROM commerciale.stand
				 WHERE codice_stand = :codice AND attivo_dal <= :edizione
				""")
				.param("codice", codiceStand)
				.param("edizione", edizione)
				.query((riga, numero) -> new StandDaVendere(riga.getString("codice_stand"),
						riga.getString("codice_padiglione"), riga.getBigDecimal("mq"), riga.getString("posizione")))
				.optional();
	}

	public Optional<EspositoDelPreventivo> espositore(String idEspositore) {
		return jdbc.sql("SELECT id_espositore, partita_iva FROM commerciale.espositore WHERE id_espositore = :id")
				.param("id", idEspositore)
				.query((riga, numero) -> new EspositoDelPreventivo(riga.getString("id_espositore"),
						riga.getString("partita_iva")))
				.optional();
	}

	/**
	 * La scadenza della prelazione di un altro espositore su questo stand, se oggi non l'ha ancora superata: nell'edizione
	 * precedente lo stand aveva il contratto firmato di un espositore diverso. Niente se non c'è prelazione o è scaduta.
	 */
	public Optional<LocalDate> prelazioneDiAltri(int edizione, String codiceStand, String idEspositore) {
		return jdbc.sql("""
				SELECT e.scadenza_prelazione
				  FROM pulito.edizione e
				 WHERE e.anno = :edizione
				   AND (now() AT TIME ZONE 'Europe/Rome')::date <= e.scadenza_prelazione
				   AND EXISTS (SELECT 1 FROM commerciale.contratto c
				                WHERE c.edizione = e.anno - 1 AND c.codice_stand = :stand AND c.stato = 'firmato'
				                  AND c.id_espositore <> :espositore)
				""")
				.param("edizione", edizione)
				.param("stand", codiceStand)
				.param("espositore", idEspositore)
				.query((riga, numero) -> riga.getObject("scadenza_prelazione", LocalDate.class))
				.optional();
	}

	/** Vero se l'espositore ha un contratto firmato nell'edizione indicata: è il «rinnovo» (ha già esposto prima). */
	public boolean haEspostoNell(int edizione, String idEspositore) {
		return jdbc.sql("""
				SELECT EXISTS (SELECT 1 FROM commerciale.contratto
				                WHERE edizione = :edizione AND id_espositore = :id AND stato = 'firmato')
				""")
				.param("edizione", edizione)
				.param("id", idEspositore)
				.query(Boolean.class)
				.single();
	}

	/**
	 * I contratti non annullati dell'edizione sullo stand, bloccati fino alla fine della transazione, ognuno con
	 * l'indicazione se tiene occupato lo stand. Quelli che non lo occupano (un preventivo scaduto, una bozza) vanno
	 * annullati prima di scriverne uno nuovo: l'indice univoco del database vale per tutti i contratti non annullati.
	 */
	public List<ContrattoSulloStand> contrattiSulloStand(int edizione, String codiceStand) {
		return jdbc.sql("""
				SELECT c.id_contratto, (%s) AS occupa
				  FROM commerciale.contratto c
				  JOIN pulito.edizione e ON e.anno = c.edizione
				 WHERE c.edizione = :edizione AND c.codice_stand = :stand AND c.stato NOT IN ('annullato', 'disdetto')
				   FOR UPDATE OF c
				""".formatted(RegoleContratto.OCCUPA))
				.param("edizione", edizione)
				.param("stand", codiceStand)
				.query((riga, numero) -> new ContrattoSulloStand(riga.getString("id_contratto"), riga.getBoolean("occupa")))
				.list();
	}

	public void annulla(String idContratto) {
		jdbc.sql("UPDATE commerciale.contratto SET stato = 'annullato' WHERE id_contratto = :id")
				.param("id", idContratto)
				.update();
	}

	/** Il numero successivo dell'edizione: {@code C2026-0006} dopo {@code C2026-0005}. */
	public int ultimoNumero(int edizione) {
		return jdbc.sql("""
				SELECT coalesce(max(substr(id_contratto, 7)::int), 0)
				  FROM commerciale.contratto
				 WHERE edizione = :edizione
				""")
				.param("edizione", edizione)
				.query(Integer.class)
				.single();
	}

	/** Scrive la testata e restituisce l'istante di creazione (da qui contano i giorni di validità). */
	public OffsetDateTime inserisciTestata(String idContratto, int edizione, String idEspositore, String partitaIva,
			String codiceStand, BigDecimal imponibileListino, BigDecimal sconto, BigDecimal imponibile, boolean rinnovo,
			String stato) {
		return jdbc.sql("""
				INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, partita_iva, codice_stand,
				       imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato, creato_il)
				VALUES (:id, :edizione, :espositore, :partitaIva, :stand, :listino, :sconto, :imponibile, :rinnovo, :stato, now())
				RETURNING creato_il
				""")
				.param("id", idContratto)
				.param("edizione", edizione)
				.param("espositore", idEspositore)
				.param("partitaIva", partitaIva, Types.VARCHAR)
				.param("stand", codiceStand)
				.param("listino", imponibileListino)
				.param("sconto", sconto)
				.param("imponibile", imponibile)
				.param("rinnovo", rinnovo)
				.param("stato", stato)
				.query((riga, numero) -> riga.getObject("creato_il", OffsetDateTime.class))
				.single();
	}

	public void inserisciRiga(String idContratto, Riga riga) {
		jdbc.sql("""
				INSERT INTO commerciale.riga_contratto (id_contratto, riga, codice_voce, descrizione, quantita,
				       prezzo_unitario_eur, importo_eur)
				VALUES (:id, :riga, :codice, :descrizione, :quantita, :prezzo, :importo)
				""")
				.param("id", idContratto)
				.param("riga", riga.riga())
				.param("codice", riga.codiceVoce())
				.param("descrizione", riga.descrizione())
				.param("quantita", riga.quantita())
				.param("prezzo", riga.prezzoUnitarioEur())
				.param("importo", riga.importoEur())
				.update();
	}

	/**
	 * Quanti pacchetti di una sponsorizzazione tengono occupati i contratti dell'edizione ({@link RegoleContratto#OCCUPA}),
	 * comprese le righe appena scritte in questa transazione.
	 */
	public int pacchettiOccupati(int edizione, String codiceVoce) {
		return jdbc.sql("""
				SELECT coalesce(sum(r.quantita), 0)
				  FROM commerciale.riga_contratto r
				  JOIN commerciale.contratto c ON c.id_contratto = r.id_contratto
				  JOIN pulito.edizione e ON e.anno = c.edizione
				 WHERE c.edizione = :edizione AND r.codice_voce = :codice AND %s
				""".formatted(RegoleContratto.OCCUPA))
				.param("edizione", edizione)
				.param("codice", codiceVoce)
				.query(BigDecimal.class)
				.single()
				.intValue();
	}
}
