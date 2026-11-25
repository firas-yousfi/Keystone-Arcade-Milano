package it.keystone.arcade.presenze;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * {@code GET /api/presenze} (leggiPresenze): le presenze stimate di un giorno per padiglione, il picco e il confronto
 * con la soglia. Amministratore (connector) e staff (login web): lo decide {@code ConfigurazioneSicurezza}.
 */
@RestController
class ControllerPresenze {

	private final ServizioPresenze presenze;

	ControllerPresenze(ServizioPresenze presenze) {
		this.presenze = presenze;
	}

	@GetMapping("/api/presenze")
	Presenze leggiPresenze(@RequestParam(name = "giorno", required = false) String giorno,
			@RequestParam(name = "origine", required = false) String origine) {
		return presenze.leggi(giorno, origine);
	}

	/** La curva della giornata per il cruscotto (M7 - T6): stessi parametri, stessi errori, stessi ruoli. */
	@GetMapping("/api/presenze/andamento")
	Andamento leggiAndamento(@RequestParam(name = "giorno", required = false) String giorno,
			@RequestParam(name = "origine", required = false) String origine) {
		return presenze.andamento(giorno, origine);
	}
}
