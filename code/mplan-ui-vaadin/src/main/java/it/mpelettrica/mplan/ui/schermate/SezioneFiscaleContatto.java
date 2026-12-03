package it.mpelettrica.mplan.ui.schermate;

import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;

import it.mpelettrica.mplan.api.DatiContatto;
import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.api.TipoContatto;

import java.util.Map;

/**
 * Gestisce i campi fiscali del form contatto (DAT.1.5, DAT.1.6, DAT.1.7): due campi distinti
 * ("Codice fiscale" e "Partita IVA") per Privato e Non indicato, oppure un solo campo
 * "P.IVA / C.F." per Azienda, mantenendo i due campi se entrambi sono gia' compilati e diversi.
 */
final class SezioneFiscaleContatto {

    static final String CAMPO_CODICE_FISCALE = "codiceFiscale";

    static final String CAMPO_PARTITA_IVA = "partitaIva";

    static final String CAMPO_FISCALE_AZIENDA = "fiscaleAzienda";

    private boolean modalitaUnificata;

    private String cfPrimaDiAzienda = "";

    private String pivaPrimaDiAzienda = "";

    private boolean campoAziendaModificato;

    private final TextField campoCodiceFiscale = new TextField("Codice fiscale");

    private final TextField campoPartitaIva = new TextField("Partita IVA");

    private final TextField campoFiscaleAzienda = new TextField("P.IVA / C.F.");

    private final FormLayout layout;

    private final FormLayout.FormRow rigaStandard;

    private final FormLayout.FormRow rigaAzienda;

    SezioneFiscaleContatto() {
        campoCodiceFiscale.setHelperText("16 caratteri, oppure 11 cifre per un'azienda.");
        campoPartitaIva.setHelperText("11 cifre.");
        campoFiscaleAzienda.setHelperText("11 cifre (vale anche per condomini ed enti).");
        campoFiscaleAzienda.addValueChangeListener(evento -> {
            if (evento.isFromClient()) {
                campoAziendaModificato = true;
            }
        });
        this.layout = SupportoForm.creaSezione();
        this.rigaStandard = layout.addFormRow(campoCodiceFiscale, campoPartitaIva);
        this.rigaAzienda = layout.addFormRow(campoFiscaleAzienda);
        this.rigaAzienda.setVisible(false);
    }

    FormLayout componente() {
        return layout;
    }

    void registraCampi(Map<String, HasValidation> campi) {
        campi.put(CAMPO_CODICE_FISCALE, campoCodiceFiscale);
        campi.put(CAMPO_PARTITA_IVA, campoPartitaIva);
        campi.put(CAMPO_FISCALE_AZIENDA, campoFiscaleAzienda);
    }

    void collegaBinder(Binder<DatiContatto> binder) {
        binder.forField(campoCodiceFiscale).withNullRepresentation("")
                .bind(DatiContatto::getCodiceFiscale, DatiContatto::setCodiceFiscale);
        binder.forField(campoPartitaIva).withNullRepresentation("")
                .bind(DatiContatto::getPartitaIva, DatiContatto::setPartitaIva);
    }

    void inizializza(TipoContatto tipo, String codiceFiscale, String partitaIva) {
        campoAziendaModificato = false;
        if (tipo == TipoContatto.AZIENDA && !sonoDiversiEntrambiCompilati(codiceFiscale, partitaIva)) {
            cfPrimaDiAzienda = normalizza(codiceFiscale);
            pivaPrimaDiAzienda = normalizza(partitaIva);
            campoFiscaleAzienda.setValue(primoCompilato(codiceFiscale, partitaIva));
            impostaModalitaUnificata(true);
            return;
        }
        cfPrimaDiAzienda = "";
        pivaPrimaDiAzienda = "";
        campoFiscaleAzienda.clear();
        impostaModalitaUnificata(false);
    }

    void alCambioTipo(TipoContatto precedente, TipoContatto nuovo) {
        pulisciErrori();
        if (nuovo == TipoContatto.AZIENDA) {
            entraModalitaAzienda();
            return;
        }
        if (precedente == TipoContatto.AZIENDA && modalitaUnificata) {
            esciModalitaAzienda();
        }
        impostaModalitaUnificata(false);
    }

    void applicaADati(DatiContatto dati) {
        if (modalitaUnificata) {
            String valore = campoFiscaleAzienda.getValue();
            dati.setCodiceFiscale(valore);
            dati.setPartitaIva(valore);
        }
    }

    String codiceFiscalePerStato() {
        return modalitaUnificata
                ? normalizza(campoFiscaleAzienda.getValue())
                : normalizza(campoCodiceFiscale.getValue());
    }

    String partitaIvaPerStato() {
        return modalitaUnificata
                ? normalizza(campoFiscaleAzienda.getValue())
                : normalizza(campoPartitaIva.getValue());
    }

    boolean isModalitaUnificata() {
        return modalitaUnificata;
    }

    static boolean isCampoFiscale(String campo) {
        return CAMPO_CODICE_FISCALE.equals(campo) || CAMPO_PARTITA_IVA.equals(campo);
    }

    ErroreValidazione adattaErroreUnificato(ErroreValidazione errore) {
        return new ErroreValidazione(CAMPO_FISCALE_AZIENDA, adattaMessaggio(errore.motivo()));
    }

    private void entraModalitaAzienda() {
        if (sonoDiversiEntrambiCompilati(campoCodiceFiscale.getValue(), campoPartitaIva.getValue())) {
            impostaModalitaUnificata(false);
            return;
        }
        cfPrimaDiAzienda = normalizza(campoCodiceFiscale.getValue());
        pivaPrimaDiAzienda = normalizza(campoPartitaIva.getValue());
        campoAziendaModificato = false;
        campoFiscaleAzienda.setValue(primoCompilato(cfPrimaDiAzienda, pivaPrimaDiAzienda));
        impostaModalitaUnificata(true);
    }

    private void esciModalitaAzienda() {
        if (!campoAziendaModificato) {
            campoCodiceFiscale.setValue(cfPrimaDiAzienda);
            campoPartitaIva.setValue(pivaPrimaDiAzienda);
            return;
        }
        String valore = normalizza(campoFiscaleAzienda.getValue());
        campoCodiceFiscale.setValue(valore);
        campoPartitaIva.setValue(valore.strip().matches("[0-9]{11}") ? valore : pivaPrimaDiAzienda);
    }

    private void impostaModalitaUnificata(boolean unificata) {
        this.modalitaUnificata = unificata;
        rigaAzienda.setVisible(unificata);
        rigaStandard.setVisible(!unificata);
    }

    private void pulisciErrori() {
        campoCodiceFiscale.setInvalid(false);
        campoPartitaIva.setInvalid(false);
        campoFiscaleAzienda.setInvalid(false);
    }

    private static String adattaMessaggio(String motivo) {
        if (motivo.startsWith("Codice fiscale: ")) {
            return "P.IVA / C.F.: " + motivo.substring("Codice fiscale: ".length());
        }
        if (motivo.startsWith("Partita IVA: ")) {
            return "P.IVA / C.F.: " + motivo.substring("Partita IVA: ".length());
        }
        return motivo;
    }

    private static boolean sonoDiversiEntrambiCompilati(String codiceFiscale, String partitaIva) {
        String cf = normalizza(codiceFiscale).strip();
        String piva = normalizza(partitaIva).strip();
        return !cf.isEmpty() && !piva.isEmpty() && !cf.equalsIgnoreCase(piva);
    }

    private static String primoCompilato(String codiceFiscale, String partitaIva) {
        String cf = normalizza(codiceFiscale).strip();
        return !cf.isEmpty() ? cf : normalizza(partitaIva).strip();
    }

    private static String normalizza(String testo) {
        return testo == null ? "" : testo;
    }
}
