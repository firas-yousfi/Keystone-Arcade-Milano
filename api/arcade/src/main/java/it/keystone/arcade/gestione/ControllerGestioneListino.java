package it.keystone.arcade.gestione;

import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import it.keystone.arcade.errori.ErroreApi;
import it.keystone.arcade.preventivi.RepositoryPreventivi;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Il listino dalla pagina Gestione: {@code GET /web/gestione/listino/{edizione}} lo scarica in CSV,
 * {@code POST} lo sostituisce con il file corretto, tutto in una transazione. Amministratore e commerciale (risposta del
 * cliente del 26/11: l'ufficio commerciale lo carica da solo). I contratti già fatti tengono i loro prezzi, che sono
 * copiati nelle righe.
 */
@RestController
class ControllerGestioneListino {

	private static final int BYTE_MASSIMI = 100_000;
	private static final int PRIMA_EDIZIONE = 2026;

	private final JdbcClient jdbc;
	private final RepositoryPreventivi preventivi;

	ControllerGestioneListino(JdbcClient jdbc, RepositoryPreventivi preventivi) {
		this.jdbc = jdbc;
		this.preventivi = preventivi;
	}

	@GetMapping("/web/gestione/listino/{edizione}")
	ResponseEntity<byte[]> scarica(@PathVariable("edizione") int edizione) {
		List<ListinoCsv.Voce> voci = jdbc.sql("""
				SELECT codice, voce, unita, prezzo_unitario_eur, percentuale, disponibilita, note, categoria
				  FROM commerciale.voce_listino
				 WHERE edizione = :edizione
				 ORDER BY CASE categoria WHEN 'area' THEN 1 WHEN 'maggiorazione' THEN 2 WHEN 'extra' THEN 3
				               WHEN 'sponsorizzazione' THEN 4 ELSE 5 END, codice
				""").param("edizione", edizione)
				.query((riga, numero) -> new ListinoCsv.Voce(riga.getString("codice"), riga.getString("voce"),
						riga.getString("unita"), riga.getBigDecimal("prezzo_unitario_eur"), riga.getBigDecimal("percentuale"),
						riga.getObject("disponibilita", Integer.class), riga.getString("note"), riga.getString("categoria")))
				.list();
		if (voci.isEmpty()) {
			throw ErroreApi.nonTrovato("Non c'è un listino per l'edizione " + edizione + ".");
		}
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"listino-" + edizione + ".csv\"")
				.body(ListinoCsv.scrivi(voci));
	}

	@PostMapping("/web/gestione/listino/{edizione}")
	@Transactional
	Map<String, Integer> carica(@PathVariable("edizione") int edizione, @RequestBody(required = false) byte[] contenuto) {
		if (edizione < PRIMA_EDIZIONE) {
			throw ErroreApi.datiNonValidi("Il listino si carica dal " + PRIMA_EDIZIONE + " in poi.");
		}
		boolean esiste = jdbc.sql("SELECT EXISTS (SELECT 1 FROM pulito.edizione WHERE anno = :edizione)")
				.param("edizione", edizione).query(Boolean.class).single();
		if (!esiste) {
			throw ErroreApi.nonTrovato("Edizione " + edizione + " non trovata.");
		}
		if (contenuto == null || contenuto.length == 0) {
			throw ErroreApi.datiNonValidi("Il file è vuoto.");
		}
		if (contenuto.length > BYTE_MASSIMI) {
			throw ErroreApi.datiNonValidi("Il file è troppo grande per un listino.");
		}
		List<ListinoCsv.Voce> voci = ListinoCsv.leggi(contenuto);

		// Lo stesso turno dei preventivi: nessuno ne calcola uno con mezzo listino.
		preventivi.mettiInFila();
		var usate = new TreeSet<>(jdbc.sql("""
				SELECT DISTINCT r.codice_voce
				  FROM commerciale.riga_contratto r
				  JOIN commerciale.contratto c ON c.id_contratto = r.id_contratto
				 WHERE c.edizione = :edizione AND c.stato NOT IN ('annullato', 'disdetto')
				""").param("edizione", edizione).query(String.class).list());
		voci.forEach(v -> usate.remove(v.codice()));
		if (!usate.isEmpty()) {
			throw ErroreApi.conflitto("Non si può togliere una voce usata da un contratto del " + edizione + ": "
					+ String.join(", ", usate) + ".");
		}

		jdbc.sql("DELETE FROM commerciale.voce_listino WHERE edizione = :edizione").param("edizione", edizione).update();
		for (ListinoCsv.Voce v : voci) {
			jdbc.sql("""
					INSERT INTO commerciale.voce_listino (edizione, codice, voce, unita, prezzo_unitario_eur, disponibilita,
					       note, categoria, percentuale)
					VALUES (:edizione, :codice, :voce, :unita, :prezzo, :disponibilita, :note, :categoria, :percentuale)
					""")
					.param("edizione", edizione)
					.param("codice", v.codice())
					.param("voce", v.voce())
					.param("unita", v.unita(), java.sql.Types.VARCHAR)
					.param("prezzo", v.prezzo(), java.sql.Types.NUMERIC)
					.param("disponibilita", v.disponibilita(), java.sql.Types.INTEGER)
					.param("note", v.note(), java.sql.Types.VARCHAR)
					.param("categoria", v.categoria())
					.param("percentuale", v.percentuale(), java.sql.Types.NUMERIC)
					.update();
		}
		return Map.of("voci", voci.size());
	}
}
