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

    public GestoreTransazioniInMemoria(Ripristinabile... archivi) {
        this.archivi = List.of(archivi);
    }

    @Override
    public void inTransazione(Runnable operazione) {
        inTransazione(() -> {
            operazione.run();
            return null;
        });
    }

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

    public int confermate() {
        return confermate;
    }

    public int annullate() {
        return annullate;
    }

    public int aperte() {
        return confermate + annullate;
    }
}
