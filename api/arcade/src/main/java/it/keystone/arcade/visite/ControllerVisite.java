package it.keystone.arcade.visite;

import it.keystone.arcade.errori.RispostaErrore;
import it.keystone.arcade.visite.EsitoVisita.Esito;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * {@code POST /api/visite} (registraVisita): la visita a uno stand, con l'ora del server. Senza login (la pagina di
 * scansione e il simulatore non hanno un utente): lo decide {@code ConfigurazioneSicurezza}. {@code 201} registrata,
 * {@code 200} già timbrata, {@code 422} rifiutata con il motivo.
 */
@RestController
class ControllerVisite {

	private final ServizioVisite visite;

	ControllerVisite(ServizioVisite visite) {
		this.visite = visite;
	}

	@PostMapping("/api/visite")
	ResponseEntity<?> registraVisita(@RequestBody NuovaVisita corpo) {
		EsitoVisita esito = visite.registra(corpo);
		if (esito.esito() == Esito.RIFIUTATA) {
			return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(new RispostaErrore(esito.motivo()));
		}
		HttpStatus stato = esito.esito() == Esito.REGISTRATA ? HttpStatus.CREATED : HttpStatus.OK;
		return ResponseEntity.status(stato).body(new RispostaVisita(esito.esito().testo(), esito.standTimbratiOggi(),
				esito.padiglioniTimbrati(), esito.padiglioniTotali()));
	}

	/** Il corpo della risposta: i tre numeri ci sono solo per il visitatore con un biglietto noto. */
	record RispostaVisita(String esito, Integer standTimbratiOggi, Integer padiglioniTimbrati,
			Integer padiglioniTotali) {
	}
}
