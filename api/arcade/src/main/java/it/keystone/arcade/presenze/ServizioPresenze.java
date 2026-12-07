package it.keystone.arcade.presenze;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import it.keystone.arcade.ProprietaArcade;
import it.keystone.arcade.errori.ErroreApi;
import it.keystone.arcade.presenze.Andamento.NomePadiglione;
import it.keystone.arcade.presenze.Andamento.Punto;
import it.keystone.arcade.presenze.Presenze.PerPadiglione;
import it.keystone.arcade.presenze.Presenze.Picco;
import it.keystone.arcade.presenze.Presenze.PiccoPersoneOra;
import it.keystone.arcade.presenze.RepositoryPresenze.Adesso;
import it.keystone.arcade.presenze.RepositoryPresenze.Padiglione;
import it.keystone.arcade.presenze.RepositoryPresenze.Stima;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Le presenze stimate di un giorno (M7 - T4). Qui non si calcola nessuna stima: la fa la vista, con la permanenza e la
 * chiusura di {@code kpi.parametro}. Qui si sceglie l'istante da mostrare e si confronta con capienza e soglia.
 */
@Service
class ServizioPresenze {

	private static final ZoneId MILANO = ZoneId.of("Europe/Rome");
	private static final String REALE = "reale";
	private static final String SIMULATORE = "simulatore";
	private static final Set<String> ORIGINI = Set.of(REALE, SIMULATORE);

	private final RepositoryPresenze presenze;
	private final boolean capienzeProvvisorie;

	ServizioPresenze(RepositoryPresenze presenze, ProprietaArcade proprieta) {
		this.presenze = presenze;
		this.capienzeProvvisorie = proprieta.capienzeProvvisorie();
	}

	/**
	 * Le stime di un giorno e l'istante a cui si riferiscono: {@code inCorso} è vero per oggi e per il simulatore, dove
	 * dopo quell'istante non è ancora successo niente.
	 */
	private record Giornata(LocalDate giorno, String origine, List<Stima> stime, TreeMap<Instant, Integer> totali,
			Instant picco, Instant daMostrare, boolean inCorso) {
	}

	private Giornata giornata(String giornoTesto, String origineTesto) {
		LocalDate giorno = giorno(giornoTesto);
		String origine = origineTesto == null || origineTesto.isBlank() ? REALE : origineTesto;
		if (!ORIGINI.contains(origine)) {
			throw ErroreApi.datiNonValidi("Origine non valida: reale o simulatore.");
		}
		List<Stima> stime = presenze.stime(giorno, origine);
		if (stime.isEmpty()) {
			throw ErroreApi.nonTrovato("Nessun dato per il giorno richiesto.");
		}
		TreeMap<Instant, Integer> totali = new TreeMap<>();
		stime.forEach(s -> totali.merge(s.istante(), s.presenze(), Integer::sum));
		Instant istantePicco = istanteDelPicco(totali);

		Adesso adesso = presenze.adesso();
		Instant daMostrare;
		if (origine.equals(SIMULATORE)) {
			daMostrare = primoNonPrimaDi(totali, presenze.ultimaLettura(giorno, origine));
		} else if (giorno.equals(adesso.giorno())) {
			daMostrare = primoNonPrimaDi(totali, adesso.istante());
		} else {
			daMostrare = istantePicco;
		}
		boolean inCorso = origine.equals(SIMULATORE) || giorno.equals(adesso.giorno());
		return new Giornata(giorno, origine, stime, totali, istantePicco, daMostrare, inCorso);
	}

	/** Le letture sono più d'una: si leggono tutte sulla stessa fotografia, mentre i varchi scrivono. */
	@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
	public Presenze leggi(String giornoTesto, String origineTesto) {
		Giornata g = giornata(giornoTesto, origineTesto);
		BigDecimal soglia = soglia(g);
		List<PerPadiglione> perPadiglione = padiglioniAllIstanteMostrato(g, soglia);
		PiccoPersoneOra oraDiPunta = presenze.oraDiPunta(g.giorno(), g.origine())
				.map(o -> new PiccoPersoneOra(oraDiMilano(o.inizio()), o.persone())).orElse(null);

		return new Presenze(g.giorno().toString(), g.origine(), ore(presenze.permanenzaMinuti()), perPadiglione,
				capienzeProvvisorie, soglia, new Picco(oraDiMilano(g.picco()), g.totali().get(g.picco())), oraDiPunta);
	}

	/**
	 * Il livello di affollamento di ogni padiglione (M9 - T22), dagli stessi dati e dallo stesso istante di
	 * {@link #leggi}: nessuna query nuova. Senza {@code giorno} vale oggi, a Milano, secondo l'orologio del database.
	 */
	@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
	public Affollamento affollamento(String giornoTesto, String origineTesto) {
		String giorno = giornoTesto == null || giornoTesto.isBlank() ? presenze.adesso().giorno().toString()
				: giornoTesto;
		Giornata g = giornata(giorno, origineTesto);
		Map<String, String> nomi = presenze.nomiPadiglioni().stream()
				.collect(Collectors.toMap(NomePadiglione::padiglione, NomePadiglione::nome));
		List<Affollamento.Livello> livelli = padiglioniAllIstanteMostrato(g, soglia(g)).stream()
				.map(p -> new Affollamento.Livello(p.padiglione(), nomi.get(p.padiglione()), LivelloAffollamento.di(p)))
				.toList();
		return new Affollamento(g.giorno().toString(), oraDiMilano(g.daMostrare()), g.origine(), livelli);
	}

	/** La soglia di avviso dell'edizione a cui appartiene il giorno. */
	private BigDecimal soglia(Giornata g) {
		return presenze.soglia(g.stime().getFirst().edizione());
	}

	/** Tutti i padiglioni, con le presenze all'istante da mostrare e il confronto con capienza e soglia. */
	private List<PerPadiglione> padiglioniAllIstanteMostrato(Giornata g, BigDecimal soglia) {
		Map<String, Integer> presenti = g.stime().stream().filter(s -> s.istante().equals(g.daMostrare()))
				.collect(Collectors.toMap(Stima::padiglione, Stima::presenze));
		return presenze.padiglioni().stream()
				.map(p -> perPadiglione(p, presenti.getOrDefault(p.codice(), 0), soglia)).toList();
	}

	/** La curva della giornata (M7 - T6). In corso o simulata, si ferma all'istante mostrato. */
	@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
	public Andamento andamento(String giornoTesto, String origineTesto) {
		Giornata g = giornata(giornoTesto, origineTesto);
		List<NomePadiglione> padiglioni = presenze.nomiPadiglioni();
		Map<Instant, Map<String, Integer>> perIstante = g.stime().stream().collect(
				Collectors.groupingBy(Stima::istante, Collectors.toMap(Stima::padiglione, Stima::presenze)));
		List<Punto> punti = g.totali().entrySet().stream()
				.filter(t -> !g.inCorso() || !t.getKey().isAfter(g.daMostrare()))
				.map(t -> {
					// Tutti i padiglioni in ogni punto, anche quelli senza letture: zero.
					Map<String, Integer> presenti = new LinkedHashMap<>();
					padiglioni.forEach(p -> presenti.put(p.padiglione(),
							perIstante.get(t.getKey()).getOrDefault(p.padiglione(), 0)));
					return new Punto(oraDiMilano(t.getKey()), t.getValue(), presenti);
				}).toList();
		return new Andamento(g.giorno().toString(), g.origine(), oraDiMilano(g.daMostrare()), presenze.chiusura(),
				padiglioni, punti);
	}

	/** L'istante con più presenze in tutta la fiera; a parità, il primo (come {@code kpi.picco_presenza}). */
	static Instant istanteDelPicco(TreeMap<Instant, Integer> totali) {
		Instant picco = totali.firstKey();
		for (Map.Entry<Instant, Integer> t : totali.entrySet()) {
			if (t.getValue() > totali.get(picco)) {
				picco = t.getKey();
			}
		}
		return picco;
	}

	/**
	 * Il primo istante della griglia non prima di questo momento (la vista porta ogni lettura ai 5 minuti che seguono,
	 * quindi è il primo che le conta tutte); dopo la chiusura l'ultimo, che vale zero.
	 */
	static Instant primoNonPrimaDi(TreeMap<Instant, Integer> totali, Instant momento) {
		Instant istante = totali.ceilingKey(momento);
		return istante == null ? totali.lastKey() : istante;
	}

	static PerPadiglione perPadiglione(Padiglione padiglione, int presenti, BigDecimal soglia) {
		Integer capienza = padiglione.capienza();
		if (capienza == null || capienza <= 0) {
			return new PerPadiglione(padiglione.codice(), presenti, null, null, null);
		}
		BigDecimal persone = BigDecimal.valueOf(presenti);
		BigDecimal percentuale = persone.divide(BigDecimal.valueOf(capienza), 4, RoundingMode.HALF_UP);
		// Il confronto si fa sulle persone, non sulla percentuale arrotondata: raggiunta vuol dire superata.
		boolean superata = persone.compareTo(soglia.multiply(BigDecimal.valueOf(capienza))) >= 0;
		return new PerPadiglione(padiglione.codice(), presenti, capienza, percentuale, superata);
	}

	private static LocalDate giorno(String testo) {
		try {
			LocalDate giorno = testo == null ? null : LocalDate.parse(testo);
			if (giorno != null && giorno.getYear() >= 2000 && giorno.getYear() < 9999) {
				return giorno;
			}
		} catch (DateTimeException errore) {
			// Sotto: lo stesso messaggio di un giorno che manca.
		}
		throw ErroreApi.datiNonValidi("Giorno non valido.");
	}

	private static BigDecimal ore(int minuti) {
		return BigDecimal.valueOf(minuti).divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP).stripTrailingZeros();
	}

	private static String oraDiMilano(Instant istante) {
		return DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(istante.atZone(MILANO).toOffsetDateTime());
	}
}
