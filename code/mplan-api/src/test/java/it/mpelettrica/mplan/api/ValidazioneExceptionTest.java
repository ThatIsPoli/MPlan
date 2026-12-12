package it.mpelettrica.mplan.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test di {@link ValidazioneException} (D4, DAT.5). */
class ValidazioneExceptionTest {

    private static final ErroreValidazione ERRORE_NOME =
            new ErroreValidazione("nome", "obbligatorio");
    private static final ErroreValidazione ERRORE_TELEFONI =
            new ErroreValidazione("telefoni", "numero ripetuto");

    /** Controlla che sia un'eccezione non controllata. */
    @Test
    @DisplayName("Eccezione non controllata")
    void eccezioneNonControllata() {
        assertInstanceOf(RuntimeException.class, new ValidazioneException(List.of()));
    }

    /** Controlla il messaggio quando la lista degli errori è vuota. */
    @Test
    @DisplayName("Messaggio senza errori")
    void messaggioSenzaErrori() {
        ValidazioneException e = new ValidazioneException(List.of());
        assertEquals("Dati non validi", e.getMessage());
        assertTrue(e.getErrori().isEmpty());
    }

    /** Controlla il messaggio con un solo errore. */
    @Test
    @DisplayName("Messaggio con un errore")
    void messaggioConUnErrore() {
        ValidazioneException e = new ValidazioneException(List.of(ERRORE_NOME));
        assertEquals("Dati non validi - nome: obbligatorio", e.getMessage());
    }

    /** Controlla che il messaggio elenchi più errori nell'ordine ricevuto. */
    @Test
    @DisplayName("Messaggio con piu errori nell'ordine dato")
    void messaggioConPiuErrori() {
        ValidazioneException e = new ValidazioneException(List.of(ERRORE_NOME, ERRORE_TELEFONI));
        assertEquals("Dati non validi - nome: obbligatorio; telefoni: numero ripetuto",
                e.getMessage());
        assertEquals(List.of(ERRORE_NOME, ERRORE_TELEFONI), e.getErrori());
    }

    /** Controlla che l'eccezione tenga una copia della lista degli errori. */
    @Test
    @DisplayName("Copia difensiva degli errori")
    void copiaDifensivaErrori() {
        List<ErroreValidazione> errori = new ArrayList<>(List.of(ERRORE_NOME));
        ValidazioneException e = new ValidazioneException(errori);
        errori.add(ERRORE_TELEFONI);
        assertEquals(List.of(ERRORE_NOME), e.getErrori());
    }

    /**
     * Controlla che la lista degli errori non si possa modificare. Lambda: l'aggiunta che deve
     * fallire.
     */
    @Test
    @DisplayName("Errori immutabili")
    void erroriImmutabili() {
        ValidazioneException e = new ValidazioneException(new ArrayList<>(List.of(ERRORE_NOME)));
        assertThrows(UnsupportedOperationException.class, () -> e.getErrori().add(ERRORE_TELEFONI));
    }

    /**
     * Controlla che una lista {@code null} venga rifiutata. Lambda: la creazione che deve fallire.
     */
    @Test
    @DisplayName("Lista null rifiutata")
    void listaNullRifiutata() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new ValidazioneException(null));
        assertEquals("errori obbligatori", e.getMessage());
    }

    /**
     * Controlla che un errore {@code null} nella lista venga rifiutato. Lambda: la creazione che
     * deve fallire.
     */
    @Test
    @DisplayName("Errore null nella lista rifiutato")
    void erroreNullRifiutato() {
        assertThrows(NullPointerException.class,
                () -> new ValidazioneException(Arrays.asList(ERRORE_NOME, null)));
    }
}
