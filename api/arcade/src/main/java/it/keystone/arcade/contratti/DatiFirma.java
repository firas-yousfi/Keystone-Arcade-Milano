package it.keystone.arcade.contratti;

/**
 * Il corpo, facoltativo, di {@code POST /api/contratti/{id}/firma}: {@code data_firma}. È un testo e non una data,
 * così una data sbagliata ha il suo messaggio («Data di firma non valida.») e non quello generico del formato.
 */
public record DatiFirma(String dataFirma) {
}
