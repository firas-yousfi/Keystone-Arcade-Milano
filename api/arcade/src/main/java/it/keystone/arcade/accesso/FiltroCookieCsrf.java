package it.keystone.arcade.accesso;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Fa scrivere il cookie {@code XSRF-TOKEN} che le pagine JavaScript rimandano nell'intestazione
 * {@code X-XSRF-TOKEN} (ricetta della documentazione di Spring Security per le pagine che usano JavaScript).
 *
 * Spring carica il token solo se qualcuno lo chiede: senza questo filtro il cookie non nascerebbe mai. Lo
 * chiede solo per i percorsi {@code /web/...}, così le chiamate del connector non ricevono cookie.
 */
final class FiltroCookieCsrf extends OncePerRequestFilter {

	@Override
	protected void doFilterInternal(HttpServletRequest richiesta, HttpServletResponse risposta, FilterChain catena)
			throws ServletException, IOException {
		CsrfToken token = (CsrfToken) richiesta.getAttribute(CsrfToken.class.getName());
		if (token != null && richiesta.getRequestURI().startsWith("/web/")) {
			token.getToken();
		}
		catena.doFilter(richiesta, risposta);
	}
}
