package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/**
 * Il contratto API 1.2.0 (decisione del 21/11/2026, {@code docs/decisioni/2026-11-21-contratto-1-2-0.md}):
 * <ul>
 * <li>il contratto mostra chi ha deciso lo sconto e il suo commento ({@code approvato_da},
 * {@code commento_approvazione}), così l'app e i flussi non devono più chiederlo al database;</li>
 * <li>un preventivo non firmato dice fino a quando è valido ({@code valido_fino_al}), anche nell'elenco e anche
 * quando è già scaduto: l'app lo riconosce senza provare ad approvarlo;</li>
 * <li>l'utente che chiama è un parametro di ogni operazione ({@code X-Utente-Email}) e non una definizione di
 * sicurezza: il connector di Power Platform accetta una sola chiave nella sicurezza, e con un valore fisso nel
 * criterio tutti gli utenti dell'app risultavano lo stesso.</li>
 * </ul>
 */
class Contratto120Test extends ProvaVendita {

	private static final String COMMENTO_RIFIUTO = "Sconto troppo alto, proporre il 10%.";

	@Test
	void dopoIlRifiuto_ilContrattoDiceChiHaDecisoEIlCommento() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();

		JsonNode risposta = albero(approva(id, AMMINISTRATORE, esito("rifiutato", COMMENTO_RIFIUTO), 200));
		assertThat(risposta.path("approvato_da").asString()).as("nella risposta dell'approvazione").isEqualTo(AMMINISTRATORE);
		assertThat(risposta.path("commento_approvazione").asString()).isEqualTo(COMMENTO_RIFIUTO);

		JsonNode letto = contratto(id);
		assertThat(letto.path("stato").asString()).isEqualTo("annullato");
		assertThat(letto.path("approvato_da").asString()).as("nell'elenco dei contratti").isEqualTo(AMMINISTRATORE);
		assertThat(letto.path("commento_approvazione").asString()).isEqualTo(COMMENTO_RIFIUTO);
	}

	@Test
	void dopoL_approvazione_ilContrattoDiceChiHaApprovatoEIlCommento() throws Exception {
		String id = preventivoDiControllo("0.15").path("id_contratto").asString();
		approva(id, AMMINISTRATORE,
				"{\"esito\":\"approvato\",\"commento\":\"Va bene.\",\"approvato_da\":\"direttore.commerciale@esempio.test\"}", 200);

		JsonNode letto = contratto(id);
		assertThat(letto.path("stato").asString()).isEqualTo("da firmare");
		assertThat(letto.path("approvato_da").asString()).as("quello scritto nel corpo, come nel database")
				.isEqualTo("direttore.commerciale@esempio.test");
		assertThat(letto.path("commento_approvazione").asString()).isEqualTo("Va bene.");
	}

	@Test
	void unPreventivoCheNonHaBisognoDiApprovazione_nonHaApprovatoDaNeCommento() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();

		JsonNode letto = contratto(id);
		assertThat(letto.has("approvato_da")).isFalse();
		assertThat(letto.has("commento_approvazione")).isFalse();
	}

	@Test
	void unPreventivoNonFirmato_diceFinoACheGiornoEValido_nellElenco() throws Exception {
		JsonNode creato = preventivoDiControllo("0.10");
		String id = creato.path("id_contratto").asString();

		assertThat(contratto(id).path("valido_fino_al").asString()).as("lo stesso giorno detto alla creazione")
				.isEqualTo(creato.path("valido_fino_al").asString());
	}

	@Test
	void unPreventivoScaduto_diceFinoACheGiornoEraValido() throws Exception {
		// C2026-0003 è «in approvazione» ed è stato creato 40 giorni fa: la validità è di 30 giorni
		LocalDate atteso = fixture.valore("""
				SELECT (c.creato_il AT TIME ZONE 'Europe/Rome')::date + e.validita_preventivo_giorni
				  FROM commerciale.contratto c JOIN pulito.edizione e ON e.anno = c.edizione
				 WHERE c.id_contratto = 'C2026-0003'
				""", LocalDate.class);

		String valido = contratto("C2026-0003").path("valido_fino_al").asString();
		assertThat(LocalDate.parse(valido)).isEqualTo(atteso);
	}

	@Test
	void unContrattoFirmato_nonHaPiuValidoFinoAl() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		firma(id, COMMERCIALE, "{\"data_firma\":\"2026-11-12\"}", 200);
		assertThat(contratto(id).has("valido_fino_al")).isFalse();
		assertThat(contratto("C2025-0001").has("valido_fino_al")).as("un contratto storico").isFalse();
	}

	// ------------------------------------------------------------------ la forma della specifica

	private final ValidatoreSpecifica validatore = new ValidatoreSpecifica();
	private final JsonNode specifica = validatore.specifica();

	@Test
	void laSpecificaE_1_3_0() {
		assertThat(specifica.path("info").path("version").asString()).isEqualTo("1.3.0");
	}

	@Test
	void ogniOperazioneDichiaraLIntestazioneDellUtente_comeParametroObbligatorio() {
		List<String> senza = new ArrayList<>();
		int operazioni = 0;
		for (var percorso : specifica.path("paths").properties()) {
			for (var metodo : percorso.getValue().properties()) {
				if (!metodo.getValue().has("operationId")) {
					continue;
				}
				operazioni++;
				boolean presente = false;
				for (JsonNode parametro : metodo.getValue().path("parameters")) {
					JsonNode p = validatore.risolvi(parametro);
					if ("X-Utente-Email".equals(p.path("name").asString()) && "header".equals(p.path("in").asString())
							&& p.path("required").asBoolean(false)) {
						presente = true;
					}
				}
				if (!presente) {
					senza.add(metodo.getValue().path("operationId").asString());
				}
			}
		}
		assertThat(operazioni).as("le dodici operazioni del connector").isEqualTo(12);
		assertThat(senza).as("operazioni senza il parametro X-Utente-Email").isEmpty();
	}

	@Test
	void lIntestazioneDellUtenteNonEUnaDefinizioneDiSicurezza() {
		List<String> definizioni = new ArrayList<>();
		specifica.path("securityDefinitions").properties().forEach(d -> definizioni.add(d.getKey()));
		assertThat(definizioni).as("il connector accetta una sola chiave nella sicurezza").containsExactly("ApiKey");
		for (JsonNode requisito : specifica.path("security")) {
			List<String> nomi = new ArrayList<>();
			requisito.properties().forEach(n -> nomi.add(n.getKey()));
			assertThat(nomi).containsExactly("ApiKey");
		}
	}

	@Test
	void ilContrattoDichiaraChiHaApprovatoEIlCommento() {
		JsonNode proprieta = specifica.path("definitions").path("Contratto").path("properties");
		assertThat(proprieta.path("approvato_da").path("type").asString()).isEqualTo("string");
		assertThat(proprieta.path("approvato_da").path("format").asString()).isEqualTo("email");
		assertThat(proprieta.path("commento_approvazione").path("type").asString()).isEqualTo("string");
	}
}
