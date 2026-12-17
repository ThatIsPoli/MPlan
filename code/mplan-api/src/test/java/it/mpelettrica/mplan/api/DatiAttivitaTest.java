package it.mpelettrica.mplan.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test di {@link DatiAttivita}, i dati scritti nel form di un'attività. */
class DatiAttivitaTest {

    /** Controlla che appena creati i dati siano tutti vuoti. */
    @Test
    @DisplayName("Dati vuoti alla creazione")
    void datiVuotiAllaCreazione() {
        DatiAttivita dati = new DatiAttivita();
        assertNull(dati.getTitolo());
        assertNull(dati.getData());
        assertNull(dati.getOra());
        assertNull(dati.getDescrizione());
        assertNull(dati.getNote());
    }

    /** Controlla che i valori impostati con i setter si rileggano uguali con i getter. */
    @Test
    @DisplayName("I dati impostati si rileggono uguali")
    void datiImpostatiSiRileggono() {
        DatiAttivita dati = new DatiAttivita();
        dati.setTitolo("Sopralluogo");
        dati.setData(LocalDate.of(2026, 12, 10));
        dati.setOra(LocalTime.of(9, 30));
        dati.setDescrizione("Controllo dell'impianto");
        dati.setNote("Portare la scala");
        assertEquals("Sopralluogo", dati.getTitolo());
        assertEquals(LocalDate.of(2026, 12, 10), dati.getData());
        assertEquals(LocalTime.of(9, 30), dati.getOra());
        assertEquals("Controllo dell'impianto", dati.getDescrizione());
        assertEquals("Portare la scala", dati.getNote());
    }
}
