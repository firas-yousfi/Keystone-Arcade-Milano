package it.keystone.arcade.contratti;

import java.math.BigDecimal;

/**
 * Il corpo di {@code POST /api/contratti/{id}/pagamenti}: {@code tipo} ({@code acconto} o {@code saldo}),
 * {@code pagato_il} (la data, come testo: ha il suo messaggio se manca o è sbagliata) e, facoltativo,
 * {@code importo_eur}.
 */
public record NuovoPagamento(String tipo, String pagatoIl, BigDecimal importoEur) {
}
