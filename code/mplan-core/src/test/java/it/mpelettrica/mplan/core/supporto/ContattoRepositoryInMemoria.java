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

    private final Map<UUID, Contatto> archivio = new LinkedHashMap<>();
    private RuntimeException guasto;

    /** Inserisce un contatto direttamente, per preparare i test. */
    public void metti(Contatto contatto) {
        archivio.put(contatto.id(), contatto);
    }

    /** Fa lanciare l'eccezione indicata a ogni scrittura successiva. */
    public void guastaScritture(RuntimeException eccezione) {
        this.guasto = eccezione;
    }

    @Override
    public Optional<Contatto> trova(UUID id) {
        return Optional.ofNullable(archivio.get(id));
    }

    @Override
    public List<Contatto> tutti() {
        return List.copyOf(archivio.values());
    }

    @Override
    public void aggiungi(Contatto contatto) {
        controllaGuasto();
        if (archivio.containsKey(contatto.id())) {
            throw new IllegalStateException("Contatto già presente: " + contatto.id());
        }
        archivio.put(contatto.id(), contatto);
    }

    @Override
    public void aggiorna(Contatto contatto) {
        controllaGuasto();
        if (!archivio.containsKey(contatto.id())) {
            throw new IllegalStateException("Contatto non presente: " + contatto.id());
        }
        archivio.put(contatto.id(), contatto);
    }

    @Override
    public Runnable istantanea() {
        Map<UUID, Contatto> copia = new LinkedHashMap<>(archivio);
        return () -> {
            archivio.clear();
            archivio.putAll(copia);
        };
    }

    private void controllaGuasto() {
        if (guasto != null) {
            throw guasto;
        }
    }
}
