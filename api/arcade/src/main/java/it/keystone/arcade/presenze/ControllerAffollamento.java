package it.keystone.arcade.presenze;

import java.util.Set;

import it.keystone.arcade.accesso.UtenteAutenticato;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * {@code GET /api/affollamento} (M9 - T22): il livello di affollamento di ogni padiglione, per la pagina pubblica. Si
 * chiama senza accesso ({@code ConfigurazioneSicurezza}).
 * <ul>
 * <li>Senza un ruolo che legge le presenze (chi non ha l'accesso, commerciale, espositore, chi deve ancora cambiare la
 * password): sempre i dati reali di oggi. {@code giorno} e {@code origine} si ignorano, anche se non sono validi.</li>
 * <li>Amministratore e staff, gli stessi ruoli di {@code GET /api/presenze}, dal login web o con la chiave del
 * connector: {@code giorno} e {@code origine} come in {@code GET /api/presenze}, con gli stessi errori; senza
 * {@code giorno} vale oggi.</li>
 * </ul>
 */
@RestController
class ControllerAffollamento {

	/** Le autorità di {@code hasAnyRole("amministratore", "staff")}, la regola di {@code /api/presenze}. */
	private static final Set<String> SCELGONO_GIORNO_E_ORIGINE = Set.of("ROLE_amministratore", "ROLE_staff");

	private final ServizioPresenze presenze;

	ControllerAffollamento(ServizioPresenze presenze) {
		this.presenze = presenze;
	}

	@GetMapping("/api/affollamento")
	Affollamento leggiAffollamento(@RequestParam(name = "giorno", required = false) String giorno,
			@RequestParam(name = "origine", required = false) String origine,
			@AuthenticationPrincipal UtenteAutenticato utente) {
		if (!sceglieGiornoEOrigine(utente)) {
			return presenze.affollamento(null, null);
		}
		return presenze.affollamento(giorno, origine);
	}

	/** Chi non ha l'accesso arriva qui senza un {@link UtenteAutenticato}: {@code utente} è {@code null}. */
	static boolean sceglieGiornoEOrigine(UtenteAutenticato utente) {
		return utente != null && utente.getAuthorities().stream().map(GrantedAuthority::getAuthority)
				.anyMatch(SCELGONO_GIORNO_E_ORIGINE::contains);
	}
}
