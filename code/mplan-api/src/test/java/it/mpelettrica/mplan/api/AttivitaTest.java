package it.mpelettrica.mplan.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test del record {@link Attivita} (DAT.2, DAT.3). */
class AttivitaTest {

    private static final UUID ID = UUID.randomUUID();
    private static final UUID ID_CONTATTO = UUID.randomUUID();
    private static final LocalDate DATA = LocalDate.of(2026, 12, 10);

    private static void controllaMessaggio(String atteso, Runnable creazione) {
        NullPointerException e = assertThrows(NullPointerException.class, creazione::run);
        assertEquals(atteso, e.getMessage());
    }

    @Test
    @DisplayName("Campi facoltativi null ammessi")
    void campiFacoltativiNullAmmessi() {
        Attivita a = new Attivita(ID, ID_CONTATTO, "Sopralluogo", DATA, null, null, null,
                StatoAttivita.DA_FARE, null);
        assertNull(a.ora());
        assertNull(a.motivoAnnullamento());
    }

    @Test
    @DisplayName("Id null rifiutato")
    void idNullRifiutato() {
        controllaMessaggio("id obbligatorio", () -> new Attivita(null, ID_CONTATTO, "T", DATA,
                null, null, null, StatoAttivita.DA_FARE, null));
    }

    @Test
    @DisplayName("Contatto null rifiutato")
    void idContattoNullRifiutato() {
        controllaMessaggio("idContatto obbligatorio", () -> new Attivita(ID, null, "T", DATA,
                null, null, null, StatoAttivita.DA_FARE, null));
    }

    @Test
    @DisplayName("Titolo null rifiutato")
    void titoloNullRifiutato() {
        controllaMessaggio("titolo obbligatorio", () -> new Attivita(ID, ID_CONTATTO, null, DATA,
                null, null, null, StatoAttivita.DA_FARE, null));
    }

    @Test
    @DisplayName("Data null rifiutata")
    void dataNullRifiutata() {
        controllaMessaggio("data obbligatoria", () -> new Attivita(ID, ID_CONTATTO, "T", null,
                null, null, null, StatoAttivita.DA_FARE, null));
    }

    @Test
    @DisplayName("Stato null rifiutato")
    void statoNullRifiutato() {
        controllaMessaggio("stato obbligatorio", () -> new Attivita(ID, ID_CONTATTO, "T", DATA,
                null, null, null, null, null));
    }
}
