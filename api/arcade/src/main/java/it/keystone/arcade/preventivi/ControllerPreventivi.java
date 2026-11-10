package it.keystone.arcade.preventivi;

import it.keystone.arcade.contratti.Contratto;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * {@code POST /api/preventivi} (creaPreventivo): salva un preventivo intero in una chiamata sola. Amministratore e
 * commerciale (lo decide {@code ConfigurazioneSicurezza}).
 */
@RestController
class ControllerPreventivi {

	private final ServizioPreventivi preventivi;

	ControllerPreventivi(ServizioPreventivi preventivi) {
		this.preventivi = preventivi;
	}

	@PostMapping("/api/preventivi")
	@ResponseStatus(HttpStatus.CREATED)
	Contratto creaPreventivo(@RequestBody NuovoPreventivo corpo) {
		return preventivi.crea(corpo);
	}
}
