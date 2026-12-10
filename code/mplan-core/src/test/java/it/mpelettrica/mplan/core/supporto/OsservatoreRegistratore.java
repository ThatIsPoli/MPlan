package it.mpelettrica.mplan.core.supporto;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.core.servizi.OsservatoreAttivita;
import java.util.ArrayList;
import java.util.List;

/**
 * Osservatore che annota gli avvisi ricevuti, nell'ordine di arrivo.
 * Può essere configurato per lanciare un'eccezione a ogni avviso.
 */
public class OsservatoreRegistratore implements OsservatoreAttivita {

    /** Un avviso ricevuto: il tipo, l'attività e il dettaglio (stato precedente o motivo). */
    public record Avviso(String tipo, Attivita attivita, Object dettaglio) {
    }

    private final List<Avviso> avvisi = new ArrayList<>();
    private RuntimeException guasto;

    public void guastaAvvisi(RuntimeException eccezione) {
        this.guasto = eccezione;
    }

    public List<Avviso> avvisi() {
        return List.copyOf(avvisi);
    }

    public List<String> tipi() {
        return avvisi.stream().map(Avviso::tipo).toList();
    }

    @Override
    public void attivitaModificata(Attivita attivita) {
        annota(new Avviso("modifica", attivita, null));
    }

    @Override
    public void statoCambiato(Attivita attivita, StatoAttivita precedente) {
        annota(new Avviso("cambioStato", attivita, precedente));
    }

    @Override
    public void attivitaAnnullata(Attivita attivita, String motivo) {
        annota(new Avviso("annullamento", attivita, motivo));
    }

    private void annota(Avviso avviso) {
        avvisi.add(avviso);
        if (guasto != null) {
            throw guasto;
        }
    }
}
