package it.keystone.arcade.accesso;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.filter.OncePerRequestFilter;

/** Ferma il login di un'email che ha sbagliato troppe volte ({@link TentativiDiAccesso}), prima di guardare la password. */
class FiltroTentativi extends OncePerRequestFilter {

	static final String TROPPI_TENTATIVI = "Troppi tentativi: riprova fra 15 minuti.";

	private final TentativiDiAccesso tentativi;

	FiltroTentativi(TentativiDiAccesso tentativi) {
		this.tentativi = tentativi;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest richiesta, HttpServletResponse risposta, FilterChain catena)
			throws ServletException, IOException {
		if ("POST".equals(richiesta.getMethod()) && richiesta.getRequestURI().endsWith("/web/login")
				&& tentativi.bloccata(richiesta.getParameter("email"))) {
			RisposteErrore.scrivi(risposta, 429, TROPPI_TENTATIVI);
			return;
		}
		catena.doFilter(richiesta, risposta);
	}
}
