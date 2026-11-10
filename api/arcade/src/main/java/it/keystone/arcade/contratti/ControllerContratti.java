package it.keystone.arcade.contratti;

import java.util.List;

import it.keystone.arcade.accesso.UtenteAutenticato;
import it.keystone.arcade.commerciale.Edizioni;
import it.keystone.arcade.contratti.Contratto.EsitoPagamento;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Le operazioni sui contratti (M3 - T9): {@code GET /api/contratti} (elencoContratti),
 * {@code POST /api/contratti/{id}/approvazione} (registraEsitoApprovazione, solo amministratore),
 * {@code POST /api/contratti/{id}/firma} (firmaContratto) e {@code POST /api/contratti/{id}/pagamenti}
 * (registraPagamento). Chi può chiamarle lo decide {@code ConfigurazioneSicurezza}.
 */
@RestController
class ControllerContratti {

	private final ServizioContratti contratti;

	ControllerContratti(ServizioContratti contratti) {
		this.contratti = contratti;
	}

	@GetMapping("/api/contratti")
	List<Contratto> elencoContratti(@RequestParam(name = "edizione", required = false) String edizione,
			@RequestParam(name = "stato", required = false) String stato,
			@RequestParam(name = "id_espositore", required = false) String idEspositore,
			@RequestParam(name = "codice_stand", required = false) String codiceStand,
			@RequestParam(name = "id_contratto", required = false) String idContratto) {
		return contratti.elenca(Edizioni.interpretaFiltro(edizione), vuotoDiventaNull(stato), vuotoDiventaNull(idEspositore),
				vuotoDiventaNull(codiceStand), vuotoDiventaNull(idContratto));
	}

	@PostMapping("/api/contratti/{id}/approvazione")
	Contratto registraEsitoApprovazione(@PathVariable("id") String id, @RequestBody EsitoApprovazione corpo,
			@AuthenticationPrincipal UtenteAutenticato utente) {
		return contratti.approva(id, corpo, utente.email());
	}

	@PostMapping("/api/contratti/{id}/firma")
	Contratto firmaContratto(@PathVariable("id") String id, @RequestBody(required = false) DatiFirma corpo,
			@AuthenticationPrincipal UtenteAutenticato utente) {
		return contratti.firma(id, corpo == null ? null : corpo.dataFirma(), utente.email());
	}

	@PostMapping("/api/contratti/{id}/pagamenti")
	@ResponseStatus(HttpStatus.CREATED)
	EsitoPagamento registraPagamento(@PathVariable("id") String id, @RequestBody NuovoPagamento corpo) {
		return contratti.registraPagamento(id, corpo);
	}

	private static String vuotoDiventaNull(String valore) {
		return (valore == null || valore.isBlank()) ? null : valore.strip();
	}
}
