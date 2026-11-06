package it.keystone.arcade.espositori;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** {@code GET /api/espositori} (elencoEspositori): l'anagrafica, senza dati personali. Amministratore e commerciale. */
@RestController
class ControllerEspositori {

	private final RepositoryEspositori espositori;

	ControllerEspositori(RepositoryEspositori espositori) {
		this.espositori = espositori;
	}

	@GetMapping("/api/espositori")
	List<Espositore> elencoEspositori() {
		return espositori.elenca();
	}
}
