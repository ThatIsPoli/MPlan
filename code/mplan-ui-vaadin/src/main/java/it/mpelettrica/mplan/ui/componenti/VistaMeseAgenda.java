package it.mpelettrica.mplan.ui.componenti;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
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
 * Griglia mensile dell'agenda su sette colonne dal lunedi' alla domenica.
 * <p>
 * Su desktop ogni cella mostra fino a tre attivita' e l'eventuale collegamento alle altre;
 * su schermi stretti mostra un badge numerico tattile oltre al pulsante del giorno.
 */
public final class VistaMeseAgenda extends Div {

    private static final long serialVersionUID = 1L;

    private static final int MAX_VOCI_MESE = 3;

    private final Consumer<UUID> suApriAttivita;

    private final Consumer<LocalDate> suApriGiorno;

    /**
     * Crea il contenitore della vista mensile, inizialmente nascosto.
     *
     * @param suApriAttivita azione eseguita quando l'utente apre un'attivita'; non {@code null}
     * @param suApriGiorno   azione eseguita quando l'utente apre un giorno; non {@code null}
     */
    public VistaMeseAgenda(Consumer<UUID> suApriAttivita, Consumer<LocalDate> suApriGiorno) {
        this.suApriAttivita = suApriAttivita;
        this.suApriGiorno = suApriGiorno;
        addClassName("mplan-agenda-mese");
        setVisible(false);
    }

    /**
     * Restituisce il lunedi' da cui inizia la griglia del mese indicato.
     *
     * @param mese il mese da visualizzare; non {@code null}
     * @return il primo giorno mostrato nella griglia
     */
    public static LocalDate inizioGriglia(YearMonth mese) {
        LocalDate primoDelMese = mese.atDay(1);
        int offsetInizio = primoDelMese.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        return primoDelMese.minusDays(offsetInizio);
    }

    /**
     * Restituisce la domenica con cui termina la griglia del mese indicato.
     *
     * @param mese il mese da visualizzare; non {@code null}
     * @return l'ultimo giorno mostrato nella griglia
     */
    public static LocalDate fineGriglia(YearMonth mese) {
        LocalDate ultimoDelMese = mese.atEndOfMonth();
        int offsetFine = DayOfWeek.SUNDAY.getValue() - ultimoDelMese.getDayOfWeek().getValue();
        return ultimoDelMese.plusDays(offsetFine);
    }

    /**
     * Mostra la griglia completa del mese indicato, evidenziando il giorno odierno e quello
     * attualmente selezionato nell'agenda.
     *
     * @param mese        il mese da mostrare; non {@code null}
     * @param oggi        la data corrente; non {@code null}
     * @param selezionata la data selezionata nell'agenda; non {@code null}
     * @param voci        tutte le voci dell'intervallo della griglia; non {@code null}
     */
    public void mostra(YearMonth mese, LocalDate oggi, LocalDate selezionata, List<VoceAgenda> voci) {
        LocalDate inizio = inizioGriglia(mese);
        LocalDate fine = fineGriglia(mese);
        Map<LocalDate, List<VoceAgenda>> perGiorno = ElencoAttivita.raggruppaPerGiorno(voci);

        removeAll();
        add(creaIntestazione());

        Div griglia = new Div();
        griglia.addClassName("mplan-mese-griglia");
        for (LocalDate giorno = inizio; !giorno.isAfter(fine); giorno = giorno.plusDays(1)) {
            griglia.add(creaCella(giorno, mese, oggi, selezionata, perGiorno.getOrDefault(giorno, List.of())));
        }
        add(griglia);
    }

    private static Div creaIntestazione() {
        Div intestazione = new Div();
        intestazione.addClassName("mplan-mese-intestazione");
        for (DayOfWeek giorno : DayOfWeek.values()) {
            Span etichetta = new Span(LocalizzazioneDate.formattaGiornoSettimanaBreve(giorno));
            etichetta.addClassName("mplan-mese-intestazione-giorno");
            intestazione.add(etichetta);
        }
        return intestazione;
    }

    private Div creaCella(LocalDate giorno, YearMonth mese, LocalDate oggi, LocalDate selezionata,
            List<VoceAgenda> voci) {
        Div cella = new Div();
        cella.addClassName("mplan-mese-cella");
        cella.setClassName("mplan-mese-fuori", !YearMonth.from(giorno).equals(mese));
        cella.setClassName("mplan-agenda-oggi", giorno.equals(oggi));
        cella.setClassName("mplan-agenda-selezionato", giorno.equals(selezionata));
        cella.setClassName("mplan-mese-cella-vuota", voci.isEmpty());
        cella.add(creaPulsanteGiorno(giorno, voci.size()));

        if (!voci.isEmpty()) {
            cella.add(creaVociDesktop(giorno, voci), creaConteggioMobile(giorno, voci.size()));
        }
        return cella;
    }

    private Button creaPulsanteGiorno(LocalDate giorno, int numeroAttivita) {
        Button pulsanteGiorno = new Button(String.valueOf(giorno.getDayOfMonth()),
                evento -> suApriGiorno.accept(giorno));
        pulsanteGiorno.addThemeVariants(ButtonVariant.TERTIARY);
        pulsanteGiorno.addClassName("mplan-mese-giorno-btn");
        pulsanteGiorno.setAriaLabel(descrizioneGiorno(giorno, numeroAttivita));
        return pulsanteGiorno;
    }

    private Div creaVociDesktop(LocalDate giorno, List<VoceAgenda> voci) {
        Div lista = new Div();
        lista.addClassName("mplan-mese-voci");
        int visibili = Math.min(MAX_VOCI_MESE, voci.size());
        for (int i = 0; i < visibili; i++) {
            lista.add(creaChipVoce(voci.get(i)));
        }
        if (voci.size() > MAX_VOCI_MESE) {
            lista.add(creaPulsanteAltre(giorno, voci.size()));
        }
        return lista;
    }

    private ElementoAttivabile creaChipVoce(VoceAgenda voce) {
        Attivita att = voce.attivita();
        ElementoAttivabile chip = creaElementoAttivabile(att.id(), ElencoAttivita.descrizioneAccessibileAgenda(voce));
        chip.addClassNames("mplan-mese-voce", ElencoAttivita.classeStato(att.stato()));
        chip.setClassName("mplan-attivita-annullata", att.stato() == StatoAttivita.ANNULLATA);
        chip.setTitle(ElencoAttivita.formattaOraAgenda(att) + " · " + voce.nomeContatto() + " – " + att.titolo());

        Span titolo = new Span(att.titolo());
        titolo.addClassName("mplan-mese-voce-titolo");

        chip.add(ElencoAttivita.creaPuntoStato(att.stato()), titolo);
        return chip;
    }

    private Button creaPulsanteAltre(LocalDate giorno, int totale) {
        int extra = totale - MAX_VOCI_MESE;
        String testoExtra = "+" + extra + (extra == 1 ? " altra" : " altre");
        Button altre = new Button(testoExtra, evento -> suApriGiorno.accept(giorno));
        altre.addThemeVariants(ButtonVariant.TERTIARY);
        altre.addClassName("mplan-mese-altre");
        altre.setAriaLabel("Mostra tutte le " + totale + " attività di "
                + LocalizzazioneDate.formattaDataEstesa(giorno));
        return altre;
    }

    private Button creaConteggioMobile(LocalDate giorno, int numeroAttivita) {
        Button conteggioMobile = new Button(String.valueOf(numeroAttivita),
                evento -> suApriGiorno.accept(giorno));
        conteggioMobile.addThemeVariants(ButtonVariant.TERTIARY);
        conteggioMobile.addClassName("mplan-mese-conteggio-mobile");
        conteggioMobile.setTabIndex(-1);
        conteggioMobile.getElement().setAttribute("aria-hidden", "true");
        return conteggioMobile;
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

    private static String descrizioneGiorno(LocalDate giorno, int numeroAttivita) {
        String base = "Apri " + LocalizzazioneDate.formattaDataEstesa(giorno);
        if (numeroAttivita == 0) {
            return base;
        }
        return base + ", " + numeroAttivita + " attività";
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
