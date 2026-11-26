package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;

/**
 * {@code POST /api/ingressi} (M7 - T4): le letture dei varchi, con le regole dell'adattatore dei tornelli. I dati sono
 * in {@code scenario-ingressi.sql}.
 */
class IngressiTest extends ProvaFiera {

	private static final String SABATO = "2025-12-20T";

	@Value("${arcade.finestra-doppie-secondi}")
	int finestra;

	// ------------------------------------------------------------------ la lettura rinviata

	@Test
	void unaLetturaMandataDueVolte_contaUnaVolta_eRestaDueVolteNelGrezzo() throws Exception {
		String lettura = lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00");
		numeri(manda(lettura), 1, 1, 0, 0);
		numeri(manda(lettura), 1, 0, 1, 0);

		assertThat(righe("pulito.ingresso")).isEqualTo(1);
		assertThat(persone("reale")).isEqualTo(1);
		assertThat(righe("grezzo.ingressi_api")).as("il grezzo tiene tutto quello che arriva").isEqualTo(2);
	}

	@Test
	void unaLetturaRipetutaNelloStessoBlocco_contaUnaVolta() throws Exception {
		String lettura = lettura("V-1", "T-FAM", "P1-Nord", SABATO + "10:00:00+01:00");
		numeri(manda(lettura, lettura, lettura), 3, 1, 2, 0);
		assertThat(persone("reale")).isEqualTo(1);
	}

	@Test
	void unBloccoRinviatoConUnaLetturaNuova_contaSoloQuellaNuova() throws Exception {
		String prima = lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00");
		String seconda = lettura("V-2", "T-INT-2", "P1-Nord", SABATO + "10:01:00+01:00");
		manda(prima);
		numeri(manda(prima, seconda), 2, 1, 1, 0);
		assertThat(persone("reale")).isEqualTo(2);
	}

	@Test
	void unaLetturaInQuarantenaRinviata_nonVaInQuarantenaDueVolte() throws Exception {
		String lettura = lettura("V-1", "T-SCONOSCIUTO", "P1-Nord", SABATO + "10:00:00+01:00", "KO", null);
		numeri(manda(lettura), 1, 0, 0, 1);
		numeri(manda(lettura), 1, 0, 1, 0);
		assertThat(righe("quarantena.riga_quarantena")).isEqualTo(1);
	}

	@Test
	void lIdentificatoreEUnicoAncheFraLeDueOrigini() throws Exception {
		manda(lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00", "OK", "reale"));
		numeri(manda(lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00", "OK", "simulatore")), 1, 0, 1, 0);
	}

	@Test
	void loStessoBloccoInSeiChiamateInsieme_contaUnaVolta() throws Exception {
		String corpo = "{\"eventi\":[" + IntStream.rangeClosed(1, 20)
				.mapToObj(n -> lettura("V-" + n, "T-M-" + n, "P1-Sud", SABATO + "10:00:00+01:00"))
				.reduce((a, b) -> a + "," + b).orElseThrow() + "]}";
		List<MvcResult> risposte = new ArrayList<>();
		CountDownLatch via = new CountDownLatch(1);
		try (ExecutorService thread = Executors.newFixedThreadPool(6)) {
			List<Future<MvcResult>> attese = new ArrayList<>();
			for (int i = 0; i < 6; i++) {
				attese.add(thread.submit(() -> {
					via.await();
					return invia(chiaveVarchi, corpo);
				}));
			}
			via.countDown();
			for (Future<MvcResult> attesa : attese) {
				risposte.add(attesa.get());
			}
		}
		int accettate = 0;
		for (MvcResult risposta : risposte) {
			assertThat(risposta.getResponse().getStatus()).as(corpo(risposta)).isEqualTo(200);
			accettate += albero(corpo(risposta)).path("accettate").asInt();
		}
		assertThat(accettate).isEqualTo(20);
		assertThat(persone("reale")).isEqualTo(20);
	}

	// ------------------------------------------------------------------ le regole dei tornelli

	@Test
	void leRegoleSonoQuelleDellAdattatore_unSoloFile() throws Exception {
		String nelPacchetto = new ClassPathResource("regole-tornelli/03-regole.sql")
				.getContentAsString(StandardCharsets.UTF_8);
		assertThat(nelPacchetto)
				.isEqualTo(Files.readString(Path.of("../../caricamento/tornelli/sql/03-regole.sql"), StandardCharsets.UTF_8));

		Matcher adattatore = Pattern.compile("FINESTRA_SECONDI = (\\d+);")
				.matcher(Files.readString(Path.of("../../caricamento/tornelli/carica.mjs"), StandardCharsets.UTF_8));
		assertThat(adattatore.find()).isTrue();
		assertThat(finestra).as("la finestra delle doppie letture").isEqualTo(Integer.parseInt(adattatore.group(1)));
	}

	@Test
	void unaLetturaAccettata_diventaUnIngresso_conIlGiornoInOraItaliana() throws Exception {
		// 23:30 UTC del 19 sono le 00:30 del 20 a Milano
		numeri(manda(lettura("V-1", "T-ABB", "P2-Ovest", "2025-12-19T23:30:00Z")), 1, 1, 0, 0);
		assertThat(fixture.valore("""
				SELECT concat_ws('|', fonte, codice_biglietto, codice_varco, codice_padiglione, giorno, accettato,
				                 tipo_passaggio, persone_contate, origine,
				                 to_char(istante AT TIME ZONE 'UTC', 'YYYY-MM-DD HH24:MI:SS'))
				  FROM pulito.ingresso WHERE id_evento = 'V-1'
				""", String.class))
				.isEqualTo("api|T-ABB|P2-Ovest|P2|2025-12-20|t|ingresso|1|reale|2025-12-19 23:30:00");
		assertThat(fixture.valore("""
				SELECT concat_ws('|', id_evento, codice_biglietto, varco, istante, esito, origine) FROM grezzo.ingressi_api
				""", String.class)).as("il grezzo è come è arrivato").isEqualTo("V-1|T-ABB|P2-Ovest|2025-12-19T23:30:00Z|OK");
	}

	// Il biglietto venduto in giornata non è ancora in elenco: il varco l'ha già controllato, quindi conta subito
	// (risposta del cliente del 26/11). Il file di fine giornata completa i dati.
	@Test
	void ilCodiceSconosciutoAccettato_contaSubito_conLeStesseRegoleDiDoppiaERientro() throws Exception {
		JsonNode risposta = manda(lettura("V-1", "T-NUOVO", "P1-Nord", SABATO + "10:00:00+01:00"),
				lettura("V-2", "T-NUOVO", "P1-Nord", SABATO + "10:00:04+01:00"),
				lettura("V-3", "T-NUOVO", "P2-Ovest", SABATO + "11:00:00+01:00"));
		numeri(risposta, 3, 3, 0, 0);
		assertThat(List.of(tipo("V-1"), tipo("V-2"), tipo("V-3"))).containsExactly("ingresso", "doppia_lettura",
				"rientro");
		assertThat(persone("reale")).isEqualTo(1);
		assertThat(righe("quarantena.riga_quarantena")).isZero();
		assertThat(fixture.valore("""
				SELECT concat_ws('|', codice_biglietto, accettato, persone_contate) FROM pulito.ingresso WHERE id_evento = 'V-1'
				""", String.class)).isEqualTo("T-NUOVO|t|1");
	}

	@Test
	void ilCodiceSconosciutoRespinto_vaInQuarantena_conIlMotivo() throws Exception {
		JsonNode risposta = manda(lettura("V-1", "T-IGNOTO", "P1-Nord", SABATO + "10:00:00+01:00", "KO", null),
				lettura("V-2", "T-INT-1", "P1-Nord", SABATO + "10:00:06+01:00"));
		numeri(risposta, 2, 1, 0, 1);
		assertThat(risposta.path("scartate").get(0).path("id_evento").asString()).isEqualTo("V-1");
		assertThat(risposta.path("scartate").get(0).path("motivo").asString())
				.isEqualTo("Codice biglietto sconosciuto: in quarantena.");
		assertThat(fixture.valore("""
				SELECT concat_ws('|', fonte, tabella_grezza, riga_grezza, codice_regola, stato, contenuto_grezzo)
				  FROM quarantena.riga_quarantena
				""", String.class))
				.isEqualTo("api|grezzo.ingressi_api|1|Q-TOR-06|da_gestire|V-1,T-IGNOTO,P1-Nord,2025-12-20T10:00:00+01:00,KO,");
		assertThat(fixture.valore("SELECT motivo FROM quarantena.riga_quarantena WHERE riga_grezza = 1", String.class))
				.contains("non è fra i biglietti venduti").contains("«T-IGNOTO»").contains("respinta");
		assertThat(persone("reale")).as("i respinti restano non validi").isEqualTo(1);
	}

	@Test
	void ilBigliettoDiUnAltraEdizione_eUnCodiceSconosciuto_cheSeAccettatoContaNellAnnoDellaLettura() throws Exception {
		numeri(manda(lettura("V-1", "T-26", "P1-Nord", SABATO + "10:00:00+01:00")), 1, 1, 0, 0);
		numeri(manda(lettura("V-2", "T-26", "P1-Nord", "2026-12-18T10:00:00+01:00")), 1, 1, 0, 0);
		assertThat(fixture.valore("""
				SELECT string_agg(edizione || ':' || presenze, ',' ORDER BY edizione) FROM kpi.presenze_giornaliere
				""", String.class)).isEqualTo("2025:1,2026:1");
		assertThat(fixture.valore("SELECT string_agg(edizione || ':' || biglietti_entrati, ',' ORDER BY edizione) "
				+ "FROM kpi.visitatori_unici WHERE edizione IN (2025, 2026)", String.class))
				.as("il biglietto del 2026 risulta entrato solo per la lettura del 2026").isEqualTo("2025:0,2026:1");
	}

	@Test
	void laLetturaRifiutataDalVarco_siSalvaEnonEUnIngresso() throws Exception {
		numeri(manda(lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00", "KO", null)), 1, 1, 0, 0);
		assertThat(tipo("V-1")).isEqualTo("rifiutato");
		assertThat(persone("reale")).isZero();
		// la rifiutata non conta come prima lettura: quella dopo è l'ingresso, non una doppia
		manda(lettura("V-2", "T-INT-1", "P1-Nord", SABATO + "10:00:03+01:00"));
		assertThat(tipo("V-2")).isEqualTo("ingresso");
	}

	@Test
	void doppiaLettura_entro10Secondi_stessoVarco_ancheACavalloDiDueBlocchi() throws Exception {
		manda(lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00"),
				lettura("V-2", "T-INT-1", "P1-Nord", SABATO + "10:00:04+01:00"));
		manda(lettura("V-3", "T-INT-1", "P1-Nord", SABATO + "10:00:14+01:00"));
		manda(lettura("V-4", "T-INT-1", "P1-Nord", SABATO + "10:00:25+01:00"));
		assertThat(List.of(tipo("V-1"), tipo("V-2"), tipo("V-3"), tipo("V-4")))
				.containsExactly("ingresso", "doppia_lettura", "doppia_lettura", "rientro");
		assertThat(persone("reale")).isEqualTo(1);
	}

	@Test
	void unAltroVarcoEntro10Secondi_eUnRientro_nonUnaDoppia() throws Exception {
		manda(lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00"));
		manda(lettura("V-2", "T-INT-1", "P1-Sud", SABATO + "10:00:05+01:00"));
		assertThat(tipo("V-2")).isEqualTo("rientro");
	}

	@Test
	void ilFamily_contaFinoAlleSuePersone_ancheInPiuBlocchi() throws Exception {
		manda(lettura("V-1", "T-FAM", "P1-Nord", SABATO + "10:00:00+01:00"),
				lettura("V-2", "T-FAM", "P1-Nord", SABATO + "10:01:00+01:00"));
		manda(lettura("V-3", "T-FAM", "P1-Sud", SABATO + "10:02:00+01:00"),
				lettura("V-4", "T-FAM", "P1-Sud", SABATO + "10:03:00+01:00"),
				lettura("V-5", "T-FAM", "P1-Sud", SABATO + "10:04:00+01:00"));
		assertThat(List.of(tipo("V-1"), tipo("V-2"), tipo("V-3"), tipo("V-4"), tipo("V-5"))).containsExactly("ingresso",
				"componente_gruppo", "componente_gruppo", "componente_gruppo", "rientro");
		assertThat(persone("reale")).isEqualTo(4);
	}

	@Test
	void lAbbonamento_eUnaPersonaAlGiorno() throws Exception {
		manda(lettura("V-1", "T-ABB", "P1-Nord", "2025-12-19T10:00:00+01:00"),
				lettura("V-2", "T-ABB", "P1-Nord", "2025-12-20T10:00:00+01:00"),
				lettura("V-3", "T-ABB", "P1-Nord", "2025-12-20T15:00:00+01:00"));
		assertThat(List.of(tipo("V-1"), tipo("V-2"), tipo("V-3"))).containsExactly("ingresso", "ingresso", "rientro");
	}

	@Test
	void ilGiornoSbagliatoEIlBusinessFuoriOrario_vannoInQuarantena() throws Exception {
		JsonNode risposta = manda(lettura("V-1", "T-INT-1", "P1-Nord", "2025-12-21T10:00:00+01:00"),
				lettura("V-2", "T-BUS", "P1-Nord", "2025-12-19T12:00:59+01:00"),
				lettura("V-3", "T-BUS", "P1-Nord", "2025-12-19T12:01:00+01:00"),
				lettura("V-4", "T-BUS", "P1-Nord", "2025-12-20T10:00:00+01:00"));
		numeri(risposta, 4, 1, 0, 3);
		assertThat(tipo("V-2")).as("il minuto 12:00 è compreso").isEqualTo("ingresso");
		assertThat(risposta.path("scartate").get(0).path("motivo").asString())
				.isEqualTo("Ingresso accettato in un giorno diverso da quello del biglietto: in quarantena.");
		assertThat(risposta.path("scartate").get(1).path("motivo").asString())
				.isEqualTo("Biglietto Business Day usato fuori dal venerdì mattina: in quarantena.");
		// V-4 rompe due regole: una riga nella risposta con i due motivi, due anomalie per l'ufficio
		assertThat(risposta.path("scartate").get(2).path("motivo").asString()).contains("giorno diverso").contains("; ")
				.contains("venerdì mattina");
		assertThat(righe("quarantena.riga_quarantena")).isEqualTo(4);
	}

	// ------------------------------------------------------------------ le due origini

	@Test
	void doppieERientri_siCercanoSoloNellaStessaOrigine() throws Exception {
		manda(lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00", "OK", "reale"));
		numeri(manda(lettura("S-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00", "OK", "simulatore"),
				lettura("V-2", "T-INT-1", "P1-Nord", SABATO + "10:00:05+01:00")), 2, 2, 0, 0);
		assertThat(tipo("S-1")).isEqualTo("ingresso");
		assertThat(tipo("V-2")).isEqualTo("doppia_lettura");
		assertThat(persone("reale")).isEqualTo(1);
		assertThat(persone("simulatore")).isEqualTo(1);
	}

	// ------------------------------------------------------------------ le letture in ritardo

	@Test
	void unaLetturaInRitardoCheRendeDoppiaQuellaSalvata_nonContaDueVolte() throws Exception {
		manda(lettura("V-2", "T-INT-1", "P1-Nord", SABATO + "10:00:05+01:00"));
		manda(lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00"));
		assertThat(tipo("V-2")).as("le righe già salvate non si toccano").isEqualTo("ingresso");
		assertThat(tipo("V-1")).isEqualTo("doppia_lettura");
		assertThat(persone("reale")).isEqualTo(1);
	}

	@Test
	void unaLetturaInRitardoDiOrePrima_eUnRientro_nonUnSecondoIngresso() throws Exception {
		manda(lettura("V-2", "T-INT-1", "P1-Nord", SABATO + "11:00:00+01:00"));
		manda(lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00"));
		assertThat(tipo("V-1")).isEqualTo("rientro");
		assertThat(persone("reale")).isEqualTo(1);
	}

	@Test
	void ilFamilyInRitardo_contaLeStessePersone() throws Exception {
		manda(lettura("V-3", "T-FAM", "P1-Nord", SABATO + "11:00:00+01:00"),
				lettura("V-4", "T-FAM", "P1-Nord", SABATO + "11:01:00+01:00"));
		manda(lettura("V-1", "T-FAM", "P1-Sud", SABATO + "10:00:00+01:00"),
				lettura("V-2", "T-FAM", "P1-Sud", SABATO + "10:01:00+01:00"),
				lettura("V-5", "T-FAM", "P1-Sud", SABATO + "12:01:00+01:00"));
		assertThat(persone("reale")).isEqualTo(4);
		assertThat(fixture.valore("SELECT count(*) FROM pulito.ingresso WHERE tipo_passaggio = 'ingresso'", Long.class))
				.as("un solo ingresso per biglietto e giorno").isEqualTo(1);
	}

	// ------------------------------------------------------------------ i blocchi

	@Test
	void unBloccoDi1000Letture_eAccettato_eLeScartateSonoIndicate() throws Exception {
		String[] letture = IntStream.rangeClosed(1, 1000)
				.mapToObj(n -> lettura("V-" + n, n <= 990 ? "T-M-" + n : "T-IGNOTO-" + n, "P1-Nord",
						SABATO + "10:" + String.format("%02d:%02d", n / 60, n % 60) + "+01:00", n <= 990 ? "OK" : "KO", null))
				.toArray(String[]::new);
		JsonNode risposta = manda(letture);
		numeri(risposta, 1000, 990, 0, 10);
		for (int i = 0; i < 10; i++) {
			assertThat(risposta.path("scartate").get(i).path("id_evento").asString()).isEqualTo("V-" + (991 + i));
			assertThat(risposta.path("scartate").get(i).path("motivo").asString()).endsWith("in quarantena.");
		}
		assertThat(righe("grezzo.ingressi_api")).isEqualTo(1000);
		assertThat(righe("pulito.ingresso") + righe("quarantena.riga_quarantena")).as("nessuna riga persa").isEqualTo(1000);
	}

	@Test
	void unBloccoDi1001Letture_422_eNonRestaNiente() throws Exception {
		String[] letture = IntStream.rangeClosed(1, 1001)
				.mapToObj(n -> lettura("V-" + n, "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00")).toArray(String[]::new);
		MvcResult esito = invia(chiaveVarchi, "{\"eventi\":[" + String.join(",", letture) + "]}");
		assertThat(esito.getResponse().getStatus()).isEqualTo(422);
		assertThat(albero(corpo(esito)).path("errore").asString())
				.isEqualTo("Troppe letture in una chiamata: al massimo 1.000.");
		assertThat(righe("grezzo.ingressi_api")).isZero();
	}

	@Test
	void moltiBlocchiUnoDopoLAltro_funzionanoSullaStessaConnessione() throws Exception {
		for (int n = 1; n <= 30; n++) {
			numeri(manda(lettura("V-" + n, "T-M-" + n, "P3-Est", SABATO + "10:00:00+01:00"),
					lettura("S-" + n, "T-M-" + n, "P3-Est", SABATO + "10:00:00+01:00", "OK", "simulatore")), 2, 2, 0, 0);
		}
		assertThat(persone("reale")).isEqualTo(30);
		assertThat(persone("simulatore")).isEqualTo(30);
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"{\"codice_biglietto\":\"T-INT-1\",\"varco\":\"P1-Nord\",\"istante\":\"2025-12-20T10:00:00Z\",\"esito\":\"OK\"}",
			"{\"id_evento\":\" \",\"codice_biglietto\":\"T-INT-1\",\"varco\":\"P1-Nord\",\"istante\":\"2025-12-20T10:00:00Z\",\"esito\":\"OK\"}",
			"{\"id_evento\":\"a\\u0000b\",\"codice_biglietto\":\"T-INT-1\",\"varco\":\"P1-Nord\",\"istante\":\"2025-12-20T10:00:00Z\",\"esito\":\"OK\"}",
			"{\"id_evento\":\"V-9\",\"varco\":\"P1-Nord\",\"istante\":\"2025-12-20T10:00:00Z\",\"esito\":\"OK\"}",
			"{\"id_evento\":\"V-9\",\"codice_biglietto\":\"T-INT-1\",\"varco\":\"P9-Nord\",\"istante\":\"2025-12-20T10:00:00Z\",\"esito\":\"OK\"}",
			"{\"id_evento\":\"V-9\",\"codice_biglietto\":\"T-INT-1\",\"varco\":\"P1 Nord\",\"istante\":\"2025-12-20T10:00:00Z\",\"esito\":\"OK\"}",
			"{\"id_evento\":\"V-9\",\"codice_biglietto\":\"T-INT-1\",\"varco\":\"P1-Nord\",\"istante\":\"2025-12-20T10:00:00\",\"esito\":\"OK\"}",
			"{\"id_evento\":\"V-9\",\"codice_biglietto\":\"T-INT-1\",\"varco\":\"P1-Nord\",\"istante\":\"ieri\",\"esito\":\"OK\"}",
			"{\"id_evento\":\"V-9\",\"codice_biglietto\":\"T-INT-1\",\"varco\":\"P1-Nord\",\"istante\":\"+12345-12-20T10:00:00Z\",\"esito\":\"OK\"}",
			"{\"id_evento\":\"V-9\",\"codice_biglietto\":\"T-INT-1\",\"varco\":\"P1-Nord\",\"istante\":\"2025-12-20T10:00:00Z\",\"esito\":\"1\"}",
			"{\"id_evento\":\"V-9\",\"codice_biglietto\":\"T-INT-1\",\"varco\":\"P1-Nord\",\"istante\":\"2025-12-20T10:00:00Z\"}",
			"{\"id_evento\":\"V-9\",\"codice_biglietto\":\"T-INT-1\",\"varco\":\"P1-Nord\",\"istante\":\"2025-12-20T10:00:00Z\",\"esito\":\"OK\",\"origine\":\"prova\"}",
			"null" })
	void unaLetturaCheNonSiLegge_422CheDiceQuale_eDelBloccoNonRestaNiente(String difettosa) throws Exception {
		String buona = lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00");
		MvcResult esito = invia(chiaveVarchi, "{\"eventi\":[" + buona + "," + difettosa + "]}");
		assertThat(esito.getResponse().getStatus()).as(corpo(esito)).isEqualTo(422);
		assertThat(albero(corpo(esito)).path("errore").asString()).startsWith("Lettura non valida: la numero 2 del blocco, ");
		assertThat(righe("grezzo.ingressi_api")).isZero();
		assertThat(righe("pulito.ingresso")).isZero();
	}

	@ParameterizedTest
	@ValueSource(strings = { "{}", "{\"eventi\":[]}", "{\"eventi\":null}", "{\"eventi\":\"V-1\"}", "[]", "non è JSON" })
	void unCorpoSenzaLetture_422(String corpo) throws Exception {
		assertThat(invia(chiaveVarchi, corpo).getResponse().getStatus()).isEqualTo(422);
		assertThat(righe("grezzo.ingressi_api")).isZero();
	}

	// ------------------------------------------------------------------ gli accessi

	@Test
	void senzaLaChiaveDeiVarchi_401_eConQuellaDelConnector_403() throws Exception {
		String corpo = "{\"eventi\":[" + lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00") + "]}";
		for (String chiave : new String[] { null, "", "sbagliata", chiaveGiusta }) {
			MvcResult esito = invia(chiave, corpo);
			assertThat(esito.getResponse().getStatus()).isEqualTo(401);
			assertThat(albero(corpo(esito)).path("errore").asString()).isEqualTo(MSG_NON_AUTENTICATO);
		}
		for (String email : new String[] { AMMINISTRATORE, COMMERCIALE }) {
			MvcResult esito = chiamaConLaChiave(post(INGRESSI).contentType(MediaType.APPLICATION_JSON).content(corpo), email);
			assertThat(esito.getResponse().getStatus()).isEqualTo(403);
		}
		assertThat(accedi(STAFF).postJson(INGRESSI, corpo).getResponse().getStatus()).isEqualTo(403);
		assertThat(righe("grezzo.ingressi_api")).isZero();
	}

	@Test
	void laChiaveDeiVarchi_apreSoloGliIngressi_eNonCreaSessioni() throws Exception {
		for (String percorso : new String[] { "/api/presenze?giorno=2025-12-20", "/api/listino", "/api/contratti",
				"/api/io", INGRESSI }) {
			MvcResult esito = mvc.perform(get(percorso).header("X-Api-Key", chiaveVarchi).header("X-Utente-Email",
					AMMINISTRATORE)).andReturn();
			assertThat(esito.getResponse().getStatus()).as(percorso).isEqualTo(401);
		}
		MvcResult esito = invia(chiaveVarchi,
				"{\"eventi\":[" + lettura("V-1", "T-INT-1", "P1-Nord", SABATO + "10:00:00+01:00") + "]}");
		assertThat(esito.getResponse().getStatus()).isEqualTo(200);
		assertThat(esito.getRequest().getSession(false)).as("nessuna sessione").isNull();
		assertThat(esito.getResponse().getCookie("ARCADE_SESSIONE")).isNull();
	}
}
