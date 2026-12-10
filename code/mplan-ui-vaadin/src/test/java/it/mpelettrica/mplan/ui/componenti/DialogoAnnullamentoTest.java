package it.mpelettrica.mplan.ui.componenti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.html.Div;

/**
 * Test browserless per {@link DialogoAnnullamento}: conferma, annullamento e limiti ON-OFF sul motivo.
 */
class DialogoAnnullamentoTest {

    @Test
    void motivoVuotoOOltreMilleCaratteriMostraErroreERestaAperto() {
        AtomicReference<String> confermato = new AtomicReference<>();

        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(Div::new)) {
            DialogoAnnullamento dialogo = new DialogoAnnullamento(confermato::set);
            dialogo.open();
            window.roundTrip();
            // Vuoto / soli spazi: deve restare aperto con errore.
            window.findTextArea().withLabel("Motivo dell'annullamento").setValue("   ");
            window.findButton().withText("Conferma annullamento").click();

            assertTrue(window.findDialog().component().isOpened());
            assertTrue(window.findTextArea().withLabel("Motivo dell'annullamento").component().isInvalid());
            assertEquals("Indica il motivo dell'annullamento.",
                    window.findTextArea().withLabel("Motivo dell'annullamento").component().getErrorMessage());
            assertNull(confermato.get());

            // Limite OFF: 1001 caratteri.
            window.findTextArea().withLabel("Motivo dell'annullamento").setValue("x".repeat(1001));
            window.findButton().withText("Conferma annullamento").click();

            assertTrue(window.findDialog().component().isOpened());
            assertTrue(window.findTextArea().withLabel("Motivo dell'annullamento").component().isInvalid());
            assertEquals("Motivo: al massimo 1000 caratteri",
                    window.findTextArea().withLabel("Motivo dell'annullamento").component().getErrorMessage());
            assertNull(confermato.get());

            // Limite ON: esattamente 1000 caratteri con spazi esterni -> valido, trimmato e chiuso.
            String esattamenteMille = " " + "a".repeat(1000) + " ";
            window.findTextArea().withLabel("Motivo dell'annullamento").setValue(esattamenteMille);
            window.findButton().withText("Conferma annullamento").click();

            assertFalse(dialogo.isOpened());
            assertFalse(window.findDialog().exists());
            assertEquals("a".repeat(1000), confermato.get());
        }
    }

    @Test
    void motivoInizialePrecompilatoEIndietroChiudeSenzaConfermare() {
        AtomicReference<String> confermato = new AtomicReference<>();

        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(Div::new)) {
            DialogoAnnullamento dialogo = new DialogoAnnullamento("Motivo precedente", confermato::set);
            dialogo.open();
            window.roundTrip();
            assertEquals("Motivo precedente",
                    window.findTextArea().withLabel("Motivo dell'annullamento").component().getValue());

            window.findButton().withText("Indietro").click();

            assertFalse(dialogo.isOpened());
            assertFalse(window.findDialog().exists());
            assertNull(confermato.get());
        }
    }
}
