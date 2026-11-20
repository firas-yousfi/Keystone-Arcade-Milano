package it.keystone.arcade.anomalie;

/**
 * Il corpo di {@code PATCH /api/anomalie/{id}}: {@code stato} ({@code corretta} o {@code esclusa}) e, facoltativa,
 * una {@code nota}.
 */
public record AggiornamentoAnomalia(String stato, String nota) {
}
