package it.mpelettrica.mplan.ui.schermate;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import it.mpelettrica.mplan.api.AgendaService;
import it.mpelettrica.mplan.ui.componenti.ElencoAttivita;
import it.mpelettrica.mplan.ui.componenti.IconeMPlan;
import it.mpelettrica.mplan.ui.componenti.LocalizzazioneDate;
import it.mpelettrica.mplan.ui.componenti.SelettoreData;
import it.mpelettrica.mplan.ui.componenti.VistaMeseAgenda;
import it.mpelettrica.mplan.ui.componenti.VistaSettimanaAgenda;
import it.mpelettrica.mplan.ui.infrastruttura.LayoutPrincipale;
import it.mpelettrica.mplan.ui.navigazione.Navigatore;
import it.mpelettrica.mplan.ui.navigazione.VistaAgenda;

/**
 * Agenda: le attivita' di tutti i contatti nelle viste Giorno, Settimana e Mese
 * (GUI.7, FUN.10, FUN.11).
 * <p>
 * Entrando dalla barra superiore o dalla rubrica si apre sul giorno corrente nella vista Giorno
 * (FUN.10.4). Le frecce spostano di un giorno, una settimana o un mese a seconda della vista attiva;
 * il pulsante {@code Oggi} e il selettore di data mantengono la vista corrente. Tornando all'agenda
 * da un'attivita' si ritrovano la stessa vista e lo stesso periodo.
 */
@Route(value = Navigatore.ROTTA_AGENDA, layout = LayoutPrincipale.class)
@PageTitle("MPlan – Agenda")
public final class AgendaView extends VerticalLayout implements BeforeEnterObserver {

    private static final long serialVersionUID = 1L;

    private static final int GIORNI_SETTIMANA = 7;

    private LocalDate dataCorrente;

    private VistaAgenda vistaCorrente = VistaAgenda.GIORNO;

    private final Button precedente;

    private final Button successivo;

    private final Span etichettaPeriodo;

    private final Select<VistaAgenda> selettoreVista;

    private final SelettoreData selettoreData;

    private final AgendaService agendaService;

    private final Navigatore navigatore;

    private final ElencoAttivita elencoAttivita;

    private final VistaSettimanaAgenda vistaSettimana;

    private final VistaMeseAgenda vistaMese;

    /**
     * Crea l'agenda; la data e la vista da mostrare vengono scelte all'ingresso nella schermata.
     *
     * @param agendaService servizio che fornisce le attivita' del periodo e la data di oggi
     * @param navigatore    navigatore tra le schermate, che ricorda data e vista visualizzate
     */
    public AgendaView(AgendaService agendaService, Navigatore navigatore) {
        this.agendaService = agendaService;
        this.navigatore = navigatore;
        this.precedente = creaPulsanteFreccia(IconeMPlan.chevronSinistra(16), -1);
        this.successivo = creaPulsanteFreccia(IconeMPlan.chevronDestra(16), 1);
        this.etichettaPeriodo = creaEtichettaPeriodo();
        this.selettoreVista = creaSelettoreVista();
        this.selettoreData = creaSelettoreData();
        this.elencoAttivita = new ElencoAttivita(navigatore::vaiAApriAttivita);
        this.vistaSettimana = new VistaSettimanaAgenda(navigatore::vaiAApriAttivita, this::apriGiorno);
        this.vistaMese = new VistaMeseAgenda(navigatore::vaiAApriAttivita, this::apriGiorno);
        configuraPagina();
        add(creaIntestazione(), creaBarraAgenda(), elencoAttivita, vistaSettimana, vistaMese);
    }

    /**
     * Mostra la data e la vista ricordate dal navigatore oppure, se assenti, il giorno corrente
     * nella vista Giorno (FUN.10.4).
     *
     * @param evento l'evento di navigazione
     */
    @Override
    public void beforeEnter(BeforeEnterEvent evento) {
        LocalDate dataRicordata = navigatore.dataAgenda();
        VistaAgenda vistaRicordata = navigatore.vistaAgenda();
        vistaCorrente = vistaRicordata != null ? vistaRicordata : VistaAgenda.GIORNO;
        dataCorrente = dataRicordata != null ? dataRicordata : agendaService.oggi();
        caricaAgenda();
    }

    private void caricaAgenda() {
        selettoreVista.setValue(vistaCorrente);
        selettoreData.setValue(dataCorrente);
        selettoreData.setInvalid(false);
        aggiornaFrecce();
        navigatore.aggiornaDataAgenda(dataCorrente);
        navigatore.aggiornaVistaAgenda(vistaCorrente);

        elencoAttivita.setVisible(vistaCorrente == VistaAgenda.GIORNO);
        vistaSettimana.setVisible(vistaCorrente == VistaAgenda.SETTIMANA);
        vistaMese.setVisible(vistaCorrente == VistaAgenda.MESE);

        switch (vistaCorrente) {
            case GIORNO -> caricaVistaGiorno();
            case SETTIMANA -> {
                vistaMese.removeAll();
                caricaVistaSettimana();
            }
            case MESE -> {
                vistaSettimana.removeAll();
                caricaVistaMese();
            }
        }
    }

    private void caricaVistaGiorno() {
        vistaSettimana.removeAll();
        vistaMese.removeAll();
        etichettaPeriodo.setText(LocalizzazioneDate.formattaDataEstesa(dataCorrente));
        elencoAttivita.mostraAgenda(agendaService.attivitaDelPeriodo(dataCorrente, dataCorrente));
    }

    private void caricaVistaSettimana() {
        LocalDate lunedi = dataCorrente.with(DayOfWeek.MONDAY);
        LocalDate domenica = lunedi.plusDays(GIORNI_SETTIMANA - 1L);
        etichettaPeriodo.setText(LocalizzazioneDate.formattaIntervalloSettimana(lunedi, domenica));
        vistaSettimana.mostra(lunedi, agendaService.oggi(), dataCorrente,
                agendaService.attivitaDelPeriodo(lunedi, domenica));
    }

    private void caricaVistaMese() {
        YearMonth mese = YearMonth.from(dataCorrente);
        etichettaPeriodo.setText(LocalizzazioneDate.formattaMeseAnno(mese));
        LocalDate inizio = VistaMeseAgenda.inizioGriglia(mese);
        LocalDate fine = VistaMeseAgenda.fineGriglia(mese);
        vistaMese.mostra(mese, agendaService.oggi(), dataCorrente,
                agendaService.attivitaDelPeriodo(inizio, fine));
    }

    private void spostaPeriodo(int direzione) {
        dataCorrente = switch (vistaCorrente) {
            case GIORNO -> dataCorrente.plusDays(direzione);
            case SETTIMANA -> dataCorrente.plusWeeks(direzione);
            case MESE -> dataCorrente.plusMonths(direzione);
        };
        caricaAgenda();
    }

    private void cambiaVista(VistaAgenda nuovaVista) {
        vistaCorrente = nuovaVista;
        caricaAgenda();
    }

    private void apriGiorno(LocalDate giorno) {
        vistaCorrente = VistaAgenda.GIORNO;
        dataCorrente = giorno;
        caricaAgenda();
    }

    /**
     * Salta alla data scelta nel selettore mantenendo la vista attiva (FUN.11); se la data e'
     * vuota o scritta male mostra l'errore sul campo e resta sul periodo visualizzato (DAT.5).
     */
    private void vaiAData() {
        LocalDate scelta = selettoreData.getValue();
        if (scelta == null) {
            selettoreData.setErrorMessage(LocalizzazioneDate.DATA_NON_VALIDA);
            selettoreData.setInvalid(true);
            return;
        }
        dataCorrente = scelta;
        caricaAgenda();
    }

    private void aggiornaFrecce() {
        String etichettaPrec = switch (vistaCorrente) {
            case GIORNO -> "Giorno precedente";
            case SETTIMANA -> "Settimana precedente";
            case MESE -> "Mese precedente";
        };
        String etichettaSucc = switch (vistaCorrente) {
            case GIORNO -> "Giorno successivo";
            case SETTIMANA -> "Settimana successiva";
            case MESE -> "Mese successivo";
        };
        precedente.setAriaLabel(etichettaPrec);
        precedente.setTooltipText(etichettaPrec);
        successivo.setAriaLabel(etichettaSucc);
        successivo.setTooltipText(etichettaSucc);
    }

    private void configuraPagina() {
        addClassName("mplan-pagina");
        setPadding(false);
        setSpacing(false);
    }

    private HorizontalLayout creaIntestazione() {
        Button indietro = new Button("Indietro", IconeMPlan.frecciaIndietro(), evento -> navigatore.indietro());
        indietro.addThemeVariants(ButtonVariant.TERTIARY);

        H1 titolo = new H1("Agenda");
        titolo.addClassName("mplan-titolo-pagina");

        HorizontalLayout intestazione = new HorizontalLayout(indietro, titolo);
        intestazione.addClassName("mplan-toolbar");
        intestazione.setSpacing(false);
        intestazione.setAlignItems(FlexComponent.Alignment.CENTER);
        return intestazione;
    }

    private Card creaBarraAgenda() {
        Button oggi = new Button("Oggi", evento -> {
            dataCorrente = agendaService.oggi();
            caricaAgenda();
        });

        HorizontalLayout controlliPeriodo = new HorizontalLayout(precedente, oggi, successivo);
        controlliPeriodo.addClassName("mplan-giorno-controlli");
        controlliPeriodo.setPadding(false);
        controlliPeriodo.setSpacing(false);
        controlliPeriodo.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout strumenti = new HorizontalLayout(selettoreVista, selettoreData);
        strumenti.addClassName("mplan-agenda-strumenti");
        strumenti.setPadding(false);
        strumenti.setSpacing(false);
        strumenti.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout barra = new HorizontalLayout(controlliPeriodo, etichettaPeriodo, strumenti);
        barra.addClassName("mplan-giorno");
        barra.setWidthFull();
        barra.setSpacing(false);
        barra.setAlignItems(FlexComponent.Alignment.CENTER);

        Card riquadro = new Card();
        riquadro.addClassName("mplan-card-giorno");
        riquadro.add(barra);
        return riquadro;
    }

    private Button creaPulsanteFreccia(Span icona, int direzione) {
        Button pulsante = new Button(icona, evento -> spostaPeriodo(direzione));
        pulsante.addClassName("mplan-btn-icona");
        return pulsante;
    }

    private static Span creaEtichettaPeriodo() {
        Span etichetta = new Span();
        etichetta.addClassName("mplan-etichetta-giorno");
        return etichetta;
    }

    private Select<VistaAgenda> creaSelettoreVista() {
        Select<VistaAgenda> select = new Select<>();
        select.addClassName("mplan-agenda-vista");
        select.setAriaLabel("Vista agenda");
        select.setItems(VistaAgenda.values());
        select.setItemLabelGenerator(AgendaView::nomeVista);
        select.addValueChangeListener(evento -> {
            if (evento.isFromClient() && evento.getValue() != null) {
                cambiaVista(evento.getValue());
            }
        });
        return select;
    }

    private SelettoreData creaSelettoreData() {
        SelettoreData selettore = new SelettoreData(agendaService::oggi);
        selettore.addClassName("mplan-vai-a");
        selettore.impostaAriaLabel("Vai a una data");
        selettore.addValueChangeListener(evento -> {
            if (evento.isFromClient()) {
                vaiAData();
            }
        });
        return selettore;
    }

    private static String nomeVista(VistaAgenda vista) {
        return switch (vista) {
            case GIORNO -> "Giorno";
            case SETTIMANA -> "Settimana";
            case MESE -> "Mese";
        };
    }
}
