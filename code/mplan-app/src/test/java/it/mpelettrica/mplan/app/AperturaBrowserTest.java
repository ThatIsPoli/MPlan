package it.mpelettrica.mplan.app;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.awt.GraphicsEnvironment;
import java.net.URI;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test di {@link AperturaBrowser}. La JVM dei test è senza grafica, quindi si
 * esercita solo il ramo in cui il browser non è disponibile: nessuna finestra
 * viene aperta.
 */
@DisplayName("Apertura del browser")
class AperturaBrowserTest {

    private static final String SENZA_GRAFICA = "java.awt.headless";

    /** Valore che la proprietà aveva prima dei test, da rimettere alla fine. */
    private static String valorePrecedente;

    /**
     * Prima di tutti i test fa girare Java senza grafica, così il browser non si apre davvero. Se
     * la grafica è già attiva, i test vengono saltati.
     */
    @BeforeAll
    static void impostaSenzaGrafica() {
        valorePrecedente = System.getProperty(SENZA_GRAFICA);
        System.setProperty(SENZA_GRAFICA, "true");
        // Se la grafica fosse già attiva, il browser potrebbe aprirsi davvero: in quel caso si salta.
        assumeTrue(GraphicsEnvironment.isHeadless(), "la JVM dei test non è senza grafica");
    }

    /** Dopo tutti i test rimette la proprietà com'era, così non cambia gli altri test. */
    @AfterAll
    static void ripristinaGrafica() {
        if (valorePrecedente == null) {
            System.clearProperty(SENZA_GRAFICA);
        } else {
            System.setProperty(SENZA_GRAFICA, valorePrecedente);
        }
    }

    /**
     * Controlla che {@code apri()} senza browser scriva solo nel log. {@code apertura::apri} è una
     * lambda corta: {@code () -> apertura.apri()}.
     */
    @Test
    @DisplayName("Senza browser apri() non lancia eccezioni")
    void apriSenzaBrowserNonLancia() {
        AperturaBrowser apertura = new AperturaBrowser(URI.create("http://127.0.0.1:8642"));

        assertDoesNotThrow(apertura::apri);
    }

    /**
     * Controlla che {@code apri()} si possa chiamare più volte. Lambda: le due chiamate da eseguire
     * senza errori.
     */
    @Test
    @DisplayName("Si può chiamare apri() più volte")
    void apriRipetutoNonLancia() {
        AperturaBrowser apertura = new AperturaBrowser(MPlanApplication.costruisciUri("127.0.0.1", 8642));

        assertDoesNotThrow(() -> {
            apertura.apri();
            apertura.apri();
        });
    }

    /**
     * Controlla che, senza browser, anche un indirizzo {@code null} finisca solo nel log.
     * {@code apertura::apri} è la chiamata da provare.
     */
    @Test
    @DisplayName("Senza browser un indirizzo nullo si limita al log")
    void apriConIndirizzoNulloNonLancia() {
        AperturaBrowser apertura = new AperturaBrowser(null);

        assertDoesNotThrow(apertura::apri);
    }
}
