package it.mpelettrica.mplan.ui.navigazione;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vaadin.flow.component.UI;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.ui.schermate.AgendaView;
import it.mpelettrica.mplan.ui.schermate.FormAttivitaView;
import it.mpelettrica.mplan.ui.schermate.FormContattoView;
import it.mpelettrica.mplan.ui.schermate.HomeView;
import it.mpelettrica.mplan.ui.schermate.SchedaContattoView;
import it.mpelettrica.mplan.ui.testsupport.AmbienteTestUI;

/**
 * Test di unità e integrazione per {@link Navigatore}: rotte, pila di ritorno,
 * stato agenda e conservazione dello stato in caso di uscita annullata da un form.
 */
class NavigatoreTest {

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
    void fuoriDaUnaSessioneUiLanciaIllegalStateException() {
        UI.setCurrent(null);
        Navigatore isolato = new Navigatore();
        assertThrows(IllegalStateException.class, isolato::vaiAHome);
    }

    @Test
    void navigazionePilaRotteEIndietroOppureScheda() {
        Contatto c = new Contatto(UUID.randomUUID(), "Mario", "Rossi", null, List.of(), null, null, null);
        Attivita a = new Attivita(
                UUID.randomUUID(), c.id(), "Verifica", LocalDate.of(2026, 12, 10), null, null, null,
                StatoAttivita.DA_FARE, null);
        env.contatti().aggiungiDiretto(c);
        env.attivita().aggiungiDiretta(a);

        env.window().navigate(HomeView.class);
        Navigatore nav = env.navigatore();

        nav.vaiASchedaContatto(c.id());
        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());

        nav.vaiANuovaAttivita(c.id());
        assertInstanceOf(FormAttivitaView.class, env.window().getCurrentView());

        nav.indietro();
        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());

        nav.vaiAModificaContatto(c.id());
        assertInstanceOf(FormContattoView.class, env.window().getCurrentView());

        nav.indietro();
        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());

        nav.indietro();
        assertInstanceOf(HomeView.class, env.window().getCurrentView());

        // Con pila vuota indietro() resta su HomeView.
        nav.indietro();
        assertInstanceOf(HomeView.class, env.window().getCurrentView());

        // Apertura diretta di un'attività senza pila precedente: indietroOppureScheda va alla scheda contatto.
        nav.vaiAHome();
        env.window().navigate("attivita/" + a.id(), FormAttivitaView.class);
        nav.indietroOppureScheda(c.id());
        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());
    }

    @Test
    void vaiAHomeAnnullatoDaDialogoFormNonSvuotaLaPilaRotte() {
        Contatto c = new Contatto(UUID.randomUUID(), "Mario", "Rossi", null, List.of(), null, null, null);
        env.contatti().aggiungiDiretto(c);

        env.window().navigate(HomeView.class);
        Navigatore nav = env.navigatore();
        nav.vaiASchedaContatto(c.id());
        nav.vaiAModificaContatto(c.id());
        assertInstanceOf(FormContattoView.class, env.window().getCurrentView());

        // Rende il form modificato, poi prova a uscire dalla barra superiore verso Rubrica.
        env.window().findTextField().withLabel("Nome").setValue("Mario Modificato");
        env.window().findButton().withText("Rubrica").click();

        // L'utente annulla l'uscita restando nel form.
        env.window().findButton().withText("Resta nel form").click();
        assertInstanceOf(FormContattoView.class, env.window().getCurrentView());

        // Premendo Indietro nel form la pila deve ancora ricordare SchedaContattoView.
        env.window().findButton().withText("Indietro").atIndex(1).click();
        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());
    }

    @Test
    void vaiAAgendaAnnullatoDaDialogoFormNonDimenticaPeriodoEVistaAgenda() {
        Contatto c = new Contatto(UUID.randomUUID(), "Elena", "Verdi", null, List.of(), null, null, null);
        LocalDate dataPassata = LocalDate.of(2026, 11, 15);
        Attivita a = new Attivita(
                UUID.randomUUID(), c.id(), "Lavoro Novembre", dataPassata, null, null, null,
                StatoAttivita.DA_FARE, null);
        env.contatti().aggiungiDiretto(c);
        env.attivita().aggiungiDiretta(a);

        env.window().navigate(AgendaView.class);
        env.window().findSelect(VistaAgenda.class).withAriaLabel("Vista agenda").selectItem("Mese");
        env.window().findButton().withAriaLabel("Mese precedente").withoutClassName("mplan-cal-nav").click();
        env.window().findDiv().withClassName("mplan-mese-voce")
                .withCondition(d -> d.getElement().getTextRecursively().contains("Lavoro Novembre")).click();
        assertInstanceOf(FormAttivitaView.class, env.window().getCurrentView());

        // Modifica non salvata nel form, poi clic su Agenda nella topbar e scelta di restare nel form.
        env.window().findTextField().withLabel("Titolo").setValue("Lavoro modificato");
        env.window().findButton().withText("Agenda").click();
        env.window().findButton().withText("Resta nel form").click();

        // Stato agenda nel navigatore intatto e ritorno all'agenda sul mese di novembre 2026.
        assertEquals(VistaAgenda.MESE, env.navigatore().vistaAgenda());
        assertEquals(LocalDate.of(2026, 11, 10), env.navigatore().dataAgenda());

        env.window().findButton().withText("Indietro").atIndex(1).click();
        assertInstanceOf(AgendaView.class, env.window().getCurrentView());
        assertEquals(VistaAgenda.MESE, env.navigatore().vistaAgenda());
        assertEquals(LocalDate.of(2026, 11, 10), env.navigatore().dataAgenda());
    }

    @Test
    void vaiAAgendaResettaDataEVistaMemorizzateQuandoLaNavigazioneAvviene() {
        env.window().navigate(HomeView.class);
        Navigatore nav = env.navigatore();
        nav.aggiornaDataAgenda(LocalDate.of(2026, 11, 1));
        nav.aggiornaVistaAgenda(VistaAgenda.MESE);

        nav.vaiAAgenda();
        assertInstanceOf(AgendaView.class, env.window().getCurrentView());
        assertEquals(env.agenda().oggi(), nav.dataAgenda());
        assertEquals(VistaAgenda.GIORNO, nav.vistaAgenda());

        nav.aggiornaDataAgenda(null);
        nav.aggiornaVistaAgenda(null);
        assertNull(nav.dataAgenda());
        assertNull(nav.vistaAgenda());

        // Chiamata diretta a vaiAAgenda() mentre si e' gia' su agenda: resetta periodo e vista.
        nav.aggiornaDataAgenda(LocalDate.of(2026, 11, 1));
        nav.aggiornaVistaAgenda(VistaAgenda.MESE);
        nav.vaiAAgenda();
        assertInstanceOf(AgendaView.class, env.window().getCurrentView());
        assertEquals(env.agenda().oggi(), nav.dataAgenda());
        assertEquals(VistaAgenda.GIORNO, nav.vistaAgenda());
    }

    @Test
    void uscitaAnnullataRimuoveListenerPendenteENonCorrompePilaSuIndietroODiretta() {
        Contatto c = new Contatto(UUID.randomUUID(), "Elena", "Verdi", null, List.of(), null, null, null);
        LocalDate dataPassata = LocalDate.of(2026, 11, 15);
        Attivita a = new Attivita(
                UUID.randomUUID(), c.id(), "Lavoro Novembre", dataPassata, null, null, null,
                StatoAttivita.DA_FARE, null);
        env.contatti().aggiungiDiretto(c);
        env.attivita().aggiungiDiretta(a);

        env.window().navigate(AgendaView.class);
        env.window().findSelect(VistaAgenda.class).withAriaLabel("Vista agenda").selectItem("Mese");
        env.window().findButton().withAriaLabel("Mese precedente").withoutClassName("mplan-cal-nav").click();
        env.window().findDiv().withClassName("mplan-mese-voce")
                .withCondition(d -> d.getElement().getTextRecursively().contains("Lavoro Novembre")).click();
        assertInstanceOf(FormAttivitaView.class, env.window().getCurrentView());

        // Rende il form sporco, prova ad andare in Agenda dalla topbar e annulla.
        env.window().findTextField().withLabel("Titolo").setValue("Titolo modificato");
        env.window().findButton().withText("Agenda").click();
        env.window().findButton().withText("Resta nel form").click();

        // Anche annullando una chiamata diretta a nav.indietro() la pila non deve essere consumata.
        env.navigatore().indietro();
        env.window().findButton().withText("Resta nel form").click();

        // Ripristina il titolo originale (form pulito) e simula ritorno diretto (es. tasto Indietro del browser):
        // il vecchio listener pendente di vaiAAgenda() non deve scattare ne' resettare vista/data agenda.
        env.window().findTextField().withLabel("Titolo").setValue("Lavoro Novembre");
        env.window().navigate(AgendaView.class);
        assertEquals(VistaAgenda.MESE, env.navigatore().vistaAgenda());
        assertEquals(LocalDate.of(2026, 11, 10), env.navigatore().dataAgenda());

        // Rientrando e tornando con Indietro del form, la pila e' ancora coerente.
        env.navigatore().vaiAApriAttivita(a.id());
        env.window().findButton().withText("Indietro").atIndex(1).click();
        assertInstanceOf(AgendaView.class, env.window().getCurrentView());
    }
}
