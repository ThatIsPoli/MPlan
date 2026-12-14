package it.mpelettrica.mplan.ui.schermate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;

import it.mpelettrica.mplan.api.DatiContatto;
import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.api.TipoContatto;

/**
 * Gestisce i campi fiscali del form contatto (DAT.1.5, DAT.1.6, DAT.1.7): due campi distinti
 * ("Codice fiscale" e "Partita IVA") per Privato e Non indicato, oppure un solo campo
 * "P.IVA / C.F." per Azienda, mantenendo i due campi se entrambi sono gia' compilati e diversi.
 */
final class SezioneFiscaleContatto {

    private static final String CAMPO_CODICE_FISCALE = "codiceFiscale";

    private static final String CAMPO_PARTITA_IVA = "partitaIva";

    private static final String CAMPO_FISCALE_AZIENDA = "fiscaleAzienda";

    private static final Set<String> CAMPI_FISCALI = Set.of(CAMPO_CODICE_FISCALE, CAMPO_PARTITA_IVA);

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
                .bind(dati -> dati.getCodiceFiscale(), (dati, valore) -> dati.setCodiceFiscale(valore));
        binder.forField(campoPartitaIva).withNullRepresentation("")
                .bind(dati -> dati.getPartitaIva(), (dati, valore) -> dati.setPartitaIva(valore));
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

    /**
     * Adatta gli errori restituiti dal servizio alla modalita' corrente della sezione: quando e'
     * visibile il campo unico aziendale {@code P.IVA / C.F.}, mantiene al piu' un solo errore
     * fiscale e lo indirizza al campo unificato.
     *
     * @param errori gli errori restituiti dal servizio; non {@code null}
     * @return gli errori filtrati e adattati per i campi visibili
     */
    List<ErroreValidazione> filtraEAdattaErrori(List<ErroreValidazione> errori) {
        if (!modalitaUnificata) {
            return errori;
        }
        List<ErroreValidazione> adattati = new ArrayList<>();
        boolean fiscaleSegnalato = false;
        for (ErroreValidazione errore : errori) {
            if (!CAMPI_FISCALI.contains(errore.campo())) {
                adattati.add(errore);
            } else if (!fiscaleSegnalato) {
                adattati.add(new ErroreValidazione(CAMPO_FISCALE_AZIENDA, adattaMessaggio(errore.motivo())));
                fiscaleSegnalato = true;
            }
        }
        return adattati;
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
        campoPartitaIva.setValue(valore.isBlank() || valore.strip().matches("[0-9]{11}")
                ? valore
                : pivaPrimaDiAzienda);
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

    // ValidatoreContatto nel core prefissa i messaggi con "Codice fiscale: " o "Partita IVA: ";
    // in modalita' unificata li sostituiamo con il prefisso dell'unico campo "P.IVA / C.F.".
    private static String adattaMessaggio(String motivo) {
        return motivo.replaceFirst("^(?:Codice fiscale|Partita IVA): ", "P.IVA / C.F.: ");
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
