package it.mpelettrica.mplan.ui.schermate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.grid.CellFocusEvent;
import com.vaadin.flow.component.grid.Grid;

import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.TipoContatto;
import it.mpelettrica.mplan.ui.testsupport.AmbienteTestUI;

/**
 * Test browserless per {@link HomeView}: elenco, ricerca, stato vuoto, apertura contatto da clic
 * e da tastiera (Invio e Spazio, GUI.2.3).
 */
class HomeViewTest {

    private AmbienteTestUI env;

    @BeforeEach
    void prepara() {
        env = new AmbienteTestUI();
    }

    @AfterEach
    void chiudi() {
        env.close();
    }

    @Test
    void rubricaVuotaMostraContatoreEStatoVuotoEApreNuovoContatto() {
        env.window().navigate(HomeView.class);

        assertEquals("Nessun contatto in rubrica",
                env.window().findSpan().withClassName("mplan-sottotitolo-pagina").getText());
        assertEquals(0, env.window().findGrid(Contatto.class).size());

        env.window().findButton().withText("Nuovo contatto").click();
        assertInstanceOf(FormContattoView.class, env.window().getCurrentView());
    }

    @Test
    void ricercaFiltraPerNomeCognomeTelefonoCfPIvaEClicRigaApreScheda() {
        Contatto mario = new Contatto(
                UUID.randomUUID(), "Mario", "Rossi", "Via Roma 1",
                List.of("+39 333 111 222"), "RSSMRA80A01A794X", null, TipoContatto.PRIVATO);
        Contatto azienda = new Contatto(
                UUID.randomUUID(), "Beta Impianti", "   ", "Via Bergamo 5",
                List.of("+39 035 998877"), "12345678901", "12345678901", TipoContatto.AZIENDA);
        env.contatti().aggiungiDiretto(mario);
        env.contatti().aggiungiDiretto(azienda);

        env.window().navigate(HomeView.class);
        assertEquals("2 contatti in rubrica",
                env.window().findSpan().withClassName("mplan-sottotitolo-pagina").getText());

        var ricerca = env.window().findTextField().withAriaLabel("Cerca contatti");
        var griglia = env.window().findGrid(Contatto.class);

        // Ricerca per nome + cognome (case-insensitive).
        ricerca.setValue("mario rossi");
        assertEquals(1, griglia.size());
        assertEquals("1 di 2 contatti",
                env.window().findSpan().withClassName("mplan-sottotitolo-pagina").getText());

        // Ricerca per telefono (anche ignorando gli spazi, DAT.1.4 / FUN.3.1), CF e P.IVA.
        ricerca.setValue("0359988");
        assertEquals(1, griglia.size());
        assertEquals(azienda, griglia.getRow(0));

        ricerca.setValue("+39333111222");
        assertEquals(1, griglia.size());
        assertEquals(mario, griglia.getRow(0));

        ricerca.setValue("RSSMRA80");
        assertEquals(1, griglia.size());
        assertEquals(mario, griglia.getRow(0));

        ricerca.setValue("12345678901");
        assertEquals(1, griglia.size());
        assertEquals(azienda, griglia.getRow(0));

        // Nessun risultato, poi svuotamento ricerca.
        ricerca.setValue("inesistente");
        assertEquals(0, griglia.size());

        ricerca.setValue("");
        assertEquals(2, griglia.size());
        assertEquals("2 contatti in rubrica",
                env.window().findSpan().withClassName("mplan-sottotitolo-pagina").getText());

        // Click sulla prima riga in ordine alfabetico ("Beta Impianti").
        griglia.clickRow(0);
        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());
        assertEquals("Beta Impianti", env.window().findH1().component().getText());
    }

    @Test
    void aperturaDaTastieraConInvioESpazioEResetFocusAlFiltro() {
        Contatto c1 = new Contatto(
                UUID.randomUUID(), "Anna", "Bianchi", null, List.of(), null, null, null);
        Contatto c2 = new Contatto(
                UUID.randomUUID(), "Zeno", "Neri", null, List.of(), null, null, null);
        env.contatti().aggiungiDiretto(c1);
        env.contatti().aggiungiDiretto(c2);

        env.window().navigate(HomeView.class);
        Grid<Contatto> griglia = env.window().findGrid(Contatto.class).component();

        // Focus su c1 e pressione di Invio -> apre scheda di c1.
        simulaFocusCella(griglia, c1);
        AmbienteTestUI.simulaTastoSu(env.window(), griglia, Key.ENTER);
        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());
        assertEquals("Anna Bianchi", env.window().findH1().component().getText());

        // Torna indietro, focus su c2 e pressione di Spazio -> apre scheda di c2 (GUI.2.3).
        env.window().findButton().withText("Indietro").click();
        assertInstanceOf(HomeView.class, env.window().getCurrentView());
        Grid<Contatto> grigliaRitorno = env.window().findGrid(Contatto.class).component();
        simulaFocusCella(grigliaRitorno, c2);
        AmbienteTestUI.simulaTastoSu(env.window(), grigliaRitorno, Key.SPACE);
        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());
        assertEquals("Zeno Neri", env.window().findH1().component().getText());

        // Torna indietro, mette focus su c1 poi filtra escludendo c1: Invio non deve aprire c1 fantasma.
        env.window().findButton().withText("Indietro").click();
        Grid<Contatto> grigliaFiltro = env.window().findGrid(Contatto.class).component();
        simulaFocusCella(grigliaFiltro, c1);
        env.window().findTextField().withAriaLabel("Cerca contatti").setValue("Zeno");
        AmbienteTestUI.simulaTastoSu(env.window(), grigliaFiltro, Key.ENTER);
        assertInstanceOf(HomeView.class, env.window().getCurrentView());
    }

    @Test
    void tabellaOltreQuindiciContattiAttivaClasseScrollLimitata() {
        for (int i = 0; i < 16; i++) {
            env.contatti().aggiungiDiretto(new Contatto(
                    UUID.randomUUID(), String.format("Contatto %02d", i), null, null,
                    List.of(), null, null, null));
        }

        env.window().navigate(HomeView.class);
        Grid<?> griglia = env.window().findGrid(Contatto.class).component();
        assertFalse(griglia.isAllRowsVisible());
        assertTrue(griglia.hasClassName("mplan-tabella-scroll-limitata"));

        env.window().findTextField().withAriaLabel("Cerca contatti").setValue("Contatto 01");
        assertTrue(griglia.isAllRowsVisible());
        assertFalse(griglia.hasClassName("mplan-tabella-scroll-limitata"));
    }

    private static void simulaFocusCella(Grid<Contatto> griglia, Contatto contatto) {
        String key = griglia.getDataCommunicator().getKeyMapper().key(contatto);
        ComponentUtil.fireEvent(griglia, new CellFocusEvent<>(griglia, true, key, null, "body"));
    }
}
