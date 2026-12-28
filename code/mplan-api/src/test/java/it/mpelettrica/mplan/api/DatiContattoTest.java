package it.mpelettrica.mplan.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test di {@link DatiContatto}: i campi del form e la gestione dei telefoni. */
class DatiContattoTest {

    /** Controlla che i valori impostati con i setter si rileggano uguali con i getter. */
    @Test
    @DisplayName("I dati impostati si rileggono uguali")
    void datiImpostatiSiRileggono() {
        DatiContatto dati = new DatiContatto();
        dati.setNome("Mario");
        dati.setCognome("Rossi");
        dati.setIndirizzo("Via Roma 1");
        dati.setCodiceFiscale("RSSMRA80A01E897X");
        dati.setPartitaIva("01234567890");
        dati.setTipo(TipoContatto.PRIVATO);
        assertEquals("Mario", dati.getNome());
        assertEquals("Rossi", dati.getCognome());
        assertEquals("Via Roma 1", dati.getIndirizzo());
        assertEquals("RSSMRA80A01E897X", dati.getCodiceFiscale());
        assertEquals("01234567890", dati.getPartitaIva());
        assertEquals(TipoContatto.PRIVATO, dati.getTipo());
    }

    /** Controlla che appena creato abbia la lista dei telefoni vuota, non {@code null}. */
    @Test
    @DisplayName("Telefoni vuoti alla creazione")
    void telefoniVuotiAllaCreazione() {
        assertEquals(List.of(), new DatiContatto().getTelefoni());
    }

    /** Controlla che {@code setTelefoni(null)} lasci una lista vuota. */
    @Test
    @DisplayName("Telefoni null equivalgono a lista vuota")
    void telefoniNullDiventanoVuoti() {
        DatiContatto dati = new DatiContatto();
        dati.setTelefoni(List.of("0123456789"));
        dati.setTelefoni(null);
        assertEquals(List.of(), dati.getTelefoni());
    }

    /** Controlla che {@code setTelefoni} salvi una copia della lista ricevuta. */
    @Test
    @DisplayName("Copia difensiva dei telefoni")
    void copiaDifensivaTelefoni() {
        List<String> telefoni = new ArrayList<>(List.of("0123456789"));
        DatiContatto dati = new DatiContatto();
        dati.setTelefoni(telefoni);
        telefoni.add("3331234567");
        assertEquals(List.of("0123456789"), dati.getTelefoni());
    }

    /**
     * Controlla che la lista restituita non si possa modificare. Lambda: le aggiunte che devono
     * fallire.
     */
    @Test
    @DisplayName("Telefoni immutabili")
    void telefoniImmutabili() {
        DatiContatto dati = new DatiContatto();
        dati.setTelefoni(new ArrayList<>(List.of("0123456789")));
        assertThrows(UnsupportedOperationException.class,
                () -> dati.getTelefoni().add("3331234567"));
        assertThrows(UnsupportedOperationException.class,
                () -> new DatiContatto().getTelefoni().add("3331234567"));
    }

    /**
     * Controlla che un numero {@code null} nella lista venga rifiutato. Lambda: la chiamata che
     * deve fallire.
     */
    @Test
    @DisplayName("Numero di telefono null rifiutato")
    void telefonoNullRifiutato() {
        DatiContatto dati = new DatiContatto();
        assertThrows(NullPointerException.class,
                () -> dati.setTelefoni(Arrays.asList("0123456789", null)));
    }
}
