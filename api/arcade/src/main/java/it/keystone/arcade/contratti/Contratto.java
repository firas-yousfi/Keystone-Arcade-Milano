package it.keystone.arcade.contratti;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Un contratto o un preventivo, come la definizione {@code Contratto} della specifica 1.2.0. Un preventivo è un
 * contratto in uno stato. I campi vuoti non compaiono nel JSON (la specifica non li dichiara nulli).
 *
 * <p>{@code stato} è quello della specifica: {@code acconto pagato} e {@code saldato} non si salvano, si ricavano
 * dalle date dei pagamenti; {@code bozza} esiste solo nell'app e l'API non la mostra.
 *
 * <p>{@code aliquotaIva}, {@code ivaEur} e {@code totaleConIvaEur} (1.3.0) usano l'aliquota del contratto o, se non
 * ne ha una sua, quella dell'edizione: contratti e pagamenti restano sull'imponibile. {@code disdettoIl} e
 * {@code dovutoDisdettaEur} ci sono solo nello stato {@code disdetto}. {@code validoFinoAl} c'è in ogni preventivo non firmato (anche scaduto) e
 * {@code approvatoDa} e {@code commentoApprovazione} in ogni contratto passato dall'approvazione (1.2.0).
 */
public record Contratto(String idContratto, int edizione, String stato, String codiceStand, String idEspositore,
		EspositoreDelContratto espositore, BigDecimal scontoPct, BigDecimal imponibileListinoEur,
		BigDecimal imponibileEur, BigDecimal aliquotaIva, BigDecimal ivaEur, BigDecimal totaleConIvaEur,
		LocalDate validoFinoAl, LocalDate dataFirma, String chiusore, String approvatoDa, String commentoApprovazione,
		boolean rinnovo, LocalDate disdettoIl, BigDecimal dovutoDisdettaEur, List<RigaDelContratto> righe,
		List<Pagamento> pagamenti) {

	/** Lo stesso contratto con i campi che mostra solo un preventivo appena creato. */
	public Contratto conIvaEValidita(BigDecimal iva, BigDecimal totaleConIva, LocalDate validoFino) {
		return new Contratto(idContratto, edizione, stato, codiceStand, idEspositore, espositore, scontoPct,
				imponibileListinoEur, imponibileEur, aliquotaIva, iva, totaleConIva, validoFino, dataFirma, chiusore,
				approvatoDa, commentoApprovazione, rinnovo, disdettoIl, dovutoDisdettaEur, righe, pagamenti);
	}

	/** L'espositore con l'indirizzo del referente, che serve ai flussi di M5 e non si mostra nell'app. */
	public record EspositoreDelContratto(String idEspositore, String ragioneSociale, String emailReferente) {
	}

	/**
	 * Una riga. {@code quantita} è un intero per la specifica: i metri quadri degli stand sono sempre interi nei dati
	 * ({@link #quantitaIntera}).
	 */
	public record RigaDelContratto(int riga, String codiceVoce, String descrizione, Number quantita,
			BigDecimal prezzoUnitarioEur, BigDecimal importoEur) {
	}

	/**
	 * Acconto o saldo. {@code inRitardo} non è uno stato: è vero quando la scadenza è passata e manca la data di
	 * pagamento (da sollecitare), oppure quando il pagamento è arrivato dopo la scadenza. {@code giorniDiRitardo}
	 * conta i giorni (fino a oggi se non è pagato) e c'è solo se in ritardo.
	 */
	public record Pagamento(String tipo, LocalDate scadenza, LocalDate pagatoIl, BigDecimal importoEur,
			BigDecimal importoPrevistoEur, boolean inRitardo, Integer giorniDiRitardo) {

		public static Pagamento calcola(String tipo, LocalDate scadenza, LocalDate pagatoIl, BigDecimal importoEur,
				BigDecimal importoPrevistoEur, LocalDate oggi) {
			LocalDate confronto = pagatoIl != null ? pagatoIl : oggi;
			long giorni = ChronoUnit.DAYS.between(scadenza, confronto);
			boolean inRitardo = giorni > 0;
			return new Pagamento(tipo, scadenza, pagatoIl, importoEur, importoPrevistoEur, inRitardo,
					inRitardo ? Integer.valueOf((int) giorni) : null);
		}
	}

	/** La risposta di {@code registraPagamento}: il pagamento registrato e il contratto com'è adesso. */
	public record EsitoPagamento(Pagamento pagamento, Contratto contratto) {
	}

	/** Un intero se la quantità lo è (sempre, nei dati), altrimenti com'è. */
	public static Number quantitaIntera(BigDecimal quantita) {
		return quantita.stripTrailingZeros().scale() <= 0 ? (Number) quantita.longValueExact() : quantita;
	}
}
