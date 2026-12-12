package it.mpelettrica.mplan.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.util.Properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test delle parti di {@link MPlanApplication} che non avviano l'applicazione:
 * costruzione dell'indirizzo, controllo della porta per l'istanza unica (D7) e
 * impostazioni di {@code application.properties} (NFR.7).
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
     * @throws Exception se il metodo privato non si può chiamare
     */
    @Test
    @DisplayName("Una porta occupata viene riconosciuta")
    void portaOccupataRiconosciuta() throws Exception {
        try (ServerSocket occupata = new ServerSocket(0, 1, InetAddress.getByName(LOCALE))) {
            assertTrue(portaOccupata(LOCALE, occupata.getLocalPort()));
        }
    }

    /**
     * Controlla che una porta libera non risulti occupata.
     *
     * @throws Exception se il metodo privato non si può chiamare
     */
    @Test
    @DisplayName("Una porta libera non risulta occupata")
    void portaLiberaNonOccupata() throws Exception {
        int porta = portaLibera();

        assertFalse(portaOccupata(LOCALE, porta));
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
     * Chiama il metodo privato che controlla la porta, senza avviare l'applicazione.
     *
     * @param indirizzo indirizzo da provare
     * @param porta porta da provare
     * @return il risultato di {@code MPlanApplication.portaOccupata}
     * @throws Exception se il metodo privato non si può chiamare
     */
    private static boolean portaOccupata(String indirizzo, int porta) throws Exception {
        Method metodo = MPlanApplication.class.getDeclaredMethod("portaOccupata", String.class, int.class);
        metodo.setAccessible(true);
        return (boolean) metodo.invoke(null, indirizzo, porta);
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
}
