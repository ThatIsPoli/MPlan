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

    // Map: id -> attività. LinkedHashMap tiene l'ordine di inserimento.
    private final Map<UUID, Attivita> archivio = new LinkedHashMap<>();
    private RuntimeException guasto;
    private int scritture;

    /**
     * Inserisce un'attività direttamente, per preparare i test.
     *
     * @param attivita attività da inserire
     */
    public void metti(Attivita attivita) {
        archivio.put(attivita.id(), attivita);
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
     * Restituisce tutte le attività salvate, per i controlli dei test.
     *
     * @return copia non modificabile delle attività
     */
    public List<Attivita> tutte() {
        return List.copyOf(archivio.values());
    }

    /**
     * Conta le scritture riuscite, per controllare che un'operazione rifiutata non scriva niente.
     *
     * @return quante scritture sono riuscite
     */
    public int scritture() {
        return scritture;
    }

    /**
     * Cerca l'attività nella mappa.
     *
     * @param id identificativo
     * @return l'attività, oppure un Optional vuoto
     */
    @Override
    public Optional<Attivita> trova(UUID id) {
        return Optional.ofNullable(archivio.get(id));
    }

    /**
     * Restituisce le attività del contatto nell'ordine di inserimento, senza ordinarle.
     *
     * @param idContatto contatto
     * @return le attività trovate
     */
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

    /**
     * Restituisce le attività tra le due date, estremi compresi, senza ordinarle.
     *
     * @param da primo giorno
     * @param a ultimo giorno
     * @return le attività trovate
     */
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

    /**
     * Aggiunge un'attività nuova, oppure lancia il guasto se è stato impostato.
     *
     * @param attivita attività da aggiungere
     * @throws IllegalStateException se l'attività c'è già
     */
    @Override
    public void aggiungi(Attivita attivita) {
        controllaGuasto();
        if (archivio.containsKey(attivita.id())) {
            throw new IllegalStateException("Attività già presente: " + attivita.id());
        }
        scritture++;
        archivio.put(attivita.id(), attivita);
    }

    /**
     * Sostituisce un'attività esistente, oppure lancia il guasto se è stato impostato.
     *
     * @param attivita attività aggiornata
     * @throws IllegalStateException se l'attività non c'è
     */
    @Override
    public void aggiorna(Attivita attivita) {
        controllaGuasto();
        if (!archivio.containsKey(attivita.id())) {
            throw new IllegalStateException("Attività non presente: " + attivita.id());
        }
        scritture++;
        archivio.put(attivita.id(), attivita);
    }

    /**
     * Fotografa l'archivio copiando la mappa. La lambda restituita, quando viene eseguita, rimette
     * la copia al posto del contenuto attuale.
     *
     * @return l'operazione che riporta l'archivio allo stato fotografato
     */
    @Override
    public Runnable istantanea() {
        Map<UUID, Attivita> copia = new LinkedHashMap<>(archivio);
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
