package it.keystone.arcade.accesso;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletResponse;

/** Scrive un errore {"errore": "..."} fuori dai controller, per i controlli dell'accesso. */
final class RisposteErrore {

	private RisposteErrore() {
	}

	static void scrivi(HttpServletResponse risposta, int stato, String messaggio) throws IOException {
		risposta.setStatus(stato);
		risposta.setContentType("application/json");
		risposta.setCharacterEncoding(StandardCharsets.UTF_8.name());
		String sicuro = messaggio.replace("\\", "\\\\").replace("\"", "\\\"");
		risposta.getWriter().write("{\"errore\":\"" + sicuro + "\"}");
	}
}
