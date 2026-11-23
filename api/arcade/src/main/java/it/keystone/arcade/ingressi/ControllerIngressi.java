package it.keystone.arcade.ingressi;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * {@code POST /api/ingressi} (registraIngressi): le letture dei varchi e del simulatore, una o a blocchi. La chiama
 * solo chi ha la chiave dei varchi (lo decide {@code ConfigurazioneSicurezza}).
 */
@RestController
class ControllerIngressi {

	private final ServizioIngressi ingressi;

	ControllerIngressi(ServizioIngressi ingressi) {
		this.ingressi = ingressi;
	}

	@PostMapping("/api/ingressi")
	EsitoBlocco registraIngressi(@RequestBody BloccoLetture blocco) {
		return ingressi.registra(blocco);
	}
}
