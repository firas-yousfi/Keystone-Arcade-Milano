package it.keystone.arcade.accesso;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Il controllo dell'accesso del connector (decisioni del 24/10, §5): la chiave condivisa dice «sei un'app
 * autorizzata», l'email dice chi sei.
 *
 * <ul>
 * <li>Manca la chiave, è sbagliata, o manca l'email: la richiesta resta senza utente. Se non c'è nemmeno una
 * sessione del login web, la catena di sicurezza risponde 401.</li>
 * <li>La chiave è giusta ma l'email non è di un utente attivo del connector: 403 «Utente non riconosciuto».</li>
 * <li>Altrimenti l'utente entra con il suo ruolo, preso da {@code accesso.utente}.</li>
 * </ul>
 *
 * La chiave vale solo per {@code amministratore} e {@code commerciale}, che non hanno una password. Staff ed
 * espositori entrano solo dal login web (decisione del 3/11): con la chiave e la loro email ricevono lo stesso 403
 * di un'email sconosciuta, così chi ha la chiave non può spacciarsi per un espositore né scoprire chi è chi.
 *
 * Con la chiave sbagliata il database non si interroga: così non si scopre quali email esistono. Questo filtro
 * non salva niente in sessione: una chiamata del connector non crea mai una sessione.
 */
public class FiltroChiaveApi extends OncePerRequestFilter {

	static final String INTESTAZIONE_CHIAVE = "X-Api-Key";
	static final String INTESTAZIONE_EMAIL = "X-Utente-Email";

	private final byte[] improntaChiaveAttesa;
	private final RepositoryUtenti utenti;

	public FiltroChiaveApi(String chiaveAttesa, RepositoryUtenti utenti) {
		this.improntaChiaveAttesa = impronta(chiaveAttesa);
		this.utenti = utenti;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest richiesta, HttpServletResponse risposta, FilterChain catena)
			throws ServletException, IOException {
		String chiave = richiesta.getHeader(INTESTAZIONE_CHIAVE);
		String email = richiesta.getHeader(INTESTAZIONE_EMAIL);

		if (chiaveGiusta(chiave) && email != null && !email.isBlank()) {
			Optional<UtenteAutenticato> utente = utenti.trovaAttivoDelConnector(email);
			if (utente.isEmpty()) {
				RisposteErrore.scrivi(risposta, HttpServletResponse.SC_FORBIDDEN,
						"Utente non riconosciuto: non ha un ruolo.");
				return;
			}
			var strategia = SecurityContextHolder.getContextHolderStrategy();
			var contesto = strategia.createEmptyContext();
			contesto.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(utente.get(), null,
					utente.get().getAuthorities()));
			strategia.setContext(contesto);
		}
		catena.doFilter(richiesta, risposta);
	}

	/** Vero per una chiamata che porta la chiave: chi la manda non si identifica con un cookie, quindi la CSRF non si applica. */
	static boolean portaLaChiave(HttpServletRequest richiesta) {
		return richiesta.getHeader(INTESTAZIONE_CHIAVE) != null;
	}

	/** Confronto a tempo costante, fra le impronte SHA-256 così le lunghezze sono uguali. */
	private boolean chiaveGiusta(String chiave) {
		return chiave != null && MessageDigest.isEqual(impronta(chiave), improntaChiaveAttesa);
	}

	private static byte[] impronta(String testo) {
		try {
			return MessageDigest.getInstance("SHA-256").digest(testo.getBytes(StandardCharsets.UTF_8));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 non disponibile", e);
		}
	}
}
