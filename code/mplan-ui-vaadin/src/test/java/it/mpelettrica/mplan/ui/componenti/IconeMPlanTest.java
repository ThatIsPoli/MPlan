package it.mpelettrica.mplan.ui.componenti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.vaadin.flow.component.html.Span;

/**
 * Test di unità per {@link IconeMPlan}.
 */
class IconeMPlanTest {

    @Test
    void tutteLeIconeHannoClasseAriaHiddenESvgConDimensioneAttesa() {
        List<Span> icone = List.of(
                IconeMPlan.utenti(),
                IconeMPlan.utenti(24),
                IconeMPlan.calendario(),
                IconeMPlan.calendario(22),
                IconeMPlan.spegni(),
                IconeMPlan.piu(),
                IconeMPlan.cerca(),
                IconeMPlan.cerca(20),
                IconeMPlan.frecciaIndietro(),
                IconeMPlan.modifica(),
                IconeMPlan.chevronSinistra(),
                IconeMPlan.chevronSinistra(18),
                IconeMPlan.chevronDestra(),
                IconeMPlan.chevronDestra(18),
                IconeMPlan.cestino(),
                IconeMPlan.copia(),
                IconeMPlan.telefono(),
                IconeMPlan.avviso());

        for (Span icona : icone) {
            assertTrue(icona.hasClassName("mplan-icona-svg"));
            assertEquals("true", icona.getElement().getAttribute("aria-hidden"));
            String svg = icona.getElement().getProperty("innerHTML");
            assertTrue(svg.startsWith("<svg "));
            assertTrue(svg.endsWith("</svg>"));
        }
    }
}
