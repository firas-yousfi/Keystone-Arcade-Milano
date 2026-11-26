package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/**
 * L'aliquota IVA del singolo contratto (domanda 2) e la disdetta (domanda 11). Nello scenario C2026-0001 è firmato
 * su P1-A01 (14.840,00, acconto 4.452,00, saldo 10.388,00, niente pagato). Per la disdetta le date si spostano intorno
 * a oggi, così le prove valgono in qualunque giorno: la fiera apre fra 30 giorni, quindi il termine dei 90 giorni è
 * stato 60 giorni fa, e la firma 100 giorni fa.
 */
class GestioneContrattiTest extends ProvaGestione {

	private static final String CONTRATTI = "/web/gestione/contratti/";

	private static final LocalDate OGGI = LocalDate.now(ZoneId.of("Europe/Rome"));
	/** L'ultimo giorno in cui la disdetta trattiene solo l'acconto. */
	private static final LocalDate TERMINE = OGGI.minusDays(60);

	private SessioneWeb amministratore;

	@BeforeEach
	void entraLAmministratore() throws Exception {
		amministratore = entra(AMMINISTRATORE);
	}

	private void laFieraApreFra30Giorni() {
		fixture.esegui("UPDATE pulito.edizione SET primo_giorno = ?, ultimo_giorno = ? WHERE anno = 2026", OGGI.plusDays(30),
				OGGI.plusDays(32));
		fixture.esegui("UPDATE commerciale.contratto SET data_firma = ? WHERE id_contratto = 'C2026-0001'",
				OGGI.minusDays(100));
	}

	// ------------------------------------------------------------------ IVA

	@Test
	void lIvaDiSistemaEIl22_eSiCambiaSulSingoloContratto() throws Exception {
		JsonNode prima = contratto("C2026-0001");
		assertThat(prima.path("aliquota_iva").decimalValue()).isEqualByComparingTo("0.22");
		assertThat(prima.path("iva_eur").decimalValue()).isEqualByComparingTo("3264.80");
		assertThat(prima.path("totale_con_iva_eur").decimalValue()).isEqualByComparingTo("18104.80");

		JsonNode dopo = attesa(inviaPatch(amministratore, CONTRATTI + "C2026-0001/iva", "{\"aliquota_iva\":0}"), 200);
		assertThat(dopo.path("iva_eur").decimalValue()).isEqualByComparingTo("0");
		assertThat(contratto("C2026-0001").path("totale_con_iva_eur").decimalValue()).isEqualByComparingTo("14840.00");
		assertThat(contratto("C2026-0002").path("iva_eur").decimalValue()).as("gli altri non cambiano")
				.isEqualByComparingTo("8800.00");
		assertThat(contratto("C2026-0001").path("pagamenti").get(0).path("importo_previsto_eur").decimalValue())
				.as("i pagamenti restano sull'imponibile").isEqualByComparingTo("4452.00");

		attesa(inviaPatch(amministratore, CONTRATTI + "C2026-0001/iva", "{\"aliquota_iva\":null}"), 200);
		assertThat(contratto("C2026-0001").path("aliquota_iva").decimalValue()).isEqualByComparingTo("0.22");
	}

	@Test
	void ancheUnPreventivoAppenaCreatoPrendeLaSuaAliquota() throws Exception {
		String id = preventivoDiControllo("0.10").path("id_contratto").asString();
		attesa(inviaPatch(amministratore, CONTRATTI + id + "/iva", "{\"aliquota_iva\":0.10}"), 200);
		assertThat(contratto(id).path("iva_eur").decimalValue()).isEqualByComparingTo("3070.44");
	}

	@Test
	void aliquotaFuoriMisura422_contrattoInesistente404_annullato409() throws Exception {
		for (String corpo : new String[] { "{\"aliquota_iva\":22}", "{\"aliquota_iva\":-0.1}", "{\"aliquota_iva\":0.123456}" }) {
			assertThat(attesa(inviaPatch(amministratore, CONTRATTI + "C2026-0001/iva", corpo), 422).path("errore").asString())
					.isEqualTo("L'aliquota va scritta come frazione fra 0 e 1, con al massimo quattro decimali.");
		}
		attesa(inviaPatch(amministratore, CONTRATTI + "C2026-9999/iva", "{\"aliquota_iva\":0.1}"), 404);
		attesa(inviaPatch(amministratore, CONTRATTI + "C2026-0004/iva", "{\"aliquota_iva\":0.1}"), 409);
	}

	// ------------------------------------------------------------------ disdetta

	private JsonNode disdici(String idContratto, Object data, int stato) throws Exception {
		return attesa(inviaPost(amministratore, CONTRATTI + idContratto + "/disdetta",
				data == null ? "{}" : "{\"data\":\"" + data + "\"}"), stato);
	}

	private String paga(String idContratto, String tipo, LocalDate quando, int stato) throws Exception {
		return paga(idContratto, AMMINISTRATORE, "{\"tipo\":\"" + tipo + "\",\"pagato_il\":\"" + quando + "\"}", stato);
	}

	@Test
	void entroI90GiorniSiTrattieneSoloLAcconto_eLoStandTornaLibero() throws Exception {
		laFieraApreFra30Giorni();
		JsonNode esito = disdici("C2026-0001", TERMINE, 200);
		assertThat(esito.path("solo_acconto").asBoolean()).isTrue();
		assertThat(esito.path("dovuto_eur").decimalValue()).isEqualByComparingTo("4452.00");
		assertThat(esito.path("pagato_eur").decimalValue()).isEqualByComparingTo("0");
		assertThat(esito.path("da_incassare_eur").decimalValue()).isEqualByComparingTo("4452.00");
		assertThat(esito.path("da_rimborsare_eur").decimalValue()).isEqualByComparingTo("0");
		assertThat(contratto("C2026-0001").path("stato").asString()).isEqualTo("disdetto");
		assertThat(statoDelloStand("P1-A01")).isEqualTo("libero");
		creaPreventivo(COMMERCIALE, corpoPreventivo("P1-A01", "ESP002", "0"), 201);
		assertThat(albero(chiama("/api/contratti?edizione=2026&stato=disdetto", AMMINISTRATORE, 200))).hasSize(1);
	}

	@Test
	void dopoI90GiorniEDovutoTutto_eIlSaldoSiRegistra() throws Exception {
		laFieraApreFra30Giorni();
		JsonNode esito = disdici("C2026-0001", TERMINE.plusDays(1), 200);
		assertThat(esito.path("solo_acconto").asBoolean()).isFalse();
		assertThat(esito.path("dovuto_eur").decimalValue()).isEqualByComparingTo("14840.00");
		paga("C2026-0001", "saldo", OGGI, 201);
	}

	@Test
	void conLaDisdettaEntroITermini_lAccontoSiRegistra_ilSaldoNo() throws Exception {
		laFieraApreFra30Giorni();
		disdici("C2026-0001", TERMINE.minusDays(5), 200);
		paga("C2026-0001", "acconto", OGGI, 201);
		assertThat(errore(paga("C2026-0001", "saldo", OGGI, 409)))
				.isEqualTo("Contratto disdetto entro i termini: il saldo non è dovuto.");
	}

	@Test
	void quelloGiaPagatoInPiuVaRimborsato() throws Exception {
		laFieraApreFra30Giorni();
		fixture.esegui("UPDATE commerciale.pagamento SET pagato_il = ? WHERE id_contratto = 'C2026-0001'", OGGI.minusDays(80));
		JsonNode esito = disdici("C2026-0001", TERMINE.minusDays(5), 200);
		assertThat(esito.path("pagato_eur").decimalValue()).isEqualByComparingTo("14840.00");
		assertThat(esito.path("da_incassare_eur").decimalValue()).isEqualByComparingTo("0");
		assertThat(esito.path("da_rimborsare_eur").decimalValue()).isEqualByComparingTo("10388.00");
	}

	@Test
	void dopoLaDisdettaIlContrattoEsceDaiKpi() throws Exception {
		laFieraApreFra30Giorni();
		String prima = fixture.valore("SELECT coalesce(sum(stand_venduti), 0)::text FROM kpi.saturazione WHERE edizione = 2026",
				String.class);
		disdici("C2026-0001", TERMINE.minusDays(5), 200);
		assertThat(fixture.valore("SELECT coalesce(sum(stand_venduti), 0)::text FROM kpi.saturazione WHERE edizione = 2026",
				String.class)).isNotEqualTo(prima);
	}

	@Test
	void siDisdiceSoloUnContrattoFirmato_conUnaDataSensata() throws Exception {
		laFieraApreFra30Giorni();
		assertThat(disdici("C2026-0002", null, 409).path("errore").asString())
				.isEqualTo("Si può disdire solo un contratto firmato.");
		assertThat(disdici("C2026-0001", OGGI.minusDays(101), 422).path("errore").asString())
				.isEqualTo("La disdetta non può essere prima della firma.");
		assertThat(disdici("C2026-0001", OGGI.plusDays(1), 422).path("errore").asString())
				.isEqualTo("La data della disdetta non può essere futura.");
		disdici("C2026-0001", "ieri", 422);
		disdici("C2026-9999", null, 404);
		disdici("C2026-0001", TERMINE, 200);
		disdici("C2026-0001", null, 409);
	}

	@Test
	void unContrattoDellEdizioneGiaPassataNonSiDisdice() throws Exception {
		assertThat(disdici("C2025-0001", "2025-10-01", 409).path("errore").asString())
				.isEqualTo("L'edizione è già cominciata: la disdetta non si può più fare.");
	}
}
