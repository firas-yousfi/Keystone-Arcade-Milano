package it.keystone.arcade.accesso;

/**
 * L'utente che sta chiamando l'API, preso da {@code accesso.utente} dall'email dell'header
 * {@code X-Utente-Email}. Il ruolo lo decide il database, mai l'app.
 *
 * @param idEspositore l'espositore dell'utente: c'è solo per il ruolo {@code espositore}
 */
public record UtenteAutenticato(String nome, String email, String ruolo, String idEspositore) {
}
