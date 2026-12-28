package it.mpelettrica.mplan.core.servizi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.DatiContatto;
import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.api.TipoContatto;
import it.mpelettrica.mplan.api.ValidazioneException;
import it.mpelettrica.mplan.core.dominio.ValidatoreContatto;
import it.mpelettrica.mplan.core.supporto.ContattoRepositoryInMemoria;
import it.mpelettrica.mplan.core.supporto.GestoreTransazioniInMemoria;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ContattoServiceImpl (FUN.1, FUN.2, FUN.3)")
class ContattoServiceImplTest {

    private final ContattoRepositoryInMemoria contatti = new ContattoRepositoryInMemoria();
    private final GestoreTransazioniInMemoria transazioni = new GestoreTransazioniInMemoria(contatti);
    private final ContattoServiceImpl servizio =
            new ContattoServiceImpl(contatti, transazioni, new ValidatoreContatto());

    /**
     * Prepara i dati di un contatto con il solo nome.
     *
     * @param nome nome del contatto
     * @return i dati
     */
    private static DatiContatto dati(String nome) {
        DatiContatto dati = new DatiContatto();
        dati.setNome(nome);
        return dati;
    }

    /**
     * Crea un contatto con nome e cognome, senza altri dati.
     *
     * @param nome nome
     * @param cognome cognome, anche {@code null}
     * @return il contatto
     */
    private static Contatto contatto(String nome, String cognome) {
        return new Contatto(UUID.randomUUID(), nome, cognome, null, List.of(), null, null, null);
    }

    /** Controlla che il contatto venga creato con i testi puliti e i campi vuoti a {@code null}. */
    @Test
    @DisplayName("crea un contatto con i testi puliti e i campi vuoti a null")
    void creaContattoPulito() {
        DatiContatto dati = dati("  Mario  ");
        dati.setCognome("   ");
        dati.setIndirizzo(" Via Roma 1 ");
        dati.setTelefoni(List.of(" +39 333 1234567 "));
        dati.setCodiceFiscale(" rssmra80a01e897x ");
        dati.setPartitaIva("");
        dati.setTipo(TipoContatto.PRIVATO);

        Contatto creato = servizio.crea(dati);

        assertEquals("Mario", creato.nome());
        assertNull(creato.cognome());
        assertEquals("Via Roma 1", creato.indirizzo());
        assertEquals(List.of("+39 333 1234567"), creato.telefoni());
        assertEquals("RSSMRA80A01E897X", creato.codiceFiscale());
        assertNull(creato.partitaIva());
        assertEquals(TipoContatto.PRIVATO, creato.tipo());
        assertEquals(Optional.of(creato), contatti.trova(creato.id()));
        assertEquals(1, transazioni.confermate());
    }

    /** Controlla che per un'azienda il codice fiscale venga copiato nella partita IVA. */
    @Test
    @DisplayName("per un'azienda copia il codice fiscale nella partita IVA (DAT.1.6)")
    void aziendaCopiaCodiceFiscale() {
        DatiContatto dati = dati("Elettrica Srl");
        dati.setTipo(TipoContatto.AZIENDA);
        dati.setCodiceFiscale("01234567890");
        Contatto creato = servizio.crea(dati);
        assertEquals("01234567890", creato.codiceFiscale());
        assertEquals("01234567890", creato.partitaIva());
    }

    /** Controlla che per un'azienda la partita IVA venga copiata nel codice fiscale. */
    @Test
    @DisplayName("per un'azienda copia la partita IVA nel codice fiscale (DAT.1.6)")
    void aziendaCopiaPartitaIva() {
        DatiContatto dati = dati("Elettrica Srl");
        dati.setTipo(TipoContatto.AZIENDA);
        dati.setPartitaIva(" 01234567890 ");
        Contatto creato = servizio.crea(dati);
        assertEquals("01234567890", creato.codiceFiscale());
        assertEquals("01234567890", creato.partitaIva());
    }

    /**
     * Controlla che per un'azienda con codice fiscale e partita IVA entrambi scritti, che devono
     * essere uguali, restino tutti e due, solo puliti dagli spazi.
     */
    @Test
    @DisplayName("per un'azienda con entrambi i dati fiscali li salva senza spazi (DAT.1.6)")
    void aziendaConEntrambiSalvati() {
        DatiContatto dati = dati("Elettrica Srl");
        dati.setTipo(TipoContatto.AZIENDA);
        dati.setCodiceFiscale("01234567890");
        dati.setPartitaIva(" 01234567890 ");
        Contatto creato = servizio.crea(dati);
        assertEquals("01234567890", creato.codiceFiscale());
        assertEquals("01234567890", creato.partitaIva());
    }

    /** Controlla che per un privato i dati fiscali non vengano copiati. */
    @Test
    @DisplayName("per un privato non copia i dati fiscali")
    void privatoNonCopia() {
        DatiContatto dati = dati("Mario");
        dati.setPartitaIva("01234567890");
        Contatto creato = servizio.crea(dati);
        assertNull(creato.codiceFiscale());
        assertEquals("01234567890", creato.partitaIva());
    }

    /**
     * Controlla che un contatto con dati non validi non venga salvato e che l'errore indichi il
     * campo. Lambda: la creazione che deve fallire. Stream: {@code ErroreValidazione::campo} prende
     * il campo di ogni errore.
     */
    @Test
    @DisplayName("non salva un contatto con dati non validi e indica il campo (DAT.5)")
    void creaRifiutaDatiNonValidi() {
        DatiContatto dati = dati("");
        dati.setTelefoni(List.of("333"));
        ValidazioneException e = assertThrows(ValidazioneException.class, () -> servizio.crea(dati));
        assertEquals(List.of("nome", "telefoni"), e.getErrori().stream().map(ErroreValidazione::campo).toList());
        assertTrue(contatti.tutti().isEmpty());
        assertEquals(0, transazioni.aperte());
    }

    /**
     * Controlla che un guasto del database arrivi al chiamante e non lasci dati. Lambda: la
     * creazione che deve fallire.
     */
    @Test
    @DisplayName("un guasto del database arriva al chiamante e non lascia dati")
    void creaPropagaPersistenzaException() {
        PersistenzaException guasto = new PersistenzaException("database non raggiungibile");
        contatti.guastaScritture(guasto);
        PersistenzaException e = assertThrows(PersistenzaException.class, () -> servizio.crea(dati("Mario")));
        assertSame(guasto, e);
        assertTrue(contatti.tutti().isEmpty());
        assertEquals(1, transazioni.annullate());
    }

    /** Controlla la modifica di un contatto esistente, con i telefoni sostituiti. */
    @Test
    @DisplayName("modifica un contatto esistente sostituendo i telefoni")
    void modificaContattoEsistente() {
        Contatto esistente = new Contatto(UUID.randomUUID(), "Mario", "Rossi", null,
                List.of("+39 333 1111111", "+39 333 2222222"), null, null, null);
        contatti.metti(esistente);
        DatiContatto dati = dati("Mario");
        dati.setCognome("Bianchi");
        dati.setTelefoni(List.of("+39 333 3333333"));

        Contatto modificato = servizio.modifica(esistente.id(), dati);

        assertEquals(esistente.id(), modificato.id());
        assertEquals("Bianchi", modificato.cognome());
        assertEquals(List.of("+39 333 3333333"), modificato.telefoni());
        assertEquals(Optional.of(modificato), contatti.trova(esistente.id()));
    }

    /**
     * Controlla che la modifica di un contatto inesistente venga rifiutata. Lambda: la modifica che
     * deve fallire.
     */
    @Test
    @DisplayName("la modifica di un contatto inesistente è rifiutata")
    void modificaContattoInesistente() {
        assertThrows(IllegalArgumentException.class, () -> servizio.modifica(UUID.randomUUID(), dati("Mario")));
        assertTrue(contatti.tutti().isEmpty());
    }

    /**
     * Controlla che una modifica con dati non validi lasci il contatto com'era. Lambda: la modifica
     * che deve fallire.
     */
    @Test
    @DisplayName("la modifica con dati non validi lascia il contatto com'era")
    void modificaRifiutaDatiNonValidi() {
        Contatto esistente = contatto("Mario", "Rossi");
        contatti.metti(esistente);
        DatiContatto dati = dati("x".repeat(101));
        assertThrows(ValidazioneException.class, () -> servizio.modifica(esistente.id(), dati));
        assertEquals(Optional.of(esistente), contatti.trova(esistente.id()));
    }

    /**
     * Controlla l'ordine dell'elenco: nome e cognome senza badare a maiuscole e accenti, chi non ha
     * cognome per ultimo.
     */
    @Test
    @DisplayName("elenca per nome e cognome senza distinguere maiuscole e accenti, senza cognome per ultimi")
    void elencaOrdinato() {
        Contatto franco = contatto("Franco", null);
        Contatto elia = contatto("Élia", null);
        Contatto bruno = contatto("bruno", "Verdi");
        Contatto annaSenzaCognome = contatto("Anna", null);
        Contatto annaRossi = contatto("anna", "Rossi");
        Contatto annaBianchi = contatto("Anna", "Bianchi");
        for (Contatto c : List.of(franco, elia, bruno, annaSenzaCognome, annaRossi, annaBianchi)) {
            contatti.metti(c);
        }
        assertEquals(List.of(annaBianchi, annaRossi, annaSenzaCognome, bruno, elia, franco), servizio.elenca());
    }

    /**
     * Controlla che {@code valida} restituisca gli errori senza salvare. Stream:
     * {@code ErroreValidazione::campo} prende il campo di ogni errore.
     */
    @Test
    @DisplayName("valida restituisce gli errori senza salvare")
    void validaNonSalva() {
        assertEquals(List.of("nome"),
                servizio.valida(dati(null)).stream().map(ErroreValidazione::campo).toList());
        assertTrue(servizio.valida(dati("Mario")).isEmpty());
        assertEquals(0, transazioni.aperte());
    }

    /** Controlla che {@code trova} restituisca il contatto, oppure un Optional vuoto. */
    @Test
    @DisplayName("trova restituisce il contatto o un Optional vuoto")
    void trova() {
        Contatto esistente = contatto("Mario", null);
        contatti.metti(esistente);
        assertEquals(Optional.of(esistente), servizio.trova(esistente.id()));
        assertEquals(Optional.empty(), servizio.trova(UUID.randomUUID()));
    }

    /**
     * Controlla che i parametri {@code null} vengano rifiutati. Lambda: le chiamate che devono
     * fallire.
     */
    @Test
    @DisplayName("rifiuta i parametri null")
    void rifiutaNull() {
        assertThrows(NullPointerException.class, () -> servizio.crea(null));
        assertThrows(NullPointerException.class, () -> servizio.modifica(null, dati("Mario")));
        assertThrows(NullPointerException.class, () -> servizio.modifica(UUID.randomUUID(), null));
        assertThrows(NullPointerException.class, () -> servizio.valida(null));
        assertThrows(NullPointerException.class, () -> servizio.trova(null));
        assertThrows(NullPointerException.class,
                () -> new ContattoServiceImpl(null, transazioni, new ValidatoreContatto()));
        assertThrows(NullPointerException.class,
                () -> new ContattoServiceImpl(contatti, null, new ValidatoreContatto()));
        assertThrows(NullPointerException.class, () -> new ContattoServiceImpl(contatti, transazioni, null));
    }
}
