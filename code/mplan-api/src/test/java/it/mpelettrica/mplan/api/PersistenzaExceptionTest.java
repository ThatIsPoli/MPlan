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

    /** Controlla che sia un'eccezione non controllata, cioè una {@link RuntimeException}. */
    @Test
    @DisplayName("Eccezione non controllata")
    void eccezioneNonControllata() {
        assertInstanceOf(RuntimeException.class, new PersistenzaException("guasto"));
    }

    /** Controlla il costruttore con il solo messaggio: la causa resta {@code null}. */
    @Test
    @DisplayName("Solo messaggio, senza causa")
    void soloMessaggio() {
        PersistenzaException e = new PersistenzaException("Database non raggiungibile");
        assertEquals("Database non raggiungibile", e.getMessage());
        assertNull(e.getCause());
    }

    /** Controlla che il costruttore con la causa conservi messaggio e causa. */
    @Test
    @DisplayName("Messaggio e causa conservati")
    void messaggioECausa() {
        SQLException causa = new SQLException("disco pieno");
        PersistenzaException e = new PersistenzaException("Salvataggio fallito", causa);
        assertEquals("Salvataggio fallito", e.getMessage());
        assertSame(causa, e.getCause());
    }
}
