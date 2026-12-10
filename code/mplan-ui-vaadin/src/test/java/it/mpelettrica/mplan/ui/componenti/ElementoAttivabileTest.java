package it.mpelettrica.mplan.ui.componenti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.html.Div;

import it.mpelettrica.mplan.ui.testsupport.AmbienteTestUI;

/**
 * Test browserless per {@link ElementoAttivabile} (accessibilità, clic, Invio e Spazio).
 */
class ElementoAttivabileTest {

    @Test
    void configuraAttributiAccessibiliEEsegueAzioneConClickInvioESpazio() {
        AtomicInteger attivazioni = new AtomicInteger();

        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(
                () -> ElementoAttivabile.crea(attivazioni::incrementAndGet, "Apri attività"))) {
            ElementoAttivabile componente = window.find(ElementoAttivabile.class).single();
            assertEquals(0, componente.getTabIndex());
            assertEquals("button", componente.getAriaRole().orElseThrow());
            assertEquals("Apri attività", componente.getAriaLabel().orElseThrow());

            window.test((Div) componente).click();
            assertEquals(1, attivazioni.get());

            AmbienteTestUI.simulaTastoSu(window, componente, Key.ENTER);
            assertEquals(2, attivazioni.get());

            AmbienteTestUI.simulaTastoSu(window, componente, Key.SPACE);
            assertEquals(3, attivazioni.get());
        }
    }

    @Test
    void creaSenzaAriaLabelLasciaEtichettaAssente() {
        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(
                () -> ElementoAttivabile.crea(() -> { }))) {
            ElementoAttivabile componente = window.find(ElementoAttivabile.class).single();
            assertNull(componente.getAriaLabel().orElse(null));
        }
    }
}
