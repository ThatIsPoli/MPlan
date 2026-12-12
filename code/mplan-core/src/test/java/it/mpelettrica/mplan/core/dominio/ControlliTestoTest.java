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

    /**
     * Controlla che {@code pulisci} tolga gli spazi esterni e lasci {@code null} il {@code null}.
     */
    @Test
    @DisplayName("pulisci toglie gli spazi esterni e lascia null il null")
    void pulisciTogliSpaziEsterni() {
        assertEquals("a b", ControlliTesto.pulisci("  a b \t"));
        assertNull(ControlliTesto.pulisci(null));
    }

    /** Controlla che {@code obbligatorio} segnali un valore {@code null}, vuoto o di soli spazi. */
    @Test
    @DisplayName("obbligatorio segnala null, vuoto e soli spazi")
    void obbligatorioSegnalaValoreAssente() {
        ControlliTesto.obbligatorio(errori, "c", "Campo", null, 5);
        ControlliTesto.obbligatorio(errori, "c", "Campo", "", 5);
        ControlliTesto.obbligatorio(errori, "c", "Campo", "   ", 5);
        assertEquals(3, errori.size());
        assertEquals(new ErroreValidazione("c", "Campo: campo obbligatorio"), errori.get(0));
    }

    /**
     * Controlla che {@code obbligatorio} accetti un testo lungo esattamente il massimo, senza
     * contare gli spazi esterni.
     */
    @Test
    @DisplayName("obbligatorio accetta il massimo esatto, contando il testo senza spazi esterni")
    void obbligatorioAccettaIlMassimo() {
        ControlliTesto.obbligatorio(errori, "c", "Campo", "  abcde  ", 5);
        assertTrue(errori.isEmpty());
    }

    /** Controlla che {@code obbligatorio} segnali un carattere oltre il massimo. */
    @Test
    @DisplayName("obbligatorio segnala un carattere oltre il massimo")
    void obbligatorioRifiutaOltreIlMassimo() {
        ControlliTesto.obbligatorio(errori, "c", "Campo", "abcdef", 5);
        assertEquals(List.of(new ErroreValidazione("c", "Campo: al massimo 5 caratteri")), errori);
    }

    /**
     * Controlla che {@code facoltativo} ignori i valori assenti e controlli la lunghezza degli
     * altri.
     */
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

    /**
     * Controlla che {@code formato} ignori i valori assenti e confronti con il modello tutto il
     * testo pulito.
     */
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
