package it.mpelettrica.mplan.ui.componenti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.badge.Badge;

import it.mpelettrica.mplan.api.StatoAttivita;

/**
 * Test browserless per {@link BarraStatoAttivita}: transizioni ammesse, bozza pendente e annullamento.
 */
class BarraStatoAttivitaTest {

    @Test
    void transizioniVisibiliDipendonoDalloStatoSalvato() {
        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(() -> {
            BarraStatoAttivita barra = new BarraStatoAttivita(() -> { });
            barra.impostaStatoSalvato(StatoAttivita.DA_FARE);
            return barra;
        })) {
            BarraStatoAttivita barra = window.find(BarraStatoAttivita.class).single();
            assertTrue(window.findButton().withText("Segna parziale").exists());
            assertTrue(window.findButton().withText("Segna completata").exists());
            assertTrue(window.findButton().withText("Annulla attività").exists());
            assertFalse(window.findButton().withText("Annulla scelta").exists());
            assertEquals("Da fare", window.find(Badge.class).single().getText());

            barra.impostaStatoSalvato(StatoAttivita.PARZIALE);
            assertFalse(window.findButton().withText("Segna parziale").exists());
            assertTrue(window.findButton().withText("Segna completata").exists());
            assertTrue(window.findButton().withText("Annulla attività").exists());
            assertEquals("Parziale", window.find(Badge.class).single().getText());

            barra.impostaStatoSalvato(StatoAttivita.COMPLETATA);
            assertFalse(window.findButton().withText("Segna completata").exists());
            assertFalse(window.findButton().withText("Annulla attività").exists());
            assertEquals("Completata", window.find(Badge.class).single().getText());

            barra.impostaStatoSalvato(StatoAttivita.ANNULLATA);
            assertFalse(window.findButton().withText("Annulla attività").exists());
            assertEquals("Annullata", window.find(Badge.class).single().getText());
        }
    }

    @Test
    void sceltaStatoInBozzaAnnullaSceltaEDialogoAnnullamento() {
        AtomicInteger cambi = new AtomicInteger();

        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(() -> {
            BarraStatoAttivita barra = new BarraStatoAttivita(cambi::incrementAndGet);
            barra.impostaStatoSalvato(StatoAttivita.DA_FARE);
            return barra;
        })) {
            BarraStatoAttivita barra = window.find(BarraStatoAttivita.class).single();

            // Scelta in bozza di Parziale.
            window.findButton().withText("Segna parziale").click();
            assertTrue(barra.haCambioStatoPendente());
            assertEquals(StatoAttivita.PARZIALE, barra.getStatoScelto());
            assertNull(barra.getMotivoAnnullamentoScelto());
            assertEquals("Parziale · da salvare", window.find(Badge.class).single().getText());
            assertEquals("true",
                    window.findButton().withText("Segna parziale").component().getElement().getAttribute("aria-pressed"));
            assertTrue(window.findButton().withText("Annulla scelta").exists());
            assertEquals(1, cambi.get());

            // Annulla scelta riporta allo stato salvato.
            window.findButton().withText("Annulla scelta").click();
            assertFalse(barra.haCambioStatoPendente());
            assertEquals(StatoAttivita.DA_FARE, barra.getStatoScelto());
            assertEquals("Da fare", window.find(Badge.class).single().getText());
            assertEquals(2, cambi.get());

            // Annullamento tramite dialogo.
            window.findButton().withText("Annulla attività").click();
            window.findTextArea().withLabel("Motivo dell'annullamento").setValue("Cliente ha rinunciato");
            window.findButton().withText("Conferma annullamento").click();

            assertTrue(barra.haCambioStatoPendente());
            assertEquals(StatoAttivita.ANNULLATA, barra.getStatoScelto());
            assertEquals("Cliente ha rinunciato", barra.getMotivoAnnullamentoScelto());
            assertEquals("Annullata · da salvare", window.find(Badge.class).single().getText());

            // Riapertura del dialogo precompila la bozza precedente.
            window.findButton().withText("Annulla attività").click();
            assertEquals("Cliente ha rinunciato",
                    window.findTextArea().withLabel("Motivo dell'annullamento").component().getValue());
            window.findButton().withText("Indietro").click();

            // Cambio a Completata azzera il motivo.
            window.findButton().withText("Segna completata").click();
            assertEquals(StatoAttivita.COMPLETATA, barra.getStatoScelto());
            assertNull(barra.getMotivoAnnullamentoScelto());
        }
    }
}
