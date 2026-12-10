package it.mpelettrica.mplan.ui.infrastruttura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vaadin.flow.component.button.Button;

import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.ui.schermate.AgendaView;
import it.mpelettrica.mplan.ui.schermate.HomeView;
import it.mpelettrica.mplan.ui.schermate.SchedaContattoView;
import it.mpelettrica.mplan.ui.testsupport.AmbienteTestUI;

/**
 * Test browserless per {@link LayoutPrincipale}: barra superiore, evidenziazione rotta attiva e chiusura.
 */
class LayoutPrincipaleTest {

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
    void barraSuperioreAggiornaVoceAttivaENavigaTraRubricaEAgenda() {
        env.window().navigate(HomeView.class);

        Button btnRubrica = env.window().findButton().withText("Rubrica").component();
        Button btnAgenda = env.window().findButton().withText("Agenda").component();
        assertTrue(btnRubrica.hasClassName("mplan-nav-attivo"));
        assertFalse(btnAgenda.hasClassName("mplan-nav-attivo"));

        // Passaggio ad Agenda dalla barra superiore.
        env.window().findButton().withText("Agenda").click();
        assertInstanceOf(AgendaView.class, env.window().getCurrentView());
        assertFalse(btnRubrica.hasClassName("mplan-nav-attivo"));
        assertTrue(btnAgenda.hasClassName("mplan-nav-attivo"));

        // Clic su Agenda mentre si e' gia' in Agenda: non deve resettare il periodo corrente.
        env.navigatore().aggiornaDataAgenda(LocalDate.of(2026, 11, 20));
        env.window().findButton().withText("Agenda").click();
        assertEquals(LocalDate.of(2026, 11, 20), env.navigatore().dataAgenda());

        // Ritorno alla Home tramite il pulsante brand.
        env.window().findButton().withAriaLabel("MPlan – Torna alla Rubrica").click();
        assertInstanceOf(HomeView.class, env.window().getCurrentView());
        assertTrue(btnRubrica.hasClassName("mplan-nav-attivo"));
        assertFalse(btnAgenda.hasClassName("mplan-nav-attivo"));
    }

    @Test
    void schedaContattoEvidenziaRubricaNellaBarraSuperiore() {
        Contatto c = new Contatto(UUID.randomUUID(), "Ada", "Lovelace", null, List.of(), null, null, null);
        env.contatti().aggiungiDiretto(c);
        env.window().navigate(HomeView.class);
        env.navigatore().vaiASchedaContatto(c.id());

        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());
        assertTrue(env.window().findButton().withText("Rubrica").component().hasClassName("mplan-nav-attivo"));
        assertFalse(env.window().findButton().withText("Agenda").component().hasClassName("mplan-nav-attivo"));
    }

    @Test
    void pulsanteChiudiApplicazioneMostraNotificaEInvocaServizioChiusura() {
        env.window().navigate(HomeView.class);

        env.window().findButton().withAriaLabel("Chiudi applicazione").click();

        assertEquals(1, env.chiusura().chiamate());
        assertTrue(env.window().findNotification().getText().contains("MPlan si sta chiudendo"));
    }
}
