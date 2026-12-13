package it.mpelettrica.mplan.ui.componenti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.vaadin.browserless.BrowserlessUIContext;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.VoceAgenda;

/**
 * Test browserless e di unità per {@link VistaMeseAgenda}.
 */
class VistaMeseAgendaTest {

    @Test
    void inizioEFineGrigliaCopronoSettimaneInterePerMesiDiversi() {
        // Febbraio 2021: inizia di lunedì e finisce di domenica -> esattamente 28 giorni (4 righe).
        YearMonth feb2021 = YearMonth.of(2021, 2);
        assertEquals(LocalDate.of(2021, 2, 1), VistaMeseAgenda.inizioGriglia(feb2021));
        assertEquals(LocalDate.of(2021, 2, 28), VistaMeseAgenda.fineGriglia(feb2021));

        // Dicembre 2026: inizia martedì 1 -> griglia da lunedì 30/11 a domenica 03/01/2027.
        YearMonth dic2026 = YearMonth.of(2026, 12);
        assertEquals(LocalDate.of(2026, 11, 30), VistaMeseAgenda.inizioGriglia(dic2026));
        assertEquals(LocalDate.of(2027, 1, 3), VistaMeseAgenda.fineGriglia(dic2026));
    }

    @Test
    void mostraCelleLimitaVociConPulsanteAltreEInvocaCallback() {
        List<UUID> attivitaAperte = new ArrayList<>();
        List<LocalDate> giorniAperti = new ArrayList<>();

        YearMonth mese = YearMonth.of(2026, 12);
        LocalDate oggi = LocalDate.of(2026, 12, 10);
        LocalDate giornoAffollato = LocalDate.of(2026, 12, 15);
        LocalDate giornoCon3 = LocalDate.of(2026, 12, 16);

        UUID idPrima = UUID.randomUUID();
        List<VoceAgenda> voci = List.of(
                voce(idPrima, "Att 1", giornoAffollato, StatoAttivita.DA_FARE),
                voce(UUID.randomUUID(), "Att 2", giornoAffollato, StatoAttivita.ANNULLATA),
                voce(UUID.randomUUID(), "Att 3", giornoAffollato, StatoAttivita.COMPLETATA),
                voce(UUID.randomUUID(), "Att 4", giornoAffollato, StatoAttivita.PARZIALE),
                voce(UUID.randomUUID(), "Tris 1", giornoCon3, StatoAttivita.DA_FARE),
                voce(UUID.randomUUID(), "Tris 2", giornoCon3, StatoAttivita.DA_FARE),
                voce(UUID.randomUUID(), "Tris 3", giornoCon3, StatoAttivita.DA_FARE));

        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(() -> {
            VistaMeseAgenda vista = new VistaMeseAgenda(attivitaAperte::add, giorniAperti::add);
            vista.setVisible(true);
            vista.mostra(mese, oggi, oggi, voci);
            return vista;
        })) {
            VistaMeseAgenda vista = window.find(VistaMeseAgenda.class).single();
            assertEquals(35, window.findDiv().withClassName("mplan-mese-cella").components().size());
            assertTrue(window.findButton().withText("+2 altre").exists());
            assertTrue(window.findButton().withText("+1 altra").exists());
            assertTrue(window.findDiv().withClassName("mplan-mese-fuori").exists());
            assertTrue(window.findDiv().withClassName("mplan-attivita-annullata").exists());

            // Click su chip attività.
            window.findDiv().withClassName("mplan-mese-voce")
                    .withCondition(d -> d.getElement().getTextRecursively().contains("Att 1")).click();
            assertEquals(List.of(idPrima), attivitaAperte);

            // Click su "+2 altre" e sul pulsante giorno.
            window.findButton().withText("+2 altre").click();
            window.findNativeButton().withAriaLabel("Apri giovedì 10/12/2026").click();
            assertEquals(List.of(giornoAffollato, oggi), giorniAperti);

            vista.nascondi();
            assertFalse(vista.isVisible());
            assertEquals(0, vista.getComponentCount());
        }
    }

    private static VoceAgenda voce(UUID id, String titolo, LocalDate data, StatoAttivita stato) {
        String motivo = stato == StatoAttivita.ANNULLATA ? "Annullata" : null;
        return new VoceAgenda("Mario", new Attivita(
                id, UUID.randomUUID(), titolo, data, null, null, null, stato, motivo));
    }
}
