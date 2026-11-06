package it.keystone.arcade.accesso;

import it.keystone.arcade.ProprietaArcade;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

/**
 * La sicurezza dell'API del connector: senza sessioni, senza moduli di login, con il filtro della chiave.
 * Il login delle pagine web (staff ed espositori) si aggiunge in M7 - T3.
 */
@Configuration
@EnableWebSecurity
class ConfigurazioneSicurezza {

	static final String NON_AUTENTICATO = "Non autenticato: manca la chiave o l'utente.";
	static final String RUOLO_NON_AMMESSO = "Il tuo ruolo non può fare questa operazione.";

	@Bean
	SecurityFilterChain catenaDellApi(HttpSecurity http, ProprietaArcade proprieta, RepositoryUtenti utenti)
			throws Exception {
		http
				// Nessun cookie e nessuna sessione: l'API non conserva niente fra una richiesta e l'altra.
				.csrf(csrf -> csrf.disable())
				.sessionManagement(sessione -> sessione.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(regole -> regole
						.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
						// Matrice ruolo × dato (M1 - T3) e schede di operazioni-api.md: quali ruoli, quali chiamate.
						.requestMatchers("/api/listino", "/api/stand", "/api/espositori")
						.hasAnyRole("amministratore", "commerciale")
						.anyRequest().authenticated())
				.exceptionHandling(errori -> errori
						.authenticationEntryPoint((richiesta, risposta, eccezione) -> RisposteErrore.scrivi(risposta,
								401, NON_AUTENTICATO))
						.accessDeniedHandler((richiesta, risposta, eccezione) -> RisposteErrore.scrivi(risposta, 403,
								RUOLO_NON_AMMESSO)))
				.addFilterBefore(new FiltroChiaveApi(proprieta.chiaveApi(), utenti), AuthorizationFilter.class);
		return http.build();
	}

	/**
	 * Questa API non ha password da controllare. Definire il gestore evita che Spring crei un utente di prova
	 * con una password casuale scritta nel log.
	 */
	@Bean
	AuthenticationManager gestoreAutenticazione() {
		return autenticazione -> {
			throw new BadCredentialsException("L'API non accetta password.");
		};
	}
}
