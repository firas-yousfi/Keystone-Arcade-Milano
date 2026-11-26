package it.keystone.arcade.accesso;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * Il conto delle password sbagliate al login web: dopo {@link #MASSIMO} errori in {@link #FINESTRA} sulla stessa email,
 * quell'email aspetta. Serve da quando amministratore e commerciale hanno una password (pagina Gestione). Il conto sta
 * in memoria: l'API è una sola istanza, e un riavvio lo azzera.
 */
@Component
public class TentativiDiAccesso {

	static final int MASSIMO = 5;
	static final Duration FINESTRA = Duration.ofMinutes(15);
	/** Oltre queste email in memoria si buttano quelle senza errori recenti: nessuno la riempie inventandone. */
	private static final int EMAIL_IN_MEMORIA = 10_000;

	private final Map<String, Deque<Instant>> errori = new ConcurrentHashMap<>();

	boolean bloccata(String email) {
		return email != null && recenti(chiave(email), Instant.now()) >= MASSIMO;
	}

	void sbagliato(String email) {
		if (email == null) {
			return;
		}
		Instant adesso = Instant.now();
		if (errori.size() >= EMAIL_IN_MEMORIA) {
			errori.keySet().removeIf(chiave -> recenti(chiave, adesso) == 0);
		}
		errori.compute(chiave(email), (chiave, istanti) -> {
			Deque<Instant> lista = istanti == null ? new ArrayDeque<>() : istanti;
			lista.addLast(adesso);
			while (lista.size() > MASSIMO) {
				lista.removeFirst();
			}
			return lista;
		});
	}

	void riuscito(String email) {
		if (email != null) {
			errori.remove(chiave(email));
		}
	}

	/** Dimentica tutto: lo usano le prove. */
	public void azzera() {
		errori.clear();
	}

	private int recenti(String chiave, Instant adesso) {
		int[] quanti = { 0 };
		errori.computeIfPresent(chiave, (k, istanti) -> {
			istanti.removeIf(istante -> istante.isBefore(adesso.minus(FINESTRA)));
			quanti[0] = istanti.size();
			return istanti.isEmpty() ? null : istanti;
		});
		return quanti[0];
	}

	private static String chiave(String email) {
		return email.strip().toLowerCase(Locale.ROOT);
	}
}
