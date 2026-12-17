package it.mpelettrica.mplan.ui.schermate;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.Result;
import com.vaadin.flow.data.binder.ValueContext;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.DatiAttivita;
import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.ui.componenti.LocalizzazioneDate;
import it.mpelettrica.mplan.ui.componenti.SelettoreData;

/**
 * Gestisce i campi del form attivita' (DAT.2): data e ora, titolo, descrizione e note, con il
 * binder, gli errori mostrati sui campi (DAT.2.3, DAT.5) e il confronto con i valori iniziali per
 * capire se ci sono modifiche non salvate.
 */
final class SezioneDatiAttivita {

    private static final int LUNGHEZZA_TESTO = 5000;

    private StatoForm statoIniziale;

    private final TextField campoTitolo = new TextField("Titolo");

    private final SelettoreData campoData;

    private final TextField campoOra = new TextField("Ora");

    private final TextArea campoDescrizione = new TextArea("Descrizione");

    private final TextArea campoNote = new TextArea("Note");

    private final Binder<DatiAttivita> binder = new Binder<>();

    private final Map<String, HasValidation> campiPerNome;

    /**
     * Crea i campi del form e li collega al binder.
     *
     * @param fornitoreOggi fornisce la data di oggi per il selettore della data
     */
    SezioneDatiAttivita(Supplier<LocalDate> fornitoreOggi) {
        this.campoData = new SelettoreData(fornitoreOggi);
        this.campiPerNome = mappaCampi();
        configuraCampi();
        configuraBinder();
    }

    /**
     * Restituisce le tre parti del form, ognuna preceduta dal suo titoletto: quando, cosa e note.
     *
     * @return titoletti e sezioni, nell'ordine in cui vanno mostrati
     */
    Component[] componenti() {
        FormLayout quando = SupportoForm.creaSezione();
        quando.addFormRow(campoData, campoOra);

        FormLayout cosa = SupportoForm.creaSezione();
        cosa.add(campoTitolo, 2);
        cosa.add(campoDescrizione, 2);

        FormLayout note = SupportoForm.creaSezione();
        note.add(campoNote, 2);

        return new Component[] {
                SupportoForm.creaTitoloSezione("Quando"), quando,
                SupportoForm.creaTitoloSezione("Cosa"), cosa,
                SupportoForm.creaTitoloSezione("Note e materiali"), note };
    }

    /**
     * Mostra nei campi i dati di un'attivita' esistente.
     *
     * @param attivita l'attivita' da mostrare
     */
    void mostra(Attivita attivita) {
        binder.readBean(copiaInDati(attivita));
    }

    /**
     * Svuota i campi per una nuova attivita' e propone la data indicata (DAT.2.2).
     *
     * @param data la data proposta
     */
    void preparaNuova(LocalDate data) {
        DatiAttivita dati = new DatiAttivita();
        dati.setData(data);
        binder.readBean(dati);
    }

    /**
     * Porta il cursore sul campo del titolo.
     */
    void mettiFuocoSulTitolo() {
        campoTitolo.focus();
    }

    /**
     * Rende i campi modificabili o in sola lettura.
     *
     * @param solaLettura {@code true} per impedire le modifiche
     */
    void setSolaLettura(boolean solaLettura) {
        binder.setReadOnly(solaLettura);
    }

    /**
     * Controlla i campi con le regole del binder, cioe' data e ora scritte male.
     *
     * @return {@code true} se tutti i campi sono validi
     */
    boolean valida() {
        return binder.validate().isOk();
    }

    /**
     * Legge i valori scritti nei campi; una data o un'ora non valide diventano {@code null}.
     *
     * @return i dati dell'attivita'
     */
    DatiAttivita leggiDati() {
        DatiAttivita dati = new DatiAttivita();
        dati.setTitolo(nullSeVuoto(campoTitolo.getValue()));
        dati.setData(campoData.isInvalid() ? null : campoData.getValue());
        dati.setOra(campoOra.isInvalid() ? null : convertiOra(campoOra.getValue()));
        dati.setDescrizione(nullSeVuoto(campoDescrizione.getValue()));
        dati.setNote(nullSeVuoto(campoNote.getValue()));
        return dati;
    }

    /**
     * Mostra sui campi gli errori del servizio, tranne quelli su data e ora che il campo ha gia'
     * segnalato da solo.
     *
     * @param errori gli errori restituiti dal servizio
     */
    void mostraErroriNonGiaSegnalati(List<ErroreValidazione> errori) {
        List<ErroreValidazione> erroriDaMostrare = filtraErroriGiaSegnalati(errori);
        if (!erroriDaMostrare.isEmpty()) {
            SupportoForm.mostraErroriSuiCampi(campiPerNome, erroriDaMostrare);
        }
    }

    /**
     * Mostra sui campi tutti gli errori indicati.
     *
     * @param errori gli errori da mostrare
     */
    void mostraErrori(List<ErroreValidazione> errori) {
        SupportoForm.mostraErroriSuiCampi(campiPerNome, errori);
    }

    /**
     * Porta il cursore sul primo campo in errore.
     */
    void evidenziaPrimoNonValido() {
        SupportoForm.evidenziaPrimoNonValido(campiPerNome.values());
    }

    /**
     * Toglie l'evidenza di errore da tutti i campi.
     */
    void pulisciErrori() {
        SupportoForm.pulisciErroriSuiCampi(campiPerNome);
    }

    /**
     * Ricorda i valori attuali dei campi, per poi capire se sono stati cambiati.
     */
    void memorizzaStatoIniziale() {
        statoIniziale = leggiStatoForm();
    }

    /**
     * Dice se i valori iniziali sono gia' stati memorizzati.
     *
     * @return {@code true} dopo la prima chiamata a {@link #memorizzaStatoIniziale()}
     */
    boolean haStatoIniziale() {
        return statoIniziale != null;
    }

    /**
     * Dice se i campi sono cambiati rispetto ai valori memorizzati; conta come modifica anche una
     * data scritta male. Va chiamato solo se {@link #haStatoIniziale()} e' vero.
     *
     * @return {@code true} se ci sono modifiche non salvate nei campi
     */
    boolean haModifiche() {
        return campoData.haTestoNonValido() || !statoIniziale.equals(leggiStatoForm());
    }

    private LocalTime convertiOra(String testo) {
        Result<LocalTime> esito = LocalizzazioneDate.convertitoreOra()
                .convertToModel(testo, new ValueContext(binder, campoOra));
        if (esito.isError()) {
            return null;
        }
        return esito.getOrThrow(IllegalStateException::new);
    }

    private List<ErroreValidazione> filtraErroriGiaSegnalati(List<ErroreValidazione> errori) {
        return errori.stream()
                .filter(errore -> !(campoData.isInvalid() && "data".equals(errore.campo())))
                .filter(errore -> !(campoOra.isInvalid() && "ora".equals(errore.campo())))
                .toList();
    }

    private StatoForm leggiStatoForm() {
        return new StatoForm(
                campoData.getValue(),
                testoOVuoto(campoOra.getValue()),
                testoOVuoto(campoTitolo.getValue()),
                testoOVuoto(campoDescrizione.getValue()),
                testoOVuoto(campoNote.getValue()));
    }

    private Map<String, HasValidation> mappaCampi() {
        Map<String, HasValidation> campi = new LinkedHashMap<>();
        campi.put("data", campoData);
        campi.put("ora", campoOra);
        campi.put("titolo", campoTitolo);
        campi.put("descrizione", campoDescrizione);
        campi.put("note", campoNote);
        return campi;
    }

    private void configuraCampi() {
        campoTitolo.setRequiredIndicatorVisible(true);
        campoData.setLabel("Data");
        LocalizzazioneDate.applicaOra(campoOra);
        campoDescrizione.setHelperText("Al massimo " + LUNGHEZZA_TESTO + " caratteri.");
        campoNote.setHelperText("Anche i materiali necessari. Al massimo " + LUNGHEZZA_TESTO + " caratteri.");
    }

    private void configuraBinder() {
        binder.forField(campoTitolo).withNullRepresentation("")
                .bind(dati -> dati.getTitolo(), (dati, valore) -> dati.setTitolo(valore));
        binder.forField(campoData)
                .withValidator(_ -> !campoData.haTestoNonValido(), LocalizzazioneDate.DATA_NON_VALIDA)
                .bind(dati -> dati.getData(), (dati, valore) -> dati.setData(valore));
        binder.forField(campoOra).withConverter(LocalizzazioneDate.convertitoreOra())
                .bind(dati -> dati.getOra(), (dati, valore) -> dati.setOra(valore));
        binder.forField(campoDescrizione).withNullRepresentation("")
                .bind(dati -> dati.getDescrizione(), (dati, valore) -> dati.setDescrizione(valore));
        binder.forField(campoNote).withNullRepresentation("")
                .bind(dati -> dati.getNote(), (dati, valore) -> dati.setNote(valore));
    }

    private static DatiAttivita copiaInDati(Attivita attivita) {
        DatiAttivita dati = new DatiAttivita();
        dati.setTitolo(attivita.titolo());
        dati.setData(attivita.data());
        dati.setOra(attivita.ora());
        dati.setDescrizione(attivita.descrizione());
        dati.setNote(attivita.note());
        return dati;
    }

    private static String nullSeVuoto(String valore) {
        return valore == null || valore.isEmpty() ? null : valore;
    }

    private static String testoOVuoto(String testo) {
        return testo == null ? "" : testo;
    }

    private record StatoForm(
            LocalDate data,
            String ora,
            String titolo,
            String descrizione,
            String note) {
    }
}
