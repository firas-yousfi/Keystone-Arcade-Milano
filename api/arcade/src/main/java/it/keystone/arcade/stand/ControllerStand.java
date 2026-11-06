package it.keystone.arcade.stand;

import java.util.List;

import it.keystone.arcade.commerciale.Edizioni;
import it.keystone.arcade.errori.ErroreApi;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** {@code GET /api/stand} (elencoStand): la planimetria con lo stato di ogni stand. Amministratore e commerciale. */
@RestController
class ControllerStand {

	private final RepositoryStand stand;

	ControllerStand(RepositoryStand stand) {
		this.stand = stand;
	}

	@GetMapping("/api/stand")
	List<Stand> elencoStand(@RequestParam(name = "edizione", required = false) String edizione,
			@RequestParam(name = "padiglione", required = false) String padiglione) {
		int anno = Edizioni.interpreta(edizione);
		if (!stand.esisteEdizione(anno)) {
			throw ErroreApi.nonTrovato("Edizione non trovata.");
		}
		String filtro = (padiglione == null || padiglione.isBlank()) ? null : padiglione.strip();
		if (filtro != null && !stand.esistePadiglione(filtro)) {
			throw ErroreApi.nonTrovato("Padiglione non trovato.");
		}
		return stand.elenca(anno, filtro);
	}
}
