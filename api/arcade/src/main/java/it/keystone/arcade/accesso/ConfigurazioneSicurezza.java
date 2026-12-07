package it.keystone.arcade.accesso;

import java.util.Map;
import java.util.Set;

import it.keystone.arcade.ProprietaArcade;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authorization.AuthorityAuthorizationManager;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.savedrequest.NullRequestCache;

import tools.jackson.databind.json.JsonMapper;

/**
 * La sicurezza dell'API. Due modi di entrare, per due gruppi di ruoli (decisione del 3/11, M7 - T1):
 *
 * <ul>
 * <li><b>Connector</b> (Power Apps e Power Automate): chiave condivisa e email, a ogni richiesta, senza sessione né
 * cookie. Solo {@code amministratore} e {@code commerciale} (vedi {@link FiltroChiaveApi}).</li>
 * <li><b>Login web</b> (cruscotto, portale e Gestione): email e password su {@code POST /web/login}, poi una sessione
 * con un cookie, per chi ha una password. Amministratore e commerciale possono averne una dal 26/11, per la pagina
 * Gestione ({@code /web/gestione/**}), che la chiave del connector non apre. Le richieste che cambiano qualcosa portano anche il token
 * CSRF, che la pagina legge dal cookie {@code XSRF-TOKEN} e rimanda nell'intestazione {@code X-XSRF-TOKEN}.</li>
 * </ul>
 *
 * I varchi e il simulatore non sono utenti: mandano le letture a {@code POST /api/ingressi} con una chiave loro, che
 * apre solo quella chiamata (vedi {@link FiltroChiaveVarchi}).
 *
 * Chi ha una password temporanea ({@code deve_cambiare_password}) non ha il suo ruolo ma solo l'autorità
 * {@link UtenteAutenticato#PASSWORD_DA_CAMBIARE}: può cambiare la password, uscire e chiedere chi è.
 */
@Configuration
@EnableWebSecurity
class ConfigurazioneSicurezza {

	static final String NON_AUTENTICATO = "Non autenticato: manca la chiave o l'utente.";
	static final String RUOLO_NON_AMMESSO = "Il tuo ruolo non può fare questa operazione.";
	static final String PASSWORD_DA_CAMBIARE = "Devi cambiare la password prima di continuare.";
	static final String SOLO_ESPOSITORI = "Questa pagina è solo per gli espositori.";
	static final String RICHIESTA_NON_VALIDA = "Richiesta non valida: ricarica la pagina e riprova.";
	static final String CREDENZIALI_SBAGLIATE = "Email o password sbagliate.";
	static final String NOME_COOKIE_SESSIONE = "ARCADE_SESSIONE";

	@Bean
	SecurityFilterChain catenaDellApi(HttpSecurity http, ProprietaArcade proprieta, RepositoryUtenti utenti,
			SecurityContextRepository archivioContesto, AuthenticationManager gestoreAutenticazione,
			TentativiDiAccesso tentativi, JsonMapper json) throws Exception {

		var archivioCsrf = CookieCsrfTokenRepository.withHttpOnlyFalse();
		archivioCsrf.setCookieCustomizer(cookie -> cookie.secure(proprieta.cookieSicuro()).sameSite("Strict"));

		http
				.authenticationManager(gestoreAutenticazione)
				.securityContext(contesto -> contesto.securityContextRepository(archivioContesto))
				// Nessuna richiesta salvata in sessione: una risposta 401 non deve creare un cookie di sessione.
				.requestCache(cache -> cache.requestCache(new NullRequestCache()))
				// La CSRF protegge chi si identifica con un cookie. Non serve a chi manda la chiave del connector
				// (un'altra pagina non può far mandare quell'intestazione al browser) né a chi non ha il cookie
				// di sessione (non c'è niente da sfruttare). Il login invece la richiede sempre.
				.csrf(csrf -> csrf
						.csrfTokenRepository(archivioCsrf)
						.csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
						.ignoringRequestMatchers(
								richiesta -> FiltroChiaveApi.portaLaChiave(richiesta) || (!haCookieDiSessione(richiesta)
										&& !richiesta.getRequestURI().endsWith("/web/login"))))
				.authorizeHttpRequests(regole -> regole
						.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
						// Le pagine statiche (cruscotto, portale, scansione) sono pubbliche: non contengono dati, che
						// arrivano solo dalle chiamate dell'API, e queste hanno i loro controlli.
						.requestMatchers(HttpMethod.GET, "/", "/*.html", "/css/**", "/js/**", "/immagini/**",
								"/favicon.ico")
						.permitAll()
						// Il login web. Cambiare la password e chiedere chi si è vogliono una sessione; per uscire basta
						// poter chiamare.
						.requestMatchers(HttpMethod.POST, "/web/login", "/web/logout").permitAll()
						// La visita a uno stand (M7 - T7): la pagina di scansione e il simulatore non hanno un utente.
						// Il controllo è nell'operazione (stand noto, biglietto entrato quel giorno).
						.requestMatchers(HttpMethod.POST, "/api/visite").permitAll()
						// Le letture dei varchi e del simulatore (M7 - T4): solo con la chiave dei varchi, che non è di
						// nessun utente e non apre nient'altro.
						.requestMatchers(HttpMethod.POST, "/api/ingressi").hasRole(FiltroChiaveVarchi.RUOLO)
						.requestMatchers(HttpMethod.GET, "/web/sessione").authenticated()
						.requestMatchers(HttpMethod.POST, "/web/password").authenticated()
						// La matrice ruolo × dato (M1 - T3) e la colonna «Chi può chiamarla» di operazioni-api.md.
						// Le regole ci sono anche per le operazioni che arrivano con le task successive: così quando
						// compaiono sono già protette.
						.requestMatchers(HttpMethod.GET, "/api/io").authenticated()
						.requestMatchers(HttpMethod.POST, "/api/contratti/*/approvazione")
						.access(ancoraInServizio(utenti, "amministratore"))
						.requestMatchers("/api/listino", "/api/stand", "/api/espositori", "/api/preventivi",
								"/api/contratti", "/api/contratti/**", "/api/anomalie", "/api/anomalie/**")
						.access(ancoraInServizio(utenti, "amministratore", "commerciale"))
						// La pagina pubblica dell'affollamento (M9 - T22): pubblica perché la apre chi va in fiera. Dà solo
						// il livello di ogni padiglione, mai persone, capienze, percentuali, soglia o picco; senza il ruolo
						// di amministratore o staff sempre i dati reali di oggi (lo decide ControllerAffollamento). Vale
						// solo per la GET: /api/presenze e /api/presenze/andamento restano chiuse qui sotto.
						.requestMatchers(HttpMethod.GET, "/api/affollamento").permitAll()
						.requestMatchers("/api/presenze", "/api/presenze/**").hasAnyRole("amministratore", "staff")
						// La pagina Gestione (26/11): solo con la sessione del login web, mai con la chiave del connector. Il
						// commerciale carica il listino, il resto è dell'amministratore.
						.requestMatchers("/web/gestione/listino/**")
						.access(dallaPaginaGestione(utenti, "amministratore", "commerciale"))
						.requestMatchers("/web/gestione/**").access(dallaPaginaGestione(utenti, "amministratore"))
						.requestMatchers("/api/espositori/me/**").hasRole("espositore")
						.anyRequest().authenticated())
				.formLogin(login -> login
						.loginPage("/accedi.html")
						.loginProcessingUrl("/web/login")
						.usernameParameter("email")
						.passwordParameter("password")
						.successHandler((richiesta, risposta, autenticazione) -> {
							tentativi.riuscito(richiesta.getParameter("email"));
							// Il login cancella il token CSRF: ne nasce subito uno nuovo, così la pagina può
							// continuare senza una richiesta in più.
							CsrfToken token = (CsrfToken) richiesta.getAttribute(CsrfToken.class.getName());
							if (token != null) {
								token.getToken();
							}
							RisposteErrore.scriviJson(risposta, 200, json.writeValueAsString(
									ControllerAccessoWeb.RispostaSessione.di((UtenteAutenticato) autenticazione.getPrincipal())));
						})
						// Password sbagliata, utente sconosciuto, disattivato o di un altro tipo: la stessa risposta.
						.failureHandler((richiesta, risposta, eccezione) -> {
							tentativi.sbagliato(richiesta.getParameter("email"));
							RisposteErrore.scrivi(risposta, 401, CREDENZIALI_SBAGLIATE);
						}))
				.logout(logout -> logout
						.logoutUrl("/web/logout")
						.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT))
						.deleteCookies(NOME_COOKIE_SESSIONE))
				.exceptionHandling(errori -> errori
						.authenticationEntryPoint((richiesta, risposta, eccezione) -> RisposteErrore.scrivi(risposta,
								401, NON_AUTENTICATO))
						.accessDeniedHandler((richiesta, risposta, eccezione) -> RisposteErrore.scrivi(risposta, 403,
								eccezione instanceof CsrfException ? RICHIESTA_NON_VALIDA
										: devePrimaCambiarePassword() ? PASSWORD_DA_CAMBIARE
												: richiesta.getRequestURI().startsWith("/api/espositori/me/") ? SOLO_ESPOSITORI
														: RUOLO_NON_AMMESSO)))
				.addFilterBefore(new FiltroChiaveApi(proprieta.chiaveApi(), utenti), AuthorizationFilter.class)
				.addFilterBefore(new FiltroTentativi(tentativi), UsernamePasswordAuthenticationFilter.class)
				.addFilterBefore(new FiltroChiaveVarchi(proprieta.chiaveVarchi()), AuthorizationFilter.class)
				.addFilterAfter(new FiltroCookieCsrf(), BasicAuthenticationFilter.class);
		return http.build();
	}

	/**
	 * Chi può usare la pagina Gestione: un utente entrato dal web (mai con la chiave del connector), con la password
	 * già cambiata, che nel database è ancora attivo e con uno di questi ruoli. Si rilegge il database a ogni
	 * richiesta: chi viene disattivato o cambia ruolo perde subito la pagina, anche con la sessione aperta.
	 */
	private static AuthorizationManager<RequestAuthorizationContext> dallaPaginaGestione(RepositoryUtenti utenti,
			String... ruoli) {
		Set<String> ammessi = Set.of(ruoli);
		return (autenticazione, contesto) -> {
			Authentication chi = autenticazione.get();
			boolean ammesso = chi != null && chi.getPrincipal() instanceof UtenteAutenticato utente
					&& !utente.arrivaDalConnector() && !utente.deveCambiarePassword()
					&& utenti.trovaAttivoPerLoginWeb(utente.email()).filter(ora -> ammessi.contains(ora.ruolo())).isPresent();
			return new AuthorizationDecision(ammesso);
		};
	}

	/**
	 * Le operazioni di vendita, che dal 26/11 si possono chiamare anche con la sessione del login web di
	 * amministratore o commerciale: chi è entrato dal web si rilegge nel database a ogni richiesta, così chi viene
	 * disattivato o cambia ruolo le perde subito. Il connector si rilegge già a ogni richiesta ({@link FiltroChiaveApi}).
	 */
	private static AuthorizationManager<RequestAuthorizationContext> ancoraInServizio(RepositoryUtenti utenti,
			String... ruoli) {
		var perRuolo = AuthorityAuthorizationManager.<RequestAuthorizationContext>hasAnyRole(ruoli);
		return (autenticazione, contesto) -> {
			Authentication chi = autenticazione.get();
			if (chi != null && chi.getPrincipal() instanceof UtenteAutenticato utente && !utente.arrivaDalConnector()
					&& utenti.trovaAttivoPerLoginWeb(utente.email()).filter(ora -> ora.ruolo().equals(utente.ruolo()))
							.isEmpty()) {
				return new AuthorizationDecision(false);
			}
			return perRuolo.authorize(autenticazione, contesto);
		};
	}

	/**
	 * Dove si salva chi è entrato dal web: nella sessione. Lo usa anche il cambio della password, che deve
	 * aggiornare l'utente in sessione.
	 */
	@Bean
	SecurityContextRepository archivioContesto() {
		return new DelegatingSecurityContextRepository(new RequestAttributeSecurityContextRepository(),
				new HttpSessionSecurityContextRepository());
	}

	/**
	 * Le password si salvano solo come impronte bcrypt, nel formato {@code {bcrypt}…} di Spring Security. È l'unico
	 * formato ammesso: un'impronta con un altro prefisso (per esempio {@code {noop}}, la password in chiaro) non
	 * viene mai accettata, anche se qualcuno la scrivesse nel database.
	 */
	@Bean
	PasswordEncoder codificatorePassword(ProprietaArcade proprieta) {
		var codificatore = new DelegatingPasswordEncoder("bcrypt",
				Map.of("bcrypt", new BCryptPasswordEncoder(proprieta.passwordCosto())));
		codificatore.setDefaultPasswordEncoderForMatches(new CodificatoreCheRifiutaTutto());
		return codificatore;
	}

	/**
	 * Il controllo della password del login. Definire il gestore evita anche che Spring crei un utente di prova con
	 * una password casuale scritta nel log. Con un utente sconosciuto la verifica fa comunque il lavoro di
	 * bcrypt, così il tempo di risposta non rivela quali email esistono.
	 */
	@Bean
	AuthenticationManager gestoreAutenticazione(ServizioUtentiWeb utentiWeb, PasswordEncoder codificatore) {
		var fornitore = new DaoAuthenticationProvider(utentiWeb);
		fornitore.setPasswordEncoder(codificatore);
		return new ProviderManager(fornitore);
	}

	private static boolean haCookieDiSessione(HttpServletRequest richiesta) {
		Cookie[] cookie = richiesta.getCookies();
		if (cookie != null) {
			for (Cookie c : cookie) {
				if (NOME_COOKIE_SESSIONE.equals(c.getName())) {
					return true;
				}
			}
		}
		return false;
	}

	private static boolean devePrimaCambiarePassword() {
		Authentication autenticazione = SecurityContextHolder.getContext().getAuthentication();
		if (autenticazione == null) {
			return false;
		}
		for (GrantedAuthority autorita : autenticazione.getAuthorities()) {
			if (UtenteAutenticato.PASSWORD_DA_CAMBIARE.equals(autorita.getAuthority())) {
				return true;
			}
		}
		return false;
	}

	/** Per un'impronta con un prefisso che non conosciamo: la password non corrisponde, mai un errore. */
	private static final class CodificatoreCheRifiutaTutto implements PasswordEncoder {

		@Override
		public String encode(CharSequence password) {
			throw new UnsupportedOperationException("Le password nuove si codificano solo con bcrypt");
		}

		@Override
		public boolean matches(CharSequence password, String impronta) {
			return false;
		}
	}
}
