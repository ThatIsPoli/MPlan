package it.mpelettrica.mplan.core.dominio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("VoceRegistro (DAT.4)")
class VoceRegistroTest {

    private static final LocalDateTime QUANDO = LocalDateTime.of(2026, 12, 10, 8, 30);
    private static final UUID ATTIVITA = UUID.randomUUID();

    /** Controlla che il motivo possa mancare. Lambda: la creazione che non deve dare errori. */
    @Test
    @DisplayName("il motivo è facoltativo")
    void motivoFacoltativo() {
        assertDoesNotThrow(() -> new VoceRegistro(QUANDO, ATTIVITA, TipoModifica.MODIFICA, null));
    }

    /**
     * Controlla che data e ora, attività e tipo siano obbligatori. Lambda: le creazioni che devono
     * fallire.
     */
    @Test
    @DisplayName("data e ora, attività e tipo sono obbligatori")
    void campiObbligatori() {
        assertThrows(NullPointerException.class,
                () -> new VoceRegistro(null, ATTIVITA, TipoModifica.MODIFICA, "m"));
        assertThrows(NullPointerException.class,
                () -> new VoceRegistro(QUANDO, null, TipoModifica.MODIFICA, "m"));
        assertThrows(NullPointerException.class,
                () -> new VoceRegistro(QUANDO, ATTIVITA, null, "m"));
    }
}
