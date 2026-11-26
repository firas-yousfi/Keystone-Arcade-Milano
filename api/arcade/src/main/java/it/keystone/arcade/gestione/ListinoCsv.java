package it.keystone.arcade.gestione;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import it.keystone.arcade.errori.ErroreApi;

/**
 * Il listino in CSV, con le colonne del foglio {@code Listino_2026} del cliente: si scarica da qui, si corregge in
 * Excel e si ricarica. Le voci a percentuale (maggiorazioni e condizioni) hanno la frazione nella colonna del prezzo,
 * come nel foglio. Si scrive con {@code ;}, virgola decimale e BOM, che Excel in italiano apre bene; in lettura si
 * accettano anche la {@code ,} come separatore, il punto decimale, UTF-8 e Windows-1252.
 */
final class ListinoCsv {

	static final List<String> COLONNE = List.of("codice", "voce", "unita", "prezzo_unitario_eur", "disponibilita", "note");

	/** Senza queste voci l'app non calcola un preventivo o una scadenza di acconto. */
	private static final List<String> OBBLIGATORIE = List.of("SPAZIO-P1", "SPAZIO-P2", "SPAZIO-P3", "MAGG-ANGOLO",
			"MAGG-PENISOLA", "MAGG-ISOLA", "COND-ACCONTO");

	private static final Pattern CODICE = Pattern.compile("(SPAZIO|MAGG|EX|SP|COND)-[A-Z0-9]+");
	/** «1.200» o «12.000,50» scritti con il punto delle migliaia; «0.125» invece è un decimale. */
	private static final Pattern MIGLIAIA = Pattern.compile("[1-9]\\d{0,2}(\\.\\d{3})+");
	private static final BigDecimal PREZZO_MASSIMO = new BigDecimal("9999999999.99");

	/** Una voce del listino. {@code prezzo} e {@code percentuale} si escludono; entrambi vuoti solo per una condizione. */
	record Voce(String codice, String voce, String unita, BigDecimal prezzo, BigDecimal percentuale,
			Integer disponibilita, String note, String categoria) {
	}

	private ListinoCsv() {
	}

	static List<Voce> leggi(byte[] contenuto) {
		List<List<String>> righe = righe(testo(contenuto));
		if (righe.isEmpty() || !intestazioneGiusta(righe.getFirst())) {
			throw ErroreApi.datiNonValidi("La prima riga deve essere: " + String.join(";", COLONNE));
		}
		List<Voce> voci = new ArrayList<>();
		Set<String> codici = new HashSet<>();
		for (int i = 1; i < righe.size(); i++) {
			List<String> celle = righe.get(i);
			if (celle.stream().allMatch(String::isBlank)) {
				continue;
			}
			Voce voce = voce(celle, i + 1);
			if (!codici.add(voce.codice())) {
				throw errore(i + 1, "il codice «" + voce.codice() + "» è ripetuto.");
			}
			voci.add(voce);
		}
		for (String codice : OBBLIGATORIE) {
			if (!codici.contains(codice)) {
				throw ErroreApi.datiNonValidi("Manca la voce obbligatoria " + codice + ".");
			}
		}
		return voci;
	}

	static byte[] scrivi(List<Voce> voci) {
		StringBuilder testo = new StringBuilder("﻿").append(String.join(";", COLONNE)).append("\r\n");
		for (Voce v : voci) {
			String prezzo = v.prezzo() != null ? v.prezzo().setScale(2).toPlainString()
					: v.percentuale() != null ? v.percentuale().stripTrailingZeros().toPlainString() : "";
			testo.append(String.join(";", cella(v.codice()), cella(v.voce()), cella(v.unita()), prezzo.replace('.', ','),
					v.disponibilita() == null ? "" : v.disponibilita().toString(), cella(v.note()))).append("\r\n");
		}
		return testo.toString().getBytes(StandardCharsets.UTF_8);
	}

	private static String cella(String valore) {
		if (valore == null) {
			return "";
		}
		boolean daVirgolettare = valore.chars().anyMatch(c -> c == ';' || c == '"' || c == '\n' || c == '\r');
		return daVirgolettare ? '"' + valore.replace("\"", "\"\"") + '"' : valore;
	}

	/** UTF-8 se il file lo è, altrimenti Windows-1252: sono i due formati con cui Excel salva un CSV. */
	private static String testo(byte[] contenuto) {
		String testo;
		try {
			testo = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
					.onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(contenuto)).toString();
		} catch (CharacterCodingException nonUtf8) {
			testo = new String(contenuto, Charset.forName("windows-1252"));
		}
		return testo.startsWith("﻿") ? testo.substring(1) : testo;
	}

	/** Le righe con le loro celle, con le virgolette di un CSV (anche con il separatore o un a capo dentro). */
	private static List<List<String>> righe(String testo) {
		int fine = testo.indexOf('\n');
		String prima = fine < 0 ? testo : testo.substring(0, fine);
		char separatore = prima.indexOf(';') >= 0 ? ';' : ',';
		List<List<String>> righe = new ArrayList<>();
		List<String> riga = new ArrayList<>();
		StringBuilder cella = new StringBuilder();
		boolean virgolette = false;
		for (int i = 0; i < testo.length(); i++) {
			char c = testo.charAt(i);
			if (virgolette) {
				if (c != '"') {
					cella.append(c);
				} else if (i + 1 < testo.length() && testo.charAt(i + 1) == '"') {
					cella.append('"');
					i++;
				} else {
					virgolette = false;
				}
			} else if (c == '"' && cella.isEmpty()) {
				virgolette = true;
			} else if (c == separatore) {
				riga.add(cella.toString());
				cella.setLength(0);
			} else if (c == '\n') {
				riga.add(cella.toString());
				cella.setLength(0);
				righe.add(riga);
				riga = new ArrayList<>();
			} else if (c != '\r') {
				cella.append(c);
			}
		}
		if (!cella.isEmpty() || !riga.isEmpty()) {
			riga.add(cella.toString());
			righe.add(riga);
		}
		return righe;
	}

	private static boolean intestazioneGiusta(List<String> celle) {
		return celle.stream().map(c -> c.strip().toLowerCase()).toList().equals(COLONNE);
	}

	private static Voce voce(List<String> celle, int numero) {
		if (celle.size() != COLONNE.size()) {
			throw errore(numero, "servono " + COLONNE.size() + " colonne, ce ne sono " + celle.size() + ".");
		}
		List<String> c = celle.stream().map(String::strip).toList();
		String codice = c.get(0);
		if (!CODICE.matcher(codice).matches()) {
			throw errore(numero, "il codice «" + codice + "» non si riconosce (SPAZIO-, MAGG-, EX-, SP-, COND-).");
		}
		String categoria = switch (codice.substring(0, codice.indexOf('-'))) {
			case "SPAZIO" -> "area";
			case "MAGG" -> "maggiorazione";
			case "EX" -> "extra";
			case "SP" -> "sponsorizzazione";
			default -> "condizione";
		};
		if (c.get(1).isEmpty()) {
			throw errore(numero, "manca la voce.");
		}
		// Un testo che comincia così Excel lo legge come formula a chi scarica il file.
		for (String testo : List.of(c.get(1), c.get(2), c.get(5))) {
			if (!testo.isEmpty() && "=+@".indexOf(testo.charAt(0)) >= 0) {
				throw errore(numero, "un testo non può cominciare con =, + o @.");
			}
		}
		boolean aPercentuale = categoria.equals("maggiorazione") || categoria.equals("condizione");
		BigDecimal numeroLetto = c.get(3).isEmpty() ? null : numeroDi(c.get(3), numero);
		BigDecimal prezzo = null;
		BigDecimal percentuale = null;
		if (aPercentuale) {
			if (numeroLetto == null && (categoria.equals("maggiorazione") || codice.equals("COND-ACCONTO"))) {
				throw errore(numero, "manca la percentuale.");
			}
			if (numeroLetto != null && (numeroLetto.compareTo(BigDecimal.ONE) > 0
					|| numeroLetto.stripTrailingZeros().scale() > 4)) {
				throw errore(numero, "la percentuale va scritta come frazione fra 0 e 1 (0,10 vuol dire 10%).");
			}
			percentuale = numeroLetto;
		} else {
			if (numeroLetto == null) {
				throw errore(numero, "manca il prezzo.");
			}
			if (numeroLetto.stripTrailingZeros().scale() > 2 || numeroLetto.compareTo(PREZZO_MASSIMO) > 0) {
				throw errore(numero, "il prezzo «" + c.get(3) + "» ha più di due decimali o è troppo grande.");
			}
			prezzo = numeroLetto;
		}
		return new Voce(codice, c.get(1), vuotoSeNiente(c.get(2)), prezzo, percentuale,
				disponibilita(c.get(4), categoria, numero), vuotoSeNiente(c.get(5)), categoria);
	}

	private static BigDecimal numeroDi(String testo, int numero) {
		String pulito = testo.replace("€", "").replace(" ", "").replace(" ", "");
		if (pulito.indexOf(',') >= 0) {
			pulito = pulito.replace(".", "").replace(',', '.');
		} else if (MIGLIAIA.matcher(pulito).matches()) {
			pulito = pulito.replace(".", "");
		}
		if (!pulito.matches("\\d+(\\.\\d+)?")) {
			throw errore(numero, "il prezzo «" + testo + "» non è un numero.");
		}
		return new BigDecimal(pulito);
	}

	private static Integer disponibilita(String testo, String categoria, int numero) {
		if (testo.isEmpty()) {
			return null;
		}
		if (!categoria.equals("sponsorizzazione")) {
			throw errore(numero, "la disponibilità vale solo per le sponsorizzazioni (SP-).");
		}
		if (!testo.matches("[1-9]\\d{0,5}")) {
			throw errore(numero, "la disponibilità «" + testo + "» non è un numero intero maggiore di zero.");
		}
		return Integer.valueOf(testo);
	}

	private static String vuotoSeNiente(String testo) {
		return testo.isEmpty() ? null : testo;
	}

	private static ErroreApi errore(int numero, String cosa) {
		return ErroreApi.datiNonValidi("Riga " + numero + ": " + cosa);
	}
}
