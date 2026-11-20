package it.keystone.arcade.visite;

import java.time.LocalDate;
import java.util.Set;

import it.keystone.arcade.errori.ErroreApi;
import it.keystone.arcade.visite.EsitoVisita.Esito;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registra una visita a uno stand (M7 - T7). L'ora è quella del server. La chiamata arrivata resta sempre nel
 * grezzo; diventa una visita (pulito) solo se è valida; se è rifiutata, o il biglietto non c'è ancora, va in
 * quarantena con il motivo. Nessun dato personale: si salvano lo stand, il codice del biglietto e chi ha scansionato.
 */
@Service
public class ServizioVisite {

	static final String REGOLA_RIFIUTATA = "Q-API-01";
	static final String REGOLA_DA_VERIFICARE = "Q-API-02";

	private static final Set<String> CHI_SCANSIONA = Set.of("visitatore", "stand");
	private static final Set<String> ORIGINI = Set.of("reale", "simulatore");

	private final RepositoryVisite visite;

	ServizioVisite(RepositoryVisite visite) {
		this.visite = visite;
	}

	@Transactional
	public EsitoVisita registra(NuovaVisita corpo) {
		if (corpo == null || vuoto(corpo.codiceStand()) || vuoto(corpo.scansionatoDa())) {
			throw ErroreApi.datiNonValidi("Mancano i campi obbligatori: codice_stand e scansionato_da.");
		}
		if (!CHI_SCANSIONA.contains(corpo.scansionatoDa())) {
			throw ErroreApi.datiNonValidi("scansionato_da deve essere «visitatore» oppure «stand».");
		}
		if (corpo.origine() != null && !ORIGINI.contains(corpo.origine())) {
			throw ErroreApi.datiNonValidi("origine deve essere «reale» oppure «simulatore».");
		}
		if (!visite.standEsiste(corpo.codiceStand())) {
			throw ErroreApi.nonTrovato("Stand sconosciuto.");
		}
		String origine = corpo.origine() == null ? "reale" : corpo.origine();
		String biglietto = vuoto(corpo.codiceBiglietto()) ? null : corpo.codiceBiglietto();

		long id = visite.salvaNelGrezzo(corpo);
		LocalDate giorno = visite.giornoDi(id);
		String contenuto = String.join(",", corpo.codiceStand(), nz(corpo.codiceBiglietto()),
				nz(corpo.codiceGiorno()), corpo.scansionatoDa(), nz(corpo.origine()));

		if (origine.equals("simulatore") && biglietto != null) {
			return rifiuta(id, contenuto, "Rifiutata: le visite del simulatore sono anonime, senza codice del biglietto.");
		}
		if (origine.equals("reale") && biglietto == null) {
			return rifiuta(id, contenuto, "Rifiutata: manca il codice del biglietto.");
		}
		Integer edizione = visite.edizioneDi(giorno);
		if (edizione == null) {
			return rifiuta(id, contenuto, "Rifiutata: non c'è nessuna edizione della fiera.");
		}
		if (biglietto == null) {
			// Simulatore: una visita anonima, nessun biglietto da controllare.
			visite.salvaNelPulitoAnonima(id, edizione);
			return new EsitoVisita(Esito.REGISTRATA, null, null, null, null);
		}
		if (!visite.bigliettoEsiste(biglietto)) {
			// Decisione del 5/11: la biglietteria arriva a file a fine giornata, un biglietto venduto oggi può non
			// esserci ancora. La visita si accetta e si segna «da verificare» (non conta finché il biglietto non arriva).
			visite.mettiInQuarantena(id, REGOLA_DA_VERIFICARE,
					"Biglietto non ancora nel database: visita da verificare.",
					"Quando arriva il file della biglietteria, registrare la visita se il biglietto c'è.", contenuto);
			return new EsitoVisita(Esito.REGISTRATA, null, null, null, null);
		}
		if (!visite.bigliettoEntratoIl(biglietto, giorno)) {
			return rifiuta(id, contenuto, "Rifiutata: il biglietto non è entrato oggi.");
		}
		boolean nuova = visite.salvaNelPulito(id, edizione, biglietto, origine);
		Esito esito = nuova ? Esito.REGISTRATA : Esito.GIA_TIMBRATA;
		if (!corpo.scansionatoDa().equals("visitatore")) {
			return new EsitoVisita(esito, null, null, null, null);
		}
		int[] timbri = visite.timbri(biglietto, giorno);
		return new EsitoVisita(esito, null, timbri[0], timbri[1], timbri[2]);
	}

	private EsitoVisita rifiuta(long id, String contenuto, String motivo) {
		visite.mettiInQuarantena(id, REGOLA_RIFIUTATA, motivo.replaceFirst("^Rifiutata: ", ""),
				"Escludere la riga se la scansione è davvero sbagliata.", contenuto);
		return EsitoVisita.rifiutata(motivo);
	}

	private static boolean vuoto(String testo) {
		return testo == null || testo.isBlank();
	}

	private static String nz(String testo) {
		return testo == null ? "" : testo;
	}
}
