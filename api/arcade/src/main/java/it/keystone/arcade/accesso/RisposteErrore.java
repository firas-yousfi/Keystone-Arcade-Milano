package it.keystone.arcade.accesso;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletResponse;

/** Scrive una risposta JSON fuori dai controller, per i controlli dell'accesso. */
final class RisposteErrore {

	private RisposteErrore() {
	}

	/** Un errore {"errore": "..."}, come nella specifica. */
	static void scrivi(HttpServletResponse risposta, int stato, String messaggio) throws IOException {
		String sicuro = messaggio.replace("\\", "\\\\").replace("\"", "\\\"");
		scriviJson(risposta, stato, "{\"errore\":\"" + sicuro + "\"}");
	}

	static void scriviJson(HttpServletResponse risposta, int stato, String json) throws IOException {
		risposta.setStatus(stato);
		risposta.setContentType("application/json");
		risposta.setCharacterEncoding(StandardCharsets.UTF_8.name());
		risposta.getWriter().write(json);
	}
}
