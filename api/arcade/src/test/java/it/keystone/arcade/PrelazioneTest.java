package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * La prelazione (risposta del cliente del 26/11): fino alla scadenza lo stand lo può riconfermare solo l'espositore che
 * lo aveva nell'edizione precedente. Qui l'edizione è il 2026 e la precedente il 2025: {@code ESP002} aveva
 * {@code P1-A07}, libero nel 2026.
 */
class PrelazioneTest extends ProvaVendita {

	private static final String RIFIUTO = "Stand in prelazione fino al 31/03/2099: può riconfermarlo solo l'espositore "
			+ "dell'edizione precedente.";

	@BeforeEach
	void unContrattoDellEdizionePrecedente() {
		fixture.esegui("""
				INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma,
				       imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
				VALUES ('C2025-0004', 2025, 'ESP002', 'P1-A07', '2025-09-15', 1000.00, 0, 1000.00, false, 'firmato')
				""");
		scadenzaDellaPrelazione("DATE '2099-03-31'");
	}

	private void scadenzaDellaPrelazione(String valore) {
		fixture.esegui("UPDATE pulito.edizione SET scadenza_prelazione = " + valore + " WHERE anno = 2026");
	}

	@Test
	void primaDellaScadenza_unAltroEspositoreRiceve409_eNonSiScriveNiente() throws Exception {
		int prima = contrattiDel2026();
		String corpo = creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", "0"), 409);
		assertThat(errore(corpo)).isEqualTo(RIFIUTO);
		assertThat(contrattiDel2026()).isEqualTo(prima);
	}

	@Test
	void primaDellaScadenza_chiAvevaLoStandLoRiconferma() throws Exception {
		creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP002", "0"), 201);
	}

	@Test
	void ilGiornoStessoDellaScadenzaValeAncora() throws Exception {
		scadenzaDellaPrelazione("(now() AT TIME ZONE 'Europe/Rome')::date");
		creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", "0"), 409);
	}

	@Test
	void dopoLaScadenzaLoStandELibero() throws Exception {
		scadenzaDellaPrelazione("(now() AT TIME ZONE 'Europe/Rome')::date - 1");
		creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", "0"), 201);
	}

	@Test
	void senzaScadenzaNonCePrelazione() throws Exception {
		scadenzaDellaPrelazione("NULL");
		creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", "0"), 201);
	}

	@Test
	void unContrattoPrecedenteNonFirmatoNonDaPrelazione() throws Exception {
		fixture.esegui("UPDATE commerciale.contratto SET stato = 'annullato', data_firma = NULL WHERE id_contratto = 'C2025-0004'");
		creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", "0"), 201);
	}
}
