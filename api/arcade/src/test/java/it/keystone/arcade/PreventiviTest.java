package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * {@code POST /api/preventivi}: il server calcola tutto dal database (area, maggiorazione, extra, sponsorizzazioni,
 * totale a listino, imponibile, IVA a parte, validità) senza fidarsi dei totali del client; testata e righe si
 * salvano in una sola transazione.
 */
class PreventiviTest extends ProvaVendita {

	@Test
	void preventivoDiControllo_P1A07_arredoAllaccio6kW_sconto10() throws Exception {
		JsonNode p = preventivoDiControllo("0.10");

		assertThat(p.path("id_contratto").asString()).as("dopo i cinque contratti dello scenario").isEqualTo("C2026-0006");
		assertThat(p.path("edizione").asInt()).isEqualTo(2026);
		assertThat(p.path("stato").asString()).as("sconto fino al 10%: nessuna approvazione").isEqualTo("da firmare");
		assertThat(p.path("codice_stand").asString()).isEqualTo("P1-A07");
		assertThat(p.path("id_espositore").asString()).isEqualTo("ESP001");
		assertThat(p.path("espositore").path("ragione_sociale").asString()).isEqualTo("Azienda di prova 1");
		assertThat(p.path("sconto_pct").decimalValue()).isEqualByComparingTo("0.10");

		JsonNode righe = p.path("righe");
		assertThat(righe).hasSize(4);
		riga(righe.get(0), 1, "SPAZIO-P1", "144", "190.00", "27360.00");
		riga(righe.get(1), 2, "MAGG-ANGOLO", "1", "2736.00", "2736.00");
		riga(righe.get(2), 3, "EX-ARR", "144", "25.00", "3600.00");
		riga(righe.get(3), 4, "EX-EL6", "1", "420.00", "420.00");

		assertThat(p.path("imponibile_listino_eur").decimalValue()).isEqualByComparingTo("34116.00");
		assertThat(p.path("imponibile_eur").decimalValue()).isEqualByComparingTo("30704.40");
		assertThat(p.path("iva_eur").decimalValue()).as("IVA a parte, 22% di 30.704,40").isEqualByComparingTo("6754.97");
		assertThat(p.path("totale_con_iva_eur").decimalValue()).isEqualByComparingTo("37459.37");
		assertThat(p.path("pagamenti")).as("i pagamenti nascono alla firma").isEmpty();
		assertThat(p.has("data_firma")).isFalse();
		assertThat(p.has("chiusore")).as("lo scrive la firma").isFalse();
		assertThat(p.path("rinnovo").asBoolean()).as("ESP001 ha il contratto firmato C2025-0001: ha già esposto nel 2025").isTrue();
	}

	@Test
	void ilPreventivoSiSalvaTestataERighe_eLoStandPassaAInPreventivo() throws Exception {
		JsonNode p = preventivoDiControllo("0.10");
		String id = p.path("id_contratto").asString();

		assertThat(statoNelDatabase(id)).isEqualTo("da firmare");
		assertThat(fixture.valore("SELECT count(*) FROM commerciale.riga_contratto WHERE id_contratto = ?", Integer.class, id))
				.isEqualTo(4);
		assertThat(fixture.valore("SELECT imponibile_eur::text FROM commerciale.contratto WHERE id_contratto = ?", String.class,
				id)).isEqualTo("30704.40");
		assertThat(fixture.valore("SELECT creato_il IS NOT NULL FROM commerciale.contratto WHERE id_contratto = ?",
				Boolean.class, id)).as("la validità di 30 giorni parte da qui").isTrue();
		assertThat(fixture.valore("SELECT partita_iva FROM commerciale.contratto WHERE id_contratto = ?", String.class, id))
				.as("la partita IVA la copia l'anagrafica").isEqualTo("00000000001");
		assertThat(statoDelloStand("P1-A07")).isEqualTo("in preventivo");

		String validoFinoAl = fixture.valore("SELECT ((creato_il AT TIME ZONE 'Europe/Rome')::date + 30)::text "
				+ "FROM commerciale.contratto WHERE id_contratto = ?", String.class, id);
		assertThat(p.path("valido_fino_al").asString()).as("30 giorni dalla creazione").isEqualTo(validoFinoAl);
	}

	@Test
	void ilServerNonSiFidaDeiTotaliDelClient() throws Exception {
		String corpo = "{\"edizione\":2026,\"codice_stand\":\"P1-A07\",\"id_espositore\":\"ESP001\",\"sconto_pct\":0.10,"
				+ "\"imponibile_listino_eur\":1,\"imponibile_eur\":1,\"iva_eur\":0,\"stato\":\"firmato\","
				+ "\"righe\":[{\"codice_voce\":\"EX-ARR\",\"quantita\":144,\"prezzo_unitario_eur\":0.01,\"importo_eur\":1},"
				+ "{\"codice_voce\":\"EX-EL6\",\"quantita\":1,\"prezzo_unitario_eur\":0.01}]}";
		JsonNode p = albero(creaPreventivo(COMMERCIALE, corpo, 201));
		assertThat(p.path("imponibile_listino_eur").decimalValue()).isEqualByComparingTo("34116.00");
		assertThat(p.path("imponibile_eur").decimalValue()).isEqualByComparingTo("30704.40");
		assertThat(p.path("stato").asString()).isEqualTo("da firmare");
		assertThat(p.path("righe").get(2).path("prezzo_unitario_eur").decimalValue()).isEqualByComparingTo("25.00");
	}

	@Test
	void lAmministratoreLoCreaComeIlCommerciale() throws Exception {
		creaPreventivo(AMMINISTRATORE, corpoDiControllo("0.05"), 201);
	}

	@Test
	void lImponibileSiArrotondaAlCentesimo() throws Exception {
		// 34.116 × (1 − 0,0333) = 32.979,9372 → 32.979,94
		JsonNode p = preventivoDiControllo("0.0333");
		assertThat(p.path("imponibile_eur").decimalValue()).isEqualByComparingTo("32979.94");
	}

	// Sconti: fino al 10% «da firmare», oltre il 10% e fino al 20% «in approvazione», oltre il 20% non ammesso

	@Test
	void sconto15_nasceInApprovazione_conImponibile28998_60() throws Exception {
		JsonNode p = preventivoDiControllo("0.15");
		assertThat(p.path("stato").asString()).isEqualTo("in approvazione");
		assertThat(p.path("imponibile_eur").decimalValue()).isEqualByComparingTo("28998.60");
	}

	@Test
	void laSogliaDelDieciPerCentoEsattaNonRichiedeApprovazione_unCentesimoDiPiuSi() throws Exception {
		assertThat(preventivoDiControllo("0.10").path("stato").asString()).isEqualTo("da firmare");
		fixture.esegui("DELETE FROM commerciale.riga_contratto WHERE id_contratto = 'C2026-0006'");
		fixture.esegui("DELETE FROM commerciale.contratto WHERE id_contratto = 'C2026-0006'");
		assertThat(preventivoDiControllo("0.1001").path("stato").asString()).isEqualTo("in approvazione");
	}

	@Test
	void sconto20_siAccetta_inApprovazione() throws Exception {
		assertThat(preventivoDiControllo("0.20").path("stato").asString()).isEqualTo("in approvazione");
	}

	@Test
	void sconto25_422() throws Exception {
		String corpo = creaPreventivo(COMMERCIALE, corpoDiControllo("0.25"), 422);
		assertThat(errore(corpo)).isEqualTo("Sconto oltre il 20%: non ammesso.");
		assertThat(contrattiDel2026()).as("non si salva niente").isEqualTo(5);
	}

	@Test
	void scontoOltreIlVentiPerCentoDiUnSoloCentesimo_422() throws Exception {
		assertThat(errore(creaPreventivo(COMMERCIALE, corpoDiControllo("0.2001"), 422)))
				.isEqualTo("Sconto oltre il 20%: non ammesso.");
	}

	@Test
	void scontoNegativoODiTroppiDecimali_422() throws Exception {
		assertThat(errore(creaPreventivo(COMMERCIALE, corpoDiControllo("-0.05"), 422))).isEqualTo("Sconto non valido.");
		assertThat(errore(creaPreventivo(COMMERCIALE, corpoDiControllo("0.05555"), 422))).isEqualTo("Sconto non valido.");
	}

	@Test
	void senzaSconto_vale0() throws Exception {
		JsonNode p = preventivoDiControllo(null);
		assertThat(p.path("sconto_pct").decimalValue()).isEqualByComparingTo("0");
		assertThat(p.path("imponibile_eur").decimalValue()).isEqualByComparingTo("34116.00");
		assertThat(p.path("stato").asString()).isEqualTo("da firmare");
	}

	// I parametri stanno nel database, non nel codice

	@Test
	void soglia_aliquotaIva_validita_ePercentuale_vengonoDalDatabase() throws Exception {
		fixture.esegui("UPDATE pulito.edizione SET soglia_sconto_senza_approvazione = 0.05, aliquota_iva = 0.10, "
				+ "validita_preventivo_giorni = 10 WHERE anno = 2026");
		fixture.esegui("UPDATE commerciale.voce_listino SET percentuale = 0.20 WHERE codice = 'MAGG-ANGOLO'");

		JsonNode p = preventivoDiControllo("0.10");
		assertThat(p.path("stato").asString()).as("soglia 5%: il 10% vuole l'approvazione").isEqualTo("in approvazione");
		assertThat(p.path("righe").get(1).path("importo_eur").decimalValue()).as("20% di 27.360")
				.isEqualByComparingTo("5472.00");
		// totale a listino 27.360 + 5.472 + 3.600 + 420 = 36.852; × 0,90 = 33.166,80; IVA 10% = 3.316,68
		assertThat(p.path("imponibile_listino_eur").decimalValue()).isEqualByComparingTo("36852.00");
		assertThat(p.path("imponibile_eur").decimalValue()).isEqualByComparingTo("33166.80");
		assertThat(p.path("iva_eur").decimalValue()).isEqualByComparingTo("3316.68");
		String validoFinoAl = fixture.valore("SELECT ((creato_il AT TIME ZONE 'Europe/Rome')::date + 10)::text "
				+ "FROM commerciale.contratto WHERE id_contratto = ?", String.class, p.path("id_contratto").asString());
		assertThat(p.path("valido_fino_al").asString()).isEqualTo(validoFinoAl);
	}

	@Test
	void ognunaDelleQuattroPosizioniHaLaSuaMaggiorazione() throws Exception {
		// isola: P2-A01 (144 m² × 170 = 24.480; 25% = 6.120)
		JsonNode isola = albero(creaPreventivo(COMMERCIALE, corpoPreventivo("P2-A01", "ESP002", null), 201));
		assertThat(isola.path("righe").get(0).path("codice_voce").asString()).isEqualTo("SPAZIO-P2");
		assertThat(isola.path("righe").get(1).path("codice_voce").asString()).isEqualTo("MAGG-ISOLA");
		assertThat(isola.path("righe").get(1).path("importo_eur").decimalValue()).isEqualByComparingTo("6120.00");
		// penisola: P3-A01 (20 m² × 125 = 2.500; 15% = 375)
		JsonNode penisola = albero(creaPreventivo(COMMERCIALE, corpoPreventivo("P3-A01", "ESP003", null), 201));
		assertThat(penisola.path("righe").get(1).path("codice_voce").asString()).isEqualTo("MAGG-PENISOLA");
		assertThat(penisola.path("righe").get(1).path("importo_eur").decimalValue()).isEqualByComparingTo("375.00");
		// in linea: nessuna maggiorazione
		JsonNode linea = albero(creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A09", "ESP001", null), 201));
		assertThat(linea.path("righe")).hasSize(1);
		assertThat(linea.path("imponibile_eur").decimalValue()).isEqualByComparingTo("3800.00");
	}

	@Test
	void rinnovo_vero_seLEspositoreHaGiaEspostoNell_edizionePrecedente() throws Exception {
		// ESP001 ha il contratto firmato C2025-0001; ESP003 ha solo un contratto 2025 annullato
		assertThat(preventivoDiControllo("0.10").path("rinnovo").asBoolean()).isTrue();
		assertThat(albero(creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A09", "ESP003", null), 201)).path("rinnovo")
				.asBoolean()).isFalse();
		assertThat(fixture.valore("SELECT rinnovo FROM commerciale.contratto WHERE id_contratto = 'C2026-0006'", Boolean.class))
				.isTrue();
	}

	// Stand già venduto, preventivi scaduti e bozze

	@Test
	void standVenduto_409() throws Exception {
		String corpo = creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A01", "ESP002", null), 409);
		assertThat(errore(corpo)).isEqualTo("Stand già venduto nell'edizione 2026.");
		assertThat(contrattiDel2026()).isEqualTo(5);
	}

	@Test
	void standConUnPreventivoAncoraValido_409() throws Exception {
		assertThat(errore(creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A02", "ESP001", null), 409)))
				.isEqualTo("Stand già venduto nell'edizione 2026.");
	}

	@Test
	void unSecondoPreventivoSulloStessoStand_409() throws Exception {
		preventivoDiControllo("0.10");
		assertThat(errore(creaPreventivo(COMMERCIALE, corpoDiControllo("0.10"), 409)))
				.isEqualTo("Stand già venduto nell'edizione 2026.");
	}

	@Test
	void unPreventivoScadutoSiAnnullaEIlNuovoSiCrea() throws Exception {
		// P1-B01: C2026-0003 «in approvazione», creato 40 giorni fa: per l'API lo stand è libero, ma l'indice univoco
		// del database vede ancora la riga. Il preventivo nuovo annulla il vecchio, nella stessa transazione.
		assertThat(statoDelloStand("P1-B01")).isEqualTo("libero");
		JsonNode nuovo = albero(creaPreventivo(COMMERCIALE, corpoPreventivo("P1-B01", "ESP001", null, "EX-ARR:9"), 201));
		assertThat(nuovo.path("id_contratto").asString()).isEqualTo("C2026-0006");
		assertThat(statoNelDatabase("C2026-0003")).isEqualTo("annullato");
		assertThat(statoNelDatabase("C2026-0006")).isEqualTo("da firmare");
		assertThat(statoDelloStand("P1-B01")).isEqualTo("in preventivo");
	}

	@Test
	void unaBozzaNonOccupaLoStand_siAnnullaEIlNuovoSiCrea() throws Exception {
		// P3-A01: C2026-0005 è una bozza (per l'API non occupa niente, ma l'indice univoco la vede)
		creaPreventivo(COMMERCIALE, corpoPreventivo("P3-A01", "ESP001", null), 201);
		assertThat(statoNelDatabase("C2026-0005")).isEqualTo("annullato");
	}

	@Test
	void unContrattoAnnullatoLasciaLoStandLibero() throws Exception {
		creaPreventivo(COMMERCIALE, corpoPreventivo("P2-A01", "ESP001", null), 201);
		assertThat(statoNelDatabase("C2026-0004")).isEqualTo("annullato");
		assertThat(contrattiDel2026()).isEqualTo(6);
	}

	// Sponsorizzazioni

	@Test
	void sponsorizzazioneOltreLaDisponibilita_409() throws Exception {
		// SP-STAGE ha 1 pacchetto, già tenuto dal preventivo valido C2026-0002
		String corpo = creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", null, "SP-STAGE:1"), 409);
		assertThat(errore(corpo)).isEqualTo("Sponsorizzazione esaurita: SP-STAGE disponibile 1, già venduto 1.");
		assertThat(contrattiDel2026()).isEqualTo(5);
	}

	@Test
	void sponsorizzazione_laQuantitaCheSuperaIPacchettiRimasti_409_unaCheCiStaSi() throws Exception {
		// SP-TORNEO: 2 pacchetti; ne ha venduto 1 il contratto firmato (il preventivo scaduto, quello annullato e la
		// bozza non contano). Ne restano 1.
		String corpo = creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", null, "SP-TORNEO:2"), 409);
		assertThat(errore(corpo)).isEqualTo("Sponsorizzazione esaurita: SP-TORNEO disponibile 2, già venduto 1.");
		JsonNode p = albero(creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", null, "SP-TORNEO:1"), 201));
		assertThat(p.path("righe").get(2).path("importo_eur").decimalValue()).isEqualByComparingTo("8000.00");
	}

	@Test
	void unaSponsorizzazioneTenutaDaUnPreventivoScadutoSiPuoVendere() throws Exception {
		fixture.esegui("UPDATE commerciale.contratto SET creato_il = now() - interval '31 days' WHERE id_contratto = 'C2026-0002'");
		creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", null, "SP-STAGE:1"), 201);
	}

	// Righe non valide

	@Test
	void codiceVoceNonValido_422_ancheSeEUnAreaOUnaMaggiorazione() throws Exception {
		for (String codice : new String[] { "SPAZIO-P1", "MAGG-ANGOLO", "COND-ACCONTO", "EX-NON-ESISTE" }) {
			String corpo = creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", null, codice + ":1"), 422);
			assertThat(errore(corpo)).isEqualTo("Codice voce non valido: " + codice + ".");
		}
		assertThat(contrattiDel2026()).isEqualTo(5);
	}

	@Test
	void quantitaNonValida_422() throws Exception {
		for (String quantita : new String[] { "0", "-3", "1.5" }) {
			String corpo = creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", null, "EX-ARR:" + quantita), 422);
			assertThat(errore(corpo)).as("quantità %s", quantita).isEqualTo("Quantità non valida.");
		}
		String senzaQuantita = "{\"edizione\":2026,\"codice_stand\":\"P1-A07\",\"id_espositore\":\"ESP001\","
				+ "\"righe\":[{\"codice_voce\":\"EX-ARR\"}]}";
		assertThat(errore(creaPreventivo(COMMERCIALE, senzaQuantita, 422))).isEqualTo("Quantità non valida.");
	}

	@Test
	void unSoloAllaccioElettrico_422() throws Exception {
		String corpo = creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", null, "EX-EL3:1", "EX-EL6:1"), 422);
		assertThat(errore(corpo)).isEqualTo("Un solo allaccio elettrico per preventivo.");
	}

	@Test
	void unCodiceRipetuto_422() throws Exception {
		String corpo = creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP001", null, "EX-PASS:2", "EX-PASS:3"), 422);
		assertThat(errore(corpo)).isEqualTo("Codice voce ripetuto: EX-PASS.");
	}

	@Test
	void campiObbligatoriMancanti_422() throws Exception {
		assertThat(errore(creaPreventivo(COMMERCIALE, "{\"codice_stand\":\"P1-A07\",\"id_espositore\":\"ESP001\"}", 422)))
				.isEqualTo("Manca il campo obbligatorio: edizione.");
		assertThat(errore(creaPreventivo(COMMERCIALE, "{\"edizione\":2026,\"id_espositore\":\"ESP001\"}", 422)))
				.isEqualTo("Manca il campo obbligatorio: codice_stand.");
		assertThat(errore(creaPreventivo(COMMERCIALE, "{\"edizione\":2026,\"codice_stand\":\"P1-A07\"}", 422)))
				.isEqualTo("Manca il campo obbligatorio: id_espositore.");
	}

	@Test
	void corpoCheNonESiJsonONonHaLaFormaGiusta_422_nonUn500() throws Exception {
		assertThat(errore(creaPreventivo(COMMERCIALE, "non è json", 422))).startsWith("Il corpo della richiesta non è valido");
		assertThat(errore(creaPreventivo(COMMERCIALE, "{\"edizione\":\"duemilaventisei\"}", 422)))
				.startsWith("Il corpo della richiesta non è valido");
		assertThat(errore(invia(PREVENTIVI, PREVENTIVI, COMMERCIALE, null, 422))).startsWith("Il corpo della richiesta non è valido");
	}

	// Non trovato

	@Test
	void standOEspositoreInesistente_404() throws Exception {
		assertThat(errore(creaPreventivo(COMMERCIALE, corpoPreventivo("P9-Z99", "ESP001", null), 404)))
				.isEqualTo("Stand o espositore non trovato.");
		assertThat(errore(creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A07", "ESP999", null), 404)))
				.isEqualTo("Stand o espositore non trovato.");
	}

	@Test
	void edizioneSenzaListino_404() throws Exception {
		// Nei file esiste solo il listino 2026: per il 2024 e il 2025 non si fanno preventivi
		for (String anno : new String[] { "2024", "2025" }) {
			assertThat(errore(creaPreventivo(COMMERCIALE, corpoDiControllo(null).replace("2026", anno), 404)))
					.isEqualTo("Non c'è un listino per l'edizione " + anno + ".");
		}
	}

	// Chi può

	@Test
	void staffEdEspositoreNonPossonoCreareUnPreventivo_403_eNonSiScriveNiente() throws Exception {
		for (String email : new String[] { STAFF, ESPOSITORE }) {
			MvcResult esito = accedi(email).postJson(PREVENTIVI, corpoDiControllo("0.10"));
			assertThat(esito.getResponse().getStatus()).as(email).isEqualTo(403);
			assertThat(errore(corpo(esito))).isEqualTo(MSG_RUOLO_NON_AMMESSO);
		}
		assertThat(contrattiDel2026()).isEqualTo(5);
	}

	@Test
	void senzaLaChiave_401() throws Exception {
		MvcResult esito = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(PREVENTIVI)
				.contentType(org.springframework.http.MediaType.APPLICATION_JSON).content(corpoDiControllo("0.10")))
				.andReturn();
		assertThat(esito.getResponse().getStatus()).isEqualTo(401);
		assertThat(contrattiDel2026()).isEqualTo(5);
	}

	// Tutto o niente

	@Test
	void unaRigaCheFallisce_nonLasciaNienteNelDatabase() throws Exception {
		int contratti = contrattiDel2026();
		int righe = conta("commerciale.riga_contratto");
		// P1-B01 ha un preventivo scaduto (C2026-0003): per creare il nuovo l'API lo annulla, poi scrive la testata
		// e la prima riga. L'ultima riga, SP-STAGE, non c'è più: il pacchetto è già venduto. L'errore arriva quando
		// il resto è già scritto: se non ci fosse la transazione resterebbe tutto.
		String corpo = corpoPreventivo("P1-B01", "ESP003", null, "EX-ARR:9", "SP-STAGE:1");
		assertThat(errore(creaPreventivo(COMMERCIALE, corpo, 409)))
				.isEqualTo("Sponsorizzazione esaurita: SP-STAGE disponibile 1, già venduto 1.");

		assertThat(contrattiDel2026()).as("nessuna testata nuova").isEqualTo(contratti);
		assertThat(conta("commerciale.riga_contratto")).as("nessuna riga nuova").isEqualTo(righe);
		assertThat(statoNelDatabase("C2026-0003")).as("l'annullamento del preventivo scaduto è tornato indietro")
				.isEqualTo("in approvazione");
	}

	// I campi

	private static void riga(JsonNode riga, int numero, String codice, String quantita, String prezzo, String importo) {
		assertThat(riga.path("riga").asInt()).isEqualTo(numero);
		assertThat(riga.path("codice_voce").asString()).isEqualTo(codice);
		assertThat(riga.path("quantita").decimalValue()).isEqualByComparingTo(quantita);
		assertThat(riga.path("prezzo_unitario_eur").decimalValue()).isEqualByComparingTo(prezzo);
		assertThat(riga.path("importo_eur").decimalValue()).isEqualByComparingTo(importo);
		assertThat(riga.path("descrizione").asString()).isNotBlank();
	}
}
