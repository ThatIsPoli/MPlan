package it.mpelettrica.mplan.ui.schermate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.ValidazioneException;
import it.mpelettrica.mplan.ui.componenti.BarraStatoAttivita;
import it.mpelettrica.mplan.ui.componenti.SelettoreData;
import it.mpelettrica.mplan.ui.testsupport.AmbienteTestUI;

/**
 * Test browserless per {@link FormAttivitaView}: creazione, modifica congiunta di dati e stato,
 * attivita' annullata in sola lettura, validazione (DAT.5) e conferma uscita.
 */
class FormAttivitaViewTest {

    private AmbienteTestUI env;
    private Contatto contatto;

    @BeforeEach
    void prepara() {
        env = new AmbienteTestUI();
        contatto = env.contatti().aggiungiDiretto(new Contatto(
                UUID.randomUUID(), "Mario", "Rossi", null, List.of(), null, null, null));
    }

    @AfterEach
    void chiudi() {
        env.close();
    }

    @Test
    void contattoOAttivitaInesistenteMostraAvvisoETornaAllaHome() {
        env.window().navigate("contatti/" + UUID.randomUUID() + "/nuova-attivita", HomeView.class);
        assertEquals("Il contatto richiesto non esiste.", env.window().findNotification().getText());
        env.window().findNotification().autoClose();

        env.window().navigate("attivita/" + UUID.randomUUID(), HomeView.class);
        assertEquals("L'attività richiesta non esiste.", env.window().findNotification().getText());
    }

    @Test
    void creazioneAttivitaMinimaECompletaConDataDefaultOggiEOraConPunto() {
        env.window().navigate(HomeView.class);
        env.navigatore().vaiASchedaContatto(contatto.id());
        env.navigatore().vaiANuovaAttivita(contatto.id());

        assertEquals("Nuova attività – Mario Rossi", env.window().findH1().component().getText());
        assertFalse(env.window().find(BarraStatoAttivita.class).exists());
        assertEquals(env.agenda().oggi(), env.window().find(SelettoreData.class).single().getValue());

        // Minima: solo titolo.
        env.window().findTextField().withLabel("Titolo").setValue("Controllo salvavita");
        env.window().findButton().withText("Salva").click();

        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());
        List<Attivita> storico = env.attivita().storico(contatto.id());
        assertEquals(1, storico.size());
        assertEquals(env.agenda().oggi(), storico.getFirst().data());
        assertEquals(StatoAttivita.DA_FARE, storico.getFirst().stato());

        // Completa: data esplicita, ora "9.30", descrizione e note.
        env.navigatore().vaiANuovaAttivita(contatto.id());
        SelettoreData selettoreData = env.window().find(SelettoreData.class).single();
        env.window().findTextField().inside(selettoreData).setValue("15/12/2026");
        env.window().findTextField().withLabel("Ora").setValue("9.30");
        env.window().findTextField().withLabel("Titolo").setValue("Sostituzione quadro");
        env.window().findTextArea().withLabel("Descrizione").setValue("Quadro 12 moduli");
        env.window().findTextArea().withLabel("Note").setValue("Portare tester");
        env.window().findButton().withText("Salva").click();

        Attivita creata = env.attivita().storico(contatto.id()).get(1);
        assertEquals(LocalDate.of(2026, 12, 15), creata.data());
        assertEquals(LocalTime.of(9, 30), creata.ora());
        assertEquals("Quadro 12 moduli", creata.descrizione());
        assertEquals("Portare tester", creata.note());
    }

    @Test
    void modificaCongiuntaDatiEStatoEScartoConIndietro() {
        Attivita att = env.attivita().aggiungiDiretta(new Attivita(
                UUID.randomUUID(), contatto.id(), "Lavoro iniziale",
                LocalDate.of(2026, 12, 10), LocalTime.of(8, 0), "Desc", "Note", StatoAttivita.DA_FARE, null));

        env.window().navigate(HomeView.class);
        env.navigatore().vaiASchedaContatto(contatto.id());
        env.navigatore().vaiAApriAttivita(att.id());

        assertEquals("Attività – Mario Rossi", env.window().findH1().component().getText());

        // Cambia testo e stato in bozza a PARZIALE, poi esce con Indietro: nulla deve essere salvato.
        env.window().findTextField().withLabel("Titolo").setValue("Titolo scartato");
        env.window().findButton().withText("Segna parziale").click();
        env.window().findButton().withText("Indietro").atIndex(1).click();

        Attivita nonModificata = env.attivita().trova(att.id()).orElseThrow();
        assertEquals("Lavoro iniziale", nonModificata.titolo());
        assertEquals(StatoAttivita.DA_FARE, nonModificata.stato());

        // Riapre, sceglie Annulla attività, verifica anteprima motivo e salva insieme ai testi aggiornati.
        env.navigatore().vaiAApriAttivita(att.id());
        env.window().findTextField().withLabel("Titolo").setValue("Lavoro annullato");
        env.window().findButton().withText("Annulla attività").click();
        env.window().findTextArea().withLabel("Motivo dell'annullamento").setValue("Cantiere chiuso");
        env.window().findButton().withText("Conferma annullamento").click();

        assertTrue(env.window().findDiv().withClassName("mplan-motivo-bozza")
                .withTextContaining("Motivo dell'annullamento (da salvare): Cantiere chiuso").exists());

        env.window().findButton().withText("Salva").click();
        assertEquals("Attività annullata.", env.window().findNotification().getText());

        Attivita salvata = env.attivita().trova(att.id()).orElseThrow();
        assertEquals("Lavoro annullato", salvata.titolo());
        assertEquals(StatoAttivita.ANNULLATA, salvata.stato());
        assertEquals("Cantiere chiuso", salvata.motivoAnnullamento());

        // Riaprendo l'attività annullata il form e' in sola lettura e Salva e' nascosto.
        env.navigatore().vaiAApriAttivita(att.id());
        assertTrue(env.window().findTextField().withLabel("Titolo").component().isReadOnly());
        assertTrue(env.window().find(SelettoreData.class).single().isReadOnly());
        assertFalse(env.window().findButton().withText("Salva").exists());
        assertTrue(env.window().findDiv().withClassName("mplan-motivo-annullamento")
                .withText("Motivo dell'annullamento: Cantiere chiuso").exists());

        // Uscire da un'attività annullata tramite topbar torna subito alla destinazione senza dialogo.
        env.window().findButton().withText("Rubrica").click();
        assertFalse(env.window().findDialog().exists());
        assertInstanceOf(HomeView.class, env.window().getCurrentView());
    }

    @Test
    void validazioneDataOraETitoloPreservaValoriEConfermaUscitaSoloSuCambioStato() {
        Attivita att = env.attivita().aggiungiDiretta(new Attivita(
                UUID.randomUUID(), contatto.id(), "Lavoro",
                LocalDate.of(2026, 12, 10), null, null, null, StatoAttivita.DA_FARE, null));

        env.window().navigate(HomeView.class);
        env.navigatore().vaiASchedaContatto(contatto.id());
        env.navigatore().vaiAApriAttivita(att.id());

        // Data non valida, ora non valida e titolo vuoto.
        SelettoreData selettoreData = env.window().find(SelettoreData.class).single();
        env.window().findTextField().inside(selettoreData).setValue("99/99/2026");
        env.window().findTextField().withLabel("Ora").setValue("25:99");
        env.window().findTextField().withLabel("Titolo").setValue("");
        env.window().findTextArea().withLabel("Note").setValue("Nota da conservare");
        env.window().findButton().withText("Salva").click();

        assertInstanceOf(FormAttivitaView.class, env.window().getCurrentView());
        assertTrue(selettoreData.isInvalid());
        assertTrue(env.window().findTextField().withLabel("Ora").component().isInvalid());
        assertTrue(env.window().findTextField().withLabel("Titolo").component().isInvalid());
        assertEquals("Nota da conservare", env.window().findTextArea().withLabel("Note").component().getValue());

        // Ripristina campi validi ma forza ValidazioneException al salvataggio.
        env.window().findTextField().inside(selettoreData).setValue("10/12/2026");
        env.window().findTextField().withLabel("Ora").setValue("10:00");
        env.window().findTextField().withLabel("Titolo").setValue("Titolo valido");
        env.attivita().impostaErroriValidazioneForzati(List.of());
        env.attivita().impostaErroreScrittura(new ValidazioneException(List.of(
                new ErroreValidazione("titolo", "Titolo rifiutato"))));
        env.window().findButton().withText("Salva").click();

        assertTrue(env.window().findTextField().withLabel("Titolo").component().isInvalid());
        assertEquals("Nota da conservare", env.window().findTextArea().withLabel("Note").component().getValue());

        // Riapre pulito: solo cambio stato pendente attiva dialogo uscita su topbar.
        env.attivita().impostaErroriValidazioneForzati(null);
        env.attivita().impostaErroreScrittura(null);
        env.window().findButton().withText("Indietro").atIndex(1).click();
        env.navigatore().vaiAApriAttivita(att.id());
        env.window().findButton().withText("Segna completata").click();
        env.window().findButton().withText("Rubrica").click();

        assertTrue(env.window().findDialog().component().isOpened());
        env.window().findButton().withText("Esci senza salvare").click();
        assertInstanceOf(HomeView.class, env.window().getCurrentView());
    }

    @Test
    void attivitaCompletataRestaModificabileNeiTestiEAnnullaSceltaNascondeAnteprimaMotivo() {
        Attivita completata = env.attivita().aggiungiDiretta(new Attivita(
                UUID.randomUUID(), contatto.id(), "Intervento finito",
                LocalDate.of(2026, 12, 10), null, "Descrizione iniziale", null,
                StatoAttivita.COMPLETATA, null));

        env.window().navigate(HomeView.class);
        env.navigatore().vaiASchedaContatto(contatto.id());
        env.navigatore().vaiAApriAttivita(completata.id());

        assertFalse(env.window().findTextField().withLabel("Titolo").component().isReadOnly());
        assertTrue(env.window().findButton().withText("Salva").exists());
        env.window().findTextArea().withLabel("Note").setValue("Materiali per fattura");
        env.window().findButton().withText("Salva").click();

        Attivita aggiornata = env.attivita().trova(completata.id()).orElseThrow();
        assertEquals(StatoAttivita.COMPLETATA, aggiornata.stato());
        assertEquals("Materiali per fattura", aggiornata.note());

        // Bozza di annullamento poi revocata con "Annulla scelta" nasconde l'anteprima del motivo.
        Attivita aperta = env.attivita().aggiungiDiretta(new Attivita(
                UUID.randomUUID(), contatto.id(), "Da annullare forse",
                LocalDate.of(2026, 12, 11), null, null, null, StatoAttivita.DA_FARE, null));
        env.navigatore().vaiAApriAttivita(aperta.id());
        env.window().findButton().withText("Annulla attività").click();
        env.window().findTextArea().withLabel("Motivo dell'annullamento").setValue("Motivo provvisorio");
        env.window().findButton().withText("Conferma annullamento").click();
        assertTrue(env.window().findDiv().withClassName("mplan-motivo-bozza").exists());

        env.window().findButton().withText("Annulla scelta").click();
        assertFalse(env.window().findDiv().withClassName("mplan-motivo-bozza").exists());
    }
}
