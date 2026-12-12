package it.mpelettrica.mplan.core.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.mpelettrica.mplan.api.DatiAttivita;
import it.mpelettrica.mplan.api.ErroreValidazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("ValidatoreAttivita (DAT.2, DAT.5)")
class ValidatoreAttivitaTest {

    private final ValidatoreAttivita validatore = new ValidatoreAttivita();

    /**
     * Prepara i dati minimi validi: titolo e data.
     *
     * @return dati di un'attività valida
     */
    private static DatiAttivita valide() {
        DatiAttivita dati = new DatiAttivita();
        dati.setTitolo("Sopralluogo");
        dati.setData(LocalDate.of(2026, 12, 10));
        return dati;
    }

    /**
     * Restituisce i campi con errore. Stream: {@code ErroreValidazione::campo} prende il campo di
     * ogni errore.
     *
     * @param dati dati da controllare
     * @return i nomi dei campi con errore
     */
    private List<String> campi(DatiAttivita dati) {
        return validatore.valida(dati).stream().map(ErroreValidazione::campo).toList();
    }

    /** Controlla che bastino titolo e data e che l'orario sia facoltativo. */
    @Test
    @DisplayName("bastano titolo e data, l'orario è facoltativo (FUN.4.2)")
    void bastanoTitoloEData() {
        assertTrue(validatore.valida(valide()).isEmpty());
    }

    /** Controlla che vengano accettati tutti i campi compilati entro i limiti. */
    @Test
    @DisplayName("accetta tutti i campi compilati entro i limiti")
    void accettaTuttiICampi() {
        DatiAttivita dati = valide();
        dati.setTitolo("t".repeat(100));
        dati.setOra(LocalTime.of(9, 30));
        dati.setDescrizione("d".repeat(5000));
        dati.setNote("n".repeat(5000));
        assertTrue(validatore.valida(dati).isEmpty());
    }

    /**
     * Controlla che un titolo assente o vuoto venga rifiutato.
     *
     * @param titolo titolo da provare
     */
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("rifiuta il titolo assente o vuoto")
    void rifiutaTitoloVuoto(String titolo) {
        DatiAttivita dati = valide();
        dati.setTitolo(titolo);
        assertEquals(List.of(new ErroreValidazione("titolo", "Titolo: campo obbligatorio")),
                validatore.valida(dati));
    }

    /** Controlla che un titolo di 101 caratteri venga rifiutato. */
    @Test
    @DisplayName("rifiuta il titolo di 101 caratteri")
    void rifiutaTitoloLungo() {
        DatiAttivita dati = valide();
        dati.setTitolo("t".repeat(101));
        assertEquals(List.of(new ErroreValidazione("titolo", "Titolo: al massimo 100 caratteri")),
                validatore.valida(dati));
    }

    /** Controlla che la data sia obbligatoria. */
    @Test
    @DisplayName("rifiuta la data assente")
    void rifiutaDataAssente() {
        DatiAttivita dati = valide();
        dati.setData(null);
        assertEquals(List.of(new ErroreValidazione("data", "Data: campo obbligatorio")),
                validatore.valida(dati));
    }

    /** Controlla che descrizione e note oltre 5000 caratteri vengano rifiutate. */
    @Test
    @DisplayName("rifiuta descrizione e note oltre 5000 caratteri")
    void rifiutaTestiLiberiLunghi() {
        DatiAttivita dati = valide();
        dati.setDescrizione("d".repeat(5001));
        dati.setNote("n".repeat(5001));
        assertEquals(List.of("descrizione", "note"), campi(dati));
    }

    /** Controlla che gli errori di tutti i campi vengano segnalati insieme. */
    @Test
    @DisplayName("segnala insieme gli errori di tutti i campi")
    void segnalaTuttiICampi() {
        DatiAttivita dati = new DatiAttivita();
        dati.setDescrizione("d".repeat(5001));
        dati.setNote("n".repeat(5001));
        assertEquals(List.of("titolo", "data", "descrizione", "note"), campi(dati));
    }

    /**
     * Controlla che i dati {@code null} vengano rifiutati. Lambda: la chiamata che deve fallire.
     */
    @Test
    @DisplayName("rifiuta dati null")
    void rifiutaDatiNull() {
        assertThrows(NullPointerException.class, () -> validatore.valida(null));
    }
}
