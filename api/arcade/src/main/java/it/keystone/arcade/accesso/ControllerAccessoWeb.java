package it.keystone.arcade.accesso;

import java.nio.charset.StandardCharsets;

import it.keystone.arcade.errori.ErroreApi;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Le chiamate del login web che non sono nel contratto del connector (le dodici operazioni): chi sono io con la
 * sessione e il cambio della password. {@code POST /web/login} e {@code POST /web/logout} li gestisce Spring
 * Security (vedi {@link ConfigurazioneSicurezza}). I percorsi sono nel {@code LEGGIMI.md} dell'API.
 */
@RestController
class ControllerAccessoWeb {

	/** Lunghezze della password nuova: bcrypt guarda solo i primi 72 byte, e meno di 10 caratteri sono pochi. */
	static final int PASSWORD_MINIMO_CARATTERI = 10;
	static final int PASSWORD_MASSIMO_BYTE = 72;

	private final RepositoryUtenti utenti;
	private final PasswordEncoder codificatore;
	private final SecurityContextRepository archivioContesto;

	ControllerAccessoWeb(RepositoryUtenti utenti, PasswordEncoder codificatore,
			SecurityContextRepository archivioContesto) {
		this.utenti = utenti;
		this.codificatore = codificatore;
		this.archivioContesto = archivioContesto;
	}

	/**
	 * Chi è entrato e se deve ancora cambiare la password. Senza sessione la risposta è 401 (la pagina mostra il
	 * login). Questa richiesta fa nascere anche il cookie del token CSRF, che serve al login.
	 */
	@GetMapping("/web/sessione")
	RispostaSessione sessione(@AuthenticationPrincipal UtenteAutenticato utente) {
		return RispostaSessione.di(utente);
	}

	/**
	 * Cambia la password di chi è entrato. Serve la password attuale; la nuova ha da 10 caratteri a 72 byte ed è
	 * diversa dall'attuale. Si salva solo l'impronta bcrypt. Dopo il cambio l'utente ha di nuovo il suo ruolo e la
	 * sessione prende un nuovo identificatore.
	 */
	@PostMapping("/web/password")
	ResponseEntity<Void> cambiaPassword(@AuthenticationPrincipal UtenteAutenticato utente,
			@RequestBody CambioPassword corpo, HttpServletRequest richiesta, HttpServletResponse risposta) {
		if (corpo.passwordAttuale() == null || corpo.passwordAttuale().isEmpty() || corpo.passwordNuova() == null
				|| corpo.passwordNuova().isEmpty()) {
			throw nonValida("Mancano la password attuale o la nuova.");
		}
		// L'utente in sessione non porta l'impronta: si rilegge dal database, che è la fonte vera.
		UtenteAutenticato nelDatabase = utenti.trovaAttivoPerLoginWeb(utente.email())
				.orElseThrow(() -> new ErroreApi(HttpStatus.FORBIDDEN, "Questo utente non ha una password da cambiare."));
		if (!codificatore.matches(corpo.passwordAttuale(), nelDatabase.getPassword())) {
			throw nonValida("La password attuale non è giusta.");
		}
		String nuova = corpo.passwordNuova();
		if (nuova.codePointCount(0, nuova.length()) < PASSWORD_MINIMO_CARATTERI) {
			throw nonValida("La nuova password deve avere almeno " + PASSWORD_MINIMO_CARATTERI + " caratteri.");
		}
		if (nuova.getBytes(StandardCharsets.UTF_8).length > PASSWORD_MASSIMO_BYTE) {
			throw nonValida("La nuova password è troppo lunga: al massimo " + PASSWORD_MASSIMO_BYTE + " caratteri.");
		}
		if (nuova.equals(corpo.passwordAttuale())) {
			throw nonValida("La nuova password deve essere diversa dall'attuale.");
		}

		utenti.cambiaPassword(utente.email(), codificatore.encode(nuova));

		// L'utente in sessione ora ha il suo ruolo: si aggiorna la sessione, che cambia identificatore.
		UtenteAutenticato aggiornato = utente.conPasswordCambiata();
		var strategia = SecurityContextHolder.getContextHolderStrategy();
		var contesto = strategia.createEmptyContext();
		contesto.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(aggiornato, null,
				aggiornato.getAuthorities()));
		strategia.setContext(contesto);
		if (richiesta.getSession(false) != null) {
			richiesta.changeSessionId();
		}
		archivioContesto.saveContext(contesto, richiesta, risposta);
		return ResponseEntity.noContent().build();
	}

	private static ErroreApi nonValida(String messaggio) {
		return new ErroreApi(HttpStatus.UNPROCESSABLE_ENTITY, messaggio);
	}

	/** Il corpo di {@code POST /web/password}: {@code password_attuale} e {@code password_nuova}. */
	record CambioPassword(String passwordAttuale, String passwordNuova) {
	}

	/** Chi è entrato, per le pagine web. {@code id_espositore} c'è solo per l'espositore. */
	record RispostaSessione(String nome, String email, String ruolo, String idEspositore,
			boolean deveCambiarePassword) {

		static RispostaSessione di(UtenteAutenticato utente) {
			return new RispostaSessione(utente.nome(), utente.email(), utente.ruolo(), utente.idEspositore(),
					utente.deveCambiarePassword());
		}
	}
}
