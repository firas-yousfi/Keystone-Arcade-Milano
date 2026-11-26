package it.keystone.arcade.accesso;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * L'utente che sta chiamando l'API, preso da {@code accesso.utente}. Il ruolo lo decide il database, mai l'app.
 *
 * Ci si arriva in due modi: dal connector (chiave più email: solo {@code amministratore} e {@code commerciale})
 * oppure dal login web con email e password (staff ed espositore, e dal 26/11 anche amministratore e commerciale che
 * hanno una password, per la pagina Gestione). Nel secondo
 * caso l'utente resta in sessione, e per questo è serializzabile; l'impronta della password serve solo al
 * controllo del login e si cancella subito dopo ({@link #eraseCredentials()}).
 *
 * Finché {@code deve_cambiare_password} è vero (password temporanea) l'utente non ha il suo ruolo ma solo
 * l'autorità {@link #PASSWORD_DA_CAMBIARE}: può cambiare la password, uscire e chiedere chi è.
 */
public final class UtenteAutenticato implements UserDetails, CredentialsContainer {

	/** Autorità di chi deve ancora cambiare la password temporanea. */
	public static final String PASSWORD_DA_CAMBIARE = "PASSWORD_DA_CAMBIARE";

	@Serial
	private static final long serialVersionUID = 1L;

	private final String nome;
	private final String email;
	private final String ruolo;
	private final String idEspositore;
	private final boolean deveCambiarePassword;
	private String impronta;
	/** Vero se è entrato con la chiave del connector: allora non apre la pagina Gestione. */
	private boolean connector;

	/**
	 * @param idEspositore l'espositore dell'utente: c'è solo per il ruolo {@code espositore}
	 * @param impronta     l'impronta della password, solo per il login web
	 */
	public UtenteAutenticato(String nome, String email, String ruolo, String idEspositore,
			boolean deveCambiarePassword, String impronta) {
		this.nome = nome;
		this.email = email;
		this.ruolo = ruolo;
		this.idEspositore = idEspositore;
		this.deveCambiarePassword = deveCambiarePassword;
		this.impronta = impronta;
	}

	/** Un utente del connector: nessuna password, nessun cambio da fare. */
	public static UtenteAutenticato delConnector(String nome, String email, String ruolo) {
		var utente = new UtenteAutenticato(nome, email, ruolo, null, false, null);
		utente.connector = true;
		return utente;
	}

	public boolean arrivaDalConnector() {
		return connector;
	}

	public String nome() {
		return nome;
	}

	public String email() {
		return email;
	}

	public String ruolo() {
		return ruolo;
	}

	public String idEspositore() {
		return idEspositore;
	}

	public boolean deveCambiarePassword() {
		return deveCambiarePassword;
	}

	/** Lo stesso utente dopo il cambio della password: ha di nuovo il suo ruolo e nessuna impronta in memoria. */
	public UtenteAutenticato conPasswordCambiata() {
		return new UtenteAutenticato(nome, email, ruolo, idEspositore, false, null);
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority(deveCambiarePassword ? PASSWORD_DA_CAMBIARE : "ROLE_" + ruolo));
	}

	@Override
	public String getPassword() {
		return impronta;
	}

	@Override
	public String getUsername() {
		return email;
	}

	@Override
	public void eraseCredentials() {
		this.impronta = null;
	}

	/** Mai l'impronta della password nei log. */
	@Override
	public String toString() {
		return "UtenteAutenticato[email=" + email + ", ruolo=" + ruolo + "]";
	}
}
