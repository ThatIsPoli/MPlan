package it.mpelettrica.mplan.core.supporto;

import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.core.repository.ContattoRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository dei contatti in memoria. Può simulare un guasto nelle scritture.
 */
public class ContattoRepositoryInMemoria implements ContattoRepository, Ripristinabile {

    // Map: id -> contatto. LinkedHashMap tiene l'ordine di inserimento.
    private final Map<UUID, Contatto> archivio = new LinkedHashMap<>();
    private RuntimeException guasto;

    /**
     * Inserisce un contatto direttamente, per preparare i test.
     *
     * @param contatto contatto da inserire
     */
    public void metti(Contatto contatto) {
        archivio.put(contatto.id(), contatto);
    }

    /**
     * Fa lanciare l'eccezione indicata a ogni scrittura successiva.
     *
     * @param eccezione eccezione da lanciare
     */
    public void guastaScritture(RuntimeException eccezione) {
        this.guasto = eccezione;
    }

    /**
     * Cerca il contatto nella mappa.
     *
     * @param id identificativo
     * @return il contatto, oppure un Optional vuoto
     */
    @Override
    public Optional<Contatto> trova(UUID id) {
        return Optional.ofNullable(archivio.get(id));
    }

    /**
     * Restituisce tutti i contatti nell'ordine di inserimento, senza ordinarli.
     *
     * @return copia non modificabile dei contatti
     */
    @Override
    public List<Contatto> tutti() {
        return List.copyOf(archivio.values());
    }

    /**
     * Aggiunge un contatto nuovo, oppure lancia il guasto se è stato impostato.
     *
     * @param contatto contatto da aggiungere
     * @throws IllegalStateException se il contatto c'è già
     */
    @Override
    public void aggiungi(Contatto contatto) {
        controllaGuasto();
        if (archivio.containsKey(contatto.id())) {
            throw new IllegalStateException("Contatto già presente: " + contatto.id());
        }
        archivio.put(contatto.id(), contatto);
    }

    /**
     * Sostituisce un contatto esistente, oppure lancia il guasto se è stato impostato.
     *
     * @param contatto contatto aggiornato
     * @throws IllegalStateException se il contatto non c'è
     */
    @Override
    public void aggiorna(Contatto contatto) {
        controllaGuasto();
        if (!archivio.containsKey(contatto.id())) {
            throw new IllegalStateException("Contatto non presente: " + contatto.id());
        }
        archivio.put(contatto.id(), contatto);
    }

    /**
     * Fotografa l'archivio copiando la mappa. La lambda restituita, quando viene eseguita, rimette
     * la copia al posto del contenuto attuale.
     *
     * @return l'operazione che riporta l'archivio allo stato fotografato
     */
    @Override
    public Runnable istantanea() {
        Map<UUID, Contatto> copia = new LinkedHashMap<>(archivio);
        return () -> {
            archivio.clear();
            archivio.putAll(copia);
        };
    }

    /** Lancia il guasto impostato con {@code guastaScritture}, se c'è. */
    private void controllaGuasto() {
        if (guasto != null) {
            throw guasto;
        }
    }
}
