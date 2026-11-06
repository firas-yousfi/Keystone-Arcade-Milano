package it.keystone.arcade.errori;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Trasforma ogni errore, anche quelli di Spring (percorso sconosciuto, metodo non ammesso, richiesta
 * sbagliata), nel corpo {"errore": "..."} della specifica. I messaggi sono in italiano.
 */
@RestControllerAdvice
class GestoreErrori extends ResponseEntityExceptionHandler {

	private static final Logger LOG = LoggerFactory.getLogger(GestoreErrori.class);

	@ExceptionHandler(ErroreApi.class)
	ResponseEntity<RispostaErrore> erroreDellApi(ErroreApi errore) {
		return ResponseEntity.status(errore.stato()).body(new RispostaErrore(errore.getMessage()));
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<RispostaErrore> erroreInatteso(Exception errore) {
		LOG.error("Errore non previsto", errore);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(new RispostaErrore("Errore interno: riprova tra poco."));
	}

	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception errore, Object corpo, HttpHeaders intestazioni,
			HttpStatusCode stato, WebRequest richiesta) {
		return ResponseEntity.status(stato).headers(intestazioni).body(new RispostaErrore(messaggioPer(stato)));
	}

	private static String messaggioPer(HttpStatusCode stato) {
		return switch (stato.value()) {
			case 404 -> "Risorsa non trovata.";
			case 405 -> "Metodo non consentito per questo percorso.";
			case 406, 415 -> "Formato non supportato: l'API parla solo JSON.";
			default -> stato.is5xxServerError() ? "Errore interno: riprova tra poco." : "Richiesta non valida.";
		};
	}
}
