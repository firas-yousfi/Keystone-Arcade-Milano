package it.keystone.arcade.accesso;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Il controllo dell'accesso dei varchi e del simulatore (M7 - T4): {@code POST /api/ingressi} con la chiave dei
 * varchi in {@code X-Api-Key}. È una chiave diversa da quella del connector e apre solo questa chiamata: con la chiave
 * dei varchi non si legge niente, e con quella del connector non si scrivono ingressi.
 *
 * I varchi non sono un utente: non mandano un'email, non hanno una riga in {@code accesso.utente} e non hanno una
 * sessione. Chi ha la chiave giusta riceve la sola autorità {@code ROLE_varchi}, per quella richiesta. Con la chiave
 * sbagliata o senza, la richiesta resta senza utente e la catena di sicurezza risponde 401.
 */
class FiltroChiaveVarchi extends OncePerRequestFilter {

	static final String RUOLO = "varchi";
	private static final RequestMatcher INGRESSI = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST,
			"/api/ingressi");

	private final ChiaveSegreta chiaveAttesa;

	FiltroChiaveVarchi(String chiaveAttesa) {
		this.chiaveAttesa = new ChiaveSegreta(chiaveAttesa);
	}

	@Override
	protected void doFilterInternal(HttpServletRequest richiesta, HttpServletResponse risposta, FilterChain catena)
			throws ServletException, IOException {
		if (INGRESSI.matches(richiesta)
				&& chiaveAttesa.corrisponde(richiesta.getHeader(FiltroChiaveApi.INTESTAZIONE_CHIAVE))) {
			var strategia = SecurityContextHolder.getContextHolderStrategy();
			var contesto = strategia.createEmptyContext();
			contesto.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(RUOLO, null,
					List.of(new SimpleGrantedAuthority("ROLE_" + RUOLO))));
			strategia.setContext(contesto);
		}
		catena.doFilter(richiesta, risposta);
	}
}
