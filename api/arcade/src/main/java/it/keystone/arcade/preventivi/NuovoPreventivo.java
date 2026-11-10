package it.keystone.arcade.preventivi;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Il corpo di {@code POST /api/preventivi} (definizione {@code NuovoPreventivo} della specifica). Il client manda lo
 * stand, l'espositore, lo sconto e le righe di extra e sponsorizzazioni; tutto il resto (area, maggiorazione, totali,
 * IVA, validità) lo calcola il server. Un campo in più, per esempio un totale scritto dal client, si ignora.
 *
 * <p>I numeri sono {@link BigDecimal} per leggere {@code 0.10} esattamente e per controllare noi che la quantità sia
 * un intero (Jackson, per un campo intero, accetterebbe anche {@code 1.5} troncandolo).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record NuovoPreventivo(Integer edizione, String codiceStand, String idEspositore, BigDecimal scontoPct,
		List<RigaPreventivo> righe) {

	/** Una riga mandata dal client: solo extra e sponsorizzazioni, con codice e quantità. */
	@JsonIgnoreProperties(ignoreUnknown = true)
	public record RigaPreventivo(String codiceVoce, BigDecimal quantita) {
	}
}
