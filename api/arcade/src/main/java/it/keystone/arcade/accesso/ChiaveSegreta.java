package it.keystone.arcade.accesso;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Una chiave condivisa che arriva nell'intestazione {@code X-Api-Key}: quella del connector o quella dei varchi. Si
 * tiene solo l'impronta SHA-256, e il confronto è a tempo costante fra le impronte (così le lunghezze sono uguali).
 */
final class ChiaveSegreta {

	private final byte[] impronta;

	ChiaveSegreta(String chiave) {
		this.impronta = impronta(chiave);
	}

	boolean corrisponde(String chiaveArrivata) {
		return chiaveArrivata != null && MessageDigest.isEqual(impronta(chiaveArrivata), impronta);
	}

	private static byte[] impronta(String testo) {
		try {
			return MessageDigest.getInstance("SHA-256").digest(testo.getBytes(StandardCharsets.UTF_8));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 non disponibile", e);
		}
	}
}
