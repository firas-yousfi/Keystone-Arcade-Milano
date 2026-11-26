package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Il listino che l'ufficio commerciale scarica, corregge in Excel e ricarica (risposta del cliente del 26/11). Qui si
 * carica il 2027, che parte senza listino; il 2026 ha contratti che usano alcune voci.
 */
class GestioneListinoTest extends ProvaGestione {

	private static final String INDIRIZZO = "/web/gestione/listino/";
	private static final String INTESTAZIONE = "codice;voce;unita;prezzo_unitario_eur;disponibilita;note";

	/** Il minimo che serve a un listino, con le virgole decimali di Excel in italiano. */
	private static final String BASE = """
			SPAZIO-P1;Area P1;m²;200,50;;
			SPAZIO-P2;Area P2;m²;180;;
			SPAZIO-P3;Area P3;m²;130,00;;
			MAGG-ANGOLO;Angolo;% su area;0,12;;
			MAGG-PENISOLA;Penisola;% su area;0,15;;
			MAGG-ISOLA;Isola;% su area;0,25;;
			EX-ARR;Arredo;m²;26;;
			SP-STAGE;Main Stage;pacchetto;41000;1;
			COND-ACCONTO;Acconto;%;0,30;;saldo entro 30 giorni
			COND-PRELAZ;Prelazione;;;;"fino al 31 marzo; stesso stand"
			""";

	private SessioneWeb commerciale;

	@BeforeEach
	void unaEdizioneSenzaListino() throws Exception {
		fixture.esegui("""
				INSERT INTO pulito.edizione (anno, primo_giorno, ultimo_giorno, date_confermate, scadenza_prelazione)
				VALUES (2027, '2027-12-17', '2027-12-19', false, '2027-03-31')
				""");
		commerciale = entra(COMMERCIALE);
	}

	private MvcResult carica(int edizione, String testo) throws Exception {
		return inviaCsv(commerciale, INDIRIZZO + edizione, testo.getBytes(StandardCharsets.UTF_8));
	}

	private static String listino(String righe) {
		return INTESTAZIONE + "\r\n" + righe.replace("\n", "\r\n");
	}

	private String prezzo(int edizione, String codice) {
		return fixture.valore("SELECT coalesce(prezzo_unitario_eur, percentuale)::text FROM commerciale.voce_listino "
				+ "WHERE edizione = ? AND codice = ?", String.class, edizione, codice);
	}

	private int voci(int edizione) {
		return fixture.valore("SELECT count(*) FROM commerciale.voce_listino WHERE edizione = ?", Integer.class, edizione);
	}

	@Test
	void ilCommercialeCaricaIlListinoDelNuovoAnno_eLAppLoVede() throws Exception {
		assertThat(attesa(carica(2027, listino(BASE) + ";;;;;\r\n;;;;;\r\n"), 200).path("voci").asInt()).isEqualTo(10);
		assertThat(prezzo(2027, "SPAZIO-P1")).isEqualTo("200.50");
		assertThat(prezzo(2027, "MAGG-ANGOLO")).startsWith("0.12");
		assertThat(fixture.valore("SELECT note FROM commerciale.voce_listino WHERE edizione = 2027 AND codice = 'COND-PRELAZ'",
				String.class)).isEqualTo("fino al 31 marzo; stesso stand");
		assertThat(albero(chiama("/api/listino?edizione=2027", COMMERCIALE, 200)).path("voci")).hasSize(8);
	}

	@Test
	void loScaricoSiRicaricaUguale() throws Exception {
		carica(2027, listino(BASE));
		MvcResult scaricato = commerciale.get(INDIRIZZO + 2027);
		assertThat(scaricato.getResponse().getStatus()).isEqualTo(200);
		assertThat(scaricato.getResponse().getContentType()).startsWith("text/csv");
		assertThat(scaricato.getResponse().getHeader("Content-Disposition")).contains("listino-2027.csv");
		byte[] contenuto = scaricato.getResponse().getContentAsByteArray();
		assertThat(new String(contenuto, StandardCharsets.UTF_8)).startsWith("﻿" + INTESTAZIONE)
				.contains("SPAZIO-P1;Area P1;m²;200,50;;").contains("MAGG-ANGOLO;Angolo;% su area;0,12;;")
				.contains("\"fino al 31 marzo; stesso stand\"");
		assertThat(attesa(inviaCsv(commerciale, INDIRIZZO + 2027, contenuto), 200).path("voci").asInt()).isEqualTo(10);
		assertThat(prezzo(2027, "SPAZIO-P1")).isEqualTo("200.50");
	}

	@Test
	void ilFileSalvatoDaExcelInWindows1252_siLeggeConLeAccentate() throws Exception {
		String testo = listino(BASE.replace("Area P1", "Area più grande"));
		attesa(inviaCsv(commerciale, INDIRIZZO + 2027, testo.getBytes(Charset.forName("windows-1252"))), 200);
		assertThat(fixture.valore("SELECT voce FROM commerciale.voce_listino WHERE edizione = 2027 AND codice = 'SPAZIO-P1'",
				String.class)).isEqualTo("Area più grande");
	}

	@Test
	void unaRigaSbagliata_422CheDiceQuale_eNonCambiaNiente() throws Exception {
		carica(2027, listino(BASE));
		String[][] casi = {
				{ BASE.replace("EX-ARR;Arredo;m²;26", "EX-ARR;Arredo;m²;ventisei"), "Riga 8: il prezzo «ventisei» non è un numero." },
				{ BASE.replace("EX-ARR;Arredo;m²;26", "EX-ARR;Arredo;m²;-1"), "Riga 8: il prezzo «-1» non è un numero." },
				{ BASE.replace("EX-ARR;", "SPAZIO-P1;"), "Riga 8: il codice «SPAZIO-P1» è ripetuto." },
				{ BASE.replace("EX-ARR;", "ARREDO;"), "Riga 8: il codice «ARREDO» non si riconosce (SPAZIO-, MAGG-, EX-, SP-, COND-)." },
				{ BASE.replace("MAGG-ANGOLO;Angolo;% su area;0,12", "MAGG-ANGOLO;Angolo;% su area;12"), "Riga 5: la percentuale va scritta come frazione fra 0 e 1 (0,10 vuol dire 10%)." },
				{ BASE.replace("SP-STAGE;Main Stage;pacchetto;41000;1", "SP-STAGE;Main Stage;pacchetto;41000;zero"), "Riga 9: la disponibilità «zero» non è un numero intero maggiore di zero." },
				{ BASE.replace("EX-ARR;Arredo;", "EX-ARR;=1+1;"), "Riga 8: un testo non può cominciare con =, + o @." },
				{ BASE.replace("SPAZIO-P3;Area P3;m²;130,00;;\n", ""), "Manca la voce obbligatoria SPAZIO-P3." },
				{ BASE.replace("EX-ARR;Arredo;m²;26;;", "EX-ARR;Arredo;m²;26"), "Riga 8: servono 6 colonne, ce ne sono 4." } };
		for (String[] caso : casi) {
			assertThat(attesa(carica(2027, listino(caso[0])), 422).path("errore").asString()).isEqualTo(caso[1]);
		}
		assertThat(voci(2027)).isEqualTo(10);
		assertThat(prezzo(2027, "SPAZIO-P1")).isEqualTo("200.50");
	}

	@Test
	void intestazioneSbagliataOFileVuoto_422() throws Exception {
		assertThat(attesa(carica(2027, "codice;prezzo\r\nSPAZIO-P1;1\r\n"), 422).path("errore").asString())
				.isEqualTo("La prima riga deve essere: " + INTESTAZIONE);
		attesa(carica(2027, ""), 422);
		attesa(carica(2027, INTESTAZIONE + "\r\n"), 422);
		attesa(carica(2027, listino(BASE) + "x".repeat(200_000)), 422);
		assertThat(voci(2027)).isZero();
	}

	@Test
	void unaVoceUsataDaiContrattiNonSiPuoTogliere() throws Exception {
		// Il 2026 dello scenario ha contratti con SPAZIO-P1 e pacchetti: un listino senza quelle voci si rifiuta.
		fixture.esegui("INSERT INTO commerciale.riga_contratto (id_contratto, riga, codice_voce, descrizione, quantita, "
				+ "prezzo_unitario_eur, importo_eur) VALUES ('C2026-0001', 9, 'EX-PASS', 'Pass', 1, 20, 20)");
		int prima = voci(2026);
		assertThat(attesa(carica(2026, listino(BASE)), 409).path("errore").asString())
				.startsWith("Non si può togliere una voce usata da un contratto del 2026: ").contains("EX-PASS");
		assertThat(voci(2026)).isEqualTo(prima);
	}

	@Test
	void iContrattiGiaFattiTengonoIlLoroPrezzo() throws Exception {
		carica(2027, listino(BASE));
		fixture.esegui("INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, "
				+ "imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato, creato_il) VALUES "
				+ "('C2027-0001', 2027, 'ESP001', 'P1-A07', 200.50, 0, 200.50, false, 'da firmare', now())");
		fixture.esegui("INSERT INTO commerciale.riga_contratto (id_contratto, riga, codice_voce, descrizione, quantita, "
				+ "prezzo_unitario_eur, importo_eur) VALUES ('C2027-0001', 1, 'SPAZIO-P1', 'Area', 1, 200.50, 200.50)");
		attesa(carica(2027, listino(BASE.replace("200,50", "999"))), 200);
		assertThat(prezzo(2027, "SPAZIO-P1")).isEqualTo("999.00");
		assertThat(fixture.valore("SELECT prezzo_unitario_eur::text FROM commerciale.riga_contratto WHERE id_contratto = 'C2027-0001'",
				String.class)).isEqualTo("200.50");
	}

	@Test
	void unAnnoCheNonCeOPrimaDel2026() throws Exception {
		assertThat(attesa(carica(2030, listino(BASE)), 404).path("errore").asString()).isEqualTo("Edizione 2030 non trovata.");
		assertThat(attesa(carica(2025, listino(BASE)), 422).path("errore").asString())
				.isEqualTo("Il listino si carica dal 2026 in poi.");
		attesa(commerciale.get(INDIRIZZO + 2027), 404);
	}
}
