package it.mpelettrica.mplan.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.vaadin.flow.server.AppShellSettings;

/**
 * Test delle parti di {@link MPlanApplication} che non avviano l'applicazione:
 * costruzione dell'indirizzo, controllo della porta per l'istanza unica (D7), icona della
 * pagina e impostazioni di {@code application.properties} (NFR.7).
 * <p>
 * Il secondo avvio vero e proprio non si prova: chiama {@code System.exit(0)}.
 */
@DisplayName("Avvio di MPlan")
class MPlanApplicationTest {

    private static final String LOCALE = "127.0.0.1";

    /** Controlla che l'indirizzo venga composto come {@code http://indirizzo:porta}. */
    @Test
    @DisplayName("L'indirizzo è http://indirizzo:porta")
    void costruisciUriComponeIndirizzo() {
        URI uri = MPlanApplication.costruisciUri(LOCALE, 8642);

        assertEquals(URI.create("http://127.0.0.1:8642"), uri);
        assertEquals("http", uri.getScheme());
        assertEquals(LOCALE, uri.getHost());
        assertEquals(8642, uri.getPort());
    }

    /**
     * Controlla che una porta già occupata venga riconosciuta.
     *
     * @throws IOException se il socket che occupa la porta non si apre
     */
    @Test
    @DisplayName("Una porta occupata viene riconosciuta")
    void portaOccupataRiconosciuta() throws IOException {
        try (ServerSocket occupata = new ServerSocket(0, 1, InetAddress.getByName(LOCALE))) {
            assertTrue(MPlanApplication.portaOccupata(LOCALE, occupata.getLocalPort()));
        }
    }

    /**
     * Controlla che una porta libera non risulti occupata.
     *
     * @throws IOException se il socket di prova non si apre
     */
    @Test
    @DisplayName("Una porta libera non risulta occupata")
    void portaLiberaNonOccupata() throws IOException {
        int porta = portaLibera();

        assertFalse(MPlanApplication.portaOccupata(LOCALE, porta));
    }

    /**
     * Controlla che la pagina usi l'icona di MPlan. Le impostazioni di Vaadin non dicono cosa
     * contengono, quindi si usa una sottoclasse che si segna l'icona ricevuta.
     */
    @Test
    @DisplayName("La pagina usa l'icona di MPlan")
    void paginaConIconaMPlan() {
        ImpostazioniRegistrate impostazioni = new ImpostazioniRegistrate();

        new MPlanApplication().configurePage(impostazioni);

        assertEquals(List.of("icon", "mplan-tema/icona.png", "1254x1254"), impostazioni.icona);
    }

    /**
     * Controlla in {@code application.properties} che il server ascolti solo su {@code 127.0.0.1}.
     *
     * @throws IOException se il file non si legge
     */
    @Test
    @DisplayName("Il server ascolta solo su 127.0.0.1")
    void serverSoloLocale() throws IOException {
        Properties proprieta = leggiProprieta();

        assertEquals(LOCALE, proprieta.getProperty("server.address"));
        assertEquals(8642, Integer.parseInt(proprieta.getProperty("server.port")));
    }

    /**
     * Controlla in {@code application.properties} che Vaadin non apra il browser da solo, perché lo
     * apre MPlan.
     *
     * @throws IOException se il file non si legge
     */
    @Test
    @DisplayName("Il browser lo apre MPlan, non Vaadin")
    void browserNonApertoDaVaadin() throws IOException {
        Properties proprieta = leggiProprieta();

        assertEquals("false", proprieta.getProperty("vaadin.launch-browser"));
    }

    /**
     * Controlla in {@code application.properties} che il database stia nella cartella dell'utente.
     *
     * @throws IOException se il file non si legge
     */
    @Test
    @DisplayName("Il database è nella cartella dell'utente")
    void databaseNellaCartellaUtente() throws IOException {
        Properties proprieta = leggiProprieta();

        assertTrue(proprieta.getProperty("mplan.database").startsWith("${user.home}"));
    }

    /**
     * Chiede al sistema una porta libera: con la porta 0 è il sistema a sceglierne una non usata.
     *
     * @return il numero della porta libera
     * @throws IOException se il socket di prova non si apre
     */
    private static int portaLibera() throws IOException {
        try (ServerSocket prova = new ServerSocket()) {
            prova.bind(new InetSocketAddress(LOCALE, 0));
            return prova.getLocalPort();
        }
    }

    /**
     * Legge {@code application.properties} dal classpath.
     *
     * @return le impostazioni lette
     * @throws IOException se il file non si legge
     */
    private static Properties leggiProprieta() throws IOException {
        Properties proprieta = new Properties();
        try (InputStream in = MPlanApplicationTest.class.getResourceAsStream("/application.properties")) {
            proprieta.load(in);
        }
        return proprieta;
    }

    /** Impostazioni della pagina che si segnano l'icona ricevuta invece di aggiungerla. */
    private static final class ImpostazioniRegistrate extends AppShellSettings {

        @SuppressWarnings("unused")
		private static final long serialVersionUID = 1L;

        private List<String> icona = List.of();

        /**
         * Si segna i valori dell'icona invece di aggiungerla alla pagina.
         *
         * @param rel tipo del collegamento
         * @param href percorso dell'immagine
         * @param sizes dimensioni dell'immagine
         */
        @Override
        public void addFavIcon(String rel, String href, String sizes) {
            icona = List.of(rel, href, sizes);
        }
    }
}
