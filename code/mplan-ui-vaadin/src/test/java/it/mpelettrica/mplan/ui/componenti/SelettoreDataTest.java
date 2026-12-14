package it.mpelettrica.mplan.ui.componenti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.popover.Popover;

/**
 * Test browserless per {@link SelettoreData}: digitazione valida/invalida, calendario popover,
 * sola lettura e coerenza sullo svuotamento dopo input errato.
 */
class SelettoreDataTest {

    private static final LocalDate OGGI = LocalDate.of(2026, 12, 10);

    @Test
    void digitazioneDataValidaEInvalidaAggiornaModelloEStatoErrore() {
        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(() -> new SelettoreData(() -> OGGI))) {
            SelettoreData selettore = window.find(SelettoreData.class).single();
            selettore.impostaAriaLabel("Data attività");

            window.findTextField().withAriaLabel("Data attività").setValue("5/3/2026");
            assertEquals(LocalDate.of(2026, 3, 5), selettore.getValue());
            assertEquals("05/03/2026", window.findTextField().withAriaLabel("Data attività").component().getValue());
            assertFalse(selettore.haTestoNonValido());
            assertFalse(selettore.isInvalid());

            // Data inesistente: 31 febbraio.
            window.findTextField().withAriaLabel("Data attività").setValue("31/02/2026");
            assertNull(selettore.getValue());
            assertTrue(selettore.haTestoNonValido());
            assertTrue(selettore.isInvalid());

            // Ripristino con una data valida.
            window.findTextField().withAriaLabel("Data attività").setValue("15/12/2026");
            assertEquals(LocalDate.of(2026, 12, 15), selettore.getValue());
            assertFalse(selettore.haTestoNonValido());
            assertFalse(selettore.isInvalid());
        }
    }

    @Test
    void popoverCalendarioNavigaMesiSelezionaGiornoESceglieOggi() {
        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(() -> new SelettoreData(() -> OGGI))) {
            SelettoreData selettore = window.find(SelettoreData.class).single();
            selettore.setValue(LocalDate.of(2026, 12, 10));

            window.popoverFor(window.findButton().withAriaLabel("Apri calendario").component()).clickTarget();
            Popover popover = window.find(Popover.class).single();
            assertTrue(popover.isOpened());
            assertEquals("Dicembre 2026", window.findSpan().withClassName("mplan-cal-mese").getText());

            // Cambio mese precedente e selezione giorno 15 novembre.
            window.findButton().withAriaLabel("Mese precedente").click();
            assertEquals("Novembre 2026", window.findSpan().withClassName("mplan-cal-mese").getText());

            window.findButton().withAriaLabel("domenica 15/11/2026").click();
            assertEquals(LocalDate.of(2026, 11, 15), selettore.getValue());
            // Il popover resta aperto dopo la scelta del giorno, come da specifica del componente.
            assertTrue(popover.isOpened());

            // Cambio mese successivo e click su Oggi.
            window.findButton().withAriaLabel("Mese successivo").click();
            assertEquals("Dicembre 2026", window.findSpan().withClassName("mplan-cal-mese").getText());

            window.findButton().withText("Oggi").click();
            assertEquals(OGGI, selettore.getValue());

            window.findButton().withText("Chiudi").click();
            assertFalse(popover.isOpened());
        }
    }

    @Test
    void solaLetturaNascondePulsanteCalendarioEChiudePopover() {
        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(() -> new SelettoreData(() -> OGGI))) {
            SelettoreData selettore = window.find(SelettoreData.class).single();
            selettore.setValue(OGGI);
            window.popoverFor(window.findButton().withAriaLabel("Apri calendario").component()).clickTarget();
            assertTrue(window.find(Popover.class).single().isOpened());

            selettore.setReadOnly(true);

            assertTrue(selettore.isReadOnly());
            assertFalse(window.findButton().withAriaLabel("Apri calendario").exists());
            assertFalse(window.find(Popover.class).single().isOpened());

            selettore.setReadOnly(false);
            assertFalse(selettore.isReadOnly());
            assertTrue(window.findButton().withAriaLabel("Apri calendario").exists());
        }
    }

    @Test
    void svuotareTestoDopoInputNonValidoRipulisceStatoSeFacoltativoEMantieneErroreSeObbligatorio() {
        AtomicInteger notifiche = new AtomicInteger();
        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(() -> {
            SelettoreData s = new SelettoreData(() -> OGGI);
            s.setValue(OGGI);
            s.impostaAriaLabel("Data");
            s.addValueChangeListener(e -> {
                if (e.isFromClient()) {
                    notifiche.incrementAndGet();
                }
            });
            return s;
        })) {
            SelettoreData selettore = window.find(SelettoreData.class).single();

            // Prima input non valido -> model diventa null e notifica il listener.
            window.findTextField().withAriaLabel("Data").setValue("abc");
            assertTrue(selettore.haTestoNonValido());
            assertTrue(selettore.isInvalid());
            assertEquals(1, notifiche.get());

            // In modalita' facoltativa (default, DAT.2.2) svuotare il campo rimuove lo stato di errore.
            window.findTextField().withAriaLabel("Data").setValue("");
            assertFalse(selettore.haTestoNonValido());
            assertFalse(selettore.isInvalid());
            assertNull(selettore.getValue());

            // In modalita' obbligatoria (es. AgendaView) anche lo svuotamento dopo input invalido resta in errore.
            selettore.impostaObbligatoria(true);
            window.findTextField().withAriaLabel("Data").setValue("abc");
            assertTrue(selettore.isInvalid());
            window.findTextField().withAriaLabel("Data").setValue("");
            assertFalse(selettore.haTestoNonValido());
            assertTrue(selettore.isInvalid());
            assertEquals(LocalizzazioneDate.DATA_NON_VALIDA, selettore.getErrorMessage());
        }
    }
}
