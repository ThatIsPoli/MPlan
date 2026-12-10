package it.mpelettrica.mplan.core.servizi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Testi")
class TestiTest {

    @Test
    @DisplayName("pulisci toglie gli spazi esterni ma lascia la stringa vuota")
    void pulisci() {
        assertEquals("a b", Testi.pulisci("  a b  "));
        assertEquals("", Testi.pulisci("   "));
        assertNull(Testi.pulisci(null));
    }

    @Test
    @DisplayName("nullSeVuoto trasforma in null i testi vuoti o di soli spazi")
    void nullSeVuoto() {
        assertEquals("a", Testi.nullSeVuoto(" a "));
        assertNull(Testi.nullSeVuoto("  "));
        assertNull(Testi.nullSeVuoto(""));
        assertNull(Testi.nullSeVuoto(null));
    }
}
