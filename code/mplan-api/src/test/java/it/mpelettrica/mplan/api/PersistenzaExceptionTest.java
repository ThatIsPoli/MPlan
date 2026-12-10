package it.mpelettrica.mplan.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.sql.SQLException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test di {@link PersistenzaException} (D4). */
class PersistenzaExceptionTest {

    @Test
    @DisplayName("Eccezione non controllata")
    void eccezioneNonControllata() {
        assertInstanceOf(RuntimeException.class, new PersistenzaException("guasto"));
    }

    @Test
    @DisplayName("Solo messaggio, senza causa")
    void soloMessaggio() {
        PersistenzaException e = new PersistenzaException("Database non raggiungibile");
        assertEquals("Database non raggiungibile", e.getMessage());
        assertNull(e.getCause());
    }

    @Test
    @DisplayName("Messaggio e causa conservati")
    void messaggioECausa() {
        SQLException causa = new SQLException("disco pieno");
        PersistenzaException e = new PersistenzaException("Salvataggio fallito", causa);
        assertEquals("Salvataggio fallito", e.getMessage());
        assertSame(causa, e.getCause());
    }
}
