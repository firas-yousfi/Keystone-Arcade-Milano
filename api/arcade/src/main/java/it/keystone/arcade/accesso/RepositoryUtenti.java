package it.keystone.arcade.accesso;

import java.util.Locale;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Gli utenti di {@code accesso.utente}. Ci sono due modi di entrare e due gruppi di ruoli, come nella decisione
 * del 3/11 (M7 - T1): il connector (chiave più email) per {@code amministratore} e {@code commerciale}, che non
 * hanno password; il login web (email e password) per {@code staff} ed {@code espositore}.
 */
@Repository
public class RepositoryUtenti {

	private final JdbcClient jdbc;

	public RepositoryUtenti(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** L'utente attivo del connector con questa email: solo amministratore e commerciale. */
	public Optional<UtenteAutenticato> trovaAttivoDelConnector(String email) {
		return jdbc.sql("""
				SELECT nome, email, codice_ruolo
				  FROM accesso.utente
				 WHERE email = :email AND attivo AND codice_ruolo IN ('amministratore', 'commerciale')
				""")
				.param("email", normalizza(email))
				.query((riga, numero) -> UtenteAutenticato.delConnector(riga.getString("nome"),
						riga.getString("email"), riga.getString("codice_ruolo")))
				.optional();
	}

	/**
	 * L'utente attivo del login web con questa email, con l'impronta della sua password: solo staff ed
	 * espositore. Chi non ha un'impronta non può entrare dal web.
	 */
	public Optional<UtenteAutenticato> trovaAttivoPerLoginWeb(String email) {
		return jdbc.sql("""
				SELECT nome, email, codice_ruolo, id_espositore, deve_cambiare_password, password_hash
				  FROM accesso.utente
				 WHERE email = :email AND attivo AND codice_ruolo IN ('staff', 'espositore')
				   AND password_hash IS NOT NULL
				""")
				.param("email", normalizza(email))
				.query((riga, numero) -> new UtenteAutenticato(riga.getString("nome"), riga.getString("email"),
						riga.getString("codice_ruolo"), riga.getString("id_espositore"),
						riga.getBoolean("deve_cambiare_password"), riga.getString("password_hash")))
				.optional();
	}

	/** Scrive la nuova impronta e toglie l'obbligo di cambiare la password. Restituisce le righe cambiate (0 o 1). */
	public int cambiaPassword(String email, String nuovaImpronta) {
		return jdbc.sql("""
				UPDATE accesso.utente
				   SET password_hash = :impronta, deve_cambiare_password = false
				 WHERE email = :email AND attivo AND codice_ruolo IN ('staff', 'espositore')
				""")
				.param("impronta", nuovaImpronta)
				.param("email", normalizza(email))
				.update();
	}

	/** Nel database le email sono sempre in minuscolo. */
	private static String normalizza(String email) {
		return email.strip().toLowerCase(Locale.ROOT);
	}
}
