package it.keystone.arcade.commerciale;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import it.keystone.arcade.errori.ErroreApi;

/**
 * Il calcolo di un preventivo (M1 - T1, §3.2): lo fa sempre il server, dai prezzi del listino e dalla planimetria,
 * senza fidarsi di nessun totale che arriva dal client. Non tocca il database: riceve lo stand, il listino e le
 * righe richieste.
 *
 * <pre>
 * area             = mq × prezzo al m² del padiglione dello stand     (SPAZIO-P1, SPAZIO-P2, SPAZIO-P3)
 * maggiorazione    = area × percentuale della posizione del listino   (MAGG-ANGOLO, MAGG-PENISOLA, MAGG-ISOLA; in linea: nessuna)
 * extra e sponsor. = quantità × prezzo unitario                       (EX-…, SP-…)
 * totale a listino = area + maggiorazione + extra + sponsorizzazioni
 * imponibile       = totale a listino × (1 − sconto), al centesimo
 * IVA              = imponibile × aliquota, al centesimo (a parte: contratti e pagamenti restano sull'imponibile)
 * </pre>
 *
 * Il client manda solo extra e sponsorizzazioni: l'area e la maggiorazione le aggiunge il server dallo stand, e un
 * codice {@code SPAZIO-…} o {@code MAGG-…} mandato dal client non vale. Le percentuali e i prezzi vengono dal
 * listino che l'API ha letto dal database: nel codice non c'è nessuna cifra del listino.
 */
public final class CalcoloPreventivo {

	/** Una voce del listino dell'edizione, come sta in {@code commerciale.voce_listino}. */
	public record Voce(String codice, String voce, String categoria, BigDecimal prezzoUnitarioEur, BigDecimal percentuale,
			Integer disponibilita) {
	}

	/** Lo stand dalla planimetria: i metri quadri e la posizione decidono area e maggiorazione. */
	public record StandDaVendere(String codice, String padiglione, BigDecimal mq, String posizione) {
	}

	/** Una riga mandata dal client: solo codice e quantità. */
	public record RigaRichiesta(String codiceVoce, BigDecimal quantita) {
	}

	public record Riga(int riga, String codiceVoce, String descrizione, BigDecimal quantita, BigDecimal prezzoUnitarioEur,
			BigDecimal importoEur) {
	}

	public record Esito(List<Riga> righe, BigDecimal imponibileListinoEur, BigDecimal imponibileEur, BigDecimal ivaEur,
			BigDecimal totaleConIvaEur) {
	}

	private static final String CATEGORIA_EXTRA = "extra";
	private static final String CATEGORIA_SPONSORIZZAZIONE = "sponsorizzazione";
	private static final String PREFISSO_ALLACCIO = "EX-EL";

	private CalcoloPreventivo() {
	}

	/**
	 * @param sconto frazione tra 0 e 0,20 (il limite lo controlla chi chiama)
	 * @throws ErroreApi 422 se una riga non è valida
	 * @throws IllegalStateException se il listino non ha l'area o la maggiorazione dello stand: è un dato mancante,
	 *                               non un errore di chi chiama
	 */
	public static Esito calcola(StandDaVendere stand, Map<String, Voce> listino, List<RigaRichiesta> richieste,
			BigDecimal sconto, BigDecimal aliquotaIva) {
		List<RigaRichiesta> valide = controllaLeRighe(listino, richieste);

		List<Riga> righe = new ArrayList<>();
		Voce area = voceObbligatoria(listino, "SPAZIO-" + stand.padiglione());
		BigDecimal importoArea = soldi(stand.mq().multiply(area.prezzoUnitarioEur()));
		righe.add(new Riga(1, area.codice(), "Area espositiva " + stand.codice(), stand.mq(), area.prezzoUnitarioEur(),
				importoArea));
		if (!"linea".equals(stand.posizione())) {
			Voce maggiorazione = voceObbligatoria(listino, "MAGG-" + stand.posizione().toUpperCase(Locale.ROOT));
			BigDecimal importo = soldi(importoArea.multiply(maggiorazione.percentuale()));
			righe.add(new Riga(2, maggiorazione.codice(), maggiorazione.voce(), BigDecimal.ONE, importo, importo));
		}
		for (RigaRichiesta richiesta : valide) {
			Voce voce = listino.get(richiesta.codiceVoce());
			righe.add(new Riga(righe.size() + 1, voce.codice(), voce.voce(), richiesta.quantita(),
					voce.prezzoUnitarioEur(), soldi(richiesta.quantita().multiply(voce.prezzoUnitarioEur()))));
		}

		BigDecimal totaleListino = righe.stream().map(Riga::importoEur).reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal imponibile = soldi(totaleListino.multiply(BigDecimal.ONE.subtract(sconto)));
		BigDecimal iva = soldi(imponibile.multiply(aliquotaIva));
		return new Esito(List.copyOf(righe), totaleListino, imponibile, iva, imponibile.add(iva));
	}

	/**
	 * Le righe del client: solo extra e sponsorizzazioni del listino, ognuna una volta sola, con una quantità intera
	 * di almeno 1, e un solo allaccio elettrico. Restituisce le righe con la quantità senza decimali.
	 */
	private static List<RigaRichiesta> controllaLeRighe(Map<String, Voce> listino, List<RigaRichiesta> richieste) {
		List<RigaRichiesta> valide = new ArrayList<>();
		Set<String> viste = new HashSet<>();
		BigDecimal allacci = BigDecimal.ZERO;
		for (RigaRichiesta richiesta : richieste) {
			String codice = richiesta.codiceVoce();
			Voce voce = codice == null ? null : listino.get(codice);
			if (voce == null || !(CATEGORIA_EXTRA.equals(voce.categoria()) || CATEGORIA_SPONSORIZZAZIONE.equals(voce.categoria()))) {
				throw ErroreApi.datiNonValidi("Codice voce non valido: " + (codice == null ? "(vuoto)" : codice) + ".");
			}
			BigDecimal quantita = richiesta.quantita();
			if (quantita == null || quantita.signum() <= 0 || quantita.stripTrailingZeros().scale() > 0) {
				throw ErroreApi.datiNonValidi("Quantità non valida.");
			}
			if (!viste.add(codice)) {
				throw ErroreApi.datiNonValidi("Codice voce ripetuto: " + codice + ".");
			}
			if (codice.startsWith(PREFISSO_ALLACCIO)) {
				allacci = allacci.add(quantita);
				if (allacci.compareTo(BigDecimal.ONE) > 0) {
					throw ErroreApi.datiNonValidi("Un solo allaccio elettrico per preventivo.");
				}
			}
			valide.add(new RigaRichiesta(codice, quantita.setScale(0, RoundingMode.UNNECESSARY)));
		}
		return valide;
	}

	private static Voce voceObbligatoria(Map<String, Voce> listino, String codice) {
		Voce voce = listino.get(codice);
		if (voce == null) {
			throw new IllegalStateException("Il listino non ha la voce " + codice + ": il preventivo non si può calcolare.");
		}
		return voce;
	}

	/** Gli importi in euro hanno sempre due decimali, arrotondati a metà verso l'alto. */
	private static BigDecimal soldi(BigDecimal importo) {
		return importo.setScale(2, RoundingMode.HALF_UP);
	}
}
