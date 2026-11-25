package it.keystone.arcade.visite;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import it.keystone.arcade.accesso.UtenteAutenticato;
import it.keystone.arcade.commerciale.Edizioni;
import it.keystone.arcade.errori.ErroreApi;
import it.keystone.arcade.visite.RepositoryVisiteEspositore.StandProprio;
import it.keystone.arcade.visite.RepositoryVisiteEspositore.VisitaOraria;
import it.keystone.arcade.visite.VisiteEspositore.VisiteGiorno;
import it.keystone.arcade.visite.VisiteEspositore.VisiteOra;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * {@code GET /api/espositori/me/visite} (leggiVisiteEspositore): le visite del proprio stand, per ora, per giorno e
 * in totale. L'espositore è quello del login ({@code utente.idEspositore()}): non c'è nessun parametro che lo scelga.
 * Solo il ruolo {@code espositore} (lo decide {@code ConfigurazioneSicurezza}).
 */
@RestController
class ControllerVisiteEspositore {

	static final String SOLO_ESPOSITORI = "Questa pagina è solo per gli espositori.";
	private static final DateTimeFormatter ORA = DateTimeFormatter.ofPattern("HH:mm");

	private final RepositoryVisiteEspositore repository;

	ControllerVisiteEspositore(RepositoryVisiteEspositore repository) {
		this.repository = repository;
	}

	@GetMapping("/api/espositori/me/visite")
	VisiteEspositore leggiVisiteEspositore(@AuthenticationPrincipal UtenteAutenticato utente,
			@RequestParam(name = "edizione", required = false) String parametroEdizione) {
		String idEspositore = utente.idEspositore();
		if (idEspositore == null || !"espositore".equals(utente.ruolo())) {
			throw new ErroreApi(HttpStatus.FORBIDDEN, SOLO_ESPOSITORI);
		}
		Integer richiesta = Edizioni.interpretaFiltro(parametroEdizione);
		int edizione = richiesta != null ? richiesta
				: repository.edizionePredefinita(idEspositore).orElseThrow(ControllerVisiteEspositore::senzaContratto);
		StandProprio stand = repository.standDi(idEspositore, edizione)
				.orElseThrow(ControllerVisiteEspositore::senzaContratto);

		List<VisitaOraria> righe = repository.perOra(stand.codiceStand(), edizione);
		if (righe.isEmpty()) {
			return new VisiteEspositore(stand.codiceStand(), stand.padiglione(), stand.mq(), stand.posizione(), edizione,
					"ora", true, null, List.of(), null, List.of());
		}
		Map<String, Integer> perGiorno = new LinkedHashMap<>();
		List<VisiteOra> perOra = new ArrayList<>();
		int totale = 0;
		for (VisitaOraria riga : righe) {
			perGiorno.merge(riga.data().toString(), riga.visite(), Integer::sum);
			perOra.add(new VisiteOra(riga.data().toString(), riga.ora().format(ORA), riga.visite()));
			totale += riga.visite();
		}
		List<VisiteGiorno> giorni = perGiorno.entrySet().stream()
				.map(voce -> new VisiteGiorno(voce.getKey(), voce.getValue())).toList();
		// L'ora di punta: la più alta; a parità la prima (le righe sono in ordine di giorno e ora).
		VisiteOra punta = perOra.stream().max(Comparator.comparingInt(VisiteOra::visite)).orElseThrow();
		return new VisiteEspositore(stand.codiceStand(), stand.padiglione(), stand.mq(), stand.posizione(), edizione,
				"ora", false, totale, giorni, punta, perOra);
	}

	private static ErroreApi senzaContratto() {
		return ErroreApi.nonTrovato("Lo stand non ha un contratto in questa edizione.");
	}
}
