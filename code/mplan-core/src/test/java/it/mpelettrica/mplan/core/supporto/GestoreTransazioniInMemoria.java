package it.mpelettrica.mplan.core.supporto;

import it.mpelettrica.mplan.core.repository.GestoreTransazioni;
import java.util.List;
import java.util.function.Supplier;

/**
 * Gestore delle transazioni per i test. Se l'operazione lancia un'eccezione non controllata
 * riporta gli archivi allo stato di partenza e rilancia la stessa eccezione, come chiede il
 * contratto di {@link GestoreTransazioni}. Conta le transazioni confermate e annullate.
 */
public class GestoreTransazioniInMemoria implements GestoreTransazioni {

    private final List<Ripristinabile> archivi;
    private int confermate;
    private int annullate;

    /**
     * Crea il gestore per gli archivi indicati.
     *
     * @param archivi archivi da riportare indietro quando una transazione fallisce
     */
    public GestoreTransazioniInMemoria(Ripristinabile... archivi) {
        this.archivi = List.of(archivi);
    }

    /**
     * Esegue un'operazione senza risultato usando l'altra versione. La lambda
     * {@code () -> { operazione.run(); return null; }} la trasforma in un Supplier che restituisce
     * {@code null}.
     *
     * @param operazione operazione da eseguire tutto o niente
     */
    @Override
    public void inTransazione(Runnable operazione) {
        inTransazione(() -> {
            operazione.run();
            return null;
        });
    }

    /**
     * Fotografa gli archivi, esegue l'operazione e, se lancia un'eccezione, rimette tutto com'era e
     * la rilancia. Stream: {@code Ripristinabile::istantanea} fotografa ogni archivio;
     * {@code Runnable::run} esegue ogni ripristino.
     *
     * @param <T> tipo del risultato
     * @param operazione operazione da eseguire tutto o niente
     * @return il risultato dell'operazione
     */
    @Override
    public <T> T inTransazione(Supplier<T> operazione) {
        List<Runnable> ripristini = archivi.stream().map(Ripristinabile::istantanea).toList();
        try {
            T risultato = operazione.get();
            confermate++;
            return risultato;
        } catch (RuntimeException e) {
            ripristini.forEach(Runnable::run);
            annullate++;
            throw e;
        }
    }

    /**
     * Conta le transazioni andate a buon fine.
     *
     * @return quante transazioni sono state confermate
     */
    public int confermate() {
        return confermate;
    }

    /**
     * Conta le transazioni annullate.
     *
     * @return quante transazioni sono state annullate
     */
    public int annullate() {
        return annullate;
    }

    /**
     * Conta tutte le transazioni aperte, confermate o annullate.
     *
     * @return il totale delle transazioni
     */
    public int aperte() {
        return confermate + annullate;
    }
}
