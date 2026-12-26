package it.mpelettrica.mplan.ui.componenti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.vaadin.browserless.BrowserlessUIContext;

/**
 * Test browserless per {@link EditorTelefoni}: righe dinamiche, prefisso predefinito, errori e round-trip.
 */
class EditorTelefoniTest {

    @Test
    void gestioneRigheAggiuntaRimozioneEBlurPrefisso() {
        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(EditorTelefoni::new)) {
            EditorTelefoni editor = window.find(EditorTelefoni.class).single();

            // All'avvio c'e' una riga vuota con prefisso +39 e getNumeri() e' vuoto.
            assertEquals("+39", window.findTextField().withAriaLabel("Prefisso telefonico").component().getValue());
            assertTrue(editor.getNumeri().isEmpty());

            window.findTextField().withAriaLabel("Numero di telefono").setValue("333 1234567");
            assertEquals(List.of("+39 333 1234567"), editor.getNumeri());

            // Aggiunta seconda riga e rimozione della prima.
            window.findButton().withText("Aggiungi telefono").click();
            assertEquals(2, window.findTextField().withAriaLabel("Numero di telefono").components().size());

            var prefisso2 = window.findTextField().withAriaLabel("Prefisso telefonico").atIndex(2);
            prefisso2.setValue("");
            window.test(prefisso2.component()).blur();
            assertEquals("+39", prefisso2.component().getValue());

            window.findTextField().withAriaLabel("Numero di telefono").atIndex(2).setValue("035 987654");
            window.findButton().withAriaLabel("Rimuovi il numero").atIndex(1).click();
            assertEquals(List.of("+39 035 987654"), editor.getNumeri());

            // Rimuovendo l'ultima riga rimasta viene creata una nuova riga vuota.
            window.findButton().withAriaLabel("Rimuovi il numero").click();
            assertEquals(1, window.findTextField().withAriaLabel("Numero di telefono").components().size());
            assertTrue(editor.getNumeri().isEmpty());
        }
    }

    @Test
    void impostaNumeriEMostraEPulisciErrore() {
        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(EditorTelefoni::new)) {
            EditorTelefoni editor = window.find(EditorTelefoni.class).single();

            editor.impostaNumeri(List.of("+39 3331234567", "+44 7911123456", "+393339998887", "035111222"));
            assertEquals(List.of("+39 3331234567", "+44 7911123456", "+39 3339998887", "+39 035111222"),
                    editor.getNumeri());

            // Prefisso estero non valido citato nell'errore e focus sul primo campo invalido.
            editor.impostaNumeri(List.of("+abc 123456"));
            editor.mostraErrore("Numero non valido \"+abc 123456\": usa il prefisso +.");
            assertTrue(window.findTextField().withAriaLabel("Numero di telefono").component().isInvalid());
            assertTrue(window.findTextField().withAriaLabel("Prefisso telefonico").component().isInvalid());
            assertTrue(window.findSpan().withTextContaining("Numero non valido").exists());
            editor.focusPrimoErrore();

            editor.pulisciErrore();
            editor.focusPrimoErrore();
            assertFalse(window.findTextField().withAriaLabel("Numero di telefono").component().isInvalid());
            assertFalse(window.findTextField().withAriaLabel("Prefisso telefonico").component().isInvalid());
            assertFalse(window.findSpan().withTextContaining("Numero non valido").exists());

            // Elemento vuoto in impostaNumeri produce una riga vuota predefinita.
            editor.impostaNumeri(List.of("   "));
            assertEquals(1, window.findTextField().withAriaLabel("Numero di telefono").components().size());
            assertTrue(editor.getNumeri().isEmpty());

            // impostaNumeri(null) ripristina una riga vuota.
            editor.impostaNumeri(null);
            assertEquals(1, window.findTextField().withAriaLabel("Numero di telefono").components().size());
            assertTrue(editor.getNumeri().isEmpty());
        }
    }

    @Test
    void roundTripNumeroEsteroSenzaSpazioNonAnteponePrefissoItaliano() {
        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(EditorTelefoni::new)) {
            EditorTelefoni editor = window.find(EditorTelefoni.class).single();

            // L'utente digita un numero completo estero senza spazio nel campo numero.
            window.findTextField().withAriaLabel("Numero di telefono").setValue("+441234567890");
            List<String> salvati = editor.getNumeri();
            assertEquals(List.of("+441234567890"), salvati);

            // Ricaricamento in modifica: non deve mostrare "+39" nel prefisso accanto a "+441234567890".
            editor.impostaNumeri(salvati);
            String prefissoMostrato = window.findTextField().withAriaLabel("Prefisso telefonico").component().getValue();
            String numeroMostrato = window.findTextField().withAriaLabel("Numero di telefono").component().getValue();
            assertFalse("+39".equals(prefissoMostrato) && numeroMostrato.startsWith("+44"));
            assertEquals(List.of("+441234567890"), editor.getNumeri());
        }
    }
}
