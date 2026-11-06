package it.keystone.arcade.accesso;

import java.util.Locale;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RepositoryUtenti {

	private final JdbcClient jdbc;

	public RepositoryUtenti(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** L'utente attivo con questa email. Nel database le email sono sempre in minuscolo. */
	public Optional<UtenteAutenticato> trovaAttivoPerEmail(String email) {
		return jdbc.sql("""
				SELECT nome, email, codice_ruolo, id_espositore
				  FROM accesso.utente
				 WHERE email = :email AND attivo
				""")
				.param("email", email.strip().toLowerCase(Locale.ROOT))
				.query((riga, numero) -> new UtenteAutenticato(riga.getString("nome"), riga.getString("email"),
						riga.getString("codice_ruolo"), riga.getString("id_espositore")))
				.optional();
	}
}
