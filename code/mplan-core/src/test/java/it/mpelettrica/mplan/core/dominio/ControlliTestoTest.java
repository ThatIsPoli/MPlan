package it.mpelettrica.mplan.core.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.mpelettrica.mplan.api.ErroreValidazione;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ControlliTesto")
class ControlliTestoTest {

    private static final Pattern CIFRE = Pattern.compile("[0-9]{3}");

    private final List<ErroreValidazione> errori = new ArrayList<>();

    @Test
    @DisplayName("pulisci toglie gli spazi esterni e lascia null il null")
    void pulisciTogliSpaziEsterni() {
        assertEquals("a b", ControlliTesto.pulisci("  a b \t"));
        assertNull(ControlliTesto.pulisci(null));
    }

    @Test
    @DisplayName("obbligatorio segnala null, vuoto e soli spazi")
    void obbligatorioSegnalaValoreAssente() {
        ControlliTesto.obbligatorio(errori, "c", "Campo", null, 5);
        ControlliTesto.obbligatorio(errori, "c", "Campo", "", 5);
        ControlliTesto.obbligatorio(errori, "c", "Campo", "   ", 5);
        assertEquals(3, errori.size());
        assertEquals(new ErroreValidazione("c", "Campo: campo obbligatorio"), errori.get(0));
    }

    @Test
    @DisplayName("obbligatorio accetta il massimo esatto, contando il testo senza spazi esterni")
    void obbligatorioAccettaIlMassimo() {
        ControlliTesto.obbligatorio(errori, "c", "Campo", "  abcde  ", 5);
        assertTrue(errori.isEmpty());
    }

    @Test
    @DisplayName("obbligatorio segnala un carattere oltre il massimo")
    void obbligatorioRifiutaOltreIlMassimo() {
        ControlliTesto.obbligatorio(errori, "c", "Campo", "abcdef", 5);
        assertEquals(List.of(new ErroreValidazione("c", "Campo: al massimo 5 caratteri")), errori);
    }

    @Test
    @DisplayName("facoltativo ignora i valori assenti e controlla la lunghezza degli altri")
    void facoltativoControllaSoloSePresente() {
        ControlliTesto.facoltativo(errori, "c", "Campo", null, 5);
        ControlliTesto.facoltativo(errori, "c", "Campo", "   ", 5);
        ControlliTesto.facoltativo(errori, "c", "Campo", "abcde", 5);
        assertTrue(errori.isEmpty());
        ControlliTesto.facoltativo(errori, "c", "Campo", "abcdef", 5);
        assertEquals(List.of(new ErroreValidazione("c", "Campo: al massimo 5 caratteri")), errori);
    }

    @Test
    @DisplayName("formato ignora i valori assenti e valuta il testo pulito per intero")
    void formatoValutaTestoPulito() {
        ControlliTesto.formato(errori, "c", null, CIFRE, "errato");
        ControlliTesto.formato(errori, "c", "  ", CIFRE, "errato");
        ControlliTesto.formato(errori, "c", " 123 ", CIFRE, "errato");
        assertTrue(errori.isEmpty());
        ControlliTesto.formato(errori, "c", "1234", CIFRE, "errato");
        ControlliTesto.formato(errori, "c", "12a", CIFRE, "errato");
        assertEquals(2, errori.size());
        assertEquals(new ErroreValidazione("c", "errato"), errori.get(0));
    }
}
