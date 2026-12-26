package it.mpelettrica.mplan.ui.schermate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.DatiAttivita;
import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.ui.componenti.SelettoreData;

/**
 * Test di unita' browserless per {@link SezioneDatiAttivita}: popolazione dei campi, lettura DTO,
 * filtraggio errori gia' segnalati su data/ora, sola lettura e rilevamento modifiche non salvate.
 */
class SezioneDatiAttivitaTest {

    private static final LocalDate OGGI = LocalDate.of(2026, 12, 10);

    @Test
    void preparaNuovaMostraAttivitaSolaLetturaELeggiDati() {
        SezioneDatiAttivita sezione = new SezioneDatiAttivita(() -> OGGI);

        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(() -> {
            VerticalLayout contenitore = new VerticalLayout();
            contenitore.add(sezione.componenti());
            return contenitore;
        })) {
            assertFalse(sezione.haStatoIniziale());

            sezione.preparaNuova(OGGI);
            sezione.memorizzaStatoIniziale();
            assertTrue(sezione.haStatoIniziale());
            assertFalse(sezione.haModifiche());

            DatiAttivita vuoti = sezione.leggiDati();
            assertNull(vuoti.getTitolo());
            assertEquals(OGGI, vuoti.getData());
            assertNull(vuoti.getOra());
            assertNull(vuoti.getDescrizione());
            assertNull(vuoti.getNote());

            // Modifica un campo testuale e verifica rilevamento modifiche e lettura pulita.
            window.findTextField().withLabel("Titolo").setValue("Posa quadro");
            window.findTextField().withLabel("Ora").setValue("8.45");
            window.findTextArea().withLabel("Descrizione").setValue("Quadro cucina");
            window.findTextArea().withLabel("Note").setValue("Portare cavi");
            assertTrue(sezione.haModifiche());
            assertTrue(sezione.valida());

            DatiAttivita letti = sezione.leggiDati();
            assertEquals("Posa quadro", letti.getTitolo());
            assertEquals(OGGI, letti.getData());
            assertEquals(LocalTime.of(8, 45), letti.getOra());
            assertEquals("Quadro cucina", letti.getDescrizione());
            assertEquals("Portare cavi", letti.getNote());

            // Carica un'attivita' esistente e verifica sola lettura.
            Attivita esistente = new Attivita(
                    UUID.randomUUID(), UUID.randomUUID(), "Verifica impianto",
                    LocalDate.of(2026, 12, 20), LocalTime.of(14, 0), "Controllo generale", null,
                    StatoAttivita.COMPLETATA, null);
            sezione.mostra(esistente);
            sezione.memorizzaStatoIniziale();
            assertFalse(sezione.haModifiche());
            assertEquals("Verifica impianto", window.findTextField().withLabel("Titolo").component().getValue());
            assertEquals("14:00", window.findTextField().withLabel("Ora").component().getValue());
            assertEquals("", window.findTextArea().withLabel("Note").component().getValue());

            sezione.setSolaLettura(true);
            assertTrue(window.findTextField().withLabel("Titolo").component().isReadOnly());
            assertTrue(window.find(SelettoreData.class).single().isReadOnly());
            sezione.setSolaLettura(false);
            assertFalse(window.findTextField().withLabel("Titolo").component().isReadOnly());
        }
    }

    @Test
    void dataEOraNonValideFiltranoErroriServizioEContanoComeModifiche() {
        SezioneDatiAttivita sezione = new SezioneDatiAttivita(() -> OGGI);

        try (BrowserlessUIContext window = BrowserlessUIContext.forComponent(() -> {
            VerticalLayout contenitore = new VerticalLayout();
            contenitore.add(sezione.componenti());
            return contenitore;
        })) {
            sezione.preparaNuova(OGGI);
            sezione.memorizzaStatoIniziale();

            SelettoreData selettoreData = window.find(SelettoreData.class).single();
            window.findTextField().inside(selettoreData).setValue("31/02/2026");
            window.findTextField().withLabel("Ora").setValue("25:00");

            assertTrue(sezione.haModifiche());
            assertFalse(sezione.valida());

            // Con data e ora non valide, leggiDati le restituisce null.
            DatiAttivita letti = sezione.leggiDati();
            assertNull(letti.getData());
            assertNull(letti.getOra());

            // Errori del servizio su data/ora gia' segnalati dal campo non sovrascrivono il messaggio locale.
            String msgDataLocale = selettoreData.getErrorMessage();
            String msgOraLocale = window.findTextField().withLabel("Ora").component().getErrorMessage();
            sezione.mostraErroriNonGiaSegnalati(List.of(
                    new ErroreValidazione("data", "Errore servizio data"),
                    new ErroreValidazione("ora", "Errore servizio ora"),
                    new ErroreValidazione("titolo", "Titolo obbligatorio")));
            assertEquals(msgDataLocale, selettoreData.getErrorMessage());
            assertEquals(msgOraLocale, window.findTextField().withLabel("Ora").component().getErrorMessage());
            assertTrue(window.findTextField().withLabel("Titolo").component().isInvalid());
            assertEquals("Titolo obbligatorio",
                    window.findTextField().withLabel("Titolo").component().getErrorMessage());

            // Se data e ora sono gia' invalidi e arrivano solo errori su data/ora, non altera gli altri campi.
            sezione.pulisciErrori();
            assertFalse(sezione.valida());
            sezione.mostraErroriNonGiaSegnalati(List.of(
                    new ErroreValidazione("data", "Errore servizio data"),
                    new ErroreValidazione("ora", "Errore servizio ora")));
            assertFalse(window.findTextField().withLabel("Titolo").component().isInvalid());

            // mostraErrori applica tutti gli errori e pulisciErrori li rimuove.
            sezione.pulisciErrori();
            sezione.mostraErrori(List.of(
                    new ErroreValidazione("data", "Data obbligatoria"),
                    new ErroreValidazione("ora", "Ora non valida"),
                    new ErroreValidazione("descrizione", "Descrizione troppo lunga")));
            assertTrue(selettoreData.isInvalid());
            assertTrue(window.findTextField().withLabel("Ora").component().isInvalid());
            assertTrue(window.findTextArea().withLabel("Descrizione").component().isInvalid());

            sezione.evidenziaPrimoNonValido();
            sezione.pulisciErrori();
            assertFalse(selettoreData.isInvalid());
            assertFalse(window.findTextField().withLabel("Ora").component().isInvalid());
            assertFalse(window.findTextArea().withLabel("Descrizione").component().isInvalid());
        }
    }
}
