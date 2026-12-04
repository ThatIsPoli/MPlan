package it.mpelettrica.mplan.ui.componenti;

import java.util.Objects;

import com.vaadin.flow.component.Focusable;
import com.vaadin.flow.component.HasAriaLabel;
import com.vaadin.flow.component.HasAriaRole;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.Shortcuts;
import com.vaadin.flow.component.html.Div;

/**
 * Contenitore attivabile da tastiera (Invio o Spazio) e con il puntatore, esposto alle
 * tecnologie assistive come un pulsante.
 */
final class ElementoAttivabile extends Div
        implements Focusable<ElementoAttivabile>, HasAriaRole, HasAriaLabel {

    private static final long serialVersionUID = 1L;

    private ElementoAttivabile() {
    }

    /**
     * Crea un contenitore attivabile senza etichetta ARIA esplicita (ad esempio quando il nome
     * accessibile e' gia' gestito dal contenitore esterno).
     *
     * @param azione azione da eseguire al clic o alla pressione di Invio o Spazio; non {@code null}
     * @return il contenitore configurato
     */
    static ElementoAttivabile crea(Runnable azione) {
        return crea(azione, null);
    }

    /**
     * Crea un contenitore attivabile con l'etichetta accessibile indicata.
     *
     * @param azione    azione da eseguire al clic o alla pressione di Invio o Spazio; non {@code null}
     * @param ariaLabel etichetta per le tecnologie assistive; puo' essere {@code null}
     * @return il contenitore configurato
     */
    static ElementoAttivabile crea(Runnable azione, String ariaLabel) {
        Objects.requireNonNull(azione, "azione");
        ElementoAttivabile elemento = new ElementoAttivabile();
        elemento.setTabIndex(0);
        elemento.setAriaRole("button");
        if (ariaLabel != null) {
            elemento.setAriaLabel(ariaLabel);
        }
        elemento.addClickListener(evento -> azione.run());
        Shortcuts.addShortcutListener(elemento, azione::run, Key.ENTER).listenOn(elemento);
        Shortcuts.addShortcutListener(elemento, azione::run, Key.SPACE).listenOn(elemento);
        return elemento;
    }
}
