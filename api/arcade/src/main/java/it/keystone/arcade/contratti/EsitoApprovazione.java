package it.keystone.arcade.contratti;

/**
 * Il corpo di {@code POST /api/contratti/{id}/approvazione}: {@code esito} ({@code approvato} o {@code rifiutato}),
 * {@code commento} (obbligatorio sempre) e, facoltativo, {@code approvato_da}, l'email dell'approvatore.
 */
public record EsitoApprovazione(String esito, String commento, String approvatoDa) {
}
