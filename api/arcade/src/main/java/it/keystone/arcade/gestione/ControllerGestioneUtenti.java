package it.keystone.arcade.gestione;

import java.security.SecureRandom;
import java.sql.Types;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import it.keystone.arcade.accesso.UtenteAutenticato;
import it.keystone.arcade.errori.ErroreApi;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Gli utenti dalla pagina Gestione (risposta del cliente del 26/11: le persone vere si aggiungono dopo la consegna, e si
 * assegna loro un ruolo, senza toccare il sistema). Solo l'amministratore. La password temporanea si vede una volta
 * sola, nella risposta: nel database va solo l'impronta, e al primo accesso dal web si cambia. Il connector dell'app
 * non la usa. «Direzione» non è un ruolo: guarda Power BI (decisione del 4/11).
 */
@RestController
class ControllerGestioneUtenti {

	private static final Set<String> RUOLI = Set.of("amministratore", "commerciale", "staff", "espositore");
	private static final Set<String> RUOLI_CHE_VOGLIONO_LA_PASSWORD = Set.of("staff", "espositore");
	private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
	private static final int LUNGHEZZA_MASSIMA = 200;
	/** Senza i caratteri che a voce o su carta si confondono (0 O 1 l I). */
	private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
	private static final int CARATTERI_PASSWORD = 16;

	private static final String CAMPI = """
			SELECT id_utente, email, nome, codice_ruolo, id_espositore, attivo, password_hash IS NOT NULL AS ha_password,
			       deve_cambiare_password
			  FROM accesso.utente
			""";

	private final JdbcClient jdbc;
	private final PasswordEncoder codificatore;
	private final SecureRandom caso = new SecureRandom();

	ControllerGestioneUtenti(JdbcClient jdbc, PasswordEncoder codificatore) {
		this.jdbc = jdbc;
		this.codificatore = codificatore;
	}

	record Utente(long id, String email, String nome, String ruolo, String idEspositore, boolean attivo,
			boolean haPassword, boolean deveCambiarePassword, String passwordTemporanea) {

		Utente con(String temporanea) {
			return new Utente(id, email, nome, ruolo, idEspositore, attivo, haPassword, deveCambiarePassword, temporanea);
		}
	}

	record NuovoUtente(String email, String nome, String ruolo, String idEspositore) {
	}

	record ModificaUtente(String nome, String ruolo, String idEspositore, Boolean attivo) {
	}

	record PasswordNuova(String passwordTemporanea) {
	}

	@GetMapping("/web/gestione/utenti")
	List<Utente> elenco() {
		return jdbc.sql(CAMPI + " ORDER BY codice_ruolo, email").query(ControllerGestioneUtenti::utente).list();
	}

	@PostMapping("/web/gestione/utenti")
	@ResponseStatus(HttpStatus.CREATED)
	@Transactional
	Utente crea(@RequestBody NuovoUtente corpo) {
		String email = corpo.email() == null ? "" : corpo.email().strip().toLowerCase(Locale.ROOT);
		if (email.length() > LUNGHEZZA_MASSIMA || !EMAIL.matcher(email).matches()) {
			throw ErroreApi.datiNonValidi("Email non valida.");
		}
		String ruolo = ruoloValido(corpo.ruolo());
		String espositore = espositoreValido(ruolo, vuotoSeBianco(corpo.idEspositore()));
		String nome = nomeValido(corpo.nome());
		String temporanea = passwordCasuale();
		try {
			jdbc.sql("""
					INSERT INTO accesso.utente (email, nome, codice_ruolo, id_espositore, password_hash, deve_cambiare_password)
					VALUES (:email, :nome, :ruolo, :espositore, :impronta, true)
					""")
					.param("email", email)
					.param("nome", nome)
					.param("ruolo", ruolo)
					.param("espositore", espositore, Types.VARCHAR)
					.param("impronta", codificatore.encode(temporanea))
					.update();
		} catch (DuplicateKeyException esisteGia) {
			throw ErroreApi.conflitto("C'è già un utente con questa email.");
		}
		return jdbc.sql(CAMPI + " WHERE email = :email").param("email", email).query(ControllerGestioneUtenti::utente)
				.single().con(temporanea);
	}

	@PatchMapping("/web/gestione/utenti/{id}")
	@Transactional
	Utente modifica(@PathVariable("id") long id, @RequestBody ModificaUtente corpo,
			@AuthenticationPrincipal UtenteAutenticato chi) {
		Utente prima = perAggiornare(id);
		String ruolo = corpo.ruolo() == null ? prima.ruolo() : ruoloValido(corpo.ruolo());
		boolean attivo = corpo.attivo() == null ? prima.attivo() : corpo.attivo();
		if (prima.email().equals(chi.email()) && (!attivo || !ruolo.equals(prima.ruolo()))) {
			throw ErroreApi.conflitto("Non puoi disattivare né cambiare il ruolo del tuo utente.");
		}
		String chiesto = vuotoSeBianco(corpo.idEspositore());
		String espositore = ruolo.equals("espositore")
				? espositoreValido(ruolo, chiesto != null ? chiesto : prima.idEspositore())
				: espositoreValido(ruolo, chiesto);
		String nome = corpo.nome() == null ? prima.nome() : nomeValido(corpo.nome());

		// Staff ed espositori entrano solo con la password: chi non l'ha la riceve ora.
		String temporanea = !prima.haPassword() && RUOLI_CHE_VOGLIONO_LA_PASSWORD.contains(ruolo) ? passwordCasuale() : null;
		if (temporanea != null) {
			scriviPassword(id, temporanea);
		}
		jdbc.sql("""
				UPDATE accesso.utente SET nome = :nome, codice_ruolo = :ruolo, id_espositore = :espositore, attivo = :attivo
				 WHERE id_utente = :id
				""")
				.param("nome", nome)
				.param("ruolo", ruolo)
				.param("espositore", espositore, Types.VARCHAR)
				.param("attivo", attivo)
				.param("id", id)
				.update();
		return leggi(id).con(temporanea);
	}

	@PostMapping("/web/gestione/utenti/{id}/password")
	@Transactional
	PasswordNuova nuovaPassword(@PathVariable("id") long id, @AuthenticationPrincipal UtenteAutenticato chi) {
		if (perAggiornare(id).email().equals(chi.email())) {
			throw ErroreApi.conflitto("La tua password si cambia dalla pagina di accesso.");
		}
		String temporanea = passwordCasuale();
		scriviPassword(id, temporanea);
		return new PasswordNuova(temporanea);
	}

	private void scriviPassword(long id, String temporanea) {
		jdbc.sql("UPDATE accesso.utente SET password_hash = :impronta, deve_cambiare_password = true WHERE id_utente = :id")
				.param("impronta", codificatore.encode(temporanea))
				.param("id", id)
				.update();
	}

	private Utente perAggiornare(long id) {
		return jdbc.sql(CAMPI + " WHERE id_utente = :id FOR UPDATE").param("id", id)
				.query(ControllerGestioneUtenti::utente).optional()
				.orElseThrow(() -> ErroreApi.nonTrovato("Utente non trovato."));
	}

	private Utente leggi(long id) {
		return jdbc.sql(CAMPI + " WHERE id_utente = :id").param("id", id).query(ControllerGestioneUtenti::utente).single();
	}

	private static String ruoloValido(String ruolo) {
		if (ruolo == null || !RUOLI.contains(ruolo)) {
			throw ErroreApi.datiNonValidi("Il ruolo deve essere amministratore, commerciale, staff o espositore.");
		}
		return ruolo;
	}

	private String espositoreValido(String ruolo, String idEspositore) {
		if (!ruolo.equals("espositore")) {
			if (idEspositore != null) {
				throw ErroreApi.datiNonValidi("Solo un espositore si collega a un espositore.");
			}
			return null;
		}
		if (idEspositore == null) {
			throw ErroreApi.datiNonValidi("Un espositore va collegato al suo espositore.");
		}
		boolean esiste = jdbc.sql("SELECT EXISTS (SELECT 1 FROM commerciale.espositore WHERE id_espositore = :id)")
				.param("id", idEspositore).query(Boolean.class).single();
		if (!esiste) {
			throw ErroreApi.datiNonValidi("Espositore " + idEspositore + " non trovato.");
		}
		return idEspositore;
	}

	private static String nomeValido(String nome) {
		String pulito = vuotoSeBianco(nome);
		if (pulito == null || pulito.length() > LUNGHEZZA_MASSIMA) {
			throw ErroreApi.datiNonValidi("Il nome è obbligatorio.");
		}
		return pulito;
	}

	private static String vuotoSeBianco(String testo) {
		return testo == null || testo.isBlank() ? null : testo.strip();
	}

	private String passwordCasuale() {
		StringBuilder password = new StringBuilder(CARATTERI_PASSWORD);
		for (int i = 0; i < CARATTERI_PASSWORD; i++) {
			password.append(ALFABETO.charAt(caso.nextInt(ALFABETO.length())));
		}
		return password.toString();
	}

	private static Utente utente(java.sql.ResultSet riga, int numero) throws java.sql.SQLException {
		return new Utente(riga.getLong("id_utente"), riga.getString("email"), riga.getString("nome"),
				riga.getString("codice_ruolo"), riga.getString("id_espositore"), riga.getBoolean("attivo"),
				riga.getBoolean("ha_password"), riga.getBoolean("deve_cambiare_password"), null);
	}
}
