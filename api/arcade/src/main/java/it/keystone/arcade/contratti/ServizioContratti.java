package it.keystone.arcade.contratti;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import it.keystone.arcade.commerciale.RegolePagamenti;
import it.keystone.arcade.commerciale.RegolePagamenti.Importi;
import it.keystone.arcade.commerciale.RegolePagamenti.Scadenze;
import it.keystone.arcade.contratti.Contratto.EsitoPagamento;
import it.keystone.arcade.contratti.Contratto.Pagamento;
import it.keystone.arcade.contratti.RepositoryContratti.DatiContratto;
import it.keystone.arcade.errori.ErroreApi;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Le regole di approvazione, firma e pagamento di un contratto. Ogni scrittura è una transazione: se qualcosa non va
 * non resta niente a metà (per esempio una firma senza le sue scadenze).
 *
 * <p>Gli errori hanno sempre lo stesso ordine: prima il contratto non c'è (404), poi i dati della richiesta non
 * sono validi (422), poi la richiesta contrasta con lo stato del contratto (409).
 */
@Service
public class ServizioContratti {

	static final String PREVENTIVO_SCADUTO = "Preventivo scaduto";

	private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+");

	private final RepositoryContratti contratti;

	public ServizioContratti(RepositoryContratti contratti) {
		this.contratti = contratti;
	}

	public List<Contratto> elenca(Integer edizione, String stato, String idEspositore, String codiceStand,
			String idContratto) {
		List<Contratto> elenco = contratti.elenca(edizione, stato, idEspositore, codiceStand, idContratto);
		if (idContratto != null && elenco.isEmpty()) {
			throw ErroreApi.nonTrovato("Contratto non trovato.");
		}
		return elenco;
	}

	/**
	 * L'esito dell'approvazione di uno sconto oltre la soglia. Approvato: il preventivo passa a {@code da firmare}.
	 * Rifiutato: si annulla, lo stand torna libero e l'app riapre il preventivo come bozza e ne crea uno nuovo
	 * (decisione di Firas, 10/11/2026: la specifica non ha lo stato {@code bozza}). Il commento è obbligatorio
	 * sempre (decisione del 6/11).
	 *
	 * @param emailUtente chi chiama: è l'approvatore se il corpo non dice un altro indirizzo
	 */
	@Transactional
	public Contratto approva(String idContratto, EsitoApprovazione corpo, String emailUtente) {
		DatiContratto dati = contratti.leggiPerAggiornare(idContratto).orElseThrow(ServizioContratti::nonTrovato);

		boolean approvato = "approvato".equals(corpo.esito());
		if (!approvato && !"rifiutato".equals(corpo.esito())) {
			throw ErroreApi.datiNonValidi("Esito non valido: approvato o rifiutato.");
		}
		if (corpo.commento() == null || corpo.commento().isBlank()) {
			throw ErroreApi.datiNonValidi("Il commento è obbligatorio.");
		}
		if (corpo.approvatoDa() != null && !EMAIL.matcher(corpo.approvatoDa()).matches()) {
			throw ErroreApi.datiNonValidi("Indirizzo dell'approvatore non valido.");
		}

		if (!"in approvazione".equals(dati.stato())) {
			throw ErroreApi.conflitto("Il preventivo non è in approvazione.");
		}
		if (dati.scaduto()) {
			throw ErroreApi.conflitto(PREVENTIVO_SCADUTO);
		}

		String approvatoDa = corpo.approvatoDa() != null ? corpo.approvatoDa().strip() : emailUtente;
		contratti.registraApprovazione(idContratto, approvato ? "da firmare" : "annullato", approvatoDa,
				corpo.commento().strip());
		return contratti.trova(idContratto).orElseThrow();
	}

	/**
	 * La firma: la data (oggi se non c'è), chi ha chiuso la vendita e le scadenze di acconto e saldo. Si firma solo un
	 * preventivo {@code da firmare} ancora valido e non dopo la data limite delle vendite dell'edizione.
	 *
	 * @param dataFirma    la data scritta dal client, o {@code null} per oggi
	 * @param emailChiusore l'utente che chiude la vendita
	 */
	@Transactional
	public Contratto firma(String idContratto, String dataFirma, String emailChiusore) {
		DatiContratto dati = contratti.leggiPerAggiornare(idContratto).orElseThrow(ServizioContratti::nonTrovato);

		LocalDate data = dataFirma == null ? contratti.oggi()
				: leggiLaData(dataFirma, "Data di firma non valida.");

		switch (dati.stato()) {
			case "firmato" -> throw ErroreApi.conflitto("Contratto già firmato.");
			case "annullato" -> throw ErroreApi.conflitto("Il contratto è annullato: non si può firmare.");
			case "bozza" -> throw ErroreApi.conflitto("Il preventivo è una bozza: non si può firmare.");
			case "disdetto" -> throw ErroreApi.conflitto("Il contratto è disdetto: non si può firmare.");
			default -> {
			}
		}
		if (dati.scaduto()) {
			throw ErroreApi.conflitto(PREVENTIVO_SCADUTO);
		}
		if ("in approvazione".equals(dati.stato())) {
			throw ErroreApi.conflitto("Il preventivo è in approvazione: non si può firmare.");
		}
		// La data limite è un parametro dell'edizione (risposta C8 del 5/11): se manca non ci sono limiti.
		if (dati.dataLimiteVendite() != null && data.isAfter(dati.dataLimiteVendite())) {
			throw ErroreApi.conflitto("Vendite chiuse: la data limite è passata.");
		}

		Scadenze scadenze = RegolePagamenti.scadenze(data, dati.primoGiorno());
		Importi importi = RegolePagamenti.importi(dati.imponibileEur(), contratti.percentualeAcconto(dati.edizione()));
		contratti.registraFirma(idContratto, data, emailChiusore);
		contratti.scriviLeScadenze(idContratto, scadenze, importi);
		return contratti.trova(idContratto).orElseThrow();
	}

	/**
	 * Registra la data in cui l'acconto o il saldo è stato pagato. Si registrano solo le date: l'importo pagato è
	 * facoltativo. Un pagamento dopo la scadenza si registra comunque e risulta in ritardo.
	 */
	@Transactional
	public EsitoPagamento registraPagamento(String idContratto, NuovoPagamento corpo) {
		DatiContratto dati = contratti.leggiPerAggiornare(idContratto).orElseThrow(ServizioContratti::nonTrovato);

		String tipo = corpo.tipo();
		if (!"acconto".equals(tipo) && !"saldo".equals(tipo)) {
			throw ErroreApi.datiNonValidi("Tipo di pagamento non valido: acconto o saldo.");
		}
		if (corpo.pagatoIl() == null || corpo.pagatoIl().isBlank()) {
			throw ErroreApi.datiNonValidi("Manca la data di pagamento.");
		}
		LocalDate pagatoIl = leggiLaData(corpo.pagatoIl(), "Data di pagamento non valida.");
		if (corpo.importoEur() != null
				&& (corpo.importoEur().signum() < 0 || corpo.importoEur().stripTrailingZeros().scale() > 2)) {
			throw ErroreApi.datiNonValidi("Importo non valido.");
		}

		// Dopo la disdetta si registra ancora quello che è dovuto: l'acconto sempre, il saldo solo se è dovuto tutto.
		boolean disdetto = "disdetto".equals(dati.stato());
		if (!"firmato".equals(dati.stato()) && !disdetto) {
			throw ErroreApi.conflitto("Il contratto non è firmato.");
		}
		if (disdetto && "saldo".equals(tipo) && dati.dovutoDisdettaEur().compareTo(dati.imponibileEur()) < 0) {
			throw ErroreApi.conflitto("Contratto disdetto entro i termini: il saldo non è dovuto.");
		}
		Optional<Boolean> giaPagato = contratti.pagamentoGiaRegistrato(idContratto, tipo);
		if (giaPagato.isEmpty()) {
			throw ErroreApi.conflitto("Il contratto non ha le scadenze dei pagamenti.");
		}
		if (giaPagato.get()) {
			throw ErroreApi.conflitto("Il pagamento di questo tipo è già registrato.");
		}

		BigDecimal importo = corpo.importoEur();
		contratti.registraPagamento(idContratto, tipo, pagatoIl, importo);
		Contratto contratto = contratti.trova(idContratto).orElseThrow();
		Pagamento pagamento = contratto.pagamenti().stream().filter(p -> tipo.equals(p.tipo())).findFirst().orElseThrow();
		return new EsitoPagamento(pagamento, contratto);
	}

	private static LocalDate leggiLaData(String testo, String messaggio) {
		try {
			return LocalDate.parse(testo.strip());
		} catch (DateTimeParseException e) {
			throw ErroreApi.datiNonValidi(messaggio);
		}
	}

	private static ErroreApi nonTrovato() {
		return ErroreApi.nonTrovato("Contratto non trovato.");
	}
}
