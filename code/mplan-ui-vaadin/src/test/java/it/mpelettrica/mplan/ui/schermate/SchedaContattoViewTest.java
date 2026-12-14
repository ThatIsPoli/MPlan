package it.mpelettrica.mplan.ui.schermate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.virtuallist.VirtualList;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.TipoContatto;
import it.mpelettrica.mplan.ui.testsupport.AmbienteTestUI;

/**
 * Test browserless per {@link SchedaContattoView}: dati visibili/nascosti, link chiamata, azienda,
 * storico attivita' e navigazione verso modifica/nuova attivita'.
 */
class SchedaContattoViewTest {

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
    void contattoInesistenteMostraNotificaETornaAllaHome() {
        env.window().navigate("contatti/" + UUID.randomUUID(), HomeView.class);

        assertInstanceOf(HomeView.class, env.window().getCurrentView());
        assertEquals("Il contatto richiesto non esiste.", env.window().findNotification().getText());
    }

    @Test
    void contattoSenzaCampiFacoltativiNascondeRiquadroDatiEMostraStoricoVuoto() {
        Contatto minimo = new Contatto(
                UUID.randomUUID(), "Cantiere Alfa", null, null, List.of(), null, null, null);
        env.contatti().aggiungiDiretto(minimo);

        env.window().navigate(HomeView.class);
        env.navigatore().vaiASchedaContatto(minimo.id());

        assertEquals("Cantiere Alfa", env.window().findH1().component().getText());
        assertFalse(env.window().findCard().withClassName("mplan-card-dati").exists());
        assertTrue(env.window().findSpan().withText("Nessuna attività registrata per questo contatto.").exists());
        assertFalse(env.window().findSpan().withClassName("mplan-sezione-contatore").exists());
    }

    @Test
    void contattoPrivatoCompletoMostraRecapitiLinkTelDatiFiscaliEStoricoCliccabile() {
        Contatto privato = new Contatto(
                UUID.randomUUID(),
                "Mario",
                "Rossi",
                "Via Roma 10, Bergamo",
                List.of("+39 333 111222", "+39 035 444555"),
                "RSSMRA80A01A794X",
                "12345678901",
                TipoContatto.PRIVATO);
        env.contatti().aggiungiDiretto(privato);
        Attivita att1 = env.attivita().aggiungiDiretta(new Attivita(
                UUID.randomUUID(), privato.id(), "Sopralluogo", LocalDate.of(2026, 12, 9),
                null, null, null, StatoAttivita.COMPLETATA, null));
        env.attivita().aggiungiDiretta(new Attivita(
                UUID.randomUUID(), privato.id(), "Montaggio", LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 0), null, null, StatoAttivita.DA_FARE, null));

        env.window().navigate(HomeView.class);
        env.navigatore().vaiASchedaContatto(privato.id());

        assertEquals("Mario Rossi", env.window().findH1().component().getText());
        assertTrue(env.window().findCard().withClassName("mplan-card-dati").component().isVisible());
        assertTrue(env.window().findButton().withAriaLabel("Copia indirizzo").exists());
        assertTrue(env.window().findAnchor().withAriaLabel("Chiama +39 333 111222").exists());
        assertEquals("tel:+39333111222",
                env.window().findAnchor().withAriaLabel("Chiama +39 333 111222").component().getHref());
        assertTrue(env.window().findSpan().withText("Codice fiscale").exists());
        assertTrue(env.window().findSpan().withText("Partita IVA").exists());
        assertEquals("2 attività", env.window().findSpan().withClassName("mplan-sezione-contatore").getText());

        // Click sulla prima attività dello storico -> apre FormAttivitaView su att1.
        VirtualList<?> lista = env.window().find(VirtualList.class).single();
        Div riga0 = (Div) env.window().test(lista).getItemComponent(0);
        AmbienteTestUI.cliccaComponenteVirtuale(riga0);
        assertInstanceOf(FormAttivitaView.class, env.window().getCurrentView());
        assertEquals(att1.titolo(), env.window().findTextField().withLabel("Titolo").component().getValue());

        env.window().findButton().withText("Indietro").atIndex(1).click();
        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());

        // Modifica contatto e Nuova attività.
        env.window().findButton().withText("Modifica contatto").click();
        assertInstanceOf(FormContattoView.class, env.window().getCurrentView());
        env.window().findButton().withText("Indietro").atIndex(1).click();

        env.window().findButton().withText("Nuova attività").click();
        assertInstanceOf(FormAttivitaView.class, env.window().getCurrentView());
    }

    @Test
    void contattoAziendaMostraCampoFiscaleUnificatoODistintoSeDiverso() {
        Contatto unificato = new Contatto(
                UUID.randomUUID(), "Beta Srl", null, null, List.of(),
                "12345678901", "12345678901", TipoContatto.AZIENDA);
        Contatto discordante = new Contatto(
                UUID.randomUUID(), "Gamma Srl", null, null, List.of(),
                "12345678901", "99999999999", TipoContatto.AZIENDA);
        env.contatti().aggiungiDiretto(unificato);
        env.contatti().aggiungiDiretto(discordante);

        env.window().navigate("contatti/" + unificato.id(), SchedaContattoView.class);
        assertTrue(env.window().findSpan().withText("P.IVA / C.F.").exists());
        assertFalse(env.window().findSpan().withText("Codice fiscale").exists());

        env.window().navigate("contatti/" + discordante.id(), SchedaContattoView.class);
        assertFalse(env.window().findSpan().withText("P.IVA / C.F.").exists());
        assertTrue(env.window().findSpan().withText("Codice fiscale").exists());
        assertTrue(env.window().findSpan().withText("Partita IVA").exists());
    }
}
