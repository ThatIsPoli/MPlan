package it.mpelettrica.mplan.ui.navigazione;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Test di unità per {@link VistaAgenda}.
 */
class VistaAgendaTest {

    @ParameterizedTest
    @EnumSource(VistaAgenda.class)
    void etichetteNonSonoVuote(VistaAgenda vista) {
        assertFalse(vista.etichetta().isBlank());
        assertFalse(vista.etichettaPrecedente().isBlank());
        assertFalse(vista.etichettaSuccessivo().isBlank());
    }

    @Test
    void etichetteCorrispondonoAlleTreViste() {
        assertEquals("Giorno", VistaAgenda.GIORNO.etichetta());
        assertEquals("Giorno precedente", VistaAgenda.GIORNO.etichettaPrecedente());
        assertEquals("Giorno successivo", VistaAgenda.GIORNO.etichettaSuccessivo());

        assertEquals("Settimana", VistaAgenda.SETTIMANA.etichetta());
        assertEquals("Settimana precedente", VistaAgenda.SETTIMANA.etichettaPrecedente());
        assertEquals("Settimana successiva", VistaAgenda.SETTIMANA.etichettaSuccessivo());

        assertEquals("Mese", VistaAgenda.MESE.etichetta());
        assertEquals("Mese precedente", VistaAgenda.MESE.etichettaPrecedente());
        assertEquals("Mese successivo", VistaAgenda.MESE.etichettaSuccessivo());
    }

    @Test
    void spostaCalcolaNuovaDataPerGiornoSettimanaEMeseInclusiLimitiFineMeseEBisestile() {
        LocalDate base = LocalDate.of(2026, 12, 10);

        assertEquals(LocalDate.of(2026, 12, 11), VistaAgenda.GIORNO.sposta(base, 1));
        assertEquals(LocalDate.of(2026, 12, 9), VistaAgenda.GIORNO.sposta(base, -1));
        assertEquals(base, VistaAgenda.GIORNO.sposta(base, 0));

        assertEquals(LocalDate.of(2026, 12, 17), VistaAgenda.SETTIMANA.sposta(base, 1));
        assertEquals(LocalDate.of(2026, 12, 3), VistaAgenda.SETTIMANA.sposta(base, -1));

        assertEquals(LocalDate.of(2027, 1, 10), VistaAgenda.MESE.sposta(base, 1));
        assertEquals(LocalDate.of(2026, 11, 10), VistaAgenda.MESE.sposta(base, -1));

        // Limiti di fine mese: anno non bisestile vs anno bisestile.
        assertEquals(LocalDate.of(2025, 2, 28), VistaAgenda.MESE.sposta(LocalDate.of(2025, 1, 31), 1));
        assertEquals(LocalDate.of(2024, 2, 29), VistaAgenda.MESE.sposta(LocalDate.of(2024, 1, 31), 1));
    }
}
