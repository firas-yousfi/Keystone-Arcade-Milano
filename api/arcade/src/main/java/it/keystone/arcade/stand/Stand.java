package it.keystone.arcade.stand;

import java.math.BigDecimal;

/**
 * Uno stand con il suo stato nell'edizione, come la definizione {@code Stand} della specifica 1.0.0.
 *
 * @param stato       {@code libero}, {@code in preventivo} o {@code venduto}
 * @param idContratto il contratto che occupa lo stand: vuoto se è libero
 */
public record Stand(String codiceStand, String padiglione, String nomePadiglione, BigDecimal mq, String posizione,
		int attivoDal, String stato, String idContratto) {
}
