package it.mpelettrica.mplan.ui.componenti;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.html.Span;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.VoceAgenda;

/**
 * Helper di presentazione condivisi tra i componenti delle attivita' e delle viste dell'agenda:
 * etichette e classi CSS degli stati, badge, formattazione degli orari e raggruppamento per giorno.
 */
final class SupportoAttivita {

    private static final String SENZA_ORA_AGENDA = "In giornata";

    private SupportoAttivita() {
    }

    /**
     * Crea il badge che mostra lo stato di un'attivita', colorato solo tramite le classi del tema.
     *
     * @param stato lo stato da mostrare; non {@code null}
     * @return il badge con il nome dello stato in italiano
     */
    static Badge creaBadgeStato(StatoAttivita stato) {
        Badge badge = new Badge(nomeStato(stato));
        badge.addClassNames("mplan-stato-badge", classeStato(stato));
        return badge;
    }

    /**
     * Crea il badge che mostra uno stato scelto in bozza ma non ancora salvato.
     *
     * @param stato lo stato scelto dall'utente; non {@code null}
     * @return il badge con il nome dello stato in italiano e l'indicazione "da salvare"
     */
    static Badge creaBadgeStatoDaSalvare(StatoAttivita stato) {
        Badge badge = new Badge(nomeStato(stato) + " · da salvare");
        badge.addClassNames("mplan-stato-badge", classeStato(stato), "mplan-stato-da-salvare");
        return badge;
    }

    /**
     * Restituisce il nome italiano dello stato di un'attivita'.
     *
     * @param stato lo stato; non {@code null}
     * @return la descrizione leggibile dello stato
     */
    static String nomeStato(StatoAttivita stato) {
        return switch (stato) {
            case DA_FARE -> "Da fare";
            case PARZIALE -> "Parziale";
            case COMPLETATA -> "Completata";
            case ANNULLATA -> "Annullata";
        };
    }

    /**
     * Restituisce la classe CSS associata allo stato di un'attivita'.
     *
     * @param stato lo stato; non {@code null}
     * @return la classe CSS del tema
     */
    static String classeStato(StatoAttivita stato) {
        return switch (stato) {
            case DA_FARE -> "mplan-stato-da-fare";
            case PARZIALE -> "mplan-stato-parziale";
            case COMPLETATA -> "mplan-stato-completata";
            case ANNULLATA -> "mplan-stato-annullata";
        };
    }

    /**
     * Crea il pallino colorato puramente decorativo che rappresenta lo stato nelle viste calendario.
     *
     * @param stato lo stato dell'attivita'; non {@code null}
     * @return il componente decorativo dello stato
     */
    static Span creaPuntoStato(StatoAttivita stato) {
        Span punto = new Span();
        punto.addClassNames("mplan-stato-punto", classeStato(stato));
        punto.getElement().setAttribute("aria-hidden", "true");
        return punto;
    }

    /**
     * Formatta l'ora di un'attivita' usando il testo sostitutivo indicato quando l'orario manca.
     *
     * @param attivita  l'attivita' da formattare; non {@code null}
     * @param seAssente testo da restituire se l'orario e' {@code null}; non {@code null}
     * @return l'ora formattata oppure {@code seAssente}
     */
    static String formattaOra(Attivita attivita, String seAssente) {
        return attivita.ora() == null ? seAssente : LocalizzazioneDate.formattaOra(attivita.ora());
    }

    /**
     * Formatta l'ora di un'attivita' per le viste dell'agenda, mostrando {@code "In giornata"}
     * quando l'orario non e' impostato.
     *
     * @param attivita l'attivita' da formattare; non {@code null}
     * @return l'ora formattata oppure {@code "In giornata"}
     */
    static String formattaOraAgenda(Attivita attivita) {
        return formattaOra(attivita, SENZA_ORA_AGENDA);
    }

    /**
     * Raggruppa le voci dell'agenda per data mantenendo l'ordine ricevuto.
     *
     * @param voci le voci da raggruppare; non {@code null}
     * @return mappa dalla data alle voci corrispondenti
     */
    static Map<LocalDate, List<VoceAgenda>> raggruppaPerGiorno(List<VoceAgenda> voci) {
        Map<LocalDate, List<VoceAgenda>> mappa = new LinkedHashMap<>();
        for (VoceAgenda voce : voci) {
            mappa.computeIfAbsent(voce.attivita().data(), ignored -> new ArrayList<>()).add(voce);
        }
        return mappa;
    }

    /**
     * Compone la descrizione accessibile di una voce nelle viste calendario dell'agenda.
     *
     * @param voce la voce dell'agenda; non {@code null}
     * @return etichetta completa per screen reader
     */
    static String descrizioneAccessibileAgenda(VoceAgenda voce) {
        Attivita att = voce.attivita();
        return LocalizzazioneDate.formattaData(att.data()) + ", " + formattaOraAgenda(att) + ", "
                + voce.nomeContatto() + ", " + att.titolo() + ", " + nomeStato(att.stato());
    }

    /**
     * Compone il tooltip testuale di una voce nelle viste calendario dell'agenda.
     *
     * @param voce la voce dell'agenda; non {@code null}
     * @return descrizione sintetica con ora, contatto e titolo
     */
    static String tooltipAgenda(VoceAgenda voce) {
        Attivita att = voce.attivita();
        return formattaOraAgenda(att) + " · " + voce.nomeContatto() + " – " + att.titolo();
    }
}
