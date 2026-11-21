package it.keystone.arcade;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Controlla una risposta dell'API contro la specifica OpenAPI 2.0 congelata (api/specifica/arcade-openapi-2.0.json):
 * il codice deve essere fra quelli dichiarati per l'operazione e il corpo deve avere la forma della sua definizione.
 *
 * È più severo di una validazione normale: un campo che la specifica non dichiara è un errore (così un nome
 * sbagliato, un campo di troppo o un dato personale che non doveva uscire vengono trovati), e un valore nullo è
 * un errore (la specifica non dichiara campi nulli: i campi vuoti si omettono).
 */
final class ValidatoreSpecifica {

	private static final JsonMapper MAPPER = JsonMapper.builder().build();

	private final JsonNode specifica;

	ValidatoreSpecifica() {
		String percorso = System.getenv("ARCADE_SPECIFICA");
		Path file = Path.of(percorso == null || percorso.isBlank() ? "../specifica/arcade-openapi-2.0.json" : percorso);
		try {
			this.specifica = MAPPER.readTree(Files.readString(file, StandardCharsets.UTF_8));
		} catch (IOException e) {
			throw new IllegalStateException("Non riesco a leggere la specifica " + file.toAbsolutePath(), e);
		}
	}

	/**
	 * @param metodo   {@code get}, {@code post}...
	 * @param percorso come nella specifica, per esempio {@code /api/listino}
	 * @return gli errori trovati: vuoto se la risposta è conforme
	 */
	List<String> controlla(String metodo, String percorso, int codice, String corpo) {
		List<String> errori = new ArrayList<>();
		JsonNode operazione = specifica.path("paths").path(percorso).path(metodo);
		if (operazione.isMissingNode()) {
			errori.add("la specifica non ha " + metodo.toUpperCase() + " " + percorso);
			return errori;
		}
		JsonNode risposta = operazione.path("responses").path(String.valueOf(codice));
		if (risposta.isMissingNode()) {
			errori.add("la specifica non prevede il codice " + codice + " per " + metodo.toUpperCase() + " " + percorso);
			return errori;
		}
		risposta = risolvi(risposta);
		JsonNode schema = risposta.path("schema");
		if (schema.isMissingNode()) {
			return errori; // nessun corpo dichiarato
		}
		JsonNode valore;
		try {
			valore = MAPPER.readTree(corpo);
		} catch (RuntimeException e) {
			errori.add("il corpo non è JSON: " + e.getMessage());
			return errori;
		}
		verifica(valore, schema, "$", errori);
		return errori;
	}

	/** La specifica intera, per le prove che ne controllano la forma (versione, parametri, sicurezza). */
	JsonNode specifica() {
		return specifica;
	}

	/** Segue un {@code $ref} locale; un nodo senza riferimento resta com'è. */
	JsonNode risolvi(JsonNode nodo) {
		JsonNode rif = nodo.get("$ref");
		if (rif == null) {
			return nodo;
		}
		String[] parti = rif.asString().substring(2).split("/"); // "#/definitions/Utente" -> definitions, Utente
		JsonNode destinazione = specifica;
		for (String parte : parti) {
			destinazione = destinazione.path(parte);
		}
		if (destinazione.isMissingNode()) {
			throw new IllegalStateException("riferimento non risolto nella specifica: " + rif.asString());
		}
		return risolvi(destinazione);
	}

	private void verifica(JsonNode valore, JsonNode schemaGrezzo, String posto, List<String> errori) {
		JsonNode schema = risolvi(schemaGrezzo);
		String tipo = schema.path("type").asString("");
		if (valore.isNull()) {
			errori.add(posto + ": valore nullo (la specifica non dichiara campi nulli: va omesso)");
			return;
		}
		switch (tipo) {
			case "object" -> verificaOggetto(valore, schema, posto, errori);
			case "array" -> {
				if (!valore.isArray()) {
					errori.add(posto + ": doveva essere una lista");
					return;
				}
				int indice = 0;
				for (JsonNode elemento : valore) {
					verifica(elemento, schema.path("items"), posto + "[" + indice++ + "]", errori);
				}
			}
			case "string" -> verificaTesto(valore, schema, posto, errori);
			case "integer" -> {
				if (!valore.isIntegralNumber()) {
					errori.add(posto + ": doveva essere un intero, è " + valore);
				}
			}
			case "number" -> {
				if (!valore.isNumber()) {
					errori.add(posto + ": doveva essere un numero, è " + valore);
				}
			}
			case "boolean" -> {
				if (!valore.isBoolean()) {
					errori.add(posto + ": doveva essere vero o falso, è " + valore);
				}
			}
			default -> errori.add(posto + ": tipo non gestito dal validatore: '" + tipo + "'");
		}
	}

	private void verificaOggetto(JsonNode valore, JsonNode schema, String posto, List<String> errori) {
		if (!valore.isObject()) {
			errori.add(posto + ": doveva essere un oggetto");
			return;
		}
		JsonNode proprieta = schema.path("properties");
		for (Map.Entry<String, JsonNode> campo : valore.properties()) {
			if (!proprieta.has(campo.getKey())) {
				errori.add(posto + "." + campo.getKey() + ": campo non previsto dalla specifica");
			} else {
				verifica(campo.getValue(), proprieta.get(campo.getKey()), posto + "." + campo.getKey(), errori);
			}
		}
		for (JsonNode richiesto : schema.path("required")) {
			if (!valore.has(richiesto.asString())) {
				errori.add(posto + ": manca il campo obbligatorio " + richiesto.asString());
			}
		}
	}

	private void verificaTesto(JsonNode valore, JsonNode schema, String posto, List<String> errori) {
		if (!valore.isString()) {
			errori.add(posto + ": doveva essere un testo, è " + valore);
			return;
		}
		String testo = valore.asString();
		JsonNode ammessi = schema.path("enum");
		if (ammessi.isArray()) {
			boolean trovato = false;
			for (JsonNode ammesso : ammessi) {
				trovato |= ammesso.asString().equals(testo);
			}
			if (!trovato) {
				errori.add(posto + ": '" + testo + "' non è fra i valori ammessi " + ammessi);
			}
		}
		String formato = schema.path("format").asString("");
		try {
			switch (formato) {
				case "date" -> LocalDate.parse(testo);
				case "date-time" -> OffsetDateTime.parse(testo);
				case "email" -> {
					if (!testo.matches("[^@\\s]+@[^@\\s]+")) {
						throw new IllegalArgumentException("non è un'email");
					}
				}
				default -> {
				}
			}
		} catch (RuntimeException e) {
			errori.add(posto + ": '" + testo + "' non è nel formato " + formato);
		}
	}
}
