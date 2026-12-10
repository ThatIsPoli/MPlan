package it.mpelettrica.mplan.app;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.net.URI;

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

    @BeforeAll
    static void impostaSenzaGrafica() {
        System.setProperty("java.awt.headless", "true");
        // Se la grafica fosse già attiva, il browser potrebbe aprirsi davvero: in quel caso si salta.
        assumeTrue(GraphicsEnvironment.isHeadless(), "la JVM dei test non è senza grafica");
    }

    @Test
    @DisplayName("Senza grafica il desktop non è supportato")
    void senzaGraficaDesktopNonSupportato() {
        assertFalse(Desktop.isDesktopSupported());
    }

    @Test
    @DisplayName("Senza browser apri() non lancia eccezioni")
    void apriSenzaBrowserNonLancia() {
        AperturaBrowser apertura = new AperturaBrowser(URI.create("http://127.0.0.1:8642"));

        assertDoesNotThrow(apertura::apri);
    }

    @Test
    @DisplayName("Si può chiamare apri() più volte")
    void apriRipetutoNonLancia() {
        AperturaBrowser apertura = new AperturaBrowser(MPlanApplication.costruisciUri("127.0.0.1", 8642));

        assertDoesNotThrow(() -> {
            apertura.apri();
            apertura.apri();
        });
    }

    @Test
    @DisplayName("Senza browser un indirizzo nullo si limita al log")
    void apriConIndirizzoNulloNonLancia() {
        AperturaBrowser apertura = new AperturaBrowser(null);

        assertDoesNotThrow(apertura::apri);
    }
}
