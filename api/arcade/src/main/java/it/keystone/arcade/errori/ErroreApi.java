package it.keystone.arcade.errori;

import org.springframework.http.HttpStatus;

/**
 * Un errore che l'API restituisce al chiamante con il suo codice e un messaggio in italiano.
 * Il corpo della risposta è sempre {"errore": "messaggio"}, come nella specifica.
 */
public class ErroreApi extends RuntimeException {

	private final HttpStatus stato;

	public ErroreApi(HttpStatus stato, String messaggio) {
		super(messaggio);
		this.stato = stato;
	}

	public static ErroreApi nonTrovato(String messaggio) {
		return new ErroreApi(HttpStatus.NOT_FOUND, messaggio);
	}

	/** 409: la richiesta è giusta ma contrasta con lo stato attuale (stand già venduto, preventivo scaduto…). */
	public static ErroreApi conflitto(String messaggio) {
		return new ErroreApi(HttpStatus.CONFLICT, messaggio);
	}

	/** 422: i dati della richiesta non sono validi (sconto oltre il 20%, quantità sbagliata, commento mancante…). */
	public static ErroreApi datiNonValidi(String messaggio) {
		return new ErroreApi(HttpStatus.UNPROCESSABLE_ENTITY, messaggio);
	}

	public HttpStatus stato() {
		return stato;
	}
}
