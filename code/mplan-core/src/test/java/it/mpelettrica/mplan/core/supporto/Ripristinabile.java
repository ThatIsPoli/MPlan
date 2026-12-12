package it.mpelettrica.mplan.core.supporto;

/**
 * Archivio in memoria di cui si può fotografare lo stato, per simulare l'annullamento
 * di una transazione.
 */
public interface Ripristinabile {

    /**
     * Fotografa lo stato attuale.
     *
     * @return l'operazione che riporta l'archivio allo stato fotografato
     */
    Runnable istantanea();
}
