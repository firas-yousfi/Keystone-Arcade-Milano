package it.keystone.arcade;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Le impostazioni dell'API. I tre segreti non stanno nel repository, arrivano dall'ambiente: se uno manca o è
 * vuoto l'applicazione non parte.
 *
 * In {@code application.properties} le variabili segrete hanno un valore predefinito vuoto ({@code ${NOME:}})
 * di proposito: senza, quando la variabile manca Spring lascia nel valore il testo {@code ${NOME}} e quel testo
 * sarebbe diventato la chiave valida.
 *
 * @param chiaveApi     la chiave condivisa del connector, variabile {@code ARCADE_CHIAVE_API}
 * @param dbPassword    la password di {@code ruolo_api} nel database, variabile {@code ARCADE_DB_PASSWORD}
 * @param passwordCosto il costo di bcrypt per le password nuove (predefinito 12, variabile
 *                      {@code ARCADE_PASSWORD_COSTO}): ogni unità in più raddoppia il tempo di un controllo. La
 *                      documentazione di Spring Security consiglia di regolarlo in modo che un controllo richieda
 *                      circa un secondo sul computer che ospita l'API
 * @param cookieSicuro  vero (predefinito) se i cookie si mandano solo su HTTPS, variabile
 *                      {@code ARCADE_COOKIE_SICURO}. Si mette a falso solo per provare in locale su {@code http}
 * @param chiaveVarchi  la chiave dei varchi e del simulatore per {@code POST /api/ingressi}, variabile
 *                      {@code ARCADE_CHIAVE_VARCHI}. Deve essere diversa da quella del connector
 * @param finestraDoppieSecondi la finestra delle doppie letture ai varchi (Q-TOR-09), variabile
 *                      {@code ARCADE_FINESTRA_DOPPIE_SECONDI}: 10 secondi, come nell'adattatore dei tornelli
 * @param capienzeProvvisorie falso (predefinito): le capienze sono ufficiali dal 26/11/2026; vero le segna provvisorie,
 *                      variabile {@code ARCADE_CAPIENZE_PROVVISORIE}. Le capienze stanno nel database
 */
@Validated
@ConfigurationProperties("arcade")
public record ProprietaArcade(
		@NotBlank(message = "manca la variabile d'ambiente ARCADE_CHIAVE_API (la chiave dell'API)") String chiaveApi,
		@NotBlank(message = "manca la variabile d'ambiente ARCADE_DB_PASSWORD (la password di ruolo_api)") String dbPassword,
		@Min(value = 4, message = "ARCADE_PASSWORD_COSTO deve essere almeno 4") @Max(value = 16, message = "ARCADE_PASSWORD_COSTO deve essere al massimo 16") int passwordCosto,
		boolean cookieSicuro,
		@NotBlank(message = "manca la variabile d'ambiente ARCADE_CHIAVE_VARCHI (la chiave dei varchi)") String chiaveVarchi,
		@Min(value = 0, message = "ARCADE_FINESTRA_DOPPIE_SECONDI deve essere almeno 0") @Max(value = 600, message = "ARCADE_FINESTRA_DOPPIE_SECONDI deve essere al massimo 600") int finestraDoppieSecondi,
		boolean capienzeProvvisorie) {

	/** Con una chiave sola chi ha quella dei varchi potrebbe leggere i contratti: l'applicazione non parte. */
	@AssertTrue(message = "ARCADE_CHIAVE_VARCHI deve essere diversa da ARCADE_CHIAVE_API")
	public boolean isChiaviDiverse() {
		return chiaveApi == null || chiaveApi.isBlank() || !chiaveApi.equals(chiaveVarchi);
	}
}
