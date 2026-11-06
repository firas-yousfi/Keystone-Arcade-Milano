package it.keystone.arcade;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Le impostazioni segrete dell'API: non stanno nel repository, arrivano dall'ambiente. Se una manca o è
 * vuota l'applicazione non parte.
 *
 * In {@code application.properties} le due variabili hanno un valore predefinito vuoto ({@code ${NOME:}}) di
 * proposito: senza, quando la variabile manca Spring lascia nel valore il testo {@code ${NOME}} e quel testo
 * sarebbe diventato la chiave valida.
 *
 * @param chiaveApi  la chiave condivisa del connector, variabile {@code ARCADE_CHIAVE_API}
 * @param dbPassword la password di {@code ruolo_api} nel database, variabile {@code ARCADE_DB_PASSWORD}
 */
@Validated
@ConfigurationProperties("arcade")
public record ProprietaArcade(
		@NotBlank(message = "manca la variabile d'ambiente ARCADE_CHIAVE_API (la chiave dell'API)") String chiaveApi,
		@NotBlank(message = "manca la variabile d'ambiente ARCADE_DB_PASSWORD (la password di ruolo_api)") String dbPassword) {
}
