package it.keystone.arcade.gestione;

import java.math.BigDecimal;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import it.keystone.arcade.commerciale.RegolePagamenti;
import it.keystone.arcade.contratti.Contratto;
import it.keystone.arcade.contratti.RepositoryContratti;
import it.keystone.arcade.errori.ErroreApi;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Quello che l'amministrazione fa su un contratto dalla pagina Gestione: l'aliquota IVA del singolo contratto (aziende
 * estere) e la disdetta. Contratti e pagamenti restano sull'imponibile. Solo l'amministratore.
 */
@RestController
class ControllerGestioneContratti {

	private static final String ALIQUOTA_NON_VALIDA = "L'aliquota va scritta come frazione fra 0 e 1, con al massimo "
			+ "quattro decimali.";
	private static final String NON_TROVATO = "Contratto non trovato.";

	private final JdbcClient jdbc;
	private final RepositoryContratti contratti;

	ControllerGestioneContratti(JdbcClient jdbc, RepositoryContratti contratti) {
		this.jdbc = jdbc;
		this.contratti = contratti;
	}

	/** {@code aliquotaIva} vuota vuol dire quella dell'edizione. */
	record Iva(BigDecimal aliquotaIva) {
	}

	record Disdetta(String data) {
	}

	record EsitoDisdetta(Contratto contratto, boolean soloAcconto, BigDecimal dovutoEur, BigDecimal pagatoEur,
			BigDecimal daIncassareEur, BigDecimal daRimborsareEur) {
	}

	private record DaDisdire(String stato, int edizione, LocalDate dataFirma, BigDecimal imponibile, LocalDate primoGiorno) {
	}

	@PatchMapping("/web/gestione/contratti/{id}/iva")
	@Transactional
	Contratto cambiaIva(@PathVariable("id") String id, @RequestBody Iva corpo) {
		BigDecimal aliquota = corpo.aliquotaIva();
		if (aliquota != null && (aliquota.signum() < 0 || aliquota.compareTo(BigDecimal.ONE) > 0
				|| aliquota.stripTrailingZeros().scale() > 4)) {
			throw ErroreApi.datiNonValidi(ALIQUOTA_NON_VALIDA);
		}
		String stato = jdbc.sql("SELECT stato FROM commerciale.contratto WHERE id_contratto = :id FOR UPDATE")
				.param("id", id).query(String.class).optional().orElseThrow(() -> ErroreApi.nonTrovato(NON_TROVATO));
		if (stato.equals("annullato") || stato.equals("bozza")) {
			throw ErroreApi.conflitto("L'aliquota si cambia su un preventivo o un contratto non annullato.");
		}
		jdbc.sql("UPDATE commerciale.contratto SET aliquota_iva = :aliquota WHERE id_contratto = :id")
				.param("aliquota", aliquota, Types.NUMERIC)
				.param("id", id)
				.update();
		return contratti.trova(id).orElseThrow();
	}

	@PostMapping("/web/gestione/contratti/{id}/disdetta")
	@Transactional
	EsitoDisdetta disdici(@PathVariable("id") String id, @RequestBody Disdetta corpo) {
		DaDisdire prima = jdbc.sql("""
				SELECT c.stato, c.edizione, c.data_firma, c.imponibile_eur, e.primo_giorno
				  FROM commerciale.contratto c
				  JOIN pulito.edizione e ON e.anno = c.edizione
				 WHERE c.id_contratto = :id
				   FOR UPDATE OF c
				""").param("id", id)
				.query((riga, numero) -> new DaDisdire(riga.getString("stato"), riga.getInt("edizione"),
						riga.getObject("data_firma", LocalDate.class), riga.getBigDecimal("imponibile_eur"),
						riga.getObject("primo_giorno", LocalDate.class)))
				.optional().orElseThrow(() -> ErroreApi.nonTrovato(NON_TROVATO));
		if (!prima.stato().equals("firmato")) {
			throw ErroreApi.conflitto("Si può disdire solo un contratto firmato.");
		}
		LocalDate oggi = contratti.oggi();
		if (!oggi.isBefore(prima.primoGiorno())) {
			throw ErroreApi.conflitto("L'edizione è già cominciata: la disdetta non si può più fare.");
		}
		LocalDate data = corpo.data() == null || corpo.data().isBlank() ? oggi : leggiData(corpo.data());
		if (prima.dataFirma() != null && data.isBefore(prima.dataFirma())) {
			throw ErroreApi.datiNonValidi("La disdetta non può essere prima della firma.");
		}
		if (data.isAfter(oggi)) {
			throw ErroreApi.datiNonValidi("La data della disdetta non può essere futura.");
		}

		BigDecimal acconto = jdbc.sql("SELECT importo_previsto_eur FROM commerciale.pagamento "
				+ "WHERE id_contratto = :id AND tipo = 'acconto'").param("id", id).query(BigDecimal.class).optional()
				.orElseGet(() -> RegolePagamenti
						.importi(prima.imponibile(), contratti.percentualeAcconto(prima.edizione())).acconto());
		BigDecimal dovuto = RegoleDisdetta.dovuto(data, prima.primoGiorno(), prima.imponibile(), acconto);
		jdbc.sql("""
				UPDATE commerciale.contratto
				   SET stato = 'disdetto', disdetto_il = :data, dovuto_disdetta_eur = :dovuto
				 WHERE id_contratto = :id
				""").param("data", data).param("dovuto", dovuto).param("id", id).update();

		// Un pagamento registrato senza importo vale quello previsto.
		BigDecimal pagato = jdbc.sql("""
				SELECT coalesce(sum(coalesce(importo_eur, importo_previsto_eur)), 0)
				  FROM commerciale.pagamento
				 WHERE id_contratto = :id AND pagato_il IS NOT NULL
				""").param("id", id).query(BigDecimal.class).single();
		return new EsitoDisdetta(contratti.trova(id).orElseThrow(),
				RegoleDisdetta.soloAcconto(data, prima.primoGiorno()), dovuto, pagato,
				dovuto.subtract(pagato).max(BigDecimal.ZERO), pagato.subtract(dovuto).max(BigDecimal.ZERO));
	}

	private static LocalDate leggiData(String testo) {
		try {
			return LocalDate.parse(testo.strip());
		} catch (DateTimeParseException nonValida) {
			throw ErroreApi.datiNonValidi("Data della disdetta non valida.");
		}
	}
}
