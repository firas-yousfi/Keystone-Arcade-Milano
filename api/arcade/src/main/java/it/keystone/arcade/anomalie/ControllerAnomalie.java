package it.keystone.arcade.anomalie;

import java.util.List;

import it.keystone.arcade.accesso.UtenteAutenticato;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Le operazioni sulle anomalie (M7 - T8): {@code GET /api/anomalie} (elencoAnomalie) e
 * {@code PATCH /api/anomalie/{id}} (aggiornaAnomalia). Chi può chiamarle lo decide {@code ConfigurazioneSicurezza}:
 * amministratore e commerciale; staff ed espositore ricevono 403.
 */
@RestController
class ControllerAnomalie {

	private final ServizioAnomalie anomalie;

	ControllerAnomalie(ServizioAnomalie anomalie) {
		this.anomalie = anomalie;
	}

	@GetMapping("/api/anomalie")
	List<Anomalia> elencoAnomalie(@RequestParam(name = "stato", required = false) String stato,
			@RequestParam(name = "fonte", required = false) String fonte) {
		return anomalie.elenca(vuotoDiventaNull(stato), vuotoDiventaNull(fonte));
	}

	@PatchMapping("/api/anomalie/{id}")
	Anomalia aggiornaAnomalia(@PathVariable("id") String id, @RequestBody AggiornamentoAnomalia corpo,
			@AuthenticationPrincipal UtenteAutenticato utente) {
		return anomalie.aggiorna(id, corpo, utente.email());
	}

	private static String vuotoDiventaNull(String valore) {
		return (valore == null || valore.isBlank()) ? null : valore.strip();
	}
}
