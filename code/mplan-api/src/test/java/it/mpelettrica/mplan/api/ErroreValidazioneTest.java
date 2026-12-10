package it.mpelettrica.mplan.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test del record {@link ErroreValidazione} (DAT.5). */
class ErroreValidazioneTest {

    @Test
    @DisplayName("Campo null rifiutato")
    void campoNullRifiutato() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new ErroreValidazione(null, "obbligatorio"));
        assertEquals("campo obbligatorio", e.getMessage());
    }

    @Test
    @DisplayName("Motivo null rifiutato")
    void motivoNullRifiutato() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new ErroreValidazione("nome", null));
        assertEquals("motivo obbligatorio", e.getMessage());
    }
}
