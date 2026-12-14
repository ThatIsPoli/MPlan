package it.mpelettrica.mplan.ui.componenti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.vaadin.browserless.BrowserlessUIContext;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.VoceAgenda;

/**
 * Test browserless per {@link VistaSettimanaAgenda}.
 */
class VistaSettimanaAgendaTest {

    @Test
    void mostraSetteColonneEvidenziaOggiESelezionatoEInvocaCallback() {
        List<UUID> attivitaAperte = new ArrayList<>();
        List<LocalDate> giorniAperti = new ArrayList<>();
        LocalDate lunedi = LocalDate.of(2026, 12, 7);
        LocalDate oggi = LocalDate.of(2026, 12, 10);
        LocalDate selezionata = LocalDate.of(2026, 12, 11);

        UUID idAtt = UUID.randomUUID();
        Attivita att = new Attivita(
                idAtt, UUID.randomUUID(), "Cablaggio ufficio", oggi,
                LocalTime.of(10, 0), null, null, StatoAttivita.PARZIALE, null);
        Attivita annullata = new Attivita(
                UUID.randomUUID(), UUID.randomUUID(), "Sospesa", selezionata,
                null, null, null, StatoAttivita.ANNULLATA, "Pioggia");

        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(() -> {
            VistaSettimanaAgenda vista = new VistaSettimanaAgenda(attivitaAperte::add, giorniAperti::add);
            vista.setVisible(true);
            vista.mostra(lunedi, oggi, selezionata, List.of(
                    new VoceAgenda("Mario Rossi", att),
                    new VoceAgenda("Luca Neri", annullata)));
            return vista;
        })) {
            VistaSettimanaAgenda vista = window.find(VistaSettimanaAgenda.class).single();
            assertEquals(7, window.findDiv().withClassName("mplan-settimana-giorno").components().size());
            assertTrue(window.findDiv().withClassName("mplan-agenda-oggi").exists());
            assertTrue(window.findDiv().withClassName("mplan-agenda-selezionato").exists());
            assertTrue(window.findDiv().withClassName("mplan-attivita-annullata").exists());
            assertEquals(5, window.findSpan().withText("Nessuna attività").components().size());

            // Click su attività e su intestazione giorno.
            window.findDiv().withClassName("mplan-settimana-voce")
                    .withCondition(d -> d.getElement().getTextRecursively().contains("Cablaggio ufficio")).click();
            assertEquals(List.of(idAtt), attivitaAperte);

            window.findNativeButton().withAriaLabel("Apri venerdì 11/12/2026").click();
            assertEquals(List.of(selezionata), giorniAperti);

            vista.nascondi();
            assertFalse(vista.isVisible());
            assertEquals(0, vista.getComponentCount());
        }
    }
}
