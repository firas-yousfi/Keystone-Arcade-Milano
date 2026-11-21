package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Più richieste insieme sulla stessa cosa (M3 - T9, «Prove in parallelo» di {@code api-commerciale-parte-2.md}): ne
 * passa una sola e le altre ricevono il {@code 409} della specifica, mai un errore del database ({@code 500}) e mai
 * due scritture. Le richieste partono tutte nello stesso istante, da thread diversi.
 *
 * <p>Cosa le protegge: l'avviso del database ({@code pg_advisory_xact_lock}) per i preventivi sullo stesso stand e
 * il blocco della riga ({@code FOR UPDATE}) per la firma e per i pagamenti. Senza l'una o l'altro queste prove
 * falliscono (verificato il 21/11/2026 togliendoli a uno a uno).
 */
class ConcorrenzaTest extends ProvaVendita {

	private static final int RICHIESTE = 12;

	@Test
	void dodiciPreventiviInsiemeSulloStessoStand_neNasceUnoSolo_glialtri409() throws Exception {
		String[] espositori = { "ESP001", "ESP002", "ESP003" };
		List<MvcResult> risposte = inParallelo(RICHIESTE, i -> invio(PREVENTIVI, COMMERCIALE,
				corpoPreventivo("P1-A07", espositori[i % espositori.length], "0.10", "EX-ARR:144")));

		assertThat(codici(risposte)).containsExactlyInAnyOrder(codiciAttesi(201, RICHIESTE - 1, 409));
		for (MvcResult r : risposte) {
			controlla(r, "POST", PREVENTIVI, r.getResponse().getStatus());
		}
		assertThat(fixture.valore("""
				SELECT count(*) FROM commerciale.contratto
				 WHERE edizione = 2026 AND codice_stand = 'P1-A07' AND stato <> 'annullato'
				""", Integer.class)).as("contratti vivi sullo stand").isEqualTo(1);
		assertThat(conta2026()).as("i cinque dello scenario più uno").isEqualTo(6);
	}

	@Test
	void seiFirmeInsiemeSulloStessoContratto_nePassaUna_glialtri409_eLeScadenzeSonoDue() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();

		List<MvcResult> risposte = inParallelo(6,
				i -> invio("/api/contratti/" + id + "/firma", COMMERCIALE, "{\"data_firma\":\"2026-11-21\"}"));

		assertThat(codici(risposte)).containsExactlyInAnyOrder(codiciAttesi(200, 5, 409));
		assertThat(fixture.valore("SELECT count(*) FROM commerciale.pagamento WHERE id_contratto = ?", Integer.class, id))
				.as("acconto e saldo, una volta sola").isEqualTo(2);
		assertThat(statoNelDatabase(id)).isEqualTo("firmato");
	}

	@Test
	void seiPagamentiDellAccontoInsieme_neSiRegistraUno_glialtri409() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		firma(id, COMMERCIALE, "{\"data_firma\":\"2026-11-21\"}", 200);

		List<MvcResult> risposte = inParallelo(6, i -> invio("/api/contratti/" + id + "/pagamenti", COMMERCIALE,
				"{\"tipo\":\"acconto\",\"pagato_il\":\"2026-11-21\"}"));

		assertThat(codici(risposte)).containsExactlyInAnyOrder(codiciAttesi(201, 5, 409));
		assertThat(fixture.valore(
				"SELECT count(*) FROM commerciale.pagamento WHERE id_contratto = ? AND tipo = 'acconto' AND pagato_il IS NOT NULL",
				Integer.class, id)).isEqualTo(1);
		assertThat(contratto(id).path("stato").asString()).isEqualTo("acconto pagato");
	}

	// ------------------------------------------------------------------ attrezzi

	private MvcResult invio(String indirizzo, String email, String json) throws Exception {
		return mvc.perform(post(indirizzo).header("X-Api-Key", chiaveGiusta).header("X-Utente-Email", email)
				.contentType(MediaType.APPLICATION_JSON).content(json)).andReturn();
	}

	private interface Richiesta {
		MvcResult esegui(int numero) throws Exception;
	}

	/** Lancia {@code quante} richieste da thread diversi, tutte insieme (partono quando l'ultima è pronta). */
	private static List<MvcResult> inParallelo(int quante, Richiesta richiesta) throws Exception {
		ExecutorService thread = Executors.newFixedThreadPool(quante);
		try {
			CountDownLatch pronti = new CountDownLatch(quante);
			CountDownLatch via = new CountDownLatch(1);
			List<Future<MvcResult>> attese = new ArrayList<>();
			for (int i = 0; i < quante; i++) {
				int numero = i;
				Callable<MvcResult> lavoro = () -> {
					pronti.countDown();
					via.await();
					return richiesta.esegui(numero);
				};
				attese.add(thread.submit(lavoro));
			}
			assertThat(pronti.await(30, TimeUnit.SECONDS)).as("i thread sono pronti").isTrue();
			via.countDown();
			List<MvcResult> risposte = new ArrayList<>();
			for (Future<MvcResult> attesa : attese) {
				risposte.add(attesa.get(60, TimeUnit.SECONDS));
			}
			return risposte;
		} finally {
			thread.shutdownNow();
		}
	}

	private static List<Integer> codici(List<MvcResult> risposte) {
		return risposte.stream().map(r -> r.getResponse().getStatus()).toList();
	}

	/** Il codice del vincitore una volta e quello degli altri {@code quanti} volte. */
	private static Integer[] codiciAttesi(int vincitore, int quanti, int altri) {
		List<Integer> attesi = new ArrayList<>();
		attesi.add(vincitore);
		for (int i = 0; i < quanti; i++) {
			attesi.add(altri);
		}
		return attesi.toArray(new Integer[0]);
	}

	private int conta2026() {
		return fixture.valore("SELECT count(*) FROM commerciale.contratto WHERE edizione = 2026", Integer.class);
	}
}
