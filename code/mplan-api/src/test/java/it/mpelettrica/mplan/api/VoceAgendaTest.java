package it.mpelettrica.mplan.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test del record {@link VoceAgenda} (GUI.7.1). */
class VoceAgendaTest {

    private static final Attivita ATTIVITA = new Attivita(UUID.randomUUID(), UUID.randomUUID(),
            "Sopralluogo", LocalDate.of(2026, 12, 10), null, null, null, StatoAttivita.DA_FARE,
            null);

    /** Controlla che una voce valida conservi il nome del contatto e l'attività. */
    @Test
    @DisplayName("Voce valida con nome e attività")
    void voceValida() {
        VoceAgenda voce = new VoceAgenda("Mario Rossi", ATTIVITA);
        assertEquals("Mario Rossi", voce.nomeContatto());
        assertSame(ATTIVITA, voce.attivita());
    }

    /**
     * Controlla che il nome del contatto sia obbligatorio. Lambda: la creazione che deve fallire.
     */
    @Test
    @DisplayName("Nome del contatto null rifiutato")
    void nomeContattoNullRifiutato() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new VoceAgenda(null, ATTIVITA));
        assertEquals("nomeContatto obbligatorio", e.getMessage());
    }

    /** Controlla che l'attività sia obbligatoria. Lambda: la creazione che deve fallire. */
    @Test
    @DisplayName("Attivita null rifiutata")
    void attivitaNullRifiutata() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new VoceAgenda("Mario Rossi", null));
        assertEquals("attivita obbligatoria", e.getMessage());
    }
}
