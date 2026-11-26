package it.keystone.arcade.preventivi;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import it.keystone.arcade.commerciale.CalcoloPreventivo;
import it.keystone.arcade.commerciale.CalcoloPreventivo.Esito;
import it.keystone.arcade.commerciale.CalcoloPreventivo.Riga;
import it.keystone.arcade.commerciale.CalcoloPreventivo.RigaRichiesta;
import it.keystone.arcade.commerciale.CalcoloPreventivo.StandDaVendere;
import it.keystone.arcade.commerciale.CalcoloPreventivo.Voce;
import it.keystone.arcade.contratti.Contratto;
import it.keystone.arcade.contratti.RepositoryContratti;
import it.keystone.arcade.errori.ErroreApi;
import it.keystone.arcade.preventivi.RepositoryPreventivi.ContrattoSulloStand;
import it.keystone.arcade.preventivi.RepositoryPreventivi.EspositoDelPreventivo;
import it.keystone.arcade.preventivi.RepositoryPreventivi.ParametriEdizione;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crea un preventivo intero, testata e righe, in una sola transazione: tutto o niente. Il server calcola ogni
 * importo ({@link CalcoloPreventivo}) dal database e controlla stand, sponsorizzazioni e sconto.
 *
 * <p>Gli errori hanno questo ordine: prima i dati della richiesta che si controllano da soli (campi mancanti,
 * sconto), poi quello che non esiste (404), poi le righe (422), poi lo stand (409), poi, a testata e righe scritte,
 * la disponibilità delle sponsorizzazioni (409). È proprio la transazione a tenere insieme le ultime due fasi: un
 * pacchetto esaurito trovato per ultimo annulla tutto quello che c'era già.
 *
 * <p>Un preventivo scaduto o una bozza non occupano lo stand ({@code RegoleContratto}) ma stanno ancora
 * nell'indice univoco del database: il preventivo nuovo li annulla nella stessa transazione.
 */
@Service
public class ServizioPreventivi {

	/** Per le date: il giorno di Milano, come per la firma. */
	private static final ZoneId MILANO = ZoneId.of("Europe/Rome");
	private static final DateTimeFormatter DATA_ITALIANA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private static final String SCONTO_OLTRE_IL_MASSIMO = "Sconto oltre il 20%: non ammesso.";
	private static final BigDecimal SCONTO_MASSIMO = new BigDecimal("0.20");

	private final RepositoryPreventivi preventivi;
	private final RepositoryContratti contratti;

	public ServizioPreventivi(RepositoryPreventivi preventivi, RepositoryContratti contratti) {
		this.preventivi = preventivi;
		this.contratti = contratti;
	}

	@Transactional
	public Contratto crea(NuovoPreventivo corpo) {
		// 1. Quello che si controlla da soli
		if (corpo.edizione() == null) {
			throw ErroreApi.datiNonValidi("Manca il campo obbligatorio: edizione.");
		}
		if (corpo.codiceStand() == null || corpo.codiceStand().isBlank()) {
			throw ErroreApi.datiNonValidi("Manca il campo obbligatorio: codice_stand.");
		}
		if (corpo.idEspositore() == null || corpo.idEspositore().isBlank()) {
			throw ErroreApi.datiNonValidi("Manca il campo obbligatorio: id_espositore.");
		}
		BigDecimal sconto = scontoValido(corpo.scontoPct());
		int anno = corpo.edizione();

		// Un preventivo alla volta: da qui fino alla fine della transazione nessun altro ne scrive.
		preventivi.mettiInFila();

		// 2. Quello che non esiste
		ParametriEdizione parametri = preventivi.parametri(anno).orElseThrow(() -> senzaListino(anno));
		Map<String, Voce> listino = preventivi.listino(anno);
		if (listino.isEmpty()) {
			throw senzaListino(anno);
		}
		StandDaVendere stand = preventivi.stand(corpo.codiceStand().strip(), anno).orElseThrow(ServizioPreventivi::standOEspositore);
		EspositoDelPreventivo espositore = preventivi.espositore(corpo.idEspositore().strip())
				.orElseThrow(ServizioPreventivi::standOEspositore);

		// 3. I calcoli del server, e le righe del client (422)
		List<RigaRichiesta> richieste = (corpo.righe() == null ? List.<NuovoPreventivo.RigaPreventivo>of() : corpo.righe())
				.stream().map(r -> new RigaRichiesta(r.codiceVoce(), r.quantita())).toList();
		Esito calcolo = CalcoloPreventivo.calcola(stand, listino, richieste, sconto, parametri.aliquotaIva());

		// 4. Lo stand: venduto o con un preventivo valido è un 409; il resto (scaduti, bozze) si annulla
		List<ContrattoSulloStand> sulloStand = preventivi.contrattiSulloStand(anno, stand.codice());
		if (sulloStand.stream().anyMatch(ContrattoSulloStand::occupa)) {
			throw ErroreApi.conflitto("Stand già venduto nell'edizione " + anno + ".");
		}
		// La prelazione (risposta del cliente del 26/11): fino alla scadenza lo stand è di chi lo aveva.
		preventivi.prelazioneDiAltri(anno, stand.codice(), espositore.idEspositore()).ifPresent(scadenza -> {
			throw ErroreApi.conflitto("Stand in prelazione fino al " + scadenza.format(DATA_ITALIANA)
					+ ": può riconfermarlo solo l'espositore dell'edizione precedente.");
		});
		sulloStand.forEach(c -> preventivi.annulla(c.idContratto()));

		// 5. Testata e righe
		int numero = preventivi.ultimoNumero(anno) + 1;
		if (numero > 9999) {
			throw new IllegalStateException("L'edizione " + anno + " ha finito i numeri di contratto (C" + anno + "-9999).");
		}
		String idContratto = "C%d-%04d".formatted(anno, numero);
		String stato = sconto.compareTo(parametri.sogliaScontoSenzaApprovazione()) > 0 ? "in approvazione" : "da firmare";
		boolean rinnovo = preventivi.haEspostoNell(anno - 1, espositore.idEspositore());
		OffsetDateTime creatoIl = preventivi.inserisciTestata(idContratto, anno, espositore.idEspositore(),
				espositore.partitaIva(), stand.codice(), calcolo.imponibileListinoEur(), sconto, calcolo.imponibileEur(),
				rinnovo, stato);
		for (Riga riga : calcolo.righe()) {
			preventivi.inserisciRiga(idContratto, riga);
			controllaLaDisponibilita(anno, riga, listino.get(riga.codiceVoce()));
		}

		LocalDate validoFinoAl = creatoIl.atZoneSameInstant(MILANO).toLocalDate().plusDays(parametri.validitaPreventivoGiorni());
		return contratti.trova(idContratto).orElseThrow()
				.conIvaEValidita(calcolo.ivaEur(), calcolo.totaleConIvaEur(), validoFinoAl);
	}

	/**
	 * Una sponsorizzazione ha un numero limitato di pacchetti per edizione. Si conta dopo aver scritto la riga: il
	 * conteggio comprende anche questo preventivo, e se supera la disponibilità la transazione si annulla.
	 */
	private void controllaLaDisponibilita(int anno, Riga riga, Voce voce) {
		if (voce == null || voce.disponibilita() == null) {
			return;
		}
		int occupati = preventivi.pacchettiOccupati(anno, riga.codiceVoce());
		if (occupati > voce.disponibilita()) {
			int giaVenduti = occupati - riga.quantita().intValue();
			throw ErroreApi.conflitto("Sponsorizzazione esaurita: " + riga.codiceVoce() + " disponibile "
					+ voce.disponibilita() + ", già venduto " + giaVenduti + ".");
		}
	}

	/** Lo sconto è una frazione da 0 a 0,20 con al massimo quattro decimali (come la colonna). Se manca vale 0. */
	private static BigDecimal scontoValido(BigDecimal sconto) {
		if (sconto == null) {
			return BigDecimal.ZERO;
		}
		if (sconto.signum() < 0) {
			throw ErroreApi.datiNonValidi("Sconto non valido.");
		}
		if (sconto.compareTo(SCONTO_MASSIMO) > 0) {
			throw ErroreApi.datiNonValidi(SCONTO_OLTRE_IL_MASSIMO);
		}
		if (sconto.stripTrailingZeros().scale() > 4) {
			throw ErroreApi.datiNonValidi("Sconto non valido.");
		}
		return sconto;
	}

	private static ErroreApi senzaListino(int anno) {
		return ErroreApi.nonTrovato("Non c'è un listino per l'edizione " + anno + ".");
	}

	private static ErroreApi standOEspositore() {
		return ErroreApi.nonTrovato("Stand o espositore non trovato.");
	}
}
