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
				"/js/gestione.js", "/css/tema-f.css", "/css/comune.css" }) {
			MvcResult esito = mvc.perform(get(indirizzo)).andReturn();
			assertThat(esito.getResponse().getStatus()).as(indirizzo).isEqualTo(200);
			// Nessun codice di stand e nessun indirizzo email scritto nei file: arriva tutto dalle chiamate.
			assertThat(corpo(esito)).as(indirizzo).doesNotContainPattern("P[123]-[A-C]\\d\\d")
					.doesNotContainPattern("@[a-z0-9-]+\\.[a-z]{2,}");
			// Niente da indirizzi esterni a runtime (decisione sulle pagine web, M7 - T3). L'unica eccezione è l'indirizzo del
			// link all'app commerciale della Gestione (M9 - T30), che apre un'altra scheda e non carica niente nella pagina.
			String daControllare = indirizzo.equals("/gestione.html") ? senzaIndirizzoDellAppCommerciale(corpo(esito))
					: corpo(esito);
			assertThat(daControllare).as(indirizzo).doesNotContain("http://").doesNotContain("https://");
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
	void lePagineInterne_caricanoArcadeComuneETemaF_inQuestOrdine() throws Exception {
		// Tema F per le pagine interne (M9 - T28), coerente con la home (M9 - T27): arcade.css per primo, poi il CSS della
		// pagina, comune.css (le parti uguali alla home) e per ultimo tema-f.css, che riporta le variabili di arcade.css
		// a quelle di comune.css e adatta tabelle, moduli, grafici e scansione. Lo sfondo e il logo sono quelli della home.
		for (String pagina : new String[] { "/accedi.html", "/gestione.html", "/portale.html", "/cruscotto.html",
				"/scansione.html" }) {
			List<String> fogli = fogliDiStile(pagina);
			assertThat(fogli).as(pagina).first().isEqualTo("css/arcade.css");
			assertThat(fogli).as(pagina).last().isEqualTo("css/tema-f.css");
			assertThat(fogli).as(pagina).containsOnlyOnce("css/arcade.css", "css/comune.css", "css/tema-f.css");
			assertThat(fogli.get(fogli.size() - 2)).as(pagina).isEqualTo("css/comune.css");
			assertThat(corpo(mvc.perform(get(pagina)).andReturn())).as(pagina)
					.contains("<div class=\"fondo\" aria-hidden=\"true\">", "<span class=\"logo\"><svg class=\"ic-logo\"");
		}
	}

	@Test
	void ilTemaF_eSoloScuro_eSenzaAnimazioni() throws Exception {
		String tema = corpo(mvc.perform(get("/css/tema-f.css")).andReturn());
		assertThat(tema).contains("color-scheme: dark");
		// Niente tema chiaro, niente movimento, niente sfocature e niente da fuori (caratteri o immagini): i caratteri
		// sono in comune.css (M9 - T27).
		assertThat(tema).doesNotContain("prefers-color-scheme").doesNotContain("@keyframes").doesNotContain("animation")
				.doesNotContain("transition").doesNotContain("backdrop-filter").doesNotContain("@import")
				.doesNotContain("url(").doesNotContain("http://", "https://");
	}

	@Test
	void ilCssComune_eFermo_eUsaSoloCaratteriDelProgetto() throws Exception {
		// comune.css (M9 - T27) lo caricano tutte le pagine: niente movimento (quello della home sta in affollamento.css),
		// niente tema chiaro e niente da fuori; gli unici url() sono i sette file .woff2 del repository.
		String comune = corpo(mvc.perform(get("/css/comune.css")).andReturn());
		assertThat(comune).contains("color-scheme: dark").doesNotContain("prefers-color-scheme")
				.doesNotContain("@keyframes").doesNotContain("animation").doesNotContain("transition")
				.doesNotContain("@import").doesNotContain("http://", "https://");
		assertThat(Pattern.compile("url\\(([^)]*)\\)").matcher(comune).results().map(r -> r.group(1)).toList())
				.hasSize(7).allMatch(u -> u.matches("\"caratteri/[a-z0-9-]+\\.woff2\""));
		assertThat(mvc.perform(get("/css/caratteri/orbitron-900.woff2")).andReturn().getResponse().getContentAsByteArray())
				.isNotEmpty();
	}

	/**
	 * Toglie dalla Gestione solo l'indirizzo del link all'app commerciale (M9 - T30), e solo se è un indirizzo di Power Apps
	 * ({@code https://apps.powerapps.com/}): un altro indirizzo, anche in quel link, resta e il controllo lo trova.
	 */
	private static String senzaIndirizzoDellAppCommerciale(String pagina) {
		return pagina.replaceAll("(<a class=\"pulsante app-commerciale\" href=\")https://apps\\.powerapps\\.com/[^\"]*\"",
				"$1\"");
	}

	@Test
	void lEccezioneDegliIndirizziEsterni_valeSoloPerPowerAppsNelLinkDellAppCommerciale() {
		assertThat(senzaIndirizzoDellAppCommerciale(
				"<a class=\"pulsante app-commerciale\" href=\"https://apps.powerapps.com/play/x?a=1\" target=\"_blank\">"))
				.doesNotContain("https://");
		assertThat(senzaIndirizzoDellAppCommerciale(
				"<a class=\"pulsante app-commerciale\" href=\"https://esempio.test/apps.powerapps.com/\" target=\"_blank\">"))
				.contains("https://");
		assertThat(senzaIndirizzoDellAppCommerciale(
				"<a class=\"pulsante\" href=\"https://apps.powerapps.com/play/x\">")).contains("https://");
		assertThat(senzaIndirizzoDellAppCommerciale(
				"<a class=\"pulsante app-commerciale\" href=\"https://apps.powerapps.com/x\"><img src=\"https://cdn.esempio.test/a.png\">"))
				.contains("https://cdn.esempio.test/");
	}

	@Test
	void laGestione_apreLAppCommerciale_inUnaNuovaScheda_eLaHomeNo() throws Exception {
		// M9 - T30: nella testata della Gestione, accanto a «Esci», il link all'app commerciale con la planimetria 3D. Si
		// apre in una nuova scheda, senza dare alla pagina aperta l'accesso a questa (rel="noopener"). Il nome per chi usa
		// lettore di schermo o comandi vocali contiene esattamente il testo visibile (WCAG 2.5.3). La home pubblica non ha
		// il link: l'app è per chi lavora nell'ufficio vendite.
		Matcher link = Pattern.compile("<a class=\"pulsante app-commerciale\"[^>]*>(.*?)</a>")
				.matcher(corpo(mvc.perform(get("/gestione.html")).andReturn()));
		assertThat(link.find()).as("il link nella Gestione").isTrue();
		assertThat(link.group()).contains("href=\"https://apps.powerapps.com/play/", "target=\"_blank\"",
				"rel=\"noopener\"", "aria-label=\"Apri l'app commerciale (planimetria 3D), si apre in una nuova scheda\"");
		String testoVisibile = link.group(1).replaceAll("<[^>]+>", "");
		assertThat(testoVisibile).isEqualTo("Apri l'app commerciale (planimetria 3D)");
		assertThat(link.find()).as("un solo link").isFalse();
		assertThat(corpo(mvc.perform(get("/index.html")).andReturn())).doesNotContain("app-commerciale")
				.doesNotContain("Apri l'app commerciale");
	}

	@Test
	void laHomePubblica_caricaComuneEPoiIlSuoCss() throws Exception {
		// La home carica comune.css (le parti uguali in tutte le pagine) e poi affollamento.css (quello che è solo suo):
		// arcade.css e il tema delle pagine interne non la toccano.
		assertThat(fogliDiStile("/index.html")).containsExactly("css/comune.css", "css/affollamento.css");
	}
}
