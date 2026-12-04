package it.mpelettrica.mplan.ui.componenti;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.VoceAgenda;

/**
 * Griglia mensile dell'agenda su sette colonne dal lunedi' alla domenica.
 * <p>
 * Su desktop ogni cella mostra fino a due attivita' e l'eventuale collegamento alle altre;
 * su schermi stretti mostra un badge numerico tattile oltre al pulsante del giorno.
 */
public final class VistaMeseAgenda extends Div {

    private static final long serialVersionUID = 1L;

    private static final int MAX_VOCI_MESE = 2;

    private static final int GIORNI_SETTIMANA = 7;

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
        Map<LocalDate, List<VoceAgenda>> perGiorno = SupportoAttivita.raggruppaPerGiorno(voci);
        int righe = (int) ((ChronoUnit.DAYS.between(inizio, fine) + 1) / GIORNI_SETTIMANA);

        removeAll();
        add(creaIntestazione());

        Div griglia = new Div();
        griglia.addClassNames("mplan-mese-griglia", "mplan-mese-righe-" + righe);
        for (LocalDate giorno = inizio; !giorno.isAfter(fine); giorno = giorno.plusDays(1)) {
            griglia.add(creaCella(giorno, mese, oggi, selezionata, perGiorno.getOrDefault(giorno, List.of())));
        }
        add(griglia);
    }

    /**
     * Nasconde la vista mensile e ne rimuove i componenti dal DOM.
     */
    public void nascondi() {
        setVisible(false);
        removeAll();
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

    private NativeButton creaPulsanteGiorno(LocalDate giorno, int numeroAttivita) {
        Span numero = new Span(String.valueOf(giorno.getDayOfMonth()));
        numero.addClassName("mplan-mese-giorno-numero");
        NativeButton pulsanteGiorno = new NativeButton();
        pulsanteGiorno.add(numero);
        pulsanteGiorno.addClickListener(evento -> suApriGiorno.accept(giorno));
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
        ElementoAttivabile chip = ElementoAttivabile.crea(
                () -> suApriAttivita.accept(att.id()),
                SupportoAttivita.descrizioneAccessibileAgenda(voce));
        chip.addClassNames("mplan-mese-voce", SupportoAttivita.classeStato(att.stato()));
        chip.setClassName("mplan-attivita-annullata", att.stato() == StatoAttivita.ANNULLATA);
        chip.setTitle(SupportoAttivita.tooltipAgenda(voce));

        Span titolo = new Span(att.titolo());
        titolo.addClassName("mplan-mese-voce-titolo");

        chip.add(SupportoAttivita.creaPuntoStato(att.stato()), titolo);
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

    private NativeButton creaConteggioMobile(LocalDate giorno, int numeroAttivita) {
        Span punto = new Span();
        punto.addClassName("mplan-mese-conteggio-punto");
        Span valore = new Span(String.valueOf(numeroAttivita));
        valore.addClassName("mplan-mese-conteggio-valore");
        NativeButton conteggioMobile = new NativeButton();
        conteggioMobile.add(punto, valore);
        conteggioMobile.addClickListener(evento -> suApriGiorno.accept(giorno));
        conteggioMobile.addClassName("mplan-mese-conteggio-mobile");
        conteggioMobile.setTabIndex(-1);
        conteggioMobile.getElement().setAttribute("aria-hidden", "true");
        return conteggioMobile;
    }

    private static String descrizioneGiorno(LocalDate giorno, int numeroAttivita) {
        String base = "Apri " + LocalizzazioneDate.formattaDataEstesa(giorno);
        if (numeroAttivita == 0) {
            return base;
        }
        return base + ", " + numeroAttivita + " attività";
    }
}
