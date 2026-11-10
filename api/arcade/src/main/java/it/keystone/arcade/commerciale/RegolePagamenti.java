package it.keystone.arcade.commerciale;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Importi e scadenze di acconto e saldo di un contratto firmato (risposta C8 del cliente, 5/11/2026).
 *
 * <ul>
 * <li><b>Importi.</b> L'acconto è la percentuale del listino ({@code COND-ACCONTO}, 30%) dell'imponibile dopo lo
 * sconto, arrotondato al centesimo; il saldo è il resto, così la somma torna sempre all'imponibile.</li>
 * <li><b>Scadenze.</b> L'acconto scade 15 giorni dopo la firma, il saldo 30 giorni prima del primo giorno di fiera.
 * Se l'acconto cadrebbe dopo il saldo, scadono entrambi 15 giorni dopo la firma.</li>
 * </ul>
 *
 * Si registrano solo le date: i pagamenti non hanno un importo pagato obbligatorio.
 */
public final class RegolePagamenti {

	/** L'acconto scade a firma più questi giorni. */
	public static final int GIORNI_ACCONTO_DOPO_LA_FIRMA = 15;

	/** Il saldo scade questi giorni prima del primo giorno di fiera (listino: «saldo entro 30 giorni prima dell'apertura»). */
	public static final int GIORNI_SALDO_PRIMA_DELL_APERTURA = 30;

	public record Scadenze(LocalDate acconto, LocalDate saldo) {
	}

	public record Importi(BigDecimal acconto, BigDecimal saldo) {
	}

	private RegolePagamenti() {
	}

	public static Scadenze scadenze(LocalDate dataFirma, LocalDate primoGiorno) {
		LocalDate acconto = dataFirma.plusDays(GIORNI_ACCONTO_DOPO_LA_FIRMA);
		LocalDate saldo = primoGiorno.minusDays(GIORNI_SALDO_PRIMA_DELL_APERTURA);
		return acconto.isAfter(saldo) ? new Scadenze(acconto, acconto) : new Scadenze(acconto, saldo);
	}

	public static Importi importi(BigDecimal imponibile, BigDecimal percentualeAcconto) {
		BigDecimal acconto = imponibile.multiply(percentualeAcconto).setScale(2, RoundingMode.HALF_UP);
		return new Importi(acconto, imponibile.subtract(acconto));
	}
}
