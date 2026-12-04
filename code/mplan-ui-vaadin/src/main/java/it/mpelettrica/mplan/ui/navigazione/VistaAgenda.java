package it.mpelettrica.mplan.ui.navigazione;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Modalita' di visualizzazione dell'agenda (GUI.7).
 */
public enum VistaAgenda {

    /** Elenco dettagliato delle attivita' di un solo giorno. */
    GIORNO("Giorno", "Giorno precedente", "Giorno successivo", ChronoUnit.DAYS),

    /** Griglia settimanale da lunedi' a domenica. */
    SETTIMANA("Settimana", "Settimana precedente", "Settimana successiva", ChronoUnit.WEEKS),

    /** Griglia mensile a partire dal lunedi'. */
    MESE("Mese", "Mese precedente", "Mese successivo", ChronoUnit.MONTHS);

    private final String etichetta;

    private final String etichettaPrecedente;

    private final String etichettaSuccessivo;

    private final ChronoUnit unita;

    VistaAgenda(String etichetta, String etichettaPrecedente, String etichettaSuccessivo, ChronoUnit unita) {
        this.etichetta = etichetta;
        this.etichettaPrecedente = etichettaPrecedente;
        this.etichettaSuccessivo = etichettaSuccessivo;
        this.unita = unita;
    }

    /**
     * Restituisce il nome breve della vista mostrato nel selettore dell'agenda.
     *
     * @return il nome leggibile della vista
     */
    public String etichetta() {
        return etichetta;
    }

    /**
     * Restituisce l'etichetta accessibile per spostarsi al periodo precedente in questa vista.
     *
     * @return descrizione del pulsante precedente
     */
    public String etichettaPrecedente() {
        return etichettaPrecedente;
    }

    /**
     * Restituisce l'etichetta accessibile per spostarsi al periodo successivo in questa vista.
     *
     * @return descrizione del pulsante successivo
     */
    public String etichettaSuccessivo() {
        return etichettaSuccessivo;
    }

    /**
     * Sposta la data indicata avanti o indietro del numero di periodi corrispondente a questa vista.
     *
     * @param data      data di partenza; non {@code null}
     * @param direzione numero di periodi da sommare (negativo per andare indietro)
     * @return la nuova data risultante dallo spostamento
     */
    public LocalDate sposta(LocalDate data, int direzione) {
        return data.plus(direzione, unita);
    }
}
