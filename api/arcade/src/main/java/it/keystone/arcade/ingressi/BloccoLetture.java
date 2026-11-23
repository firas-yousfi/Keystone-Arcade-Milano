package it.keystone.arcade.ingressi;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Il corpo di {@code POST /api/ingressi} (M7 - T4): una o più letture dei varchi, al massimo 1.000. Un campo in più si
 * ignora e non si salva.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record BloccoLetture(List<Lettura> eventi) {

	/**
	 * Una lettura, così come la manda il varco: tutti i campi restano testo, come nel grezzo.
	 *
	 * @param idEvento identificatore della lettura: rinviata due volte non si conta due volte
	 * @param istante  ISO 8601 con il fuso
	 * @param esito    {@code OK} oppure {@code KO}
	 * @param origine  {@code reale} (se manca) o {@code simulatore}
	 */
	@JsonIgnoreProperties(ignoreUnknown = true)
	record Lettura(String idEvento, String codiceBiglietto, String varco, String istante, String esito,
			String origine) {
	}
}
