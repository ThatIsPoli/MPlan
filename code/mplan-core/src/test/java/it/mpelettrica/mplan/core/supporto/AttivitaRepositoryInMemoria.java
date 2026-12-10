package it.mpelettrica.mplan.core.supporto;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.core.repository.AttivitaRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository delle attività in memoria. Restituisce le liste nell'ordine di inserimento,
 * senza ordinarle, come il repository vero. Può simulare un guasto nelle scritture.
 */
public class AttivitaRepositoryInMemoria implements AttivitaRepository, Ripristinabile {

    private final Map<UUID, Attivita> archivio = new LinkedHashMap<>();
    private RuntimeException guasto;
    private int scritture;

    /** Inserisce un'attività direttamente, per preparare i test. */
    public void metti(Attivita attivita) {
        archivio.put(attivita.id(), attivita);
    }

    /** Fa lanciare l'eccezione indicata a ogni scrittura successiva. */
    public void guastaScritture(RuntimeException eccezione) {
        this.guasto = eccezione;
    }

    public List<Attivita> tutte() {
        return List.copyOf(archivio.values());
    }

    public int scritture() {
        return scritture;
    }

    @Override
    public Optional<Attivita> trova(UUID id) {
        return Optional.ofNullable(archivio.get(id));
    }

    @Override
    public List<Attivita> perContatto(UUID idContatto) {
        List<Attivita> trovate = new ArrayList<>();
        for (Attivita a : archivio.values()) {
            if (a.idContatto().equals(idContatto)) {
                trovate.add(a);
            }
        }
        return trovate;
    }

    @Override
    public List<Attivita> perPeriodo(LocalDate da, LocalDate a) {
        List<Attivita> trovate = new ArrayList<>();
        for (Attivita att : archivio.values()) {
            if (!att.data().isBefore(da) && !att.data().isAfter(a)) {
                trovate.add(att);
            }
        }
        return trovate;
    }

    @Override
    public void aggiungi(Attivita attivita) {
        controllaGuasto();
        if (archivio.containsKey(attivita.id())) {
            throw new IllegalStateException("Attività già presente: " + attivita.id());
        }
        scritture++;
        archivio.put(attivita.id(), attivita);
    }

    @Override
    public void aggiorna(Attivita attivita) {
        controllaGuasto();
        if (!archivio.containsKey(attivita.id())) {
            throw new IllegalStateException("Attività non presente: " + attivita.id());
        }
        scritture++;
        archivio.put(attivita.id(), attivita);
    }

    @Override
    public Runnable istantanea() {
        Map<UUID, Attivita> copia = new LinkedHashMap<>(archivio);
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
