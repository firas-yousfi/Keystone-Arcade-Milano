package it.keystone.arcade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Le pagine statiche (cruscotto, portale, scansione, gestione) sono pubbliche: non contengono dati, che arrivano solo dalle
 * chiamate dell'API con i loro controlli (decisione sulla tecnologia delle pagine web, M7 - T3). Il file
 * {@code static/prova.html} è solo dei test.
 */
class PagineStaticheTest extends ProvaBase {

	@Test
	void unaPaginaStatica_siApreSenzaEntrare() throws Exception {
		MvcResult esito = mvc.perform(get("/prova.html")).andReturn();
		assertThat(esito.getResponse().getStatus()).isEqualTo(200);
		assertThat(corpo(esito)).contains("Una pagina statica di prova");
		assertThat(esito.getResponse().getHeaders("Set-Cookie")).as("nessun cookie").isEmpty();
	}

	@Test
	void lePagine_siApronoSenzaEntrare_eNonContengonoDati() throws Exception {
		for (String indirizzo : new String[] { "/accedi.html", "/portale.html", "/cruscotto.html", "/css/arcade.css",
				"/css/cruscotto.css", "/js/api.js", "/js/accedi.js", "/js/portale.js", "/js/cruscotto.js", "/js/curve.js",
				"/scansione.html", "/css/scansione.css", "/js/scansione.js", "/gestione.html", "/css/gestione.css",
				"/js/gestione.js", "/css/tema-f.css" }) {
			MvcResult esito = mvc.perform(get(indirizzo)).andReturn();
			assertThat(esito.getResponse().getStatus()).as(indirizzo).isEqualTo(200);
			// Nessun codice di stand e nessun indirizzo email scritto nei file: arriva tutto dalle chiamate.
			assertThat(corpo(esito)).as(indirizzo).doesNotContainPattern("P[123]-[A-C]\\d\\d")
					.doesNotContainPattern("@[a-z0-9-]+\\.[a-z]{2,}");
			// Niente da indirizzi esterni a runtime (decisione sulle pagine web, M7 - T3).
			assertThat(corpo(esito)).as(indirizzo).doesNotContain("http://").doesNotContain("https://");
		}
	}

	@Test
	void laLibreriaDelQr_arrivaDalProgetto_conLaSuaLicenza() throws Exception {
		// La pagina di scansione (M7 - T9) non carica niente da fuori: jsQR è copiata nel progetto, com'è stata pubblicata.
		// Non sta nell'elenco qui sopra perché è di altri (un suo commento cita un indirizzo).
		MvcResult libreria = mvc.perform(get("/js/librerie/jsQR.js")).andReturn();
		assertThat(libreria.getResponse().getStatus()).isEqualTo(200);
		assertThat(corpo(libreria)).contains("jsQR");
		MvcResult licenza = mvc.perform(get("/js/librerie/jsQR-LICENSE.txt")).andReturn();
		assertThat(licenza.getResponse().getStatus()).isEqualTo(200);
		assertThat(corpo(licenza)).contains("Apache License");
		assertThat(corpo(mvc.perform(get("/scansione.html")).andReturn())).contains("js/librerie/jsQR.js");
	}

	@Test
	void l_apiResta_chiusa_senzaEntrare() throws Exception {
		assertThat(mvc.perform(get("/api/io")).andReturn().getResponse().getStatus()).isEqualTo(401);
		assertThat(mvc.perform(get("/web/sessione")).andReturn().getResponse().getStatus()).isEqualTo(401);
	}

	@Test
	void sullePagineStatichesiPuoSoloLeggere() throws Exception {
		// La regola pubblica vale per le GET: un POST sullo stesso percorso chiede di entrare.
		MvcResult esito = mvc.perform(post("/prova.html")).andReturn();
		assertThat(esito.getResponse().getStatus()).isEqualTo(401);
	}

	/** I fogli di stile collegati da una pagina, nell'ordine in cui il browser li applica. */
	private List<String> fogliDiStile(String pagina) throws Exception {
		Matcher link = Pattern.compile("<link rel=\"stylesheet\" href=\"([^\"]+)\">")
				.matcher(corpo(mvc.perform(get(pagina)).andReturn()));
		List<String> fogli = new ArrayList<>();
		while (link.find()) {
			fogli.add(link.group(1));
		}
		return fogli;
	}

	@Test
	void lePagineInterne_caricanoIlTemaF_perUltimo() throws Exception {
		// Tema F per le pagine interne (M9 - T28): tema-f.css ridefinisce le variabili di arcade.css e dei CSS delle
		// pagine, quindi deve arrivare dopo tutti; arcade.css resta il primo.
		for (String pagina : new String[] { "/accedi.html", "/gestione.html", "/portale.html", "/cruscotto.html",
				"/scansione.html" }) {
			List<String> fogli = fogliDiStile(pagina);
			assertThat(fogli).as(pagina).first().isEqualTo("css/arcade.css");
			assertThat(fogli).as(pagina).last().isEqualTo("css/tema-f.css");
			assertThat(fogli).as(pagina).containsOnlyOnce("css/tema-f.css");
		}
	}

	@Test
	void ilTemaF_eSoloScuro_eSenzaAnimazioni() throws Exception {
		String tema = corpo(mvc.perform(get("/css/tema-f.css")).andReturn());
		assertThat(tema).contains("color-scheme: dark");
		// Niente tema chiaro, niente movimento, niente sfocature e niente da fuori (caratteri o immagini).
		assertThat(tema).doesNotContain("prefers-color-scheme").doesNotContain("@keyframes").doesNotContain("animation")
				.doesNotContain("transition").doesNotContain("backdrop-filter").doesNotContain("@import")
				.doesNotContain("url(");
	}

	@Test
	void laHomePubblica_nonUsaIlTemaDellePagineInterne() throws Exception {
		// La home ha la sua grafica F (affollamento.css): il tema delle pagine interne non la tocca.
		assertThat(fogliDiStile("/index.html")).isNotEmpty().doesNotContain("css/tema-f.css", "css/arcade.css");
	}
}
