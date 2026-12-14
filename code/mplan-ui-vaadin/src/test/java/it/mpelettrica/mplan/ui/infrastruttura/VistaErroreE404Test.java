package it.mpelettrica.mplan.ui.infrastruttura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.Location;
import com.vaadin.flow.router.NavigationTrigger;
import com.vaadin.flow.router.NotFoundException;

import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.ui.schermate.HomeView;
import it.mpelettrica.mplan.ui.testsupport.AmbienteTestUI;

/**
 * Test browserless per {@link VistaPaginaNonTrovata} (404) e {@link VistaErrore} (500).
 */
class VistaErroreE404Test {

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
    void rottaInesistenteMostraVistaPaginaNonTrovataETornaAllaHome() {
        env.window().navigate("percorso/che/non/esiste", VistaPaginaNonTrovata.class);

        H1 titolo = env.window().findH1().component();
        assertEquals("Pagina non trovata", titolo.getText());

        env.window().findButton().withText("Torna alla Home").click();
        assertInstanceOf(HomeView.class, env.window().getCurrentView());
    }

    @Test
    void vistaPaginaNonTrovataRestituisceCodiceHttp404() {
        env.window().navigate(HomeView.class);
        VistaPaginaNonTrovata vista = new VistaPaginaNonTrovata(env.navigatore());
        BeforeEnterEvent evento = new BeforeEnterEvent(
                env.window().getUI().getInternals().getRouter(),
                NavigationTrigger.PROGRAMMATIC,
                new Location("rotta-sconosciuta"),
                VistaPaginaNonTrovata.class,
                env.window().getUI(),
                List.of());

        int status = vista.setErrorParameter(evento, new ErrorParameter<>(NotFoundException.class, new NotFoundException()));
        assertEquals(404, status);
    }

    @Test
    void vistaErroreRestituisce500MostraMessaggioUtenteETornaAllaHome() {
        env.window().navigate(HomeView.class);
        VistaErrore vista = new VistaErrore(env.navigatore());
        BeforeEnterEvent evento = new BeforeEnterEvent(
                env.window().getUI().getInternals().getRouter(),
                NavigationTrigger.PROGRAMMATIC,
                new Location("contatti/nuovo"),
                VistaErrore.class,
                env.window().getUI(),
                List.of());

        int status = vista.setErrorParameter(
                evento,
                new ErrorParameter<>(Exception.class, new PersistenzaException("errore SQL simulato")));

        assertEquals(500, status);
        env.window().getUI().add(vista);
        assertEquals("Qualcosa non ha funzionato", env.window().findH1().inside(vista).component().getText());
        assertTrue(env.window().findParagraph().inside(vista).component().getText()
                .contains("Impossibile leggere o salvare i dati"));
        assertTrue(env.window().findSpan().inside(vista).withClassName("mplan-errore-codice").component().getText()
                .matches("Codice errore: [0-9A-F]{8}"));

        env.window().findButton().inside(vista).withText("Torna alla Home").click();
        assertInstanceOf(HomeView.class, env.window().getCurrentView());
    }

    @Test
    void errorePersistenzaAllIngressoDiUnaVistaInstradaSuVistaErrore() {
        env.contatti().impostaErroreLettura(new PersistenzaException("database non raggiungibile"));

        env.window().navigate("", VistaErrore.class);

        assertEquals("Qualcosa non ha funzionato", env.window().findH1().component().getText());
        assertTrue(env.window().findParagraph().component().getText()
                .contains("Impossibile leggere o salvare i dati"));
    }
}
