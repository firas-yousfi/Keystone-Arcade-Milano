package it.keystone.arcade.visite;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Il corpo di {@code POST /api/visite} (M7 - T7). Solo lo stand, il biglietto di chi visita e chi ha scansionato:
 * nessun dato personale, e nessuna ora, che è sempre quella del server. Un campo in più si ignora.
 *
 * @param codiceBiglietto obbligatorio per le visite vere; assente nelle visite del simulatore, che sono anonime
 * @param codiceGiorno    solo con M7 - T11 (QR dello stand con il codice del giorno): per ora si salva e non si controlla
 * @param scansionatoDa   {@code visitatore} oppure {@code stand}
 * @param origine         {@code reale} (se manca) o {@code simulatore}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record NuovaVisita(String codiceStand, String codiceBiglietto, String codiceGiorno, String scansionatoDa,
		String origine) {
}
