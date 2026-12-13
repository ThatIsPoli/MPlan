package it.mpelettrica.mplan.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.api.TipoContatto;
import it.mpelettrica.mplan.core.repository.ContattoRepository;
import it.mpelettrica.mplan.persistence.PersistenzaFactory;

/**
 * Test di integrazione bottom-up per {@link JooqContattoRepository}.
 */
class JooqContattoRepositoryTest {

    private ContattoRepository repository;

    @BeforeEach
    void prepara() {
        PersistenzaFactory factory = new PersistenzaFactory("jdbc:sqlite::memory:");
        factory.inizializzaSchema();
        repository = factory.creaContattoRepository();
    }

    @Test
    void tuttiERicercaSuDatabaseVuotoRestituisconoVuoto() {
        assertTrue(repository.tutti().isEmpty());
        assertTrue(repository.trova(UUID.randomUUID()).isEmpty());
    }

    @Test
    void aggiungiETrovaConservaCampiEOrdineTelefoni() {
        Contatto minimo = new Contatto(
                UUID.randomUUID(),
                "Cantiere Centro",
                null,
                null,
                List.of(),
                null,
                null,
                null);
        Contatto completo = new Contatto(
                UUID.randomUUID(),
                "Giulia",
                "Bianchi",
                "Via Garibaldi 21, Bergamo",
                List.of("+39 333 1111111", "+39 035 222222", "+44 7911 333333"),
                "BNCGLI85C41A794W",
                "09876543210",
                TipoContatto.PRIVATO);

        repository.aggiungi(minimo);
        repository.aggiungi(completo);

        assertEquals(minimo, repository.trova(minimo.id()).orElseThrow());
        assertEquals(completo, repository.trova(completo.id()).orElseThrow());
        assertEquals(List.of("+39 333 1111111", "+39 035 222222", "+44 7911 333333"),
                repository.trova(completo.id()).orElseThrow().telefoni());
    }

    @Test
    void tuttiCaricaTuttiIContattiConIRispettiviTelefoniNellOrdineCorretto() {
        Contatto senzaTelefoni = new Contatto(
                UUID.randomUUID(), "Cantiere A", null, null, List.of(), null, null, null);
        Contatto conUnTelefono = new Contatto(
                UUID.randomUUID(), "Luca", "Neri", null, List.of("+39 340 1002003"), null, null, TipoContatto.PRIVATO);
        Contatto conMoltiTelefoni = new Contatto(
                UUID.randomUUID(),
                "Alfa Impianti",
                null,
                "Via Milano 1",
                List.of("+39 02 111", "+39 02 222"),
                "11111111111",
                "11111111111",
                TipoContatto.AZIENDA);

        repository.aggiungi(senzaTelefoni);
        repository.aggiungi(conUnTelefono);
        repository.aggiungi(conMoltiTelefoni);

        List<Contatto> tutti = repository.tutti();
        assertEquals(3, tutti.size());
        assertTrue(tutti.containsAll(List.of(senzaTelefoni, conUnTelefono, conMoltiTelefoni)));
    }

    @Test
    void aggiungiConIdDuplicatoOConTelefonoDuplicatoEsegueRollbackAtomico() {
        UUID id = UUID.randomUUID();
        Contatto primo = new Contatto(
                id, "Mario", "Rossi", null, List.of("+39 333 1234567"), null, null, TipoContatto.PRIVATO);
        repository.aggiungi(primo);

        Contatto stessoId = new Contatto(
                id, "Altro", "Nome", null, List.of(), null, null, null);
        assertThrows(PersistenzaException.class, () -> repository.aggiungi(stessoId));
        assertEquals(primo, repository.trova(id).orElseThrow());

        // Telefono duplicato nello stesso contatto: deve fallire per PK di TELEFONO_CONTATTO e fare rollback anche su CONTATTO.
        UUID idFallito = UUID.randomUUID();
        Contatto telefonoDuplicato = new Contatto(
                idFallito,
                "Paolo",
                "Gialli",
                null,
                List.of("+39 333 9998887", "+39 333 9998887"),
                null,
                null,
                null);
        assertThrows(PersistenzaException.class, () -> repository.aggiungi(telefonoDuplicato));
        assertTrue(repository.trova(idFallito).isEmpty());
        assertEquals(1, repository.tutti().size());
    }

    @Test
    void aggiornaSostituisceAnagraficaETelefoniEInErroreMantieneStatoPrecedente() {
        UUID id = UUID.randomUUID();
        Contatto iniziale = new Contatto(
                id,
                "Mario",
                "Rossi",
                "Via Vecchia 1",
                List.of("+39 035 111111", "+39 333 222222"),
                null,
                null,
                TipoContatto.PRIVATO);
        repository.aggiungi(iniziale);

        Contatto aggiornato = new Contatto(
                id,
                "Mario",
                "Rossi-Bianchi",
                "Via Nuova 9",
                List.of("+39 348 999999", "+39 035 111111"),
                "RSSMRA80A01A794X",
                null,
                TipoContatto.PRIVATO);
        repository.aggiorna(aggiornato);
        assertEquals(aggiornato, repository.trova(id).orElseThrow());

        // Svuotamento di tutti i telefoni.
        Contatto senzaTelefoni = new Contatto(
                id, "Mario", "Rossi-Bianchi", "Via Nuova 9", List.of(), "RSSMRA80A01A794X", null, TipoContatto.PRIVATO);
        repository.aggiorna(senzaTelefoni);
        assertEquals(senzaTelefoni, repository.trova(id).orElseThrow());

        // Errore durante aggiornamento telefoni: deve preservare stato precedente (Q4).
        Contatto conErrore = new Contatto(
                id,
                "NomeCheNonDeveRestare",
                null,
                null,
                List.of("+39 333 111", "+39 333 111"),
                null,
                null,
                TipoContatto.AZIENDA);
        assertThrows(PersistenzaException.class, () -> repository.aggiorna(conErrore));
        assertEquals(senzaTelefoni, repository.trova(id).orElseThrow());

        // Contatto inesistente: IllegalArgumentException.
        Contatto inesistente = new Contatto(
                UUID.randomUUID(), "Fantasma", null, null, List.of(), null, null, null);
        assertThrows(IllegalArgumentException.class, () -> repository.aggiorna(inesistente));
    }

    @Test
    void erroreConnessioneSuTuttiAggiungiEAggiornaLanciaPersistenzaException(@TempDir Path dirTemp) {
        String urlInesistente = "jdbc:sqlite:" + dirTemp.resolve("cartella-assente").resolve("mplan.db");
        ContattoRepository repoRotto = new PersistenzaFactory(urlInesistente).creaContattoRepository();
        Contatto contatto = new Contatto(
                UUID.randomUUID(), "Mario", "Rossi", null, List.of("+39 333 111222"), null, null, null);

        assertThrows(PersistenzaException.class, repoRotto::tutti);
        assertThrows(PersistenzaException.class, () -> repoRotto.aggiungi(contatto));
        assertThrows(PersistenzaException.class, () -> repoRotto.aggiorna(contatto));
    }
}
