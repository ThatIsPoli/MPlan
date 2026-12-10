package it.mpelettrica.mplan.ui.componenti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.html.Span;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.VoceAgenda;

/**
 * Test di unità per {@link SupportoAttivita} (visibilità package-private).
 */
class SupportoAttivitaTest {

    @Test
    void badgeEPuntiRappresentanoTuttiGliStati() {
        for (StatoAttivita stato : StatoAttivita.values()) {
            Badge salvato = SupportoAttivita.creaBadgeStato(stato);
            assertEquals(SupportoAttivita.nomeStato(stato), salvato.getText());
            assertTrue(salvato.hasClassName("mplan-stato-badge"));
            assertTrue(salvato.hasClassName(SupportoAttivita.classeStato(stato)));

            Badge bozza = SupportoAttivita.creaBadgeStatoDaSalvare(stato);
            assertEquals(SupportoAttivita.nomeStato(stato) + " · da salvare", bozza.getText());
            assertTrue(bozza.hasClassName("mplan-stato-da-salvare"));

            Span punto = SupportoAttivita.creaPuntoStato(stato);
            assertTrue(punto.hasClassName("mplan-stato-punto"));
            assertTrue(punto.hasClassName(SupportoAttivita.classeStato(stato)));
            assertEquals("true", punto.getElement().getAttribute("aria-hidden"));
        }
    }

    @Test
    void formattazioneOraDescrizioneAccessibileETooltip() {
        Attivita senzaOra = new Attivita(
                UUID.randomUUID(), UUID.randomUUID(), "Sopralluogo",
                LocalDate.of(2026, 12, 10), null, null, null, StatoAttivita.DA_FARE, null);
        Attivita conOra = new Attivita(
                UUID.randomUUID(), UUID.randomUUID(), "Montaggio",
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 15), null, null, StatoAttivita.PARZIALE, null);

        assertEquals("—", SupportoAttivita.formattaOra(senzaOra, "—"));
        assertEquals("In giornata", SupportoAttivita.formattaOraAgenda(senzaOra));
        assertEquals("09:15", SupportoAttivita.formattaOraAgenda(conOra));

        VoceAgenda voce = new VoceAgenda("Mario Rossi", conOra);
        assertEquals("10/12/2026, 09:15, Mario Rossi, Montaggio, Parziale",
                SupportoAttivita.descrizioneAccessibileAgenda(voce));
        assertEquals("09:15 · Mario Rossi – Montaggio", SupportoAttivita.tooltipAgenda(voce));
    }

    @Test
    void raggruppaPerGiornoMantieneOrdineDelleVoci() {
        LocalDate giorno1 = LocalDate.of(2026, 12, 10);
        LocalDate giorno2 = LocalDate.of(2026, 12, 11);
        VoceAgenda v1 = new VoceAgenda("A", new Attivita(
                UUID.randomUUID(), UUID.randomUUID(), "Prima", giorno1, null, null, null, StatoAttivita.DA_FARE, null));
        VoceAgenda v2 = new VoceAgenda("B", new Attivita(
                UUID.randomUUID(), UUID.randomUUID(), "Seconda", giorno2, null, null, null, StatoAttivita.DA_FARE, null));
        VoceAgenda v3 = new VoceAgenda("C", new Attivita(
                UUID.randomUUID(), UUID.randomUUID(), "Terza", giorno1, LocalTime.of(10, 0), null, null,
                StatoAttivita.DA_FARE, null));

        Map<LocalDate, List<VoceAgenda>> raggruppate = SupportoAttivita.raggruppaPerGiorno(List.of(v1, v2, v3));
        assertEquals(List.of(v1, v3), raggruppate.get(giorno1));
        assertEquals(List.of(v2), raggruppate.get(giorno2));
    }
}
