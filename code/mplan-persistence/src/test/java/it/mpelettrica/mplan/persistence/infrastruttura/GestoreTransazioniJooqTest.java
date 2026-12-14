package it.mpelettrica.mplan.persistence.infrastruttura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.ValidazioneException;
import it.mpelettrica.mplan.core.repository.AttivitaRepository;
import it.mpelettrica.mplan.core.repository.ContattoRepository;
import it.mpelettrica.mplan.core.repository.GestoreTransazioni;
import it.mpelettrica.mplan.persistence.PersistenzaFactory;

/**
 * Test di integrazione per {@link GestoreTransazioniJooq}: commit, rollback atomico (Q4),
 * propagazione invariata delle eccezioni applicative e transazioni annidate.
 */
class GestoreTransazioniJooqTest {

    private GestoreTransazioni transazioni;
    private ContattoRepository contattoRepo;
    private AttivitaRepository attivitaRepo;

    @BeforeEach
    void prepara() {
        PersistenzaFactory factory = new PersistenzaFactory("jdbc:sqlite::memory:");
        factory.inizializzaSchema();
        transazioni = factory.creaGestoreTransazioni();
        contattoRepo = factory.creaContattoRepository();
        attivitaRepo = factory.creaAttivitaRepository();
    }

    @Test
    void inTransazioneRunnableESupplierConfermanoScritture() {
        Contatto c1 = contatto("Luigi");
        transazioni.inTransazione(() -> contattoRepo.aggiungi(c1));

        Contatto c2 = contatto("Anna");
        UUID idRestituito = transazioni.inTransazione(() -> {
            contattoRepo.aggiungi(c2);
            return c2.id();
        });

        assertEquals(c2.id(), idRestituito);
        assertTrue(contattoRepo.trova(c1.id()).isPresent());
        assertTrue(contattoRepo.trova(c2.id()).isPresent());
    }

    @Test
    void eccezioniApplicativeEseguonoRollbackESonoRilanciateInvariate() {
        ValidazioneException validazione = new ValidazioneException(List.of(new ErroreValidazione("nome", "err")));
        ValidazioneException lanciataVal = assertThrows(ValidazioneException.class, () ->
                transazioni.inTransazione(() -> {
                    contattoRepo.aggiungi(contatto("Parziale1"));
                    throw validazione;
                }));
        assertSame(validazione, lanciataVal);

        IllegalStateException stato = new IllegalStateException("stato non ammesso");
        IllegalStateException lanciataStato = assertThrows(IllegalStateException.class, () ->
                transazioni.inTransazione(() -> {
                    contattoRepo.aggiungi(contatto("Parziale2"));
                    throw stato;
                }));
        assertSame(stato, lanciataStato);

        IllegalArgumentException argomento = new IllegalArgumentException("argomento non valido");
        IllegalArgumentException lanciataArg = assertThrows(IllegalArgumentException.class, () ->
                transazioni.inTransazione(() -> {
                    contattoRepo.aggiungi(contatto("Parziale3"));
                    throw argomento;
                }));
        assertSame(argomento, lanciataArg);

        assertTrue(contattoRepo.tutti().isEmpty());
    }

    @Test
    void erroreDatabaseDentroTransazioneEsegueRollbackELanciaPersistenzaException() {
        Contatto valido = contatto("Mario");
        Attivita conContattoInesistente = new Attivita(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Attività invalida",
                LocalDate.of(2026, 12, 10),
                null,
                null,
                null,
                StatoAttivita.DA_FARE,
                null);

        assertThrows(PersistenzaException.class, () -> transazioni.inTransazione(() -> {
            contattoRepo.aggiungi(valido);
            attivitaRepo.aggiungi(conContattoInesistente);
        }));

        assertTrue(contattoRepo.tutti().isEmpty());
    }

    @Test
    void transazioniAnnidateSupportanoSavepointERollbackEsterno() {
        Contatto esterno = contatto("Esterno");
        Contatto internoFallito = contatto("InternoFallito");
        Contatto internoRiuscito = contatto("InternoRiuscito");

        // Rollback dell'annidata catturato: il lavoro esterno resta valido e viene confermato.
        transazioni.inTransazione(() -> {
            contattoRepo.aggiungi(esterno);
            assertThrows(IllegalStateException.class, () -> transazioni.inTransazione(() -> {
                contattoRepo.aggiungi(internoFallito);
                throw new IllegalStateException("fallimento interno");
            }));
            transazioni.inTransazione(() -> contattoRepo.aggiungi(internoRiuscito));
        });

        assertTrue(contattoRepo.trova(esterno.id()).isPresent());
        assertTrue(contattoRepo.trova(internoFallito.id()).isEmpty());
        assertTrue(contattoRepo.trova(internoRiuscito.id()).isPresent());

        // Rollback esterno annulla anche una transazione interna già completata.
        Contatto altro = contatto("Altro");
        assertThrows(IllegalArgumentException.class, () -> transazioni.inTransazione(() -> {
            transazioni.inTransazione(() -> contattoRepo.aggiungi(altro));
            throw new IllegalArgumentException("annulla tutto");
        }));

        assertTrue(contattoRepo.trova(altro.id()).isEmpty());
    }

    @Test
    void erroreConnessioneAllAvvioTransazioneLanciaPersistenzaException(@TempDir Path dirTemp) {
        String urlInesistente = "jdbc:sqlite:" + dirTemp.resolve("cartella-assente").resolve("mplan.db");
        GestoreTransazioni gestoreRotto = new PersistenzaFactory(urlInesistente).creaGestoreTransazioni();

        assertThrows(PersistenzaException.class, () -> gestoreRotto.inTransazione(() -> { }));
        assertThrows(PersistenzaException.class, () -> gestoreRotto.inTransazione(() -> "valore"));
    }

    private static Contatto contatto(String nome) {
        return new Contatto(UUID.randomUUID(), nome, null, null, List.of(), null, null, null);
    }
}
