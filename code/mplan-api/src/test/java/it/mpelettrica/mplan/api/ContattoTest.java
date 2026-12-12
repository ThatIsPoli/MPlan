package it.mpelettrica.mplan.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test del record {@link Contatto} (DAT.1). */
class ContattoTest {

    /**
     * Crea un contatto con i soli campi che interessano ai test.
     *
     * @param id identificativo
     * @param nome nome
     * @param telefoni numeri di telefono
     * @return il contatto
     */
    private static Contatto contatto(UUID id, String nome, List<String> telefoni) {
        return new Contatto(id, nome, null, null, telefoni, null, null, null);
    }

    /** Controlla che i campi facoltativi possano restare {@code null}. */
    @Test
    @DisplayName("Campi facoltativi null ammessi")
    void campiFacoltativiNullAmmessi() {
        Contatto c = contatto(UUID.randomUUID(), "Rossi", List.of());
        assertNull(c.cognome());
        assertNull(c.tipo());
        assertEquals(List.of(), c.telefoni());
    }

    /** Controlla che l'id sia obbligatorio. Lambda: la creazione che deve fallire. */
    @Test
    @DisplayName("Id null rifiutato")
    void idNullRifiutato() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> contatto(null, "Rossi", List.of()));
        assertEquals("id obbligatorio", e.getMessage());
    }

    /** Controlla che il nome sia obbligatorio. Lambda: la creazione che deve fallire. */
    @Test
    @DisplayName("Nome null rifiutato")
    void nomeNullRifiutato() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> contatto(UUID.randomUUID(), null, List.of()));
        assertEquals("nome obbligatorio", e.getMessage());
    }

    /**
     * Controlla che la lista dei telefoni sia obbligatoria. Lambda: la creazione che deve fallire.
     */
    @Test
    @DisplayName("Lista telefoni null rifiutata")
    void telefoniNullRifiutati() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> contatto(UUID.randomUUID(), "Rossi", null));
        assertEquals("telefoni obbligatorio", e.getMessage());
    }

    /**
     * Controlla che un numero {@code null} nella lista venga rifiutato. Lambda: la creazione che
     * deve fallire.
     */
    @Test
    @DisplayName("Numero di telefono null rifiutato")
    void telefonoNullRifiutato() {
        List<String> telefoni = Arrays.asList("0123456789", null);
        assertThrows(NullPointerException.class,
                () -> contatto(UUID.randomUUID(), "Rossi", telefoni));
    }

    /**
     * Controlla che il contatto tenga una copia della lista: se l'originale cambia, il contatto no.
     */
    @Test
    @DisplayName("Copia difensiva dei telefoni")
    void copiaDifensivaTelefoni() {
        List<String> telefoni = new ArrayList<>(List.of("0123456789"));
        Contatto c = contatto(UUID.randomUUID(), "Rossi", telefoni);
        telefoni.add("3331234567");
        assertEquals(List.of("0123456789"), c.telefoni());
    }

    /**
     * Controlla che la lista dei telefoni non si possa modificare. Lambda: l'aggiunta che deve
     * fallire.
     */
    @Test
    @DisplayName("Telefoni immutabili")
    void telefoniImmutabili() {
        Contatto c = contatto(UUID.randomUUID(), "Rossi", new ArrayList<>(List.of("0123456789")));
        assertThrows(UnsupportedOperationException.class, () -> c.telefoni().add("3331234567"));
    }
}
