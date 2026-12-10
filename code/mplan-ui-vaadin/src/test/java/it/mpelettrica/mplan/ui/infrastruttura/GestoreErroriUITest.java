package it.mpelettrica.mplan.ui.infrastruttura;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.vaadin.flow.server.ErrorEvent;

import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.api.ValidazioneException;
import it.mpelettrica.mplan.ui.testsupport.AmbienteTestUI;

/**
 * Test di unità e integrazione per {@link GestoreErroriUI}, inclusa la copertura dei cammini
 * ciclomatici di {@code trovaCausa} (M = 4) e {@code messaggioPer} (M = 5).
 */
class GestoreErroriUITest {

    @Test
    void nuovoCodiceHaOttoCaratteriEsadecimaliMaiuscoli() {
        String codice = GestoreErroriUI.nuovoCodice();
        assertEquals(8, codice.length());
        assertTrue(codice.matches("[0-9A-F]{8}"));
    }

    @Test
    void messaggioPerCopreTuttiICamminiDiTrovaCausaEMessaggioPer() {
        // Cammino 1 di trovaCausa (errore == null) e fallback di messaggioPer.
        assertEquals("Si è verificato un errore imprevisto.", GestoreErroriUI.messaggioPer(null));

        // Cammino 2 (tipo al primo livello) per tutte le eccezioni riconosciute.
        assertTrue(GestoreErroriUI.messaggioPer(new PersistenzaException("db rotto"))
                .contains("Impossibile leggere o salvare i dati"));

        ValidazioneException validazione = new ValidazioneException(List.of(
                new ErroreValidazione("nome", "Campo obbligatorio"),
                new ErroreValidazione("telefoni", "Prefisso mancante")));
        assertEquals("Dati non validi: Campo obbligatorio; Prefisso mancante.",
                GestoreErroriUI.messaggioPer(validazione));

        assertTrue(GestoreErroriUI.messaggioPer(new IllegalStateException("stato"))
                .contains("Operazione non consentita"));

        assertEquals("L'elemento richiesto non esiste più.",
                GestoreErroriUI.messaggioPer(new IllegalArgumentException("id assente")));

        // Cammino 3: causa auto-referenziata (getCause() == this), non va in loop infinito.
        RuntimeException autoReferenziata = new RuntimeException("ciclo su se stessa") {
            private static final long serialVersionUID = 1L;

            @Override
            public synchronized Throwable getCause() {
                return this;
            }
        };
        assertEquals("Si è verificato un errore imprevisto.", GestoreErroriUI.messaggioPer(autoReferenziata));

        // Cammino 4: catena di cause su piu' livelli fino a PersistenzaException.
        RuntimeException avvolta = new RuntimeException("esterno",
                new IllegalStateException("intermedio", new PersistenzaException("radice")));
        assertTrue(GestoreErroriUI.messaggioPer(avvolta).contains("Impossibile leggere o salvare i dati"));
    }

    @Test
    void errorSenzaUiAttivaNonLanciaEccezioni() {
        GestoreErroriUI gestore = new GestoreErroriUI();
        assertDoesNotThrow(() -> gestore.error(new ErrorEvent(new RuntimeException("fuori UI"))));
        assertDoesNotThrow(() -> gestore.error(null));
    }

    @Test
    void errorConUiAttivaMostraNotificaConMessaggioECodice() {
        try (AmbienteTestUI env = new AmbienteTestUI()) {
            env.window().activate();
            GestoreErroriUI gestore = new GestoreErroriUI();

            gestore.error(new ErrorEvent(new PersistenzaException("guasto disco")));

            String testoNotifica = env.window().findNotification().getText();
            assertTrue(testoNotifica.contains("Impossibile leggere o salvare i dati"));
            assertTrue(testoNotifica.matches(".*\\(codice [0-9A-F]{8}\\)$"));
        }
    }
}
