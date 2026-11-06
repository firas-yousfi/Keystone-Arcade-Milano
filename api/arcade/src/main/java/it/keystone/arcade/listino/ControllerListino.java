package it.keystone.arcade.listino;

import it.keystone.arcade.commerciale.Edizioni;
import it.keystone.arcade.errori.ErroreApi;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** {@code GET /api/listino} (leggiListino): parametri, voci e condizioni del listino. Amministratore e commerciale. */
@RestController
class ControllerListino {

	private final RepositoryListino listini;

	ControllerListino(RepositoryListino listini) {
		this.listini = listini;
	}

	@GetMapping("/api/listino")
	Listino leggiListino(@RequestParam(name = "edizione", required = false) String edizione) {
		int anno = Edizioni.interpreta(edizione);
		return listini.leggi(anno)
				.orElseThrow(() -> ErroreApi.nonTrovato("Non c'è un listino per l'edizione " + anno + "."));
	}
}
