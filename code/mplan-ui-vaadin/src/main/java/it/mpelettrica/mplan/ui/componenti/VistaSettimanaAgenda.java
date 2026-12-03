package it.mpelettrica.mplan.ui.componenti;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import com.vaadin.flow.component.Focusable;
import com.vaadin.flow.component.HasAriaLabel;
import com.vaadin.flow.component.HasAriaRole;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.Shortcuts;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.VoceAgenda;

/**
 * Griglia settimanale dell'agenda: sette colonne dal lunedi' alla domenica con il riepilogo
 * delle attivita' di ciascun giorno.
 * <p>
 * Cliccando sull'intestazione di un giorno si passa alla vista Giorno su quella data; cliccando
 * su una scheda o attivandola da tastiera (Invio o Spazio) si apre l'attivita' corrispondente.
 */
public final class VistaSettimanaAgenda extends Div {

    private static final long serialVersionUID = 1L;

    private static final int GIORNI_SETTIMANA = 7;

    private final Consumer<UUID> suApriAttivita;

    private final Consumer<LocalDate> suApriGiorno;

    /**
     * Crea il contenitore della vista settimanale, inizialmente nascosto.
     *
     * @param suApriAttivita azione eseguita quando l'utente apre un'attivita'; non {@code null}
     * @param suApriGiorno   azione eseguita quando l'utente apre un giorno; non {@code null}
     */
    public VistaSettimanaAgenda(Consumer<UUID> suApriAttivita, Consumer<LocalDate> suApriGiorno) {
        this.suApriAttivita = suApriAttivita;
        this.suApriGiorno = suApriGiorno;
        addClassName("mplan-agenda-settimana");
        setVisible(false);
    }

    /**
     * Mostra le sette giornate a partire dal lunedi' indicato, evidenziando il giorno odierno
     * e il giorno attualmente selezionato nell'agenda.
     *
     * @param lunedi      il primo giorno della settimana da mostrare; non {@code null}
     * @param oggi        la data corrente; non {@code null}
     * @param selezionata la data selezionata nell'agenda; non {@code null}
     * @param voci        tutte le voci della settimana; non {@code null}
     */
    public void mostra(LocalDate lunedi, LocalDate oggi, LocalDate selezionata, List<VoceAgenda> voci) {
        Map<LocalDate, List<VoceAgenda>> perGiorno = ElencoAttivita.raggruppaPerGiorno(voci);
        removeAll();
        for (int i = 0; i < GIORNI_SETTIMANA; i++) {
            LocalDate giorno = lunedi.plusDays(i);
            add(creaColonna(giorno, oggi, selezionata, perGiorno.getOrDefault(giorno, List.of())));
        }
    }

    private Div creaColonna(LocalDate giorno, LocalDate oggi, LocalDate selezionata, List<VoceAgenda> voci) {
        Div colonna = new Div();
        colonna.addClassName("mplan-settimana-giorno");
        colonna.setClassName("mplan-agenda-oggi", giorno.equals(oggi));
        colonna.setClassName("mplan-agenda-selezionato", giorno.equals(selezionata));
        colonna.add(creaIntestazioneGiorno(giorno), creaListaGiorno(voci));
        return colonna;
    }

    private Button creaIntestazioneGiorno(LocalDate giorno) {
        Button intestazione = new Button(LocalizzazioneDate.formattaGiornoBreve(giorno),
                evento -> suApriGiorno.accept(giorno));
        intestazione.addThemeVariants(ButtonVariant.TERTIARY);
        intestazione.addClassName("mplan-settimana-intestazione");
        intestazione.setAriaLabel("Apri " + LocalizzazioneDate.formattaDataEstesa(giorno));
        return intestazione;
    }

    private Div creaListaGiorno(List<VoceAgenda> voci) {
        Div lista = new Div();
        lista.addClassName("mplan-settimana-attivita");
        if (voci.isEmpty()) {
            Span vuoto = new Span("Nessuna attività");
            vuoto.addClassName("mplan-settimana-vuoto");
            lista.add(vuoto);
            return lista;
        }
        for (VoceAgenda voce : voci) {
            lista.add(creaVoce(voce));
        }
        return lista;
    }

    private ElementoAttivabile creaVoce(VoceAgenda voce) {
        Attivita att = voce.attivita();
        ElementoAttivabile card = creaElementoAttivabile(att.id(), ElencoAttivita.descrizioneAccessibileAgenda(voce));
        card.addClassNames("mplan-settimana-voce", ElencoAttivita.classeStato(att.stato()));
        card.setClassName("mplan-attivita-annullata", att.stato() == StatoAttivita.ANNULLATA);
        card.setTitle(ElencoAttivita.formattaOraAgenda(att) + " · " + voce.nomeContatto() + " – " + att.titolo());

        Span titolo = new Span(att.titolo());
        titolo.addClassName("mplan-settimana-titolo");

        Span contatto = new Span(voce.nomeContatto());
        contatto.addClassName("mplan-settimana-contatto");

        card.add(creaMeta(att), titolo, contatto);
        return card;
    }

    private static Div creaMeta(Attivita att) {
        Div meta = new Div();
        meta.addClassName("mplan-settimana-meta");

        Span ora = new Span(ElencoAttivita.formattaOraAgenda(att));
        ora.addClassName("mplan-settimana-ora");
        ora.setClassName("mplan-riga-ora-flessibile", att.ora() == null);

        meta.add(ora, ElencoAttivita.creaPuntoStato(att.stato()));
        return meta;
    }

    private ElementoAttivabile creaElementoAttivabile(UUID idAttivita, String ariaLabel) {
        ElementoAttivabile elemento = new ElementoAttivabile();
        elemento.setTabIndex(0);
        elemento.setAriaRole("button");
        elemento.setAriaLabel(ariaLabel);
        elemento.addClickListener(evento -> suApriAttivita.accept(idAttivita));
        Shortcuts.addShortcutListener(elemento, () -> suApriAttivita.accept(idAttivita), Key.ENTER)
                .listenOn(elemento);
        Shortcuts.addShortcutListener(elemento, () -> suApriAttivita.accept(idAttivita), Key.SPACE)
                .listenOn(elemento);
        return elemento;
    }

    /**
     * Contenitore attivabile da tastiera e con il puntatore, esposto alle tecnologie assistive
     * come un pulsante.
     */
    private static final class ElementoAttivabile extends Div
            implements Focusable<ElementoAttivabile>, HasAriaRole, HasAriaLabel {

        private static final long serialVersionUID = 1L;
    }
}
