package it.keystone.arcade.accesso;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Dà al controllo del login l'utente web (staff o espositore) con la sua impronta. Un utente che non c'è, è
 * disattivato, non ha una password o ha un altro ruolo non si distingue da una password sbagliata: il login
 * risponde sempre allo stesso modo.
 */
@Service
class ServizioUtentiWeb implements UserDetailsService {

	private final RepositoryUtenti utenti;

	ServizioUtentiWeb(RepositoryUtenti utenti) {
		this.utenti = utenti;
	}

	@Override
	public UtenteAutenticato loadUserByUsername(String email) throws UsernameNotFoundException {
		return utenti.trovaAttivoPerLoginWeb(email)
				.orElseThrow(() -> new UsernameNotFoundException("Nessun utente web con questa email"));
	}
}
