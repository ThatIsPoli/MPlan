package it.mpelettrica.mplan.core.supporto;

import it.mpelettrica.mplan.core.dominio.VoceRegistro;
import it.mpelettrica.mplan.core.repository.RegistroRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Registro delle modifiche in memoria, scritto solo in coda.
 */
public class RegistroRepositoryInMemoria implements RegistroRepository, Ripristinabile {

    private final List<VoceRegistro> voci = new ArrayList<>();

    /**
     * Restituisce tutte le voci scritte.
     *
     * @return copia delle voci in ordine di scrittura
     */
    public List<VoceRegistro> voci() {
        return List.copyOf(voci);
    }

    /**
     * Aggiunge la voce in coda.
     *
     * @param voce voce da aggiungere
     */
    @Override
    public void aggiungi(VoceRegistro voce) {
        voci.add(voce);
    }

    /**
     * Restituisce le voci di un'attività. Stream: la lambda
     * {@code v -> v.idAttivita().equals(idAttivita)} tiene solo le voci di quell'attività.
     *
     * @param idAttivita attività cercata
     * @return le voci trovate
     */
    @Override
    public List<VoceRegistro> trovaPerAttivita(UUID idAttivita) {
        return voci.stream().filter(v -> v.idAttivita().equals(idAttivita)).toList();
    }

    /**
     * Fotografa il registro copiando la lista; la lambda restituita rimette la copia.
     *
     * @return l'operazione che riporta il registro allo stato fotografato
     */
    @Override
    public Runnable istantanea() {
        List<VoceRegistro> copia = new ArrayList<>(voci);
        return () -> {
            voci.clear();
            voci.addAll(copia);
        };
    }
}
