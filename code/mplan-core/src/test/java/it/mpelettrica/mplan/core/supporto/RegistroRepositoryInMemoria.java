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

    public List<VoceRegistro> voci() {
        return List.copyOf(voci);
    }

    @Override
    public void aggiungi(VoceRegistro voce) {
        voci.add(voce);
    }

    @Override
    public List<VoceRegistro> trovaPerAttivita(UUID idAttivita) {
        return voci.stream().filter(v -> v.idAttivita().equals(idAttivita)).toList();
    }

    @Override
    public Runnable istantanea() {
        List<VoceRegistro> copia = new ArrayList<>(voci);
        return () -> {
            voci.clear();
            voci.addAll(copia);
        };
    }
}
