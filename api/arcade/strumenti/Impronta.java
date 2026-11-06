import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Calcola l'impronta bcrypt di una password, nel formato {bcrypt}... che l'API si aspetta in
 * accesso.utente.password_hash. La password arriva dalla prima riga dell'input (così non compare mai sulla riga di
 * comando); il costo è il primo argomento (predefinito 12, come l'API). Lo usa crea-utente.sh.
 *
 * Si lancia con la sola libreria spring-security-crypto, senza Maven:
 * java -cp spring-security-crypto.jar:commons-logging.jar Impronta.java 12
 */
public class Impronta {

	public static void main(String[] argomenti) throws Exception {
		int costo = argomenti.length > 0 ? Integer.parseInt(argomenti[0]) : 12;
		String password = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)).readLine();
		if (password == null || password.isEmpty()) {
			System.err.println("Manca la password sull'input");
			System.exit(1);
		}
		System.out.print("{bcrypt}" + new BCryptPasswordEncoder(costo).encode(password));
	}
}
