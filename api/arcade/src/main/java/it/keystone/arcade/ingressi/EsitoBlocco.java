package it.keystone.arcade.ingressi;

import java.util.List;

/**
 * La risposta di {@code POST /api/ingressi}: {@code ricevute} = {@code accettate} + {@code gia_viste} + le scartate.
 *
 * @param accettate letture scritte nel pulito, comprese quelle che non portano una persona (rifiutate dal varco,
 *                  doppie, rientri)
 * @param giaViste  letture con un identificatore già ricevuto: non si contano di nuovo
 * @param scartate  letture in quarantena, ognuna con il motivo
 */
record EsitoBlocco(int ricevute, int accettate, int giaViste, List<Scartata> scartate) {

	record Scartata(String idEvento, String motivo) {
	}
}
