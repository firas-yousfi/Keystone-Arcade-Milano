package it.keystone.arcade.io;

import it.keystone.arcade.accesso.UtenteAutenticato;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** {@code GET /api/io} (chiSonoIo): dice all'app chi è l'utente, con il suo ruolo. Vale per ogni utente noto. */
@RestController
class ControllerIo {

	@GetMapping("/api/io")
	RispostaUtente chiSonoIo(@AuthenticationPrincipal UtenteAutenticato utente) {
		return new RispostaUtente(utente.nome(), utente.email(), utente.ruolo(), utente.idEspositore());
	}

	/** Come la definizione {@code Utente} della specifica; {@code id_espositore} c'è solo per l'espositore. */
	record RispostaUtente(String nome, String email, String ruolo, String idEspositore) {
	}
}
