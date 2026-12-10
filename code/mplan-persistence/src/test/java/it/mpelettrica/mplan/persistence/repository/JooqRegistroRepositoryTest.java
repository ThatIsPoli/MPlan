package it.mpelettrica.mplan.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.core.dominio.TipoModifica;
import it.mpelettrica.mplan.core.dominio.VoceRegistro;
import it.mpelettrica.mplan.core.repository.RegistroRepository;
import it.mpelettrica.mplan.persistence.PersistenzaFactory;

/**
 * Test di integrazione bottom-up per {@link JooqRegistroRepository}.
 */
class JooqRegistroRepositoryTest {

    private RegistroRepository registroRepo;
    private UUID idAttivita1;
    private UUID idAttivita2;

    @BeforeEach
    void prepara() {
        PersistenzaFactory factory = new PersistenzaFactory("jdbc:sqlite::memory:");
        factory.inizializzaSchema();

        UUID idContatto = UUID.randomUUID();
        factory.creaContattoRepository().aggiungi(
                new Contatto(idContatto, "Marco", "Verdi", null, List.of(), null, null, null));

        idAttivita1 = UUID.randomUUID();
        idAttivita2 = UUID.randomUUID();
        factory.creaAttivitaRepository().aggiungi(
                new Attivita(idAttivita1, idContatto, "Prima", LocalDate.of(2026, 12, 10), null, null, null,
                        StatoAttivita.DA_FARE, null));
        factory.creaAttivitaRepository().aggiungi(
                new Attivita(idAttivita2, idContatto, "Seconda", LocalDate.of(2026, 12, 11), null, null, null,
                        StatoAttivita.DA_FARE, null));

        registroRepo = factory.creaRegistroRepository();
    }

    @Test
    void trovaPerAttivitaSenzaVociRestituisceListaVuota() {
        assertTrue(registroRepo.trovaPerAttivita(idAttivita1).isEmpty());
    }

    @Test
    void aggiungiETrovaOrdinaCronologicamenteConSpareggioSuIdEIsolaLeAttivita() {
        LocalDateTime t1 = LocalDateTime.of(2026, 12, 10, 9, 0, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 12, 10, 10, 0, 0);

        VoceRegistro vT2 = new VoceRegistro(t2, idAttivita1, TipoModifica.CAMBIO_STATO, null);
        VoceRegistro vT1Prima = new VoceRegistro(t1, idAttivita1, TipoModifica.MODIFICA, "Cambio orario");
        VoceRegistro vT1Seconda = new VoceRegistro(t1, idAttivita1, TipoModifica.ANNULLAMENTO, "Rinviata");
        VoceRegistro altraAttivita = new VoceRegistro(t1, idAttivita2, TipoModifica.MODIFICA, "Altra");

        // Inserimento intenzionalmente non ordinato nel tempo, con due voci nello stesso istante t1.
        registroRepo.aggiungi(vT2);
        registroRepo.aggiungi(vT1Prima);
        registroRepo.aggiungi(altraAttivita);
        registroRepo.aggiungi(vT1Seconda);

        assertEquals(List.of(vT1Prima, vT1Seconda, vT2), registroRepo.trovaPerAttivita(idAttivita1));
        assertEquals(List.of(altraAttivita), registroRepo.trovaPerAttivita(idAttivita2));
    }

    @Test
    void aggiungiConAttivitaInesistenteLanciaPersistenzaException() {
        VoceRegistro orfana = new VoceRegistro(
                LocalDateTime.of(2026, 12, 10, 12, 0),
                UUID.randomUUID(),
                TipoModifica.MODIFICA,
                "Non deve salvarsi");

        assertThrows(PersistenzaException.class, () -> registroRepo.aggiungi(orfana));
    }
}
