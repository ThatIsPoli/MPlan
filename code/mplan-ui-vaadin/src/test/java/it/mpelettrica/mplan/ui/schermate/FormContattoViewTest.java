package it.mpelettrica.mplan.ui.schermate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.dialog.Dialog;

import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.api.TipoContatto;
import it.mpelettrica.mplan.api.ValidazioneException;
import it.mpelettrica.mplan.ui.testsupport.AmbienteTestUI;

/**
 * Test browserless per {@link FormContattoView} e {@link SezioneFiscaleContatto}:
 * creazione, modifica, validazione con preservazione input (DAT.5), cambi di tipo fiscale e
 * conferma uscita con modifiche non salvate.
 */
class FormContattoViewTest {

    private AmbienteTestUI env;

    @BeforeEach
    void prepara() {
        env = new AmbienteTestUI();
    }

    @AfterEach
    void chiudi() {
        env.close();
    }

    @Test
    void creazioneContattoMinimoEAziendaConCampoFiscaleUnificato() {
        env.window().navigate(HomeView.class);
        env.navigatore().vaiANuovoContatto();
        assertEquals("Nuovo contatto", env.window().findH1().component().getText());

        // Salva contatto minimo (solo nome).
        env.window().findTextField().withLabel("Nome").setValue("Cantiere Sud");
        env.window().findButton().withText("Salva").click();

        assertEquals("Contatto salvato.", env.window().findNotification().getText());
        assertInstanceOf(HomeView.class, env.window().getCurrentView());
        assertEquals(1, env.contatti().elenca().size());

        // Crea azienda usando il campo unificato P.IVA / C.F.
        env.navigatore().vaiANuovoContatto();
        env.window().findTextField().withLabel("Nome").setValue("Elettro Srl");
        env.window().findSelect(TipoContatto.class).withLabel("Tipo").selectItem("Azienda");
        assertTrue(env.window().findTextField().withLabel("P.IVA / C.F.").exists());
        assertFalse(env.window().findTextField().withLabel("Codice fiscale").exists());

        env.window().findTextField().withLabel("P.IVA / C.F.").setValue("01234567890");
        env.window().findTextField().withAriaLabel("Numero di telefono").setValue("035 123456");
        env.window().findButton().withText("Salva").click();

        Contatto azienda = env.contatti().elenca().stream()
                .filter(c -> "Elettro Srl".equals(c.nome()))
                .findFirst().orElseThrow();
        assertEquals("01234567890", azienda.codiceFiscale());
        assertEquals("01234567890", azienda.partitaIva());
        assertEquals(List.of("+39 035 123456"), azienda.telefoni());
    }

    @Test
    void modificaContattoEsistenteEContattoInesistente() {
        env.window().navigate("contatti/" + UUID.randomUUID() + "/modifica", HomeView.class);
        assertEquals("Il contatto richiesto non esiste.", env.window().findNotification().getText());

        Contatto esistente = new Contatto(
                UUID.randomUUID(), "Mario", "Rossi", "Via Vecchia 1",
                List.of("+39 333 111222"), "RSSMRA80A01A794X", null, TipoContatto.PRIVATO);
        env.contatti().aggiungiDiretto(esistente);

        env.window().navigate(HomeView.class);
        env.navigatore().vaiASchedaContatto(esistente.id());
        env.navigatore().vaiAModificaContatto(esistente.id());

        assertEquals("Modifica contatto", env.window().findH1().component().getText());
        assertEquals("Mario", env.window().findTextField().withLabel("Nome").component().getValue());

        env.window().findTextField().withLabel("Indirizzo").setValue("Via Nuova 20");
        env.window().findButton().withText("Salva").click();

        assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());
        assertEquals("Via Nuova 20", env.contatti().trova(esistente.id()).orElseThrow().indirizzo());
    }

    @Test
    void erroriDiValidazioneEValidazioneExceptionPreservanoTuttiIDatiInseriti() {
        env.window().navigate(HomeView.class);
        env.navigatore().vaiANuovoContatto();

        // Nome vuoto + cognome valorizzato + telefono non valido.
        env.window().findTextField().withLabel("Cognome").setValue("Bianchi");
        env.window().findTextField().withLabel("Indirizzo").setValue("Via Milano 3");
        env.window().findTextField().withAriaLabel("Numero di telefono").setValue("12");
        env.window().findButton().withText("Salva").click();

        assertInstanceOf(FormContattoView.class, env.window().getCurrentView());
        assertTrue(env.window().findTextField().withLabel("Nome").component().isInvalid());
        assertTrue(env.window().findTextField().withAriaLabel("Numero di telefono").component().isInvalid());
        assertEquals("Bianchi", env.window().findTextField().withLabel("Cognome").component().getValue());
        assertEquals("Via Milano 3", env.window().findTextField().withLabel("Indirizzo").component().getValue());

        // Simula ValidazioneException lanciata in crea() dopo valida() positivo (es. errore concorrente / fallback).
        env.window().findTextField().withLabel("Nome").setValue("Giulia");
        env.window().findTextField().withAriaLabel("Numero di telefono").setValue("333 1234567");
        env.contatti().impostaErroriValidazioneForzati(List.of());
        env.contatti().impostaErroreScrittura(new ValidazioneException(List.of(
                new ErroreValidazione("codiceFiscale", "Codice fiscale rifiutato dal server"),
                new ErroreValidazione("campoSconosciuto", "Avviso generale"))));
        env.window().findButton().withText("Salva").click();

        assertInstanceOf(FormContattoView.class, env.window().getCurrentView());
        assertTrue(env.window().findTextField().withLabel("Codice fiscale").component().isInvalid());
        assertTrue(env.window().findNotification().getText().contains("Avviso generale"));
        assertEquals("Giulia", env.window().findTextField().withLabel("Nome").component().getValue());
    }

    @Test
    void sezioneFiscaleCambioTipoSvuotamentoCampoUnificatoECasoDiscordante() {
        env.window().navigate(HomeView.class);
        env.navigatore().vaiANuovoContatto();

        // Azienda legacy con CF e P.IVA diversi mantiene i due campi distinti.
        Contatto legacy = new Contatto(
                UUID.randomUUID(), "Studio Associato", null, null, List.of(),
                "11111111111", "22222222222", TipoContatto.AZIENDA);
        env.contatti().aggiungiDiretto(legacy);
        env.window().navigate("contatti/" + legacy.id() + "/modifica", FormContattoView.class);
        assertTrue(env.window().findTextField().withLabel("Codice fiscale").exists());
        assertTrue(env.window().findTextField().withLabel("Partita IVA").exists());
        assertFalse(env.window().findTextField().withLabel("P.IVA / C.F.").exists());

        // Privato con P.IVA -> passa ad Azienda -> svuota P.IVA / C.F. -> torna Privato: deve restare vuoto!
        env.navigatore().vaiANuovoContatto();
        env.window().findTextField().withLabel("Nome").setValue("Ditta Test");
        env.window().findSelect(TipoContatto.class).withLabel("Tipo").selectItem("Privato");
        env.window().findTextField().withLabel("Partita IVA").setValue("12345678901");

        env.window().findSelect(TipoContatto.class).withLabel("Tipo").selectItem("Azienda");
        assertEquals("12345678901",
                env.window().findTextField().withLabel("P.IVA / C.F.").component().getValue());

        env.window().findTextField().withLabel("P.IVA / C.F.").setValue("");
        env.window().findSelect(TipoContatto.class).withLabel("Tipo").selectItem("Privato");

        assertEquals("", env.window().findTextField().withLabel("Codice fiscale").component().getValue());
        assertEquals("", env.window().findTextField().withLabel("Partita IVA").component().getValue());

        // Verifica anche salvataggio di azienda con campo unificato vuoto (deve risultare null nel contatto).
        env.window().findSelect(TipoContatto.class).withLabel("Tipo").selectItem("Azienda");
        env.window().findButton().withText("Salva").click();
        Contatto salvato = env.contatti().elenca().stream()
                .filter(c -> "Ditta Test".equals(c.nome())).findFirst().orElseThrow();
        assertNull(salvato.codiceFiscale());
        assertNull(salvato.partitaIva());
    }

    @Test
    void indietroScartaSenzaDialogoETopbarChiedeConfermaSeModificato() {
        env.window().navigate(HomeView.class);
        env.navigatore().vaiANuovoContatto();

        env.window().findTextField().withLabel("Nome").setValue("Bozza");
        // Indietro nel form scarta direttamente senza aprire il dialogo.
        env.window().findButton().withText("Indietro").atIndex(1).click();
        assertInstanceOf(HomeView.class, env.window().getCurrentView());
        assertTrue(env.contatti().elenca().isEmpty());

        // Uscita dalla topbar con modifiche non salvate -> chiusura dialogo con Esc resta nel form.
        env.navigatore().vaiANuovoContatto();
        env.window().findTextField().withLabel("Nome").setValue("Bozza 2");
        env.window().findButton().withText("Rubrica").click();
        Dialog dialogo = env.window().findDialog().component();
        assertTrue(dialogo.isOpened());
        ComponentUtil.fireEvent(dialogo, new Dialog.DialogCloseActionEvent(dialogo, true));
        assertFalse(dialogo.isOpened());
        assertInstanceOf(FormContattoView.class, env.window().getCurrentView());

        // Nuovo tentativo di uscita -> Esci senza salvare.
        env.window().findButton().withText("Rubrica").click();
        assertTrue(env.window().findDialog().component().isOpened());
        env.window().findButton().withText("Esci senza salvare").click();

        assertInstanceOf(HomeView.class, env.window().getCurrentView());
        assertTrue(env.contatti().elenca().isEmpty());
    }

    @Test
    void modificaAziendaUnificataErroriAdattatiERipristinoSenzaModifica() {
        UUID idAzienda = UUID.randomUUID();
        env.contatti().aggiungiDiretto(new Contatto(
                idAzienda, "Alpha", "Srl", null, List.of(),
                "12345678901", "12345678901", TipoContatto.AZIENDA));

        env.window().navigate(HomeView.class);
        env.navigatore().vaiAModificaContatto(idAzienda);
        assertEquals("12345678901",
                env.window().findTextField().withLabel("P.IVA / C.F.").component().getValue());

        // Valore non valido in modalita' unificata: il messaggio del servizio viene adattato a "P.IVA / C.F.: ...".
        env.window().findTextField().withLabel("P.IVA / C.F.").setValue("RSSMRA80A01H501U");
        env.window().findButton().withText("Salva").click();

        var campoUnificato = env.window().findTextField().withLabel("P.IVA / C.F.").component();
        assertTrue(campoUnificato.isInvalid());
        assertEquals("P.IVA / C.F.: 11 cifre per un'azienda", campoUnificato.getErrorMessage());

        // Passando da Azienda (modificato in CF 16 caratteri) a Privato: CF conserva il 16 char, P.IVA conserva il valore precedente.
        env.window().findSelect(TipoContatto.class).withLabel("Tipo").selectItem("Privato");
        assertEquals("RSSMRA80A01H501U",
                env.window().findTextField().withLabel("Codice fiscale").component().getValue());
        assertEquals("12345678901",
                env.window().findTextField().withLabel("Partita IVA").component().getValue());

        // Privato con CF e P.IVA entrambi compilati e diversi -> passando ad Azienda mantiene i due campi separati.
        env.window().findSelect(TipoContatto.class).withLabel("Tipo").selectItem("Azienda");
        assertTrue(env.window().findTextField().withLabel("Codice fiscale").exists());
        assertTrue(env.window().findTextField().withLabel("Partita IVA").exists());
        assertFalse(env.window().findTextField().withLabel("P.IVA / C.F.").exists());

        // Privato con solo CF -> Azienda -> Privato senza toccare il campo unificato: preserva i valori.
        env.window().findSelect(TipoContatto.class).withLabel("Tipo").selectItem("Privato");
        env.window().findTextField().withLabel("Codice fiscale").setValue("RSSMRA80A01H501U");
        env.window().findTextField().withLabel("Partita IVA").setValue("");
        env.window().findSelect(TipoContatto.class).withLabel("Tipo").selectItem("Azienda");
        assertEquals("RSSMRA80A01H501U",
                env.window().findTextField().withLabel("P.IVA / C.F.").component().getValue());

        env.window().findSelect(TipoContatto.class).withLabel("Tipo").selectItem("Privato");
        assertEquals("RSSMRA80A01H501U",
                env.window().findTextField().withLabel("Codice fiscale").component().getValue());
        assertEquals("",
                env.window().findTextField().withLabel("Partita IVA").component().getValue());

        // Errore solo sul telefono: mantiene il form aperto ed evidenzia il numero non valido.
        env.window().findTextField().withAriaLabel("Numero di telefono").setValue("12");
        env.window().findButton().withText("Salva").click();
        assertInstanceOf(FormContattoView.class, env.window().getCurrentView());
        assertTrue(env.window().findTextField().withAriaLabel("Numero di telefono").component().isInvalid());
    }
}
