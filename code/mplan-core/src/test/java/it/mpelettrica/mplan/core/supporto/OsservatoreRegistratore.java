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

    /**
     * Fa lanciare l'eccezione indicata a ogni avviso, dopo averlo annotato.
     *
     * @param eccezione eccezione da lanciare
     */
    public void guastaAvvisi(RuntimeException eccezione) {
        this.guasto = eccezione;
    }

    /**
     * Restituisce gli avvisi ricevuti.
     *
     * @return copia degli avvisi, in ordine di arrivo
     */
    public List<Avviso> avvisi() {
        return List.copyOf(avvisi);
    }

    /**
     * Restituisce solo i tipi degli avvisi, per confronti veloci. Stream: {@code Avviso::tipo}
     * prende il tipo di ogni avviso.
     *
     * @return i tipi in ordine di arrivo
     */
    public List<String> tipi() {
        return avvisi.stream().map(Avviso::tipo).toList();
    }

    /**
     * Annota un avviso di modifica.
     *
     * @param attivita attività modificata
     */
    @Override
    public void attivitaModificata(Attivita attivita) {
        annota(new Avviso("modifica", attivita, null));
    }

    /**
     * Annota un avviso di cambio stato con lo stato precedente.
     *
     * @param attivita attività aggiornata
     * @param precedente stato prima del cambio
     */
    @Override
    public void statoCambiato(Attivita attivita, StatoAttivita precedente) {
        annota(new Avviso("cambioStato", attivita, precedente));
    }

    /**
     * Annota un avviso di annullamento con il motivo.
     *
     * @param attivita attività annullata
     * @param motivo motivo dell'annullamento
     */
    @Override
    public void attivitaAnnullata(Attivita attivita, String motivo) {
        annota(new Avviso("annullamento", attivita, motivo));
    }

    /**
     * Aggiunge l'avviso alla lista e, se è stato impostato un guasto, lo lancia.
     *
     * @param avviso avviso da annotare
     */
    private void annota(Avviso avviso) {
        avvisi.add(avviso);
        if (guasto != null) {
            throw guasto;
        }
    }
}
