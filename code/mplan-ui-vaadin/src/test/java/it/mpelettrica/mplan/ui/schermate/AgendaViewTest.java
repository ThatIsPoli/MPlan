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
import it.mpelettrica.mplan.ui.componenti.LocalizzazioneDate;
import it.mpelettrica.mplan.ui.componenti.SelettoreData;
import it.mpelettrica.mplan.ui.navigazione.VistaAgenda;
import it.mpelettrica.mplan.ui.testsupport.AmbienteTestUI;

/**
 * Test browserless per {@link AgendaView}: viste Giorno/Settimana/Mese, frecce, pulsante Oggi,
 * salto diretto a data, mantenimento stato al ritorno da un'attivita' e percorso rapido Q9.
 */
class AgendaViewTest {

    private AmbienteTestUI env;
    private Contatto cliente;

    @BeforeEach
    void prepara() {
        env = new AmbienteTestUI();
        cliente = env.contatti().aggiungiDiretto(new Contatto(
                UUID.randomUUID(), "Marco", "Verdi", null, List.of(), null, null, null));
    }

    @AfterEach
    void chiudi() {
        env.close();
    }

    @Test
    void aperturaSuOggiCambioVisteFrecceOggiESaltoAData() {
        LocalDate oggi = env.agenda().oggi();
        env.attivita().aggiungiDiretta(new Attivita(
                UUID.randomUUID(), cliente.id(), "Lavoro oggi", oggi,
                LocalTime.of(9, 0), null, null, StatoAttivita.DA_FARE, null));
        env.attivita().aggiungiDiretta(new Attivita(
                UUID.randomUUID(), cliente.id(), "Lavoro Natale", LocalDate.of(2026, 12, 25),
                null, null, null, StatoAttivita.PARZIALE, null));

        env.window().navigate(AgendaView.class);

        // Apertura predefinita su oggi nella vista Giorno.
        assertEquals(VistaAgenda.GIORNO, env.window().findSelect(VistaAgenda.class).getSelected());
        assertEquals(LocalizzazioneDate.formattaDataEstesa(oggi),
                env.window().findSpan().withClassName("mplan-etichetta-giorno").getText());
        VirtualList<?> lista = env.window().find(VirtualList.class).single();
        assertEquals(1, env.window().test(lista).size());

        // Passa a Settimana e verifica salto con SelettoreData mantenendo la vista Settimana.
        env.window().findSelect(VistaAgenda.class).withAriaLabel("Vista agenda").selectItem("Settimana");
        assertTrue(env.window().findDiv().withClassName("mplan-agenda-settimana").component().isVisible());

        SelettoreData vaiA = env.window().find(SelettoreData.class).single();
        env.window().findTextField().inside(vaiA).setValue("25/12/2026");
        assertEquals(VistaAgenda.SETTIMANA, env.window().findSelect(VistaAgenda.class).getSelected());
        assertTrue(env.window().findDiv().withClassName("mplan-settimana-voce")
                .withCondition(d -> d.getElement().getTextRecursively().contains("Lavoro Natale")).exists());

        // Data non valida: mostra errore e resta sul periodo corrente.
        env.window().findTextField().inside(vaiA).setValue("31/02/2026");
        assertTrue(vaiA.isInvalid());
        assertEquals(LocalDate.of(2026, 12, 25), env.navigatore().dataAgenda());

        // Svuotare il campo dopo una data non valida in agenda mantiene lo stato di errore (data obbligatoria).
        env.window().findTextField().inside(vaiA).setValue("");
        assertTrue(vaiA.isInvalid());
        assertEquals(LocalDate.of(2026, 12, 25), env.navigatore().dataAgenda());

        // Pulsante Oggi riporta ad oggi mantenendo la vista Settimana.
        env.window().findButton().withText("Oggi").withoutClassName("mplan-cal-footer-btn").click();
        assertEquals(oggi, env.navigatore().dataAgenda());
        assertEquals(VistaAgenda.SETTIMANA, env.navigatore().vistaAgenda());
        assertFalse(vaiA.isInvalid());

        // Click su un giorno della settimana apre la vista Giorno su quel giorno.
        env.window().findNativeButton().withAriaLabel("Apri venerdì 11/12/2026").click();
        assertEquals(VistaAgenda.GIORNO, env.navigatore().vistaAgenda());
        assertEquals(LocalDate.of(2026, 12, 11), env.navigatore().dataAgenda());
    }

    @Test
    void aperturaAttivitaDaAgendaERitornoConservaVistaEPeriodo() {
        LocalDate data = LocalDate.of(2026, 11, 18);
        env.attivita().aggiungiDiretta(new Attivita(
                UUID.randomUUID(), cliente.id(), "Manutenzione novembre", data,
                null, null, null, StatoAttivita.DA_FARE, null));

        env.window().navigate(AgendaView.class);
        env.window().findSelect(VistaAgenda.class).withAriaLabel("Vista agenda").selectItem("Mese");
        env.window().findButton().withAriaLabel("Mese precedente").withoutClassName("mplan-cal-nav").click();
        assertEquals("novembre 2026",
                env.window().findSpan().withClassName("mplan-etichetta-giorno").getText());

        env.window().findDiv().withClassName("mplan-mese-voce")
                .withCondition(d -> d.getElement().getTextRecursively().contains("Manutenzione novembre")).click();
        assertInstanceOf(FormAttivitaView.class, env.window().getCurrentView());

        env.window().findButton().withText("Indietro").atIndex(1).click();
        assertInstanceOf(AgendaView.class, env.window().getCurrentView());
        assertEquals(VistaAgenda.MESE, env.window().findSelect(VistaAgenda.class).getSelected());
        assertEquals("novembre 2026",
                env.window().findSpan().withClassName("mplan-etichetta-giorno").getText());
    }

    @Test
    void pulsanteIndietroDellAgendaTornaAllaSchermataDiProvenienza() {
        env.window().navigate(HomeView.class);
        env.navigatore().vaiASchedaContatto(cliente.id());
        env.navigatore().vaiAAgenda();
        assertInstanceOf(AgendaView.class, env.window().getCurrentView());

        env.window().findButton().withText("Indietro").click();
        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());
    }

    @Test
    void flussoRapidoCreazioneAttivitaDaHomeInMenoDiSeiAzioni() {
        // Verifica Q9: dalla Home al salvataggio della nuova attivita' in 3 clic + digitazione titolo.
        env.window().navigate(HomeView.class);

        // 1. Click riga contatto -> 2. Nuova attività -> (digitazione titolo) -> 3. Salva.
        env.window().findGrid(Contatto.class).clickRow(0);
        env.window().findButton().withText("Nuova attività").click();
        env.window().findTextField().withLabel("Titolo").setValue("Intervento rapido");
        env.window().findButton().withText("Salva").click();

        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());
        VirtualList<?> lista = env.window().find(VirtualList.class).single();
        assertEquals(1, env.window().test(lista).size());
        Div riga = (Div) env.window().test(lista).getItemComponent(0);
        assertTrue(env.window().findSpan().inside(riga).withText("Intervento rapido").exists());
    }
}
