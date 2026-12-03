package it.mpelettrica.mplan.ui.schermate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Focusable;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.BeforeLeaveEvent;
import com.vaadin.flow.router.BeforeLeaveEvent.ContinueNavigationAction;

import it.mpelettrica.mplan.api.ErroreValidazione;

/**
 * Metodi di supporto condivisi tra i form della rubrica e delle attivita': impaginazione delle
 * sezioni, visualizzazione degli errori sui campi (DAT.5) e conferma di uscita con modifiche non
 * salvate.
 */
final class SupportoForm {

    private static final int DURATA_NOTIFICA_MS = 3000;

    private SupportoForm() {
    }

    /**
     * Rimanda la navigazione e mostra un dialogo di conferma quando il form contiene modifiche
     * non ancora salvate.
     *
     * @param evento l'evento di uscita dalla schermata da rimandare
     */
    static void confermaUscitaConModifiche(BeforeLeaveEvent evento) {
        ContinueNavigationAction azione = evento.postpone();
        Dialog dialogo = new Dialog();
        dialogo.addClassName("mplan-dialogo");
        dialogo.setHeaderTitle("Modifiche non salvate");
        dialogo.setCloseOnOutsideClick(false);

        Paragraph messaggio = new Paragraph("Hai modifiche non salvate nel form. Se esci ora andranno perse.");
        messaggio.addClassName("mplan-dialogo-testo");
        dialogo.add(messaggio);

        Button esci = new Button("Esci senza salvare", e -> {
            dialogo.close();
            azione.proceed();
        });
        esci.addThemeVariants(ButtonVariant.ERROR);

        Button resta = new Button("Resta nel form", e -> {
            dialogo.close();
            azione.cancel();
        });
        resta.addThemeVariants(ButtonVariant.PRIMARY);
        resta.setAutofocus(true);

        dialogo.addDialogCloseActionListener(e -> {
            dialogo.close();
            azione.cancel();
        });

        dialogo.getFooter().add(esci, resta);
        dialogo.open();
    }

    /**
     * Mostra ogni errore sotto il campo a cui si riferisce e porta il focus sul primo campo in errore;
     * gli errori che non corrispondono a nessun campo compaiono in una notifica (DAT.5).
     *
     * @param campi  i campi del form, indicizzati per nome del campo nel servizio
     * @param errori gli errori restituiti dal servizio
     */
    static void mostraErroriSuiCampi(Map<String, HasValidation> campi, List<ErroreValidazione> errori) {
        List<String> senzaCampo = new ArrayList<>();
        HasValidation primo = null;
        for (ErroreValidazione errore : errori) {
            HasValidation campo = campi.get(errore.campo());
            if (campo == null) {
                senzaCampo.add(errore.motivo());
                continue;
            }
            campo.setErrorMessage(errore.motivo());
            campo.setInvalid(true);
            primo = primo == null ? campo : primo;
        }
        if (primo instanceof Focusable<?> daEvidenziare) {
            daEvidenziare.focus();
        }
        if (!senzaCampo.isEmpty()) {
            Notification.show(String.join(" ", senzaCampo), DURATA_NOTIFICA_MS, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.ERROR);
        }
    }

    /**
     * Toglie l'evidenza di errore da tutti i campi del form.
     *
     * @param campi i campi del form
     */
    static void pulisciErroriSuiCampi(Map<String, HasValidation> campi) {
        campi.values().forEach(campo -> campo.setInvalid(false));
    }

    /**
     * Crea il titoletto di una sezione del form.
     *
     * @param testo il titolo della sezione
     * @return il titoletto
     */
    static H2 creaTitoloSezione(String testo) {
        H2 titoloSezione = new H2(testo);
        titoloSezione.addClassName("mplan-sezione-titolo");
        return titoloSezione;
    }

    /**
     * Crea una sezione del form: al massimo due colonne su finestra larga, una su finestra stretta.
     *
     * @return la sezione, ancora vuota
     */
    static FormLayout creaSezione() {
        FormLayout sezione = new FormLayout();
        sezione.addClassName("mplan-form");
        sezione.setAutoResponsive(true);
        sezione.setMaxColumns(2);
        sezione.setColumnWidth("18em");
        sezione.setExpandColumns(true);
        sezione.setExpandFields(true);
        return sezione;
    }

    /**
     * Raccoglie titoletti, sezioni e pulsanti di un form in un riquadro bianco.
     *
     * @param contenuto il contenuto del riquadro, nell'ordine in cui va mostrato
     * @return il riquadro del form
     */
    static Card creaRiquadroForm(Component... contenuto) {
        Card riquadro = new Card();
        riquadro.addClassName("mplan-card-form");
        riquadro.add(contenuto);
        return riquadro;
    }
}
