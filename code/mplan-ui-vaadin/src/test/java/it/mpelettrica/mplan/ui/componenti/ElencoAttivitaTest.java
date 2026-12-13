package it.mpelettrica.mplan.ui.componenti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.virtuallist.VirtualList;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.VoceAgenda;
import it.mpelettrica.mplan.ui.testsupport.AmbienteTestUI;

/**
 * Test browserless per {@link ElencoAttivita}: stato vuoto, storico, agenda, troncamento motivo e
 * soglia lista lunga (boundary 12 ON / 13 OFF).
 */
class ElencoAttivitaTest {

    @Test
    void statoVuotoMostraMessaggioDiversoTraStoricoEAgenda() {
        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(() -> new ElencoAttivita(_ -> { }))) {
            ElencoAttivita elenco = window.find(ElencoAttivita.class).single();

            elenco.mostraStorico(List.of());
            assertTrue(elenco.hasClassName("mplan-elenco-storico"));
            assertTrue(window.findSpan().withText("Nessuna attività registrata per questo contatto.").exists());

            elenco.mostraAgenda(List.of());
            assertTrue(elenco.hasClassName("mplan-elenco-agenda"));
            assertFalse(elenco.hasClassName("mplan-elenco-storico"));
            assertTrue(window.findSpan().withText("Nessuna attività in questo giorno.").exists());
        }
    }

    @Test
    void mostraStoricoEAgendaConRigaNormaleAnnullataEClick() {
        List<UUID> cliccate = new ArrayList<>();
        UUID idNormale = UUID.randomUUID();
        UUID idAnnullata = UUID.randomUUID();
        UUID idContatto = UUID.randomUUID();

        Attivita normale = new Attivita(
                idNormale, idContatto, "Controllo quadri", LocalDate.of(2026, 12, 10),
                null, null, null, StatoAttivita.DA_FARE, null);
        String motivoLungo = "M".repeat(95);
        Attivita annullata = new Attivita(
                idAnnullata, idContatto, "Riparazione citofono", LocalDate.of(2026, 12, 11),
                LocalTime.of(14, 30), null, null, StatoAttivita.ANNULLATA, motivoLungo);
        Attivita annullataBreve = new Attivita(
                UUID.randomUUID(), idContatto, "Verifica luce", LocalDate.of(2026, 12, 12),
                LocalTime.of(15, 0), null, null, StatoAttivita.ANNULLATA, "Pioggia forte");

        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(
                () -> new ElencoAttivita(cliccate::add))) {
            ElencoAttivita elenco = window.find(ElencoAttivita.class).single();

            elenco.mostraStorico(List.of(normale, annullata, annullataBreve));
            window.roundTrip();
            VirtualList<?> lista = window.find(VirtualList.class).single();
            assertFalse(lista.hasClassName("mplan-elenco-lungo"));

            var tester = window.test(lista);
            assertEquals(3, tester.size());

            Div riga0 = (Div) tester.getItemComponent(0);
            assertTrue(riga0.hasClassName("mplan-stato-da-fare"));
            assertFalse(riga0.hasClassName("mplan-attivita-annullata"));
            AmbienteTestUI.cliccaComponenteVirtuale(riga0);
            assertEquals(List.of(idNormale), cliccate);

            Div riga1 = (Div) tester.getItemComponent(1);
            assertTrue(riga1.hasClassName("mplan-attivita-annullata"));
            String snippet = riga1.getElement().getTextRecursively();
            assertTrue(snippet.contains("M".repeat(90) + "…"));

            Div riga2 = (Div) tester.getItemComponent(2);
            assertTrue(riga2.getElement().getTextRecursively().contains("Pioggia forte"));
            assertFalse(riga2.getElement().getTextRecursively().contains("Pioggia forte…"));

            // Ora passa in modalità agenda.
            elenco.mostraAgenda(List.of(
                    new VoceAgenda("Mario Rossi", normale),
                    new VoceAgenda("Luigi Verdi", annullata)));
            window.roundTrip();
            assertEquals(2, window.test(lista).size());
            Div rigaAgenda0 = (Div) window.test(lista).getItemComponent(0);
            String testoAgenda0 = rigaAgenda0.getElement().getTextRecursively();
            assertTrue(testoAgenda0.contains("In giornata"));
            assertTrue(testoAgenda0.contains("Mario Rossi"));
        }
    }

    @Test
    void sogliaListaLungaScattaOltreDodiciElementi() {
        UUID idContatto = UUID.randomUUID();
        List<Attivita> dodici = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            dodici.add(new Attivita(
                    UUID.randomUUID(), idContatto, "Att " + i, LocalDate.of(2026, 12, 10),
                    null, null, null, StatoAttivita.DA_FARE, null));
        }

        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(() -> new ElencoAttivita(_ -> { }))) {
            ElencoAttivita elenco = window.find(ElencoAttivita.class).single();
            VirtualList<?> lista = window.find(VirtualList.class).single();

            elenco.mostraStorico(dodici);
            assertFalse(lista.hasClassName("mplan-elenco-lungo"));

            List<Attivita> tredici = new ArrayList<>(dodici);
            tredici.add(new Attivita(
                    UUID.randomUUID(), idContatto, "Att 12", LocalDate.of(2026, 12, 10),
                    null, null, null, StatoAttivita.DA_FARE, null));
            elenco.mostraStorico(tredici);
            assertTrue(lista.hasClassName("mplan-elenco-lungo"));
        }
    }
}
